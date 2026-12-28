package dev.taiphuong.motif.feature.library.impl.collectionlist

import androidx.compose.ui.test.ExperimentalTestApi
import dev.taiphuong.motif.feature.library.impl.iosPicture
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class CollectionListScreenScreenshotTest {
    @Test
    fun collectionsLight() = capture("collectionsLight", threeCollections, darkTheme = false)

    @Test
    fun collectionsDark() = capture("collectionsDark", threeCollections, darkTheme = true)

    @Test
    fun emptyLight() = capture("emptyLight", noCollections, darkTheme = false)

    @Test
    fun emptyDark() = capture("emptyDark", noCollections, darkTheme = true)

    private fun capture(name: String, state: CollectionListUiState, darkTheme: Boolean) =
        iosPicture("${this::class.qualifiedName}.$name", widthDp = 412, heightDp = 915, density = 3f) {
            CollectionListPicture(state, darkTheme)
        }
}
