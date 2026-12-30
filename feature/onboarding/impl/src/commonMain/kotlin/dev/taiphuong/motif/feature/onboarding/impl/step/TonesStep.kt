package dev.taiphuong.motif.feature.onboarding.impl.step

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.pick.PaletteBlock
import dev.taiphuong.motif.core.render.hexToColor
import dev.taiphuong.motif.core.ui.AtLeastColumns
import dev.taiphuong.motif.domain.design.model.Palette
import dev.taiphuong.motif.domain.design.model.TonePreset
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.feature.onboarding.impl.Res
import dev.taiphuong.motif.feature.onboarding.impl.component.OptionGrid
import dev.taiphuong.motif.feature.onboarding.impl.component.TagCard
import dev.taiphuong.motif.feature.onboarding.impl.component.pickCounter
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_tones_title
import org.jetbrains.compose.resources.stringResource

private val SmallestCard = 150.dp

@Composable
internal fun TonesStep(tones: List<TonePreset>, picks: Picks, onToggle: (Tag) -> Unit) {
    OptionGrid(
        title = stringResource(Res.string.onboarding_tones_title),
        help = pickCounter(TagKind.TONE, picks),
        columns = AtLeastColumns(SmallestCard),
    ) {
        items(tones) { tone ->
            TagCard(Tag(TagKind.TONE, tone.name), picks, onToggle) { PaletteBlocks(tone.palettes) }
        }
    }
}

@Composable
private fun PaletteBlocks(palettes: List<Palette>) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        palettes.forEach { palette ->
            PaletteBlock(
                ground = palette.color("bg"),
                dot = palette.color("accent"),
                bar = palette.color("primary"),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

private fun Palette.color(token: String): Color = hexToColor(colors.getValue(token).hex)
