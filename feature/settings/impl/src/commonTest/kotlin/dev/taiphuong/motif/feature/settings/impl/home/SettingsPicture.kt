package dev.taiphuong.motif.feature.settings.impl.home

import androidx.compose.runtime.Composable
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme

@Composable
internal fun SettingsPicture(darkTheme: Boolean) {
    MotifTheme(darkTheme = darkTheme) {
        SettingsContent(onTastesClick = {}, onAppearanceClick = {}, onAiModelsClick = {}, onBack = {})
    }
}
