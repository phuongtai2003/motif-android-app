package dev.taiphuong.motif.feature.detail.impl

import android.content.ClipData
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CheckableDropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.res.stringResource
import dev.taiphuong.motif.core.designsystem.MotifIcons
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun CopyButton(
    prompt: String,
    includeScreenSizes: Boolean,
    onIncludeScreenSizesChange: (Boolean) -> Unit,
) {
    var isMenuOpen by remember { mutableStateOf(false) }
    Box {
        SplitButtonLayout(
            leadingButton = { CopyPromptButton(prompt) },
            trailingButton = { MoreOptionsButton(onClick = { isMenuOpen = true }) },
        )
        DropdownMenu(
            expanded = isMenuOpen,
            onDismissRequest = { isMenuOpen = false },
            shape = MenuDefaults.standaloneGroupShape,
            containerColor = MenuDefaults.groupVibrantContainerColor,
        ) {
            ScreenSizesItem(checked = includeScreenSizes, onCheckedChange = onIncludeScreenSizesChange)
        }
    }
}

@Composable
private fun CopyPromptButton(prompt: String) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val clipLabel = stringResource(R.string.detail_prompt)
    SplitButtonDefaults.LeadingButton(
        onClick = {
            scope.launch { clipboard.setClipEntry(ClipData.newPlainText(clipLabel, prompt).toClipEntry()) }
        },
    ) {
        Text(text = stringResource(R.string.detail_copy))
    }
}

@Composable
private fun MoreOptionsButton(onClick: () -> Unit) {
    SplitButtonDefaults.TrailingButton(onClick = onClick) {
        Icon(
            painter = painterResource(MotifIcons.ArrowDown),
            contentDescription = stringResource(R.string.detail_more_copy_options),
            modifier = Modifier.size(SplitButtonDefaults.TrailingIconSize),
        )
    }
}

@Composable
private fun ScreenSizesItem(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    CheckableDropdownMenuItem(
        checked = checked,
        onCheckedChange = onCheckedChange,
        text = { Text(text = stringResource(R.string.detail_include_screen_sizes)) },
        shapes = MenuDefaults.itemShapes(),
        colors = MenuDefaults.selectableItemVibrantColors(),
        checkedLeadingIcon = { Icon(painter = painterResource(MotifIcons.Check), contentDescription = null) },
    )
}
