package dev.taiphuong.motif.data.generation.nightly

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import dev.taiphuong.motif.data.generation.R
import dev.taiphuong.motif.data.generation.openAppIntent

private const val CHANNEL_ID = "new_designs"
private const val NOTIFICATION_ID = 2

internal class NightlyNotification(private val context: Context) {
    private val notificationManager get() = context.getSystemService(NotificationManager::class.java)

    fun show(designs: Int) {
        createChannel()
        val notification = Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_motif)
            .setContentTitle(context.resources.getQuantityString(R.plurals.nightly_ready, designs, designs))
            .setContentIntent(openAppIntent(context))
            .setAutoCancel(true)
            .build()
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun createChannel() {
        val name = context.getString(R.string.nightly_channel)
        val channel = NotificationChannel(CHANNEL_ID, name, NotificationManager.IMPORTANCE_LOW)
        notificationManager.createNotificationChannel(channel)
    }
}
