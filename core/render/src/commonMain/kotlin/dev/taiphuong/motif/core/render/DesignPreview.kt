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

private val PreviewSize = DpSize(360.dp, 450.dp)

@Composable
fun DesignPreview(recipe: Recipe, modifier: Modifier = Modifier) {
    val densityWithNormalFontSize = Density(LocalDensity.current.density, fontScale = 1f)
    DisplayOnly(modifier.aspectRatio(PreviewSize.width / PreviewSize.height)) {
        CompositionLocalProvider(LocalDensity provides densityWithNormalFontSize) {
            DesignFrame(
                recipe = recipe,
                width = PreviewSize.width,
                height = PreviewSize.height,
                highlightedToken = null,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
