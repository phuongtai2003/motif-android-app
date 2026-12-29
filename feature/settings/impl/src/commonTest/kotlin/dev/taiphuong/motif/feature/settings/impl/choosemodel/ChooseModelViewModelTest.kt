package dev.taiphuong.motif.feature.settings.impl.choosemodel

import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import dev.taiphuong.motif.domain.generation.usecase.DeleteModel
import dev.taiphuong.motif.domain.generation.usecase.DownloadModel
import dev.taiphuong.motif.domain.generation.usecase.PickModel
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsAction
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class ChooseModelViewModelTest {
    @BeforeTest
    fun replaceMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    private val repository = FakeModelRepository(readyModels = emptyList())

    private fun TestScope.aiModelsViewModel(): AiModelsViewModel {
        val session = ModelSession(FakeModelEngine(), repository, backgroundScope)
        return AiModelsViewModel(
            modelRepository = repository,
            downloadModel = DownloadModel(repository),
            pickModel = PickModel(repository, session),
            deleteModel = DeleteModel(repository, session),
        )
    }

    @Test
    fun `without an answer the question is open`() {
        val viewModel = ChooseModelViewModel(repository)

        assertFalse(viewModel.state.value.isAnswered)
    }

    @Test
    fun `a download that starts in the list answers the question`() = runTest {
        val viewModel = ChooseModelViewModel(repository)

        aiModelsViewModel().onAction(AiModelsAction.Download(smallModel.id))

        assertTrue(viewModel.state.value.isAnswered)
    }

    @Test
    fun `the question stays answered after Stop`() = runTest {
        val viewModel = ChooseModelViewModel(repository)
        val list = aiModelsViewModel()
        list.onAction(AiModelsAction.Download(smallModel.id))

        list.onAction(AiModelsAction.Stop(smallModel.id))

        assertTrue(viewModel.state.value.isAnswered)
    }

    @Test
    fun `leaving stores the answer`() {
        val viewModel = ChooseModelViewModel(repository)

        viewModel.leave()

        assertEquals(ChooseModelUiState(isAnswered = true, hasLeft = true), viewModel.state.value)
    }

    @Test
    fun `the screen is left only after the answer is stored`() {
        val storing = CompletableDeferred<Unit>()
        val slowRepository = object : ModelRepository by repository {
            override suspend fun answerModelChoice() = storing.await()
        }
        val viewModel = ChooseModelViewModel(slowRepository)

        viewModel.leave()
        assertFalse(viewModel.state.value.hasLeft)

        storing.complete(Unit)
        assertTrue(viewModel.state.value.hasLeft)
    }
}
