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
import dev.taiphuong.motif.domain.design.model.Recipe

private val CellSize = DpSize(360.dp, 450.dp)

@Composable
fun DesignPreview(recipe: Recipe, modifier: Modifier = Modifier, size: DpSize = CellSize) {
    DisplayOnly(modifier.aspectRatio(size.width / size.height)) {
        LiveDesign(recipe, size, Modifier.fillMaxSize())
    }
}

@Composable
fun LiveDesign(recipe: Recipe, size: DpSize, modifier: Modifier = Modifier) {
    val densityWithNormalFontSize = Density(LocalDensity.current.density, fontScale = 1f)
    CompositionLocalProvider(LocalDensity provides densityWithNormalFontSize) {
        DesignFrame(
            recipe = recipe,
            width = size.width,
            height = size.height,
            highlightedToken = null,
            modifier = modifier,
        )
    }
}
