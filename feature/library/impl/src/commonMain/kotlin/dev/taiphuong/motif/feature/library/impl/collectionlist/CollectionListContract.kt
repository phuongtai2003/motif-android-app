package dev.taiphuong.motif.feature.library.impl.collectionlist

import dev.taiphuong.motif.domain.design.CollectionWriteResult
import dev.taiphuong.motif.domain.design.DesignCollection

internal data class CollectionListUiState(
    val collections: List<DesignCollection> = emptyList(),
    val isLoading: Boolean = true,
    val isNamingCollection: Boolean = false,
    val lastCreateResult: CollectionWriteResult? = null,
)
