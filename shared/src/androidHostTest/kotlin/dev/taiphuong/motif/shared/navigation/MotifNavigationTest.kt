package dev.taiphuong.motif.shared.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

private const val BAR_WINDOW = "w412dp-h915dp-xxhdpi"
private const val RAIL_WINDOW = "w915dp-h412dp-xxhdpi"

@RunWith(RobolectricTestRunner::class)
class MotifNavigationTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val picked = mutableListOf<AppDestination>()

    @Test
    @Config(qualifiers = BAR_WINDOW)
    fun `the bar has four items, and the selected one is read as selected`() = assertItems()

    @Test
    @Config(qualifiers = RAIL_WINDOW)
    fun `the rail has four items, and the selected one is read as selected`() = assertItems()

    @Test
    fun `a tap on another item selects its destination`() {
        show()

        composeRule.onNodeWithText("Create").performClick()
        composeRule.onNodeWithText("Library").performClick()

        assertEquals(listOf(AppDestination.CREATE, AppDestination.LIBRARY), picked)
    }

    @Test
    @Config(qualifiers = BAR_WINDOW)
    fun `every item of the bar has room for a finger`() = assertRoomForAFinger()

    @Test
    @Config(qualifiers = RAIL_WINDOW)
    fun `every item of the rail has room for a finger`() = assertRoomForAFinger()

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun `each name in the bar of a small phone stays on one line with the largest text`() = assertNamesOnOneLine()

    @Test
    @Config(qualifiers = RAIL_WINDOW)
    fun `each name in the rail stays on one line with the largest text`() = assertNamesOnOneLine()

    @Test
    fun `a screen without navigation has no item`() {
        show(isVisible = false)

        composeRule.onAllNodes(isSelectable()).assertCountEquals(0)
    }

    private fun assertItems() {
        show()

        composeRule.onAllNodes(isSelectable()).assertCountEquals(4)
        composeRule.onNodeWithText("Feed").assertIsDisplayed().assertIsSelected()
        composeRule.onNodeWithText("Create").assertIsDisplayed().assertIsNotSelected()
        composeRule.onNodeWithText("Library").assertIsDisplayed().assertIsNotSelected()
        composeRule.onNodeWithText("Practice").assertIsDisplayed().assertIsNotSelected()
        assertEquals(listOf("Feed", "Create", "Library", "Practice"), itemsInOrder())
    }

    private fun itemsInOrder(): List<String> = composeRule.onAllNodes(isSelectable()).fetchSemanticsNodes()
        .sortedWith(compareBy({ it.boundsInRoot.top }, { it.boundsInRoot.left }))
        .map { node -> node.config[SemanticsProperties.Text].joinToString() }

    private fun assertRoomForAFinger() {
        show()

        listOf("Feed", "Create", "Library", "Practice").forEach { name ->
            composeRule.onNodeWithText(name).assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp)
        }
    }

    private fun assertNamesOnOneLine() {
        RuntimeEnvironment.setFontScale(2f)
        show()

        AppDestination.entries.forEachIndexed { index, _ ->
            val layouts = mutableListOf<TextLayoutResult>()
            composeRule.onAllNodes(isSelectable())[index].performSemanticsAction(SemanticsActions.GetTextLayoutResult) {
                it(layouts)
            }
            assertEquals(1, layouts.single().lineCount, layouts.single().layoutInput.text.text)
        }
    }

    private fun show(isVisible: Boolean = true) = composeRule.setContent {
        MotifTheme(darkTheme = false) {
            MotifNavigation(AppDestination.FEED, isVisible, onSelect = { picked += it }) { Box {} }
        }
    }
}
