package dev.taiphuong.motif.feature.library.impl.collection

import androidx.compose.ui.test.ExperimentalTestApi
import dev.taiphuong.motif.feature.library.impl.iosPicture
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class CollectionScreenScreenshotTest {
    @Test
    fun designsLight() = capture("designsLight", collectionOfThreeDesigns, darkTheme = false)

    @Test
    fun designsDark() = capture("designsDark", collectionOfThreeDesigns, darkTheme = true)

    @Test
    fun emptyLight() = capture("emptyLight", emptyCollection, darkTheme = false)

    @Test
    fun emptyDark() = capture("emptyDark", emptyCollection, darkTheme = true)

    private fun capture(name: String, state: CollectionUiState, darkTheme: Boolean) =
        iosPicture("${this::class.qualifiedName}.$name", widthDp = 412, heightDp = 915, density = 3f) {
            CollectionPicture(state, darkTheme)
        }
}
