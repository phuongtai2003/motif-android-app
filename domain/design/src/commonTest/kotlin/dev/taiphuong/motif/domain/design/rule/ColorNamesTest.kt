package dev.taiphuong.motif.domain.design.rule

import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ColorNamesTest {
    @Test
    fun `known colors have their pinned names`() {
        val names = mapOf(
            "#6C5CE7" to "soft violet",
            "#FF8FB1" to "soft pink",
            "#2FA8A0" to "teal",
            "#1B1740" to "dark violet",
            "#39FF88" to "bright green",
            "#FFFFFF" to "white",
            "#F4F4F4" to "off-white",
            "#8A8A8A" to "gray",
            "#1A1A1A" to "charcoal",
            "#111111" to "black",
            "#EFE8DC" to "cream",
            "#2A2418" to "dark brown",
        )

        assertEquals(names, names.mapValues { (hex, _) -> colorName(hex) })
    }

    @Test
    fun `sample colors near a border read as a person sees them`() {
        val names = mapOf(
            "#D9D4CC" to "light gray",
            "#FFF5FF" to "white",
            "#FF5E3A" to "bright orange",
            "#FFD60A" to "bright yellow",
            "#2A2500" to "dark brown",
            "#E9F0E1" to "pale green",
            "#2F6B4F" to "deep green",
            "#0E2A33" to "dark blue",
            "#C0E0DE" to "pale teal",
        )

        assertEquals(names, names.mapValues { (hex, _) -> colorName(hex) })
    }

    @Test
    fun `the hue name changes at every hue border`() {
        val hues = listOf(
            0 to "red", 10 to "orange", 40 to "amber", 48 to "yellow", 65 to "lime", 85 to "green", 160 to "teal",
            180 to "cyan", 190 to "blue", 245 to "violet", 285 to "purple", 300 to "magenta", 330 to "pink",
            345 to "red",
        )

        hues.zipWithNext { (_, before), (border, after) ->
            assertEquals("bright $before", colorName(hex(border - 1.0, 1.0, 0.5)), "below $border")
            assertEquals("bright $after", colorName(hex(border + 1.0, 1.0, 0.5)), "above $border")
        }
        assertEquals("bright red", colorName(hex(359.0, 1.0, 0.5)))
        assertEquals("bright red", colorName(hex(0.0, 1.0, 0.5)))
    }

    @Test
    fun `the tone word changes at every lightness border`() {
        assertEquals("dark blue", colorName(hex(220.0, 0.5, 0.21)))
        assertEquals("deep blue", colorName(hex(220.0, 0.5, 0.23)))
        assertEquals("deep blue", colorName(hex(220.0, 0.5, 0.39)))
        assertEquals("blue", colorName(hex(220.0, 0.5, 0.41)))
        assertEquals("blue", colorName(hex(220.0, 0.5, 0.61)))
        assertEquals("soft blue", colorName(hex(220.0, 0.5, 0.63)))
        assertEquals("soft blue", colorName(hex(220.0, 0.5, 0.79)))
        assertEquals("pale blue", colorName(hex(220.0, 0.5, 0.81)))
    }

    @Test
    fun `a color of middle lightness is muted or bright by its saturation`() {
        assertEquals("muted blue", colorName(hex(220.0, 0.33, 0.5)))
        assertEquals("blue", colorName(hex(220.0, 0.37, 0.5)))
        assertEquals("blue", colorName(hex(220.0, 0.73, 0.5)))
        assertEquals("bright blue", colorName(hex(220.0, 0.77, 0.5)))
    }

    @Test
    fun `a gray is named by its lightness`() {
        val grays = listOf(
            0.0 to "black",
            0.08 to "charcoal",
            0.20 to "dark gray",
            0.40 to "gray",
            0.70 to "light gray",
            0.90 to "off-white",
            0.97 to "white",
        )

        grays.zipWithNext { (_, before), (border, after) ->
            assertEquals(before, colorName(hex(0.0, 0.0, border - 0.01)), "below $border")
            assertEquals(after, colorName(hex(0.0, 0.0, border + 0.01)), "above $border")
        }
    }

    @Test
    fun `a color with little saturation or almost black or white is neutral`() {
        assertEquals("gray", colorName(hex(220.0, 0.13, 0.5)))
        assertEquals("muted blue", colorName(hex(220.0, 0.17, 0.5)))
        assertEquals("black", colorName(hex(220.0, 1.0, 0.04)))
        assertEquals("dark blue", colorName(hex(220.0, 1.0, 0.06)))
        assertEquals("pale blue", colorName(hex(220.0, 1.0, 0.96)))
        assertEquals("white", colorName(hex(220.0, 1.0, 0.98)))
    }

    @Test
    fun `light warm colors are cream`() {
        assertEquals("pale orange", colorName(hex(14.0, 0.8, 0.92)))
        assertEquals("cream", colorName(hex(16.0, 0.8, 0.92)))
        assertEquals("cream", colorName(hex(64.0, 0.8, 0.92)))
        assertEquals("pale lime", colorName(hex(66.0, 0.8, 0.92)))
        assertEquals("pale orange", colorName(hex(30.0, 0.8, 0.87)))
        assertEquals("cream", colorName(hex(30.0, 0.8, 0.89)))
    }

    @Test
    fun `dark warm colors are brown`() {
        assertEquals("deep red", colorName(hex(4.0, 0.8, 0.3)))
        assertEquals("brown", colorName(hex(6.0, 0.8, 0.3)))
        assertEquals("brown", colorName(hex(54.0, 0.8, 0.3)))
        assertEquals("deep yellow", colorName(hex(56.0, 0.8, 0.3)))
        assertEquals("dark brown", colorName(hex(30.0, 0.8, 0.21)))
        assertEquals("brown", colorName(hex(30.0, 0.8, 0.23)))
        assertEquals("brown", colorName(hex(30.0, 0.6, 0.41)))
        assertEquals("orange", colorName(hex(30.0, 0.6, 0.43)))
    }

    @Test
    fun `every one of 4096 colors has a name of words`() {
        val words = Regex("[a-z-]+( [a-z]+)?")
        val levels = 0..255 step 17

        val names = levels.flatMap { r -> levels.flatMap { g -> levels.map { b -> colorName(hexOf(r, g, b)) } } }

        assertEquals(4096, names.size)
        names.forEach { assertTrue(words.matches(it), "\"$it\"") }
    }

    @Test
    fun `small letters give the same name and a text that is no color fails`() {
        assertEquals("soft violet", colorName("#6c5ce7"))
        assertContains(assertFailsWith<IllegalArgumentException> { colorName("violet") }.message.orEmpty(), "violet")
    }

    private fun hex(hue: Double, saturation: Double, lightness: Double): String {
        val chroma = (1 - abs(2 * lightness - 1)) * saturation
        val second = chroma * (1 - abs((hue / 60) % 2 - 1))
        val (r, g, b) = when ((hue / 60).toInt()) {
            0 -> listOf(chroma, second, 0.0)
            1 -> listOf(second, chroma, 0.0)
            2 -> listOf(0.0, chroma, second)
            3 -> listOf(0.0, second, chroma)
            4 -> listOf(second, 0.0, chroma)
            else -> listOf(chroma, 0.0, second)
        }.map { ((it + lightness - chroma / 2) * 255).roundToInt() }
        return hexOf(r, g, b)
    }

    private fun hexOf(r: Int, g: Int, b: Int) =
        "#" + listOf(r, g, b).joinToString("") { it.toString(16).padStart(2, '0').uppercase() }
}
