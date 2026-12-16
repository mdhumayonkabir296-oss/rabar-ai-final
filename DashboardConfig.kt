package com.rabarchat.ai

data class Dashboard(val id:String, val title:String)

object DashboardConfig {
    val all = listOf(
        Dashboard("voice_age_lock", "Voice Age Lock"),
        Dashboard("ai_call_filter", "AI Call Filter"),
        Dashboard("rabar_ai_pro", "Rabar AI Pro"),
        Dashboard("ghost_mode", "Ghost Mode"),
        Dashboard("namaz_tracker", "Namaz Tracker"),
        Dashboard("niyyah_reminder", "Niyyah Reminder"),
        Dashboard("rizq_calculator", "Rizq Calculator"),
        Dashboard("todays_tadbir", "Todays Tadbir"),
        Dashboard("health_heart", "Health Heart"),
        Dashboard("quran_daily", "Quran Daily"),
        Dashboard("zikir_counter", "Zikir Counter"),
        Dashboard("weekly_amal", "Weekly Amal"),
        Dashboard("business_income", "Business Income"),
        Dashboard("family_tracker", "Family Tracker"),
        Dashboard("dua_library", "Dua Library"),
        Dashboard("hajj_guide", "Hajj Guide"),
        Dashboard("sadaqah_tracker", "Sadaqah Tracker"),
        Dashboard("islamic_calendar", "Islamic Calendar"),
        Dashboard("halal_food_finder", "Halal Food Finder"),
        Dashboard("marriage_match", "Marriage Match"),
        Dashboard("child_tarbiyah", "Child Tarbiyah"),
        Dashboard("dream_interpreter", "Dream Interpreter"),
        Dashboard("ruqyah_player", "Ruqyah Player"),
        Dashboard("tasbih_digital", "Tasbih Digital"),
        Dashboard("knowledge_posts", "Knowledge Posts"),
        Dashboard("video_dawah", "Video Dawah"),
        Dashboard("image_quotes", "Image Quotes"),
        Dashboard("live_majlis", "Live Majlis"),
        Dashboard("marketplace_halal", "Marketplace Halal"),
        Dashboard("secret_group", "Secret Group"),
    )
}