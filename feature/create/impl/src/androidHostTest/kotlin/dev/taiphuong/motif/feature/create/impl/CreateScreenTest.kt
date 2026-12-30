package dev.taiphuong.motif.feature.create.impl

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.design.model.DesignWishes
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.feature.settings.api.AiModelsNavKey
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val KEYBOARD_DP = 268
private const val KEYBOARD_DP_IN_LANDSCAPE = 242

private class ShownMessage(val title: String, val text: String, val button: String? = null)

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class CreateScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val intents = mutableListOf<CreateIntent>()
    private var state by mutableStateOf(CreateUiState())
    private val textBox = hasSetTextAction()
    private val found = previewWishes
    private val failure = stateWith(failed(CreateProblem.Model(FailureReason.TIMED_OUT)))

    @Test
    fun `at the start nothing can be made, each empty tile is one node, and an example fills the text`() {
        show(CreateUiState(hasModel = true))

        composeRule.onNodeWithText("Describe a card or a button").assertIsDisplayed()
        composeRule.onNodeWithText("0/300").assertIsDisplayed()
        composeRule.onNodeWithText("Make it").assertIsNotEnabled()
        composeRule.onNodeWithText("What Motif finds in your words").assertIsDisplayed()
        listOf("Type", "Theme", "Style", "Colors").forEach { assertTileReads(it) }

        composeRule.onNodeWithText("A bold button for a game").performClick()

        assertEquals(listOf<CreateIntent>(CreateIntent.ChangeText("A bold button for a game")), intents)
    }

    @Test
    fun `typed text is sent, and Make it asks for the design and leaves the text box`() {
        show(CreateUiState(hasModel = true))
        composeRule.onNode(textBox).performTextInput("A card")
        assertEquals(listOf<CreateIntent>(CreateIntent.ChangeText("A card")), intents)
        state = state.copy(text = "A card")
        composeRule.onNode(textBox).assertIsFocused()
        composeRule.onNodeWithText("6/300").assertIsDisplayed()
        composeRule.onNodeWithText("Try one").assertDoesNotExist()

        composeRule.onNodeWithText("Make it").assertIsEnabled().performClick()

        assertEquals(CreateIntent.Make, intents.last())
        composeRule.onNode(textBox).assertIsNotFocused()
    }

    @Test
    fun `reading shows its step, and only Cancel can be used`() {
        composeRule.mainClock.autoAdvance = false
        show(stateWith(CreateRequest.Reading(found.text)))

        assertAnnounced("Reading your request", "The first one takes longer.")
        assertOnlyCancelCanBeUsed()
        assertTileReads("Colors")
    }

    @Test
    fun `making shows its step and what was found, and only Cancel can be used`() {
        composeRule.mainClock.autoAdvance = false
        show(stateWith(CreateRequest.Making(found)))

        assertAnnounced("Making your design")
        composeRule.onNodeWithText("What Motif found in your words").assertIsDisplayed()
        assertOnlyCancelCanBeUsed()
    }

    @Test
    fun `a tile reads its label and its value, all styles, and Any when it is open`() {
        val wishes = DesignWishes(ComponentType.BUTTON, theme = "music", styles = listOf("minimal", "retro"))
        show(stateWith(CreateRequest.Canceled(found.copy(wishes = wishes, palettes = emptyList()))))

        assertTileReads("Type", "Button")
        assertTileReads("Theme", "Music")
        assertTileReads("Style", "Minimal, Retro")
        assertTileReads("Colors", "Any colors")
    }

    @Test
    fun `a finished design has its name, opens with a tap and can be made again`() {
        show(previewDone)

        assertAnnounced("Drizzle at Breakfast", "Saved in Library")
        composeRule.onNodeWithContentDescription("Drizzle at Breakfast").performClick()
        composeRule.onNodeWithText("Make it again").performClick()
        assertEquals(listOf(CreateIntent.OpenDesign, CreateIntent.Make), intents)
        composeRule.onNodeWithText("Make it").assertDoesNotExist()

        val done = previewDone.request as CreateRequest.Done
        state = previewDone.copy(request = done.copy(design = done.design.copy(isSaved = false)))

        composeRule.onNodeWithText("Saved in Library", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("Drizzle at Breakfast").assertIsDisplayed()
    }

    @Test
    fun `a changed text hides the panel, keeps the tiles and can be made`() {
        show(previewDone.copy(text = "Another card"))

        composeRule.onNodeWithText("Make it again").assertDoesNotExist()
        assertTileReads("Colors", "Earthy")
        composeRule.onNodeWithText("Make it").performClick()
        assertEquals(listOf<CreateIntent>(CreateIntent.Make), intents)
    }

    @Test
    fun `after a cancel while making, Make it stands alone in the panel`() {
        show(stateWith(CreateRequest.Canceled(found)))

        composeRule.onAllNodesWithText("Make it").assertCountEquals(1)
        composeRule.onNodeWithText("Make it").performClick()
        assertEquals(listOf<CreateIntent>(CreateIntent.Make), intents)
    }

    @Test
    fun `each failure has its own text, and Retry where it can help`() {
        val messages = mapOf(
            CreateProblem.Model(FailureReason.TIMED_OUT) to ShownMessage(
                "That took too long",
                "The model stopped after a minute. Your text is still here.",
                "Retry",
            ),
            CreateProblem.Model(FailureReason.OUT_OF_MEMORY) to
                ShownMessage("Not enough free memory", "Close other apps and try again.", "Retry"),
            CreateProblem.Model(FailureReason.NO_SPACE) to
                ShownMessage("Not enough space", "Free up some space and try again.", "Retry"),
            CreateProblem.Model(FailureReason.ENGINE_HUNG) to
                ShownMessage("The model doesn't stop", "Close Motif and open it again."),
            CreateProblem.Model(FailureReason.INVALID_OUTPUT) to ShownMessage(
                "That didn't work out",
                "Motif couldn't use the model's answer. Try again, or say it in other words.",
                "Retry",
            ),
            CreateProblem.Model(FailureReason.UNKNOWN) to
                ShownMessage("Something went wrong", "Your text is still here.", "Retry"),
            CreateProblem.NotStored to
                ShownMessage("Couldn't save the design", "Check the free space and try again.", "Retry"),
        )
        show(failure)

        messages.forEach { (problem, message) ->
            state = stateWith(failed(problem))
            assertAnnounced(message.title, message.text)
            assertPanelHasOnly(message.button)
        }
        composeRule.onNodeWithText("Retry").performClick()
        assertEquals(listOf<CreateIntent>(CreateIntent.Make), intents)
    }

    @Test
    fun `each type without a template is named and offers no button`() {
        val titles = mapOf(
            ComponentType.INPUT to "Motif can't make an input yet",
            ComponentType.TOGGLE to "Motif can't make a toggle yet",
            ComponentType.NAVIGATION to "Motif can't make a navigation bar yet",
            ComponentType.LIST to "Motif can't make a list yet",
            ComponentType.CHART to "Motif can't make a chart yet",
            ComponentType.LOADER to "Motif can't make a loader yet",
            ComponentType.DATE_PICKER to "Motif can't make a date picker yet",
            ComponentType.EMPTY_STATE to "Motif can't make an empty state yet",
        )
        show(failure)

        titles.forEach { (type, title) ->
            state = stateWith(failed(CreateProblem.NoTemplate(type)))
            assertAnnounced(title, "Cards and buttons work today.")
            assertPanelHasOnly(button = null)
        }
    }

    @Test
    fun `no model comes before every other state and opens AI models`() {
        val missed = stateWith(failed(CreateProblem.Model(FailureReason.MODEL_MISSING)))
        show(CreateUiState(hasModel = false))

        listOf(CreateUiState(hasModel = false), previewDone.copy(hasModel = false), missed).forEach { withoutModel ->
            state = withoutModel
            assertAnnounced(
                "Create needs a model",
                "Download one over Wi-Fi. After that, Create works offline.",
            )
            assertPanelHasOnly("Open AI models")
            composeRule.onNodeWithText("Try one").assertDoesNotExist()
            assertTileReads("Colors")
        }
        composeRule.onNodeWithText("Open AI models").performClick()
        assertEquals(listOf<CreateIntent>(CreateIntent.OpenModels), intents)
    }

    @Test
    fun `an open keyboard leaves one row of tiles, and the text box keeps the focus`() {
        show(previewDone)
        composeRule.onNode(textBox).performClick()

        composeRule.openKeyboard(KEYBOARD_DP)

        composeRule.onNode(textBox).assertIsFocused()
        composeRule.onNodeWithText("Make it again").assertDoesNotExist()
        val tiles = listOf("Type, Card", "Theme, Weather", "Style, Minimal", "Colors, Earthy").map { tile ->
            composeRule.onNodeWithContentDescription(tile).assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        }
        assertEquals(1, tiles.map { it.top }.distinct().size)
        assertEquals(tiles.sortedBy { it.left }, tiles)
    }

    @Test
    @Config(qualifiers = "w915dp-h412dp-xhdpi")
    fun `in a low window an open keyboard leaves only the text box, which keeps the focus`() {
        show(CreateUiState("A card", hasModel = true))
        composeRule.onNode(textBox).performClick()

        composeRule.openKeyboard(KEYBOARD_DP_IN_LANDSCAPE)

        composeRule.onNode(textBox).assertIsFocused().assertIsDisplayed()
        composeRule.onNodeWithText("Make it").assertIsDisplayed()
        listOf("Create", "Type", "Try one").forEach { composeRule.onNodeWithText(it).assertDoesNotExist() }
    }

    @Test
    @Config(qualifiers = "w412dp-h400dp-xhdpi")
    fun `in a small window the tiles are below the text box, and an open keyboard leaves only the text box`() {
        show(previewDone)
        val textBoxBounds = composeRule.onNode(textBox).fetchSemanticsNode().boundsInRoot
        val tileBounds = composeRule.onNodeWithText("Type").fetchSemanticsNode().boundsInRoot
        assertTrue(tileBounds.top > textBoxBounds.bottom, "$tileBounds is not below $textBoxBounds")

        composeRule.onNode(textBox).performClick()
        composeRule.openKeyboard(KEYBOARD_DP_IN_LANDSCAPE)

        composeRule.onNode(textBox).assertIsFocused().assertIsDisplayed()
        composeRule.onNodeWithText("Type").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Type, Card").assertDoesNotExist()
    }

    @Test
    fun `the typed text is not in the state that the screen saves, and AI models opens`() {
        val registry = SaveableStateRegistry(restoredValues = null) { true }
        val opened = mutableListOf<Any>()
        val models = FakeModelRepository(readyModels = emptyList())
        val viewModel = createViewModelWith(
            ModelSession(FakeModelEngine(), models),
            models,
            FakeDesignRepository(),
            FakeTemplateRepository(),
        )
        composeRule.setContent {
            CompositionLocalProvider(LocalSaveableStateRegistry provides registry) {
                MotifTheme { CreateScreen(viewModel, onShowDetail = { opened += it }, onNavigate = { opened += it }) }
            }
        }
        composeRule.onNode(textBox).performTextInput("Secret wish")
        composeRule.onNodeWithText("Secret wish").assertIsDisplayed()

        val saved = composeRule.runOnIdle { registry.performSave() }.values.flatten()

        assertTrue(saved.isNotEmpty())
        assertFalse("Secret" in saved.toString(), saved.toString())
        composeRule.onNodeWithText("Open AI models").performClick()
        composeRule.waitForIdle()
        assertEquals(listOf<Any>(AiModelsNavKey), opened)
    }

    private fun show(firstState: CreateUiState) {
        state = firstState
        composeRule.setContent { CreatePicture(state, onIntent = { intents += it }) }
    }

    private fun failed(problem: CreateProblem) = CreateRequest.Failed(found.text, found, problem)

    private fun assertTileReads(vararg texts: String) {
        val exactTexts = SemanticsMatcher("reads exactly ${texts.toList()}") { node ->
            node.config.getOrElse(SemanticsProperties.Text) { emptyList() }.map { it.text } == texts.toList()
        }
        composeRule.onNode(exactTexts).assertIsDisplayed()
    }

    private fun assertAnnounced(vararg texts: String) {
        val isPolite = SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite)
        texts.fold(isPolite) { matcher, text -> matcher and hasText(text) }
            .let { composeRule.onNode(it).assertIsDisplayed() }
    }

    private fun assertPanelHasOnly(button: String?) {
        listOf("Retry", "Open AI models", "Make it again", "Cancel").forEach { label ->
            composeRule.onAllNodesWithText(label).assertCountEquals(if (label == button) 1 else 0)
        }
    }

    private fun assertOnlyCancelCanBeUsed() {
        composeRule.onNode(textBox).assertDoesNotExist()
        composeRule.onNode(hasText(found.text)).assertIsNotEnabled()
        composeRule.onNodeWithText("/300", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("Make it").assertDoesNotExist()
        composeRule.onNodeWithText("Cancel").performClick()
        assertEquals(listOf<CreateIntent>(CreateIntent.Cancel), intents)
    }
}
