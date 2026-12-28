package dev.taiphuong.motif.feature.library.impl.saved

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import dev.taiphuong.motif.core.model.DesignId

internal fun ComposeContentTestRule.showLibraryWithSecondFrame(
    state: LibraryUiState,
    darkTheme: Boolean,
    selectedDesign: DesignId? = null,
) {
    val drawnFrame = mutableIntStateOf(0)
    setContent {
        LibraryPicture(state, darkTheme, Modifier.drawBehind { drawnFrame.intValue }, selectedDesign)
    }
    waitForIdle()
    drawnFrame.intValue++
    waitForIdle()
}
