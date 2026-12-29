package dev.taiphuong.motif.shared.pane

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.Sticker
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.shared.Res
import dev.taiphuong.motif.shared.pick_a_design
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

private val StickerSize = 96.dp
internal val PickADesignWait = 500.milliseconds

@Composable
internal fun PickADesign(modifier: Modifier = Modifier) {
    val isWaitOver by produceState(initialValue = false) {
        delay(PickADesignWait)
        value = true
    }
    if (isWaitOver) StickerWithText(modifier)
}

@Composable
private fun StickerWithText(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().safeDrawingPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Sticker(StickerShape.GHOST, MaterialTheme.colorScheme.primaryContainer, Modifier.size(StickerSize))
        Text(
            text = stringResource(Res.string.pick_a_design),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
