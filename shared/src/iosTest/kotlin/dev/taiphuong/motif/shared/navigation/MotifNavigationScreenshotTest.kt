package dev.taiphuong.motif.shared.navigation

import androidx.compose.ui.test.ExperimentalTestApi
import dev.taiphuong.motif.shared.NavigationPicture
import dev.taiphuong.motif.shared.iosPicture
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class MotifNavigationScreenshotTest {
    @Test
    fun barLight() = capture("barLight", 412, 915, density = 2f, darkTheme = false)

    @Test
    fun barDark() = capture("barDark", 412, 915, density = 2f, darkTheme = true)

    @Test
    fun railLight() = capture("railLight", 600, 960, density = 1.5f, darkTheme = false)

    @Test
    fun railDark() = capture("railDark", 600, 960, density = 1.5f, darkTheme = true)

    @Test
    fun railInLandscapeLight() = capture("railInLandscapeLight", 915, 412, density = 2f, darkTheme = false)

    @Test
    fun railInLandscapeDark() = capture("railInLandscapeDark", 915, 412, density = 2f, darkTheme = true)

    @Test
    fun barLargeFontLight() = capture("barLargeFontLight", 412, 915, density = 2f, darkTheme = false, fontScale = 2f)

    @Test
    fun barLargeFontDark() = capture("barLargeFontDark", 412, 915, density = 2f, darkTheme = true, fontScale = 2f)

    private fun capture(
        name: String,
        widthDp: Int,
        heightDp: Int,
        density: Float,
        darkTheme: Boolean,
        fontScale: Float = 1f,
    ) = iosPicture("${this::class.qualifiedName}.$name", widthDp, heightDp, density, fontScale) {
        NavigationPicture(darkTheme)
    }
}
