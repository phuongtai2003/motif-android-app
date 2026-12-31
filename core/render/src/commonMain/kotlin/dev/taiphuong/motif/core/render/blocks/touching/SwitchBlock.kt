package dev.taiphuong.motif.core.render.blocks.touching

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.BlockTextStyle
import dev.taiphuong.motif.core.render.blocks.borderOfDesign
import dev.taiphuong.motif.core.render.blocks.outline
import dev.taiphuong.motif.core.render.blocks.shape
import dev.taiphuong.motif.core.render.blocks.toggled
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook

private val ThumbSize = 24.dp
private val LargestSquareRadius = 8.dp

@Composable
internal fun SwitchBlock(block: Block, look: BlockLook, tokens: DesignTokens, colors: BlockColors) {
    var isOn by remember(block) { mutableStateOf(block.value(1) == "on") }
    Row(
        modifier = Modifier.fillMaxSize().toggled(tokens, isOn, Role.Switch) { isOn = it },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BlockText(
            text = block.value(0),
            style = BlockTextStyle.Body.copy(fontWeight = FontWeight.Medium),
            color = colors.text,
            modifier = Modifier.weight(1f),
            mostLines = 2,
        )
        val shape = if (look == BlockLook.SWITCH_SQUARE) {
            tokens.shape(LargestSquareRadius, part = 0.4f)
        } else {
            CircleShape
        }
        SwitchTrack(isOn, shape, tokens, colors)
    }
}

@Composable
private fun SwitchTrack(isOn: Boolean, shape: Shape, tokens: DesignTokens, colors: BlockColors) {
    val thumbOffset by animateDpAsState(if (isOn) ThumbSize else 0.dp, label = "thumb")
    Box(
        Modifier
            .size(56.dp, 32.dp)
            .part("primary", "borderWidth")
            .background(if (isOn) colors.primary else colors.track, shape)
            .then(
                if (isOn) {
                    Modifier.borderOfDesign(tokens, colors.text, shape)
                } else {
                    Modifier.outline(tokens, colors.text, shape)
                },
            )
            .padding(4.dp),
    ) {
        Box(
            Modifier
                .offset { IntOffset(thumbOffset.roundToPx(), 0) }
                .size(ThumbSize)
                .background(if (isOn) colors.onPrimary else colors.text, shape),
        )
    }
}
