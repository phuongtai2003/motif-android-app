package dev.taiphuong.motif.core.database

import androidx.room3.AutoMigration
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import dev.taiphuong.motif.core.database.dao.CollectionDao
import dev.taiphuong.motif.core.database.dao.DesignDao
import dev.taiphuong.motif.core.database.dao.GuessDao
import dev.taiphuong.motif.core.database.dao.TasteDao
import dev.taiphuong.motif.core.database.entity.CollectionDesignEntity
import dev.taiphuong.motif.core.database.entity.CollectionEntity
import dev.taiphuong.motif.core.database.entity.DesignEntity
import dev.taiphuong.motif.core.database.entity.DesignLessonEntity
import dev.taiphuong.motif.core.database.entity.GuessAttemptEntity
import dev.taiphuong.motif.core.database.entity.TagWeightEntity

@Database(
    entities = [
        DesignEntity::class,
        CollectionEntity::class,
        CollectionDesignEntity::class,
        TagWeightEntity::class,
        DesignLessonEntity::class,
        GuessAttemptEntity::class,
    ],
    version = 5,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 3, to = 4, spec = AnswersToColumn::class),
        AutoMigration(from = 4, to = 5),
    ],
)
@ConstructedBy(MotifDatabaseConstructor::class)
internal abstract class MotifDatabase : RoomDatabase() {
    abstract fun designDao(): DesignDao

    abstract fun collectionDao(): CollectionDao

    abstract fun tasteDao(): TasteDao

    abstract fun guessDao(): GuessDao
}

@Suppress("NO_ACTUAL_FOR_EXPECT")
internal expect object MotifDatabaseConstructor : RoomDatabaseConstructor<MotifDatabase> {
    override fun initialize(): MotifDatabase
}
