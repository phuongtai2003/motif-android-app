package dev.taiphuong.motif.core.render.blocks.touching

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.BlockTextStyle
import dev.taiphuong.motif.core.render.blocks.outline
import dev.taiphuong.motif.core.render.blocks.picked
import dev.taiphuong.motif.core.render.blocks.shape
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook

private val LargestJoinedRadius = 23.dp
private val LargestPickedRadius = 19.dp
private val LargestChipRadius = 20.dp

@Composable
internal fun ChoiceBlock(block: Block, look: BlockLook, tokens: DesignTokens, colors: BlockColors) {
    val words = block.lines.first()
    var pickedIndex by remember(block) { mutableIntStateOf(0) }
    val onPick = { index: Int -> pickedIndex = index }
    when (look) {
        BlockLook.CHOICE_ROWS -> ChoiceRows(words, pickedIndex, tokens, colors, onPick)
        BlockLook.CHOICE_CHIPS -> ChoiceChips(words, pickedIndex, tokens, colors, onPick)
        else -> JoinedButtons(words, pickedIndex, tokens, colors, onPick)
    }
}

@Composable
private fun JoinedButtons(
    words: List<String>,
    pickedIndex: Int,
    tokens: DesignTokens,
    colors: BlockColors,
    onPick: (Int) -> Unit,
) {
    val shape = tokens.shape(LargestJoinedRadius)
    Row(
        Modifier
            .fillMaxSize()
            .selectableGroup()
            .part("surface", "surfaceAlpha", "radius", "borderWidth")
            .background(colors.fill, shape)
            .outline(tokens, colors.text, shape)
            .padding(4.dp),
    ) {
        words.forEachIndexed { index, word ->
            val isPicked = index == pickedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .picked(tokens, isPicked, Role.RadioButton) { onPick(index) }
                    .pickedShape(isPicked, tokens.shape(LargestPickedRadius), colors),
                contentAlignment = Alignment.Center,
            ) {
                ChoiceText(word, isPicked, colors, Modifier.padding(horizontal = 4.dp))
            }
        }
    }
}

@Composable
private fun ChoiceChips(
    words: List<String>,
    pickedIndex: Int,
    tokens: DesignTokens,
    colors: BlockColors,
    onPick: (Int) -> Unit,
) {
    val shape = tokens.shape(LargestChipRadius)
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(Alignment.Top, unbounded = true)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        words.forEachIndexed { index, word ->
            val isPicked = index == pickedIndex
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .picked(tokens, isPicked, Role.RadioButton) { onPick(index) }
                    .then(
                        if (isPicked) {
                            Modifier
                        } else {
                            Modifier
                                .part("surface", "surfaceAlpha", "radius", "borderWidth")
                                .background(colors.fill, shape)
                                .outline(tokens, colors.text, shape)
                        },
                    )
                    .pickedShape(isPicked, shape, colors)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                ChoiceText(word, isPicked, colors)
            }
        }
    }
}

@Composable
private fun ChoiceRows(
    words: List<String>,
    pickedIndex: Int,
    tokens: DesignTokens,
    colors: BlockColors,
    onPick: (Int) -> Unit,
) {
    Column(Modifier.fillMaxSize().selectableGroup()) {
        words.forEachIndexed { index, word ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .picked(tokens, index == pickedIndex, Role.RadioButton) { onPick(index) },
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RoundMark(index == pickedIndex, tokens, colors)
                BlockText(word, BlockTextStyle.Body, colors.text)
            }
        }
    }
}

@Composable
private fun RoundMark(isPicked: Boolean, tokens: DesignTokens, colors: BlockColors) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .part("primary", "borderWidth")
            .outline(tokens, colors.text, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (isPicked) Box(Modifier.size(13.dp).background(colors.primary, CircleShape))
    }
}

@Composable
private fun Modifier.pickedShape(isPicked: Boolean, shape: Shape, colors: BlockColors): Modifier =
    if (isPicked) part("primary", "radius").background(colors.primary, shape) else this

@Composable
private fun ChoiceText(word: String, isPicked: Boolean, colors: BlockColors, modifier: Modifier = Modifier) {
    BlockText(
        text = word,
        style = BlockTextStyle.SmallBold,
        color = if (isPicked) colors.onPrimary else colors.textOnFill,
        modifier = modifier,
        colorToken = if (isPicked) "primary" else "text",
    )
}
