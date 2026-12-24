package dev.taiphuong.motif.feature.benchmark.impl

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.benchmark.api.BenchmarkNavKey

fun EntryProviderScope<NavKey>.benchmarkEntry(navigator: Navigator) {
    entry<BenchmarkNavKey> {
        val viewModel = hiltViewModel<BenchmarkViewModel>()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val context = LocalContext.current
        val view = LocalView.current

        LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refreshModels() }
        LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
            if (context.findActivity()?.isChangingConfigurations != true) viewModel.cancel()
        }
        DisposableEffect(view, state.isRunning) {
            view.keepScreenOn = state.isRunning
            onDispose { view.keepScreenOn = false }
        }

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
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
