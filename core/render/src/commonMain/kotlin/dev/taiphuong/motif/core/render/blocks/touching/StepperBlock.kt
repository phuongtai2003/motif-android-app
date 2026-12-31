package dev.taiphuong.motif.core.render.blocks.touching

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.BlockTextStyle
import dev.taiphuong.motif.core.render.blocks.outline
import dev.taiphuong.motif.core.render.blocks.pressable
import dev.taiphuong.motif.core.render.blocks.shape
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook

private val LargestRadius = 24.dp
private val SignSize = 16.dp

@Composable
internal fun StepperBlock(block: Block, look: BlockLook, tokens: DesignTokens, colors: BlockColors) {
    val firstNumber = block.value(1).toInt()
    var number by remember(block) { mutableIntStateOf(firstNumber) }
    val isJoined = look == BlockLook.STEPPER_JOINED
    val shape = tokens.shape(LargestRadius)
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BlockText(
            text = block.value(0),
            style = BlockTextStyle.Body.copy(fontWeight = FontWeight.Medium),
            color = colors.text,
            modifier = Modifier.weight(1f),
        )
        Row(
            modifier = if (isJoined) {
                Modifier.part("radius", "borderWidth").outline(tokens, colors.text, shape)
            } else {
                Modifier
            },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StepButton("Minus", isJoined, tokens, colors) { number = maxOf(number - 1, minOf(firstNumber, 0)) }
            BlockText(
                text = "$number",
                style = BlockTextStyle.Subheading,
                color = colors.text,
                modifier = Modifier.width(48.dp),
                align = TextAlign.Center,
            )
            StepButton("Plus", isJoined, tokens, colors) { number += 1 }
        }
    }
}

@Composable
private fun StepButton(
    name: String,
    isJoined: Boolean,
    tokens: DesignTokens,
    colors: BlockColors,
    onPress: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .pressable(tokens, onPress)
            .semantics { contentDescription = name }
            .then(
                if (isJoined) Modifier else Modifier.part("primary").background(colors.primary, CircleShape),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Sign(isPlus = name == "Plus", color = if (isJoined) colors.text else colors.onPrimary)
    }
}

@Composable
private fun Sign(isPlus: Boolean, color: Color) {
    Canvas(Modifier.size(SignSize)) {
        val line = 2.6.dp.toPx()
        drawLine(color, Offset(0f, center.y), Offset(size.width, center.y), line, StrokeCap.Round)
        if (isPlus) drawLine(color, Offset(center.x, 0f), Offset(center.x, size.height), line, StrokeCap.Round)
    }
}
