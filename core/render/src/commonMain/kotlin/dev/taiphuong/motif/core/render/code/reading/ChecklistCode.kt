package dev.taiphuong.motif.core.render.code.reading

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.kotlinText
import dev.taiphuong.motif.core.render.code.linesInColumn
import dev.taiphuong.motif.core.render.code.smallerWhilePressedModifier
import dev.taiphuong.motif.core.render.code.toggledModifier
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock
import dev.taiphuong.motif.domain.design.blocks.extraHeight
import dev.taiphuong.motif.domain.design.blocks.guessLinesInWidestFont
import kotlin.math.roundToInt

internal fun checklistCode(placed: PlacedBlock, functions: String): BlockCode {
    val items = placed.block.lines.map { (text, state) ->
        "CheckItem(${kotlinText(text)}, startsDone = ${state == "done"})"
    }
    val gap = placed.extraHeight(guessLinesInWidestFont) / (items.size - 1).coerceAtLeast(1)
    return BlockCode(
        calls = linesInColumn(items, gap.roundToInt()),
        functions = listOf(functions, toggledModifier, smallerWhilePressedModifier),
    )
}

private val checkBox = """
@Composable
private fun CheckBox(isDone: Boolean, shape: Shape) {
    val look = if (isDone) {
        Modifier.background(Primary, shape)
    } else {
        Modifier.border(OutlineWidth, TextColor, shape)
    }
    Box(Modifier.size(24.dp).then(look), contentAlignment = Alignment.Center) {
        if (isDone) {
            Canvas(Modifier.size(14.dp)) {
                val mark = Path().apply {
                    moveTo(size.width * 0.08f, size.height * 0.55f)
                    lineTo(size.width * 0.38f, size.height * 0.85f)
                    lineTo(size.width * 0.95f, size.height * 0.2f)
                }
                val stroke = Stroke(2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                drawPath(mark, OnPrimary, style = stroke)
            }
        }
    }
}
"""

internal val itemWithBox = """
@Composable
private fun CheckItem(text: String, startsDone: Boolean) {
    var isDone by remember { mutableStateOf(startsDone) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggled(isDone, Role.Checkbox) { isDone = it }
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CheckBox(isDone, BoxCorners)
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            color = TextColor,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 2,
        )
    }
}
""" + checkBox

internal val itemWithCircle = """
@Composable
private fun CheckItem(text: String, startsDone: Boolean) {
    var isDone by remember { mutableStateOf(startsDone) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggled(isDone, Role.Checkbox) { isDone = it }
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CheckBox(isDone, CircleShape)
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            color = if (isDone) QuietText else TextColor,
            fontSize = 16.sp,
            textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
            lineHeight = 24.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 2,
        )
    }
}
""" + checkBox
