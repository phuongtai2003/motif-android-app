package dev.taiphuong.motif.core.render.blocks.touching

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.BlockTextStyle
import dev.taiphuong.motif.core.render.blocks.Emoji
import dev.taiphuong.motif.core.render.blocks.borderOfDesign
import dev.taiphuong.motif.core.render.blocks.picked
import dev.taiphuong.motif.core.render.blocks.shape
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook

private val ItemTextStyle = BlockTextStyle.Small.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium)
private val PickedItemTextStyle = ItemTextStyle.copy(fontWeight = FontWeight.Bold)

@Composable
internal fun NavigationBlock(block: Block, look: BlockLook, tokens: DesignTokens, colors: BlockColors) {
    val isFloating = look == BlockLook.NAVIGATION_FLOATING
    var pickedIndex by remember(block) { mutableIntStateOf(0) }
    Row(
        modifier = Modifier
            .fillMaxSize()
            .selectableGroup()
            .barShape(look, tokens, colors)
            .padding(horizontal = if (isFloating) 8.dp else 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        block.lines.first().forEachIndexed { index, item ->
            val isPicked = index == pickedIndex
            val picked = Modifier.picked(tokens, isPicked, Role.Tab) { pickedIndex = index }
            if (isFloating) {
                FloatingItem(item, isPicked, colors, if (isPicked) picked else Modifier.weight(1f).then(picked))
            } else {
                BarItem(item, isPicked, look, colors, Modifier.weight(1f).then(picked))
            }
        }
    }
}

@Composable
private fun Modifier.barShape(look: BlockLook, tokens: DesignTokens, colors: BlockColors): Modifier {
    if (look == BlockLook.NAVIGATION_LINE) return this
    val shape = if (look == BlockLook.NAVIGATION_FLOATING) CircleShape else tokens.shape()
    return part("surface", "surfaceAlpha", "radius", "borderWidth")
        .background(colors.fill, shape)
        .borderOfDesign(tokens, colors.text, shape)
}

@Composable
private fun FloatingItem(item: String, isPicked: Boolean, colors: BlockColors, modifier: Modifier) {
    Row(
        modifier = modifier
            .height(50.dp)
            .semantics { contentDescription = nameOf(item) }
            .then(
                if (isPicked) {
                    Modifier
                        .part("primary")
                        .background(colors.primary, CircleShape)
                        .padding(horizontal = 16.dp)
                } else {
                    Modifier
                },
            ),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Emoji(iconOf(item), 21.sp, color = if (isPicked) colors.onPrimary else colors.textOnFill)
        if (isPicked) {
            BlockText(nameOf(item), BlockTextStyle.SmallBold, colors.onPrimary, colorToken = "primary")
        }
    }
}

@Composable
private fun BarItem(item: String, isPicked: Boolean, look: BlockLook, colors: BlockColors, modifier: Modifier) {
    val isLine = look == BlockLook.NAVIGATION_LINE
    Column(
        modifier = modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (isLine) {
            Box(Modifier.size(36.dp, 4.dp).pickedItem(isPicked, colors))
        }
        Box(
            modifier = Modifier.size(56.dp, 32.dp).pickedItem(isPicked && !isLine, colors),
            contentAlignment = Alignment.Center,
        ) {
            Emoji(iconOf(item), 19.sp, color = itemColor(isPicked, isLine, colors))
        }
        BlockText(
            text = nameOf(item),
            style = if (isPicked) PickedItemTextStyle else ItemTextStyle,
            color = if (isLine) colors.text else colors.textOnFill,
        )
    }
}

@Composable
private fun Modifier.pickedItem(isPicked: Boolean, colors: BlockColors): Modifier =
    if (isPicked) part("primary").background(colors.primary, CircleShape) else this

private fun itemColor(isPicked: Boolean, isLine: Boolean, colors: BlockColors): Color = when {
    isLine -> colors.text
    isPicked -> colors.onPrimary
    else -> colors.textOnFill
}

private fun iconOf(item: String): String = if (item.startsWithLetter()) item.take(1) else item.substringBefore(' ')

private fun nameOf(item: String): String = if (item.startsWithLetter()) item else item.substringAfter(' ', "")

private fun String.startsWithLetter(): Boolean = first().isLetterOrDigit()
