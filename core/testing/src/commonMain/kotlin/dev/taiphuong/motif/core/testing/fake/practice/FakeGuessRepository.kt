package dev.taiphuong.motif.core.testing.fake.practice

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.practice.model.PastGuess
import dev.taiphuong.motif.domain.practice.repository.GuessRepository
import dev.taiphuong.motif.domain.practice.repository.GuessWriteResult

class FakeGuessRepository(guesses: List<PastGuess> = emptyList()) : GuessRepository {
    private val storedGuesses = guesses.toMutableList()
    val guesses: List<PastGuess> get() = storedGuesses
    var failsReads = false
    var failsWrites = false

    override suspend fun add(guess: PastGuess): GuessWriteResult {
        if (failsWrites) return GuessWriteResult.Failed
        storedGuesses += guess
        return GuessWriteResult.Written
    }

    override suspend fun last(count: Int): List<PastGuess>? =
        if (failsReads) null else storedGuesses.takeLast(count).reversed()

    override suspend fun guessedDesigns(): Set<DesignId>? =
        if (failsReads) null else storedGuesses.map { it.design }.toSet()
}
