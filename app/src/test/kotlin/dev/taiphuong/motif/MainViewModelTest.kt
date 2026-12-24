package dev.taiphuong.motif

import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.core.model.ThemeMode
import dev.taiphuong.motif.core.testing.FakeAppearanceRepository
import dev.taiphuong.motif.core.testing.MainDispatcherRule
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

    @Test
    fun `a new mode keeps the theme of each mode`() = runTest {
        val repository = FakeAppearanceRepository(picked)
        val viewModel = MainViewModel(repository)

        repository.setMode(ThemeMode.DARK)

        assertEquals(picked.copy(mode = ThemeMode.DARK), viewModel.state.value.appearance)
    }

    @Test
    fun `there is no appearance until the repository answers`() {
        val viewModel = MainViewModel(SilentAppearanceRepository())

        assertNull(viewModel.state.value.appearance)
    }

    private class SilentAppearanceRepository : AppearanceRepository by FakeAppearanceRepository() {
        override fun observeAppearance(): Flow<Appearance> = MutableSharedFlow()
    }
}
