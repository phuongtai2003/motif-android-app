package dev.taiphuong.motif.core.database

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(
    entities = [DesignEntity::class, CollectionEntity::class, CollectionDesignEntity::class],
    version = 1,
)
internal abstract class MotifDatabase : RoomDatabase() {
    abstract fun designDao(): DesignDao

    abstract fun collectionDao(): CollectionDao
}
