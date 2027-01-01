package dev.taiphuong.motif.core.render.widget

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.toDesignTokens
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.WidgetSize
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h400dp-xhdpi")
class WidgetViewTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `no text leaves a widget and no value is cut in any font and size with the loudest looks`() {
        var widget by mutableStateOf(loudWidgets.first())
        composeRule.setContent { key(widget) { widget.Draw() } }

        val problems = loudWidgets.flatMap { next ->
            widget = next
            composeRule.waitForIdle()
            val texts = composeRule
                .onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
                .fetchSemanticsNodes()
            next.problemsOf(texts, composeRule.density.density)
        }

        assertEquals(emptyList(), problems)
    }

    @Test
    fun `a city in a chip is whole in the small weather`() {
        composeRule.setContent {
            CompositionLocalProvider(LocalClock provides clockAt(sampleDay)) {
                WidgetView(checkNotNull(cityInChip.blocks), cityInChip.toDesignTokens(), WidgetSize.SMALL)
            }
        }

        assertFalse(composeRule.onNodeWithText("Copenhagen").fetchSemanticsNode().isCut())
    }

    @Test
    fun `a font size of 200 percent does not change a widget`() {
        var fontScale by mutableFloatStateOf(1f)
        composeRule.setContent {
            val density = Density(LocalDensity.current.density, fontScale)
            CompositionLocalProvider(LocalDensity provides density, LocalClock provides clockAt(sampleDay)) {
                Box(Modifier.size(300.dp)) { WidgetHomeScreen(widgetSamples.getValue(WidgetKind.DATE)) }
            }
        }
        val pixels = pixels()

        fontScale = 2f

        assertContentEquals(pixels, pixels())
    }

    private fun pixels(): IntArray = composeRule.onRoot().captureToImage().toPixelMap().buffer
}
