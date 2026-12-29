package dev.taiphuong.motif.core.designsystem.pick

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.component.IconSticker
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.core.designsystem.text.WholeWordsAutoSize
import dev.taiphuong.motif.core.designsystem.text.withRelativeLineHeight

private const val OFF_ALPHA = 0.38f
private val PickedOutline = 3.dp
private val CheckSize = 24.dp
private val SmallestNameSize = 9.sp

@Composable
fun PickCard(
    name: String,
    isPicked: Boolean,
    onPickedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    picture: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val outline by animateColorAsState(
        targetValue = if (isPicked) colors.primary else colors.primary.copy(alpha = 0f),
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
    )
    Surface(
        checked = isPicked,
        onCheckedChange = onPickedChange,
        modifier = modifier
            .sizeIn(minWidth = 96.dp, minHeight = 48.dp)
            .alpha(if (enabled) 1f else OFF_ALPHA)
            .semantics { role = Role.Checkbox },
        enabled = enabled,
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainer,
        border = BorderStroke(PickedOutline, outline),
    ) {
        Box {
            Column(
                modifier = Modifier.align(Alignment.Center).padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                picture()
                PickName(name)
            }
            PickCheck(isPicked, Modifier.align(Alignment.TopEnd).padding(4.dp))
        }
    }
}

@Composable
private fun PickName(name: String) {
    val style = MaterialTheme.typography.labelLarge
    Text(
        text = name,
        modifier = Modifier
            .heightIn(min = with(LocalDensity.current) { style.lineHeight.toDp() })
            .wrapContentHeight(),
        autoSize = WholeWordsAutoSize(minFontSize = SmallestNameSize, maxFontSize = style.fontSize),
        overflow = TextOverflow.Ellipsis,
        maxLines = 1,
        style = style.withRelativeLineHeight(),
    )
}

@Composable
private fun PickCheck(isPicked: Boolean, modifier: Modifier = Modifier) {
    val scale by animateFloatAsState(
        targetValue = if (isPicked) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
    )
    IconSticker(
        icon = MotifIcons.Check,
        shape = StickerShape.COOKIE,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.size(CheckSize).graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
    )
}
