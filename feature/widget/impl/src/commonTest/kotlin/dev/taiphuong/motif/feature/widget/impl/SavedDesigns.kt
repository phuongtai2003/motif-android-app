package dev.taiphuong.motif.feature.widget.impl

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fixture.sampleBlocks
import dev.taiphuong.motif.domain.design.blocks.defaultTokens
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.widget.model.DayDesign

private val colorNames = listOf("bg", "surface", "primary", "accent", "text")

internal val savedDesigns: List<DayDesign> = listOf(
    savedDesign(7, "Night Train", "#1B1431", "#2A2148", "#C79BFF", "#F08A5D", "#F4EEFF"),
    savedDesign(6, "Biscuit Alert", "#DDF5E8", "#FFFFFF", "#6DBA9C", "#FFC9A3", "#21382E"),
    savedDesign(5, "Harbor Lift", "#DDF3F1", "#FFFFFF", "#2F8F8B", "#5B7FF0", "#0C2B2A"),
    savedDesign(4, "Ramen Timer", "#FFD8C2", "#FFF7F0", "#C2410C", "#E8587A", "#3A150A"),
    savedDesign(3, "Garden Chat", "#FBEFF5", "#FFFFFF", "#6F5FA8", "#F7B7C8", "#33293F"),
    savedDesign(2, "Beam Count", "#0E4467", "#195A83", "#6FD0F5", "#6C63E0", "#EFF9FF"),
    savedDesign(1, "Moon Sleep", "#3B1613", "#5A2620", "#FF8A4C", "#D93A3A", "#FFEFE2"),
)

private fun savedDesign(id: Long, title: String, vararg colors: String) = DayDesign(
    id = DesignId(id),
    recipe = sampleBlocks.first { it.title == title }.recipe.copy(
        tokens = defaultTokens + colorNames.zip(colors.map(TokenValue::Color)),
    ),
)
