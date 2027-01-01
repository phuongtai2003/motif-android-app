package dev.taiphuong.motif.data.generation.nightly

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import dev.taiphuong.motif.data.generation.addLauncherActivity
import dev.taiphuong.motif.data.generation.assertOpensAppLikeItsIcon
import dev.taiphuong.motif.data.generation.switchLauncherEntry
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class NightlyNotificationTest {
    private val context = RuntimeEnvironment.getApplication()
    private val notificationManager = context.getSystemService(NotificationManager::class.java)
    private val notification = NightlyNotification(context)

    @Test
    fun `one notification tells the last number of designs`() {
        notification.show(designs = 1)
        assertEquals("1 new design is ready", shownTitle())

        notification.show(designs = 20)
        assertEquals("20 new designs are ready", shownTitle())
        assertEquals(2, notificationManager.activeNotifications.single().id)
    }

    @Test
    fun `the notification makes no sound and is in the channel for new designs`() {
        notification.show(designs = 20)

        val channel = notificationManager.getNotificationChannel(shown().channelId)
        assertEquals("New designs", channel.name.toString())
        assertEquals(NotificationManager.IMPORTANCE_LOW, channel.importance)
    }

    @Test
    fun `a tap opens the app like its icon and removes the notification`() {
        addLauncherActivity(context)

        notification.show(designs = 20)

        assertOpensAppLikeItsIcon(context, shown().contentIntent)
        assertTrue(shown().flags and Notification.FLAG_AUTO_CANCEL != 0)
    }

    @Test
    fun `a tap still opens the app after the icon changed`() {
        addLauncherActivity(context)
        notification.show(designs = 20)

        switchLauncherEntry(context)

        assertOpensAppLikeItsIcon(context, shown().contentIntent)
    }

    @Test
    fun `without the permission nothing fails`() {
        shadowOf(context).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)

        notification.show(designs = 20)
    }

    private fun shown(): Notification = notificationManager.activeNotifications.single().notification

    private fun shownTitle() = shown().extras.getCharSequence(Notification.EXTRA_TITLE).toString()
}
