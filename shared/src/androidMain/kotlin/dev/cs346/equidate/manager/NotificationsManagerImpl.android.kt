package dev.cs346.equidate.manager

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import dev.cs346.equidate.appContext
import kotlinx.datetime.Clock

class NotificationsManagerImpl(
    private val context: Context = appContext
) : NotificationsManager {

    private val name: String = "NotificationsManagerImpl"
    private val alarmManager =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    companion object {
        const val CHANNEL_ID = "equidate_events"
        private const val CHANNEL_NAME = "Equidate Events"
        private const val CHANNEL_DESC = "Reminders for stock events"

        const val EXTRA_ID = "notification_id"
        const val EXTRA_TITLE = "notification_title"
        const val EXTRA_BODY = "notification_body"
    }

    init {
        createNotificationChannel()
    }

    override fun requestAuthorization() {
        // On Android, the real "authorization" is POST_NOTIFICATIONS on Android 13+,
        // which must be requested from an Activity/Compose UI, not here.
        Log.d(name, "requestAuthorization(): no-op on Android; request POST_NOTIFICATIONS from UI.")
    }

    override fun schedulePushNotification(
        id: String,
        title: String,
        body: String,
        triggerAtMillis: Long
    ) {
        val now = Clock.System.now().toEpochMilliseconds()
        val triggerTime = maxOf(triggerAtMillis, now + 1_000L) // at least 1s in the future

        Log.d(name, "Scheduling notification id=$id at millis=$triggerTime (now=$now)")

        val intent = Intent(context, EventNotificationReceiver::class.java).apply {
            putExtra(EXTRA_ID, id)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerTime,
            pendingIntent
        )
    }

    override fun unschedulePushNotification(id: String) {
        Log.d(name, "Unscheduling notification id=$id")

        val intent = Intent(context, EventNotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)

        // Optionally also cancel any already-shown notification with this id
        NotificationManagerCompat.from(context).cancel(id.hashCode())
    }

    override fun _debugSchedulePushNotification(id: String, title: String, body: String) {
        val now = Clock.System.now().toEpochMilliseconds()
        val triggerAtMillis = now + 5_000L // 5 seconds delay

        Log.d(
            name,
            "Debug scheduling notification id=$id in 5s (triggerAtMillis=$triggerAtMillis)"
        )

        schedulePushNotification(id, title, body, triggerAtMillis)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = CHANNEL_DESC
                }
                manager.createNotificationChannel(channel)
            }
        }
    }
}