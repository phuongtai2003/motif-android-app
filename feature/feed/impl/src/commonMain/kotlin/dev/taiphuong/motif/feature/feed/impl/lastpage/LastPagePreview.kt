package dev.taiphuong.motif.feature.feed.impl.lastpage

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.designsystem.component.ColorClouds
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.domain.generation.loadmore.LoadMoreState

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun LastPagePreview() {
    MotifTheme(darkTheme = false) {
        Box {
            ColorClouds(Modifier.matchParentSize())
            LastPageContent(
                state = LastPageUiState(hasModel = true, loadMore = LoadMoreState.Working(readyDesigns = 0)),
                onIntent = {},
            )
        }
    }
}
