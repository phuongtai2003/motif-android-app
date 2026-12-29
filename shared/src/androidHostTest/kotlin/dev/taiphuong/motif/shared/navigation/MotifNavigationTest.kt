package dev.taiphuong.motif.shared.navigation

import androidx.compose.foundation.layout.Box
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
    fun `the bar has two items, and the selected one is read as selected`() = assertItems()

    @Test
    @Config(qualifiers = RAIL_WINDOW)
    fun `the rail has two items, and the selected one is read as selected`() = assertItems()

    @Test
    fun `a tap on the other item selects its destination`() {
        show()

        composeRule.onNodeWithText("Library").performClick()

        assertEquals(listOf(AppDestination.LIBRARY), picked)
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

        composeRule.onAllNodes(isSelectable()).assertCountEquals(2)
        composeRule.onNodeWithText("Feed").assertIsDisplayed().assertIsSelected()
        composeRule.onNodeWithText("Library").assertIsDisplayed().assertIsNotSelected()
    }

    private fun assertRoomForAFinger() {
        show()

        listOf("Feed", "Library").forEach { name ->
            composeRule.onNodeWithText(name).assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp)
        }
    }

    private fun show(isVisible: Boolean = true) = composeRule.setContent {
        MotifTheme(darkTheme = false) {
            MotifNavigation(AppDestination.FEED, isVisible, onSelect = { picked += it }) { Box {} }
        }
    }
}
