package dev.taiphuong.motif.domain.design.rule

import dev.taiphuong.motif.domain.design.model.Presets
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.StylePreset
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.TonePreset
import dev.taiphuong.motif.domain.design.model.colorTokens
import dev.taiphuong.motif.domain.design.model.usesToken
import kotlin.random.Random

private const val CONTRAST_WITHOUT_TEXT = 21.0

data class ShuffleLocks(
    val tokens: Set<String> = emptySet(),
    val isTemplateLocked: Boolean = true,
    val areLooksLocked: Boolean = false,
)

sealed interface ShuffleResult {
    data class Shuffled(val recipe: Recipe, val manifest: TemplateManifest) : ShuffleResult

    data object EverythingLocked : ShuffleResult
}

fun shuffleRecipe(
    recipe: Recipe,
    locks: ShuffleLocks,
    templates: List<TemplateManifest>,
    presets: Presets,
    random: Random,
): ShuffleResult =
    if (recipe.blocks == null) {
        shuffleTemplate(recipe, locks, templates, presets, random)
    } else {
        shuffleBlocks(recipe, recipe.blocks, locks, presets, random)
    }

private fun shuffleTemplate(
    recipe: Recipe,
    locks: ShuffleLocks,
    templates: List<TemplateManifest>,
    presets: Presets,
    random: Random,
): ShuffleResult {
    val templateChoices = templateChoices(recipe, locks, templates)
    val manifest = templateChoices.random(random)
    val openTokens = manifest.tokens.keys.filter { recipe.isOpen(it, locks) }.toSet()
    if (openTokens.isEmpty() && templateChoices.size == 1) return ShuffleResult.EverythingLocked

    val candidates = candidatesOf(recipe, manifest.tokens.keys, openTokens, presets, random)
    val candidate = candidates.firstOrNull { it.textContrast() >= MIN_TEXT_CONTRAST }
        ?: mostReadable(candidates, openTokens)
    val shuffled = recipe.copy(
        template = manifest.id,
        slots = if (manifest.id == recipe.template) recipe.slots else manifest.slots.mapValues { it.value.default },
        tokens = candidate.tokens,
        tags = recipe.tagsWith(
            newStyle = candidate.style.takeIf { style -> openTokens.any { it in style.ranges } },
            newTone = candidate.tone.takeIf { openTokens.any { it in colorTokens } },
            presets = presets,
        ),
    )
    return ShuffleResult.Shuffled(shuffled, manifest)
}

private fun templateChoices(
    recipe: Recipe,
    locks: ShuffleLocks,
    templates: List<TemplateManifest>,
): List<TemplateManifest> {
    val current = templates.first { it.id == recipe.template }
    return if (locks.isTemplateLocked) listOf(current) else templates.filter { it.type == current.type }
}

internal fun Recipe.isOpen(token: String, locks: ShuffleLocks): Boolean {
    val isNew = token !in tokens
    return isNew || (token !in locks.tokens && usesToken(token))
}

internal data class Candidate(val style: StylePreset, val tone: TonePreset, val tokens: Map<String, TokenValue>) {
    fun textContrast(): Double {
        val text = tokens["text"] as? TokenValue.Color ?: return CONTRAST_WITHOUT_TEXT
        val behind = colorBehindText(tokens) ?: return CONTRAST_WITHOUT_TEXT
        return contrastRatio(text.hex, behind)
    }

    fun withReadableText(): Candidate {
        val behind = colorBehindText(tokens) ?: return this
        return copy(tokens = tokens + ("text" to TokenValue.Color(strongestTextColor(behind))))
    }
}

private fun mostReadable(candidates: List<Candidate>, openTokens: Set<String>): Candidate =
    if ("text" in openTokens) candidates.first().withReadableText() else candidates.maxBy { it.textContrast() }

internal fun candidatesOf(
    recipe: Recipe,
    tokenNames: Set<String>,
    openTokens: Set<String>,
    presets: Presets,
    random: Random,
): List<Candidate> {
    val candidates = presets.styles.flatMap { style ->
        presets.tones.map { tone ->
            val palette = tone.palettes.random(random)
            val tokens = tokenNames.associateWith { token ->
                if (token in openTokens) newValue(token, style, palette, random) else recipe.tokens.getValue(token)
            }
            Candidate(style, tone, tokens)
        }
    }
    return candidates.shuffled(random)
}

internal fun Recipe.tagsWith(newStyle: StylePreset?, newTone: TonePreset?, presets: Presets): List<String> {
    val replacedTags = buildSet {
        if (newStyle != null) addAll(presets.styles.map { it.name })
        if (newTone != null) addAll(presets.tones.map { it.name })
    }
    return (listOfNotNull(newStyle?.name, newTone?.name) + (tags - replacedTags)).take(MAX_TAGS)
}
