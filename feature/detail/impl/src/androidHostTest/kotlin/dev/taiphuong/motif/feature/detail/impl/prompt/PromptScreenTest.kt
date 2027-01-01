package dev.taiphuong.motif.feature.detail.impl.prompt

import android.content.ClipboardManager
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.render.code.compose.composeCodeOf
import dev.taiphuong.motif.core.render.code.swiftui.swiftUiCodeOf
import dev.taiphuong.motif.feature.detail.impl.brothBuddyAtMidnight
import dev.taiphuong.motif.feature.detail.impl.brothBuddyComposeState
import dev.taiphuong.motif.feature.detail.impl.brothBuddySwiftUiState
import dev.taiphuong.motif.feature.detail.impl.brothBuddyVagueState
import dev.taiphuong.motif.feature.detail.impl.musicCardState
import dev.taiphuong.motif.feature.detail.impl.widgetState
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class PromptScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val prompt = musicCardState.prompt!!
    private val code = composeCodeOf(checkNotNull(brothBuddyComposeState.recipe))
    private val firstLines = code.shown.lines().take(20).joinToString("\n")
    private val intents = mutableListOf<PromptIntent>()

    @Test
    fun `the marked words of the prompt have no action`() {
        show(sheetStateOf(musicCardState))

        composeRule.onNodeWithText(prompt.text)
            .assertIsDisplayed()
            .assert(SemanticsMatcher.keyNotDefined(SemanticsActions.CustomActions))
    }

    @Test
    fun `Copy writes the prompt, and its menu leaves out the screen sizes`() {
        show(sheetStateOf(musicCardState))

        composeRule.onNodeWithText("Copy").performClick()
        composeRule.waitForIdle()
        val clipboard = composeRule.activity.getSystemService(ClipboardManager::class.java)
        assertEquals(prompt.text, clipboard.primaryClip?.getItemAt(0)?.text)

        composeRule.onNodeWithContentDescription("More copy options").performClick()
        composeRule.onNodeWithText("Include screen sizes").performClick()
        assertEquals(listOf<PromptIntent>(PromptIntent.SetIncludeScreenSizes(false)), intents)
    }

    @Test
    fun `a design that is gone shows it instead of a prompt`() {
        show(PromptUiState(isLoading = false))

        composeRule.onNodeWithText("This design no longer exists").assertIsDisplayed()
        composeRule.onNodeWithText("Copy").assertDoesNotExist()
    }

    @Test
    fun `a widget offers its full and its vague prompt and no code`() {
        show(sheetStateOf(widgetState))

        composeRule.onNodeWithText("Full").assertIsDisplayed()
        composeRule.onNodeWithText("Compose").assertDoesNotExist()
        composeRule.onNodeWithText("SwiftUI").assertDoesNotExist()
        composeRule.onNodeWithText("Vague").performClick()
        assertEquals(listOf<PromptIntent>(PromptIntent.SelectView(PromptView.VAGUE)), intents)
    }

    @Test
    fun `Vague sends its intent`() {
        show(sheetStateOf(musicCardState))

        composeRule.onNodeWithText("Vague").performClick()

        assertEquals(listOf<PromptIntent>(PromptIntent.SelectView(PromptView.VAGUE)), intents)
    }

    @Test
    fun `Copy on the vague prompt writes the short prompt and has no menu`() {
        show(sheetStateOf(brothBuddyVagueState))

        composeRule.onNodeWithText("Copy").performClick()
        composeRule.waitForIdle()

        val clipboard = composeRule.activity.getSystemService(ClipboardManager::class.java)
        val copied = clipboard.primaryClip?.getItemAt(0)?.text
        assertEquals("Design a nice playful screen called “Broth Buddy”.", copied)
        composeRule.onNodeWithContentDescription("More copy options").assertDoesNotExist()
    }

    @Test
    fun `the three designs and the left open details cannot be pressed`() {
        show(sheetStateOf(brothBuddyVagueState))

        composeRule.onNodeWithContentDescription("Three designs with the same texts and other colors")
            .assertHasNoClickAction()
        composeRule.onNodeWithText("progress bar").assertHasNoClickAction()
    }

    @Test
    fun `Compose sends its intent`() {
        show(sheetStateOf(musicCardState))

        composeRule.onNodeWithText("Compose").performClick()

        assertEquals(listOf<PromptIntent>(PromptIntent.SelectView(PromptView.COMPOSE)), intents)
    }

    @Test
    fun `Copy on the Compose code writes the whole file while only its first lines are shown`() {
        show(sheetStateOf(brothBuddyComposeState))
        composeRule.onNodeWithText(firstLines).assertIsDisplayed()

        composeRule.onNodeWithText("Copy").performClick()
        composeRule.waitForIdle()

        val clip = composeRule.activity.getSystemService(ClipboardManager::class.java).primaryClip
        assertEquals(code.file, clip?.getItemAt(0)?.text)
        assertEquals("Compose code", clip?.description?.label)
        composeRule.onNodeWithContentDescription("More copy options").assertDoesNotExist()
    }

    @Test
    fun `SwiftUI sends its intent`() {
        show(sheetStateOf(musicCardState))

        composeRule.onNodeWithText("SwiftUI").performClick()

        assertEquals(listOf<PromptIntent>(PromptIntent.SelectView(PromptView.SWIFT_UI)), intents)
    }

    @Test
    fun `Copy on the SwiftUI code writes the whole file while only its first lines are shown`() {
        val file = swiftUiCodeOf(checkNotNull(brothBuddySwiftUiState.recipe))
        show(sheetStateOf(brothBuddySwiftUiState))
        composeRule.onNodeWithText(file.lines().take(20).joinToString("\n")).assertIsDisplayed()

        composeRule.onNodeWithText("Copy").performClick()
        composeRule.waitForIdle()

        val clip = composeRule.activity.getSystemService(ClipboardManager::class.java).primaryClip
        assertEquals(file, clip?.getItemAt(0)?.text)
        assertEquals("SwiftUI code", clip?.description?.label)
        composeRule.onNodeWithContentDescription("More copy options").assertDoesNotExist()
        composeRule.onNodeWithText("Copy adds", substring = true).assertDoesNotExist()
    }

    @Test
    fun `Show all opens the rest of the code and Show less closes it`() {
        show(sheetStateOf(brothBuddyComposeState))

        composeRule.onNodeWithText(
            "Show all ${code.shown.trimEnd().lines().size} lines",
        ).performScrollTo().performClick()
        composeRule.onNodeWithText(code.shown.trimEnd()).assertExists()

        composeRule.onNodeWithText("Show less").performScrollTo().performClick()
        composeRule.onNodeWithText(firstLines).assertExists()
    }

    @Test
    fun `all lines stay open while the design changes and close with another view`() {
        var state by mutableStateOf(sheetStateOf(brothBuddyComposeState))
        composeRule.setContent { MotifTheme(darkTheme = false) { PromptContent(state, onIntent = intents::add) } }
        composeRule.onNodeWithText("Show all", substring = true).performScrollTo().performClick()

        state = sheetStateOf(brothBuddyAtMidnight.copy(promptView = PromptView.COMPOSE))
        composeRule.onNodeWithText("Show less").assertExists()

        state = state.copy(view = PromptView.FULL)
        composeRule.waitForIdle()
        state = state.copy(view = PromptView.COMPOSE)
        composeRule.onNodeWithText("Show all", substring = true).performScrollTo().performClick()

        state = state.copy(view = PromptView.SWIFT_UI)
        composeRule.onNodeWithText("Show all", substring = true).assertExists()
    }

    private fun show(state: PromptUiState) = composeRule.setContent {
        MotifTheme(darkTheme = false) { PromptContent(state, onIntent = intents::add) }
    }
}
