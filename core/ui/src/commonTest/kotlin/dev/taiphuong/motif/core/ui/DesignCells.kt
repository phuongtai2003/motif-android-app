package dev.taiphuong.motif.core.ui

import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.resolved

internal fun cardCell(id: Long, title: String, isSaved: Boolean = false): DesignCell {
    val design = sampleDesign(id, title)
    return DesignCell(
        design.id,
        title,
        ComponentType.CARD,
        design.recipe.resolved(musicCard03),
        isSaved,
        collectionCount = 0,
    )
}

internal fun buttonCell(id: Long, title: String): DesignCell {
    val card = cardCell(id, title)
    val recipe = card.recipe.copy(
        template = "cta_button_01",
        slots = mapOf("label" to "Squeeze the day", "secondary" to "Not thirsty"),
        tokens = card.recipe.tokens + mapOf(
            "bg" to TokenValue.Color("#FFFBE0"),
            "surface" to TokenValue.Color("#FFF3A3"),
            "surfaceAlpha" to TokenValue.Number(100),
            "primary" to TokenValue.Color("#FFD60A"),
            "text" to TokenValue.Color("#2A2500"),
        ),
    )
    return card.copy(type = ComponentType.BUTTON, recipe = recipe)
}
