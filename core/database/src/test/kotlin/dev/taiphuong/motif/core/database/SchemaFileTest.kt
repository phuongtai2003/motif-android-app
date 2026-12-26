package dev.taiphuong.motif.core.database

import java.io.File
import kotlin.test.assertEquals
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Test

class SchemaFileTest {
    private val schemaFile = File("schemas/dev.taiphuong.motif.core.database.MotifDatabase/1.json")
    private val columnsByTable = Json.parseToJsonElement(schemaFile.readText())
        .jsonObject.getValue("database")
        .jsonObject.getValue("entities")
        .jsonArray.map { it.jsonObject }
        .associate { table -> table.text("tableName") to table.columnNames() }

    @Test
    fun `version 1 has the three tables`() {
        assertEquals(setOf("designs", "collections", "collection_designs"), columnsByTable.keys)
    }

    @Test
    fun `designs has every column of the brief`() {
        val expected = setOf(
            "id", "templateId", "componentType", "title", "tokensJson", "slotsJson", "tagsJson", "source",
            "parentId", "userPrompt", "feedId", "position", "createdAt", "seenAt", "bookmarkedAt", "hiddenAt",
            "thumbnailPath",
        )

        assertEquals(expected, columnsByTable["designs"])
    }

    private fun JsonObject.text(key: String) = getValue(key).jsonPrimitive.content

    private fun JsonObject.columnNames() = getValue("fields").jsonArray.map { it.jsonObject.text("columnName") }.toSet()
}
