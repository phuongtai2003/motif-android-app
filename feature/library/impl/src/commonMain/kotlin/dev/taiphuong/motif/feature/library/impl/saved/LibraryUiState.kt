package dev.taiphuong.motif.feature.library.impl.saved

import dev.taiphuong.motif.core.ui.DesignCell

internal data class LibraryUiState(
    val cells: List<DesignCell> = emptyList(),
    val tags: List<String> = emptyList(),
    val selectedTag: String? = null,
    val isLoading: Boolean = true,
)
