package exported.water

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val Background = Color(0xFFEAF2F8)
private val PanelColor = Color(0xFFFFFFFF)
private val TextColor = Color(0xFF10222F)
private val QuietText = Color(0xFF4A5A66)
private val Primary = Color(0xFF1F6FB2)
private val OnPrimary = Color(0xFFF5F5F5)
private val Accent = Color(0xFF3BB7B0)
private val OnAccent = Color(0xFF111111)
private val EmptyStar = Color(0xFFCBD5DC)
private val Corners = RoundedCornerShape(32.dp)
private val TagCorners = RoundedCornerShape(16.dp)
private val ButtonCorners = RoundedCornerShape(29.dp)
private val PressMotion = spring<Float>(dampingRatio = 0.45f, stiffness = 500f)
private val QuietTextOnPanel = Color(0xFF4F5D68)

@Composable
fun HighWater(modifier: Modifier = Modifier) {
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
            Caption("Harbor of Elie, today")
            Spacer(Modifier.weight(1f))
            Column(Modifier.padding(vertical = 17.dp), verticalArrangement = Arrangement.spacedBy(33.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.width(76.dp)) {
                        Picture("🌊", size = 72.dp)
                    }
                    Box(Modifier.weight(1f)) {
                        Title("High water at four")
                    }
                }
                Panel {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.weight(1f)) {
                            BigValue("2.4 m", "High tide", size = 40.sp)
                        }
                        Box(Modifier.weight(1f)) {
                            BigValue("0.6 m", "Low tide", size = 40.sp)
                        }
                    }
                    Curve(3f, 7f, 9f, 8f, 5f, 2f, 1f, 3f, 6f, 9f, height = 190.dp)
                }
                Stars("4")
                Tags("Calm", "Good for swimming")
            }
            Spacer(Modifier.weight(1f))
            MainButton("Warn me before the tide", onClick = {})
        }
    }
}

@Composable
private fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PanelColor, Corners)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

@Composable
private fun Caption(text: String) {
    Text(
        text = text,
        color = QuietText,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        overflow = TextOverflow.Ellipsis,
        maxLines = 2,
    )
}

@Composable
private fun Picture(emoji: String, size: Dp) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(Modifier.size(size).background(Accent, FlowerShape), contentAlignment = Alignment.Center) {
            Text(emoji, fontSize = (size.value * 0.46f).sp, lineHeight = (size.value * 0.55f).sp, maxLines = 1)
        }
    }
}

private val FlowerShape = GenericShape { size, _ ->
    for (degrees in 0 until 360 step 2) {
        val angle = degrees * PI.toFloat() / 180
        val radius = size.minDimension / 2 * (0.9f + 0.1f * cos(9 * angle))
        val x = size.width / 2 + radius * sin(angle)
        val y = size.height / 2 - radius * cos(angle)
        if (degrees == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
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
private fun BigValue(value: String, caption: String, size: TextUnit, isCentered: Boolean = false) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isCentered) Alignment.CenterHorizontally else Alignment.Start,
    ) {
        Text(
            text = value,
            color = Primary,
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
                color = QuietTextOnPanel,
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
private fun Curve(vararg numbers: Float, height: Dp) {
    Canvas(Modifier.fillMaxWidth().height(height)) {
        val points = pointsOf(numbers)
        val area = smoothPathThrough(points).apply {
            lineTo(points.last().x, size.height)
            lineTo(points.first().x, size.height)
            close()
        }
        val stroke = Stroke(5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawPath(area, Brush.verticalGradient(listOf(Accent.copy(alpha = 0.75f), Accent.copy(alpha = 0.12f))))
        drawPath(smoothPathThrough(points), Primary, style = stroke)
    }
}

private fun smoothPathThrough(points: List<Offset>) = Path().apply {
    moveTo(points.first().x, points.first().y)
    points.zipWithNext().forEach { (from, to) ->
        val middle = (from.x + to.x) / 2
        cubicTo(middle, from.y, middle, to.y, to.x, to.y)
    }
}

private fun DrawScope.pointsOf(numbers: FloatArray): List<Offset> {
    val lowest = numbers.min()
    val span = numbers.max() - lowest
    val room = 8.dp.toPx()
    return numbers.mapIndexed { index, number ->
        val part = if (span > 0) (number - lowest) / span * 0.92f else 0f
        Offset(
            x = room + (size.width - 2 * room) * index / numbers.lastIndex,
            y = room + (size.height - 2 * room) * (1 - part),
        )
    }
}

@Composable
private fun Stars(start: String) {
    var stars by remember { mutableStateOf(start) }
    Row(
        modifier = Modifier.fillMaxWidth().height(52.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stars,
            modifier = Modifier.padding(end = 6.dp),
            color = TextColor,
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.4).sp,
            lineHeight = 48.sp,
            maxLines = 1,
        )
        listOf("1", "2", "3", "4", "5").forEach { star ->
            Star(
                name = star,
                isFull = star.toInt() - 0.5f <= stars.toFloat(),
                modifier = Modifier.size(26.dp).picked(star == stars, Role.RadioButton) { stars = star },
            )
        }
    }
}

@Composable
private fun Star(name: String, isFull: Boolean, modifier: Modifier) {
    Canvas(modifier.semantics { contentDescription = name }) {
        val color = if (isFull) Primary else EmptyStar
        drawPath(starPath(size), color)
        drawPath(starPath(size), color, style = Stroke(4.dp.toPx(), join = StrokeJoin.Round))
    }
}

private fun starPath(size: Size) = Path().apply {
    repeat(10) { index ->
        val angle = index * PI.toFloat() / 5
        val radius = if (index % 2 == 0) size.width / 2 else size.width * 0.24f
        val x = size.width / 2 + radius * sin(angle)
        val y = size.height * 0.525f - radius * cos(angle)
        if (index == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

@Composable
private fun Modifier.picked(isPicked: Boolean, role: Role, onPick: () -> Unit): Modifier {
    val interaction = remember { MutableInteractionSource() }
    return smallerWhilePressed(interaction)
        .selectable(isPicked, interaction, indication = null, role = role, onClick = onPick)
}

@Composable
private fun Modifier.smallerWhilePressed(interaction: InteractionSource): Modifier {
    val isPressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.93f else 1f, PressMotion)
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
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
                    .background(Accent, TagCorners)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                color = OnAccent,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 18.sp,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun MainButton(text: String, onClick: () -> Unit, height: Dp = 52.dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .pressable(onClick)
            .background(Primary, ButtonCorners)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = OnPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 22.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
    }
}

@Composable
private fun Modifier.pressable(onClick: () -> Unit): Modifier {
    val interaction = remember { MutableInteractionSource() }
    return smallerWhilePressed(interaction)
        .clickable(interaction, indication = null, role = Role.Button, onClick = onClick)
}

@Preview(widthDp = 360, heightDp = 740)
@Composable
private fun HighWaterPreview() {
    HighWater()
}
