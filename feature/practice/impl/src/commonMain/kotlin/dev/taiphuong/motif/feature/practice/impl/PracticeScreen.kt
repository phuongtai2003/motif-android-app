package dev.taiphuong.motif.feature.practice.impl

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.taiphuong.motif.core.designsystem.component.ColorClouds
import dev.taiphuong.motif.core.designsystem.component.MessageHost
import dev.taiphuong.motif.core.designsystem.component.showMessage
import dev.taiphuong.motif.core.designsystem.withoutDoubleTaps
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.navigation.CollectEffects
import dev.taiphuong.motif.feature.practice.impl.component.EmptyPractice
import dev.taiphuong.motif.feature.practice.impl.component.GuessParts
import dev.taiphuong.motif.feature.practice.impl.component.PartGap
import dev.taiphuong.motif.feature.practice.impl.component.ResultButtons
import dev.taiphuong.motif.feature.practice.impl.component.ResultParts
import dev.taiphuong.motif.feature.practice.impl.component.ScreenPadding
import org.jetbrains.compose.resources.stringResource

private val TwoColumnsMinWidth = 600.dp

@Composable
internal fun PracticeScreen(viewModel: PracticeViewModel, onShowPrompt: (DesignId) -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarScope = rememberCoroutineScope()
    val notStoredText = stringResource(Res.string.practice_not_stored)
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is PracticeEffect.ShowPrompt -> onShowPrompt(effect.id)
            PracticeEffect.GuessNotStored -> snackbarScope.showMessage(snackbarHostState, notStoredText)
        }
    }
    PracticeContent(state, viewModel::onIntent, snackbarHostState = snackbarHostState)
}

@Composable
internal fun PracticeContent(
    state: PracticeUiState,
    onIntent: (PracticeIntent) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val hasTwoColumns = LocalWindowInfo.current.containerDpSize.width >= TwoColumnsMinWidth
    val onResultTap = withoutDoubleTaps(shown = state.checked, onTap = onIntent)
    Box(modifier.leavesTextBoxWithTap()) {
        ColorClouds(Modifier.matchParentSize())
        Scaffold(
            bottomBar = {
                if (state.checked != null && !hasTwoColumns) {
                    ResultButtons(
                        onIntent = onResultTap,
                        modifier = Modifier
                            .windowInsetsPadding(
                                WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
                            )
                            .padding(start = ScreenPadding, top = PartGap, end = ScreenPadding, bottom = ScreenPadding),
                    )
                }
            },
            snackbarHost = { Message(snackbarHostState, hasTwoColumns) },
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            contentWindowInsets = WindowInsets.safeDrawing,
        ) { insets ->
            val partsModifier = Modifier.padding(insets).fillMaxSize()
            when {
                state.design == null -> EmptyPractice(
                    isLoading = state.isLoading,
                    modifier = partsModifier.padding(ScreenPadding),
                )

                state.checked == null -> GuessParts(
                    design = state.design,
                    state = state,
                    hasTwoColumns = hasTwoColumns,
                    onIntent = onIntent,
                    modifier = partsModifier.padding(ScreenPadding),
                )

                else -> ResultParts(
                    design = state.design,
                    checked = state.checked,
                    guess = state.text,
                    hasTwoColumns = hasTwoColumns,
                    onIntent = onResultTap,
                    modifier = partsModifier.padding(horizontal = ScreenPadding),
                )
            }
        }
    }
}

@Composable
private fun Message(snackbarHostState: SnackbarHostState, hasTwoColumns: Boolean) {
    Row {
        if (hasTwoColumns) Spacer(Modifier.weight(1f))
        MessageHost(snackbarHostState, Modifier.weight(1f))
    }
}

@Composable
private fun Modifier.leavesTextBoxWithTap(): Modifier {
    val focusManager = LocalFocusManager.current
    return pointerInput(focusManager) { detectTapGestures { focusManager.clearFocus() } }
}
