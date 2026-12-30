package dev.taiphuong.motif.core.ui.taste

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.taiphuong.motif.core.designsystem.component.IconSticker
import dev.taiphuong.motif.core.designsystem.component.StickerShape

private val stickerShapes = listOf(StickerShape.COOKIE, StickerShape.CLOVER, StickerShape.BURST)

@Composable
fun ThemeSticker(theme: String, index: Int, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val stickerColors = listOf(colors.primaryContainer, colors.secondaryContainer, colors.tertiaryContainer)
    IconSticker(
        icon = themeIcons.getValue(theme),
        shape = stickerShapes[index % stickerShapes.size],
        color = stickerColors[index % stickerColors.size],
        modifier = modifier,
    )
}
