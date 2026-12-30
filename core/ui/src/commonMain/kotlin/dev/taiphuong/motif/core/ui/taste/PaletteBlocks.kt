package dev.taiphuong.motif.core.ui.taste

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.pick.PaletteBlock
import dev.taiphuong.motif.core.render.hexToColor
import dev.taiphuong.motif.domain.design.model.Palette

@Composable
fun PaletteBlocks(palettes: List<Palette>, modifier: Modifier = Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        palettes.forEach { palette ->
            PaletteBlock(
                ground = palette.color("bg"),
                dot = palette.color("accent"),
                bar = palette.color("primary"),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

private fun Palette.color(token: String): Color = hexToColor(colors.getValue(token).hex)
