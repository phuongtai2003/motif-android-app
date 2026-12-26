package dev.taiphuong.motif.feature.detail.impl

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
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
class DetailSizesScreenshotTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun width360Light() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun width360Dark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w412dp-h915dp-xhdpi")
    fun width412Light() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w412dp-h915dp-xhdpi")
    fun width412Dark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w600dp-h960dp-hdpi")
    fun width600Light() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w600dp-h960dp-hdpi")
    fun width600Dark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w840dp-h900dp-hdpi")
    fun width840Light() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w840dp-h900dp-hdpi")
    fun width840Dark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w1280dp-h800dp-mdpi")
    fun width1280Light() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w1280dp-h800dp-mdpi")
    fun width1280Dark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w1600dp-h1000dp-mdpi")
    fun width1600Light() = capture(darkTheme = false)

    @Test
    @Config(qualifiers = "w1600dp-h1000dp-mdpi")
    fun width1600Dark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = "w344dp-h900dp-xhdpi")
    fun pane344Light() = capturePane(darkTheme = false)

    @Test
    @Config(qualifiers = "w344dp-h900dp-xhdpi")
    fun pane344Dark() = capturePane(darkTheme = true)

    @Test
    @Config(qualifiers = "w584dp-h800dp-hdpi")
    fun pane584Light() = capturePane(darkTheme = false)

    @Test
    @Config(qualifiers = "w584dp-h800dp-hdpi")
    fun pane584Dark() = capturePane(darkTheme = true)

    @Test
    @Config(qualifiers = "w704dp-h1000dp-hdpi")
    fun pane704Light() = capturePane(darkTheme = false)

    @Test
    @Config(qualifiers = "w704dp-h1000dp-hdpi")
    fun pane704Dark() = capturePane(darkTheme = true)

    @Test
    @Config(qualifiers = "w701dp-h841dp-hdpi")
    fun halfOpenLight() = captureHalfOpen(darkTheme = false)

    @Test
    @Config(qualifiers = "w701dp-h841dp-hdpi")
    fun halfOpenDark() = captureHalfOpen(darkTheme = true)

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

    @Test
    @Config(qualifiers = "w915dp-h412dp-xhdpi")
    fun landscapeKeyboardLight() = capture(darkTheme = false) { openKeyboardOnHexField() }

    @Test
    @Config(qualifiers = "w915dp-h412dp-xhdpi")
    fun landscapeKeyboardDark() = capture(darkTheme = true) { openKeyboardOnHexField() }

    private fun openKeyboardOnHexField() {
        composeRule.onNodeWithText("Primary").performScrollTo().performClick()
        composeRule.onNodeWithText("Hex").performScrollTo().performClick()
        val keyboard = Insets.of(0, 0, 0, with(composeRule.density) { 242.dp.roundToPx() })
        val type = WindowInsetsCompat.Type.ime()
        val insets = WindowInsetsCompat.Builder().setInsets(type, keyboard).setVisible(type, true).build()
        composeRule.runOnUiThread {
            ViewCompat.dispatchApplyWindowInsets(composeRule.activity.window.decorView, insets)
        }
    }

    private fun capturePane(darkTheme: Boolean) = capture(darkTheme, onBack = null)

    private fun captureHalfOpen(darkTheme: Boolean) {
        val window = composeRule.activity.window.decorView
        val middle = (window.height / 2).toFloat()
        capture(darkTheme, tabletopFold = Rect(0f, middle, window.width.toFloat(), middle))
    }

    private fun capture(
        darkTheme: Boolean,
        fontScale: Float = 1f,
        onBack: (() -> Unit)? = {},
        tabletopFold: Rect? = null,
        beforePicture: () -> Unit = {},
    ) {
        RuntimeEnvironment.setFontScale(fontScale)
        val design = sampleDesign(1, "Tidal Glass")
        val state = DetailUiState(
            design = design,
            recipe = design.recipe.resolved(musicCard03),
            manifest = musicCard03,
            prompt = compilePrompt(design.recipe, musicCard03, sampleTokenWording, includeScreenSizes = true),
            isLoading = false,
        )
        composeRule.setContent {
            MotifTheme(darkTheme = darkTheme) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    DetailScreen(state = state, onAction = {}, onBack = onBack, tabletopFold = tabletopFold)
                }
            }
        }
        beforePicture()
        composeRule.onAllNodes(isRoot()).onFirst().captureRoboImage()
    }
}
