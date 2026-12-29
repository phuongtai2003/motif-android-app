package dev.taiphuong.motif.feature.settings.impl.choosemodel

import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import dev.taiphuong.motif.domain.generation.usecase.DeleteModel
import dev.taiphuong.motif.domain.generation.usecase.DownloadModel
import dev.taiphuong.motif.domain.generation.usecase.PickModel
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsIntent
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
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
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

        aiModelsViewModel().onIntent(AiModelsIntent.Download(smallModel.id))

        assertTrue(viewModel.state.value.isAnswered)
    }

    @Test
    fun `the question stays answered after Stop`() = runTest {
        val viewModel = ChooseModelViewModel(repository)
        val list = aiModelsViewModel()
        list.onIntent(AiModelsIntent.Download(smallModel.id))

        list.onIntent(AiModelsIntent.Stop(smallModel.id))

        assertTrue(viewModel.state.value.isAnswered)
    }

    @Test
    fun `leaving stores the answer`() {
        val viewModel = ChooseModelViewModel(repository)
        val effects = effectsOf(viewModel)

        viewModel.onIntent(ChooseModelIntent.Leave)

        assertEquals(listOf<ChooseModelEffect>(ChooseModelEffect.OpenFeed), effects)
        assertEquals(ChooseModelUiState(isAnswered = true), viewModel.state.value)
    }

    @Test
    fun `the screen is left only after the answer is stored`() {
        val storing = CompletableDeferred<Unit>()
        val viewModel = ChooseModelViewModel(repositoryThatStoresWhen(storing))
        val effects = effectsOf(viewModel)

        viewModel.onIntent(ChooseModelIntent.Leave)
        assertEquals(emptyList(), effects)

        storing.complete(Unit)
        assertEquals(listOf<ChooseModelEffect>(ChooseModelEffect.OpenFeed), effects)
    }

    @Test
    fun `leaving twice opens Feed once`() {
        val storing = CompletableDeferred<Unit>()
        val viewModel = ChooseModelViewModel(repositoryThatStoresWhen(storing))
        val effects = effectsOf(viewModel)

        viewModel.onIntent(ChooseModelIntent.Leave)
        viewModel.onIntent(ChooseModelIntent.Leave)
        storing.complete(Unit)
        viewModel.onIntent(ChooseModelIntent.Leave)

        assertEquals(listOf<ChooseModelEffect>(ChooseModelEffect.OpenFeed), effects)
    }

    private fun repositoryThatStoresWhen(storing: CompletableDeferred<Unit>) =
        object : ModelRepository by repository {
            override suspend fun answerModelChoice() = storing.await()
        }

    private fun effectsOf(viewModel: ChooseModelViewModel): List<ChooseModelEffect> {
        val effects = mutableListOf<ChooseModelEffect>()
        viewModel.viewModelScope.launch { viewModel.effects.toList(effects) }
        return effects
    }
}
