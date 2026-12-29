package dev.taiphuong.motif.feature.library.impl.collectionlist

import dev.taiphuong.motif.domain.design.model.DesignCollection
import dev.taiphuong.motif.domain.design.repository.CollectionWriteResult

internal data class CollectionListUiState(
    val collections: List<DesignCollection> = emptyList(),
    val isLoading: Boolean = true,
    val isNamingCollection: Boolean = false,
    val lastCreateResult: CollectionWriteResult? = null,
)
