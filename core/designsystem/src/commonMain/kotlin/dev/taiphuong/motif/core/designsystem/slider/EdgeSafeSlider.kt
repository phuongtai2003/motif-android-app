package dev.taiphuong.motif.core.designsystem.slider

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.ViewConfiguration
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

private val ThumbTouchWidth = 48.dp

@Composable
fun EdgeSafeSlider(
    value: Int,
    range: IntRange,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    trackColors: List<Color>? = null,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val sliderState = remember(range) {
        SliderState(value = value.toFloat(), trackRange = range.first.toFloat()..range.last.toFloat())
    }
    LaunchedEffect(sliderState, value) {
        if (sliderState.value.roundToInt() != value) sliderState.value = value.toFloat()
    }
    val interactionSource = remember { MutableInteractionSource() }
    val colorScheme = MaterialTheme.colorScheme
    val thumbColor = if (trackColors == null) colorScheme.primary else colorScheme.onSurface
    TouchableBesideItsEnds {
        Slider(
            state = sliderState,
            onValueChange = { position ->
                val previous = sliderState.value.roundToInt()
                sliderState.value = position
                if (position.roundToInt() != previous) onValueChange(position.roundToInt())
            },
            modifier = modifier,
            onValueChangeFinished = onValueChangeFinished,
            interactionSource = interactionSource,
            thumb = { EdgeSafeThumb(interactionSource, thumbColor) },
            track = { state ->
                if (trackColors == null) SliderDefaults.Track(state) else ColoredTrack(state, trackColors)
            },
        )
    }
}

@Composable
private fun EdgeSafeThumb(interactionSource: MutableInteractionSource, color: Color) {
    val touchWidth = with(LocalDensity.current) { ThumbTouchWidth.toPx() }
    SliderDefaults.Thumb(
        interactionSource = interactionSource,
        modifier = Modifier.withoutSystemGestures { thumb -> thumbExclusion(thumb, touchWidth) },
        colors = SliderDefaults.colors(thumbColor = color),
    )
}

@Composable
private fun ColoredTrack(sliderState: SliderState, colors: List<Color>) {
    SliderDefaults.Track(
        sliderState = sliderState,
        modifier = Modifier
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                val colorsFromLeft = if (layoutDirection == LayoutDirection.Rtl) colors.reversed() else colors
                drawContent()
                drawRect(Brush.horizontalGradient(colorsFromLeft), blendMode = BlendMode.SrcIn)
            },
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
