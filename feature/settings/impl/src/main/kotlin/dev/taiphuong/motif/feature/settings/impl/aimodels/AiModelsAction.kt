package dev.taiphuong.motif.feature.settings.impl.aimodels

import dev.taiphuong.motif.domain.generation.ModelId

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
