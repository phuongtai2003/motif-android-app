package dev.taiphuong.motif.feature.library.impl.addtocollection

import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.domain.design.CollectionWriteResult
import dev.taiphuong.motif.domain.design.DesignCollection

internal data class AddToCollectionUiState(
    val collections: List<DesignCollection> = emptyList(),
    val collectionsOfDesign: Set<CollectionId> = emptySet(),
    val isLoading: Boolean = true,
    val isNamingCollection: Boolean = false,
    val lastCreateResult: CollectionWriteResult? = null,
)
