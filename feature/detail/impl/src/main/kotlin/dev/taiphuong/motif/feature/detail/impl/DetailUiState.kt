package dev.taiphuong.motif.feature.detail.impl

import dev.taiphuong.motif.domain.design.Design
import dev.taiphuong.motif.domain.design.Recipe

internal data class DetailUiState(
    val design: Design? = null,
    val recipe: Recipe? = null,
    val isLoading: Boolean = true,
)
