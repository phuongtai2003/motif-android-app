package dev.taiphuong.motif.feature.library.impl.collectionlist

import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.domain.design.model.DesignCollection
import dev.taiphuong.motif.domain.design.repository.CollectionWriteResult

internal data class CollectionListUiState(
    val collections: List<DesignCollection> = emptyList(),
    val isLoading: Boolean = true,
    val isNamingCollection: Boolean = false,
    val lastCreateResult: CollectionWriteResult? = null,
)

internal sealed interface CollectionListIntent {
    data class OpenCollection(val id: CollectionId) : CollectionListIntent

    data class ShowView(val key: NavKey) : CollectionListIntent

    data object StartNaming : CollectionListIntent

    data class Create(val typedName: String) : CollectionListIntent

    data object DismissNaming : CollectionListIntent
}

internal sealed interface CollectionListEffect {
    data class Navigate(val key: NavKey) : CollectionListEffect

    data class ShowView(val key: NavKey) : CollectionListEffect
}
