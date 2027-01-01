package dev.taiphuong.motif.core.render.code.compose.templates

import dev.taiphuong.motif.core.render.code.compose.smallerWhilePressedModifier
import dev.taiphuong.motif.core.render.code.compose.toggledModifier

private val checkButton = """
@Composable
private fun CheckButton(text: String) {
    var isChecked by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggled(isChecked, Role.Checkbox) { isChecked = it }
            .background(Primary, InnerCorners)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isChecked) {
            Text(
                text = "✓",
                modifier = Modifier.clearAndSetSemantics { },
                color = OnPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 22.sp,
            )
        }
        Text(
            text = text,
            color = OnPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp,
        )
    }
}
"""

internal val sampler = TemplatePieces(
    slots = mapOf("TitleSlot" to "title", "BodySlot" to "body", "ActionSlot" to "action"),
    pressedScale = "0.94f",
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
                .offset(x = (-90).dp, y = (-110).dp)
                .size(220.dp)
                .background(Accent.copy(alpha = 0.7f), CircleShape),
        )
    }
    Column(
        modifier = Modifier
            .padding(horizontal = 32.dp)
            .widthIn(max = 320.dp)
            .fillMaxWidth()
            .blurred(haze)
            .background(PanelColor, Corners)
            .border(BorderWidth, TextColor, Corners)
            .padding(PanelPadding),
        verticalArrangement = Arrangement.spacedBy(PanelPadding),
    ) {
        Box(
            Modifier
                .size(width = 72.dp, height = 8.dp)
                .background(Brush.horizontalGradient(listOf(Primary, Accent)), Corners),
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = TitleSlot,
                color = TextColor,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 28.sp,
            )
            Text(
                text = BodySlot,
                color = TextColor,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(3) { Box(Modifier.size(10.dp).background(Accent, CircleShape)) }
        }
        CheckButton(ActionSlot)
    }
}
""",
    functions = listOf(checkButton, toggledModifier, smallerWhilePressedModifier),
)
