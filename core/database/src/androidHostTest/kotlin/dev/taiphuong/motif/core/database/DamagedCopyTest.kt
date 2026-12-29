package dev.taiphuong.motif.core.database

import androidx.room3.Room
import dev.taiphuong.motif.core.database.dao.designRow
import java.io.File
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

private const val PAGE_BYTES = 4096
private const val DAMAGED_BYTES = 16
private const val LIMIT = 1_000L

class DamagedCopyTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val file by lazy { File(folder.root, "motif.db") }

    @Test
    fun `a damaged page of saved copies does not stop the feed when an old design is in it`() = runTest {
        storeFeedAndCopies()
        damagePageOf("Damaged copy")
        val database = openDatabase()

        val first = database.designDao().observeFirstOfFeed(componentType = null, oldestCreatedAt = LIMIT).first()

        assertEquals(2, first)
        database.close()
    }

    private suspend fun storeFeedAndCopies() {
        val longText = "x".repeat(900)
        val feed = (1L..40L).map { id ->
            designRow(title = "Feed $id", position = id)
                .copy(id = id, createdAt = if (id == 1L) LIMIT - 1 else LIMIT, slotsJson = longText)
        }
        val copies = (41L..80L).map { id ->
            designRow(title = if (id == 60L) "Damaged copy" else "Copy $id", feedId = null, position = null)
                .copy(id = id, parentId = 2, bookmarkedAt = LIMIT, createdAt = LIMIT, slotsJson = longText)
        }
        val database = openDatabase()
        database.designDao().insertAll(feed + copies)
        database.close()
    }

    private fun damagePageOf(title: String) {
        val bytes = file.readBytes()
        val pageStart = String(bytes, Charsets.ISO_8859_1).indexOf(title) / PAGE_BYTES * PAGE_BYTES
        repeat(DAMAGED_BYTES) { bytes[pageStart + it] = Byte.MAX_VALUE }
        file.writeBytes(bytes)
    }

    private fun openDatabase() =
        Room.databaseBuilder<MotifDatabase>(name = file.path).setDriver(testDriver()).build()
}
