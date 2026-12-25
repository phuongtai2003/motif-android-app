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
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

private const val FIRST_RUN_THAT_NEEDS_NEW_BYTES = 5

@HiltWorker
internal class ModelDownloadWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted parameters: WorkerParameters,
    private val catalog: ModelCatalog,
    private val files: ModelFiles,
    private val space: DownloadSpace,
    private val transfer: ModelTransfer,
    private val failures: DownloadFailures,
    private val notification: DownloadNotification,
) : CoroutineWorker(context, parameters) {

    override suspend fun doWork(): Result {
        val info = requestedModel() ?: return Result.failure()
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
        return when (loadFile(info, partialFile)) {
            TransferResult.Complete -> checkFile(info, partialFile)
            TransferResult.Interrupted -> endInterruptedRun(info, savedBytes)
            TransferResult.Refused -> RunEnding.Failed(DownloadFailure.NoAccess)
            TransferResult.ServerError -> RunEnding.Failed(DownloadFailure.ServerError)
        }
    }

    private suspend fun loadFile(info: ModelInfo, partialFile: File): TransferResult =
        transfer.download(info, partialFile) { savedBytes -> show(info, DownloadProgress.Transferring(savedBytes)) }

    private fun endInterruptedRun(info: ModelInfo, savedBytesBefore: Long): RunEnding {
        val run = runAttemptCount + 1
        val savedNewBytes = files.partialBytes(info) > savedBytesBefore
        return if (savedNewBytes || run < FIRST_RUN_THAT_NEEDS_NEW_BYTES) {
            RunEnding.TryAgain
        } else {
            RunEnding.Failed(DownloadFailure.ServerError)
        }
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
