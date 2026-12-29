package dev.taiphuong.motif.core.database.gate

import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.testing.TestPager
import androidx.room3.Room
import androidx.sqlite.SQLiteException
import dev.taiphuong.motif.core.database.MotifDatabase
import dev.taiphuong.motif.core.database.dao.designRow
import dev.taiphuong.motif.core.database.entity.FeedRow
import dev.taiphuong.motif.core.database.newTestFolder
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import okio.ByteString.Companion.encodeUtf8
import okio.FileSystem
import okio.Path

private const val START_OF_A_PLAIN_FILE = "SQLite format 3"

class EncryptedDriverTest {
    private val folder = newTestFolder()
    private val file = folder / "motif.db"
    private val key = ByteArray(32) { it.toByte() }
    private val wrongKey = ByteArray(32) { (it + 1).toByte() }

    @AfterTest
    fun deleteFolder() = FileSystem.SYSTEM.deleteRecursively(folder)

    @Test
    fun `a design is read after the database was closed and its file is not plain`() = runTest {
        writeDesign("Written before the close")

        val database = openDatabase()
        val source = database.designDao().feedPages(componentType = null, oldestCreatedAt = 0)
        val feed = TestPager(PagingConfig(pageSize = 20), source)
        val page = assertIs<PagingSource.LoadResult.Page<Int, FeedRow>>(feed.refresh())
        database.close()

        assertEquals(listOf("Written before the close"), page.data.map { it.design.title })
        assertNotEquals(START_OF_A_PLAIN_FILE.encodeUtf8(), startOfFile())
    }

    @Test
    fun `the linked library is SQLCipher`() {
        EncryptedDriver { key }.open(":memory:").use { connection ->
            connection.prepare("PRAGMA cipher_version").use { version ->
                assertTrue(version.step())
                assertTrue(version.getText(0).isNotEmpty())
            }
        }
    }

    @Test
    fun `a wrong key fails with code 26`() = runTest {
        writeDesign("Secret")

        val failure = assertFailsWith<SQLiteException> {
            EncryptedDriver { wrongKey }.open(file.toString()).use { connection ->
                connection.prepare("SELECT COUNT(*) FROM sqlite_master").use { it.step() }
            }
        }

        assertContains(failure.message.orEmpty(), "Error code: 26")
    }

    @Test
    fun `the file check refuses a wrong key and a plain file`() = runTest {
        writeDesign("Secret")
        assertTrue(canRead(file, key))
        assertFalse(canRead(file, wrongKey))

        val plainFile = folder / "plain.db"
        FileSystem.SYSTEM.write(plainFile) { writeUtf8(START_OF_A_PLAIN_FILE.padEnd(4096, '\u0000')) }
        assertFalse(canRead(plainFile, key))
    }

    private suspend fun writeDesign(title: String) {
        val database = openDatabase()
        database.designDao().insert(designRow(title = title))
        database.close()
    }

    private suspend fun canRead(file: Path, key: ByteArray): Boolean =
        WholeFileCheck { openDatabase(file, key) }.canRead()

    private fun openDatabase(file: Path = this.file, key: ByteArray = this.key): MotifDatabase =
        Room.databaseBuilder<MotifDatabase>(name = file.toString())
            .setDriver(EncryptedDriver { key })
            .build()

    private fun startOfFile() =
        FileSystem.SYSTEM.read(file) { readByteString(START_OF_A_PLAIN_FILE.length.toLong()) }
}
