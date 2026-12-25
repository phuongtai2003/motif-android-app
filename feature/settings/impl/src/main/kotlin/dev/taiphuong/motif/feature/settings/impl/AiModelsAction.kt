package dev.taiphuong.motif.feature.settings.impl

import dev.taiphuong.motif.domain.generation.ModelId

internal sealed interface AiModelsAction {
    data class Download(val id: ModelId) : AiModelsAction

    data class Stop(val id: ModelId) : AiModelsAction

    data class Use(val id: ModelId) : AiModelsAction

    data object DismissPickFailure : AiModelsAction
}
