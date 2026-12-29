package dev.taiphuong.motif.domain.design.model

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PresetsTest {
    private val warmColors = mapOf(
        "bg" to TokenValue.Color("#FFF4EC"),
        "surface" to TokenValue.Color("#FFFFFF"),
        "primary" to TokenValue.Color("#C8452B"),
        "accent" to TokenValue.Color("#F2A541"),
        "text" to TokenValue.Color("#2B1712"),
    )

    private fun assertStyleRejected(token: String, range: TokenSpec) {
        val message = assertFailsWith<IllegalArgumentException> {
            StylePreset("brutalist", mapOf(token to range))
        }.message.orEmpty()
        assertContains(message, "brutalist")
        assertContains(message, token)
    }

    private fun assertPaletteRejected(token: String, colors: Map<String, TokenValue.Color>) {
        val message = assertFailsWith<IllegalArgumentException> { Palette(colors) }.message.orEmpty()
        assertContains(message, token)
    }

    @Test
    fun `a style with the values of the brief is created`() {
        val ranges = mapOf(
            "surfaceAlpha" to TokenSpec.Number(100, 100),
            "blur" to TokenSpec.Number(0, 0),
            "radius" to TokenSpec.Number(0, 2),
            "borderWidth" to TokenSpec.Number(3, 4),
            "space" to TokenSpec.Number(12, 24),
            "font" to TokenSpec.Option(listOf("mono", "sans")),
        )

        assertEquals(ranges, StylePreset("brutalist", ranges).ranges)
    }

    @Test
    fun `a tone with the colors of the brief is created`() {
        assertEquals(warmColors, TonePreset("warm", listOf(Palette(warmColors))).palettes.single().colors)
    }

    @Test
    fun `a range outside its shared token is rejected`() {
        assertStyleRejected("radius", TokenSpec.Number(0, 41))
        assertStyleRejected("space", TokenSpec.Number(7, 20))
    }

    @Test
    fun `a range with its low end above its high end is rejected`() {
        assertStyleRejected("radius", TokenSpec.Number(16, 4))
    }

    @Test
    fun `an option that the shared token lacks is rejected`() {
        assertStyleRejected("font", TokenSpec.Option(listOf("sans", "comic")))
    }

    @Test
    fun `a range without options is rejected`() {
        assertStyleRejected("font", TokenSpec.Option(emptyList()))
    }

    @Test
    fun `a range of the wrong kind is rejected`() {
        assertStyleRejected("font", TokenSpec.Number(0, 2))
        assertStyleRejected("radius", TokenSpec.Option(listOf("sans")))
        assertStyleRejected("bg", TokenSpec.Color)
    }

    @Test
    fun `a range for an unknown token is rejected`() {
        assertStyleRejected("glow", TokenSpec.Number(0, 2))
    }

    @Test
    fun `a palette without one of the five colors is rejected`() {
        warmColors.keys.forEach { assertPaletteRejected(it, warmColors - it) }
    }

    @Test
    fun `a palette with a sixth color is rejected`() {
        assertPaletteRejected("glow", warmColors + ("glow" to TokenValue.Color("#FFFFFF")))
    }

    @Test
    fun `a tone without a palette is rejected`() {
        val message = assertFailsWith<IllegalArgumentException> { TonePreset("warm", emptyList()) }.message.orEmpty()

        assertContains(message, "warm")
    }

    @Test
    fun `a blank name is rejected`() {
        assertFailsWith<IllegalArgumentException> { StylePreset(" ", emptyMap()) }
        assertFailsWith<IllegalArgumentException> { TonePreset(" ", listOf(Palette(warmColors))) }
    }

    @Test
    fun `presets without a style or without a tone are rejected`() {
        val style = StylePreset("brutalist", emptyMap())
        val tone = TonePreset("warm", listOf(Palette(warmColors)))

        assertFailsWith<IllegalArgumentException> { Presets(emptyList(), listOf(tone)) }
        assertFailsWith<IllegalArgumentException> { Presets(listOf(style), emptyList()) }
    }
}
