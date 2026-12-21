package dev.taiphuong.motif.domain.design

import dev.taiphuong.motif.core.model.DesignId

data class Design(
    val id: DesignId,
    val title: String,
) {
    init {
        require(title.isNotBlank()) { "A design needs a title." }
    }
}
