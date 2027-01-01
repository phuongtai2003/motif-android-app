package dev.taiphuong.motif.feature.detail.impl.component

import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.FloatingActionButtonElevation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.feature.detail.impl.Res
import dev.taiphuong.motif.feature.detail.impl.detail_shuffle
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

internal val RoomForShuffleButton = 72.dp

@Composable
internal fun ShuffleButton(onClick: () -> Unit, enabled: Boolean = true) {
    val label = stringResource(Res.string.detail_shuffle)
    val colors = MaterialTheme.colorScheme
    ExtendedFloatingActionButton(
        text = { Text(label) },
        icon = { Icon(painterResource(MotifIcons.Shuffle), contentDescription = label) },
        onClick = { if (enabled) onClick() },
        modifier = if (enabled) Modifier else Modifier.semantics { disabled() },
        expanded = !isLowWindow(),
        containerColor = if (enabled) colors.primary else colors.surfaceContainerHighest,
        contentColor = if (enabled) colors.onPrimary else colors.onSurface.copy(alpha = WAITING_ALPHA),
        elevation = if (enabled) FloatingActionButtonDefaults.elevation() else flatElevation(),
    )
}

@Composable
private fun flatElevation(): FloatingActionButtonElevation = FloatingActionButtonDefaults.elevation(
    defaultElevation = 0.dp,
    pressedElevation = 0.dp,
    focusedElevation = 0.dp,
    hoveredElevation = 0.dp,
)
