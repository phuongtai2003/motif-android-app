package dev.taiphuong.motif.core.database.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index

@Entity(
    tableName = "collection_designs",
    primaryKeys = ["collectionId", "designId"],
    foreignKeys = [
        ForeignKey(
            entity = CollectionEntity::class,
            parentColumns = ["id"],
            childColumns = ["collectionId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = DesignEntity::class,
            parentColumns = ["id"],
            childColumns = ["designId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("designId")],
)
data class CollectionDesignEntity(
    val collectionId: Long,
    val designId: Long,
    val addedAt: Long,
)
