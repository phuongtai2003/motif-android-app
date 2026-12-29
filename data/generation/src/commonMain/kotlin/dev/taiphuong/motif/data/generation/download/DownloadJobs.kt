package dev.taiphuong.motif.data.generation.download

import dev.taiphuong.motif.domain.generation.model.ModelId
import kotlinx.coroutines.flow.Flow

internal sealed interface DownloadJobState {
    data object Idle : DownloadJobState
    data object Waiting : DownloadJobState
    data class Transferring(val savedBytes: Long) : DownloadJobState
    data object Checking : DownloadJobState
}

internal interface DownloadJobs {
    suspend fun start(id: ModelId)
    suspend fun stop(id: ModelId)
    suspend fun resumeCutOffDownloads()
    fun state(id: ModelId): Flow<DownloadJobState>
}

internal fun DownloadProgress.toDownloadJobState(): DownloadJobState = when (this) {
    is DownloadProgress.Transferring -> DownloadJobState.Transferring(savedBytes)
    DownloadProgress.Checking -> DownloadJobState.Checking
}
