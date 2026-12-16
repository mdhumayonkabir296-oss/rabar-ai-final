package com.rabarchat.ai

import android.content.Context
import android.util.LruCache
import kotlinx.coroutines.*
import java.io.File

class CacheManager(private val context: Context) {
    private val maxMemory = (Runtime.getRuntime().maxMemory() / 1024).toInt()
    private val cacheSize = maxMemory / 8
    
    private val ramCache = object : LruCache<String, Any>(cacheSize) {
        override fun sizeOf(key: String, value: Any): Int {
            return 1
        }
    }
    
    private val diskCacheDir = File(context.cacheDir, "rabar_cache")
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    // Top 5 dashboards pinned in RAM
    private val top5Pinned = mutableSetOf<String>()
    
    // Next 10 preloaded
    private val preloadQueue = mutableListOf<String>()
    
    init {
        if (!diskCacheDir.exists()) {
            diskCacheDir.mkdirs()
        }
        autoRebalance()
    }
    
    fun pinTop5(dashboardIds: List<String>) {
        top5Pinned.clear()
        top5Pinned.addAll(dashboardIds.take(5))
        
        // Preload next 10
        preloadQueue.clear()
        preloadQueue.addAll(dashboardIds.drop(5).take(10))
        
        scope.launch {
            preloadNext10()
        }
    }
    
    private suspend fun preloadNext10() = withContext(Dispatchers.IO) {
        preloadQueue.forEach { id ->
            if (!isInRam(id)) {
                val data = loadFromDisk(id) ?: fetchDashboardData(id)
                ramCache.put(id, data)
            }
        }
    }
    
    fun get(key: String): Any? {
        // Check RAM first
        ramCache.get(key)?.let { return it }
        
        // Check disk
        return loadFromDisk(key)?.also { data ->
            // Auto-rebalance: if top 5, put in RAM
            if (top5Pinned.contains(key)) {
                ramCache.put(key, data)
            }
        }
    }
    
    fun put(key: String, value: Any) {
        if (top5Pinned.contains(key)) {
            ramCache.put(key, value)
        }
        saveToDisk(key, value)
    }
    
    private fun isInRam(key: String): Boolean {
        return ramCache.get(key) != null
    }
    
    private fun loadFromDisk(key: String): Any? {
        val file = File(diskCacheDir, "$key.cache")
        return if (file.exists()) {
            try {
                file.readText()
            } catch (e: Exception) {
                null
            }
        } else null
    }
    
    private fun saveToDisk(key: String, value: Any) {
        scope.launch {
            try {
                val file = File(diskCacheDir, "$key.cache")
                file.writeText(value.toString())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    private suspend fun fetchDashboardData(id: String): Any = withContext(Dispatchers.IO) {
        // Simulate network fetch
        delay(100)
        "Dashboard data for $id"
    }
    
    fun autoRebalance() {
        scope.launch {
            while (isActive) {
                delay(30000) // Every 30 seconds
                
                val runtime = Runtime.getRuntime()
                val usedMemory = runtime.totalMemory() - runtime.freeMemory()
                val maxMemory = runtime.maxMemory()
                val memoryUsage = usedMemory.toDouble() / maxMemory.toDouble()
                
                if (memoryUsage > 0.8) {
                    // Clear non-pinned items
                    val keysToRemove = mutableListOf<String>()
                    // LruCache will handle eviction automatically
                }
            }
        }
    }
    
    fun clearCache() {
        ramCache.evictAll()
        diskCacheDir.listFiles()?.forEach { it.delete() }
    }
    
    fun getCacheStats(): String {
        return "RAM: ${ramCache.size()}/${ramCache.maxSize()} | " +
               "Disk: ${diskCacheDir.listFiles()?.size ?: 0} files | " +
               "Pinned: ${top5Pinned.size}"
    }
}
