package dev.taiphuong.motif.core.render.code.compose.reading

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.compose.text
import dev.taiphuong.motif.core.render.code.sizeOfPicture
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock
import kotlin.math.roundToInt

internal fun pictureCode(placed: PlacedBlock, vararg functions: String): BlockCode =
    BlockCode("Picture(${placed.block.text(0)}, size = ${placed.sizeOfPicture()}.dp)", *functions)

internal fun sceneCode(placed: PlacedBlock): BlockCode =
    BlockCode("Scene(${placed.block.text(0)}, height = ${placed.frame.height.roundToInt()}.dp)", scene)

internal val pictureInCircle = """
@Composable
private fun Picture(emoji: String, size: Dp) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(size)
                .background(Accent, CircleShape)
                .border(BorderWidth, TextColor, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(emoji, fontSize = (size.value * 0.5f).sp, lineHeight = (size.value * 0.6f).sp, maxLines = 1)
        }
    }
}
"""

internal val pictureInFlower = """
@Composable
private fun Picture(emoji: String, size: Dp) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(Modifier.size(size).background(Accent, FlowerShape), contentAlignment = Alignment.Center) {
            Text(emoji, fontSize = (size.value * 0.46f).sp, lineHeight = (size.value * 0.55f).sp, maxLines = 1)
        }
    }
}
"""

internal val flowerShape = """
private val FlowerShape = GenericShape { size, _ ->
    for (degrees in 0 until 360 step 2) {
        val angle = degrees * PI.toFloat() / 180
        val radius = size.minDimension / 2 * (0.9f + 0.1f * cos(9 * angle))
        val x = size.width / 2 + radius * sin(angle)
        val y = size.height / 2 - radius * cos(angle)
        if (degrees == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}
"""

internal val plainPicture = """
@Composable
private fun Picture(emoji: String, size: Dp) {
    Box(Modifier.fillMaxWidth().height(size), contentAlignment = Alignment.Center) {
        Text(emoji, fontSize = (size.value * 0.72f).sp, lineHeight = (size.value * 0.86f).sp, maxLines = 1)
    }
}
"""

private val scene = """
@Composable
private fun Scene(emoji: String, height: Dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(Corners)
            .background(Brush.linearGradient(listOf(Primary, Accent)))
            .border(BorderWidth, TextColor, Corners),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                color = Accent.copy(alpha = 0.55f),
                radius = size.height * 0.62f,
                center = Offset(size.width * 0.86f, size.height * 0.95f),
            )
            drawCircle(
                color = Background.copy(alpha = 0.22f),
                radius = size.height * 0.5f,
                center = Offset(size.width * 0.12f, size.height * 0.12f),
            )
        }
        Text(emoji, fontSize = (height.value * 0.5f).sp, lineHeight = (height.value * 0.6f).sp, maxLines = 1)
    }
}
"""
