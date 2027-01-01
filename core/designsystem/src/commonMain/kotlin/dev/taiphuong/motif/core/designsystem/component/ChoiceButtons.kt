package dev.taiphuong.motif.core.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.modifiers.TextAutoSizeLayoutScope
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import org.jetbrains.compose.resources.painterResource

private const val SELECTED_WEIGHT = 1.3f
private const val FONT_SIZE_STEP = 0.25f
private val SmallestLabel = 8.dp

@Composable
fun ChoiceButtons(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Row(
        modifier = modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        labels.forEachIndexed { index, label ->
            val isSelected = index == selectedIndex
            val weight by animateFloatAsState(
                targetValue = if (isSelected) SELECTED_WEIGHT else 1f,
                animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
            )
            ChoiceButton(
                label = label,
                isSelected = isSelected,
                enabled = enabled,
                shapes = connectedShapes(index, labels.lastIndex),
                onClick = { onSelect(index) },
                modifier = Modifier.weight(weight),
            )
        }
    }
}

@Composable
private fun ChoiceButton(
    label: String,
    isSelected: Boolean,
    enabled: Boolean,
    shapes: ToggleButtonShapes,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ToggleButton(
        checked = isSelected,
        onCheckedChange = { onClick() },
        modifier = modifier.semantics {
            role = Role.RadioButton
            selected = isSelected
        },
        enabled = enabled,
        icon = if (isSelected) {
            { CheckIcon() }
        } else {
            null
        },
        shapes = shapes,
        colors = ToggleButtonDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        contentPadding = PaddingValues(horizontal = 4.dp),
    ) {
        Text(
            text = label,
            autoSize = WholeLineAutoSize(
                minFontSize = with(LocalDensity.current) { SmallestLabel.toSp() },
                maxFontSize = MaterialTheme.typography.labelLarge.fontSize,
            ),
            softWrap = false,
            maxLines = 1,
        )
    }
}

@Composable
private fun CheckIcon() {
    Icon(painter = painterResource(MotifIcons.Check), contentDescription = null)
}

@Composable
private fun connectedShapes(index: Int, lastIndex: Int): ToggleButtonShapes = when (index) {
    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
    lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
}

private data class WholeLineAutoSize(
    private val minFontSize: TextUnit,
    private val maxFontSize: TextUnit,
) : TextAutoSize {
    override fun TextAutoSizeLayoutScope.getFontSize(constraints: Constraints, text: AnnotatedString): TextUnit {
        var fontSize = maxFontSize
        while (fontSize > minFontSize && performLayout(constraints, text, fontSize).hasVisualOverflow) {
            fontSize = maxOf(fontSize.value - FONT_SIZE_STEP, minFontSize.value).sp
        }
        return fontSize
    }
}
