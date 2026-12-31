package dev.taiphuong.motif.core.render

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.ViewConfiguration
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.FontScaling
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.model.Recipe

internal val LocalDesignScale = compositionLocalOf { 1f }

private const val SMALLEST_TOUCH_TARGET_SCALE = 0.01f

@Composable
fun DesignFrame(
    recipe: Recipe,
    width: Dp,
    height: Dp,
    highlightedToken: String?,
    modifier: Modifier = Modifier,
    largestScale: Float = 1f,
    keepsScreenShape: Boolean = true,
) {
    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val screenDensity = LocalDensity.current
        val scale = fitScale(maxWidth.value, maxHeight.value, width.value, height.value, largestScale)
        val designDensity = remember(screenDensity, scale) { screenDensity.scaledBy(scale) }
        val screenViewConfiguration = LocalViewConfiguration.current
        val designViewConfiguration = remember(screenViewConfiguration, scale) {
            screenViewConfiguration.withTouchTargetForScale(scale)
        }
        CompositionLocalProvider(
            LocalDensity provides designDensity,
            LocalViewConfiguration provides designViewConfiguration,
            LocalDesignScale provides scale,
        ) {
            if (keepsScreenShape && recipe.blocks?.type == ComponentType.SCREEN) {
                ScreenInItsShape(recipe, width, height, highlightedToken)
            } else {
                DesignView(recipe, highlightedToken, Modifier.fillMaxSize().clipToBounds())
            }
        }
    }
}

@Composable
private fun ScreenInItsShape(recipe: Recipe, width: Dp, height: Dp, highlightedToken: String?) {
    Box(
        modifier = Modifier.fillMaxSize().clipToBounds().background(recipe.toDesignTokens().bg),
        contentAlignment = Alignment.Center,
    ) {
        DesignView(recipe, highlightedToken, Modifier.requiredSize(width, height))
    }
}

internal fun fitScale(
    availableWidth: Float,
    availableHeight: Float,
    designWidth: Float,
    designHeight: Float,
    largestScale: Float = 1f,
): Float = minOf(availableWidth / designWidth, availableHeight / designHeight, largestScale)

private fun Density.scaledBy(scale: Float): Density {
    val scaledDensity = density * scale
    return object : Density, FontScaling by this {
        override val density = scaledDensity
    }
}

private fun ViewConfiguration.withTouchTargetForScale(scale: Float): ViewConfiguration {
    val touchTargetInDesign = minimumTouchTargetSize / scale.coerceAtLeast(SMALLEST_TOUCH_TARGET_SCALE)
    return object : ViewConfiguration by this {
        override val minimumTouchTargetSize = touchTargetInDesign
    }
}
