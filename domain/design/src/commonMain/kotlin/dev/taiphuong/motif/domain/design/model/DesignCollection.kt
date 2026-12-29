package dev.taiphuong.motif.domain.design.model

import dev.taiphuong.motif.core.model.CollectionId

data class DesignCollection(val id: CollectionId, val name: String, val designCount: Int) {
    init {
        require(name.isNotBlank()) { "A collection needs a name" }
        require(designCount >= 0) { "A collection can't hold $designCount designs" }
    }
}
