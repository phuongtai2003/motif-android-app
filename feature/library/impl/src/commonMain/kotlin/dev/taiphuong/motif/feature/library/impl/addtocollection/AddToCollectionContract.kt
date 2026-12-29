package dev.taiphuong.motif.feature.library.impl.addtocollection

import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.domain.design.model.DesignCollection
import dev.taiphuong.motif.domain.design.repository.CollectionWriteResult

internal data class AddToCollectionUiState(
    val collections: List<DesignCollection> = emptyList(),
    val collectionsOfDesign: Set<CollectionId> = emptySet(),
    val isLoading: Boolean = true,
    val isNamingCollection: Boolean = false,
    val lastCreateResult: CollectionWriteResult? = null,
)

internal sealed interface AddToCollectionIntent {
    data class SetInCollection(val id: CollectionId, val holdsDesign: Boolean) : AddToCollectionIntent

    data object StartNaming : AddToCollectionIntent

    data class Create(val typedName: String) : AddToCollectionIntent

    data object DismissNaming : AddToCollectionIntent
}
