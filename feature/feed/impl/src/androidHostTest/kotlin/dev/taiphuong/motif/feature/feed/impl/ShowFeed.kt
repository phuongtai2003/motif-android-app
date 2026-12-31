package dev.taiphuong.motif.feature.feed.impl

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.domain.generation.loadmore.LoadMoreState

internal fun ComposeContentTestRule.showFeedWithSecondFrame(
    cells: List<DesignCell>,
    darkTheme: Boolean,
    selectedDesign: DesignId? = null,
    mix: MixState = MixState.READY,
    onModelBenchmarkClick: (() -> Unit)? = null,
    offersUndo: Boolean = false,
    selectedType: ComponentType? = null,
) {
    val drawnFrame = mutableIntStateOf(0)
    setContent {
        FeedPicture(
            cells = cells,
            darkTheme = darkTheme,
            modifier = Modifier.drawBehind { drawnFrame.intValue },
            selectedDesign = selectedDesign,
            mix = mix,
            onModelBenchmarkClick = onModelBenchmarkClick,
            offersUndo = offersUndo,
            selectedType = selectedType,
        )
    }
    waitForIdle()
    drawnFrame.intValue++
    waitForIdle()
}

internal fun ComposeContentTestRule.showEndOfFeed(
    cells: List<DesignCell>,
    darkTheme: Boolean,
    loadMore: LoadMoreState,
    canArrange: Boolean = false,
    onModelBenchmarkClick: (() -> Unit)? = null,
) {
    mainClock.autoAdvance = false
    setContent {
        FeedPicture(
            cells,
            darkTheme,
            onModelBenchmarkClick = onModelBenchmarkClick,
            loadMore = loadMore,
            canArrange = canArrange,
        )
    }
    mainClock.advanceTimeBy(MILLIS_UNTIL_BAR_MOVED)
    onRoot().performTouchInput { repeat(SWIPES_TO_THE_END) { swipeUp() } }
    mainClock.advanceTimeBy(MILLIS_UNTIL_BAR_MOVED)
}
