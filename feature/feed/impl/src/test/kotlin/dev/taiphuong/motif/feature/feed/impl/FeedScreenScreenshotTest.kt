package dev.taiphuong.motif.feature.feed.impl

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import com.github.takahirom.roborazzi.captureRoboImage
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

    private val cards = listOf(
        cardDesign(1, "Tidal Glass"),
        buttonDesign(2, "Lemon Press"),
        cardDesign(3, "Rising Tide").withoutBlur().copy(type = ComponentType.CHART),
    )

    @Test
    fun feedLight() = capture(cards, darkTheme = false)

    @Test
    fun feedDark() = capture(cards, darkTheme = true)

    @Test
    fun emptyLight() = capture(emptyList(), darkTheme = false)

    @Test
    fun emptyDark() = capture(emptyList(), darkTheme = true)

    @Test
    fun scrolledLight() = captureScrolled(darkTheme = false)

    @Test
    fun scrolledDark() = captureScrolled(darkTheme = true)

    private fun captureScrolled(darkTheme: Boolean) {
        composeRule.showFeedWithSecondFrame(List(10) { index -> cardDesign(index + 1L, "Tidal Glass") }, darkTheme)
        composeRule.onRoot().performTouchInput { swipeUp(startY = height * 0.8f, endY = height * 0.5f) }
        composeRule.onRoot().captureRoboImage()
    }

    private fun capture(cards: List<FeedCard>, darkTheme: Boolean) {
        composeRule.showFeedWithSecondFrame(cards, darkTheme)
        composeRule.onRoot().captureRoboImage()
    }
}
