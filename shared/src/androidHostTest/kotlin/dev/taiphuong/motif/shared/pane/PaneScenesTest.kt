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
import androidx.compose.ui.test.junit4.StateRestorationTester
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
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.model.DesignList
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.create.api.CreateNavKey
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import dev.taiphuong.motif.feature.detail.api.PromptNavKey
import dev.taiphuong.motif.feature.detail.api.ReelNavKey
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.library.api.AddToCollectionNavKey
import dev.taiphuong.motif.feature.library.api.CollectionListNavKey
import dev.taiphuong.motif.feature.library.api.CollectionNavKey
import dev.taiphuong.motif.feature.library.api.HistoryNavKey
import dev.taiphuong.motif.feature.library.api.LibraryNavKey
import dev.taiphuong.motif.feature.practice.api.PracticeNavKey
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
private const val PRACTICE = "Practice screen"
private const val SHEET = "Sheet"
private const val REEL = "Reel"
private const val CUSTOMIZE = "Customize"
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
    fun `a window of 840 dp shows a list of 400 dp and the reel in the rest`() = assertPanes(listWidth = 400.dp)

    @Test
    @Config(qualifiers = "w1280dp-h800dp-mdpi")
    fun `a window of 1280 dp shows a list of 600 dp and the reel in the rest`() = assertPanes(listWidth = 600.dp)

    @Test
    @Config(qualifiers = "w1600dp-h1000dp-mdpi")
    fun `a window of 1600 dp shows a list of 800 dp and the reel in the rest`() = assertPanes(listWidth = 800.dp)

    @Test
    @Config(qualifiers = "w839dp-h900dp-mdpi")
    fun `a narrow window shows only the reel, and Back shows the list`() = assertOnePane()

    @Test
    @Config(qualifiers = "w840dp-h479dp-mdpi")
    fun `a low window shows only the reel, and Back shows the list`() = assertOnePane()

    @Test
    @Config(qualifiers = "w840dp-h900dp-mdpi")
    fun `a list without a reel lies beside Pick a design and is as wide as with one`() {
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
    fun `Pick a design never shows when a reel opens during its wait`() {
        show()

        open(reelKey(1))
        waitForPickADesign()

        composeRule.onNodeWithTag(REEL).assertIsDisplayed()
        composeRule.onNodeWithText(PICK_A_DESIGN).assertDoesNotExist()
    }

    @Test
    fun `Create without a design lies beside its own text, and its reel takes that place`() {
        show()
        select(CreateNavKey)
        waitForPickADesign()

        composeRule.onNodeWithTag(CREATE_PANE).assertIsDisplayed()
        composeRule.onNodeWithText(YOUR_DESIGN_APPEARS_HERE).assertIsDisplayed()
        composeRule.onNodeWithText(PICK_A_DESIGN).assertDoesNotExist()

        open(reelKey(1))

        composeRule.onNodeWithTag(CREATE_PANE).assertIsDisplayed()
        composeRule.onNodeWithTag(REEL).assertIsDisplayed()
        composeRule.onNodeWithText(YOUR_DESIGN_APPEARS_HERE).assertDoesNotExist()
    }

    @Test
    fun `an opened reel takes the place of Pick a design`() {
        show()
        waitForPickADesign()

        open(reelKey(1))

        composeRule.onNodeWithTag(FEED_LIST).assertIsDisplayed()
        composeRule.onNodeWithTag(REEL).assertIsDisplayed()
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
    fun `Practice fills the window beside the rail also below the prompt sheet`() {
        show()
        select(PracticeNavKey)
        waitForPickADesign()
        val windowWidth = windowRight()
        assertEquals(windowWidth - 96.dp, boundsOf(PRACTICE).width)

        open(PromptNavKey(DesignId(1)))

        composeRule.onNodeWithTag(SHEET).assertIsDisplayed()
        assertEquals(windowWidth - 96.dp, boundsOf(PRACTICE).width)
        composeRule.onNodeWithText(PICK_A_DESIGN).assertDoesNotExist()
    }

    @Test
    fun `Back on Feed with its reel closes the app`() {
        show()
        open(reelKey(1))

        assertFalse(composeRule.activity.onBackPressedDispatcher.hasEnabledCallbacks())
        pressBack()

        assertTrue(composeRule.activity.isFinishing)
    }

    @Test
    fun `Back on Library with its reel shows Feed with its own reel`() {
        show()
        open(reelKey(1))
        select(LibraryNavKey)
        open(reelKey(2))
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
        open(reelKey(1))
        composeRule.onNodeWithText("Changes: 0").performClick()
        select(LibraryNavKey)

        open(reelKey(1))

        composeRule.onNodeWithText("Changes: 0").assertIsDisplayed()
        select(FeedNavKey)
        composeRule.onNodeWithText("Changes: 1").assertIsDisplayed()
    }

    @Test
    fun `the reel keeps its value when the window turns to one pane and back`() {
        show()
        open(reelKey(1))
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
    fun `nothing in the reel gets the focus by itself when the window turns to two panes`() {
        show()
        open(reelKey(1))

        turnTo(TWO_PANES_WINDOW)

        composeRule.onNodeWithTag(REEL).assertIsDisplayed()
        composeRule.onAllNodes(isFocused()).assertCountEquals(0)
    }

    @Test
    fun `Back from a collection with its reel shows Collections over the full width, then Feed`() {
        show()
        openCollectionWithReel()
        val collection = boundsOf(COLLECTION)
        assertEquals(600.dp, collection.width)
        assertEquals(collection.right, boundsOf(REEL).left)

        pressBack()
        waitForPickADesign()

        val collectionList = boundsOf(COLLECTION_LIST)
        assertEquals(collection.left, collectionList.left)
        assertEquals(windowRight(), collectionList.right)
        composeRule.onNodeWithTag(COLLECTION).assertDoesNotExist()
        composeRule.onNodeWithTag(REEL).assertDoesNotExist()
        composeRule.onNodeWithText(PICK_A_DESIGN).assertDoesNotExist()
        composeRule.onNodeWithText("Library").assertIsSelected()

        pressBack()

        composeRule.onNodeWithTag(FEED_LIST).assertIsDisplayed()
        composeRule.onNodeWithText("Feed").assertIsSelected()
    }

    @Test
    @Config(qualifiers = "w840dp-h900dp-mdpi")
    fun `a collection without a reel is a left pane of 400 dp`() {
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

        open(reelKey(1))

        assertEquals(600.dp, boundsOf(HISTORY).width)
        assertEquals(boundsOf(HISTORY).right, boundsOf(REEL).left)
        composeRule.onNodeWithText("Library").assertIsSelected()

        pressBack()

        composeRule.onNodeWithTag(HISTORY).assertDoesNotExist()
        composeRule.onNodeWithTag(FEED_LIST).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = PHONE_WINDOW)
    fun `a phone shows only the reel of a collection, and Back shows the collection`() {
        show()
        openCollectionWithReel()
        composeRule.onNodeWithTag(REEL).assertIsDisplayed()
        composeRule.onNodeWithTag(COLLECTION).assertDoesNotExist()

        pressBack()

        composeRule.onNodeWithTag(COLLECTION).assertIsDisplayed()
        composeRule.onNodeWithTag(REEL).assertDoesNotExist()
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
        open(reelKey(1))

        open(AddToCollectionNavKey(DesignId(1)))

        composeRule.onNodeWithTag(SHEET).assertIsDisplayed()
        composeRule.onNodeWithTag(FEED_LIST).assertIsDisplayed()
        composeRule.onNodeWithTag(REEL).assertIsDisplayed()
        composeRule.onNodeWithText("Feed").assertIsDisplayed()

        pressBackOnSheet()

        composeRule.onNodeWithTag(SHEET).assertDoesNotExist()
        composeRule.onNodeWithTag(FEED_LIST).assertIsDisplayed()
        composeRule.onNodeWithTag(REEL).assertIsDisplayed()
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

    @Test
    @Config(qualifiers = PHONE_WINDOW)
    fun `Back from Customize shows the same design of the reel, then Back shows the list`() {
        show()
        open(reelKey(1))
        composeRule.onNodeWithText("Changes: 0").performClick()
        composeRule.runOnIdle { navigator.changeKey(reelKey(1), reelKey(2)) }
        open(DetailNavKey(DesignId(2)))
        composeRule.onNodeWithTag(CUSTOMIZE).assertIsDisplayed()

        pressBack()

        composeRule.onNodeWithTag(CUSTOMIZE).assertDoesNotExist()
        composeRule.onNodeWithText("Design 2").assertIsDisplayed()
        composeRule.onNodeWithText("Changes: 1").assertIsDisplayed()

        pressBack()

        composeRule.onNodeWithTag(FEED_LIST).assertIsDisplayed()
        assertFalse(composeRule.activity.isFinishing)
    }

    @Test
    fun `Back from Customize beside the list shows the same design of the reel, then Back closes the app`() {
        show()
        open(reelKey(1))
        composeRule.runOnIdle { navigator.changeKey(reelKey(1), reelKey(2)) }
        open(DetailNavKey(DesignId(2)))
        composeRule.onNodeWithTag(CUSTOMIZE).assertIsDisplayed()
        composeRule.onNodeWithTag(FEED_LIST).assertIsDisplayed()

        pressBack()

        composeRule.onNodeWithTag(CUSTOMIZE).assertDoesNotExist()
        composeRule.onNodeWithText("Design 2").assertIsDisplayed()
        assertFalse(composeRule.activity.isFinishing)

        pressBack()

        assertTrue(composeRule.activity.isFinishing)
    }

    @Test
    fun `another design that is tapped in the list closes Customize and shows in the same reel`() {
        show()
        open(reelKey(1))
        composeRule.onNodeWithText("Changes: 0").performClick()
        open(DetailNavKey(DesignId(1)))

        composeRule.runOnIdle { navigator.showDetail(reelKey(5)) }

        composeRule.onNodeWithTag(CUSTOMIZE).assertDoesNotExist()
        composeRule.onNodeWithTag(FEED_LIST).assertIsDisplayed()
        composeRule.onNodeWithText("Design 5").assertIsDisplayed()
        composeRule.onNodeWithText("Changes: 1").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = PHONE_WINDOW)
    fun `the prompt lies over the reel, and Back closes only the prompt`() {
        show()
        open(reelKey(1))

        open(PromptNavKey(DesignId(1)))
        composeRule.onNodeWithTag(SHEET).assertIsDisplayed()
        composeRule.onNodeWithTag(REEL).assertIsDisplayed()
        pressBackOnSheet()

        composeRule.onNodeWithTag(SHEET).assertDoesNotExist()
        composeRule.onNodeWithTag(REEL).assertIsDisplayed()
    }

    @Test
    fun `the design that a swipe showed is there again after a restart, for each kind of list`() {
        val lists = listOf(
            DesignList.Feed(type = null),
            DesignList.Feed(ComponentType.BUTTON),
            DesignList.Saved("warm"),
            DesignList.InCollection(CollectionId(3)),
            DesignList.History,
            DesignList.OnlyThisOne,
        )
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent { MotifTheme(darkTheme = false) { StandInShell(onNavigator = { navigator = it }) } }

        lists.forEach { list ->
            composeRule.runOnIdle { navigator.showDetail(ReelNavKey(DesignId(1), list)) }
            composeRule.runOnIdle { navigator.changeKey(ReelNavKey(DesignId(1), list), ReelNavKey(DesignId(2), list)) }

            restoration.emulateSavedInstanceStateRestore()

            composeRule.onNodeWithText("Design 2").assertIsDisplayed()
            composeRule.runOnIdle { assertEquals(ReelNavKey(DesignId(2), list), navigator.currentKey) }
        }
    }

    private fun waitForPickADesign() {
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(PickADesignWait.inWholeMilliseconds)
    }

    private fun showCollectionList() {
        select(LibraryNavKey)
        composeRule.runOnIdle { navigator.showAsFirstScreen(CollectionListNavKey) }
    }

    private fun openCollectionWithReel() {
        showCollectionList()
        open(CollectionNavKey(CollectionId(1)))
        open(reelKey(1))
    }

    private fun assertPanes(listWidth: Dp) {
        show()
        open(reelKey(1))

        val list = boundsOf(FEED_LIST)
        val reel = boundsOf(REEL)

        assertEquals(listWidth, list.width)
        assertEquals(list.right, reel.left)
        assertEquals(windowRight(), reel.right)
    }

    private fun assertOnePane() {
        show()
        open(reelKey(1))
        composeRule.onNodeWithTag(REEL).assertIsDisplayed()
        composeRule.onNodeWithTag(FEED_LIST).assertDoesNotExist()

        pressBack()

        composeRule.onNodeWithTag(FEED_LIST).assertIsDisplayed()
        composeRule.onNodeWithTag(REEL).assertDoesNotExist()
    }

    private fun boundsOf(tag: String) = composeRule.onNodeWithTag(tag).getUnclippedBoundsInRoot()

    private fun windowRight() = composeRule.onRoot().getUnclippedBoundsInRoot().right

    private fun reelKey(design: Long) = ReelNavKey(DesignId(design), DesignList.Feed(type = null))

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
            entry<PracticeNavKey> { StandIn(PRACTICE) }
            entry<AddToCollectionNavKey> { StandIn(SHEET) }
            entry<DetailNavKey> { StandIn(CUSTOMIZE) }
            entry<PromptNavKey> { StandIn(SHEET) }
            entry<ReelNavKey>(clazzContentKey = { "reel ${it.list}" }) { StandInReel(it) }
            entry<SettingsNavKey> { StandIn(SETTINGS) }
        },
    )
}

@Composable
private fun StandIn(name: String) = Box(Modifier.fillMaxSize().testTag(name))

@Composable
private fun StandInReel(key: ReelNavKey, viewModel: StandInViewModel = viewModel()) {
    Box(Modifier.fillMaxSize().testTag(REEL)) {
        Slider(value = 0f, onValueChange = {})
        Text("Design ${key.designId.value}")
        Button(onClick = { viewModel.changes++ }) { Text("Changes: ${viewModel.changes}") }
    }
}

internal class StandInViewModel : ViewModel() {
    var changes by mutableIntStateOf(0)
}
