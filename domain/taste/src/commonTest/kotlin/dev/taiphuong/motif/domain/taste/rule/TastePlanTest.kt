package dev.taiphuong.motif.domain.taste.rule

import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleThemeTexts
import dev.taiphuong.motif.core.testing.fixture.sampler01
import dev.taiphuong.motif.core.testing.fixture.variedPresets
import dev.taiphuong.motif.domain.design.model.Palette
import dev.taiphuong.motif.domain.design.model.StylePreset
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.model.Tastes
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TastePlanTest {
    private val fourthStyle = StylePreset("editorial", ranges = emptyMap())
    private val fourthTone = variedPresets.tones.first().copy(
        name = "mono",
        palettes = variedPresets.tones.first().palettes.map {
            Palette(it.colors + ("bg" to it.colors.getValue("text")))
        },
    )
    private val presets =
        variedPresets.copy(styles = variedPresets.styles + fourthStyle, tones = variedPresets.tones + fourthTone)
    private val texts =
        sampleThemeTexts.copy(toneWords = sampleThemeTexts.toneWords + ("mono" to listOf("Smoky", "Steel")))
    private val material = DesignMaterial(listOf(musicCard03, sampler01, ctaButton01), presets, texts)

    @Test
    fun `5 designs have a picked style and a picked tone and any two of them differ`() {
        listOf(1, 3).forEach { count ->
            val styles = presets.styles.take(count).map { it.name }
            val tones = presets.tones.take(count).map { it.name }
            val tags = styles.map { Tag(TagKind.STYLE, it) } + tones.map { Tag(TagKind.TONE, it) }
            val tastes = Tastes(tags.associateWith { 11.0 })

            repeat(200) { seed ->
                val designs = planTaste(material, Picks(tags), tastes, Random(seed))

                assertEquals(5, designs.size)
                designs.map { it.tags }.forEach { (_, style, tone) -> assertTrue(style in styles && tone in tones) }
                val looks = designs.map { recipe ->
                    Triple(recipe.template, recipe.tokens.filterValues { it is TokenValue.Color }, recipe.tags[1])
                }
                assertEquals(looks.distinct(), looks, "seed $seed")
            }
        }
    }
}
