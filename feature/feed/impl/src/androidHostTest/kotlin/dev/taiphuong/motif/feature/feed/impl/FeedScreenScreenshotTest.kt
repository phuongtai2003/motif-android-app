package dev.taiphuong.motif.feature.feed.impl

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.RestReason
import dev.taiphuong.motif.domain.generation.loadmore.LoadMoreState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class FeedScreenScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun feedLight() = capture(cellsOfThreeTypes, darkTheme = false)

    @Test
    fun feedDark() = capture(cellsOfThreeTypes, darkTheme = true)

    @Test
    fun mixedLight() = capture(cellsOfMixedFeed, darkTheme = false)

    @Test
    fun mixedDark() = capture(cellsOfMixedFeed, darkTheme = true)

    @Test
    fun screensPicked() {
        composeRule.showFeedWithSecondFrame(cellsOfScreens, darkTheme = false, selectedType = ComponentType.SCREEN)
        composeRule.onRoot().captureRoboImage()
    }

    @Test
    fun widgetsPickedLight() = captureWidgets(darkTheme = false)

    @Test
    fun widgetsPickedDark() = captureWidgets(darkTheme = true)

    @Test
    @Config(qualifiers = "w800dp-h1000dp-hdpi")
    fun mixedPane() {
        val selectedDesign = cellsOfMixedFeed.first().id
        composeRule.showFeedWithSecondFrame(cellsOfMixedFeed, darkTheme = false, selectedDesign)
        composeRule.onRoot().captureRoboImage()
    }

    @Test
    fun mixedLargeFont() {
        RuntimeEnvironment.setFontScale(2f)
        capture(cellsOfMixedFeed, darkTheme = false)
    }

    @Test
    fun emptyLight() = capture(emptyList(), darkTheme = false, MixState.FAILED)

    @Test
    fun emptyDark() = capture(emptyList(), darkTheme = true, MixState.FAILED)

    @Test
    fun scrolledLight() = captureScrolled(darkTheme = false)

    @Test
    fun scrolledDark() = captureScrolled(darkTheme = true)

    @Test
    fun mixReadyLight() = captureFooter(MixState.READY, darkTheme = false)

    @Test
    fun mixReadyDark() = captureFooter(MixState.READY, darkTheme = true)

    @Test
    fun mixFailedLight() = captureFooter(MixState.FAILED, darkTheme = false)

    @Test
    fun mixFailedDark() = captureFooter(MixState.FAILED, darkTheme = true)

    @Test
    fun hiddenLight() = captureHidden(darkTheme = false)

    @Test
    fun hiddenDark() = captureHidden(darkTheme = true)

    @Test
    fun loadMorePausedLight() = captureLoadMore(LoadMoreState.Paused, darkTheme = false, canArrange = true)

    @Test
    fun loadMorePausedDark() = captureLoadMore(LoadMoreState.Paused, darkTheme = true)

    @Test
    fun loadMoreWorkingLight() = captureLoadMore(LoadMoreState.Working(readyDesigns = 7), darkTheme = false)

    @Test
    fun loadMoreWorkingDark() = captureLoadMore(LoadMoreState.Working(readyDesigns = 7), darkTheme = true)

    @Test
    fun loadMoreBatterySaverLight() = captureLoadMore(LoadMoreState.Done(RestReason.BATTERY_SAVER), darkTheme = false)

    @Test
    fun loadMoreBatterySaverDark() = captureLoadMore(LoadMoreState.Done(RestReason.BATTERY_SAVER), darkTheme = true)

    @Test
    fun loadMoreNoMemoryLight() = captureLoadMore(LoadMoreState.Failed(FailureReason.OUT_OF_MEMORY), darkTheme = false)

    @Test
    fun loadMoreNoMemoryDark() = captureLoadMore(LoadMoreState.Failed(FailureReason.OUT_OF_MEMORY), darkTheme = true)

    private fun captureWidgets(darkTheme: Boolean) {
        composeRule.showFeedWithSecondFrame(cellsOfWidgets, darkTheme, selectedType = ComponentType.WIDGET)
        composeRule.onRoot().captureRoboImage()
    }

    private fun captureLoadMore(loadMore: LoadMoreState, darkTheme: Boolean, canArrange: Boolean = false) {
        composeRule.showEndOfFeed(cellsOfTenDesigns, darkTheme, loadMore, canArrange)
        composeRule.onRoot().captureRoboImage()
    }

    private fun captureHidden(darkTheme: Boolean) {
        composeRule.showFeedWithSecondFrame(cellsOfTenDesigns, darkTheme, offersUndo = true)
        composeRule.onRoot().captureRoboImage()
    }

    private fun captureFooter(mix: MixState, darkTheme: Boolean) {
        composeRule.showFeedWithSecondFrame(cellsOfTenDesigns, darkTheme, mix = mix)
        composeRule.onRoot().performTouchInput { repeat(3) { swipeUp() } }
        composeRule.onRoot().captureRoboImage()
    }

    private fun captureScrolled(darkTheme: Boolean) {
        composeRule.showFeedWithSecondFrame(cellsToScroll, darkTheme)
        composeRule.onRoot().performTouchInput { swipeUp(startY = height * 0.8f, endY = height * 0.5f) }
        composeRule.onRoot().captureRoboImage()
    }

    private fun capture(cells: List<DesignCell>, darkTheme: Boolean, mix: MixState = MixState.READY) {
        composeRule.showFeedWithSecondFrame(cells, darkTheme, mix = mix)
        composeRule.onRoot().captureRoboImage()
    }
}
