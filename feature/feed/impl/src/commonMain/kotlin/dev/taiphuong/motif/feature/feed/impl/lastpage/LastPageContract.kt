package dev.taiphuong.motif.feature.feed.impl.lastpage

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.generation.loadmore.LoadMoreState
import dev.taiphuong.motif.domain.generation.loadmore.startsByItself
import dev.taiphuong.motif.feature.feed.impl.MixState

internal data class LastPageUiState(
    val hasModel: Boolean = false,
    val canArrange: Boolean = false,
    val loadMore: LoadMoreState = LoadMoreState.Ready,
    val mix: MixState = MixState.READY,
) {
    val startsNextPageByItself: Boolean
        get() = hasModel && loadMore.startsByItself && mix != MixState.WORKING
    val isMoreOnTheWay: Boolean
        get() = hasModel && (loadMore is LoadMoreState.Working || loadMore.startsByItself)
}

internal sealed interface LastPageIntent {
    data class NearEnd(val lastDesign: DesignId) : LastPageIntent
    data object LoadMore : LastPageIntent
    data object CancelLoadMore : LastPageIntent
    data object QuickMix : LastPageIntent
}
