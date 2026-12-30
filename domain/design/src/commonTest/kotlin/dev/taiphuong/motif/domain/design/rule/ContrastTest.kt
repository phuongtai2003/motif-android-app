package dev.taiphuong.motif.domain.design.rule

import dev.taiphuong.motif.domain.design.model.TokenValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ContrastTest {
    @Test
    fun `black on white has the largest contrast`() {
        assertEquals(21.0, contrastRatio("#000000", "#FFFFFF"), absoluteTolerance = 0.01)
    }

    @Test
    fun `a color against itself has no contrast`() {
        assertEquals(1.0, contrastRatio("#6C5CE7", "#6C5CE7"), absoluteTolerance = 0.001)
    }

    @Test
    fun `a blend uses the alpha of the top color`() {
        assertEquals("#808080", blendColors("#FFFFFF", "#000000", 0.5))
        assertEquals("#1B1740", blendColors("#FFFFFF", "#1B1740", 0.0))
        assertEquals("#FFFFFF", blendColors("#FFFFFF", "#1B1740", 1.0))
    }

    @Test
    fun `dark backgrounds get near-white text and light backgrounds get near-black text`() {
        assertEquals(NEAR_WHITE, readableTextColor("#1B1740"))
        assertEquals(NEAR_BLACK, readableTextColor("#FFF4EC"))
    }

    @Test
    fun `the readable color reaches 4_5 to 1 on palette colors`() {
        listOf("#1F6FB2", "#F2A541", "#8E7CC3", "#39FF88").forEach { behind ->
            assertTrue(contrastRatio(readableTextColor(behind), behind) >= 4.5, behind)
        }
    }

    @Test
    fun `the strongest text color reaches 4_5 to 1 on every gray`() {
        (0..255).forEach { level ->
            val channel = level.toString(16).padStart(2, '0')
            val gray = "#$channel$channel$channel"

            assertTrue(contrastRatio(strongestTextColor(gray), gray) >= 4.5, gray)
        }
    }

    @Test
    fun `the color behind the text is the surface over the background at its opacity`() {
        val tokens = mapOf(
            "bg" to TokenValue.Color("#000000"),
            "surface" to TokenValue.Color("#FFFFFF"),
            "surfaceAlpha" to TokenValue.Number(50),
        )

        assertEquals("#808080", colorBehindText(tokens))
    }

    @Test
    fun `without a surface or its opacity the background is behind the text`() {
        val background = mapOf("bg" to TokenValue.Color("#1B1740"))

        assertEquals("#1B1740", colorBehindText(background))
        assertEquals("#1B1740", colorBehindText(background + ("surface" to TokenValue.Color("#FFFFFF"))))
    }

    @Test
    fun `without a background no color is behind the text`() {
        assertNull(colorBehindText(mapOf("surface" to TokenValue.Color("#FFFFFF"))))
    }
}
