package dev.taiphuong.motif.domain.design.blocks

private const val EMOJI_WIDTH = 1.3f
private const val WIDE_LETTER_WIDTH = 1.05f
private const val MONOSPACE_LETTER_WIDTH = 0.63f
private const val EMOJI_VARIANT = '\uFE0F'
private const val EMOJI_JOINER = '\u200D'
private const val FIRST_WIDE_LETTER = '\u2E80'
private val symbols = '\u2600'..'\u27BF'

fun interface CountLines {
    operator fun invoke(text: String, size: Float, width: Float, isBold: Boolean): Int
}

internal val guessLinesInWidestFont = CountLines { text, size, width, _ ->
    val space = widthOf(" ", size)
    var lines = 1
    var used = 0f
    text.split(' ').forEach { word ->
        val wordWidth = widthOf(word, size)
        val usedBefore = if (used > 0) used + space else 0f
        if (used > 0 && usedBefore + wordWidth > width) {
            lines++
            used = wordWidth
        } else {
            used = usedBefore + wordWidth
        }
        while (used > width) {
            lines++
            used -= width
        }
    }
    lines
}

private fun widthOf(text: String, size: Float): Float = size * text.sumOf { widthOf(it).toDouble() }.toFloat()

private fun widthOf(character: Char): Float = when {
    character.isLowSurrogate() || character == EMOJI_VARIANT || character == EMOJI_JOINER -> 0f
    character.isHighSurrogate() || character in symbols -> EMOJI_WIDTH
    character >= FIRST_WIDE_LETTER -> WIDE_LETTER_WIDTH
    else -> MONOSPACE_LETTER_WIDTH
}
