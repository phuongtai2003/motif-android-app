package dev.taiphuong.motif.feature.library.api

import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.model.DesignId
import kotlinx.serialization.Serializable

@Serializable
data class AddToCollectionNavKey(val designId: DesignId) : NavKey
