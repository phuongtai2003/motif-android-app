package dev.taiphuong.motif.feature.library.impl.collection

import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.domain.design.repository.CollectionWriteResult

internal data class CollectionUiState(
    val name: String = "",
    val cells: List<DesignCell> = emptyList(),
    val isLoading: Boolean = true,
    val isRenaming: Boolean = false,
    val lastRenameResult: CollectionWriteResult? = null,
)

internal sealed interface CollectionIntent {
    data class SetSaved(val id: DesignId, val isSaved: Boolean) : CollectionIntent

    data class RemoveDesign(val id: DesignId) : CollectionIntent

    data object StartRename : CollectionIntent

    data class Rename(val typedName: String) : CollectionIntent

    data object DismissRename : CollectionIntent

    data object Delete : CollectionIntent

    data class OpenDesign(val id: DesignId) : CollectionIntent

    data class AddToCollection(val id: DesignId) : CollectionIntent

    data object GoBack : CollectionIntent
}

internal sealed interface CollectionEffect {
    data class ShowDetail(val id: DesignId) : CollectionEffect

    data class Navigate(val key: NavKey) : CollectionEffect

    data class ShowMessage(val message: CollectionMessage) : CollectionEffect

    data object GoBack : CollectionEffect
}

internal enum class CollectionMessage { COULD_NOT_DELETE, COULD_NOT_REMOVE }
