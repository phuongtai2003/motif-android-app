package dev.taiphuong.motif.core.designsystem.pick

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val BlockHeight = 56.dp
private val DotSize = 16.dp
private val BarHeight = 8.dp

@Composable
fun PaletteBlock(ground: Color, dot: Color, bar: Color, modifier: Modifier = Modifier) {
    val shape = MaterialTheme.shapes.small
    Column(
        modifier = modifier
            .height(BlockHeight)
            .background(ground, shape)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .padding(8.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(Modifier.size(DotSize).background(dot, CircleShape))
        Box(Modifier.fillMaxWidth().height(BarHeight).background(bar, CircleShape))
    }
}
