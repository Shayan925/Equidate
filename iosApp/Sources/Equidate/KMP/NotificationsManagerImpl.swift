//
//  NotificationsManagerImpl.swift
//  Equidate
//
//  Created by Mingchung Xia on 2025-11-24.
//

import Foundation
import UserNotifications
import Shared

final class NotificationsManagerImpl: NotificationsManager {
    private let _name: String = "NotificationsManagerImpl"
    private let center: UNUserNotificationCenter = .current()
    
    init() { requestAuthorization() }
}
    
extension NotificationsManagerImpl {
    func requestAuthorization() {
        center.getNotificationSettings { [weak self] settings in
            guard let self else { return }
            switch settings.authorizationStatus {
            case .notDetermined:
                self.center.requestAuthorization(options: [.alert, .badge, .sound]) { granted, error in
                    if let error = error {
                        debugPrint("\(self._name): Notification authorization error: \(error)")
                    } else {
                        debugPrint("\(self._name): Notification authorization granted: \(granted)")
                    }
                }
            default:
                // .denied / .authorized / .provisional / .ephemeral
                break
            }
        }
    }
    
    func schedulePushNotification(id: String, title: String, body: String, triggerAtMillis: Int64) {
        debugPrint("\(self._name): Scheduling iOS push notification...")
        
        let content = UNMutableNotificationContent()
        content.title = title
        content.body = body
        content.sound = .default

        // Convert epoch millis from Kotlin to a Date
        let fireDate = Date(timeIntervalSince1970: TimeInterval(triggerAtMillis) / 1000.0)

        // If the time is in the past, schedule for “now + 1s”
        let timeInterval = max(fireDate.timeIntervalSinceNow, 1)

        let trigger = UNTimeIntervalNotificationTrigger(
            timeInterval: timeInterval,
            repeats: false
        )

        let request = UNNotificationRequest(
            identifier: id,
            content: content,
            trigger: trigger
        )

        center.add(request) { error in
            if let error = error {
                debugPrint("\(self._name): Failed to schedule local notification: \(error)")
            } else {
                debugPrint("\(self._name): Scheduled notification with id=\(id)")
            }
        }
    }
    
    func unschedulePushNotification(id: String) {
        debugPrint("\(self._name): Unscheduling push notifications for id: \(id)")
        center.removePendingNotificationRequests(withIdentifiers: [id])
    }
}

extension NotificationsManagerImpl {
    func _debugSchedulePushNotification(id: String, title: String, body: String) {
        debugPrint("\(self._name): Debug scheduling notification in 5s...")
        
        let nowMillis = Int64(Date().timeIntervalSince1970 * 1000)
        let triggerAtMillis = nowMillis + 5_000 // 5s delay

        schedulePushNotification(
            id: id,
            title: title,
            body: body,
            triggerAtMillis: triggerAtMillis
        )
    }
}
