package dev.taiphuong.motif.domain.generation

import dev.taiphuong.motif.domain.design.musicCard03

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
