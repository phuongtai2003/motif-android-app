package dev.taiphuong.motif.feature.detail.impl.reel

import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.model.DesignList
import dev.taiphuong.motif.core.testing.fake.FakeCollectionRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeScreen
import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeWidgetRepository
import dev.taiphuong.motif.core.testing.fake.widget.FakeWidgetPainter
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.domain.design.usecase.ObserveIdsOfList
import dev.taiphuong.motif.domain.taste.usecase.RateDesign
import dev.taiphuong.motif.domain.widget.usecase.AddWidget
import dev.taiphuong.motif.feature.detail.api.ReelNavKey
import dev.taiphuong.motif.feature.feed.api.LastPageOfFeed
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val STATUS_BAR_DP = 24
private const val PLAY_BUTTON_DP = 56f
private const val FRAMES_TO_REST = 4
private const val LAST_PAGE = "That was the last one"

private object FakeLastPage : LastPageOfFeed {
    @Composable
    override fun LoadByItself(list: DesignList.Feed, designsLeft: Int, lastDesign: DesignId) = Unit

    @Composable
    override fun Content(list: DesignList.Feed, pageActions: List<CustomAccessibilityAction>) =
        Text(LAST_PAGE, Modifier.semantics { customActions = pageActions })
}

private class ChangeableMotion : MotionDurationScale {
    override var scaleFactor by mutableFloatStateOf(1f)
}

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class ReelScreenTest {
    private val motion = ChangeableMotion()

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>(ComposeUiTestConfig(effectContext = motion))

    private val fiveDesigns = (1L..5).map { sampleDesign(it, "Design $it") }
    private val designs = FakeDesignRepository(fiveDesigns)
    private var openedDesign by mutableStateOf(DesignId(3))
    private var isOnLastPage by mutableStateOf(false)
    private val keptPlaces = mutableListOf<Long>()
    private var isCustomizeOpen by mutableStateOf(false)
    private var timesLeft = 0
    private lateinit var inputModeManager: InputModeManager

    @Test
    fun `the reel shows Back, Save, Prompt and Customize, and nothing that changes the design`() {
        show()

        val buttons = composeRule.onAllNodes(hasClickAction()).fetchSemanticsNodes()

        assertEquals(listOf("Back", "Save", "Prompt", "Customize"), buttons.map { it.name() })
        listOf("Back", "Save", "Prompt", "Customize").forEach { button(it).assertIsDisplayed().assertHasClickAction() }
    }

    @Test
    fun `the page is one item for the screen reader with its name and its type`() {
        show()

        page(3).assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Play").assertDoesNotExist()
        composeRule.onNodeWithText("Design 3").assertDoesNotExist()
    }

    @Test
    fun `a widget is one item for the screen reader too`() {
        composeRule.setContent { ReelPicture(reelOf(widgetPage), darkTheme = false) }

        composeRule.onNodeWithContentDescription("Strawberry O'Clock, Widget, playful, pastel").assertIsDisplayed()
        composeRule.onNodeWithText("9:41").assertDoesNotExist()
        composeRule.onNodeWithText("Add to home screen").assertIsDisplayed().assertHasClickAction()
    }

    @Test
    @Config(qualifiers = "w412dp-h412dp-xhdpi")
    fun `in a low and narrow window the widget button in the bar shows only its icon`() {
        composeRule.setContent { ReelPicture(reelOf(widgetPage), darkTheme = false) }

        composeRule.onNodeWithText("Add to home screen").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Add to home screen").assertIsDisplayed().assertHasClickAction()
    }

    @Test
    fun `without a home screen that shows widgets the reel hides Add to home screen`() {
        composeRule.setContent { ReelPicture(reelOf(widgetPage).copy(widgetKinds = emptySet()), darkTheme = false) }

        composeRule.onNodeWithText("Add to home screen").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Add to home screen").assertDoesNotExist()
    }

    @Test
    fun `a hard fling moves by one design`() {
        show()

        composeRule.onRoot().performTouchInput { swipeUp(startY = height * 0.7f, endY = 0f, durationMillis = 40) }
        assertShows(4)

        composeRule.onRoot().performTouchInput {
            swipeDown(startY = height * 0.1f, endY = height * 0.9f, durationMillis = 40)
        }
        assertShows(3)
    }

    @Test
    fun `without animations a quick swipe and a slow drag each show the next design at once`() {
        motion.scaleFactor = 0f
        show()
        val topAtRest = topOf(page(3))
        composeRule.mainClock.autoAdvance = false

        composeRule.onRoot().performTouchInput {
            swipeUp(startY = height * 0.6f, endY = height * 0.4f, durationMillis = 60)
        }
        assertShowsAtOnce(4, topAtRest)

        composeRule.onRoot().performTouchInput {
            swipeUp(startY = height * 0.9f, endY = height * 0.3f, durationMillis = 2_000)
        }
        assertShowsAtOnce(5, topAtRest)
    }

    @Test
    fun `quick swipes that each catch the moving pages move one design each and never show an empty page`() {
        designs.setDesigns((1L..12).map { sampleDesign(it, "Design $it") })
        openedDesign = DesignId(1)
        show()
        composeRule.mainClock.autoAdvance = false

        repeat(8) { swipes ->
            composeRule.onRoot().performTouchInput {
                swipeUp(startY = height * 0.8f, endY = height * 0.2f, durationMillis = 40)
            }
            composeRule.mainClock.advanceTimeBy(100)
            listOf(swipes + 1L, swipes + 2L).forEach { page(it).assertExists() }
        }
        composeRule.mainClock.autoAdvance = true

        composeRule.waitForIdle()
        page(9).assertIsDisplayed()
        assertEquals(DesignId(9), openedDesign)
    }

    @Test
    fun `a step of the mouse wheel moves by one design, however large it is`() {
        show()

        composeRule.onRoot().performMouseInput { scroll(40f) }
        assertShows(4)

        composeRule.onRoot().performMouseInput { scroll(-40f) }
        assertShows(3)
    }

    @Test
    fun `Page Down and the arrow keys move by one design`() {
        show()

        listOf(Key.PageDown to 4L, Key.DirectionDown to 5L, Key.PageUp to 4L, Key.DirectionUp to 3L)
            .forEach { (key, design) ->
                composeRule.onRoot().performKeyInput { pressKey(key) }
                assertShows(design)
            }
    }

    @Test
    fun `the keys still move after a button of the page had the focus`() {
        show()
        composeRule.runOnUiThread { inputModeManager.requestInputMode(InputMode.Keyboard) }
        composeRule.onRoot().performKeyInput { repeat(2) { pressKey(Key.Tab) } }
        composeRule.onAllNodes(isFocused(), useUnmergedTree = true).assertCountEquals(1)

        composeRule.onRoot().performKeyInput { pressKey(Key.PageDown) }
        assertShows(4)
        composeRule.onRoot().performKeyInput { pressKey(Key.PageDown) }

        assertShows(5)
    }

    @Test
    fun `the screen reader can go to the next and the previous design, and not past the ends`() {
        show()
        pageAction(3, "Next design")
        assertShows(4)
        pageAction(4, "Previous design")
        assertShows(3)

        openedDesign = DesignId(5)
        assertEquals(listOf("Next design", "Previous design"), actionsOf(5))
        openedDesign = DesignId(1)
        assertEquals(listOf("Next design"), actionsOf(1))
    }

    @Test
    fun `the last page of Feed has Back alone, stays after a turn, and a swipe goes back to the last design`() {
        openedDesign = DesignId(5)
        show()

        composeRule.onRoot().performTouchInput { swipeUp() }

        composeRule.onNodeWithText(LAST_PAGE).assertIsDisplayed()
        assertEquals(listOf("Previous design"), actionsOf(composeRule.onNodeWithText(LAST_PAGE)))
        composeRule.onAllNodes(hasClickAction()).assertCountEquals(1)
        button("Back").assertIsDisplayed()
        page(5).assertDoesNotExist()
        assertEquals(listOf<Long>(5), keptPlaces)
        assertTrue(isOnLastPage)

        isCustomizeOpen = true
        composeRule.waitForIdle()
        isCustomizeOpen = false
        composeRule.onNodeWithText(LAST_PAGE).assertIsDisplayed()

        composeRule.onRoot().performTouchInput { swipeDown() }

        assertShows(5)
        assertFalse(isOnLastPage)
        composeRule.onNodeWithText(LAST_PAGE).assertDoesNotExist()
    }

    @Test
    fun `a swipe keeps its place once, and a tap in the list jumps without keeping one`() {
        show()

        composeRule.onRoot().performTouchInput { swipeUp() }
        assertShows(4)
        assertEquals(listOf<Long>(4), keptPlaces)

        openedDesign = DesignId(1)

        assertShows(1)
        assertEquals(listOf<Long>(4), keptPlaces)
    }

    @Test
    fun `another design that is tapped while Customize is open shows when the reel is back`() {
        show()
        isCustomizeOpen = true
        composeRule.waitForIdle()

        openedDesign = DesignId(1)
        isCustomizeOpen = false

        assertShows(1)
        assertEquals(emptyList(), keptPlaces)
    }

    @Test
    fun `the opened design and each one that came to rest are marked as seen when the reel is left`() {
        show()
        composeRule.onRoot().performTouchInput { swipeUp() }
        assertShows(4)
        openedDesign = DesignId(1)
        assertShows(1)

        isCustomizeOpen = true
        composeRule.waitForIdle()

        assertEquals(listOf(setOf(DesignId(3), DesignId(4), DesignId(1))), designs.seenWrites.toList())
    }

    @Test
    fun `a tap on a button of the design presses it`() {
        show()

        composeRule.onRoot().performTouchInput {
            down(partOfDesign("Play").center)
            up()
        }

        composeRule.onNodeWithContentDescription("Pause", useUnmergedTree = true).assertIsDisplayed()
        assertShows(3)
    }

    @Test
    fun `a drag that starts on a button of the design moves the page and does not press it`() {
        show()
        val start = partOfDesign("Play").center

        composeRule.onRoot().performTouchInput {
            down(start)
            repeat(10) { moveBy(Offset(0f, -start.y / 12)) }
            up()
        }

        assertShows(4)
        composeRule.onRoot().performTouchInput { swipeDown() }
        assertShows(3)
        composeRule.onNodeWithContentDescription("Pause", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun `the design fits on a phone`() = assertDesignFits(scale = 412f / 360)

    @Test
    @Config(qualifiers = "w915dp-h412dp-xhdpi")
    fun `the design fits on a turned phone`() = assertDesignFits(scale = (412f - 56 - 2 * STATUS_BAR_DP) / 450)

    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun `the design fits on a small phone`() = assertDesignFits(scale = 1f)

    @Test
    @Config(qualifiers = "w600dp-h800dp-xhdpi")
    fun `the design fits on a small tablet`() = assertDesignFits(scale = 1.5f)

    @Test
    @Config(qualifiers = "w915dp-h412dp-xhdpi", fontScale = 2f)
    fun `the design fits on a turned phone with the largest font`() {
        show()
        setStatusBar()

        assertTrue(partOfDesign("Play").bottom <= button("Save").bounds().top)
    }

    @Test
    fun `Save marks the design, and Remove from saved asks when the design is in a collection`() {
        designs.setDesigns(fiveDesigns.map { if (it.id == DesignId(3)) it.copy(collectionCount = 1) else it })
        show()

        button("Save").assertIsOff().performClick().assertIsOn()
        composeRule.onNode(isDialog()).assertDoesNotExist()
        button("Save").performClick()
        composeRule.onNodeWithText("Cancel").performClick()
        button("Save").assertIsOn().performClick()
        composeRule.onNodeWithText("It also leaves its collection.").assertIsDisplayed()
        composeRule.onNodeWithText("Remove").performClick()

        composeRule.onNode(isDialog()).assertDoesNotExist()
        button("Save").assertIsOff()
    }

    @Test
    fun `an accessibility action on Save of a page that still moves asks when its design is in a collection`() {
        val next = DesignId(4)
        designs.setDesigns(fiveDesigns.map { if (it.id == next) it.copy(isSaved = true, collectionCount = 1) else it })
        show()
        composeRule.mainClock.autoAdvance = false
        composeRule.onRoot().performTouchInput {
            swipeUp(startY = height * 0.6f, endY = height * 0.4f, durationMillis = 60)
        }
        composeRule.mainClock.advanceTimeBy(200)

        composeRule.onAllNodesWithContentDescription("Save").onLast().performSemanticsAction(SemanticsActions.OnClick)
        composeRule.mainClock.autoAdvance = true

        composeRule.onNodeWithText("It also leaves its collection.").assertIsDisplayed()
    }

    @Test
    fun `a failed save shows a message`() {
        designs.failsWrites = true
        show()

        button("Save").performClick()

        composeRule.onNodeWithText("Couldn't save").assertIsDisplayed()
        button("Save").assertIsOff()
    }

    @Test
    fun `a design that goes among others shows that it is gone, with Back alone`() {
        show()

        designs.setDesigns(fiveDesigns.filterNot { it.id == DesignId(3) })

        composeRule.onNodeWithText("This design no longer exists").assertIsDisplayed()
        composeRule.onAllNodes(hasClickAction()).assertCountEquals(1)
        button("Back").assertIsDisplayed()
        assertEquals(0, timesLeft)
    }

    @Test
    fun `the reel leaves without a not found text when its only design is gone`() {
        show(DesignList.OnlyThisOne)

        designs.setDesigns(emptyList())
        composeRule.waitForIdle()

        assertEquals(1, timesLeft)
        composeRule.onNodeWithText("This design no longer exists").assertDoesNotExist()
    }

    private fun assertDesignFits(scale: Float) {
        show()
        setStatusBar()
        val play = partOfDesign("Play")
        val density = composeRule.density.density
        val pageHeight = 450 * scale * density
        val roomBelowStatusBar = button("Save").bounds().top - STATUS_BAR_DP * density
        val screenWidth = composeRule.onRoot().bounds().width

        assertEquals(PLAY_BUTTON_DP * scale * density, play.width, absoluteTolerance = 1f)
        assertTrue(pageHeight <= roomBelowStatusBar, "$pageHeight is higher than $roomBelowStatusBar")
        assertTrue(360 * scale * density <= screenWidth + 1)
        assertTrue(play.bottom <= button("Save").bounds().top)
    }

    private fun assertShowsAtOnce(design: Long, topAtRest: Float) {
        repeat(FRAMES_TO_REST) {
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.waitForIdle()
        }
        assertEquals(topAtRest, topOf(page(design)))
        assertEquals(DesignId(design), openedDesign)
    }

    private fun topOf(page: SemanticsNodeInteraction) = page.fetchSemanticsNode().positionInRoot.y

    private fun assertShows(design: Long) {
        composeRule.waitForIdle()
        page(design).assertIsDisplayed()
        (1L..5).filter { it != design }.forEach { page(it).assertDoesNotExist() }
    }

    private fun page(design: Long) = composeRule.onNodeWithContentDescription("Design $design, Card")

    private fun button(name: String) = composeRule.onNodeWithContentDescription(name)

    private fun partOfDesign(name: String): Rect =
        composeRule.onNodeWithContentDescription(name, useUnmergedTree = true).bounds()

    private fun SemanticsNodeInteraction.bounds(): Rect = fetchSemanticsNode().boundsInRoot

    private fun SemanticsNode.name(): String? =
        config.getOrNull(SemanticsProperties.ContentDescription)?.single()

    private fun actionsOf(design: Long): List<String> = actionsOf(page(design))

    private fun actionsOf(page: SemanticsNodeInteraction): List<String> {
        composeRule.waitForIdle()
        return page.fetchSemanticsNode().config[SemanticsActions.CustomActions].map { it.label }
    }

    private fun pageAction(design: Long, label: String) {
        val action = page(design).fetchSemanticsNode().config[SemanticsActions.CustomActions].single {
            it.label == label
        }
        composeRule.runOnUiThread { action.action() }
    }

    private fun setStatusBar() {
        val height = (STATUS_BAR_DP * composeRule.density.density).toInt()
        composeRule.runOnUiThread {
            val insets = WindowInsetsCompat.Builder()
                .setInsets(WindowInsetsCompat.Type.statusBars(), Insets.of(0, height, 0, 0))
                .build()
            ViewCompat.dispatchApplyWindowInsets(composeRule.activity.window.decorView, insets)
        }
        composeRule.waitForIdle()
    }

    private fun show(list: DesignList = DesignList.Feed(type = null)) {
        val collections = FakeCollectionRepository(fiveDesigns)
        val templates = FakeTemplateRepository()
        val homeScreen = FakeHomeScreen()
        val viewModel = ReelViewModel(
            designRepository = designs,
            templateRepository = templates,
            observeIdsOfList = ObserveIdsOfList(designs, collections),
            rateDesign = RateDesign(designs, collections, templates, FakeTasteRepository()),
            homeScreen = homeScreen,
            addWidget = AddWidget(FakeHomeWidgetRepository(), FakeWidgetPainter(), homeScreen),
            key = ReelNavKey(openedDesign, list),
        )
        composeRule.setContent {
            inputModeManager = LocalInputModeManager.current
            MotifTheme(darkTheme = false) {
                if (!isCustomizeOpen) {
                    ReelScreen(
                        viewModel = viewModel,
                        openedDesign = openedDesign,
                        isOnLastPage = isOnLastPage,
                        lastPageOfFeed = FakeLastPage,
                        onKeepPlace = { id, isLastPage ->
                            keptPlaces += id.value
                            openedDesign = id
                            isOnLastPage = isLastPage
                        },
                        onNavigate = {},
                        onGoBack = {},
                        onLeaveMissingDesign = { timesLeft++ },
                    )
                }
            }
        }
        composeRule.waitForIdle()
    }
}
