package dev.taiphuong.motif.core.testing

import dev.taiphuong.motif.domain.design.ComponentType
import dev.taiphuong.motif.domain.design.SlotSpec
import dev.taiphuong.motif.domain.design.TemplateManifest
import dev.taiphuong.motif.domain.design.TokenValue

val musicCard03 = TemplateManifest(
    id = "music_card_03",
    type = ComponentType.CARD,
    component = "music player card",
    styles = listOf("glassmorphism", "calm"),
    slots = linkedMapOf(
        "title" to SlotSpec(maxLength = 24, default = "Midnight Player"),
        "subtitle" to SlotSpec(maxLength = 32, default = "Low Tide Radio"),
    ),
    tokens = linkedMapOf(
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
    prompt = "Design a music player card. Put it on a {bg} background with a large {accent} circle behind the card. " +
        "The card surface is {surface}, {surfaceAlpha}, with {blur}, {radius} and {space}. " +
        "Use a gradient from {primary} to {accent} for the square album art. " +
        "Set the title and subtitle in {text} with {font}. Add a round {primary} play button with {pressEase}.",
    responsivePrompt = "Keep the card at most 320px wide and centered on larger screens.",
    vaguePrompt = "Design a nice modern music player card.",
)
