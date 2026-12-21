package dev.taiphuong.motif.domain.design

import kotlin.test.Test
import kotlin.test.assertEquals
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
}
