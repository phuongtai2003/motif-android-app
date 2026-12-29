package dev.taiphuong.motif.feature.settings.impl.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.feature.settings.impl.Res
import dev.taiphuong.motif.feature.settings.impl.component.ContentMaxWidth
import dev.taiphuong.motif.feature.settings.impl.component.IconSticker
import dev.taiphuong.motif.feature.settings.impl.component.SettingsTopBar
import dev.taiphuong.motif.feature.settings.impl.settings_ai_models
import dev.taiphuong.motif.feature.settings.impl.settings_ai_models_description
import dev.taiphuong.motif.feature.settings.impl.settings_appearance
import dev.taiphuong.motif.feature.settings.impl.settings_appearance_description
import dev.taiphuong.motif.feature.settings.impl.settings_title
import org.jetbrains.compose.resources.stringResource

private val RowStickerSize = 40.dp

@Composable
internal fun SettingsContent(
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
private fun SettingsRows(onAppearanceClick: () -> Unit, onAiModelsClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsRow(
            title = stringResource(Res.string.settings_appearance),
            description = stringResource(Res.string.settings_appearance_description),
            onClick = onAppearanceClick,
        ) {
            IconSticker(
                icon = MotifIcons.Palette,
                shape = StickerShape.BURST,
                color = MaterialTheme.colorScheme.tertiaryContainer,
                modifier = Modifier.size(RowStickerSize),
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
                modifier = Modifier.size(RowStickerSize),
            )
        }
    }
}

@Composable
private fun SettingsRow(title: String, description: String, onClick: () -> Unit, sticker: @Composable () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().semantics { role = Role.Button },
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            sticker()
            TitleAndDescription(title, description)
        }
    }
}

@Composable
private fun TitleAndDescription(title: String, description: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleMediumEmphasized)
        Text(
            text = description,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
