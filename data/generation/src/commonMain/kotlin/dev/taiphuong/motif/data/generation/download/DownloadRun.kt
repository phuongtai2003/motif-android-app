package dev.taiphuong.motif.data.generation.download

import dev.taiphuong.motif.data.generation.storage.ModelFiles
import dev.taiphuong.motif.data.generation.storage.RunHistoryStore
import dev.taiphuong.motif.domain.generation.model.ModelInfo
import dev.taiphuong.motif.domain.generation.repository.DownloadFailure
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okio.IOException
import okio.Path

private const val MAX_RUNS_WITHOUT_PROGRESS_IN_A_ROW = 10
private const val MAX_LOADS_OF_THE_FILE = 3

internal sealed interface DownloadProgress {
    data class Transferring(val savedBytes: Long) : DownloadProgress
    data object Checking : DownloadProgress
}

internal sealed interface RunEnding {
    data object Installed : RunEnding
    data object TryAgain : RunEnding
    data object NoNetwork : RunEnding
    data class Failed(val reason: DownloadFailure) : RunEnding
}

internal class DownloadRun(
    private val files: ModelFiles,
    private val space: DownloadSpace,
    private val transfer: ModelTransfer,
    private val runHistory: RunHistoryStore,
) {
    suspend fun run(
        info: ModelInfo,
        isFirstRunOfJob: Boolean,
        show: suspend (DownloadProgress) -> Unit,
    ): RunEnding = try {
        loadUnlessInstalled(info, isFirstRunOfJob, show)
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        currentCoroutineContext().ensureActive()
        RunEnding.Failed(DownloadFailure.Other)
    }

    private suspend fun loadUnlessInstalled(
        info: ModelInfo,
        isFirstRunOfJob: Boolean,
        show: suspend (DownloadProgress) -> Unit,
    ): RunEnding {
        if (isFirstRunOfJob) runHistory.startJob(info.id, files.partialBytes(info))
        if (files.readyFile(info) != null) return RunEnding.Installed
        val savedBytes = files.partialBytes(info)
        val missingBytes = space.missingBytes(info, savedBytes)
        if (missingBytes > 0) return RunEnding.Failed(DownloadFailure.NoSpace(missingBytes))
        show(DownloadProgress.Transferring(savedBytes))
        return loadFile(info, files.partialFile(info), show)
    }

    private suspend fun loadFile(
        info: ModelInfo,
        partialFile: Path,
        show: suspend (DownloadProgress) -> Unit,
    ): RunEnding {
        if (hasLoadedTooMuch(info)) return RunEnding.Failed(DownloadFailure.Other)
        val listener = RunListener(show)
        val madeProgress: Boolean
        val result = try {
            transfer.download(info, partialFile, listener)
        } finally {
            madeProgress = keepHistoryEvenWhenStopped(info, listener.receivedBytes)
        }
        return when (result) {
            TransferResult.Complete -> checkFile(info, partialFile, show)

            TransferResult.Interrupted -> when {
                hasLoadedTooMuch(info) -> RunEnding.Failed(DownloadFailure.Other)
                madeProgress -> RunEnding.TryAgain
                else -> endRunWithoutProgress(info)
            }

            TransferResult.NoNetwork -> RunEnding.NoNetwork

            TransferResult.Refused -> RunEnding.Failed(DownloadFailure.NoAccess)

            TransferResult.ServerError -> RunEnding.Failed(DownloadFailure.Other)
        }
    }

    private suspend fun keepHistoryEvenWhenStopped(info: ModelInfo, receivedBytes: Long): Boolean =
        withContext(NonCancellable) {
            runHistory.addLoadedBytes(info.id, receivedBytes)
            runHistory.keepProgress(info.id, files.partialBytes(info))
        }

    private suspend fun hasLoadedTooMuch(info: ModelInfo): Boolean =
        runHistory.loadedBytes(info.id) > MAX_LOADS_OF_THE_FILE * info.sizeBytes

    private suspend fun endRunWithoutProgress(info: ModelInfo): RunEnding {
        val runs = runHistory.addRunWithoutProgress(info.id)
        val mayTryAgain = runs != null && runs < MAX_RUNS_WITHOUT_PROGRESS_IN_A_ROW
        return if (mayTryAgain) RunEnding.TryAgain else RunEnding.Failed(DownloadFailure.Other)
    }

    private suspend fun checkFile(
        info: ModelInfo,
        partialFile: Path,
        show: suspend (DownloadProgress) -> Unit,
    ): RunEnding {
        show(DownloadProgress.Checking)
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
}

private class RunListener(private val show: suspend (DownloadProgress) -> Unit) : TransferListener {
    var receivedBytes = 0L
        private set

    override suspend fun onProgress(savedBytes: Long) = show(DownloadProgress.Transferring(savedBytes))

    override fun onReceived(newBytes: Int) {
        receivedBytes += newBytes
    }
}
