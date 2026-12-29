package dev.taiphuong.motif.feature.settings.impl.appearance.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.component.SwatchButton
import dev.taiphuong.motif.core.designsystem.theme.colorScheme
import dev.taiphuong.motif.core.designsystem.theme.offeredThemes
import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.feature.settings.impl.Res
import dev.taiphuong.motif.feature.settings.impl.settings_theme_blueberry
import dev.taiphuong.motif.feature.settings.impl.settings_theme_bubblegum
import dev.taiphuong.motif.feature.settings.impl.settings_theme_dynamic
import dev.taiphuong.motif.feature.settings.impl.settings_theme_lime_soda
import dev.taiphuong.motif.feature.settings.impl.settings_theme_tangerine
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val ThemeSwatchSize = 48.dp

@Composable
internal fun ThemeList(
    heading: String,
    isForDarkMode: Boolean,
    pickedTheme: ColorTheme,
    onThemePick: (ColorTheme) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ThemeListHeading(heading = heading, pickedThemeName = stringResource(pickedTheme.label))
        FlowRow(
            modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            offeredThemes.forEach { theme ->
                SwatchButton(
                    color = theme.swatchColor(isForDarkMode),
                    isSelected = theme == pickedTheme,
                    description = stringResource(theme.label),
                    onClick = { onThemePick(theme) },
                    modifier = Modifier.size(ThemeSwatchSize),
                    unselectedIcon = if (theme == ColorTheme.DYNAMIC) MotifIcons.Wallpaper else null,
                )
            }
        }
    }
}

@Composable
private fun ThemeListHeading(heading: String, pickedThemeName: String) {
    FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        GroupHeading(heading)
        Text(
            text = pickedThemeName,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ColorTheme.swatchColor(isForDarkMode: Boolean): Color = when (this) {
    ColorTheme.DYNAMIC -> MaterialTheme.colorScheme.surfaceContainerHighest
    else -> colorScheme(darkTheme = isForDarkMode).primaryContainer
}

private val ColorTheme.label: StringResource
    get() = when (this) {
        ColorTheme.LIME_SODA -> Res.string.settings_theme_lime_soda
        ColorTheme.BUBBLEGUM -> Res.string.settings_theme_bubblegum
        ColorTheme.TANGERINE -> Res.string.settings_theme_tangerine
        ColorTheme.BLUEBERRY -> Res.string.settings_theme_blueberry
        ColorTheme.DYNAMIC -> Res.string.settings_theme_dynamic
    }
