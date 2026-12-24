package dev.taiphuong.motif.core.testing

import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.core.model.ThemeMode
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.domain.settings.AppearanceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakeAppearanceRepository(appearance: Appearance = Appearance()) : AppearanceRepository {
    private val appearance = MutableStateFlow(appearance)

    override fun observeAppearance(): Flow<Appearance> = appearance

    override suspend fun setMode(mode: ThemeMode) {
        appearance.update { it.copy(mode = mode) }
    }

    override suspend fun setLightTheme(theme: ColorTheme) {
        appearance.update { it.copy(lightTheme = theme) }
    }

    override suspend fun setDarkTheme(theme: ColorTheme) {
        appearance.update { it.copy(darkTheme = theme) }
    }
}
