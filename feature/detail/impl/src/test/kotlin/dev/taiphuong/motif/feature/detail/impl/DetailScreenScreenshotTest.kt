package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.designsystem.MotifBackground
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.core.testing.musicCard03
import dev.taiphuong.motif.core.testing.sampleDesign
import dev.taiphuong.motif.core.testing.sampleTokenWording
import dev.taiphuong.motif.domain.design.Recipe
import dev.taiphuong.motif.domain.design.TokenValue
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
    private val state = stateOf(design.recipe)
    private val smoothPress = stateOf(
        design.recipe.copy(tokens = design.recipe.tokens + ("pressEase" to TokenValue.Option("smooth"))),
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

    @Test
    @Config(qualifiers = "w412dp-h2800dp-xhdpi")
    fun controlsLight() = capture(smoothPress, darkTheme = false)

    @Test
    @Config(qualifiers = "w412dp-h2800dp-xhdpi")
    fun controlsDark() = capture(smoothPress, darkTheme = true)

    @Test
    fun colorEditorLight() = capture(state, darkTheme = false) { openPrimaryColor() }

    @Test
    fun colorEditorDark() = capture(state, darkTheme = true) { openPrimaryColor() }

    @Test
    fun invalidHex() = capture(state, darkTheme = false) {
        openPrimaryColor()
        composeRule.onNodeWithText("Hex").performTextReplacement("#12")
        composeRule.onNodeWithText("Accent").performScrollTo()
    }

    private fun stateOf(recipe: Recipe) = DetailUiState(
        design = design,
        recipe = recipe.resolved(musicCard03),
        manifest = musicCard03,
        prompt = compilePrompt(recipe, musicCard03, sampleTokenWording, includeScreenSizes = true),
        isLoading = false,
    )

    private fun openPrimaryColor() {
        composeRule.onNodeWithText("Primary").performScrollTo().performSemanticsAction(SemanticsActions.Expand)
        composeRule.onNodeWithText("Accent").performScrollTo()
    }

    private fun capture(state: DetailUiState, darkTheme: Boolean, prepare: () -> Unit = {}) {
        composeRule.setContent {
            MotifTheme(darkTheme = darkTheme) {
                MotifBackground {
                    DetailScreen(state = state, onAction = {}, onBack = {})
                }
            }
        }
        prepare()
        composeRule.onRoot().captureRoboImage()
    }
}
