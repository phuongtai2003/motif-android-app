package dev.taiphuong.motif.feature.create.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.component.MotifLoadingIndicator
import dev.taiphuong.motif.core.designsystem.text.WholeWordsAutoSize
import dev.taiphuong.motif.core.designsystem.text.withRelativeLineHeight
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.ui.taste.displayNames
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.feature.create.impl.FoundWishes
import dev.taiphuong.motif.feature.create.impl.Res
import dev.taiphuong.motif.feature.create.impl.Wish
import dev.taiphuong.motif.feature.create.impl.create_change
import dev.taiphuong.motif.feature.create.impl.create_kind_clock
import dev.taiphuong.motif.feature.create.impl.create_kind_countdown
import dev.taiphuong.motif.feature.create.impl.create_kind_date
import dev.taiphuong.motif.feature.create.impl.create_kind_month
import dev.taiphuong.motif.feature.create.impl.create_kind_progress
import dev.taiphuong.motif.feature.create.impl.create_kind_quote
import dev.taiphuong.motif.feature.create.impl.create_kind_weather
import dev.taiphuong.motif.feature.create.impl.create_type_button
import dev.taiphuong.motif.feature.create.impl.create_type_card
import dev.taiphuong.motif.feature.create.impl.create_type_chart
import dev.taiphuong.motif.feature.create.impl.create_type_date_picker
import dev.taiphuong.motif.feature.create.impl.create_type_empty_state
import dev.taiphuong.motif.feature.create.impl.create_type_input
import dev.taiphuong.motif.feature.create.impl.create_type_list
import dev.taiphuong.motif.feature.create.impl.create_type_loader
import dev.taiphuong.motif.feature.create.impl.create_type_navigation
import dev.taiphuong.motif.feature.create.impl.create_type_screen
import dev.taiphuong.motif.feature.create.impl.create_type_toggle
import dev.taiphuong.motif.feature.create.impl.create_type_widget
import dev.taiphuong.motif.feature.create.impl.create_widget_clock
import dev.taiphuong.motif.feature.create.impl.create_widget_countdown
import dev.taiphuong.motif.feature.create.impl.create_widget_date
import dev.taiphuong.motif.feature.create.impl.create_widget_month
import dev.taiphuong.motif.feature.create.impl.create_widget_progress
import dev.taiphuong.motif.feature.create.impl.create_widget_quote
import dev.taiphuong.motif.feature.create.impl.create_widget_weather
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val OPEN_TILE_OPACITY = 0.45f
private val LowestTile = 148.dp
private val ArrowSize = 20.dp
internal val TileCorner = 24.dp
private val OutlineWidth = 2.dp
private val DashLength = 6.dp
private val DashGap = 4.dp
private val SmallestText = 9.sp

internal sealed interface TileLook {
    data object Empty : TileLook
    data object Loading : TileLook
    data object Open : TileLook
    data class Found(val names: List<StringResource>, val wishes: FoundWishes, val canMakeType: Boolean) : TileLook
}

internal fun tileLook(wish: Wish, found: FoundWishes?, canArrange: Boolean, isReading: Boolean): TileLook {
    if (isReading) return TileLook.Loading
    if (found == null) return TileLook.Empty
    val names = found.namesOf(wish)
    if (names.isEmpty()) return TileLook.Open
    return TileLook.Found(names, found, canMakeType = found.canMakeType(canArrange))
}

private fun FoundWishes.namesOf(wish: Wish): List<StringResource> = when (wish) {
    Wish.TYPE -> listOfNotNull(wishes.widget?.displayName ?: wishes.component?.displayName)
    Wish.THEME -> listOfNotNull(wishes.theme).map(TagKind.THEME.displayNames::getValue)
    Wish.STYLE -> wishes.styles.map(TagKind.STYLE.displayNames::getValue)
    Wish.COLORS -> listOfNotNull(wishes.tone).map(TagKind.TONE.displayNames::getValue)
}

internal val WidgetKind.shortName: StringResource
    get() = when (this) {
        WidgetKind.CLOCK -> Res.string.create_kind_clock
        WidgetKind.DATE -> Res.string.create_kind_date
        WidgetKind.MONTH -> Res.string.create_kind_month
        WidgetKind.WEATHER -> Res.string.create_kind_weather
        WidgetKind.COUNTDOWN -> Res.string.create_kind_countdown
        WidgetKind.PROGRESS -> Res.string.create_kind_progress
        WidgetKind.QUOTE -> Res.string.create_kind_quote
    }

internal val WidgetKind.displayName: StringResource
    get() = when (this) {
        WidgetKind.CLOCK -> Res.string.create_widget_clock
        WidgetKind.DATE -> Res.string.create_widget_date
        WidgetKind.MONTH -> Res.string.create_widget_month
        WidgetKind.WEATHER -> Res.string.create_widget_weather
        WidgetKind.COUNTDOWN -> Res.string.create_widget_countdown
        WidgetKind.PROGRESS -> Res.string.create_widget_progress
        WidgetKind.QUOTE -> Res.string.create_widget_quote
    }

internal val ComponentType.displayName: StringResource
    get() = when (this) {
        ComponentType.SCREEN -> Res.string.create_type_screen
        ComponentType.WIDGET -> Res.string.create_type_widget
        ComponentType.CARD -> Res.string.create_type_card
        ComponentType.BUTTON -> Res.string.create_type_button
        ComponentType.INPUT -> Res.string.create_type_input
        ComponentType.TOGGLE -> Res.string.create_type_toggle
        ComponentType.NAVIGATION -> Res.string.create_type_navigation
        ComponentType.LIST -> Res.string.create_type_list
        ComponentType.CHART -> Res.string.create_type_chart
        ComponentType.LOADER -> Res.string.create_type_loader
        ComponentType.DATE_PICKER -> Res.string.create_type_date_picker
        ComponentType.EMPTY_STATE -> Res.string.create_type_empty_state
    }

@Composable
internal fun WishTile(
    wish: Wish,
    look: TileLook,
    isSmall: Boolean,
    focusRequester: FocusRequester,
    onChange: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(wish.label)
    val value = when (look) {
        TileLook.Empty, TileLook.Loading -> null
        TileLook.Open -> stringResource(wish.anyValue)
        is TileLook.Found -> look.names.map { stringResource(it) }.joinToString()
    }
    val interaction = when (onChange) {
        null -> Modifier.semantics(mergeDescendants = true) {}
        else -> Modifier.changes(focusRequester, onChange)
    }
    val ground = if (look is TileLook.Found) wish.ground(look.canMakeType) else null
    val content = if (ground == null) MaterialTheme.colorScheme.onSurfaceVariant else contentColorFor(ground)
    CompositionLocalProvider(LocalContentColor provides content) {
        Box(modifier.then(if (ground == null) Modifier.openGround() else Modifier.foundGround(ground))) {
            if (isSmall) {
                SmallTile(wish, look, label, value)
            } else {
                LargeTile(wish, look, label, value, showsArrow = onChange != null, interaction)
            }
        }
    }
}

@Composable
private fun Modifier.changes(focusRequester: FocusRequester, onChange: () -> Unit): Modifier {
    val isTouched = LocalInputModeManager.current.inputMode == InputMode.Touch
    return focusRequester(focusRequester)
        .then(if (isTouched) Modifier.focusable() else Modifier)
        .clip(RoundedCornerShape(TileCorner))
        .clickable(
            onClickLabel = stringResource(Res.string.create_change),
            role = Role.Button,
            onClick = onChange,
        )
}

@Composable
private fun LargeTile(
    wish: Wish,
    look: TileLook,
    label: String,
    value: String?,
    showsArrow: Boolean,
    modifier: Modifier,
) {
    Column(modifier.heightIn(min = LowestTile).padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelMedium)
            if (showsArrow) {
                Icon(painterResource(MotifIcons.ArrowDown), contentDescription = null, Modifier.size(ArrowSize))
            }
        }
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (look == TileLook.Loading) MotifLoadingIndicator() else TilePicture(wish, look, LargePicture)
        }
        if (value != null) FittingText(value, MaterialTheme.typography.titleMediumEmphasized)
    }
}

@Composable
private fun SmallTile(wish: Wish, look: TileLook, label: String, value: String?) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = listOfNotNull(label, value).joinToString() }
            .padding(horizontal = 6.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.height(SmallPicture.sticker), contentAlignment = Alignment.Center) {
            TilePicture(wish, look, SmallPicture)
        }
        FittingText(label, MaterialTheme.typography.labelMedium, TextAlign.Center, maxLines = 1)
    }
}

@Composable
private fun FittingText(
    text: String,
    style: TextStyle,
    textAlign: TextAlign = TextAlign.Start,
    maxLines: Int = Int.MAX_VALUE,
) {
    Text(
        text = text,
        autoSize = WholeWordsAutoSize(minFontSize = SmallestText, maxFontSize = style.fontSize),
        textAlign = textAlign,
        maxLines = maxLines,
        style = style.withRelativeLineHeight(),
    )
}

@Composable
internal fun Wish.ground(canMakeType: Boolean = true): Color {
    val colors = MaterialTheme.colorScheme
    return when (this) {
        Wish.TYPE -> if (canMakeType) colors.tertiaryContainer else colors.errorContainer
        Wish.THEME -> colors.surfaceContainerHighest
        Wish.STYLE -> colors.secondaryContainer
        Wish.COLORS -> colors.primaryContainer
    }
}

private fun Modifier.foundGround(color: Color): Modifier = background(color, RoundedCornerShape(TileCorner))

@Composable
private fun Modifier.openGround(): Modifier {
    val fill = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = OPEN_TILE_OPACITY)
    val outline = MaterialTheme.colorScheme.outlineVariant
    return background(fill, RoundedCornerShape(TileCorner)).drawBehind {
        val width = OutlineWidth.toPx()
        drawRoundRect(
            color = outline,
            topLeft = Offset(width / 2, width / 2),
            size = Size(size.width - width, size.height - width),
            cornerRadius = CornerRadius(TileCorner.toPx() - width / 2),
            style = Stroke(
                width = width,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(DashLength.toPx(), DashGap.toPx())),
            ),
        )
    }
}
