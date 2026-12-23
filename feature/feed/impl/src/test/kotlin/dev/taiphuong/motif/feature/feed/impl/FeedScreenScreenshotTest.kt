package dev.taiphuong.motif.feature.feed.impl

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.model.DesignId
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
        FeedCard(DesignId(1), "Tidal Glass", ComponentType.CARD),
        FeedCard(DesignId(2), "Lemon Press", ComponentType.BUTTON),
        FeedCard(DesignId(3), "Rising Tide", ComponentType.CHART),
    )

    @Test
    fun feedLight() = capture(cards, darkTheme = false)

    @Test
    fun feedDark() = capture(cards, darkTheme = true)

    @Test
    fun emptyLight() = capture(emptyList(), darkTheme = false)

    @Test
    fun emptyDark() = capture(emptyList(), darkTheme = true)

    private fun capture(cards: List<FeedCard>, darkTheme: Boolean) {
        composeRule.showFeedWithSecondFrame(cards, darkTheme)
        composeRule.onRoot().captureRoboImage()
    }
}
