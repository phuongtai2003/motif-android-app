package dev.taiphuong.motif.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalViewConfiguration
import kotlinx.coroutines.delay

@Composable
fun <Tap> withoutDoubleTaps(shown: Any?, onTap: (Tap) -> Unit): (Tap) -> Unit {
    val doubleTapMillis = LocalViewConfiguration.current.doubleTapTimeoutMillis
    var shownThatTakesTaps by remember { mutableStateOf(shown) }
    LaunchedEffect(shown) {
        delay(doubleTapMillis)
        shownThatTakesTaps = shown
    }
    return { tap -> if (shown == shownThatTakesTaps) onTap(tap) }
}
