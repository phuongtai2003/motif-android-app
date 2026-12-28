package dev.taiphuong.motif.feature.library.impl.saved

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
class LibraryScreenScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun savedLight() = capture(designsWithSelectedTag, darkTheme = false)

    @Test
    fun savedDark() = capture(designsWithSelectedTag, darkTheme = true)

    @Test
    fun emptyLight() = capture(nothingSaved, darkTheme = false)

    @Test
    fun emptyDark() = capture(nothingSaved, darkTheme = true)

    private fun capture(state: LibraryUiState, darkTheme: Boolean) {
        composeRule.showLibraryWithSecondFrame(state, darkTheme)
        composeRule.onRoot().captureRoboImage()
    }
}
