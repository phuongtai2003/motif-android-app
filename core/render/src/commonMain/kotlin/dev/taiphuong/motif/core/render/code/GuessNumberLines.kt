package dev.taiphuong.motif.core.render.code

import dev.taiphuong.motif.domain.design.blocks.CountLines
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import kotlin.math.roundToInt

private const val WIDEST_WIDTH = 1.3f
private const val ROOM_FOR_ROUNDING = 0.99f
private const val NARROW_MARKS = " .,:;'’"
private const val MARKS_LIKE_DIGITS = "$€+−"
private const val MARKS_LIKE_LETTERS = "£-–°/()!|"
private val wideLetters = ('A'..'Z') + 'm' + 'w'
private val letters = ('a'..'z') - 'm' - 'w'

internal fun Recipe.fontName(): String = when ((tokens["font"] as? TokenValue.Option)?.name) {
    "serif" -> "Serif"
    "mono" -> "Monospace"
    else -> "SansSerif"
}

internal fun guessNumberLines(fontName: String): CountLines = when (fontName) {
    "Monospace" -> guessNumberLinesInBold(
        digit = 0.6f,
        narrowMark = 0.6f,
        percent = 0.6f,
        letter = 0.6f,
        wideLetter = 0.6f,
    )

    "Serif" -> guessNumberLinesInBold(
        digit = 0.56f,
        narrowMark = 0.3f,
        percent = 0.91f,
        letter = 0.67f,
        wideLetter = 1.07f,
    )

    else -> guessNumberLinesInBold(
        digit = 0.57f,
        narrowMark = 0.3f,
        percent = 0.74f,
        letter = 0.63f,
        wideLetter = 0.88f,
    )
}

private fun guessNumberLinesInBold(
    digit: Float,
    narrowMark: Float,
    percent: Float,
    letter: Float,
    wideLetter: Float,
) = CountLines { text, size, width, _ ->
    val textWidth = text.sumOf { character ->
        val characterWidth = when (character) {
            in '0'..'9', in MARKS_LIKE_DIGITS -> digit
            in NARROW_MARKS -> narrowMark
            '%' -> percent
            in letters, in MARKS_LIKE_LETTERS -> letter
            in wideLetters -> wideLetter
            else -> WIDEST_WIDTH
        }
        (size * characterWidth).roundToInt()
    }
    if (textWidth <= width * ROOM_FOR_ROUNDING) 1 else 2
}
