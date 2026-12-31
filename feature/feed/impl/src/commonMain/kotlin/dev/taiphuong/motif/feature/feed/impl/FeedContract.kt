package dev.taiphuong.motif.feature.feed.impl

import androidx.navigation3.runtime.NavKey
import androidx.paging.PagingData
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.RestReason
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

internal enum class MixState { READY, WORKING, ADDED, FAILED }

internal sealed interface LoadMoreState {
    data object Ready : LoadMoreState
    data class Working(val readyDesigns: Int) : LoadMoreState
    data class Done(val mixedBecause: RestReason?) : LoadMoreState
    data class Failed(val reason: FailureReason) : LoadMoreState
    data object NotStored : LoadMoreState
}

internal data class FeedUiState(
    val types: List<ComponentType> = emptyList(),
    val selectedType: ComponentType? = null,
    val cells: Flow<PagingData<DesignCell>> = emptyFlow(),
    val ids: List<DesignId> = emptyList(),
    val firstDesign: DesignId? = null,
    val firstHasNoCell: Boolean = false,
    val mix: MixState = MixState.READY,
    val hasModel: Boolean = false,
    val loadMore: LoadMoreState = LoadMoreState.Ready,
    val feedNumber: Long? = null,
) {
    val isLoading: Boolean get() = (feedNumber == null || firstDesign == null) && mix != MixState.FAILED
}

internal sealed interface FeedIntent {
    data object Shown : FeedIntent
    data object Left : FeedIntent
    data class Seen(val id: DesignId) : FeedIntent
    data class OpenDesign(val id: DesignId) : FeedIntent
    data class SetSaved(val id: DesignId, val isSaved: Boolean) : FeedIntent
    data class AddToCollection(val id: DesignId) : FeedIntent
    data class NotForMe(val id: DesignId) : FeedIntent
    data class UndoNotForMe(val id: DesignId) : FeedIntent
    data class SelectType(val type: ComponentType?) : FeedIntent
    data object QuickMix : FeedIntent
    data object LoadMore : FeedIntent
    data object CancelLoadMore : FeedIntent
    data object StartAgain : FeedIntent
    data object OpenSettings : FeedIntent
}

internal sealed interface FeedEffect {
    data class ShowDetail(val id: DesignId) : FeedEffect
    data class Navigate(val key: NavKey) : FeedEffect
    data class OfferUndo(val id: DesignId, val hasUndoFailed: Boolean) : FeedEffect
    data object ShowHideFailure : FeedEffect
    data object ShowStartAgainFailure : FeedEffect
}
