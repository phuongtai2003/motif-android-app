package dev.taiphuong.motif.feature.feed.impl

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.ui.DesignCell

internal fun ComposeContentTestRule.showFeedWithSecondFrame(
    cells: List<DesignCell>,
    darkTheme: Boolean,
    selectedDesign: DesignId? = null,
    onModelBenchmarkClick: (() -> Unit)? = null,
) {
    val drawnFrame = mutableIntStateOf(0)
    setContent {
        MotifTheme(darkTheme = darkTheme) {
            FeedScreen(
                state = FeedUiState(cells = cells, isLoading = false),
                selectedDesign = selectedDesign,
                onDesignClick = {},
                onSavedChange = { _, _ -> },
                onAddToCollection = {},
                onSettingsClick = {},
                onModelBenchmarkClick = onModelBenchmarkClick,
                modifier = Modifier.drawBehind { drawnFrame.intValue },
            )
        }
    }
    waitForIdle()
    drawnFrame.intValue++
    waitForIdle()
}
