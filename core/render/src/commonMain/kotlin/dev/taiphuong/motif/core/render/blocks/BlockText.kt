package dev.taiphuong.motif.core.render.blocks

import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.EmojiFont
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.CountLines

private const val MEASURED_TEXTS = 200
private const val ROOM_FOR_ROUNDING = 0.99f
private const val EMOJI_LINE_HEIGHT = 1.2f

internal object BlockTextStyle {
    val Heading = TextStyle(
        fontSize = 30.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
    )
    val Body = TextStyle(fontSize = 16.sp, lineHeight = 24.sp)
    val Small = TextStyle(fontSize = 13.sp, lineHeight = 18.sp)
    val SmallBold = Small.copy(fontWeight = FontWeight.Bold)
    val RowTitle = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold)
    val Cell = TextStyle(fontSize = 14.sp, lineHeight = 20.sp)
    val Button = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold)
    val Subheading = TextStyle(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold)
}

internal fun TextStyle.withFontOf(tokens: DesignTokens): TextStyle =
    copy(fontFamily = tokens.font, letterSpacing = 0.sp)

@Composable
internal fun BlockText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    mostLines: Int = 1,
    align: TextAlign = TextAlign.Start,
    colorToken: String = "text",
) {
    Text(
        text = text,
        modifier = modifier
            .part(colorToken, "font")
            .wrapContentHeight(unbounded = true),
        color = color,
        textAlign = align,
        overflow = TextOverflow.Ellipsis,
        maxLines = mostLines,
        style = LocalTextStyle.current.merge(style),
    )
}

@Composable
internal fun Emoji(emoji: String, size: TextUnit, modifier: Modifier = Modifier, color: Color = Color.Unspecified) {
    Text(
        text = emoji,
        modifier = modifier.wrapContentHeight(unbounded = true),
        color = color,
        fontSize = size,
        fontFamily = if (emoji.any(Char::isLetterOrDigit)) null else EmojiFont,
        lineHeight = size * EMOJI_LINE_HEIGHT,
        maxLines = 1,
    )
}

@Composable
internal fun rememberCountLines(): CountLines {
    val measurer = rememberTextMeasurer(MEASURED_TEXTS)
    val textStyle = LocalTextStyle.current
    return remember(measurer, textStyle) {
        CountLines { text, size, width, isBold ->
            measurer.measure(
                text = text,
                style = textStyle.copy(
                    fontSize = size.sp,
                    lineHeight = TextUnit.Unspecified,
                    fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
                ),
                constraints = Constraints(maxWidth = (width * ROOM_FOR_ROUNDING).toInt().coerceAtLeast(1)),
                density = Density(density = 1f, fontScale = 1f),
            ).lineCount
        }
    }
}
