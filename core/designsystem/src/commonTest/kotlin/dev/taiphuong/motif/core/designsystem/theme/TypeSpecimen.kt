package dev.taiphuong.motif.core.designsystem.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
internal fun TypeSpecimen() {
    Column(
        modifier = Modifier.background(MaterialTheme.colorScheme.background).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Line("Quick foxes jump over the lazy dog")
        Line("0123456789 #RRGGBB 24 dp 100%")
        Line("Nguyễn, đường phố, mưa ướt")
        Line("Regular 400", FontWeight.Normal)
        Line("Medium 500", FontWeight.Medium)
        Line("Semi-bold 600", FontWeight.SemiBold)
        Line("Bold 700", FontWeight.Bold)
        RoundedLine("Rounded headline medium", MaterialTheme.typography.headlineMediumEmphasized)
        RoundedLine("Rounded title large", MaterialTheme.typography.titleLargeEmphasized)
        RoundedLine("Rounded title small", MaterialTheme.typography.titleSmallEmphasized)
    }
}

@Composable
private fun Line(text: String, weight: FontWeight = FontWeight.Normal) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = weight,
        color = MaterialTheme.colorScheme.onBackground,
    )
}

@Composable
private fun RoundedLine(text: String, style: TextStyle) {
    Text(text = text, style = style, color = MaterialTheme.colorScheme.onBackground)
}
