package dev.taiphuong.motif.domain.taste.rule

import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.core.testing.fixture.sampleThemeTexts
import dev.taiphuong.motif.core.testing.fixture.variedPresets
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import kotlin.test.Test
import kotlin.test.assertEquals

class TasteTagsTest {
    private val recipe = sampleDesign(id = 1, title = "Slow Harbor").recipe

    @Test
    fun `the theme and style and tone are found in any order and an unknown tag is left out`() {
        val tags = recipe.copy(tags = listOf("neon", "calm", "music", "retro"))
            .tasteTags(variedPresets, sampleThemeTexts)

        assertEquals(
            setOf(Tag(TagKind.THEME, "music"), Tag(TagKind.STYLE, "retro"), Tag(TagKind.TONE, "neon")),
            tags,
        )
    }
}
