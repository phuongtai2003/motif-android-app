package dev.taiphuong.motif.feature.feed.impl

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.domain.design.ComponentType
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class FeedScreenScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val cells = listOf(
        cardCell(1, "Tidal Glass").copy(isSaved = true),
        buttonCell(2, "Lemon Press"),
        cardCell(3, "Rising Tide").withoutBlur().copy(type = ComponentType.CHART),
    )

    @Test
    fun feedLight() = capture(cells, darkTheme = false)

    @Test
    fun feedDark() = capture(cells, darkTheme = true)

    @Test
    fun emptyLight() = capture(emptyList(), darkTheme = false)

    @Test
    fun emptyDark() = capture(emptyList(), darkTheme = true)

    @Test
    fun scrolledLight() = captureScrolled(darkTheme = false)

    @Test
    fun scrolledDark() = captureScrolled(darkTheme = true)

    private fun captureScrolled(darkTheme: Boolean) {
        composeRule.showFeedWithSecondFrame(List(10) { index -> cardCell(index + 1L, "Tidal Glass") }, darkTheme)
        composeRule.onRoot().performTouchInput { swipeUp(startY = height * 0.8f, endY = height * 0.5f) }
        composeRule.onRoot().captureRoboImage()
    }

    private fun capture(cells: List<DesignCell>, darkTheme: Boolean) {
        composeRule.showFeedWithSecondFrame(cells, darkTheme)
        composeRule.onRoot().captureRoboImage()
    }
}
