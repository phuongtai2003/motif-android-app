package dev.taiphuong.motif.domain.design.rule

import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private const val BLACK = "#000000"
private const val JUST_UNDER_12_FROM_BLACK = "#1F1F1F"
private const val JUST_OVER_12_FROM_BLACK = "#202020"

class ColorDistanceTest {
    private val black = recipe(bg = BLACK, surface = BLACK, primary = BLACK)

    @Test
    fun `colors are as far apart as in CIE Lab`() {
        val distances = mapOf(
            (BLACK to "#FFFFFF") to 100.0,
            ("#FF0000" to "#00FF00") to 170.57,
            ("#FF0000" to "#0000FF") to 176.31,
            (BLACK to JUST_UNDER_12_FROM_BLACK) to 11.76,
            ("#777777" to "#777777") to 0.0,
        )

        distances.forEach { (colors, distance) ->
            assertEquals(distance, colorDistance(colors.first, colors.second), 0.01, "$colors")
        }
    }

    @Test
    fun `a recipe with all three colors less than 12 apart looks almost the same`() {
        val near = JUST_UNDER_12_FROM_BLACK

        assertTrue(black.looksAlmostLike(recipe(bg = near, surface = near, primary = near)))
    }

    @Test
    fun `one of the three colors 12 apart makes a recipe look different`() {
        val far = JUST_OVER_12_FROM_BLACK

        listOf(
            recipe(bg = far, surface = BLACK, primary = BLACK),
            recipe(bg = BLACK, surface = far, primary = BLACK),
            recipe(bg = BLACK, surface = BLACK, primary = far),
        ).forEach { other -> assertFalse(black.looksAlmostLike(other), "${other.tokens}") }
    }

    @Test
    fun `another template looks different with the same colors`() {
        assertFalse(black.looksAlmostLike(black.copy(template = "sampler_01")))
    }

    @Test
    fun `a color that only one recipe has and the other colors are not compared`() {
        val other = black.copy(tokens = black.tokens - "surface" + ("accent" to TokenValue.Color("#FFFFFF")))

        assertTrue(black.looksAlmostLike(other))
    }

    private fun recipe(bg: String, surface: String, primary: String) = Recipe(
        template = "music_card_03",
        title = "Tidal Glass",
        slots = emptyMap(),
        tokens = mapOf(
            "bg" to TokenValue.Color(bg),
            "surface" to TokenValue.Color(surface),
            "primary" to TokenValue.Color(primary),
        ),
        tags = emptyList(),
    )
}
