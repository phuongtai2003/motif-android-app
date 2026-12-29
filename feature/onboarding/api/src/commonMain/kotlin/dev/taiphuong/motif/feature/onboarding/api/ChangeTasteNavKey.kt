package dev.taiphuong.motif.feature.onboarding.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class ChangeTasteNavKey(val part: TastePart) : NavKey
