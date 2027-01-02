package dev.taiphuong.motif.feature.widget.impl.addwidget

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.showMessage
import dev.taiphuong.motif.feature.widget.impl.Res
import dev.taiphuong.motif.feature.widget.impl.widget_no_browser
import dev.taiphuong.motif.feature.widget.impl.widget_weather_credit
import org.jetbrains.compose.resources.stringResource

private const val LICENCE_ADDRESS = "https://open-meteo.com/en/licence"

@Composable
internal fun WeatherCredit(snackbarHostState: SnackbarHostState) {
    val browser = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val noBrowserText = stringResource(Res.string.widget_no_browser)
    TextButton(
        onClick = {
            try {
                browser.openUri(LICENCE_ADDRESS)
            } catch (_: IllegalArgumentException) {
                scope.showMessage(snackbarHostState, noBrowserText)
            }
        },
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
    ) {
        Text(stringResource(Res.string.widget_weather_credit), textDecoration = TextDecoration.Underline)
    }
}
