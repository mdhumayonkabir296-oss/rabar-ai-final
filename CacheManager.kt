// CacheManager.kt
// Double-Speed Engine for 30 Dashboards
// Auto-adjust RAM vs Disk cache based on usage

package com.ruhani.engine

import android.app.ActivityManager
import android.content.Context
import androidx.room.*
import androidx.work.*
import kotlinx.coroutines.*
import android.util.LruCache
import java.util.concurrent.TimeUnit

// ---------- 1. Room Entities ----------
@Entity(tableName = "dashboard_usage")
data class DashboardUsage(
    @PrimaryKey val id: String,
    var opens: Int = 0,
    var lastOpen: Long = System.currentTimeMillis(),
    var totalTimeSpent: Long = 0 // ms
) {
    fun score(): Int {
        val now = System.currentTimeMillis()
        val recency = when {
            now - lastOpen < 24*3600*1000 -> 10
            now - lastOpen < 72*3600*1000 -> 5
            else -> 0
        }
        val avgTime = if (opens > 0) totalTimeSpent / opens / 60000 else 0
        return (opens * 3) + recency + avgTime.toInt()
    }
}

@Dao
interface UsageDao {
    @Query("SELECT * FROM dashboard_usage")
    suspend fun getAll(): List<DashboardUsage>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(usage: DashboardUsage)

    @Query("UPDATE dashboard_usage SET opens = opens + 1, lastOpen = :time WHERE id = :id")
    suspend fun logOpen(id: String, time: Long)
}

@Database(entities = [DashboardUsage::class], version = 1)
abstract class AppDb : RoomDatabase() {
    abstract fun usageDao(): UsageDao
}

// ---------- 2. Disk Cache (simple) ----------
class DiskCache(private val context: Context, var maxSize: Long) {
    private val dir = context.cacheDir.resolve("dashboards")
    init { dir.mkdirs() }

    fun get(id: String): Any? { /* read from file */ return null }
    fun put(id: String, data: Any) { /* write */ }
    fun setMaxSize(bytes: Long) { maxSize = bytes }
}

// ---------- 3. Auto Cache Manager ----------
class AutoCacheManager(private val context: Context) {
    private val db = Room.databaseBuilder(context, AppDb::class.java, "ruhanidb").build()
    private val dao = db.usageDao()
    private val diskCache = DiskCache(context, 40L * 1024 * 1024)

    private val maxRam = (Runtime.getRuntime().maxMemory() / 8).toInt()
    private val ramCache = object : LruCache<String, Any>(maxRam) {
        override fun sizeOf(key: String, value: Any): Int = 512 * 1024 // estimate 500KB
    }

    private val pinned = mutableSetOf<String>()

    suspend fun logOpen(id: String, timeSpent: Long = 0) {
        val existing = dao.getAll().find { it.id == id }
        val usage = existing?.copy(
            opens = existing.opens + 1,
            lastOpen = System.currentTimeMillis(),
            totalTimeSpent = existing.totalTimeSpent + timeSpent
        ) ?: DashboardUsage(id, 1, System.currentTimeMillis(), timeSpent)
        dao.upsert(usage)
    }

    suspend fun rebalance() {
        val all = dao.getAll().ifEmpty { seedDefaults() }
        val sorted = all.sortedByDescending { it.score() }

        val lowRam = (context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager).isLowRamDevice
        val ramPinCount = if (lowRam) 3 else 5
        val diskMax = if (lowRam) 20L * 1024 * 1024 else 40L * 1024 * 1024
        diskCache.setMaxSize(diskMax)

        val newPinned = sorted.take(ramPinCount).map { it.id }.toSet()
        val toPreload = sorted.drop(ramPinCount).take(10).map { it.id }

        // Update RAM
        pinned.clear()
        pinned.addAll(newPinned)
        ramCache.evictAll()
        newPinned.forEach { id ->
            diskCache.get(id)?.let { ramCache.put(id, it) }
        }

        // Schedule preload
        toPreload.forEach { id ->
            val work = OneTimeWorkRequestBuilder<PreloadWorker>()
                .setInputData(workDataOf("id" to id))
                .build()
            WorkManager.getInstance(context).enqueue(work)
        }
    }

    private suspend fun seedDefaults(): List<DashboardUsage> {
        val defaults = listOf(
            "namaz_tracker", "niyyah_reminder", "rizq_calculator",
            "todays_tadbir", "health_heart"
        ).map { DashboardUsage(it, opens = 5) }
        defaults.forEach { dao.upsert(it) }
        return defaults
    }

    fun get(id: String): Any? {
        return ramCache.get(id) ?: diskCache.get(id)
    }

    fun isPinned(id: String) = pinned.contains(id)
}

// ---------- 4. Worker ----------
class PreloadWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        val id = inputData.getString("id") ?: return Result.failure()
        // fetch from API and put to disk
        // DiskCache(...).put(id, api.fetch(id))
        return Result.success()
    }
}

// ---------- 5. Schedule nightly rebalance ----------
fun scheduleRebalance(context: Context) {
    val request = PeriodicWorkRequestBuilder<RebalanceWorker>(1, TimeUnit.DAYS)
        .setInitialDelay(2, TimeUnit.HOURS) // ~2 AM
        .build()
    WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        "rebalance", ExistingPeriodicWorkPolicy.KEEP, request
    )
}

class RebalanceWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        AutoCacheManager(applicationContext).rebalance()
        return Result.success()
    }
}
