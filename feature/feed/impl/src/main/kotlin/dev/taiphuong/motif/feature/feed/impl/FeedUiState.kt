package dev.taiphuong.motif.feature.feed.impl

import dev.taiphuong.motif.domain.design.Design

internal data class FeedUiState(
    val designs: List<Design> = emptyList(),
    val isLoading: Boolean = true,
)
