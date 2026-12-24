package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.ChoiceButtons
import dev.taiphuong.motif.domain.design.Recipe
import dev.taiphuong.motif.domain.design.TemplateManifest
import dev.taiphuong.motif.domain.design.TokenSpec
import dev.taiphuong.motif.domain.design.TokenValue
import dev.taiphuong.motif.domain.design.sharedTokens
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SetToken

private val RowGap = 8.dp

@Composable
internal fun ControlPanels(
    recipe: Recipe,
    manifest: TemplateManifest,
    swatches: List<String>,
    openColor: String?,
    onOpenColorChange: (String?) -> Unit,
    onAction: (DetailAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val panels = remember(manifest) {
        tokenLabels.entries
            .filter { (name, _) -> name in manifest.tokens }
            .groupBy { (_, label) -> label.panel }
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(PanelGap)) {
        panels.forEach { (panel, tokens) ->
            Panel(heading = { TokenPanelHeading(panel) }) {
                tokens.forEach { (name, label) ->
                    val value = recipe.tokens[name]
                    ExpandingRow(isVisible = name != "pressDuration" || !recipe.hasSpringPress()) {
                        TokenRow(
                            name = name,
                            label = label,
                            value = value,
                            swatches = swatches,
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

private fun Recipe.hasSpringPress(): Boolean = tokens["pressEase"] == TokenValue.Option("spring")

@Composable
private fun TokenPanelHeading(panel: TokenPanel) {
    PanelHeading(
        text = stringResource(panel.heading),
        sticker = panel.sticker,
        stickerColor = panel.containerColor(MaterialTheme.colorScheme),
    )
}

@Composable
internal fun ExpandingRow(isVisible: Boolean, content: @Composable AnimatedVisibilityScope.() -> Unit) {
    val sizeMotion = MaterialTheme.motionScheme.fastSpatialSpec<IntSize>()
    val opacityMotion = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(opacityMotion) + expandVertically(sizeMotion),
        exit = fadeOut(opacityMotion) + shrinkVertically(sizeMotion),
    ) {
        content()
    }
}

@Composable
private fun TokenRow(
    name: String,
    label: TokenLabel,
    value: TokenValue?,
    swatches: List<String>,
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
            swatches = swatches,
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
    trackColors: List<Color>? = null,
) {
    val description = "$label, $valueText"
    Column(modifier = Modifier.padding(top = RowGap)) {
        LabeledValue(label, valueText, Modifier.clearAndSetSemantics { })
        EdgeSafeSlider(
            value = value,
            range = range,
            onValueChange = onValueChange,
            modifier = Modifier.semantics {
                contentDescription = description
                stateDescription = valueText
            },
            trackColors = trackColors,
        )
    }
}

@Composable
private fun OptionRow(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    Column(modifier = Modifier.padding(top = RowGap)) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        ChoiceButtons(
            labels = options.map { stringResource(optionLabels.getValue(it)) },
            selectedIndex = options.indexOf(selected),
            onSelect = { onSelect(options[it]) },
        )
    }
}
