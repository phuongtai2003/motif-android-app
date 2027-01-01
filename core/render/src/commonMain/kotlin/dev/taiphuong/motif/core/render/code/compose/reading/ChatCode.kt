package dev.taiphuong.motif.core.render.code.compose.reading

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.compose.kotlinText
import dev.taiphuong.motif.core.render.code.compose.linesInColumn
import dev.taiphuong.motif.domain.design.blocks.Block

private const val GAP = 8

internal fun chatCode(block: Block, function: String): BlockCode {
    val messages = block.lines.map { (writer, message) ->
        "Message(${kotlinText(message)}, isMine = ${writer == "me"})"
    }
    return BlockCode(linesInColumn(messages, GAP), listOf(function))
}

internal val messageInBubble = """
@Composable
private fun Message(text: String, isMine: Boolean) {
    val bubble = if (isMine) {
        Modifier.background(Primary, MyMessageCorners)
    } else {
        Modifier
            .background(FillColor, MessageCorners)
            .border(BorderWidth, TextColor, MessageCorners)
    }
    Box(Modifier.fillMaxWidth(), contentAlignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart) {
        Text(
            text = text,
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .wrapContentWidth(if (isMine) Alignment.End else Alignment.Start)
                .then(bubble)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            color = if (isMine) OnPrimary else FillText,
            fontSize = 15.sp,
            lineHeight = 21.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 4,
        )
    }
}
"""

internal val messageWithLine = """
@Composable
private fun Message(text: String, isMine: Boolean) {
    Box(Modifier.fillMaxWidth(), contentAlignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart) {
        Row(
            Modifier
                .fillMaxWidth(0.8f)
                .wrapContentWidth(if (isMine) Alignment.End else Alignment.Start)
                .height(IntrinsicSize.Min),
        ) {
            if (!isMine) LineBesideMessage(Accent)
            Text(
                text = text,
                modifier = Modifier.weight(1f, fill = false).padding(horizontal = 12.dp, vertical = 10.dp),
                color = TextColor,
                fontSize = 15.sp,
                textAlign = if (isMine) TextAlign.End else TextAlign.Start,
                lineHeight = 21.sp,
                overflow = TextOverflow.Ellipsis,
                maxLines = 4,
            )
            if (isMine) LineBesideMessage(Primary)
        }
    }
}

@Composable
private fun LineBesideMessage(color: Color) {
    Box(Modifier.width(4.dp).fillMaxHeight().background(color, CircleShape))
}
"""
