package dev.taiphuong.motif.data.practice.repository

import androidx.sqlite.throwSQLiteException
import dev.taiphuong.motif.core.database.dao.GuessDao
import dev.taiphuong.motif.core.database.entity.GuessAttemptEntity

private const val SQLITE_IOERR = 10
private const val SQLITE_FULL = 13

internal class FakeGuessDao : GuessDao {
    var rows = emptyList<GuessAttemptEntity>()
    var failsReads = false
    var failsWrites = false

    override suspend fun insert(attempt: GuessAttemptEntity) {
        if (failsWrites) throwSQLiteException(SQLITE_FULL, "the disk is full")
        rows = rows + attempt.copy(id = rows.size + 1L)
    }

    override suspend fun last(count: Int): List<GuessAttemptEntity> = readable(rows.takeLast(count).reversed())

    override suspend fun guessedDesigns(): List<Long> = readable(rows.map { it.designId }.distinct())

    private fun <T> readable(result: T): T {
        if (failsReads) throwSQLiteException(SQLITE_IOERR, "disk I/O error")
        return result
    }
}
