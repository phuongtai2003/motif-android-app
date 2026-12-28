package dev.taiphuong.motif.feature.feed.impl

import dev.taiphuong.motif.core.ui.DesignCell

internal data class FeedUiState(
    val cells: List<DesignCell> = emptyList(),
    val isLoading: Boolean = true,
)
