// Blur: dev.chrisbanes.haze:haze-blur:2.3.0

package exported.glass

import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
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
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val Background = Color(0xFF1B1333)
private val PanelColor = Color(0x332C214D)
private val TextColor = Color(0xFFF3EDFF)
private val LineColor = TextColor.copy(alpha = 0.18f)
private val TrackColor = TextColor.copy(alpha = 0.14f)
private val Primary = Color(0xFFC7A0FF)
private val OnPrimary = Color(0xFF111111)
private val Accent = Color(0xFFC2683A)
private val AccentCircle = Color(0xFF94533F)
private val PrimaryCircle = Color(0xFF6F5897)
private val Corners = RoundedCornerShape(28.dp)
private val MarkerCorners = RoundedCornerShape(20.dp)
private val TagCorners = RoundedCornerShape(16.dp)
private val HeaderCorners = RoundedCornerShape(12.dp)
private val BoxCorners = RoundedCornerShape(8.dp)
private val ProgressCorners = RoundedCornerShape(7.dp)
private val FieldCorners = RoundedCornerShape(26.dp)
private val KeyCorners = RoundedCornerShape(24.dp)
private val ChoiceCorners = RoundedCornerShape(23.dp)
private val PickedCorners = RoundedCornerShape(19.dp)
private val NavigationCorners = RoundedCornerShape(20.dp)
private val PressMotion = spring<Float>(dampingRatio = 0.45f, stiffness = 500f)
private val QuietTextOnPanel = Color(0xFFDBD5E9)
private val PrimaryTextOnPanel = Color(0xFFDDC7FF)
private val FillColorOnPanel = Color(0x8C1B1333)
private val QuietOnFillOnPanel = Color(0xFFABA5BE)

@Composable
fun Glass(modifier: Modifier = Modifier) {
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
            Panel(accentCircle = 210.dp, primaryCircle = 164.dp) {
                Caption("Night train 482")
                Title("Sleep your way to Bergen")
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.width(76.dp)) {
                        Picture("🚂", size = 72.dp)
                    }
                    Box(Modifier.weight(1f)) {
                        BigValue("7 h", "Until Bergen", size = 40.sp)
                    }
                }
                Paragraph("The dining car closes at eleven. Breakfast comes to your door.")
                TwoSides("Oslo", "22:05", "Bergen", "06:51", size = 40.sp)
                CenteredLines("The lights go out", "somewhere after Voss", "and the lake is black")
                Column {
                    Item("🛏️", "Lower berth", "Coach 14", "32")
                    Line()
                    Item("🧳", "Two bags", "Under the berth")
                }
                Column {
                    CheckItem("Ticket", startsDone = true)
                    CheckItem("Passport", startsDone = false)
                }
                Column {
                    HeaderRow("Coach", "Berth", "Platform")
                    TableRow("14", "32, lower", "19")
                    Line()
                    TableRow("15", "7, upper", "19")
                }
                Tags("Quiet", "Window")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Message("Are you on board?", isMine = false)
                    Message("Just found my berth.", isMine = true)
                }
                Bars(6.1f, 7.4f, 5.2f, 8f, 7.9f, 6.6f, 7.2f, height = 110.dp)
                Curve(2f, 5f, 4f, 8f, 7f, 11f, 9f, height = 96.dp)
                Ring(72, "Of the way to Bergen", size = 140.dp)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.weight(1f)) {
                        SmallRing(72, "Battery", size = 84.dp)
                    }
                    Box(Modifier.weight(1f)) {
                        SmallRing(30, size = 108.dp)
                    }
                }
                Progress(20, "Boarding", "Leaves in 25 min")
                Player(46, "1:32", "3:20")
                Choice("Seat", "Berth", "Cabin")
                Calendar("October", firstColumn = 5, days = 31, picked = 14, rowHeight = 32.dp)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    KeyRow("1", "2", "3", height = 50.dp)
                    KeyRow("Call", "0", "Delete", height = 50.dp)
                }
                Field("Write to the conductor")
                SecondButton("Change my berth", onClick = {})
                Loader("Looking for your train")
                NavigationRow("🚂" to "Trip", "T" to "Tickets", "👤" to "Me")
            }
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun Panel(accentCircle: Dp = 0.dp, primaryCircle: Dp = 0.dp, content: @Composable ColumnScope.() -> Unit) {
    val haze = rememberHazeState()
    Box {
        Box(Modifier.matchParentSize().widerThanPanel().hazeSource(haze).background(Background)) {
            Circle(AccentCircle, accentCircle, Alignment.TopEnd)
            Circle(PrimaryCircle, primaryCircle, Alignment.BottomStart)
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(Corners)
                .hazeBlur(
                    input = HazeInput.Backdrop(haze),
                    style = HazeBlurStyle {
                        blurRadius(24.dp)
                        noiseFactor(0f)
                    },
                )
                .background(PanelColor, Corners)
                .border(1.dp, TextColor, Corners)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp),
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
private fun Caption(text: String) {
    Text(
        text = text.uppercase(),
        color = QuietTextOnPanel,
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.1.sp,
        lineHeight = 18.sp,
        overflow = TextOverflow.Ellipsis,
        maxLines = 2,
    )
}

@Composable
private fun Title(text: String) {
    Text(
        text = text,
        color = PrimaryTextOnPanel,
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
private fun Paragraph(text: String) {
    Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(Modifier.width(4.dp).fillMaxHeight().background(Accent, CircleShape))
        Text(
            text = text,
            modifier = Modifier.padding(vertical = 4.dp),
            color = TextColor,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 6,
        )
    }
}

@Composable
private fun TwoSides(
    firstName: String,
    first: String,
    secondName: String,
    second: String,
    size: TextUnit,
    height: Dp = 90.dp,
) {
    Row(Modifier.height(height)) {
        Side(firstName, first, size, Modifier.weight(1f))
        Box(Modifier.width(1.5.dp).fillMaxHeight().background(LineColor))
        Side(secondName, second, size, Modifier.weight(1f))
    }
}

@Composable
private fun Side(name: String, number: String, size: TextUnit, modifier: Modifier) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = name,
            color = QuietTextOnPanel,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 18.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
        Text(
            text = number,
            color = TextColor,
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
private fun CenteredLines(first: String, large: String, last: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        QuietLine(first)
        Text(
            text = large,
            modifier = Modifier.background(Primary, MarkerCorners).padding(horizontal = 16.dp, vertical = 8.dp),
            color = OnPrimary,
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
        color = QuietTextOnPanel,
        fontSize = 17.sp,
        textAlign = TextAlign.Center,
        lineHeight = 26.sp,
        overflow = TextOverflow.Ellipsis,
        maxLines = 2,
    )
}

@Composable
private fun Item(emoji: String, title: String, detail: String = "", value: String = "") {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (emoji.isNotEmpty()) {
            Box(Modifier.size(32.dp, 28.dp), contentAlignment = Alignment.Center) {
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
private fun Line() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(LineColor))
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
        CheckBox(isDone, BoxCorners)
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            color = TextColor,
            fontSize = 16.sp,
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
        Modifier.border(1.dp, TextColor, shape)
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
    Row(
        modifier = Modifier.background(Primary, HeaderCorners).padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        cells.forEachIndexed { column, cell ->
            Text(
                text = cell,
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                color = OnPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = if (column > 0 && column == cells.lastIndex) TextAlign.End else TextAlign.Start,
                lineHeight = 20.sp,
                overflow = TextOverflow.Ellipsis,
                maxLines = 2,
            )
        }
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
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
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
private fun Tags(vararg words: String) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        words.forEach { word ->
            Text(
                text = word,
                modifier = Modifier
                    .border(1.dp, TextColor, TagCorners)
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

@Composable
private fun Message(text: String, isMine: Boolean) {
    Box(Modifier.fillMaxWidth(), contentAlignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart) {
        Row(
            Modifier
                .fillMaxWidth(0.8f)
                .wrapContentWidth(if (isMine) Alignment.End else Alignment.Start)
                .height(IntrinsicSize.Min),
        ) {
            if (!isMine) LineBesideMessage(Accent)
            Text(
                text = text,
                modifier = Modifier.weight(1f, fill = false).padding(horizontal = 12.dp, vertical = 10.dp),
                color = TextColor,
                fontSize = 15.sp,
                textAlign = if (isMine) TextAlign.End else TextAlign.Start,
                lineHeight = 21.sp,
                overflow = TextOverflow.Ellipsis,
                maxLines = 4,
            )
            if (isMine) LineBesideMessage(Primary)
        }
    }
}

@Composable
private fun LineBesideMessage(color: Color) {
    Box(Modifier.width(4.dp).fillMaxHeight().background(color, CircleShape))
}

@Composable
private fun Bars(vararg numbers: Float, height: Dp) {
    Row(
        modifier = Modifier.fillMaxWidth().height(height),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
    ) {
        heightsOf(numbers).forEach { part ->
            Box(Modifier.weight(1f, fill = false).width(64.dp), contentAlignment = Alignment.BottomCenter) {
                Box(Modifier.width(12.dp).fillMaxHeight().background(TrackColor, CircleShape))
                Box(Modifier.width(12.dp).fillMaxHeight(part).background(Primary, CircleShape))
            }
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
        val stroke = Stroke(5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawPath(smoothPathThrough(pointsOf(numbers)), Primary, style = stroke)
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
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) { drawRing(percent, Primary, TrackColor, lineWidth = 10.dp, StrokeCap.Round) }
        Column(Modifier.widthIn(max = size * 0.62f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$percent%",
                color = TextColor,
                fontSize = (size.value * 0.22f).sp,
                fontWeight = FontWeight.Bold,
                lineHeight = (size.value * 0.26f).sp,
                maxLines = 1,
            )
            if (caption.isNotEmpty()) {
                Text(
                    text = caption,
                    color = QuietTextOnPanel,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 2,
                )
            }
        }
    }
}

private fun DrawScope.drawRing(percent: Int, color: Color, track: Color, lineWidth: Dp, cap: StrokeCap) {
    val line = lineWidth.toPx()
    val corner = Offset(line / 2, line / 2)
    val arcSize = Size(size.width - line, size.height - line)
    drawArc(track, 0f, 360f, useCenter = false, corner, arcSize, style = Stroke(line))
    drawArc(color, -90f, 3.6f * percent, useCenter = false, corner, arcSize, style = Stroke(line, cap = cap))
}

@Composable
private fun SmallRing(percent: Int, caption: String = "", size: Dp) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(size)) { drawRing(percent, Primary, TrackColor, lineWidth = 8.dp, StrokeCap.Round) }
            Text(
                text = "$percent%",
                color = TextColor,
                fontSize = (size.value * 0.22f).sp,
                fontWeight = FontWeight.Bold,
                lineHeight = (size.value * 0.26f).sp,
                maxLines = 1,
            )
        }
        if (caption.isNotEmpty()) {
            Text(
                text = caption,
                modifier = Modifier.padding(top = 6.dp),
                color = QuietTextOnPanel,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
        }
    }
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
        Box(Modifier.fillMaxWidth().height(14.dp).background(TrackColor, ProgressCorners)) {
            val part = maxOf(percent / 100f, 0.02f)
            Box(Modifier.fillMaxWidth(part).fillMaxHeight().background(Primary, ProgressCorners))
        }
    }
}

@Composable
private fun Player(percent: Int, now: String, length: String) {
    Row(
        modifier = Modifier.fillMaxWidth().height(64.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PlayButton()
        Column(Modifier.weight(1f)) {
            SoundWave(percent)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(now, color = QuietTextOnPanel, fontSize = 13.sp, lineHeight = 18.sp, maxLines = 1)
                Text(length, color = QuietTextOnPanel, fontSize = 13.sp, lineHeight = 18.sp, maxLines = 1)
            }
        }
    }
}

@Composable
private fun SoundWave(percent: Int) {
    val heights = listOf(6, 11, 18, 9, 14, 20, 12, 7, 16, 10, 19, 13, 8, 15, 6, 17, 11, 14, 8, 12, 18, 7, 10, 6)
    Row(
        modifier = Modifier.fillMaxWidth().height(34.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        heights.forEachIndexed { index, height ->
            val color = if (index * 100 < percent * heights.size) Primary else TextColor.copy(alpha = 0.25f)
            Box(Modifier.weight(1f).fillMaxHeight(height / 20f).background(color, CircleShape))
        }
    }
}

@Composable
private fun PlayButton() {
    var isPlaying by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .size(60.dp)
            .pressable { isPlaying = !isPlaying }
            .semantics { contentDescription = if (isPlaying) "Pause" else "Play" }
            .background(Primary, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(22.dp)) {
            if (isPlaying) {
                val bar = Size(size.width * 0.26f, size.height)
                drawRect(OnPrimary, Offset(size.width * 0.12f, 0f), bar)
                drawRect(OnPrimary, Offset(size.width * 0.62f, 0f), bar)
            } else {
                val triangle = Path().apply {
                    moveTo(size.width * 0.18f, 0f)
                    lineTo(size.width, size.height / 2)
                    lineTo(size.width * 0.18f, size.height)
                    close()
                }
                drawPath(triangle, OnPrimary)
            }
        }
    }
}

@Composable
private fun Modifier.pressable(onClick: () -> Unit): Modifier {
    val interaction = remember { MutableInteractionSource() }
    return smallerWhilePressed(interaction)
        .clickable(interaction, indication = null, role = Role.Button, onClick = onClick)
}

@Composable
private fun Choice(vararg words: String, height: Dp = 46.dp) {
    var pickedIndex by remember { mutableIntStateOf(0) }
    Row(
        Modifier
            .fillMaxWidth()
            .height(height)
            .selectableGroup()
            .background(FillColorOnPanel, ChoiceCorners)
            .border(1.dp, TextColor, ChoiceCorners)
            .padding(4.dp),
    ) {
        words.forEachIndexed { index, word ->
            val isPicked = index == pickedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .picked(isPicked, Role.RadioButton) { pickedIndex = index }
                    .background(if (isPicked) Primary else Color.Transparent, PickedCorners)
                    .padding(horizontal = 4.dp),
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
private fun Modifier.picked(isPicked: Boolean, role: Role, onPick: () -> Unit): Modifier {
    val interaction = remember { MutableInteractionSource() }
    return smallerWhilePressed(interaction)
        .selectable(isPicked, interaction, indication = null, role = role, onClick = onPick)
}

@Composable
private fun Calendar(month: String, firstColumn: Int, days: Int, picked: Int, rowHeight: Dp) {
    var pickedDay by remember { mutableIntStateOf(picked) }
    Column(Modifier.fillMaxWidth()) {
        Text(
            text = month,
            modifier = Modifier.padding(vertical = 2.dp),
            color = TextColor,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 26.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
        Row(Modifier.fillMaxWidth().height(24.dp)) {
            listOf("M", "T", "W", "T", "F", "S", "S").forEach { weekday ->
                Text(
                    text = weekday,
                    modifier = Modifier.weight(1f),
                    color = QuietTextOnPanel,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp,
                    maxLines = 1,
                )
            }
        }
        for (monday in 1 - firstColumn..days step 7) {
            Row(Modifier.fillMaxWidth().height(rowHeight), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                for (day in monday until monday + 7) {
                    val cell = Modifier.weight(1f).fillMaxHeight()
                    if (day in 1..days) {
                        val isPicked = day == pickedDay
                        Day(day, isPicked, cell.picked(isPicked, Role.RadioButton) { pickedDay = day })
                    } else {
                        Spacer(cell)
                    }
                }
            }
        }
    }
}

@Composable
private fun Day(day: Int, isPicked: Boolean, modifier: Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .aspectRatio(1f)
                .background(if (isPicked) Primary else Color.Transparent, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "$day",
                color = if (isPicked) OnPrimary else TextColor,
                fontSize = 14.sp,
                fontWeight = if (isPicked) FontWeight.Bold else FontWeight.Normal,
                lineHeight = 20.sp,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun KeyRow(vararg keys: String, height: Dp) {
    Row(Modifier.fillMaxWidth().height(height), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        keys.forEach { key -> Key(key, Modifier.weight(1f).fillMaxHeight()) }
    }
}

@Composable
private fun Key(text: String, modifier: Modifier) {
    if (text.isEmpty()) return Spacer(modifier)
    Box(
        modifier = modifier
            .pressable { }
            .background(FillColorOnPanel, KeyCorners)
            .border(1.dp, TextColor, KeyCorners)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        val isLong = text.length > 3
        Text(
            text = text,
            color = TextColor,
            fontSize = if (isLong) 14.sp else 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            lineHeight = if (isLong) 17.sp else 28.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 2,
        )
    }
}

@Composable
private fun Field(hint: String, height: Dp = 52.dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(FillColorOnPanel, FieldCorners)
            .border(1.dp, TextColor, FieldCorners)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = hint,
            color = QuietOnFillOnPanel,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
    }
}

@Composable
private fun SecondButton(text: String, onClick: () -> Unit, height: Dp = 48.dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .pressable(onClick)
            .background(FillColorOnPanel, Corners)
            .border(1.dp, TextColor, Corners)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = TextColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 22.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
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
        Canvas(Modifier.size(68.dp)) {
            val line = 9.dp.toPx()
            val corner = Offset(line / 2, line / 2)
            val arcSize = Size(size.width - line, size.height - line)
            val style = Stroke(line, cap = StrokeCap.Round)
            drawArc(TrackColor, 0f, 360f, useCenter = false, corner, arcSize, style = style)
            drawArc(Primary, time * 360 - 90, 100f, useCenter = false, corner, arcSize, style = style)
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
private fun NavigationRow(vararg items: Pair<String, String>, height: Dp = 68.dp) {
    var pickedIndex by remember { mutableIntStateOf(0) }
    Row(
        Modifier
            .fillMaxWidth()
            .height(height)
            .selectableGroup()
            .background(FillColorOnPanel, NavigationCorners)
            .border(1.dp, TextColor, NavigationCorners)
            .padding(horizontal = 4.dp),
    ) {
        items.forEachIndexed { index, (icon, name) ->
            val isPicked = index == pickedIndex
            Column(
                modifier = Modifier
                    .weight(1f)
                    .picked(isPicked, Role.Tab) { pickedIndex = index }
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 56.dp, height = 32.dp)
                        .background(if (isPicked) Primary else Color.Transparent, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = icon,
                        color = if (isPicked) OnPrimary else TextColor,
                        fontSize = 19.sp,
                        lineHeight = 23.sp,
                        maxLines = 1,
                    )
                }
                Text(
                    text = name,
                    color = TextColor,
                    fontSize = 12.sp,
                    fontWeight = if (isPicked) FontWeight.Bold else FontWeight.Medium,
                    lineHeight = 18.sp,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                )
            }
        }
    }
}

@Preview(widthDp = 360, heightDp = 740)
@Composable
private fun GlassPreview() {
    Glass()
}
