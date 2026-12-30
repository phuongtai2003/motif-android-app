package dev.taiphuong.motif.feature.create.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.component.IconSticker
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.core.render.DesignPreview
import dev.taiphuong.motif.core.ui.taste.PaletteBlocks
import dev.taiphuong.motif.core.ui.taste.ThemeSticker
import dev.taiphuong.motif.core.ui.taste.displayNames
import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.feature.create.impl.Wish

private const val STICKER_GRAY = 0.09f
private const val PALE_LINE = 0.5f
private val SampleSize = DpSize(360.dp, 360.dp)

internal data class PictureSize(val openSticker: Dp, val sticker: Dp, val palettes: Int, val palettesWidth: Dp)

internal val LargePicture = PictureSize(openSticker = 64.dp, sticker = 72.dp, palettes = 3, palettesWidth = 138.dp)
internal val SmallPicture = PictureSize(openSticker = 50.dp, sticker = 50.dp, palettes = 1, palettesWidth = 42.dp)

@Composable
internal fun TilePicture(wish: Wish, look: TileLook, size: PictureSize) {
    if (look is TileLook.Found) {
        FoundPicture(wish, look, size)
    } else {
        IconSticker(
            icon = wish.icon,
            shape = wish.sticker,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = STICKER_GRAY),
            modifier = Modifier.size(size.openSticker),
        )
    }
}

@Composable
private fun FoundPicture(wish: Wish, look: TileLook.Found, size: PictureSize) {
    val found = look.wishes
    when (wish) {
        Wish.TYPE -> TypePicture(found.wishes.component, look.hasTemplate, size.sticker)
        Wish.THEME -> found.wishes.theme?.let { ThemePicture(it, size.sticker) }
        Wish.STYLE -> StylePicture(found.styleSample, size.sticker)
        Wish.COLORS -> PaletteBlocks(found.palettes.take(size.palettes), Modifier.width(size.palettesWidth))
    }
}

@Composable
internal fun ThemePicture(theme: String, size: Dp) {
    ThemeSticker(theme, TagKind.THEME.displayNames.keys.indexOf(theme), Modifier.size(size))
}

@Composable
internal fun StylePicture(sample: Recipe?, size: Dp) {
    if (sample != null) {
        DesignPreview(sample, Modifier.size(size).clip(MaterialTheme.shapes.medium), SampleSize)
    }
}

@Composable
internal fun TypePicture(
    type: ComponentType?,
    hasTemplate: Boolean,
    size: Dp,
    cardColor: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
) {
    when (type) {
        ComponentType.CARD -> DrawnCard(size, cardColor)
        ComponentType.BUTTON -> DrawnButton(size)
        else -> TypeSticker(hasTemplate, size)
    }
}

@Composable
private fun TypeSticker(hasTemplate: Boolean, size: Dp) {
    val colors = MaterialTheme.colorScheme
    val ground = if (hasTemplate) colors.onTertiaryContainer else colors.onErrorContainer
    val icon = if (hasTemplate) colors.tertiaryContainer else colors.errorContainer
    CompositionLocalProvider(LocalContentColor provides icon) {
        IconSticker(MotifIcons.Dashboard, StickerShape.COOKIE, ground, Modifier.size(size))
    }
}

@Composable
private fun DrawnCard(size: Dp, color: Color) {
    val ink = MaterialTheme.colorScheme.tertiary
    Column(
        modifier = Modifier
            .size(width = size * 1.15f, height = size * 0.86f)
            .background(color, MaterialTheme.shapes.medium)
            .padding(size * 0.16f),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Bar(ink, widthPart = 0.75f, height = size * 0.11f)
        Bar(ink.copy(alpha = PALE_LINE), widthPart = 0.95f, height = size * 0.07f)
        Bar(ink, widthPart = 1f, height = size * 0.15f)
    }
}

@Composable
private fun DrawnButton(size: Dp) {
    Box(
        modifier = Modifier
            .size(width = size * 1.15f, height = size * 0.47f)
            .background(MaterialTheme.colorScheme.tertiary, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .fillMaxWidth(0.5f)
                .fillMaxHeight(0.24f)
                .background(MaterialTheme.colorScheme.onTertiary, CircleShape),
        )
    }
}

@Composable
private fun Bar(color: Color, widthPart: Float, height: Dp) {
    Box(Modifier.fillMaxWidth(widthPart).height(height).background(color, CircleShape))
}
