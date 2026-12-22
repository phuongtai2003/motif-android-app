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
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.LinkAnnotation
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.musicCard03
import dev.taiphuong.motif.core.testing.sampleDesign
import dev.taiphuong.motif.core.testing.sampleTokenWording
import dev.taiphuong.motif.domain.design.Design
import dev.taiphuong.motif.domain.design.Recipe
import dev.taiphuong.motif.domain.design.compilePrompt
import dev.taiphuong.motif.domain.design.resolved
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SelectSize
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SetExpanded
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SetIncludeScreenSizes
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
