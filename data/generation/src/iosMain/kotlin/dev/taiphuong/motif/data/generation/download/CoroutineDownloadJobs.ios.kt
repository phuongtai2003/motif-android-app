package dev.taiphuong.motif.data.generation.download

import dev.taiphuong.motif.data.generation.repository.ModelCatalog
import dev.taiphuong.motif.domain.generation.model.ModelId
import dev.taiphuong.motif.domain.generation.model.ModelInfo
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private val SHORTEST_WAIT = 10.seconds

internal class CoroutineDownloadJobs(
    private val catalog: ModelCatalog,
    private val downloadRun: DownloadRun,
    private val failures: DownloadFailures,
    private val activeDownload: ActiveDownloadStore,
    private val scope: CoroutineScope,
) : DownloadJobs {
    private val lock = Mutex()
    private val coroutines = mutableMapOf<ModelId, Job>()
    private val states = MutableStateFlow(emptyMap<ModelId, DownloadJobState>())

    override suspend fun start(id: ModelId) = changeJobs {
        val info = findModel(id)
        if (info != null && !isRunning(id)) {
            activeDownload.remember(id)
            launchJob(info, isFirstRunOfJob = true)
        }
    }

    override suspend fun stop(id: ModelId) = changeJobs {
        activeDownload.forget(id)
        coroutines[id]?.cancelAndJoin()
        showIdle(id)
    }

    override suspend fun resumeCutOffDownloads() = changeJobs {
        val info = activeDownload.read()?.let(::findModel)
        if (info != null && !isRunning(info.id)) launchJob(info, isFirstRunOfJob = false)
    }

    override fun state(id: ModelId): Flow<DownloadJobState> =
        states.map { it[id] ?: DownloadJobState.Idle }.distinctUntilChanged()

    private suspend fun changeJobs(change: suspend () -> Unit) = withContext(NonCancellable) {
        lock.withLock { change() }
    }

    private fun findModel(id: ModelId): ModelInfo? = catalog.models.find { it.id == id }

    private fun isRunning(id: ModelId) = id in states.value

    private fun launchJob(info: ModelInfo, isFirstRunOfJob: Boolean) {
        show(info.id, DownloadJobState.Waiting)
        coroutines[info.id] = scope.launch {
            runAndReportFailure(info, isFirstRunOfJob)
            activeDownload.forget(info.id)
            showIdle(info.id)
        }
    }

    private suspend fun runAndReportFailure(info: ModelInfo, isFirstRunOfJob: Boolean) {
        try {
            val ending = runUntilDone(info, isFirstRunOfJob)
            if (ending is RunEnding.Failed) failures.report(info.id, ending.reason)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            return
        }
    }

    private suspend fun runUntilDone(info: ModelInfo, isFirstRunOfJob: Boolean): RunEnding {
        var ending = runUntilNetworkIsThere(info, isFirstRunOfJob)
        var waits = 0
        while (ending == RunEnding.TryAgain) {
            waits++
            waitBeforeNextRun(info.id, SHORTEST_WAIT * waits)
            ending = runUntilNetworkIsThere(info, isFirstRunOfJob = false)
        }
        return ending
    }

    private suspend fun runUntilNetworkIsThere(info: ModelInfo, isFirstRunOfJob: Boolean): RunEnding {
        var lastProgress: DownloadProgress? = null
        val showNewProgress: suspend (DownloadProgress) -> Unit = { progress ->
            if (progress != lastProgress) show(info.id, progress.toDownloadJobState())
            lastProgress = progress
        }
        var ending = downloadRun.run(info, isFirstRunOfJob, showNewProgress)
        while (ending == RunEnding.NoNetwork) {
            waitBeforeNextRun(info.id, SHORTEST_WAIT)
            ending = downloadRun.run(info, isFirstRunOfJob = false, showNewProgress)
        }
        return ending
    }

    private suspend fun waitBeforeNextRun(id: ModelId, wait: Duration) {
        show(id, DownloadJobState.Waiting)
        delay(wait)
    }

    private fun show(id: ModelId, state: DownloadJobState) = states.update { it + (id to state) }

    private fun showIdle(id: ModelId) = states.update { it - id }
}
