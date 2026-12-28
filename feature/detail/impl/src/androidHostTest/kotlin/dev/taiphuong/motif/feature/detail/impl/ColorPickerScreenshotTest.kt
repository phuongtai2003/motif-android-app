package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import com.github.takahirom.roborazzi.captureRoboImage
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
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ColorPickerScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    @Config(qualifiers = "w412dp-h915dp-xhdpi")
    fun width412Light() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w412dp-h915dp-xhdpi")
    fun width412Dark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w915dp-h412dp-xhdpi")
    fun landscapeLight() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w915dp-h412dp-xhdpi")
    fun landscapeDark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w412dp-h915dp-xhdpi")
    fun largeFontLight() = capture(darkTheme = false, fontScale = 2f)

    @Test
    @Config(qualifiers = "w412dp-h915dp-xhdpi")
    fun largeFontDark() = capture(darkTheme = true, fontScale = 2f)

    private fun capture(darkTheme: Boolean, fontScale: Float = 1f) {
        RuntimeEnvironment.setFontScale(fontScale)
        val design = sampleDesign(1, "Tidal Glass")
        val recipe = design.recipe.resolved(musicCard03)
        val state = DetailUiState(
            design = design,
            recipe = recipe,
            manifest = musicCard03,
            swatches = recipe.distinctColors(),
            prompt = compilePrompt(design.recipe, musicCard03, sampleTokenWording, includeScreenSizes = true),
            isLoading = false,
        )
        composeRule.setContent {
            MotifTheme(darkTheme = darkTheme) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    DetailScreen(state = state, onAction = {}, onBack = {})
                }
            }
        }
        composeRule.onNodeWithText("Primary").performScrollTo().performSemanticsAction(SemanticsActions.Expand)
        composeRule.onNodeWithText("Accent").performScrollTo()
        composeRule.onNodeWithText("Hex").performScrollTo()
        composeRule.onRoot().captureRoboImage()
    }
}
