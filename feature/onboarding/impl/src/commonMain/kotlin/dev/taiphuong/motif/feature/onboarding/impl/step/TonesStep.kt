package dev.taiphuong.motif.feature.onboarding.impl.step

import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.ui.AtLeastColumns
import dev.taiphuong.motif.core.ui.taste.PaletteBlocks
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
internal fun TonesStep(tones: List<TonePreset>, picks: Picks, keepsLastPick: Boolean, onToggle: (Tag) -> Unit) {
    OptionGrid(
        title = stringResource(Res.string.onboarding_tones_title),
        help = pickCounter(TagKind.TONE, picks, keepsLastPick),
        columns = AtLeastColumns(SmallestCard),
    ) {
        items(tones) { tone ->
            TagCard(Tag(TagKind.TONE, tone.name), picks, onToggle) { PaletteBlocks(tone.palettes) }
        }
    }
}
