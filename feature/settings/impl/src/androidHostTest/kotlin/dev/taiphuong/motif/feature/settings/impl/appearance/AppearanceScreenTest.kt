package dev.taiphuong.motif.feature.settings.impl.appearance

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher.Companion.keyIsDefined
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasParent
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import dev.taiphuong.motif.core.model.AppIcon
import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.core.model.ThemeMode
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.feature.settings.impl.assertControlsHaveRoomForAFinger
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
private const val ICON_LIST = 3
private val TangerineLightPrimary = Color(0xFF994700)
private val LimeSodaDarkPrimary = Color(0xFFADD453)
private val BlueberryDarkPrimary = Color(0xFFB5C4FF)

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class AppearanceScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val themeNames = listOf("Lime Soda", "Bubblegum", "Tangerine", "Blueberry", "Dynamic")
    private val iconNames = listOf("Lime Soda", "Bubblegum", "Tangerine", "Blueberry").map { "$it, app icon" }
    private val appearance = Appearance(
        mode = ThemeMode.DARK,
        lightTheme = ColorTheme.TANGERINE,
        darkTheme = ColorTheme.BLUEBERRY,
    )

    @Test
    fun `the title is a heading`() {
        composeRule.showAppearance(appearance, darkTheme = false)

        composeRule.onNodeWithText("Appearance").assert(isHeading())
    }

    @Test
    fun `each list shows the five themes in order, with its own pick selected`() {
        composeRule.showAppearance(appearance, darkTheme = false)

        assertEquals(themeNames.map { it to (it == "Tangerine") }, themesOf(LIGHT_LIST))
        assertEquals(themeNames.map { it to (it == "Blueberry") }, themesOf(DARK_LIST))
    }

    @Test
    fun `the app icons are four in order with only the picked one selected`() {
        composeRule.showAppearance(Appearance(icon = AppIcon.BLUEBERRY), darkTheme = false)

        assertEquals(iconNames.map { it to (it == "Blueberry, app icon") }, themesOf(ICON_LIST))
    }

    @Test
    fun `the name of the picked icon stands beside the heading`() {
        composeRule.showAppearance(Appearance(icon = AppIcon.BLUEBERRY), darkTheme = false)

        val heading = composeRule.onNodeWithText("App icon").assert(isHeading()).bounds()
        val name = composeRule.onNodeWithText("Blueberry").bounds()

        assertEquals(heading.center.y, name.center.y, absoluteTolerance = heading.height / 2)
        assertTrue(name.left > heading.right)
    }

    @Test
    fun `a tap on an icon picks it`() {
        composeRule.showAppearance(Appearance(icon = AppIcon.BLUEBERRY), darkTheme = false)

        composeRule.onNodeWithContentDescription("Tangerine, app icon").performClick()

        assertEquals(iconNames.map { it to (it == "Tangerine, app icon") }, themesOf(ICON_LIST))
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
        val button = composeRule.onNode(hasText("Dark") and isSelectable())
        val label = composeRule.onNode(hasText("Dark") and hasParent(isSelectable()), useUnmergedTree = true)

        button.assertIsSelected()
        assertTrue(button.showsColor(Color.White, untilX = label.bounds().left - button.bounds().left))
    }

    @Test
    fun `a pick in the list of the mode that is not in use changes the colors of its own tile only`() {
        composeRule.showAppearance(
            Appearance(lightTheme = ColorTheme.TANGERINE, darkTheme = ColorTheme.LIME_SODA),
            darkTheme = false,
        )
        val tilePrimaries = setOf(TangerineLightPrimary, LimeSodaDarkPrimary, BlueberryDarkPrimary)
        assertEquals(setOf(TangerineLightPrimary, LimeSodaDarkPrimary), tileColors() intersect tilePrimaries)

        composeRule.onAllNodesWithContentDescription("Blueberry")[1].performClick()

        assertEquals(setOf(TangerineLightPrimary, BlueberryDarkPrimary), tileColors() intersect tilePrimaries)
    }

    @Test
    fun `every control has a touch target of at least 48 dp that it shares with no other control`() {
        composeRule.showAppearance(appearance, darkTheme = false)

        composeRule.assertControlsHaveRoomForAFinger()
    }

    private fun tileColors(): Set<Color> {
        val pixels = composeRule.onRoot().captureToImage().toPixelMap()
        val endOfTiles = composeRule.onNodeWithText("Mode").bounds().top.toInt()
        return (0..<endOfTiles).flatMapTo(mutableSetOf()) { y -> (0..<pixels.width).map { x -> pixels[x, y] } }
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
