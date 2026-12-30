package dev.taiphuong.motif.feature.onboarding.impl.changetaste

import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.feature.onboarding.api.TastePart
import dev.taiphuong.motif.feature.onboarding.impl.ShownTaste

internal data class ChangeTasteUiState(val part: TastePart, val taste: ShownTaste? = null)

internal sealed interface ChangeTasteIntent {
    data class Toggle(val tag: Tag) : ChangeTasteIntent
    data class ShowFeel(val feel: Feel) : ChangeTasteIntent
    data object KeepFeel : ChangeTasteIntent
    data object GoBack : ChangeTasteIntent
}

internal sealed interface ChangeTasteEffect {
    data object ShowSaveFailure : ChangeTasteEffect
    data object GoBack : ChangeTasteEffect
}
