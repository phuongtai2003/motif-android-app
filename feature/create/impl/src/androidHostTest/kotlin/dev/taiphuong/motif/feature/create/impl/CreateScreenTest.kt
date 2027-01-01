package dev.taiphuong.motif.feature.create.impl

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.arrangingModel
import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleReadyMade
import dev.taiphuong.motif.core.testing.fixture.sampler01
import dev.taiphuong.motif.core.testing.fixture.variedPresets
import dev.taiphuong.motif.domain.design.model.DesignWishes
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.feature.settings.api.AiModelsNavKey
import kotlin.math.abs
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val KEYBOARD_DP = 268
private const val FROM_TASTES = "From\u00A0my\u00A0tastes"
private const val IPHONE_ROOM = "w402dp-h714dp-xhdpi"
private const val FRAMES_OF_CHANGE = 120
private val TILE_NAMES = listOf("Type" to "Card", "Theme" to "Weather", "Style" to "Minimal", "Colors" to "Earthy")
private const val DOUBLE_TAP_MILLIS = 200L
private const val WAIT_MILLIS = 10_000L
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
    private lateinit var focusManager: FocusManager
    private val changesWithTap = SemanticsMatcher("changes with a tap") { node ->
        node.config.getOrNull(SemanticsActions.OnClick)?.label == "Change"
    }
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
    fun `a model that arranges is asked for a screen or a component and has its own examples`() {
        show(CreateUiState(hasModel = true, canArrange = true))

        composeRule.onNodeWithText("Describe a screen, a component or a widget").assertIsDisplayed()
        listOf("A login screen for a plant shop", "A bold button for a game", "A clock widget in pastel pink").forEach {
            composeRule.onNodeWithText(it).performClick()
            assertEquals(CreateIntent.ChangeText(it), intents.last())
        }
        composeRule.onNodeWithText("A music player for late nights").assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "w915dp-h1000dp-xhdpi")
    fun `the parts keep their place when the texts for the model come`() {
        var look by mutableStateOf(CreateLook.LIGHT)
        composeRule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, look.fontScale)) {
                Box(Modifier.requiredSize(look.widthDp.dp, look.heightDp.dp)) { CreatePicture(state) }
            }
        }

        CreateLook.entries.filterNot { it.isDark }.forEach { nextLook ->
            look = nextLook
            state = CreateUiState()
            val placesBefore = placesAtStart()
            listOf(false, true).forEach { canArrange ->
                state = CreateUiState(hasModel = true, canArrange = canArrange)
                assertEquals(placesBefore, placesAtStart(), "$nextLook, $canArrange")
            }
        }
    }

    @Test
    fun `until the model is known the empty text box has only a label and no example is there`() {
        show(CreateUiState())

        composeRule.onNode(textBox and hasContentDescription("Describe a design")).assertIsDisplayed()
        listOf("Describe a card or a button", "Try one", "A bold button for a game").forEach {
            composeRule.onNodeWithText(it).assertDoesNotExist()
        }

        state = CreateUiState(hasModel = true)

        composeRule.onNode(textBox and hasContentDescription("Describe a design")).assertDoesNotExist()
        composeRule.onNodeWithText("Describe a card or a button").assertIsDisplayed()
        composeRule.onNodeWithText("Try one").assertIsDisplayed()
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
        composeRule.onNodeWithText("Colors").assertHasNoClickAction()
        assertOnlyCancelCanBeUsed()
    }

    @Test
    fun `a tile reads its label and its value, all styles, and Any when it is open`() {
        val wishes = DesignWishes(ComponentType.BUTTON, theme = "music", styles = listOf("minimal", "retro"))
        show(stateWith(CreateRequest.Canceled(found.copy(wishes = wishes))))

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
    fun `after a cancel while making, Make it is in the text box`() {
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
    fun `each type that a small model can't make is named and offers AI models, a card and a button`() {
        val titles = mapOf(
            ComponentType.SCREEN to "This model can't make a screen",
            ComponentType.WIDGET to "This model can't make a widget",
            ComponentType.INPUT to "This model can't make an input",
            ComponentType.TOGGLE to "This model can't make a toggle",
            ComponentType.NAVIGATION to "This model can't make a navigation bar",
            ComponentType.LIST to "This model can't make a list",
            ComponentType.CHART to "This model can't make a chart",
            ComponentType.LOADER to "This model can't make a loader",
            ComponentType.DATE_PICKER to "This model can't make a date picker",
            ComponentType.EMPTY_STATE to "This model can't make an empty state",
        )
        show(failure)

        titles.forEach { (type, title) ->
            state = stateWith(failed(CreateProblem.NoTemplate(type)))
            assertAnnounced(title, "It makes cards and buttons. A larger model makes every type.")
            assertPanelHasOnly("Open AI models")
        }
        composeRule.onNodeWithText("Open AI models").performClick()
        composeRule.onNodeWithText("Make a card").performClick()
        composeRule.onNodeWithText("Make a button").performClick()
        val sent = listOf(
            CreateIntent.OpenModels,
            CreateIntent.MakeAs(ComponentType.CARD),
            CreateIntent.MakeAs(ComponentType.BUTTON),
        )
        assertEquals(sent, intents)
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
    fun `a tile that can be changed is one button that opens its chooser`() {
        show(previewDone)

        listOf("Type" to Wish.TYPE, "Theme" to Wish.THEME, "Style" to Wish.STYLE, "Colors" to Wish.COLORS)
            .forEach { (label, wish) ->
                composeRule.onNodeWithText(label).assert(hasRole(Role.Button)).assert(changesWithTap).performClick()
                assertEquals(CreateIntent.OpenChooser(wish), intents.last())
            }

        state = previewDone.copy(text = "Another card")
        composeRule.onNodeWithText("Colors").assertHasNoClickAction()
    }

    @Test
    fun `the choosers of one pick have radio buttons and send a tap`() {
        val choosers = mapOf(
            Wish.TYPE to listOf("Card", "Button"),
            Wish.THEME to listOf(
                "Music",
                "Travel",
                "Food",
                "Fitness",
                "Money",
                "Weather",
                "Nature",
                "Games",
                "Books",
                "Space",
                "Fashion",
                "Planning",
            ),
            Wish.COLORS to listOf("Warm", "Cool", "Earthy", "Pastel", "Neon", "Mono", "Midnight"),
        )
        val picked = mapOf(Wish.TYPE to "Card", Wish.THEME to "Weather", Wish.COLORS to "Earthy")
        show(stateWithChooser(Wish.TYPE))

        choosers.forEach { (wish, names) ->
            state = stateWithChooser(wish)
            val choices = checkNotNull(state.shownRequest?.found).choicesFor(wish, canArrange = false)
            composeRule.onAllNodes(hasRole(Role.RadioButton)).assertCountEquals(names.size + 1)
            (names + FROM_TASTES).forEachIndexed { index, name ->
                val card = composeRule.onNode(hasText(name) and hasRole(Role.RadioButton)).performScrollTo()
                if (name == picked[wish]) card.assertIsSelected() else card.assertIsNotSelected()
                card.performClick()
                assertEquals(CreateIntent.Pick(choices[index]), intents.last())
            }
        }
    }

    @Test
    fun `an open tile has From my tastes picked`() {
        val request = previewDone.request as CreateRequest.Done
        val openWishes = found.copy(wishes = DesignWishes(), choices = allChoices)
        show(previewDone.copy(request = request.copy(found = openWishes), openTile = Wish.THEME))

        composeRule.onNodeWithText(FROM_TASTES).assertIsSelected()
        state = state.copy(openTile = Wish.STYLE)
        composeRule.onNode(hasText(FROM_TASTES) and hasRole(Role.Checkbox)).assertIsOn()
    }

    @Test
    fun `the chooser of Style has checkboxes, and at three styles the others are off`() {
        val names = listOf("Glassmorphism", "Minimal", "Brutalist", "Playful", "Editorial", "Retro", "Futuristic")
        show(stateWithChooser(Wish.STYLE, styles = listOf("minimal", "retro")))
        composeRule.onNodeWithText("Pick up to 3").assertIsDisplayed()
        names.forEach { name ->
            val card = composeRule.onNode(hasText(name) and hasRole(Role.Checkbox)).assertIsEnabled()
            if (name in listOf("Minimal", "Retro")) card.assertIsOn() else card.assertIsOff()
        }
        composeRule.onNodeWithText("Playful").performClick()
        assertEquals(listOf<CreateIntent>(CreateIntent.Pick(Choice.Style("playful"))), intents)

        state = stateWithChooser(Wish.STYLE, styles = listOf("minimal", "retro", "playful"))

        names.forEach { name ->
            val card = composeRule.onNodeWithText(name)
            if (name in listOf("Minimal", "Retro", "Playful")) card.assertIsEnabled() else card.assertIsNotEnabled()
        }
        composeRule.onNodeWithText(FROM_TASTES).performScrollTo().assertIsEnabled().performClick()
        assertEquals(CreateIntent.Pick(Choice.FromTastes(Wish.STYLE)), intents.last())
    }

    @Test
    fun `two quick picks of styles both count, also right after a turn`() {
        composeRule.mainClock.autoAdvance = false
        show(stateWithChooser(Wish.STYLE))

        composeRule.onNodeWithText("Playful").performClick()
        composeRule.onNodeWithText("Brutalist").performClick()

        val picks = listOf<CreateIntent>(
            CreateIntent.Pick(Choice.Style("playful")),
            CreateIntent.Pick(Choice.Style("brutalist")),
        )
        assertEquals(picks, intents)
    }

    @Test
    fun `an open chooser takes the place of the tiles, the banner and the panel and can be closed`() {
        show(stateWithChooser(Wish.THEME))

        listOf("What Motif found in your words", "Type", "Saved in Library").forEach {
            composeRule.onNodeWithText(it).assertDoesNotExist()
        }
        assertPanelHasOnly("Make it again")
        composeRule.onNodeWithContentDescription("Close").performClick()
        assertEquals(listOf<CreateIntent>(CreateIntent.CloseChooser), intents)

        state = failure.copy(openTile = Wish.THEME)

        assertPanelHasOnly(button = null)
        composeRule.onNodeWithText("Make it").performClick()
        assertEquals(CreateIntent.Make, intents.last())
    }

    @Test
    fun `Screen in the chooser and then Make it again ask for a screen`() {
        val models = FakeModelRepository(listOf(arrangingModel), allModels = listOf(arrangingModel))
        val engine =
            FakeModelEngine(defaultReply = EngineReply.Text("name: Tide\ntitle: Low\ntext: Six\nbutton: Go", null))
        engine.queueReplies(EngineReply.Text("""{"component":"card"}""", stats = null))
        val templates = FakeTemplateRepository(
            listOf(musicCard03, sampler01, ctaButton01),
            presets = variedPresets,
            readyMade = sampleReadyMade,
        )
        val viewModel = createViewModelWith(ModelSession(engine, models), models, FakeDesignRepository(), templates)
        composeRule.setContent { MotifTheme { CreateScreen(viewModel, onShowDetail = {}, onNavigate = {}) } }
        composeRule.onNode(textBox).performTextInput("A card for the tide")
        composeRule.onNodeWithText("Make it").performClick()
        awaitText("Make it again")
        assertEquals("You are a designer. Design one card: A card for the tide", engine.prompts.last().lines().first())

        composeRule.onNodeWithText("Type").performClick()
        composeRule.onNodeWithText("Screen").performClick()
        assertTileReads("Type", "Screen")
        composeRule.onNodeWithText("Make it again").performClick()

        awaitText("Make it again")
        assertEquals(
            "You are a designer. Design one phone screen: A card for the tide",
            engine.prompts.last().lines().first(),
        )
    }

    @Test
    fun `Back closes the chooser`() {
        val models = FakeModelRepository()
        val engine = FakeModelEngine()
        engine.queueReplies(EngineReply.Text("""{"component":"card","theme":"music"}""", stats = null))
        val templates = FakeTemplateRepository(listOf(musicCard03, sampler01, ctaButton01), presets = variedPresets)
        val viewModel = createViewModelWith(ModelSession(engine, models), models, FakeDesignRepository(), templates)
        composeRule.setContent { MotifTheme { CreateScreen(viewModel, onShowDetail = {}, onNavigate = {}) } }
        composeRule.onNode(textBox).performTextInput("A music card")
        composeRule.onNodeWithText("Make it").performClick()
        composeRule.waitUntil(WAIT_MILLIS) {
            composeRule.onAllNodes(changesWithTap).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Theme").performClick()
        composeRule.onNode(hasText("Theme") and isHeading()).assertIsDisplayed()

        composeRule.runOnIdle { composeRule.activity.onBackPressedDispatcher.onBackPressed() }

        composeRule.onNode(hasText("Theme") and isHeading()).assertDoesNotExist()
        assertTileReads("Theme", "Music")
        assertFalse(composeRule.activity.isFinishing)
    }

    @Test
    fun `an opened chooser focuses its title, and a closed one its tile`() {
        listOf(InputMode.Touch, InputMode.Keyboard).forEach { mode ->
            state = previewDone
            showWithInputMode(mode)
            state = stateWithChooser(Wish.STYLE)
            composeRule.onNode(hasText("Style") and isHeading()).assertIsFocused()

            state = previewDone

            composeRule.onNode(hasText("Style") and hasText("Minimal")).assertIsFocused()
        }
    }

    @Test
    fun `the keyboard stops once on each tile`() {
        state = previewDone
        showWithInputMode(InputMode.Keyboard)
        state = stateWithChooser(Wish.TYPE)
        composeRule.waitForIdle()
        state = previewDone

        listOf("Type", "Theme", "Style", "Colors").forEach { label ->
            composeRule.onNodeWithText(label).assertIsFocused()
            composeRule.runOnIdle { focusManager.moveFocus(FocusDirection.Next) }
        }
    }

    @Test
    fun `a chooser that a new text closes leaves the focus in the text box`() {
        show(stateWithChooser(Wish.STYLE))
        composeRule.onNode(textBox).performClick()
        composeRule.onNode(textBox).assertIsFocused()

        state = previewDone.copy(text = "Another card")

        assertTileReads("Style", "Minimal")
        composeRule.onNode(textBox).assertIsFocused()
    }

    @Test
    fun `an open keyboard hides the chooser, which comes back without taking the focus`() {
        show(stateWithChooser(Wish.STYLE))
        composeRule.onNode(textBox).performClick()

        composeRule.openKeyboard(KEYBOARD_DP)
        composeRule.onNodeWithText("Pick up to 3").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Style, Minimal").assertIsDisplayed().assertHasNoClickAction()

        composeRule.closeKeyboard()
        composeRule.onNodeWithText("Pick up to 3").assertIsDisplayed()
        composeRule.onNode(textBox).assertIsFocused()
    }

    @Test
    @Config(qualifiers = IPHONE_ROOM)
    fun `on an iPhone the banner of a finished design is below the tiles, can be scrolled to and dismissed`() {
        show(previewDone)

        val lowestTile = tileBounds().values.maxOf { it.bottom }
        val bannerTop = checkNotNull(bannerTop())
        assertTrue(bannerTop >= lowestTile, "the banner starts at $bannerTop, the tiles end at $lowestTile")
        composeRule.onNodeWithText("Make it again").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Dismiss").performClick()
        assertEquals(listOf<CreateIntent>(CreateIntent.DismissBanner), intents)

        state = previewDismissed

        composeRule.onNodeWithText("Drizzle at Breakfast").assertDoesNotExist()
    }

    @Test
    fun `one place offers to make the design in every state that can be made`() {
        val done = previewDone.request as CreateRequest.Done
        val changedTile = done.copy(found = found.copy(wishes = found.wishes.copy(theme = "music")))
        show(previewDone)

        mapOf(
            previewDone to "Make it again",
            previewDismissed to "Make it again",
            stateWithChooser(Wish.THEME) to "Make it again",
            previewDone.copy(request = changedTile) to "Make it again",
            stateWith(CreateRequest.Canceled(found)) to "Make it",
            failure.copy(openTile = Wish.THEME) to "Make it",
        ).forEach { (nextState, label) ->
            state = nextState
            assertOnlyOffers(label)
        }

        state = previewDone
        composeRule.onNode(textBox).performClick()
        composeRule.openKeyboard(KEYBOARD_DP)
        assertOnlyOffers("Make it again")
    }

    @Test
    @Config(qualifiers = IPHONE_ROOM)
    fun `the banner keeps its place while a chooser closes`() {
        show(previewDone)
        val restingTop = checkNotNull(bannerTop())
        state = stateWithChooser(Wish.COLORS)

        val tops = framesAfter(state.copy(openTile = null)) { bannerTop() }

        assertEquals(restingTop, tops.last())
        assertEquals(setOf(restingTop), tops.filterNotNull().toSet())
    }

    @Test
    @Config(qualifiers = IPHONE_ROOM)
    fun `the tiles keep their place and size while a chooser opens and closes`() {
        show(previewDone)
        val restingTiles = tileBounds()

        val framesOfOpening = framesAfter(stateWithChooser(Wish.COLORS)) { tileBounds() }
        val framesOfClosing = framesAfter(state.copy(openTile = null)) { tileBounds() }

        assertEquals(TILE_NAMES.size, restingTiles.size)
        assertEquals(emptyMap(), framesOfOpening.last())
        assertEquals(setOf(restingTiles), (framesOfOpening + framesOfClosing).filter { it.isNotEmpty() }.toSet())
        assertEquals(restingTiles, framesOfClosing.last())
    }

    @Test
    @Config(qualifiers = IPHONE_ROOM)
    fun `closing a scrolled chooser scrolls smoothly back to where it was opened`() {
        show(previewDone)
        val topBefore = textBoxTop()
        state = stateWithChooser(Wish.COLORS)
        composeRule.onRoot().performTouchInput { swipeUp(startY = centerY, endY = 0f) }
        val topInChooser = textBoxTop()

        val tops = listOf(topInChooser) + framesAfter(state.copy(openTile = null)) { textBoxTop() }

        assertTrue(topInChooser < topBefore)
        assertEquals(topBefore, tops.last())
        val largestStep = tops.zipWithNext { before, after -> abs(after - before) }.max()
        assertTrue(largestStep < (topBefore - topInChooser) / 2, "$largestStep in $tops")
    }

    @Test
    @Config(qualifiers = IPHONE_ROOM)
    fun `the tiles keep their size when the design is made again from an open chooser`() {
        show(previewDone)
        val restingTiles = tileBounds()
        state = stateWithChooser(Wish.COLORS)

        val frames = framesAfter(stateWith(CreateRequest.Making(found))) { tileBounds() }

        val tilesInFrames = frames.filter { it.isNotEmpty() }.toSet()
        assertEquals(TILE_NAMES.size, frames.last().size)
        assertEquals(emptySet(), tilesInFrames - setOf(restingTiles, frames.last()))
    }

    @Test
    @Config(qualifiers = IPHONE_ROOM)
    fun `after a failure the scroll comes back when a chooser closes`() {
        show(failure)
        composeRule.onRoot().performTouchInput { swipeUp(startY = centerY, endY = 0f) }
        val topBefore = textBoxTop()
        state = stateWithChooser(Wish.TYPE).copy(request = failed(CreateProblem.Model(FailureReason.TIMED_OUT)))
        composeRule.waitForIdle()
        assertTrue(textBoxTop() > topBefore)

        state = state.copy(openTile = null)

        composeRule.waitForIdle()
        assertEquals(topBefore, textBoxTop(), absoluteTolerance = 1f)
    }

    @Test
    fun `a double tap on a choice does not open the design below it`() {
        show(previewDone)
        state = stateWithChooser(Wish.THEME)
        val choice = composeRule.onNodeWithText(FROM_TASTES).fetchSemanticsNode().boundsInRoot.center

        doubleTap(choice, stateAfterFirstTap = state.copy(openTile = null))

        assertEquals(listOf<CreateIntent>(CreateIntent.Pick(Choice.FromTastes(Wish.THEME))), intents)
    }

    @Test
    @Config(qualifiers = IPHONE_ROOM)
    fun `a double tap on Dismiss does not open the tile that comes under the finger`() {
        show(previewDone)
        composeRule.onRoot().performTouchInput { swipeUp(startY = centerY, endY = 0f) }
        val dismiss = composeRule.onNodeWithContentDescription("Dismiss").fetchSemanticsNode().boundsInRoot.center

        doubleTap(dismiss, stateAfterFirstTap = previewDismissed)

        assertEquals(listOf<CreateIntent>(CreateIntent.DismissBanner), intents)
    }

    @Test
    fun `with an open keyboard a tap on a small tile or on the ground leaves the text box`() {
        val tapTile = { composeRule.onNodeWithContentDescription("Style, Minimal").performTouchInput { click() } }
        show(previewDone)

        listOf(tapTile, ::tapGround).forEach { tapOutside ->
            composeRule.onNode(textBox).performClick()
            composeRule.openKeyboard(KEYBOARD_DP)
            composeRule.onNode(textBox).performClick().assertIsFocused()

            tapOutside()

            composeRule.onNode(textBox).assertIsNotFocused()
            composeRule.closeKeyboard()
        }
    }

    @Test
    fun `without a keyboard a tap on the ground leaves the focus on the title of the chooser`() {
        show(previewDone)
        state = stateWithChooser(Wish.TYPE)
        composeRule.waitForIdle()

        tapGround()

        composeRule.onNode(hasText("Type") and isHeading()).assertIsFocused()
    }

    @Test
    fun `an open keyboard leaves one row of tiles, and the text box keeps the focus`() {
        show(previewDone)
        composeRule.onNode(textBox).performClick()

        composeRule.openKeyboard(KEYBOARD_DP)

        composeRule.onNode(textBox).assertIsFocused()
        composeRule.onNodeWithText("Drizzle at Breakfast").assertDoesNotExist()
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

    @Test
    fun `after a widget request the chooser shows widgets first with full names for a screen reader`() {
        val clock = DesignWishes(ComponentType.WIDGET, widget = WidgetKind.CLOCK)
        val widgetFound = found.copy(read = clock, wishes = clock, choices = allChoices)
        val request = (previewDone.request as CreateRequest.Done).copy(found = widgetFound, madeFrom = clock)
        show(previewDone.copy(request = request, openTile = Wish.TYPE, canArrange = true))

        val widgetHeadingTop = composeRule.onNode(hasText("Widget") and isHeading())
            .fetchSemanticsNode().positionInRoot.y
        val otherTypesHeadingTop = composeRule.onNode(hasText("Other types") and isHeading())
            .fetchSemanticsNode().positionInRoot.y
        assertTrue(widgetHeadingTop < otherTypesHeadingTop)

        val fullNames = mapOf(
            WidgetKind.CLOCK to "Clock\u00A0widget",
            WidgetKind.DATE to "Date\u00A0widget",
            WidgetKind.MONTH to "Month\u00A0widget",
            WidgetKind.WEATHER to "Weather\u00A0widget",
            WidgetKind.COUNTDOWN to "Countdown widget",
            WidgetKind.PROGRESS to "Progress\u00A0widget",
            WidgetKind.QUOTE to "Quote\u00A0widget",
        )
        fullNames.forEach { (kind, description) ->
            val card = composeRule.onNode(hasContentDescription(description) and hasRole(Role.RadioButton))
                .performScrollTo()
            if (kind == WidgetKind.CLOCK) card.assertIsSelected() else card.assertIsNotSelected()
            card.performClick()
            assertEquals(CreateIntent.Pick(Choice.Widget(kind)), intents.last())
        }
    }

    @Test
    fun `after a non-widget request the chooser puts widgets below the other types without an other types heading`() {
        show(stateWithChooser(Wish.TYPE).copy(canArrange = true))

        composeRule.onNodeWithText("Other types").assertDoesNotExist()
        val screenTop = composeRule.onNodeWithText("Screen").fetchSemanticsNode().positionInRoot.y
        val widgetHeadingTop = composeRule.onNode(hasText("Widget") and isHeading())
            .performScrollTo().fetchSemanticsNode().positionInRoot.y
        assertTrue(screenTop < widgetHeadingTop)
    }

    @Test
    fun `no widget kind shows its text and both buttons`() {
        val noKind = DesignWishes(ComponentType.WIDGET)
        val noKindFound = found.copy(read = noKind, wishes = noKind, choices = allChoices)
        show(
            CreateUiState(
                text = noKindFound.text,
                hasModel = true,
                canArrange = true,
                request = CreateRequest.Failed(noKindFound.text, noKindFound, CreateProblem.NoWidgetKind),
            ),
        )

        assertAnnounced(
            "Motif has no widget for that",
            "It makes clock, date, month, weather, countdown, progress and quote widgets.",
        )
        composeRule.onNodeWithText("Pick a widget").performClick()
        composeRule.onNodeWithText("Make a card").performClick()
        assertEquals(
            listOf(CreateIntent.OpenChooser(Wish.TYPE), CreateIntent.MakeAs(ComponentType.CARD)),
            intents,
        )
    }

    private fun show(firstState: CreateUiState) {
        state = firstState
        composeRule.setContent { CreatePicture(state, onIntent = { intents += it }) }
    }

    private fun tapGround() = composeRule.onNodeWithText("Create")
        .performTouchInput { click(Offset(width * 2f, centerY)) }

    private fun doubleTap(place: Offset, stateAfterFirstTap: CreateUiState) {
        composeRule.waitForIdle()
        composeRule.mainClock.autoAdvance = false
        composeRule.onRoot().performTouchInput { click(place) }
        state = stateAfterFirstTap
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(DOUBLE_TAP_MILLIS)
        composeRule.waitForIdle()
        composeRule.onRoot().performTouchInput { click(place) }
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
    }

    private fun <Seen> framesAfter(nextState: CreateUiState, look: () -> Seen): List<Seen> {
        composeRule.waitForIdle()
        composeRule.mainClock.autoAdvance = false
        state = nextState
        val frames = List(FRAMES_OF_CHANGE) {
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.waitForIdle()
            look()
        }
        composeRule.mainClock.autoAdvance = true
        return frames
    }

    private fun tileBounds(): Map<String, Rect> = TILE_NAMES.mapNotNull { (label, value) ->
        composeRule.onAllNodes(hasText(label) and hasText(value)).fetchSemanticsNodes().singleOrNull()
            ?.let { label to Rect(it.positionInRoot, it.size.toSize()) }
    }.toMap()

    private fun bannerTop(): Float? =
        composeRule.onAllNodesWithContentDescription("Drizzle at Breakfast").fetchSemanticsNodes().singleOrNull()
            ?.positionInRoot?.y

    private fun textBoxTop(): Float = composeRule.onNode(textBox).fetchSemanticsNode().positionInRoot.y

    private fun showWithInputMode(mode: InputMode) = composeRule.runOnUiThread {
        composeRule.activity.setContent {
            val inputModeManager = LocalInputModeManager.current
            focusManager = LocalFocusManager.current
            LaunchedEffect(mode) { inputModeManager.requestInputMode(mode) }
            CreatePicture(state, onIntent = { intents += it })
        }
    }

    private fun hasRole(role: Role) = SemanticsMatcher.expectValue(SemanticsProperties.Role, role)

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

    private fun placesAtStart(): Map<String, Rect> =
        listOf("0/300", "Make it", "What Motif finds in your words", "Type", "Theme", "Style", "Colors").associateWith {
            val node = composeRule.onNodeWithText(it).fetchSemanticsNode()
            Rect(node.positionInRoot, node.size.toSize())
        }

    private fun awaitText(text: String) = composeRule.waitUntil(WAIT_MILLIS) {
        composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
    }

    private fun assertOnlyOffers(label: String) {
        composeRule.onAllNodesWithText("Make it", substring = true).assertCountEquals(1)
        composeRule.onNodeWithText(label).assertIsEnabled()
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
