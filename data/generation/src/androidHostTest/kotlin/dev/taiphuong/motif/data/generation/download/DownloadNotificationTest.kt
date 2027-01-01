package dev.taiphuong.motif.data.generation.download

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.ServiceInfo
import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.data.generation.addLauncherActivity
import dev.taiphuong.motif.data.generation.assertOpensAppLikeItsIcon
import dev.taiphuong.motif.data.generation.switchLauncherEntry
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class DownloadNotificationTest {
    private val context = RuntimeEnvironment.getApplication()
    private val stop = PendingIntent.getService(context, 0, Intent("stop"), PendingIntent.FLAG_IMMUTABLE)
    private val model = smallModel.copy(sizeBytes = 3_486_040_064)

    @Test
    fun `a transfer shows the saved part of the file and a stop button`() {
        val foregroundInfo = foregroundInfo(DownloadProgress.Transferring(savedBytes = 1_900_000_000))

        val notification = foregroundInfo.notification
        assertEquals(ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC, foregroundInfo.foregroundServiceType)
        assertEquals("Downloading Small model", notification.text(Notification.EXTRA_TITLE))
        assertEquals("1.9 of 3.5 GB", notification.text(Notification.EXTRA_TEXT))
        assertEquals(545, notification.extras.getInt(Notification.EXTRA_PROGRESS))
        assertEquals(1000, notification.extras.getInt(Notification.EXTRA_PROGRESS_MAX))
        assertFalse(notification.hasBarWithoutFixedPart())
        assertEquals("Stop", notification.actions.single().title.toString())
        assertEquals(stop, notification.actions.single().actionIntent)
    }

    @Test
    fun `saved bytes below a tenth of a GB are shown in MB`() {
        assertEquals("40 MB of 3.5 GB", textOfTransfer(savedBytes = 40_000_000))
    }

    @Test
    fun `a tenth of a GB is shown in GB`() {
        assertEquals("0.1 of 3.5 GB", textOfTransfer(savedBytes = 100_000_000))
    }

    @Test
    fun `the check shows a bar with no fixed part`() {
        val notification = foregroundInfo(DownloadProgress.Checking).notification

        assertEquals("Checking the file", notification.text(Notification.EXTRA_TEXT))
        assertTrue(notification.hasBarWithoutFixedPart())
    }

    @Test
    fun `the notification is in the channel for model downloads with low importance`() {
        val notification = foregroundInfo(DownloadProgress.Checking).notification

        val channel = context.getSystemService(NotificationManager::class.java)
            .getNotificationChannel(notification.channelId)
        assertEquals("Model downloads", channel.name.toString())
        assertEquals(NotificationManager.IMPORTANCE_LOW, channel.importance)
    }

    @Test
    fun `a tap opens the app like its icon`() {
        addLauncherActivity(context)

        assertOpensAppLikeItsIcon(context, foregroundInfo(DownloadProgress.Checking).notification.contentIntent)
    }

    @Test
    fun `a tap still opens the app after the icon changed`() {
        addLauncherActivity(context)
        val notification = foregroundInfo(DownloadProgress.Checking).notification

        switchLauncherEntry(context)

        assertOpensAppLikeItsIcon(context, notification.contentIntent)
    }

    private fun textOfTransfer(savedBytes: Long) =
        foregroundInfo(DownloadProgress.Transferring(savedBytes)).notification.text(Notification.EXTRA_TEXT)

    private fun foregroundInfo(progress: DownloadProgress) =
        DownloadNotification(context).foregroundInfo(model, progress, stop)

    private fun Notification.text(key: String) = extras.getCharSequence(key).toString()

    private fun Notification.hasBarWithoutFixedPart() = extras.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE)
}
