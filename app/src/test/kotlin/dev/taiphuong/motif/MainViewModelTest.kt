package dev.taiphuong.motif

import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.core.model.ThemeMode
import dev.taiphuong.motif.core.testing.FakeAppearanceRepository
import dev.taiphuong.motif.core.testing.FakeModelRepository
import dev.taiphuong.motif.core.testing.MainDispatcherRule
import dev.taiphuong.motif.core.testing.smallModel
import dev.taiphuong.motif.domain.generation.ModelRepository
import dev.taiphuong.motif.domain.generation.usecase.IsModelChoicePending
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.domain.settings.AppearanceRepository
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class MainViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val picked = Appearance(
        mode = ThemeMode.LIGHT,
        lightTheme = ColorTheme.TANGERINE,
        darkTheme = ColorTheme.BLUEBERRY,
    )

    private val modelRepository = FakeModelRepository(readyModels = emptyList())

    private fun viewModel(
        appearanceRepository: AppearanceRepository = FakeAppearanceRepository(picked),
        modelRepository: ModelRepository = this.modelRepository,
    ) = MainViewModel(appearanceRepository, IsModelChoicePending(modelRepository))

    @Test
    fun `a new mode keeps the theme of each mode`() = runTest {
        val repository = FakeAppearanceRepository(picked)
        val viewModel = viewModel(repository)

        repository.setMode(ThemeMode.DARK)

        assertEquals(picked.copy(mode = ThemeMode.DARK), viewModel.state.value.appearance)
    }

    @Test
    fun `there is no appearance until the repository answers`() {
        val viewModel = viewModel(SilentAppearanceRepository())

        assertNull(viewModel.state.value.appearance)
    }

    @Test
    fun `there is no start screen until the model repository answers`() {
        val viewModel = viewModel(modelRepository = SilentModelRepository())

        assertNull(viewModel.state.value.startScreen)
    }

    @Test
    fun `without an answer and a ready model the app starts on Choose a model`() {
        assertEquals(StartScreen.CHOOSE_MODEL, viewModel().state.value.startScreen)
    }

    @Test
    fun `with a ready model the app starts on Feed`() {
        val viewModel = viewModel(modelRepository = FakeModelRepository(readyModels = listOf(smallModel)))

        assertEquals(StartScreen.FEED, viewModel.state.value.startScreen)
    }

    @Test
    fun `with an answer the app starts on Feed without a ready model`() = runTest {
        modelRepository.answerModelChoice()

        assertEquals(StartScreen.FEED, viewModel().state.value.startScreen)
    }

    private class SilentModelRepository : ModelRepository by FakeModelRepository() {
        override val isModelChoiceAnswered: Flow<Boolean> = MutableSharedFlow()
    }

    private class SilentAppearanceRepository : AppearanceRepository by FakeAppearanceRepository() {
        override fun observeAppearance(): Flow<Appearance> = MutableSharedFlow()
    }
}
