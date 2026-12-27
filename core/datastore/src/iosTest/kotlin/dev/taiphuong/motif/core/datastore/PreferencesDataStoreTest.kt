package dev.taiphuong.motif.core.datastore

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.test.runTest
import okio.FileSystem
import okio.Path
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey

class PreferencesDataStoreTest {
    private val folder = FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "motif-test-${Random.nextInt(Int.MAX_VALUE)}"
    private val supportFolder = folder / "Application Support"
    private val dataStoreFolder = supportFolder / "datastore"

    init {
        FileSystem.SYSTEM.createDirectories(folder, mustCreate = true)
    }

    @AfterTest
    fun deleteFolder() = FileSystem.SYSTEM.deleteRecursively(folder)

    @Test
    fun `the file is in the folder of the stores and only that folder is left out of the backup`() = runTest {
        val dataStore = createPreferencesDataStore(supportFolder, "planted.preferences_pb", backgroundScope)

        dataStore.edit { it[stringPreferencesKey("key")] = "value" }

        assertEquals(listOf("planted.preferences_pb"), FileSystem.SYSTEM.list(dataStoreFolder).map { it.name })
        assertTrue(dataStoreFolder.isLeftOutOfBackup())
        assertFalse(supportFolder.isLeftOutOfBackup())
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun Path.isLeftOutOfBackup(): Boolean {
    val values = NSURL.fileURLWithPath(toString())
        .resourceValuesForKeys(listOf(NSURLIsExcludedFromBackupKey), error = null)
    return checkNotNull(values)[NSURLIsExcludedFromBackupKey] == true
}
