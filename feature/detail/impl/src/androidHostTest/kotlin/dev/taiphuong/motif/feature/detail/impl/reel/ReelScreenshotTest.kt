package dev.taiphuong.motif.feature.detail.impl.reel

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class ReelScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun card() = capture(reelOf(cardPage), darkTheme = false)

    @Test
    fun button() = capture(reelOf(buttonPage), darkTheme = false)

    @Test
    fun savedLight() = capture(reelOf(cardPage.saved()), darkTheme = false)

    @Test
    fun savedDark() = capture(reelOf(buttonPage.saved()), darkTheme = true)

    @Test
    @Config(qualifiers = "w412dp-h915dp-xhdpi", fontScale = 2f)
    fun largeFont() = capture(reelOf(cardPage), darkTheme = false)

    @Test
    @Config(qualifiers = "w915dp-h412dp-xhdpi")
    fun turned() = capture(reelOf(cardPage), darkTheme = false)

    @Test
    @Config(qualifiers = "w680dp-h800dp-xhdpi")
    fun twoPanes() = capture(reelOf(cardPage.saved()), darkTheme = false, showsBack = false)

    @Test
    fun blocks() = capture(reelOf(blocksPage), darkTheme = false)

    @Test
    @Config(qualifiers = "w1280dp-h800dp-xhdpi")
    fun blocksWide() = capture(reelOf(blocksPage), darkTheme = false)

    @Test
    fun widget() = capture(reelOf(widgetPage), darkTheme = false)

    @Test
    @Config(qualifiers = "w915dp-h412dp-xhdpi")
    fun widgetTurned() = capture(reelOf(widgetPage), darkTheme = false)

    @Test
    @Config(qualifiers = "w568dp-h320dp-xhdpi")
    fun widgetTurnedNarrow() = capture(reelOf(widgetPage), darkTheme = false)

    @Test
    @Config(qualifiers = "w412dp-h915dp-xhdpi", fontScale = 2f)
    fun widgetLargeFont() = capture(reelOf(widgetPage), darkTheme = false)

    @Test
    fun notFoundLight() = capture(pageWithoutDesign, darkTheme = false)

    @Test
    fun notFoundDark() = capture(pageWithoutDesign, darkTheme = true)

    private fun capture(state: ReelUiState, darkTheme: Boolean, showsBack: Boolean = true) {
        composeRule.setContent { ReelPicture(state, darkTheme, showsBack) }
        composeRule.onRoot().captureRoboImage()
    }
}
