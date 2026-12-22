package dev.taiphuong.motif.domain.generation

import dev.taiphuong.motif.domain.design.SlotSpec
import dev.taiphuong.motif.domain.design.TemplateManifest
import dev.taiphuong.motif.domain.design.TokenValue

val musicCard03 = TemplateManifest(
    id = "music_card_03",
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
)

const val BENCHMARK_CASE_COUNT = 10
const val BENCHMARK_BATCH_SIZE = 5

val benchmarkCases: List<GenerationRequest> = listOf(
    "ocean at dusk" to ("glassmorphism" to "cool"),
    "late night radio" to ("futuristic" to "midnight"),
    "autumn forest walk" to ("editorial" to "earthy"),
    "summer rooftop party" to ("playful" to "warm"),
    "rainy city cafe" to ("minimal" to "mono"),
    "cherry blossom morning" to ("glassmorphism" to "pastel"),
    "arcade after hours" to ("retro" to "neon"),
    "desert road trip" to ("brutalist" to "warm"),
    "northern lights" to ("futuristic" to "cool"),
    "vinyl record shop" to ("retro" to "earthy"),
).map { (theme, styleAndTone) ->
    GenerationRequest(
        component = musicCard03.component,
        styles = listOf(styleAndTone.first),
        theme = theme,
        tone = styleAndTone.second,
    )
}
