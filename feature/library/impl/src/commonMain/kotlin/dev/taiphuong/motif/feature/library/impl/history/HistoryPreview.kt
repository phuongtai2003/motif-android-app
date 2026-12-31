package dev.taiphuong.motif.feature.library.impl.history

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.ui.previewDesigns
import kotlinx.coroutines.flow.MutableStateFlow

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun HistoryPreview() {
    val pages = remember { MutableStateFlow(PagingData.from(previewDesigns)) }
    MotifTheme(darkTheme = false) {
        HistoryContent(cells = pages.collectAsLazyPagingItems(), selectedDesign = null, onIntent = {})
    }
}
