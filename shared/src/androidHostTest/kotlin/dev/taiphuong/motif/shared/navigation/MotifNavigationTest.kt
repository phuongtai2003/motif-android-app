package dev.taiphuong.motif.shared.navigation

import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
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
    fun `the bar has three items, and the selected one is read as selected`() = assertItems()

    @Test
    @Config(qualifiers = RAIL_WINDOW)
    fun `the rail has three items, and the selected one is read as selected`() = assertItems()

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
    fun `a screen without navigation has no item`() {
        show(isVisible = false)

        composeRule.onAllNodes(isSelectable()).assertCountEquals(0)
    }

    private fun assertItems() {
        show()

        composeRule.onAllNodes(isSelectable()).assertCountEquals(3)
        composeRule.onNodeWithText("Feed").assertIsDisplayed().assertIsSelected()
        composeRule.onNodeWithText("Create").assertIsDisplayed().assertIsNotSelected()
        composeRule.onNodeWithText("Library").assertIsDisplayed().assertIsNotSelected()
        assertEquals(listOf("Feed", "Create", "Library"), itemsInOrder())
    }

    private fun itemsInOrder(): List<String> = composeRule.onAllNodes(isSelectable()).fetchSemanticsNodes()
        .sortedWith(compareBy({ it.boundsInRoot.top }, { it.boundsInRoot.left }))
        .map { node -> node.config[SemanticsProperties.Text].joinToString() }

    private fun assertRoomForAFinger() {
        show()

        listOf("Feed", "Create", "Library").forEach { name ->
            composeRule.onNodeWithText(name).assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp)
        }
    }

    private fun show(isVisible: Boolean = true) = composeRule.setContent {
        MotifTheme(darkTheme = false) {
            MotifNavigation(AppDestination.FEED, isVisible, onSelect = { picked += it }) { Box {} }
        }
    }
}
