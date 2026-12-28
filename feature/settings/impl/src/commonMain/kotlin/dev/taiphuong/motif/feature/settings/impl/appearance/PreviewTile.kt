package dev.taiphuong.motif.feature.settings.impl.appearance

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.DisplayOnly
import dev.taiphuong.motif.core.designsystem.Sticker
import dev.taiphuong.motif.core.designsystem.StickerShape
import dev.taiphuong.motif.core.designsystem.colorScheme
import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.feature.settings.impl.Res
import dev.taiphuong.motif.feature.settings.impl.settings_preview_button
import dev.taiphuong.motif.feature.settings.impl.settings_preview_chip
import dev.taiphuong.motif.feature.settings.impl.settings_preview_dark
import dev.taiphuong.motif.feature.settings.impl.settings_preview_light
import org.jetbrains.compose.resources.stringResource

private const val PREVIEW_SLIDER_VALUE = 0.4f
private val PreviewStickerSize = 28.dp

@Composable
internal fun PreviewTiles(lightTheme: ColorTheme, darkTheme: ColorTheme, modifier: Modifier = Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PreviewTile(
            label = stringResource(Res.string.settings_preview_light),
            colorScheme = lightTheme.colorScheme(darkTheme = false),
            modifier = Modifier.weight(1f),
        )
        PreviewTile(
            label = stringResource(Res.string.settings_preview_dark),
            colorScheme = darkTheme.colorScheme(darkTheme = true),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun PreviewTile(label: String, colorScheme: ColorScheme, modifier: Modifier = Modifier) {
    MaterialTheme(colorScheme = colorScheme.withAnimatedTileColors()) {
        Card(
            modifier = modifier,
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = label, style = MaterialTheme.typography.titleSmallEmphasized)
                DisplayOnly { PreviewComponents() }
            }
        }
    }
}

@Composable
private fun PreviewComponents() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PreviewStickers()
        PreviewChipAndButton()
        Slider(value = PREVIEW_SLIDER_VALUE, onValueChange = {})
    }
}

@Composable
private fun PreviewStickers() {
    val stickerSize = Modifier.size(PreviewStickerSize)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Sticker(StickerShape.COOKIE, MaterialTheme.colorScheme.primaryContainer, stickerSize)
        Sticker(StickerShape.CLOVER, MaterialTheme.colorScheme.secondaryContainer, stickerSize)
        Sticker(StickerShape.BURST, MaterialTheme.colorScheme.tertiaryContainer, stickerSize)
    }
}

@Composable
private fun PreviewChipAndButton() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        AssistChip(onClick = {}, label = { Text(stringResource(Res.string.settings_preview_chip)) })
        Button(onClick = {}, contentPadding = ButtonDefaults.SmallContentPadding) {
            Text(stringResource(Res.string.settings_preview_button))
        }
    }
}

@Composable
private fun ColorScheme.withAnimatedTileColors(): ColorScheme = copy(
    primary = animated(primary),
    onPrimary = animated(onPrimary),
    primaryContainer = animated(primaryContainer),
    secondaryContainer = animated(secondaryContainer),
    tertiaryContainer = animated(tertiaryContainer),
    surfaceContainer = animated(surfaceContainer),
    onSurface = animated(onSurface),
    outlineVariant = animated(outlineVariant),
)

@Composable
internal fun animated(color: Color): Color {
    val animatedColor by animateColorAsState(
        targetValue = color,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
    )
    return animatedColor
}
