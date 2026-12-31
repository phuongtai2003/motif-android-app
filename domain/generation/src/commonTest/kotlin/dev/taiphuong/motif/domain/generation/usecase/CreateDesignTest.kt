package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fake.FakeCollectionRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.samplePresets
import dev.taiphuong.motif.core.testing.fixture.sampler01
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.DesignWishes
import dev.taiphuong.motif.domain.design.model.StylePreset
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.design.rule.blendColors
import dev.taiphuong.motif.domain.design.rule.colorBehindText
import dev.taiphuong.motif.domain.design.rule.contrastRatio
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

class CreateDesignTest {
    private val engine = FakeModelEngine()
    private val models = FakeModelRepository()
    private val designs = FakeDesignRepository()
    private val tastes = FakeTasteRepository()
    private val templates = FakeTemplateRepository(listOf(musicCard03, sampler01, ctaButton01))
    private val musicWish = DesignWishes(theme = "music")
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

        val warm = samplePresets.tones.single().palettes.single().colors
        val replyBackground = TokenValue.Color("#0E2A33")
        assertEquals(replyBackground, tokensByReadTone.getValue("warm")["bg"])
        assertEquals(warm, tokensByReadTone.getValue(null).filterKeys { it in warm })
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
    fun `a chart has no template and the model is not asked`() = runTest {
        val result = create(DesignWishes(ComponentType.CHART))

        assertEquals(CreateDesignResult.NoTemplate(ComponentType.CHART), result)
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

    private suspend fun TestScope.create(
        wishes: DesignWishes = musicWish,
        read: DesignWishes = wishes,
    ): CreateDesignResult = createDesignWith(
        ModelSession(engine, models, backgroundScope),
    )(TEXT, wishes, read, Random(1))

    private fun createDesignWith(session: ModelSession, templates: TemplateRepository = this.templates) = CreateDesign(
        templates,
        ReadTastes(tastes, FakeTasteSettingsRepository()),
        GenerateRecipe(session),
        RateDesign(designs, FakeCollectionRepository(), templates, tastes),
    )

    private suspend fun savedDesigns(): List<Design> = designs.observeSavedDesigns().first()

    private suspend fun assertNothingStored() {
        assertEquals(emptyList(), savedDesigns())
        assertEquals(emptyMap(), tastes.weights())
    }
}
