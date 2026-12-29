package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.SHORT_RECIPE_JSON
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.EngineSettings
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.engine.ReplyFormat
import dev.taiphuong.motif.domain.generation.model.GenerationResult
import dev.taiphuong.motif.domain.generation.model.benchmarkCases
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest

class GenerateRecipeBatchTest {
    private val engine = FakeModelEngine()

    private fun TestScope.generateRecipeBatch() =
        GenerateRecipeBatch(ModelSession(engine, FakeModelRepository(), backgroundScope))

    private suspend fun TestScope.generate() = generateRecipeBatch()(benchmarkCases.take(3), musicCard03, seed = 1)

    @Test
    fun `a batch uses the settings for short batches`() = runTest {
        generate()

        assertEquals(listOf(EngineSettings(ReplyFormat.SHORT_BATCH)), engine.loadedSettings)
    }

    @Test
    fun `a batch uses the settings of the caller`() = runTest {
        val settings = EngineSettings(ReplyFormat.SHORT_BATCH, multiTokenPrediction = true)

        generateRecipeBatch()(benchmarkCases.take(3), musicCard03, seed = 1, settings)

        assertEquals(listOf(settings), engine.loadedSettings)
    }

    @Test
    fun `a recipe that is missing from the reply fails alone`() = runTest {
        engine.queueReplies(EngineReply.Text("$SHORT_RECIPE_JSON\n$SHORT_RECIPE_JSON", null))

        val results = generate()

        assertEquals(1, engine.prompts.size)
        assertIs<GenerationResult.Success>(results[0])
        assertIs<GenerationResult.Success>(results[1])
        assertEquals("The reply has no recipe for request 3.", assertIs<GenerationResult.Failure>(results[2]).detail)
    }

    @Test
    fun `an engine failure fails every request`() = runTest {
        engine.queueReplies(EngineReply.Failed(FailureReason.OUT_OF_MEMORY, "no memory"))

        val results = generate()

        assertEquals(3, results.size)
        assertTrue(results.all { it is GenerationResult.Failure && it.reason == FailureReason.OUT_OF_MEMORY })
    }
}
