package dev.taiphuong.motif.feature.library.impl.saved

import androidx.compose.ui.test.ExperimentalTestApi
import dev.taiphuong.motif.feature.library.impl.iosPicture
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class LibraryScreenScreenshotTest {
    @Test
    fun savedLight() = capture("savedLight", designsWithSelectedTag, darkTheme = false)

    @Test
    fun savedDark() = capture("savedDark", designsWithSelectedTag, darkTheme = true)

    @Test
    fun emptyLight() = capture("emptyLight", nothingSaved, darkTheme = false)

    @Test
    fun emptyDark() = capture("emptyDark", nothingSaved, darkTheme = true)

    private fun capture(name: String, state: LibraryUiState, darkTheme: Boolean) =
        iosPicture("${this::class.qualifiedName}.$name", widthDp = 412, heightDp = 915, density = 3f) {
            LibraryPicture(state, darkTheme)
        }
}
