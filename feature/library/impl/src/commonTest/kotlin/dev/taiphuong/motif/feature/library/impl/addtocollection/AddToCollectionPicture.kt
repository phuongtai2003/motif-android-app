package dev.taiphuong.motif.feature.library.impl.addtocollection

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.domain.design.model.DesignCollection

@Composable
internal fun TwoCollectionsPicture(darkTheme: Boolean) {
    MotifTheme(darkTheme = darkTheme) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            AddToCollectionSheet(
                state = AddToCollectionUiState(
                    collections = listOf(
                        DesignCollection(CollectionId(2), "Music app", designCount = 4),
                        DesignCollection(CollectionId(1), "Calm moods", designCount = 12),
                    ),
                    collectionsOfDesign = setOf(CollectionId(2)),
                    isLoading = false,
                ),
                onCollectionChange = { _, _ -> },
                onNewCollection = {},
                onCreate = {},
                onNamingDismiss = {},
            )
        }
    }
}
