package dev.taiphuong.motif.feature.feed.impl

import dev.taiphuong.motif.core.model.DesignId

internal data class FeedUiState(
    val firstDesign: DesignId? = null,
    val isLoading: Boolean = true,
)
