package dev.taiphuong.motif.feature.library.impl.history

import androidx.compose.ui.test.ExperimentalTestApi
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.feature.library.impl.iosPicture
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class HistoryScreenScreenshotTest {
    @Test
    fun designsLight() = capture("designsLight", tenSeenDesigns, darkTheme = false)

    @Test
    fun designsDark() = capture("designsDark", tenSeenDesigns, darkTheme = true)

    @Test
    fun emptyLight() = capture("emptyLight", nothingSeen, darkTheme = false)

    @Test
    fun emptyDark() = capture("emptyDark", nothingSeen, darkTheme = true)

    private fun capture(name: String, cells: List<DesignCell>, darkTheme: Boolean) =
        iosPicture("${this::class.qualifiedName}.$name", widthDp = 412, heightDp = 915, density = 3f) {
            HistoryPicture(cells, darkTheme)
        }
}
