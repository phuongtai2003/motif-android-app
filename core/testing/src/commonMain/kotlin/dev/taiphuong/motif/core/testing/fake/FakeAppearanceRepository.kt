package dev.taiphuong.motif.core.testing.fake

import dev.taiphuong.motif.core.model.AppIcon
import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.core.model.ThemeMode
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.domain.settings.AppearanceRepository
import dev.taiphuong.motif.domain.settings.AppearanceSaveResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakeAppearanceRepository(
    appearance: Appearance = Appearance(),
    private val saveResult: AppearanceSaveResult = AppearanceSaveResult.Saved,
) : AppearanceRepository {
    private val appearance = MutableStateFlow(appearance)

    override fun observeAppearance(): Flow<Appearance> = appearance

    override suspend fun setMode(mode: ThemeMode) = store { it.copy(mode = mode) }

    override suspend fun setLightTheme(theme: ColorTheme) = store { it.copy(lightTheme = theme) }

    override suspend fun setDarkTheme(theme: ColorTheme) = store { it.copy(darkTheme = theme) }

    override suspend fun setIcon(icon: AppIcon) = store { it.copy(icon = icon) }

    private fun store(change: (Appearance) -> Appearance): AppearanceSaveResult {
        if (saveResult == AppearanceSaveResult.Saved) appearance.update(change)
        return saveResult
    }
}
