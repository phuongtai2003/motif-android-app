package dev.taiphuong.motif.core.render.blocks.reading

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.Emoji
import dev.taiphuong.motif.core.render.blocks.FlowerShape
import dev.taiphuong.motif.core.render.blocks.borderOfDesign
import dev.taiphuong.motif.core.render.blocks.shape
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.core.render.widget.LiveEmoji
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.widget.model.LiveTextName

private val NarrowestScene = 200.dp

@Composable
internal fun PictureBlock(
    block: Block,
    look: BlockLook,
    width: Dp,
    height: Dp,
    tokens: DesignTokens,
    colors: BlockColors,
    live: LiveTextName? = null,
) {
    val emoji = block.value(0)
    val size = minOf(width, height)
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when {
            look == BlockLook.PICTURE_PLAIN -> LiveEmoji(emoji, (size.value * 0.72f).sp, live)

            look == BlockLook.PICTURE_FLOWER -> Sticker(emoji, size, 0.46f, FlowerShape, Modifier, colors, live)

            look == BlockLook.PICTURE_SCENE && width > NarrowestScene -> Scene(emoji, size, tokens, colors)

            else -> {
                val border = Modifier.part("borderWidth").borderOfDesign(tokens, colors.text, CircleShape)
                Sticker(emoji, size, 0.5f, CircleShape, border, colors, live)
            }
        }
    }
}

@Composable
private fun Sticker(
    emoji: String,
    size: Dp,
    emojiPart: Float,
    shape: Shape,
    border: Modifier,
    colors: BlockColors,
    live: LiveTextName?,
) {
    Box(
        modifier = Modifier
            .size(size)
            .part("accent")
            .background(colors.accent, shape)
            .then(border),
        contentAlignment = Alignment.Center,
    ) {
        LiveEmoji(emoji, (size.value * emojiPart).sp, live)
    }
}

@Composable
private fun Scene(emoji: String, size: Dp, tokens: DesignTokens, colors: BlockColors) {
    val shape = tokens.shape(largestRadius = tokens.radius)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .part("primary", "accent", "radius", "borderWidth")
            .clip(shape)
            .background(Brush.linearGradient(listOf(colors.primary, colors.accent)))
            .borderOfDesign(tokens, colors.text, shape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) { drawHills(colors.accent, tokens.bg) }
        Emoji(emoji, (size.value * 0.5f).sp)
    }
}

private fun DrawScope.drawHills(front: Color, light: Color) {
    drawCircle(
        color = front.copy(alpha = 0.55f),
        radius = size.height * 0.62f,
        center = Offset(size.width * 0.86f, size.height * 0.95f),
    )
    drawCircle(
        color = light.copy(alpha = 0.22f),
        radius = size.height * 0.5f,
        center = Offset(size.width * 0.12f, size.height * 0.12f),
    )
}
