package dev.taiphuong.motif.domain.generation.arrange

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.model.Palette
import dev.taiphuong.motif.domain.design.model.ReadyMade
import kotlin.random.Random

private const val EXAMPLES_IN_A_PROMPT = 2
private const val SCREENS_TO_PICK_FROM = 6
private const val COST_OF_A_KIND_THAT_IS_NOT_OFFERED = 0.6

internal data class ArrangeExample(val design: ReadyMade, val palette: Palette)

internal fun pickExamples(
    request: ArrangeRequest,
    kinds: List<BlockKind>,
    readyMade: List<ReadyMade>,
    palettes: List<Palette>,
    random: Random,
): List<ArrangeExample> {
    val shuffled = readyMade
        .filter { it.blocks.type == request.type && it.blocks.widget == request.widget && it.subject != request.text }
        .shuffled(random)
    val candidates = if (request.type == ComponentType.SCREEN) shuffled.closestTo(kinds, random) else shuffled
    return candidates.distinctBy { it.theme }
        .take(EXAMPLES_IN_A_PROMPT)
        .map { ArrangeExample(it, palettes.random(random)) }
}

private fun List<ReadyMade>.closestTo(kinds: List<BlockKind>, random: Random): List<ReadyMade> =
    sortedByDescending { it.closenessTo(kinds) }.take(SCREENS_TO_PICK_FROM).shuffled(random)

private fun ReadyMade.closenessTo(kinds: List<BlockKind>): Double {
    val (offered, notOffered) = blocks.kinds.partition { it in kinds }
    return offered.size - COST_OF_A_KIND_THAT_IS_NOT_OFFERED * notOffered.size
}
