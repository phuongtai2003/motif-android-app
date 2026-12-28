package dev.taiphuong.motif.feature.detail.impl.component.color

import kotlin.test.assertEquals
import org.junit.Test

class ColorMathTest {
    @Test
    fun `known colors give their hue, saturation and brightness`() {
        assertHsv(Hsv(0f, 1f, 1f), "#FF0000")
        assertHsv(Hsv(120f, 1f, 1f), "#00FF00")
        assertHsv(Hsv(240f, 1f, 1f), "#0000FF")
        assertHsv(Hsv(0f, 0f, 1f), "#FFFFFF")
        assertHsv(Hsv(0f, 0f, 0f), "#000000")
        assertHsv(Hsv(0f, 0f, 0.502f), "#808080")
        assertHsv(Hsv(246.9f, 0.602f, 0.906f), "#6C5CE7")
        assertHsv(Hsv(329.9f, 1f, 1f), "#FF0080")
    }

    @Test
    fun `a color with lower case letters gives the same values`() {
        assertEquals(hexToHsv("#6C5CE7"), hexToHsv("#6c5ce7"))
    }

    @Test
    fun `a hue of 360 is the same red as a hue of 0`() {
        assertEquals("#FF0000", hsvToHex(Hsv(360f, 1f, 1f)))
    }

    @Test
    fun `4096 colors come back as they were`() {
        val levels = 0..255 step 17
        val colors = levels.flatMap { r -> levels.flatMap { g -> levels.map { b -> "#%02X%02X%02X".format(r, g, b) } } }

        assertEquals(4096, colors.size)
        colors.forEach { assertEquals(it, hsvToHex(hexToHsv(it))) }
    }

    private fun assertHsv(expected: Hsv, hex: String) {
        val actual = hexToHsv(hex)
        assertEquals(expected.hue, actual.hue, absoluteTolerance = 0.1f, "hue of $hex")
        assertEquals(expected.saturation, actual.saturation, absoluteTolerance = 0.001f, "saturation of $hex")
        assertEquals(expected.brightness, actual.brightness, absoluteTolerance = 0.001f, "brightness of $hex")
    }
}
