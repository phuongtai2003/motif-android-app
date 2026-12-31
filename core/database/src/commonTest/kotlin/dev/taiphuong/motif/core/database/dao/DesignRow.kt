package dev.taiphuong.motif.core.database.dao

import dev.taiphuong.motif.core.database.entity.DesignEntity

internal fun designRow(
    title: String,
    feedId: Long? = 1,
    position: Long? = 0,
    bookmarkedAt: Long? = null,
    hiddenAt: Long? = null,
    seenAt: Long? = null,
) = DesignEntity(
    templateId = "sampler_01",
    componentType = "SAMPLER",
    title = title,
    tokensJson = "{}",
    slotsJson = "{}",
    tagsJson = "[]",
    source = "SAMPLE",
    parentId = null,
    userPrompt = null,
    feedId = feedId,
    position = position,
    createdAt = 0,
    seenAt = seenAt,
    bookmarkedAt = bookmarkedAt,
    hiddenAt = hiddenAt,
    thumbnailPath = null,
)
