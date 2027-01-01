package dev.taiphuong.motif.domain.generation.remix

import dev.taiphuong.motif.domain.design.model.TokenValue
import kotlin.math.cbrt
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest

private const val GRAY_BELOW_STRENGTH = 10.0
private val shapeColors = listOf("bg", "surface", "primary", "accent")

internal val newDesigns = mapOf(
    "plum" to tokensOf("#2A1A3A #3B2752 #F2A7C3 #8FD3C8 #F7EEFA", corners = 20, space = 24, border = 0, font = "serif"),
    "mint" to tokensOf("#E6F7F0 #FFFFFF #0F8B6D #F4B860 #12322A", corners = 28, space = 20, border = 2, font = "sans"),
    "sand" to tokensOf("#EADBC8 #FBF5EC #7A4B2A #3F7D83 #2E2118", corners = 4, space = 28, border = 1, font = "serif"),
    "cobalt" to tokensOf(
        "#F3F5FF #FFFFFF #2B4BF2 #FF6B57 #0B1338",
        corners = 12,
        space = 16,
        border = 3,
        font = "mono",
    ),
)

class RemixWishesTest {
    @Test
    fun `20 or more of the 24 real replies go where the wish says`() = runTest {
        assertEquals(24, newReplies.size)
        assertEquals(
            newDesigns.keys.flatMap { design -> RemixWish.entries.map { design to it.words } },
            newReplies.map { it.design to it.wish },
        )

        val misses = newReplies.filterNot { goesWhereTheWishSays(it) }.map { "${it.design} ${it.wish}" }

        assertTrue(newReplies.size - misses.size >= 20, "These went somewhere else: $misses")
    }

    private suspend fun TestScope.goesWhereTheWishSays(real: RealRemixReply): Boolean {
        val before = newDesigns.getValue(real.design)
        val result = remix(recipeWithBlocks.copy(tokens = before), real.wish, real.reply)
        val after = (result as? RemixResult.Remixed)?.design?.recipe?.tokens ?: return false
        return when (RemixWish.entries.first { it.words == real.wish }) {
            RemixWish.CALMER -> isCalmer(before, after)
            RemixWish.WARMER -> after.warmth >= before.warmth + 5
            RemixWish.DARKER -> isLighter(before = after, after = before, before.lightnessOfPage < 15)
            RemixWish.LIGHTER -> isLighter(before, after, before.lightnessOfPage > 90)
            RemixWish.BOLDER -> isStronger(before, after) || after.number("borderWidth") > before.number("borderWidth")
            RemixWish.MORE_PLAYFUL -> isStronger(before, after) || after.number("radius") >= before.number("radius") + 4
        }
    }

    private fun isCalmer(before: Map<String, TokenValue>, after: Map<String, TokenValue>): Boolean {
        if (before.strength < GRAY_BELOW_STRENGTH) {
            val hasCalmerShape = after.number("borderWidth") < before.number("borderWidth") ||
                after.number("radius") > before.number("radius") || after.number("space") > before.number("space")
            return after.strength <= before.strength + 5 && hasCalmerShape
        }
        val staysLightOrDark = (before.lightnessOfPage < 50) == (after.lightnessOfPage < 50)
        return after.strength in 4.0..before.strength * 0.9 && staysLightOrDark
    }

    private fun isLighter(
        before: Map<String, TokenValue>,
        after: Map<String, TokenValue>,
        isAtTheEnd: Boolean,
    ): Boolean = after.lightnessOfPage >= before.lightnessOfPage + 5 ||
        (isAtTheEnd && after.lightnessOfAll >= before.lightnessOfAll + 3)

    private fun isStronger(before: Map<String, TokenValue>, after: Map<String, TokenValue>): Boolean =
        after.strength >= before.strength * 1.1

    private val Map<String, TokenValue>.strength: Double
        get() = shapeColors.map { lab(hex(it)) }.map { (_, a, b) -> hypot(a, b) }.average()

    private val Map<String, TokenValue>.warmth: Double
        get() = shapeColors.map { lab(hex(it)) }.map { (_, a, b) -> a * 0.5 + b * 0.866 }.average()

    private val Map<String, TokenValue>.lightnessOfPage: Double
        get() = listOf("bg", "surface").map { lab(hex(it)).first }.average()

    private val Map<String, TokenValue>.lightnessOfAll: Double get() = shapeColors.map { lab(hex(it)).first }.average()

    private fun Map<String, TokenValue>.number(name: String): Int = (getValue(name) as TokenValue.Number).value

    private fun lab(hex: String): Triple<Double, Double, Double> {
        val (r, g, b) = listOf(1, 3, 5).map { hex.substring(it, it + 2).toInt(16) / 255.0 }
            .map { if (it <= 0.03928) it / 12.92 else ((it + 0.055) / 1.055).pow(2.4) }
        val x = labCurve((0.4124564 * r + 0.3575761 * g + 0.1804375 * b) / 0.95047)
        val y = labCurve(0.2126729 * r + 0.7151522 * g + 0.0721750 * b)
        val z = labCurve((0.0193339 * r + 0.1191920 * g + 0.9503041 * b) / 1.08883)
        return Triple(116 * y - 16, 500 * (x - y), 200 * (y - z))
    }

    private fun labCurve(value: Double): Double =
        if (value > 216.0 / 24389.0) cbrt(value) else (24389.0 / 27.0 * value + 16) / 116
}
