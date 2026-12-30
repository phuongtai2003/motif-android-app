package dev.taiphuong.motif.core.designsystem.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role

@Composable
fun SettingsSwitchRow(
    title: String,
    description: String,
    isOn: Boolean,
    isEnabled: Boolean,
    onChange: (Boolean) -> Unit,
    sticker: @Composable () -> Unit,
) {
    val shape = MaterialTheme.shapes.extraLarge
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .toggleable(value = isOn, enabled = isEnabled, role = Role.Switch, onValueChange = onChange),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        SettingsRowContent(title, description, sticker) {
            Switch(checked = isOn, onCheckedChange = null, enabled = isEnabled)
        }
    }
}
