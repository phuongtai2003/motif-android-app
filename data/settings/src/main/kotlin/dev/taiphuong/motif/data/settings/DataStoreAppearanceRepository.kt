package dev.taiphuong.motif.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.core.model.ThemeMode
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.domain.settings.AppearanceRepository
import dev.taiphuong.motif.domain.settings.AppearanceSaveResult
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val modeKey = stringPreferencesKey("mode")
private val lightThemeKey = stringPreferencesKey("light_theme")
private val darkThemeKey = stringPreferencesKey("dark_theme")

internal class DataStoreAppearanceRepository @Inject constructor(private val dataStore: DataStore<Preferences>) :
    AppearanceRepository {
    override fun observeAppearance(): Flow<Appearance> = dataStore.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { it.toAppearance() }

    override suspend fun setMode(mode: ThemeMode) = store(modeKey, mode)

    override suspend fun setLightTheme(theme: ColorTheme) = store(lightThemeKey, theme)

    override suspend fun setDarkTheme(theme: ColorTheme) = store(darkThemeKey, theme)

    private suspend fun store(key: Preferences.Key<String>, choice: Enum<*>): AppearanceSaveResult = try {
        dataStore.edit { it[key] = choice.name }
        AppearanceSaveResult.Saved
    } catch (_: IOException) {
        AppearanceSaveResult.Failed
    }
}

private fun Preferences.toAppearance(): Appearance {
    val defaults = Appearance()
    return Appearance(
        mode = ThemeMode.entries.find { it.name == this[modeKey] } ?: defaults.mode,
        lightTheme = ColorTheme.entries.find { it.name == this[lightThemeKey] } ?: defaults.lightTheme,
        darkTheme = ColorTheme.entries.find { it.name == this[darkThemeKey] } ?: defaults.darkTheme,
    )
}
