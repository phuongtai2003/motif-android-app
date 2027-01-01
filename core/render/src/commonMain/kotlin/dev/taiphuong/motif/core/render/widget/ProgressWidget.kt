package dev.taiphuong.motif.core.render.widget

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.blocks.Scaled
import dev.taiphuong.motif.core.render.blocks.numbers.ProgressBlock
import dev.taiphuong.motif.core.render.blocks.numbers.RingBlock
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.widget.WidgetSize

private const val SMALL_RING_SCALE = 0.95f

@Composable
internal fun ProgressWidget(design: WidgetDesign, size: WidgetSize) {
    when (size) {
        WidgetSize.SMALL -> Scaled(SMALL_RING_SCALE) { Ring(design, width = 130.dp, height = 134.dp) }
        WidgetSize.WIDE -> WideProgress(design)
        WidgetSize.LARGE -> LargeProgress(design)
    }
}

@Composable
private fun WideProgress(design: WidgetDesign) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val percent = design.block(BlockKind.RING).value(0)
            Box(Modifier.weight(1f)) { FittingLine("$percent%", "100%", valueStyle(54), design.colors.text) }
            Picture(design, 62.dp)
        }
        Bar(design)
    }
}

@Composable
private fun LargeProgress(design: WidgetDesign) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Box(Modifier.fillMaxWidth().height(216.dp)) {
            Ring(design, width = 300.dp, height = 210.dp)
            Picture(design, 54.dp)
        }
        Bar(design)
    }
}

@Composable
private fun Ring(design: WidgetDesign, width: Dp, height: Dp) {
    RingBlock(design.block(BlockKind.RING), design.lookOf(BlockKind.RING), width, height, design.colors)
}

@Composable
private fun Bar(design: WidgetDesign) {
    Box(Modifier.height(46.dp)) {
        ProgressBlock(
            block = design.block(BlockKind.PROGRESS),
            look = design.lookOf(BlockKind.PROGRESS),
            tokens = design.tokens,
            colors = design.colors,
        )
    }
}
