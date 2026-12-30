package dev.taiphuong.motif.feature.library.impl.collectionlist

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.domain.design.model.DesignCollection
import dev.taiphuong.motif.feature.library.api.HistoryNavKey
import dev.taiphuong.motif.feature.library.api.LibraryNavKey
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val EMPTY_TITLE = "No collections yet"
private const val EMPTY_HINT = "Group saved designs by project or mood."
private const val NEW_COLLECTION = "New collection"
private const val SCROLLS_TO_COLLAPSE_THE_BAR_AND_ARRIVE = 2

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class CollectionListScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val noCollections = CollectionListUiState(isLoading = false)
    private val twoCollections = noCollections.copy(
        collections = listOf(
            DesignCollection(CollectionId(2), "Calm moods", designCount = 1),
            DesignCollection(CollectionId(1), "Music app", designCount = 3),
        ),
    )
    private val clickedCollections = mutableListOf<CollectionId>()
    private val typedNames = mutableListOf<String>()
    private val shownViews = mutableListOf<NavKey>()
    private var newCollectionTaps = 0

    @After
    fun finishFrames() = composeRule.waitForIdle()

    @Test
    fun `Collections is the selected view, and a tap on another button asks for that view`() {
        show(twoCollections)

        assertSwitchShowsCollections()
    }

    @Test
    fun `each card reads its name and its number of designs, and opens its collection`() {
        show(twoCollections)

        tapCard("Calm moods", "1 design")
        tapCard("Music app", "3 designs")

        assertEquals(listOf(CollectionId(2), CollectionId(1)), clickedCollections)
        composeRule.onNodeWithText(EMPTY_TITLE).assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "+ar-rEG")
    fun `on a phone in Arabic the number of designs has the digits of the phone`() {
        show(twoCollections)

        composeRule.onNodeWithText("Music app").assertTextEquals("Music app", "٣ designs")
    }

    @Test
    fun `New collection has room for a finger beside the collections`() {
        show(twoCollections)

        assertNewCollectionButton()
    }

    @Test
    fun `without a collection the switch, the empty state and New collection show`() {
        show(noCollections)

        composeRule.onNodeWithText(EMPTY_TITLE).assertIsDisplayed()
        composeRule.onNodeWithText(EMPTY_HINT).assertIsDisplayed()
        assertSwitchShowsCollections()
        assertNewCollectionButton()
    }

    @Test
    fun `while the collections load there is no empty state`() {
        show(CollectionListUiState())

        composeRule.onNodeWithText(EMPTY_TITLE).assertDoesNotExist()
        composeRule.onNodeWithContentDescription(NEW_COLLECTION).assertIsDisplayed()
    }

    @Test
    fun `the last card can be scrolled above New collection`() {
        val collections = List(20) { DesignCollection(CollectionId(it + 1L), "Collection ${it + 1}", designCount = 0) }
        show(noCollections.copy(collections = collections))

        composeRule.onNode(hasScrollToIndexAction()).performScrollToIndex(collections.size)

        val lastCard = composeRule.onNodeWithText("Collection 20").fetchSemanticsNode().boundsInRoot
        val button = composeRule.onNodeWithContentDescription(NEW_COLLECTION).fetchSemanticsNode().boundsInRoot
        assertTrue(lastCard.bottom <= button.top)
    }

    @Test
    fun `the name dialog has its title and gives the typed name to Create`() {
        show(noCollections.copy(isNamingCollection = true))

        composeRule.onNode(hasSetTextAction()).performTextInput("Buttons")
        composeRule.onNodeWithText("Create").performClick()

        assertEquals(listOf("Buttons"), typedNames)
    }

    @Test
    @Config(qualifiers = "w800dp-h915dp-xhdpi")
    fun `the collection that was scrolled to is on top again after a turn to 2 columns and back`() {
        val collections = List(20) { DesignCollection(CollectionId(it + 1L), "Collection ${it + 1}", designCount = 0) }
        var screenWidth = 412.dp
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent {
            MotifTheme(darkTheme = false) {
                CollectionListContent(
                    state = noCollections.copy(collections = collections),
                    onIntent = ::record,
                    modifier = Modifier.width(screenWidth),
                )
            }
        }
        scrollToTopOfGrid("Collection 2")
        val placeBeforeTurn = placeOf("Collection 2")

        screenWidth = 800.dp
        restoration.emulateSavedInstanceStateRestore()
        assertEquals(placeOf("Collection 1").y, placeOf("Collection 2").y)
        screenWidth = 412.dp
        restoration.emulateSavedInstanceStateRestore()

        assertEquals(placeBeforeTurn, placeOf("Collection 2"))
        composeRule.onNodeWithText("Collection 1").assertIsNotDisplayed()
    }

    private fun scrollToTopOfGrid(name: String) {
        val list = composeRule.onNode(hasScrollToIndexAction())
        repeat(SCROLLS_TO_COLLAPSE_THE_BAR_AND_ARRIVE) {
            val distance = placeOf(name).y - list.fetchSemanticsNode().positionInRoot.y
            list.performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, distance) }
            composeRule.waitForIdle()
        }
    }

    private fun placeOf(name: String): Offset =
        composeRule.onNodeWithText(name).fetchSemanticsNode().positionInRoot

    private fun assertSwitchShowsCollections() {
        composeRule.onNodeWithText("Collections").assertIsSelected().performClick()
        assertEquals(emptyList(), shownViews)
        composeRule.onNodeWithText("Saved").assertIsNotSelected().performClick()
        composeRule.onNodeWithText("History").assertIsNotSelected().performClick()
        assertEquals(listOf(LibraryNavKey, HistoryNavKey), shownViews)
    }

    private fun assertNewCollectionButton() {
        composeRule.onNodeWithContentDescription(NEW_COLLECTION).assertHeightIsAtLeast(48.dp).performClick()
        assertEquals(1, newCollectionTaps)
    }

    private fun tapCard(name: String, designCount: String) {
        composeRule.onNodeWithText(name)
            .assertTextEquals(name, designCount)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assertHeightIsAtLeast(48.dp)
            .performClick()
    }

    private fun show(state: CollectionListUiState) {
        composeRule.setContent {
            MotifTheme(darkTheme = false) {
                CollectionListContent(state = state, onIntent = ::record)
            }
        }
    }

    private fun record(intent: CollectionListIntent) {
        when (intent) {
            is CollectionListIntent.OpenCollection -> clickedCollections += intent.id
            is CollectionListIntent.ShowView -> shownViews += intent.key
            CollectionListIntent.StartNaming -> newCollectionTaps++
            is CollectionListIntent.Create -> typedNames += intent.typedName
            CollectionListIntent.DismissNaming -> Unit
        }
    }
}
