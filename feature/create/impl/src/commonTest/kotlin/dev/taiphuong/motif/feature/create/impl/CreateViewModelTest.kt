package dev.taiphuong.motif.feature.create.impl

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fake.SHORT_RECIPE_JSON
import dev.taiphuong.motif.core.testing.fixture.arrangingModel
import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleReadyMade
import dev.taiphuong.motif.core.testing.fixture.sampler01
import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.core.testing.fixture.variedPresets
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.DesignWishes
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.StylePreset
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.DesignWriteResult
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ModelEngine
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.repository.ModelState
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.repository.designMaterial
import dev.taiphuong.motif.domain.taste.rule.sampleDesign
import dev.taiphuong.motif.feature.settings.api.AiModelsNavKey
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

private const val TEXT = "A music player for late nights"
private const val LONGEST_TEXT = 300
private const val REPLY_MILLIS = 5_000L
private const val WRITE_MILLIS = 1_000L

private val musicReply = EngineReply.Text(
    """{"component":"card","theme":"music","styles":["minimal","retro"],"tone":"warm"}""",
    stats = null,
)
private val chartReply = EngineReply.Text("""{"component":"chart"}""", stats = null)
private val replyForEachTemplate = EngineReply.Text(
    SHORT_RECIPE_JSON.replace(
        "\"bg\"",
        """"body":"Low tide","action":"Listen","label":"Listen","secondary":"Later","bg"""",
    ),
    stats = null,
)
private val badReply = EngineReply.Text("Sure! Here you go:", stats = null)

@OptIn(ExperimentalCoroutinesApi::class)
class CreateViewModelTest {
    private val engine = FakeModelEngine()
    private val watchedEngine = WatchedEngine(engine)
    private var models = FakeModelRepository()
    private val designs = FakeDesignRepository()
    private val templates =
        FakeTemplateRepository(
            listOf(musicCard03, sampler01, ctaButton01),
            presets = variedPresets,
            readyMade = sampleReadyMade,
        )

    @BeforeTest
    fun replaceMainDispatcher() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun `a text can be made when it has 1 to 300 characters and not only spaces`() = runTest {
        val viewModel = newViewModel()
        assertFalse(viewModel.state.value.canMake)

        val canMakeByText = listOf("   \n ", "a", "a".repeat(LONGEST_TEXT)).associateWith { text ->
            viewModel.onIntent(CreateIntent.ChangeText(text))
            assertEquals(text, viewModel.state.value.text)
            viewModel.state.value.canMake
        }

        assertEquals(listOf(false, true, true), canMakeByText.values.toList())
    }

    @Test
    fun `a longer paste is cut to 300 characters and never inside an emoji`() = runTest {
        val expectedByPaste = mapOf(
            "a".repeat(350) to "a".repeat(300),
            "a".repeat(299) + "\uD83D\uDE00" + "a".repeat(49) to "a".repeat(299),
            "a".repeat(298) + "\uD83D\uDE00" + "a".repeat(50) to "a".repeat(298) + "\uD83D\uDE00",
        )

        expectedByPaste.forEach { (paste, expected) ->
            val viewModel = newViewModel()
            viewModel.onIntent(CreateIntent.ChangeText(paste))
            assertEquals(expected, viewModel.state.value.text)
            assertTrue(viewModel.state.value.canMake)
        }
    }

    @Test
    fun `a paste in front of the text is cut and the typed text stays`() = runTest {
        val typed = "b".repeat(280) + " a card in blue"
        val viewModel = newViewModel(typed)

        viewModel.onIntent(CreateIntent.ChangeText("a".repeat(50) + typed))

        assertEquals("a".repeat(LONGEST_TEXT - typed.length) + typed, viewModel.state.value.text)
    }

    @Test
    fun `a full text box refuses a longer text and takes a shorter one`() = runTest {
        val viewModel = newViewModel()
        val fullText = "a".repeat(LONGEST_TEXT)
        viewModel.onIntent(CreateIntent.ChangeText(fullText))

        viewModel.onIntent(CreateIntent.ChangeText("b$fullText"))
        assertEquals(fullText, viewModel.state.value.text)

        viewModel.onIntent(CreateIntent.ChangeText("b"))
        assertEquals("b", viewModel.state.value.text)
    }

    @Test
    fun `a second Make and a new text do nothing while the text is read and made`() = runTest {
        engine.queueReplies(musicReply)
        engine.replyMillis = REPLY_MILLIS
        val viewModel = newViewModel(TEXT)

        viewModel.onIntent(CreateIntent.Make)
        viewModel.tapMakeAndType()
        assertEquals(CreateRequest.Reading(TEXT), viewModel.state.value.request)

        watchedEngine.awaitStartedReplies(2)
        viewModel.tapMakeAndType()
        val making = assertIs<CreateRequest.Making>(viewModel.state.value.request)
        assertEquals(DesignWishes(ComponentType.CARD, "music", listOf("minimal", "retro"), "warm"), making.found.wishes)

        viewModel.awaitRequest<CreateRequest.Done>()
        advanceUntilIdle()
        assertEquals(TEXT, viewModel.state.value.text)
        assertEquals(1, sortingCount())
        assertEquals(2, engine.prompts.size)
        assertEquals(1, savedDesigns().size)
    }

    @Test
    fun `the found style is drawn with its theme and tone and the tone gives the palettes`() = runTest {
        engine.queueReplies(musicReply)

        val found = doneViewModel().state.value.request?.found

        val picks = Picks(
            listOf(Tag(TagKind.THEME, "music"), Tag(TagKind.STYLE, "minimal"), Tag(TagKind.TONE, "warm")),
        )
        assertEquals(sampleDesign(templates.designMaterial(), picks, Feel()), found?.styleSample)
        assertEquals(listOf("music", "minimal", "warm"), found?.styleSample?.tags)
        assertEquals(variedPresets.tones.first { it.name == "warm" }.palettes, found?.palettes)
    }

    @Test
    fun `a request without a style and a tone has no sample and no palettes`() = runTest {
        engine.queueReplies(EngineReply.Text("""{"theme":"music"}""", stats = null))

        val found = doneViewModel().state.value.request?.found

        assertEquals(DesignWishes(theme = "music"), found?.wishes)
        assertNull(found?.styleSample)
        assertEquals(emptyList(), found?.palettes)
    }

    @Test
    fun `Cancel while reading stops the engine and leaves only the text`() = runTest {
        engine.replyMillis = REPLY_MILLIS
        val viewModel = newViewModel(TEXT)
        viewModel.onIntent(CreateIntent.Make)
        watchedEngine.awaitStartedReplies(1)

        viewModel.onIntent(CreateIntent.Cancel)
        assertEquals(CreateUiState(TEXT, hasModel = true, request = null), viewModel.state.value)
        runCurrent()
        assertEquals(0, watchedEngine.runningReplies)

        advanceUntilIdle()
        assertEquals(CreateUiState(TEXT, hasModel = true, request = null), viewModel.state.value)
        assertEquals(emptyList(), savedDesigns())
    }

    @Test
    fun `Cancel while making stops the engine and the next Make does not read again`() = runTest {
        engine.queueReplies(musicReply)
        engine.replyMillis = REPLY_MILLIS
        val viewModel = newViewModel(TEXT)
        viewModel.onIntent(CreateIntent.Make)
        watchedEngine.awaitStartedReplies(2)
        val found = assertIs<CreateRequest.Making>(viewModel.state.value.request).found

        viewModel.onIntent(CreateIntent.Cancel)
        assertEquals(CreateUiState(TEXT, hasModel = true, CreateRequest.Canceled(found)), viewModel.state.value)
        runCurrent()
        assertEquals(0, watchedEngine.runningReplies)
        advanceUntilIdle()
        assertEquals(CreateRequest.Canceled(found), viewModel.state.value.request)
        assertEquals(emptyList(), savedDesigns())

        viewModel.onIntent(CreateIntent.Make)
        assertEquals(CreateRequest.Making(found), viewModel.state.value.request)
        viewModel.awaitRequest<CreateRequest.Done>()
        assertEquals(1, sortingCount())
        assertEquals(1, savedDesigns().size)
    }

    @Test
    fun `Cancel during the write keeps the design and shows nothing of it`() = runTest {
        val viewModel = viewModelCanceledDuringWrite()
        val effects = effectsOf(viewModel)

        advanceUntilIdle()

        assertIs<CreateRequest.Canceled>(viewModel.state.value.request)
        assertEquals(1, savedDesigns().size)
        assertEquals(emptyList(), effects)
    }

    @Test
    fun `a write that fails after Cancel shows no failure`() = runTest {
        designs.failsWrites = true
        val viewModel = viewModelCanceledDuringWrite()

        advanceUntilIdle()

        assertIs<CreateRequest.Canceled>(viewModel.state.value.request)
        assertEquals(emptyList(), savedDesigns())
    }

    @Test
    fun `each failure while reading is shown and Make reads again`() = runTest {
        FailureReason.entries.forEach { reason ->
            val sortingsBefore = sortingCount()
            engine.queueReplies(EngineReply.Failed(reason, "broken"), musicReply)
            val viewModel = newViewModel(TEXT)

            viewModel.onIntent(CreateIntent.Make)
            val failed = viewModel.awaitRequest<CreateRequest.Failed>()
            assertEquals(CreateRequest.Failed(TEXT, found = null, CreateProblem.Model(reason)), failed)

            viewModel.onIntent(CreateIntent.Make)
            assertEquals(CreateRequest.Reading(TEXT), viewModel.state.value.request)
            viewModel.awaitRequest<CreateRequest.Done>()
            assertEquals(2, sortingCount() - sortingsBefore)
        }
    }

    @Test
    fun `each failure while making is shown with what was found and Make only makes again`() = runTest {
        FailureReason.entries.forEach { reason ->
            val sortingsBefore = sortingCount()
            engine.queueReplies(musicReply)
            if (reason == FailureReason.INVALID_OUTPUT) {
                engine.queueReplies(badReply, badReply)
            } else {
                engine.queueReplies(EngineReply.Failed(reason, "broken"))
            }
            val viewModel = newViewModel(TEXT)

            viewModel.onIntent(CreateIntent.Make)
            assertEquals(CreateProblem.Model(reason), viewModel.awaitRequest<CreateRequest.Failed>().problem)

            viewModel.makeAgainWithoutReading()
            assertEquals(1, sortingCount() - sortingsBefore)
        }
    }

    @Test
    fun `a chart has no template and Make does not read it again`() = runTest {
        engine.queueReplies(chartReply)
        val viewModel = newViewModel(TEXT)

        repeat(2) {
            viewModel.onIntent(CreateIntent.Make)
            val failed = viewModel.awaitRequest<CreateRequest.Failed>()
            assertEquals(CreateProblem.NoTemplate(ComponentType.CHART), failed.problem)
            assertEquals(ComponentType.CHART, failed.found?.wishes?.component)
        }

        assertEquals(1, engine.prompts.size)
        assertEquals(emptyList(), savedDesigns())
    }

    @Test
    fun `a failed write is shown and Make only makes again`() = runTest {
        engine.queueReplies(musicReply)
        designs.failsWrites = true
        val viewModel = newViewModel(TEXT)

        viewModel.onIntent(CreateIntent.Make)
        assertEquals(CreateProblem.NotStored, viewModel.awaitRequest<CreateRequest.Failed>().problem)
        assertEquals(emptyList(), savedDesigns())

        designs.failsWrites = false
        viewModel.makeAgainWithoutReading()
        assertEquals(1, sortingCount())
    }

    @Test
    fun `without a model Make does nothing until a model is ready`() = runTest {
        val models = FakeModelRepository(readyModels = emptyList(), pickedModel = smallModel)
        val viewModel = createViewModel(models = models)
        assertNull(viewModel.state.value.hasModel)
        runCurrent()
        assertEquals(false, viewModel.state.value.hasModel)
        viewModel.onIntent(CreateIntent.ChangeText(TEXT))

        viewModel.onIntent(CreateIntent.Make)
        advanceUntilIdle()
        assertEquals(CreateUiState(TEXT, hasModel = false, request = null), viewModel.state.value)
        assertEquals(emptyList(), engine.events)

        models.show(smallModel, ModelState.Downloading(savedBytes = 1))
        runCurrent()
        assertFalse(viewModel.state.value.canMake)

        models.show(smallModel, ModelState.Ready)
        runCurrent()
        assertTrue(viewModel.state.value.canMake)
        assertEquals(TEXT, viewModel.state.value.text)
    }

    @Test
    fun `a model that gets ready takes away the failure that missed it and no other`() = runTest {
        val missing = EngineReply.Failed(FailureReason.MODEL_MISSING, "gone")
        engine.queueReplies(missing, musicReply, missing, EngineReply.Failed(FailureReason.UNKNOWN, "broken"))
        val viewModel = newViewModel(TEXT)

        viewModel.onIntent(CreateIntent.Make)
        viewModel.awaitRequest<CreateRequest.Failed>()
        loadModelAgain()
        assertNull(viewModel.state.value.request)

        viewModel.onIntent(CreateIntent.Make)
        val found = viewModel.awaitRequest<CreateRequest.Failed>().found
        loadModelAgain()
        assertEquals(CreateRequest.Canceled(assertNotNull(found)), viewModel.state.value.request)

        viewModel.onIntent(CreateIntent.Make)
        val otherFailure = viewModel.awaitRequest<CreateRequest.Failed>()
        loadModelAgain()
        assertEquals(otherFailure, viewModel.state.value.request)
    }

    @Test
    fun `OpenModels goes to AI models`() = runTest {
        val viewModel = newViewModel()

        viewModel.onIntent(CreateIntent.OpenModels)

        assertEquals(CreateEffect.Navigate(AiModelsNavKey), viewModel.effects.first())
    }

    @Test
    fun `a made design is stored with its text and opens once and the panel follows it`() = runTest {
        engine.queueReplies(musicReply)
        val viewModel = newViewModel(TEXT)
        val effects = effectsOf(viewModel)
        viewModel.onIntent(CreateIntent.Make)
        val done = viewModel.awaitRequest<CreateRequest.Done>()
        runCurrent()
        val id = DesignId(1)
        assertEquals(TEXT, designs.userPromptOf(id))
        assertEquals(listOf(id, "Tidal Glass", true), listOf(done.design.id, done.design.title, done.design.isSaved))
        assertEquals(listOf<CreateEffect>(CreateEffect.ShowDetail(id)), effects)

        designs.unsave(id)
        runCurrent()
        assertEquals(done.copy(design = done.design.copy(isSaved = false)), viewModel.state.value.request)

        val design = checkNotNull(designs.design(id))
        designs.setDesigns(listOf(design.copy(recipe = design.recipe.copy(title = "Lemon Press"))))
        runCurrent()
        assertEquals("Lemon Press", assertIs<CreateRequest.Done>(viewModel.state.value.request).design.title)

        designs.setDesigns(emptyList())
        runCurrent()
        assertEquals(CreateRequest.Canceled(done.found), viewModel.state.value.request)
        assertEquals(listOf<CreateEffect>(CreateEffect.ShowDetail(id)), effects)
    }

    @Test
    fun `OpenDesign opens the shown design again and nothing when its text is changed`() = runTest {
        engine.queueReplies(musicReply)
        val viewModel = doneViewModel()
        val effects = effectsOf(viewModel)
        runCurrent()
        effects.clear()

        viewModel.onIntent(CreateIntent.OpenDesign)
        viewModel.onIntent(CreateIntent.ChangeText("$TEXT!"))
        viewModel.onIntent(CreateIntent.OpenDesign)
        runCurrent()

        assertEquals(listOf<CreateEffect>(CreateEffect.ShowDetail(DesignId(1))), effects)
    }

    @Test
    fun `a new request no longer follows the design before it`() = runTest {
        engine.queueReplies(musicReply)
        engine.replyMillis = REPLY_MILLIS
        val viewModel = doneViewModel()

        viewModel.onIntent(CreateIntent.Make)
        watchedEngine.awaitStartedReplies(3)
        designs.unsave(DesignId(1))
        runCurrent()
        assertIs<CreateRequest.Making>(viewModel.state.value.request)

        assertEquals(DesignId(2), viewModel.awaitRequest<CreateRequest.Done>().design.id)
        assertEquals(1, sortingCount())
    }

    @Test
    fun `a changed text hides the request and the same text brings it back`() = runTest {
        engine.queueReplies(musicReply)
        val viewModel = doneViewModel()
        val request = viewModel.state.value.request

        viewModel.onIntent(CreateIntent.ChangeText("$TEXT!"))
        assertNull(viewModel.state.value.shownRequest)
        assertTrue(viewModel.state.value.canMake)

        viewModel.onIntent(CreateIntent.ChangeText(TEXT))
        assertEquals(request, viewModel.state.value.shownRequest)
    }

    @Test
    fun `a changed text is read again`() = runTest {
        engine.queueReplies(musicReply)
        val viewModel = doneViewModel()

        viewModel.onIntent(CreateIntent.ChangeText("$TEXT!"))
        viewModel.onIntent(CreateIntent.Make)

        assertEquals(CreateRequest.Reading("$TEXT!"), viewModel.state.value.request)
    }

    @Test
    fun `each tile can be picked and set back and one pick closes the chooser`() = runTest {
        engine.queueReplies(musicReply)
        val viewModel = doneViewModel()
        val read = viewModel.found().wishes
        val picks = mapOf(
            Choice.Type(ComponentType.BUTTON) to read.copy(component = ComponentType.BUTTON),
            Choice.Theme("travel") to read.copy(theme = "travel"),
            Choice.Tone("cool") to read.copy(tone = "cool"),
            Choice.FromTastes(Wish.TYPE) to read.copy(component = null),
            Choice.FromTastes(Wish.THEME) to read.copy(theme = null),
            Choice.FromTastes(Wish.COLORS) to read.copy(tone = null),
        )

        picks.forEach { (choice, expected) ->
            viewModel.open(choice.wish)
            assertTrue(choice in viewModel.choicesFor(choice.wish), "$choice")
            viewModel.onIntent(CreateIntent.Pick(choice))
            assertEquals(expected, viewModel.found().wishes)
            assertNull(viewModel.state.value.chooser)
            assertPicturesFollow(viewModel.found())

            viewModel.pickAll(Choice.Type(ComponentType.CARD), Choice.Theme("music"), Choice.Tone("warm"))
            assertEquals(read, viewModel.found().wishes)
            assertPicturesFollow(viewModel.found())
        }
        assertEquals(read, viewModel.found().read)
        assertIs<CreateRequest.Done>(viewModel.state.value.request)
        assertEquals(1, savedDesigns().size)
    }

    @Test
    fun `the chooser offers the types of the picked model and follows a changed model`() = runTest {
        models = bothModels()
        engine.queueReplies(musicReply)
        val viewModel = doneViewModel()
        val typesOfTemplates = listOf(ComponentType.CARD, ComponentType.BUTTON).map(Choice::Type)
        val everyType = (ComponentType.entries - ComponentType.WIDGET).map(Choice::Type)
        assertEquals(typesOfTemplates + Choice.FromTastes(Wish.TYPE), viewModel.choicesFor(Wish.TYPE))

        models.pick(arrangingModel.id)
        runCurrent()
        assertEquals(11, everyType.size)
        assertEquals(everyType + Choice.FromTastes(Wish.TYPE), viewModel.choicesFor(Wish.TYPE))

        models.pick(smallModel.id)
        runCurrent()
        assertEquals(typesOfTemplates + Choice.FromTastes(Wish.TYPE), viewModel.choicesFor(Wish.TYPE))
    }

    @Test
    fun `a type that the model can't make is no problem after a change to a model that arranges`() = runTest {
        models = bothModels()
        engine.queueReplies(chartReply)
        val viewModel = failedChart()
        assertFalse(viewModel.found().canMakeType(viewModel.state.value.canArrange))

        models.pick(arrangingModel.id)
        runCurrent()

        assertEquals(CreateRequest.Canceled(viewModel.found()), viewModel.state.value.request)
        assertTrue(viewModel.found().canMakeType(viewModel.state.value.canArrange))
    }

    @Test
    fun `a request without a type is found as a screen by a model that arranges`() = runTest {
        models = bothModels()
        models.pick(arrangingModel.id)
        val parts = EngineReply.Text("Look: ring", stats = null)
        val screen = EngineReply.Text("name: Low Tide\ntitle: Low\nring: 40 | done\nbutton: Go", stats = null)
        engine.queueReplies(EngineReply.Text("""{"theme":"music"}""", stats = null), parts, screen)

        val viewModel = doneViewModel()

        assertEquals(DesignWishes(ComponentType.SCREEN, theme = "music"), viewModel.found().wishes)
        assertEquals(ComponentType.SCREEN, savedDesigns().single().recipe.blocks?.type)
    }

    @Test
    fun `Style stays open and takes three styles and none`() = runTest {
        val presets = variedPresets.copy(styles = variedPresets.styles + StylePreset("editorial", emptyMap()))
        val templates = FakeTemplateRepository(listOf(musicCard03, sampler01, ctaButton01), presets = presets)
        engine.queueReplies(musicReply)
        val viewModel = createViewModel(templates = templates)
        runCurrent()
        viewModel.makeDesign()
        viewModel.open(Wish.STYLE)
        val steps = listOf(
            Choice.Style("playful") to listOf("minimal", "retro", "playful"),
            Choice.Style("editorial") to listOf("minimal", "retro", "playful"),
            Choice.Style("minimal") to listOf("retro", "playful"),
            Choice.FromTastes(Wish.STYLE) to emptyList(),
            Choice.Style("editorial") to listOf("editorial"),
        )

        steps.forEach { (choice, expected) ->
            viewModel.onIntent(CreateIntent.Pick(choice))
            assertEquals(expected, viewModel.found().wishes.styles)
            assertEquals(Wish.STYLE, viewModel.state.value.chooser)
            assertEquals(expected.firstOrNull(), viewModel.found().styleSample?.tags?.get(1))
        }
        viewModel.onIntent(CreateIntent.CloseChooser)
        assertNull(viewModel.state.value.chooser)
    }

    @Test
    fun `a second tap on a card that closed its chooser changes nothing`() = runTest {
        engine.queueReplies(musicReply)
        val viewModel = doneViewModel()
        viewModel.open(Wish.THEME)
        viewModel.onIntent(CreateIntent.Pick(Choice.Theme("travel")))

        viewModel.onIntent(CreateIntent.Pick(Choice.Theme("food")))

        assertEquals("travel", viewModel.found().wishes.theme)
    }

    @Test
    fun `a changed tile after a finished design is followed without sorting again`() = runTest {
        engine.queueReplies(musicReply)

        doneViewModel().assertNextDesignFollowsChangedTiles()
    }

    @Test
    fun `a changed tile after Cancel is followed without sorting again`() = runTest {
        engine.queueReplies(musicReply)
        engine.replyMillis = REPLY_MILLIS
        val viewModel = newViewModel(TEXT)
        viewModel.onIntent(CreateIntent.Make)
        viewModel.awaitRequest<CreateRequest.Making>()
        viewModel.onIntent(CreateIntent.Cancel)

        viewModel.assertNextDesignFollowsChangedTiles()
    }

    @Test
    fun `a changed tile after a failure keeps the failure and is followed without sorting again`() = runTest {
        engine.queueReplies(musicReply, EngineReply.Failed(FailureReason.UNKNOWN, "broken"))
        val viewModel = newViewModel(TEXT)
        viewModel.onIntent(CreateIntent.Make)
        val problem = viewModel.awaitRequest<CreateRequest.Failed>().problem
        viewModel.pickAll(Choice.Type(ComponentType.BUTTON))
        assertEquals(problem, assertIs<CreateRequest.Failed>(viewModel.state.value.request).problem)

        viewModel.assertNextDesignFollowsChangedTiles()
    }

    @Test
    fun `the first text again brings its changed tiles back`() = runTest {
        engine.defaultReply = replyForEachTemplate
        engine.queueReplies(musicReply)
        val viewModel = doneViewModel()
        viewModel.pickAll(Choice.Theme("travel"))

        viewModel.onIntent(CreateIntent.ChangeText("$TEXT!"))
        assertFalse(viewModel.state.value.canChangeTiles)
        viewModel.onIntent(CreateIntent.ChangeText(TEXT))
        assertEquals("travel", viewModel.state.value.shownRequest?.found?.wishes?.theme)

        viewModel.onIntent(CreateIntent.ChangeText("$TEXT!"))
        viewModel.onIntent(CreateIntent.Make)
        assertEquals(CreateRequest.Reading("$TEXT!"), viewModel.state.value.request)
        viewModel.awaitRequest<CreateRequest.Done>()
        assertEquals(2, sortingCount())
    }

    @Test
    fun `no tile opens without a result for the text or while it is read or made`() = runTest {
        engine.queueReplies(musicReply)
        engine.replyMillis = REPLY_MILLIS
        val viewModel = newViewModel(TEXT)
        viewModel.assertNothingOpens()

        viewModel.onIntent(CreateIntent.Make)
        viewModel.assertNothingOpens()

        watchedEngine.awaitStartedReplies(2)
        assertIs<CreateRequest.Making>(viewModel.state.value.request)
        viewModel.assertNothingOpens()

        viewModel.awaitRequest<CreateRequest.Done>()
        viewModel.onIntent(CreateIntent.ChangeText("$TEXT!"))
        viewModel.assertNothingOpens()

        viewModel.onIntent(CreateIntent.ChangeText(TEXT))
        models.show(smallModel, ModelState.Downloading(savedBytes = 1))
        runCurrent()
        viewModel.assertNothingOpens()
    }

    @Test
    fun `an open chooser closes with a new text and with Make and not with the same text`() = runTest {
        engine.queueReplies(musicReply)
        val viewModel = doneViewModel()
        viewModel.open(Wish.THEME)

        viewModel.onIntent(CreateIntent.ChangeText(TEXT))
        assertEquals(Wish.THEME, viewModel.state.value.chooser)

        viewModel.onIntent(CreateIntent.ChangeText("$TEXT!"))
        viewModel.onIntent(CreateIntent.ChangeText(TEXT))
        assertNull(viewModel.state.value.chooser)

        viewModel.open(Wish.STYLE)
        viewModel.onIntent(CreateIntent.Make)
        viewModel.awaitRequest<CreateRequest.Done>()
        assertNull(viewModel.state.value.chooser)
    }

    @Test
    fun `a changed tile stays when the made design changes in Library`() = runTest {
        engine.queueReplies(musicReply)
        val viewModel = doneViewModel()
        viewModel.pickAll(Choice.Theme("travel"))
        val changed = viewModel.found()

        designs.unsave(DesignId(1))
        runCurrent()
        val done = assertIs<CreateRequest.Done>(viewModel.state.value.request)
        assertFalse(done.design.isSaved)
        assertEquals(changed, done.found)

        designs.setDesigns(emptyList())
        runCurrent()
        assertEquals(CreateRequest.Canceled(changed), viewModel.state.value.request)
    }

    @Test
    fun `a dismissed banner stays away until the next design is made`() = runTest {
        engine.defaultReply = replyForEachTemplate
        engine.queueReplies(musicReply)
        val viewModel = doneViewModel()
        viewModel.assertBannerIsDismissed(false)

        viewModel.onIntent(CreateIntent.DismissBanner)
        viewModel.onIntent(CreateIntent.ChangeText("Another card"))
        viewModel.onIntent(CreateIntent.ChangeText(TEXT))
        designs.unsave(DesignId(1))
        runCurrent()
        assertFalse(assertIs<CreateRequest.Done>(viewModel.state.value.request).design.isSaved)
        viewModel.assertBannerIsDismissed(true)

        viewModel.onIntent(CreateIntent.Make)
        assertIs<CreateRequest.Making>(viewModel.state.value.request)
        viewModel.awaitRequest<CreateRequest.Done>()
        viewModel.assertBannerIsDismissed(false)
    }

    @Test
    fun `the button is in the banner only while the tiles are those of the design`() = runTest {
        engine.queueReplies(musicReply)
        val viewModel = doneViewModel()
        val firstTheme = Choice.Theme(checkNotNull(viewModel.found().wishes.theme))
        viewModel.assertBannerMakesAgain(true)

        viewModel.pickAll(Choice.Theme("travel"))
        viewModel.assertBannerMakesAgain(false)

        viewModel.pickAll(firstTheme)
        viewModel.assertBannerMakesAgain(true)
    }

    @Test
    fun `a chart can be made as a card without sorting again`() = runTest {
        engine.defaultReply = replyForEachTemplate
        engine.queueReplies(chartReply)
        val viewModel = failedChart()

        viewModel.onIntent(CreateIntent.MakeAs(ComponentType.CARD))

        assertEquals(
            ComponentType.CARD,
            assertIs<CreateRequest.Making>(viewModel.state.value.request).found.wishes.component,
        )
        assertEquals(ComponentType.CARD, viewModel.awaitRequest<CreateRequest.Done>().design.type)
        assertEquals(1, sortingCount())
    }

    @Test
    fun `the failure of a chart goes with its type and stays with another theme`() = runTest {
        engine.queueReplies(chartReply)
        val viewModel = failedChart()

        viewModel.pickAll(Choice.Theme("travel"))
        val failed = assertIs<CreateRequest.Failed>(viewModel.state.value.request)
        assertEquals(CreateProblem.NoTemplate(ComponentType.CHART), failed.problem)
        assertEquals("travel", failed.found?.wishes?.theme)

        viewModel.pickAll(Choice.Type(ComponentType.BUTTON))
        assertEquals(CreateRequest.Canceled(viewModel.found()), viewModel.state.value.request)
        assertEquals(DesignWishes(ComponentType.BUTTON, "travel"), viewModel.found().wishes)
    }

    @Test
    fun `a widget request fills the tile with its kind opens the reel and lets a pick change kind or type`() = runTest {
        models = bothModels()
        models.pick(arrangingModel.id)
        engine.queueReplies(
            EngineReply.Text("""{"component":"clock widget","tone":"warm"}""", stats = null),
            EngineReply.Text("name: Blush Hour\nart: 🌸\nlabel: Soft moment", stats = null),
        )
        val viewModel = newViewModel("a clock widget in warm pink")
        val effects = effectsOf(viewModel)

        viewModel.onIntent(CreateIntent.Make)
        val done = viewModel.awaitRequest<CreateRequest.Done>()
        runCurrent()

        assertEquals(
            DesignWishes(ComponentType.WIDGET, tone = "warm", widget = WidgetKind.CLOCK),
            done.found.wishes,
        )
        assertEquals(listOf<CreateEffect>(CreateEffect.ShowDetail(DesignId(1))), effects)

        viewModel.pickAll(Choice.Widget(WidgetKind.WEATHER))
        assertEquals(
            DesignWishes(ComponentType.WIDGET, tone = "warm", widget = WidgetKind.WEATHER),
            viewModel.found().wishes,
        )

        viewModel.pickAll(Choice.Type(ComponentType.CARD))
        assertEquals(
            DesignWishes(ComponentType.CARD, tone = "warm", widget = null),
            viewModel.found().wishes,
        )
    }

    @Test
    fun `no widget kind goes with a picked kind or another type and stays with another theme`() = runTest {
        models = bothModels()
        models.pick(arrangingModel.id)
        engine.queueReplies(EngineReply.Text("""{"component":"other widget"}""", stats = null))
        val viewModel = newViewModel("a battery widget")

        viewModel.onIntent(CreateIntent.Make)
        val failed = viewModel.awaitRequest<CreateRequest.Failed>()
        assertEquals(CreateProblem.NoWidgetKind, failed.problem)
        assertFalse(viewModel.found().canMakeType(viewModel.state.value.canArrange))

        viewModel.pickAll(Choice.Theme("travel"))
        assertEquals(CreateProblem.NoWidgetKind, assertIs<CreateRequest.Failed>(viewModel.state.value.request).problem)

        viewModel.pickAll(Choice.Widget(WidgetKind.PROGRESS))
        assertEquals(CreateRequest.Canceled(viewModel.found()), viewModel.state.value.request)
        assertTrue(viewModel.found().canMakeType(viewModel.state.value.canArrange))
    }

    @Test
    fun `a small model cannot make a widget and offers no widget`() = runTest {
        engine.queueReplies(EngineReply.Text("""{"component":"clock widget"}""", stats = null))
        val viewModel = newViewModel("a clock widget in pastel pink")

        viewModel.onIntent(CreateIntent.Make)
        val failed = viewModel.awaitRequest<CreateRequest.Failed>()

        assertEquals(CreateProblem.NoTemplate(ComponentType.WIDGET), failed.problem)
        assertFalse(viewModel.found().canMakeType(viewModel.state.value.canArrange))
        assertTrue(viewModel.choicesFor(Wish.TYPE).none { it is Choice.Widget })
    }

    @Test
    fun `widget retry after switching from a small model can identify the clock`() = runTest {
        models = bothModels()
        engine.queueReplies(
            EngineReply.Text("""{"component":"none","theme":"none","styles":["none"],"tone":"none"}""", null),
            EngineReply.Text("""{"component":"clock widget","tone":"pastel"}""", null),
            EngineReply.Text(
                "name: Blush Time\ncolors: #FCE4EC #F8BBD0 #FFB6C1 #FFC0CB #E0F7FA\nart: 🌸\nlabel: Soft moment",
                null,
            ),
        )
        val viewModel = newViewModel("a clock widget in pastel pink")
        viewModel.onIntent(CreateIntent.Make)
        val failed = viewModel.awaitRequest<CreateRequest.Failed>()
        assertEquals(CreateProblem.NoTemplate(ComponentType.WIDGET), failed.problem)

        models.pick(arrangingModel.id)
        runCurrent()
        assertTrue(viewModel.state.value.canArrange)
        viewModel.onIntent(CreateIntent.Make)

        val result = viewModel.state.first { !it.isRunning }.request
        assertEquals(
            WidgetKind.CLOCK,
            (result as? CreateRequest.Done)?.design?.recipe?.blocks?.widget,
            "Problem ${(result as? CreateRequest.Failed)?.problem}, sorting calls ${sortingCount()}",
        )
    }

    @Test
    fun `widget picker error goes away when switching to a model with no widgets`() = runTest {
        models = bothModels()
        models.pick(arrangingModel.id)
        engine.queueReplies(EngineReply.Text("""{"component":"battery"}""", null))
        val viewModel = newViewModel("a battery widget")
        viewModel.onIntent(CreateIntent.Make)
        assertEquals(CreateProblem.NoWidgetKind, viewModel.awaitRequest<CreateRequest.Failed>().problem)

        models.pick(smallModel.id)
        runCurrent()

        val state = viewModel.state.value
        assertFalse(state.canArrange)
        val problem = (state.shownRequest as? CreateRequest.Failed)?.problem
        assertFalse(problem == CreateProblem.NoWidgetKind, "Still offering Pick a widget with canArrange=false")
    }

    private fun bothModels() =
        FakeModelRepository(listOf(smallModel, arrangingModel), allModels = listOf(smallModel, arrangingModel))

    private fun CreateViewModel.choicesFor(wish: Wish): List<Choice> = found().choicesFor(wish, state.value.canArrange)

    private fun CreateViewModel.found(): FoundWishes = checkNotNull(state.value.request?.found)

    private fun CreateViewModel.open(wish: Wish) {
        onIntent(CreateIntent.OpenChooser(wish))
        assertEquals(wish, state.value.chooser)
    }

    private fun CreateViewModel.pickAll(vararg choices: Choice) = choices.forEach { choice ->
        open(choice.wish)
        onIntent(CreateIntent.Pick(choice))
    }

    private fun CreateViewModel.assertBannerIsDismissed(isDismissed: Boolean) {
        assertEquals(isDismissed, assertIs<CreateRequest.Done>(state.value.shownRequest).isDismissed)
        assertBannerMakesAgain(!isDismissed)
    }

    private fun CreateViewModel.assertBannerMakesAgain(makesAgain: Boolean) {
        assertEquals(makesAgain, state.value.bannerMakesAgain)
        assertEquals(!makesAgain, state.value.textBoxMakes(isKeyboardOpen = false))
    }

    private fun CreateViewModel.assertNothingOpens() = Wish.entries.forEach { wish ->
        onIntent(CreateIntent.OpenChooser(wish))
        assertNull(state.value.openTile)
    }

    private suspend fun CreateViewModel.assertNextDesignFollowsChangedTiles() {
        engine.defaultReply = replyForEachTemplate
        pickAll(Choice.Type(ComponentType.BUTTON), Choice.Theme("travel"), Choice.Tone("cool"))

        onIntent(CreateIntent.Make)

        val making = assertIs<CreateRequest.Making>(state.value.request)
        assertEquals(
            DesignWishes(ComponentType.BUTTON, "travel", listOf("minimal", "retro"), "cool"),
            making.found.wishes,
        )
        val design = awaitRequest<CreateRequest.Done>().design
        assertEquals(ComponentType.BUTTON, design.type)
        assertTrue("about travel, for this request" in engine.prompts.last())
        val coolPalettes = variedPresets.tones.first { it.name == "cool" }.palettes.map { it.colors }
        assertTrue(design.recipe.tokens.filterKeys { it in coolPalettes.first() } in coolPalettes)
        assertEquals(1, sortingCount())
    }

    private suspend fun assertPicturesFollow(found: FoundWishes) {
        val wishes = found.wishes
        val tags = listOfNotNull(
            wishes.theme?.let { Tag(TagKind.THEME, it) },
            Tag(TagKind.STYLE, wishes.styles.first()),
            wishes.tone?.let { Tag(TagKind.TONE, it) },
        )
        assertEquals(sampleDesign(templates.designMaterial(), Picks(tags), Feel()), found.styleSample)
        assertEquals(variedPresets.tones.find { it.name == wishes.tone }?.palettes.orEmpty(), found.palettes)
    }

    private suspend fun TestScope.failedChart(): CreateViewModel {
        val viewModel = newViewModel(TEXT)
        viewModel.onIntent(CreateIntent.Make)
        viewModel.awaitRequest<CreateRequest.Failed>()
        return viewModel
    }

    private suspend fun CreateViewModel.makeDesign() {
        onIntent(CreateIntent.ChangeText(TEXT))
        onIntent(CreateIntent.Make)
        awaitRequest<CreateRequest.Done>()
    }

    private fun CreateViewModel.tapMakeAndType() {
        onIntent(CreateIntent.Make)
        onIntent(CreateIntent.ChangeText("another text"))
    }

    private suspend fun CreateViewModel.makeAgainWithoutReading() {
        val found = checkNotNull(state.value.request?.found)
        onIntent(CreateIntent.Make)
        assertEquals(CreateRequest.Making(found), state.value.request)
        assertEquals(found, awaitRequest<CreateRequest.Done>().found)
    }

    private suspend inline fun <reified T : CreateRequest> CreateViewModel.awaitRequest(): T =
        state.first { it.request is T }.request as T

    private suspend fun TestScope.doneViewModel(): CreateViewModel {
        val viewModel = newViewModel(TEXT)
        viewModel.onIntent(CreateIntent.Make)
        viewModel.awaitRequest<CreateRequest.Done>()
        return viewModel
    }

    private suspend fun TestScope.viewModelCanceledDuringWrite(): CreateViewModel {
        engine.queueReplies(musicReply)
        designs.writeMillis = WRITE_MILLIS
        val writeStarted = CompletableDeferred<Unit>()
        val repository = object : DesignRepository by designs {
            override suspend fun saveCreated(recipe: Recipe, userPrompt: String): DesignWriteResult {
                writeStarted.complete(Unit)
                return designs.saveCreated(recipe, userPrompt)
            }
        }
        val viewModel = newViewModel(TEXT, repository)
        viewModel.onIntent(CreateIntent.Make)
        writeStarted.await()
        viewModel.onIntent(CreateIntent.Cancel)
        return viewModel
    }

    private fun TestScope.newViewModel(text: String = "", repository: DesignRepository = designs): CreateViewModel {
        val viewModel = createViewModel(repository)
        runCurrent()
        viewModel.onIntent(CreateIntent.ChangeText(text))
        return viewModel
    }

    private fun TestScope.createViewModel(
        repository: DesignRepository = designs,
        models: FakeModelRepository = this@CreateViewModelTest.models,
        templates: TemplateRepository = this@CreateViewModelTest.templates,
    ): CreateViewModel = createViewModelWith(
        ModelSession(watchedEngine, models, backgroundScope),
        models,
        repository,
        templates,
    )

    private fun TestScope.loadModelAgain() {
        models.show(smallModel, ModelState.Downloading(savedBytes = 1))
        runCurrent()
        models.show(smallModel, ModelState.Ready)
        runCurrent()
    }

    private fun TestScope.effectsOf(viewModel: CreateViewModel): MutableList<CreateEffect> {
        val effects = mutableListOf<CreateEffect>()
        backgroundScope.launch { viewModel.effects.toList(effects) }
        return effects
    }

    private fun sortingCount(): Int = engine.seeds.count { it == null }

    private suspend fun savedDesigns(): List<Design> = designs.observeSavedDesigns().first()
}

private class WatchedEngine(private val engine: ModelEngine) : ModelEngine by engine {
    private val startedReplies = MutableStateFlow(0)
    var runningReplies = 0
        private set

    override suspend fun reply(prompt: String, seed: Int?, maxOutputTokens: Int, jsonSchema: String?): EngineReply {
        startedReplies.update { it + 1 }
        runningReplies++
        try {
            return engine.reply(prompt, seed, maxOutputTokens, jsonSchema)
        } finally {
            runningReplies--
        }
    }

    suspend fun awaitStartedReplies(count: Int) = startedReplies.first { it >= count }
}
