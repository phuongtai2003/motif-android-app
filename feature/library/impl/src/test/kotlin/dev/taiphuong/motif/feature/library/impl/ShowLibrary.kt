package dev.taiphuong.motif.feature.library.impl

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import dev.taiphuong.motif.core.designsystem.MotifTheme

internal fun ComposeContentTestRule.showLibraryWithSecondFrame(state: LibraryUiState, darkTheme: Boolean) {
    val drawnFrame = mutableIntStateOf(0)
    setContent {
        MotifTheme(darkTheme = darkTheme) {
            LibraryScreen(
                state = state,
                onDesignClick = {},
                onSavedChange = { _, _ -> },
                onTagSelect = {},
                modifier = Modifier.drawBehind { drawnFrame.intValue },
            )
        }
    }
    waitForIdle()
    drawnFrame.intValue++
    waitForIdle()
}
