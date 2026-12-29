package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.data.design.mapper.parseTokenWording
import dev.taiphuong.motif.domain.design.model.CompiledPrompt
import dev.taiphuong.motif.domain.design.model.PromptSegment
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.sharedTokens
import dev.taiphuong.motif.domain.design.rule.compilePrompt
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class PromptCoverageTest {
    private val manifests = readManifests()
    private val wording = parseTokenWording(TOKENS_JSON)

    private fun compile(manifest: TemplateManifest, tokens: Map<String, TokenValue> = emptyMap()): CompiledPrompt =
        compilePrompt(
            recipe = Recipe(manifest.id, "Slow Harbor", emptyMap(), tokens, emptyList()),
            manifest = manifest,
            wording = wording,
            includeScreenSizes = true,
        )

    @Test
    fun `every token of a template has a phrase except the press duration`() {
        assertEquals(3, manifests.size)
        manifests.forEach { manifest ->
            val tokens = compile(manifest).segments.filterIsInstance<PromptSegment.Phrase>().map { it.token }.toSet()

            assertEquals(manifest.tokens.keys - "pressDuration", tokens, manifest.id)
        }
    }

    @Test
    fun `the press duration is in the prompt unless the press is springy`() {
        manifests.forEach { manifest ->
            listOf("spring", "smooth", "linear").forEach { ease ->
                val tokens = mapOf("pressEase" to TokenValue.Option(ease), "pressDuration" to TokenValue.Number(345))

                assertEquals(ease != "spring", "345ms" in compile(manifest, tokens).text, "${manifest.id} $ease")
            }
        }
    }

    @Test
    fun `the smallest and largest value of every number and every option compile with no braces left`() {
        manifests.forEach { manifest ->
            manifest.tokens.keys.flatMap { token -> edgeValues(token).map { token to it } }.forEach { change ->
                val text = compile(manifest, mapOf(change)).text

                assertFalse('{' in text || '}' in text, "${manifest.id} $change: $text")
            }
        }
    }

    @Test
    fun `no sentence starts with a placeholder`() {
        manifests.forEach { manifest ->
            assertFalse(Regex("""(^|[.!?]\s+)\{""").containsMatchIn(manifest.prompt), manifest.id)
            assertContains(compile(manifest).text, manifest.responsivePrompt)
        }
    }

    private fun edgeValues(token: String): List<TokenValue> = when (val spec = sharedTokens.getValue(token)) {
        TokenSpec.Color -> listOf(TokenValue.Color("#000000"), TokenValue.Color("#FFFFFF"))
        is TokenSpec.Number -> listOf(TokenValue.Number(spec.min), TokenValue.Number(spec.max))
        is TokenSpec.Option -> spec.options.map { TokenValue.Option(it) }
    }
}
