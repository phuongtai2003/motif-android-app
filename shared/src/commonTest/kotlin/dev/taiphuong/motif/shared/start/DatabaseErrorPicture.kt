package dev.taiphuong.motif.shared.start

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme

@Composable
internal fun DatabaseErrorPicture(darkTheme: Boolean, hasTryAgainFailed: Boolean) {
    MotifTheme(darkTheme = darkTheme) {
        Surface(color = MaterialTheme.colorScheme.background) {
            DatabaseErrorScreen(hasTryAgainFailed, onTryAgain = {}, onStartFresh = {})
        }
    }
}
