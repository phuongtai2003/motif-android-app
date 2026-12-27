package dev.taiphuong.motif.data.generation

import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkRequest
import androidx.work.await
import dev.taiphuong.motif.domain.generation.ModelId
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class WorkManagerDownloadJobs(private val workManager: Lazy<WorkManager>) : DownloadJobs {
    override suspend fun start(id: ModelId) {
        workManager.value.enqueueUniqueWork(id.value, ExistingWorkPolicy.KEEP, downloadRequest(id)).await()
    }

    override suspend fun stop(id: ModelId) {
        workManager.value.cancelUniqueWork(id.value).await()
    }

    override suspend fun resumeCutOffDownloads() = startWorkManagerToRescheduleCutOffDownloads()

    override fun state(id: ModelId): Flow<DownloadJobState> =
        workManager.value.getWorkInfosForUniqueWorkFlow(id.value).map { jobs ->
            jobs.firstOrNull()?.toDownloadJobState() ?: DownloadJobState.Idle
        }

    private fun startWorkManagerToRescheduleCutOffDownloads() {
        workManager.value
    }

    private fun downloadRequest(id: ModelId): OneTimeWorkRequest = OneTimeWorkRequestBuilder<ModelDownloadWorker>()
        .setInputData(id.toData())
        .setConstraints(Constraints(requiredNetworkType = NetworkType.UNMETERED))
        .setBackoffCriteria(BackoffPolicy.LINEAR, WorkRequest.MIN_BACKOFF_MILLIS, TimeUnit.MILLISECONDS)
        .build()
}

internal fun WorkInfo.toDownloadJobState(): DownloadJobState = when (state) {
    WorkInfo.State.ENQUEUED, WorkInfo.State.BLOCKED -> DownloadJobState.Waiting
    WorkInfo.State.RUNNING -> progress.toDownloadProgress().toDownloadJobState()
    WorkInfo.State.SUCCEEDED, WorkInfo.State.FAILED, WorkInfo.State.CANCELLED -> DownloadJobState.Idle
}

private fun DownloadProgress.toDownloadJobState(): DownloadJobState = when (this) {
    is DownloadProgress.Transferring -> DownloadJobState.Transferring(savedBytes)
    DownloadProgress.Checking -> DownloadJobState.Checking
}
