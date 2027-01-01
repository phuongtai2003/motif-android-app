package dev.taiphuong.motif.core.render.code.compose.templates

import dev.taiphuong.motif.core.render.code.compose.pressableModifier
import dev.taiphuong.motif.core.render.code.compose.smallerWhilePressedModifier

private val mainButton = """
@Composable
private fun MainButton(text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .pressable(onClick)
            .background(Primary, Corners)
            .border(BorderWidth, TextColor, Corners)
            .padding(PanelPadding),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(10.dp).background(Accent, CircleShape))
        Text(
            text = text,
            color = OnPrimary,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            lineHeight = 24.sp,
        )
    }
}
"""

private val secondButton = """
@Composable
private fun SecondButton(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .pressable(onClick)
            .background(PanelColor, Corners)
            .border(BorderWidth, TextColor, Corners)
            .padding(PanelPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = TextColor,
            fontSize = 17.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            lineHeight = 24.sp,
        )
    }
}
"""

internal val ctaButton = TemplatePieces(
    slots = mapOf("LabelSlot" to "label", "SecondarySlot" to "secondary"),
    pressedScale = "0.94f",
    content = """
Box(modifier.fillMaxSize().background(Background), contentAlignment = Alignment.Center) {
    Column(
        modifier = Modifier.padding(horizontal = 32.dp).widthIn(max = 320.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        MainButton(LabelSlot, onClick = {})
        SecondButton(SecondarySlot, onClick = {})
    }
}
""",
    functions = listOf(mainButton, secondButton, pressableModifier, smallerWhilePressedModifier),
)
