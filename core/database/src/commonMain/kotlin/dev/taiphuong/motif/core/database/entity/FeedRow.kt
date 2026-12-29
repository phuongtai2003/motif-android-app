package dev.taiphuong.motif.core.database.entity

import androidx.room3.Embedded

data class FeedRow(@Embedded val design: DesignEntity, val collectionCount: Int)
