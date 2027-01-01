package dev.taiphuong.motif.domain.practice.usecase

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fake.practice.FakeGuessRepository
import dev.taiphuong.motif.core.testing.fixture.arrangingModel
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.domain.design.prompt.DetailKind
import dev.taiphuong.motif.domain.design.prompt.DetailKind.CORNERS
import dev.taiphuong.motif.domain.design.prompt.DetailKind.FONT
import dev.taiphuong.motif.domain.design.prompt.DetailKind.MAIN_COLOR
import dev.taiphuong.motif.domain.design.prompt.DetailKind.TYPE
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ModelEngine
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.practice.model.CheckedGuess
import dev.taiphuong.motif.domain.practice.model.PastGuess
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest

private const val GUESS = "a card with teal and bo tròn"

class CheckGuessTest {
    private val engine = FakeModelEngine()
    private val arranging = FakeModelRepository(listOf(arrangingModel), allModels = listOf(arrangingModel))
    private val guesses = FakeGuessRepository()
    private val design = sampleDesign(id = 4, title = "Tidal Glass")

    @Test
    fun `without a model that arranges the phrases read the guess and no model is asked`() = runTest {
        listOf(FakeModelRepository(readyModels = emptyList()), FakeModelRepository()).forEach { models ->
            assertEquals(listOf(TYPE, MAIN_COLOR), check(models = models).foundKinds())
        }

        assertEquals(emptyList(), engine.events)
    }

    @Test
    fun `a failed model and a reply of nonsense give the result of the phrases`() = runTest {
        engine.queueReplies(
            EngineReply.Failed(FailureReason.OUT_OF_MEMORY, "no memory"),
            EngineReply.Text("I like this page = nonsense: a lot", stats = null),
        )

        repeat(2) { assertEquals(listOf(TYPE, MAIN_COLOR), check().foundKinds()) }

        assertEquals(2, engine.prompts.size)
    }

    @Test
    fun `a model adds what the phrases missed and takes nothing away`() = runTest {
        engine.queueReplies(EngineReply.Text("type: not said\nshape: bo tròn = round corners", stats = null))

        val checked = check()

        assertEquals(listOf(TYPE, MAIN_COLOR, CORNERS), checked.foundKinds())
        assertEquals(10, checked.result.found.size + checked.result.missed.size)
        assertFalse(checked.result.missed.any { it in checked.result.found })
    }

    @Test
    fun `the first guess is stored without an average and the second one has it`() = runTest {
        val first = check(guess = "nothing")
        assertTrue(first.isStored)
        assertNull(first.past)

        val second = check()

        assertEquals(10, assertNotNull(second.past).averagePercent)
        assertEquals(listOf(0, 2), guesses.guesses.map { it.found })
        assertEquals(setOf(design.id), guesses.guessedDesigns())
    }

    @Test
    fun `of twelve guesses only the last ten count`() = runTest {
        val good = PastGuess(DesignId(1), found = 10, total = 10, emptySet())
        val bad = PastGuess(DesignId(2), found = 0, total = 10, setOf(FONT))
        val repository = FakeGuessRepository(List(2) { good } + List(9) { bad })

        val checked = check(guesses = repository)

        assertEquals(2, checked.past?.averagePercent)
        assertEquals(12, repository.guesses.size)
    }

    @Test
    fun `a guess that can't be stored and guesses that can't be read leave only the result`() = runTest {
        check()
        guesses.failsReads = true
        val unread = check()
        assertTrue(unread.isStored)
        assertNull(unread.past)

        guesses.failsReads = false
        guesses.failsWrites = true
        val notStored = check()
        assertFalse(notStored.isStored)
        assertNull(notStored.past)
        assertEquals(unread.result, notStored.result)
    }

    @Test
    fun `a check that is cancelled while the model reads stores nothing`() = runTest {
        val hasAsked = CompletableDeferred<Unit>()
        val waitingEngine = object : ModelEngine by engine {
            override suspend fun reply(
                prompt: String,
                seed: Int?,
                maxOutputTokens: Int,
                jsonSchema: String?,
            ): EngineReply {
                hasAsked.complete(Unit)
                awaitCancellation()
            }
        }
        val job = launch { check(engine = waitingEngine) }
        hasAsked.await()

        job.cancelAndJoin()

        assertTrue(job.isCancelled)
        assertEquals(emptyList(), guesses.guesses)
    }

    private fun CheckedGuess.foundKinds(): List<DetailKind> = result.found.map { it.kind }

    private suspend fun TestScope.check(
        guess: String = GUESS,
        models: FakeModelRepository = arranging,
        guesses: FakeGuessRepository = this@CheckGuessTest.guesses,
        engine: ModelEngine = this@CheckGuessTest.engine,
    ): CheckedGuess {
        val session = ModelSession(engine, models, backgroundScope)
        return CheckGuess(session, models, FakeTemplateRepository(), guesses)(guess, design)
    }
}
