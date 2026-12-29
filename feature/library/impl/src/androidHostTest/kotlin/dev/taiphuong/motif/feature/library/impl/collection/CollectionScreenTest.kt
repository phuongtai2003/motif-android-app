package dev.taiphuong.motif.feature.library.impl.collection

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTouchHeightIsEqualTo
import androidx.compose.ui.test.assertTouchWidthIsEqualTo
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.feature.library.impl.savedCells
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val EMPTY_TITLE = "This collection is empty"
private const val DELETE_TITLE = "Delete \"Music app\"?"

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class CollectionScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val twoDesigns = CollectionUiState(
        name = "Music app",
        cells = savedCells("Tidal Glass", "Slow Harbor").map { it.copy(collectionCount = 1) },
        isLoading = false,
    )
    private val actions = mutableListOf<CollectionAction>()
    private val clickedDesigns = mutableListOf<DesignId>()
    private val designsToAdd = mutableListOf<DesignId>()
    private var backTaps = 0

    @Test
    fun `the name is a heading, and Back and More options have room for a finger`() {
        show(twoDesigns)

        composeRule.onNodeWithText("Music app").assert(isHeading())
        listOf("Back", "More options").forEach {
            composeRule.onNodeWithContentDescription(it)
                .assertHasClickAction()
                .assertTouchWidthIsEqualTo(48.dp)
                .assertTouchHeightIsEqualTo(48.dp)
        }

        composeRule.onNodeWithContentDescription("Back").performClick()
        assertEquals(1, backTaps)
    }

    @Test
    fun `Rename in More options asks for the name dialog`() {
        show(twoDesigns)

        pickFromMoreOptions("Rename")

        assertEquals(listOf<CollectionAction>(CollectionAction.StartRename), actions)
    }

    @Test
    fun `the name dialog starts with the name of today and gives the typed one`() {
        show(twoDesigns.copy(isRenaming = true))

        composeRule.onNodeWithText("Rename collection").assertIsDisplayed()
        composeRule.onNode(hasSetTextAction()).assert(hasText("Music app"))
        composeRule.onNodeWithText("Save").performClick()

        assertEquals(listOf<CollectionAction>(CollectionAction.Rename("Music app")), actions)
    }

    @Test
    fun `Delete asks with the name first, and only its button deletes`() {
        show(twoDesigns)

        pickFromMoreOptions("Delete")
        composeRule.onNodeWithText(DELETE_TITLE).assertIsDisplayed()
        composeRule.onNodeWithText("Its designs stay saved.").assertIsDisplayed()
        composeRule.onNodeWithText("Cancel").performClick()
        composeRule.onNode(isDialog()).assertDoesNotExist()
        assertEquals(emptyList(), actions)

        pickFromMoreOptions("Delete")
        composeRule.onNodeWithText("Delete").performClick()

        composeRule.onNode(isDialog()).assertDoesNotExist()
        assertEquals(listOf<CollectionAction>(CollectionAction.Delete), actions)
    }

    @Test
    fun `the open delete dialog stays when the screen is made again`() {
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent { Screen(twoDesigns) }
        pickFromMoreOptions("Delete")

        restoration.emulateSavedInstanceStateRestore()

        composeRule.onNodeWithText(DELETE_TITLE).assertIsDisplayed()
    }

    @Test
    fun `the menu of a cell takes its design out of the collection or adds it to another`() {
        show(twoDesigns)

        pickFromCellMenu("Remove from this collection")
        pickFromCellMenu("Add to collection")

        assertEquals(listOf<CollectionAction>(CollectionAction.RemoveDesign(DesignId(2))), actions)
        assertEquals(listOf(DesignId(2)), designsToAdd)
    }

    @Test
    fun `the save button asks before the design leaves its collections`() {
        show(twoDesigns)

        composeRule.onAllNodesWithContentDescription("Save")[0].performClick()
        assertEquals(emptyList(), actions)
        composeRule.onNodeWithText("Remove").performClick()

        assertEquals(listOf<CollectionAction>(CollectionAction.SetSaved(DesignId(1), isSaved = false)), actions)
    }

    @Test
    fun `only the selected cell is read as selected, and a tap on a cell opens its design`() {
        show(twoDesigns, selectedDesign = DesignId(2))

        composeRule.onAllNodes(isSelected()).assertCountEquals(1)
        composeRule.onNodeWithContentDescription("Slow Harbor, card").assertIsSelected()
        composeRule.onNodeWithContentDescription("Tidal Glass, card").performClick()

        assertEquals(listOf(DesignId(1)), clickedDesigns)
    }

    @Test
    fun `an empty collection says so and how to fill it`() {
        show(CollectionUiState(name = "Music app", isLoading = false))

        composeRule.onNodeWithText(EMPTY_TITLE).assertIsDisplayed()
        composeRule.onNodeWithText("Long-press a design and pick Add to collection.").assertIsDisplayed()
    }

    @Test
    fun `while loading the collection does not say that it is empty`() {
        show(CollectionUiState())

        composeRule.onNodeWithText(EMPTY_TITLE).assertDoesNotExist()
    }

    @Test
    fun `each message shows in a snackbar and is dismissed once`() {
        var state by mutableStateOf(twoDesigns)
        composeRule.setContent { Screen(state) }

        state = twoDesigns.copy(message = CollectionMessage.COULD_NOT_DELETE)
        composeRule.onNodeWithText("Couldn't delete").assertIsDisplayed()

        state = twoDesigns.copy(message = CollectionMessage.COULD_NOT_REMOVE)
        composeRule.onNodeWithText("Couldn't remove").assertIsDisplayed()

        assertEquals(List(2) { CollectionAction.DismissMessage }, actions.toList())
    }

    private fun pickFromMoreOptions(entry: String) {
        composeRule.onNodeWithContentDescription("More options").performClick()
        composeRule.onNodeWithText(entry).performClick()
    }

    private fun pickFromCellMenu(entry: String) {
        composeRule.onNodeWithContentDescription("Slow Harbor, card").performTouchInput { longClick() }
        composeRule.onNodeWithText(entry).performClick()
    }

    private fun show(state: CollectionUiState, selectedDesign: DesignId? = null) =
        composeRule.setContent { Screen(state, selectedDesign) }

    @Composable
    private fun Screen(state: CollectionUiState, selectedDesign: DesignId? = null) {
        MotifTheme(darkTheme = false) {
            CollectionScreen(
                state = state,
                selectedDesign = selectedDesign,
                onBack = { backTaps++ },
                onDesignClick = { clickedDesigns += it },
                onAddToCollection = { designsToAdd += it },
                onAction = { actions += it },
            )
        }
    }
}
