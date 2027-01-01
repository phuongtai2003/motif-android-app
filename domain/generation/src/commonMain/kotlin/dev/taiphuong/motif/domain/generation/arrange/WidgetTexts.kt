package dev.taiphuong.motif.domain.generation.arrange

import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.widget.WidgetKind

private const val MAX_CAPTION_LENGTH = 24
private const val MAX_QUOTE_LINE_LENGTH = 60
private const val FEWEST_QUOTE_LINES = 3
private const val MOST_QUOTE_LINES = 7

private val numberPattern = Regex("\\d+")
private val wordPattern = Regex("[a-z]+")
private val whitespacePattern = Regex("\\s+")
private val dashSignaturePattern = Regex("""(?:\s+[-–—]+|[–—])\s*[A-Z][a-zA-Z.]*(?:\s+[A-Z][a-zA-Z.]*)*\s*$""")

private val forbiddenCaptionWords = setOf(
    "monday",
    "tuesday",
    "wednesday",
    "thursday",
    "friday",
    "saturday",
    "sunday",
    "january",
    "february",
    "march",
    "april",
    "may",
    "june",
    "july",
    "august",
    "september",
    "october",
    "november",
    "december",
    "one",
    "two",
    "three",
    "four",
    "five",
    "six",
    "seven",
    "eight",
    "nine",
    "ten",
    "eleven",
    "twelve",
    "noon",
    "midnight",
)

internal fun BlockArrangement.withCheckedTexts(requestText: String = ""): BlockArrangement? {
    val kind = widget ?: return this
    val allowedNumbers = if (kind == WidgetKind.COUNTDOWN) numbersIn(requestText) else emptySet()
    val checkedRows = rows.map { row ->
        val checkedBlocks = row.blocks.map { block ->
            block.checkedFor(kind, allowedNumbers) ?: return null
        }
        row.copy(blocks = checkedBlocks)
    }
    return copy(rows = checkedRows)
}

private fun Block.checkedFor(kind: WidgetKind, allowedNumbers: Set<String>): Block? = when {
    kind == WidgetKind.QUOTE && this.kind == BlockKind.HEADING -> checkedQuoteLines()
    this.kind == BlockKind.CAPTION -> takeIf { lines.all { isUsableCaption(it.first(), allowedNumbers) } }
    else -> this
}

private fun Block.checkedQuoteLines(): Block? {
    val kept = lines.filter { isUsableQuoteLine(it.first()) }.take(MOST_QUOTE_LINES)
    return if (kept.size < FEWEST_QUOTE_LINES) null else copy(lines = kept)
}

private fun isUsableCaption(text: String, allowedNumbers: Set<String>): Boolean {
    if (text.length > MAX_CAPTION_LENGTH) return false
    if (numberPattern.findAll(text).any { it.value !in allowedNumbers }) return false
    return wordPattern.findAll(text.lowercase()).none { it.value in forbiddenCaptionWords }
}

private fun isUsableQuoteLine(text: String): Boolean {
    if (text.length > MAX_QUOTE_LINE_LENGTH) return false
    if (text.any(Char::isDigit)) return false
    if (dashSignaturePattern.containsMatchIn(text)) return false
    val wordsAfterFirst = text.trim().split(whitespacePattern).drop(1)
    return wordsAfterFirst.zipWithNext().none { (first, second) ->
        first.isCapitalizedWord() && second.isCapitalizedWord()
    }
}

private fun String.isCapitalizedWord(): Boolean {
    val letters = trimStart { !it.isLetter() }
    return letters.isNotEmpty() && letters.first().isUpperCase()
}

private fun numbersIn(text: String): Set<String> = numberPattern.findAll(text).map { it.value }.toSet()
