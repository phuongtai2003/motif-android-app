package dev.taiphuong.motif.feature.detail.api

import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.model.DesignId
import kotlinx.serialization.Serializable

@Serializable
data class DetailNavKey(val designId: DesignId) : NavKey
