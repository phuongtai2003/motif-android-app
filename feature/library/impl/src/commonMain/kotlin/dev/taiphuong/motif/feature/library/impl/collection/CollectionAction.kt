package dev.taiphuong.motif.feature.library.impl.collection

import dev.taiphuong.motif.core.model.DesignId

internal sealed interface CollectionAction {
    data class SetSaved(val id: DesignId, val isSaved: Boolean) : CollectionAction

    data class RemoveDesign(val id: DesignId) : CollectionAction

    data object StartRename : CollectionAction

    data class Rename(val typedName: String) : CollectionAction

    data object DismissRename : CollectionAction

    data object Delete : CollectionAction

    data object DismissMessage : CollectionAction
}
