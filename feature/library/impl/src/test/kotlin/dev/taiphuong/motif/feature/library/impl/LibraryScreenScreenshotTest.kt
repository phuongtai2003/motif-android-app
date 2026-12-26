package dev.taiphuong.motif.feature.library.impl

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.ui.DesignCell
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

    private val cells = savedCells("Tidal Glass", "Slow Harbor", "Rising Tide")

    @Test
    fun savedLight() = capture(cells, darkTheme = false)

    @Test
    fun savedDark() = capture(cells, darkTheme = true)

    @Test
    fun emptyLight() = capture(emptyList(), darkTheme = false)

    @Test
    fun emptyDark() = capture(emptyList(), darkTheme = true)

    private fun capture(cells: List<DesignCell>, darkTheme: Boolean) {
        composeRule.showLibraryWithSecondFrame(LibraryUiState(cells, isLoading = false), darkTheme)
        composeRule.onRoot().captureRoboImage()
    }
}
