package dev.taiphuong.motif.core.render

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import dev.taiphuong.motif.core.designsystem.GlassBackdrop
import dev.taiphuong.motif.domain.design.Recipe

@Composable
fun DesignView(
    recipe: Recipe,
    highlightedToken: String?,
    modifier: Modifier = Modifier,
) {
    val template = templateRegistry[recipe.template] ?: return
    val tokens = remember(recipe) { recipe.toDesignTokens() }
    val slots = remember(recipe.slots) { Slots(recipe.slots) }
    CompositionLocalProvider(LocalHighlightedToken provides highlightedToken) {
        GlassBackdrop {
            Box(modifier) {
                template(tokens, slots)
            }
        }
    }
}
