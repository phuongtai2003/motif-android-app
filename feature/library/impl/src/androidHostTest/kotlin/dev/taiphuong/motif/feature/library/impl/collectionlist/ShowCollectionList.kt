package dev.taiphuong.motif.feature.library.impl.collectionlist

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.test.junit4.ComposeContentTestRule

internal fun ComposeContentTestRule.showCollectionListWithSecondFrame(
    state: CollectionListUiState,
    darkTheme: Boolean,
) {
    val drawnFrame = mutableIntStateOf(0)
    setContent {
        CollectionListPicture(state, darkTheme, Modifier.drawBehind { drawnFrame.intValue })
    }
    waitForIdle()
    drawnFrame.intValue++
    waitForIdle()
}
