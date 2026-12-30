package dev.taiphuong.motif.feature.library.impl.history

import androidx.compose.ui.test.ExperimentalTestApi
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.feature.library.impl.iosPicture
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class HistorySizesScreenshotTest {
    @Test
    fun width360Light() = capture("width360Light", 360, 800, density = 2f, darkTheme = false)

    @Test
    fun width360Dark() = capture("width360Dark", 360, 800, density = 2f, darkTheme = true)

    @Test
    fun pane400Light() = capturePane("pane400Light", 400, 900, density = 2f, darkTheme = false)

    @Test
    fun pane400Dark() = capturePane("pane400Dark", 400, 900, density = 2f, darkTheme = true)

    @Test
    fun landscapeLight() = capture("landscapeLight", 915, 412, density = 2f, darkTheme = false)

    @Test
    fun landscapeDark() = capture("landscapeDark", 915, 412, density = 2f, darkTheme = true)

    @Test
    fun largeFontLight() = capture("largeFontLight", 412, 915, density = 2f, darkTheme = false, fontScale = 2f)

    @Test
    fun largeFontDark() = capture("largeFontDark", 412, 915, density = 2f, darkTheme = true, fontScale = 2f)

    private fun capturePane(name: String, widthDp: Int, heightDp: Int, density: Float, darkTheme: Boolean) =
        capture(name, widthDp, heightDp, density, darkTheme, selectedDesign = tenSeenDesigns.first().id)

    private fun capture(
        name: String,
        widthDp: Int,
        heightDp: Int,
        density: Float,
        darkTheme: Boolean,
        fontScale: Float = 1f,
        selectedDesign: DesignId? = null,
    ) = iosPicture("${this::class.qualifiedName}.$name", widthDp, heightDp, density, fontScale) {
        HistoryPicture(tenSeenDesigns, darkTheme, selectedDesign = selectedDesign)
    }
}
