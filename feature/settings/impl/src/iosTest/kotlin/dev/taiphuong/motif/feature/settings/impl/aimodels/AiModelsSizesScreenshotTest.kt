package dev.taiphuong.motif.feature.settings.impl.aimodels

import dev.taiphuong.motif.feature.settings.impl.iosPicture
import kotlin.test.Test

class AiModelsSizesScreenshotTest {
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
    fun landscapeLight() = capture("landscapeLight", 915, 412, density = 2f, darkTheme = false)

    @Test
    fun landscapeDark() = capture("landscapeDark", 915, 412, density = 2f, darkTheme = true)

    @Test
    fun largeFontLight() = capture("largeFontLight", 412, 915, density = 2f, darkTheme = false, fontScale = 2f)

    @Test
    fun largeFontDark() = capture("largeFontDark", 412, 915, density = 2f, darkTheme = true, fontScale = 2f)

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
        stoppedAtMillis = MILLIS_UNTIL_BAR_MOVED,
    ) {
        AiModelsPicture(oneInUseAndOneDownloading, darkTheme)
    }
}
