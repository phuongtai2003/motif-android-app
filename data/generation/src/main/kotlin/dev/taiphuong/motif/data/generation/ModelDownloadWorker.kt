package dev.taiphuong.motif.data.generation

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dev.taiphuong.motif.domain.generation.DownloadFailure
import dev.taiphuong.motif.domain.generation.ModelInfo
import java.io.File
import java.io.IOException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

private const val MAX_RUNS_WITHOUT_PROGRESS_IN_A_ROW = 10

@HiltWorker
internal class ModelDownloadWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted parameters: WorkerParameters,
    private val catalog: ModelCatalog,
    private val files: ModelFiles,
    private val space: DownloadSpace,
    private val transfer: ModelTransfer,
    private val failures: DownloadFailures,
    private val runHistory: RunHistoryStore,
    private val notification: DownloadNotification,
) : CoroutineWorker(context, parameters) {

    private val isFirstRunOfJob get() = runAttemptCount == 0

    override suspend fun doWork(): Result {
        val info = requestedModel() ?: return Result.failure()
        if (isFirstRunOfJob) runHistory.startJob(info.id, files.partialBytes(info))
        return when (val ending = downloadModel(info)) {
            RunEnding.Installed -> Result.success()

            RunEnding.TryAgain -> Result.retry()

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

    private suspend fun downloadModel(info: ModelInfo): RunEnding {
        if (files.readyFile(info) != null) return RunEnding.Installed
        val savedBytes = files.partialBytes(info)
        val missingBytes = space.missingBytes(info, savedBytes)
        if (missingBytes > 0) return RunEnding.Failed(DownloadFailure.NoSpace(missingBytes))
        show(info, DownloadProgress.Transferring(savedBytes))
        val partialFile = files.partialFile(info) ?: return RunEnding.TryAgain
        return loadFile(info, partialFile)
    }

    private suspend fun loadFile(info: ModelInfo, partialFile: File): RunEnding {
        val madeProgress: Boolean
        val result = try {
            transferFile(info, partialFile)
        } finally {
            madeProgress = keepProgressEvenWhenStopped(info)
        }
        return when (result) {
            TransferResult.Complete -> checkFile(info, partialFile)
            TransferResult.Interrupted -> if (madeProgress) RunEnding.TryAgain else endRunWithoutProgress(info)
            TransferResult.Refused -> RunEnding.Failed(DownloadFailure.NoAccess)
            TransferResult.ServerError -> RunEnding.Failed(DownloadFailure.ServerError)
        }
    }

    private suspend fun transferFile(info: ModelInfo, partialFile: File): TransferResult =
        transfer.download(info, partialFile) { savedBytes -> show(info, DownloadProgress.Transferring(savedBytes)) }

    private suspend fun keepProgressEvenWhenStopped(info: ModelInfo): Boolean =
        withContext(NonCancellable) { runHistory.keepProgress(info.id, files.partialBytes(info)) }

    private suspend fun endRunWithoutProgress(info: ModelInfo): RunEnding {
        val runs = runHistory.addRunWithoutProgress(info.id)
        val mayTryAgain = runs != null && runs < MAX_RUNS_WITHOUT_PROGRESS_IN_A_ROW
        return if (mayTryAgain) RunEnding.TryAgain else RunEnding.Failed(DownloadFailure.ServerError)
    }

    private suspend fun checkFile(info: ModelInfo, partialFile: File): RunEnding {
        show(info, DownloadProgress.Checking)
        return try {
            if (partialFile.isIntactFileOf(info)) installFile(info) else discardFile(info)
        } catch (_: IOException) {
            RunEnding.TryAgain
        }
    }

    private fun installFile(info: ModelInfo): RunEnding =
        if (files.install(info)) RunEnding.Installed else RunEnding.TryAgain

    private fun discardFile(info: ModelInfo): RunEnding {
        files.deletePartial(info)
        return RunEnding.Failed(DownloadFailure.CheckFailed)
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

private sealed interface RunEnding {
    data object Installed : RunEnding
    data object TryAgain : RunEnding
    data class Failed(val reason: DownloadFailure) : RunEnding
}
