package dev.taiphuong.motif.feature.settings.impl.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun SettingsPreview() {
    MotifTheme(darkTheme = false) {
        SettingsContent(onTastesClick = {}, onAppearanceClick = {}, onAiModelsClick = {}, onBack = {})
    }
}
