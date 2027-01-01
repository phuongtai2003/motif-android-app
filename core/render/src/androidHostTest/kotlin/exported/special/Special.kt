package exported.special

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFFFFF4EC)
private val PanelColor = Color(0x73FFFFFF)
private val TextColor = Color(0xFF2B1712)
private val QuietText = Color(0xFF65514B)
private val Accent = Color(0xFFF2A541)
private val AccentCircle = Color(0xFFF6B974)
private val PrimaryCircle = Color(0xFFDA755E)
private val Corners = RoundedCornerShape(30.dp)
private val TagCorners = RoundedCornerShape(16.dp)

@Composable
fun CashX(modifier: Modifier = Modifier) {
    CompositionLocalProvider(
        LocalTextStyle provides TextStyle(
            fontFamily = FontFamily.SansSerif,
            letterSpacing = 0.sp,
            lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
        ),
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(Background)
                .verticalScroll(rememberScrollState())
                .wrapContentWidth()
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .padding(24.dp),
        ) {
            Title("\"Cash\" & \${x} \\ 🚀")
            Spacer(Modifier.weight(1f))
            Column(Modifier.padding(top = 17.dp), verticalArrangement = Arrangement.spacedBy(33.dp)) {
                Picture("👩‍🚀", size = 200.dp)
                BigValue("\$4.50", "for \$name by \"Ann\"", size = 68.sp, isCentered = true)
                Panel(accentCircle = 61.dp, primaryCircle = 48.dp) {
                    Tags("C:\\temp", "\"\"\"", "\$\$", "'a'")
                }
            }
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun Panel(accentCircle: Dp = 0.dp, primaryCircle: Dp = 0.dp, content: @Composable ColumnScope.() -> Unit) {
    Box {
        Box(Modifier.matchParentSize().widerThanPanel()) {
            Circle(AccentCircle, accentCircle, Alignment.TopEnd)
            Circle(PrimaryCircle, primaryCircle, Alignment.BottomStart)
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PanelColor, Corners)
                .border(3.dp, TextColor, Corners)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

private fun Modifier.widerThanPanel() = layout { measurable, panel ->
    val left = 24.dp.roundToPx()
    val top = 12.dp.roundToPx()
    val circles = measurable.measure(Constraints.fixed(panel.maxWidth + 2 * left, panel.maxHeight + 2 * top))
    layout(panel.maxWidth, panel.maxHeight) { circles.place(-left, -top) }
}

@Composable
private fun Circle(color: Color, size: Dp, corner: Alignment) {
    Box(
        Modifier
            .fillMaxSize()
            .wrapContentSize(corner, unbounded = true)
            .size(size)
            .background(color, CircleShape),
    )
}

@Composable
private fun Title(text: String) {
    Text(
        text = text,
        color = TextColor,
        fontSize = 30.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
        lineHeight = 36.sp,
        overflow = TextOverflow.Ellipsis,
        maxLines = 3,
    )
}

@Composable
private fun Picture(emoji: String, size: Dp) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(size)
                .background(Accent, CircleShape)
                .border(3.dp, TextColor, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(emoji, fontSize = (size.value * 0.5f).sp, lineHeight = (size.value * 0.6f).sp, maxLines = 1)
        }
    }
}

@Composable
private fun BigValue(value: String, caption: String, size: TextUnit, isCentered: Boolean = false) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isCentered) Alignment.CenterHorizontally else Alignment.Start,
    ) {
        Text(
            text = value,
            color = TextColor,
            fontSize = size,
            fontWeight = FontWeight.Bold,
            letterSpacing = size * -0.022f,
            lineHeight = size * 1.18f,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
        if (caption.isNotEmpty()) {
            Text(
                text = caption,
                modifier = Modifier.padding(top = 4.dp),
                color = QuietText,
                fontSize = 13.sp,
                textAlign = if (isCentered) TextAlign.Center else TextAlign.Start,
                lineHeight = 18.sp,
                overflow = TextOverflow.Ellipsis,
                maxLines = 2,
            )
        }
    }
}

@Composable
private fun Tags(vararg words: String) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        words.forEach { word ->
            Text(
                text = word,
                modifier = Modifier
                    .border(3.dp, TextColor, TagCorners)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                color = TextColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 18.sp,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
        }
    }
}

@Preview(widthDp = 360, heightDp = 740)
@Composable
private fun CashXPreview() {
    CashX()
}
