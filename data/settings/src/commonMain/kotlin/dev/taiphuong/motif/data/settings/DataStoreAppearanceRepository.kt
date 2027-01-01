package dev.taiphuong.motif.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.taiphuong.motif.core.datastore.SavedPreferences
import dev.taiphuong.motif.core.model.AppIcon
import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.core.model.ThemeMode
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.domain.settings.AppearanceRepository
import dev.taiphuong.motif.domain.settings.AppearanceSaveResult
import kotlinx.coroutines.flow.Flow

private val modeKey = stringPreferencesKey("mode")
private val lightThemeKey = stringPreferencesKey("light_theme")
private val darkThemeKey = stringPreferencesKey("dark_theme")
private val iconKey = stringPreferencesKey("icon")

internal class DataStoreAppearanceRepository(dataStore: DataStore<Preferences>) :
    AppearanceRepository {
    private val preferences = SavedPreferences(dataStore)

    override fun observeAppearance(): Flow<Appearance> =
        preferences.observe(ifUnreadable = Appearance()) { it.toAppearance() }

    override suspend fun setMode(mode: ThemeMode) = store(modeKey, mode)

    override suspend fun setLightTheme(theme: ColorTheme) = store(lightThemeKey, theme)

    override suspend fun setDarkTheme(theme: ColorTheme) = store(darkThemeKey, theme)

    override suspend fun setIcon(icon: AppIcon) = store(iconKey, icon)

    private suspend fun store(key: Preferences.Key<String>, choice: Enum<*>): AppearanceSaveResult =
        if (preferences.save { it[key] = choice.name }) AppearanceSaveResult.Saved else AppearanceSaveResult.Failed
}

private fun Preferences.toAppearance(): Appearance {
    val defaults = Appearance()
    return Appearance(
        mode = ThemeMode.entries.find { it.name == this[modeKey] } ?: defaults.mode,
        lightTheme = ColorTheme.entries.find { it.name == this[lightThemeKey] } ?: defaults.lightTheme,
        darkTheme = ColorTheme.entries.find { it.name == this[darkThemeKey] } ?: defaults.darkTheme,
        icon = AppIcon.entries.find { it.name == this[iconKey] } ?: defaults.icon,
    )
}
