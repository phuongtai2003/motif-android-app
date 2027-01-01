// Blur: dev.chrisbanes.haze:haze-blur:2.3.0

package exported.music

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

private val Background = Color(0xFF1B1740)
private val PanelColor = Color(0x24FFFFFF)
private val TextColor = Color(0xFFFFFFFF)
private val Primary = Color(0xFF6C5CE7)
private val Accent = Color(0xFFFF8FB1)
private val Corners = RoundedCornerShape(28.dp)
private val InnerCorners = RoundedCornerShape(19.6.dp)
private val PressMotion = spring<Float>(dampingRatio = 0.45f, stiffness = 500f)

@Composable
fun MusicPlayerCard(modifier: Modifier = Modifier) {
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
                        .offset(x = 90.dp, y = (-120).dp)
                        .size(260.dp)
                        .background(Accent.copy(alpha = 0.55f), CircleShape),
                )
            }
            Column(
                Modifier
                    .padding(horizontal = 32.dp)
                    .widthIn(max = 320.dp)
                    .fillMaxWidth()
                    .blurred(haze)
                    .background(PanelColor, Corners)
                    .padding(20.dp),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .background(Brush.linearGradient(listOf(Primary, Accent)), InnerCorners),
                )
                Spacer(Modifier.height(20.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "Midnight Player",
                            color = TextColor,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 24.sp,
                        )
                        Text(
                            text = "Low Tide Radio",
                            color = TextColor,
                            fontSize = 14.sp,
                            lineHeight = 24.sp,
                        )
                    }
                    PlayButton()
                }
            }
        }
    }
}

@Composable
private fun PlayButton() {
    var isPlaying by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .size(56.dp)
            .pressable { isPlaying = !isPlaying }
            .background(Primary, CircleShape)
            .semantics { contentDescription = if (isPlaying) "Pause" else "Play" },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (isPlaying) "❚❚" else "▶",
            modifier = Modifier.clearAndSetSemantics { },
            color = TextColor,
            fontSize = 20.sp,
            lineHeight = 24.sp,
        )
    }
}

@Composable
private fun Modifier.pressable(onClick: () -> Unit): Modifier {
    val interaction = remember { MutableInteractionSource() }
    return smallerWhilePressed(interaction)
        .clickable(interaction, indication = null, role = Role.Button, onClick = onClick)
}

@Composable
private fun Modifier.smallerWhilePressed(interaction: InteractionSource): Modifier {
    val isPressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.88f else 1f, PressMotion)
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

private fun Modifier.blurred(haze: HazeState) = clip(Corners).hazeBlur(
    input = HazeInput.Backdrop(haze),
    style = HazeBlurStyle {
        blurRadius(24.dp)
        noiseFactor(0f)
    },
)

@Preview(widthDp = 360, heightDp = 450)
@Composable
private fun MusicPlayerCardPreview() {
    MusicPlayerCard()
}
