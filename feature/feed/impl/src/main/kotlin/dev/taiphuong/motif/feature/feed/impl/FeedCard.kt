package dev.taiphuong.motif.feature.feed.impl

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.ComponentType
import dev.taiphuong.motif.domain.design.Recipe

internal data class FeedCard(
    val id: DesignId,
    val title: String,
    val type: ComponentType,
    val recipe: Recipe,
)
