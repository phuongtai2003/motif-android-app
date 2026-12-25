package dev.taiphuong.motif.feature.settings.impl

import dev.taiphuong.motif.domain.generation.ModelItem

internal data class AiModelsUiState(
    val isLoading: Boolean = true,
    val models: List<ModelItem> = emptyList(),
    val showsPickFailure: Boolean = false,
)
