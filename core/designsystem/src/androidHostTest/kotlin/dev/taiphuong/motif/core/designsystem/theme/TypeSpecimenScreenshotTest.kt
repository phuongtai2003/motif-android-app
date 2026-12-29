package dev.taiphuong.motif.core.designsystem.theme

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
@Config(qualifiers = "w412dp-h500dp-xhdpi")
class TypeSpecimenScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun typeSpecimenLight() = capture(darkTheme = false)

    @Test
    fun typeSpecimenDark() = capture(darkTheme = true)

    private fun capture(darkTheme: Boolean) {
        composeRule.setContent {
            MotifTheme(darkTheme = darkTheme) { TypeSpecimen() }
        }
        composeRule.onRoot().captureRoboImage()
    }
}
