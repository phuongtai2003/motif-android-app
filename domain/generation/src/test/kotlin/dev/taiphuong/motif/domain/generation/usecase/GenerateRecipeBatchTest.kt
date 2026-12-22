package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.core.testing.FakeModelEngine
import dev.taiphuong.motif.core.testing.SHORT_RECIPE_JSON
import dev.taiphuong.motif.domain.generation.EngineReply
import dev.taiphuong.motif.domain.generation.FailureReason
import dev.taiphuong.motif.domain.generation.GenerationResult
import dev.taiphuong.motif.domain.generation.benchmarkCases
import dev.taiphuong.motif.domain.generation.musicCard03
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class GenerateRecipeBatchTest {
    private val engine = FakeModelEngine()

    private suspend fun generate() = GenerateRecipeBatch(engine)(benchmarkCases.take(3), musicCard03, seed = 1)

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
