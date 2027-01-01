package dev.taiphuong.motif.core.database

import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Test

class SchemaFileTest {
    private val tablesOfVersion1 = tablesOfVersion(1)
    private val tablesOfVersion2 = tablesOfVersion(2)
    private val tablesOfVersion3 = tablesOfVersion(3)
    private val tablesOfVersion4 = tablesOfVersion(4)
    private val tablesOfVersion5 = tablesOfVersion(5)

    @Test
    fun `version 1 has the three tables`() {
        assertEquals(setOf("designs", "collections", "collection_designs"), tablesOfVersion1.keys)
    }

    @Test
    fun `designs has every column of the brief`() {
        val expected = setOf(
            "id", "templateId", "componentType", "title", "tokensJson", "slotsJson", "tagsJson", "source",
            "parentId", "userPrompt", "feedId", "position", "createdAt", "seenAt", "bookmarkedAt", "hiddenAt",
            "thumbnailPath",
        )

        assertEquals(expected, tablesOfVersion1.getValue("designs").columnNames())
    }

    @Test
    fun `version 2 changes no table of version 1`() {
        assertEquals(tablesOfVersion1, tablesOfVersion2.filterKeys { it in tablesOfVersion1 })
    }

    @Test
    fun `version 2 adds the weights of the tags and the lessons of the designs`() {
        val newTables = tablesOfVersion2 - tablesOfVersion1.keys

        assertEquals(
            mapOf(
                "tag_weights" to setOf("kind", "tag", "pickedAt", "learned"),
                "design_lessons" to setOf("designId", "amount"),
            ),
            newTables.mapValues { (_, table) -> table.columnNames() },
        )
    }

    @Test
    fun `version 2 deletes a lesson together with its design`() {
        val createSql = tablesOfVersion2.getValue("design_lessons").getValue("createSql").jsonPrimitive.content

        assertTrue("ON DELETE CASCADE" in createSql)
    }

    @Test
    fun `version 3 only adds a column for the blocks of a design that can be empty`() {
        val designs = tablesOfVersion3.getValue("designs")
        val blocks = designs.getValue("fields").jsonArray.map { it.jsonObject }
            .single { it.getValue("columnName").jsonPrimitive.content == "blocksJson" }

        assertEquals(tablesOfVersion2 - "designs", tablesOfVersion3 - "designs")
        assertEquals(tablesOfVersion2.getValue("designs").columnNames() + "blocksJson", designs.columnNames())
        assertEquals("TEXT", blocks.getValue("affinity").jsonPrimitive.content)
        assertTrue("notNull" !in blocks)
    }

    @Test
    fun `version 4 only adds a column for the answers of a tag that starts at 0`() {
        val tagWeights = tablesOfVersion4.getValue("tag_weights")
        val answered = tagWeights.getValue("fields").jsonArray.map { it.jsonObject }
            .single { it.getValue("columnName").jsonPrimitive.content == "answered" }

        assertEquals(tablesOfVersion3 - "tag_weights", tablesOfVersion4 - "tag_weights")
        assertEquals(tablesOfVersion3.getValue("tag_weights").columnNames() + "answered", tagWeights.columnNames())
        assertEquals("REAL", answered.getValue("affinity").jsonPrimitive.content)
        assertEquals("true", answered.getValue("notNull").jsonPrimitive.content)
        assertEquals("0", answered.getValue("defaultValue").jsonPrimitive.content)
    }

    @Test
    fun `version 5 only adds the guesses without their text and without a link to the design`() {
        val guesses = tablesOfVersion5.getValue("guess_attempts")

        assertEquals(tablesOfVersion4, tablesOfVersion5 - "guess_attempts")
        assertEquals(
            setOf("id", "designId", "found", "total", "missedKinds", "createdAt"),
            guesses.columnNames(),
        )
        assertTrue("FOREIGN KEY" !in guesses.getValue("createSql").jsonPrimitive.content)
    }

    private fun tablesOfVersion(version: Int): Map<String, JsonObject> {
        val schemaFile = File("schemas/dev.taiphuong.motif.core.database.MotifDatabase/$version.json")
        return Json.parseToJsonElement(schemaFile.readText())
            .jsonObject.getValue("database")
            .jsonObject.getValue("entities")
            .jsonArray.map { it.jsonObject }
            .associateBy { it.getValue("tableName").jsonPrimitive.content }
    }

    private fun JsonObject.columnNames() =
        getValue("fields").jsonArray.map { it.jsonObject.getValue("columnName").jsonPrimitive.content }.toSet()
}
