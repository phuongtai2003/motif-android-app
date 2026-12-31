package dev.taiphuong.motif.core.render.blocks.reading

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.BlockTextStyle
import dev.taiphuong.motif.core.render.blocks.outline
import dev.taiphuong.motif.core.render.blocks.pathThrough
import dev.taiphuong.motif.core.render.blocks.shape
import dev.taiphuong.motif.core.render.blocks.toggled
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook

private val LargestBoxRadius = 8.dp

@Composable
internal fun ChecklistBlock(block: Block, look: BlockLook, tokens: DesignTokens, colors: BlockColors) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        block.lines.forEach { (thing, state) ->
            ThingToDo(thing, isDoneAtFirst = state == "done", look, tokens, colors)
        }
    }
}

@Composable
private fun ThingToDo(
    thing: String,
    isDoneAtFirst: Boolean,
    look: BlockLook,
    tokens: DesignTokens,
    colors: BlockColors,
) {
    var isDone by remember(thing, isDoneAtFirst) { mutableStateOf(isDoneAtFirst) }
    val isCrossedOut = isDone && look == BlockLook.CHECKLIST_CIRCLES
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggled(tokens, isDone, Role.Checkbox) { isDone = it }
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CheckBox(isDone, look, tokens, colors)
        BlockText(
            text = thing,
            style = if (isCrossedOut) {
                BlockTextStyle.Body.copy(textDecoration = TextDecoration.LineThrough)
            } else {
                BlockTextStyle.Body
            },
            color = if (isCrossedOut) colors.quiet else colors.text,
            modifier = Modifier.weight(1f),
            mostLines = 2,
        )
    }
}

@Composable
private fun CheckBox(isDone: Boolean, look: BlockLook, tokens: DesignTokens, colors: BlockColors) {
    val shape = if (look == BlockLook.CHECKLIST_CIRCLES) CircleShape else tokens.shape(LargestBoxRadius, part = 0.4f)
    Box(
        modifier = Modifier
            .size(24.dp)
            .part("primary", "radius", "borderWidth")
            .then(
                if (isDone) {
                    Modifier.background(colors.primary, shape)
                } else {
                    Modifier.outline(tokens, colors.text, shape)
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (isDone) CheckMark(colors.onPrimary)
    }
}

@Composable
private fun CheckMark(color: Color) {
    Canvas(Modifier.size(14.dp)) {
        val points = listOf(
            Offset(size.width * 0.08f, size.height * 0.55f),
            Offset(size.width * 0.38f, size.height * 0.85f),
            Offset(size.width * 0.95f, size.height * 0.2f),
        )
        val stroke = Stroke(2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawPath(pathThrough(points), color, style = stroke)
    }
}
