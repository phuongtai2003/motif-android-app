package dev.taiphuong.motif.feature.settings.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.core.designsystem.component.stickerShape
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

private const val ICON_PART_OF_STICKER = 0.6f

@Composable
internal fun IconSticker(icon: DrawableResource, shape: StickerShape, color: Color, modifier: Modifier = Modifier) {
    Box(modifier = modifier.background(color, stickerShape(shape)), contentAlignment = Alignment.Center) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(ICON_PART_OF_STICKER),
            tint = contentColorFor(color),
        )
    }
}
