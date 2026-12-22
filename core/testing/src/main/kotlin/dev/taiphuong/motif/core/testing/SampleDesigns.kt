package dev.taiphuong.motif.core.testing

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.Design
import dev.taiphuong.motif.domain.design.Recipe
import dev.taiphuong.motif.domain.design.TokenValue
import dev.taiphuong.motif.domain.design.musicCard03

fun sampleDesign(id: Long, title: String): Design = Design(
    id = DesignId(id),
    recipe = Recipe(
        template = musicCard03.id,
        title = title,
        slots = mapOf("title" to "Slow Harbor", "subtitle" to "Evening Mix"),
        tokens = mapOf(
            "bg" to TokenValue.Color("#0E2A33"),
            "primary" to TokenValue.Color("#2FA8A0"),
            "accent" to TokenValue.Color("#F2C38B"),
            "radius" to TokenValue.Number(32),
        ),
        tags = listOf("calm"),
    ),
)
