package dev.taiphuong.motif.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import dev.taiphuong.motif.core.database.entity.DesignEntity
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

    @Query("SELECT * FROM designs WHERE bookmarkedAt IS NOT NULL ORDER BY bookmarkedAt DESC, id DESC")
    fun observeSaved(): Flow<List<DesignEntity>>

    @Query("SELECT * FROM designs WHERE id = :id")
    suspend fun design(id: Long): DesignEntity?

    @Query("UPDATE designs SET bookmarkedAt = :bookmarkedAt WHERE id = :id")
    suspend fun setBookmarkedAt(id: Long, bookmarkedAt: Long?)

    @Insert
    suspend fun insert(design: DesignEntity): Long
}
