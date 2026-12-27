package dev.taiphuong.motif.feature.library.api

import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.model.CollectionId
import kotlinx.serialization.Serializable

@Serializable
data class CollectionNavKey(val collectionId: CollectionId) : NavKey
