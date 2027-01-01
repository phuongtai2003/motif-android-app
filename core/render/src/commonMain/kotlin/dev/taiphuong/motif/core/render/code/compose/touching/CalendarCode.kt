package dev.taiphuong.motif.core.render.code.compose.touching

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.compose.pickedModifier
import dev.taiphuong.motif.core.render.code.compose.smallerWhilePressedModifier
import dev.taiphuong.motif.core.render.code.compose.text
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock
import dev.taiphuong.motif.domain.design.blocks.daysInMonth
import dev.taiphuong.motif.domain.design.blocks.emptyDaysBefore
import dev.taiphuong.motif.domain.design.blocks.weeksInMonth
import kotlin.math.roundToInt

private const val HEIGHT_ABOVE_DAYS = 54

internal fun calendarCode(placed: PlacedBlock, function: String): BlockCode {
    val block = placed.block
    val month = block.value(0)
    val rowHeight = (placed.frame.height - HEIGHT_ABOVE_DAYS) / weeksInMonth(month)
    val arguments = listOf(
        block.text(0),
        "firstColumn = ${emptyDaysBefore(month)}",
        "days = ${daysInMonth(month)}",
        "picked = ${block.value(1)}",
        "rowHeight = ${rowHeight.roundToInt()}.dp",
    )
    return BlockCode("Calendar(${arguments.joinToString()})", function, pickedModifier, smallerWhilePressedModifier)
}

private val calendarMonth = """
@Composable
private fun Calendar(month: String, firstColumn: Int, days: Int, picked: Int, rowHeight: Dp) {
    var pickedDay by remember { mutableIntStateOf(picked) }
    Column(Modifier.fillMaxWidth()) {
        Text(
            text = month,
            modifier = Modifier.padding(vertical = 2.dp),
            color = TextColor,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 26.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
        Row(Modifier.fillMaxWidth().height(24.dp)) {
            listOf("M", "T", "W", "T", "F", "S", "S").forEach { weekday ->
                Text(
                    text = weekday,
                    modifier = Modifier.weight(1f),
                    color = QuietText,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp,
                    maxLines = 1,
                )
            }
        }
        for (monday in 1 - firstColumn..days step 7) {
            Row(Modifier.fillMaxWidth().height(rowHeight), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                for (day in monday until monday + 7) {
                    val cell = Modifier.weight(1f).fillMaxHeight()
                    if (day in 1..days) {
                        val isPicked = day == pickedDay
                        Day(day, isPicked, cell.picked(isPicked, Role.RadioButton) { pickedDay = day })
                    } else {
                        Spacer(cell)
                    }
                }
            }
        }
    }
}
"""

internal val calendarWithCircles = calendarMonth + $$"""
@Composable
private fun Day(day: Int, isPicked: Boolean, modifier: Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .aspectRatio(1f)
                .background(if (isPicked) Primary else Color.Transparent, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "$day",
                color = if (isPicked) OnPrimary else TextColor,
                fontSize = 14.sp,
                fontWeight = if (isPicked) FontWeight.Bold else FontWeight.Normal,
                lineHeight = 20.sp,
                maxLines = 1,
            )
        }
    }
}
"""

internal val calendarWithTiles = calendarMonth + $$"""
@Composable
private fun Day(day: Int, isPicked: Boolean, modifier: Modifier) {
    Box(
        modifier = modifier
            .padding(vertical = 1.5.dp)
            .background(if (isPicked) Primary else FillColor, DayCorners),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "$day",
            color = if (isPicked) OnPrimary else FillText,
            fontSize = 14.sp,
            fontWeight = if (isPicked) FontWeight.Bold else FontWeight.Normal,
            lineHeight = 20.sp,
            maxLines = 1,
        )
    }
}
"""
