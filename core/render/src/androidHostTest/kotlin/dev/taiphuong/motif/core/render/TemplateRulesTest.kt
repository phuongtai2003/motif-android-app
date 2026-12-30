package dev.taiphuong.motif.core.render

import dev.taiphuong.motif.core.render.templates.ctaButton01PreviewRecipe
import dev.taiphuong.motif.core.render.templates.musicCard03PreviewRecipe
import dev.taiphuong.motif.core.render.templates.sampler01PreviewRecipe
import dev.taiphuong.motif.domain.design.rule.STRONGEST_ACCENT_SHAPE_OPACITY
import java.lang.reflect.Modifier
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

class TemplateRulesTest {
    private val allowedImportPrefixes = listOf(
        "androidx.compose.animation.",
        "androidx.compose.foundation.",
        "androidx.compose.material3.",
        "androidx.compose.runtime.",
        "androidx.compose.ui.",
    )
    private val allowedImports = setOf(
        "dev.taiphuong.motif.core.designsystem.glassBlur",
        "dev.taiphuong.motif.core.designsystem.glassSource",
        "dev.taiphuong.motif.core.render.DesignTokens",
        "dev.taiphuong.motif.core.render.Slots",
        "dev.taiphuong.motif.core.render.part",
    )
    private val designTokenNames = DesignTokens::class.java.declaredFields
        .filterNot { Modifier.isStatic(it.modifiers) }
        .map { it.name }
        .toSet()
    private val previews = listOf(musicCard03PreviewRecipe, sampler01PreviewRecipe, ctaButton01PreviewRecipe)

    @Test
    fun `every template source has a manifest`() {
        assertTrue(templateFiles.isNotEmpty())
        assertEquals(templateFiles.map { it.sourceName }.toSet(), templateSourceNames)
    }

    @Test
    fun `templates import only Compose and the render and glass functions, one name at a time`() {
        assertNoOffenders { template ->
            template.source.lines()
                .filter { it.startsWith("import ") }
                .map { it.removePrefix("import ") }
                .filter { name ->
                    name.endsWith(".*") || (name !in allowedImports && allowedImportPrefixes.none(name::startsWith))
                }
        }
    }

    @Test
    fun `templates never name the app theme`() {
        assertNoOffenders { template -> template.source.lines().filter { "MaterialTheme" in it } }
    }

    @Test
    fun `a see-through accent is never stronger than the check of the text expects`() {
        val opacity = Regex("""t\.accent\.copy\(alpha = ([\d.]+)f""")
        assertNoOffenders { template ->
            opacity.findAll(template.source).map { it.groupValues[1] }
                .filter { it.toDouble() > STRONGEST_ACCENT_SHAPE_OPACITY }
                .toList()
        }
    }

    @Test
    fun `every part call has a line of its own`() {
        val wholeLine = Regex("""\.part\("\w+"(, "\w+")*\),?""")
        assertNoOffenders { template ->
            template.source.lines()
                .filter { Regex("""\bpart\(""").containsMatchIn(it) }
                .filterNot { wholeLine.matches(it.trim()) }
        }
    }

    @Test
    fun `tokens and slots are only read as t name and s name`() {
        val otherUse = Regex("""\bt\b(?!\.\w|: DesignTokens)|\bs\b(?!\[""]|: Slots)""")
        assertNoOffenders { template ->
            template.source.replace(Regex(""""[^"\n]*""""), "\"\"").lines().filter(otherUse::containsMatchIn)
        }
    }

    @Test
    fun `every token a template reads is a property of DesignTokens`() {
        assertNoOffenders { template -> tokensRead(template) - designTokenNames }
    }

    @Test
    fun `a template reads exactly the slots of its manifest`() {
        templateFiles.forEach { template ->
            val slotsRead = Regex("""\bs\["([^"]*)"]""").findAll(template.source).map { it.groupValues[1] }.toSet()
            assertEquals(template.defaults.slots.keys, slotsRead, template.id)
        }
    }

    @Test
    fun `a template reads exactly the tokens of its manifest`() {
        templateFiles.forEach { template ->
            val tokens = template.defaults.tokens.keys
            val read = tokensRead(template)
            val expected = tokens.map { if (it == "pressEase" || it == "pressDuration") "press" else it }.toSet()

            assertEquals(expected, read - "onPrimary", template.id)
            if ("onPrimary" in read) assertTrue("primary" in tokens, template.id)
        }
    }

    @Test
    fun `the sampler reads every property of DesignTokens`() {
        assertEquals(designTokenNames, tokensRead(templateFiles.single { it.id == "sampler_01" }))
    }

    @Test
    fun `the part names of a template are exactly the tokens of its manifest`() {
        templateFiles.forEach { template ->
            val names = Regex("""\.part\(([^)]*)\)""").findAll(template.source)
                .flatMap { call -> Regex(""""([^"]*)"""").findAll(call.groupValues[1]).map { it.groupValues[1] } }
                .toSet()
            assertEquals(template.defaults.tokens.keys, names, template.id)
        }
    }

    @Test
    fun `each preview draws the defaults of its manifest`() {
        assertEquals(templateFiles.map { it.defaults }.toSet(), previews.toSet())
    }

    private fun tokensRead(template: TemplateFile): Set<String> =
        Regex("""\bt\.(\w+)""").findAll(template.source).map { it.groupValues[1] }.toSet()

    private fun assertNoOffenders(find: (TemplateFile) -> Collection<String>) {
        val offenders = templateFiles.associate { it.sourceName to find(it) }.filterValues { it.isNotEmpty() }
        assertTrue(offenders.isEmpty(), "$offenders")
    }
}
