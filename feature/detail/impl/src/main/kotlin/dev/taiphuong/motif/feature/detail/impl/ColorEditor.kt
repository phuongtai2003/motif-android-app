package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.domain.design.isHexColor
import kotlin.math.roundToInt

@Composable
internal fun ColorRow(
    label: String,
    hex: String,
    isOpen: Boolean,
    onOpenChange: (Boolean) -> Unit,
    onHexChange: (String) -> Unit,
) {
    Column {
        Row(
            modifier = Modifier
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
                .heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(24.dp)
                    .background(hexToColor(hex), CircleShape)
                    .border(Dp.Hairline, MaterialTheme.colorScheme.outline, CircleShape),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 12.dp).weight(1f),
            )
            ValueText(hex)
            Chevron(isUp = isOpen)
        }
        ExpandingRow(isVisible = isOpen) {
            ColorEditor(hex = hex, onHexChange = onHexChange)
        }
    }
}

@Composable
private fun Chevron(isUp: Boolean) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(Modifier.padding(start = 12.dp).size(width = 12.dp, height = 6.dp).rotate(if (isUp) 180f else 0f)) {
        val tip = Offset(size.width / 2, size.height)
        drawLine(color, start = Offset.Zero, end = tip, strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
        drawLine(color, start = tip, end = Offset(size.width, 0f), strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
    }
}

@Composable
private fun ColorEditor(hex: String, onHexChange: (String) -> Unit) {
    var hsv by remember { mutableStateOf(hexToHsv(hex)) }
    var hexText by remember { mutableStateOf(hex) }
    val onHsvChange = { changed: Hsv ->
        hsv = changed
        hexText = hsvToHex(changed)
        onHexChange(hexText)
    }
    Column(modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)) {
        val hue = hsv.hue.roundToInt()
        SliderRow(
            label = stringResource(R.string.detail_hue),
            value = hue,
            valueText = stringResource(R.string.detail_unit_degrees, hue),
            range = 0..360,
            onValueChange = { onHsvChange(hsv.copy(hue = it.toFloat())) },
        )
        PercentRow(
            label = stringResource(R.string.detail_saturation),
            fraction = hsv.saturation,
            onFractionChange = { onHsvChange(hsv.copy(saturation = it)) },
        )
        PercentRow(
            label = stringResource(R.string.detail_brightness),
            fraction = hsv.brightness,
            onFractionChange = { onHsvChange(hsv.copy(brightness = it)) },
        )
        HexField(
            text = hexText,
            onTextChange = {
                hexText = it
                if (isHexColor(it)) {
                    hsv = hexToHsv(it)
                    onHexChange(it.uppercase())
                }
            },
        )
    }
}

@Composable
private fun PercentRow(label: String, fraction: Float, onFractionChange: (Float) -> Unit) {
    val percent = (fraction * 100).roundToInt()
    SliderRow(
        label = label,
        value = percent,
        valueText = stringResource(R.string.detail_unit_percent, percent),
        range = 0..100,
        onValueChange = { onFractionChange(it / 100f) },
    )
}

@Composable
private fun HexField(text: String, onTextChange: (String) -> Unit) {
    val isValid = isHexColor(text)
    val bringIntoView = remember { BringIntoViewRequester() }
    LaunchedEffect(isValid) {
        if (!isValid) bringIntoView.bringIntoView()
    }
    OutlinedTextField(
        value = text,
        onValueChange = onTextChange,
        label = { Text(text = stringResource(R.string.detail_hex)) },
        isError = !isValid,
        supportingText = { Text(text = if (isValid) "" else stringResource(R.string.detail_hex_error)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Characters,
            autoCorrectEnabled = false,
            keyboardType = KeyboardType.Ascii,
            imeAction = ImeAction.Done,
        ),
        modifier = Modifier.fillMaxWidth().bringIntoViewRequester(bringIntoView),
    )
}
