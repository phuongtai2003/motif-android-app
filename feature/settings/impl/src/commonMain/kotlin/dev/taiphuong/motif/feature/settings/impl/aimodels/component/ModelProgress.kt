package dev.taiphuong.motif.feature.settings.impl.aimodels.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.taiphuong.motif.core.designsystem.component.MotifBusyProgressBar
import dev.taiphuong.motif.core.designsystem.component.MotifProgressBar
import dev.taiphuong.motif.domain.generation.repository.ModelItem
import dev.taiphuong.motif.domain.generation.repository.ModelState
import dev.taiphuong.motif.feature.settings.impl.aimodels.partialBytes

@Composable
internal fun ModelProgress(item: ModelItem) {
    val savedBytes = item.state.partialBytes()
    when {
        item.state == ModelState.Checking -> MotifBusyProgressBar(Modifier.fillMaxWidth())

        savedBytes != null -> MotifProgressBar(
            fraction = savedBytes.toFloat() / item.info.sizeBytes,
            isWaving = item.state is ModelState.Downloading,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
