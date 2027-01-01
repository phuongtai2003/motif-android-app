package dev.taiphuong.motif.core.render.code.touching

internal val outlinedField = """
@Composable
private fun Field(hint: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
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
private fun Field(hint: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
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
private fun Field(hint: String) {
    Box(Modifier.fillMaxWidth().height(52.dp), contentAlignment = Alignment.CenterStart) {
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
