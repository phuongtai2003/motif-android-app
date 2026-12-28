package dev.taiphuong.motif.feature.detail.impl.component.stage

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Rect

@Composable
internal fun tabletopFold(): Rect? {
    val posture = currentWindowAdaptiveInfoV2().windowPosture
    if (!posture.isTabletop) return null
    return posture.hingeList.firstOrNull { !it.isVertical && !it.isFlat }?.bounds
}
