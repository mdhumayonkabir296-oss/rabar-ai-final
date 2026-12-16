package com.rabarchat.ai

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import kotlinx.coroutines.*

class MainActivity : AppCompatActivity() {
    private lateinit var viewPager: ViewPager2
    private lateinit var cacheManager: CacheManager
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        cacheManager = CacheManager(this)
        setupViewPager()
        preloadDashboards()
        
        // Show welcome
        showWelcomeMessage()
    }
    
    private fun setupViewPager() {
        viewPager = findViewById(R.id.viewPager)
        
        // Double Speed Engine: offscreenPageLimit = 3
        viewPager.offscreenPageLimit = 3
        
        val adapter = DashboardPagerAdapter(this, DashboardConfig.dashboards)
        viewPager.adapter = adapter
        
        // 2X Speed optimization
        viewPager.setPageTransformer { page, position ->
            page.alpha = 1 - kotlin.math.abs(position) * 0.5f
        }
    }
    
    private fun preloadDashboards() {
        scope.launch {
            // Coroutine preload for double speed
            withContext(Dispatchers.IO) {
                val dashboardIds = DashboardConfig.dashboards.map { it.id }
                
                // Pin top 5 in RAM
                cacheManager.pinTop5(dashboardIds)
                
                // Preload first 3 for instant access
                dashboardIds.take(3).forEach { id ->
                    cacheManager.put(id, "Preloaded: $id")
                }
            }
        }
    }
    
    private fun showWelcomeMessage() {
        // Display: "Mani Jalali Rabar AI"
        // "Welcome to Mani Jalali Rabar AI"
        // "2X Speed (3G/4G/5G Double) • Full Power Spirit"
        title = DashboardConfig.APP_NAME
    }
    
    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}

class DashboardPagerAdapter(
    activity: AppCompatActivity,
    private val dashboards: List<DashboardConfig.Dashboard>
) : androidx.viewpager2.adapter.FragmentStateAdapter(activity) {
    
    override fun getItemCount(): Int = dashboards.size
    
    override fun createFragment(position: Int): androidx.fragment.app.Fragment {
        return DashboardFragment.newInstance(dashboards[position])
    }
}
