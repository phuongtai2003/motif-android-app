package dev.taiphuong.motif.feature.settings.impl

import dev.taiphuong.motif.core.testing.FakeModelEngine
import dev.taiphuong.motif.core.testing.FakeModelRepository
import dev.taiphuong.motif.core.testing.MainDispatcherRule
import dev.taiphuong.motif.core.testing.largeModel
import dev.taiphuong.motif.core.testing.smallModel
import dev.taiphuong.motif.domain.generation.ModelItem
import dev.taiphuong.motif.domain.generation.ModelPickResult
import dev.taiphuong.motif.domain.generation.ModelState
import dev.taiphuong.motif.domain.generation.usecase.DeleteModel
import dev.taiphuong.motif.domain.generation.usecase.PickModel
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class AiModelsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    private val repository = FakeModelRepository(readyModels = listOf(smallModel, largeModel))
    private val engine = FakeModelEngine()

    private fun viewModel() =
        AiModelsViewModel(repository, PickModel(repository, engine), DeleteModel(repository, engine))

    private fun TestScope.loadedViewModel() = viewModel().also { runCurrent() }

    private fun TestScope.send(viewModel: AiModelsViewModel, action: AiModelsAction) {
        viewModel.onAction(action)
        runCurrent()
    }

    @Test
    fun `before the first list arrives the state is loading`() = runTest {
        val viewModel = viewModel()

        assertEquals(AiModelsUiState(isLoading = true, models = emptyList()), viewModel.state.value)
    }

    @Test
    fun `the models show in the order of the list`() = runTest {
        repository.show(largeModel, ModelState.NotInstalled())

        val viewModel = loadedViewModel()

        val expected = listOf(
            ModelItem(smallModel, ModelState.Ready, isPicked = true),
            ModelItem(largeModel, ModelState.NotInstalled(), isPicked = false),
        )
        assertEquals(AiModelsUiState(isLoading = false, models = expected), viewModel.state.value)
    }

    @Test
    fun `Download asks for one download of this model`() = runTest {
        val viewModel = loadedViewModel()

        send(viewModel, AiModelsAction.Download(largeModel.id))

        assertEquals(listOf(largeModel.id), repository.requestedDownloads)
    }

    @Test
    fun `Stop asks the repository to stop this model`() = runTest {
        val viewModel = loadedViewModel()

        send(viewModel, AiModelsAction.Stop(largeModel.id))

        assertEquals(listOf(largeModel.id), repository.requestedStops)
    }

    @Test
    fun `Use picks a ready model and closes the engine`() = runTest {
        val viewModel = loadedViewModel()

        send(viewModel, AiModelsAction.Use(largeModel.id))

        assertEquals(largeModel, viewModel.state.value.models.single { it.isPicked }.info)
        assertEquals(listOf("close"), engine.events)
    }

    @Test
    fun `a pick that cannot be saved shows the failure`() = runTest {
        repository.pickResult = ModelPickResult.NotSaved
        val viewModel = loadedViewModel()

        send(viewModel, AiModelsAction.Use(largeModel.id))

        assertTrue(viewModel.state.value.showsPickFailure)
    }

    @Test
    fun `a dismissed pick failure no longer shows`() = runTest {
        repository.pickResult = ModelPickResult.NotSaved
        val viewModel = loadedViewModel()
        send(viewModel, AiModelsAction.Use(largeModel.id))

        send(viewModel, AiModelsAction.DismissPickFailure)

        assertFalse(viewModel.state.value.showsPickFailure)
    }

    @Test
    fun `Delete asks first and deletes nothing`() = runTest {
        val viewModel = loadedViewModel()

        send(viewModel, AiModelsAction.AskToDelete(largeModel.id))

        assertEquals(largeModel, viewModel.state.value.deleteQuestion)
        assertEquals(emptyList(), repository.requestedDeletes)
    }

    @Test
    fun `a cancelled delete closes the question and deletes nothing`() = runTest {
        val viewModel = loadedViewModel()
        send(viewModel, AiModelsAction.AskToDelete(largeModel.id))

        send(viewModel, AiModelsAction.DismissDelete)

        assertNull(viewModel.state.value.deleteQuestion)
        assertEquals(emptyList(), repository.requestedDeletes)
    }

    @Test
    fun `a confirmed delete of the picked model closes the engine and deletes the model`() = runTest {
        val viewModel = loadedViewModel()
        send(viewModel, AiModelsAction.AskToDelete(smallModel.id))

        send(viewModel, AiModelsAction.ConfirmDelete)

        assertNull(viewModel.state.value.deleteQuestion)
        assertEquals(listOf("close"), engine.events)
        assertEquals(listOf(smallModel.id), repository.requestedDeletes)
    }

    @Test
    fun `a download that already runs when the screen opens shows with its saved bytes`() = runTest {
        val running = ModelState.Downloading(savedBytes = 1_900_000_000)
        repository.show(largeModel, running)

        val viewModel = loadedViewModel()

        assertEquals(running, viewModel.state.value.models.single { it.info == largeModel }.state)
    }
}
