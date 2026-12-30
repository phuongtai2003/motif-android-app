package dev.taiphuong.motif.feature.onboarding.impl.changetaste

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.feature.onboarding.api.TastePart
import dev.taiphuong.motif.feature.onboarding.impl.PictureLook
import dev.taiphuong.motif.feature.onboarding.impl.pictureTasteOf
import dev.taiphuong.motif.feature.onboarding.impl.step

internal fun stateOf(part: TastePart) = ChangeTasteUiState(part, pictureTasteOf(part.step))

internal fun PictureLook.pictureName(part: TastePart) = pictureName("changetaste.${part.name.lowercase()}")

@Composable
internal fun ChangeTastePicture(
    state: ChangeTasteUiState,
    darkTheme: Boolean = false,
    onIntent: (ChangeTasteIntent) -> Unit = {},
) {
    MotifTheme(darkTheme = darkTheme) {
        ChangeTasteContent(state, remember { SnackbarHostState() }, onIntent)
    }
}
