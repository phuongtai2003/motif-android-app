package dev.taiphuong.motif.feature.settings.impl.aimodels

import dev.taiphuong.motif.domain.generation.model.ModelId
import dev.taiphuong.motif.domain.generation.model.ModelInfo
import dev.taiphuong.motif.domain.generation.repository.ModelItem

internal data class AiModelsUiState(
    val isLoading: Boolean = true,
    val models: List<ModelItem> = emptyList(),
    val deleteQuestion: ModelId? = null,
    val memoryQuestion: MemoryQuestion? = null,
    val showsPickFailure: Boolean = false,
) {
    fun findModel(id: ModelId): ModelItem? = models.find { it.info.id == id }

    fun canStartDownload(id: ModelId): Boolean = models.none { it.info.id != id && it.state.isBusy() }
}

internal data class MemoryQuestion(val model: ModelInfo, val phoneMemoryGb: Int)

internal sealed interface AiModelsAction {
    data class Download(val id: ModelId) : AiModelsAction

    data class Stop(val id: ModelId) : AiModelsAction

    data class Use(val id: ModelId) : AiModelsAction

    data class AskToDelete(val id: ModelId) : AiModelsAction

    data object ConfirmDelete : AiModelsAction

    data object DismissDelete : AiModelsAction

    data object ConfirmMemoryWarning : AiModelsAction

    data object DismissMemoryWarning : AiModelsAction

    data object DismissPickFailure : AiModelsAction
}
