package dev.taiphuong.motif.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

private const val OFF_ALPHA = 0.38f
private val ToggleSize = 40.dp

@Composable
fun StickerToggleButton(
    isOn: Boolean,
    onChange: (Boolean) -> Unit,
    icon: DrawableResource,
    iconWhenOn: DrawableResource,
    name: String,
    stateName: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    contentColorWhenOff: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    val cookieFraction by animateFloatAsState(
        targetValue = if (isOn) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
    )
    val stickerColor by animateColorAsState(
        targetValue = if (isOn) containerColor else containerColor.copy(alpha = 0f),
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
    )
    Surface(
        checked = isOn,
        onCheckedChange = onChange,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(ToggleSize)
            .alpha(if (enabled) 1f else OFF_ALPHA)
            .semantics {
                role = Role.Switch
                contentDescription = name
                stateDescription = stateName
            },
        enabled = enabled,
        shape = circleToCookieShape(cookieFraction),
        color = stickerColor,
        contentColor = if (isOn) contentColor else contentColorWhenOff,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(painter = painterResource(if (isOn) iconWhenOn else icon), contentDescription = null)
        }
    }
}
