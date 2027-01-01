package dev.taiphuong.motif.feature.settings.impl.appearance

import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.core.model.AppIcon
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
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

        viewModel.onIntent(AppearanceIntent.PickDarkTheme(ColorTheme.BUBBLEGUM))

        assertEquals(stored.copy(darkTheme = ColorTheme.BUBBLEGUM), viewModel.state.value.appearance)
    }

    @Test
    fun `a picked light theme changes only the light theme`() {
        val viewModel = AppearanceViewModel(repository)

        viewModel.onIntent(AppearanceIntent.PickLightTheme(ColorTheme.DYNAMIC))

        assertEquals(stored.copy(lightTheme = ColorTheme.DYNAMIC), viewModel.state.value.appearance)
    }

    @Test
    fun `a picked mode changes only the mode`() {
        val viewModel = AppearanceViewModel(repository)

        viewModel.onIntent(AppearanceIntent.PickMode(ThemeMode.DARK))

        assertEquals(stored.copy(mode = ThemeMode.DARK), viewModel.state.value.appearance)
    }

    @Test
    fun `a picked icon changes only the icon`() {
        val viewModel = AppearanceViewModel(repository)

        viewModel.onIntent(AppearanceIntent.PickIcon(AppIcon.TANGERINE))

        assertEquals(stored.copy(icon = AppIcon.TANGERINE), viewModel.state.value.appearance)
    }

    @Test
    fun `an icon that cannot be saved keeps the stored picks and shows the failure`() {
        val viewModel = AppearanceViewModel(failingRepository)
        val effects = effectsOf(viewModel)

        viewModel.onIntent(AppearanceIntent.PickIcon(AppIcon.TANGERINE))

        assertEquals(listOf<AppearanceEffect>(AppearanceEffect.ShowSaveFailure), effects)
        assertEquals(AppearanceUiState(stored), viewModel.state.value)
    }

    @Test
    fun `a theme that cannot be saved keeps the stored picks and shows the failure`() {
        val viewModel = AppearanceViewModel(failingRepository)
        val effects = effectsOf(viewModel)

        viewModel.onIntent(AppearanceIntent.PickDarkTheme(ColorTheme.BUBBLEGUM))

        assertEquals(listOf<AppearanceEffect>(AppearanceEffect.ShowSaveFailure), effects)
        assertEquals(AppearanceUiState(stored), viewModel.state.value)
    }

    @Test
    fun `a failure that was shown is not sent again`() = runTest {
        val viewModel = AppearanceViewModel(failingRepository)
        viewModel.onIntent(AppearanceIntent.PickDarkTheme(ColorTheme.BUBBLEGUM))
        viewModel.effects.first()

        val effects = effectsOf(viewModel)

        assertEquals(emptyList(), effects)
    }

    @Test
    fun `a saved pick sends no effect`() {
        val viewModel = AppearanceViewModel(repository)
        val effects = effectsOf(viewModel)

        viewModel.onIntent(AppearanceIntent.PickDarkTheme(ColorTheme.BUBBLEGUM))

        assertEquals(emptyList(), effects)
    }

    @Test
    fun `Back asks to go back`() {
        val viewModel = AppearanceViewModel(repository)
        val effects = effectsOf(viewModel)

        viewModel.onIntent(AppearanceIntent.GoBack)

        assertEquals(listOf<AppearanceEffect>(AppearanceEffect.GoBack), effects)
    }

    private fun effectsOf(viewModel: AppearanceViewModel): List<AppearanceEffect> {
        val effects = mutableListOf<AppearanceEffect>()
        viewModel.viewModelScope.launch { viewModel.effects.toList(effects) }
        return effects
    }
}
