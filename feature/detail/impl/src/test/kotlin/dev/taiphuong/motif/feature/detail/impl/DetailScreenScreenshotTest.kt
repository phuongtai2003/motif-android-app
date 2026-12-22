package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.designsystem.MotifBackground
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.core.testing.musicCard03
import dev.taiphuong.motif.core.testing.sampleDesign
import dev.taiphuong.motif.core.testing.sampleTokenWording
import dev.taiphuong.motif.domain.design.compilePrompt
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
        manifest = musicCard03,
        prompt = compilePrompt(design.recipe, musicCard03, sampleTokenWording, includeScreenSizes = true),
        isLoading = false,
    )

    @Test
    fun detailLight() = capture(state, darkTheme = false)

    @Test
    fun detailDark() = capture(state, darkTheme = true)

    @Test
    @Config(qualifiers = "w840dp-h600dp-xhdpi")
    fun sideBySide() = capture(state, darkTheme = false)

    @Test
    fun expanded() = capture(state.copy(isExpanded = true), darkTheme = false)

    @Test
    fun selectedPhrase() = capture(state.copy(highlightedToken = "radius"), darkTheme = false)

    @Test
    fun tabletSize() = capture(state.copy(size = DesignSize.TABLET), darkTheme = false)

    private fun capture(state: DetailUiState, darkTheme: Boolean) {
        composeRule.setContent {
            MotifTheme(darkTheme = darkTheme) {
                MotifBackground {
                    DetailScreen(state = state, onAction = {}, onBack = {})
                }
            }
        }
        composeRule.onRoot().captureRoboImage()
    }
}
