package dev.taiphuong.motif.feature.detail.impl.component.prompt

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
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.button.MainButton
import dev.taiphuong.motif.feature.detail.impl.Res
import dev.taiphuong.motif.feature.detail.impl.detail_copy
import dev.taiphuong.motif.feature.detail.impl.detail_include_screen_sizes
import dev.taiphuong.motif.feature.detail.impl.detail_more_copy_options
import dev.taiphuong.motif.feature.detail.impl.detail_prompt
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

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
internal fun PlainCopyButton(text: String, clipLabel: String) {
    MainButton(onClick = rememberCopy(text, clipLabel)) {
        Text(text = stringResource(Res.string.detail_copy))
    }
}

@Composable
private fun CopyPromptButton(prompt: String) {
    SplitButtonDefaults.LeadingButton(
        onClick = rememberCopy(prompt, clipLabel = stringResource(Res.string.detail_prompt)),
    ) {
        Text(text = stringResource(Res.string.detail_copy))
    }
}

@Composable
private fun rememberCopy(text: String, clipLabel: String): () -> Unit {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    return { scope.launch { clipboard.setClipEntry(plainTextClip(clipLabel, text)) } }
}

@Composable
private fun MoreOptionsButton(onClick: () -> Unit) {
    SplitButtonDefaults.TrailingButton(onClick = onClick) {
        Icon(
            painter = painterResource(MotifIcons.ArrowDown),
            contentDescription = stringResource(Res.string.detail_more_copy_options),
            modifier = Modifier.size(SplitButtonDefaults.TrailingIconSize),
        )
    }
}

@Composable
private fun ScreenSizesItem(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    CheckableDropdownMenuItem(
        checked = checked,
        onCheckedChange = onCheckedChange,
        text = { Text(text = stringResource(Res.string.detail_include_screen_sizes)) },
        shapes = MenuDefaults.itemShapes(),
        colors = MenuDefaults.selectableItemVibrantColors(),
        checkedLeadingIcon = { Icon(painter = painterResource(MotifIcons.Check), contentDescription = null) },
    )
}
