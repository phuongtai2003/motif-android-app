package dev.taiphuong.motif.feature.settings.impl.aimodels

import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fixture.largeModel
import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.core.testing.fixture.tinyModel
import dev.taiphuong.motif.domain.generation.engine.EngineSettings
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.repository.ModelItem
import dev.taiphuong.motif.domain.generation.repository.ModelPickResult
import dev.taiphuong.motif.domain.generation.repository.ModelState
import dev.taiphuong.motif.domain.generation.usecase.DeleteModel
import dev.taiphuong.motif.domain.generation.usecase.DownloadModel
import dev.taiphuong.motif.domain.generation.usecase.PickModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class AiModelsViewModelTest {
    @BeforeTest
    fun replaceMainDispatcher() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    private var repository = FakeModelRepository(readyModels = listOf(smallModel, largeModel))
    private val engine = FakeModelEngine()

    private fun TestScope.modelSession() = ModelSession(engine, repository, backgroundScope)

    private fun TestScope.viewModel(session: ModelSession = modelSession()) = AiModelsViewModel(
        modelRepository = repository,
        downloadModel = DownloadModel(repository),
        pickModel = PickModel(repository, session),
        deleteModel = DeleteModel(repository, session),
    )

    private fun TestScope.loadedViewModel(session: ModelSession = modelSession()) =
        viewModel(session).also { runCurrent() }

    private fun threeModels(phoneMemoryGb: Int) = FakeModelRepository(
        memoryGb = phoneMemoryGb,
        allModels = listOf(smallModel, largeModel, tinyModel),
    )

    private fun TestScope.effectsOf(viewModel: AiModelsViewModel): List<AiModelsEffect> {
        val effects = mutableListOf<AiModelsEffect>()
        viewModel.viewModelScope.launch { viewModel.effects.toList(effects) }
        runCurrent()
        return effects
    }

    private fun AiModelsViewModel.shownModels() = state.value.models.map { it.info }

    private fun TestScope.viewModelWithMemoryQuestion(): AiModelsViewModel {
        repository.memoryGb = 8
        repository.show(largeModel, ModelState.NotInstalled())
        return loadedViewModel().also { send(it, AiModelsIntent.Download(largeModel.id)) }
    }

    private fun TestScope.assertDownloadStartsWithoutQuestion(phoneMemoryGb: Int, state: ModelState) {
        repository.memoryGb = phoneMemoryGb
        repository.show(largeModel, state)
        val viewModel = loadedViewModel()

        send(viewModel, AiModelsIntent.Download(largeModel.id))

        assertNull(viewModel.state.value.memoryQuestion)
        assertEquals(listOf(largeModel.id), repository.requestedDownloads)
    }

    private fun TestScope.send(viewModel: AiModelsViewModel, intent: AiModelsIntent) {
        viewModel.onIntent(intent)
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
            ModelItem(smallModel, ModelState.Ready, isPicked = true, isRecommended = true),
            ModelItem(largeModel, ModelState.NotInstalled(), isPicked = false),
        )
        assertEquals(AiModelsUiState(isLoading = false, models = expected), viewModel.state.value)
    }

    @Test
    fun `the recommended model shows first and the others keep the order of the list`() = runTest {
        repository = threeModels(phoneMemoryGb = 4)

        val viewModel = loadedViewModel()

        assertEquals(listOf(tinyModel, smallModel, largeModel), viewModel.shownModels())
    }

    @Test
    fun `without a recommended model the models keep the order of the list`() = runTest {
        repository = threeModels(phoneMemoryGb = 3)

        val viewModel = loadedViewModel()

        assertEquals(listOf(smallModel, largeModel, tinyModel), viewModel.shownModels())
    }

    @Test
    fun `Download asks for one download of this model`() = runTest {
        val viewModel = loadedViewModel()

        send(viewModel, AiModelsIntent.Download(largeModel.id))

        assertEquals(listOf(largeModel.id), repository.requestedDownloads)
    }

    @Test
    fun `a download that starts answers the model choice`() = runTest {
        val viewModel = loadedViewModel()

        send(viewModel, AiModelsIntent.Download(largeModel.id))

        assertTrue(repository.isModelChoiceAnswered.first())
    }

    @Test
    fun `a dismissed memory warning leaves the model choice open`() = runTest {
        val viewModel = viewModelWithMemoryQuestion()

        send(viewModel, AiModelsIntent.DismissMemoryWarning)

        assertFalse(repository.isModelChoiceAnswered.first())
    }

    @Test
    fun `Stop asks the repository to stop this model`() = runTest {
        val viewModel = loadedViewModel()

        send(viewModel, AiModelsIntent.Stop(largeModel.id))

        assertEquals(listOf(largeModel.id), repository.requestedStops)
    }

    @Test
    fun `Use picks a ready model and closes the engine`() = runTest {
        val session = modelSession()
        session.load(EngineSettings())
        val viewModel = loadedViewModel(session)

        send(viewModel, AiModelsIntent.Use(largeModel.id))

        assertEquals(largeModel, viewModel.state.value.models.single { it.isPicked }.info)
        assertEquals(listOf("load", "close"), engine.events)
    }

    @Test
    fun `a pick that cannot be saved shows the failure`() = runTest {
        repository.pickResult = ModelPickResult.NotSaved
        val viewModel = loadedViewModel()
        val effects = effectsOf(viewModel)
        val stateBefore = viewModel.state.value

        send(viewModel, AiModelsIntent.Use(largeModel.id))

        assertEquals(listOf<AiModelsEffect>(AiModelsEffect.ShowPickFailure), effects)
        assertEquals(stateBefore, viewModel.state.value)
    }

    @Test
    fun `a failure that was shown is not sent again`() = runTest {
        repository.pickResult = ModelPickResult.NotSaved
        val viewModel = loadedViewModel()
        send(viewModel, AiModelsIntent.Use(largeModel.id))
        viewModel.effects.first()

        val effects = effectsOf(viewModel)

        assertEquals(emptyList(), effects)
    }

    @Test
    fun `Back asks to go back`() = runTest {
        val viewModel = loadedViewModel()
        val effects = effectsOf(viewModel)

        send(viewModel, AiModelsIntent.GoBack)

        assertEquals(listOf<AiModelsEffect>(AiModelsEffect.GoBack), effects)
    }

    @Test
    fun `a model that asks for more memory than the phone has asks first`() = runTest {
        val viewModel = viewModelWithMemoryQuestion()

        assertEquals(MemoryQuestion(largeModel, phoneMemoryGb = 8), viewModel.state.value.memoryQuestion)
        assertEquals(emptyList(), repository.requestedDownloads)
    }

    @Test
    fun `a confirmed memory warning starts the download`() = runTest {
        val viewModel = viewModelWithMemoryQuestion()

        send(viewModel, AiModelsIntent.ConfirmMemoryWarning)

        assertNull(viewModel.state.value.memoryQuestion)
        assertEquals(listOf(largeModel.id), repository.requestedDownloads)
    }

    @Test
    fun `a dismissed memory warning starts nothing`() = runTest {
        val viewModel = viewModelWithMemoryQuestion()

        send(viewModel, AiModelsIntent.DismissMemoryWarning)

        assertNull(viewModel.state.value.memoryQuestion)
        assertEquals(emptyList(), repository.requestedDownloads)
    }

    @Test
    fun `a phone with enough memory has no memory question`() = runTest {
        assertDownloadStartsWithoutQuestion(phoneMemoryGb = 12, ModelState.NotInstalled())
    }

    @Test
    fun `a model with saved bytes has no memory question`() = runTest {
        assertDownloadStartsWithoutQuestion(phoneMemoryGb = 8, ModelState.NotInstalled(savedBytes = 1_900_000_000))
    }

    @Test
    fun `a model that waits or downloads or is checked keeps only the other model from starting`() = runTest {
        val viewModel = loadedViewModel()
        val busyStates = listOf(
            ModelState.WaitingForWifi(savedBytes = 0),
            ModelState.Downloading(savedBytes = 0),
            ModelState.Checking,
        )

        busyStates.forEach { busyState ->
            repository.show(largeModel, busyState)
            runCurrent()

            assertFalse(viewModel.state.value.canStartDownload(smallModel.id), "$busyState")
            assertTrue(viewModel.state.value.canStartDownload(largeModel.id), "$busyState")
        }
    }

    @Test
    fun `Delete asks first and deletes nothing`() = runTest {
        val viewModel = loadedViewModel()

        send(viewModel, AiModelsIntent.AskToDelete(largeModel.id))

        assertEquals(largeModel.id, viewModel.state.value.deleteQuestion)
        assertEquals(emptyList(), repository.requestedDeletes)
    }

    @Test
    fun `a cancelled delete closes the question and deletes nothing`() = runTest {
        val viewModel = loadedViewModel()
        send(viewModel, AiModelsIntent.AskToDelete(largeModel.id))

        send(viewModel, AiModelsIntent.DismissDelete)

        assertNull(viewModel.state.value.deleteQuestion)
        assertEquals(emptyList(), repository.requestedDeletes)
    }

    @Test
    fun `a confirmed delete of the loaded model closes the engine and deletes the model`() = runTest {
        val session = modelSession()
        session.load(EngineSettings())
        val viewModel = loadedViewModel(session)
        send(viewModel, AiModelsIntent.AskToDelete(smallModel.id))

        send(viewModel, AiModelsIntent.ConfirmDelete)

        assertNull(viewModel.state.value.deleteQuestion)
        assertEquals(listOf("load", "close"), engine.events)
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
