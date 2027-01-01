package dev.taiphuong.motif.core.render.code.compose.reading

internal val plainParagraph = """
@Composable
private fun Paragraph(text: String) {
    Text(
        text = text,
        color = TextColor,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        overflow = TextOverflow.Ellipsis,
        maxLines = 6,
    )
}
"""

internal val quote = """
@Composable
private fun Paragraph(text: String) {
    Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(Modifier.width(4.dp).fillMaxHeight().background(Accent, CircleShape))
        Text(
            text = text,
            modifier = Modifier.padding(vertical = 4.dp),
            color = TextColor,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 6,
        )
    }
}
"""
