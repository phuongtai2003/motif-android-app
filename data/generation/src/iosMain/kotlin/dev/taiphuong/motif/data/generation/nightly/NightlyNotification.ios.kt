package dev.taiphuong.motif.data.generation.nightly

import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationInterruptionLevel
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNUserNotificationCenter

private const val NOTIFICATION_NAME = "new_designs"

internal class NightlyNotification {
    private val center get() = UNUserNotificationCenter.currentNotificationCenter()

    suspend fun askForPermission(): Unit = suspendCancellableCoroutine { continuation ->
        center.requestAuthorizationWithOptions(UNAuthorizationOptionAlert) { _, _ -> continuation.resume(Unit) }
    }

    suspend fun show(designs: Int): Unit = suspendCancellableCoroutine { continuation ->
        center.addNotificationRequest(nightlyNotificationRequest(designs)) { continuation.resume(Unit) }
    }
}

internal fun nightlyNotificationRequest(designs: Int): UNNotificationRequest {
    val content = UNMutableNotificationContent()
    content.setTitle(if (designs == 1) "1 new design is ready" else "$designs new designs are ready")
    content.setInterruptionLevel(UNNotificationInterruptionLevel.UNNotificationInterruptionLevelPassive)
    return UNNotificationRequest.requestWithIdentifier(NOTIFICATION_NAME, content, trigger = null)
}
