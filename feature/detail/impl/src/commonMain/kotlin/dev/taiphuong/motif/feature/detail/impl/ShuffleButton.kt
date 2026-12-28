package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

internal val RoomForShuffleButton = 72.dp

@Composable
internal fun ShuffleButton(onClick: () -> Unit) {
    val label = stringResource(Res.string.detail_shuffle)
    ExtendedFloatingActionButton(
        text = { Text(label) },
        icon = { Icon(painterResource(MotifIcons.Shuffle), contentDescription = label) },
        onClick = onClick,
        expanded = !isLowWindow(),
        containerColor = MaterialTheme.colorScheme.primary,
    )
}
