package dev.taiphuong.motif.core.ui

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue

private val cardRecipe = Recipe(
    template = "music_card_03",
    title = "music player card",
    slots = mapOf("title" to "Midnight Player", "subtitle" to "Low Tide Radio"),
    tokens = mapOf(
        "bg" to TokenValue.Color("#1B1740"),
        "surface" to TokenValue.Color("#FFFFFF"),
        "surfaceAlpha" to TokenValue.Number(14),
        "primary" to TokenValue.Color("#6C5CE7"),
        "accent" to TokenValue.Color("#FF8FB1"),
        "text" to TokenValue.Color("#FFFFFF"),
        "radius" to TokenValue.Number(28),
        "blur" to TokenValue.Number(24),
        "space" to TokenValue.Number(20),
        "font" to TokenValue.Option("sans"),
        "pressEase" to TokenValue.Option("spring"),
        "pressDuration" to TokenValue.Number(220),
    ),
    tags = listOf("calm"),
)

private val buttonRecipe = Recipe(
    template = "cta_button_01",
    title = "call-to-action button pair",
    slots = mapOf("label" to "Get started", "secondary" to "Maybe later"),
    tokens = mapOf(
        "bg" to TokenValue.Color("#FFF4EC"),
        "surface" to TokenValue.Color("#FFFFFF"),
        "surfaceAlpha" to TokenValue.Number(100),
        "primary" to TokenValue.Color("#C8452B"),
        "accent" to TokenValue.Color("#F2A541"),
        "text" to TokenValue.Color("#2B1712"),
        "radius" to TokenValue.Number(28),
        "space" to TokenValue.Number(16),
        "borderWidth" to TokenValue.Number(2),
        "font" to TokenValue.Option("sans"),
        "pressEase" to TokenValue.Option("smooth"),
        "pressDuration" to TokenValue.Number(180),
    ),
    tags = listOf("warm"),
)

val previewDesigns: List<DesignCell> = listOf(
    DesignCell(DesignId(1), "Tidal Glass", ComponentType.CARD, cardRecipe, isSaved = true, collectionCount = 1),
    DesignCell(DesignId(2), "Lemon Press", ComponentType.BUTTON, buttonRecipe, isSaved = false, collectionCount = 0),
    DesignCell(
        id = DesignId(3),
        title = "Rising Tide",
        type = ComponentType.CARD,
        recipe = cardRecipe.copy(tokens = cardRecipe.tokens + ("bg" to TokenValue.Color("#0E2A33"))),
        isSaved = false,
        collectionCount = 0,
    ),
    DesignCell(
        id = DesignId(4),
        title = "Sunday Market",
        type = ComponentType.BUTTON,
        recipe = buttonRecipe.copy(tokens = buttonRecipe.tokens + ("primary" to TokenValue.Color("#2FA8A0"))),
        isSaved = false,
        collectionCount = 0,
    ),
)
