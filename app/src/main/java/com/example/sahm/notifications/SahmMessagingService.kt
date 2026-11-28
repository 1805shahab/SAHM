package com.example.sahm.notifications

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import com.example.sahm.MainActivity
import com.example.sahm.R
import com.example.sahm.data.SessionPreferences
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class SahmMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        PushRegistration.tokenChanged(this)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val session = SessionPreferences(this)
        val data = message.data
        if (!session.isLoggedIn() || !PushRegistration.enabled(this) || !PushRegistration.allowed(this) ||
            data["user_id"]?.toIntOrNull() != session.userId()) return
        PushRegistration.prepare(this)
        val requested = data["screen"].orEmpty()
        val screen = if (requested in setOf("thesis", "feed", "profile", "notifications")) requested else "notifications"
        val id = data["notification_id"]?.toIntOrNull() ?: message.messageId.hashCode()
        val intent = Intent(this, MainActivity::class.java)
            .putExtra("screen", screen)
            .putExtra("item_id", data["item_id"]?.toIntOrNull() ?: 0)
            .putExtra("notification_user", session.userId())
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pending = PendingIntent.getActivity(this, id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, PushRegistration.CHANNEL)
            else Notification.Builder(this)
        val body = data["body"].orEmpty()
        val notification = builder.setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("SAHM").setContentText(body)
            .setStyle(Notification.BigTextStyle().bigText(body))
            .setContentIntent(pending).setAutoCancel(true)
            .setVisibility(Notification.VISIBILITY_PRIVATE).build()
        getSystemService(NotificationManager::class.java).notify(id, notification)
    }
}
