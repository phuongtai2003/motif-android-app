package dev.taiphuong.motif.feature.widget.impl.component

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.DisplayOnly
import dev.taiphuong.motif.domain.design.widget.WidgetSize
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import kotlin.math.roundToInt

private val WidgetCornerShape = RoundedCornerShape(26.dp)

@Composable
internal fun WideWidgetCard(modifier: Modifier = Modifier, page: @Composable (WidgetArea, Modifier) -> Unit) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val width = maxWidth.value.roundToInt().coerceAtLeast(1)
        val height = (width * WidgetSize.WIDE.height / WidgetSize.WIDE.width).coerceAtLeast(1)
        DisplayOnly { page(WidgetArea(width, height), Modifier.clip(WidgetCornerShape)) }
    }
}
