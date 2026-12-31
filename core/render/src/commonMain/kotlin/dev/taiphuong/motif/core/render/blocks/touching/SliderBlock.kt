package dev.taiphuong.motif.core.render.blocks.touching

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.BlockTextStyle
import dev.taiphuong.motif.core.render.blocks.borderOfDesign
import dev.taiphuong.motif.core.render.blocks.shape
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook

private val ThumbSize = 28.dp

@Composable
internal fun SliderBlock(block: Block, look: BlockLook, width: Dp, tokens: DesignTokens, colors: BlockColors) {
    val percent = block.value(1)
    val part = percent.toInt() / 100f
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BlockText(block.value(0), BlockTextStyle.SmallBold, colors.text, Modifier.weight(1f))
            BlockText("$percent%", BlockTextStyle.SmallBold, colors.text)
        }
        Box(Modifier.fillMaxWidth().height(30.dp), contentAlignment = Alignment.CenterStart) {
            if (look == BlockLook.SLIDER_BLOCK) {
                SliderTrack(part, 28.dp, tokens.shape(largestRadius = 14.dp), tokens, colors)
            } else {
                SliderTrack(part, 10.dp, CircleShape, tokens, colors)
                Thumb(Modifier.offset(x = (width - ThumbSize) * part), colors)
            }
        }
    }
}

@Composable
private fun SliderTrack(part: Float, height: Dp, shape: Shape, tokens: DesignTokens, colors: BlockColors) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(height)
            .part("primary", "borderWidth")
            .clip(shape)
            .background(colors.track)
            .borderOfDesign(tokens, colors.text, shape),
    ) {
        Box(Modifier.fillMaxWidth(part).fillMaxHeight().background(colors.primary))
    }
}

@Composable
private fun Thumb(modifier: Modifier, colors: BlockColors) {
    Box(
        modifier
            .size(ThumbSize)
            .background(colors.behind, CircleShape)
            .padding(3.dp)
            .part("primary")
            .background(colors.primary, CircleShape),
    )
}
