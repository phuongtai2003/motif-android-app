package dev.taiphuong.motif.feature.practice.impl

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.practice.model.CheckedGuess

internal data class PracticeUiState(
    val design: Design? = null,
    val text: String = "",
    val check: RunningCheck? = null,
    val checked: CheckedGuess? = null,
    val isLoading: Boolean = true,
) {
    val canType: Boolean get() = check == null && checked == null
    val canCheck: Boolean get() = design != null && canType && !isLoading && text.any { it.isLetter() }
}

internal data class RunningCheck(val isReadByModel: Boolean = false)

internal sealed interface PracticeIntent {
    data class ChangeText(val text: String) : PracticeIntent
    data object Check : PracticeIntent
    data object ShowAnotherDesign : PracticeIntent
    data object ShowPrompt : PracticeIntent
}

internal sealed interface PracticeEffect {
    data class ShowPrompt(val id: DesignId) : PracticeEffect
    data object GuessNotStored : PracticeEffect
}
