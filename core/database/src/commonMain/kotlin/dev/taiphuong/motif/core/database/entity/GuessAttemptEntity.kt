package dev.taiphuong.motif.core.database.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "guess_attempts")
data class GuessAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val designId: Long,
    val found: Int,
    val total: Int,
    val missedKinds: String,
    val createdAt: Long,
)
