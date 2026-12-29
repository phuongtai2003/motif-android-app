package dev.taiphuong.motif.core.database.gate

import androidx.room3.Room
import androidx.sqlite.execSQL
import dev.taiphuong.motif.core.database.MotifDatabase
import dev.taiphuong.motif.core.database.dao.designRow
import dev.taiphuong.motif.core.database.entity.CollectionDesignEntity
import dev.taiphuong.motif.core.database.entity.CollectionEntity
import dev.taiphuong.motif.core.database.entity.DesignLessonEntity
import dev.taiphuong.motif.core.database.entity.TagWeightEntity
import dev.taiphuong.motif.core.database.newTestFolder
import dev.taiphuong.motif.core.database.passphrase.FakePassphraseStore
import dev.taiphuong.motif.core.database.testDriver
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import okio.FileSystem

private const val PAGE_BYTES = 4096
private const val DAMAGED_BYTES = 16
private const val NOW = 1_000L

class DamagedDatabaseTest {
    private val folder = newTestFolder()
    private val file = folder / "motif.db"
    private val gate =
        EncryptedDatabaseGate({ file }, FakePassphraseStore(), WholeFileCheck(::openDatabase), Dispatchers.Default)

    @AfterTest
    fun deleteFolder() = FileSystem.SYSTEM.deleteRecursively(folder)

    @Test
    fun `whichever page is damaged the gate refuses the file`() = runTest {
        val healthy = storeRowsInEveryTable()
        assertEquals(DatabaseOpenResult.Ready, gate.open())

        val acceptedPages = pagesOf(healthy).filter { page ->
            replaceFile(damaged(healthy, page))
            gate.open() == DatabaseOpenResult.Ready
        }

        assertEquals(emptyList(), acceptedPages)
    }

    @Test
    fun `an unreadable file keeps its bytes until a start fresh makes the gate ready`() = runTest {
        val healthy = storeRowsInEveryTable()
        val damaged = damaged(healthy, page = pagesOf(healthy).last)
        replaceFile(damaged)

        assertEquals(DatabaseOpenResult.Unreadable, gate.open())
        assertContentEquals(damaged, bytesOfFile())

        gate.startFresh()

        assertEquals(DatabaseOpenResult.Ready, gate.open())
    }

    @Test
    fun `a healthy file with another identity hash is unreadable`() = runTest {
        storeRowsInEveryTable()
        assertEquals(DatabaseOpenResult.Ready, gate.open())
        testDriver().open(file.toString()).use { connection ->
            connection.execSQL("UPDATE room_master_table SET identity_hash = 'another'")
        }

        assertEquals(DatabaseOpenResult.Unreadable, gate.open())
    }

    private suspend fun storeRowsInEveryTable(): ByteArray {
        gate.open()
        val longText = "x".repeat(900)
        val feed = (1L..40L).map { id ->
            designRow(title = "Feed $id", position = id)
                .copy(id = id, createdAt = NOW, slotsJson = longText)
        }
        val copies = (41L..80L).map { id ->
            designRow(title = "Copy $id", feedId = null, position = null)
                .copy(id = id, parentId = id - 40, bookmarkedAt = NOW, createdAt = NOW, slotsJson = longText)
        }
        val database = openDatabase()
        database.designDao().insertAll(feed + copies)
        val collection = database.collectionDao().insert(CollectionEntity(name = "Music app", createdAt = NOW))
        database.collectionDao().addAndSaveDesign(CollectionDesignEntity(collection, designId = 41, addedAt = NOW))
        database.tasteDao().learnFrom(
            DesignLessonEntity(designId = 41, amount = 1.0),
            listOf(TagWeightEntity(kind = "STYLE", tag = "playful")),
        )
        database.close()
        return bytesOfFile()
    }

    private fun pagesOf(bytes: ByteArray): IntRange = 0 until bytes.size / PAGE_BYTES

    private fun damaged(healthy: ByteArray, page: Int): ByteArray =
        healthy.copyOf().also { it.fill(Byte.MAX_VALUE, page * PAGE_BYTES, page * PAGE_BYTES + DAMAGED_BYTES) }

    private fun replaceFile(bytes: ByteArray) {
        FileSystem.SYSTEM.list(folder).forEach { FileSystem.SYSTEM.delete(it) }
        FileSystem.SYSTEM.write(file) { write(bytes) }
    }

    private fun bytesOfFile(): ByteArray = FileSystem.SYSTEM.read(file) { readByteArray() }

    private fun openDatabase(): MotifDatabase =
        Room.databaseBuilder<MotifDatabase>(name = file.toString()).setDriver(testDriver()).build()
}
