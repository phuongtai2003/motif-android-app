package dev.taiphuong.motif.core.render

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import dev.taiphuong.motif.core.designsystem.GlassBackdrop
import dev.taiphuong.motif.core.render.blocks.ArrangedDesign
import dev.taiphuong.motif.core.render.widget.WidgetHomeScreen
import dev.taiphuong.motif.domain.design.model.Recipe

internal val designTextStyle = Typography().bodyLarge

@Composable
fun DesignView(
    recipe: Recipe,
    highlightedToken: String?,
    modifier: Modifier = Modifier,
) {
    val blocks = recipe.blocks
    val template = templateRegistry[recipe.template]
    if (blocks == null && template == null) return
    val tokens = remember(recipe) { recipe.toDesignTokens() }
    val slots = remember(recipe.slots) { Slots(recipe.slots) }
    CompositionLocalProvider(
        LocalHighlightedToken provides highlightedToken,
        LocalTextStyle provides designTextStyle,
        LocalContentColor provides Color.Black,
    ) {
        GlassBackdrop {
            Box(modifier) {
                when {
                    blocks?.widget != null -> WidgetHomeScreen(recipe)
                    blocks != null -> ArrangedDesign(blocks, tokens)
                    else -> template?.invoke(tokens, slots)
                }
            }
        }
    }
}
