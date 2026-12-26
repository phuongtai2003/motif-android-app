package dev.taiphuong.motif

import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.core.model.ThemeMode
import dev.taiphuong.motif.core.testing.FakeAppearanceRepository
import dev.taiphuong.motif.core.testing.FakeDesignStorage
import dev.taiphuong.motif.core.testing.FakeModelEngine
import dev.taiphuong.motif.core.testing.FakeModelRepository
import dev.taiphuong.motif.core.testing.MainDispatcherRule
import dev.taiphuong.motif.core.testing.smallModel
import dev.taiphuong.motif.domain.design.DesignStorage
import dev.taiphuong.motif.domain.design.DesignStorageState
import dev.taiphuong.motif.domain.generation.EngineSettings
import dev.taiphuong.motif.domain.generation.ModelRepository
import dev.taiphuong.motif.domain.generation.ModelSession
import dev.taiphuong.motif.domain.generation.usecase.IsModelChoicePending
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.domain.settings.AppearanceRepository
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val picked = Appearance(
        mode = ThemeMode.LIGHT,
        lightTheme = ColorTheme.TANGERINE,
        darkTheme = ColorTheme.BLUEBERRY,
    )

    private val modelRepository = FakeModelRepository(readyModels = emptyList())

    private val engine = FakeModelEngine()

    private fun TestScope.readySession() =
        ModelSession(engine, FakeModelRepository(readyModels = listOf(smallModel)), backgroundScope)

    private fun TestScope.viewModel(
        appearanceRepository: AppearanceRepository = FakeAppearanceRepository(picked),
        designStorage: DesignStorage = FakeDesignStorage(),
        modelRepository: ModelRepository = this@MainViewModelTest.modelRepository,
        modelSession: ModelSession = readySession(),
    ) = MainViewModel(appearanceRepository, designStorage, IsModelChoicePending(modelRepository), modelSession)

    @Test
    fun `a new mode keeps the theme of each mode`() = runTest {
        val repository = FakeAppearanceRepository(picked)
        val viewModel = viewModel(repository)

        repository.setMode(ThemeMode.DARK)

        assertEquals(picked.copy(mode = ThemeMode.DARK), viewModel.state.value.appearance)
    }

    @Test
    fun `there is no appearance until the repository answers`() = runTest {
        val viewModel = viewModel(SilentAppearanceRepository())

        assertNull(viewModel.state.value.appearance)
    }

    @Test
    fun `there is no start screen until the model repository answers`() = runTest {
        val viewModel = viewModel(modelRepository = SilentModelRepository())

        assertNull(viewModel.state.value.startScreen)
    }

    @Test
    fun `without an answer and a ready model the app starts on Choose a model`() = runTest {
        assertEquals(StartScreen.CHOOSE_MODEL, viewModel().state.value.startScreen)
    }

    @Test
    fun `with a ready model the app starts on Feed`() = runTest {
        val viewModel = viewModel(modelRepository = FakeModelRepository(readyModels = listOf(smallModel)))

        assertEquals(StartScreen.FEED, viewModel.state.value.startScreen)
    }

    @Test
    fun `with an answer the app starts on Feed without a ready model`() = runTest {
        modelRepository.answerModelChoice()

        assertEquals(StartScreen.FEED, viewModel().state.value.startScreen)
    }

    @Test
    fun `there is no start screen until the storage answers`() = runTest {
        val viewModel = viewModel(designStorage = SilentDesignStorage())

        assertNull(viewModel.state.value.startScreen)
    }

    @Test
    fun `an unreadable storage shows the database error without asking for a model`() = runTest {
        val viewModel = viewModel(designStorage = unreadableStorage(), modelRepository = SilentModelRepository())

        assertEquals(StartScreen.DATABASE_ERROR, viewModel.state.value.startScreen)
    }

    @Test
    fun `after a fresh start the app goes on to Choose a model`() = runTest {
        val viewModel = viewModel(designStorage = unreadableStorage())

        viewModel.onStartFresh()

        assertEquals(StartScreen.CHOOSE_MODEL, viewModel.state.value.startScreen)
    }

    @Test
    fun `after a fresh start with a ready model the app goes on to Feed`() = runTest {
        val viewModel = viewModel(
            designStorage = unreadableStorage(),
            modelRepository = FakeModelRepository(readyModels = listOf(smallModel)),
        )

        viewModel.onStartFresh()

        assertEquals(StartScreen.FEED, viewModel.state.value.startScreen)
    }

    @Test
    fun `a second tap while a fresh start runs does nothing`() = runTest {
        val storage = unreadableStorage().apply { startFreshMillis = 1_000 }
        val viewModel = viewModel(designStorage = storage)

        viewModel.onStartFresh()
        viewModel.onStartFresh()
        advanceUntilIdle()

        assertEquals(1, storage.startFreshCount)
    }

    @Test
    fun `a readable storage is never started fresh`() = runTest {
        val storage = FakeDesignStorage()

        viewModel(designStorage = storage).onStartFresh()

        assertEquals(0, storage.startFreshCount)
    }

    @Test
    fun `the engine closes when the app goes to the background`() = runTest {
        val session = readySession()
        val viewModel = viewModel(modelSession = session)
        session.load(EngineSettings())

        viewModel.onAppWentToBackground()
        runCurrent()

        assertEquals(listOf("load", "close"), engine.events)
    }

    @Test
    fun `the engine closes after the reply in progress when the app goes to the background`() = runTest {
        val session = readySession()
        val viewModel = viewModel(modelSession = session)
        engine.replyMillis = 1_000
        val request = launch { session.reply(EngineSettings(), "a prompt", seed = 1) }
        runCurrent()

        viewModel.onAppWentToBackground()
        request.join()
        runCurrent()

        assertEquals(listOf("load", "reply", "close"), engine.events)
        assertEquals(0, engine.closesDuringReply)
    }

    private fun unreadableStorage() = FakeDesignStorage(DesignStorageState.Unreadable)

    private class SilentDesignStorage : DesignStorage by FakeDesignStorage() {
        override suspend fun open(): DesignStorageState = awaitCancellation()
    }

    private class SilentModelRepository : ModelRepository by FakeModelRepository() {
        override val isModelChoiceAnswered: Flow<Boolean> = MutableSharedFlow()
    }

    private class SilentAppearanceRepository : AppearanceRepository by FakeAppearanceRepository() {
        override fun observeAppearance(): Flow<Appearance> = MutableSharedFlow()
    }
}
