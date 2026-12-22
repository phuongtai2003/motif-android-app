package dev.taiphuong.motif.feature.detail.impl

import android.content.ClipboardManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performFirstLinkClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.LinkAnnotation
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.musicCard03
import dev.taiphuong.motif.core.testing.sampleDesign
import dev.taiphuong.motif.core.testing.sampleTokenWording
import dev.taiphuong.motif.domain.design.Design
import dev.taiphuong.motif.domain.design.Recipe
import dev.taiphuong.motif.domain.design.TemplateManifest
import dev.taiphuong.motif.domain.design.TokenSpec
import dev.taiphuong.motif.domain.design.TokenValue
import dev.taiphuong.motif.domain.design.compilePrompt
import dev.taiphuong.motif.domain.design.resolved
import dev.taiphuong.motif.domain.design.sharedTokens
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SelectSize
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SetExpanded
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SetIncludeScreenSizes
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SetToken
import dev.taiphuong.motif.feature.detail.impl.DetailAction.TogglePhrase
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class DetailScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private var state by mutableStateOf(DetailUiState())
    private val actions = mutableListOf<DetailAction>()
    private var backsOutsideDetail = 0

    @Test
    fun `the design is drawn with its texts and its play button toggles`() {
        show(musicCard())

        composeRule.onNodeWithText("Tidal Glass").assertIsDisplayed()
        composeRule.onNodeWithText("Slow Harbor").assertIsDisplayed()
        composeRule.onNodeWithText("Evening Mix").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Play").performClick()

        composeRule.onNodeWithContentDescription("Pause").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Play").assertDoesNotExist()
    }

    @Test
    fun `a sampler_01 design shows its texts and its button can be checked`() {
        showRecipe("sampler_01", mapOf("title" to "Weekend Plans", "body" to "Two bikes and a ferry.", "action" to "Count me in"))

        composeRule.onNodeWithText("Weekend Plans").assertIsDisplayed()
        composeRule.onNodeWithText("Two bikes and a ferry.").assertIsDisplayed()

        composeRule.onNodeWithText("Count me in").assertIsOff().performClick().assertIsOn()
    }

    @Test
    fun `a cta_button_01 design shows both labels as buttons`() {
        showRecipe("cta_button_01", mapOf("label" to "Get started", "secondary" to "Maybe later"))

        composeRule.onNodeWithText("Get started").assertIsDisplayed().assertHasClickAction()
        composeRule.onNodeWithText("Maybe later").assertIsDisplayed().assertHasClickAction()
    }

    @Test
    fun `without a design the not found text is shown and no design`() {
        show(DetailUiState(isLoading = false))

        composeRule.onNodeWithText("This design no longer exists").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Play").assertDoesNotExist()
    }

    @Test
    fun `on a phone the design is above the prompt`() {
        show(musicCard())

        assertTrue(bounds(play).bottom <= bounds(promptHeading).top)
    }

    @Test
    @Config(qualifiers = "w840dp-h600dp-xhdpi")
    fun `in a wide window the design is left of the prompt`() {
        show(musicCard())

        assertTrue(bounds(play).right <= bounds(promptHeading).left)
    }

    @Test
    @Config(qualifiers = "w800dp-h360dp-land-xhdpi")
    fun `on a phone in landscape the design is left of the prompt`() {
        show(musicCard())

        assertTrue(bounds(play).right <= bounds(promptHeading).left)
        assertTrue(bounds(play).bottom <= bounds(hasText("Phone")).top)
    }

    @Test
    fun `a tap on a size asks for that size`() {
        show(musicCard())

        composeRule.onNodeWithText("Tablet").performClick()

        assertEquals(listOf<DetailAction>(SelectSize(DesignSize.TABLET)), actions)
    }

    @Test
    fun `the size of the state is the selected one`() {
        show(musicCard().copy(size = DesignSize.TABLET))

        composeRule.onNodeWithText("Tablet").assertIsSelected()
        composeRule.onNodeWithText("Phone").assertIsNotSelected()
    }

    @Test
    fun `a tap on Expand asks to expand, and a tap on Collapse asks to collapse`() {
        show(musicCard())

        composeRule.onNodeWithText("Expand").performClick()
        state = state.copy(isExpanded = true)
        composeRule.onNodeWithText("Collapse").performClick()

        assertEquals(listOf<DetailAction>(SetExpanded(true), SetExpanded(false)), actions)
    }

    @Test
    fun `an expanded design is larger, has no prompt beside it and keeps its own state`() {
        show(musicCard())
        val collapsedHeight = bounds(play).height
        composeRule.onNode(play).performClick()

        state = state.copy(isExpanded = true)

        composeRule.onNode(promptHeading).assertDoesNotExist()
        composeRule.onNodeWithText("Expand").assertDoesNotExist()
        assertTrue(bounds(hasContentDescription("Pause")).height > collapsedHeight)
    }

    @Test
    fun `Back collapses an expanded design and does not leave`() {
        show(musicCard().copy(isExpanded = true))

        pressBack()

        assertEquals(listOf<DetailAction>(SetExpanded(false)), actions)
        assertEquals(0, backsOutsideDetail)
    }

    @Test
    fun `Back is left to the app when the design is not expanded`() {
        show(musicCard())

        pressBack()

        assertEquals(emptyList(), actions)
        assertEquals(1, backsOutsideDetail)
    }

    @Test
    @Config(qualifiers = "w412dp-h500dp-xhdpi")
    fun `the panels are scrolled where they were after Expand and Collapse`() {
        show(musicCard())
        val top = bounds(promptHeading).top
        composeRule.onNodeWithText("Include screen sizes").performScrollTo()
        val scrolledTop = bounds(includeScreenSizes).top
        assertTrue(bounds(promptHeading).top < top)

        state = state.copy(isExpanded = true)
        composeRule.waitForIdle()
        state = state.copy(isExpanded = false)

        assertEquals(scrolledTop, bounds(includeScreenSizes).top)
    }

    @Test
    @Config(qualifiers = "w412dp-h500dp-xhdpi")
    fun `the panels are scrolled where they were after the activity is created again`() {
        state = musicCard()
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent {
            MotifTheme { DetailScreen(state = state, onAction = {}, onBack = {}) }
        }
        composeRule.onNodeWithText("Include screen sizes").performScrollTo()
        val scrolledTop = bounds(includeScreenSizes).top

        restoration.emulateSavedInstanceStateRestore()

        assertEquals(scrolledTop, bounds(includeScreenSizes).top)
    }

    @Test
    fun `a tap on a phrase asks to toggle its token`() {
        show(musicCard())

        composeRule.onNode(promptText).performFirstLinkClick { (it.item as LinkAnnotation.Clickable).tag == "radius" }

        assertEquals(listOf<DetailAction>(TogglePhrase("radius")), actions)
    }

    @Test
    fun `every phrase of the highlighted token has a background and no other phrase has one`() {
        show(musicCard().copy(highlightedToken = "primary"))

        val text = composeRule.onNode(promptText).fetchSemanticsNode().config[SemanticsProperties.Text].single()
        val highlighted = text.getLinkAnnotations(0, text.length)
            .map { it.item as LinkAnnotation.Clickable }
            .filter { it.styles?.style?.background != Color.Unspecified }
            .map { it.tag }

        assertEquals(listOf("primary", "primary"), highlighted)
    }

    @Test
    fun `Copy puts the prompt on the clipboard as it is shown`() {
        show(musicCard())

        composeRule.onNodeWithText("Copy").performClick()
        assertTrue(musicCard03.responsivePrompt in clipboardText())
        assertEquals(state.prompt?.text, clipboardText())

        state = musicCard(includeScreenSizes = false)
        composeRule.onNodeWithText("Copy").performClick()
        assertFalse(musicCard03.responsivePrompt in clipboardText())
        assertEquals(state.prompt?.text, clipboardText())
    }

    @Test
    fun `a tap anywhere on the screen sizes row flips it`() {
        show(musicCard())
        composeRule.onNode(includeScreenSizes).assertIsOn().performTouchInput { click(centerLeft) }

        state = musicCard(includeScreenSizes = false)
        composeRule.onNode(includeScreenSizes).assertIsOff().performTouchInput { click(centerRight - Offset(1f, 0f)) }

        assertEquals(listOf<DetailAction>(SetIncludeScreenSizes(false), SetIncludeScreenSizes(true)), actions)
    }

    @Test
    fun `every token of the template has one labeled control and no other token has one`() {
        val colors = listOf("Background", "Surface", "Primary", "Accent", "Text")
        val shape = listOf("Surface opacity, 14%", "Corner radius, 32 dp", "Blur, 24 dp", "Spacing, 20 dp")
        val border = "Border width, 2 dp"
        val templates = mapOf(
            musicCard03 to shape,
            musicCard03.copy(id = "sampler_01", tokens = musicCard03.tokens + borderWidth) to shape + border,
            musicCard03.copy(id = "cta_button_01", tokens = musicCard03.tokens - "blur" + borderWidth, prompt = "") to
                shape - "Blur, 24 dp" + border,
        )
        show(musicCard())

        templates.forEach { (manifest, sliders) ->
            state = musicCard().withManifest(manifest)

            colors.forEach { composeRule.onNodeWithText(it).performScrollTo().assertIsDisplayed().assertHasClickAction() }
            assertEquals(sliders, sliderDescriptions())
            composeRule.onNodeWithText("Font").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText("Press").performScrollTo().assertIsDisplayed()
        }
    }

    @Test
    fun `every slider has the range of its token`() {
        val tokens = musicCard03.tokens + borderWidth + ("pressEase" to TokenValue.Option("smooth"))
        val manifest = musicCard03.copy(tokens = tokens)
        show(musicCard().withManifest(manifest))

        val ranges = composeRule.onAllNodes(slider).fetchSemanticsNodes().map {
            it.config[SemanticsProperties.ProgressBarRangeInfo].range
        }

        val numbers = tokenLabels.keys.map { sharedTokens.getValue(it) }.filterIsInstance<TokenSpec.Number>()
        assertEquals(numbers.map { it.min.toFloat()..it.max.toFloat() }, ranges)
        assertEquals("Press duration, 220 ms", sliderDescriptions().last())
    }

    @Test
    fun `a drag sends each new whole number once while the finger is still down`() {
        show(musicCard())

        composeRule.onNode(slider("Corner radius")).performScrollTo().performTouchInput {
            down(center)
            repeat(40) { moveBy(Offset(-3f, 0f)) }
        }

        val sent = actions.map { (it as SetToken).value as TokenValue.Number }.map { it.value }
        assertTrue(sent.size > 3)
        assertTrue(actions.all { (it as SetToken).name == "radius" })
        assertEquals(sent.distinct(), sent)
        composeRule.onNode(slider("Corner radius")).performTouchInput { up() }
        assertEquals(sent.size, actions.size)
    }

    @Test
    fun `steps smaller than a whole number add up, so a screen reader can move the border width`() {
        val manifest = musicCard03.copy(tokens = musicCard03.tokens + borderWidth)
        show(musicCard().withManifest(manifest))

        repeat(3) {
            composeRule.onNode(slider("Border width")).performSemanticsAction(SemanticsActions.SetProgress) { action ->
                val current = composeRule.onNode(slider("Border width")).fetchSemanticsNode()
                    .config[SemanticsProperties.ProgressBarRangeInfo].current
                action(current + 0.2f)
            }
        }

        assertEquals(listOf<DetailAction>(SetToken("borderWidth", TokenValue.Number(3))), actions)
    }

    @Test
    fun `the press duration is shown unless the press is a spring`() {
        show(musicCard())
        composeRule.onNode(slider("Press duration")).assertDoesNotExist()

        composeRule.onNodeWithText("Linear").performScrollTo().performClick()
        assertEquals(listOf<DetailAction>(SetToken("pressEase", TokenValue.Option("linear"))), actions)

        state = musicCard().withToken("pressEase", TokenValue.Option("linear"))
        composeRule.onNode(slider("Press duration")).assertExists()

        state = musicCard()
        composeRule.onNode(slider("Press duration")).assertDoesNotExist()
    }

    @Test
    fun `a tap on a font asks for it, and the font of the recipe is the selected one`() {
        show(musicCard())
        composeRule.onNodeWithText("Sans").performScrollTo().assertIsSelected()

        composeRule.onNodeWithText("Serif").performClick()
        assertEquals(listOf<DetailAction>(SetToken("font", TokenValue.Option("serif"))), actions)

        state = musicCard().withToken("font", TokenValue.Option("serif"))
        composeRule.onNodeWithText("Serif").assertIsSelected()
        composeRule.onNodeWithText("Sans").assertIsNotSelected()
    }

    @Test
    fun `the open color editor is still open after Expand and Collapse`() {
        show(musicCard())
        composeRule.onNodeWithText("Primary").performScrollTo().performClick()

        state = state.copy(isExpanded = true)
        composeRule.onNodeWithText("Hex").assertDoesNotExist()
        state = state.copy(isExpanded = false)

        composeRule.onNodeWithText("Hex").assertExists()
    }

    @Test
    fun `the open color editor is still open after the activity is created again`() {
        state = musicCard()
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent {
            MotifTheme { DetailScreen(state = state, onAction = {}, onBack = {}) }
        }
        composeRule.onNodeWithText("Primary").performScrollTo().performClick()

        restoration.emulateSavedInstanceStateRestore()

        composeRule.onNodeWithText("Hex").assertExists()
    }

    @Test
    @Config(qualifiers = "w360dp-h740dp-xhdpi")
    fun `the whole hex field is in view while the keyboard is open`() {
        show(musicCard())
        composeRule.onNodeWithText("Primary").performScrollTo().performClick()
        composeRule.onNodeWithText("Hex").performScrollTo().performClick()

        openKeyboard(height = 600)

        composeRule.waitForIdle()
        val field = composeRule.onNodeWithText("Hex").fetchSemanticsNode()
        assertEquals(field.size.height.toFloat(), field.boundsInRoot.height)
    }

    @Test
    @Config(qualifiers = "w360dp-h740dp-xhdpi")
    fun `the error of a wrong hex value is in view while the keyboard is open`() {
        show(musicCard())
        composeRule.onNodeWithText("Primary").performScrollTo().performClick()
        composeRule.onNodeWithText("Hex").performScrollTo().performClick()
        openKeyboard(height = 600)

        composeRule.onNodeWithText("Hex").performTextReplacement("#12")

        composeRule.onNodeWithText("Use #RRGGBB", useUnmergedTree = true).assertIsDisplayed()
    }

    private fun openKeyboard(height: Int) = composeRule.runOnUiThread {
        val insets = WindowInsetsCompat.Builder()
            .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, height))
            .setVisible(WindowInsetsCompat.Type.ime(), true)
            .build()
        ViewCompat.dispatchApplyWindowInsets(composeRule.activity.window.decorView, insets)
    }

    private val borderWidth = "borderWidth" to TokenValue.Number(2)
    private val slider = SemanticsMatcher.keyIsDefined(SemanticsActions.SetProgress)

    private fun slider(label: String) = slider and hasContentDescription("$label, ", substring = true)

    private fun sliderDescriptions(): List<String> = composeRule.onAllNodes(slider).fetchSemanticsNodes()
        .map { it.config[SemanticsProperties.ContentDescription].single() }

    private fun DetailUiState.withToken(name: String, value: TokenValue): DetailUiState =
        copy(recipe = recipe?.copy(tokens = recipe.tokens + (name to value)))

    private fun DetailUiState.withManifest(manifest: TemplateManifest): DetailUiState =
        copy(manifest = manifest, recipe = design?.recipe?.copy(template = manifest.id)?.resolved(manifest))

    private val play = hasContentDescription("Play")
    private val promptHeading = hasText("Prompt")
    private val promptText = hasText("Design a music player card", substring = true)
    private val includeScreenSizes = hasText("Include screen sizes")

    private fun bounds(matcher: SemanticsMatcher): Rect =
        composeRule.onNode(matcher).fetchSemanticsNode().boundsInRoot

    private fun pressBack() = composeRule.runOnUiThread {
        composeRule.activity.onBackPressedDispatcher.onBackPressed()
    }

    private fun clipboardText(): String {
        composeRule.waitForIdle()
        val clipboard = composeRule.activity.getSystemService(ClipboardManager::class.java)
        return clipboard.primaryClip?.getItemAt(0)?.text.toString()
    }

    private fun musicCard(includeScreenSizes: Boolean = true): DetailUiState {
        val design = sampleDesign(1, "Tidal Glass")
        return DetailUiState(
            design = design,
            recipe = design.recipe.resolved(musicCard03),
            manifest = musicCard03,
            prompt = compilePrompt(design.recipe, musicCard03, sampleTokenWording, includeScreenSizes),
            includeScreenSizes = includeScreenSizes,
            isLoading = false,
        )
    }

    private fun showRecipe(template: String, slots: Map<String, String>) {
        val recipe = Recipe(template, title = "Quiet Orchard", slots = slots, tokens = emptyMap(), tags = emptyList())
        show(DetailUiState(design = Design(DesignId(1), recipe), recipe = recipe, isLoading = false))
    }

    private fun show(shown: DetailUiState) {
        state = shown
        composeRule.setContent {
            BackHandler { backsOutsideDetail++ }
            MotifTheme { DetailScreen(state = state, onAction = actions::add, onBack = {}) }
        }
    }
}
