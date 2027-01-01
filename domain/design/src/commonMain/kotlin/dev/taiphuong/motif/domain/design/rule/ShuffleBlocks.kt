package dev.taiphuong.motif.domain.design.rule

import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.defaultTokens
import dev.taiphuong.motif.domain.design.blocks.readableTokens
import dev.taiphuong.motif.domain.design.blocks.textColors
import dev.taiphuong.motif.domain.design.blocks.toManifest
import dev.taiphuong.motif.domain.design.model.Presets
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.StylePreset
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.colorTokens
import kotlin.random.Random

private val loudStyles = setOf("brutalist", "retro", "playful")

internal fun shuffleBlocks(
    recipe: Recipe,
    blocks: BlockArrangement,
    locks: ShuffleLocks,
    presets: Presets,
    random: Random,
): ShuffleResult {
    val shownTokens = blocks.toManifest(recipe.title).tokens.keys
    val openTokens = defaultTokens.keys.filter { recipe.isOpen(it, locks) }.toSet()
    if (locks.areLooksLocked && shownTokens.none { it in openTokens }) return ShuffleResult.EverythingLocked

    val candidate = readableCandidate(
        candidatesOf(recipe, defaultTokens.keys, openTokens, presets, random),
        openTokens,
    )
    val newBlocks = if (locks.areLooksLocked) blocks else blocks.withRandomLooks(candidate.style, random)
    val manifest = newBlocks.toManifest(recipe.title)
    val newTokens = openTokens.filter { it in manifest.tokens }
    val shuffled = recipe.copy(
        tokens = candidate.tokens,
        tags = recipe.tagsWith(
            newStyle = candidate.style.takeIf { style ->
                !locks.areLooksLocked || newTokens.any { it in style.ranges }
            },
            newTone = candidate.tone.takeIf { newTokens.any { it in colorTokens } },
            presets = presets,
        ),
        blocks = newBlocks,
    )
    return ShuffleResult.Shuffled(shuffled, manifest)
}

fun BlockArrangement.withRandomLooks(style: StylePreset, random: Random): BlockArrangement {
    val allowsLoud = style.name in loudStyles
    return copy(
        looks = kinds.associateWith { kind ->
            looksFor(kind).filter { allowsLoud || !it.isLoud }.random(random)
        },
    )
}

private fun readableCandidate(candidates: List<Candidate>, openTokens: Set<String>): Candidate {
    val readable = candidates.firstOrNull { it.contrastOnPageAndPanel() >= MIN_TEXT_CONTRAST }
    if (readable != null) return readable
    val repaired = candidates.map { it.repaired(openTokens) }
    return repaired.firstOrNull { it.contrastOnPageAndPanel() >= MIN_TEXT_CONTRAST }
        ?: repaired.maxBy { it.contrastOnPageAndPanel() }
}

private fun Candidate.contrastOnPageAndPanel(): Double {
    val page = tokens.getValue("bg") as TokenValue.Color
    val text = tokens.getValue("text") as TokenValue.Color
    return minOf(contrastRatio(text.hex, page.hex), textContrast())
}

private fun Candidate.repaired(openTokens: Set<String>): Candidate = when {
    "text" !in openTokens -> this

    "surface" in openTokens -> copy(tokens = readableTokens(tokens))

    else -> {
        val choices = textColors.map { copy(tokens = tokens + ("text" to TokenValue.Color(it))) }
        choices.firstOrNull { it.contrastOnPageAndPanel() >= MIN_TEXT_CONTRAST }
            ?: choices.maxBy { it.contrastOnPageAndPanel() }
    }
}
