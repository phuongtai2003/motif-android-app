package dev.taiphuong.motif.feature.feed.impl

internal data class FeedUiState(
    val cards: List<FeedCard> = emptyList(),
    val isLoading: Boolean = true,
)
