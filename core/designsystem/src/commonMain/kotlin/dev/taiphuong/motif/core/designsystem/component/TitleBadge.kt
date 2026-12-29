package dev.taiphuong.motif.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp

private const val TITLE_TILT_DEGREES = -3f
private val TitleTiltRoom = 4.dp

@Composable
fun TitleBadge(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineMediumEmphasized,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = modifier
            .padding(vertical = TitleTiltRoom)
            .rotate(TITLE_TILT_DEGREES)
            .background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.large)
            .padding(horizontal = 16.dp, vertical = 4.dp),
    )
}
