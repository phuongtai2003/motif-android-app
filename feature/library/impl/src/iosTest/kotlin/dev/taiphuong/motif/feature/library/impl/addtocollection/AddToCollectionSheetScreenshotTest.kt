package dev.taiphuong.motif.feature.library.impl.addtocollection

import androidx.compose.ui.test.ExperimentalTestApi
import dev.taiphuong.motif.feature.library.impl.iosPicture
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AddToCollectionSheetScreenshotTest {
    @Test
    fun collectionsLight() = capture("collectionsLight", darkTheme = false)

    @Test
    fun collectionsDark() = capture("collectionsDark", darkTheme = true)

    private fun capture(name: String, darkTheme: Boolean) =
        iosPicture("${this::class.qualifiedName}.$name", widthDp = 412, heightDp = 915, density = 2f) {
            TwoCollectionsPicture(darkTheme)
        }
}
