package dev.taiphuong.motif.core.render.templates

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.designsystem.glassBlur
import dev.taiphuong.motif.core.designsystem.glassSource
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.Slots
import dev.taiphuong.motif.core.render.part

@Composable
internal fun Sampler01(t: DesignTokens, s: Slots) {
    var checked by remember { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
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
                    .offset(x = (-90).dp, y = (-110).dp)
                    .size(220.dp)
                    .background(t.accent.copy(alpha = 0.7f), CircleShape),
            )
        }
        Column(
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .widthIn(max = 320.dp)
                .fillMaxWidth()
                .part("surface", "surfaceAlpha", "radius", "blur", "space", "borderWidth")
                .glassBlur(t.blur, cardShape)
                .background(t.surface.copy(alpha = t.surfaceAlpha), cardShape)
                .then(if (t.borderWidth > 0.dp) Modifier.border(t.borderWidth, t.text, cardShape) else Modifier)
                .padding(t.space),
            verticalArrangement = Arrangement.spacedBy(t.space),
        ) {
            Box(
                Modifier
                    .size(width = 72.dp, height = 8.dp)
                    .part("primary", "accent")
                    .background(Brush.horizontalGradient(listOf(t.primary, t.accent)), RoundedCornerShape(t.radius)),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .part("text", "font"),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = s["title"],
                    color = t.text,
                    fontFamily = t.font,
                    fontSize = 22.sp,
                    lineHeight = 28.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = s["body"],
                    color = t.text,
                    fontFamily = t.font,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .part("accent"),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                repeat(3) {
                    Box(
                        Modifier
                            .size(10.dp)
                            .background(t.accent, CircleShape),
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .part("primary", "pressEase", "pressDuration")
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .background(t.primary, RoundedCornerShape(t.radius * 0.7f))
                    .toggleable(
                        value = checked,
                        interactionSource = interaction,
                        indication = null,
                        role = Role.Checkbox,
                    ) { checked = it }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (checked) {
                    Text(
                        text = "✓",
                        color = t.onPrimary,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clearAndSetSemantics { },
                    )
                }
                Text(
                    text = s["action"],
                    color = t.onPrimary,
                    fontFamily = t.font,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
