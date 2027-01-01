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
import dev.taiphuong.motif.domain.widget.model.LiveTextName

@Composable
internal fun ValueWidget(design: WidgetDesign, size: WidgetSize, widestValue: String, live: LiveTextName) {
    when (size) {
        WidgetSize.SMALL -> SmallValue(design, widestValue, live)
        WidgetSize.WIDE -> WideValue(design, widestValue, live)
        WidgetSize.LARGE -> LargeValue(design, widestValue, live)
    }
}

@Composable
private fun SmallValue(design: WidgetDesign, widestValue: String, live: LiveTextName) {
    val hasRoomForCaption = design.lookOf(BlockKind.BIG_VALUE) != BlockLook.BIG_VALUE_FILLED
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) { if (hasRoomForCaption) Caption(design, BlockLook.CAPTION_PLAIN) }
            Picture(design, 46.dp)
        }
        BigValue(design, widestValue, largestSize = 62, live)
    }
}

@Composable
private fun WideValue(design: WidgetDesign, widestValue: String, live: LiveTextName) {
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
            Caption(design)
            BigValue(design, widestValue, largestSize = 76, live)
        }
        Picture(design, 118.dp)
    }
}

@Composable
private fun LargeValue(design: WidgetDesign, widestValue: String, live: LiveTextName) {
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            WidePicture(design, 158.dp)
        }
        Spacer(Modifier.height(14.dp))
        Caption(design)
        BigValue(design, widestValue, largestSize = 96, live)
    }
}
