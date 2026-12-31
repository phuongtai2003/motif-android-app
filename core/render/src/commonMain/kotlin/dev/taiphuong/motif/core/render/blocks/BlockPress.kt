package dev.taiphuong.motif.core.render.blocks

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.part

private const val PRESSED_SCALE = 0.93f

@Composable
internal fun Modifier.pressable(tokens: DesignTokens, onPress: () -> Unit = {}): Modifier {
    val interaction = remember { MutableInteractionSource() }
    return smallerWhilePressed(interaction, tokens)
        .clickable(interaction, indication = null, role = Role.Button, onClick = onPress)
}

@Composable
internal fun Modifier.toggled(
    tokens: DesignTokens,
    isOn: Boolean,
    role: Role,
    onToggle: (Boolean) -> Unit,
): Modifier {
    val interaction = remember { MutableInteractionSource() }
    return smallerWhilePressed(interaction, tokens)
        .toggleable(isOn, interaction, indication = null, role = role, onValueChange = onToggle)
}

@Composable
internal fun Modifier.picked(
    tokens: DesignTokens,
    isPicked: Boolean,
    role: Role,
    onPick: () -> Unit,
): Modifier {
    val interaction = remember { MutableInteractionSource() }
    return smallerWhilePressed(interaction, tokens)
        .selectable(isPicked, interaction, indication = null, role = role, onClick = onPick)
}

@Composable
private fun Modifier.smallerWhilePressed(interaction: InteractionSource, tokens: DesignTokens): Modifier {
    val isPressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) PRESSED_SCALE else 1f,
        animationSpec = tokens.press,
        label = "press",
    )
    return part("pressEase", "pressDuration").graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
