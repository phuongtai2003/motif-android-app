package dev.taiphuong.motif.feature.detail.impl.reel.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.component.StickerToggleButton
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.render.toDesignTokens
import dev.taiphuong.motif.core.ui.taste.displayNames
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.feature.detail.impl.Res
import dev.taiphuong.motif.feature.detail.impl.component.isLowWindow
import dev.taiphuong.motif.feature.detail.impl.detail_add_to_home_screen
import dev.taiphuong.motif.feature.detail.impl.detail_back
import dev.taiphuong.motif.feature.detail.impl.detail_customize
import dev.taiphuong.motif.feature.detail.impl.detail_not_saved
import dev.taiphuong.motif.feature.detail.impl.detail_prompt
import dev.taiphuong.motif.feature.detail.impl.detail_save
import dev.taiphuong.motif.feature.detail.impl.detail_saved
import dev.taiphuong.motif.feature.detail.impl.detail_type_button
import dev.taiphuong.motif.feature.detail.impl.detail_type_card
import dev.taiphuong.motif.feature.detail.impl.detail_type_chart
import dev.taiphuong.motif.feature.detail.impl.detail_type_date_picker
import dev.taiphuong.motif.feature.detail.impl.detail_type_empty_state
import dev.taiphuong.motif.feature.detail.impl.detail_type_input
import dev.taiphuong.motif.feature.detail.impl.detail_type_list
import dev.taiphuong.motif.feature.detail.impl.detail_type_loader
import dev.taiphuong.motif.feature.detail.impl.detail_type_navigation
import dev.taiphuong.motif.feature.detail.impl.detail_type_screen
import dev.taiphuong.motif.feature.detail.impl.detail_type_toggle
import dev.taiphuong.motif.feature.detail.impl.detail_type_widget
import dev.taiphuong.motif.feature.detail.impl.reel.ReelDesign
import dev.taiphuong.motif.feature.detail.impl.reel.ReelIntent
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

internal val ReelBarHeight = 72.dp
private val LowReelBarHeight = 56.dp
private val NarrowBarButtonWidth = 600.dp

@Composable
internal fun ReelBar(
    reelDesign: ReelDesign,
    showsBack: Boolean,
    showsAddToHomeScreen: Boolean,
    onIntent: (ReelIntent) -> Unit,
    onSaveClick: () -> Unit,
) {
    BarRow(showsBack, onBack = { onIntent(ReelIntent.GoBack) }) {
        Column(Modifier.weight(1f).padding(horizontal = 4.dp).clearAndSetSemantics { }) {
            Text(
                text = reelDesign.design.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = reelDesign.typeStyleAndTone(),
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        SaveButton(isSaved = reelDesign.design.isSaved, onClick = onSaveClick)
        BarButton(MotifIcons.Prompt, stringResource(Res.string.detail_prompt)) { onIntent(ReelIntent.ShowPrompt) }
        BarButton(MotifIcons.Tune, stringResource(Res.string.detail_customize)) { onIntent(ReelIntent.Customize) }
        if (showsAddToHomeScreen) {
            val isNarrow = LocalWindowInfo.current.containerDpSize.width < NarrowBarButtonWidth
            if (isNarrow) {
                AddToHomeScreenIconButton(
                    recipe = reelDesign.design.recipe,
                    onClick = { onIntent(ReelIntent.AddToHomeScreen) },
                    modifier = Modifier.padding(end = 8.dp),
                )
            } else {
                AddToHomeScreenButton(
                    recipe = reelDesign.design.recipe,
                    onClick = { onIntent(ReelIntent.AddToHomeScreen) },
                    modifier = Modifier.padding(start = 4.dp, end = 12.dp),
                )
            }
        }
    }
}

@Composable
internal fun AddToHomeScreenButton(recipe: Recipe, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val tokens = remember(recipe) { recipe.toDesignTokens() }
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        colors = ButtonDefaults.buttonColors(containerColor = tokens.primary, contentColor = tokens.onPrimary),
    ) {
        Icon(painterResource(MotifIcons.Add), contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(Res.string.detail_add_to_home_screen))
    }
}

@Composable
private fun AddToHomeScreenIconButton(recipe: Recipe, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val tokens = remember(recipe) { recipe.toDesignTokens() }
    FilledIconButton(
        onClick = onClick,
        modifier = modifier,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = tokens.primary,
            contentColor = tokens.onPrimary,
        ),
    ) {
        Icon(
            painter = painterResource(MotifIcons.AddToHomeScreen),
            contentDescription = stringResource(Res.string.detail_add_to_home_screen),
        )
    }
}

@Composable
internal fun BarRow(showsBack: Boolean, onBack: () -> Unit, content: @Composable RowScope.() -> Unit) {
    val isLow = isLowWindow()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
            .heightIn(min = if (isLow) LowReelBarHeight else ReelBarHeight)
            .padding(start = if (showsBack) 4.dp else 16.dp, end = 4.dp, bottom = if (isLow) 0.dp else 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showsBack) BarButton(MotifIcons.Back, stringResource(Res.string.detail_back), onBack)
        content()
    }
}

@Composable
private fun SaveButton(isSaved: Boolean, onClick: () -> Unit) {
    StickerToggleButton(
        isOn = isSaved,
        onChange = { onClick() },
        icon = MotifIcons.Bookmark,
        iconWhenOn = MotifIcons.BookmarkFilled,
        name = stringResource(Res.string.detail_save),
        stateName = stringResource(if (isSaved) Res.string.detail_saved else Res.string.detail_not_saved),
        contentColorWhenOff = LocalContentColor.current,
    )
}

@Composable
private fun BarButton(icon: DrawableResource, name: String, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(painter = painterResource(icon), contentDescription = name)
    }
}

@Composable
internal fun ReelDesign.typeStyleAndTone(): String = listOfNotNull(
    stringResource(manifest.type.labelResource()),
    tagName(TagKind.STYLE),
    tagName(TagKind.TONE),
).joinToString()

@Composable
private fun ReelDesign.tagName(kind: TagKind): String? =
    design.recipe.tags.firstNotNullOfOrNull(kind.displayNames::get)?.let { stringResource(it).lowercase() }

private fun ComponentType.labelResource(): StringResource = when (this) {
    ComponentType.SCREEN -> Res.string.detail_type_screen
    ComponentType.WIDGET -> Res.string.detail_type_widget
    ComponentType.CARD -> Res.string.detail_type_card
    ComponentType.BUTTON -> Res.string.detail_type_button
    ComponentType.INPUT -> Res.string.detail_type_input
    ComponentType.TOGGLE -> Res.string.detail_type_toggle
    ComponentType.NAVIGATION -> Res.string.detail_type_navigation
    ComponentType.LIST -> Res.string.detail_type_list
    ComponentType.CHART -> Res.string.detail_type_chart
    ComponentType.LOADER -> Res.string.detail_type_loader
    ComponentType.DATE_PICKER -> Res.string.detail_type_date_picker
    ComponentType.EMPTY_STATE -> Res.string.detail_type_empty_state
}
