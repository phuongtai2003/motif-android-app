package dev.taiphuong.motif.core.database

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import dev.taiphuong.motif.core.database.dao.CollectionDao
import dev.taiphuong.motif.core.database.dao.DesignDao
import dev.taiphuong.motif.core.database.entity.CollectionDesignEntity
import dev.taiphuong.motif.core.database.entity.CollectionEntity
import dev.taiphuong.motif.core.database.entity.DesignEntity

@Database(
    entities = [DesignEntity::class, CollectionEntity::class, CollectionDesignEntity::class],
    version = 1,
)
@ConstructedBy(MotifDatabaseConstructor::class)
internal abstract class MotifDatabase : RoomDatabase() {
    abstract fun designDao(): DesignDao

    abstract fun collectionDao(): CollectionDao
}

@Suppress("NO_ACTUAL_FOR_EXPECT")
internal expect object MotifDatabaseConstructor : RoomDatabaseConstructor<MotifDatabase> {
    override fun initialize(): MotifDatabase
}
