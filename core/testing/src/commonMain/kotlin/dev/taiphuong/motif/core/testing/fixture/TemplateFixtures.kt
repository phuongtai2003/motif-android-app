package dev.taiphuong.motif.core.testing.fixture

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.model.Palette
import dev.taiphuong.motif.domain.design.model.Presets
import dev.taiphuong.motif.domain.design.model.SlotSpec
import dev.taiphuong.motif.domain.design.model.StylePreset
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TextTheme
import dev.taiphuong.motif.domain.design.model.ThemeTexts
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

val sampler01 = musicCard03.copy(
    id = "sampler_01",
    component = "sample card",
    slots = linkedMapOf(
        "title" to SlotSpec(maxLength = 24, default = "Weekend Plans"),
        "body" to SlotSpec(maxLength = 64, default = "Three friends and a ferry."),
        "action" to SlotSpec(maxLength = 16, default = "Count me in"),
    ),
    tokens = musicCard03.tokens + ("borderWidth" to TokenValue.Number(1)),
    prompt = "Design a sample card on a {bg} background.",
)

val ctaButton01 = musicCard03.copy(
    id = "cta_button_01",
    type = ComponentType.BUTTON,
    component = "call-to-action button pair",
    slots = linkedMapOf(
        "label" to SlotSpec(maxLength = 20, default = "Get started"),
        "secondary" to SlotSpec(maxLength = 20, default = "Maybe later"),
    ),
    tokens = musicCard03.tokens - "blur" + ("borderWidth" to TokenValue.Number(2)),
    prompt = "Design a pair of call-to-action buttons on a {bg} background.",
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
    "borderWidth" to numberWording("px", "a thin border ({value})"),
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

val variedPresets = Presets(
    styles = listOf(
        StylePreset("minimal", mapOf("radius" to TokenSpec.Number(4, 16), "space" to TokenSpec.Number(20, 32))),
        StylePreset("retro", mapOf("radius" to TokenSpec.Number(4, 12), "space" to TokenSpec.Number(12, 24))),
        StylePreset("playful", mapOf("radius" to TokenSpec.Number(24, 40), "space" to TokenSpec.Number(16, 28))),
    ),
    tones = listOf(
        toneWithBackgrounds("warm", "#FFF4EC", "#FFD8C2", "#FFE9A8"),
        toneWithBackgrounds("cool", "#EAF2F8", "#D6F1EC", "#C9DDF5"),
        toneWithBackgrounds("neon", "#E8FFF2", "#FFE3F6", "#F9FFD1"),
    ),
)

private fun toneWithBackgrounds(name: String, vararg backgrounds: String) = TonePreset(
    name = name,
    palettes = backgrounds.map { background ->
        Palette(samplePresets.tones.single().palettes.single().colors + ("bg" to TokenValue.Color(background)))
    },
)

val sampleThemeTexts = ThemeTexts(
    toneWords = mapOf(
        "warm" to listOf("Amber", "Ember", "Copper", "Saffron", "Sunlit", "Toasted"),
        "cool" to listOf("Arctic", "Breezy", "Glacial", "Misty", "Cobalt", "Frosted"),
        "neon" to listOf("Electric", "Laser", "Vivid", "Glowing", "Blazing", "Turbo"),
    ),
    themes = listOf(
        TextTheme(
            name = "music",
            words = listOf("Chorus", "Rhythm", "Encore", "Ballad", "Tempo", "Melody"),
            sets = textSets("Music", musicCard03, sampler01, ctaButton01),
        ),
        TextTheme(
            name = "travel",
            words = listOf("Harbor", "Compass", "Voyage", "Lagoon", "Passport", "Island"),
            sets = textSets("Travel", sampler01, ctaButton01),
        ),
        TextTheme(
            name = "food",
            words = listOf("Pepper", "Noodle", "Bakery", "Honey", "Picnic", "Olive"),
            sets = textSets("Food", sampler01, ctaButton01),
        ),
    ),
)

private fun textSets(theme: String, vararg templates: TemplateManifest) = templates.associate { template ->
    template.id to List(6) { index -> template.slots.keys.associateWith { slot -> "$theme $slot ${index + 1}" } }
}
