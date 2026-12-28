package dev.taiphuong.motif.feature.library.impl.collection

import androidx.compose.ui.test.ExperimentalTestApi
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.feature.library.impl.iosPicture
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class CollectionSizesScreenshotTest {
    @Test
    fun width360Light() = capture("width360Light", 360, 800, density = 2f, darkTheme = false)

    @Test
    fun width360Dark() = capture("width360Dark", 360, 800, density = 2f, darkTheme = true)

    @Test
    fun width412Light() = capture("width412Light", 412, 915, density = 2f, darkTheme = false)

    @Test
    fun width412Dark() = capture("width412Dark", 412, 915, density = 2f, darkTheme = true)

    @Test
    fun width600Light() = capture("width600Light", 600, 960, density = 1.5f, darkTheme = false)

    @Test
    fun width600Dark() = capture("width600Dark", 600, 960, density = 1.5f, darkTheme = true)

    @Test
    fun pane400Light() = capturePane("pane400Light", 400, 900, density = 2f, darkTheme = false)

    @Test
    fun pane400Dark() = capturePane("pane400Dark", 400, 900, density = 2f, darkTheme = true)

    @Test
    fun pane600Light() = capturePane("pane600Light", 600, 800, density = 1.5f, darkTheme = false)

    @Test
    fun pane600Dark() = capturePane("pane600Dark", 600, 800, density = 1.5f, darkTheme = true)

    @Test
    fun pane800Light() = capturePane("pane800Light", 800, 1000, density = 1.5f, darkTheme = false)

    @Test
    fun pane800Dark() = capturePane("pane800Dark", 800, 1000, density = 1.5f, darkTheme = true)

    @Test
    fun landscapeLight() = capture("landscapeLight", 915, 412, density = 2f, darkTheme = false)

    @Test
    fun landscapeDark() = capture("landscapeDark", 915, 412, density = 2f, darkTheme = true)

    @Test
    fun largeFontLight() = capture("largeFontLight", 412, 915, density = 2f, darkTheme = false, fontScale = 2f)

    @Test
    fun largeFontDark() = capture("largeFontDark", 412, 915, density = 2f, darkTheme = true, fontScale = 2f)

    private fun capturePane(name: String, widthDp: Int, heightDp: Int, density: Float, darkTheme: Boolean) =
        capture(name, widthDp, heightDp, density, darkTheme, selectedDesign = collectionOfTenDesigns.cells.first().id)

    private fun capture(
        name: String,
        widthDp: Int,
        heightDp: Int,
        density: Float,
        darkTheme: Boolean,
        fontScale: Float = 1f,
        selectedDesign: DesignId? = null,
    ) = iosPicture("${this::class.qualifiedName}.$name", widthDp, heightDp, density, fontScale) {
        CollectionPicture(collectionOfTenDesigns, darkTheme, selectedDesign = selectedDesign)
    }
}
