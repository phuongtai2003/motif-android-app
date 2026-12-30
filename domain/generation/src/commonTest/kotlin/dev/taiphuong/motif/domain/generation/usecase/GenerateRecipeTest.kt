package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.SHORT_RECIPE_JSON
import dev.taiphuong.motif.core.testing.fake.VALID_RECIPE_JSON
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.EngineSettings
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.engine.ReplyFormat
import dev.taiphuong.motif.domain.generation.engine.ReplyStats
import dev.taiphuong.motif.domain.generation.model.GenerationResult
import dev.taiphuong.motif.domain.generation.model.benchmarkCases
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest

class GenerateRecipeTest {
    private val engine = FakeModelEngine()
    private val models = FakeModelRepository()
    private val templates = listOf(musicCard03)
    private val request = benchmarkCases.first()

    private suspend fun TestScope.generate(settings: EngineSettings = EngineSettings(ReplyFormat.FULL)) =
        GenerateRecipe(ModelSession(engine, models, backgroundScope))(request, templates, seed = 7, settings)

    @Test
    fun `a valid first reply gives a recipe without a retry`() = runTest {
        val stats = ReplyStats(outputTokens = 80, tokensPerSecond = 40.0, firstTokenMillis = 300)
        engine.queueReplies(EngineReply.Text(VALID_RECIPE_JSON, stats))

        val result = assertIs<GenerationResult.Success>(generate())

        assertEquals("Tidal Glass", result.recipe.title)
        assertFalse(result.usedRetry)
        assertEquals(stats, result.lastStats)
        assertEquals<List<Int?>>(listOf(7), engine.seeds)
    }

    @Test
    fun `a reply that can't be parsed is retried with its error and a valid retry succeeds`() = runTest {
        engine.queueReplies(EngineReply.Text("Sure! Here you go:", null), EngineReply.Text(VALID_RECIPE_JSON, null))

        val result = assertIs<GenerationResult.Success>(generate())

        assertTrue(result.usedRetry)
        assertEquals(2, engine.prompts.size)
        assertTrue(engine.prompts[1].startsWith(engine.prompts[0]))
        assertTrue("The reply has no JSON object." in engine.prompts[1])
    }

    @Test
    fun `another template id is retried with that error`() = runTest {
        engine.queueReplies(EngineReply.Text(VALID_RECIPE_JSON.replace("music_card_03", "music_card_07"), null))

        generate()

        assertTrue("Unknown template \"music_card_07\"" in engine.prompts[1])
    }

    @Test
    fun `two bad replies give an invalid output failure and the engine is not asked a third time`() = runTest {
        engine.queueReplies(EngineReply.Text("nope", null), EngineReply.Text("{\"template\": ", null))

        val result = assertIs<GenerationResult.Failure>(generate())

        assertEquals(FailureReason.INVALID_OUTPUT, result.reason)
        assertTrue(result.usedRetry)
        assertEquals("{\"template\": ", result.lastReply)
        assertTrue("cut off" in result.detail)
        assertEquals(2, engine.prompts.size)
    }

    @Test
    fun `a problem that the caller finds is told to the model in the second prompt`() = runTest {
        engine.queueReplies(EngineReply.Text(SHORT_RECIPE_JSON, null))
        var replies = 0

        val result = GenerateRecipe(ModelSession(engine, models, backgroundScope))(
            request,
            templates,
            seed = 7,
            EngineSettings(ReplyFormat.SHORT),
        ) { if (++replies == 1) "The name is taken." else null }

        assertTrue(assertIs<GenerationResult.Success>(result).usedRetry)
        assertTrue("The name is taken." in engine.prompts[1])
    }

    @Test
    fun `a problem that stays after the retry is an invalid output failure with the problem`() = runTest {
        val result = GenerateRecipe(ModelSession(engine, models, backgroundScope))(
            request,
            templates,
            seed = 7,
            EngineSettings(ReplyFormat.SHORT),
        ) { "The name is taken." }

        val failure = assertIs<GenerationResult.Failure>(result)
        assertEquals(FailureReason.INVALID_OUTPUT, failure.reason)
        assertEquals("The name is taken.", failure.detail)
        assertEquals(2, engine.prompts.size)
    }

    @Test
    fun `an engine failure is not retried`() = runTest {
        engine.queueReplies(EngineReply.Failed(FailureReason.OUT_OF_MEMORY, "no memory"))

        val result = assertIs<GenerationResult.Failure>(generate())

        assertEquals(FailureReason.OUT_OF_MEMORY, result.reason)
        assertEquals(1, engine.prompts.size)
    }

    @Test
    fun `the first request and its retry use the settings of the caller`() = runTest {
        val settings = EngineSettings(ReplyFormat.FULL, multiTokenPrediction = true)
        engine.queueReplies(EngineReply.Text("bad", null))

        generate(settings)

        assertEquals(2, engine.prompts.size)
        assertEquals(listOf(settings), engine.loadedSettings)
    }

    @Test
    fun `no ready model is a failure without a retry`() = runTest {
        models.readyModels = emptyList()

        val result = assertIs<GenerationResult.Failure>(generate())

        assertEquals(FailureReason.MODEL_MISSING, result.reason)
        assertFalse(result.usedRetry)
        assertTrue(engine.events.isEmpty())
    }

    @Test
    fun `a short reply gives a recipe for the only template and a bad one is retried`() = runTest {
        engine.queueReplies(EngineReply.Text("nope", null), EngineReply.Text(SHORT_RECIPE_JSON, null))

        val result = assertIs<GenerationResult.Success>(generate(EngineSettings(ReplyFormat.SHORT)))

        assertEquals("music_card_03", result.recipe.template)
        assertEquals("Tidal Glass", result.recipe.title)
        assertTrue(result.usedRetry)
        assertTrue(engine.prompts.all { "minified JSON" in it })
        engine.schemas.forEach { assertNull(it) }
    }

    @Test
    fun `with JSON format on every request carries the schema`() = runTest {
        engine.queueReplies(EngineReply.Text("bad", null))

        generate(EngineSettings(ReplyFormat.JSON_SCHEMA))

        assertEquals(2, engine.schemas.size)
        engine.schemas.forEach { schema ->
            assertNotNull(schema)
            assertTrue("music_card_03" in schema)
        }
    }

    @Test
    fun `with JSON format off no request carries a schema`() = runTest {
        engine.queueReplies(EngineReply.Text("bad", null))

        generate(EngineSettings(ReplyFormat.FULL))

        engine.schemas.forEach { assertNull(it) }
    }
}
