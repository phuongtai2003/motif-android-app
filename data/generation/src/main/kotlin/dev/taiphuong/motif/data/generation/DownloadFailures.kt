package dev.taiphuong.motif.data.generation

import dev.taiphuong.motif.domain.generation.DownloadFailure
import dev.taiphuong.motif.domain.generation.ModelId
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Singleton
internal class DownloadFailures @Inject constructor() {
    private val _byModel = MutableStateFlow(emptyMap<ModelId, DownloadFailure>())
    val byModel: StateFlow<Map<ModelId, DownloadFailure>> = _byModel.asStateFlow()

    fun report(id: ModelId, failure: DownloadFailure) = _byModel.update { it + (id to failure) }

    fun forget(id: ModelId) = _byModel.update { it - id }
}
