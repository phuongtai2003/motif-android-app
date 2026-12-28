package dev.taiphuong.motif.shared

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.designsystem.ColorClouds
import dev.taiphuong.motif.core.designsystem.MotifTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MotifNavigationScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    @Config(qualifiers = "w412dp-h915dp-xhdpi")
    fun barLight() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w412dp-h915dp-xhdpi")
    fun barDark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w600dp-h960dp-hdpi")
    fun railLight() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w600dp-h960dp-hdpi")
    fun railDark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w915dp-h412dp-xhdpi")
    fun railInLandscapeLight() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w915dp-h412dp-xhdpi")
    fun railInLandscapeDark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w412dp-h915dp-xhdpi")
    fun barLargeFontLight() = capture(darkTheme = false, fontScale = 2f)

    @Test
    @Config(qualifiers = "w412dp-h915dp-xhdpi")
    fun barLargeFontDark() = capture(darkTheme = true, fontScale = 2f)

    private fun capture(darkTheme: Boolean, fontScale: Float = 1f) {
        RuntimeEnvironment.setFontScale(fontScale)
        val drawnFrame = mutableIntStateOf(0)
        composeRule.setContent {
            MotifTheme(darkTheme = darkTheme) {
                MotifNavigation(AppDestination.FEED, isVisible = true, onSelect = {}) {
                    ColorClouds(Modifier.fillMaxSize().drawBehind { drawnFrame.intValue })
                }
            }
        }
        composeRule.waitForIdle()
        drawnFrame.intValue++
        composeRule.onRoot().captureRoboImage()
    }
}
