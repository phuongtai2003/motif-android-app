package dev.taiphuong.motif.core.render.blocks.numbers

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.blocks.BlockColors
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.BlockTextStyle
import dev.taiphuong.motif.core.render.blocks.pathThrough
import dev.taiphuong.motif.core.render.blocks.picked
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val STARS = 5
private const val INNER_RADIUS = 0.48f

@Composable
internal fun StarsBlock(block: Block, look: BlockLook, tokens: DesignTokens, colors: BlockColors) {
    var stars by remember(block) { mutableStateOf(block.value(0)) }
    val hasNumber = look == BlockLook.STARS_NUMBER
    Row(
        modifier = Modifier.fillMaxSize().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (hasNumber) {
            BlockText(
                text = stars,
                style = BlockTextStyle.Heading.copy(fontSize = 40.sp, lineHeight = 48.sp),
                color = colors.text,
                modifier = Modifier.padding(end = 6.dp),
            )
        }
        (1..STARS).forEach { star ->
            Star(
                isFull = star - 0.5f <= stars.toFloat(),
                colors = colors,
                modifier = Modifier
                    .size(if (hasNumber) 26.dp else 36.dp)
                    .picked(tokens, isPicked = stars == "$star", Role.RadioButton) { stars = "$star" }
                    .semantics { contentDescription = "$star" },
            )
        }
    }
}

@Composable
private fun Star(isFull: Boolean, colors: BlockColors, modifier: Modifier) {
    Canvas(modifier.part("primary")) {
        val star = starPath()
        val fill = if (isFull) colors.primary else colors.track.compositeOver(colors.behind)
        drawPath(star, fill)
        drawPath(star, fill, style = Stroke(4.dp.toPx(), join = StrokeJoin.Round))
    }
}

private fun DrawScope.starPath(): Path {
    val outerRadius = size.width / 2
    val middle = Offset(outerRadius, size.height / 2 * 1.05f)
    val corners = (0 until STARS * 2).map { index ->
        val radius = if (index % 2 == 0) outerRadius else outerRadius * INNER_RADIUS
        val angle = index * PI.toFloat() / STARS
        middle + Offset(x = radius * sin(angle), y = -radius * cos(angle))
    }
    return pathThrough(corners).apply { close() }
}
