package dev.taiphuong.motif.core.render.templates

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.designsystem.glassBlur
import dev.taiphuong.motif.core.designsystem.glassSource
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.Slots
import dev.taiphuong.motif.core.render.part

@Composable
internal fun MusicCard03(t: DesignTokens, s: Slots) {
    var playing by remember { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = t.press,
        label = "press",
    )
    val cardShape = RoundedCornerShape(t.radius)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .part("bg")
                .glassSource()
                .background(t.bg),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier
                    .offset(x = 90.dp, y = (-120).dp)
                    .size(260.dp)
                    .background(t.accent.copy(alpha = 0.55f), CircleShape),
            )
        }
        Column(
            Modifier
                .padding(horizontal = 32.dp)
                .widthIn(max = 320.dp)
                .fillMaxWidth()
                .part("surface", "surfaceAlpha", "radius", "blur", "space")
                .glassBlur(t.blur, cardShape)
                .background(t.surface.copy(alpha = t.surfaceAlpha), cardShape)
                .padding(t.space),
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .part("primary", "accent")
                    .background(
                        Brush.linearGradient(listOf(t.primary, t.accent)),
                        RoundedCornerShape(t.radius * 0.7f),
                    ),
            )
            Spacer(Modifier.height(t.space))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(
                    Modifier
                        .weight(1f)
                        .part("text", "font"),
                ) {
                    Text(
                        text = s["title"],
                        color = t.text,
                        fontFamily = t.font,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = s["subtitle"],
                        color = t.text,
                        fontFamily = t.font,
                        fontSize = 14.sp,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .part("primary", "pressEase", "pressDuration")
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .background(t.primary, CircleShape)
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            role = Role.Button,
                        ) { playing = !playing }
                        .semantics { contentDescription = if (playing) "Pause" else "Play" },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (playing) "❚❚" else "▶",
                        color = t.onPrimary,
                        fontSize = 20.sp,
                        modifier = Modifier.clearAndSetSemantics { },
                    )
                }
            }
        }
    }
}
