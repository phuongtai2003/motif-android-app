package dev.taiphuong.motif.feature.detail.impl.prompt

import androidx.compose.ui.test.ExperimentalTestApi
import dev.taiphuong.motif.feature.detail.impl.brothBuddyCodeState
import dev.taiphuong.motif.feature.detail.impl.brothBuddyVagueState
import dev.taiphuong.motif.feature.detail.impl.iosPicture
import dev.taiphuong.motif.feature.detail.impl.ringRingVagueState
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class PromptScreenshotTest {
    @Test
    fun promptLight() = capture("promptLight", darkTheme = false)

    @Test
    fun promptDark() = capture("promptDark", darkTheme = true)

    @Test
    fun vagueLight() = capture("vagueLight", darkTheme = false, sheetStateOf(brothBuddyVagueState))

    @Test
    fun vagueDark() = capture("vagueDark", darkTheme = true, sheetStateOf(brothBuddyVagueState))

    @Test
    fun vagueLargeFont() = capture(
        name = "vagueLargeFont",
        darkTheme = false,
        state = sheetStateOf(brothBuddyVagueState),
        heightDp = 1500,
        fontScale = 2f,
    )

    @Test
    fun vagueButton() = capture("vagueButton", darkTheme = false, sheetStateOf(ringRingVagueState))

    @Test
    fun codeLight() = capture("codeLight", darkTheme = false, sheetStateOf(brothBuddyCodeState))

    @Test
    fun codeDark() = capture("codeDark", darkTheme = true, sheetStateOf(brothBuddyCodeState))

    @Test
    fun codeLargeFont() = capture(
        name = "codeLargeFont",
        darkTheme = false,
        state = sheetStateOf(brothBuddyCodeState),
        heightDp = 1500,
        fontScale = 2f,
    )

    private fun capture(name: String, darkTheme: Boolean) =
        iosPicture("${this::class.qualifiedName}.$name", widthDp = 412, heightDp = 915, density = 2f) {
            PromptPicture(darkTheme)
        }

    private fun capture(
        name: String,
        darkTheme: Boolean,
        state: PromptUiState,
        heightDp: Int = 915,
        fontScale: Float = 1f,
    ) = iosPicture(
        name = "${this::class.qualifiedName}.$name",
        widthDp = 412,
        heightDp = heightDp,
        density = 2f,
        fontScale = fontScale,
    ) {
        PromptPicture(darkTheme, state)
    }
}
