package dev.taiphuong.motif.core.database

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query

@Dao
interface DesignDao {
    @Query("SELECT COUNT(*) FROM designs")
    suspend fun count(): Int

    @Insert
    suspend fun insertAll(designs: List<DesignEntity>)
}
