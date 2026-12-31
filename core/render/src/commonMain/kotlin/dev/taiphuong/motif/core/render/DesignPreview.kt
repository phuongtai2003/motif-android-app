package dev.taiphuong.motif.core.render

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.DisplayOnly
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.model.Recipe

private val ScreenSize = DpSize(360.dp, 740.dp)
private val CellSize = DpSize(360.dp, 450.dp)
private val SmallControlSize = DpSize(280.dp, 350.dp)

fun reelPageSize(type: ComponentType): DpSize = when (type) {
    ComponentType.SCREEN -> ScreenSize

    ComponentType.BUTTON,
    ComponentType.INPUT,
    ComponentType.TOGGLE,
    ComponentType.NAVIGATION,
    ComponentType.LOADER,
    ComponentType.DATE_PICKER,
    -> SmallControlSize

    ComponentType.CARD, ComponentType.LIST, ComponentType.CHART, ComponentType.EMPTY_STATE -> CellSize
}

@Composable
fun DesignPreview(recipe: Recipe, modifier: Modifier = Modifier, size: DpSize = CellSize) {
    DisplayOnly(modifier.aspectRatio(size.width / size.height)) {
        LiveDesign(recipe, size, Modifier.fillMaxSize())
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
        )
    }
}
