package com.example.sahm.notifications

import android.Manifest
import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.android.volley.Request
import com.example.sahm.data.SessionPreferences
import com.example.sahm.network.ApiClient
import com.example.sahm.network.LocalNetworkPermission
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import java.util.UUID

object PushRegistration {
    const val PERMISSION_REQUEST = 530
    const val CHANNEL = "sahm_activity"
    private fun prefs(context: Context) = context.getSharedPreferences("sahm_push", Context.MODE_PRIVATE)
    fun enabled(context: Context): Boolean = prefs(context).getBoolean("enabled", false)
    fun setEnabled(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean("enabled", value).apply()
    }
    fun allowed(context: Context): Boolean = Build.VERSION.SDK_INT < 33 ||
        context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    fun prepare(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(CHANNEL, "SAHM activity", NotificationManager.IMPORTANCE_DEFAULT)
            channel.description = "Updates about your followers, theses and comments"
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        return FirebaseApp.initializeApp(context) != null
    }

    fun requestPermission(activity: Activity) {
        if (Build.VERSION.SDK_INT >= 33) {
            activity.requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), PERMISSION_REQUEST)
        }
    }

    fun installation(context: Context): String {
        var id = prefs(context).getString("installation", "").orEmpty()
        if (id.isEmpty()) {
            id = UUID.randomUUID().toString()
            prefs(context).edit().putString("installation", id).apply()
        }
        return id
    }

    fun register(context: Context, complete: (Boolean, String) -> Unit) {
        if (!prepare(context) || !allowed(context)) {
            complete(false, "Allow notifications in Android settings to enable push alerts.")
            return
        }
        val session = SessionPreferences(context)
        val user = session.userId()
        val cookie = session.sessionId()
        if (!session.isLoggedIn() || !LocalNetworkPermission.isGranted(context)) {
            complete(false, "Connect to your SAHM server and sign in first.")
            return
        }
        FirebaseMessaging.getInstance().isAutoInitEnabled = true
        FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
            if (session.userId() != user || session.sessionId() != cookie) return@addOnSuccessListener
            ApiClient(context, "push-registration").send(Request.Method.POST, "push_devices.php",
                mapOf("installation_id" to installation(context), "token" to token), {
                    prefs(context).edit().putString("registered_session", cookie).apply()
                    complete(true, "This device is connected for push notifications.")
                }, { message, _ -> complete(false, message) })
        }.addOnFailureListener { complete(false, "Could not register with Firebase. Check your internet connection.") }
    }

    fun sync(context: Context) {
        val session = SessionPreferences(context)
        if (enabled(context) && allowed(context) && session.isLoggedIn() &&
            prefs(context).getString("registered_session", "") != session.sessionId()) {
            register(context) { _, _ -> }
        }
    }

    fun tokenChanged(context: Context) {
        prefs(context).edit().remove("registered_session").apply()
        sync(context)
    }

    fun disconnect(context: Context) {
        setEnabled(context, false)
        if (FirebaseApp.getApps(context).isNotEmpty()) FirebaseMessaging.getInstance().isAutoInitEnabled = false
        prefs(context).edit().remove("registered_session").apply()
        context.getSystemService(NotificationManager::class.java).cancelAll()
        if (SessionPreferences(context).isLoggedIn()) {
            ApiClient(context, "push-disconnect").send(Request.Method.DELETE, "push_devices.php",
                mapOf("installation_id" to installation(context)), { }, { _, _ -> })
        }
    }
}
