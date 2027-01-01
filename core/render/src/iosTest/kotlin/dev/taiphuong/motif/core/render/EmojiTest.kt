package dev.taiphuong.motif.core.render

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.v2.runSkikoComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.render.blocks.Emoji
import kotlin.test.Test
import kotlin.test.assertEquals

private const val LEAST_COLOR = 0.15f

@OptIn(ExperimentalTestApi::class)
class EmojiTest {
    @Test
    fun `an emoji has its colors in every font`() = runSkikoComposeUiTest {
        val fonts = listOf(FontFamily.SansSerif, FontFamily.Serif, FontFamily.Monospace)
        val cases = fonts.flatMap { font -> listOf("☔", "❤\uFE0F", "✈\uFE0F", "⚠\uFE0F").map { font to it } }
        var case by mutableStateOf(cases.first())
        setContent {
            CompositionLocalProvider(LocalTextStyle provides TextStyle(fontFamily = case.first)) {
                Box(Modifier.background(Color.White)) { Emoji(case.second, 50.sp) }
            }
        }

        val offenders = cases.mapNotNull { next ->
            case = next
            waitForIdle()
            val pixels = onRoot().captureToImage().toPixelMap()
            "${next.second} in ${next.first}".takeUnless { pixels.hasColor() }
        }

        assertEquals(emptyList(), offenders)
    }

    @Test
    fun `a letter keeps the font of the design`() = runSkikoComposeUiTest {
        setContent {
            CompositionLocalProvider(LocalTextStyle provides TextStyle(fontFamily = FontFamily.Monospace)) {
                Emoji("S", 50.sp)
            }
        }

        val layouts = mutableListOf<TextLayoutResult>()
        onNodeWithText("S").performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }

        assertEquals(FontFamily.Monospace, layouts.single().layoutInput.style.fontFamily)
    }

    private fun PixelMap.hasColor(): Boolean = (0 until width).any { x ->
        (0 until height).any { y ->
            val color = this[x, y]
            val channels = listOf(color.red, color.green, color.blue)
            channels.max() - channels.min() > LEAST_COLOR
        }
    }
}
