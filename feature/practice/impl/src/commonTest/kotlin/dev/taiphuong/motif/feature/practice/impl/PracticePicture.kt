package dev.taiphuong.motif.feature.practice.impl

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.render.widget.LocalClock
import dev.taiphuong.motif.core.testing.fixture.sampleClock

internal const val MILLIS_UNTIL_BAR_MOVED = 900L

internal enum class PracticePictureState(val state: PracticeUiState, val isKeyboardOpen: Boolean = false) {
    GUESS(previewGuess),
    START(previewGuess.copy(text = "")),
    COMPONENT(PracticeUiState(seedCard, isLoading = false)),
    WIDGET(PracticeUiState(monthWidget, text = "A green calendar widget with a turtle", isLoading = false)),
    KEYBOARD(previewGuess.copy(text = previewGuess.text.take(67)), isKeyboardOpen = true),
    READING(previewGuess.copy(check = RunningCheck(isReadByModel = true))),
    RESULT(soupResult),
    FIRST_RESULT(soupResult.copy(checked = soupChecked.copy(past = null))),
    NOTHING(nothingFound),
    EVERYTHING(everythingFound),
    EMPTY(PracticeUiState(isLoading = false)),
}

internal enum class PracticeLook(
    val widthDp: Int = 412,
    val heightDp: Int = 915,
    val density: Float = 2f,
    val fontScale: Float = 1f,
    val keyboardDp: Int = 300,
    val isDark: Boolean = false,
) {
    LIGHT,
    DARK(isDark = true),
    LARGE_FONT(fontScale = 2f),
    WIDE(widthDp = 880, heightDp = 600),
    WIDTH_600(widthDp = 600, heightDp = 960, density = 1.5f),
    LANDSCAPE(widthDp = 880, heightDp = 400, keyboardDp = 220),
}

internal data class PracticePictureCase(val state: PracticePictureState, val look: PracticeLook) {
    val name: String get() = "practice.${state.name.lowercase()}.${look.name.lowercase()}"

    override fun toString(): String = name
}

private val otherLooks = PracticeLook.entries - PracticeLook.LIGHT

internal val practicePictures: List<PracticePictureCase> =
    PracticePictureState.entries.map { PracticePictureCase(it, PracticeLook.LIGHT) } +
        listOf(PracticePictureState.GUESS, PracticePictureState.RESULT)
            .flatMap { state -> otherLooks.map { look -> PracticePictureCase(state, look) } } +
        listOf(PracticeLook.LARGE_FONT, PracticeLook.LANDSCAPE)
            .map { look -> PracticePictureCase(PracticePictureState.KEYBOARD, look) } +
        PracticePictureCase(PracticePictureState.WIDGET, PracticeLook.DARK)

@Composable
internal fun PracticePicture(
    state: PracticeUiState,
    isDark: Boolean = false,
    onIntent: (PracticeIntent) -> Unit = {},
) {
    MotifTheme(darkTheme = isDark) {
        CompositionLocalProvider(LocalClock provides sampleClock) { PracticeContent(state, onIntent) }
    }
}
