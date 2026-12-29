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
