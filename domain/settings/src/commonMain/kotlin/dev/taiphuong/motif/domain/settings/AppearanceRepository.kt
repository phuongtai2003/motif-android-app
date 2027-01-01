package dev.taiphuong.motif.domain.settings

import dev.taiphuong.motif.core.model.AppIcon
import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface AppearanceRepository {
    fun observeAppearance(): Flow<Appearance>

    suspend fun setMode(mode: ThemeMode): AppearanceSaveResult

    suspend fun setLightTheme(theme: ColorTheme): AppearanceSaveResult

    suspend fun setDarkTheme(theme: ColorTheme): AppearanceSaveResult

    suspend fun setIcon(icon: AppIcon): AppearanceSaveResult
}
