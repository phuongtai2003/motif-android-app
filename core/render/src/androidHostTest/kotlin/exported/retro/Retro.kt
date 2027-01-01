package exported.retro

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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.Modifier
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
import kotlin.math.sin

private val Background = Color(0xFFDDF5E8)
private val PanelColor = Color(0xFF21382E)
private val TextColor = Color(0xFF21382E)
private val QuietText = Color(0xFF546C60)
private val LineColor = TextColor.copy(alpha = 0.18f)
private val TrackColor = TextColor.copy(alpha = 0.14f)
private val Primary = Color(0xFF6DBB9A)
private val OnPrimary = Color(0xFF111111)
private val PrimaryText = Color(0xFF457661)
private val Accent = Color(0xFFFFC9A3)
private val OnAccent = Color(0xFF111111)
private val Corners = RoundedCornerShape(8.dp)
private val PressMotion = spring<Float>(dampingRatio = 0.45f, stiffness = 500f)
private val TextColorOnPanel = Color(0xFFF5F5F5)
private val QuietTextOnPanel = Color(0xFFB0B8B4)
private val LineColorOnPanel = TextColorOnPanel.copy(alpha = 0.18f)
private val TrackColorOnPanel = TextColorOnPanel.copy(alpha = 0.14f)

@Composable
fun Retro(modifier: Modifier = Modifier) {
    CompositionLocalProvider(
        LocalTextStyle provides TextStyle(
            fontFamily = FontFamily.Monospace,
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
                Title("Garden radio")
                Caption("Channel 7")
            }
            Column(Modifier.padding(vertical = 17.dp), verticalArrangement = Arrangement.spacedBy(17.dp)) {
                Picture("📻", size = 116.dp)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.weight(1f)) {
                        BigValue("98.4", "", size = 40.sp)
                    }
                    Box(Modifier.weight(1f)) {
                        BigValue("7", "Songs left", size = 40.sp)
                    }
                }
                Panel {
                    TitleOnPanel("On air")
                    BigValueOnPanel("21:30", "Until midnight", size = 68.sp)
                    ParagraphOnPanel("We only play songs that rain can sing along to.")
                }
                Paragraph("Send us yours before nine.")
                Panel {
                    Column {
                        Item("🎺", "Brass hour", "With Wilma", "21:30")
                        Line()
                        Item("🎻", "Slow strings", "With Otto", "22:15")
                    }
                }
                TwoSides("Rain", "12", "Sun", "3", size = 40.sp)
                Panel {
                    CenteredLines("We left the light on", "and danced", "the neighbors sang along")
                }
                Column {
                    CheckItem("Water the radio", startsDone = true)
                    CheckItem("Feed the antenna", startsDone = false)
                }
                Panel {
                    Column {
                        HeaderRow("Song", "Time")
                        TableRow("Puddle", "3:20")
                        Line()
                        TableRow("Umbrella", "2:58")
                    }
                }
                Tags("Rain", "Brass")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Message("Play the puddle song!", isMine = false)
                    Message("After the news.", isMine = true)
                }
                Curve(3f, 7f, 2f, 8f, 5f, height = 96.dp)
                Player(46, "1:32", "3:20")
                Panel {
                    PlayerOnPanel(0, "0:00", "4:10")
                }
                Stepper("Volume", 3)
                Panel {
                    StepperOnPanel("Bass", -2)
                }
                KeyRow("1", "2", "3", height = 50.dp)
                Field("Name of your song")
                Panel {
                    FieldOnPanel("Who is it for?")
                    MainButtonOnPanel("Play it next", onClick = {})
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.weight(1f)) {
                        MainButton("Call the studio", onClick = {})
                    }
                    Box(Modifier.weight(1f)) {
                        SecondButton("Not now", onClick = {}, height = 52.dp)
                    }
                }
                Loader("Tuning in")
            }
            Spacer(Modifier.weight(1f))
            NavigationRow("📻" to "Radio", "🎺" to "Songs", "👤" to "Me")
        }
    }
}

@Composable
private fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PanelColor, Corners)
            .border(2.dp, TextColorOnPanel, Corners)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

@Composable
private fun Title(text: String) {
    Text(
        text = text,
        color = PrimaryText,
        fontSize = 30.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
        lineHeight = 36.sp,
        overflow = TextOverflow.Ellipsis,
        maxLines = 3,
    )
}

@Composable
private fun Caption(text: String) {
    Text(
        text = text.uppercase(),
        color = QuietText,
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.1.sp,
        lineHeight = 18.sp,
        overflow = TextOverflow.Ellipsis,
        maxLines = 2,
    )
}

@Composable
private fun Picture(emoji: String, size: Dp) {
    Box(Modifier.fillMaxWidth().height(size), contentAlignment = Alignment.Center) {
        Text(emoji, fontSize = (size.value * 0.72f).sp, lineHeight = (size.value * 0.86f).sp, maxLines = 1)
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
private fun TitleOnPanel(text: String) {
    Text(
        text = text,
        color = Primary,
        fontSize = 30.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
        lineHeight = 36.sp,
        overflow = TextOverflow.Ellipsis,
        maxLines = 3,
    )
}

@Composable
private fun BigValueOnPanel(value: String, caption: String, size: TextUnit, isCentered: Boolean = false) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isCentered) Alignment.CenterHorizontally else Alignment.Start,
    ) {
        Text(
            text = value,
            color = TextColorOnPanel,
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
private fun ParagraphOnPanel(text: String) {
    Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(Modifier.width(4.dp).fillMaxHeight().background(Accent, CircleShape))
        Text(
            text = text,
            modifier = Modifier.padding(vertical = 4.dp),
            color = TextColorOnPanel,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 6,
        )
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
                color = TextColorOnPanel,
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
                color = TextColorOnPanel,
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
    Box(Modifier.fillMaxWidth().height(1.dp).background(LineColorOnPanel))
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
            color = QuietText,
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
            color = Primary,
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
        Modifier.border(2.dp, TextColor, shape)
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
                    color = QuietTextOnPanel,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = if (column > 0 && column == cells.lastIndex) TextAlign.End else TextAlign.Start,
                    lineHeight = 20.sp,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 2,
                )
            }
        }
        Box(Modifier.fillMaxWidth().height(1.5.dp).background(TextColorOnPanel.copy(alpha = 0.5f)))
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
                color = TextColorOnPanel,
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
                    .background(Accent, Corners)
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
private fun Curve(vararg numbers: Float, height: Dp) {
    Canvas(Modifier.fillMaxWidth().height(height)) {
        val points = pointsOf(numbers)
        points.zipWithNext().forEach { (from, to) ->
            drawLine(LineColor, from, to, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
        }
        points.forEach { point -> drawCircle(Primary, radius = 7.dp.toPx(), center = point) }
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
private fun Player(percent: Int, now: String, length: String) {
    Row(
        modifier = Modifier.fillMaxWidth().height(64.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PlayButton()
        Column(Modifier.weight(1f)) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 13.dp)
                    .height(8.dp)
                    .background(TrackColor, CircleShape),
            ) {
                val part = maxOf(percent / 100f, 0.02f)
                Box(Modifier.fillMaxWidth(part).fillMaxHeight().background(Primary, CircleShape))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(now, color = QuietText, fontSize = 13.sp, lineHeight = 18.sp, maxLines = 1)
                Text(length, color = QuietText, fontSize = 13.sp, lineHeight = 18.sp, maxLines = 1)
            }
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
private fun PlayerOnPanel(percent: Int, now: String, length: String) {
    Row(
        modifier = Modifier.fillMaxWidth().height(64.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PlayButton()
        Column(Modifier.weight(1f)) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 13.dp)
                    .height(8.dp)
                    .background(TrackColorOnPanel, CircleShape),
            ) {
                val part = maxOf(percent / 100f, 0.02f)
                Box(Modifier.fillMaxWidth(part).fillMaxHeight().background(Primary, CircleShape))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(now, color = QuietTextOnPanel, fontSize = 13.sp, lineHeight = 18.sp, maxLines = 1)
                Text(length, color = QuietTextOnPanel, fontSize = 13.sp, lineHeight = 18.sp, maxLines = 1)
            }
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
        Row(
            modifier = Modifier.border(2.dp, TextColor, Corners),
            verticalAlignment = Alignment.CenterVertically,
        ) {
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
            .semantics { contentDescription = name },
        contentAlignment = Alignment.Center,
    ) {
        Sign(isPlus = name == "Plus", TextColor)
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
private fun StepperOnPanel(name: String, start: Int) {
    var number by remember { mutableIntStateOf(start) }
    Row(
        modifier = Modifier.fillMaxWidth().height(48.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = name,
            modifier = Modifier.weight(1f),
            color = TextColorOnPanel,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            lineHeight = 24.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
        Row(
            modifier = Modifier.border(2.dp, TextColorOnPanel, Corners),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StepButtonOnPanel("Minus") { number = maxOf(number - 1, minOf(start, 0)) }
            Text(
                text = "$number",
                modifier = Modifier.width(48.dp),
                color = TextColorOnPanel,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 26.sp,
                maxLines = 1,
            )
            StepButtonOnPanel("Plus") { number++ }
        }
    }
}

@Composable
private fun StepButtonOnPanel(name: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .pressable(onClick)
            .semantics { contentDescription = name },
        contentAlignment = Alignment.Center,
    ) {
        Sign(isPlus = name == "Plus", TextColorOnPanel)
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
            .background(Accent, CircleShape)
            .border(2.dp, TextColor, CircleShape)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        val isLong = text.length > 3
        Text(
            text = text,
            color = OnAccent,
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
            .border(2.dp, TextColor, Corners)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = hint,
            color = QuietText,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
    }
}

@Composable
private fun FieldOnPanel(hint: String, height: Dp = 52.dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .border(2.dp, TextColorOnPanel, Corners)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = hint,
            color = QuietTextOnPanel,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
    }
}

@Composable
private fun MainButtonOnPanel(text: String, onClick: () -> Unit, height: Dp = 52.dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .pressable(onClick)
            .border(2.dp, TextColorOnPanel, Corners)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = TextColorOnPanel,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 22.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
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
            .border(2.dp, TextColor, Corners)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = TextColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 22.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
    }
}

@Composable
private fun SecondButton(text: String, onClick: () -> Unit, height: Dp = 34.dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .pressable(onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = TextColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            textDecoration = TextDecoration.Underline,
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
        Canvas(Modifier.fillMaxWidth().height(34.dp)) {
            val line = 7.dp.toPx()
            val start = Offset(line, center.y)
            val width = size.width - 2 * line
            val wave = wavePath(start, width, waveLength = 44.dp.toPx(), waveHeight = 9.dp.toPx(), turn = time)
            drawPath(wave, Primary, style = Stroke(line, cap = StrokeCap.Round, join = StrokeJoin.Round))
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

private fun wavePath(start: Offset, width: Float, waveLength: Float, waveHeight: Float, turn: Float) = Path().apply {
    val steps = (width / 2).toInt().coerceAtLeast(1)
    for (step in 0..steps) {
        val x = width * step / steps
        val y = waveHeight * sin(2 * PI.toFloat() * (x / waveLength - turn))
        if (step == 0) moveTo(start.x, start.y + y) else lineTo(start.x + x, start.y + y)
    }
}

@Composable
private fun NavigationRow(vararg items: Pair<String, String>, height: Dp = 68.dp) {
    var pickedIndex by remember { mutableIntStateOf(0) }
    Row(Modifier.fillMaxWidth().height(height).selectableGroup().padding(horizontal = 4.dp)) {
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
                    Modifier
                        .size(width = 36.dp, height = 4.dp)
                        .background(if (isPicked) Primary else Color.Transparent, CircleShape),
                )
                Box(Modifier.height(32.dp), contentAlignment = Alignment.Center) {
                    Text(icon, color = TextColor, fontSize = 19.sp, lineHeight = 23.sp, maxLines = 1)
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

@Composable
private fun Modifier.picked(isPicked: Boolean, role: Role, onPick: () -> Unit): Modifier {
    val interaction = remember { MutableInteractionSource() }
    return smallerWhilePressed(interaction)
        .selectable(isPicked, interaction, indication = null, role = role, onClick = onPick)
}

@Preview(widthDp = 360, heightDp = 740)
@Composable
private fun RetroPreview() {
    Retro()
}
