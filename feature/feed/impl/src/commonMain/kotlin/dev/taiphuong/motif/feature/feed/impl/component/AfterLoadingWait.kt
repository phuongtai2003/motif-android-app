package dev.taiphuong.motif.feature.feed.impl.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay

private val LoadingWait = 300.milliseconds

@Composable
internal fun AfterLoadingWait(before: @Composable () -> Unit = {}, content: @Composable () -> Unit) {
    val isWaitOver by produceState(initialValue = false) {
        delay(LoadingWait)
        value = true
    }
    if (isWaitOver) content() else before()
}
