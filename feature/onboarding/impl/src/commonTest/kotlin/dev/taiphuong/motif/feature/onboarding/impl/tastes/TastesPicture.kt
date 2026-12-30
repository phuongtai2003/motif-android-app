package dev.taiphuong.motif.feature.onboarding.impl.tastes

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.feature.onboarding.impl.PictureLook
import dev.taiphuong.motif.feature.onboarding.impl.pictureTasteOf

internal const val TASTES_PICTURE = "tastes"
internal const val EMPTY_TASTES_PICTURE = "tastes.empty"

private val picturedTaste = pictureTasteOf(OnboardingStep.TONES)

internal val filledTastes = TastesUiState(picturedTaste.picks, picturedTaste.feel)

internal val emptyTastes = TastesUiState(picks = Picks())

internal val phoneLooks = listOf(PictureLook.LIGHT, PictureLook.DARK)

internal val TasteQuestion.pictureName: String get() = "tastes.${name.lowercase()}"

@Composable
internal fun TastesPicture(
    state: TastesUiState,
    darkTheme: Boolean = false,
    onIntent: (TastesIntent) -> Unit = {},
) {
    MotifTheme(darkTheme = darkTheme) {
        TastesContent(state, remember { SnackbarHostState() }, onIntent)
    }
}
