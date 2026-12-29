package dev.taiphuong.motif.feature.onboarding.impl.changetaste

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.usecase.ChangeTaste
import dev.taiphuong.motif.feature.onboarding.api.ChangeTasteNavKey
import dev.taiphuong.motif.feature.onboarding.api.TastePart
import dev.taiphuong.motif.feature.onboarding.impl.TasteFakes
import dev.taiphuong.motif.feature.onboarding.impl.music
import dev.taiphuong.motif.feature.onboarding.impl.travel
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class ChangeTasteScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var state by mutableStateOf(stateOf(TastePart.THEMES))
    private val intents = mutableListOf<ChangeTasteIntent>()

    @Test
    fun `each part has its name above the title of its step and no dots and no Continue`() {
        val titles = mapOf(
            TastePart.THEMES to listOf("Themes", "What are you into?"),
            TastePart.STYLES to listOf("Styles", "Which of these do you like?"),
            TastePart.TONES to listOf("Color tones", "Pick your colors"),
            TastePart.FEEL to listOf("Feel", "How should it feel?"),
        )
        show()

        titles.forEach { (part, texts) ->
            state = stateOf(part)

            texts.forEach { composeRule.onNodeWithText(it).assertIsDisplayed().assert(isHeading()) }
            composeRule.onNodeWithContentDescription("Step", substring = true).assertDoesNotExist()
            composeRule.onNodeWithText("Continue").assertDoesNotExist()
        }
    }

    @Test
    fun `with one pick the counter asks to keep it and with more it does not`() {
        show()

        state = state.withPicks(music)
        composeRule.onNodeWithText("1 of 5 picked. Keep at least one.").assertIsDisplayed()
        composeRule.onNodeWithText("Music").assertIsOn()

        state = state.withPicks(music, travel)
        composeRule.onNodeWithText("2 of 5 picked").assertIsDisplayed()

        state = state.withPicks()
        composeRule.onNodeWithText("Pick 1 to 5").assertIsDisplayed()
    }

    @Test
    fun `a tap and a slider and Back are sent`() {
        show()
        composeRule.onNodeWithText("Travel").performClick()

        state = stateOf(TastePart.FEEL)
        composeRule.onNodeWithContentDescription("Calm to energetic")
            .performSemanticsAction(SemanticsActions.SetProgress) { it(20f) }
        composeRule.onNodeWithContentDescription("Back").performClick()

        val movedFeel = state.taste!!.feel.copy(energy = 0.2f)
        assertEquals(
            listOf(
                ChangeTasteIntent.Toggle(travel),
                ChangeTasteIntent.ShowFeel(movedFeel),
                ChangeTasteIntent.KeepFeel,
                ChangeTasteIntent.GoBack,
            ),
            intents,
        )
    }

    @Test
    fun `a pick that can't be stored says so`() {
        val fakes = TasteFakes()
        val viewModel = ChangeTasteViewModel(
            key = ChangeTasteNavKey(TastePart.THEMES),
            tasteRepository = fakes.tastes,
            tasteSettingsRepository = fakes.settings,
            templateRepository = fakes.templates,
            changeTaste = ChangeTaste(fakes.tastes, fakes.settings, fakes.oneAtATime),
        )
        fakes.tastes.failsWrites = true
        composeRule.setContent { MotifTheme(darkTheme = false) { ChangeTasteScreen(viewModel, onGoBack = {}) } }

        composeRule.onNodeWithText("Music").performClick()
        composeRule.onNodeWithText("Travel").performClick()

        composeRule.onNodeWithText("Couldn't save your choice. Try again.").assertIsDisplayed()
        composeRule.onNodeWithText("Music").assertIsOn()
    }

    private fun ChangeTasteUiState.withPicks(vararg tags: Tag) = copy(taste = taste?.copy(picks = Picks(tags.toList())))

    private fun show() = composeRule.setContent { ChangeTastePicture(state, onIntent = { intents += it }) }
}
