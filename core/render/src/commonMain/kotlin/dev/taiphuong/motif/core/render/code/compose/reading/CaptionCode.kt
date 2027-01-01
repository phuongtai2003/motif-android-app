package dev.taiphuong.motif.core.render.code.compose.reading

internal val plainCaption = """
@Composable
private fun Caption(text: String) {
    Text(
        text = text,
        color = QuietText,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        overflow = TextOverflow.Ellipsis,
        maxLines = 2,
    )
}
"""

internal val captionInCapitals = """
@Composable
private fun Caption(text: String) {
    Text(
        text = text.uppercase(),
        color = QuietText,
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.1.sp,
        lineHeight = 18.sp,
        overflow = TextOverflow.Ellipsis,
        maxLines = 2,
    )
}
"""

internal val captionChip = """
@Composable
private fun Caption(text: String) {
    Text(
        text = text,
        modifier = Modifier.background(Accent, CircleShape).padding(horizontal = 12.dp, vertical = 5.dp),
        color = OnAccent,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 18.sp,
        overflow = TextOverflow.Ellipsis,
        maxLines = 1,
    )
}
"""
