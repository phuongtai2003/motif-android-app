package dev.taiphuong.motif.feature.onboarding.impl.tastes.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.component.IconSticker
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.core.designsystem.settings.SettingsRow
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.feature.onboarding.api.TastePart
import dev.taiphuong.motif.feature.onboarding.impl.Res
import dev.taiphuong.motif.feature.onboarding.impl.component.feelSummary
import dev.taiphuong.motif.feature.onboarding.impl.component.namesOf
import dev.taiphuong.motif.feature.onboarding.impl.kind
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_nothing_picked
import dev.taiphuong.motif.feature.onboarding.impl.step
import dev.taiphuong.motif.feature.onboarding.impl.title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun TasteRow(part: TastePart, picks: Picks, feel: Feel, onClick: () -> Unit) {
    SettingsRow(
        title = stringResource(part.title),
        description = summaryOf(part, picks, feel),
        onClick = onClick,
        sticker = { PartSticker(part) },
    )
}

@Composable
private fun summaryOf(part: TastePart, picks: Picks, feel: Feel): String {
    val kind = part.step.kind ?: return feelSummary(feel)
    return namesOf(kind, picks).ifEmpty { stringResource(Res.string.onboarding_nothing_picked) }
}

@Composable
private fun PartSticker(part: TastePart) {
    val colors = MaterialTheme.colorScheme
    when (part) {
        TastePart.THEMES -> IconSticker(MotifIcons.Interests, StickerShape.COOKIE, colors.primaryContainer)
        TastePart.STYLES -> IconSticker(MotifIcons.Style, StickerShape.CLOVER, colors.secondaryContainer)
        TastePart.TONES -> IconSticker(MotifIcons.Palette, StickerShape.BURST, colors.tertiaryContainer)
        TastePart.FEEL -> IconSticker(MotifIcons.Tune, StickerShape.COOKIE, colors.primaryContainer)
    }
}
