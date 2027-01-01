package dev.taiphuong.motif.feature.feed.impl

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.RestReason
import dev.taiphuong.motif.domain.generation.loadmore.LoadMoreState
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class FeedScreenScreenshotTest {
    @Test
    fun feedLight() = capture("feedLight", cellsOfThreeTypes, darkTheme = false)

    @Test
    fun feedDark() = capture("feedDark", cellsOfThreeTypes, darkTheme = true)

    @Test
    fun mixedLight() = capture("mixedLight", cellsOfMixedFeed, darkTheme = false)

    @Test
    fun mixedDark() = capture("mixedDark", cellsOfMixedFeed, darkTheme = true)

    @Test
    fun screensPicked() = iosPicture("${this::class.qualifiedName}.screensPicked", 412, 915, density = 3f) {
        FeedPicture(cellsOfScreens, darkTheme = false, selectedType = ComponentType.SCREEN)
    }

    @Test
    fun widgetsPickedLight() = captureWidgets("widgetsPickedLight", darkTheme = false)

    @Test
    fun widgetsPickedDark() = captureWidgets("widgetsPickedDark", darkTheme = true)

    @Test
    fun mixedPane() = iosPicture("${this::class.qualifiedName}.mixedPane", 800, 1000, density = 1.5f) {
        FeedPicture(cellsOfMixedFeed, darkTheme = false, selectedDesign = cellsOfMixedFeed.first().id)
    }

    @Test
    fun mixedLargeFont() =
        iosPicture("${this::class.qualifiedName}.mixedLargeFont", 412, 915, density = 3f, fontScale = 2f) {
            FeedPicture(cellsOfMixedFeed, darkTheme = false)
        }

    @Test
    fun emptyLight() = capture("emptyLight", emptyList(), darkTheme = false, MixState.FAILED)

    @Test
    fun emptyDark() = capture("emptyDark", emptyList(), darkTheme = true, MixState.FAILED)

    @Test
    fun scrolledLight() = capture("scrolledLight", cellsToScroll, darkTheme = false) { scrollUp() }

    @Test
    fun scrolledDark() = capture("scrolledDark", cellsToScroll, darkTheme = true) { scrollUp() }

    @Test
    fun mixReadyLight() = captureFooter("mixReadyLight", MixState.READY, darkTheme = false)

    @Test
    fun mixReadyDark() = captureFooter("mixReadyDark", MixState.READY, darkTheme = true)

    @Test
    fun mixFailedLight() = captureFooter("mixFailedLight", MixState.FAILED, darkTheme = false)

    @Test
    fun mixFailedDark() = captureFooter("mixFailedDark", MixState.FAILED, darkTheme = true)

    @Test
    fun hiddenLight() = capture("hiddenLight", cellsOfTenDesigns, darkTheme = false, offersUndo = true)

    @Test
    fun hiddenDark() = capture("hiddenDark", cellsOfTenDesigns, darkTheme = true, offersUndo = true)

    @Test
    fun loadMorePausedLight() =
        captureLoadMore("loadMorePausedLight", LoadMoreState.Paused, darkTheme = false, canArrange = true)

    @Test
    fun loadMorePausedDark() = captureLoadMore("loadMorePausedDark", LoadMoreState.Paused, darkTheme = true)

    @Test
    fun loadMoreWorkingLight() =
        captureLoadMore("loadMoreWorkingLight", LoadMoreState.Working(readyDesigns = 7), darkTheme = false)

    @Test
    fun loadMoreWorkingDark() =
        captureLoadMore("loadMoreWorkingDark", LoadMoreState.Working(readyDesigns = 7), darkTheme = true)

    @Test
    fun loadMoreBatterySaverLight() =
        captureLoadMore("loadMoreBatterySaverLight", LoadMoreState.Done(RestReason.BATTERY_SAVER), darkTheme = false)

    @Test
    fun loadMoreBatterySaverDark() =
        captureLoadMore("loadMoreBatterySaverDark", LoadMoreState.Done(RestReason.BATTERY_SAVER), darkTheme = true)

    @Test
    fun loadMoreNoMemoryLight() =
        captureLoadMore("loadMoreNoMemoryLight", LoadMoreState.Failed(FailureReason.OUT_OF_MEMORY), darkTheme = false)

    @Test
    fun loadMoreNoMemoryDark() =
        captureLoadMore("loadMoreNoMemoryDark", LoadMoreState.Failed(FailureReason.OUT_OF_MEMORY), darkTheme = true)

    private fun captureWidgets(name: String, darkTheme: Boolean) =
        iosPicture("${this::class.qualifiedName}.$name", 412, 915, density = 3f) {
            FeedPicture(cellsOfWidgets, darkTheme, selectedType = ComponentType.WIDGET)
        }

    private fun captureLoadMore(
        name: String,
        loadMore: LoadMoreState,
        darkTheme: Boolean,
        canArrange: Boolean = false,
    ) = iosPicture(
        name = "${this::class.qualifiedName}.$name",
        widthDp = 412,
        heightDp = 915,
        density = 3f,
        stoppedAtMillis = MILLIS_UNTIL_BAR_MOVED,
        beforePicture = { onRoot().performTouchInput { repeat(SWIPES_TO_THE_END) { swipeUp() } } },
    ) {
        FeedPicture(cellsOfTenDesigns, darkTheme, loadMore = loadMore, canArrange = canArrange)
    }

    private fun captureFooter(name: String, mix: MixState, darkTheme: Boolean) =
        capture(name, cellsOfTenDesigns, darkTheme, mix) {
            onRoot().performTouchInput { repeat(3) { swipeUp() } }
        }

    private fun SkikoComposeUiTest.scrollUp() {
        onRoot().performTouchInput { swipeUp(startY = height * 0.8f, endY = height * 0.5f) }
    }

    private fun capture(
        name: String,
        cells: List<DesignCell>,
        darkTheme: Boolean,
        mix: MixState = MixState.READY,
        offersUndo: Boolean = false,
        beforePicture: SkikoComposeUiTest.() -> Unit = {},
    ) = iosPicture(
        name = "${this::class.qualifiedName}.$name",
        widthDp = 412,
        heightDp = 915,
        density = 3f,
        beforePicture = beforePicture,
    ) {
        FeedPicture(cells, darkTheme, mix = mix, offersUndo = offersUndo)
    }
}
