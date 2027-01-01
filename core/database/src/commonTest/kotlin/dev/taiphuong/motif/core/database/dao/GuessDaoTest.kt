package dev.taiphuong.motif.core.database.dao

import androidx.room3.Room
import dev.taiphuong.motif.core.database.MotifDatabase
import dev.taiphuong.motif.core.database.entity.GuessAttemptEntity
import dev.taiphuong.motif.core.database.testDriver
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

class GuessDaoTest {
    private val database = Room.inMemoryDatabaseBuilder<MotifDatabase>()
        .setDriver(testDriver())
        .build()
    private val dao = database.guessDao()

    @AfterTest
    fun closeDatabase() = database.close()

    @Test
    fun `the last guesses come newest first also when the clock went back`() = runTest {
        listOf(300L, 200L, 100L).forEachIndexed { index, createdAt -> dao.insert(attempt(index + 1, createdAt)) }

        assertEquals(listOf(3, 2), dao.last(count = 2).map { it.found })
        assertEquals(listOf(attempt(1, 300).copy(id = 1)), dao.last(count = 9).drop(2))
    }

    @Test
    fun `a design that was guessed twice is named once and needs no row of its own`() = runTest {
        listOf(7L, 8L, 7L).forEach { dao.insert(attempt(found = 1, createdAt = 1).copy(designId = it)) }

        assertEquals(listOf(7L, 8L), dao.guessedDesigns().sorted())
    }

    private fun attempt(found: Int, createdAt: Long) =
        GuessAttemptEntity(designId = 7, found = found, total = 9, missedKinds = "FONT,PART", createdAt = createdAt)
}
