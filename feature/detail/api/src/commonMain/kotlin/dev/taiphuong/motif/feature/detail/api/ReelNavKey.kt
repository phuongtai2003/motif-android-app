package dev.taiphuong.motif.feature.detail.api

import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.model.DesignList
import kotlinx.serialization.Serializable

@Serializable
data class ReelNavKey(
    val designId: DesignId,
    val list: DesignList,
    val isOnLastPage: Boolean = false,
) : NavKey
