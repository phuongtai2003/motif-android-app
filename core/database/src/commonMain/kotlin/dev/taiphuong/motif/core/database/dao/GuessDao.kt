package dev.taiphuong.motif.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import dev.taiphuong.motif.core.database.entity.GuessAttemptEntity

@Dao
interface GuessDao {
    @Insert
    suspend fun insert(attempt: GuessAttemptEntity)

    @Query("SELECT * FROM guess_attempts ORDER BY id DESC LIMIT :count")
    suspend fun last(count: Int): List<GuessAttemptEntity>

    @Query("SELECT DISTINCT designId FROM guess_attempts")
    suspend fun guessedDesigns(): List<Long>
}
