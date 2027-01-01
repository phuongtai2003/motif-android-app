package dev.taiphuong.motif.core.render.code.compose.touching

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.compose.smallerWhilePressedModifier
import dev.taiphuong.motif.core.render.code.compose.text
import dev.taiphuong.motif.core.render.code.compose.toggledModifier
import dev.taiphuong.motif.domain.design.blocks.Block

internal fun switchCode(block: Block, function: String): BlockCode = BlockCode(
    "Setting(${block.text(0)}, startsOn = ${block.value(1) == "on"})",
    function,
    toggledModifier,
    smallerWhilePressedModifier,
)

private val settingWithTrack = """
@Composable
private fun Setting(name: String, startsOn: Boolean) {
    var isOn by remember { mutableStateOf(startsOn) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 40.dp)
            .toggled(isOn, Role.Switch) { isOn = it },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = name,
            modifier = Modifier.weight(1f),
            color = TextColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            lineHeight = 24.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 2,
        )
        SwitchTrack(isOn)
    }
}
"""

internal val roundSwitch = settingWithTrack + """
@Composable
private fun SwitchTrack(isOn: Boolean) {
    val thumbOffset by animateDpAsState(if (isOn) 24.dp else 0.dp)
    val look = if (isOn) {
        Modifier
            .background(Primary, CircleShape)
            .border(BorderWidth, TextColor, CircleShape)
    } else {
        Modifier
            .background(TrackColor, CircleShape)
            .border(OutlineWidth, TextColor, CircleShape)
    }
    Box(Modifier.size(width = 56.dp, height = 32.dp).then(look).padding(4.dp)) {
        Box(
            Modifier
                .offset(x = thumbOffset)
                .size(24.dp)
                .background(if (isOn) OnPrimary else TextColor, CircleShape),
        )
    }
}
"""

internal val squareSwitch = settingWithTrack + """
@Composable
private fun SwitchTrack(isOn: Boolean) {
    val thumbOffset by animateDpAsState(if (isOn) 24.dp else 0.dp)
    val look = if (isOn) {
        Modifier
            .background(Primary, BoxCorners)
            .border(BorderWidth, TextColor, BoxCorners)
    } else {
        Modifier
            .background(TrackColor, BoxCorners)
            .border(OutlineWidth, TextColor, BoxCorners)
    }
    Box(Modifier.size(width = 56.dp, height = 32.dp).then(look).padding(4.dp)) {
        Box(
            Modifier
                .offset(x = thumbOffset)
                .size(24.dp)
                .background(if (isOn) OnPrimary else TextColor, BoxCorners),
        )
    }
}
"""
