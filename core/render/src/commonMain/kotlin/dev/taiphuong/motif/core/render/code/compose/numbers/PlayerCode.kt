package dev.taiphuong.motif.core.render.code.compose.numbers

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.compose.pressableModifier
import dev.taiphuong.motif.core.render.code.compose.smallerWhilePressedModifier
import dev.taiphuong.motif.core.render.code.compose.text
import dev.taiphuong.motif.domain.design.blocks.Block

internal fun playerCode(block: Block, function: String): BlockCode = BlockCode(
    "Player(${block.value(0)}, ${block.text(1)}, ${block.text(2)})",
    function,
    playButton,
    pressableModifier,
    smallerWhilePressedModifier,
)

private val playButton = """
@Composable
private fun PlayButton() {
    var isPlaying by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .size(60.dp)
            .pressable { isPlaying = !isPlaying }
            .semantics { contentDescription = if (isPlaying) "Pause" else "Play" }
            .background(Primary, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(22.dp)) {
            if (isPlaying) {
                val bar = Size(size.width * 0.26f, size.height)
                drawRect(OnPrimary, Offset(size.width * 0.12f, 0f), bar)
                drawRect(OnPrimary, Offset(size.width * 0.62f, 0f), bar)
            } else {
                val triangle = Path().apply {
                    moveTo(size.width * 0.18f, 0f)
                    lineTo(size.width, size.height / 2)
                    lineTo(size.width * 0.18f, size.height)
                    close()
                }
                drawPath(triangle, OnPrimary)
            }
        }
    }
}
"""

internal val playerWithBar = player(
    """
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 13.dp)
                    .height(8.dp)
                    .background(TrackColor, CircleShape),
            ) {
                val part = maxOf(percent / 100f, 0.02f)
                Box(Modifier.fillMaxWidth(part).fillMaxHeight().background(Primary, CircleShape))
            }
    """,
)

internal val playerWithSound = player("SoundWave(percent)") + """
@Composable
private fun SoundWave(percent: Int) {
    val heights = listOf(6, 11, 18, 9, 14, 20, 12, 7, 16, 10, 19, 13, 8, 15, 6, 17, 11, 14, 8, 12, 18, 7, 10, 6)
    Row(
        modifier = Modifier.fillMaxWidth().height(34.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        heights.forEachIndexed { index, height ->
            val color = if (index * 100 < percent * heights.size) Primary else TextColor.copy(alpha = 0.25f)
            Box(Modifier.weight(1f).fillMaxHeight(height / 20f).background(color, CircleShape))
        }
    }
}
"""

private fun player(bar: String): String = """
@Composable
private fun Player(percent: Int, now: String, length: String) {
    Row(
        modifier = Modifier.fillMaxWidth().height(64.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PlayButton()
        Column(Modifier.weight(1f)) {
            ${bar.trim()}
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(now, color = QuietText, fontSize = 13.sp, lineHeight = 18.sp, maxLines = 1)
                Text(length, color = QuietText, fontSize = 13.sp, lineHeight = 18.sp, maxLines = 1)
            }
        }
    }
}
"""
