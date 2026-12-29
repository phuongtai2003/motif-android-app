package dev.taiphuong.motif.data.generation.download

import dev.taiphuong.motif.domain.generation.model.ModelId
import dev.taiphuong.motif.domain.generation.repository.DownloadFailure
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class DownloadFailures {
    private val _byModel = MutableStateFlow(emptyMap<ModelId, DownloadFailure>())
    val byModel: StateFlow<Map<ModelId, DownloadFailure>> = _byModel.asStateFlow()

    fun report(id: ModelId, failure: DownloadFailure) = _byModel.update { it + (id to failure) }

    fun forget(id: ModelId) = _byModel.update { it - id }
}
