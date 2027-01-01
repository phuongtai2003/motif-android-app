package dev.taiphuong.motif.domain.generation.remix

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.model.Recipe

data class RemixRequest(
    val design: DesignId,
    val recipe: Recipe,
    val isChangedByHand: Boolean,
    val wish: String,
    val lockedTokens: Set<String>,
) {
    init {
        require(wish.isNotBlank()) { "A remix needs a wish." }
    }
}
