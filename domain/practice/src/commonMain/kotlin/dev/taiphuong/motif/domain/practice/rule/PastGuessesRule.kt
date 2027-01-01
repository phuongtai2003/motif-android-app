package dev.taiphuong.motif.domain.practice.rule

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.prompt.DetailKind
import dev.taiphuong.motif.domain.practice.model.GuessResult
import dev.taiphuong.motif.domain.practice.model.PastGuess
import dev.taiphuong.motif.domain.practice.model.PastGuesses
import kotlin.math.roundToInt

private const val FEWEST_GUESSES = 2
private const val FEWEST_MISSES = 2
private const val MOST_KINDS_LEFT_OUT = 3

internal fun pastGuessOf(design: DesignId, result: GuessResult): PastGuess {
    val missedKinds = result.missed.map { it.kind }.toSet()
    val missedParts = result.missed.count { it.kind == DetailKind.PART }
    val foundParts = result.found.count { it.kind == DetailKind.PART }
    return PastGuess(
        design = design,
        found = result.found.size,
        total = result.found.size + result.missed.size,
        missedKinds = if (missedParts > foundParts) missedKinds else missedKinds - DetailKind.PART,
    )
}

internal fun pastGuessesOf(guesses: List<PastGuess>): PastGuesses? {
    if (guesses.size < FEWEST_GUESSES) return null
    val missesByKind = guesses.flatMap { it.missedKinds }.groupingBy { it }.eachCount()
    val oftenLeftOut = missesByKind.entries
        .filter { (_, misses) -> misses >= FEWEST_MISSES && misses * 2 >= guesses.size }
        .sortedWith(compareByDescending<Map.Entry<DetailKind, Int>> { it.value }.thenBy { it.key })
        .take(MOST_KINDS_LEFT_OUT)
        .map { it.key }
    val averagePercent = guesses.map { it.found * 100.0 / it.total }.average().roundToInt()
    return PastGuesses(guesses.size, averagePercent, oftenLeftOut)
}
