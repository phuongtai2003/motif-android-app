package dev.taiphuong.motif.feature.detail.impl.component.panel

import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates

internal actual fun Modifier.withoutSystemGestures(area: (LayoutCoordinates) -> Rect): Modifier =
    systemGestureExclusion(area)
