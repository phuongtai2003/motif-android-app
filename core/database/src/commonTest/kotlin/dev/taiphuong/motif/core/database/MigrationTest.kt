package dev.taiphuong.motif.core.database

import androidx.room3.Room
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement
import androidx.sqlite.execSQL
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest
import okio.FileSystem

private val versionOneRows = mapOf(
    "designs" to listOf(
        "1, 'card_01', 'CARD', 'Parent', '{\"radius\":8}', '{\"title\":\"Hi\"}', '[\"calm\"]', 'SAMPLE', " +
            "NULL, NULL, 1, 0, 100, 110, NULL, NULL, NULL",
        "2, 'card_01', 'CARD', 'Saved copy', '{\"radius\":16}', '{\"title\":\"Hey\"}', '[]', 'REMIX', " +
            "1, 'rounder', NULL, NULL, 200, 210, 220, NULL, 'copy.png'",
        "3, 'button_01', 'BUTTON', 'Not saved', '{}', '{}', '[\"bold\"]', 'SHUFFLE', " +
            "NULL, NULL, 1, 1, 300, NULL, NULL, 310, NULL",
    ),
    "collections" to listOf("7, 'Music app', 400"),
    "collection_designs" to listOf("7, 2, 500"),
)

class MigrationTest {
    private val folder = newTestFolder()
    private val file = (folder / "motif.db").toString()

    @AfterTest
    fun deleteFolder() = FileSystem.SYSTEM.deleteRecursively(folder)

    @Test
    fun `a file of version 1 keeps every row and gets two empty tables`() = runTest {
        createVersionOneFile()
        val rowsBefore = versionOneRows.keys.associateWith(::rowsOf)
        assertEquals(versionOneRows.mapValues { it.value.size }, rowsBefore.mapValues { it.value.size })

        openAndCloseDatabase()

        assertEquals(rowsBefore, versionOneRows.keys.associateWith(::rowsOf))
        assertEquals(emptyList(), rowsOf("tag_weights"))
        assertEquals(emptyList(), rowsOf("design_lessons"))
    }

    private fun createVersionOneFile() = useFile { connection ->
        versionOneSchema.forEach(connection::execSQL)
        versionOneRows.forEach { (table, rows) ->
            rows.forEach { connection.execSQL("INSERT INTO $table VALUES ($it)") }
        }
    }

    private suspend fun openAndCloseDatabase() {
        val database = Room.databaseBuilder<MotifDatabase>(name = file).setDriver(testDriver()).build()
        database.tasteDao().tagWeights()
        database.close()
    }

    private fun rowsOf(table: String): List<List<String?>> = useFile { connection ->
        connection.prepare("SELECT * FROM $table ORDER BY 1").use { statement ->
            buildList { while (statement.step()) add(statement.row()) }
        }
    }

    private fun SQLiteStatement.row(): List<String?> =
        List(getColumnCount()) { column -> if (isNull(column)) null else getText(column) }

    private fun <T> useFile(block: (SQLiteConnection) -> T): T = testDriver().open(file).use(block)
}
