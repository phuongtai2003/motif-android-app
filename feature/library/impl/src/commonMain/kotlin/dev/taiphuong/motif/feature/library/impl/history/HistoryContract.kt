package dev.taiphuong.motif.feature.library.impl.history

import androidx.navigation3.runtime.NavKey
import androidx.paging.PagingData
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.ui.DesignCell
import kotlinx.coroutines.flow.Flow

internal data class HistoryUiState(val cells: Flow<PagingData<DesignCell>>, val ids: List<DesignId> = emptyList())

internal sealed interface HistoryIntent {
    data class OpenDesign(val id: DesignId) : HistoryIntent

    data class SetSaved(val id: DesignId, val isSaved: Boolean) : HistoryIntent

    data class AddToCollection(val id: DesignId) : HistoryIntent

    data class ShowView(val key: NavKey) : HistoryIntent
}

internal sealed interface HistoryEffect {
    data class ShowDetail(val id: DesignId) : HistoryEffect

    data class Navigate(val key: NavKey) : HistoryEffect

    data class ShowView(val key: NavKey) : HistoryEffect
}
