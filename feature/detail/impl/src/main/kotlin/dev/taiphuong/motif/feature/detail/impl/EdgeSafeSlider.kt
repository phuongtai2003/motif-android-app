package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.ViewConfiguration
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

private val ThumbTouchWidth = 48.dp

@Composable
internal fun EdgeSafeSlider(
    value: Int,
    range: IntRange,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sliderState = remember(range) {
        SliderState(value = value.toFloat(), trackRange = range.first.toFloat()..range.last.toFloat())
    }
    LaunchedEffect(sliderState, value) {
        if (sliderState.value.roundToInt() != value) sliderState.value = value.toFloat()
    }
    val interactionSource = remember { MutableInteractionSource() }
    TouchableBesideItsEnds {
        Slider(
            state = sliderState,
            onValueChange = { position ->
                val previous = sliderState.value.roundToInt()
                sliderState.value = position
                if (position.roundToInt() != previous) onValueChange(position.roundToInt())
            },
            modifier = modifier,
            interactionSource = interactionSource,
            thumb = { EdgeSafeThumb(interactionSource) },
        )
    }
}

@Composable
private fun EdgeSafeThumb(interactionSource: MutableInteractionSource) {
    val touchWidth = with(LocalDensity.current) { ThumbTouchWidth.toPx() }
    SliderDefaults.Thumb(
        interactionSource = interactionSource,
        modifier = Modifier.systemGestureExclusion { thumb -> thumbExclusion(thumb, touchWidth) },
    )
}

private fun thumbExclusion(thumb: LayoutCoordinates, touchWidth: Float): Rect {
    val visibleThumb = thumb.boundsInRoot().translate(-thumb.positionInRoot())
    val center = thumb.size.width / 2f
    return Rect(
        left = center - touchWidth / 2,
        top = visibleThumb.top,
        right = center + touchWidth / 2,
        bottom = visibleThumb.bottom,
    )
}

@Composable
private fun TouchableBesideItsEnds(content: @Composable () -> Unit) {
    BoxWithConstraints {
        val viewConfiguration = LocalViewConfiguration.current
        val touchTarget = DpSize(
            width = maxWidth + ThumbTouchWidth,
            height = viewConfiguration.minimumTouchTargetSize.height,
        )
        CompositionLocalProvider(
            LocalViewConfiguration provides TouchTargetConfiguration(viewConfiguration, touchTarget),
            content = content,
        )
    }
}

private class TouchTargetConfiguration(
    viewConfiguration: ViewConfiguration,
    override val minimumTouchTargetSize: DpSize,
) : ViewConfiguration by viewConfiguration
