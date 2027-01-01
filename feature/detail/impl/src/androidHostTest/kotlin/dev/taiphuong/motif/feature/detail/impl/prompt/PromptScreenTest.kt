package dev.taiphuong.motif.feature.detail.impl.prompt

import android.content.ClipboardManager
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.feature.detail.impl.brothBuddyVagueState
import dev.taiphuong.motif.feature.detail.impl.musicCardState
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
    private val intents = mutableListOf<PromptIntent>()

    @Test
    fun `the marked words of the prompt have no action`() {
        show(PromptUiState(prompt, isLoading = false))

        composeRule.onNodeWithText(prompt.text)
            .assertIsDisplayed()
            .assert(SemanticsMatcher.keyNotDefined(SemanticsActions.CustomActions))
    }

    @Test
    fun `Copy writes the prompt, and its menu leaves out the screen sizes`() {
        show(PromptUiState(prompt, isLoading = false))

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
    fun `Vague sends its intent`() {
        show(PromptUiState(prompt, isLoading = false))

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

    private fun show(state: PromptUiState) = composeRule.setContent {
        MotifTheme(darkTheme = false) { PromptContent(state, onIntent = intents::add) }
    }
}
