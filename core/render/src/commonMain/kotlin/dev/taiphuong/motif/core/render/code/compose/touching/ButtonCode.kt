package dev.taiphuong.motif.core.render.code.compose.touching

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.compose.heightWhenStretched
import dev.taiphuong.motif.core.render.code.compose.pressableModifier
import dev.taiphuong.motif.core.render.code.compose.smallerWhilePressedModifier
import dev.taiphuong.motif.core.render.code.compose.text
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock

internal fun buttonCode(placed: PlacedBlock, function: String): BlockCode = BlockCode(
    "MainButton(${placed.block.text(0)}, onClick = {}${placed.heightWhenStretched()})",
    function,
    pressableModifier,
    smallerWhilePressedModifier,
)

internal val filledButton = """
@Composable
private fun MainButton(text: String, onClick: () -> Unit, height: Dp = 52.dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .pressable(onClick)
            .background(Primary, ButtonCorners)
            .border(BorderWidth, TextColor, ButtonCorners)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = OnPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 22.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
    }
}
"""

internal val outlinedButton = """
@Composable
private fun MainButton(text: String, onClick: () -> Unit, height: Dp = 52.dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .pressable(onClick)
            .border(OutlineWidth, TextColor, ButtonCorners)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = TextColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 22.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
    }
}
"""

internal val buttonWithShadow = """
@Composable
private fun MainButton(text: String, onClick: () -> Unit, height: Dp = 58.dp) {
    Box(Modifier.fillMaxWidth().height(height).pressable(onClick)) {
        Box(Modifier.fillMaxSize().padding(start = 6.dp, top = 6.dp).background(TextColor, ButtonCorners))
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(end = 6.dp, bottom = 6.dp)
                .background(Primary, ButtonCorners)
                .border(OutlineWidth, TextColor, ButtonCorners)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                color = OnPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 22.sp,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
        }
    }
}
"""
