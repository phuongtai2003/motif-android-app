package dev.taiphuong.motif.feature.settings.impl.choosemodel

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.button.MainButton
import dev.taiphuong.motif.core.designsystem.button.SoftButton
import dev.taiphuong.motif.core.designsystem.component.IconSticker
import dev.taiphuong.motif.core.designsystem.component.MessageHost
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.core.navigation.CollectEffects
import dev.taiphuong.motif.feature.settings.impl.Res
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsEffects
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsIntent
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsUiState
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsViewModel
import dev.taiphuong.motif.feature.settings.impl.aimodels.component.ModelList
import dev.taiphuong.motif.feature.settings.impl.aimodels.component.withNotificationQuestion
import dev.taiphuong.motif.feature.settings.impl.component.ContentMaxWidth
import dev.taiphuong.motif.feature.settings.impl.settings_choose_model_hint
import dev.taiphuong.motif.feature.settings.impl.settings_choose_model_hint_answered
import dev.taiphuong.motif.feature.settings.impl.settings_choose_model_intro
import dev.taiphuong.motif.feature.settings.impl.settings_choose_model_not_now
import dev.taiphuong.motif.feature.settings.impl.settings_choose_model_open_motif
import dev.taiphuong.motif.feature.settings.impl.settings_choose_model_title
import org.jetbrains.compose.resources.stringResource

private val WelcomeStickerSize = 56.dp

@Composable
internal fun ChooseModelScreen(
    aiModelsViewModel: AiModelsViewModel,
    chooseModelViewModel: ChooseModelViewModel,
    onOpenFeed: () -> Unit,
) {
    val models by aiModelsViewModel.state.collectAsStateWithLifecycle()
    val state by chooseModelViewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    AiModelsEffects(aiModelsViewModel.effects, snackbarHostState, onGoBack = {})
    CollectEffects(chooseModelViewModel.effects) { effect ->
        when (effect) {
            ChooseModelEffect.OpenFeed -> onOpenFeed()
        }
    }
    ChooseModelContent(
        models = models,
        state = state,
        snackbarHostState = snackbarHostState,
        onModelsIntent = withNotificationQuestion(aiModelsViewModel::onIntent),
        onIntent = chooseModelViewModel::onIntent,
    )
}

@Composable
internal fun ChooseModelContent(
    models: AiModelsUiState,
    state: ChooseModelUiState,
    snackbarHostState: SnackbarHostState,
    onModelsIntent: (AiModelsIntent) -> Unit,
    onIntent: (ChooseModelIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        bottomBar = { LeaveBar(state.isAnswered) { onIntent(ChooseModelIntent.Leave) } },
        snackbarHost = { MessageHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { contentPadding ->
        ModelList(
            state = models,
            onIntent = onModelsIntent,
            contentPadding = contentPadding,
            header = { Welcome() },
            footer = { LeaveHint(state.isAnswered) },
        )
    }
}

@Composable
private fun Welcome() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        IconSticker(
            icon = MotifIcons.Model,
            shape = StickerShape.BURST,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(WelcomeStickerSize),
        )
        Text(
            text = stringResource(Res.string.settings_choose_model_title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineMediumEmphasized,
        )
        QuietText(stringResource(Res.string.settings_choose_model_intro))
    }
}

@Composable
private fun LeaveHint(isAnswered: Boolean) {
    val hint = if (isAnswered) Res.string.settings_choose_model_hint_answered else Res.string.settings_choose_model_hint
    QuietText(stringResource(hint))
}

@Composable
private fun QuietText(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium,
    )
}

@Composable
private fun LeaveBar(isAnswered: Boolean, onLeave: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Crossfade(
            targetState = isAnswered,
            modifier = Modifier
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
                )
                .padding(16.dp)
                .fillMaxWidth()
                .wrapContentWidth()
                .widthIn(max = ContentMaxWidth),
            animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
            label = "Leave button",
        ) { answered ->
            LeaveButton(answered, onLeave)
        }
    }
}

@Composable
private fun LeaveButton(isAnswered: Boolean, onLeave: () -> Unit) {
    if (isAnswered) {
        MainButton(onClick = onLeave, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(Res.string.settings_choose_model_open_motif))
        }
    } else {
        SoftButton(onClick = onLeave, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(Res.string.settings_choose_model_not_now))
        }
    }
}
