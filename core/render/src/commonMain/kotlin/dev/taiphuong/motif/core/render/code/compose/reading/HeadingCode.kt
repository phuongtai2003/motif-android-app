package dev.taiphuong.motif.core.render.code.compose.reading

internal val largeTitle = """
@Composable
private fun Title(text: String) {
    Text(
        text = text,
        color = TextColor,
        fontSize = 30.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
        lineHeight = 36.sp,
        overflow = TextOverflow.Ellipsis,
        maxLines = 3,
    )
}
"""

internal val coloredTitle = """
@Composable
private fun Title(text: String) {
    Text(
        text = text,
        color = PrimaryText,
        fontSize = 30.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
        lineHeight = 36.sp,
        overflow = TextOverflow.Ellipsis,
        maxLines = 3,
    )
}
"""

internal val markedTitle = """
@Composable
private fun Title(text: String) {
    Text(
        text = text,
        modifier = Modifier.background(Primary, MarkerCorners).padding(horizontal = 14.dp, vertical = 8.dp),
        color = OnPrimary,
        fontSize = 30.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
        lineHeight = 36.sp,
        overflow = TextOverflow.Ellipsis,
        maxLines = 2,
    )
}
"""
