package dev.taiphuong.motif.feature.onboarding.impl.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import dev.taiphuong.motif.core.designsystem.component.ColorClouds
import dev.taiphuong.motif.core.designsystem.component.MessageHost

@Composable
internal fun ScaffoldWithClouds(
    snackbarHostState: SnackbarHostState,
    bottomBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    Box {
        ColorClouds(Modifier.matchParentSize())
        Scaffold(
            bottomBar = bottomBar,
            snackbarHost = { MessageHost(snackbarHostState) },
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            contentWindowInsets = WindowInsets.safeDrawing,
            content = content,
        )
    }
}
