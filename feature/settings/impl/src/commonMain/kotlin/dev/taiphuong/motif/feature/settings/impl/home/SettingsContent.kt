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
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.button.QuietButton
import dev.taiphuong.motif.core.designsystem.component.IconSticker
import dev.taiphuong.motif.core.designsystem.component.MessageHost
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.core.designsystem.settings.SettingsRow
import dev.taiphuong.motif.core.designsystem.settings.SettingsSwitchRow
import dev.taiphuong.motif.core.designsystem.settings.SettingsTopBar
import dev.taiphuong.motif.core.designsystem.withPhoneDigits
import dev.taiphuong.motif.domain.taste.rule.DESIGNS_IN_A_PAGE
import dev.taiphuong.motif.feature.settings.impl.Res
import dev.taiphuong.motif.feature.settings.impl.component.ContentMaxWidth
import dev.taiphuong.motif.feature.settings.impl.component.canOpenPhoneSettings
import dev.taiphuong.motif.feature.settings.impl.settings_ai_models
import dev.taiphuong.motif.feature.settings.impl.settings_ai_models_description
import dev.taiphuong.motif.feature.settings.impl.settings_appearance
import dev.taiphuong.motif.feature.settings.impl.settings_appearance_description
import dev.taiphuong.motif.feature.settings.impl.settings_nightly
import dev.taiphuong.motif.feature.settings.impl.settings_nightly_description
import dev.taiphuong.motif.feature.settings.impl.settings_nightly_hint
import dev.taiphuong.motif.feature.settings.impl.settings_nightly_needs_model
import dev.taiphuong.motif.feature.settings.impl.settings_nightly_open_phone_settings
import dev.taiphuong.motif.feature.settings.impl.settings_tastes
import dev.taiphuong.motif.feature.settings.impl.settings_tastes_description
import dev.taiphuong.motif.feature.settings.impl.settings_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SettingsContent(
    state: SettingsUiState,
    snackbarHostState: SnackbarHostState,
    onIntent: (SettingsIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            SettingsTopBar(stringResource(Res.string.settings_title)) { onIntent(SettingsIntent.GoBack) }
        },
        snackbarHost = { MessageHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { contentPadding ->
        SettingsRows(
            nightlySwitch = state.nightlySwitch,
            onIntent = onIntent,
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
    nightlySwitch: NightlySwitch?,
    onIntent: (SettingsIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsRow(
            title = stringResource(Res.string.settings_tastes),
            description = stringResource(Res.string.settings_tastes_description),
            onClick = { onIntent(SettingsIntent.OpenTastes) },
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
            onClick = { onIntent(SettingsIntent.OpenAppearance) },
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
            onClick = { onIntent(SettingsIntent.OpenAiModels) },
        ) {
            IconSticker(
                icon = MotifIcons.Model,
                shape = StickerShape.CLOVER,
                color = MaterialTheme.colorScheme.secondaryContainer,
            )
        }
        if (nightlySwitch != null) {
            NightlyRow(nightlySwitch) { onIntent(SettingsIntent.TurnNightlyDesigns(it)) }
            if (nightlySwitch.isOn && canOpenPhoneSettings) {
                NightlyHint { onIntent(SettingsIntent.OpenPhoneSettings) }
            }
        }
    }
}

@Composable
private fun NightlyRow(nightlySwitch: NightlySwitch, onChange: (Boolean) -> Unit) {
    SettingsSwitchRow(
        title = stringResource(Res.string.settings_nightly),
        description = if (nightlySwitch.hasModel) {
            stringResource(Res.string.settings_nightly_description, DESIGNS_IN_A_PAGE.withPhoneDigits())
        } else {
            stringResource(Res.string.settings_nightly_needs_model)
        },
        isOn = nightlySwitch.isOn,
        isEnabled = nightlySwitch.hasModel,
        onChange = onChange,
    ) {
        IconSticker(
            icon = MotifIcons.Bedtime,
            shape = StickerShape.COOKIE,
            color = MaterialTheme.colorScheme.primaryContainer,
        )
    }
}

@Composable
private fun NightlyHint(onOpenPhoneSettings: () -> Unit) {
    Column(modifier = Modifier.padding(start = 4.dp)) {
        Text(
            text = stringResource(Res.string.settings_nightly_hint),
            modifier = Modifier.padding(start = 12.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        QuietButton(onClick = onOpenPhoneSettings) {
            Text(stringResource(Res.string.settings_nightly_open_phone_settings))
        }
    }
}
