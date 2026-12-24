package dev.taiphuong.motif.data.generation

import android.R as AndroidR
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.ServiceInfo
import android.graphics.drawable.Icon
import androidx.work.ForegroundInfo
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.taiphuong.motif.domain.generation.ModelInfo
import javax.inject.Inject

private const val CHANNEL_ID = "model_downloads"
private const val NOTIFICATION_ID = 1
private const val OPEN_APP_REQUEST = 0
private const val BAR_STEPS = 1000
private const val BYTES_PER_GB = 1_000_000_000.0
private const val BYTES_PER_MB = 1_000_000L
private const val SMALLEST_BYTES_IN_GB = 100_000_000L

internal class DownloadNotification @Inject constructor(@ApplicationContext private val context: Context) {
    fun foregroundInfo(info: ModelInfo, progress: DownloadProgress, stop: PendingIntent): ForegroundInfo {
        createChannel()
        val notification = Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(AndroidR.drawable.stat_sys_download)
            .setContentTitle(context.getString(R.string.download_title, info.name))
            .setContentIntent(openAppIntent())
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .addAction(stopAction(stop))
            .showProgress(info, progress)
            .build()
        return ForegroundInfo(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
    }

    private fun createChannel() {
        val name = context.getString(R.string.download_channel)
        val channel = NotificationChannel(CHANNEL_ID, name, NotificationManager.IMPORTANCE_LOW)
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun openAppIntent(): PendingIntent? =
        context.packageManager.getLaunchIntentForPackage(context.packageName)?.let { launchIntent ->
            PendingIntent.getActivity(context, OPEN_APP_REQUEST, launchIntent, PendingIntent.FLAG_IMMUTABLE)
        }

    private fun stopAction(stop: PendingIntent): Notification.Action {
        val noIcon: Icon? = null
        return Notification.Action.Builder(noIcon, context.getString(R.string.download_stop), stop).build()
    }

    private fun Notification.Builder.showProgress(info: ModelInfo, progress: DownloadProgress) = when (progress) {
        is DownloadProgress.Transferring ->
            setContentText(savedText(progress.savedBytes, info.sizeBytes))
                .setProgress(BAR_STEPS, barSteps(progress.savedBytes, info.sizeBytes), false)

        DownloadProgress.Checking ->
            setContentText(context.getString(R.string.download_checking))
                .setProgress(0, 0, true)
    }

    private fun savedText(savedBytes: Long, sizeBytes: Long): String {
        val sizeGb = sizeBytes / BYTES_PER_GB
        return if (savedBytes < SMALLEST_BYTES_IN_GB) {
            context.getString(R.string.download_saved_mb, savedBytes / BYTES_PER_MB, sizeGb)
        } else {
            context.getString(R.string.download_saved_gb, savedBytes / BYTES_PER_GB, sizeGb)
        }
    }

    private fun barSteps(savedBytes: Long, sizeBytes: Long): Int = (savedBytes * BAR_STEPS / sizeBytes).toInt()
}
