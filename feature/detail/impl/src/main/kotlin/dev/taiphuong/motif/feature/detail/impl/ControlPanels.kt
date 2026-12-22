package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.GlassSurface
import dev.taiphuong.motif.domain.design.Recipe
import dev.taiphuong.motif.domain.design.TemplateManifest
import dev.taiphuong.motif.domain.design.TokenSpec
import dev.taiphuong.motif.domain.design.TokenValue
import dev.taiphuong.motif.domain.design.sharedTokens
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SetToken
import kotlin.math.roundToInt

private const val ANIMATION_MILLIS = 150

@Composable
internal fun ControlPanels(
    recipe: Recipe,
    manifest: TemplateManifest,
    openColor: String?,
    onOpenColorChange: (String?) -> Unit,
    onAction: (DetailAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val labels = remember(manifest) { tokenLabels.filterKeys { it in manifest.tokens } }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(PanelGap)) {
        TokenPanel.entries.forEach { panel ->
            val panelLabels = labels.filterValues { it.panel == panel }
            if (panelLabels.isNotEmpty()) {
                Panel(heading = stringResource(panel.heading)) {
                    panelLabels.forEach { (name, label) ->
                        ExpandingRow(isVisible = name != "pressDuration" || !recipe.hasSpringPress()) {
                            TokenRow(
                                name = name,
                                label = label,
                                value = recipe.tokens[name],
                                isOpen = name == openColor,
                                onOpenChange = { isOpen -> onOpenColorChange(name.takeIf { isOpen }) },
                                onValueChange = { onAction(SetToken(name, it)) },
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun Recipe.hasSpringPress(): Boolean = tokens["pressEase"] == TokenValue.Option("spring")

@Composable
private fun Panel(heading: String, content: @Composable ColumnScope.() -> Unit) {
    GlassSurface(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp)) {
            Text(
                text = heading,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp).semantics { heading() },
            )
            content()
        }
    }
}

@Composable
internal fun ExpandingRow(isVisible: Boolean, content: @Composable () -> Unit) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(tween(ANIMATION_MILLIS)) + expandVertically(tween(ANIMATION_MILLIS)),
        exit = fadeOut(tween(ANIMATION_MILLIS)) + shrinkVertically(tween(ANIMATION_MILLIS)),
    ) {
        content()
    }
}

@Composable
private fun TokenRow(
    name: String,
    label: TokenLabel,
    value: TokenValue?,
    isOpen: Boolean,
    onOpenChange: (Boolean) -> Unit,
    onValueChange: (TokenValue) -> Unit,
) {
    val spec = sharedTokens.getValue(name)
    val labelText = stringResource(label.label)
    when {
        value is TokenValue.Color -> ColorRow(
            label = labelText,
            hex = value.hex.uppercase(),
            isOpen = isOpen,
            onOpenChange = onOpenChange,
            onHexChange = { onValueChange(TokenValue.Color(it)) },
        )
        value is TokenValue.Number && spec is TokenSpec.Number && label.unit != null -> SliderRow(
            label = labelText,
            value = value.value,
            valueText = stringResource(label.unit, value.value),
            range = spec.min..spec.max,
            onValueChange = { onValueChange(TokenValue.Number(it)) },
        )
        value is TokenValue.Option && spec is TokenSpec.Option -> OptionRow(
            label = labelText,
            options = spec.options,
            selected = value.name,
            onSelect = { onValueChange(TokenValue.Option(it)) },
        )
    }
}

@Composable
internal fun SliderRow(
    label: String,
    value: Int,
    valueText: String,
    range: IntRange,
    onValueChange: (Int) -> Unit,
) {
    val sliderState = remember(range) {
        SliderState(value = value.toFloat(), trackRange = range.first.toFloat()..range.last.toFloat())
    }
    LaunchedEffect(sliderState, value) {
        if (sliderState.value.roundToInt() != value) sliderState.value = value.toFloat()
    }
    val description = "$label, $valueText"
    Column {
        Row(modifier = Modifier.clearAndSetSemantics { }) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            ValueText(valueText)
        }
        Slider(
            state = sliderState,
            onValueChange = { position ->
                val previous = sliderState.value.roundToInt()
                sliderState.value = position
                if (position.roundToInt() != previous) onValueChange(position.roundToInt())
            },
            colors = SliderDefaults.colors(
                inactiveTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
            ),
            modifier = Modifier.semantics {
                contentDescription = description
                stateDescription = valueText
            },
        )
    }
}

@Composable
internal fun ValueText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun OptionRow(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(end = 16.dp),
        )
        OptionButtons(
            options = options,
            selected = selected,
            label = { optionLabels.getValue(it) },
            onSelect = onSelect,
        )
    }
}
