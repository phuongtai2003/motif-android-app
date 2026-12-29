package dev.taiphuong.motif.feature.library.impl.component

import androidx.compose.runtime.Composable
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.domain.design.repository.CollectionWriteResult
import dev.taiphuong.motif.domain.design.rule.CollectionNameProblem

@Composable
internal fun TakenNamePicture(darkTheme: Boolean) {
    MotifTheme(darkTheme = darkTheme) {
        CollectionNameDialog(
            title = "New collection",
            confirmLabel = "Create",
            lastResult = CollectionWriteResult.NameRefused(CollectionNameProblem.TAKEN),
            onConfirm = {},
            onDismiss = {},
            firstName = "Music app",
        )
    }
}
