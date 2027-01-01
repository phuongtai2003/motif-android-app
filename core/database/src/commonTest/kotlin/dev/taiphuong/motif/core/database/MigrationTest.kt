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

private val versionTwoRows = versionOneRows + mapOf(
    "design_lessons" to listOf("2, 0.5"),
    "tag_weights" to listOf(
        "'STYLE', 'minimal', 600, 1.5",
        "'THEME', 'music', NULL, 0.0",
        "'THEME_ANSWER', 'travel', NULL, 0.5",
        "'STYLE_ANSWER', 'neon', NULL, 0.5",
        "'TONE', 'neon', NULL, 2.0",
        "'TONE', 'warm', 610, -0.25",
        "'TONE_ANSWER', 'warm', NULL, 1.0",
        "'MOOD_ANSWER', 'calm', NULL, 0.5",
    ),
)

private val versionThreeRows = versionTwoRows + mapOf(
    "designs" to versionOneRows.getValue("designs").map { "$it, NULL" } +
        (
            "4, 'arranged', 'SCREEN', 'Arranged', '{}', '{}', '[]', 'CREATED', " +
                "NULL, 'a calm screen', NULL, NULL, 320, 330, 340, NULL, NULL, '[{\"kind\":\"title\"}]'"
            ),
)

private val versionFourRows = versionThreeRows + mapOf(
    "tag_weights" to listOf(
        "'STYLE', 'minimal', 600, 1.5, 0.0",
        "'TONE', 'warm', 610, -0.25, 1.0",
    ),
)

private val tagWeightsWithAnswers = listOf(
    listOf("STYLE", "minimal", "600", "1.5", "0.0"),
    listOf("STYLE", "neon", null, "0.0", "0.5"),
    listOf("THEME", "music", null, "0.0", "0.0"),
    listOf("THEME", "travel", null, "0.0", "0.5"),
    listOf("TONE", "neon", null, "2.0", "0.0"),
    listOf("TONE", "warm", "610", "-0.25", "1.0"),
)

class MigrationTest {
    private val folder = newTestFolder()
    private val file = (folder / "motif.db").toString()

    @AfterTest
    fun deleteFolder() = FileSystem.SYSTEM.deleteRecursively(folder)

    @Test
    fun `a file of version 1 keeps every row and gets two empty tables`() = runTest {
        assertOtherRowsStay(versionOneSchema, versionOneRows, newColumnsOfDesigns = listOf(null))

        assertEquals(emptyList(), rowsOf("tag_weights"))
        assertEquals(emptyList(), rowsOf("design_lessons"))
    }

    @Test
    fun `a file of version 2 keeps every row and its answers move to their tags`() = runTest {
        assertOtherRowsStay(versionTwoSchema, versionTwoRows, newColumnsOfDesigns = listOf(null))

        assertEquals(tagWeightsWithAnswers, rowsOf("tag_weights"))
    }

    @Test
    fun `a file of version 3 keeps every row and its answers move to their tags`() = runTest {
        assertOtherRowsStay(versionThreeSchema, versionThreeRows, newColumnsOfDesigns = emptyList())

        assertEquals(tagWeightsWithAnswers, rowsOf("tag_weights"))
    }

    @Test
    fun `a file of version 4 keeps every row and gets an empty table for the guesses`() = runTest {
        assertOtherRowsStay(versionFourSchema, versionFourRows, newColumnsOfDesigns = emptyList())

        assertEquals(
            listOf(listOf("STYLE", "minimal", "600", "1.5", "0.0"), listOf("TONE", "warm", "610", "-0.25", "1.0")),
            rowsOf("tag_weights"),
        )
        assertEquals(emptyList(), rowsOf("guess_attempts"))
    }

    private suspend fun assertOtherRowsStay(
        schema: List<String>,
        rows: Map<String, List<String>>,
        newColumnsOfDesigns: List<String?>,
    ) {
        createFile(schema, rows)
        val otherTables = rows.keys - "tag_weights"
        val rowsBefore = otherTables.associateWith(::rowsOf)
        assertEquals(otherTables.associateWith { rows.getValue(it).size }, rowsBefore.mapValues { it.value.size })

        openAndCloseDatabase()

        val designs = rowsBefore.getValue("designs").map { it + newColumnsOfDesigns }
        assertEquals(rowsBefore + ("designs" to designs), otherTables.associateWith(::rowsOf))
    }

    private fun createFile(schema: List<String>, rowsOfTables: Map<String, List<String>>) = useFile { connection ->
        schema.forEach(connection::execSQL)
        rowsOfTables.forEach { (table, rows) ->
            rows.forEach { connection.execSQL("INSERT INTO $table VALUES ($it)") }
        }
    }

    private suspend fun openAndCloseDatabase() {
        val database = Room.databaseBuilder<MotifDatabase>(name = file).setDriver(testDriver()).build()
        database.tasteDao().tagWeights()
        database.close()
    }

    private fun rowsOf(table: String): List<List<String?>> = useFile { connection ->
        connection.prepare("SELECT * FROM $table ORDER BY 1, 2").use { statement ->
            buildList { while (statement.step()) add(statement.row()) }
        }
    }

    private fun SQLiteStatement.row(): List<String?> =
        List(getColumnCount()) { column -> if (isNull(column)) null else getText(column) }

    private fun <T> useFile(block: (SQLiteConnection) -> T): T = testDriver().open(file).use(block)
}
