package dev.taiphuong.motif.feature.feed.impl

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.ui.DesignCell

internal fun ComposeContentTestRule.showFeedWithSecondFrame(
    cells: List<DesignCell>,
    darkTheme: Boolean,
    selectedDesign: DesignId? = null,
    mix: MixState = MixState.READY,
    onModelBenchmarkClick: (() -> Unit)? = null,
    offersUndo: Boolean = false,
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
        )
    }
    waitForIdle()
    drawnFrame.intValue++
    waitForIdle()
}
