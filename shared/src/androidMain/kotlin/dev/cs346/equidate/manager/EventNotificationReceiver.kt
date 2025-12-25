package dev.cs346.equidate.manager

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class EventNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra(NotificationsManagerImpl.EXTRA_ID) ?: return
        val title = intent.getStringExtra(NotificationsManagerImpl.EXTRA_TITLE) ?: "Reminder"
        val body = intent.getStringExtra(NotificationsManagerImpl.EXTRA_BODY) ?: ""

        val notificationId = id.hashCode()

        val builder = NotificationCompat.Builder(context, NotificationsManagerImpl.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // TODO: replace with your own icon
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(context)) {
            notify(notificationId, builder.build())
        }
    }
}