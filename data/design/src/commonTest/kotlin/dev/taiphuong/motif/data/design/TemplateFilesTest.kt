package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.data.design.mapper.parseTemplateManifest
import dev.taiphuong.motif.domain.design.model.ComponentType
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class TemplateFilesTest {
    private val validJson = """
        {
          "id": "test_date_01",
          "type": "date_picker",
          "component": "test date picker",
          "styles": ["minimal"],
          "slots": { "title": { "maxLength": 24, "default": "Slow Harbor" } },
          "tokens": { "bg": "#1B1740", "radius": 28, "font": "sans" },
          "prompt": "Design a date picker on {bg} with {radius} and {font}.",
          "responsivePrompt": "Keep it at most 320px wide.",
          "vaguePrompt": "Design a nice date picker.",
          "note": "ignored"
        }
    """.trimIndent()

    private fun assertRejected(json: String, vararg expected: String) {
        val message = assertFailsWith<IllegalArgumentException> { parseTemplateManifest(json) }.message.orEmpty()
        expected.forEach { assertContains(message, it) }
    }

    @Test
    fun `every template file parses and is named after its id and the ids are the known templates`() {
        val ids = TEMPLATE_JSON_BY_FILE.map { (file, json) ->
            parseTemplateManifest(json).id.also { assertEquals(file, "$it.json") }
        }

        assertEquals(setOf("music_card_03", "sampler_01", "cta_button_01"), ids.toSet())
    }

    @Test
    fun `a type in two words is read and an extra key is ignored`() {
        assertEquals(ComponentType.DATE_PICKER, parseTemplateManifest(validJson).type)
    }

    @Test
    fun `a missing key fails and names the key and the template`() {
        listOf(
            "type",
            "component",
            "styles",
            "slots",
            "tokens",
            "prompt",
            "responsivePrompt",
            "vaguePrompt",
        ).forEach { key ->
            assertRejected(validJson.replace("\"$key\":", "\"other\":"), key, "test_date_01")
        }
        assertRejected(validJson.replace("\"id\":", "\"other\":"), "id")
    }

    @Test
    fun `an unknown token fails and names the token and the template`() {
        assertRejected(validJson.replace("\"radius\": 28", "\"glow\": 28"), "glow", "test_date_01")
    }

    @Test
    fun `a value of the wrong kind fails and names the token and the template`() {
        assertRejected(validJson.replace("\"radius\": 28", "\"radius\": \"28\""), "radius", "test_date_01")
        assertRejected(validJson.replace("\"radius\": 28", "\"radius\": 28.5"), "radius", "test_date_01")
        assertRejected(validJson.replace("\"font\": \"sans\"", "\"font\": 1"), "font", "test_date_01")
        assertRejected(validJson.replace("\"#1B1740\"", "\"violet\""), "violet", "test_date_01")
    }

    @Test
    fun `an unknown type fails and names the template`() {
        assertRejected(validJson.replace("\"date_picker\"", "\"carousel\""), "carousel", "test_date_01")
    }

    @Test
    fun `music_card_03 has the values Milestone 0 measured in the same order`() {
        val fromFile = readManifests().single { it.id == "music_card_03" }

        assertEquals(musicCard03, fromFile)
        assertEquals(musicCard03.tokens.toList(), fromFile.tokens.toList())
        assertEquals(musicCard03.slots.toList(), fromFile.slots.toList())
    }

    @Test
    fun `every prompt names every token except the press duration`() {
        val manifests = readManifests()

        assertTrue(manifests.isNotEmpty())
        manifests.forEach { manifest ->
            val placeholders = Regex("""\{(\w+)\}""").findAll(manifest.prompt).map { it.groupValues[1] }.toSet()

            assertEquals(manifest.tokens.keys - "pressDuration", placeholders, manifest.id)
            if ("pressDuration" in manifest.tokens) assertContains(manifest.tokens.keys, "pressEase", manifest.id)
        }
    }
}
