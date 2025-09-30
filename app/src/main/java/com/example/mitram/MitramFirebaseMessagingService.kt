// MitramFirebaseMessagingService.kt
package com.example.mitram

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging

class MitramFirebaseMessagingService : FirebaseMessagingService() {

    override fun onCreate() {
        super.onCreate()
        // This ensures a subscription is attempted immediately when the service starts
        subscribeToUpdatesTopic()
    }

    override fun onNewToken(token: String) {
        Log.d("FCM", "Refreshed token: $token")
        // This is a good place to subscribe to the topic.
        // It ensures the device is subscribed whenever the token is refreshed.
        subscribeToUpdatesTopic()
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        Log.d("FCM", "From: ${remoteMessage.from}")

        // Check if the message contains a data payload
        if (remoteMessage.data.isNotEmpty()) {
            val updateId = remoteMessage.data["updateId"]
            Log.d("FCM", "Message Data: updateId=$updateId")

            showNotificationWithDeepLink(
                remoteMessage.notification?.title,
                remoteMessage.notification?.body,
                updateId
            )
        }
    }

    private fun showNotificationWithDeepLink(title: String?, body: String?, updateId: String?) {
        val channelId = "updates_channel"
        val channelName = "College Updates"
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Channel for college updates notifications"
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Create an Intent to open the correct screen
        val intent = Intent(this, MainActivity::class.java).apply {
            // Set up a deep link to the UpdatesScreen with the update ID
            val uri = Uri.parse("mitramapp://updates_screen?updateId=$updateId")
            this.data = uri
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationBuilder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent) // Set the custom PendingIntent

        notificationManager.notify(0, notificationBuilder.build())
    }

    private fun subscribeToUpdatesTopic() {
        FirebaseMessaging.getInstance().subscribeToTopic("updates")
            .addOnCompleteListener { task ->
                var msg = "Subscribed to 'updates' topic"
                if (!task.isSuccessful) {
                    msg = "Subscription failed"
                }
                Log.d("FCM", msg)
            }
    }
}