package dev.taiphuong.motif.feature.feed.impl.lastpage

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.taiphuong.motif.core.designsystem.component.ColorClouds
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.loadmore.LoadMoreState

internal val running = LastPageUiState(hasModel = true, loadMore = LoadMoreState.Working(readyDesigns = 0))
internal val outOfMemory =
    LastPageUiState(hasModel = true, loadMore = LoadMoreState.Failed(FailureReason.OUT_OF_MEMORY))
internal val withoutModel = LastPageUiState()

@Composable
internal fun LastPagePicture(state: LastPageUiState, darkTheme: Boolean) {
    MotifTheme(darkTheme = darkTheme) {
        Box {
            ColorClouds(Modifier.matchParentSize())
            LastPageContent(state, onIntent = {})
        }
    }
}
