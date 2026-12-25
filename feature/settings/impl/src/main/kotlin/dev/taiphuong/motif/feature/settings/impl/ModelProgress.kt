package dev.taiphuong.motif.feature.settings.impl

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.taiphuong.motif.core.designsystem.MotifBusyProgressBar
import dev.taiphuong.motif.core.designsystem.MotifProgressBar
import dev.taiphuong.motif.domain.generation.ModelItem
import dev.taiphuong.motif.domain.generation.ModelState

@Composable
internal fun ModelProgress(item: ModelItem) {
    val savedBytes = item.state.savedBytesOnBar()
    when {
        item.state == ModelState.Checking -> MotifBusyProgressBar(Modifier.fillMaxWidth())

        savedBytes != null -> MotifProgressBar(
            fraction = savedBytes.toFloat() / item.info.sizeBytes,
            isWaving = item.state is ModelState.Downloading,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private fun ModelState.savedBytesOnBar(): Long? = when (this) {
    is ModelState.NotInstalled -> savedBytes.takeIf { it > 0 }
    is ModelState.WaitingForWifi -> savedBytes
    is ModelState.Downloading -> savedBytes
    is ModelState.Failed -> savedBytes.takeIf { it > 0 }
    ModelState.Checking, ModelState.Ready -> null
}
