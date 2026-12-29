package dev.taiphuong.motif.feature.feed.impl

import androidx.paging.PagingData
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.domain.design.model.ComponentType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

internal enum class MixState { READY, WORKING, ADDED, FAILED }

internal data class FeedUiState(
    val types: List<ComponentType> = emptyList(),
    val selectedType: ComponentType? = null,
    val cells: Flow<PagingData<DesignCell>> = emptyFlow(),
    val firstDesign: DesignId? = null,
    val firstHasNoCell: Boolean = false,
    val mix: MixState = MixState.READY,
) {
    val isLoading: Boolean get() = firstDesign == null && mix != MixState.FAILED
}
