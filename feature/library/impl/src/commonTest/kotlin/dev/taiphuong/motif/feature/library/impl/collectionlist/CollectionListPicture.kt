package dev.taiphuong.motif.feature.library.impl.collectionlist

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.domain.design.model.DesignCollection

internal val noCollections = CollectionListUiState(isLoading = false)

internal val threeCollections = noCollections.copy(
    collections = listOf(
        DesignCollection(CollectionId(3), "Travel", designCount = 0),
        DesignCollection(CollectionId(2), "Calm moods", designCount = 1),
        DesignCollection(CollectionId(1), "Music app", designCount = 12),
    ),
)

internal val eightCollections = CollectionListUiState(
    collections = listOf(
        "Midnight Aquarium Lounge Night" to 128,
        "Travel" to 0,
        "Calm moods" to 1,
        "Music app" to 12,
        "Buttons" to 7,
        "Landing pages" to 24,
        "Weather" to 3,
        "Dark dashboards" to 9,
    ).mapIndexed { index, (name, designCount) ->
        DesignCollection(CollectionId(8L - index), name, designCount)
    },
    isLoading = false,
)

@Composable
internal fun CollectionListPicture(
    state: CollectionListUiState,
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
) {
    MotifTheme(darkTheme = darkTheme) {
        CollectionListScreen(
            state = state,
            onShowSaved = {},
            onCollectionClick = {},
            onNewCollection = {},
            onCreate = {},
            onNamingDismiss = {},
            modifier = modifier,
        )
    }
}
