package dev.taiphuong.motif.feature.library.impl.collection

import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.domain.design.CollectionWriteResult

internal data class CollectionUiState(
    val name: String = "",
    val cells: List<DesignCell> = emptyList(),
    val isLoading: Boolean = true,
    val isGone: Boolean = false,
    val isRenaming: Boolean = false,
    val lastRenameResult: CollectionWriteResult? = null,
    val message: CollectionMessage? = null,
)
