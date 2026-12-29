package dev.taiphuong.motif.data.generation

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import dev.taiphuong.motif.data.generation.download.DownloadFailures
import dev.taiphuong.motif.data.generation.download.DownloadNotification
import dev.taiphuong.motif.data.generation.download.DownloadProgress
import dev.taiphuong.motif.data.generation.download.DownloadRun
import dev.taiphuong.motif.data.generation.download.RunEnding
import dev.taiphuong.motif.data.generation.download.toData
import dev.taiphuong.motif.data.generation.download.toModelId
import dev.taiphuong.motif.data.generation.repository.ModelCatalog
import dev.taiphuong.motif.domain.generation.model.ModelInfo
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

internal class ModelDownloadWorker(
    context: Context,
    parameters: WorkerParameters,
    private val catalog: ModelCatalog,
    private val downloadRun: DownloadRun,
    private val failures: DownloadFailures,
    private val notification: DownloadNotification,
) : CoroutineWorker(context, parameters) {

    private val isFirstRunOfJob get() = runAttemptCount == 0

    override suspend fun doWork(): Result {
        val info = requestedModel() ?: return Result.failure()
        return when (val ending = downloadRun.run(info, isFirstRunOfJob) { show(info, it) }) {
            RunEnding.Installed -> Result.success()

            RunEnding.TryAgain, RunEnding.NoNetwork -> Result.retry()

            is RunEnding.Failed -> {
                failures.report(info.id, ending.reason)
                Result.failure()
            }
        }
    }

    private fun requestedModel(): ModelInfo? {
        val id = inputData.toModelId()
        return catalog.models.find { it.id == id }
    }

    private suspend fun show(info: ModelInfo, progress: DownloadProgress) {
        setProgress(progress.toData())
        showNotification(info, progress)
    }

    private suspend fun showNotification(info: ModelInfo, progress: DownloadProgress) {
        val stop = WorkManager.getInstance(applicationContext).createCancelPendingIntent(id)
        val foregroundInfo = notification.foregroundInfo(info, progress, stop)
        try {
            setForeground(foregroundInfo)
        } catch (_: IllegalStateException) {
            currentCoroutineContext().ensureActive()
        }
    }
}
