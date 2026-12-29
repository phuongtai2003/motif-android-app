package dev.taiphuong.motif.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import dev.taiphuong.motif.core.database.entity.CollectionDesignEntity
import dev.taiphuong.motif.core.database.entity.CollectionEntity
import dev.taiphuong.motif.core.database.entity.CollectionRow
import dev.taiphuong.motif.core.database.entity.DesignCollectionCount
import dev.taiphuong.motif.core.database.entity.DesignEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CollectionDao {
    @Query(
        """
        SELECT collections.id, collections.name, COUNT(collection_designs.designId) AS designCount
        FROM collections
        LEFT JOIN collection_designs ON collection_designs.collectionId = collections.id
        GROUP BY collections.id
        ORDER BY collections.createdAt DESC, collections.id DESC
        """,
    )
    fun observeCollections(): Flow<List<CollectionRow>>

    @Query(
        """
        SELECT collections.id, collections.name, COUNT(collection_designs.designId) AS designCount
        FROM collections
        LEFT JOIN collection_designs ON collection_designs.collectionId = collections.id
        WHERE collections.id = :id
        GROUP BY collections.id
        """,
    )
    fun observeCollection(id: Long): Flow<CollectionRow?>

    @Query(
        """
        SELECT designs.* FROM designs
        INNER JOIN collection_designs ON collection_designs.designId = designs.id
        WHERE collection_designs.collectionId = :collectionId
        ORDER BY collection_designs.addedAt DESC, designs.id DESC
        """,
    )
    fun observeDesigns(collectionId: Long): Flow<List<DesignEntity>>

    @Query("SELECT collectionId FROM collection_designs WHERE designId = :designId")
    fun observeCollectionIds(designId: Long): Flow<List<Long>>

    @Query("SELECT designId, COUNT(*) AS collectionCount FROM collection_designs GROUP BY designId")
    fun observeCollectionCounts(): Flow<List<DesignCollectionCount>>

    @Insert
    suspend fun insert(collection: CollectionEntity): Long

    @Query("UPDATE collections SET name = :name WHERE id = :id")
    suspend fun rename(id: Long, name: String)

    @Query("DELETE FROM collections WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM collection_designs WHERE collectionId = :collectionId AND designId = :designId")
    suspend fun removeDesign(collectionId: Long, designId: Long)

    @Transaction
    suspend fun addAndSaveDesign(pair: CollectionDesignEntity) {
        saveWhenNotSaved(pair.designId, bookmarkedAt = pair.addedAt)
        insertWhenNew(pair)
    }

    @Transaction
    suspend fun unsaveAndLeaveCollections(designId: Long) {
        removeSaveMark(designId)
        leaveCollections(designId)
    }

    @Query("UPDATE designs SET bookmarkedAt = :bookmarkedAt WHERE id = :designId AND bookmarkedAt IS NULL")
    suspend fun saveWhenNotSaved(designId: Long, bookmarkedAt: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWhenNew(pair: CollectionDesignEntity)

    @Query("UPDATE designs SET bookmarkedAt = NULL WHERE id = :designId")
    suspend fun removeSaveMark(designId: Long)

    @Query("DELETE FROM collection_designs WHERE designId = :designId")
    suspend fun leaveCollections(designId: Long)
}
