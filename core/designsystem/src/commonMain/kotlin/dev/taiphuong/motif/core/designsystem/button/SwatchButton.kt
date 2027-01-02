package dev.taiphuong.motif.core.designsystem.button

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.component.circleToCookieShape
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

private val SwatchSize = 40.dp
private const val LUMINANCE_WITH_EQUAL_CONTRAST_TO_BLACK_AND_WHITE = 0.179f

@Composable
fun SwatchButton(
    color: Color,
    isSelected: Boolean,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    unselectedIcon: DrawableResource? = null,
) {
    val icon = if (isSelected) MotifIcons.Check else unselectedIcon
    val cookieFraction by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
    )
    Surface(
        selected = isSelected,
        onClick = onClick,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(SwatchSize)
            .semantics {
                role = Role.RadioButton
                contentDescription = description
            },
        shape = circleToCookieShape(cookieFraction),
        color = color,
        contentColor = blackOrWhiteOn(color),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        if (icon != null) SwatchIcon(icon)
    }
}

@Composable
private fun SwatchIcon(icon: DrawableResource) {
    Box(contentAlignment = Alignment.Center) {
        Icon(painter = painterResource(icon), contentDescription = null)
    }
}

private fun blackOrWhiteOn(color: Color): Color =
    if (color.luminance() > LUMINANCE_WITH_EQUAL_CONTRAST_TO_BLACK_AND_WHITE) Color.Black else Color.White
