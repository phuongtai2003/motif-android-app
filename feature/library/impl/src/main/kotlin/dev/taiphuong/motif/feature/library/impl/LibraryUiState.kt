package dev.taiphuong.motif.feature.library.impl

import dev.taiphuong.motif.core.ui.DesignCell

internal data class LibraryUiState(
    val cells: List<DesignCell> = emptyList(),
    val isLoading: Boolean = true,
)
