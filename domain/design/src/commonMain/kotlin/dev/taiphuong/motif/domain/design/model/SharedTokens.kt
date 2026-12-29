package dev.taiphuong.motif.domain.design.model

val sharedTokens: Map<String, TokenSpec> = linkedMapOf(
    "bg" to TokenSpec.Color,
    "surface" to TokenSpec.Color,
    "primary" to TokenSpec.Color,
    "accent" to TokenSpec.Color,
    "text" to TokenSpec.Color,
    "surfaceAlpha" to TokenSpec.Number(min = 5, max = 100),
    "radius" to TokenSpec.Number(min = 0, max = 40),
    "blur" to TokenSpec.Number(min = 0, max = 32),
    "space" to TokenSpec.Number(min = 8, max = 32),
    "borderWidth" to TokenSpec.Number(min = 0, max = 4),
    "font" to TokenSpec.Option(listOf("sans", "serif", "mono")),
    "pressEase" to TokenSpec.Option(listOf("spring", "smooth", "linear")),
    "pressDuration" to TokenSpec.Number(min = 80, max = 600),
)
