package dev.taiphuong.motif.feature.feed.impl

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.designsystem.MotifBackground
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.Design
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

    private val state = FeedUiState(
        designs = listOf("Tidal Glass", "Slow Harbor", "Paper Lantern", "Quiet Orchard")
            .mapIndexed { index, title -> Design(DesignId(index + 1L), title) },
        isLoading = false,
    )

    @Test
    fun feedLight() = capture(darkTheme = false)

    @Test
    fun feedDark() = capture(darkTheme = true)

    private fun capture(darkTheme: Boolean) {
        composeRule.setContent {
            MotifTheme(darkTheme = darkTheme) {
                MotifBackground {
                    FeedScreen(state = state, onDesignClick = {}, onModelBenchmarkClick = null)
                }
            }
        }
        composeRule.onRoot().captureRoboImage()
    }
}
