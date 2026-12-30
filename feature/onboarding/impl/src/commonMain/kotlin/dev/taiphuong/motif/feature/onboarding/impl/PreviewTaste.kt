package dev.taiphuong.motif.feature.onboarding.impl

import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.feature.onboarding.impl.component.displayNames

internal val previewTaste = ShownTaste(
    options = TasteOptions(themes = TagKind.THEME.displayNames.keys.toList()),
    picks = Picks(listOf(Tag(TagKind.THEME, "music"), Tag(TagKind.THEME, "travel"))),
)
