package dev.taiphuong.motif.core.render

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.DisplayOnly
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.render.widget.WidgetHomeScreen
import dev.taiphuong.motif.domain.design.blocks.pageSizeOf
import dev.taiphuong.motif.domain.design.model.Recipe

internal val LocalDesignMoves = compositionLocalOf { true }

private val CellSize = DpSize(360.dp, 450.dp)

internal val Recipe.pageSize: DpSize get() = blocks?.let { designPageSize(it.type) } ?: CellSize

fun designPageSize(type: ComponentType): DpSize = pageSizeOf(type).let { DpSize(it.width.dp, it.height.dp) }

@Composable
fun DesignPreview(recipe: Recipe, modifier: Modifier = Modifier, size: DpSize = CellSize) {
    DisplayOnly(modifier.aspectRatio(size.width / size.height)) {
        CompositionLocalProvider(LocalDesignMoves provides false) {
            when (recipe.blocks?.type) {
                null -> LiveDesign(recipe, size, Modifier.fillMaxSize())
                ComponentType.SCREEN -> TopOfScreen(recipe)
                ComponentType.WIDGET -> WidgetHomeScreen(recipe, Modifier.fillMaxSize(), showsLarge = false)
                else -> LiveDesign(recipe, recipe.pageSize, Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
internal fun TopOfScreen(recipe: Recipe) {
    val screenSize = designPageSize(ComponentType.SCREEN)
    Box(Modifier.fillMaxSize().clipToBounds()) {
        LiveDesign(
            recipe = recipe,
            size = screenSize,
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(Alignment.Top, unbounded = true)
                .aspectRatio(screenSize.width / screenSize.height),
        )
    }
}

@Composable
fun LiveDesign(recipe: Recipe, size: DpSize, modifier: Modifier = Modifier, largestScale: Float = 1f) {
    val densityWithNormalFontSize = Density(LocalDensity.current.density, fontScale = 1f)
    CompositionLocalProvider(LocalDensity provides densityWithNormalFontSize) {
        DesignFrame(
            recipe = recipe,
            width = size.width,
            height = size.height,
            highlightedToken = null,
            modifier = modifier,
            largestScale = largestScale,
            keepsScreenShape = false,
        )
    }
}
