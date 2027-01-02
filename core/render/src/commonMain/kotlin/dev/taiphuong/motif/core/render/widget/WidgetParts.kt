package dev.taiphuong.motif.core.render.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.render.blocks.BlockText
import dev.taiphuong.motif.core.render.blocks.borderOfDesign
import dev.taiphuong.motif.core.render.blocks.reading.CaptionBlock
import dev.taiphuong.motif.core.render.blocks.reading.PictureBlock
import dev.taiphuong.motif.core.render.blocks.shape
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.widget.model.LiveTextName

internal const val ROOM_FOR_ROUNDING = 0.98f
private const val FILLED_VALUE_PART = 0.8f
private val SceneWidth = 300.dp

internal fun valueStyle(largestSize: Int): TextStyle = TextStyle(
    fontSize = largestSize.sp,
    lineHeight = 1.14.em,
    fontWeight = FontWeight.Bold,
    letterSpacing = (-1 / 45f).em,
)

internal fun boldStyle(largestSize: Int): TextStyle =
    TextStyle(fontSize = largestSize.sp, lineHeight = 1.14.em, fontWeight = FontWeight.Bold)

@Composable
internal fun Caption(design: WidgetDesign, look: BlockLook = design.lookOf(BlockKind.CAPTION)) {
    CaptionBlock(design.block(BlockKind.CAPTION), look, design.colors)
}

@Composable
internal fun Picture(design: WidgetDesign, size: Dp, modifier: Modifier = Modifier, live: LiveTextName? = null) {
    Box(modifier.size(size)) { PictureOfSize(design, width = size, height = size, live) }
}

@Composable
internal fun WidePicture(design: WidgetDesign, height: Dp) {
    if (design.lookOf(BlockKind.PICTURE) == BlockLook.PICTURE_SCENE) {
        Box(Modifier.fillMaxWidth().height(height)) { PictureOfSize(design, SceneWidth, height, live = null) }
    } else {
        Picture(design, height)
    }
}

@Composable
private fun PictureOfSize(design: WidgetDesign, width: Dp, height: Dp, live: LiveTextName?) {
    val look = design.lookOf(BlockKind.PICTURE)
    PictureBlock(design.block(BlockKind.PICTURE), look, width, height, design.tokens, design.colors, live)
}

@Composable
internal fun BigValue(design: WidgetDesign, widestValue: String, largestSize: Int, live: LiveTextName? = null) {
    val value = design.block(BlockKind.BIG_VALUE).value(0)
    val style = valueStyle(largestSize)
    when (design.lookOf(BlockKind.BIG_VALUE)) {
        BlockLook.BIG_VALUE_FILLED -> FilledValue(design, value, widestValue, style, live)
        BlockLook.BIG_VALUE_COLORED -> FittingLine(value, widestValue, style, design.colors.strong, "primary", live)
        else -> FittingLine(value, widestValue, style, design.colors.text, live = live)
    }
}

@Composable
private fun FilledValue(
    design: WidgetDesign,
    value: String,
    widestValue: String,
    style: TextStyle,
    live: LiveTextName?,
) {
    val shape = design.tokens.shape(largestRadius = design.tokens.radius)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .part("primary", "radius", "borderWidth")
            .background(design.colors.primary, shape)
            .borderOfDesign(design.tokens, design.colors.text, shape)
            .padding(horizontal = 10.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        val smallerStyle = style.copy(fontSize = style.fontSize * FILLED_VALUE_PART)
        FittingLine(value, widestValue, smallerStyle, design.colors.onPrimary, "primary", live, isCentered = true)
    }
}

@Composable
internal fun FittingLine(
    text: String,
    widestText: String,
    style: TextStyle,
    color: Color,
    colorToken: String = "text",
    live: LiveTextName? = null,
    isCentered: Boolean = false,
    number: Int = 0,
) {
    val widest = rememberOneLine(widestText, style)
    BoxWithConstraints {
        val scale = (constraints.maxWidth * ROOM_FOR_ROUNDING / widest.size.width).coerceAtMost(1f)
        val scaledStyle = style.copy(fontSize = style.fontSize * scale)
        BlockText(
            text = text,
            style = scaledStyle,
            color = color,
            modifier = Modifier.liveText(live, scaledStyle, color, isCentered = isCentered, number = number),
            colorToken = colorToken,
        )
    }
}

@Composable
internal fun rememberWidestLine(texts: List<String>, style: TextStyle): String {
    if (texts.size == 1) return texts.single()
    val measurer = rememberTextMeasurer(cacheSize = 0)
    val styleWithFont = LocalTextStyle.current.merge(style)
    return remember(measurer, texts, styleWithFont) {
        texts.maxBy { text -> measurer.measure(text, styleWithFont, softWrap = false, maxLines = 1).size.width }
    }
}

@Composable
internal fun rememberOneLine(text: String, style: TextStyle): TextLayoutResult {
    val measurer = rememberTextMeasurer(cacheSize = 0)
    val styleWithFont = LocalTextStyle.current.merge(style)
    return remember(measurer, text, styleWithFont) {
        measurer.measure(text, styleWithFont, softWrap = false, maxLines = 1)
    }
}
