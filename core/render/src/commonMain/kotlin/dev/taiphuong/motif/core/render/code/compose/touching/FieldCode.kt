package dev.taiphuong.motif.core.render.code.compose.touching

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.compose.heightWhenStretched
import dev.taiphuong.motif.core.render.code.compose.text
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock

internal fun fieldCode(placed: PlacedBlock, function: String): BlockCode =
    BlockCode("Field(${placed.block.text(0)}${placed.heightWhenStretched()})", function)

internal val outlinedField = """
@Composable
private fun Field(hint: String, height: Dp = 52.dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .border(OutlineWidth, TextColor, FieldCorners)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = hint,
            color = QuietText,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
    }
}
"""

internal val filledField = """
@Composable
private fun Field(hint: String, height: Dp = 52.dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(FillColor, FieldCorners)
            .border(BorderWidth, TextColor, FieldCorners)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = hint,
            color = QuietOnFill,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
    }
}
"""

internal val fieldWithLine = """
@Composable
private fun Field(hint: String, height: Dp = 52.dp) {
    Box(Modifier.fillMaxWidth().height(height), contentAlignment = Alignment.CenterStart) {
        Text(
            text = hint,
            modifier = Modifier.padding(horizontal = 2.dp),
            color = QuietText,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(2.dp).background(TextColor))
    }
}
"""
