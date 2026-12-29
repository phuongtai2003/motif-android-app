package dev.taiphuong.motif.core.database.dao

import androidx.paging.PagingSource
import androidx.room3.Dao
import androidx.room3.DaoReturnTypeConverters
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.paging.PagingSourceDaoReturnTypeConverter
import dev.taiphuong.motif.core.database.entity.DesignEntity
import dev.taiphuong.motif.core.database.entity.FeedRow
import kotlinx.coroutines.flow.Flow

@Dao
@DaoReturnTypeConverters(PagingSourceDaoReturnTypeConverter::class)
interface DesignDao {
    @Query("SELECT * FROM designs WHERE feedId IS NOT NULL AND hiddenAt IS NULL ORDER BY feedId, position")
    fun observeFeed(): Flow<List<DesignEntity>>

    @Query(
        """
        SELECT designs.*,
            (SELECT COUNT(*) FROM collection_designs WHERE collection_designs.designId = designs.id) AS collectionCount
        FROM designs
        WHERE feedId IS NOT NULL AND hiddenAt IS NULL AND (:componentType IS NULL OR componentType = :componentType)
        ORDER BY feedId, position
        """,
    )
    fun feedPages(componentType: String?): PagingSource<Int, FeedRow>

    @Query(
        """
        SELECT id FROM designs
        WHERE feedId IS NOT NULL AND hiddenAt IS NULL AND (:componentType IS NULL OR componentType = :componentType)
        ORDER BY feedId, position
        LIMIT 1
        """,
    )
    fun observeFirstOfFeed(componentType: String?): Flow<Long?>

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
