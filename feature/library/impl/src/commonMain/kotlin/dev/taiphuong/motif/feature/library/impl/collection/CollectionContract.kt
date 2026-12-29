package dev.taiphuong.motif.feature.library.impl.collection

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.domain.design.repository.CollectionWriteResult

internal data class CollectionUiState(
    val name: String = "",
    val cells: List<DesignCell> = emptyList(),
    val isLoading: Boolean = true,
    val isGone: Boolean = false,
    val isRenaming: Boolean = false,
    val lastRenameResult: CollectionWriteResult? = null,
    val message: CollectionMessage? = null,
)

internal sealed interface CollectionAction {
    data class SetSaved(val id: DesignId, val isSaved: Boolean) : CollectionAction

    data class RemoveDesign(val id: DesignId) : CollectionAction

    data object StartRename : CollectionAction

    data class Rename(val typedName: String) : CollectionAction

    data object DismissRename : CollectionAction

    data object Delete : CollectionAction

    data object DismissMessage : CollectionAction
}

internal enum class CollectionMessage { COULD_NOT_DELETE, COULD_NOT_REMOVE }
