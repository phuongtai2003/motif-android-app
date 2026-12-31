package dev.taiphuong.motif.core.render.blocks.reading

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.BlockTextStyle
import dev.taiphuong.motif.core.render.blocks.SmallRadius
import dev.taiphuong.motif.core.render.blocks.borderOfDesign
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook

private const val MESSAGE_PART = 0.8f
private val MessageStyle = BlockTextStyle.Cell.copy(fontSize = 15.sp, lineHeight = 21.sp)
private val CornerAtWriter = 4.dp

@Composable
internal fun ChatBlock(
    block: Block,
    look: BlockLook,
    width: Dp,
    tokens: DesignTokens,
    colors: BlockColors,
) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        block.lines.forEach { (writer, message) ->
            val isMine = writer == "me"
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart,
            ) {
                Box(Modifier.widthIn(max = width * MESSAGE_PART)) {
                    if (look == BlockLook.CHAT_BUBBLES) {
                        Bubble(message, isMine, tokens, colors)
                    } else {
                        MessageWithLine(message, isMine, colors)
                    }
                }
            }
        }
    }
}

@Composable
private fun Bubble(message: String, isMine: Boolean, tokens: DesignTokens, colors: BlockColors) {
    val round = minOf(tokens.radius, SmallRadius)
    val sharp = minOf(tokens.radius, CornerAtWriter)
    val shape = RoundedCornerShape(
        topStart = round,
        topEnd = round,
        bottomEnd = if (isMine) sharp else round,
        bottomStart = if (isMine) round else sharp,
    )
    Box(
        Modifier
            .then(
                if (isMine) {
                    Modifier.part("primary", "radius").background(colors.primary, shape)
                } else {
                    Modifier
                        .part("surface", "surfaceAlpha", "radius", "borderWidth")
                        .background(colors.fill, shape)
                        .borderOfDesign(tokens, colors.text, shape)
                },
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        BlockText(
            text = message,
            style = MessageStyle,
            color = if (isMine) colors.onPrimary else colors.textOnFill,
            mostLines = 4,
            colorToken = if (isMine) "primary" else "text",
        )
    }
}

@Composable
private fun MessageWithLine(message: String, isMine: Boolean, colors: BlockColors) {
    Row(Modifier.height(IntrinsicSize.Min)) {
        if (!isMine) LineBesideMessage(colors.accent, "accent")
        BlockText(
            text = message,
            style = MessageStyle,
            color = colors.text,
            modifier = Modifier.weight(1f, fill = false).padding(horizontal = 12.dp, vertical = 10.dp),
            mostLines = 4,
            align = if (isMine) TextAlign.End else TextAlign.Start,
        )
        if (isMine) LineBesideMessage(colors.primary, "primary")
    }
}

@Composable
private fun LineBesideMessage(color: Color, token: String) {
    Box(
        Modifier
            .width(4.dp)
            .fillMaxHeight()
            .part(token)
            .background(color, CircleShape),
    )
}
