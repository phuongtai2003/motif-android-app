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
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.feature.settings.impl.Res
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsAction
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsUiState
import dev.taiphuong.motif.feature.settings.impl.aimodels.component.ModelList
import dev.taiphuong.motif.feature.settings.impl.component.ContentMaxWidth
import dev.taiphuong.motif.feature.settings.impl.component.IconSticker
import dev.taiphuong.motif.feature.settings.impl.component.SaveFailureMessage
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
    models: AiModelsUiState,
    isAnswered: Boolean,
    onAction: (AiModelsAction) -> Unit,
    onLeave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    SaveFailureMessage(models.showsPickFailure, snackbarHostState) { onAction(AiModelsAction.DismissPickFailure) }
    Scaffold(
        modifier = modifier,
        bottomBar = { LeaveBar(isAnswered, onLeave) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { contentPadding ->
        ModelList(
            state = models,
            onAction = onAction,
            contentPadding = contentPadding,
            header = { Welcome() },
            footer = { LeaveHint(isAnswered) },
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
        Button(onClick = onLeave, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(Res.string.settings_choose_model_open_motif))
        }
    } else {
        FilledTonalButton(onClick = onLeave, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(Res.string.settings_choose_model_not_now))
        }
    }
}
