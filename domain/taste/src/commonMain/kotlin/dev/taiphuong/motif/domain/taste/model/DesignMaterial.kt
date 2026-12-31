package dev.taiphuong.motif.domain.taste.model

import dev.taiphuong.motif.domain.design.model.Presets
import dev.taiphuong.motif.domain.design.model.ReadyMade
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.ThemeTexts

data class DesignMaterial(
    val templates: List<TemplateManifest>,
    val presets: Presets,
    val texts: ThemeTexts,
    val readyMade: List<ReadyMade> = emptyList(),
) {
    init {
        templates.forEach { template ->
            require(texts.themes.any { template.id in it.sets }) { "No theme has texts for template ${template.id}." }
        }
        presets.tones.forEach { tone ->
            require(tone.name in texts.toneWords) { "Tone ${tone.name} has no words for a name." }
        }
    }
}
