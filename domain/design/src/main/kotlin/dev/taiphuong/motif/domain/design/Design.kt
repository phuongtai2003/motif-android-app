package dev.taiphuong.motif.domain.design

import dev.taiphuong.motif.core.model.DesignId

data class Design(
    val id: DesignId,
    val recipe: Recipe,
    val isSaved: Boolean = false,
) {
    val title: String get() = recipe.title
}
