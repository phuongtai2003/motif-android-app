package dev.taiphuong.motif.data.settings

import dev.taiphuong.motif.core.model.ThemeMode
import dev.taiphuong.motif.domain.settings.Appearance
import java.io.File
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SettingsDataStoreTest {
    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun `a damaged file on Android gives the defaults and takes the next pick`() = runTest {
        val file = File(folder.root, "settings.preferences_pb").apply { writeText("not a preferences file") }
        val repository = DataStoreAppearanceRepository(createSettingsDataStore(backgroundScope) { file })
        assertEquals(Appearance(), repository.observeAppearance().first())

        repository.setMode(ThemeMode.DARK)

        assertEquals(Appearance(mode = ThemeMode.DARK), repository.observeAppearance().first())
    }
}
