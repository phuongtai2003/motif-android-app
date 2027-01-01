package dev.taiphuong.motif.feature.feed.impl

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.model.typesInFeed
import dev.taiphuong.motif.core.navigation.LocalShowsTwoPanes
import dev.taiphuong.motif.core.testing.fake.FakeCollectionRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakePhoneCondition
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.generation.arrange.ArrangeDesign
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.engine.RestReason
import dev.taiphuong.motif.domain.generation.loadmore.LoadMore
import dev.taiphuong.motif.domain.generation.loadmore.LoadMoreState
import dev.taiphuong.motif.domain.generation.usecase.FillFeedPage
import dev.taiphuong.motif.domain.generation.usecase.GenerateRecipe
import dev.taiphuong.motif.domain.taste.rule.OneTasteChangeAtATime
import dev.taiphuong.motif.domain.taste.usecase.AddQuickMix
import dev.taiphuong.motif.domain.taste.usecase.PlanFeedPage
import dev.taiphuong.motif.domain.taste.usecase.RateDesign
import dev.taiphuong.motif.domain.taste.usecase.ReadTastes
import dev.taiphuong.motif.domain.taste.usecase.StartFeedAgain
import dev.taiphuong.motif.feature.feed.impl.component.FeedFooter
import dev.taiphuong.motif.feature.feed.impl.component.LoadMoreFooter
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val BAR_SIZE = 100
private const val HIDDEN = "Hidden from Feed"
private const val START_AGAIN_FAILURE = "Couldn't fill Feed again. Your designs are still here."

private data class FooterState(
    val mix: MixState = MixState.READY,
    val loadMore: LoadMoreState = LoadMoreState.Paused,
    val canArrange: Boolean = false,
)

private const val READY_LINE =
    "Load more adds 20 new designs, some of them written by the model. Quick mix adds 20 at once."
private const val ARRANGED_READY_LINE =
    "Load more lets the model make 20 new designs, one by one. Quick mix adds 20 at once."
private const val BATTERY_SAVER_LINE = "The phone is saving battery, so the rest was mixed without the model."
private const val NOT_STORED_LINE = "Couldn't add designs. Check the free space on this phone."

private val lineOfEachFooter: Map<FooterState, String> = mapOf(
    FooterState() to READY_LINE,
    FooterState(canArrange = true) to ARRANGED_READY_LINE,
    FooterState(MixState.WORKING) to "Mixing 20 designs",
    FooterState(MixState.ADDED) to READY_LINE,
    FooterState(MixState.FAILED) to NOT_STORED_LINE,
    FooterState(MixState.WORKING, LoadMoreState.Working(7)) to "7 of 20 designs ready",
    FooterState(MixState.ADDED, LoadMoreState.Done(RestReason.BATTERY_SAVER)) to BATTERY_SAVER_LINE,
) + mapOf(
    LoadMoreState.Ready to "0 of 20 designs ready",
    LoadMoreState.Working(0) to "0 of 20 designs ready",
    LoadMoreState.Working(7) to "7 of 20 designs ready",
    LoadMoreState.Done(null) to "0 of 20 designs ready",
    LoadMoreState.Done(RestReason.BATTERY_SAVER) to BATTERY_SAVER_LINE,
    LoadMoreState.Failed(FailureReason.OUT_OF_MEMORY) to
        "Not enough free memory for the model. Close other apps and try again.",
    LoadMoreState.Failed(FailureReason.NO_SPACE) to
        "Not enough space for the model. Free up some space and try again.",
    LoadMoreState.Failed(FailureReason.TIMED_OUT) to "The model took too long and stopped. Try again.",
    LoadMoreState.Failed(FailureReason.ENGINE_HUNG) to "The model doesn't stop. Close Motif and open it again.",
    LoadMoreState.Failed(FailureReason.UNKNOWN) to "The model stopped. Try again.",
    LoadMoreState.NotStored to NOT_STORED_LINE,
).mapKeys { (loadMore, _) -> FooterState(loadMore = loadMore) }

private const val MILLIS_UNTIL_SEEN = 1_500L

@RunWith(RobolectricTestRunner::class)
class FeedScreenTest {
    @get:Rule(order = AROUND_COMPOSE_RULE)
    val emptyMainThread = EmptyMainThread()

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val tidalGlass = cardCell(1, "Tidal Glass")
    private val lemonPress = buttonCell(2, "Lemon Press")
    private val manyDesigns = Array(30) { index -> cardCell(index + 1L, "Design $index") }
    private val clickedDesigns = mutableListOf<DesignId>()
    private val savedChanges = mutableListOf<Pair<DesignId, Boolean>>()
    private val seenDesigns = mutableListOf<DesignId>()
    private val designsToAdd = mutableListOf<DesignId>()
    private val selectedTypes = mutableListOf<ComponentType?>()
    private val shownDetails = mutableListOf<DesignId>()
    private val designs = FakeDesignRepository(
        listOf(
            Design(tidalGlass.id, tidalGlass.recipe),
            Design(lemonPress.id, lemonPress.recipe),
            Design(DesignId(3), tidalGlass.recipe.copy(title = "Slow Harbor")),
        ),
        listOf(musicCard03, ctaButton01),
    )
    private val tasteSettings = FakeTasteSettingsRepository()
    private var settingsClicks = 0
    private var quickMixClicks = 0
    private var loadMoreClicks = 0
    private var cancelClicks = 0
    private var timesNearEnd = 0

    private val firstChips = listOf("All", "Screens", "Cards", "Buttons")
    private val otherChips = listOf(
        "Inputs",
        "Toggles",
        "Navigation bars",
        "Lists",
        "Charts",
        "Loaders",
        "Date pickers",
        "Empty states",
    )
    private val isRadioButton = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)
    private val isSelectedCell = isSelected() and !isRadioButton
    private val isLoadingIndicator = hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)
    private val isLiveMessage = SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite)
    private val isTypeBar = hasScrollToIndexAction() and
        SemanticsMatcher.keyIsDefined(SemanticsProperties.HorizontalScrollAxisRange)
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
    fun `the bar shows All and each of the 11 types, and only All is selected and has the check`() {
        show(tidalGlass, lemonPress)

        composeRule.onAllNodes(isRadioButton and isSelected()).assertCountEquals(1)
        composeRule.onNodeWithText("All").assertIsSelected()
        val chips = firstChips + otherChips
        val chipsWithCheck = chips.filterIndexed { index, chip ->
            composeRule.onNode(isTypeBar).performScrollToIndex(index)
            composeRule.onNodeWithText(chip).assertIsDisplayed().assert(isRadioButton)
            hasIcon(chip)
        }
        assertEquals(listOf("All"), chipsWithCheck)
        assertEquals(typesInFeed.size + 1, chips.size)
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
    fun `a fresh start of the same type starts at the top`() {
        var feedNumber by mutableLongStateOf(1)
        val cells = manyDesigns.toList()
        composeRule.setContent { Feed(feedStateOf(cells).copy(feedNumber = feedNumber), cells) }
        composeRule.onNode(isGrid).performScrollToIndex(manyDesigns.lastIndex)

        feedNumber++

        composeRule.onNodeWithContentDescription("Design 0, card").assertIsDisplayed()
    }

    @Test
    fun `a tap beside the chips does not open the card hidden behind the bar`() {
        show(*manyDesigns)
        composeRule.onNode(isGrid).performScrollToIndex(manyDesigns.lastIndex)
        val chip = composeRule.onNodeWithText("Buttons").fetchSemanticsNode().boundsInRoot
        val besideTheChips = Offset(chip.right + 4, chip.center.y)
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
    @Config(qualifiers = "w412dp-h915dp")
    fun `a failure without designs shows its line and Retry under the chips`() {
        showWithMix(MixState.FAILED, cells = emptyList())

        composeRule.onNodeWithText(lineOf(MixState.FAILED)).assertIsDisplayed()
        firstChips.forEach { composeRule.onNodeWithText(it).assertIsDisplayed() }
        composeRule.assertControlsHaveRoomForAFinger()
        composeRule.onNodeWithText("Retry").performClick()

        assertEquals(1, quickMixClicks)
    }

    @Test
    fun `without a design and a failure the loading indicator comes after 300 ms`() {
        listOf(MixState.READY, MixState.WORKING, MixState.ADDED).forEach { assertTrue(FeedUiState(mix = it).isLoading) }
        showWithMix(MixState.WORKING, cells = emptyList())
        firstChips.forEach { composeRule.onNodeWithText(it).assertIsDisplayed() }

        composeRule.mainClock.advanceTimeBy(250)
        composeRule.onAllNodes(isLoadingIndicator, useUnmergedTree = true).assertCountEquals(0)
        composeRule.mainClock.advanceTimeBy(100)

        composeRule.onAllNodes(isLoadingIndicator, useUnmergedTree = true).assertCountEquals(1)
        composeRule.onNodeWithText("Retry").assertDoesNotExist()
    }

    @Test
    fun `a tap on the settings button calls its click`() {
        show(tidalGlass)

        composeRule.onNodeWithContentDescription("Settings").performClick()

        assertEquals(1, settingsClicks)
    }

    @Test
    fun `without a click handler the model benchmark button is hidden`() {
        show(tidalGlass)

        composeRule.onNodeWithContentDescription("Model benchmark").assertDoesNotExist()
    }

    @Test
    fun `with a click handler a tap on the model benchmark button calls it`() {
        var clicks = 0
        show(tidalGlass, onModelBenchmarkClick = { clicks++ })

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

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `the footer in the middle under all columns has a button and a line for each state of the mix`() {
        val mix = showWithMix(MixState.READY)

        MixState.entries.forEach { state ->
            mix.changeTo(state)

            val button = composeRule.onNodeWithText(if (state == MixState.FAILED) "Retry" else "Quick mix")
            button.assertIsDisplayed()
            assertEquals(listOf(lineOf(state)), MixState.entries.map(::lineOf).distinct().filter(::isShown))
            assertEquals(
                middleOfAllColumns(),
                button.fetchSemanticsNode().boundsInRoot.center.x,
                absoluteTolerance = 1f,
            )
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `Quick mix is off at once while it works and shows the loading indicator after 300 ms`() {
        val mix = showWithMix(MixState.READY)
        composeRule.onNodeWithText("Quick mix").assertIsEnabled()

        mix.changeTo(MixState.WORKING)
        composeRule.onNodeWithText("Quick mix").assertIsNotEnabled()

        composeRule.mainClock.advanceTimeBy(250)
        composeRule.onAllNodes(isLoadingIndicator, useUnmergedTree = true).assertCountEquals(0)
        composeRule.mainClock.advanceTimeBy(100)
        composeRule.onAllNodes(isLoadingIndicator, useUnmergedTree = true).assertCountEquals(1)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `a tap on Quick mix and a tap on Retry ask for a quick mix`() {
        val mix = showWithMix(MixState.READY)
        composeRule.assertControlsHaveRoomForAFinger()
        composeRule.onNodeWithText("Quick mix").performClick()
        assertEquals(1, quickMixClicks)

        mix.changeTo(MixState.FAILED)
        composeRule.onNodeWithText("Retry").performClick()

        assertEquals(2, quickMixClicks)
    }

    @Test
    fun `a screen reader hears that 20 designs were added only while the mix is added`() {
        val mix = showWithMix(MixState.READY)

        val statesWithMessage = MixState.entries.filter { state ->
            mix.changeTo(state)
            composeRule.onAllNodesWithContentDescription("20 designs added").fetchSemanticsNodes().isNotEmpty()
        }
        assertEquals(listOf(MixState.ADDED), statesWithMessage)

        mix.changeTo(MixState.ADDED)
        val message = composeRule.onNodeWithContentDescription("20 designs added").fetchSemanticsNode()
        assertEquals(LiveRegionMode.Polite, message.config[SemanticsProperties.LiveRegion])
        assertTrue(message.boundsInRoot.width > 0 && message.boundsInRoot.height > 0)
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun `the footer has one height of at least 112 dp in each state and grows with the font`() {
        var mix by mutableStateOf(MixState.READY)
        var fontScale by mutableFloatStateOf(1f)
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                MotifTheme { FeedFooter(mix, onQuickMix = {}, Modifier.width(328.dp).testTag("footer")) }
            }
        }

        val heights = listOf(1f, 2f).map { scale ->
            fontScale = scale
            MixState.entries.map { state ->
                mix = state
                showChangedState()
                composeRule.onNodeWithTag("footer").fetchSemanticsNode().size.height
            }.distinct().single()
        }

        assertEquals(with(composeRule.density) { 112.dp.roundToPx() }, heights.first())
        assertTrue(heights.last() > heights.first())
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `with a model each state has its own buttons and one line`() {
        val state = showWithModel()
        composeRule.assertControlsHaveRoomForAFinger()

        lineOfEachFooter.forEach { (footer, line) ->
            state.changeTo(footer)

            assertEquals(listOf(line), lineOfEachFooter.values.distinct().filter(::isShown))
            val buttons = listOf("Load more", "Cancel", "Quick mix", "Retry").filter(::isShown)
            val showsPage = "designs ready" in line
            assertEquals(listOf(if (showsPage) "Cancel" else "Load more", "Quick mix"), buttons)
            composeRule.assertControlsHaveRoomForAFinger()
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `the buttons ask for a page and a quick mix and a cancel also where another state keeps its room`() {
        val state = showWithModel()
        composeRule.onNodeWithText("Load more").performClick()
        composeRule.onNodeWithText("Quick mix").performClick()
        val loadMore = composeRule.onNodeWithText("Load more").fetchSemanticsNode().boundsInRoot
        val quickMix = composeRule.onNodeWithText("Quick mix").fetchSemanticsNode().boundsInRoot

        state.changeTo(FooterState(loadMore = LoadMoreState.Working(7)))
        val shownButtons = listOf("Cancel", "Quick mix")
            .map { composeRule.onNodeWithText(it).fetchSemanticsNode().boundsInRoot }
        listOf(loadMore, quickMix).forEach { place ->
            val besideTheButtons = listOf(place.topLeft + Offset(4f, 8f), place.topRight + Offset(-4f, 8f))
                .filter { corner -> shownButtons.none { corner in it } }
            composeRule.onRoot().performTouchInput { besideTheButtons.forEach { click(it) } }
        }
        composeRule.onNodeWithText("Cancel").performClick()
        composeRule.onNodeWithText("Quick mix").performClick()

        assertEquals(listOf(1, 2, 1), listOf(loadMoreClicks, quickMixClicks, cancelClicks))
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `while Quick mix works both buttons are off and only its own shows that it loads`() {
        val state = showWithModel()

        state.changeTo(FooterState(MixState.WORKING))
        composeRule.mainClock.advanceTimeBy(350)

        listOf("Load more", "Quick mix").forEach { composeRule.onNodeWithText(it).assertIsNotEnabled() }
        composeRule.onAllNodes(isLoadingIndicator, useUnmergedTree = true).assertCountEquals(1)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `the bar moves without a value at first and then says how much is ready`() {
        val state = showWithModel()

        state.changeTo(FooterState(loadMore = LoadMoreState.Working(0)))
        composeRule.onAllNodes(isLoadingIndicator).assertCountEquals(1)
        state.changeTo(FooterState(loadMore = LoadMoreState.Working(7)))

        composeRule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(0.35f, 0f..1f))).assertIsDisplayed()
        composeRule.onAllNodes(isLoadingIndicator).assertCountEquals(0)
    }

    @Test
    fun `Feed asks for the next page near its end only while one may start by itself`() {
        val state = showWithModel()
        listOf(LoadMoreState.Paused, LoadMoreState.Working(7), LoadMoreState.NotStored).forEach {
            state.changeTo(FooterState(loadMore = it))
        }
        assertEquals(0, timesNearEnd)

        state.changeTo(FooterState(loadMore = LoadMoreState.Done(mixedBecause = null)))

        assertEquals(1, timesNearEnd)
    }

    @Test
    fun `only the footer of a running page animates`() {
        val state = showWithModel()

        val writesWithoutPage = stateWritesInASecond()
        state.changeTo(FooterState(loadMore = LoadMoreState.Working(7)))
        val writesWithPage = stateWritesInASecond()

        assertEquals(0, writesWithoutPage)
        assertTrue(writesWithPage > 0)
    }

    @Test
    fun `a screen reader hears how a page or a mix ended and nothing while a page runs`() {
        val state = showWithModel()
        val messages = lineOfEachFooter.keys.associateWith { footer ->
            state.changeTo(footer)
            composeRule.onAllNodes(isLiveMessage).fetchSemanticsNodes()
                .map { it.config[SemanticsProperties.ContentDescription].single() }
        }

        val designsAdded = listOf(
            FooterState(mix = MixState.ADDED),
            FooterState(MixState.ADDED, LoadMoreState.Done(RestReason.BATTERY_SAVER)),
            FooterState(loadMore = LoadMoreState.Done(mixedBecause = null)),
        )
        val nothingToSay = listOf(
            FooterState(),
            FooterState(canArrange = true),
            FooterState(mix = MixState.WORKING),
            FooterState(MixState.WORKING, LoadMoreState.Working(7)),
            FooterState(loadMore = LoadMoreState.Ready),
            FooterState(loadMore = LoadMoreState.Working(0)),
            FooterState(loadMore = LoadMoreState.Working(7)),
        )
        val expected = lineOfEachFooter.mapValues { (footer, line) ->
            when (footer) {
                in designsAdded -> listOf("20 designs added")
                in nothingToSay -> emptyList()
                else -> listOf(line)
            }
        }
        assertEquals(expected, messages)
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun `the footer with a model has one height of at least 112 dp at every width and font size`() {
        var footer by mutableStateOf(FooterState())
        var look by mutableStateOf(328 to 1f)
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            val (width, fontScale) = look
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                MotifTheme {
                    val size = Modifier.requiredWidth(width.dp).testTag("footer")
                    LoadMoreFooter(footer.mix, footer.loadMore, footer.canArrange, {}, {}, {}, size)
                }
            }
        }

        listOf(200 to 1f, 328 to 1f, 768 to 1f, 200 to 2f, 328 to 2f, 768 to 2f).forEach { newLook ->
            look = newLook
            val heights = lineOfEachFooter.keys.map { state ->
                footer = state
                showChangedState()
                composeRule.onNodeWithTag("footer").fetchSemanticsNode().size.height
            }.distinct()

            assertEquals(1, heights.size, "$newLook: $heights")
            assertTrue(heights.single() >= with(composeRule.density) { 112.dp.roundToPx() })
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `Undo within 10 seconds brings a hidden design back to its place`() {
        showScreen()
        val placeBefore = boundsOf("Tidal Glass, card")

        pickNotForMe("Tidal Glass, card")
        composeRule.onNodeWithText(HIDDEN).assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Tidal Glass, card").assertDoesNotExist()
        composeRule.mainClock.advanceTimeBy(9_000)
        composeRule.onNodeWithText("Undo").performClick()

        assertEquals(placeBefore, boundsOf("Tidal Glass, card"))
        composeRule.onNodeWithText(HIDDEN).assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `after 10 seconds Undo is gone and the design stays hidden`() {
        showScreen()

        pickNotForMe("Tidal Glass, card")
        composeRule.mainClock.advanceTimeBy(11_000)

        composeRule.onNodeWithText("Undo").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Tidal Glass, card").assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `Undo after a second Not for me brings only the second design back`() {
        showScreen()

        pickNotForMe("Tidal Glass, card")
        pickNotForMe("Lemon Press, button")
        composeRule.onNodeWithText("Undo").performClick()

        composeRule.onNodeWithContentDescription("Lemon Press, button").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Tidal Glass, card").assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `a design that can't be hidden stays, and an Undo that failed is offered again`() {
        showScreen()
        designs.failsWrites = true
        pickNotForMe("Tidal Glass, card")
        composeRule.onNodeWithText("Couldn't hide this design").assertIsDisplayed()
        composeRule.onNodeWithText("Undo").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Tidal Glass, card").assertIsDisplayed()

        designs.failsWrites = false
        pickNotForMe("Tidal Glass, card")
        designs.failsWrites = true
        composeRule.onNodeWithText("Undo").performClick()
        composeRule.onNodeWithText("Couldn't bring this design back").assertIsDisplayed()
        designs.failsWrites = false
        composeRule.onNodeWithText("Undo").performClick()

        composeRule.onNodeWithContentDescription("Tidal Glass, card").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `the snackbar is above the navigation bar`() {
        showScreen()
        setSystemBars(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, BAR_SIZE))

        pickNotForMe("Tidal Glass, card")

        val undo = composeRule.onNodeWithText("Undo").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue(undo.bottom <= screen().bottom - BAR_SIZE)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `in two panes the open design stays open when it is hidden and when it comes back`() {
        showScreen(showsTwoPanes = true)
        assertEquals(listOf(tidalGlass.id), shownDetails)

        pickNotForMe("Tidal Glass, card")
        composeRule.onNodeWithContentDescription("Tidal Glass, card").assertDoesNotExist()
        assertEquals(listOf(tidalGlass.id), shownDetails)
        composeRule.onNodeWithText("Undo").performClick()

        composeRule.onNodeWithContentDescription("Tidal Glass, card").assertIsSelected()
        assertEquals(listOf(tidalGlass.id), shownDetails)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `in two panes a first design without a cell is not opened, and the next one with a cell is`() {
        val lost = Design(DesignId(9), tidalGlass.recipe.copy(template = "deleted_01"))
        designs.setDesigns(listOf(lost, Design(lemonPress.id, lemonPress.recipe)))
        showScreen(showsTwoPanes = true)
        composeRule.waitForIdle()
        assertEquals(emptyList(), shownDetails)

        designs.setDesigns(listOf(Design(lemonPress.id, lemonPress.recipe)))
        composeRule.waitForIdle()

        assertEquals(listOf(lemonPress.id), shownDetails)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `a fresh start that failed leaves the designs and says so, and Retry starts the feed again`() = runTest {
        tasteSettings.setWantsFreshFeed(true)
        designs.failsWrites = true
        showScreen()
        waitForText(START_AGAIN_FAILURE)
        composeRule.onNodeWithContentDescription("Tidal Glass, card").assertIsDisplayed()

        designs.failsWrites = false
        composeRule.onNodeWithText("Retry").performClick()

        composeRule.waitUntil {
            composeRule.onAllNodesWithContentDescription("Tidal Glass, card").fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithText(START_AGAIN_FAILURE).assertDoesNotExist()
        assertEquals(1, designs.freshPages.size)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `a feed that was scrolled down on Cards shows the first new design and All after a fresh start`() = runTest {
        designs.setDesigns(manyDesigns.map { Design(it.id, it.recipe) })
        showScreen()
        composeRule.onNodeWithText("Cards").performClick()
        composeRule.onNode(isGrid).performScrollToIndex(manyDesigns.lastIndex)
        composeRule.onNodeWithContentDescription("Design 0, card").assertDoesNotExist()

        tasteSettings.setWantsFreshFeed(true)
        pauseAndResume()
        composeRule.waitUntil { designs.freshPages.isNotEmpty() }
        val firstNewDesign = designs.freshPages.single().first().title
        waitForText(firstNewDesign)

        composeRule.onNodeWithText("All").assertIsSelected()
        composeRule.onNodeWithText(firstNewDesign).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `a page that can't be written has Retry in the footer also when the feed shows again`() {
        designs.failsWrites = true
        showScreen()
        composeRule.onNodeWithText("Quick mix").performClick()
        waitForText("Retry")

        pauseAndResume()

        composeRule.onNodeWithText(lineOf(MixState.FAILED)).assertIsDisplayed()
        composeRule.onNodeWithText("Retry").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `a fresh start after the end of the process shows the first new design`() = runTest {
        tasteSettings.setWantsFreshFeed(true)
        val restoration = StateRestorationTester(composeRule)
        var viewModel = newViewModel()
        restoration.setContent {
            MotifTheme {
                FeedScreen(viewModel, openDesign = null, designToShow = null, isOnTop = true, { _, _ ->
                }, {}, onModelBenchmarkClick = null)
            }
        }
        composeRule.waitUntil { designs.freshPages.size == 1 }
        waitForText(designs.freshPages.last().first().title)
        composeRule.onNode(isGrid).performTouchInput {
            repeat(2) { swipe(Offset(centerX, height * 0.8f), Offset(centerX, height * 0.4f), durationMillis = 600) }
        }
        composeRule.waitForIdle()

        viewModel = newViewModel()
        restoration.emulateSavedInstanceStateRestore()
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(1_000)
        tasteSettings.setWantsFreshFeed(true)
        pauseAndResume()
        composeRule.waitUntil { designs.freshPages.size == 2 }
        composeRule.mainClock.advanceTimeBy(1_000)
        composeRule.waitForIdle()

        composeRule.onNodeWithText(designs.freshPages.last().first().title).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `a new day starts a scrolled feed at the top with All and its title in full`() = runTest {
        designs.setDesigns(manyDesigns.map { Design(it.id, it.recipe) })
        showScreen()
        val titleHeight = heightOfTitle()
        composeRule.onNodeWithText("Cards").performClick()
        swipeUpInGrid()
        composeRule.onNodeWithContentDescription("Design 0, card").assertDoesNotExist()

        designs.startNewDay(emptyList())
        composeRule.waitForIdle()

        composeRule.onNodeWithText("All").assertIsSelected()
        composeRule.onNodeWithContentDescription("Design 0, card").assertIsDisplayed()
        assertEquals(titleHeight, heightOfTitle())
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp")
    fun `designs that were seen are written when the feed leaves the screen`() {
        showScreen()
        composeRule.mainClock.advanceTimeBy(MILLIS_UNTIL_SEEN)
        composeRule.waitForIdle()
        assertEquals(emptyList(), designs.seenWrites)

        composeRule.activityRule.scenario.moveToState(Lifecycle.State.STARTED)

        assertEquals(listOf(setOf(tidalGlass.id, lemonPress.id, DesignId(3))), designs.seenWrites)
    }

    private fun swipeUpInGrid() = composeRule.onNode(isGrid).performTouchInput {
        repeat(3) { swipe(Offset(centerX, height * 0.8f), Offset(centerX, height * 0.3f), durationMillis = 600) }
    }

    private fun heightOfTitle(): Float = composeRule.onNodeWithText("Cards").fetchSemanticsNode().boundsInRoot.top

    private fun pauseAndResume() {
        composeRule.activityRule.scenario.moveToState(Lifecycle.State.STARTED)
        composeRule.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        composeRule.waitForIdle()
    }

    private fun waitForText(text: String) =
        composeRule.waitUntil { composeRule.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty() }

    private fun newViewModel(): FeedViewModel {
        val templates = FakeTemplateRepository(listOf(musicCard03, ctaButton01))
        val taste = FakeTasteRepository()
        val planFeedPage = PlanFeedPage(designs, templates, ReadTastes(taste, tasteSettings))
        val models = FakeModelRepository(readyModels = emptyList())
        val session = ModelSession(FakeModelEngine(), models)
        val fillFeedPage = FillFeedPage(
            planFeedPage,
            templates,
            designs,
            GenerateRecipe(session),
            FakePhoneCondition(),
            models,
            ArrangeDesign(session, templates),
        )
        return FeedViewModel(
            designs,
            templates,
            tasteSettings,
            models,
            AddQuickMix(designs, planFeedPage),
            LoadMore(fillFeedPage, designs),
            StartFeedAgain(designs, planFeedPage, tasteSettings, OneTasteChangeAtATime()),
            RateDesign(designs, FakeCollectionRepository(), templates, taste),
        )
    }

    private fun showScreen(showsTwoPanes: Boolean = false) {
        val viewModel = newViewModel()
        var openDesign by mutableStateOf<DesignId?>(null)
        composeRule.setContent {
            CompositionLocalProvider(LocalShowsTwoPanes provides showsTwoPanes) {
                MotifTheme {
                    FeedScreen(
                        viewModel = viewModel,
                        openDesign = openDesign,
                        designToShow = openDesign,
                        isOnTop = openDesign == null,
                        onShowDetail = { id, _ ->
                            shownDetails += id
                            openDesign = id
                        },
                        onNavigate = {},
                        onModelBenchmarkClick = null,
                    )
                }
            }
        }
    }

    private fun pickNotForMe(description: String) {
        composeRule.onNodeWithContentDescription(description).performTouchInput { longClick() }
        composeRule.onNodeWithText("Not for me").performClick()
    }

    private fun showWithMix(
        mix: MixState,
        cells: List<DesignCell> = listOf(tidalGlass, lemonPress),
    ): MutableState<MixState> {
        val shownMix = mutableStateOf(mix)
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent { Feed(feedStateOf(cells).copy(mix = shownMix.value), cells) }
        composeRule.mainClock.advanceTimeByFrame()
        return shownMix
    }

    private fun stateWritesInASecond(): Int {
        var writes = 0
        composeRule.mainClock.advanceTimeBy(2_000)
        val observer = Snapshot.registerGlobalWriteObserver { writes++ }
        composeRule.mainClock.advanceTimeBy(1_000)
        observer.dispose()
        return writes
    }

    private fun showWithModel(): MutableState<FooterState> {
        val footer = mutableStateOf(FooterState())
        val cells = listOf(tidalGlass, lemonPress)
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            val (mix, loadMore, canArrange) = footer.value
            val state = feedStateOf(cells)
                .copy(hasModel = true, canArrange = canArrange, mix = mix, loadMore = loadMore)
            Feed(state, cells)
        }
        composeRule.mainClock.advanceTimeByFrame()
        return footer
    }

    private fun MutableState<FooterState>.changeTo(footer: FooterState) {
        value = footer
        showChangedState()
    }

    private fun showChangedState() {
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeByFrame()
    }

    private fun MutableState<MixState>.changeTo(mix: MixState) {
        value = mix
        showChangedState()
    }

    private fun lineOf(mix: MixState): String = when (mix) {
        MixState.READY, MixState.ADDED -> "Adds 20 new designs"
        MixState.WORKING -> "Mixing 20 designs"
        MixState.FAILED -> "Couldn't add designs. Check the free space on this phone."
    }

    private fun isShown(text: String): Boolean =
        composeRule.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()

    private fun middleOfAllColumns(): Float =
        (boundsOf("Tidal Glass, card").left + boundsOf("Lemon Press, button").right) / 2

    private fun show(
        vararg cells: DesignCell,
        selectedDesign: DesignId? = null,
        onModelBenchmarkClick: (() -> Unit)? = null,
    ) = show(feedStateOf(cells.toList()), cells.toList(), selectedDesign, onModelBenchmarkClick)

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
        FeedContent(
            state = state,
            cells = cells.asLoadedPages(),
            selectedDesign = selectedDesign,
            snackbarHostState = remember { SnackbarHostState() },
            onIntent = ::record,
            onModelBenchmarkClick = onModelBenchmarkClick,
        )
    }

    private fun record(intent: FeedIntent) {
        when (intent) {
            is FeedIntent.OpenDesign -> clickedDesigns += intent.id

            is FeedIntent.SetSaved -> savedChanges += intent.id to intent.isSaved

            is FeedIntent.AddToCollection -> designsToAdd += intent.id

            is FeedIntent.SelectType -> selectedTypes += intent.type

            is FeedIntent.Seen -> seenDesigns += intent.id

            FeedIntent.Shown,
            FeedIntent.Left,
            is FeedIntent.NotForMe,
            is FeedIntent.UndoNotForMe,
            FeedIntent.StartAgain,
            -> error("Sent by FeedScreen only")

            is FeedIntent.NearEnd -> timesNearEnd++

            FeedIntent.QuickMix -> quickMixClicks++

            FeedIntent.LoadMore -> loadMoreClicks++

            FeedIntent.CancelLoadMore -> cancelClicks++

            FeedIntent.OpenSettings -> settingsClicks++
        }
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
