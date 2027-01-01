package dev.taiphuong.motif.shared

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasAnySibling
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.navigation3.runtime.entryProvider
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.model.DesignList
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.feature.create.api.CreateNavKey
import dev.taiphuong.motif.feature.detail.api.PromptNavKey
import dev.taiphuong.motif.feature.detail.api.ReelNavKey
import dev.taiphuong.motif.feature.detail.impl.navigation.detailEntry
import dev.taiphuong.motif.feature.detail.impl.navigation.promptEntry
import dev.taiphuong.motif.feature.detail.impl.navigation.reelEntry
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.library.api.LibraryNavKey
import dev.taiphuong.motif.feature.practice.api.PracticeNavKey
import dev.taiphuong.motif.shared.start.StartScreen
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val MILLIS_INTO_SWIPE = 320L
private const val MILLIS_UNTIL_SWIPE_RESTS = 416L

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp")
class ReelWayTest {
    private val designs = FakeDesignRepository((1L..5).map { sampleDesign(it, "Design $it") })
    private lateinit var navigator: Navigator

    @get:Rule(order = 0)
    val koin = KoinWithFakes(designs)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `Back from the prompt and from Customize shows the design that a swipe showed`() = assertBackKeepsThePage()

    @Test
    @Config(qualifiers = "w1280dp-h800dp")
    fun `Back from the prompt and from Customize shows the same design beside the list`() = assertBackKeepsThePage()

    @Test
    @Config(qualifiers = "w1280dp-h800dp")
    fun `a tap on another design while Customize is open shows it in the reel`() {
        openReel()
        swipeFrom(2)
        openCustomize()

        composeRule.runOnIdle { navigator.showDetail(reelKey(1)) }

        assertShows(1)
    }

    @Test
    fun `the designs that came to rest are marked as seen once, when the reel closes`() {
        openReel()
        swipeFrom(2)
        swipeFrom(3)
        openCustomize()
        pressBack()
        swipeFrom(4)
        val writesBeforeClose = designs.seenWrites.toList()

        pressBack()
        composeRule.waitForIdle()

        assertEquals(listOf(idsOf(2, 3, 4)), writesBeforeClose)
        assertEquals(listOf(idsOf(2, 3, 4), idsOf(5)), designs.seenWrites.toList())
    }

    @Test
    fun `Feed shows the last design of the reel, each time it closes`() {
        designs.setDesigns((1L..30).map { sampleDesign(it, "Design $it") })
        openApp()

        repeat(2) {
            cell(1).performClick()
            (1L..12).forEach(::swipeFrom)
            page(13).assertIsDisplayed()
            pressBack()

            cell(13).assertIsDisplayed()
            cell(1).assertDoesNotExist()
            composeRule.onNode(hasScrollToIndexAction() and hasAnyDescendant(isCell(13))).performScrollToIndex(0)
        }
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp")
    fun `beside Library the mark follows the swipe, and Unsave leaves the design in the reel`() {
        runBlocking { (5L downTo 1).forEach { designs.save(DesignId(it)) } }
        openApp()
        composeRule.onNode(hasText("Library") and isSelectable()).performClick()
        cell(1).assertIsSelected()
        page(1).assertIsDisplayed()

        swipeFrom(1)
        cell(2).assertIsSelected()
        composeRule.onNode(hasContentDescription("Save") and hasAnySibling(hasContentDescription("Customize")))
            .assertIsOn().performClick()

        cell(2).assertDoesNotExist()
        page(2).assertIsDisplayed()
        composeRule.onAllNodes(isCell() and isSelected()).assertCountEquals(0)
    }

    @Test
    fun `Save as new in Customize goes back to the design that the reel showed`() {
        openReel()
        swipeFrom(2)
        openCustomize()
        composeRule.onNodeWithContentDescription("Shuffle").performClick()

        pressBack()
        composeRule.onNodeWithText("Save as new").performClick()

        assertShows(3)
        assertEquals(listOf(DesignId(6)), runBlocking { designs.observeSavedDesigns().first() }.map { it.id })
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp")
    fun `a tap on Library while a swipe in Feed still moves leaves the reel of Library as it was`() {
        runBlocking { listOf(5L, 4L).forEach { designs.save(DesignId(it)) } }
        openApp()
        composeRule.onNode(hasText("Library") and isSelectable()).performClick()
        page(4).assertIsDisplayed()
        composeRule.onNode(hasText("Feed") and isSelectable()).performClick()
        page(1).assertIsDisplayed()

        composeRule.mainClock.autoAdvance = false
        page(1).performTouchInput { swipeUp(startY = height * 0.6f, endY = height * 0.4f, durationMillis = 60) }
        composeRule.mainClock.advanceTimeBy(MILLIS_INTO_SWIPE)
        composeRule.onNode(hasText("Library") and isSelectable()).performClick()
        composeRule.mainClock.autoAdvance = true

        cell(4).assertIsSelected()
        page(4).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp")
    fun `a tap on another design in the frame where a swipe comes to rest shows that design`() {
        openApp()
        cell(1).performClick()
        page(1).assertIsDisplayed()

        composeRule.mainClock.autoAdvance = false
        page(1).performTouchInput { swipeUp(startY = height * 0.6f, endY = height * 0.4f, durationMillis = 60) }
        composeRule.mainClock.advanceTimeBy(MILLIS_UNTIL_SWIPE_RESTS)
        cell(4).performClick()
        composeRule.mainClock.autoAdvance = true

        cell(4).assertIsSelected()
        page(4).assertIsDisplayed()
    }

    private fun openApp() = composeRule.setContent {
        MotifApp(
            appearance = Appearance(),
            startScreen = StartScreen.FEED,
            hasTryAgainFailed = false,
            showDeveloperTools = false,
            onIntent = {},
        )
    }

    private fun assertBackKeepsThePage() {
        openReel()
        swipeFrom(2)
        assertShows(3)

        composeRule.onNodeWithContentDescription("Prompt").performClick()
        composeRule.onNodeWithText("Copy").assertIsDisplayed()
        composeRule.runOnIdle {
            assertEquals(PromptNavKey(DesignId(3)), navigator.currentKey)
            navigator.goBack()
        }
        assertShows(3)

        openCustomize()
        pressBack()
        assertShows(3)
    }

    private fun openReel() {
        composeRule.setContent {
            MotifTheme(darkTheme = false) {
                MotifScreens(FeedNavKey) { shownNavigator ->
                    navigator = shownNavigator
                    entryProvider {
                        entry<FeedNavKey> { }
                        entry<CreateNavKey> { }
                        entry<LibraryNavKey> { }
                        entry<PracticeNavKey> { }
                        reelEntry(shownNavigator)
                        promptEntry()
                        detailEntry(shownNavigator)
                    }
                }
            }
        }
        composeRule.runOnIdle { navigator.showDetail(reelKey(2)) }
    }

    private fun openCustomize() {
        composeRule.onNodeWithContentDescription("Customize").performClick()
        composeRule.onNodeWithContentDescription("Expand").assertIsDisplayed()
    }

    private fun swipeFrom(design: Long) = page(design).performTouchInput { swipeUp() }

    private fun pressBack() = composeRule.runOnIdle { composeRule.activity.onBackPressedDispatcher.onBackPressed() }

    private fun assertShows(design: Long) {
        page(design).assertIsDisplayed()
        composeRule.runOnIdle { assertEquals(reelKey(design), navigator.currentKey) }
    }

    private fun page(design: Long) = composeRule.onNodeWithContentDescription("Design $design, Card")

    private fun cell(design: Long) = composeRule.onNode(isCell(design))

    private fun isCell(design: Long) = hasContentDescription("Design $design, card")

    private fun isCell() = hasContentDescription(", card", substring = true)

    private fun reelKey(design: Long) = ReelNavKey(DesignId(design), DesignList.Feed(type = null))

    private fun idsOf(vararg designs: Long) = designs.map { DesignId(it) }.toSet()
}
