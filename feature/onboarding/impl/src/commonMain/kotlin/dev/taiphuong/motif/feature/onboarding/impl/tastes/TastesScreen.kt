package dev.taiphuong.motif.feature.onboarding.impl.tastes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.taiphuong.motif.core.designsystem.component.MessageHost
import dev.taiphuong.motif.core.designsystem.component.showMessage
import dev.taiphuong.motif.core.designsystem.settings.SettingsTopBar
import dev.taiphuong.motif.core.navigation.CollectEffects
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.feature.onboarding.api.TastePart
import dev.taiphuong.motif.feature.onboarding.impl.Res
import dev.taiphuong.motif.feature.onboarding.impl.component.ScreenPadding
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_fill_failure
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_reset_failure
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_tastes
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_tastes_description
import dev.taiphuong.motif.feature.onboarding.impl.tastes.component.TasteButtons
import dev.taiphuong.motif.feature.onboarding.impl.tastes.component.TasteQuestions
import dev.taiphuong.motif.feature.onboarding.impl.tastes.component.TasteRow
import kotlinx.coroutines.flow.Flow
import org.jetbrains.compose.resources.stringResource

private val TastesMaxWidth = 600.dp

@Composable
internal fun TastesScreen(
    viewModel: TastesViewModel,
    onShowPart: (TastePart) -> Unit,
    onShowStartOver: () -> Unit,
    onShowFeed: () -> Unit,
    onGoBack: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    TastesEffects(viewModel.effects, snackbarHostState, onShowPart, onShowStartOver, onShowFeed, onGoBack)
    TastesContent(state = state, snackbarHostState = snackbarHostState, onIntent = viewModel::onIntent)
}

@Composable
private fun TastesEffects(
    effects: Flow<TastesEffect>,
    snackbarHostState: SnackbarHostState,
    onShowPart: (TastePart) -> Unit,
    onShowStartOver: () -> Unit,
    onShowFeed: () -> Unit,
    onGoBack: () -> Unit,
) {
    val fillFailure = stringResource(Res.string.onboarding_fill_failure)
    val resetFailure = stringResource(Res.string.onboarding_reset_failure)
    val snackbarScope = rememberCoroutineScope()
    CollectEffects(effects) { effect ->
        when (effect) {
            is TastesEffect.ShowPart -> onShowPart(effect.part)
            TastesEffect.ShowStartOver -> onShowStartOver()
            TastesEffect.ShowFeed -> onShowFeed()
            TastesEffect.ShowFillFailure -> snackbarScope.showMessage(snackbarHostState, fillFailure)
            TastesEffect.ShowResetFailure -> snackbarScope.showMessage(snackbarHostState, resetFailure)
            TastesEffect.GoBack -> onGoBack()
        }
    }
}

@Composable
internal fun TastesContent(
    state: TastesUiState,
    snackbarHostState: SnackbarHostState,
    onIntent: (TastesIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { SettingsTopBar(stringResource(Res.string.onboarding_tastes)) { onIntent(TastesIntent.GoBack) } },
        snackbarHost = { MessageHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { contentPadding ->
        if (state.picks != null) {
            RowsAndButtons(
                picks = state.picks,
                feel = state.feel,
                onIntent = onIntent,
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(contentPadding)
                    .padding(ScreenPadding)
                    .fillMaxWidth()
                    .wrapContentWidth()
                    .widthIn(max = TastesMaxWidth),
            )
        }
    }
    if (state.question != null) TasteQuestions(state.question, onIntent)
}

@Composable
private fun RowsAndButtons(picks: Picks, feel: Feel, onIntent: (TastesIntent) -> Unit, modifier: Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(Res.string.onboarding_tastes_description),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        TastePart.entries.forEach { part ->
            TasteRow(part, picks, feel) { onIntent(TastesIntent.Change(part)) }
        }
        TasteButtons(onAsk = { onIntent(TastesIntent.Ask(it)) }, modifier = Modifier.padding(top = 12.dp))
    }
}
