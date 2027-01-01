package dev.taiphuong.motif.domain.practice.reading

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.typesKnownToModels
import dev.taiphuong.motif.domain.design.model.isHexColor
import dev.taiphuong.motif.domain.practice.model.Meaning
import dev.taiphuong.motif.domain.practice.model.NamedColor
import dev.taiphuong.motif.domain.practice.model.ReadGuess
import dev.taiphuong.motif.domain.practice.words.kindsAllowedBy
import dev.taiphuong.motif.domain.practice.words.stretchesIn
import dev.taiphuong.motif.domain.practice.words.wordsIn

private const val DIGITS_OF_A_COLOR = 6

private val shapes: Map<String, Meaning> = mapOf(
    "sharp corners" to Meaning.Corners.SHARP,
    "round corners" to Meaning.Corners.ROUND,
    "tight space" to Meaning.Space.TIGHT,
    "airy space" to Meaning.Space.AIRY,
    "thin border" to Meaning.Border.THIN,
    "thick border" to Meaning.Border.THICK,
)

private class Answer(val key: String, val quote: String, val value: String)

internal fun readGuessReply(reply: String, guess: String): ReadGuess {
    val wordsOfGuess = " ${wordsIn(guess).joinToString(" ")} "
    val answers = reply.trim().substringBefore("\n\n").lines().flatMap(::answersIn)
        .filter { answer ->
            val quote = wordsIn(answer.quote).joinToString(" ")
            quote.isNotEmpty() && " $quote " in wordsOfGuess
        }
    return ReadGuess(
        meanings = answers.mapNotNull(::meaningOf).toSet(),
        colors = answers.filter { it.key == "colors" }.mapNotNull { colorIn(it, guess) },
    )
}

private fun answersIn(line: String): List<Answer> {
    val key = line.substringBefore(':').trim().lowercase()
    return line.substringAfter(':', missingDelimiterValue = "").split(';').flatMap { part ->
        if ('=' in part) answersWithQuote(key, part) else part.split(',').map { Answer(key, it, valueOf(it)) }
    }
}

private fun answersWithQuote(key: String, part: String): List<Answer> {
    val pieces = part.substringBeforeLast('=').split(',')
    val lastAnswer = Answer(key, pieces.last(), valueOf(part.substringAfterLast('=')))
    return pieces.dropLast(1).filter { '=' in it }
        .map { Answer(key, it.substringBeforeLast('='), valueOf(it.substringAfterLast('='))) } + lastAnswer
}

private fun valueOf(text: String): String = text.trim().lowercase().trimEnd('.')

private fun meaningOf(answer: Answer): Meaning? = when (answer.key) {
    "type" -> typeOf(answer.value)?.let(Meaning::Type)
    "font" -> listOf("serif", "mono").find { answer.value.startsWith(it) }?.let(Meaning::Font)
    "shape" -> shapes[answer.value]
    "parts" -> wordsOfBlocks.entries.find { it.value == answer.value }?.let { Meaning.Block(it.key) }
    else -> null
}

private fun typeOf(value: String): ComponentType? =
    if (value == "calendar") ComponentType.DATE_PICKER else typesKnownToModels.find { it.name == nameOf(value) }

private fun nameOf(value: String): String = value.uppercase().replace(' ', '_')

private fun colorIn(answer: Answer, guess: String): NamedColor? {
    val hex = "#" + answer.value.substringAfter('#', missingDelimiterValue = "").take(DIGITS_OF_A_COLOR)
    if (!isHexColor(hex)) return null
    val quote = wordsIn(answer.quote)
    return NamedColor(hex, allowedKinds = kindsAllowedBy(quote + wordAfter(quote, guess)))
}

private fun wordAfter(quote: List<String>, guess: String): String? = stretchesIn(guess).firstNotNullOfOrNull { words ->
    words.windowed(quote.size + 1).find { it.dropLast(1) == quote }?.last()
}
