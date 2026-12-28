package dev.taiphuong.motif.feature.settings.impl.aimodels

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val MILLIS_UNTIL_BAR_MOVED = 1_000L

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AiModelsSizesScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun width360Light() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun width360Dark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w412dp-h915dp-xhdpi")
    fun width412Light() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w412dp-h915dp-xhdpi")
    fun width412Dark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w600dp-h960dp-hdpi")
    fun width600Light() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w600dp-h960dp-hdpi")
    fun width600Dark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w840dp-h900dp-hdpi")
    fun width840Light() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w840dp-h900dp-hdpi")
    fun width840Dark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w1280dp-h800dp-mdpi")
    fun width1280Light() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w1280dp-h800dp-mdpi")
    fun width1280Dark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w1600dp-h1000dp-mdpi")
    fun width1600Light() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w1600dp-h1000dp-mdpi")
    fun width1600Dark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w915dp-h412dp-xhdpi")
    fun landscapeLight() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w915dp-h412dp-xhdpi")
    fun landscapeDark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w412dp-h915dp-xhdpi")
    fun largeFontLight() = capture(darkTheme = false, fontScale = 2f)

    @Test
    @Config(qualifiers = "w412dp-h915dp-xhdpi")
    fun largeFontDark() = capture(darkTheme = true, fontScale = 2f)

    private fun capture(darkTheme: Boolean, fontScale: Float = 1f) {
        RuntimeEnvironment.setFontScale(fontScale)
        composeRule.mainClock.autoAdvance = false
        composeRule.showAiModels(oneInUseAndOneDownloading, darkTheme)
        composeRule.mainClock.advanceTimeBy(MILLIS_UNTIL_BAR_MOVED)
        composeRule.onRoot().captureRoboImage()
    }
}
