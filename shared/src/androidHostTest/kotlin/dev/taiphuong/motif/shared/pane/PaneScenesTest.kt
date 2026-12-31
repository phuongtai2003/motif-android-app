package dev.taiphuong.motif.shared.pane

import androidx.activity.ComponentActivity
import androidx.activity.ComponentDialog
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.create.api.CreateNavKey
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.library.api.AddToCollectionNavKey
import dev.taiphuong.motif.feature.library.api.CollectionListNavKey
import dev.taiphuong.motif.feature.library.api.CollectionNavKey
import dev.taiphuong.motif.feature.library.api.HistoryNavKey
import dev.taiphuong.motif.feature.library.api.LibraryNavKey
import dev.taiphuong.motif.feature.settings.api.SettingsNavKey
import dev.taiphuong.motif.shared.MotifShell
import dev.taiphuong.motif.shared.navigation.rememberBackStacks
import dev.taiphuong.motif.shared.navigation.rememberNavigator
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog

private const val FEED_LIST = "Feed list"
private const val CREATE_PANE = "Create pane"
private const val LIBRARY_LIST = "Library list"
private const val COLLECTION_LIST = "Collection list"
private const val COLLECTION = "Collection"
private const val HISTORY = "History"
private const val SHEET = "Sheet"
private const val DETAIL = "Detail"
private const val SETTINGS = "Settings screen"
private const val PICK_A_DESIGN = "Pick a design"
private const val YOUR_DESIGN_APPEARS_HERE = "Your design appears here"
private const val TWO_PANES_WINDOW = "w1280dp-h800dp-mdpi"
private const val ONE_PANE_WINDOW = "w800dp-h1280dp-mdpi"
private const val PHONE_WINDOW = "w412dp-h915dp-mdpi"

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = TWO_PANES_WINDOW)
class PaneScenesTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var navigator: Navigator

    @Test
    @Config(qualifiers = "w840dp-h900dp-mdpi")
    fun `a window of 840 dp shows a list of 400 dp and Detail in the rest`() = assertPanes(listWidth = 400.dp)

    @Test
    @Config(qualifiers = "w1280dp-h800dp-mdpi")
    fun `a window of 1280 dp shows a list of 600 dp and Detail in the rest`() = assertPanes(listWidth = 600.dp)

    @Test
    @Config(qualifiers = "w1600dp-h1000dp-mdpi")
    fun `a window of 1600 dp shows a list of 800 dp and Detail in the rest`() = assertPanes(listWidth = 800.dp)

    @Test
    @Config(qualifiers = "w839dp-h900dp-mdpi")
    fun `a narrow window shows only Detail, and Back shows the list`() = assertOnePane()

    @Test
    @Config(qualifiers = "w840dp-h479dp-mdpi")
    fun `a low window shows only Detail, and Back shows the list`() = assertOnePane()

    @Test
    @Config(qualifiers = "w840dp-h900dp-mdpi")
    fun `a list without a Detail lies beside Pick a design and is as wide as with one`() {
        show()
        waitForPickADesign()

        composeRule.onNodeWithText(PICK_A_DESIGN).assertIsDisplayed()
        assertEquals(400.dp, boundsOf(FEED_LIST).width)
    }

    @Test
    fun `Pick a design shows only after its wait`() {
        show()
        composeRule.waitForIdle()

        composeRule.mainClock.advanceTimeBy(PickADesignWait.inWholeMilliseconds / 2)

        composeRule.onNodeWithTag(FEED_LIST).assertIsDisplayed()
        composeRule.onNodeWithText(PICK_A_DESIGN).assertDoesNotExist()

        waitForPickADesign()

        composeRule.onNodeWithText(PICK_A_DESIGN).assertIsDisplayed()
    }

    @Test
    fun `Pick a design never shows when a Detail opens during its wait`() {
        show()

        open(DetailNavKey(DesignId(1)))
        waitForPickADesign()

        composeRule.onNodeWithTag(DETAIL).assertIsDisplayed()
        composeRule.onNodeWithText(PICK_A_DESIGN).assertDoesNotExist()
    }

    @Test
    fun `Create without a design lies beside its own text, and its Detail takes that place`() {
        show()
        select(CreateNavKey)
        waitForPickADesign()

        composeRule.onNodeWithTag(CREATE_PANE).assertIsDisplayed()
        composeRule.onNodeWithText(YOUR_DESIGN_APPEARS_HERE).assertIsDisplayed()
        composeRule.onNodeWithText(PICK_A_DESIGN).assertDoesNotExist()

        open(DetailNavKey(DesignId(1)))

        composeRule.onNodeWithTag(CREATE_PANE).assertIsDisplayed()
        composeRule.onNodeWithTag(DETAIL).assertIsDisplayed()
        composeRule.onNodeWithText(YOUR_DESIGN_APPEARS_HERE).assertDoesNotExist()
    }

    @Test
    fun `an opened Detail takes the place of Pick a design`() {
        show()
        waitForPickADesign()

        open(DetailNavKey(DesignId(1)))

        composeRule.onNodeWithTag(FEED_LIST).assertIsDisplayed()
        composeRule.onNodeWithTag(DETAIL).assertIsDisplayed()
        composeRule.onNodeWithText(PICK_A_DESIGN).assertDoesNotExist()
    }

    @Test
    fun `a screen that is no pane is shown alone`() {
        show()

        open(SettingsNavKey)
        waitForPickADesign()

        composeRule.onNodeWithTag(SETTINGS).assertIsDisplayed()
        composeRule.onNodeWithTag(FEED_LIST).assertDoesNotExist()
        composeRule.onNodeWithText(PICK_A_DESIGN).assertDoesNotExist()
    }

    @Test
    fun `Back on Feed with its Detail closes the app`() {
        show()
        open(DetailNavKey(DesignId(1)))

        assertFalse(composeRule.activity.onBackPressedDispatcher.hasEnabledCallbacks())
        pressBack()

        assertTrue(composeRule.activity.isFinishing)
    }

    @Test
    fun `Back on Library with its Detail shows Feed with its own Detail`() {
        show()
        open(DetailNavKey(DesignId(1)))
        select(LibraryNavKey)
        open(DetailNavKey(DesignId(2)))
        composeRule.onNodeWithText("Design 2").assertIsDisplayed()

        pressBack()

        composeRule.onNodeWithText("Feed").assertIsSelected()
        composeRule.onNodeWithTag(FEED_LIST).assertIsDisplayed()
        composeRule.onNodeWithText("Design 1").assertIsDisplayed()
        composeRule.onNodeWithTag(LIBRARY_LIST).assertDoesNotExist()
    }

    @Test
    fun `the same design in Feed and in Library keeps two values`() {
        show()
        open(DetailNavKey(DesignId(1)))
        composeRule.onNodeWithText("Changes: 0").performClick()
        select(LibraryNavKey)

        open(DetailNavKey(DesignId(1)))

        composeRule.onNodeWithText("Changes: 0").assertIsDisplayed()
        select(FeedNavKey)
        composeRule.onNodeWithText("Changes: 1").assertIsDisplayed()
    }

    @Test
    fun `Detail keeps its value when the window turns to one pane and back`() {
        show()
        open(DetailNavKey(DesignId(1)))
        composeRule.onNodeWithText("Changes: 0").performClick()

        turnTo(ONE_PANE_WINDOW)

        composeRule.onNodeWithText("Changes: 1").assertIsDisplayed()
        composeRule.onNodeWithTag(FEED_LIST).assertDoesNotExist()

        turnTo(TWO_PANES_WINDOW)

        composeRule.onNodeWithText("Changes: 1").assertIsDisplayed()
        assertEquals(600.dp, boundsOf(FEED_LIST).width)
    }

    @Test
    @Config(qualifiers = ONE_PANE_WINDOW)
    fun `nothing in Detail gets the focus by itself when the window turns to two panes`() {
        show()
        open(DetailNavKey(DesignId(1)))

        turnTo(TWO_PANES_WINDOW)

        composeRule.onNodeWithTag(DETAIL).assertIsDisplayed()
        composeRule.onAllNodes(isFocused()).assertCountEquals(0)
    }

    @Test
    fun `Back from a collection with its Detail shows Collections over the full width, then Feed`() {
        show()
        openCollectionWithDetail()
        val collection = boundsOf(COLLECTION)
        assertEquals(600.dp, collection.width)
        assertEquals(collection.right, boundsOf(DETAIL).left)

        pressBack()
        waitForPickADesign()

        val collectionList = boundsOf(COLLECTION_LIST)
        assertEquals(collection.left, collectionList.left)
        assertEquals(windowRight(), collectionList.right)
        composeRule.onNodeWithTag(COLLECTION).assertDoesNotExist()
        composeRule.onNodeWithTag(DETAIL).assertDoesNotExist()
        composeRule.onNodeWithText(PICK_A_DESIGN).assertDoesNotExist()
        composeRule.onNodeWithText("Library").assertIsSelected()

        pressBack()

        composeRule.onNodeWithTag(FEED_LIST).assertIsDisplayed()
        composeRule.onNodeWithText("Feed").assertIsSelected()
    }

    @Test
    @Config(qualifiers = "w840dp-h900dp-mdpi")
    fun `a collection without a Detail is a left pane of 400 dp`() {
        show()
        showCollectionList()

        open(CollectionNavKey(CollectionId(1)))
        waitForPickADesign()

        assertEquals(400.dp, boundsOf(COLLECTION).width)
        composeRule.onNodeWithText(PICK_A_DESIGN).assertIsDisplayed()
    }

    @Test
    fun `History is a list with its design beside it, and Back shows Feed`() {
        show()
        select(LibraryNavKey)
        composeRule.runOnIdle { navigator.showAsFirstScreen(HistoryNavKey) }

        open(DetailNavKey(DesignId(1)))

        assertEquals(600.dp, boundsOf(HISTORY).width)
        assertEquals(boundsOf(HISTORY).right, boundsOf(DETAIL).left)
        composeRule.onNodeWithText("Library").assertIsSelected()

        pressBack()

        composeRule.onNodeWithTag(HISTORY).assertDoesNotExist()
        composeRule.onNodeWithTag(FEED_LIST).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = PHONE_WINDOW)
    fun `a phone shows only the Detail of a collection, and Back shows the collection`() {
        show()
        openCollectionWithDetail()
        composeRule.onNodeWithTag(DETAIL).assertIsDisplayed()
        composeRule.onNodeWithTag(COLLECTION).assertDoesNotExist()

        pressBack()

        composeRule.onNodeWithTag(COLLECTION).assertIsDisplayed()
        composeRule.onNodeWithTag(DETAIL).assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = PHONE_WINDOW)
    fun `a sheet lies over Feed and its bar, and Back closes only the sheet`() {
        show()

        open(AddToCollectionNavKey(DesignId(1)))

        composeRule.onNodeWithTag(SHEET).assertIsDisplayed()
        composeRule.onNodeWithTag(FEED_LIST).assertIsDisplayed()
        composeRule.onNodeWithText("Feed").assertIsDisplayed()

        pressBackOnSheet()

        composeRule.onNodeWithTag(SHEET).assertDoesNotExist()
        composeRule.onNodeWithTag(FEED_LIST).assertIsDisplayed()
        assertFalse(composeRule.activity.isFinishing)
    }

    @Test
    @Config(qualifiers = PHONE_WINDOW)
    fun `one Back closes a high sheet that was pulled up`() {
        show()
        open(AddToCollectionNavKey(DesignId(1)))

        composeRule.onNodeWithTag(SHEET).performTouchInput { swipeUp() }
        pressBackOnSheet()

        composeRule.onNodeWithTag(SHEET).assertDoesNotExist()
        composeRule.onNodeWithTag(FEED_LIST).assertIsDisplayed()
    }

    @Test
    fun `a sheet lies over both panes and the rail, and Back closes only the sheet`() {
        show()
        open(DetailNavKey(DesignId(1)))

        open(AddToCollectionNavKey(DesignId(1)))

        composeRule.onNodeWithTag(SHEET).assertIsDisplayed()
        composeRule.onNodeWithTag(FEED_LIST).assertIsDisplayed()
        composeRule.onNodeWithTag(DETAIL).assertIsDisplayed()
        composeRule.onNodeWithText("Feed").assertIsDisplayed()

        pressBackOnSheet()

        composeRule.onNodeWithTag(SHEET).assertDoesNotExist()
        composeRule.onNodeWithTag(FEED_LIST).assertIsDisplayed()
        composeRule.onNodeWithTag(DETAIL).assertIsDisplayed()
    }

    @Test
    fun `the same sheet can be open in Feed and in Library`() {
        show()
        open(AddToCollectionNavKey(DesignId(1)))
        select(LibraryNavKey)

        open(AddToCollectionNavKey(DesignId(1)))

        composeRule.onNodeWithTag(SHEET).assertIsDisplayed()
        composeRule.onNodeWithTag(LIBRARY_LIST).assertIsDisplayed()
    }

    private fun waitForPickADesign() {
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(PickADesignWait.inWholeMilliseconds)
    }

    private fun showCollectionList() {
        select(LibraryNavKey)
        composeRule.runOnIdle { navigator.showAsFirstScreen(CollectionListNavKey) }
    }

    private fun openCollectionWithDetail() {
        showCollectionList()
        open(CollectionNavKey(CollectionId(1)))
        open(DetailNavKey(DesignId(1)))
    }

    private fun assertPanes(listWidth: Dp) {
        show()
        open(DetailNavKey(DesignId(1)))

        val list = boundsOf(FEED_LIST)
        val detail = boundsOf(DETAIL)

        assertEquals(listWidth, list.width)
        assertEquals(list.right, detail.left)
        assertEquals(windowRight(), detail.right)
    }

    private fun assertOnePane() {
        show()
        open(DetailNavKey(DesignId(1)))
        composeRule.onNodeWithTag(DETAIL).assertIsDisplayed()
        composeRule.onNodeWithTag(FEED_LIST).assertDoesNotExist()

        pressBack()

        composeRule.onNodeWithTag(FEED_LIST).assertIsDisplayed()
        composeRule.onNodeWithTag(DETAIL).assertDoesNotExist()
    }

    private fun boundsOf(tag: String) = composeRule.onNodeWithTag(tag).getUnclippedBoundsInRoot()

    private fun windowRight() = composeRule.onRoot().getUnclippedBoundsInRoot().right

    private fun open(key: NavKey) = composeRule.runOnIdle { navigator.navigate(key) }

    private fun select(destination: NavKey) = composeRule.runOnIdle { navigator.selectDestination(destination) }

    private fun pressBack() = composeRule.runOnIdle { composeRule.activity.onBackPressedDispatcher.onBackPressed() }

    private fun pressBackOnSheet() = composeRule.runOnIdle {
        val sheet = ShadowDialog.getLatestDialog() as ComponentDialog
        sheet.onBackPressedDispatcher.onBackPressed()
    }

    private fun turnTo(window: String) {
        RuntimeEnvironment.setQualifiers(window)
        composeRule.activityRule.scenario.recreate()
        show()
    }

    private fun show() = composeRule.runOnUiThread {
        composeRule.activity.setContent {
            MotifTheme(darkTheme = false) { StandInShell(onNavigator = { navigator = it }) }
        }
    }
}

@Composable
private fun StandInShell(onNavigator: (Navigator) -> Unit) {
    val backStacks = rememberBackStacks(FeedNavKey)
    val navigator = rememberNavigator(backStacks, FeedNavKey).also(onNavigator)

    MotifShell(
        navigator = navigator,
        backStacks = backStacks,
        entryProvider = entryProvider {
            entry<FeedNavKey> { StandIn(FEED_LIST) }
            entry<CreateNavKey> { StandIn(CREATE_PANE) }
            entry<LibraryNavKey> { StandIn(LIBRARY_LIST) }
            entry<CollectionListNavKey> { StandIn(COLLECTION_LIST) }
            entry<CollectionNavKey> { StandIn(COLLECTION) }
            entry<HistoryNavKey> { StandIn(HISTORY) }
            entry<AddToCollectionNavKey> { StandIn(SHEET) }
            entry<DetailNavKey> { StandInDetail(it) }
            entry<SettingsNavKey> { StandIn(SETTINGS) }
        },
    )
}

@Composable
private fun StandIn(name: String) = Box(Modifier.fillMaxSize().testTag(name))

@Composable
private fun StandInDetail(key: DetailNavKey, viewModel: StandInViewModel = viewModel()) {
    Box(Modifier.fillMaxSize().testTag(DETAIL)) {
        Slider(value = 0f, onValueChange = {})
        Text("Design ${key.designId.value}")
        Button(onClick = { viewModel.changes++ }) { Text("Changes: ${viewModel.changes}") }
    }
}

internal class StandInViewModel : ViewModel() {
    var changes by mutableIntStateOf(0)
}
