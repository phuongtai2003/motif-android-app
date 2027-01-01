package dev.taiphuong.motif.core.render.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.DisplayOnly
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.blocks.Scaled
import dev.taiphuong.motif.core.render.fitScale
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.core.render.toDesignTokens
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.widget.WidgetSize

private const val GAP = 18
private const val EDGES = 20
private const val SHORT_SIDE = 338
private const val LONG_SIDE = SHORT_SIDE + GAP + SHORT_SIDE
private const val DARK_BELOW_LUMINANCE = 0.3f
private val Night = Color(0xFF05050A)
private val WidgetShape = RoundedCornerShape(26.dp)
private val IconShape = RoundedCornerShape(16.dp)

@Composable
fun WidgetHomeScreen(
    recipe: Recipe,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    showsLarge: Boolean = true,
) {
    val arrangement = checkNotNull(recipe.blocks)
    val tokens = remember(recipe) { recipe.toDesignTokens() }
    DisplayOnly(modifier) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .part("primary", "accent")
                .background(Brush.verticalGradient(tokens.homeScreenColors()))
                .padding(contentPadding),
            contentAlignment = Alignment.Center,
        ) {
            val besideEachOther = scaleFor(LONG_SIDE, SHORT_SIDE, maxWidth.value, maxHeight.value)
            val belowEachOther = scaleFor(SHORT_SIDE, LONG_SIDE, maxWidth.value, maxHeight.value)
            val withoutLarge = scaleFor(SHORT_SIDE, SHORT_SIDE, maxWidth.value, maxHeight.value)
            when {
                maxWidth <= 0.dp || maxHeight <= 0.dp -> Unit

                !showsLarge -> Scaled(withoutLarge) { WideAndSmall(arrangement, tokens) }

                besideEachOther > belowEachOther -> Scaled(besideEachOther) {
                    Row(horizontalArrangement = Arrangement.spacedBy(GAP.dp)) {
                        RoundedWidget(arrangement, tokens, WidgetSize.LARGE)
                        WideAndSmall(arrangement, tokens)
                    }
                }

                else -> Scaled(belowEachOther) {
                    Column(verticalArrangement = Arrangement.spacedBy(GAP.dp)) {
                        WideAndSmall(arrangement, tokens)
                        RoundedWidget(arrangement, tokens, WidgetSize.LARGE)
                    }
                }
            }
        }
    }
}

fun Recipe.colorAtTop(): Color {
    val tokens = toDesignTokens()
    return if (blocks?.widget == null) tokens.bg else tokens.homeScreenColors().first()
}

private fun scaleFor(width: Int, height: Int, availableWidth: Float, availableHeight: Float): Float =
    fitScale(availableWidth, availableHeight, (width + EDGES).toFloat(), (height + EDGES).toFloat())

private val DesignTokens.isDark: Boolean get() = bg.luminance() < DARK_BELOW_LUMINANCE

private fun DesignTokens.homeScreenColors(): List<Color> =
    if (isDark) {
        listOf(lerp(accent, Night, 0.62f), lerp(primary, Night, 0.6f))
    } else {
        listOf(lerp(accent, Color.White, 0.35f), lerp(primary, Color.White, 0.42f))
    }

@Composable
private fun WideAndSmall(arrangement: BlockArrangement, tokens: DesignTokens) {
    Column(Modifier.width(SHORT_SIDE.dp), verticalArrangement = Arrangement.spacedBy(GAP.dp)) {
        RoundedWidget(arrangement, tokens, WidgetSize.WIDE)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            RoundedWidget(arrangement, tokens, WidgetSize.SMALL)
            EmptyIcons(Color.White.copy(alpha = if (tokens.isDark) 0.16f else 0.5f))
        }
    }
}

@Composable
private fun RoundedWidget(arrangement: BlockArrangement, tokens: DesignTokens, size: WidgetSize) {
    WidgetView(arrangement, tokens, size, Modifier.clip(WidgetShape))
}

@Composable
private fun EmptyIcons(color: Color) {
    Column(
        modifier = Modifier.size(WidgetSize.SMALL.width.dp, WidgetSize.SMALL.height.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
    ) {
        repeat(2) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                repeat(2) { Box(Modifier.size(54.dp).background(color, IconShape)) }
            }
        }
    }
}
