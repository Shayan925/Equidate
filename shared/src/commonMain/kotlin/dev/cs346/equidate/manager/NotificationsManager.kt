package dev.cs346.equidate.manager

interface NotificationsManager {
    fun requestAuthorization()
    fun schedulePushNotification(id: String, title: String, body: String, triggerAtMillis: Long)
    fun unschedulePushNotification(id: String)

    // Testing purposes only
    fun _debugSchedulePushNotification(id: String, title: String, body: String)
}