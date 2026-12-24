package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons

@Composable
internal fun ColorRow(
    label: String,
    hex: String,
    swatches: List<String>,
    isOpen: Boolean,
    onOpenChange: (Boolean) -> Unit,
    onHexChange: (String) -> Unit,
) {
    val heading = remember { BringIntoViewRequester() }
    Column {
        Row(
            modifier = Modifier
                .bringIntoViewRequester(heading)
                .fillMaxWidth()
                .clickable(role = Role.Button) { onOpenChange(!isOpen) }
                .semantics {
                    if (isOpen) {
                        collapse {
                            onOpenChange(false)
                            true
                        }
                    } else {
                        expand {
                            onOpenChange(true)
                            true
                        }
                    }
                }
                .heightIn(min = 48.dp)
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(32.dp)
                    .background(hexToColor(hex), CircleShape)
                    .border(Dp.Hairline, MaterialTheme.colorScheme.outline, CircleShape),
            )
            LabeledValue(label, hex, Modifier.weight(1f))
            OpenArrow(isOpen)
        }
        ExpandingRow(isVisible = isOpen) {
            KeepInViewWhileOpening(heading)
            ColorPicker(hex = hex, swatches = swatches, onHexChange = onHexChange)
        }
    }
}

@Composable
private fun AnimatedVisibilityScope.KeepInViewWhileOpening(heading: BringIntoViewRequester) {
    LaunchedEffect(transition.targetState) {
        while (isOpening()) {
            withFrameNanos { }
            heading.bringIntoView()
        }
    }
}

private fun AnimatedVisibilityScope.isOpening(): Boolean =
    transition.targetState == EnterExitState.Visible && transition.currentState != EnterExitState.Visible

@Composable
private fun OpenArrow(isOpen: Boolean) {
    val rotation by animateFloatAsState(
        targetValue = if (isOpen) 180f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
    )
    Icon(
        painter = painterResource(MotifIcons.ArrowDown),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.graphicsLayer { rotationZ = rotation },
    )
}
