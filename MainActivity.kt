package com.rabarchat.ai

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.ruhani.engine.AutoCacheManager
import com.ruhani.engine.scheduleRebalance

// Contact Info - Auto configured
const val SUPPORT_EMAIL_DISPLAY = "support@rabarchat.com"
const val SUPPORT_EMAIL_REAL = "mdhumayonkabir296@gmail.com"
const val WHATSAPP_BUSINESS = "+8801755014543"


class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        // Branding from morning
        title = "Mani Jalali Rabar AI"
        // Welcome to Mani Jalali Rabar AI
        
        // Login / Registration
        AuthManager.checkLogin(this)
        
        // Double Speed Engine
        val vp = findViewById<ViewPager2>(R.id.viewPager)
        vp.offscreenPageLimit = 3
        vp.adapter = DashboardPagerAdapter(this)
        
        // Cache
        scheduleRebalance(this)
    }
}
