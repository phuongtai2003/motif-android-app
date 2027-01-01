package dev.taiphuong.motif.core.render.widget

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.widget.WidgetSize

@Composable
internal fun ValueWidget(design: WidgetDesign, size: WidgetSize, widestValue: String) {
    when (size) {
        WidgetSize.SMALL -> SmallValue(design, widestValue)
        WidgetSize.WIDE -> WideValue(design, widestValue)
        WidgetSize.LARGE -> LargeValue(design, widestValue)
    }
}

@Composable
private fun SmallValue(design: WidgetDesign, widestValue: String) {
    val hasRoomForCaption = design.lookOf(BlockKind.BIG_VALUE) != BlockLook.BIG_VALUE_FILLED &&
        design.lookOf(BlockKind.CAPTION) != BlockLook.CAPTION_CHIP
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(Modifier.weight(1f)) { if (hasRoomForCaption) Caption(design) }
            Picture(design, 46.dp)
        }
        BigValue(design, widestValue, largestSize = 62)
    }
}

@Composable
private fun WideValue(design: WidgetDesign, widestValue: String) {
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
            Caption(design)
            BigValue(design, widestValue, largestSize = 76)
        }
        Picture(design, 118.dp)
    }
}

@Composable
private fun LargeValue(design: WidgetDesign, widestValue: String) {
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            WidePicture(design, 158.dp)
        }
        Spacer(Modifier.height(14.dp))
        Caption(design)
        BigValue(design, widestValue, largestSize = 96)
    }
}
