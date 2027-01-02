package dev.taiphuong.motif.feature.widget.impl.designoftheday

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.feature.widget.impl.savedDesigns

internal val sevenDesigns = DesignOfTheDayUiState(designs = savedDesigns)
internal val noDesign = DesignOfTheDayUiState(designs = emptyList())
internal val stepsByHand = sevenDesigns.copy(isByHand = true)

@Composable
internal fun DesignOfTheDaySheetPicture(state: DesignOfTheDayUiState, darkTheme: Boolean) {
    MotifTheme(darkTheme = darkTheme) {
        Surface(Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surfaceContainerLow) {
            DesignOfTheDayContent(state, remember { SnackbarHostState() }, onIntent = {})
        }
    }
}
