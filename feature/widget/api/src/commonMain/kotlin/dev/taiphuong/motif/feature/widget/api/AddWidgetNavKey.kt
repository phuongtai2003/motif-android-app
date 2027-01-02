package dev.taiphuong.motif.feature.widget.api

import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.model.DesignId
import kotlinx.serialization.Serializable

@Serializable
data class AddWidgetNavKey(val designId: DesignId) : NavKey
