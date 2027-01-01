package dev.taiphuong.motif.domain.practice.repository

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.practice.model.PastGuess

interface GuessRepository {
    suspend fun add(guess: PastGuess): GuessWriteResult

    suspend fun last(count: Int): List<PastGuess>?

    suspend fun guessedDesigns(): Set<DesignId>?
}
