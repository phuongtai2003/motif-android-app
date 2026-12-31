package dev.taiphuong.motif.feature.feed.impl

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.ui.previewDesigns
import dev.taiphuong.motif.domain.design.model.ComponentType
import kotlinx.coroutines.flow.MutableStateFlow

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun FeedPreview() {
    val pages = remember { MutableStateFlow(PagingData.from(previewDesigns)) }
    MotifTheme(darkTheme = false) {
        FeedContent(
            state = FeedUiState(
                types = listOf(ComponentType.CARD, ComponentType.BUTTON),
                firstDesign = previewDesigns.first().id,
                feedNumber = 1,
            ),
            cells = pages.collectAsLazyPagingItems(),
            selectedDesign = null,
            snackbarHostState = remember { SnackbarHostState() },
            onIntent = {},
            onModelBenchmarkClick = null,
        )
    }
}
