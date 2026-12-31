package dev.taiphuong.motif.feature.library.impl.history

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.ui.DesignCell

internal fun ComposeContentTestRule.showHistoryWithSecondFrame(
    cells: List<DesignCell>,
    darkTheme: Boolean,
    selectedDesign: DesignId? = null,
) {
    val drawnFrame = mutableIntStateOf(0)
    setContent {
        HistoryPicture(cells, darkTheme, Modifier.drawBehind { drawnFrame.intValue }, selectedDesign)
    }
    waitForIdle()
    drawnFrame.intValue++
    waitForIdle()
}
