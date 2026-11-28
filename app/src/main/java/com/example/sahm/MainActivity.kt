package com.example.sahm

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sahm.data.SahmDatabaseHelper
import com.example.sahm.data.SessionPreferences
import com.example.sahm.navigation.ScreenLayouts
import com.example.sahm.navigation.ScreenNavigator
import com.example.sahm.network.LocalNetworkPermission
import com.example.sahm.ui.ScreenContentAdapter
import com.example.sahm.ui.ScreenController
import com.example.sahm.ui.ScreenControllerFactory
import com.example.sahm.ui.SafeScreen
import com.example.sahm.ui.ProfilePhotos
import com.example.sahm.network.ApiClient
import com.example.sahm.notifications.PushRegistration

// This Activity owns navigation and lifecycle only. Each feature has its own file.
class MainActivity : Activity() {
    private lateinit var database: SahmDatabaseHelper
    private var controller: ScreenController? = null
    private var refreshOnReturn = false
    private var networkScreen = false
    private var pickerResult: Intent? = null
    private var pickerResultCode = Activity.RESULT_CANCELED
    private var pickerRequestCode = 0
    private val photoApi by lazy { ApiClient(this, "navigation-photo") }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        database = SahmDatabaseHelper(this)
        var screen = intent.getStringExtra("screen") ?: "splash"
        val notificationUser = intent.getIntExtra("notification_user", 0)
        if (notificationUser != 0 && notificationUser != SessionPreferences(this).userId()) screen = "notifications"
        networkScreen = screen !in setOf("splash", "welcome", "otp", "push")
        val session = SessionPreferences(this)
        val navigation = ScreenNavigator(this)
        if (screen !in ScreenLayouts.publicScreens && !session.isLoggedIn()) {
            navigation.open("login", clearHistory = true)
            finish()
            return
        }
        if (screen == "splash") {
            setContentView(R.layout.screen_splash)
            findViewById<ViewGroup>(android.R.id.content).getChildAt(0).setOnClickListener {
                navigation.open(if (session.isLoggedIn()) "home" else "welcome", clearHistory = true)
            }
            return
        }
        setContentView(R.layout.activity_main)
        val bottom = findViewById<ViewGroup>(R.id.bottom_navigation)
        bottom.visibility = if (screen in ScreenLayouts.bottomScreens) View.VISIBLE else View.GONE
        SafeScreen.apply(this, findViewById(R.id.screen_root))
        navigation.wire(bottom)
        val selected = when (screen) {
            "search", "leaderboard" -> "discover"
            "watchlist" -> "profile"
            else -> screen
        }
        for (index in 0 until bottom.childCount) {
            bottom.getChildAt(index).isSelected = bottom.getChildAt(index).tag == selected
        }
        if (bottom.visibility == View.VISIBLE && LocalNetworkPermission.isGranted(this)) {
            ProfilePhotos.load(photoApi, bottom, session.userId(), session.name())
        }
        val content = findViewById<RecyclerView>(R.id.screen_content)
        content.layoutManager = LinearLayoutManager(this)
        content.adapter = ScreenContentAdapter(ScreenLayouts.layouts[screen] ?: R.layout.screen_home) { view ->
            navigation.wire(view)
            controller = ScreenControllerFactory.create(this, view, database, screen)
            controller?.bind()
            controller?.restoreState(savedInstanceState)
            if (pickerRequestCode != 0) {
                controller?.activityResult(pickerRequestCode, pickerResultCode, pickerResult)
                pickerRequestCode = 0
                pickerResult = null
            }
            if (!networkScreen || LocalNetworkPermission.isGranted(this)) {
                controller?.refresh()
            } else {
                LocalNetworkPermission.request(this)
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (controller == null) {
            pickerRequestCode = requestCode
            pickerResultCode = resultCode
            pickerResult = data
        } else controller?.activityResult(requestCode, resultCode, data)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        controller?.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    override fun onResume() {
        super.onResume()
        PushRegistration.sync(this)
        if (refreshOnReturn) {
            if (!networkScreen || LocalNetworkPermission.isGranted(this)) {
                controller?.refresh()
            }
            refreshOnReturn = false
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PushRegistration.PERMISSION_REQUEST) {
            controller?.permissionResult(requestCode, grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED)
            return
        }
        if (requestCode == LocalNetworkPermission.REQUEST_CODE) {
            refreshOnReturn = false
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                controller?.refresh()
            } else {
                findViewById<TextView>(R.id.status_view)?.text =
                    "Allow local-network access so SAHM can connect to your XAMPP server."
            }
        }
    }

    override fun onPause() {
        controller?.pause()
        refreshOnReturn = true
        super.onPause()
    }

    override fun onDestroy() {
        photoApi.cancel()
        controller?.destroy()
        database.close()
        super.onDestroy()
    }
}
