package dev.taiphuong.motif.domain.design.model

import dev.taiphuong.motif.core.model.ComponentType

data class DesignWishes(
    val component: ComponentType? = null,
    val theme: String? = null,
    val styles: List<String> = emptyList(),
    val tone: String? = null,
)
