package dev.taiphuong.motif.core.render.blocks.touching

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.BlockTextStyle
import dev.taiphuong.motif.core.render.blocks.borderOfDesign
import dev.taiphuong.motif.core.render.blocks.outline
import dev.taiphuong.motif.core.render.blocks.shape
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook

private val LargestRadius = 26.dp

@Composable
internal fun FieldBlock(block: Block, look: BlockLook, tokens: DesignTokens, colors: BlockColors) {
    val isFilled = look == BlockLook.FIELD_FILLED
    val isLine = look == BlockLook.FIELD_LINE
    Box(
        modifier = Modifier.fillMaxSize().fieldShape(look, tokens, colors),
        contentAlignment = Alignment.CenterStart,
    ) {
        BlockText(
            text = block.value(0),
            style = BlockTextStyle.Body,
            color = if (isFilled) colors.quietOnFill else colors.quiet,
            modifier = Modifier.padding(horizontal = if (isLine) 2.dp else 18.dp),
        )
        if (isLine) {
            Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(2.dp).background(colors.text))
        }
    }
}

@Composable
private fun Modifier.fieldShape(look: BlockLook, tokens: DesignTokens, colors: BlockColors): Modifier {
    val shape = tokens.shape(LargestRadius)
    return when (look) {
        BlockLook.FIELD_FILLED ->
            part("surface", "surfaceAlpha", "radius", "borderWidth")
                .background(colors.fill, shape)
                .borderOfDesign(tokens, colors.text, shape)

        BlockLook.FIELD_OUTLINED -> part("radius", "borderWidth").outline(tokens, colors.text, shape)

        else -> this
    }
}
