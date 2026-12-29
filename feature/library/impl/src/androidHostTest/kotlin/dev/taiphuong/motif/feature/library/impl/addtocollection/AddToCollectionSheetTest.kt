package dev.taiphuong.motif.feature.library.impl.addtocollection

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.domain.design.model.DesignCollection
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val NEW_COLLECTION = "New collection"
private const val NO_COLLECTIONS = "No collections yet"

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class AddToCollectionSheetTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val changes = mutableListOf<Pair<CollectionId, Boolean>>()
    private var newCollectionTaps = 0
    private val twoCollections = AddToCollectionUiState(
        collections = listOf(
            DesignCollection(CollectionId(2), "Music app", designCount = 4),
            DesignCollection(CollectionId(1), "Calm moods", designCount = 1),
        ),
        collectionsOfDesign = setOf(CollectionId(2)),
        isLoading = false,
    )

    @Test
    fun `the title is a heading, and New collection is the first row`() {
        show(twoCollections)

        composeRule.onNodeWithText("Add to collection").assert(isHeading())
        val newCollection = composeRule.onNodeWithText(NEW_COLLECTION).assert(hasRole(Role.Button))
        assertTrue(newCollection.getUnclippedBoundsInRoot().bottom <= row("Music app").getUnclippedBoundsInRoot().top)
    }

    @Test
    fun `a collection is one checkbox that reads its name, its number of designs and its state`() {
        show(twoCollections)

        row("Music app").assert(hasRole(Role.Checkbox)).assertTextEquals("Music app", "4 designs").assertIsOn()
        row("Calm moods").assert(hasRole(Role.Checkbox)).assertTextEquals("Calm moods", "1 design").assertIsOff()
    }

    @Test
    @Config(qualifiers = "+ar-rEG")
    fun `on a phone in Arabic a row reads its number of designs in the digits of the phone`() {
        show(twoCollections)

        row("Music app").assertTextEquals("Music app", "٤ designs")
    }

    @Test
    fun `a tap at either end of a row asks for the other state`() {
        show(twoCollections)

        row("Music app").performTouchInput { click(centerLeft) }
        row("Calm moods").performTouchInput { click(centerRight - Offset(1f, 0f)) }

        assertEquals(listOf(CollectionId(2) to false, CollectionId(1) to true), changes)
    }

    @Test
    fun `every row has room for a finger`() {
        show(twoCollections)

        listOf(NEW_COLLECTION, "Music app", "Calm moods").forEach { row(it).assertHeightIsAtLeast(48.dp) }
    }

    @Test
    fun `without a collection the sheet says so below New collection`() {
        show(AddToCollectionUiState(isLoading = false))

        composeRule.onNodeWithText(NEW_COLLECTION).assertIsDisplayed()
        composeRule.onNodeWithText(NO_COLLECTIONS).assertIsDisplayed()
    }

    @Test
    fun `while loading the sheet does not say that there is no collection`() {
        show(AddToCollectionUiState(isLoading = true))

        composeRule.onNodeWithText(NO_COLLECTIONS).assertDoesNotExist()
    }

    @Test
    fun `a long list scrolls to its last collection`() {
        val collections = List(30) { DesignCollection(CollectionId(it + 1L), "Collection $it", designCount = 0) }
        show(AddToCollectionUiState(collections = collections, isLoading = false))

        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Collection 29"))

        row("Collection 29").assertIsDisplayed()
    }

    @Test
    fun `a tap on New collection asks for the dialog, which shows only while a collection is named`() {
        show(twoCollections)

        composeRule.onNodeWithText(NEW_COLLECTION).performClick()

        assertEquals(1, newCollectionTaps)
        composeRule.onNode(isDialog()).assertDoesNotExist()
    }

    @Test
    fun `the dialog lies over the sheet while a collection is named`() {
        show(twoCollections.copy(isNamingCollection = true))

        composeRule.onNode(isDialog()).assertIsDisplayed()
        composeRule.onNodeWithText("Create").assertIsDisplayed()
    }

    private fun row(name: String): SemanticsNodeInteraction = composeRule.onNodeWithText(name)

    private fun hasRole(role: Role) = SemanticsMatcher.expectValue(SemanticsProperties.Role, role)

    private fun show(state: AddToCollectionUiState) = composeRule.setContent {
        MotifTheme(darkTheme = false) {
            AddToCollectionContent(state = state, onIntent = ::record)
        }
    }

    private fun record(intent: AddToCollectionIntent) {
        when (intent) {
            is AddToCollectionIntent.SetInCollection -> changes += intent.id to intent.holdsDesign
            AddToCollectionIntent.StartNaming -> newCollectionTaps++
            is AddToCollectionIntent.Create -> Unit
            AddToCollectionIntent.DismissNaming -> Unit
        }
    }
}
