package dev.taiphuong.motif.core.render.code.compose.touching

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.compose.heightWhenStretched
import dev.taiphuong.motif.core.render.code.compose.kotlinText
import dev.taiphuong.motif.core.render.code.compose.pickedModifier
import dev.taiphuong.motif.core.render.code.compose.smallerWhilePressedModifier
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock

internal fun navigationCode(placed: PlacedBlock, function: String): BlockCode {
    val items = placed.block.lines.first().joinToString { item ->
        val startsWithLetter = item.first().isLetterOrDigit()
        val icon = if (startsWithLetter) item.take(1) else item.substringBefore(' ')
        val name = if (startsWithLetter) item else item.substringAfter(' ', "")
        "${kotlinText(icon)} to ${kotlinText(name)}"
    }
    return BlockCode(
        "NavigationRow($items${placed.heightWhenStretched()})",
        function,
        pickedModifier,
        smallerWhilePressedModifier,
    )
}

internal val navigationWithPill = """
@Composable
private fun NavigationRow(vararg items: Pair<String, String>, height: Dp = 68.dp) {
    var pickedIndex by remember { mutableIntStateOf(0) }
    Row(
        Modifier
            .fillMaxWidth()
            .height(height)
            .selectableGroup()
            .background(FillColor, NavigationCorners)
            .border(BorderWidth, TextColor, NavigationCorners)
            .padding(horizontal = 4.dp),
    ) {
        items.forEachIndexed { index, (icon, name) ->
            val isPicked = index == pickedIndex
            Column(
                modifier = Modifier
                    .weight(1f)
                    .picked(isPicked, Role.Tab) { pickedIndex = index }
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 56.dp, height = 32.dp)
                        .background(if (isPicked) Primary else Color.Transparent, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = icon,
                        color = if (isPicked) OnPrimary else FillText,
                        fontSize = 19.sp,
                        lineHeight = 23.sp,
                        maxLines = 1,
                    )
                }
                Text(
                    text = name,
                    color = FillText,
                    fontSize = 12.sp,
                    fontWeight = if (isPicked) FontWeight.Bold else FontWeight.Medium,
                    lineHeight = 18.sp,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                )
            }
        }
    }
}
"""

internal val navigationWithLine = """
@Composable
private fun NavigationRow(vararg items: Pair<String, String>, height: Dp = 68.dp) {
    var pickedIndex by remember { mutableIntStateOf(0) }
    Row(Modifier.fillMaxWidth().height(height).selectableGroup().padding(horizontal = 4.dp)) {
        items.forEachIndexed { index, (icon, name) ->
            val isPicked = index == pickedIndex
            Column(
                modifier = Modifier
                    .weight(1f)
                    .picked(isPicked, Role.Tab) { pickedIndex = index }
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier
                        .size(width = 36.dp, height = 4.dp)
                        .background(if (isPicked) Primary else Color.Transparent, CircleShape),
                )
                Box(Modifier.height(32.dp), contentAlignment = Alignment.Center) {
                    Text(icon, color = TextColor, fontSize = 19.sp, lineHeight = 23.sp, maxLines = 1)
                }
                Text(
                    text = name,
                    color = TextColor,
                    fontSize = 12.sp,
                    fontWeight = if (isPicked) FontWeight.Bold else FontWeight.Medium,
                    lineHeight = 18.sp,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                )
            }
        }
    }
}
"""

internal val floatingNavigation = """
@Composable
private fun NavigationRow(vararg items: Pair<String, String>, height: Dp = 68.dp) {
    var pickedIndex by remember { mutableIntStateOf(0) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .selectableGroup()
            .background(FillColor, CircleShape)
            .border(BorderWidth, TextColor, CircleShape)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEachIndexed { index, (icon, name) ->
            val isPicked = index == pickedIndex
            val width = if (isPicked) Modifier else Modifier.weight(1f)
            Row(
                modifier = width
                    .picked(isPicked, Role.Tab) { pickedIndex = index }
                    .height(50.dp)
                    .semantics { contentDescription = name }
                    .background(if (isPicked) Primary else Color.Transparent, CircleShape)
                    .padding(horizontal = if (isPicked) 16.dp else 0.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = icon,
                    color = if (isPicked) OnPrimary else FillText,
                    fontSize = 21.sp,
                    lineHeight = 25.sp,
                    maxLines = 1,
                )
                if (isPicked) {
                    Text(
                        text = name,
                        color = OnPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 18.sp,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
"""
