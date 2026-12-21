package dev.taiphuong.motif.feature.detail.impl

import dev.taiphuong.motif.domain.design.Design

internal data class DetailUiState(
    val design: Design? = null,
    val isLoading: Boolean = true,
)
