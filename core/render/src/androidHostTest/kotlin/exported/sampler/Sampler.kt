// Blur: dev.chrisbanes.haze:haze-blur:2.3.0

package exported.sampler

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

private val Background = Color(0xFFEEF1F6)
private val PanelColor = Color(0xB3FFFFFF)
private val TextColor = Color(0xFF1B1F2A)
private val Primary = Color(0xFF3D5AFE)
private val OnPrimary = Color(0xFFF5F5F5)
private val Accent = Color(0xFFFF7A59)
private val Corners = RoundedCornerShape(20.dp)
private val InnerCorners = RoundedCornerShape(14.dp)
private val PressMotion = spring<Float>(dampingRatio = 0.45f, stiffness = 500f)

@Composable
fun SampleCard(modifier: Modifier = Modifier) {
    CompositionLocalProvider(
        LocalTextStyle provides TextStyle(
            fontFamily = FontFamily.SansSerif,
            letterSpacing = 0.5.sp,
            lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
        ),
    ) {
        val haze = rememberHazeState()
        Box(modifier.fillMaxSize().clipToBounds(), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(haze)
                    .background(Background),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .offset(x = (-90).dp, y = (-110).dp)
                        .size(220.dp)
                        .background(Accent.copy(alpha = 0.7f), CircleShape),
                )
            }
            Column(
                modifier = Modifier
                    .padding(horizontal = 32.dp)
                    .widthIn(max = 320.dp)
                    .fillMaxWidth()
                    .blurred(haze)
                    .background(PanelColor, Corners)
                    .border(1.dp, TextColor, Corners)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Box(
                    Modifier
                        .size(width = 72.dp, height = 8.dp)
                        .background(Brush.horizontalGradient(listOf(Primary, Accent)), Corners),
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Weekend Plans",
                        color = TextColor,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 28.sp,
                    )
                    Text(
                        text = "Three friends, two bikes and a ferry that leaves at nine.",
                        color = TextColor,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) { Box(Modifier.size(10.dp).background(Accent, CircleShape)) }
                }
                CheckButton("Count me in")
            }
        }
    }
}

@Composable
private fun CheckButton(text: String) {
    var isChecked by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggled(isChecked, Role.Checkbox) { isChecked = it }
            .background(Primary, InnerCorners)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isChecked) {
            Text(
                text = "✓",
                modifier = Modifier.clearAndSetSemantics { },
                color = OnPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 22.sp,
            )
        }
        Text(
            text = text,
            color = OnPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp,
        )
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
    val scale by animateFloatAsState(if (isPressed) 0.94f else 1f, PressMotion)
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

private fun Modifier.blurred(haze: HazeState) = clip(Corners).hazeBlur(
    input = HazeInput.Backdrop(haze),
    style = HazeBlurStyle {
        blurRadius(16.dp)
        noiseFactor(0f)
    },
)

@Preview(widthDp = 360, heightDp = 450)
@Composable
private fun SampleCardPreview() {
    SampleCard()
}
