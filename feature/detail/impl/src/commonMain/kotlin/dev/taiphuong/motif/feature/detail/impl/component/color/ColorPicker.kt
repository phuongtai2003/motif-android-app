package dev.taiphuong.motif.feature.detail.impl.component.color

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.SwatchButton
import dev.taiphuong.motif.core.designsystem.withPhoneDigits
import dev.taiphuong.motif.core.render.hexToColor
import dev.taiphuong.motif.domain.design.model.isHexColor
import dev.taiphuong.motif.domain.design.rule.colorName
import dev.taiphuong.motif.feature.detail.impl.Res
import dev.taiphuong.motif.feature.detail.impl.component.isKeyboardOpen
import dev.taiphuong.motif.feature.detail.impl.component.isKeyboardOpenInLowWindow
import dev.taiphuong.motif.feature.detail.impl.component.panel.SliderRow
import dev.taiphuong.motif.feature.detail.impl.detail_brightness
import dev.taiphuong.motif.feature.detail.impl.detail_hex
import dev.taiphuong.motif.feature.detail.impl.detail_hex_error
import dev.taiphuong.motif.feature.detail.impl.detail_hue
import dev.taiphuong.motif.feature.detail.impl.detail_saturation
import dev.taiphuong.motif.feature.detail.impl.detail_swatch
import dev.taiphuong.motif.feature.detail.impl.detail_swatches
import dev.taiphuong.motif.feature.detail.impl.detail_unit_degrees
import dev.taiphuong.motif.feature.detail.impl.detail_unit_percent
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource

private val PreviewSize = 56.dp
private val SpaceAboveFieldOutline = 8.dp

@Composable
internal fun ColorPicker(
    hex: String,
    openColor: OpenColor,
    swatches: List<String>,
    onOpenColorChange: ((OpenColor) -> OpenColor) -> Unit,
    onHexChange: (String) -> Unit,
) {
    LaunchedEffect(hex) {
        onOpenColorChange { current ->
            if (hsvToHex(current.hsv) == hex) current else OpenColor(current.token, hex)
        }
    }
    val onHsvChange = { changed: Hsv ->
        val changedHex = hsvToHex(changed)
        onOpenColorChange { it.copy(hsv = changed, hexText = changedHex) }
        onHexChange(changedHex)
    }
    val onHexTextChange = { changed: String ->
        if (isHexColor(changed)) {
            onOpenColorChange { OpenColor(it.token, changed) }
            onHexChange(changed.uppercase())
        } else {
            onOpenColorChange { it.copy(hexText = changed) }
        }
    }
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ColorPreview(color = hexToColor(hex), modifier = Modifier.padding(top = SpaceAboveFieldOutline))
            HexField(
                text = openColor.hexText,
                onTextChange = onHexTextChange,
                modifier = Modifier.weight(1f),
            )
        }
        ColorSliders(hsv = openColor.hsv, onHsvChange = onHsvChange)
        Swatches(swatches = swatches, openHex = hex, onSwatchClick = onHexTextChange)
    }
}

@Composable
private fun ColorPreview(color: Color, modifier: Modifier = Modifier) {
    val shape = MaterialTheme.shapes.large
    Box(
        modifier
            .size(PreviewSize)
            .background(color, shape)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape),
    )
}

@Composable
private fun ColorSliders(hsv: Hsv, onHsvChange: (Hsv) -> Unit) {
    val hue = hsv.hue.roundToInt()
    SliderRow(
        label = stringResource(Res.string.detail_hue),
        value = hue,
        valueText = stringResource(Res.string.detail_unit_degrees, hue.withPhoneDigits()),
        range = 0..360,
        onValueChange = { onHsvChange(hsv.copy(hue = it.toFloat())) },
        trackColors = hueTrack(),
    )
    PercentRow(
        label = stringResource(Res.string.detail_saturation),
        fraction = hsv.saturation,
        trackColors = saturationTrack(hsv),
        onFractionChange = { onHsvChange(hsv.copy(saturation = it)) },
    )
    PercentRow(
        label = stringResource(Res.string.detail_brightness),
        fraction = hsv.brightness,
        trackColors = brightnessTrack(hsv),
        onFractionChange = { onHsvChange(hsv.copy(brightness = it)) },
    )
}

@Composable
private fun PercentRow(
    label: String,
    fraction: Float,
    trackColors: List<Color>,
    onFractionChange: (Float) -> Unit,
) {
    val percent = (fraction * 100).roundToInt()
    SliderRow(
        label = label,
        value = percent,
        valueText = stringResource(Res.string.detail_unit_percent, percent.withPhoneDigits()),
        range = 0..100,
        onValueChange = { onFractionChange(it / 100f) },
        trackColors = trackColors,
    )
}

@Composable
private fun Swatches(swatches: List<String>, openHex: String, onSwatchClick: (String) -> Unit) {
    Text(
        text = stringResource(Res.string.detail_swatches),
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.padding(top = 8.dp),
    )
    FlowRow(modifier = Modifier.selectableGroup()) {
        swatches.forEach { swatch ->
            SwatchButton(
                color = hexToColor(swatch),
                isSelected = swatch == openHex,
                description = stringResource(Res.string.detail_swatch, colorName(swatch), swatch),
                onClick = { onSwatchClick(swatch) },
            )
        }
    }
}

@Composable
private fun HexField(text: String, onTextChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val isValid = isHexColor(text)
    val bringIntoView = remember { BringIntoViewRequester() }
    LaunchedEffect(isValid) {
        if (!isValid) bringIntoView.bringIntoView()
    }
    val isKeyboardOpen = isKeyboardOpen()
    val belongsAtTop = isKeyboardOpenInLowWindow()
    val windowHeight = LocalWindowInfo.current.containerSize.height
    LaunchedEffect(isKeyboardOpen, belongsAtTop) {
        when {
            belongsAtTop -> bringIntoView.bringToTop(windowHeight)
            isKeyboardOpen -> bringIntoView.bringIntoView()
        }
    }
    OutlinedTextField(
        value = text,
        onValueChange = onTextChange,
        label = { Text(text = stringResource(Res.string.detail_hex)) },
        isError = !isValid,
        supportingText = { Text(text = if (isValid) "" else stringResource(Res.string.detail_hex_error)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Characters,
            autoCorrectEnabled = false,
            keyboardType = KeyboardType.Ascii,
            imeAction = ImeAction.Done,
        ),
        modifier = modifier.bringIntoViewRequester(bringIntoView),
    )
}

private suspend fun BringIntoViewRequester.bringToTop(windowHeight: Int) {
    bringIntoView()
    val areaTallerThanPanels = Rect(Offset.Zero, Size(width = 1f, height = windowHeight.toFloat()))
    bringIntoView(areaTallerThanPanels)
}
