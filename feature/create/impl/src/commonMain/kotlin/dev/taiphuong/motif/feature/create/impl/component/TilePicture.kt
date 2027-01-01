package dev.taiphuong.motif.feature.create.impl.component

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.component.IconSticker
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.render.DesignPreview
import dev.taiphuong.motif.core.ui.taste.PaletteBlocks
import dev.taiphuong.motif.core.ui.taste.ThemeSticker
import dev.taiphuong.motif.core.ui.taste.displayNames
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.feature.create.impl.Wish
import org.jetbrains.compose.resources.DrawableResource

private const val STICKER_GRAY = 0.09f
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
        Wish.TYPE -> found.wishes.component?.let {
            TypeSticker(found.wishes.widget?.icon ?: it.icon, look.canMakeType, size.sticker)
        }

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
internal fun TypePicture(type: ComponentType, canMakeType: Boolean, size: Dp) =
    TypeSticker(type.icon, canMakeType, size)

@Composable
internal fun TypeSticker(picture: DrawableResource, canMakeType: Boolean, size: Dp) {
    val colors = MaterialTheme.colorScheme
    val ground = if (canMakeType) colors.onTertiaryContainer else colors.onErrorContainer
    val icon = if (canMakeType) colors.tertiaryContainer else colors.errorContainer
    CompositionLocalProvider(LocalContentColor provides icon) {
        IconSticker(picture, StickerShape.COOKIE, ground, Modifier.size(size))
    }
}

internal val WidgetKind.icon: DrawableResource
    get() = when (this) {
        WidgetKind.CLOCK -> MotifIcons.WidgetClock
        WidgetKind.DATE -> MotifIcons.WidgetDate
        WidgetKind.MONTH -> MotifIcons.WidgetMonth
        WidgetKind.WEATHER -> MotifIcons.WidgetWeather
        WidgetKind.COUNTDOWN -> MotifIcons.WidgetCountdown
        WidgetKind.PROGRESS -> MotifIcons.WidgetProgress
        WidgetKind.QUOTE -> MotifIcons.WidgetQuote
    }

private val ComponentType.icon: DrawableResource
    get() = when (this) {
        ComponentType.SCREEN -> MotifIcons.TypeScreen
        ComponentType.WIDGET -> MotifIcons.WidgetOther
        ComponentType.CARD -> MotifIcons.TypeCard
        ComponentType.BUTTON -> MotifIcons.TypeButton
        ComponentType.INPUT -> MotifIcons.TypeInput
        ComponentType.TOGGLE -> MotifIcons.TypeToggle
        ComponentType.NAVIGATION -> MotifIcons.TypeNavigation
        ComponentType.LIST -> MotifIcons.TypeList
        ComponentType.CHART -> MotifIcons.TypeChart
        ComponentType.LOADER -> MotifIcons.TypeLoader
        ComponentType.DATE_PICKER -> MotifIcons.TypeDatePicker
        ComponentType.EMPTY_STATE -> MotifIcons.TypeEmptyState
    }
