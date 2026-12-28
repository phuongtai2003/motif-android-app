package dev.taiphuong.motif.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.model.ColorTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h500dp-xhdpi")
class ColorThemeScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun limeSodaLight() = capture(ColorTheme.LIME_SODA, darkTheme = false)

    @Test
    fun limeSodaDark() = capture(ColorTheme.LIME_SODA, darkTheme = true)

    @Test
    fun bubblegumLight() = capture(ColorTheme.BUBBLEGUM, darkTheme = false)

    @Test
    fun bubblegumDark() = capture(ColorTheme.BUBBLEGUM, darkTheme = true)

    @Test
    fun tangerineLight() = capture(ColorTheme.TANGERINE, darkTheme = false)

    @Test
    fun tangerineDark() = capture(ColorTheme.TANGERINE, darkTheme = true)

    @Test
    fun blueberryLight() = capture(ColorTheme.BLUEBERRY, darkTheme = false)

    @Test
    fun blueberryDark() = capture(ColorTheme.BLUEBERRY, darkTheme = true)

    private fun capture(colorTheme: ColorTheme, darkTheme: Boolean) {
        composeRule.setContent {
            MotifTheme(darkTheme = darkTheme, colorTheme = colorTheme) { ThemeSheet(title = colorTheme.name) }
        }
        composeRule.onRoot().captureRoboImage()
    }

    @Composable
    private fun ThemeSheet(title: String) {
        Column(
            modifier = Modifier.background(MaterialTheme.colorScheme.background).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMediumEmphasized,
                color = MaterialTheme.colorScheme.onBackground,
            )
            AccentCard()
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {}) { Text("Filled") }
                FilledTonalButton(onClick = {}) { Text("Tonal") }
                OutlinedButton(onClick = {}) { Text("Outlined") }
            }
            Slider(state = rememberSliderState(value = 0.4f), onValueChange = {})
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Switch(checked = true, onCheckedChange = {})
                Switch(checked = false, onCheckedChange = {})
            }
        }
    }

    @Composable
    private fun AccentCard() {
        val colors = MaterialTheme.colorScheme
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(text = "Card title", style = MaterialTheme.typography.titleSmallEmphasized)
                Text(text = "Muted text on a card", color = colors.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AccentLabel("Primary", colors.primaryContainer, colors.onPrimaryContainer)
                    AccentLabel("Secondary", colors.secondaryContainer, colors.onSecondaryContainer)
                    AccentLabel("Tertiary", colors.tertiaryContainer, colors.onTertiaryContainer)
                }
            }
        }
    }

    @Composable
    private fun AccentLabel(text: String, container: Color, content: Color) {
        Surface(color = container, contentColor = content, shape = MaterialTheme.shapes.small) {
            Text(
                text = text,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}
