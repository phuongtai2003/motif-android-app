package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.model.typesKnownToModels
import dev.taiphuong.motif.core.testing.fake.FakeCollectionRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.arrangingModel
import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.samplePresets
import dev.taiphuong.motif.core.testing.fixture.sampleReadyMade
import dev.taiphuong.motif.core.testing.fixture.sampler01
import dev.taiphuong.motif.domain.design.blocks.toLines
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.DesignWishes
import dev.taiphuong.motif.domain.design.model.StylePreset
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.design.rule.blendColors
import dev.taiphuong.motif.domain.design.rule.colorBehindText
import dev.taiphuong.motif.domain.design.rule.contrastRatio
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.generation.arrange.ArrangeDesign
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ModelEngine
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.model.CreateDesignResult
import dev.taiphuong.motif.domain.taste.usecase.RateDesign
import dev.taiphuong.motif.domain.taste.usecase.ReadTastes
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext

private const val TEXT = " a player for\nmy \"cat\" "
private const val COLORS = "colors: #0E2A33 #17404D #2EC4B6 #FF9F1C #123B47"

class CreateDesignTest {
    private val engine = FakeModelEngine()
    private var models = FakeModelRepository()
    private val designs = FakeDesignRepository()
    private val tastes = FakeTasteRepository()
    private val templates =
        FakeTemplateRepository(listOf(musicCard03, sampler01, ctaButton01), readyMade = sampleReadyMade)
    private val musicWish = DesignWishes(theme = "music")
    private val warmColors = samplePresets.tones.single().palettes.single().colors
    private val badReply = EngineReply.Text("Sure! Here you go:", stats = null)

    @Test
    fun `a good reply gives a saved design with the words and colors of the reply and the planned sizes`() = runTest {
        val result = create()

        assertEquals(CreateDesignResult.Created(DesignId(1)), result)
        assertEquals(TEXT, designs.userPromptOf(DesignId(1)))
        val recipe = savedDesigns().single().recipe
        assertEquals("Tidal Glass", recipe.title)
        assertEquals(mapOf("title" to "Slow Harbor", "subtitle" to "Evening Mix"), recipe.slots)
        assertEquals(listOf("music", "brutalist", "warm"), recipe.tags)
        val replyColorsAndPlannedSizes = mapOf(
            "bg" to TokenValue.Color("#0E2A33"),
            "surface" to TokenValue.Color("#FFFFFF"),
            "primary" to TokenValue.Color("#2EC4B6"),
            "accent" to TokenValue.Color("#FF9F1C"),
            "surfaceAlpha" to TokenValue.Number(100),
            "blur" to TokenValue.Number(0),
            "radius" to TokenValue.Number(2),
            "space" to TokenValue.Number(12),
            "font" to TokenValue.Option("mono"),
        )
        assertEquals(replyColorsAndPlannedSizes, recipe.tokens.filterKeys { it in replyColorsAndPlannedSizes })
        assertEquals(musicCard03.tokens.keys, recipe.tokens.keys)
        val text = assertIs<TokenValue.Color>(recipe.tokens["text"])
        assertTrue(contrastRatio(text.hex, checkNotNull(colorBehindText(recipe.tokens))) >= 4.5, text.hex)
    }

    @Test
    fun `the text of a glass card stays easy to read over the accent circle`() = runTest {
        val glass = StylePreset("glassmorphism", mapOf("surfaceAlpha" to TokenSpec.Number(14, 14)))
        val glassTemplates =
            FakeTemplateRepository(listOf(musicCard03), presets = samplePresets.copy(styles = listOf(glass)))

        createDesignWith(ModelSession(engine, models, backgroundScope), glassTemplates)(TEXT, musicWish)

        val tokens = savedDesigns().single().recipe.tokens
        val accent = assertIs<TokenValue.Color>(tokens["accent"])
        val text = assertIs<TokenValue.Color>(tokens["text"])
        val circle = blendColors(accent.hex, "#0E2A33", 0.7)
        assertTrue(contrastRatio(text.hex, blendColors("#FFFFFF", circle, 0.14)) >= 4.5, "$text on $accent")
    }

    @Test
    fun `the prompt has the typed text and the planned look and an example in the planned colors`() = runTest {
        create()

        val prompt = engine.prompts.single()
        assertTrue("User request: \"a player for my 'cat'\"" in prompt)
        assertTrue("Goal: a card for this request, style brutalist, colors warm (red, orange, yellow)." in prompt)
        assertTrue("\"title\":\"Music title " in prompt)
        assertTrue("\"bg\":\"#FFF4EC\"" in prompt)
    }

    @Test
    fun `a changed theme is in the prompt and the same theme leaves the prompt of today`() = runTest {
        val changedLine = "The name and the texts are about music, also when the request is about something else."
        val readThemes = mapOf("music" to false, "travel" to true, null to true)

        readThemes.forEach { (readTheme, isChanged) ->
            create(musicWish, read = musicWish.copy(theme = readTheme))
            assertEquals(isChanged, changedLine in engine.prompts.last(), "$readTheme")
        }
        create(DesignWishes(), read = musicWish)

        assertTrue("also when the request is about something else." in engine.prompts.last())
    }

    @Test
    fun `a changed tone keeps its planned palette and the same tone takes the colors of the reply`() = runTest {
        val tokensByReadTone = listOf("warm", null).associateWith { readTone ->
            create(musicWish.copy(tone = "warm"), read = musicWish.copy(tone = readTone))
            savedDesigns().maxBy { it.id.value }.recipe.tokens
        }

        val replyBackground = TokenValue.Color("#0E2A33")
        assertEquals(replyBackground, tokensByReadTone.getValue("warm")["bg"])
        assertEquals(warmColors, tokensByReadTone.getValue(null).filterKeys { it in warmColors })
    }

    @Test
    fun `a bad reply and then a good one gives a saved design`() = runTest {
        engine.queueReplies(badReply)

        assertEquals(CreateDesignResult.Created(DesignId(1)), create())
        assertEquals(2, engine.prompts.size)
        assertEquals(1, savedDesigns().size)
    }

    @Test
    fun `sorting and then creating in real time loads the model once`() = runTest {
        val session = ModelSession(engine, models, backgroundScope + Dispatchers.Default)
        engine.queueReplies(EngineReply.Text("""{"theme":"music"}""", stats = null))

        val result = withContext(Dispatchers.Default) {
            ReadDesignRequest(session, templates)(TEXT)
            createDesignWith(session)(TEXT, musicWish)
        }

        assertIs<CreateDesignResult.Created>(result)
        assertEquals(listOf("load", "reply", "reply"), engine.events)
    }

    @Test
    fun `two bad replies fail with their reason and nothing is stored`() = runTest {
        engine.queueReplies(badReply, badReply)

        assertEquals(CreateDesignResult.Failed(FailureReason.INVALID_OUTPUT), create())
        assertNothingStored()
    }

    @Test
    fun `a chart and a screen have no template and a small model is not asked`() = runTest {
        listOf(ComponentType.CHART, ComponentType.SCREEN).forEach { type ->
            assertEquals(CreateDesignResult.NoTemplate(type), create(DesignWishes(type)))
        }

        assertEquals(emptyList(), engine.events)
        assertNothingStored()
    }

    @Test
    fun `a failed write says that the design is not stored`() = runTest {
        designs.failsWrites = true

        assertEquals(CreateDesignResult.NotStored, create())
        assertNothingStored()
    }

    @Test
    fun `no model fails with its reason and nothing is stored`() = runTest {
        models.readyModels = emptyList()

        assertEquals(CreateDesignResult.Failed(FailureReason.MODEL_MISSING), create())
        assertNothingStored()
    }

    @Test
    fun `a cancel during the reply ends the request without a result and nothing is stored`() = runTest {
        val replyStarted = CompletableDeferred<Unit>()
        val endlessEngine = object : ModelEngine by engine {
            override suspend fun reply(
                prompt: String,
                seed: Int?,
                maxOutputTokens: Int,
                jsonSchema: String?,
            ): EngineReply {
                replyStarted.complete(Unit)
                awaitCancellation()
            }
        }
        val createDesign = createDesignWith(ModelSession(endlessEngine, models, backgroundScope))
        val results = mutableListOf<CreateDesignResult>()
        val request = launch { results += createDesign(TEXT, musicWish) }
        replyStarted.await()

        request.cancelAndJoin()

        assertEquals(emptyList(), results)
        assertNothingStored()
    }

    @Test
    fun `a model that arranges makes a saved design of each type with its request and its wished style`() = runTest {
        useArrangingModel()
        val linesOfTypes = mapOf(
            ComponentType.SCREEN to "title: Low at noon\nring: 40 | of the way\nbutton: Remind me",
            ComponentType.CARD to "title: Low at noon\ntext: The sea is back at six.",
            ComponentType.BUTTON to "button: Ring at low tide",
            ComponentType.INPUT to "input: Name of your beach",
            ComponentType.TOGGLE to "switch: Tide alarm | on",
            ComponentType.NAVIGATION to "nav: 🌊 Tides | 🐚 Finds | ⛵ Boats",
            ComponentType.LIST to "item: 🐚 | Shells | on the sand | 12\nitem: 🦀 | Crabs | in the pools | 3",
            ComponentType.CHART to "bars: 2 4 3 5 1",
            ComponentType.LOADER to "loader: Waiting for the tide",
            ComponentType.DATE_PICKER to "days: June | 14",
            ComponentType.EMPTY_STATE to "art: 🐚\ntitle: No shells yet",
        )
        assertEquals(typesKnownToModels.toSet(), linesOfTypes.keys)

        linesOfTypes.forEach { (type, lines) ->
            if (type == ComponentType.SCREEN) queueReplies("Look: ring")
            queueReplies("name: Low Tide\n$COLORS\n$lines")
            val wishes = DesignWishes(type, "nature", listOf("brutalist"))

            val id = assertIs<CreateDesignResult.Created>(create(wishes), "$type").id

            val recipe = savedDesigns().single { it.id == id }.recipe
            assertEquals(TEXT, designs.userPromptOf(id))
            assertEquals("Low Tide", recipe.title)
            assertEquals(type, recipe.blocks?.type)
            assertEquals(lines.lines(), recipe.blocks?.toLines())
            assertEquals(listOf("nature", "brutalist"), recipe.tags)
            assertEquals(TokenValue.Option("mono"), recipe.tokens["font"])
        }
    }

    @Test
    fun `without a wished tone the colors of the model are made readable and no tone is tagged or learned`() = runTest {
        useArrangingModel()
        queueReplies("name: Low Tide\n$COLORS\nbutton: Ring at low tide")

        create(DesignWishes(ComponentType.BUTTON, theme = "music"))

        val recipe = savedDesigns().single().recipe
        val colors = listOf("bg", "primary", "accent").map { recipe.tokens[it] }
        assertEquals(listOf("#0E2A33", "#2EC4B6", "#FF9F1C").map(TokenValue::Color), colors)
        val text = assertIs<TokenValue.Color>(recipe.tokens["text"]).hex
        listOf("#0E2A33", checkNotNull(colorBehindText(recipe.tokens))).forEach { background ->
            assertTrue(contrastRatio(text, background) >= 4.5, "$text on $background")
        }
        assertEquals(listOf("music", "brutalist"), recipe.tags)
        assertEquals(setOf("music", "brutalist"), tastes.weights().orEmpty().keys.map { it.name }.toSet())
    }

    @Test
    fun `medium colors of the model end with text at 9 on the page and the panel`() = runTest {
        useArrangingModel()
        queueReplies("name: Low Tide\ncolors: #007ACC #2D9288 #FFD700 #FF9F1C #FFFFFF\nbutton: Ring at low tide")

        create(DesignWishes(ComponentType.BUTTON))

        val tokens = savedDesigns().single().recipe.tokens
        val text = assertIs<TokenValue.Color>(tokens["text"]).hex
        val page = assertIs<TokenValue.Color>(tokens["bg"]).hex
        listOf(page, checkNotNull(colorBehindText(tokens))).forEach { background ->
            assertTrue(contrastRatio(text, background) >= 9.0, "$text on $background")
        }
    }

    @Test
    fun `without a wished tone and without colors of the model a planned palette is used and not tagged`() = runTest {
        useArrangingModel()
        queueReplies("name: Low Tide\nbutton: Ring at low tide")

        create(DesignWishes(ComponentType.BUTTON))

        val recipe = savedDesigns().single().recipe
        assertEquals(warmColors, recipe.tokens.filterKeys { it in warmColors })
        assertEquals(listOf("brutalist"), recipe.tags)
    }

    @Test
    fun `a wished tone gives one of its palettes and its tag and the model is not asked for colors`() = runTest {
        useArrangingModel()
        queueReplies("name: Low Tide\n$COLORS\nbutton: Ring at low tide")

        create(DesignWishes(ComponentType.BUTTON, tone = "warm"))

        val recipe = savedDesigns().single().recipe
        assertEquals(warmColors, recipe.tokens.filterKeys { it in warmColors })
        assertEquals(listOf("brutalist", "warm"), recipe.tags)
        assertFalse("colors:" in engine.prompts.single())
    }

    @Test
    fun `a changed theme and a changed type reach the model that arranges`() = runTest {
        useArrangingModel()
        val read = DesignWishes(ComponentType.CARD, theme = "music")
        val button = "name: Low Tide\nbutton: Ring at low tide"
        queueReplies(button, button, button)

        create(read.copy(component = ComponentType.BUTTON), read)
        create(DesignWishes(ComponentType.BUTTON, theme = "travel"), read)
        create(DesignWishes(ComponentType.BUTTON), read)

        val tasks = engine.prompts.map { it.lines().first() }
        val sameTheme = "You are a designer. Design one button: a player for my 'cat'"
        assertEquals(listOf(sameTheme, "$sameTheme, but about travel"), tasks.take(2))
        assertTrue(tasks.last().startsWith("$sameTheme, but about "), tasks.last())
    }

    @Test
    fun `two replies that can't be arranged fail with their reason and nothing is stored`() = runTest {
        useArrangingModel()
        engine.queueReplies(badReply, badReply)

        assertEquals(
            CreateDesignResult.Failed(FailureReason.INVALID_OUTPUT),
            create(DesignWishes(ComponentType.BUTTON)),
        )
        assertEquals(2, engine.prompts.size)
        assertNothingStored()
    }

    @Test
    fun `a typed clock widget is saved with its kind name and request`() = runTest {
        useArrangingModel()
        queueReplies("name: Blush Hour\n$COLORS\nart: 🌸\nlabel: Soft moment")
        val wishes = DesignWishes(ComponentType.WIDGET, widget = WidgetKind.CLOCK)

        val id = assertIs<CreateDesignResult.Created>(create(wishes, text = "a clock widget in pastel pink")).id

        val recipe = savedDesigns().single { it.id == id }.recipe
        assertEquals("a clock widget in pastel pink", designs.userPromptOf(id))
        assertEquals("Blush Hour", recipe.title)
        assertEquals(ComponentType.WIDGET, recipe.blocks?.type)
        assertEquals(WidgetKind.CLOCK, recipe.blocks?.widget)
    }

    @Test
    fun `a changed widget kind reaches the model in the request text`() = runTest {
        useArrangingModel()
        queueReplies("name: Sunny Portal\nlabel: Malibu")
        val read = DesignWishes(ComponentType.WIDGET, widget = WidgetKind.CLOCK)
        val wishes = DesignWishes(ComponentType.WIDGET, widget = WidgetKind.WEATHER)

        assertIs<CreateDesignResult.Created>(create(wishes, read = read, text = "a clock widget in pastel pink"))

        assertEquals(
            "You are a designer. Design one weather widget: a clock widget in pastel pink, but as a weather widget",
            engine.prompts.single().lines().first(),
        )
    }

    @Test
    fun `a widget without a kind and a widget on a small model ask the model for nothing`() = runTest {
        val clock = DesignWishes(ComponentType.WIDGET, widget = WidgetKind.CLOCK)
        assertEquals(CreateDesignResult.NoTemplate(ComponentType.WIDGET), create(clock))

        useArrangingModel()
        assertEquals(CreateDesignResult.NoWidgetKind, create(DesignWishes(ComponentType.WIDGET)))
        assertEquals(emptyList(), engine.events)
        assertNothingStored()
    }

    @Test
    fun `a tone with a named color asks the model for colors and keeps the tone in the tags`() = runTest {
        useArrangingModel()
        queueReplies("name: Blush Hour\n$COLORS\nart: 🌸\nlabel: Soft moment")
        val wishes = DesignWishes(ComponentType.WIDGET, tone = "warm", widget = WidgetKind.CLOCK)

        create(wishes, read = wishes, text = "a clock widget in warm pink")

        val recipe = savedDesigns().single().recipe
        assertTrue("colors:" in engine.prompts.single())
        assertEquals(TokenValue.Color("#0E2A33"), recipe.tokens["bg"])
        assertEquals(listOf("brutalist", "warm"), recipe.tags)
    }

    @Test
    fun `a tone picked in the tile or without a named color uses a palette of the tone`() = runTest {
        useArrangingModel()
        val reply = "name: Blush Hour\n$COLORS\nart: 🌸\nlabel: Soft moment"
        queueReplies(reply, reply)
        val pickedTone = DesignWishes(ComponentType.WIDGET, tone = "warm", widget = WidgetKind.CLOCK)

        create(pickedTone, read = pickedTone.copy(tone = null), text = "a clock widget in pastel pink")
        create(pickedTone, read = pickedTone, text = "a clock widget for Fred")

        assertTrue(engine.prompts.none { "colors:" in it })
        savedDesigns().forEach { design ->
            assertEquals(warmColors, design.recipe.tokens.filterKeys { it in warmColors })
        }
    }

    private fun useArrangingModel() {
        models = FakeModelRepository(listOf(arrangingModel), allModels = listOf(arrangingModel))
    }

    private fun queueReplies(vararg replies: String) =
        engine.queueReplies(*replies.map { EngineReply.Text(it, stats = null) }.toTypedArray())

    private suspend fun TestScope.create(
        wishes: DesignWishes = musicWish,
        read: DesignWishes = wishes,
        text: String = TEXT,
    ): CreateDesignResult = createDesignWith(
        ModelSession(engine, models, backgroundScope),
    )(text, wishes, read, Random(1))

    private fun createDesignWith(session: ModelSession, templates: TemplateRepository = this.templates) = CreateDesign(
        templates,
        ReadTastes(tastes, FakeTasteSettingsRepository()),
        GenerateRecipe(session),
        ArrangeDesign(session, templates),
        models,
        RateDesign(designs, FakeCollectionRepository(), templates, tastes),
    )

    private suspend fun savedDesigns(): List<Design> = designs.observeSavedDesigns().first()

    private suspend fun assertNothingStored() {
        assertEquals(emptyList(), savedDesigns())
        assertEquals(emptyMap(), tastes.weights())
    }
}
