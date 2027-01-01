package dev.taiphuong.motif.core.render.code.compose.numbers

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.numbers
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock
import kotlin.math.roundToInt

internal fun barsCode(placed: PlacedBlock, function: String): BlockCode =
    BlockCode(
        "Bars(${placed.block.numbersInKotlin()}, height = ${placed.frame.height.roundToInt()}.dp)",
        function,
        heightsOfBars,
    )

internal fun Block.numbersInKotlin(): String = numbers().joinToString { "${it}f" }

private val heightsOfBars = """
private fun heightsOf(numbers: FloatArray): List<Float> {
    val ground = minOf(numbers.min(), 0f)
    val span = numbers.max() - ground
    return numbers.map { number -> if (span > 0) maxOf((number - ground) / span, 0.05f) else 0.05f }
}
"""

internal val solidBars = """
@Composable
private fun Bars(vararg numbers: Float, height: Dp) {
    val heights = heightsOf(numbers)
    val highest = heights.indexOf(heights.max())
    Row(
        modifier = Modifier.fillMaxWidth().height(height),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.Bottom,
    ) {
        heights.forEachIndexed { index, part ->
            Box(
                Modifier
                    .weight(1f, fill = false)
                    .width(64.dp)
                    .fillMaxHeight(part)
                    .background(if (index == highest) Primary else Accent, BarCorners)
                    .border(BorderWidth, TextColor, BarCorners),
            )
        }
    }
}
"""

internal val slimBars = """
@Composable
private fun Bars(vararg numbers: Float, height: Dp) {
    Row(
        modifier = Modifier.fillMaxWidth().height(height),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
    ) {
        heightsOf(numbers).forEach { part ->
            Box(Modifier.weight(1f, fill = false).width(64.dp), contentAlignment = Alignment.BottomCenter) {
                Box(Modifier.width(12.dp).fillMaxHeight().background(TrackColor, CircleShape))
                Box(Modifier.width(12.dp).fillMaxHeight(part).background(Primary, CircleShape))
            }
        }
    }
}
"""

internal val barsAsSteps = """
@Composable
private fun Bars(vararg numbers: Float, height: Dp) {
    Row(
        modifier = Modifier.fillMaxWidth().height(height),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.Bottom,
    ) {
        heightsOf(numbers).forEachIndexed { index, part ->
            Box(
                Modifier
                    .weight(1f, fill = false)
                    .width(64.dp)
                    .fillMaxHeight(part)
                    .background(if (index % 2 == 0) Primary else Primary.copy(alpha = 0.78f)),
            )
        }
    }
}
"""
