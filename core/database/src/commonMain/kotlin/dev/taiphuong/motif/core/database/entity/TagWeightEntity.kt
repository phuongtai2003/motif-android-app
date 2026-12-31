package dev.taiphuong.motif.core.database.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity

@Entity(tableName = "tag_weights", primaryKeys = ["kind", "tag"])
data class TagWeightEntity(
    val kind: String,
    val tag: String,
    val pickedAt: Long? = null,
    val learned: Double = 0.0,
    @ColumnInfo(defaultValue = "0") val answered: Double = 0.0,
)
