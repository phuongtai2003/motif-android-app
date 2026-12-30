package dev.taiphuong.motif.feature.feed.impl

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.model.DesignId
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val WIDTH_360 = "w360dp-h800dp-xhdpi"
private const val WIDTH_412 = "w412dp-h915dp-xhdpi"
private const val WIDTH_600 = "w600dp-h960dp-hdpi"
private const val PANE_400 = "w400dp-h900dp-xhdpi"
private const val PANE_600 = "w600dp-h800dp-hdpi"
private const val PANE_800 = "w800dp-h1000dp-hdpi"
private const val LANDSCAPE = "w915dp-h412dp-xhdpi"

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FeedSizesScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    @Config(qualifiers = WIDTH_360)
    fun width360Light() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = WIDTH_360)
    fun width360Dark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = WIDTH_412)
    fun width412Light() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = WIDTH_412)
    fun width412Dark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = WIDTH_600)
    fun width600Light() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = WIDTH_600)
    fun width600Dark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = PANE_400)
    fun pane400Light() = capturePane(darkTheme = false)

    @Test
    @Config(qualifiers = PANE_400)
    fun pane400Dark() = capturePane(darkTheme = true)

    @Test
    @Config(qualifiers = PANE_600)
    fun pane600Light() = capturePane(darkTheme = false)

    @Test
    @Config(qualifiers = PANE_600)
    fun pane600Dark() = capturePane(darkTheme = true)

    @Test
    @Config(qualifiers = PANE_800)
    fun pane800Light() = capturePane(darkTheme = false)

    @Test
    @Config(qualifiers = PANE_800)
    fun pane800Dark() = capturePane(darkTheme = true)

    @Test
    @Config(qualifiers = LANDSCAPE)
    fun landscapeLight() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = LANDSCAPE)
    fun landscapeDark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = WIDTH_412)
    fun largeFontLight() = capture(darkTheme = false, fontScale = 2f)

    @Test
    @Config(qualifiers = WIDTH_412)
    fun largeFontDark() = capture(darkTheme = true, fontScale = 2f)

    @Test
    @Config(qualifiers = WIDTH_360)
    fun footerWidth360Light() = captureFooter(darkTheme = false)

    @Test
    @Config(qualifiers = WIDTH_360)
    fun footerWidth360Dark() = captureFooter(darkTheme = true)

    @Test
    @Config(qualifiers = WIDTH_412)
    fun footerWidth412Light() = captureFooter(darkTheme = false)

    @Test
    @Config(qualifiers = WIDTH_412)
    fun footerWidth412Dark() = captureFooter(darkTheme = true)

    @Test
    @Config(qualifiers = WIDTH_600)
    fun footerWidth600Light() = captureFooter(darkTheme = false)

    @Test
    @Config(qualifiers = WIDTH_600)
    fun footerWidth600Dark() = captureFooter(darkTheme = true)

    @Test
    @Config(qualifiers = PANE_400)
    fun footerPane400Light() = captureFooter(darkTheme = false)

    @Test
    @Config(qualifiers = PANE_400)
    fun footerPane400Dark() = captureFooter(darkTheme = true)

    @Test
    @Config(qualifiers = PANE_600)
    fun footerPane600Light() = captureFooter(darkTheme = false)

    @Test
    @Config(qualifiers = PANE_600)
    fun footerPane600Dark() = captureFooter(darkTheme = true)

    @Test
    @Config(qualifiers = PANE_800)
    fun footerPane800Light() = captureFooter(darkTheme = false)

    @Test
    @Config(qualifiers = PANE_800)
    fun footerPane800Dark() = captureFooter(darkTheme = true)

    @Test
    @Config(qualifiers = LANDSCAPE)
    fun footerLandscapeLight() = captureFooter(darkTheme = false)

    @Test
    @Config(qualifiers = LANDSCAPE)
    fun footerLandscapeDark() = captureFooter(darkTheme = true)

    @Test
    @Config(qualifiers = WIDTH_412)
    fun footerLargeFontLight() = captureFooter(darkTheme = false, fontScale = 2f)

    @Test
    @Config(qualifiers = WIDTH_412)
    fun footerLargeFontDark() = captureFooter(darkTheme = true, fontScale = 2f)

    @Test
    @Config(qualifiers = WIDTH_360)
    fun problemWidth360Light() = captureProblem(darkTheme = false)

    @Test
    @Config(qualifiers = WIDTH_360)
    fun problemWidth360Dark() = captureProblem(darkTheme = true)

    @Test
    @Config(qualifiers = WIDTH_412)
    fun problemWidth412Light() = captureProblem(darkTheme = false)

    @Test
    @Config(qualifiers = WIDTH_412)
    fun problemWidth412Dark() = captureProblem(darkTheme = true)

    @Test
    @Config(qualifiers = WIDTH_600)
    fun problemWidth600Light() = captureProblem(darkTheme = false)

    @Test
    @Config(qualifiers = WIDTH_600)
    fun problemWidth600Dark() = captureProblem(darkTheme = true)

    @Test
    @Config(qualifiers = PANE_400)
    fun problemPane400Light() = captureProblem(darkTheme = false)

    @Test
    @Config(qualifiers = PANE_400)
    fun problemPane400Dark() = captureProblem(darkTheme = true)

    @Test
    @Config(qualifiers = PANE_600)
    fun problemPane600Light() = captureProblem(darkTheme = false)

    @Test
    @Config(qualifiers = PANE_600)
    fun problemPane600Dark() = captureProblem(darkTheme = true)

    @Test
    @Config(qualifiers = PANE_800)
    fun problemPane800Light() = captureProblem(darkTheme = false)

    @Test
    @Config(qualifiers = PANE_800)
    fun problemPane800Dark() = captureProblem(darkTheme = true)

    @Test
    @Config(qualifiers = LANDSCAPE)
    fun problemLandscapeLight() = captureProblem(darkTheme = false)

    @Test
    @Config(qualifiers = LANDSCAPE)
    fun problemLandscapeDark() = captureProblem(darkTheme = true)

    @Test
    @Config(qualifiers = WIDTH_412)
    fun problemLargeFontLight() = captureProblem(darkTheme = false, fontScale = 2f)

    @Test
    @Config(qualifiers = WIDTH_412)
    fun problemLargeFontDark() = captureProblem(darkTheme = true, fontScale = 2f)

    @Test
    @Config(qualifiers = WIDTH_360)
    fun loadMoreWidth360Light() = captureLoadMore()

    @Test
    @Config(qualifiers = PANE_800)
    fun loadMorePane800Light() = captureLoadMore()

    @Test
    @Config(qualifiers = LANDSCAPE)
    fun loadMoreLandscapeLight() = captureLoadMore()

    @Test
    @Config(qualifiers = WIDTH_412)
    fun loadMoreLargeFontLight() = captureLoadMore(fontScale = 2f)

    private fun captureLoadMore(fontScale: Float = 1f) {
        RuntimeEnvironment.setFontScale(fontScale)
        composeRule.showEndOfFeed(
            cellsEndingWithLongestName,
            darkTheme = false,
            longestLoadMoreLine,
            onModelBenchmarkClick = {},
        )
        composeRule.onRoot().captureRoboImage()
    }

    private fun capturePane(darkTheme: Boolean) =
        capture(darkTheme, selectedDesign = cellsOfTenDesigns.first().id)

    private fun capture(darkTheme: Boolean, fontScale: Float = 1f, selectedDesign: DesignId? = null) {
        RuntimeEnvironment.setFontScale(fontScale)
        composeRule.showFeedWithSecondFrame(cellsOfTenDesigns, darkTheme, selectedDesign, onModelBenchmarkClick = {})
        composeRule.onRoot().captureRoboImage()
    }

    private fun captureFooter(darkTheme: Boolean, fontScale: Float = 1f) {
        RuntimeEnvironment.setFontScale(fontScale)
        composeRule.showFeedWithSecondFrame(cellsEndingWithLongestName, darkTheme, onModelBenchmarkClick = {})
        composeRule.onRoot().performTouchInput { repeat(SWIPES_TO_THE_END) { swipeUp() } }
        composeRule.onRoot().captureRoboImage()
    }

    private fun captureProblem(darkTheme: Boolean, fontScale: Float = 1f) {
        RuntimeEnvironment.setFontScale(fontScale)
        composeRule.showFeedWithSecondFrame(
            emptyList(),
            darkTheme,
            mix = MixState.FAILED,
            onModelBenchmarkClick = {},
        )
        composeRule.onRoot().captureRoboImage()
    }
}
