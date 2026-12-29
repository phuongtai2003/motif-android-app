package dev.taiphuong.motif.feature.library.impl.collectionlist

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.domain.design.model.DesignCollection

private val previewCollections = listOf(
    DesignCollection(CollectionId(2), "Travel", designCount = 3),
    DesignCollection(CollectionId(1), "Music app", designCount = 12),
)

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun CollectionListPreview() {
    MotifTheme(darkTheme = false) {
        CollectionListContent(
            state = CollectionListUiState(collections = previewCollections, isLoading = false),
            onIntent = {},
        )
    }
}
