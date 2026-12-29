package dev.taiphuong.motif.core.testing.fixture

import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.design.model.Palette
import dev.taiphuong.motif.domain.design.model.Presets
import dev.taiphuong.motif.domain.design.model.SlotSpec
import dev.taiphuong.motif.domain.design.model.StylePreset
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenPhrase
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.TokenWording
import dev.taiphuong.motif.domain.design.model.TonePreset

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

private val colorWording = TokenWording(unit = "", phrases = listOf(TokenPhrase("{name} ({value})")))

private fun numberWording(unit: String, text: String) = TokenWording(unit, listOf(TokenPhrase(text, max = 600)))

private fun optionWording(vararg texts: Pair<String, String>) =
    TokenWording(unit = "", phrases = texts.map { (option, text) -> TokenPhrase(text, option = option) })

val sampleTokenWording: Map<String, TokenWording> = mapOf(
    "bg" to colorWording,
    "surface" to colorWording,
    "surfaceAlpha" to numberWording("%", "mostly see-through ({value} opacity)"),
    "primary" to colorWording,
    "accent" to colorWording,
    "text" to colorWording,
    "radius" to numberWording("px", "very rounded corners ({value})"),
    "blur" to numberWording("px", "a strong background blur ({value})"),
    "space" to numberWording("px", "comfortable padding ({value})"),
    "font" to optionWording(
        "sans" to "a clean sans-serif font",
        "serif" to "an elegant serif font",
        "mono" to "a monospace font",
    ),
    "pressEase" to optionWording(
        "spring" to "a springy press animation",
        "smooth" to "a smooth press animation ({pressDuration})",
        "linear" to "a plain, linear press animation ({pressDuration})",
    ),
    "pressDuration" to numberWording("ms", "{value}"),
)

private fun fixedNumber(value: Int) = TokenSpec.Number(min = value, max = value)

val samplePresets = Presets(
    styles = listOf(
        StylePreset(
            name = "brutalist",
            ranges = mapOf(
                "surfaceAlpha" to fixedNumber(100),
                "blur" to fixedNumber(0),
                "radius" to fixedNumber(2),
                "borderWidth" to fixedNumber(4),
                "space" to fixedNumber(12),
                "font" to TokenSpec.Option(listOf("mono")),
            ),
        ),
    ),
    tones = listOf(
        TonePreset(
            name = "warm",
            palettes = listOf(
                Palette(
                    mapOf(
                        "bg" to TokenValue.Color("#FFF4EC"),
                        "surface" to TokenValue.Color("#FFFFFF"),
                        "primary" to TokenValue.Color("#C8452B"),
                        "accent" to TokenValue.Color("#F2A541"),
                        "text" to TokenValue.Color("#2B1712"),
                    ),
                ),
            ),
        ),
    ),
)
