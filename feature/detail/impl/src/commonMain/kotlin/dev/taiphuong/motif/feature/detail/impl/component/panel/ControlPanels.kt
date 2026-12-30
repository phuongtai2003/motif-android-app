package dev.taiphuong.motif.feature.detail.impl.component.panel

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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.ChoiceButtons
import dev.taiphuong.motif.core.designsystem.slider.EdgeSafeSlider
import dev.taiphuong.motif.core.designsystem.withPhoneDigits
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.sharedTokens
import dev.taiphuong.motif.domain.design.model.usesToken
import dev.taiphuong.motif.feature.detail.impl.DetailIntent
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetPanelLocked
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetToken
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetTokenLocked
import dev.taiphuong.motif.feature.detail.impl.DetailUiState
import dev.taiphuong.motif.feature.detail.impl.Res
import dev.taiphuong.motif.feature.detail.impl.TokenLabel
import dev.taiphuong.motif.feature.detail.impl.TokenPanel
import dev.taiphuong.motif.feature.detail.impl.component.color.ColorRow
import dev.taiphuong.motif.feature.detail.impl.component.color.OpenColor
import dev.taiphuong.motif.feature.detail.impl.detail_lock
import dev.taiphuong.motif.feature.detail.impl.optionLabels
import dev.taiphuong.motif.feature.detail.impl.tokenLabels
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val RowGap = 8.dp
private val RoomForSliderTouch = 2.dp

@Composable
internal fun ControlPanels(
    state: DetailUiState,
    openColor: OpenColor?,
    onOpenColorChange: ((OpenColor?) -> OpenColor?) -> Unit,
    onIntent: (DetailIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val recipe = state.recipe ?: return
    val manifest = state.manifest ?: return
    val panels = remember(manifest) {
        tokenLabels.entries
            .filter { (name, _) -> name in manifest.tokens }
            .groupBy { (_, label) -> label.panel }
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(PanelGap)) {
        panels.forEach { (panel, tokens) ->
            Panel(
                heading = {
                    TokenPanelHeading(
                        panel = panel,
                        isLocked = state.isLocked(panel),
                        onLockedChange = { onIntent(SetPanelLocked(panel, it)) },
                    )
                },
            ) {
                tokens.forEach { (name, label) ->
                    val value = recipe.tokens[name]
                    ExpandingRow(isVisible = recipe.usesToken(name)) {
                        TokenRow(
                            name = name,
                            label = label,
                            value = value,
                            swatches = state.swatches,
                            openColor = openColor?.takeIf { it.token == name },
                            onOpenColorChange = onOpenColorChange,
                            onValueChange = { onIntent(SetToken(name, it)) },
                            lock = {
                                TokenLock(
                                    panel = panel,
                                    lockedPart = label.label,
                                    isLocked = name in state.lockedTokens,
                                    onLockedChange = { onIntent(SetTokenLocked(name, it)) },
                                )
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TokenPanelHeading(panel: TokenPanel, isLocked: Boolean, onLockedChange: (Boolean) -> Unit) {
    LineWithLock(lock = { TokenLock(panel, panel.heading, isLocked, onLockedChange) }) {
        PanelHeading(
            text = stringResource(panel.heading),
            sticker = panel.sticker,
            stickerColor = panel.containerColor(MaterialTheme.colorScheme),
        )
    }
}

@Composable
private fun TokenLock(
    panel: TokenPanel,
    lockedPart: StringResource,
    isLocked: Boolean,
    onLockedChange: (Boolean) -> Unit,
) {
    LockButton(
        name = stringResource(Res.string.detail_lock, stringResource(lockedPart)),
        isLocked = isLocked,
        onLockedChange = onLockedChange,
        containerColor = panel.containerColor(MaterialTheme.colorScheme),
        contentColor = panel.contentColor(MaterialTheme.colorScheme),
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
    openColor: OpenColor?,
    onOpenColorChange: ((OpenColor?) -> OpenColor?) -> Unit,
    onValueChange: (TokenValue) -> Unit,
    lock: @Composable () -> Unit,
) {
    val spec = sharedTokens.getValue(name)
    val labelText = stringResource(label.label)
    when {
        value is TokenValue.Color -> ColorRow(
            token = name,
            label = labelText,
            hex = value.hex.uppercase(),
            swatches = swatches,
            openColor = openColor,
            onOpenColorChange = onOpenColorChange,
            onHexChange = { onValueChange(TokenValue.Color(it)) },
            lock = lock,
        )

        value is TokenValue.Number && spec is TokenSpec.Number && label.unit != null -> SliderRow(
            label = labelText,
            value = value.value,
            valueText = stringResource(label.unit, value.value.withPhoneDigits()),
            range = spec.min..spec.max,
            onValueChange = { onValueChange(TokenValue.Number(it)) },
            lock = lock,
        )

        value is TokenValue.Option && spec is TokenSpec.Option -> OptionRow(
            label = labelText,
            options = spec.options,
            selected = value.name,
            onSelect = { onValueChange(TokenValue.Option(it)) },
            lock = lock,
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
    lock: @Composable () -> Unit = {},
) {
    val description = "$label, $valueText"
    Column(
        modifier = Modifier.padding(top = RowGap),
        verticalArrangement = Arrangement.spacedBy(RoomForSliderTouch),
    ) {
        LineWithLock(lock) {
            LabeledValue(label, valueText, Modifier.clearAndSetSemantics { })
        }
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
    lock: @Composable () -> Unit,
) {
    Column(modifier = Modifier.padding(top = RowGap)) {
        LineWithLock(lock) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
        }
        ChoiceButtons(
            labels = options.map { stringResource(optionLabels.getValue(it)) },
            selectedIndex = options.indexOf(selected),
            onSelect = { onSelect(options[it]) },
        )
    }
}
