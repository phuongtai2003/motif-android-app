package dev.taiphuong.motif.feature.detail.impl.reel.component

import androidx.compose.animation.core.snap
import androidx.compose.foundation.gestures.TargetedFlingBehavior
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput

private const val NEXT = 1
private const val PREVIOUS = -1

@Composable
internal fun pageFling(pagerState: PagerState): TargetedFlingBehavior {
    val animationScale = rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
    return if (animationScale == 0f) {
        PagerDefaults.flingBehavior(pagerState, snapAnimationSpec = snap())
    } else {
        PagerDefaults.flingBehavior(pagerState)
    }
}

internal fun Modifier.onPageKey(onMove: (Int) -> Unit): Modifier = onPreviewKeyEvent { event ->
    val direction = when (event.key) {
        Key.DirectionDown, Key.PageDown -> NEXT
        Key.DirectionUp, Key.PageUp -> PREVIOUS
        else -> return@onPreviewKeyEvent false
    }
    if (event.type == KeyEventType.KeyDown) onMove(direction)
    true
}

@Composable
internal fun Modifier.onWheelStep(onMove: (Int) -> Unit): Modifier {
    val currentOnMove by rememberUpdatedState(onMove)
    return pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                if (event.type != PointerEventType.Scroll) continue
                val distance = event.changes.sumOf { it.scrollDelta.y.toDouble() }
                event.changes.forEach { it.consume() }
                if (distance != 0.0) currentOnMove(if (distance > 0) NEXT else PREVIOUS)
            }
        }
    }
}
