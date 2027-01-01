package dev.taiphuong.motif.core.render.code.compose.templates

import dev.taiphuong.motif.core.render.code.compose.pressableModifier
import dev.taiphuong.motif.core.render.code.compose.smallerWhilePressedModifier

private val playButton = """
@Composable
private fun PlayButton() {
    var isPlaying by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .size(56.dp)
            .pressable { isPlaying = !isPlaying }
            .background(Primary, CircleShape)
            .semantics { contentDescription = if (isPlaying) "Pause" else "Play" },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (isPlaying) "❚❚" else "▶",
            modifier = Modifier.clearAndSetSemantics { },
            color = OnPrimary,
            fontSize = 20.sp,
            lineHeight = 24.sp,
        )
    }
}
"""

internal val musicCard = TemplatePieces(
    slots = mapOf("TitleSlot" to "title", "SubtitleSlot" to "subtitle"),
    pressedScale = "0.88f",
    content = """
val haze = rememberHazeState()
Box(modifier.fillMaxSize().clipToBounds(), contentAlignment = Alignment.Center) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .hazeSource(haze)
            .background(Background),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .offset(x = 90.dp, y = (-120).dp)
                .size(260.dp)
                .background(Accent.copy(alpha = 0.55f), CircleShape),
        )
    }
    Column(
        Modifier
            .padding(horizontal = 32.dp)
            .widthIn(max = 320.dp)
            .fillMaxWidth()
            .blurred(haze)
            .background(PanelColor, Corners)
            .padding(PanelPadding),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .background(Brush.linearGradient(listOf(Primary, Accent)), InnerCorners),
        )
        Spacer(Modifier.height(PanelPadding))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = TitleSlot,
                    color = TextColor,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 24.sp,
                )
                Text(
                    text = SubtitleSlot,
                    color = TextColor,
                    fontSize = 14.sp,
                    lineHeight = 24.sp,
                )
            }
            PlayButton()
        }
    }
}
""",
    functions = listOf(playButton, pressableModifier, smallerWhilePressedModifier),
)
