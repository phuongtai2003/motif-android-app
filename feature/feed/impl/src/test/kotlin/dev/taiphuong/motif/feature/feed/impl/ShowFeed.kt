package dev.taiphuong.motif.feature.feed.impl

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import dev.taiphuong.motif.core.designsystem.MotifTheme

internal fun ComposeContentTestRule.showFeedWithSecondFrame(
    cards: List<FeedCard>,
    darkTheme: Boolean,
    onModelBenchmarkClick: (() -> Unit)? = null,
) {
    val drawnFrame = mutableIntStateOf(0)
    setContent {
        MotifTheme(darkTheme = darkTheme) {
            FeedScreen(
                state = FeedUiState(cards = cards, isLoading = false),
                onDesignClick = {},
                onAppearanceClick = {},
                onModelBenchmarkClick = onModelBenchmarkClick,
                modifier = Modifier.drawBehind { drawnFrame.intValue },
            )
        }
    }
    waitForIdle()
    drawnFrame.intValue++
    waitForIdle()
}
