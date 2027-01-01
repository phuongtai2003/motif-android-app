package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalPlatformWindowInsets
import androidx.compose.ui.platform.PlatformInsets
import androidx.compose.ui.platform.PlatformWindowInsets
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import kotlin.test.Test

private const val KEYBOARD_HEIGHT_DP = 242

@OptIn(ExperimentalTestApi::class)
class DetailSizesScreenshotTest {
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
    fun pane344Light() = capturePane("pane344Light", 344, 900, density = 2f, darkTheme = false)

    @Test
    fun pane344Dark() = capturePane("pane344Dark", 344, 900, density = 2f, darkTheme = true)

    @Test
    fun pane584Light() = capturePane("pane584Light", 584, 800, density = 1.5f, darkTheme = false)

    @Test
    fun pane584Dark() = capturePane("pane584Dark", 584, 800, density = 1.5f, darkTheme = true)

    @Test
    fun pane704Light() = capturePane("pane704Light", 704, 1000, density = 1.5f, darkTheme = false)

    @Test
    fun pane704Dark() = capturePane("pane704Dark", 704, 1000, density = 1.5f, darkTheme = true)

    @Test
    fun halfOpenLight() = captureHalfOpen("halfOpenLight", darkTheme = false)

    @Test
    fun halfOpenDark() = captureHalfOpen("halfOpenDark", darkTheme = true)

    @Test
    fun landscapeLight() = capture("landscapeLight", 915, 412, density = 2f, darkTheme = false)

    @Test
    fun landscapeDark() = capture("landscapeDark", 915, 412, density = 2f, darkTheme = true)

    @Test
    fun largeFontLight() = capture("largeFontLight", 412, 915, density = 2f, darkTheme = false, fontScale = 2f)

    @Test
    fun largeFontDark() = capture("largeFontDark", 412, 915, density = 2f, darkTheme = true, fontScale = 2f)

    @Test
    fun landscapeKeyboardLight() = captureKeyboard("landscapeKeyboardLight", darkTheme = false)

    @Test
    fun landscapeKeyboardDark() = captureKeyboard("landscapeKeyboardDark", darkTheme = true)

    @Test
    fun remixWidth360() = capture("remixWidth360", 360, 800, density = 2f, darkTheme = false, state = twoVersions)

    @Test
    fun remixPane() = capture("remixPane", 704, 800, density = 2f, darkTheme = false, state = twoVersions)

    @Test
    fun remixLargeFont() =
        capture("remixLargeFont", 412, 915, density = 2f, darkTheme = false, fontScale = 2f, state = twoVersions)

    @Test
    fun remixLandscapeKeyboard() = captureKeyboard("remixLandscapeKeyboard", darkTheme = false, twoVersions) {
        onNodeWithText("Or say what should change").performScrollTo().performClick()
    }

    private fun capturePane(name: String, widthDp: Int, heightDp: Int, density: Float, darkTheme: Boolean) =
        capture(name, widthDp, heightDp, density, darkTheme)

    private fun captureHalfOpen(name: String, darkTheme: Boolean) {
        val widthDp = 701
        val heightDp = 841
        val density = 1.5f
        val middle = heightDp * density / 2
        val fold = Rect(0f, middle, widthDp * density, middle)
        capture(name, widthDp, heightDp, density, darkTheme, tabletopFold = fold)
    }

    private fun capture(
        name: String,
        widthDp: Int,
        heightDp: Int,
        density: Float,
        darkTheme: Boolean,
        fontScale: Float = 1f,
        tabletopFold: Rect? = null,
        state: DetailUiState = musicCardState,
    ) = iosPicture("${this::class.qualifiedName}.$name", widthDp, heightDp, density, fontScale) {
        DetailPicture(state, darkTheme, tabletopFold)
    }

    private fun captureKeyboard(
        name: String,
        darkTheme: Boolean,
        state: DetailUiState = musicCardState,
        openField: SkikoComposeUiTest.() -> Unit = { openHexField() },
    ) {
        val density = 2f
        val keyboardHeight = mutableIntStateOf(0)
        iosPicture(
            name = "${this::class.qualifiedName}.$name",
            widthDp = 915,
            heightDp = 412,
            density = density,
            beforePicture = {
                openField()
                keyboardHeight.intValue = (KEYBOARD_HEIGHT_DP * density).toInt()
            },
        ) {
            WithKeyboard(keyboardHeight.intValue) { DetailPicture(state, darkTheme) }
        }
    }

    private fun SkikoComposeUiTest.openHexField() {
        onNodeWithText("Primary").performScrollTo().performClick()
        onNodeWithText("Hex").performScrollTo().performClick()
    }
}

@OptIn(InternalComposeUiApi::class)
@Composable
private fun WithKeyboard(height: Int, content: @Composable () -> Unit) {
    val insets = object : PlatformWindowInsets {
        override val ime = PlatformInsets(bottom = height)
    }
    CompositionLocalProvider(LocalPlatformWindowInsets provides insets, content = content)
}
