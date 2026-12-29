package dev.taiphuong.motif.domain.taste.rule

import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.design.model.Palette
import dev.taiphuong.motif.domain.design.model.StylePreset
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TextTheme
import dev.taiphuong.motif.domain.design.model.TonePreset
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import kotlin.random.Random

private const val DESIGNS_WITHOUT_REPEAT = 30

internal data class Combo(
    val template: TemplateManifest,
    val style: StylePreset,
    val tone: TonePreset,
    val palette: Palette,
) {
    val pair: UsedPair get() = UsedPair(template, palette)
}

internal data class UsedPair(val template: TemplateManifest, val palette: Palette?)

internal class ComboPicker(
    private val material: DesignMaterial,
    type: ComponentType?,
    private val storedPairs: List<UsedPair>,
    private val random: Random,
) {
    private val templates = material.templates.filter { type == null || it.type == type }

    init {
        require(templates.isNotEmpty()) { "No template has the type $type." }
    }

    fun pickCombo(weights: Map<Tag, Double>, page: List<Combo>): Combo {
        val style = material.presets.styles.pickByWeight(random) { weights.weightOf(TagKind.STYLE, it.name) }
        val tone = material.presets.tones.pickByWeight(random) { weights.weightOf(TagKind.TONE, it.name) }
        val usedPairs = page.asReversed().map { it.pair } + storedPairs
        val combos = templatesAfter(usedPairs).flatMap { template ->
            tone.palettes.map { Combo(template, style, tone, it) }
        }
        return combos.shuffled(random).minWith(bestFirst(page, usedPairs.take(DESIGNS_WITHOUT_REPEAT)))
    }

    fun pickTheme(weights: Map<Tag, Double>, template: TemplateManifest): TextTheme =
        material.texts.themes.filter { template.id in it.sets }
            .pickByWeight(random) { weights.weightOf(TagKind.THEME, it.name) }

    private fun templatesAfter(usedPairs: List<UsedPair>): List<TemplateManifest> {
        val templateBefore = usedPairs.firstOrNull { it.template in templates }?.template
        return templates.filter { it != templateBefore }.ifEmpty { templates }
    }

    private fun bestFirst(page: List<Combo>, recentPairs: List<UsedPair>): Comparator<Combo> =
        compareBy<Combo> { combo -> page.any { it.pair == combo.pair && it.style == combo.style } }
            .thenByDescending { recentPairs.designsSinceUseOf(it.pair) }
            .thenByDescending { combo -> combo.tone.palettes.count { UsedPair(combo.template, it) !in recentPairs } }
}
