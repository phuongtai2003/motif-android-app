package dev.taiphuong.motif.feature.onboarding.impl.tastes.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import dev.taiphuong.motif.core.designsystem.button.QuietButton
import dev.taiphuong.motif.feature.onboarding.impl.Res
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_cancel
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_fill_again_confirm
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_fill_again_explanation
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_fill_again_question
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_reset
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_reset_explanation
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_reset_question
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_start_over
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_start_over_explanation
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_start_over_question
import dev.taiphuong.motif.feature.onboarding.impl.tastes.TasteQuestion
import dev.taiphuong.motif.feature.onboarding.impl.tastes.TastesIntent
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun TasteQuestions(question: TasteQuestion, onIntent: (TastesIntent) -> Unit) {
    val colors = MaterialTheme.colorScheme
    when (question) {
        TasteQuestion.FILL_AGAIN -> QuestionDialog(
            title = Res.string.onboarding_fill_again_question,
            text = Res.string.onboarding_fill_again_explanation,
            confirmLabel = Res.string.onboarding_fill_again_confirm,
            confirmColor = colors.primary,
            onIntent = onIntent,
        )

        TasteQuestion.START_OVER -> QuestionDialog(
            title = Res.string.onboarding_start_over_question,
            text = Res.string.onboarding_start_over_explanation,
            confirmLabel = Res.string.onboarding_start_over,
            confirmColor = colors.primary,
            onIntent = onIntent,
        )

        TasteQuestion.RESET -> QuestionDialog(
            title = Res.string.onboarding_reset_question,
            text = Res.string.onboarding_reset_explanation,
            confirmLabel = Res.string.onboarding_reset,
            confirmColor = colors.error,
            onIntent = onIntent,
        )
    }
}

@Composable
private fun QuestionDialog(
    title: StringResource,
    text: StringResource,
    confirmLabel: StringResource,
    confirmColor: Color,
    onIntent: (TastesIntent) -> Unit,
) {
    AlertDialog(
        onDismissRequest = { onIntent(TastesIntent.Dismiss) },
        confirmButton = {
            QuietButton(
                onClick = { onIntent(TastesIntent.Confirm) },
                colors = ButtonDefaults.textButtonColors(contentColor = confirmColor),
            ) {
                Text(stringResource(confirmLabel))
            }
        },
        dismissButton = {
            QuietButton(onClick = { onIntent(TastesIntent.Dismiss) }) {
                Text(stringResource(Res.string.onboarding_cancel))
            }
        },
        title = { Text(stringResource(title)) },
        text = { Text(stringResource(text)) },
    )
}
