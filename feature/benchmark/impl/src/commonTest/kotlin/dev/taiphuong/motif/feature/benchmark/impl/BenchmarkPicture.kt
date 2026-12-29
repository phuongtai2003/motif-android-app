package dev.taiphuong.motif.feature.benchmark.impl

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme

@Composable
internal fun BenchmarkPicture(state: BenchmarkUiState, darkTheme: Boolean, modifier: Modifier = Modifier) {
    MotifTheme(darkTheme = darkTheme) {
        BenchmarkScreen(
            state = state,
            onBack = {},
            onModelPick = {},
            onMultiTokenPredictionChange = {},
            onReplyFormatChange = {},
            onRun = {},
            onCancel = {},
            modifier = modifier,
        )
    }
}
