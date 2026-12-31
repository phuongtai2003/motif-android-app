package dev.taiphuong.motif.domain.generation.loadmore

import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.RestReason

const val DESIGNS_LEFT_FOR_NEXT_PAGE = 10

sealed interface LoadMoreState {
    data object Ready : LoadMoreState
    data class Working(val readyDesigns: Int) : LoadMoreState
    data object Paused : LoadMoreState
    data class Done(val mixedBecause: RestReason?) : LoadMoreState
    data class Failed(val reason: FailureReason) : LoadMoreState
    data object NotStored : LoadMoreState
}

val LoadMoreState.startsByItself: Boolean
    get() = this == LoadMoreState.Ready || this == LoadMoreState.Done(mixedBecause = null)
