package dev.taiphuong.motif.feature.onboarding.impl

import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampler01
import dev.taiphuong.motif.domain.design.model.Palette
import dev.taiphuong.motif.domain.design.model.Presets
import dev.taiphuong.motif.domain.design.model.SlotSpec
import dev.taiphuong.motif.domain.design.model.StylePreset
import dev.taiphuong.motif.domain.design.model.TextTheme
import dev.taiphuong.motif.domain.design.model.ThemeTexts
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.TonePreset
import dev.taiphuong.motif.domain.taste.model.DesignMaterial

private val sampler = sampler01.copy(
    slots = linkedMapOf(
        "title" to SlotSpec(maxLength = 24, default = "Weekend Plans"),
        "body" to SlotSpec(maxLength = 64, default = "Three friends, two bikes and a ferry that leaves at nine."),
        "action" to SlotSpec(maxLength = 16, default = "Count me in"),
    ),
    tokens = linkedMapOf(
        "bg" to TokenValue.Color("#EEF1F6"),
        "surface" to TokenValue.Color("#FFFFFF"),
        "surfaceAlpha" to TokenValue.Number(70),
        "primary" to TokenValue.Color("#3D5AFE"),
        "accent" to TokenValue.Color("#FF7A59"),
        "text" to TokenValue.Color("#1B1F2A"),
        "radius" to TokenValue.Number(20),
        "blur" to TokenValue.Number(16),
        "space" to TokenValue.Number(20),
        "borderWidth" to TokenValue.Number(1),
        "font" to TokenValue.Option("sans"),
        "pressEase" to TokenValue.Option("spring"),
        "pressDuration" to TokenValue.Number(220),
    ),
)

private val musicTexts = listOf(
    mapOf(
        "title" to "Headphones On",
        "body" to "The bus is late. The bass line is right on time.",
        "action" to "Play it loud",
    ),
    mapOf(
        "title" to "Practice Makes Noise",
        "body" to "Same four chords since Monday. The neighbors know them by heart.",
        "action" to "Strum again",
    ),
    mapOf(
        "title" to "Scratched Record",
        "body" to "Somebody danced too close to the turntable. Worth it.",
        "action" to "Drop the needle",
    ),
    mapOf(
        "title" to "Karaoke at Nine",
        "body" to "One song, you promised. Three ballads later, here you are.",
        "action" to "Pass the mic",
    ),
    mapOf(
        "title" to "Shower Concert",
        "body" to "The audience is a rubber duck. It has heard worse.",
        "action" to "Start the encore",
    ),
    mapOf(
        "title" to "Road Trip Mixtape",
        "body" to "Forty songs for a two-hour drive. Someone will still skip.",
        "action" to "Add a song",
    ),
)

private val playerTexts = listOf(mapOf("title" to "Midnight Player", "subtitle" to "Low Tide Radio"))

private val styles = listOf(
    style("glassmorphism", 8..25, 16..32, 16..36, 0..1, 16..28, "sans"),
    style("minimal", 100..100, 0..0, 4..16, 0..1, 20..32, "sans"),
    style("brutalist", 100..100, 0..0, 0..2, 3..4, 12..24, "mono"),
    style("playful", 100..100, 0..0, 24..40, 0..3, 16..28, "sans"),
    style("editorial", 100..100, 0..0, 0..6, 0..1, 24..32, "serif"),
    style("retro", 100..100, 0..0, 4..12, 2..3, 12..24, "mono"),
    style("futuristic", 20..60, 8..24, 8..20, 1..1, 12..24, "sans"),
)

private val tones = listOf(
    tone(
        "warm",
        palette("#FFF4EC", "#FFFFFF", "#C8452B", "#F2A541", "#2B1712"),
        palette("#FFD8C2", "#FFF7F0", "#C2410C", "#E8587A", "#3A150A"),
        palette("#3B1613", "#5A2620", "#FF8A4C", "#D93A3A", "#FFEFE2"),
    ),
    tone(
        "cool",
        palette("#EAF2F8", "#FFFFFF", "#1F6FB2", "#3BB7B0", "#10222F"),
        palette("#D6F1EC", "#FFFFFF", "#0B7A75", "#5B7FF0", "#0C2B2A"),
        palette("#0E4467", "#195A83", "#6FD0F5", "#6C63E0", "#EFF9FF"),
    ),
    tone(
        "earthy",
        palette("#EFE8DC", "#FBF7EF", "#6B7A3A", "#B5653A", "#2A2418"),
        palette("#E3CDB6", "#F7EBDD", "#96472B", "#C98A2B", "#33201A"),
        palette("#2B3526", "#3E4A37", "#CDAA62", "#7F8F48", "#F3EEDF"),
    ),
    tone(
        "pastel",
        palette("#FBEFF5", "#FFFFFF", "#8E7CC3", "#F7B7C8", "#33293F"),
        palette("#DDF5E8", "#FFFFFF", "#6DBB9A", "#FFC9A3", "#21382E"),
        palette("#FFF6CC", "#FFFFFF", "#F29BB2", "#9CD3F0", "#43332C"),
    ),
    tone(
        "neon",
        palette("#0B0B14", "#16162A", "#39FF88", "#FF3DCB", "#F5F7FF"),
        palette("#14061F", "#280F3D", "#FF3D9A", "#2E6BFF", "#FDF2FF"),
        palette("#07151A", "#0F2A33", "#F2FF3D", "#FF6B1A", "#F2FEFF"),
    ),
    tone(
        "mono",
        palette("#F4F4F4", "#FFFFFF", "#1A1A1A", "#8A8A8A", "#111111"),
        palette("#141414", "#282828", "#F2F2F2", "#8C8C8C", "#F5F5F5"),
        palette("#BDBDBD", "#DCDCDC", "#333333", "#6B6B6B", "#141414"),
    ),
    tone(
        "midnight",
        palette("#14161F", "#1F2330", "#8FA3FF", "#D98BA0", "#EDEFF7"),
        palette("#1B1333", "#2C214D", "#C7A0FF", "#C2683A", "#F3EDFF"),
        palette("#0A1C24", "#15303B", "#5CC9BE", "#A9762F", "#E8F6F6"),
    ),
)

internal val pictureMaterial = DesignMaterial(
    templates = listOf(musicCard03, sampler),
    presets = Presets(styles, tones),
    texts = ThemeTexts(
        toneWords = tones.associate { it.name to listOf("Quiet") },
        themes = listOf(
            theme("music"),
            theme("travel"),
            theme("food"),
            theme("fitness"),
            theme("money"),
            theme("weather"),
            theme("nature"),
            theme("games"),
            theme("books"),
            theme("space"),
            theme("fashion"),
            theme("planning"),
        ),
    ),
)

private fun theme(name: String) =
    TextTheme(name, words = listOf("Song"), sets = mapOf(sampler.id to musicTexts, musicCard03.id to playerTexts))

private fun style(
    name: String,
    surfaceAlpha: IntRange,
    blur: IntRange,
    radius: IntRange,
    borderWidth: IntRange,
    space: IntRange,
    font: String,
) = StylePreset(
    name = name,
    ranges = mapOf(
        "surfaceAlpha" to surfaceAlpha.toSpec(),
        "blur" to blur.toSpec(),
        "radius" to radius.toSpec(),
        "borderWidth" to borderWidth.toSpec(),
        "space" to space.toSpec(),
        "font" to TokenSpec.Option(listOf(font)),
    ),
)

private fun IntRange.toSpec() = TokenSpec.Number(min = first, max = last)

private fun tone(name: String, vararg palettes: Palette) = TonePreset(name, palettes.toList())

private fun palette(bg: String, surface: String, primary: String, accent: String, text: String) = Palette(
    mapOf(
        "bg" to TokenValue.Color(bg),
        "surface" to TokenValue.Color(surface),
        "primary" to TokenValue.Color(primary),
        "accent" to TokenValue.Color(accent),
        "text" to TokenValue.Color(text),
    ),
)
