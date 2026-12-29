package dev.taiphuong.motif.domain.taste.model

import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.samplePresets
import dev.taiphuong.motif.core.testing.fixture.sampleThemeTexts
import kotlin.test.Test
import kotlin.test.assertFailsWith

class DesignMaterialTest {
    @Test
    fun `a template without texts is refused`() {
        val templates = listOf(musicCard03, musicCard03.copy(id = "music_card_04"))

        assertFailsWith<IllegalArgumentException> { DesignMaterial(templates, samplePresets, sampleThemeTexts) }
    }

    @Test
    fun `a tone without words is refused`() {
        val texts = sampleThemeTexts.copy(toneWords = sampleThemeTexts.toneWords - "warm")

        assertFailsWith<IllegalArgumentException> { DesignMaterial(listOf(musicCard03), samplePresets, texts) }
    }
}
