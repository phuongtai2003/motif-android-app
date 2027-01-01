package dev.taiphuong.motif.core.render.code.reading

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.heightWhenStretched
import dev.taiphuong.motif.core.render.code.text
import dev.taiphuong.motif.domain.design.blocks.CountLines
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock
import dev.taiphuong.motif.domain.design.blocks.bigValueSize
import kotlin.math.roundToInt

private const val LARGEST_NUMBER = 48f
private const val ROOM_AROUND_NUMBER = 22f

internal fun twoSidesCode(placed: PlacedBlock, countNumberLines: CountLines, functions: String): BlockCode {
    val block = placed.block
    val numberWidth = placed.frame.width / 2 - ROOM_AROUND_NUMBER
    val size = listOf(1, 3)
        .minOf { bigValueSize(block.value(it), numberWidth, countNumberLines) }
        .coerceAtMost(LARGEST_NUMBER)
    val texts = (0..3).joinToString { block.text(it) }
    return BlockCode("TwoSides($texts, size = ${size.roundToInt()}.sp${placed.heightWhenStretched()})", functions)
}

internal val sidesWithLine = """
@Composable
private fun TwoSides(
    firstName: String,
    first: String,
    secondName: String,
    second: String,
    size: TextUnit,
    height: Dp = 90.dp,
) {
    Row(Modifier.height(height)) {
        Side(firstName, first, size, Modifier.weight(1f))
        Box(Modifier.width(1.5.dp).fillMaxHeight().background(LineColor))
        Side(secondName, second, size, Modifier.weight(1f))
    }
}

@Composable
private fun Side(name: String, number: String, size: TextUnit, modifier: Modifier) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = name,
            color = QuietText,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 18.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
        Text(
            text = number,
            color = TextColor,
            fontSize = size,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.4).sp,
            lineHeight = 56.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
    }
}
"""

internal val filledSides = """
@Composable
private fun TwoSides(
    firstName: String,
    first: String,
    secondName: String,
    second: String,
    size: TextUnit,
    height: Dp = 118.dp,
) {
    Row(Modifier.height(height), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Side(firstName, first, size, OnPrimary, Modifier.weight(1f).background(Primary, CardCorners))
        Side(secondName, second, size, OnAccent, Modifier.weight(1f).background(Accent, CardCorners))
    }
}

@Composable
private fun Side(name: String, number: String, size: TextUnit, color: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .border(BorderWidth, TextColor, CardCorners)
            .padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = name,
            color = color,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 18.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
        Text(
            text = number,
            color = color,
            fontSize = size,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.4).sp,
            lineHeight = 56.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
    }
}
"""
