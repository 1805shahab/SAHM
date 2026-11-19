package com.example.sahm

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/** XML-only static prototype. Kotlin only inflates layouts and opens screens. */
class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val screen = intent.getStringExtra("screen") ?: "splash"
        if (screen == "splash") {
            setContentView(R.layout.screen_splash)
            wire(findViewById(android.R.id.content))
            return
        }
        setContentView(R.layout.activity_main)
        val bottom = findViewById<View>(R.id.bottom_navigation)
        bottom.visibility = if (screen in setOf("home", "markets", "search", "watchlist", "discover", "feed", "leaderboard", "profile")) View.VISIBLE else View.GONE
        wire(bottom)
        val selected = when (screen) {
            "search", "leaderboard" -> "discover"
            "watchlist" -> "profile"
            else -> screen
        }
        if (bottom is ViewGroup) for (i in 0 until bottom.childCount) {
            bottom.getChildAt(i).isSelected = bottom.getChildAt(i).tag == selected
        }
        val content = findViewById<RecyclerView>(R.id.screen_content)
        content.layoutManager = LinearLayoutManager(this)
        content.adapter = ScreenAdapter(layouts[screen] ?: R.layout.screen_home)
    }

    private fun wire(view: View) {
        val destination = view.tag as? String
        if (destination != null) view.setOnClickListener {
            if (destination == "back") finish()
            else {
                val next = Intent(this, MainActivity::class.java)
                next.putExtra("screen", destination)
                startActivity(next)
            }
        }
        if (view is ViewGroup) for (i in 0 until view.childCount) wire(view.getChildAt(i))
    }

    private inner class ScreenAdapter(private val layout: Int) : RecyclerView.Adapter<ScreenHolder>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScreenHolder {
            val view = LayoutInflater.from(parent.context).inflate(layout, parent, false)
            wire(view)
            return ScreenHolder(view)
        }
        override fun onBindViewHolder(holder: ScreenHolder, position: Int) = Unit
        override fun getItemCount() = 1
    }
    private class ScreenHolder(view: View) : RecyclerView.ViewHolder(view)

    companion object {
        private val layouts = mapOf(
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
    }
}
