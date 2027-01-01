package exported.brutalist

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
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

private val Background = Color(0xFFFFD8C2)
private val PanelColor = Color(0xFF3A150A)
private val TextColor = Color(0xFF3A150A)
private val QuietText = Color(0xFF714A3B)
private val Primary = Color(0xFFC2410C)
private val OnPrimary = Color(0xFFF5F5F5)
private val Accent = Color(0xFFE8587A)
private val OnAccent = Color(0xFF111111)
private val FillColor = Color(0xFF3A150A)
private val FillText = Color(0xFFF5F5F5)
private val QuietOnFill = Color(0xFFBBACA7)
private val Corners = RoundedCornerShape(2.dp)
private val HeaderCorners = RoundedCornerShape(1.dp)
private val BoxCorners = RoundedCornerShape(0.8.dp)
private val PressMotion = spring<Float>(dampingRatio = 0.45f, stiffness = 500f)
private val TextColorOnPanel = Color(0xFFF5F5F5)
private val LineColorOnPanel = TextColorOnPanel.copy(alpha = 0.18f)
private val FillColorOnPanel = Color(0x8CFFD8C2)

@Composable
fun Brutalist(modifier: Modifier = Modifier) {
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
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Caption("Third quarter")
                Title("Sales went up")
            }
            Column(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                BigValue("1.2 M", "Euro", size = 68.sp, isCentered = true)
                Panel {
                    Caption("By region")
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ItemOnPanel("🏙️", "North", "Two new shops", "58")
                        ItemOnPanel("🌊", "South", "One closed", "55")
                    }
                    Column {
                        CheckItemOnPanel("Report sent", startsDone = true)
                        CheckItemOnPanel("Call the south", startsDone = false)
                    }
                }
                Item("🏆", "Best week", "In August", "31")
                CheckItem("Plan the winter", startsDone = false)
                Panel {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.width(76.dp)) {
                            Picture("📈", size = 76.dp)
                        }
                        Box(Modifier.weight(1f)) {
                            BigValueOnPanel("12 %", "More than last year", size = 40.sp)
                        }
                    }
                }
                Paragraph("Three shops opened, one closed.")
                Panel {
                    ParagraphOnPanel("The next report comes in January.")
                }
                TwoSides("North", "58", "South", "55", size = 40.sp)
                CenteredLines("Next quarter", "we open in the harbor", "and stay there")
                Column {
                    HeaderRow("Shop", "Sales")
                    TableRow("Harbor", "31")
                }
                Panel {
                    Column {
                        TableRowOnPanel("Old town", "27")
                        Line()
                        TableRowOnPanel("Station", "12")
                    }
                }
                Tags("Shops", "2026")
                Panel {
                    TagsOnPanel("Plan", "Winter")
                }
                Message("Are these numbers final?", isMine = false)
                Panel {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MessageOnPanel("And the south?", isMine = false)
                        MessageOnPanel("It recovers.", isMine = true)
                    }
                }
            }
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PanelColor, Corners)
            .border(4.dp, TextColorOnPanel, Corners)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp),
        content = content,
    )
}

@Composable
private fun Caption(text: String) {
    Text(
        text = text,
        modifier = Modifier.background(Accent, CircleShape).padding(horizontal = 12.dp, vertical = 5.dp),
        color = OnAccent,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 18.sp,
        overflow = TextOverflow.Ellipsis,
        maxLines = 1,
    )
}

@Composable
private fun Title(text: String) {
    Text(
        text = text,
        modifier = Modifier.background(Primary, Corners).padding(horizontal = 14.dp, vertical = 8.dp),
        color = OnPrimary,
        fontSize = 30.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
        lineHeight = 36.sp,
        overflow = TextOverflow.Ellipsis,
        maxLines = 2,
    )
}

@Composable
private fun BigValue(value: String, caption: String, size: TextUnit, isCentered: Boolean = false) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Primary, Corners)
            .border(4.dp, TextColor, Corners)
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = if (isCentered) Alignment.CenterHorizontally else Alignment.Start,
    ) {
        Text(
            text = value,
            color = OnPrimary,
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
                color = OnPrimary,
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
private fun ItemOnPanel(emoji: String, title: String, detail: String = "", value: String = "") {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(FillColorOnPanel, Corners)
            .border(4.dp, TextColorOnPanel, Corners)
            .padding(horizontal = 14.dp, vertical = 12.dp),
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
                    color = TextColor,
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
private fun CheckItemOnPanel(text: String, startsDone: Boolean) {
    var isDone by remember { mutableStateOf(startsDone) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggled(isDone, Role.Checkbox) { isDone = it }
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CheckBoxOnPanel(isDone, BoxCorners)
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            color = TextColorOnPanel,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 2,
        )
    }
}

@Composable
private fun CheckBoxOnPanel(isDone: Boolean, shape: Shape) {
    val look = if (isDone) {
        Modifier.background(Primary, shape)
    } else {
        Modifier.border(4.dp, TextColorOnPanel, shape)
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
                drawPath(mark, TextColorOnPanel, style = stroke)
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
private fun Item(emoji: String, title: String, detail: String = "", value: String = "") {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(FillColor, Corners)
            .border(4.dp, TextColor, Corners)
            .padding(horizontal = 14.dp, vertical = 12.dp),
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
                color = FillText,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 20.sp,
                overflow = TextOverflow.Ellipsis,
                maxLines = 2,
            )
            if (detail.isNotEmpty()) {
                Text(
                    text = detail,
                    color = QuietOnFill,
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
                color = FillText,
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
        Modifier.border(4.dp, TextColor, shape)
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
private fun Picture(emoji: String, size: Dp) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(size)
                .background(Accent, CircleShape)
                .border(4.dp, TextColorOnPanel, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(emoji, fontSize = (size.value * 0.5f).sp, lineHeight = (size.value * 0.6f).sp, maxLines = 1)
        }
    }
}

@Composable
private fun BigValueOnPanel(value: String, caption: String, size: TextUnit, isCentered: Boolean = false) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Primary, Corners)
            .border(4.dp, TextColorOnPanel, Corners)
            .padding(horizontal = 20.dp, vertical = 18.dp),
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
                color = TextColorOnPanel,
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
private fun ParagraphOnPanel(text: String) {
    Text(
        text = text,
        color = TextColorOnPanel,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        overflow = TextOverflow.Ellipsis,
        maxLines = 6,
    )
}

@Composable
private fun TwoSides(firstName: String, first: String, secondName: String, second: String, size: TextUnit) {
    Row(Modifier.height(118.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Side(firstName, first, size, OnPrimary, Modifier.weight(1f).background(Primary, Corners))
        Side(secondName, second, size, OnAccent, Modifier.weight(1f).background(Accent, Corners))
    }
}

@Composable
private fun Side(name: String, number: String, size: TextUnit, color: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .border(4.dp, TextColor, Corners)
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
private fun CenteredLines(first: String, large: String, last: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        QuietLine(first)
        Text(
            text = large,
            modifier = Modifier.background(Primary, Corners).padding(horizontal = 16.dp, vertical = 8.dp),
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
        color = QuietText,
        fontSize = 17.sp,
        textAlign = TextAlign.Center,
        lineHeight = 26.sp,
        overflow = TextOverflow.Ellipsis,
        maxLines = 2,
    )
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
private fun HeaderRowOnPanel(vararg cells: String) {
    Row(
        modifier = Modifier.background(Primary, HeaderCorners).padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        cells.forEachIndexed { column, cell ->
            Text(
                text = cell,
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                color = TextColorOnPanel,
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
private fun TableRowOnPanel(vararg cells: String) {
    Row(
        modifier = Modifier.padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        cells.forEachIndexed { column, cell ->
            Text(
                text = cell,
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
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
private fun Line() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(LineColorOnPanel))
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
                    .border(4.dp, TextColor, Corners)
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
private fun TagsOnPanel(vararg words: String) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        words.forEach { word ->
            Text(
                text = word,
                modifier = Modifier
                    .border(4.dp, TextColorOnPanel, Corners)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                color = TextColorOnPanel,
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
    val bubble = if (isMine) {
        Modifier.background(Primary, Corners)
    } else {
        Modifier
            .background(FillColor, Corners)
            .border(4.dp, TextColor, Corners)
    }
    Box(Modifier.fillMaxWidth(), contentAlignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart) {
        Text(
            text = text,
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .wrapContentWidth(if (isMine) Alignment.End else Alignment.Start)
                .then(bubble)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            color = if (isMine) OnPrimary else FillText,
            fontSize = 15.sp,
            lineHeight = 21.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 4,
        )
    }
}

@Composable
private fun MessageOnPanel(text: String, isMine: Boolean) {
    val bubble = if (isMine) {
        Modifier.background(Primary, Corners)
    } else {
        Modifier
            .background(FillColorOnPanel, Corners)
            .border(4.dp, TextColorOnPanel, Corners)
    }
    Box(Modifier.fillMaxWidth(), contentAlignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart) {
        Text(
            text = text,
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .wrapContentWidth(if (isMine) Alignment.End else Alignment.Start)
                .then(bubble)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            color = if (isMine) TextColorOnPanel else TextColor,
            fontSize = 15.sp,
            lineHeight = 21.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 4,
        )
    }
}

@Preview(widthDp = 360, heightDp = 740)
@Composable
private fun BrutalistPreview() {
    Brutalist()
}
