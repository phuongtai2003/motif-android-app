package dev.taiphuong.motif.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import app.cash.turbine.test
import dev.taiphuong.motif.core.model.AppIcon
import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.core.model.ThemeMode
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.domain.settings.AppearanceSaveResult
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import okio.FileSystem

class DataStoreAppearanceRepositoryTest {
    private val folder = FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "motif-test-${Random.nextInt(Int.MAX_VALUE)}"
    private val file = folder / "settings.preferences_pb"

    init {
        FileSystem.SYSTEM.createDirectories(folder, mustCreate = true)
    }

    @AfterTest
    fun deleteFolder() = FileSystem.SYSTEM.deleteRecursively(folder)

    @Test
    fun `with nothing stored the mode is System and both lists are on Lime Soda`() = runTest {
        val repository = DataStoreAppearanceRepository(openDataStore())

        assertEquals(
            Appearance(ThemeMode.SYSTEM, lightTheme = ColorTheme.LIME_SODA, darkTheme = ColorTheme.LIME_SODA),
            repository.observeAppearance().first(),
        )
    }

    @Test
    fun `a new repository on the same file gives the three stored picks`() = runTest {
        val firstOpening = Job()
        DataStoreAppearanceRepository(openDataStore(firstOpening)).apply {
            setMode(ThemeMode.DARK)
            setLightTheme(ColorTheme.TANGERINE)
            setDarkTheme(ColorTheme.BLUEBERRY)
        }
        firstOpening.cancelAndJoin()

        val reopened = DataStoreAppearanceRepository(openDataStore())

        assertEquals(
            Appearance(ThemeMode.DARK, lightTheme = ColorTheme.TANGERINE, darkTheme = ColorTheme.BLUEBERRY),
            reopened.observeAppearance().first(),
        )
    }

    @Test
    fun `an unknown theme name counts as the default of its own list only`() = runTest {
        val dataStore = openDataStore()
        dataStore.edit {
            it[stringPreferencesKey("light_theme")] = "PAPER"
            it[stringPreferencesKey("dark_theme")] = "BLUEBERRY"
        }

        val appearance = DataStoreAppearanceRepository(dataStore).observeAppearance().first()

        assertEquals(ColorTheme.LIME_SODA, appearance.lightTheme)
        assertEquals(ColorTheme.BLUEBERRY, appearance.darkTheme)
    }

    @Test
    fun `with nothing stored the icon is Lime Soda`() = runTest {
        val repository = DataStoreAppearanceRepository(openDataStore())

        assertEquals(AppIcon.LIME_SODA, repository.observeAppearance().first().icon)
    }

    @Test
    fun `a new repository on the same file gives the stored icon`() = runTest {
        val firstOpening = Job()
        DataStoreAppearanceRepository(openDataStore(firstOpening)).setIcon(AppIcon.BLUEBERRY)
        firstOpening.cancelAndJoin()

        val reopened = DataStoreAppearanceRepository(openDataStore())

        assertEquals(Appearance(icon = AppIcon.BLUEBERRY), reopened.observeAppearance().first())
    }

    @Test
    fun `an unknown icon name counts as Lime Soda and the themes stay`() = runTest {
        val dataStore = openDataStore()
        dataStore.edit {
            it[stringPreferencesKey("icon")] = "PAPER"
            it[stringPreferencesKey("light_theme")] = "TANGERINE"
            it[stringPreferencesKey("dark_theme")] = "BLUEBERRY"
        }

        val appearance = DataStoreAppearanceRepository(dataStore).observeAppearance().first()

        assertEquals(Appearance(lightTheme = ColorTheme.TANGERINE, darkTheme = ColorTheme.BLUEBERRY), appearance)
    }

    @Test
    fun `a damaged file gives the defaults`() = runTest {
        FileSystem.SYSTEM.write(file) { writeUtf8("not a preferences file") }

        val repository = DataStoreAppearanceRepository(openDataStore())

        assertEquals(Appearance(), repository.observeAppearance().first())
    }

    @Test
    fun `a file that cannot be read gives the defaults`() = runTest {
        FileSystem.SYSTEM.createDirectory(file)

        val repository = DataStoreAppearanceRepository(openDataStore())

        assertEquals(Appearance(), repository.observeAppearance().first())
    }

    @Test
    fun `a mode stored after a read error shows in the same flow`() = runTest {
        FileSystem.SYSTEM.createDirectory(file)
        val repository = DataStoreAppearanceRepository(openDataStore())

        repository.observeAppearance().test {
            assertEquals(Appearance(), awaitItem())

            FileSystem.SYSTEM.delete(file)
            repository.setMode(ThemeMode.DARK)

            assertEquals(Appearance(mode = ThemeMode.DARK), awaitItem())
        }
    }

    @Test
    fun `a mode that is stored gives Saved`() = runTest {
        val repository = DataStoreAppearanceRepository(openDataStore())

        assertEquals(AppearanceSaveResult.Saved, repository.setMode(ThemeMode.DARK))
    }

    @Test
    fun `a mode that cannot be written gives Failed`() = runTest {
        FileSystem.SYSTEM.createDirectory(file)

        val repository = DataStoreAppearanceRepository(openDataStore())

        assertEquals(AppearanceSaveResult.Failed, repository.setMode(ThemeMode.DARK))
    }

    private fun TestScope.openDataStore(job: Job = backgroundScope.coroutineContext.job): DataStore<Preferences> =
        PreferenceDataStoreFactory.createWithPath(
            corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
            scope = CoroutineScope(backgroundScope.coroutineContext + job),
            produceFile = { file },
        )
}
