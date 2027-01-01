package dev.taiphuong.motif.data.practice.repository

import androidx.sqlite.SQLiteException
import dev.taiphuong.motif.core.database.dao.GuessDao
import dev.taiphuong.motif.core.database.entity.GuessAttemptEntity
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.prompt.DetailKind
import dev.taiphuong.motif.domain.practice.model.PastGuess
import dev.taiphuong.motif.domain.practice.repository.GuessRepository
import dev.taiphuong.motif.domain.practice.repository.GuessWriteResult
import kotlin.time.Clock

internal class RoomGuessRepository(
    private val guessDao: GuessDao,
    private val currentTimeMillis: () -> Long,
) : GuessRepository {
    constructor(guessDao: GuessDao) : this(guessDao, { Clock.System.now().toEpochMilliseconds() })

    override suspend fun add(guess: PastGuess): GuessWriteResult = try {
        guessDao.insert(guess.toRow())
        GuessWriteResult.Written
    } catch (_: SQLiteException) {
        GuessWriteResult.Failed
    }

    override suspend fun last(count: Int): List<PastGuess>? = try {
        guessDao.last(count).map { it.toPastGuess() }
    } catch (_: SQLiteException) {
        null
    }

    override suspend fun guessedDesigns(): Set<DesignId>? = try {
        guessDao.guessedDesigns().map(::DesignId).toSet()
    } catch (_: SQLiteException) {
        null
    }

    private fun PastGuess.toRow() = GuessAttemptEntity(
        designId = design.value,
        found = found,
        total = total,
        missedKinds = missedKinds.joinToString(",") { it.name },
        createdAt = currentTimeMillis(),
    )

    private fun GuessAttemptEntity.toPastGuess(): PastGuess {
        val names = missedKinds.split(',')
        return PastGuess(DesignId(designId), found, total, DetailKind.entries.filter { it.name in names }.toSet())
    }
}
