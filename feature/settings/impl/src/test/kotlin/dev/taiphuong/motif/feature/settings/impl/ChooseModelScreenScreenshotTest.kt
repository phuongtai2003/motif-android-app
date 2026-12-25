package dev.taiphuong.motif.feature.settings.impl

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
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class ChooseModelScreenScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun chooseModelLight() = capture(darkTheme = false)

    @Test
    fun chooseModelDark() = capture(darkTheme = true)

    private fun capture(darkTheme: Boolean) {
        composeRule.showChooseModel(darkTheme = darkTheme)
        composeRule.onRoot().captureRoboImage()
    }
}
