package dev.taiphuong.motif.feature.settings.impl.appearance

import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.core.model.ThemeMode
import dev.taiphuong.motif.core.testing.fake.FakeAppearanceRepository
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.domain.settings.AppearanceSaveResult
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class AppearanceViewModelTest {
    @BeforeTest
    fun replaceMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    private val stored = Appearance(
        mode = ThemeMode.LIGHT,
        lightTheme = ColorTheme.TANGERINE,
        darkTheme = ColorTheme.BLUEBERRY,
    )
    private val repository = FakeAppearanceRepository(stored)
    private val failingRepository = FakeAppearanceRepository(stored, AppearanceSaveResult.Failed)

    @Test
    fun `a picked dark theme changes only the dark theme`() {
        val viewModel = AppearanceViewModel(repository)

        viewModel.setDarkTheme(ColorTheme.BUBBLEGUM)

        assertEquals(stored.copy(darkTheme = ColorTheme.BUBBLEGUM), viewModel.state.value.appearance)
    }

    @Test
    fun `a picked light theme changes only the light theme`() {
        val viewModel = AppearanceViewModel(repository)

        viewModel.setLightTheme(ColorTheme.DYNAMIC)

        assertEquals(stored.copy(lightTheme = ColorTheme.DYNAMIC), viewModel.state.value.appearance)
    }

    @Test
    fun `a picked mode changes only the mode`() {
        val viewModel = AppearanceViewModel(repository)

        viewModel.setMode(ThemeMode.DARK)

        assertEquals(stored.copy(mode = ThemeMode.DARK), viewModel.state.value.appearance)
    }

    @Test
    fun `a theme that cannot be saved keeps the stored picks and shows the failure`() {
        val viewModel = AppearanceViewModel(failingRepository)

        viewModel.setDarkTheme(ColorTheme.BUBBLEGUM)

        assertEquals(AppearanceUiState(stored, showsSaveFailure = true), viewModel.state.value)
    }

    @Test
    fun `a dismissed failure no longer shows`() {
        val viewModel = AppearanceViewModel(failingRepository)
        viewModel.setDarkTheme(ColorTheme.BUBBLEGUM)

        viewModel.dismissSaveFailure()

        assertEquals(AppearanceUiState(stored, showsSaveFailure = false), viewModel.state.value)
    }
}
