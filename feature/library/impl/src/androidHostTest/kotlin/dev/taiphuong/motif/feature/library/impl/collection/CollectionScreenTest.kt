package dev.taiphuong.motif.feature.library.impl.collection

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fake.FakeCollectionRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.domain.design.usecase.RenameCollection
import dev.taiphuong.motif.domain.taste.usecase.RateDesign
import dev.taiphuong.motif.feature.library.api.CollectionNavKey
import dev.taiphuong.motif.feature.library.impl.savedCells
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val EMPTY_TITLE = "This collection is empty"
private const val DELETE_TITLE = "Delete \"Music app\"?"
private const val MILLIS_UNTIL_SNACKBAR_IS_GONE = 5_000L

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
    private val intents = mutableListOf<CollectionIntent>()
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

        assertEquals(listOf<CollectionIntent>(CollectionIntent.StartRename), intents)
    }

    @Test
    fun `the name dialog starts with the name of today and gives the typed one`() {
        show(twoDesigns.copy(isRenaming = true))

        composeRule.onNodeWithText("Rename collection").assertIsDisplayed()
        composeRule.onNode(hasSetTextAction()).assert(hasText("Music app"))
        composeRule.onNodeWithText("Save").performClick()

        assertEquals(listOf<CollectionIntent>(CollectionIntent.Rename("Music app")), intents)
    }

    @Test
    fun `Delete asks with the name first, and only its button deletes`() {
        show(twoDesigns)

        pickFromMoreOptions("Delete")
        composeRule.onNodeWithText(DELETE_TITLE).assertIsDisplayed()
        composeRule.onNodeWithText("Its designs stay saved.").assertIsDisplayed()
        composeRule.onNodeWithText("Cancel").performClick()
        composeRule.onNode(isDialog()).assertDoesNotExist()
        assertEquals(emptyList(), intents)

        pickFromMoreOptions("Delete")
        composeRule.onNodeWithText("Delete").performClick()

        composeRule.onNode(isDialog()).assertDoesNotExist()
        assertEquals(listOf<CollectionIntent>(CollectionIntent.Delete), intents)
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

        assertEquals(listOf<CollectionIntent>(CollectionIntent.RemoveDesign(DesignId(2))), intents)
        assertEquals(listOf(DesignId(2)), designsToAdd)
    }

    @Test
    fun `the save button asks before the design leaves its collections`() {
        show(twoDesigns)

        composeRule.onAllNodesWithContentDescription("Save")[0].performClick()
        assertEquals(emptyList(), intents)
        composeRule.onNodeWithText("Remove").performClick()

        assertEquals(listOf<CollectionIntent>(CollectionIntent.SetSaved(DesignId(1), isSaved = false)), intents)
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
    fun `each message shows in a snackbar`() {
        val designs = listOf(sampleDesign(1, "Tidal Glass"))
        val collections = FakeCollectionRepository(designs)
        runBlocking {
            collections.create("Music app")
            collections.addDesign(CollectionId(1), DesignId(1))
        }
        val templates = FakeTemplateRepository(listOf(musicCard03))
        val viewModel = CollectionViewModel(
            collections,
            templates,
            RenameCollection(collections),
            RateDesign(FakeDesignRepository(designs), collections, templates, FakeTasteRepository()),
            CollectionNavKey(CollectionId(1)),
        )
        composeRule.setContent {
            MotifTheme(darkTheme = false) {
                CollectionScreen(
                    viewModel = viewModel,
                    openDesign = null,
                    designToShow = null,
                    isOnTop = true,
                    onShowDetail = {},
                    onNavigate = {},
                    onGoBack = {},
                )
            }
        }
        collections.failsWrites = true

        composeRule.runOnUiThread { viewModel.onIntent(CollectionIntent.Delete) }
        composeRule.onNodeWithText("Couldn't delete").assertIsDisplayed()

        composeRule.runOnUiThread { viewModel.onIntent(CollectionIntent.RemoveDesign(DesignId(1))) }
        composeRule.onNodeWithText("Couldn't remove").assertIsDisplayed()
        composeRule.mainClock.advanceTimeBy(MILLIS_UNTIL_SNACKBAR_IS_GONE)
        composeRule.onNodeWithText("Couldn't remove").assertDoesNotExist()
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
            CollectionContent(
                state = state,
                snackbarHostState = remember { SnackbarHostState() },
                selectedDesign = selectedDesign,
                onIntent = ::record,
            )
        }
    }

    private fun record(intent: CollectionIntent) {
        when (intent) {
            is CollectionIntent.OpenDesign -> clickedDesigns += intent.id
            is CollectionIntent.AddToCollection -> designsToAdd += intent.id
            CollectionIntent.GoBack -> backTaps++
            else -> intents += intent
        }
    }
}
