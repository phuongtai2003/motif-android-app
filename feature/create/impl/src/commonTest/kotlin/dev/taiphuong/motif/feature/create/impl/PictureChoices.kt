package dev.taiphuong.motif.feature.create.impl

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.model.Palette
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.TonePreset

private val themes = listOf(
    "music",
    "travel",
    "food",
    "fitness",
    "money",
    "weather",
    "nature",
    "games",
    "books",
    "space",
    "fashion",
    "planning",
)

private val sample = checkNotNull(previewWishes.styleSample)

private val styleSamples = mapOf(
    "glassmorphism" to sample.styled(surfaceAlpha = 20, blur = 24, radius = 26, borderWidth = 1),
    "minimal" to sample,
    "brutalist" to sample.styled(radius = 0, borderWidth = 4, font = "mono"),
    "playful" to sample.styled(radius = 36, borderWidth = 2),
    "editorial" to sample.styled(radius = 0, font = "serif"),
    "retro" to sample.styled(radius = 8, borderWidth = 2, font = "mono"),
    "futuristic" to sample.styled(surfaceAlpha = 40, blur = 16, radius = 14, borderWidth = 1, font = "mono"),
)

private val tones = listOf(
    toneOf(
        "warm",
        paletteOf("#FFF4EC", "#FFFFFF", "#C8452B", "#F2A541", "#2B1712"),
        paletteOf("#FFD8C2", "#FFF7F0", "#C2410C", "#E8587A", "#3A150A"),
        paletteOf("#3B1613", "#5A2620", "#FF8A4C", "#D93A3A", "#FFEFE2"),
    ),
    toneOf(
        "cool",
        paletteOf("#EAF2F8", "#FFFFFF", "#1F6FB2", "#3BB7B0", "#10222F"),
        paletteOf("#D6F1EC", "#FFFFFF", "#0B7A75", "#5B7FF0", "#0C2B2A"),
        paletteOf("#0E4467", "#195A83", "#6FD0F5", "#6C63E0", "#EFF9FF"),
    ),
    toneOf(
        "earthy",
        paletteOf("#EFE8DC", "#FBF7EF", "#6B7A3A", "#B5653A", "#2A2418"),
        paletteOf("#E3CDB6", "#F7EBDD", "#96472B", "#C98A2B", "#33201A"),
        paletteOf("#2B3526", "#3E4A37", "#CDAA62", "#7F8F48", "#F3EEDF"),
    ),
    toneOf(
        "pastel",
        paletteOf("#FBEFF5", "#FFFFFF", "#8E7CC3", "#F7B7C8", "#33293F"),
        paletteOf("#DDF5E8", "#FFFFFF", "#6DBB9A", "#FFC9A3", "#21382E"),
        paletteOf("#FFF6CC", "#FFFFFF", "#F29BB2", "#9CD3F0", "#43332C"),
    ),
    toneOf(
        "neon",
        paletteOf("#0B0B14", "#16162A", "#39FF88", "#FF3DCB", "#F5F7FF"),
        paletteOf("#14061F", "#280F3D", "#FF3D9A", "#2E6BFF", "#FDF2FF"),
        paletteOf("#07151A", "#0F2A33", "#F2FF3D", "#FF6B1A", "#F2FEFF"),
    ),
    toneOf(
        "mono",
        paletteOf("#F4F4F4", "#FFFFFF", "#1A1A1A", "#8A8A8A", "#111111"),
        paletteOf("#141414", "#282828", "#F2F2F2", "#8C8C8C", "#F5F5F5"),
        paletteOf("#BDBDBD", "#DCDCDC", "#333333", "#6B6B6B", "#141414"),
    ),
    toneOf(
        "midnight",
        paletteOf("#14161F", "#1F2330", "#8FA3FF", "#D98BA0", "#EDEFF7"),
        paletteOf("#1B1333", "#2C214D", "#C7A0FF", "#C2683A", "#F3EDFF"),
        paletteOf("#0A1C24", "#15303B", "#5CC9BE", "#A9762F", "#E8F6F6"),
    ),
)

internal val allChoices = TileChoices(
    typesOfTemplates = listOf(ComponentType.CARD, ComponentType.BUTTON),
    themes = themes,
    styleSamples = styleSamples,
    tones = tones,
)

private fun toneOf(name: String, vararg palettes: Palette) = TonePreset(name, palettes.toList())

private fun Recipe.styled(
    surfaceAlpha: Int = 100,
    blur: Int = 0,
    radius: Int = 12,
    borderWidth: Int = 0,
    font: String = "sans",
): Recipe = copy(
    tokens = tokens + mapOf(
        "surfaceAlpha" to TokenValue.Number(surfaceAlpha),
        "blur" to TokenValue.Number(blur),
        "radius" to TokenValue.Number(radius),
        "borderWidth" to TokenValue.Number(borderWidth),
        "font" to TokenValue.Option(font),
    ),
)
