package dev.taiphuong.motif.core.render.code.compose.numbers

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.compose.pickedModifier
import dev.taiphuong.motif.core.render.code.compose.smallerWhilePressedModifier
import dev.taiphuong.motif.core.render.code.compose.text
import dev.taiphuong.motif.domain.design.blocks.Block

internal fun starsCode(block: Block, function: String): BlockCode =
    BlockCode("Stars(${block.text(0)})", function, starPath, pickedModifier, smallerWhilePressedModifier)

private val starPath = """
private fun starPath(size: Size) = Path().apply {
    repeat(10) { index ->
        val angle = index * PI.toFloat() / 5
        val radius = if (index % 2 == 0) size.width / 2 else size.width * 0.24f
        val x = size.width / 2 + radius * sin(angle)
        val y = size.height * 0.525f - radius * cos(angle)
        if (index == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}
"""

private val starToPick = """
@Composable
private fun Star(name: String, isFull: Boolean, modifier: Modifier) {
    Canvas(modifier.semantics { contentDescription = name }) {
        val color = if (isFull) Primary else EmptyStar
        drawPath(starPath(size), color)
        drawPath(starPath(size), color, style = Stroke(4.dp.toPx(), join = StrokeJoin.Round))
    }
}
"""

internal val onlyStars = """
@Composable
private fun Stars(start: String) {
    var stars by remember { mutableStateOf(start) }
    Row(
        modifier = Modifier.fillMaxWidth().height(40.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        listOf("1", "2", "3", "4", "5").forEach { star ->
            Star(
                name = star,
                isFull = star.toInt() - 0.5f <= stars.toFloat(),
                modifier = Modifier.size(36.dp).picked(star == stars, Role.RadioButton) { stars = star },
            )
        }
    }
}
""" + starToPick

internal val starsWithNumber = """
@Composable
private fun Stars(start: String) {
    var stars by remember { mutableStateOf(start) }
    Row(
        modifier = Modifier.fillMaxWidth().height(52.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stars,
            modifier = Modifier.padding(end = 6.dp),
            color = TextColor,
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.4).sp,
            lineHeight = 48.sp,
            maxLines = 1,
        )
        listOf("1", "2", "3", "4", "5").forEach { star ->
            Star(
                name = star,
                isFull = star.toInt() - 0.5f <= stars.toFloat(),
                modifier = Modifier.size(26.dp).picked(star == stars, Role.RadioButton) { stars = star },
            )
        }
    }
}
""" + starToPick
