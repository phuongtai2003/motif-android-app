package dev.taiphuong.motif.domain.design.blocks

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.rule.cutTo
import kotlin.math.roundToInt

private const val PANEL_MARK = ">"
private const val BESIDE_MARK = "||"
private const val MOST_LINES = 14
private const val LONGEST_VALUE = 160
private const val MOST_NUMBERS = 12
private const val LARGEST_NUMBER = 999_999_999
private const val MOST_STARS = 5.0
private const val PERCENT_WHEN_MISSING = 50

private val number = Regex("""((?<![0-9])-)?[0-9]+(,[0-9]{3}(?![0-9]))*(\.[0-9]+)?""")
private val kindsWithEmptyFirstValue = setOf(BlockKind.LIST, BlockKind.TABLE, BlockKind.KEYS)

fun readBlocks(lines: String, type: ComponentType): BlockArrangement? {
    val rows = lines.lines().map { it.trim() }.distinct()
        .mapNotNull { line -> readRow(line, type) }
        .take(MOST_LINES)
        .fold(emptyList(), ::addRow)
    return if (rows.isEmpty()) null else BlockArrangement(type, rows)
}

private fun readRow(line: String, type: ComponentType): BlockRow? {
    val blocks = line.split(BESIDE_MARK)
        .mapNotNull { part -> readBlock(part.trim().removePrefix(PANEL_MARK)) }
        .take(MOST_BLOCKS_IN_ROW)
    if (blocks.isEmpty()) return null
    return BlockRow(blocks, isOnPanel = type == ComponentType.CARD || line.startsWith(PANEL_MARK))
}

private fun readBlock(part: String): Block? {
    val key = part.substringBefore(':').trim().lowercase()
    val kind = BlockKind.entries.find { key in it.lineKeys } ?: return null
    val values = part.substringAfter(':', "").split('|').map(::cleanValue).dropLastWhile { it.isEmpty() }
    if (values.isEmpty()) return null
    val line = repairValues(kind, key, values)
    val startsEmpty = line.firstOrNull().isNullOrEmpty() && kind !in kindsWithEmptyFirstValue
    return if (startsEmpty || line.size < kind.fewestValues) null else Block(kind, listOf(line))
}

private fun cleanValue(value: String): String =
    value.filterNot { it == '{' || it == '}' }.trim().cutTo(LONGEST_VALUE)

private fun addRow(rows: List<BlockRow>, row: BlockRow): List<BlockRow> {
    val block = row.blocks.singleOrNull()
    val blockBefore = rows.lastOrNull()?.takeIf { it.isOnPanel == row.isOnPanel }?.blocks?.singleOrNull()
    if (block == null || !block.kind.isRepeated || block.kind != blockBefore?.kind) return rows + row
    val longerBlock = blockBefore.copy(lines = blockBefore.lines + block.lines)
    return rows.dropLast(1) + row.copy(blocks = listOf(longerBlock))
}

private fun repairValues(kind: BlockKind, key: String, values: List<String>): List<String> = when (kind) {
    BlockKind.CHAT -> listOf(key, values.joinToString(" "))
    BlockKind.TWO_SIDES, BlockKind.LINES -> values.take(kind.fewestValues)
    BlockKind.TAGS, BlockKind.CHOICE, BlockKind.NAVIGATION -> values.filter { it.isNotEmpty() }
    BlockKind.CHECKLIST -> listOf(values.first(), if (values.says("done")) "done" else "open")
    BlockKind.BARS, BlockKind.CURVE -> numbersIn(values.joinToString(" ")).take(MOST_NUMBERS)
    BlockKind.RING, BlockKind.PROGRESS, BlockKind.PLAYER -> listOf(percentIn(values.first())) + values.drop(1)
    BlockKind.STARS -> numbersIn(values.first()).take(1).map(::starsIn)
    BlockKind.SWITCH -> listOf(values.first(), if (values.says("off")) "off" else "on")
    BlockKind.SLIDER -> listOf(values.first(), percentIn(values.getOrElse(1) { "" }))
    BlockKind.STEPPER -> listOf(values.first(), wholeNumberIn(values.getOrElse(1) { "" }) ?: "1")
    BlockKind.CALENDAR -> values.take(1) + values.drop(1).take(1).map { dayIn(it, month = values.first()) }
    else -> values
}

private fun List<String>.says(word: String): Boolean = getOrNull(1).equals(word, ignoreCase = true)

private fun numbersIn(text: String): List<String> = number.findAll(text).map {
    withinLimits(it.value.replace(",", ""))
}.toList()

private fun withinLimits(number: String): String {
    val value = number.toDouble()
    return when {
        value > LARGEST_NUMBER -> LARGEST_NUMBER.toString()
        value < -LARGEST_NUMBER -> (-LARGEST_NUMBER).toString()
        else -> number
    }
}

private fun wholeNumberIn(text: String): String? = numbersIn(text).firstOrNull()?.toDouble()?.roundToInt()?.toString()

private fun percentIn(text: String): String =
    (wholeNumberIn(text)?.toInt() ?: PERCENT_WHEN_MISSING).coerceIn(0, 100).toString()

private fun starsIn(number: String): String {
    val hundredths = (number.toDouble().coerceIn(0.0, MOST_STARS) * 100).roundToInt()
    return (hundredths / 100.0).toString().removeSuffix(".0")
}

private fun dayIn(text: String, month: String): String =
    (wholeNumberIn(text)?.toInt() ?: 1).coerceIn(1, daysInMonth(month)).toString()
