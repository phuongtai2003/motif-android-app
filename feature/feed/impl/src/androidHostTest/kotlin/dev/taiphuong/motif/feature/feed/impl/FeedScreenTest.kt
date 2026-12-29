package dev.taiphuong.motif.feature.feed.impl

import androidx.activity.ComponentActivity
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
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
import dev.taiphuong.motif.domain.design.model.ComponentType
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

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
    private val selectedTypes = mutableListOf<ComponentType?>()
    private var settingsClicks = 0

    private val chips = listOf("All", "Cards", "Buttons")
    private val isRadioButton = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)
    private val isSelectedCell = isSelected() and !isRadioButton
    private val isGrid = hasScrollToIndexAction() and
        SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)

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
        show(tidalGlass, lemonPress, selectedDesign = lemonPress.id)

        composeRule.onAllNodes(isSelectedCell).assertCountEquals(1)
        composeRule.onNodeWithContentDescription("Lemon Press, button").assertIsSelected()
    }

    @Test
    fun `without a selected design no cell is read as selected`() {
        show(tidalGlass, lemonPress)

        composeRule.onAllNodes(isSelectedCell).assertCountEquals(0)
    }

    @Test
    fun `no cell is read as selected when the selected design is of another type`() {
        show(
            feedStateOf(listOf(lemonPress)).copy(selectedType = ComponentType.BUTTON),
            listOf(lemonPress),
            tidalGlass.id,
        )

        composeRule.onAllNodes(isSelectedCell).assertCountEquals(0)
    }

    @Test
    fun `the bar shows All and each type with a template, and only All is selected and has the check`() {
        show(tidalGlass, lemonPress)

        chips.forEach { composeRule.onNodeWithText(it).assertIsDisplayed().assert(isRadioButton) }
        composeRule.onNodeWithText("All").assertIsSelected()
        assertEquals(listOf("All"), chips.filter { hasIcon(it) })
        composeRule.onAllNodes(isRadioButton).assertCountEquals(chips.size)
        composeRule.onAllNodes(isRadioButton and isSelected()).assertCountEquals(1)
    }

    @Test
    fun `a tap on a chip asks for its type, and a tap on All asks for every type`() {
        show(tidalGlass, lemonPress)

        composeRule.onNodeWithText("Buttons").performClick()
        composeRule.onNodeWithText("All").performClick()

        assertEquals(listOf(ComponentType.BUTTON, null), selectedTypes)
    }

    @Test
    fun `another type starts at the top of its designs`() {
        var state by mutableStateOf(feedStateOf(manyDesigns.toList()))
        composeRule.setContent { Feed(state, manyDesigns.toList()) }
        composeRule.onNode(isGrid).performScrollToIndex(manyDesigns.lastIndex)
        composeRule.onNodeWithContentDescription("Design 0, card").assertDoesNotExist()

        state = state.copy(selectedType = ComponentType.CARD)

        composeRule.onNodeWithContentDescription("Design 0, card").assertIsDisplayed()
    }

    @Test
    fun `a tap beside the chips does not open the card hidden behind the bar`() {
        show(*manyDesigns)
        composeRule.onNode(isGrid).performScrollToIndex(manyDesigns.lastIndex)
        val chip = composeRule.onNodeWithText("Buttons").fetchSemanticsNode().boundsInRoot
        val besideTheChips = Offset(screen().right - 40, chip.center.y)
        val cards = composeRule.onAllNodes(hasContentDescription(", card", substring = true)).fetchSemanticsNodes()
        assertTrue(cards.any { besideTheChips in it.boundsInRoot })

        composeRule.onRoot().performTouchInput { click(besideTheChips) }

        assertEquals(emptyList(), clickedDesigns)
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
        composeRule.onNode(isGrid).performScrollToIndex(manyDesigns.lastIndex)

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
        show(isLoading = true)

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
        show(onModelBenchmarkClick = { clicks++ })

        composeRule.onNodeWithContentDescription("Model benchmark").performClick()

        assertEquals(1, clicks)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `the last card ends above the navigation bar`() {
        show(*manyDesigns)
        setSystemBars(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, BAR_SIZE))

        composeRule.onNode(isGrid).performScrollToIndex(manyDesigns.lastIndex)

        assertTrue(boundsOf("Design ${manyDesigns.lastIndex}, card").bottom <= screen().bottom - BAR_SIZE)
    }

    @Test
    fun `the cards, the chips and the settings button stay clear of a cutout at the side`() {
        show(tidalGlass, lemonPress)
        setSystemBars(WindowInsetsCompat.Type.displayCutout(), Insets.of(BAR_SIZE, 0, BAR_SIZE, 0))

        assertTrue(boundsOf("Tidal Glass, card").left >= BAR_SIZE)
        assertTrue(boundsOf("Lemon Press, button").right <= screen().right - BAR_SIZE)
        assertTrue(boundsOf("Settings").right <= screen().right - BAR_SIZE)
        assertTrue(composeRule.onNodeWithText("All").fetchSemanticsNode().boundsInRoot.left >= BAR_SIZE)
    }

    @Test
    fun `every control has a touch target of at least 48 dp that it shares with no other control`() {
        show(tidalGlass, lemonPress, onModelBenchmarkClick = {})

        composeRule.assertControlsHaveRoomForAFinger()
    }

    private fun show(
        vararg cells: DesignCell,
        isLoading: Boolean = false,
        selectedDesign: DesignId? = null,
        onModelBenchmarkClick: (() -> Unit)? = null,
    ) {
        val state = feedStateOf(cells.toList()).copy(isLoading = isLoading)
        show(state, cells.toList(), selectedDesign, onModelBenchmarkClick)
    }

    private fun show(
        state: FeedUiState,
        cells: List<DesignCell>,
        selectedDesign: DesignId? = null,
        onModelBenchmarkClick: (() -> Unit)? = null,
    ) = composeRule.setContent { Feed(state, cells, selectedDesign, onModelBenchmarkClick) }

    @Composable
    private fun Feed(
        state: FeedUiState,
        cells: List<DesignCell>,
        selectedDesign: DesignId? = null,
        onModelBenchmarkClick: (() -> Unit)? = null,
    ) = MotifTheme {
        FeedScreen(
            state = state,
            cells = cells.asLoadedPages(),
            selectedDesign = selectedDesign,
            onDesignClick = { clickedDesigns += it },
            onSavedChange = { id, isSaved -> savedChanges += id to isSaved },
            onAddToCollection = { designsToAdd += it },
            onTypeSelect = { selectedTypes += it },
            onSettingsClick = { settingsClicks++ },
            onModelBenchmarkClick = onModelBenchmarkClick,
        )
    }

    private fun hasIcon(chip: String): Boolean {
        val chipLeft = composeRule.onNodeWithText(chip).fetchSemanticsNode().boundsInRoot.left
        val label = composeRule.onNodeWithText(chip, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        return label.left - chipLeft >= with(composeRule.density) { FilterChipDefaults.IconSize.toPx() }
    }

    private fun setSystemBars(type: Int, size: Insets) = composeRule.runOnUiThread {
        val insets = WindowInsetsCompat.Builder().setInsets(type, size).build()
        ViewCompat.dispatchApplyWindowInsets(composeRule.activity.window.decorView, insets)
    }

    private fun screen(): Rect = composeRule.onRoot().fetchSemanticsNode().boundsInRoot

    private fun boundsOf(description: String): Rect =
        composeRule.onNodeWithContentDescription(description).fetchSemanticsNode().boundsInRoot
}
