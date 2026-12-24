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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.update

private val modeKey = stringPreferencesKey("mode")
private val lightThemeKey = stringPreferencesKey("light_theme")
private val darkThemeKey = stringPreferencesKey("dark_theme")

internal class DataStoreAppearanceRepository @Inject constructor(private val dataStore: DataStore<Preferences>) :
    AppearanceRepository {
    private val savedPickCount = MutableStateFlow(0)

    override fun observeAppearance(): Flow<Appearance> = observePreferences().map { it.toAppearance() }

    override suspend fun setMode(mode: ThemeMode) = store(modeKey, mode)

    override suspend fun setLightTheme(theme: ColorTheme) = store(lightThemeKey, theme)

    override suspend fun setDarkTheme(theme: ColorTheme) = store(darkThemeKey, theme)

    private fun observePreferences(): Flow<Preferences> = flow {
        var countBeforeRead = 0
        val preferences = dataStore.data
            .onStart { countBeforeRead = savedPickCount.value }
            .retryWhen { error, _ ->
                if (error !is IOException) return@retryWhen false
                emit(emptyPreferences())
                savedPickCount.first { it != countBeforeRead }
                true
            }
        emitAll(preferences)
    }

    private suspend fun store(key: Preferences.Key<String>, choice: Enum<*>): AppearanceSaveResult = try {
        dataStore.edit { it[key] = choice.name }
        savedPickCount.update { it + 1 }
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
