package dev.taiphuong.motif.core.database

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DesignDao {
    @Query("SELECT * FROM designs WHERE feedId IS NOT NULL AND hiddenAt IS NULL ORDER BY feedId, position")
    fun observeFeed(): Flow<List<DesignEntity>>

    @Query("SELECT * FROM designs WHERE id = :id")
    fun observeDesign(id: Long): Flow<DesignEntity?>

    @Query("SELECT COUNT(*) FROM designs")
    suspend fun count(): Int

    @Insert
    suspend fun insertAll(designs: List<DesignEntity>)
}
