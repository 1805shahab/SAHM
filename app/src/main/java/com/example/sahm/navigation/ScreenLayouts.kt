package com.example.sahm.navigation

import com.example.sahm.R

object ScreenLayouts {
    val layouts = mapOf(
        "splash" to R.layout.screen_splash,
        "welcome" to R.layout.screen_welcome,
        "signup" to R.layout.screen_signup,
        "login" to R.layout.screen_login,
        "otp" to R.layout.screen_otp,
        "setup" to R.layout.screen_setup,
        "home" to R.layout.screen_home,
        "markets" to R.layout.screen_markets,
        "search" to R.layout.screen_search,
        "stock" to R.layout.screen_stock,
        "watchlist" to R.layout.screen_watchlist,
        "discover" to R.layout.screen_discover,
        "feed" to R.layout.screen_feed,
        "thesis" to R.layout.screen_thesis,
        "new_thesis" to R.layout.screen_new_thesis,
        "call" to R.layout.screen_call,
        "notifications" to R.layout.screen_notifications,
        "leaderboard" to R.layout.screen_leaderboard,
        "profile" to R.layout.screen_profile,
        "investor" to R.layout.screen_investor,
        "edit_profile" to R.layout.screen_edit_profile,
        "record" to R.layout.screen_record,
        "settings" to R.layout.screen_settings,
        "push" to R.layout.screen_push
    )

    val publicScreens = setOf("splash", "welcome", "signup", "login", "otp")
    val bottomScreens = setOf("home", "markets", "search", "watchlist", "discover", "feed", "leaderboard", "profile")
}
