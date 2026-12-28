package dev.taiphuong.motif.feature.library.impl.components

import androidx.compose.runtime.Composable
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.domain.design.CollectionNameProblem
import dev.taiphuong.motif.domain.design.CollectionWriteResult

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
