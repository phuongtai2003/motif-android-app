package dev.taiphuong.motif.feature.practice.impl.component

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.times
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.render.LiveDesign
import dev.taiphuong.motif.core.render.designPageSize
import dev.taiphuong.motif.domain.design.model.Recipe

internal val Recipe.pageSize: DpSize get() = designPageSize(blocks?.type ?: ComponentType.CARD)

@Composable
internal fun WholeDesign(recipe: Recipe, modifier: Modifier = Modifier) {
    val page = recipe.pageSize
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val scale = minOf(maxWidth / page.width, maxHeight / page.height)
        if (scale > 0) {
            LiveDesign(
                recipe = recipe,
                size = page,
                modifier = Modifier.size(page * scale).clip(MaterialTheme.shapes.large),
                largestScale = scale,
            )
        }
    }
}
