package dev.taiphuong.motif.core.render.code.compose.touching

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.compose.kotlinText
import dev.taiphuong.motif.core.render.code.compose.linesInColumn
import dev.taiphuong.motif.core.render.code.compose.pressableModifier
import dev.taiphuong.motif.core.render.code.compose.smallerWhilePressedModifier
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock
import kotlin.math.roundToInt

private const val KEY_GAP = 8

internal fun keysCode(placed: PlacedBlock, function: String): BlockCode {
    val rows = placed.block.lines
    val height = (placed.frame.height - KEY_GAP * (rows.size - 1)) / rows.size
    val calls = rows.map { keys ->
        "KeyRow(${keys.joinToString { kotlinText(it) }}, height = ${height.roundToInt()}.dp)"
    }
    return BlockCode(
        calls = linesInColumn(calls, KEY_GAP),
        functions = listOf(function, pressableModifier, smallerWhilePressedModifier),
    )
}

internal val keysAsTiles = keys(
    textColor = "FillText",
    look = """
            .background(FillColor, KeyCorners)
            .border(BorderWidth, TextColor, KeyCorners)
    """,
)

internal val outlinedKeys = keys(
    textColor = "TextColor",
    look = """
            .border(OutlineWidth, TextColor, KeyCorners)
    """,
)

internal val roundKeys = keys(
    textColor = "OnAccent",
    look = """
            .background(Accent, CircleShape)
            .border(BorderWidth, TextColor, CircleShape)
    """,
)

private fun keys(textColor: String, look: String): String = """
@Composable
private fun KeyRow(vararg keys: String, height: Dp) {
    Row(Modifier.fillMaxWidth().height(height), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        keys.forEach { key -> Key(key, Modifier.weight(1f).fillMaxHeight()) }
    }
}

@Composable
private fun Key(text: String, modifier: Modifier) {
    if (text.isEmpty()) return Spacer(modifier)
    Box(
        modifier = modifier
            .pressable { }
            ${look.trim()}
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        val isLong = text.length > 3
        Text(
            text = text,
            color = $textColor,
            fontSize = if (isLong) 14.sp else 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            lineHeight = if (isLong) 17.sp else 28.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 2,
        )
    }
}
"""
