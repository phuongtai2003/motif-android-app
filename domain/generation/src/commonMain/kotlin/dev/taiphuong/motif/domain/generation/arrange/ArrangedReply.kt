package dev.taiphuong.motif.domain.generation.arrange

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.addRow
import dev.taiphuong.motif.domain.design.blocks.fitIntoPage
import dev.taiphuong.motif.domain.design.blocks.readBlocks
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.rule.cutTo
import dev.taiphuong.motif.domain.design.rule.onlyBlocksOfType
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.readWidget
import dev.taiphuong.motif.domain.generation.engine.EngineReply

private const val FEWEST_BLOCKS_OF_A_SCREEN = 3
private const val LONGEST_NAME = 60
private const val NAME_KEY = "name"
private const val HEADING_KEY = "title"
private const val COLORS_KEY = "colors"

private val actions = setOf(BlockKind.BUTTON, BlockKind.SECOND_BUTTON)
internal val hexColor = Regex("#[0-9A-Fa-f]{6}")

fun EngineReply.Text.wholeLines(maxOutputTokens: Int): String {
    val isCut = stats != null && stats.outputTokens >= maxOutputTokens
    return if (isCut) text.lines().dropLast(1).joinToString("\n") else text
}

internal fun readArrangedReply(reply: String, request: ArrangeRequest): ArrangeResult.Arranged? {
    val lines = linesOfFirstDesign(reply, isQuote = request.widget == WidgetKind.QUOTE)
    val name = lines.valueOf(NAME_KEY)?.cutTo(LONGEST_NAME)?.ifEmpty { null } ?: return null
    if (request.widget != null) {
        val widget = readWidget(lines.joinToString("\n"), request.widget)
            ?.withCheckedTexts(request.text) ?: return null
        return ArrangeResult.Arranged(name, if (request.asksForColors) colorsIn(lines) else emptyMap(), widget)
    }
    val blocks = readBlocks(lines.joinToString("\n"), request.type)
        ?.withoutRepeats()?.onlyBlocksOfType()?.fitIntoPage() ?: return null
    if (request.type == ComponentType.SCREEN && blocks.blockCount() < FEWEST_BLOCKS_OF_A_SCREEN) return null
    return ArrangeResult.Arranged(name, if (request.asksForColors) colorsIn(lines) else emptyMap(), blocks)
}

private fun linesOfFirstDesign(reply: String, isQuote: Boolean): List<String> {
    val lines = reply.lines()
    val keys = if (isQuote) listOf(NAME_KEY) else listOf(NAME_KEY, HEADING_KEY)
    val secondStarts = keys.mapNotNull { key ->
        lines.indices.filter { key in keysOf(lines[it]) }.getOrNull(1)
    }
    return lines.take(secondStarts.minOrNull() ?: lines.size)
}

private fun keysOf(line: String): List<String> = line.split("||").map(::keyOf)

private fun keyOf(part: String): String = part.trim().removePrefix(">").substringBefore(':').trim().lowercase()

private fun List<String>.valueOf(key: String): String? =
    find { keyOf(it) == key }?.substringAfter(':', missingDelimiterValue = "")?.trim()

private fun colorsIn(lines: List<String>): Map<String, TokenValue> {
    val colors = hexColor.findAll(lines.valueOf(COLORS_KEY).orEmpty()).map { TokenValue.Color(it.value) }.toList()
    return if (colors.size < colorNames.size) emptyMap() else colorNames.zip(colors).toMap()
}

private fun BlockArrangement.withoutRepeats(): BlockArrangement {
    val textsOfButtons = rows.flatMap { it.blocks }.filter { it.kind == BlockKind.BUTTON }.map { it.actionText }
    val seen = mutableSetOf<Any>()
    val rowsWithoutRepeats = rows.mapNotNull { row ->
        val newBlocks = row.blocks.filter { block ->
            val repeatsButton = block.kind == BlockKind.SECOND_BUTTON && block.actionText in textsOfButtons
            !repeatsButton && seen.add(block.content)
        }
        if (newBlocks.isEmpty()) null else row.copy(blocks = newBlocks)
    }
    return copy(rows = rowsWithoutRepeats.fold(emptyList(), ::addRow))
}

private val Block.actionText: String get() = value(0).lowercase()

private val Block.content: Any get() = if (kind in actions) kind to actionText else this

private fun BlockArrangement.blockCount(): Int = rows.sumOf { it.blocks.size }
