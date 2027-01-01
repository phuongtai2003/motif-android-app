package dev.taiphuong.motif.feature.settings.impl.appearance.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.component.IconSticker
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.core.model.AppIcon
import dev.taiphuong.motif.feature.settings.impl.Res
import dev.taiphuong.motif.feature.settings.impl.app_icon_blueberry
import dev.taiphuong.motif.feature.settings.impl.app_icon_bubblegum
import dev.taiphuong.motif.feature.settings.impl.app_icon_lime_soda
import dev.taiphuong.motif.feature.settings.impl.app_icon_tangerine
import dev.taiphuong.motif.feature.settings.impl.settings_app_icon
import dev.taiphuong.motif.feature.settings.impl.settings_app_icon_description
import dev.taiphuong.motif.feature.settings.impl.settings_app_icon_hint
import dev.taiphuong.motif.feature.settings.impl.settings_theme_blueberry
import dev.taiphuong.motif.feature.settings.impl.settings_theme_bubblegum
import dev.taiphuong.motif.feature.settings.impl.settings_theme_lime_soda
import dev.taiphuong.motif.feature.settings.impl.settings_theme_tangerine
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val ButtonSize = 72.dp
private val IconShape = RoundedCornerShape(15.dp)
private val RingWidth = 3.dp
private val RingGap = 2.dp
private val RingShape = RoundedCornerShape(20.dp)
private val CheckSize = 24.dp

@Composable
internal fun AppIconList(pickedIcon: AppIcon, onIconPick: (AppIcon) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GroupHeading(stringResource(Res.string.settings_app_icon), pickedName = stringResource(pickedIcon.label))
        Row(modifier = Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppIcon.entries.forEach { icon ->
                AppIconButton(
                    icon = icon,
                    isSelected = icon == pickedIcon,
                    onClick = { onIconPick(icon) },
                    modifier = Modifier.weight(1f, fill = false).widthIn(max = ButtonSize).aspectRatio(1f),
                )
            }
        }
        if (changesIconAfterLeaving) {
            Text(
                text = stringResource(Res.string.settings_app_icon_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AppIconButton(
    icon: AppIcon,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(Res.string.settings_app_icon_description, stringResource(icon.label))
    val ringColor = MaterialTheme.colorScheme.primary
    val ring = if (isSelected) Modifier.border(RingWidth, ringColor, RingShape) else Modifier
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .selectable(
                selected = isSelected,
                interactionSource = interactionSource,
                indication = null,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .semantics { contentDescription = description },
    ) {
        Image(
            painter = painterResource(icon.picture),
            contentDescription = null,
            modifier = Modifier
                .clip(RingShape)
                .indication(interactionSource, ripple())
                .then(ring)
                .padding(RingWidth + RingGap)
                .fillMaxSize()
                .clip(IconShape),
        )
        if (isSelected) {
            IconSticker(
                icon = MotifIcons.Check,
                shape = StickerShape.COOKIE,
                color = ringColor,
                modifier = Modifier.align(Alignment.TopEnd).size(CheckSize),
            )
        }
    }
}

private val AppIcon.label: StringResource
    get() = when (this) {
        AppIcon.LIME_SODA -> Res.string.settings_theme_lime_soda
        AppIcon.BUBBLEGUM -> Res.string.settings_theme_bubblegum
        AppIcon.TANGERINE -> Res.string.settings_theme_tangerine
        AppIcon.BLUEBERRY -> Res.string.settings_theme_blueberry
    }

private val AppIcon.picture: DrawableResource
    get() = when (this) {
        AppIcon.LIME_SODA -> Res.drawable.app_icon_lime_soda
        AppIcon.BUBBLEGUM -> Res.drawable.app_icon_bubblegum
        AppIcon.TANGERINE -> Res.drawable.app_icon_tangerine
        AppIcon.BLUEBERRY -> Res.drawable.app_icon_blueberry
    }
