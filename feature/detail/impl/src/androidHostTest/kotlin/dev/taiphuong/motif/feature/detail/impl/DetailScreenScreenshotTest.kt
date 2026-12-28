package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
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
    private val saved = state.copy(design = design.copy(isSaved = true))
    private val notFound = DetailUiState(isLoading = false)
    private val smoothPress = stateOf(
        design.recipe.copy(tokens = design.recipe.tokens + ("pressEase" to TokenValue.Option("smooth"))),
    )
    private val withLocks = smoothPress.copy(
        lockedTokens = setOf("bg", "surface", "primary", "accent", "text", "radius", "font", "pressDuration"),
        isTemplateLocked = false,
    )

    @Test
    fun detailLight() = capture(saved, darkTheme = false)

    @Test
    fun detailDark() = capture(saved, darkTheme = true)

    @Test
    fun notFoundLight() = capture(notFound, darkTheme = false)

    @Test
    fun notFoundDark() = capture(notFound, darkTheme = true)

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
    @Config(qualifiers = "w412dp-h3900dp-xhdpi")
    fun controlsLight() = capture(smoothPress, darkTheme = false)

    @Test
    @Config(qualifiers = "w412dp-h3900dp-xhdpi")
    fun controlsDark() = capture(smoothPress, darkTheme = true)

    @Test
    @Config(qualifiers = "w412dp-h3900dp-xhdpi")
    fun locksLight() = capture(withLocks, darkTheme = false)

    @Test
    @Config(qualifiers = "w412dp-h3900dp-xhdpi")
    fun locksDark() = capture(withLocks, darkTheme = true)

    @Test
    fun colorEditorLight() = capture(state, darkTheme = false) { openPrimaryColor() }

    @Test
    fun colorEditorDark() = capture(state, darkTheme = true) { openPrimaryColor() }

    @Test
    fun copyMenuLight() = captureCopyMenu(includeScreenSizes = false, darkTheme = false)

    @Test
    fun copyMenuDark() = captureCopyMenu(includeScreenSizes = false, darkTheme = true)

    @Test
    fun copyMenuCheckedLight() = captureCopyMenu(includeScreenSizes = true, darkTheme = false)

    @Test
    fun copyMenuCheckedDark() = captureCopyMenu(includeScreenSizes = true, darkTheme = true)

    @Test
    fun invalidHex() = capture(state, darkTheme = false) {
        openPrimaryColor()
        composeRule.onNodeWithText("Hex").performTextReplacement("#12")
    }

    @Test
    @Config(qualifiers = "w412dp-h684dp-xhdpi")
    fun stageTemplatesLight() = captureTemplates(darkTheme = false)

    @Test
    @Config(qualifiers = "w380dp-h1029dp-xhdpi")
    fun stageSizesLight() = captureSizes(darkTheme = false)

    @Test
    @Config(qualifiers = "w412dp-h684dp-xhdpi")
    fun stageTemplatesDark() = captureTemplates(darkTheme = true)

    @Test
    @Config(qualifiers = "w380dp-h1029dp-xhdpi")
    fun stageSizesDark() = captureSizes(darkTheme = true)

    private fun stateOf(recipe: Recipe) = DetailUiState(
        design = design,
        recipe = recipe.resolved(musicCard03),
        manifest = musicCard03,
        swatches = recipe.resolved(musicCard03).distinctColors(),
        prompt = compilePrompt(recipe, musicCard03, sampleTokenWording, includeScreenSizes = true),
        isLoading = false,
    )

    private fun openPrimaryColor() {
        composeRule.onNodeWithText("Primary").performScrollTo().performSemanticsAction(SemanticsActions.Expand)
        composeRule.onNodeWithText("Accent").performScrollTo()
    }

    private fun capture(state: DetailUiState, darkTheme: Boolean, prepare: () -> Unit = {}) {
        show(state, darkTheme)
        prepare()
        composeRule.onRoot().captureRoboImage()
    }

    @OptIn(ExperimentalRoborazziApi::class)
    private fun captureCopyMenu(includeScreenSizes: Boolean, darkTheme: Boolean) {
        show(state.copy(includeScreenSizes = includeScreenSizes), darkTheme)
        composeRule.onNodeWithContentDescription("More copy options").performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
        captureScreenRoboImage()
    }

    private fun show(state: DetailUiState, darkTheme: Boolean) {
        composeRule.setContent {
            MotifTheme(darkTheme = darkTheme) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    DetailScreen(state = state, onAction = {}, onBack = {})
                }
            }
        }
    }

    private fun captureStages(darkTheme: Boolean, stages: @Composable ColumnScope.() -> Unit) {
        composeRule.setContent {
            MotifTheme(darkTheme = darkTheme) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    Column(
                        modifier = Modifier.padding(26.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        content = stages,
                    )
                }
            }
        }
        composeRule.onRoot().captureRoboImage()
    }

    private fun captureTemplates(darkTheme: Boolean) = captureStages(darkTheme) {
        listOf(design.recipe.resolved(musicCard03), sampler, ctaButton).forEach { recipe ->
            Stage(recipe, DesignSize.PHONE, highlightedToken = null, Modifier.size(360.dp, 200.dp))
        }
    }

    private fun captureSizes(darkTheme: Boolean) = captureStages(darkTheme) {
        DesignSize.entries.forEach { size ->
            Stage(design.recipe.resolved(musicCard03), size, highlightedToken = null, Modifier.size(328.dp, 315.dp))
        }
    }

    private val sampler = Recipe(
        template = "sampler_01",
        title = "Quiet Orchard",
        slots = mapOf(
            "title" to "Under the Pear Tree",
            "body" to "Pick what is ripe, leave the rest, and come back on Sunday.",
            "action" to "Save my spot",
        ),
        tokens = mapOf(
            "bg" to TokenValue.Color("#E9F0E1"),
            "surface" to TokenValue.Color("#FFFDF7"),
            "surfaceAlpha" to TokenValue.Number(60),
            "primary" to TokenValue.Color("#4C7A4F"),
            "accent" to TokenValue.Color("#E8A87C"),
            "radius" to TokenValue.Number(24),
            "blur" to TokenValue.Number(12),
        ),
        tags = emptyList(),
    )

    private val ctaButton = Recipe(
        template = "cta_button_01",
        title = "First Light",
        slots = mapOf("label" to "Get started", "secondary" to "Maybe later"),
        tokens = mapOf(
            "bg" to TokenValue.Color("#FFF4EC"),
            "primary" to TokenValue.Color("#C8452B"),
            "accent" to TokenValue.Color("#F2A541"),
            "radius" to TokenValue.Number(28),
            "borderWidth" to TokenValue.Number(2),
        ),
        tags = emptyList(),
    )
}
