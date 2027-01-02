package dev.taiphuong.motif.feature.library.impl.saved

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTouchHeightIsEqualTo
import androidx.compose.ui.test.assertTouchWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.feature.library.api.CollectionListNavKey
import dev.taiphuong.motif.feature.library.api.HistoryNavKey
import dev.taiphuong.motif.feature.library.impl.savedCells
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val ALL = "All"
private const val DESIGN_OF_THE_DAY = "Design of the day"
private const val EMPTY_TITLE = "Nothing saved yet"
private const val EMPTY_HINT = "Tap the bookmark under a design to keep it."

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class LibraryScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val twoSavedDesigns = LibraryUiState(
        cells = savedCells("Tidal Glass", "Slow Harbor"),
        tags = listOf("calm", "ocean"),
        isLoading = false,
    )
    private val clickedDesigns = mutableListOf<DesignId>()
    private val savedChanges = mutableListOf<Pair<DesignId, Boolean>>()
    private val designsToAdd = mutableListOf<DesignId>()
    private val selectedTags = mutableListOf<String?>()
    private val shownViews = mutableListOf<NavKey>()
    private var openedDesignsOfTheDay = 0
    private var checkColor = Color.Unspecified

    @After
    fun finishFrames() = composeRule.waitForIdle()

    @Test
    fun `the grid shows the saved designs`() {
        show(twoSavedDesigns)

        composeRule.onNodeWithContentDescription("Tidal Glass, card").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Slow Harbor, card").assertIsDisplayed()
        composeRule.onNodeWithText(EMPTY_TITLE).assertDoesNotExist()
    }

    @Test
    fun `a tap on a design opens it`() {
        show(twoSavedDesigns)

        composeRule.onNodeWithContentDescription("Slow Harbor, card").performClick()

        assertEquals(listOf(DesignId(2)), clickedDesigns)
    }

    @Test
    fun `only the cell of the selected design is read as selected`() {
        show(twoSavedDesigns, selectedDesign = DesignId(2))

        composeRule.onAllNodes(isSelectedCell).assertCountEquals(1)
        composeRule.onNodeWithContentDescription("Slow Harbor, card").assertIsSelected()
    }

    @Test
    fun `without a selected design no cell is read as selected`() {
        show(twoSavedDesigns)

        composeRule.onAllNodes(isSelectedCell).assertCountEquals(0)
    }

    @Test
    fun `a tap on the save button of a design asks to remove its save mark and does not open it`() {
        show(twoSavedDesigns)

        composeRule.onAllNodesWithContentDescription("Save")[1].performClick()

        assertEquals(listOf(DesignId(2) to false), savedChanges)
        assertEquals(emptyList(), clickedDesigns)
    }

    @Test
    fun `Add to collection in the menu of a design asks for the sheet of that design`() {
        show(twoSavedDesigns)

        composeRule.onNodeWithContentDescription("Slow Harbor, card").performTouchInput { longClick() }
        composeRule.onNodeWithText("Add to collection").performClick()

        assertEquals(listOf(DesignId(2)), designsToAdd)
    }

    @Test
    fun `without a saved design Library says so and how to keep one`() {
        show(LibraryUiState(isLoading = false))

        composeRule.onNodeWithText(EMPTY_TITLE).assertIsDisplayed()
        composeRule.onNodeWithText(EMPTY_HINT).assertIsDisplayed()
        composeRule.onNodeWithText(ALL).assertDoesNotExist()
    }

    @Test
    fun `while loading only the title shows`() {
        show(LibraryUiState(isLoading = true))

        composeRule.onNodeWithText("Library").assertIsDisplayed()
        composeRule.onNodeWithText(EMPTY_TITLE).assertDoesNotExist()
        composeRule.onNodeWithText(EMPTY_HINT).assertDoesNotExist()
        composeRule.onNodeWithText(ALL).assertDoesNotExist()
        composeRule.onNodeWithText("Collections").assertDoesNotExist()
    }

    @Test
    fun `Saved is the selected view, and a tap on another button asks for that view`() {
        show(twoSavedDesigns)

        assertSwitchShowsSaved()
    }

    @Test
    fun `the view switch shows also without a saved design`() {
        show(LibraryUiState(isLoading = false))

        assertSwitchShowsSaved()
    }

    @Test
    @Config(qualifiers = "w640dp-h320dp-xhdpi")
    fun `in a low window the empty text can be scrolled into view`() {
        show(LibraryUiState(isLoading = false))

        composeRule.onNodeWithText(EMPTY_HINT).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `the title is a heading`() {
        show(twoSavedDesigns)

        composeRule.onNodeWithText("Library").assert(isHeading())
    }

    @Test
    fun `without a selected tag only the chip All is read as selected and has the check icon`() {
        show(twoSavedDesigns)

        chips.forEach { composeRule.onNodeWithText(it).assert(isRadioButton) }
        composeRule.onNodeWithText(ALL).assertIsSelected()
        composeRule.onNodeWithText("calm").assertIsNotSelected()
        composeRule.onNodeWithText("ocean").assertIsNotSelected()
        assertEquals(listOf(ALL), chips.filter { hasCheckIcon(it) })
    }

    @Test
    fun `with a selected tag only its chip is read as selected and has the check icon`() {
        show(twoSavedDesigns.copy(selectedTag = "ocean"))

        composeRule.onNodeWithText("ocean").assertIsSelected()
        composeRule.onNodeWithText(ALL).assertIsNotSelected()
        composeRule.onNodeWithText("calm").assertIsNotSelected()
        assertEquals(listOf("ocean"), chips.filter { hasCheckIcon(it) })
    }

    @Test
    fun `a tap on a chip asks for its tag, and a tap on All asks for no tag`() {
        show(twoSavedDesigns)

        composeRule.onNodeWithText("ocean").performClick()
        composeRule.onNodeWithText(ALL).performClick()

        assertEquals(listOf("ocean", null), selectedTags)
    }

    @Test
    fun `every chip has room for a finger and shares it with no other chip`() {
        show(twoSavedDesigns)

        val minimum = with(composeRule.density) { 48.dp.toPx() }
        val touchTargets = chips.map { composeRule.onNodeWithText(it).fetchSemanticsNode().touchBoundsInRoot }
        assertTrue(touchTargets.all { it.width >= minimum && it.height >= minimum })
        assertTrue(touchTargets.zipWithNext().none { (left, right) -> left.overlaps(right) })
    }

    @Test
    fun `the chips scroll away with the designs`() {
        val titles = Array(12) { "Design $it" }
        show(twoSavedDesigns.copy(cells = savedCells(*titles)))
        composeRule.onNodeWithText(ALL).assertIsDisplayed()

        composeRule.onRoot().performTouchInput { swipeUp() }

        composeRule.onNodeWithText(ALL).assertIsNotDisplayed()
    }

    private val chips = listOf(ALL, "calm", "ocean")
    private val isSelectedCell = isSelected() and hasContentDescription(", card", substring = true)
    private val isRadioButton = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)

    private fun assertSwitchShowsSaved() {
        composeRule.onNodeWithText("Saved").assert(isRadioButton).assertIsSelected().performClick()
        assertEquals(emptyList(), shownViews)
        composeRule.onNodeWithText("Collections").assert(isRadioButton).assertIsNotSelected().performClick()
        composeRule.onNodeWithText("History").assert(isRadioButton).assertIsNotSelected().performClick()
        assertEquals(listOf(CollectionListNavKey, HistoryNavKey), shownViews)
    }

    private fun hasCheckIcon(label: String): Boolean {
        val chip = composeRule.onNodeWithText(label)
        val chipLeft = chip.fetchSemanticsNode().boundsInRoot.left
        val labelLeft = composeRule.onNodeWithText(label, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.left
        val pixels = chip.captureToImage().toPixelMap()
        val widthBeforeLabel = (labelLeft - chipLeft).toInt()
        return (0..<widthBeforeLabel).any { x -> pixels[x, pixels.height / 2] == checkColor }
    }

    @Test
    fun `the button of the design of the day is there without a saved design and opens it`() {
        show(nothingSaved)

        composeRule.onNodeWithContentDescription(DESIGN_OF_THE_DAY)
            .assertTouchWidthIsEqualTo(48.dp)
            .assertTouchHeightIsEqualTo(48.dp)
            .performClick()

        assertEquals(1, openedDesignsOfTheDay)
    }

    @Test
    fun `a phone without widgets has no button for the design of the day`() {
        show(twoSavedDesigns.copy(showsDesignOfTheDay = false))

        composeRule.onNodeWithContentDescription(DESIGN_OF_THE_DAY).assertDoesNotExist()
    }

    private fun show(state: LibraryUiState, selectedDesign: DesignId? = null) = composeRule.setContent {
        MotifTheme(darkTheme = false) {
            checkColor = MaterialTheme.colorScheme.onSecondaryContainer
            LibraryContent(state = state, selectedDesign = selectedDesign, onIntent = ::record)
        }
    }

    private fun record(intent: LibraryIntent) {
        when (intent) {
            is LibraryIntent.OpenDesign -> clickedDesigns += intent.id
            is LibraryIntent.SetSaved -> savedChanges += intent.id to intent.isSaved
            is LibraryIntent.AddToCollection -> designsToAdd += intent.id
            is LibraryIntent.SelectTag -> selectedTags += intent.tag
            is LibraryIntent.ShowView -> shownViews += intent.key
            LibraryIntent.OpenDesignOfTheDay -> openedDesignsOfTheDay++
        }
    }
}
