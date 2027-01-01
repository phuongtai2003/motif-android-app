package dev.taiphuong.motif.core.render.code.compose.touching

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.compose.pressableModifier
import dev.taiphuong.motif.core.render.code.compose.smallerWhilePressedModifier
import dev.taiphuong.motif.core.render.code.compose.text
import dev.taiphuong.motif.domain.design.blocks.Block

internal fun stepperCode(block: Block, function: String): BlockCode = BlockCode(
    "Stepper(${block.text(0)}, ${block.value(1)})",
    function,
    signOfStep,
    pressableModifier,
    smallerWhilePressedModifier,
)

private val signOfStep = """
@Composable
private fun Sign(isPlus: Boolean, color: Color) {
    Canvas(Modifier.size(16.dp)) {
        val line = 2.6.dp.toPx()
        drawLine(color, Offset(0f, center.y), Offset(size.width, center.y), line, StrokeCap.Round)
        if (isPlus) drawLine(color, Offset(center.x, 0f), Offset(center.x, size.height), line, StrokeCap.Round)
    }
}
"""

internal val stepperWithRoundButtons = stepper("""Row(verticalAlignment = Alignment.CenterVertically) {""") + """
@Composable
private fun StepButton(name: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .pressable(onClick)
            .semantics { contentDescription = name }
            .background(Primary, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Sign(isPlus = name == "Plus", OnPrimary)
    }
}
"""

internal val joinedStepper = stepper(
    """
        Row(
            modifier = Modifier.border(OutlineWidth, TextColor, StepperCorners),
            verticalAlignment = Alignment.CenterVertically,
        ) {
    """,
) + """
@Composable
private fun StepButton(name: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .pressable(onClick)
            .semantics { contentDescription = name },
        contentAlignment = Alignment.Center,
    ) {
        Sign(isPlus = name == "Plus", TextColor)
    }
}
"""

private fun stepper(rowOfButtons: String): String = $$"""
@Composable
private fun Stepper(name: String, start: Int) {
    var number by remember { mutableIntStateOf(start) }
    Row(
        modifier = Modifier.fillMaxWidth().height(48.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = name,
            modifier = Modifier.weight(1f),
            color = TextColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            lineHeight = 24.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
        $${rowOfButtons.trim()}
            StepButton("Minus") { number = maxOf(number - 1, minOf(start, 0)) }
            Text(
                text = "$number",
                modifier = Modifier.width(48.dp),
                color = TextColor,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 26.sp,
                maxLines = 1,
            )
            StepButton("Plus") { number++ }
        }
    }
}
"""
