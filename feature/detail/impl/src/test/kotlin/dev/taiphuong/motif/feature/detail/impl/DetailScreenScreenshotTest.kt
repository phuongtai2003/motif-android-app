package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.designsystem.MotifBackground
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.core.testing.sampleDesign
import dev.taiphuong.motif.domain.design.musicCard03
import dev.taiphuong.motif.domain.design.resolved
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class DetailScreenScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val design = sampleDesign(1, "Tidal Glass")
    private val state = DetailUiState(
        design = design,
        recipe = design.recipe.resolved(musicCard03),
        isLoading = false,
    )

    @Test
    fun detailLight() = capture(darkTheme = false)

    @Test
    fun detailDark() = capture(darkTheme = true)

    private fun capture(darkTheme: Boolean) {
        composeRule.setContent {
            MotifTheme(darkTheme = darkTheme) {
                MotifBackground {
                    DetailScreen(state = state, onBack = {})
                }
            }
        }
        composeRule.onRoot().captureRoboImage()
    }
}
