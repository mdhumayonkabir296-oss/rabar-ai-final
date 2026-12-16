package com.rabarchat.ai

object DashboardConfig {
    const val SUPPORT_EMAIL_DISPLAY = "support@rabarchat.com"
    const val SUPPORT_EMAIL_REAL = "mdhumayonkabir296@gmail.com"
    const val WHATSAPP_BUSINESS = "+8801755014543"
    
    const val APP_NAME = "Mani Jalali Rabar AI"
    const val WELCOME_MESSAGE = "Welcome to Mani Jalali Rabar AI"
    
    data class Dashboard(
        val id: String,
        val name: String,
        val nameBn: String,
        val icon: String,
        val sections: List<String> = listOf(
            "Posts", "Videos", "Images", "Likes", "Comments", 
            "Shares", "Groups", "Pages", "Stories", "Reels", "Live", "Marketplace"
        )
    )
    
    val dashboards = listOf(
        Dashboard("niyyah", "NiyyahReminder", "নিয়ত রিমাইন্ডার", "🕌"),
        Dashboard("quran", "QuranDaily", "কুরআন ডেইলি", "📖"),
        Dashboard("namaz", "NamazTracker", "নামাজ ট্র্যাকার", "🕋"),
        Dashboard("dua", "DuaLibrary", "দোয়া লাইব্রেরি", "🤲"),
        Dashboard("zikir", "ZikirCounter", "জিকির কাউন্টার", "📿"),
        Dashboard("tasbih", "TasbihDigital", "তাসবিহ ডিজিটাল", "🔢"),
        Dashboard("hajj", "HajjGuide", "হজ গাইড", "✈️"),
        Dashboard("calendar", "IslamicCalendar", "ইসলামিক ক্যালেন্ডার", "📅"),
        Dashboard("sadaqah", "SadaqahTracker", "সদকা ট্র্যাকার", "💝"),
        Dashboard("heart", "HealthHeart", "হার্ট হেলথ", "❤️"),
        Dashboard("dream", "DreamInterpreter", "স্বপ্নের ব্যাখ্যা", "💭"),
        Dashboard("ruqyah", "RuqyahPlayer", "রুকইয়া প্লেয়ার", "🎵"),
        Dashboard("child", "ChildTarbiyah", "শিশু তরবিয়ত", "👶"),
        Dashboard("business", "BusinessIncome", "ব্যবসা আয়", "💼"),
        Dashboard("market", "MarketplaceHalal", "হালাল মার্কেট", "🛒"),
        Dashboard("rizq", "RizqCalculator", "রিজিক ক্যালকুলেটর", "💰"),
        Dashboard("video", "VideoDawah", "ভিডিও দাওয়াহ", "📹"),
        Dashboard("tadbir", "TodaysTadbir", "আজকের তদবির", "✨"),
        Dashboard("amal", "WeeklyAmal", "সাপ্তাহিক আমল", "📊"),
        Dashboard("majlis", "LiveMajlis", "লাইভ মজলিস", "🎙️"),
        Dashboard("pro", "RabarAIPro", "রাবার AI প্রো", "⭐", 
            listOf("Voice Age Lock", "AI Call Filter", "Pro Features")),
        Dashboard("quotes", "ImageQuotes", "ইমেজ কোটস", "🖼️"),
        Dashboard("family", "FamilyTracker", "ফ্যামিলি ট্র্যাকার", "👨‍👩‍👧‍👦"),
        Dashboard("secret", "SecretGroup", "সিক্রেট গ্রুপ", "🔒"),
        Dashboard("knowledge", "KnowledgePosts", "জ্ঞান পোস্ট", "📚"),
        Dashboard("ghost", "GhostMode", "ঘোস্ট মোড", "👻",
            listOf("Invisible", "Stealth", "Privacy")),
        Dashboard("voice", "VoiceAgeLock", "ভয়েস এজ লক", "🔐"),
        Dashboard("call", "AICallFilter", "AI কল ফিল্টার", "📞"),
        Dashboard("marriage", "MarriageMatch", "বিয়ে ম্যাচ", "💑"),
        Dashboard("halal", "HalalFoodFinder", "হালাল ফুড", "🍽️")
    )
    
    const val DOUBLE_SPEED_TEXT = "2X Speed (3G/4G/5G Double) • Full Power Spirit"
}
