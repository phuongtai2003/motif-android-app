package dev.taiphuong.motif.core.database.entity

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "designs",
    indices = [Index("feedId", "position"), Index("bookmarkedAt"), Index("parentId")],
)
data class DesignEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val templateId: String,
    val componentType: String,
    val title: String,
    val tokensJson: String,
    val slotsJson: String,
    val tagsJson: String,
    val source: String,
    val parentId: Long?,
    val userPrompt: String?,
    val feedId: Long?,
    val position: Long?,
    val createdAt: Long,
    val seenAt: Long?,
    val bookmarkedAt: Long?,
    val hiddenAt: Long?,
    val thumbnailPath: String?,
    val blocksJson: String? = null,
)
