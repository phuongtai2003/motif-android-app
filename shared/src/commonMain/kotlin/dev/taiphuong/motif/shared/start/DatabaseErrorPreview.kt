package dev.taiphuong.motif.shared.start

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun DatabaseErrorPreview() {
    MotifTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            DatabaseErrorContent(hasTryAgainFailed = false, onIntent = {})
        }
    }
}
