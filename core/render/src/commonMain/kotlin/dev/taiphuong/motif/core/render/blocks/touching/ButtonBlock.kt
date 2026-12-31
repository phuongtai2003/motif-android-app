package dev.taiphuong.motif.core.render.blocks.touching

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.BlockTextStyle
import dev.taiphuong.motif.core.render.blocks.borderOfDesign
import dev.taiphuong.motif.core.render.blocks.outline
import dev.taiphuong.motif.core.render.blocks.pressable
import dev.taiphuong.motif.core.render.blocks.shape
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook

private val LargestRadius = 29.dp
private val ShadowOffset = 6.dp

@Composable
internal fun ButtonBlock(block: Block, look: BlockLook, tokens: DesignTokens, colors: BlockColors) {
    val shape = tokens.shape(LargestRadius)
    Box(Modifier.fillMaxSize().pressable(tokens)) {
        when (look) {
            BlockLook.BUTTON_OUTLINED -> ButtonFace(
                text = block.value(0),
                textColor = colors.text,
                token = "text",
                modifier = Modifier.part("radius", "borderWidth").outline(tokens, colors.text, shape),
            )

            BlockLook.BUTTON_SHADOW -> {
                HardShadow(shape, colors)
                ButtonFace(
                    text = block.value(0),
                    textColor = colors.onPrimary,
                    token = "primary",
                    modifier = Modifier
                        .padding(end = ShadowOffset, bottom = ShadowOffset)
                        .part("primary", "radius", "borderWidth")
                        .background(colors.primary, shape)
                        .outline(tokens, colors.text, shape),
                )
            }

            else -> ButtonFace(
                text = block.value(0),
                textColor = colors.onPrimary,
                token = "primary",
                modifier = Modifier
                    .part("primary", "radius", "borderWidth")
                    .background(colors.primary, shape)
                    .borderOfDesign(tokens, colors.text, shape),
            )
        }
    }
}

@Composable
private fun HardShadow(shape: Shape, colors: BlockColors) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(start = ShadowOffset, top = ShadowOffset)
            .background(colors.text, shape),
    )
}

@Composable
private fun ButtonFace(text: String, textColor: Color, token: String, modifier: Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        BlockText(text, BlockTextStyle.Button, textColor, Modifier.padding(horizontal = 14.dp), colorToken = token)
    }
}
