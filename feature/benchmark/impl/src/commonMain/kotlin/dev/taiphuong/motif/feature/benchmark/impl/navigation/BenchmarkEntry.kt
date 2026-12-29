package dev.taiphuong.motif.feature.benchmark.impl.navigation

import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.keepScreenOn
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.benchmark.api.BenchmarkNavKey
import dev.taiphuong.motif.feature.benchmark.impl.BenchmarkScreen
import dev.taiphuong.motif.feature.benchmark.impl.BenchmarkViewModel
import dev.taiphuong.motif.feature.benchmark.impl.component.LeaveAppEffect
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.benchmarkEntry(navigator: Navigator) {
    entry<BenchmarkNavKey> {
        val viewModel = koinViewModel<BenchmarkViewModel>()
        val state by viewModel.state.collectAsStateWithLifecycle()

        LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refreshModels() }
        LeaveAppEffect(onLeave = viewModel::cancel)

        BenchmarkScreen(
            state = state,
            onBack = {
                viewModel.cancel()
                navigator.goBack()
            },
            onModelPick = viewModel::pick,
            onMultiTokenPredictionChange = viewModel::setMultiTokenPrediction,
            onReplyFormatChange = viewModel::setReplyFormat,
            onRun = viewModel::run,
            onCancel = viewModel::cancel,
            modifier = if (state.isRunning) Modifier.keepScreenOn() else Modifier,
        )
    }
}
