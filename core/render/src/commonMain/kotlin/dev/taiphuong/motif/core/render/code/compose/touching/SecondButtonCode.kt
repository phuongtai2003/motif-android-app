package dev.taiphuong.motif.core.render.code.compose.touching

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.compose.heightWhenStretched
import dev.taiphuong.motif.core.render.code.compose.pressableModifier
import dev.taiphuong.motif.core.render.code.compose.smallerWhilePressedModifier
import dev.taiphuong.motif.core.render.code.compose.text
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock

internal fun secondButtonCode(placed: PlacedBlock, function: String): BlockCode = BlockCode(
    "SecondButton(${placed.block.text(0)}, onClick = {}${placed.heightWhenStretched()})",
    function,
    pressableModifier,
    smallerWhilePressedModifier,
)

internal val softSecondButton = """
@Composable
private fun SecondButton(text: String, onClick: () -> Unit, height: Dp = 48.dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .pressable(onClick)
            .background(FillColor, ButtonCorners)
            .border(BorderWidth, TextColor, ButtonCorners)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = FillText,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 22.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
    }
}
"""

internal val underlinedSecondButton = """
@Composable
private fun SecondButton(text: String, onClick: () -> Unit, height: Dp = 34.dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .pressable(onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = TextColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            textDecoration = TextDecoration.Underline,
            lineHeight = 22.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
    }
}
"""
