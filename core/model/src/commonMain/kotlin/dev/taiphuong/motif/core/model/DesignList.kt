package dev.taiphuong.motif.core.model

import kotlinx.serialization.Serializable

@Serializable
sealed interface DesignList {
    @Serializable
    data class Feed(val type: ComponentType?) : DesignList

    @Serializable
    data class Saved(val tag: String?) : DesignList

    @Serializable
    data class InCollection(val id: CollectionId) : DesignList

    @Serializable
    data object History : DesignList

    @Serializable
    data object OnlyThisOne : DesignList
}
