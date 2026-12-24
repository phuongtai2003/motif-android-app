package dev.taiphuong.motif.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import app.cash.turbine.test
import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.core.model.ThemeMode
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.domain.settings.AppearanceSaveResult
import java.io.File
import kotlin.test.assertEquals
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStoreAppearanceRepositoryTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val file by lazy { File(folder.root, "settings.preferences_pb") }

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
    fun `a damaged file gives the defaults`() = runTest {
        file.writeText("not a preferences file")

        val repository = DataStoreAppearanceRepository(openDataStore())

        assertEquals(Appearance(), repository.observeAppearance().first())
    }

    @Test
    fun `a file that cannot be read gives the defaults`() = runTest {
        file.mkdir()

        val repository = DataStoreAppearanceRepository(openDataStore())

        assertEquals(Appearance(), repository.observeAppearance().first())
    }

    @Test
    fun `a mode stored after a read error shows in the same flow`() = runTest {
        file.mkdir()
        val repository = DataStoreAppearanceRepository(openDataStore())

        repository.observeAppearance().test {
            assertEquals(Appearance(), awaitItem())

            file.delete()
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
        file.mkdir()

        val repository = DataStoreAppearanceRepository(openDataStore())

        assertEquals(AppearanceSaveResult.Failed, repository.setMode(ThemeMode.DARK))
    }

    private fun TestScope.openDataStore(job: Job = backgroundScope.coroutineContext.job): DataStore<Preferences> =
        createSettingsDataStore(CoroutineScope(backgroundScope.coroutineContext + job)) { file }
}
