package exported.playful

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val Background = Color(0xFFFFF4EC)
private val PanelColor = Color(0xFFFFFFFF)
private val TextColor = Color(0xFF2B1712)
private val QuietText = Color(0xFF65514B)
private val LineColor = TextColor.copy(alpha = 0.18f)
private val TrackColor = TextColor.copy(alpha = 0.14f)
private val Primary = Color(0xFFC8452B)
private val OnPrimary = Color(0xFFFFFFFF)
private val PrimaryText = Color(0xFFB74129)
private val Accent = Color(0xFFF2A541)
private val OnAccent = Color(0xFF111111)
private val FillColor = Color(0xFFFFFFFF)
private val EmptyStar = Color(0xFFE1D5CD)
private val Corners = RoundedCornerShape(32.dp)
private val CardCorners = RoundedCornerShape(20.dp)
private val StickerCorners = RoundedCornerShape(22.dp)
private val TagCorners = RoundedCornerShape(16.dp)
private val BarCorners = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
private val ButtonCorners = RoundedCornerShape(29.dp)
private val ChipCorners = RoundedCornerShape(20.dp)
private val MyMessageCorners = RoundedCornerShape(20.dp, 20.dp, 4.dp, 20.dp)
private val MessageCorners = RoundedCornerShape(20.dp, 20.dp, 20.dp, 4.dp)
private val PressMotion = spring<Float>(dampingRatio = 0.45f, stiffness = 500f)
private val QuietTextOnPanel = Color(0xFF655450)
private val FillColorOnPanel = Color(0x8CFFF4EC)
private val ThumbEdgeOnPanel = Color(0xFFFFFFFF)

@Composable
fun Playful(modifier: Modifier = Modifier) {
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
            Column(verticalArrangement = Arrangement.spacedBy(17.dp)) {
                Caption("Every Thursday")
                Title("Soup for a rainy day")
            }
            Column(Modifier.padding(vertical = 17.dp), verticalArrangement = Arrangement.spacedBy(17.dp)) {
                Scene("🍜", height = 132.dp)
                Panel {
                    BigValue("4", "Plates", size = 68.sp)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Item("🧅", "Onions", "cut small", "2")
                        Item("🥕", "Carrots", "in rings", "4")
                        Item("🧄", "Garlic")
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.width(76.dp)) {
                        Picture("🥄", size = 72.dp)
                    }
                    Box(Modifier.weight(1f)) {
                        Paragraph("Stir it slowly.")
                    }
                }
                TwoSides("Soup", "58", "Stew", "55", size = 40.sp)
                Panel {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Message("Is it ready?", isMine = false)
                        Message("Two more minutes, then you can bring the bowls and the big spoon.", isMine = true)
                    }
                }
                CenteredLines("Turn the heat down", "and wait for the first bubble", "then add the noodles")
                Column {
                    CheckItem("Cut the onions", startsDone = true)
                    CheckItem("Boil the water", startsDone = false)
                }
                Column {
                    HeaderRow("Day", "Soup", "Guests")
                    TableRow("Mon", "Ramen", "4")
                    Line()
                    TableRow("Tue", "Borscht", "12")
                }
                Tags("Warm", "Quick", "For four")
                Bars(4f, 7f, 5.5f, 9f, -2f, height = 110.dp)
                Panel {
                    Curve(3f, 7f, 9f, 8f, 5f, 2f, 1f, 3f, 6f, 9f, height = 96.dp)
                }
                Ring(82, "Of the soup is left", size = 220.dp)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.weight(1f)) {
                        Ring(20, size = 150.dp)
                    }
                    Box(Modifier.weight(1f)) {
                        Ring(64, "Warm", size = 150.dp)
                    }
                }
                Panel {
                    Progress(64, "Step 3 of 5", "18 min left")
                }
                Stars("4.5")
                Setting("Keep it warm", startsOn = true)
                Setting("Ring when the noodles are soft enough to eat with a spoon", startsOn = false)
                Panel {
                    ValueSlider("Heat", 64)
                    Stepper("Plates", 4)
                }
                Choice("Mild", "Warm", "Hot", "Very hot", "Dragon")
                Loader("Heating the big pot")
            }
            Spacer(Modifier.weight(1f))
            Column(verticalArrangement = Arrangement.spacedBy(17.dp)) {
                MainButton("Start cooking", onClick = {})
                NavigationRow("🍜" to "Soup", "🥕" to "Shopping", "👤" to "Me")
            }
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
private fun Scene(emoji: String, height: Dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(Corners)
            .background(Brush.linearGradient(listOf(Primary, Accent))),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                color = Accent.copy(alpha = 0.55f),
                radius = size.height * 0.62f,
                center = Offset(size.width * 0.86f, size.height * 0.95f),
            )
            drawCircle(
                color = Background.copy(alpha = 0.22f),
                radius = size.height * 0.5f,
                center = Offset(size.width * 0.12f, size.height * 0.12f),
            )
        }
        Text(emoji, fontSize = (height.value * 0.5f).sp, lineHeight = (height.value * 0.6f).sp, maxLines = 1)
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
private fun Item(emoji: String, title: String, detail: String = "", value: String = "") {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (emoji.isNotEmpty()) {
            Box(Modifier.size(44.dp).background(Accent, StickerCorners), contentAlignment = Alignment.Center) {
                Text(emoji, fontSize = 22.sp, lineHeight = 26.4.sp, maxLines = 1)
            }
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                color = TextColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 20.sp,
                overflow = TextOverflow.Ellipsis,
                maxLines = 2,
            )
            if (detail.isNotEmpty()) {
                Text(
                    text = detail,
                    color = QuietTextOnPanel,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                )
            }
        }
        if (value.isNotEmpty()) {
            Text(
                text = value,
                modifier = Modifier.widthIn(max = 100.dp),
                color = TextColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                lineHeight = 18.sp,
                overflow = TextOverflow.Ellipsis,
                maxLines = 2,
            )
        }
    }
}

@Composable
private fun Picture(emoji: String, size: Dp) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(size)
                .background(Accent, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(emoji, fontSize = (size.value * 0.5f).sp, lineHeight = (size.value * 0.6f).sp, maxLines = 1)
        }
    }
}

@Composable
private fun Paragraph(text: String) {
    Text(
        text = text,
        color = TextColor,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        overflow = TextOverflow.Ellipsis,
        maxLines = 6,
    )
}

@Composable
private fun TwoSides(
    firstName: String,
    first: String,
    secondName: String,
    second: String,
    size: TextUnit,
    height: Dp = 118.dp,
) {
    Row(Modifier.height(height), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Side(firstName, first, size, OnPrimary, Modifier.weight(1f).background(Primary, CardCorners))
        Side(secondName, second, size, OnAccent, Modifier.weight(1f).background(Accent, CardCorners))
    }
}

@Composable
private fun Side(name: String, number: String, size: TextUnit, color: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = name,
            color = color,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 18.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
        Text(
            text = number,
            color = color,
            fontSize = size,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.4).sp,
            lineHeight = 56.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
    }
}

@Composable
private fun Message(text: String, isMine: Boolean) {
    val bubble = if (isMine) {
        Modifier.background(Primary, MyMessageCorners)
    } else {
        Modifier
            .background(FillColorOnPanel, MessageCorners)
    }
    Box(Modifier.fillMaxWidth(), contentAlignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart) {
        Text(
            text = text,
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .wrapContentWidth(if (isMine) Alignment.End else Alignment.Start)
                .then(bubble)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            color = if (isMine) OnPrimary else TextColor,
            fontSize = 15.sp,
            lineHeight = 21.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 4,
        )
    }
}

@Composable
private fun CenteredLines(first: String, large: String, last: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        QuietLine(first)
        Text(
            text = large,
            color = PrimaryText,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            lineHeight = 34.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 3,
        )
        QuietLine(last)
    }
}

@Composable
private fun QuietLine(text: String) {
    Text(
        text = text,
        color = QuietText,
        fontSize = 17.sp,
        textAlign = TextAlign.Center,
        lineHeight = 26.sp,
        overflow = TextOverflow.Ellipsis,
        maxLines = 2,
    )
}

@Composable
private fun CheckItem(text: String, startsDone: Boolean) {
    var isDone by remember { mutableStateOf(startsDone) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggled(isDone, Role.Checkbox) { isDone = it }
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CheckBox(isDone, CircleShape)
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            color = if (isDone) QuietText else TextColor,
            fontSize = 16.sp,
            textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
            lineHeight = 24.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 2,
        )
    }
}

@Composable
private fun CheckBox(isDone: Boolean, shape: Shape) {
    val look = if (isDone) {
        Modifier.background(Primary, shape)
    } else {
        Modifier.border(1.5.dp, TextColor, shape)
    }
    Box(Modifier.size(24.dp).then(look), contentAlignment = Alignment.Center) {
        if (isDone) {
            Canvas(Modifier.size(14.dp)) {
                val mark = Path().apply {
                    moveTo(size.width * 0.08f, size.height * 0.55f)
                    lineTo(size.width * 0.38f, size.height * 0.85f)
                    lineTo(size.width * 0.95f, size.height * 0.2f)
                }
                val stroke = Stroke(2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                drawPath(mark, OnPrimary, style = stroke)
            }
        }
    }
}

@Composable
private fun Modifier.toggled(isOn: Boolean, role: Role, onToggle: (Boolean) -> Unit): Modifier {
    val interaction = remember { MutableInteractionSource() }
    return smallerWhilePressed(interaction)
        .toggleable(isOn, interaction, indication = null, role = role, onValueChange = onToggle)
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
private fun HeaderRow(vararg cells: String) {
    Column {
        Row(
            modifier = Modifier.padding(vertical = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            cells.forEachIndexed { column, cell ->
                Text(
                    text = cell,
                    modifier = Modifier.weight(1f),
                    color = QuietText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = if (column > 0 && column == cells.lastIndex) TextAlign.End else TextAlign.Start,
                    lineHeight = 20.sp,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 2,
                )
            }
        }
        Box(Modifier.fillMaxWidth().height(1.5.dp).background(TextColor.copy(alpha = 0.5f)))
    }
}

@Composable
private fun TableRow(vararg cells: String) {
    Row(
        modifier = Modifier.padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        cells.forEachIndexed { column, cell ->
            Text(
                text = cell,
                modifier = Modifier.weight(1f),
                color = TextColor,
                fontSize = 14.sp,
                fontWeight = if (column == 0) FontWeight.Bold else FontWeight.Normal,
                textAlign = if (column > 0 && column == cells.lastIndex) TextAlign.End else TextAlign.Start,
                lineHeight = 20.sp,
                overflow = TextOverflow.Ellipsis,
                maxLines = 2,
            )
        }
    }
}

@Composable
private fun Line() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(LineColor))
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
private fun Bars(vararg numbers: Float, height: Dp) {
    val heights = heightsOf(numbers)
    val highest = heights.indexOf(heights.max())
    Row(
        modifier = Modifier.fillMaxWidth().height(height),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.Bottom,
    ) {
        heights.forEachIndexed { index, part ->
            Box(
                Modifier
                    .weight(1f, fill = false)
                    .width(64.dp)
                    .fillMaxHeight(part)
                    .background(if (index == highest) Primary else Accent, BarCorners),
            )
        }
    }
}

private fun heightsOf(numbers: FloatArray): List<Float> {
    val ground = minOf(numbers.min(), 0f)
    val span = numbers.max() - ground
    return numbers.map { number -> if (span > 0) maxOf((number - ground) / span, 0.05f) else 0.05f }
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
private fun Ring(percent: Int, caption: String = "", size: Dp) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(width = size, height = size * 0.5545f), contentAlignment = Alignment.BottomCenter) {
            Canvas(Modifier.fillMaxSize()) { drawGauge(percent) }
            Text(
                text = "$percent%",
                color = TextColor,
                fontSize = (size.value * 0.18f).sp,
                fontWeight = FontWeight.Bold,
                lineHeight = (size.value * 0.2f).sp,
                maxLines = 1,
            )
        }
        if (caption.isNotEmpty()) {
            Text(
                text = caption,
                modifier = Modifier.padding(top = 6.dp),
                color = QuietText,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
        }
    }
}

private fun DrawScope.drawGauge(percent: Int) {
    val line = size.width / 11
    val corner = Offset(line / 2, line / 2)
    val arcSize = Size(size.width - line, size.height * 2 - line * 2)
    val style = Stroke(line, cap = StrokeCap.Round)
    drawArc(TrackColor, 180f, 180f, useCenter = false, corner, arcSize, style = style)
    drawArc(Primary, 180f, 1.8f * percent, useCenter = false, corner, arcSize, style = style)
}

@Composable
private fun Progress(percent: Int, start: String = "", end: String = "") {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (start.isNotEmpty() || end.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = start,
                    modifier = Modifier.weight(1f),
                    color = TextColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 18.sp,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                )
                Text(
                    text = end,
                    modifier = Modifier.weight(1f),
                    color = QuietTextOnPanel,
                    fontSize = 13.sp,
                    textAlign = TextAlign.End,
                    lineHeight = 18.sp,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                )
            }
        }
        Canvas(Modifier.fillMaxWidth().height(16.dp)) {
            val line = 5.dp.toPx()
            val from = Offset(line / 2, center.y)
            val to = Offset(size.width - line / 2, center.y)
            val waveWidth = maxOf((size.width - line) * percent / 100 - line / 2, 1f)
            val rest = Offset(from.x + waveWidth + 12.dp.toPx(), center.y)
            val wave = wavePath(from, waveWidth, waveLength = 26.dp.toPx(), waveHeight = 4.5.dp.toPx(), turn = 0f)
            if (rest.x < to.x) drawLine(TrackColor, rest, to, line, StrokeCap.Round)
            drawPath(wave, Primary, style = Stroke(line, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

private fun wavePath(start: Offset, width: Float, waveLength: Float, waveHeight: Float, turn: Float) = Path().apply {
    val steps = (width / 2).toInt().coerceAtLeast(1)
    for (step in 0..steps) {
        val x = width * step / steps
        val y = waveHeight * sin(2 * PI.toFloat() * (x / waveLength - turn))
        if (step == 0) moveTo(start.x, start.y + y) else lineTo(start.x + x, start.y + y)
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
private fun Setting(name: String, startsOn: Boolean) {
    var isOn by remember { mutableStateOf(startsOn) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 40.dp)
            .toggled(isOn, Role.Switch) { isOn = it },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = name,
            modifier = Modifier.weight(1f),
            color = TextColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            lineHeight = 24.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 2,
        )
        SwitchTrack(isOn)
    }
}

@Composable
private fun SwitchTrack(isOn: Boolean) {
    val thumbOffset by animateDpAsState(if (isOn) 24.dp else 0.dp)
    val look = if (isOn) {
        Modifier
            .background(Primary, CircleShape)
    } else {
        Modifier
            .background(TrackColor, CircleShape)
            .border(1.5.dp, TextColor, CircleShape)
    }
    Box(Modifier.size(width = 56.dp, height = 32.dp).then(look).padding(4.dp)) {
        Box(
            Modifier
                .offset(x = thumbOffset)
                .size(24.dp)
                .background(if (isOn) OnPrimary else TextColor, CircleShape),
        )
    }
}

@Composable
private fun ValueSlider(name: String, percent: Int, height: Dp = 56.dp) {
    Column(Modifier.fillMaxWidth().height(height), verticalArrangement = Arrangement.SpaceBetween) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = name,
                modifier = Modifier.weight(1f),
                color = TextColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 18.sp,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
            Text(
                text = "$percent%",
                color = TextColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 18.sp,
                maxLines = 1,
            )
        }
        Box(Modifier.fillMaxWidth().height(30.dp), contentAlignment = Alignment.CenterStart) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(TrackColor),
            ) {
                Box(Modifier.fillMaxWidth(percent / 100f).fillMaxHeight().background(Primary))
            }
            Box(
                Modifier
                    .align(BiasAlignment(horizontalBias = percent / 50f - 1, verticalBias = 0f))
                    .size(28.dp)
                    .background(ThumbEdgeOnPanel, CircleShape)
                    .padding(3.dp)
                    .background(Primary, CircleShape),
            )
        }
    }
}

@Composable
private fun Stepper(name: String, start: Int) {
    var number by remember { mutableIntStateOf(start) }
    Row(
        modifier = Modifier.fillMaxWidth().height(48.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = name,
            modifier = Modifier.weight(1f),
            color = TextColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            lineHeight = 24.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            StepButton("Minus") { number = maxOf(number - 1, minOf(start, 0)) }
            Text(
                text = "$number",
                modifier = Modifier.width(48.dp),
                color = TextColor,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 26.sp,
                maxLines = 1,
            )
            StepButton("Plus") { number++ }
        }
    }
}

@Composable
private fun StepButton(name: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .pressable(onClick)
            .semantics { contentDescription = name }
            .background(Primary, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Sign(isPlus = name == "Plus", OnPrimary)
    }
}

@Composable
private fun Sign(isPlus: Boolean, color: Color) {
    Canvas(Modifier.size(16.dp)) {
        val line = 2.6.dp.toPx()
        drawLine(color, Offset(0f, center.y), Offset(size.width, center.y), line, StrokeCap.Round)
        if (isPlus) drawLine(color, Offset(center.x, 0f), Offset(center.x, size.height), line, StrokeCap.Round)
    }
}

@Composable
private fun Modifier.pressable(onClick: () -> Unit): Modifier {
    val interaction = remember { MutableInteractionSource() }
    return smallerWhilePressed(interaction)
        .clickable(interaction, indication = null, role = Role.Button, onClick = onClick)
}

@Composable
private fun Choice(vararg words: String) {
    var pickedIndex by remember { mutableIntStateOf(0) }
    FlowRow(
        modifier = Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        words.forEachIndexed { index, word ->
            val isPicked = index == pickedIndex
            val look = if (isPicked) {
                Modifier.background(Primary, ChipCorners)
            } else {
                Modifier
                    .background(FillColor, ChipCorners)
                    .border(1.5.dp, TextColor, ChipCorners)
            }
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .picked(isPicked, Role.RadioButton) { pickedIndex = index }
                    .then(look)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = word,
                    color = if (isPicked) OnPrimary else TextColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 18.sp,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun Loader(text: String) {
    val time by rememberInfiniteTransition().animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing)),
    )
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(Modifier.size(width = 74.dp, height = 34.dp)) {
            repeat(3) { index ->
                val jump = sin((time - index * 0.15f) * 2 * PI.toFloat()).coerceAtLeast(0f)
                val middle = Offset(x = (9 + index * 28).dp.toPx(), y = center.y - jump * 10.dp.toPx())
                drawCircle(Primary, radius = 9.dp.toPx(), center = middle)
            }
        }
        Text(
            text = text,
            color = TextColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 2,
        )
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
private fun NavigationRow(vararg items: Pair<String, String>, height: Dp = 68.dp) {
    var pickedIndex by remember { mutableIntStateOf(0) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .selectableGroup()
            .background(FillColor, CircleShape)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEachIndexed { index, (icon, name) ->
            val isPicked = index == pickedIndex
            val width = if (isPicked) Modifier else Modifier.weight(1f)
            Row(
                modifier = width
                    .picked(isPicked, Role.Tab) { pickedIndex = index }
                    .height(50.dp)
                    .semantics { contentDescription = name }
                    .background(if (isPicked) Primary else Color.Transparent, CircleShape)
                    .padding(horizontal = if (isPicked) 16.dp else 0.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = icon,
                    color = if (isPicked) OnPrimary else TextColor,
                    fontSize = 21.sp,
                    lineHeight = 25.sp,
                    maxLines = 1,
                )
                if (isPicked) {
                    Text(
                        text = name,
                        color = OnPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 18.sp,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Preview(widthDp = 360, heightDp = 740)
@Composable
private fun PlayfulPreview() {
    Playful()
}
