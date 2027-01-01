package dev.taiphuong.motif.core.render.code

import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.v2.createComposeRule
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.blocks.rememberCountLines
import dev.taiphuong.motif.core.render.blocks.withFontOf
import dev.taiphuong.motif.core.render.designTextStyle
import dev.taiphuong.motif.core.render.toDesignTokens
import dev.taiphuong.motif.domain.design.blocks.bigValueSize
import dev.taiphuong.motif.domain.design.model.TokenValue
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

private const val MOST_DIFFERENCE = 2f

private val valuesOfDigitsAndMarks = listOf("22:05", "06:51", "98.4", "12 %", "$4.50", "1,204", "100 %", "3:20:15") +
    listOf("€ 1.299", "1,204,500", "+3.5", "58", "£4.50", "10–12")
private val valuesWithLetters = listOf("7 h", "1.2 M", "−4 °C", "42 km", "7 h 12 min", "WWW", "12 mm", "☀ 24", "5 分")
private val fonts = mapOf(
    "SansSerif" to tokensWithFont("sans"),
    "Serif" to tokensWithFont("serif"),
    "Monospace" to tokensWithFont("mono"),
)
private val widths = mapOf(
    "full row" to 312f,
    "row on a panel" to 272f,
    "half row" to 150f,
    "side" to 134f,
    "side on a panel" to 114f,
)

private fun tokensWithFont(font: String): DesignTokens {
    val recipe = recipeOf("title: Sample")
    return recipe.copy(tokens = recipe.tokens + ("font" to TokenValue.Option(font))).toDesignTokens()
}

private class NumberSizes(val name: String, val isDigitsAndMarks: Boolean, val inApp: Float, val inCode: Float) {
    override fun toString(): String = "$name: app $inApp, code $inCode"
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class NumberSizesTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `a number in the code always fits and is hardly smaller than in the app`() {
        val sizes = mutableListOf<NumberSizes>()
        composeRule.setContent {
            fonts.forEach { (fontName, tokens) ->
                CompositionLocalProvider(LocalTextStyle provides designTextStyle.withFontOf(tokens)) {
                    val countLinesOfApp = rememberCountLines()
                    (valuesOfDigitsAndMarks + valuesWithLetters).forEach { value ->
                        widths.forEach { (place, width) ->
                            sizes += NumberSizes(
                                name = "$value in $fontName, $place",
                                isDigitsAndMarks = value in valuesOfDigitsAndMarks,
                                inApp = bigValueSize(value, width, countLinesOfApp),
                                inCode = bigValueSize(value, width, guessNumberLines(fontName)),
                            )
                        }
                    }
                }
            }
        }
        composeRule.waitForIdle()

        assertEquals(fonts.size * (valuesOfDigitsAndMarks + valuesWithLetters).size * widths.size, sizes.size)
        assertEquals(emptyList(), sizes.filter { it.inCode > it.inApp }, "Too large")
        val tooSmall = sizes.filter { it.isDigitsAndMarks && it.inCode < it.inApp - MOST_DIFFERENCE }
        assertEquals(emptyList(), tooSmall, "Too small")
    }
}
