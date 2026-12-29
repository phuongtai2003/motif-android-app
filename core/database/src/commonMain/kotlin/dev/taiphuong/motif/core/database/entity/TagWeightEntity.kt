package dev.taiphuong.motif.core.database.entity

import androidx.room3.Entity

@Entity(tableName = "tag_weights", primaryKeys = ["kind", "tag"])
data class TagWeightEntity(
    val kind: String,
    val tag: String,
    val pickedAt: Long? = null,
    val learned: Double = 0.0,
)
