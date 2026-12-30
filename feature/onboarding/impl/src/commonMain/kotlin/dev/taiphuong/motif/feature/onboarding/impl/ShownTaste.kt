package dev.taiphuong.motif.feature.onboarding.impl

import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TonePreset
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.rule.sampleDesign

internal data class ShownTaste(
    val options: TasteOptions = TasteOptions(),
    val picks: Picks = Picks(),
    val feel: Feel = Feel(),
    val sample: Recipe? = null,
    val styleSamples: Map<String, Recipe> = emptyMap(),
)

internal data class TasteOptions(
    val themes: List<String> = emptyList(),
    val styles: List<String> = emptyList(),
    val tones: List<TonePreset> = emptyList(),
)

internal fun DesignMaterial.shownTaste(picks: Picks, feel: Feel) = ShownTaste(
    options = tasteOptions(),
    picks = picks,
    feel = feel,
    sample = sampleDesign(this, picks, feel),
    styleSamples = styleSamples(picks, feel),
)

private fun DesignMaterial.tasteOptions() = TasteOptions(
    themes = texts.themes.map { it.name },
    styles = presets.styles.map { it.name },
    tones = presets.tones,
)

private fun DesignMaterial.styleSamples(picks: Picks, feel: Feel): Map<String, Recipe> {
    val otherPicks = picks.tags.filter { it.kind != TagKind.STYLE }
    return presets.styles.associate { style ->
        style.name to sampleDesign(this, Picks(otherPicks + Tag(TagKind.STYLE, style.name)), feel)
    }
}
