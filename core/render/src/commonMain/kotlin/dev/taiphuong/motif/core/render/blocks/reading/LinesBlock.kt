package dev.taiphuong.motif.core.render.blocks.reading

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.BlockTextStyle
import dev.taiphuong.motif.core.render.blocks.shape
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook

private val QuietLineStyle = BlockTextStyle.Body.copy(fontSize = 17.sp, lineHeight = 26.sp)
private val LitLineStyle = BlockTextStyle.Subheading.copy(fontSize = 26.sp, lineHeight = 34.sp)

@Composable
internal fun LinesBlock(block: Block, look: BlockLook, tokens: DesignTokens, colors: BlockColors) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        QuietLine(block.value(0), colors)
        if (look == BlockLook.LINES_MARKER) {
            Box(
                Modifier
                    .part("primary", "radius")
                    .background(colors.primary, tokens.shape())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                LitLine(block.value(1), colors.onPrimary)
            }
        } else {
            LitLine(block.value(1), colors.strong)
        }
        QuietLine(block.value(2), colors)
    }
}

@Composable
private fun QuietLine(text: String, colors: BlockColors) {
    BlockText(text, QuietLineStyle, colors.quiet, mostLines = 2, align = TextAlign.Center)
}

@Composable
private fun LitLine(text: String, color: Color) {
    BlockText(text, LitLineStyle, color, mostLines = 3, align = TextAlign.Center, colorToken = "primary")
}
