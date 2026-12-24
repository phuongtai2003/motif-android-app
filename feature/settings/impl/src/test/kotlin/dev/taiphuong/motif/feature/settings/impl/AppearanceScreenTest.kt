package dev.taiphuong.motif.feature.settings.impl

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher.Companion.keyIsDefined
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithText
import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.core.model.ThemeMode
import dev.taiphuong.motif.domain.settings.Appearance
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val LIGHT_LIST = 1
private const val DARK_LIST = 2

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class AppearanceScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val themeNames = listOf("Lime Soda", "Bubblegum", "Tangerine", "Blueberry", "Dynamic")
    private val appearance = Appearance(
        mode = ThemeMode.DARK,
        lightTheme = ColorTheme.TANGERINE,
        darkTheme = ColorTheme.BLUEBERRY,
    )

    @Test
    fun `each list shows the five themes in order, with its own pick selected`() {
        composeRule.showAppearance(appearance, darkTheme = false)

        assertEquals(themeNames.map { it to (it == "Tangerine") }, themesOf(LIGHT_LIST))
        assertEquals(themeNames.map { it to (it == "Blueberry") }, themesOf(DARK_LIST))
    }

    @Test
    fun `only the picked theme of a list has a check icon`() {
        composeRule.showAppearance(appearance, darkTheme = false)
        val tangerineSwatches = composeRule.onAllNodesWithContentDescription("Tangerine")
        val picked = tangerineSwatches[0]
        val notPicked = tangerineSwatches[1]

        picked.assertIsSelected()
        assertTrue(picked.showsColor(Color.Black))
        assertFalse(notPicked.showsColor(Color.White))
    }

    @Test
    fun `the picked mode is read as selected and has a check icon before its label`() {
        composeRule.showAppearance(appearance, darkTheme = false)
        val button = composeRule.onNodeWithText("Dark")
        val label = composeRule.onNodeWithText("Dark", useUnmergedTree = true)

        button.assertIsSelected()
        assertTrue(button.showsColor(Color.White, untilX = label.bounds().left - button.bounds().left))
    }

    private fun themesOf(list: Int): List<Pair<String, Boolean>> =
        composeRule.onAllNodes(keyIsDefined(SemanticsProperties.SelectableGroup))[list]
            .onChildren()
            .fetchSemanticsNodes()
            .map { node ->
                node.config[SemanticsProperties.ContentDescription].single() to
                    node.config[SemanticsProperties.Selected]
            }

    private fun SemanticsNodeInteraction.showsColor(color: Color, untilX: Float = bounds().width): Boolean {
        val pixels = captureToImage().toPixelMap()
        val row = pixels.height / 2
        return (0..<untilX.toInt()).any { x -> pixels[x, row] == color }
    }

    private fun SemanticsNodeInteraction.bounds(): Rect = fetchSemanticsNode().boundsInRoot
}
