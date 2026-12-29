package dev.taiphuong.motif.feature.settings.impl.aimodels

import dev.taiphuong.motif.domain.generation.model.ModelId
import dev.taiphuong.motif.domain.generation.model.ModelInfo
import dev.taiphuong.motif.domain.generation.repository.ModelItem

internal data class AiModelsUiState(
    val isLoading: Boolean = true,
    val models: List<ModelItem> = emptyList(),
    val deleteQuestion: ModelId? = null,
    val memoryQuestion: MemoryQuestion? = null,
) {
    fun findModel(id: ModelId): ModelItem? = models.find { it.info.id == id }

    fun canStartDownload(id: ModelId): Boolean = models.none { it.info.id != id && it.state.isBusy() }
}

internal data class MemoryQuestion(val model: ModelInfo, val phoneMemoryGb: Int)

internal sealed interface AiModelsIntent {
    data class Download(val id: ModelId) : AiModelsIntent

    data class Stop(val id: ModelId) : AiModelsIntent

    data class Use(val id: ModelId) : AiModelsIntent

    data class AskToDelete(val id: ModelId) : AiModelsIntent

    data object ConfirmDelete : AiModelsIntent

    data object DismissDelete : AiModelsIntent

    data object ConfirmMemoryWarning : AiModelsIntent

    data object DismissMemoryWarning : AiModelsIntent

    data object GoBack : AiModelsIntent
}

internal sealed interface AiModelsEffect {
    data object ShowPickFailure : AiModelsEffect

    data object GoBack : AiModelsEffect
}
