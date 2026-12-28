package com.praisetechzw.aria.domain.push

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

const val ORIA_CHANNEL_ID = "com.praisetechzw.aria.channel.daily"
const val ORIA_CHANNEL_NAME = "ORIA Daily Reminders"

/**
 * Handles Firebase Cloud Messaging (FCM) push notifications for ORIA.
 *
 * Receives daily devotional reminders, reading plan notifications, and
 * verse-of-the-day pushes from the server. Creates the notification
 * channel on first run and displays the notification locally.
 */
class OriaFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Send the FCM token to your app server if you implement device registration.
        // Example: syncEngine.registerDevice(token)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        remoteMessage.notification?.let { notification ->
            val title = notification.title ?: "ORIA"
            val body = notification.body ?: ""
            showNotification(title, body)
        }

        remoteMessage.data.ifMapIsNotEmpty { data ->
            val title = data["title"] ?: "ORIA"
            val body = data["body"] ?: ""
            showNotification(title, body)
        }
    }

    private fun showNotification(title: String, body: String) {
        val context = applicationContext
        createNotificationChannel(context)

        val notification = NotificationCompat.Builder(context, ORIA_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(1, notification)
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val existing = manager.getNotificationChannel(ORIA_CHANNEL_ID)
        if (existing != null) return

        val channel = NotificationChannel(
            ORIA_CHANNEL_ID,
            ORIA_CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Daily Scripture reminders and verse-of-the-day notifications"
            enableLights(true)
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)
    }

    private fun Map<String, String>.ifMapIsNotEmpty(block: () -> Unit) {
        if (isNotEmpty()) block()
    }
}
