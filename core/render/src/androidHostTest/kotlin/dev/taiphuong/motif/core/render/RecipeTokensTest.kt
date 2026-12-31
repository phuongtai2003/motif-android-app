package dev.taiphuong.motif.core.render

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

class RecipeTokensTest {
    private val spring: FiniteAnimationSpec<Float> = spring(dampingRatio = 0.45f, stiffness = 500f)

    private fun recipe(vararg tokens: Pair<String, TokenValue>) = Recipe(
        template = "music_card_03",
        title = "Tidal Glass",
        slots = emptyMap(),
        tokens = mapOf(*tokens),
        tags = emptyList(),
    )

    @Test
    fun `every raw value becomes its Compose value`() {
        val tokens = recipe(
            "bg" to TokenValue.Color("#1B1740"),
            "surface" to TokenValue.Color("#FFFFFF"),
            "surfaceAlpha" to TokenValue.Number(14),
            "primary" to TokenValue.Color("#FFB000"),
            "accent" to TokenValue.Color("#FF8FB1"),
            "text" to TokenValue.Color("#FAFAFA"),
            "radius" to TokenValue.Number(28),
            "blur" to TokenValue.Number(24),
            "space" to TokenValue.Number(20),
            "borderWidth" to TokenValue.Number(2),
            "font" to TokenValue.Option("serif"),
            "pressEase" to TokenValue.Option("spring"),
            "pressDuration" to TokenValue.Number(220),
        ).toDesignTokens()

        assertEquals(
            DesignTokens(
                bg = Color(0xFF1B1740),
                surface = Color(0xFFFFFFFF),
                surfaceAlpha = 0.14f,
                primary = Color(0xFFFFB000),
                onPrimary = Color(0xFF111111),
                accent = Color(0xFFFF8FB1),
                text = Color(0xFFFAFAFA),
                radius = 28.dp,
                blur = 24.dp,
                space = 20.dp,
                borderWidth = 2.dp,
                font = FontFamily.Serif,
                press = spring,
            ),
            tokens,
        )
    }

    @Test
    fun `text on a dark primary color is light`() {
        val tokens = recipe("primary" to TokenValue.Color("#1B1740")).toDesignTokens()

        assertEquals(Color(0xFFF5F5F5), tokens.onPrimary)
    }

    @Test
    fun `the label on the main button is easy to read on each primary color`() {
        listOf("#0078D4", "#E53935", "#6C5CE7").forEach { primary ->
            val tokens = recipe("primary" to TokenValue.Color(primary)).toDesignTokens()
            val (dark, light) = listOf(tokens.onPrimary.luminance(), tokens.primary.luminance()).sorted()

            assertTrue((light + 0.05) / (dark + 0.05) >= 4.5, primary)
        }
    }

    @Test
    fun `the text on the background is easy to read with 100 random colors for each template`() {
        val random = Random(seed = 9)
        fun randomColor() = TokenValue.Color("#" + random.nextInt(0x1000000).toString(16).padStart(6, '0'))
        assertTrue(templateFiles.isNotEmpty())

        templateFiles.forEach { template ->
            repeat(100) {
                val colors = mapOf("bg" to randomColor(), "text" to randomColor())
                val recipe = template.defaults.copy(tokens = template.defaults.tokens + colors)
                val background = recipe.toDesignTokens().bg.luminance()
                val (dark, light) = listOf(recipe.textColorOnBackground().luminance(), background).sorted()

                assertTrue((light + 0.05) / (dark + 0.05) >= 4.5, "$template $colors")
            }
        }
    }

    @Test
    fun `the text on the background keeps its own color when it is easy to read`() {
        val readable = recipe("bg" to TokenValue.Color("#0E2A33"), "text" to TokenValue.Color("#F2C38B"))
        val faint = recipe("bg" to TokenValue.Color("#0E2A33"), "text" to TokenValue.Color("#1B3A44"))

        assertEquals(Color(0xFFF2C38B), readable.textColorOnBackground())
        assertEquals(Color(0xFFF5F5F5), faint.textColorOnBackground())
    }

    @Test
    fun `each font option has its font family`() {
        val fonts = listOf("sans", "serif", "mono")
            .map { recipe("font" to TokenValue.Option(it)).toDesignTokens().font }

        assertEquals(listOf<FontFamily>(FontFamily.SansSerif, FontFamily.Serif, FontFamily.Monospace), fonts)
    }

    @Test
    fun `each press option has its animation`() {
        val animations = listOf("spring", "smooth", "linear").map {
            recipe("pressEase" to TokenValue.Option(it), "pressDuration" to TokenValue.Number(300))
                .toDesignTokens().press
        }

        assertEquals(
            listOf(spring, tween(300, easing = FastOutSlowInEasing), tween(300, easing = LinearEasing)),
            animations,
        )
    }

    @Test
    fun `a recipe with no tokens gets neutral values`() {
        val tokens = recipe().toDesignTokens()

        assertEquals(
            DesignTokens(
                bg = Color(0xFFF5F5F5),
                surface = Color(0xFFFFFFFF),
                surfaceAlpha = 1f,
                primary = Color(0xFF444444),
                onPrimary = Color(0xFFF5F5F5),
                accent = Color(0xFF888888),
                text = Color(0xFF111111),
                radius = 0.dp,
                blur = 0.dp,
                space = 16.dp,
                borderWidth = 0.dp,
                font = FontFamily.SansSerif,
                press = spring,
            ),
            tokens,
        )
    }

    @Test
    fun `a missing slot is an empty text`() {
        val slots = Slots(mapOf("title" to "Slow Harbor"))

        assertEquals("Slow Harbor", slots["title"])
        assertEquals("", slots["subtitle"])
    }
}
