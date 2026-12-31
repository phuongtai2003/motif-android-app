package dev.taiphuong.motif.core.datastore

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import okio.FileSystem

private val nameKey = stringPreferencesKey("name")

class SavedPreferencesTest {
    private val folder = FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "motif-test-${Random.nextInt(Int.MAX_VALUE)}"
    private val file = folder / "saved.preferences_pb"

    init {
        FileSystem.SYSTEM.createDirectories(folder, mustCreate = true)
    }

    @AfterTest
    fun deleteFolder() = FileSystem.SYSTEM.deleteRecursively(folder)

    @Test
    fun `a saved value shows`() = runTest {
        val preferences = openPreferences()

        assertTrue(preferences.save { it[nameKey] = "Lime" })

        assertEquals("Lime", preferences.observeName().first())
    }

    @Test
    fun `a file that cannot be written gives false`() = runTest {
        FileSystem.SYSTEM.createDirectory(file)

        assertFalse(openPreferences().save { it[nameKey] = "Lime" })
    }

    @Test
    fun `each value saved after a read error shows in the same flow`() = runTest {
        FileSystem.SYSTEM.createDirectory(file)
        val preferences = openPreferences()
        val shownNames = Channel<String>(Channel.UNLIMITED)
        backgroundScope.launch { preferences.observeName().collect(shownNames::send) }
        assertEquals("Unreadable", shownNames.receive())

        FileSystem.SYSTEM.delete(file)
        preferences.save { it[nameKey] = "Lime" }
        assertEquals("Lime", shownNames.receive())

        preferences.save { it[nameKey] = "Blueberry" }
        assertEquals("Blueberry", shownNames.receive())
    }

    @Test
    fun `an error that is not about the file goes through`() = runTest {
        val names = openPreferences().observe(ifUnreadable = "Unreadable") { error("not expected") }

        assertFailsWith<IllegalStateException> { names.first() }
    }

    private fun SavedPreferences.observeName() = observe(ifUnreadable = "Unreadable") { it[nameKey] ?: "None" }

    private fun TestScope.openPreferences() =
        SavedPreferences(PreferenceDataStoreFactory.createWithPath(scope = backgroundScope) { file })
}
