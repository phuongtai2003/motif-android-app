package dev.taiphuong.motif.feature.library.impl.addtocollection

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.domain.design.model.DesignCollection

private val previewState = AddToCollectionUiState(
    collections = listOf(
        DesignCollection(CollectionId(2), "Music app", designCount = 4),
        DesignCollection(CollectionId(1), "Calm moods", designCount = 12),
    ),
    collectionsOfDesign = setOf(CollectionId(2)),
    isLoading = false,
)

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun AddToCollectionPreview() {
    MotifTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            AddToCollectionContent(state = previewState, onIntent = {})
        }
    }
}
