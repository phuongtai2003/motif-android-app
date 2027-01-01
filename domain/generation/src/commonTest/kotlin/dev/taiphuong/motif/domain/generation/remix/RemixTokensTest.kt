package dev.taiphuong.motif.domain.generation.remix

import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.generation.arrange.colorNames
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RemixTokensTest {
    private val before = tokensOf(
        "#FFF4EC #FFFFFF #C8452B #F2A541 #2B1712",
        corners = 10,
        space = 24,
        border = 1,
        font = "sans",
    )

    @Test
    fun `after 1000 random replies texts and buttons are visible or the colors are those of before`() {
        val random = Random(422)
        var newColorCount = 0
        var keptColorCount = 0
        repeat(1_000) {
            val opacity = if (random.nextBoolean()) 100 else random.nextInt(5, 100)
            val tokens = before + randomColors(random) + ("surfaceAlpha" to TokenValue.Number(opacity))
            val lockedTokens = tokens.keys.filter { random.nextInt(4) == 0 }.toSet()

            val remixed = tokens.remixedWith(randomColors(random), lockedTokens)

            lockedTokens.forEach { assertEquals(tokens[it], remixed[it]) }
            if (colorNames.all { remixed[it] == tokens[it] }) {
                keptColorCount++
            } else {
                newColorCount++
                assertTrue(remixed.lowestContrastOf("text") >= 4.5, "$remixed")
                assertTrue(remixed.lowestContrastOf("primary") >= 1.9, "$remixed")
            }
        }
        assertTrue(newColorCount > 500 && keptColorCount > 0, "$newColorCount new and $keptColorCount kept")
    }

    @Test
    fun `new colors get a text at 9 and a locked text only 4 and a half`() {
        val page = mapOf("bg" to TokenValue.Color("#D9B08C"), "surface" to TokenValue.Color("#D9B08C"))
        val locked = before + ("text" to TokenValue.Color("#5A2A1A"))

        assertTrue(locked.remixedWith(page, emptySet()).lowestContrastOf("text") >= 9)
        val remixed = locked.remixedWith(page, setOf("text"))

        assertEquals("#D9B08C", remixed.hex("bg"))
        assertEquals("#5A2A1A", remixed.hex("text"))
        assertTrue(remixed.lowestContrastOf("text") in 4.5..9.0)
    }

    @Test
    fun `a locked text that can't be read on the new colors keeps all five old colors but takes the new corners`() {
        val values = mapOf(
            "bg" to TokenValue.Color("#120F1A"),
            "accent" to TokenValue.Color("#7C4DFF"),
            "radius" to TokenValue.Number(4),
        )

        assertEquals(before + ("radius" to TokenValue.Number(4)), before.remixedWith(values, setOf("text")))
    }

    @Test
    fun `without new colors nothing is repaired also when a color comes back in another case`() {
        val unreadable = before + ("text" to TokenValue.Color("#ffe0c0"))
        val values = mapOf("text" to TokenValue.Color("#FFE0C0"), "font" to TokenValue.Option("mono"))

        assertEquals(unreadable + ("font" to TokenValue.Option("mono")), unreadable.remixedWith(values, emptySet()))
    }

    private fun randomColors(random: Random): Map<String, TokenValue> = colorNames.associateWith {
        TokenValue.Color("#" + random.nextInt(0x1000000).toString(16).padStart(6, '0').uppercase())
    }
}
