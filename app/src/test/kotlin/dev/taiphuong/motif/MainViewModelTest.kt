package dev.taiphuong.motif

import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.core.model.ThemeMode
import dev.taiphuong.motif.core.testing.FakeAppearanceRepository
import dev.taiphuong.motif.core.testing.FakeModelEngine
import dev.taiphuong.motif.core.testing.FakeModelRepository
import dev.taiphuong.motif.core.testing.MainDispatcherRule
import dev.taiphuong.motif.core.testing.smallModel
import dev.taiphuong.motif.domain.generation.EngineSettings
import dev.taiphuong.motif.domain.generation.ModelRepository
import dev.taiphuong.motif.domain.generation.ModelSession
import dev.taiphuong.motif.domain.generation.usecase.IsModelChoicePending
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.domain.settings.AppearanceRepository
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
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
        modelRepository: ModelRepository = this@MainViewModelTest.modelRepository,
        modelSession: ModelSession = readySession(),
    ) = MainViewModel(appearanceRepository, IsModelChoicePending(modelRepository), modelSession)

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

    private class SilentModelRepository : ModelRepository by FakeModelRepository() {
        override val isModelChoiceAnswered: Flow<Boolean> = MutableSharedFlow()
    }

    private class SilentAppearanceRepository : AppearanceRepository by FakeAppearanceRepository() {
        override fun observeAppearance(): Flow<Appearance> = MutableSharedFlow()
    }
}
