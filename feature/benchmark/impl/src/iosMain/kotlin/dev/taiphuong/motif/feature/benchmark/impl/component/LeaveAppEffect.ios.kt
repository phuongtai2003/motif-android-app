package dev.taiphuong.motif.feature.benchmark.impl.component

import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

@Composable
internal actual fun LeaveAppEffect(onLeave: () -> Unit) = LifecycleEventEffect(Lifecycle.Event.ON_STOP) { onLeave() }
