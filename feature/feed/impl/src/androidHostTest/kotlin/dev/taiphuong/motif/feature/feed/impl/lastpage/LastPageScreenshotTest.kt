package dev.taiphuong.motif.feature.feed.impl.lastpage

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.feature.feed.impl.MILLIS_UNTIL_BAR_MOVED
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class LastPageScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun runningLight() = capture(running, darkTheme = false)

    @Test
    fun runningDark() = capture(running, darkTheme = true)

    @Test
    fun outOfMemory() = capture(outOfMemory, darkTheme = false)

    @Test
    fun withoutModel() = capture(withoutModel, darkTheme = false)

    @Test
    @Config(qualifiers = "w915dp-h412dp-xhdpi", fontScale = 2f)
    fun turnedLargeFont() = capture(outOfMemory, darkTheme = false)

    private fun capture(state: LastPageUiState, darkTheme: Boolean) {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent { LastPagePicture(state, darkTheme) }
        composeRule.mainClock.advanceTimeBy(MILLIS_UNTIL_BAR_MOVED)
        composeRule.onRoot().captureRoboImage()
    }
}
