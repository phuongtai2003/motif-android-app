package dev.taiphuong.motif.domain.design.rule

import dev.taiphuong.motif.domain.design.model.Palette
import dev.taiphuong.motif.domain.design.model.Presets
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.StylePreset
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.TonePreset
import dev.taiphuong.motif.domain.design.model.colorTokens
import dev.taiphuong.motif.domain.design.model.sharedTokens
import dev.taiphuong.motif.domain.design.model.usesToken
import kotlin.random.Random

private const val BLACK = "#000000"
private const val WHITE = "#FFFFFF"
private const val CONTRAST_WITHOUT_TEXT = 21.0

data class ShuffleLocks(val tokens: Set<String> = emptySet(), val isTemplateLocked: Boolean = true)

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
): ShuffleResult {
    val templateChoices = templateChoices(recipe, locks, templates)
    val manifest = templateChoices.random(random)
    val openTokens = manifest.tokens.keys.filter { recipe.isOpen(it, locks) }.toSet()
    if (openTokens.isEmpty() && templateChoices.size == 1) return ShuffleResult.EverythingLocked

    val shuffle = Shuffle(recipe, manifest, openTokens, random)
    val candidate = shuffle.pickCandidate(presets)
    return ShuffleResult.Shuffled(shuffle.recipeOf(candidate, presets), manifest)
}

private fun templateChoices(
    recipe: Recipe,
    locks: ShuffleLocks,
    templates: List<TemplateManifest>,
): List<TemplateManifest> {
    val current = templates.first { it.id == recipe.template }
    return if (locks.isTemplateLocked) listOf(current) else templates.filter { it.type == current.type }
}

private fun Recipe.isOpen(token: String, locks: ShuffleLocks): Boolean {
    val isNew = token !in tokens
    return isNew || (token !in locks.tokens && usesToken(token))
}

private data class Candidate(val style: StylePreset, val tone: TonePreset, val tokens: Map<String, TokenValue>) {
    fun textContrast(): Double {
        val text = tokens["text"] as? TokenValue.Color ?: return CONTRAST_WITHOUT_TEXT
        val behind = colorBehindText(tokens) ?: return CONTRAST_WITHOUT_TEXT
        return contrastRatio(text.hex, behind)
    }

    fun withReadableText(): Candidate {
        val behind = colorBehindText(tokens) ?: return this
        val readable = listOf(readableTextColor(behind), BLACK, WHITE)
            .first { contrastRatio(it, behind) >= MIN_TEXT_CONTRAST }
        return copy(tokens = tokens + ("text" to TokenValue.Color(readable)))
    }
}

private class Shuffle(
    private val recipe: Recipe,
    private val manifest: TemplateManifest,
    private val openTokens: Set<String>,
    private val random: Random,
) {
    fun pickCandidate(presets: Presets): Candidate {
        val candidates = presets.styles
            .flatMap { style -> presets.tones.map { tone -> candidateOf(style, tone) } }
            .shuffled(random)
        return candidates.firstOrNull { it.textContrast() >= MIN_TEXT_CONTRAST }
            ?: mostReadable(candidates)
    }

    fun recipeOf(candidate: Candidate, presets: Presets): Recipe = recipe.copy(
        template = manifest.id,
        slots = if (manifest.id == recipe.template) recipe.slots else manifest.slots.mapValues { it.value.default },
        tokens = candidate.tokens,
        tags = tagsOf(candidate, presets),
    )

    private fun mostReadable(candidates: List<Candidate>): Candidate =
        if ("text" in openTokens) candidates.first().withReadableText() else candidates.maxBy { it.textContrast() }

    private fun candidateOf(style: StylePreset, tone: TonePreset): Candidate {
        val palette = tone.palettes.random(random)
        val tokens = manifest.tokens.keys.associateWith { token ->
            if (token in openTokens) newValue(token, style, palette) else recipe.tokens.getValue(token)
        }
        return Candidate(style, tone, tokens)
    }

    private fun newValue(token: String, style: StylePreset, palette: Palette): TokenValue =
        when (val range = style.ranges[token] ?: sharedTokens.getValue(token)) {
            TokenSpec.Color -> palette.colors.getValue(token)
            is TokenSpec.Number -> TokenValue.Number((range.min..range.max).random(random))
            is TokenSpec.Option -> TokenValue.Option(range.options.random(random))
        }

    private fun tagsOf(candidate: Candidate, presets: Presets): List<String> {
        val hasStyleValue = openTokens.any { it in candidate.style.ranges }
        val hasToneColor = openTokens.any { it in colorTokens }
        val newTags = listOfNotNull(
            candidate.style.name.takeIf { hasStyleValue },
            candidate.tone.name.takeIf { hasToneColor },
        )
        val replacedTags = buildSet {
            if (hasStyleValue) addAll(presets.styles.map { it.name })
            if (hasToneColor) addAll(presets.tones.map { it.name })
        }
        return (newTags + (recipe.tags - replacedTags)).take(MAX_TAGS)
    }
}
