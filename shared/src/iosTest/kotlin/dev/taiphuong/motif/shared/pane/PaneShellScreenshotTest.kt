package dev.taiphuong.motif.shared.pane

import androidx.compose.ui.test.ExperimentalTestApi
import dev.taiphuong.motif.shared.PaneShellPicture
import dev.taiphuong.motif.shared.iosPicture
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class PaneShellScreenshotTest {
    @Test
    fun width840Light() = capture("width840Light", 840, 900, density = 1.5f, darkTheme = false)

    @Test
    fun width840Dark() = capture("width840Dark", 840, 900, density = 1.5f, darkTheme = true)

    @Test
    fun width1280Light() = capture("width1280Light", 1280, 800, density = 1f, darkTheme = false)

    @Test
    fun width1280Dark() = capture("width1280Dark", 1280, 800, density = 1f, darkTheme = true)

    @Test
    fun width1600Light() = capture("width1600Light", 1600, 1000, density = 1f, darkTheme = false)

    @Test
    fun width1600Dark() = capture("width1600Dark", 1600, 1000, density = 1f, darkTheme = true)

    @Test
    fun largeFontLight() = capture("largeFontLight", 840, 900, density = 1.5f, darkTheme = false, fontScale = 2f)

    @Test
    fun largeFontDark() = capture("largeFontDark", 840, 900, density = 1.5f, darkTheme = true, fontScale = 2f)

    private fun capture(
        name: String,
        widthDp: Int,
        heightDp: Int,
        density: Float,
        darkTheme: Boolean,
        fontScale: Float = 1f,
    ) = iosPicture(
        name = "${this::class.qualifiedName}.$name",
        widthDp = widthDp,
        heightDp = heightDp,
        density = density,
        fontScale = fontScale,
        beforePicture = { mainClock.advanceTimeBy(PickADesignWait.inWholeMilliseconds) },
    ) {
        PaneShellPicture(darkTheme)
    }
}
