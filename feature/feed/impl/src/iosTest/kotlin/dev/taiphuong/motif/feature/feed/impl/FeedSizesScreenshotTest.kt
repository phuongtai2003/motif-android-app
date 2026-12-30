package dev.taiphuong.motif.feature.feed.impl

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import dev.taiphuong.motif.core.model.DesignId
import kotlin.test.Test

private class Window(val widthDp: Int, val heightDp: Int, val density: Float, val fontScale: Float = 1f)

private val Width360 = Window(360, 800, density = 2f)
private val Width412 = Window(412, 915, density = 2f)
private val Width600 = Window(600, 960, density = 1.5f)
private val Pane400 = Window(400, 900, density = 2f)
private val Pane600 = Window(600, 800, density = 1.5f)
private val Pane800 = Window(800, 1000, density = 1.5f)
private val Landscape = Window(915, 412, density = 2f)
private val LargeFont = Window(412, 915, density = 2f, fontScale = 2f)

@OptIn(ExperimentalTestApi::class)
class FeedSizesScreenshotTest {
    @Test
    fun width360Light() = capture("width360Light", Width360, darkTheme = false)

    @Test
    fun width360Dark() = capture("width360Dark", Width360, darkTheme = true)

    @Test
    fun width412Light() = capture("width412Light", Width412, darkTheme = false)

    @Test
    fun width412Dark() = capture("width412Dark", Width412, darkTheme = true)

    @Test
    fun width600Light() = capture("width600Light", Width600, darkTheme = false)

    @Test
    fun width600Dark() = capture("width600Dark", Width600, darkTheme = true)

    @Test
    fun pane400Light() = capturePane("pane400Light", Pane400, darkTheme = false)

    @Test
    fun pane400Dark() = capturePane("pane400Dark", Pane400, darkTheme = true)

    @Test
    fun pane600Light() = capturePane("pane600Light", Pane600, darkTheme = false)

    @Test
    fun pane600Dark() = capturePane("pane600Dark", Pane600, darkTheme = true)

    @Test
    fun pane800Light() = capturePane("pane800Light", Pane800, darkTheme = false)

    @Test
    fun pane800Dark() = capturePane("pane800Dark", Pane800, darkTheme = true)

    @Test
    fun landscapeLight() = capture("landscapeLight", Landscape, darkTheme = false)

    @Test
    fun landscapeDark() = capture("landscapeDark", Landscape, darkTheme = true)

    @Test
    fun largeFontLight() = capture("largeFontLight", LargeFont, darkTheme = false)

    @Test
    fun largeFontDark() = capture("largeFontDark", LargeFont, darkTheme = true)

    @Test
    fun footerWidth360Light() = captureFooter("footerWidth360Light", Width360, darkTheme = false)

    @Test
    fun footerWidth360Dark() = captureFooter("footerWidth360Dark", Width360, darkTheme = true)

    @Test
    fun footerWidth412Light() = captureFooter("footerWidth412Light", Width412, darkTheme = false)

    @Test
    fun footerWidth412Dark() = captureFooter("footerWidth412Dark", Width412, darkTheme = true)

    @Test
    fun footerWidth600Light() = captureFooter("footerWidth600Light", Width600, darkTheme = false)

    @Test
    fun footerWidth600Dark() = captureFooter("footerWidth600Dark", Width600, darkTheme = true)

    @Test
    fun footerPane400Light() = captureFooter("footerPane400Light", Pane400, darkTheme = false)

    @Test
    fun footerPane400Dark() = captureFooter("footerPane400Dark", Pane400, darkTheme = true)

    @Test
    fun footerPane600Light() = captureFooter("footerPane600Light", Pane600, darkTheme = false)

    @Test
    fun footerPane600Dark() = captureFooter("footerPane600Dark", Pane600, darkTheme = true)

    @Test
    fun footerPane800Light() = captureFooter("footerPane800Light", Pane800, darkTheme = false)

    @Test
    fun footerPane800Dark() = captureFooter("footerPane800Dark", Pane800, darkTheme = true)

    @Test
    fun footerLandscapeLight() = captureFooter("footerLandscapeLight", Landscape, darkTheme = false)

    @Test
    fun footerLandscapeDark() = captureFooter("footerLandscapeDark", Landscape, darkTheme = true)

    @Test
    fun footerLargeFontLight() = captureFooter("footerLargeFontLight", LargeFont, darkTheme = false)

    @Test
    fun footerLargeFontDark() = captureFooter("footerLargeFontDark", LargeFont, darkTheme = true)

    @Test
    fun problemWidth360Light() = captureProblem("problemWidth360Light", Width360, darkTheme = false)

    @Test
    fun problemWidth360Dark() = captureProblem("problemWidth360Dark", Width360, darkTheme = true)

    @Test
    fun problemWidth412Light() = captureProblem("problemWidth412Light", Width412, darkTheme = false)

    @Test
    fun problemWidth412Dark() = captureProblem("problemWidth412Dark", Width412, darkTheme = true)

    @Test
    fun problemWidth600Light() = captureProblem("problemWidth600Light", Width600, darkTheme = false)

    @Test
    fun problemWidth600Dark() = captureProblem("problemWidth600Dark", Width600, darkTheme = true)

    @Test
    fun problemPane400Light() = captureProblem("problemPane400Light", Pane400, darkTheme = false)

    @Test
    fun problemPane400Dark() = captureProblem("problemPane400Dark", Pane400, darkTheme = true)

    @Test
    fun problemPane600Light() = captureProblem("problemPane600Light", Pane600, darkTheme = false)

    @Test
    fun problemPane600Dark() = captureProblem("problemPane600Dark", Pane600, darkTheme = true)

    @Test
    fun problemPane800Light() = captureProblem("problemPane800Light", Pane800, darkTheme = false)

    @Test
    fun problemPane800Dark() = captureProblem("problemPane800Dark", Pane800, darkTheme = true)

    @Test
    fun problemLandscapeLight() = captureProblem("problemLandscapeLight", Landscape, darkTheme = false)

    @Test
    fun problemLandscapeDark() = captureProblem("problemLandscapeDark", Landscape, darkTheme = true)

    @Test
    fun problemLargeFontLight() = captureProblem("problemLargeFontLight", LargeFont, darkTheme = false)

    @Test
    fun problemLargeFontDark() = captureProblem("problemLargeFontDark", LargeFont, darkTheme = true)

    @Test
    fun loadMoreWidth360Light() = captureLoadMore("loadMoreWidth360Light", Width360)

    @Test
    fun loadMorePane800Light() = captureLoadMore("loadMorePane800Light", Pane800)

    @Test
    fun loadMoreLandscapeLight() = captureLoadMore("loadMoreLandscapeLight", Landscape)

    @Test
    fun loadMoreLargeFontLight() = captureLoadMore("loadMoreLargeFontLight", LargeFont)

    private fun captureLoadMore(name: String, window: Window) =
        picture(name, window, stoppedAtMillis = MILLIS_UNTIL_BAR_MOVED, beforePicture = { scrollToTheEnd() }) {
            FeedPicture(
                cellsEndingWithLongestName,
                darkTheme = false,
                onModelBenchmarkClick = {},
                loadMore = longestLoadMoreLine,
            )
        }

    private fun capturePane(name: String, window: Window, darkTheme: Boolean) =
        capture(name, window, darkTheme, selectedDesign = cellsOfTenDesigns.first().id)

    private fun capture(name: String, window: Window, darkTheme: Boolean, selectedDesign: DesignId? = null) =
        picture(name, window) {
            FeedPicture(cellsOfTenDesigns, darkTheme, selectedDesign = selectedDesign, onModelBenchmarkClick = {})
        }

    private fun captureFooter(name: String, window: Window, darkTheme: Boolean) =
        picture(name, window, beforePicture = { scrollToTheEnd() }) {
            FeedPicture(cellsEndingWithLongestName, darkTheme, onModelBenchmarkClick = {})
        }

    private fun captureProblem(name: String, window: Window, darkTheme: Boolean) = picture(name, window) {
        FeedPicture(emptyList(), darkTheme, mix = MixState.FAILED, onModelBenchmarkClick = {})
    }

    private fun SkikoComposeUiTest.scrollToTheEnd() {
        onRoot().performTouchInput { repeat(SWIPES_TO_THE_END) { swipeUp() } }
    }

    private fun picture(
        name: String,
        window: Window,
        stoppedAtMillis: Long? = null,
        beforePicture: SkikoComposeUiTest.() -> Unit = {},
        content: @Composable () -> Unit,
    ) = iosPicture(
        name = "${this::class.qualifiedName}.$name",
        widthDp = window.widthDp,
        heightDp = window.heightDp,
        density = window.density,
        fontScale = window.fontScale,
        stoppedAtMillis = stoppedAtMillis,
        beforePicture = beforePicture,
        content = content,
    )
}
