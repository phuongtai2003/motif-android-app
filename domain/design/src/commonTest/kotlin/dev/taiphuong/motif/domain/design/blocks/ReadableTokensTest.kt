package dev.taiphuong.motif.domain.design.blocks

import dev.taiphuong.motif.core.testing.fixture.sampler01
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.rule.colorBehindText
import dev.taiphuong.motif.domain.design.rule.contrastRatio
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class ReadableTokensTest {
    @Test
    fun `the text of 100 random color sets can be read on the page and on a panel`() {
        val random = Random(9)
        repeat(100) {
            val tokens = tokensOf(randomColor(random), randomColor(random), random.nextInt(5, 101), randomColor(random))

            val readable = readableTokens(tokens)

            assertTrue(lowestContrast(readable) >= 4.5, "$tokens became $readable")
            assertEquals(readable, readableTokens(readable))
            assertEquals(tokens - "text" - "surface", readable - "text" - "surface")
        }
    }

    @Test
    fun `readable colors stay as they are`() {
        val tokens = tokensOf(page = "#FFF4EC", panel = "#FFFFFF", opacity = 100, text = "#2B1712")

        assertEquals(tokens, readableTokens(tokens))
    }

    @Test
    fun `the panel moves toward the page only when no text can be read on both`() {
        val paleText = tokensOf(page = "#FFF4EC", panel = "#FFFFFF", opacity = 100, text = "#FFE0C0")
        val blackAndWhite = tokensOf(page = "#FFFFFF", panel = "#000000", opacity = 100, text = "#777777")

        assertEquals(paleText["surface"], readableTokens(paleText)["surface"])
        assertNotEquals(blackAndWhite["surface"], readableTokens(blackAndWhite)["surface"])
    }

    @Test
    fun `a primary that vanishes into the page or the panel moves toward the text and a visible one stays`() {
        val tokens = tokensOf(page = "#FFF4EC", panel = "#FFFFFF", opacity = 100, text = "#2B1712")
        val pale = tokens + ("primary" to TokenValue.Color("#FFE9D6"))
        val visible = tokens + ("primary" to TokenValue.Color("#C8452B"))

        val repaired = withVisiblePrimary(pale)

        val primary = (repaired.getValue("primary") as TokenValue.Color).hex
        assertTrue(listOf("#FFF4EC", "#FFFFFF").all { contrastRatio(primary, it) >= 1.9 }, primary)
        assertEquals(pale - "primary", repaired - "primary")
        assertEquals(visible, withVisiblePrimary(visible))
    }

    private fun tokensOf(page: String, panel: String, opacity: Int, text: String): Map<String, TokenValue> =
        sampler01.tokens + mapOf(
            "bg" to TokenValue.Color(page),
            "surface" to TokenValue.Color(panel),
            "surfaceAlpha" to TokenValue.Number(opacity),
            "text" to TokenValue.Color(text),
        )

    private fun lowestContrast(tokens: Map<String, TokenValue>): Double {
        val text = (tokens.getValue("text") as TokenValue.Color).hex
        val page = (tokens.getValue("bg") as TokenValue.Color).hex
        return minOf(contrastRatio(text, page), contrastRatio(text, checkNotNull(colorBehindText(tokens))))
    }

    private fun randomColor(random: Random): String =
        "#" + random.nextInt(0x1000000).toString(16).padStart(6, '0').uppercase()
}
