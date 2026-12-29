package dev.taiphuong.motif.feature.feed.impl

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTouchInput
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.ui.DesignCell
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val BAR_SIZE = 100

@RunWith(RobolectricTestRunner::class)
class FeedScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val tidalGlass = cardCell(1, "Tidal Glass")
    private val lemonPress = buttonCell(2, "Lemon Press")
    private val manyDesigns = Array(30) { index -> cardCell(index + 1L, "Design $index") }
    private val clickedDesigns = mutableListOf<DesignId>()
    private val savedChanges = mutableListOf<Pair<DesignId, Boolean>>()
    private val designsToAdd = mutableListOf<DesignId>()
    private var settingsClicks = 0

    @Test
    fun `a screen reader finds each card as one node with its title and type`() {
        show(tidalGlass, lemonPress)

        composeRule.onNodeWithContentDescription("Tidal Glass, card")
            .assertTextEquals("Tidal Glass")
            .assertHasClickAction()
        composeRule.onNodeWithContentDescription("Lemon Press, button")
            .assertTextEquals("Lemon Press")
            .assertHasClickAction()
    }

    @Test
    fun `the description of a card replaces its title, so the title is not read twice`() {
        show(tidalGlass)

        composeRule.onNode(
            hasContentDescription("Tidal Glass, card") and hasText("Tidal Glass"),
            useUnmergedTree = true,
        )
            .assertExists()
    }

    @Test
    fun `a tap on a card opens its design`() {
        show(tidalGlass, lemonPress)

        composeRule.onNodeWithText("Lemon Press").performClick()

        assertEquals(listOf(lemonPress.id), clickedDesigns)
    }

    @Test
    fun `a tap anywhere on a card opens its design, also on the buttons of the preview`() {
        val heights = listOf(0.1f, 0.2f, 0.3f, 0.4f, 0.5f, 0.6f, 0.7f, 0.8f, 0.9f)
        show(lemonPress)

        composeRule.onNodeWithContentDescription("Lemon Press, button").performTouchInput {
            heights.forEach { click(Offset(centerX, height * it)) }
        }

        assertEquals(heights.map { lemonPress.id }, clickedDesigns)
    }

    @Test
    fun `only the cell of the selected design is read as selected`() {
        show(FeedUiState(cells = listOf(tidalGlass, lemonPress), isLoading = false), selectedDesign = lemonPress.id)

        composeRule.onAllNodes(isSelected()).assertCountEquals(1)
        composeRule.onNodeWithContentDescription("Lemon Press, button").assertIsSelected()
    }

    @Test
    fun `without a selected design no cell is read as selected`() {
        show(tidalGlass, lemonPress)

        composeRule.onAllNodes(isSelected()).assertCountEquals(0)
    }

    @Test
    fun `a tap on the save button of a card asks to save its design and does not open it`() {
        show(tidalGlass, lemonPress)

        composeRule.onAllNodesWithContentDescription("Save")[1].performClick()

        assertEquals(listOf(lemonPress.id to true), savedChanges)
        assertEquals(emptyList(), clickedDesigns)
    }

    @Test
    fun `Add to collection in the menu of a design asks for the sheet of that design`() {
        show(tidalGlass, lemonPress)

        composeRule.onNodeWithContentDescription("Lemon Press, button").performTouchInput { longClick() }
        composeRule.onNodeWithText("Add to collection").performClick()

        assertEquals(listOf(lemonPress.id), designsToAdd)
    }

    @Test
    fun `a tap on the title does not open the card hidden behind it`() {
        show(*manyDesigns)
        composeRule.onNode(hasScrollToIndexAction()).performScrollToIndex(manyDesigns.lastIndex)

        composeRule.onNodeWithText("Feed").performClick()

        assertEquals(emptyList(), clickedDesigns)
    }

    @Test
    fun `a screen reader does not find the play button of a preview`() {
        show(tidalGlass)

        composeRule.onNodeWithContentDescription("Play").assertDoesNotExist()
    }

    @Test
    fun `without designs the feed says so`() {
        show()

        composeRule.onNodeWithText("No designs yet").assertIsDisplayed()
    }

    @Test
    fun `while loading the feed does not say that there are no designs`() {
        show(FeedUiState(isLoading = true))

        composeRule.onNodeWithText("Feed").assertIsDisplayed()
        composeRule.onNodeWithText("No designs yet").assertDoesNotExist()
    }

    @Test
    fun `a tap on the settings button calls its click`() {
        show()

        composeRule.onNodeWithContentDescription("Settings").performClick()

        assertEquals(1, settingsClicks)
    }

    @Test
    fun `without a click handler the model benchmark button is hidden`() {
        show()

        composeRule.onNodeWithContentDescription("Model benchmark").assertDoesNotExist()
    }

    @Test
    fun `with a click handler a tap on the model benchmark button calls it`() {
        var clicks = 0
        show(FeedUiState(isLoading = false), onModelBenchmarkClick = { clicks++ })

        composeRule.onNodeWithContentDescription("Model benchmark").performClick()

        assertEquals(1, clicks)
    }

    @Test
    fun `the last card ends above the navigation bar`() {
        show(*manyDesigns)
        setSystemBars(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, BAR_SIZE))

        composeRule.onNode(hasScrollToIndexAction()).performScrollToIndex(manyDesigns.lastIndex)

        assertTrue(boundsOf("Design ${manyDesigns.lastIndex}, card").bottom <= screen().bottom - BAR_SIZE)
    }

    @Test
    fun `the cards and the settings button stay clear of a cutout at the side`() {
        show(tidalGlass, lemonPress)
        setSystemBars(WindowInsetsCompat.Type.displayCutout(), Insets.of(BAR_SIZE, 0, BAR_SIZE, 0))

        assertTrue(boundsOf("Tidal Glass, card").left >= BAR_SIZE)
        assertTrue(boundsOf("Lemon Press, button").right <= screen().right - BAR_SIZE)
        assertTrue(boundsOf("Settings").right <= screen().right - BAR_SIZE)
    }

    @Test
    fun `every control has a touch target of at least 48 dp that it shares with no other control`() {
        show(FeedUiState(cells = listOf(tidalGlass, lemonPress), isLoading = false), onModelBenchmarkClick = {})

        composeRule.assertControlsHaveRoomForAFinger()
    }

    private fun show(vararg cells: DesignCell) = show(FeedUiState(cells = cells.toList(), isLoading = false))

    private fun show(
        state: FeedUiState,
        selectedDesign: DesignId? = null,
        onModelBenchmarkClick: (() -> Unit)? = null,
    ) {
        composeRule.setContent {
            MotifTheme {
                FeedScreen(
                    state = state,
                    selectedDesign = selectedDesign,
                    onDesignClick = { clickedDesigns += it },
                    onSavedChange = { id, isSaved -> savedChanges += id to isSaved },
                    onAddToCollection = { designsToAdd += it },
                    onSettingsClick = { settingsClicks++ },
                    onModelBenchmarkClick = onModelBenchmarkClick,
                )
            }
        }
    }

    private fun setSystemBars(type: Int, size: Insets) = composeRule.runOnUiThread {
        val insets = WindowInsetsCompat.Builder().setInsets(type, size).build()
        ViewCompat.dispatchApplyWindowInsets(composeRule.activity.window.decorView, insets)
    }

    private fun screen(): Rect = composeRule.onRoot().fetchSemanticsNode().boundsInRoot

    private fun boundsOf(description: String): Rect =
        composeRule.onNodeWithContentDescription(description).fetchSemanticsNode().boundsInRoot
}
