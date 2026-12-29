package dev.taiphuong.motif.core.database.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.PrimaryKey

@Entity(
    tableName = "design_lessons",
    foreignKeys = [
        ForeignKey(
            entity = DesignEntity::class,
            parentColumns = ["id"],
            childColumns = ["designId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class DesignLessonEntity(
    @PrimaryKey val designId: Long,
    val amount: Double,
)
