package dev.taiphuong.motif.domain.design.model

import dev.taiphuong.motif.core.model.DesignId

data class Design(
    val id: DesignId,
    val recipe: Recipe,
    val isSaved: Boolean = false,
    val collectionCount: Int = 0,
) {
    init {
        require(collectionCount >= 0) { "A design can't be in $collectionCount collections" }
    }

    val title: String get() = recipe.title
}
