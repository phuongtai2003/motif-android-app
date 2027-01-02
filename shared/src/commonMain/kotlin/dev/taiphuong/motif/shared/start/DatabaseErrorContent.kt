package dev.taiphuong.motif.shared.start

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.button.MainButton
import dev.taiphuong.motif.core.designsystem.button.QuietButton
import dev.taiphuong.motif.core.designsystem.component.Sticker
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.shared.Res
import dev.taiphuong.motif.shared.database_error_cancel
import dev.taiphuong.motif.shared.database_error_explanation
import dev.taiphuong.motif.shared.database_error_question
import dev.taiphuong.motif.shared.database_error_start_fresh
import dev.taiphuong.motif.shared.database_error_still_unreadable
import dev.taiphuong.motif.shared.database_error_title
import dev.taiphuong.motif.shared.database_error_try_again
import dev.taiphuong.motif.shared.database_error_warning
import org.jetbrains.compose.resources.stringResource

private val ContentMaxWidth = 600.dp
private val StickerSize = 96.dp

@Composable
internal fun DatabaseErrorContent(
    hasTryAgainFailed: Boolean,
    onIntent: (MainIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showsQuestion by rememberSaveable { mutableStateOf(false) }

    Box(modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.Center) {
        DatabaseError(
            hasTryAgainFailed = hasTryAgainFailed,
            onTryAgain = { onIntent(MainIntent.TryAgain) },
            onStartFreshClick = { showsQuestion = true },
        )
    }
    if (showsQuestion) {
        StartFreshQuestion(
            onConfirm = {
                showsQuestion = false
                onIntent(MainIntent.StartFresh)
            },
            onDismiss = { showsQuestion = false },
        )
    }
}

@Composable
private fun DatabaseError(hasTryAgainFailed: Boolean, onTryAgain: () -> Unit, onStartFreshClick: () -> Unit) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .widthIn(max = ContentMaxWidth)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Sticker(StickerShape.GHOST, MaterialTheme.colorScheme.primaryContainer, Modifier.size(StickerSize))
        Text(
            text = stringResource(Res.string.database_error_title),
            modifier = Modifier.semantics { heading() },
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.headlineMediumEmphasized,
        )
        Text(
            text = stringResource(Res.string.database_error_explanation),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
        )
        if (hasTryAgainFailed) {
            Text(
                text = stringResource(Res.string.database_error_still_unreadable),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        MainButton(onClick = onTryAgain) { Text(stringResource(Res.string.database_error_try_again)) }
        OutlinedButton(
            onClick = onStartFreshClick,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
        ) {
            Text(stringResource(Res.string.database_error_start_fresh))
        }
    }
}

@Composable
private fun StartFreshQuestion(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            MainButton(onClick = onConfirm) { Text(stringResource(Res.string.database_error_start_fresh)) }
        },
        dismissButton = {
            QuietButton(onClick = onDismiss) { Text(stringResource(Res.string.database_error_cancel)) }
        },
        title = { Text(stringResource(Res.string.database_error_question)) },
        text = { Text(stringResource(Res.string.database_error_warning)) },
    )
}
