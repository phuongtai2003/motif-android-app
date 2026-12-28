package dev.taiphuong.motif.feature.library.impl.collectionlist

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import dev.taiphuong.motif.core.designsystem.MotifTheme

internal fun ComposeContentTestRule.showCollectionListWithSecondFrame(
    state: CollectionListUiState,
    darkTheme: Boolean,
) {
    val drawnFrame = mutableIntStateOf(0)
    setContent {
        MotifTheme(darkTheme = darkTheme) {
            CollectionListScreen(
                state = state,
                onShowSaved = {},
                onCollectionClick = {},
                onNewCollection = {},
                onCreate = {},
                onNamingDismiss = {},
                modifier = Modifier.drawBehind { drawnFrame.intValue },
            )
        }
    }
    waitForIdle()
    drawnFrame.intValue++
    waitForIdle()
}
