package dev.taiphuong.motif.feature.practice.impl

import androidx.lifecycle.SavedStateHandle
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fake.practice.FakeGuessRepository
import dev.taiphuong.motif.core.testing.fixture.arrangingModel
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.ModelEngine
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.practice.usecase.CheckGuess
import dev.taiphuong.motif.domain.practice.usecase.FindPracticeDesign
import dev.taiphuong.motif.domain.practice.usecase.PickPracticeDesign
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withContext

private const val GUESS = "A card with a round button"

private class GatedEngine(private val engine: FakeModelEngine) : ModelEngine by engine {
    val firstReply = CompletableDeferred<Unit>()

    override suspend fun reply(prompt: String, seed: Int?, maxOutputTokens: Int, jsonSchema: String?): EngineReply {
        val reply = engine.reply(prompt, seed, maxOutputTokens, jsonSchema)
        withContext(NonCancellable) { firstReply.await() }
        return reply
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class PracticeViewModelTest {
    private val designs = FakeDesignRepository(List(2) { sampleDesign(it + 1L, "Design ${it + 1}") })
    private val guesses = FakeGuessRepository()
    private val engine = GatedEngine(FakeModelEngine())
    private val savedState = SavedStateHandle()
    private var models = FakeModelRepository(readyModels = emptyList())

    @BeforeTest
    fun replaceMainDispatcher() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun `Check shows what the guess named and Next design shows another one without text`() = runTest {
        val viewModel = newViewModel()
        val first = viewModel.typeGuess()

        viewModel.onIntent(PracticeIntent.Check)
        val result = viewModel.state.first { it.checked != null }

        assertEquals(GUESS, result.text)
        assertEquals(first, result.design?.id)
        assertTrue(assertNotNull(result.checked).result.found.isNotEmpty())
        assertNull(result.checked.past)
        assertEquals(listOf(first), guesses.guesses.map { it.design })

        viewModel.onIntent(PracticeIntent.ShowAnotherDesign)
        val next = viewModel.state.first { it.design?.id != first }

        assertEquals(PracticeUiState(next.design, isLoading = false), next)
    }

    @Test
    fun `Check needs one letter and the text has at most 300 characters`() = runTest {
        val viewModel = newViewModel()
        viewModel.awaitDesign()

        val canCheckByText = listOf("", " 12, ", "a", "ơ", "a".repeat(301)).map { text ->
            viewModel.onIntent(PracticeIntent.ChangeText(text))
            viewModel.state.value.canCheck
        }

        assertEquals(listOf(false, false, true, true, true), canCheckByText)
        assertEquals("a".repeat(300), viewModel.state.value.text)
    }

    @Test
    fun `Another design stops a running check and its late reply shows nowhere`() = runTest {
        models = FakeModelRepository(listOf(arrangingModel), allModels = listOf(arrangingModel))
        val viewModel = newViewModel()
        val first = viewModel.typeGuess()
        viewModel.onIntent(PracticeIntent.Check)
        viewModel.state.first { it.check?.isReadByModel == true }
        viewModel.onIntent(PracticeIntent.ChangeText("too late"))
        assertEquals(GUESS, viewModel.state.value.text)

        viewModel.onIntent(PracticeIntent.ShowAnotherDesign)
        assertNull(viewModel.state.value.check)
        val second = assertNotNull(viewModel.state.first { it.design?.id != first }.design).id
        engine.firstReply.complete(Unit)
        viewModel.typeGuess()
        viewModel.onIntent(PracticeIntent.Check)
        val result = viewModel.state.first { it.checked != null }

        assertEquals(second, result.design?.id)
        assertEquals(listOf(second), guesses.guesses.map { it.design })
    }

    @Test
    fun `a guess that can't be saved shows its result without an average and says so`() = runTest {
        guesses.failsWrites = true
        val viewModel = newViewModel()
        viewModel.typeGuess()

        viewModel.onIntent(PracticeIntent.Check)

        assertEquals(PracticeEffect.GuessNotStored, viewModel.effects.first())
        assertNull(assertNotNull(viewModel.state.value.checked).past)
    }

    @Test
    fun `the prompt opens only after Check`() = runTest {
        val viewModel = newViewModel()
        val design = viewModel.typeGuess()
        viewModel.onIntent(PracticeIntent.ShowPrompt)
        viewModel.onIntent(PracticeIntent.Check)
        viewModel.state.first { it.checked != null }
        guesses.failsWrites = true

        viewModel.onIntent(PracticeIntent.ShowPrompt)
        assertEquals(PracticeEffect.ShowPrompt(design), viewModel.effects.first())

        viewModel.onIntent(PracticeIntent.ShowAnotherDesign)
        viewModel.state.first { it.design?.id != design }
        viewModel.typeGuess()
        viewModel.onIntent(PracticeIntent.ShowPrompt)
        viewModel.onIntent(PracticeIntent.Check)
        assertEquals(PracticeEffect.GuessNotStored, viewModel.effects.first())
    }

    @Test
    fun `without designs it waits and shows the first one of Feed by itself`() = runTest {
        designs.setDesigns(emptyList())
        val viewModel = newViewModel()
        val empty = viewModel.state.first { !it.isLoading }
        assertNull(empty.design)

        designs.setDesigns(listOf(sampleDesign(7, "First")))

        assertEquals(DesignId(7), viewModel.awaitDesign())
    }

    @Test
    fun `a new ViewModel with the saved state has the same design and text`() = runTest {
        designs.setDesigns(List(40) { sampleDesign(it + 1L, "Design ${it + 1}") })
        val design = newViewModel().typeGuess()

        val restored = newViewModel()

        assertEquals(design, restored.awaitDesign())
        assertEquals(GUESS, restored.state.value.text)
    }

    @Test
    fun `after Check neither the text nor the design is saved`() = runTest {
        val viewModel = newViewModel()
        viewModel.typeGuess()
        viewModel.onIntent(PracticeIntent.Check)
        viewModel.state.first { it.checked != null }

        assertFalse(savedState.keys().any { key -> savedState.get<Any>(key) !in listOf(null, "") })
    }

    @Test
    fun `a saved design that is gone or hidden or can't be drawn gives way to another one without the text`() =
        runTest {
            val good = sampleDesign(9, "Good")
            val unknown = good.copy(id = DesignId(1), recipe = good.recipe.copy(template = "gone_01"))
            val hidden = FakeDesignRepository(listOf(sampleDesign(1, "Hidden"), good)).apply { hide(DesignId(1)) }
            val repositories = listOf(
                FakeDesignRepository(listOf(good)),
                hidden,
                FakeDesignRepository(listOf(unknown, good)),
            )

            repositories.forEach { repository ->
                val saved = SavedStateHandle(mapOf("design" to 1L, "text" to GUESS))
                val viewModel = newViewModel(repository, saved)

                assertEquals(good.id, viewModel.awaitDesign())
                assertEquals("", viewModel.state.value.text)
            }
        }

    private suspend fun PracticeViewModel.awaitDesign(): DesignId =
        assertNotNull(state.first { it.design != null && !it.isLoading }.design).id

    private suspend fun PracticeViewModel.typeGuess(): DesignId {
        val design = awaitDesign()
        onIntent(PracticeIntent.ChangeText(GUESS))
        return design
    }

    private fun TestScope.newViewModel(
        designs: FakeDesignRepository = this@PracticeViewModelTest.designs,
        savedState: SavedStateHandle = this@PracticeViewModelTest.savedState,
    ): PracticeViewModel {
        val templates = FakeTemplateRepository()
        return PracticeViewModel(
            savedState,
            designs,
            models,
            FindPracticeDesign(designs, templates),
            PickPracticeDesign(designs, templates, guesses),
            CheckGuess(ModelSession(engine, models, backgroundScope), models, templates, guesses),
        )
    }
}
