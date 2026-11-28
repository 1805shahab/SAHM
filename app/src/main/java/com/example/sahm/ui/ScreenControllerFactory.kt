package com.example.sahm.ui

import android.app.Activity
import android.view.View
import com.example.sahm.data.SahmDatabaseHelper

object ScreenControllerFactory {
    fun create(activity: Activity, view: View, database: SahmDatabaseHelper, screen: String): ScreenController {
        return when (screen) {
            "login", "signup" -> AuthController(activity, view, database, screen == "signup")
            "setup", "edit_profile" -> EditProfileController(activity, view, database, screen == "setup")
            "home", "markets", "watchlist" -> MarketController(activity, view, database, screen)
            "stock" -> StockController(activity, view, database)
            "search" -> SearchController(activity, view, database)
            "discover", "leaderboard" -> InvestorsController(activity, view, database)
            "profile", "investor" -> ProfileController(activity, view, database, screen == "profile")
            "feed" -> FeedController(activity, view, database)
            "thesis" -> ThesisController(activity, view, database)
            "new_thesis" -> ThesisEditorController(activity, view, database)
            "call" -> CallController(activity, view, database)
            "record" -> TradeController(activity, view, database)
            "notifications" -> NotificationsController(activity, view, database)
            "settings" -> SettingsController(activity, view, database)
            else -> ScreenController(activity, view, database)
        }
    }
}
