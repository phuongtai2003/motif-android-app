package dev.taiphuong.motif.core.render.code.compose.touching

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.compose.heightWhenStretched
import dev.taiphuong.motif.core.render.code.compose.pickedModifier
import dev.taiphuong.motif.core.render.code.compose.smallerWhilePressedModifier
import dev.taiphuong.motif.core.render.code.compose.texts
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock

internal fun choiceCode(block: Block, function: String): BlockCode =
    BlockCode("Choice(${block.texts()})", function, pickedModifier, smallerWhilePressedModifier)

internal fun joinedChoiceCode(placed: PlacedBlock): BlockCode = BlockCode(
    "Choice(${placed.block.texts()}${placed.heightWhenStretched()})",
    joinedChoice,
    pickedModifier,
    smallerWhilePressedModifier,
)

private val joinedChoice = """
@Composable
private fun Choice(vararg words: String, height: Dp = 46.dp) {
    var pickedIndex by remember { mutableIntStateOf(0) }
    Row(
        Modifier
            .fillMaxWidth()
            .height(height)
            .selectableGroup()
            .background(FillColor, ChoiceCorners)
            .border(OutlineWidth, TextColor, ChoiceCorners)
            .padding(4.dp),
    ) {
        words.forEachIndexed { index, word ->
            val isPicked = index == pickedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .picked(isPicked, Role.RadioButton) { pickedIndex = index }
                    .background(if (isPicked) Primary else Color.Transparent, PickedCorners)
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = word,
                    color = if (isPicked) OnPrimary else FillText,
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
"""

internal val choiceOfChips = """
@Composable
private fun Choice(vararg words: String) {
    var pickedIndex by remember { mutableIntStateOf(0) }
    FlowRow(
        modifier = Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        words.forEachIndexed { index, word ->
            val isPicked = index == pickedIndex
            val look = if (isPicked) {
                Modifier.background(Primary, ChipCorners)
            } else {
                Modifier
                    .background(FillColor, ChipCorners)
                    .border(OutlineWidth, TextColor, ChipCorners)
            }
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .picked(isPicked, Role.RadioButton) { pickedIndex = index }
                    .then(look)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = word,
                    color = if (isPicked) OnPrimary else FillText,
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
"""

internal val choiceInRows = """
@Composable
private fun Choice(vararg words: String) {
    var pickedIndex by remember { mutableIntStateOf(0) }
    Column(Modifier.fillMaxWidth().selectableGroup()) {
        words.forEachIndexed { index, word ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .picked(index == pickedIndex, Role.RadioButton) { pickedIndex = index },
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(24.dp).border(OutlineWidth, TextColor, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (index == pickedIndex) Box(Modifier.size(13.dp).background(Primary, CircleShape))
                }
                Text(
                    text = word,
                    color = TextColor,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                )
            }
        }
    }
}
"""
