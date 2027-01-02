package dev.taiphuong.motif.feature.library.impl.saved

import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.ui.DesignCell

internal data class LibraryUiState(
    val cells: List<DesignCell> = emptyList(),
    val tags: List<String> = emptyList(),
    val selectedTag: String? = null,
    val isLoading: Boolean = true,
    val showsDesignOfTheDay: Boolean = false,
)

internal sealed interface LibraryIntent {
    data class OpenDesign(val id: DesignId) : LibraryIntent

    data class SetSaved(val id: DesignId, val isSaved: Boolean) : LibraryIntent

    data class AddToCollection(val id: DesignId) : LibraryIntent

    data class SelectTag(val tag: String?) : LibraryIntent

    data class ShowView(val key: NavKey) : LibraryIntent

    data object OpenDesignOfTheDay : LibraryIntent
}

internal sealed interface LibraryEffect {
    data class ShowDetail(val id: DesignId) : LibraryEffect

    data class Navigate(val key: NavKey) : LibraryEffect

    data class ShowView(val key: NavKey) : LibraryEffect
}
