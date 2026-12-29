package dev.taiphuong.motif.core.database.gate

import dev.taiphuong.motif.core.database.newTestFolder
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.cinterop.ExperimentalForeignApi
import okio.FileSystem
import okio.Path
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey

class DatabaseFilesTest {
    private val folder = newTestFolder()
    private val supportFolder = folder / "Application Support"
    private val databaseFolder = supportFolder / "database"
    private val files = DatabaseFiles(supportFolder)

    @AfterTest
    fun deleteFolder() = FileSystem.SYSTEM.deleteRecursively(folder)

    @Test
    fun `the folder of the database is left out of the backup and its parent is not`() {
        assertEquals(databaseFolder / "motif.db", files.databaseFile())

        assertTrue(databaseFolder.isLeftOutOfBackup())
        assertFalse(supportFolder.isLeftOutOfBackup())
    }

    @Test
    fun `a folder that was deleted is left out of the backup again`() {
        files.databaseFile()
        FileSystem.SYSTEM.deleteRecursively(databaseFolder)

        files.databaseFile()

        assertTrue(databaseFolder.isLeftOutOfBackup())
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun Path.isLeftOutOfBackup(): Boolean {
    val values = NSURL.fileURLWithPath(toString())
        .resourceValuesForKeys(listOf(NSURLIsExcludedFromBackupKey), error = null)
    return checkNotNull(values)[NSURLIsExcludedFromBackupKey] == true
}
