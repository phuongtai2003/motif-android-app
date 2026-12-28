package dev.taiphuong.motif.shared

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.designsystem.MotifTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class DatabaseErrorScreenScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun databaseErrorLight() = capture(darkTheme = false)

    @Test
    fun databaseErrorDark() = capture(darkTheme = true)

    @Test
    fun databaseErrorAfterFailedTryLight() = capture(darkTheme = false, hasTryAgainFailed = true)

    @Test
    fun databaseErrorAfterFailedTryDark() = capture(darkTheme = true, hasTryAgainFailed = true)

    private fun capture(darkTheme: Boolean, hasTryAgainFailed: Boolean = false) {
        composeRule.setContent {
            MotifTheme(darkTheme = darkTheme) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    DatabaseErrorScreen(hasTryAgainFailed, onTryAgain = {}, onStartFresh = {})
                }
            }
        }
        composeRule.onRoot().captureRoboImage()
    }
}
