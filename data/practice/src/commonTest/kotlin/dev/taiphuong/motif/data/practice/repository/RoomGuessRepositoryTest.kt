package dev.taiphuong.motif.data.practice.repository

import dev.taiphuong.motif.core.database.entity.GuessAttemptEntity
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.prompt.DetailKind
import dev.taiphuong.motif.domain.practice.model.PastGuess
import dev.taiphuong.motif.domain.practice.repository.GuessWriteResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

private val first = PastGuess(DesignId(4), found = 3, total = 12, setOf(DetailKind.FONT, DetailKind.PART))
private val second = PastGuess(DesignId(9), found = 8, total = 8, emptySet())

class RoomGuessRepositoryTest {
    private val guessDao = FakeGuessDao()
    private val repository = RoomGuessRepository(guessDao) { 1_000 }

    @Test
    fun `stored guesses come back newest first with their kinds and designs`() = runTest {
        assertEquals(GuessWriteResult.Written, repository.add(first))
        assertEquals(GuessWriteResult.Written, repository.add(second))

        assertEquals(listOf(second, first), repository.last(count = 10))
        assertEquals(listOf(second), repository.last(count = 1))
        assertEquals(setOf(DesignId(4), DesignId(9)), repository.guessedDesigns())
    }

    @Test
    fun `a row holds only the numbers and the names of the missed kinds`() = runTest {
        repository.add(first)

        val row = GuessAttemptEntity(
            id = 1,
            designId = 4,
            found = 3,
            total = 12,
            missedKinds = "FONT,PART",
            createdAt = 1_000,
        )
        assertEquals(listOf(row), guessDao.rows)
    }

    @Test
    fun `an unknown kind is skipped`() = runTest {
        repository.add(first)
        guessDao.rows = guessDao.rows.map { it.copy(missedKinds = "FONT,SHADOW,PART") }

        assertEquals(listOf(first), repository.last(count = 10))
    }

    @Test
    fun `a database that fails gives no guesses and says that nothing was written`() = runTest {
        guessDao.failsWrites = true
        assertEquals(GuessWriteResult.Failed, repository.add(first))

        guessDao.failsReads = true
        assertNull(repository.last(count = 10))
        assertNull(repository.guessedDesigns())
    }
}
