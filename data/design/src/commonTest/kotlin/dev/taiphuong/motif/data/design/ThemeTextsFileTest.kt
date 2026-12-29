package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.data.design.mapper.parseThemeTexts
import dev.taiphuong.motif.domain.design.model.RawRecipe
import dev.taiphuong.motif.domain.design.rule.ValidationResult
import dev.taiphuong.motif.domain.design.rule.validateRecipe
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ThemeTextsFileTest {
    private val themes by lazy { parseThemeTexts(THEME_TEXTS_JSON).themes }

    private val setsWithTemplate by lazy {
        themes.flatMap { it.sets.entries }.flatMap { (template, sets) -> sets.map { template to it } }
    }

    @Test
    fun `every set has exactly the slots of its template and needs no repair`() {
        val templates = readManifests()

        setsWithTemplate.forEach { (template, set) ->
            val raw = RawRecipe(template, title = "Theme text", slots = set, tokens = emptyMap(), tags = emptyList())
            val result = assertIs<ValidationResult.Valid>(validateRecipe(raw, templates))

            assertEquals(templates.single { it.id == template }.slots.keys, set.keys, "$template: $set")
            assertEquals(emptyList(), result.repairs, "$template: $set")
        }
    }

    @Test
    fun `no template has the same set twice`() {
        assertEquals(setsWithTemplate.distinct(), setsWithTemplate)
    }
}
