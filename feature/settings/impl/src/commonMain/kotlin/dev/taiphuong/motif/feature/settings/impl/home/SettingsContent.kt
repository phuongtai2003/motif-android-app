package dev.taiphuong.motif.feature.settings.impl.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.component.IconSticker
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.core.designsystem.settings.SettingsRow
import dev.taiphuong.motif.core.designsystem.settings.SettingsTopBar
import dev.taiphuong.motif.feature.settings.impl.Res
import dev.taiphuong.motif.feature.settings.impl.component.ContentMaxWidth
import dev.taiphuong.motif.feature.settings.impl.settings_ai_models
import dev.taiphuong.motif.feature.settings.impl.settings_ai_models_description
import dev.taiphuong.motif.feature.settings.impl.settings_appearance
import dev.taiphuong.motif.feature.settings.impl.settings_appearance_description
import dev.taiphuong.motif.feature.settings.impl.settings_tastes
import dev.taiphuong.motif.feature.settings.impl.settings_tastes_description
import dev.taiphuong.motif.feature.settings.impl.settings_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SettingsContent(
    onTastesClick: () -> Unit,
    onAppearanceClick: () -> Unit,
    onAiModelsClick: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { SettingsTopBar(stringResource(Res.string.settings_title), onBack) },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { contentPadding ->
        SettingsRows(
            onTastesClick = onTastesClick,
            onAppearanceClick = onAppearanceClick,
            onAiModelsClick = onAiModelsClick,
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(contentPadding)
                .padding(16.dp)
                .fillMaxWidth()
                .wrapContentWidth()
                .widthIn(max = ContentMaxWidth),
        )
    }
}

@Composable
private fun SettingsRows(
    onTastesClick: () -> Unit,
    onAppearanceClick: () -> Unit,
    onAiModelsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsRow(
            title = stringResource(Res.string.settings_tastes),
            description = stringResource(Res.string.settings_tastes_description),
            onClick = onTastesClick,
        ) {
            IconSticker(
                icon = MotifIcons.Interests,
                shape = StickerShape.COOKIE,
                color = MaterialTheme.colorScheme.primaryContainer,
            )
        }
        SettingsRow(
            title = stringResource(Res.string.settings_appearance),
            description = stringResource(Res.string.settings_appearance_description),
            onClick = onAppearanceClick,
        ) {
            IconSticker(
                icon = MotifIcons.Palette,
                shape = StickerShape.BURST,
                color = MaterialTheme.colorScheme.tertiaryContainer,
            )
        }
        SettingsRow(
            title = stringResource(Res.string.settings_ai_models),
            description = stringResource(Res.string.settings_ai_models_description),
            onClick = onAiModelsClick,
        ) {
            IconSticker(
                icon = MotifIcons.Model,
                shape = StickerShape.CLOVER,
                color = MaterialTheme.colorScheme.secondaryContainer,
            )
        }
    }
}
