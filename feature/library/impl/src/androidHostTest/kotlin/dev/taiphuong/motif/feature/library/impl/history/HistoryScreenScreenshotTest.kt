package dev.taiphuong.motif.feature.library.impl.history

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
class HistoryScreenScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun designsLight() = capture(tenSeenDesigns, darkTheme = false)

    @Test
    fun designsDark() = capture(tenSeenDesigns, darkTheme = true)

    @Test
    fun emptyLight() = capture(nothingSeen, darkTheme = false)

    @Test
    fun emptyDark() = capture(nothingSeen, darkTheme = true)

    private fun capture(cells: List<DesignCell>, darkTheme: Boolean) {
        composeRule.showHistoryWithSecondFrame(cells, darkTheme)
        composeRule.onRoot().captureRoboImage()
    }
}
