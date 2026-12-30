package dev.taiphuong.motif.core.designsystem.pick

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.component.IconSticker
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import org.jetbrains.compose.resources.DrawableResource

private const val CARDS_PER_ROW = 3

private val themes = listOf(
    "Music" to MotifIcons.MusicNote,
    "Travel" to MotifIcons.Travel,
    "Food" to MotifIcons.Restaurant,
    "Fitness" to MotifIcons.FitnessCenter,
    "Money" to MotifIcons.Savings,
    "Weather" to MotifIcons.PartlyCloudyDay,
    "Nature" to MotifIcons.Eco,
    "Games" to MotifIcons.SportsEsports,
    "Books" to MotifIcons.MenuBook,
    "Space" to MotifIcons.RocketLaunch,
    "Fashion" to MotifIcons.Checkroom,
    "Planning" to MotifIcons.EventNote,
)

@Composable
internal fun PickCardSheet() {
    Column(
        modifier = Modifier.background(MaterialTheme.colorScheme.background).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        themes.chunked(CARDS_PER_ROW).forEachIndexed { row, cards ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                cards.forEach { (name, icon) ->
                    ThemeCard(name, icon, isPicked = row == 0, isOn = row < 2, Modifier.weight(1f))
                }
            }
        }
        ToneCard()
    }
}

@Composable
private fun ThemeCard(name: String, icon: DrawableResource, isPicked: Boolean, isOn: Boolean, modifier: Modifier) {
    PickCard(name, isPicked, onPickedChange = {}, modifier, enabled = isOn) {
        IconSticker(icon, StickerShape.COOKIE, MaterialTheme.colorScheme.primaryContainer, Modifier.size(48.dp))
    }
}

@Composable
private fun ToneCard() {
    PickCard("Glassmorphism", isPicked = true, onPickedChange = {}) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            PaletteBlock(Color(0xFFFFF4EC), Color(0xFFF2A541), Color(0xFFC8452B), Modifier.weight(1f))
            PaletteBlock(Color(0xFFFFFFFF), Color(0xFFFF8FB1), Color(0xFF6C5CE7), Modifier.weight(1f))
            PaletteBlock(Color(0xFF1B1740), Color(0xFFFF8FB1), Color(0xFF6C5CE7), Modifier.weight(1f))
        }
    }
}
