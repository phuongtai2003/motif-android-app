package dev.taiphuong.motif.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

private val LocalGlassState = compositionLocalOf<HazeState?> { null }

@Composable
fun GlassBackdrop(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalGlassState provides rememberHazeState(), content = content)
}

@Composable
fun Modifier.glassSource(): Modifier {
    val state = LocalGlassState.current ?: return this
    return hazeSource(state)
}

@Composable
fun Modifier.glassBlur(radius: Dp, shape: Shape): Modifier {
    val state = LocalGlassState.current
    val style = remember(radius) {
        HazeBlurStyle {
            blurRadius(radius)
            noiseFactor(0f)
        }
    }
    if (state == null || radius <= 0.dp) return this
    return clip(shape).hazeBlur(input = HazeInput.Backdrop(state), style = style)
}
