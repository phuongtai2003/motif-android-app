package dev.taiphuong.motif.domain.taste.rule

import dev.taiphuong.motif.domain.design.model.Palette
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.StylePreset
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TextTheme
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.TonePreset
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.TagKind
import kotlin.random.Random

private const val SAMPLE_TEMPLATE = "sampler_01"
private const val WELCOME_TEMPLATE = "music_card_03"
private const val SEED_OF_THE_SAMPLE = 1

internal data class SampleLook(val theme: TextTheme?, val style: StylePreset?, val tone: TonePreset?)

fun sampleDesign(material: DesignMaterial, picks: Picks, feel: Feel): Recipe {
    val firstTheme = picks.namesOf(TagKind.THEME).firstOrNull()
    val lastStyle = picks.namesOf(TagKind.STYLE).lastOrNull()
    val lastTone = picks.namesOf(TagKind.TONE).lastOrNull()
    val look = SampleLook(
        theme = material.texts.themes.find { it.name == firstTheme },
        style = material.presets.styles.find { it.name == lastStyle },
        tone = material.presets.tones.find { it.name == lastTone },
    )
    return material.sampleCard(look, feel, Random(SEED_OF_THE_SAMPLE))
}

fun welcomeDesign(material: DesignMaterial): Recipe {
    val template = material.templateWithId(WELCOME_TEMPLATE)
    return Recipe(
        template = template.id,
        title = template.component,
        slots = template.defaultSlots(),
        tokens = template.tokens,
        tags = emptyList(),
    )
}

internal fun DesignMaterial.sampleCard(look: SampleLook, feel: Feel, random: Random, textIndex: Int = 0): Recipe {
    val template = templateWithId(SAMPLE_TEMPLATE)
    return Recipe(
        template = template.id,
        title = template.component,
        slots = look.theme?.textsOf(template, textIndex) ?: template.defaultSlots(),
        tokens = template.tokensOf(look, feel, random),
        tags = listOfNotNull(look.theme?.name, look.style?.name, look.tone?.name),
    )
}

private fun DesignMaterial.templateWithId(id: String): TemplateManifest = templates.first { it.id == id }

private fun TemplateManifest.defaultSlots(): Map<String, String> = slots.mapValues { (_, slot) -> slot.default }

private fun TextTheme.textsOf(template: TemplateManifest, index: Int): Map<String, String> {
    val texts = sets.getValue(template.id)
    return texts[index % texts.size]
}

private fun TemplateManifest.tokensOf(look: SampleLook, feel: Feel, random: Random): Map<String, TokenValue> {
    val palette = look.tone?.palettes?.first() ?: ownPalette()
    if (look.style == null) return tokens + palette.colors
    return newTokens(tokens, look.style, palette, feel, random)
}

private fun TemplateManifest.ownPalette(): Palette = Palette(
    buildMap {
        tokens.forEach { (token, value) -> if (value is TokenValue.Color) put(token, value) }
    },
)
