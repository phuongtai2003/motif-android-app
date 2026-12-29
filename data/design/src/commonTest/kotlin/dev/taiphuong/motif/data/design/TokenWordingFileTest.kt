package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.data.design.mapper.parseTokenWording
import dev.taiphuong.motif.domain.design.model.TokenPhrase
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenWording
import dev.taiphuong.motif.domain.design.model.sharedTokens
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class TokenWordingFileTest {
    private val json = TOKENS_JSON
    private val wording by lazy { parseTokenWording(json) }

    @Test
    fun `the file describes exactly the shared tokens`() {
        assertEquals(sharedTokens.keys, wording.keys)
        assertEquals(13, wording.size)
    }

    @Test
    fun `type and range and options equal the shared tokens`() {
        val specs = Json.parseToJsonElement(json).jsonObject.mapValues { (_, value) ->
            val token = value.jsonObject
            when (token.getValue("type").jsonPrimitive.content) {
                "color" -> TokenSpec.Color

                "number" -> TokenSpec.Number(
                    min = token.getValue("min").jsonPrimitive.int,
                    max = token.getValue("max").jsonPrimitive.int,
                )

                else -> TokenSpec.Option(token.getValue("options").jsonArray.map { it.jsonPrimitive.content })
            }
        }

        assertEquals(sharedTokens, specs)
    }

    @Test
    fun `number phrases rise and end at the largest value and every option has a phrase`() {
        sharedTokens.forEach { (name, spec) ->
            val phrases = wording.getValue(name).phrases
            when (spec) {
                TokenSpec.Color -> assertEquals(1, phrases.size, name)

                is TokenSpec.Number -> {
                    val limits = phrases.map { checkNotNull(it.max) { name } }
                    assertEquals(limits.distinct().sorted(), limits, name)
                    assertEquals(spec.max, limits.last(), name)
                }

                is TokenSpec.Option -> assertEquals(spec.options, phrases.map { it.option }, name)
            }
        }
    }

    @Test
    fun `a placeholder in a phrase is value or name for a color or a shared token`() {
        wording.forEach { (name, token) ->
            val own = if (sharedTokens[name] == TokenSpec.Color) setOf("value", "name") else setOf("value")
            token.phrases.forEach { phrase ->
                Regex("""\{(\w*)\}""").findAll(phrase.text).forEach {
                    assertContains(own + sharedTokens.keys, it.groupValues[1], "$name: ${phrase.text}")
                }
            }
        }
    }

    @Test
    fun `units and phrases are read`() {
        assertEquals("px", wording.getValue("radius").unit)
        assertEquals("%", wording.getValue("surfaceAlpha").unit)
        assertEquals("ms", wording.getValue("pressDuration").unit)
        assertEquals(TokenWording(unit = "", phrases = listOf(TokenPhrase("{name} ({value})"))), wording["primary"])
        assertEquals(TokenPhrase("sharp corners", max = 4), wording.getValue("radius").phrases.first())
        assertEquals(TokenPhrase("a monospace font", option = "mono"), wording.getValue("font").phrases.last())
    }

    @Test
    fun `a token without phrases fails and is named`() {
        val message = assertFailsWith<IllegalArgumentException> {
            parseTokenWording("""{ "radius": { "type": "number" } }""")
        }.message.orEmpty()

        assertTrue("radius" in message && "phrases" in message, message)
    }
}
