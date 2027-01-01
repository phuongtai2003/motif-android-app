package dev.taiphuong.motif.domain.practice.words

import dev.taiphuong.motif.domain.practice.model.Meaning
import dev.taiphuong.motif.domain.practice.model.ReadGuess

private const val MOST_WORDS_BETWEEN = 2

private val endsOfStretches = charArrayOf(',', '.', ';', ':', '?', '!', '(', ')', '[', ']', '{', '}', '\n', '\r')

internal fun readPhrases(guess: String): ReadGuess {
    val stretches = stretchesIn(guess.withOffWhiteAsOneWord()).map(::readStretch)
    return ReadGuess(stretches.flatMap { it.meanings }.toSet(), stretches.flatMap { it.colors })
}

private fun readStretch(words: List<String>): ReadGuess {
    val freeWords = words.mapIndexed { place, word ->
        word.takeUnless { isTextAfterColor(words, place) }
    }.toMutableList()
    val meanings = mutableSetOf<Meaning>()
    guessPhrases.forEach { phrase ->
        freeWords.indices.forEach { start ->
            val places = phrase.placesIn(freeWords, start)
            if (places != null) {
                meanings += phrase.meanings
                if (Meaning.LightPage !in phrase.meanings) places.forEach { freeWords[it] = null }
            }
        }
    }
    if (saysDarkWithoutColor(freeWords)) meanings += Meaning.Dark
    return ReadGuess(meanings, colorsIn(words, freeWords))
}

private fun String.withOffWhiteAsOneWord(): String =
    listOf("off-white", "off white").fold(lowercase()) { text, color -> text.replace(color, "offwhite") }

internal fun stretchesIn(text: String): List<List<String>> = text.split(*endsOfStretches).map(::wordsIn)

internal fun wordsIn(text: String): List<String> = text.lowercase()
    .map { if (it.isLetterOrDigit()) it else ' ' }
    .joinToString("")
    .split(' ')
    .filter { it.isNotEmpty() }

internal fun String.isFormOf(word: String): Boolean = this == word || this == "${word}s" || this == "${word}es"

private fun GuessPhrase.placesIn(freeWords: List<String?>, start: Int): List<Int>? {
    val possiblePlaces = if (allowsWordsBetween) {
        (0..MOST_WORDS_BETWEEN).map { listOf(start, start + 1 + it) }
    } else {
        listOf(words.indices.map { start + it })
    }
    return possiblePlaces.find { places ->
        places.zip(words).all { (place, word) -> freeWords.getOrNull(place)?.isFormOf(word) == true }
    }
}
