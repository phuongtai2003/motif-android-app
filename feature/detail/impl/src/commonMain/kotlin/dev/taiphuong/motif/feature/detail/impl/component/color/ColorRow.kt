package dev.taiphuong.motif.feature.detail.impl.component.color

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.render.hexToColor
import dev.taiphuong.motif.feature.detail.impl.component.panel.ExpandingRow
import dev.taiphuong.motif.feature.detail.impl.component.panel.LineWithLock
import dev.taiphuong.motif.feature.detail.impl.component.panel.ValuePill
import org.jetbrains.compose.resources.painterResource

private val ColorRowGap = 8.dp

@Composable
internal fun ColorRow(
    token: String,
    label: String,
    hex: String,
    swatches: List<String>,
    openColor: OpenColor?,
    onOpenColorChange: ((OpenColor?) -> OpenColor?) -> Unit,
    onHexChange: (String) -> Unit,
    lock: @Composable () -> Unit,
) {
    val heading = remember { BringIntoViewRequester() }
    val isOpen = openColor != null
    val onOpenChange = { opens: Boolean -> onOpenColorChange { if (opens) OpenColor(token, hex) else null } }
    Column {
        LineWithLock(lock) {
            ColorSummary(label, hex, isOpen, onOpenChange, Modifier.bringIntoViewRequester(heading))
        }
        ExpandingRow(isVisible = isOpen) {
            KeepInViewWhileOpening(heading)
            ColorPicker(
                hex = hex,
                openColor = openColor ?: OpenColor(token, hex),
                swatches = swatches,
                onOpenColorChange = { change ->
                    onOpenColorChange { current -> if (current?.token == token) change(current) else current }
                },
                onHexChange = onHexChange,
            )
        }
    }
}

@Composable
private fun ColorSummary(
    label: String,
    hex: String,
    isOpen: Boolean,
    onOpenChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button) { onOpenChange(!isOpen) }
            .openStateSemantics(isOpen, onOpenChange)
            .heightIn(min = 48.dp)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(ColorRowGap),
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        ColorLabel(label, hex, Modifier.weight(1f))
        Row(
            horizontalArrangement = Arrangement.spacedBy(ColorRowGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ValuePill(hex)
            OpenArrow(isOpen)
        }
    }
}

@Composable
private fun ColorLabel(label: String, hex: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(ColorRowGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(32.dp)
                .background(hexToColor(hex), CircleShape)
                .border(Dp.Hairline, MaterialTheme.colorScheme.outline, CircleShape),
        )
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun Modifier.openStateSemantics(isOpen: Boolean, onOpenChange: (Boolean) -> Unit): Modifier = semantics {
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
