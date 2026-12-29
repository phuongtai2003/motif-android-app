package dev.taiphuong.motif.data.generation.download

import dev.taiphuong.motif.domain.generation.model.ModelId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

internal class FakeDownloadJobs : DownloadJobs {
    val started = mutableListOf<ModelId>()
    private val states = MutableStateFlow(emptyMap<ModelId, DownloadJobState>())

    fun show(id: ModelId, state: DownloadJobState) = states.update { it + (id to state) }

    override suspend fun start(id: ModelId) {
        started += id
    }

    override suspend fun stop(id: ModelId) = Unit

    override suspend fun resumeCutOffDownloads() = Unit

    override fun state(id: ModelId): Flow<DownloadJobState> = states.map { it[id] ?: DownloadJobState.Idle }
}
