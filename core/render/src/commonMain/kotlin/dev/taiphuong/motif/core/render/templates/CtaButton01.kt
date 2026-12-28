package dev.taiphuong.motif.core.render.templates

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.Slots
import dev.taiphuong.motif.core.render.part

@Composable
internal fun CtaButton01(t: DesignTokens, s: Slots) {
    val mainInteraction = remember { MutableInteractionSource() }
    val mainPressed by mainInteraction.collectIsPressedAsState()
    val mainScale by animateFloatAsState(
        targetValue = if (mainPressed) 0.94f else 1f,
        animationSpec = t.press,
        label = "main press",
    )
    val secondInteraction = remember { MutableInteractionSource() }
    val secondPressed by secondInteraction.collectIsPressedAsState()
    val secondScale by animateFloatAsState(
        targetValue = if (secondPressed) 0.94f else 1f,
        animationSpec = t.press,
        label = "second press",
    )
    val buttonShape = RoundedCornerShape(t.radius)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .part("bg")
            .background(t.bg),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .widthIn(max = 320.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .part("primary", "radius", "space", "borderWidth", "pressEase", "pressDuration")
                    .graphicsLayer {
                        scaleX = mainScale
                        scaleY = mainScale
                    }
                    .background(t.primary, buttonShape)
                    .then(if (t.borderWidth > 0.dp) Modifier.border(t.borderWidth, t.text, buttonShape) else Modifier)
                    .clickable(
                        interactionSource = mainInteraction,
                        indication = null,
                        role = Role.Button,
                    ) { }
                    .padding(t.space),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(10.dp)
                        .part("accent")
                        .background(t.accent, CircleShape),
                )
                Text(
                    text = s["label"],
                    color = t.onPrimary,
                    fontFamily = t.font,
                    fontSize = 17.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .part("font"),
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .part("surface", "surfaceAlpha", "radius", "space", "borderWidth", "pressEase", "pressDuration")
                    .graphicsLayer {
                        scaleX = secondScale
                        scaleY = secondScale
                    }
                    .background(t.surface.copy(alpha = t.surfaceAlpha), buttonShape)
                    .then(if (t.borderWidth > 0.dp) Modifier.border(t.borderWidth, t.text, buttonShape) else Modifier)
                    .clickable(
                        interactionSource = secondInteraction,
                        indication = null,
                        role = Role.Button,
                    ) { }
                    .padding(t.space),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = s["secondary"],
                    color = t.text,
                    fontFamily = t.font,
                    fontSize = 17.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .part("text", "font"),
                )
            }
        }
    }
}
