package dev.taiphuong.motif.feature.onboarding.impl.tastes

import dev.taiphuong.motif.feature.onboarding.impl.PictureLook
import dev.taiphuong.motif.feature.onboarding.impl.iosPicture
import kotlin.test.Test

class TastesScreenshotTest {
    @Test
    fun tastes() = capture(TASTES_PICTURE, filledTastes, PictureLook.entries)

    @Test
    fun withoutPicks() = capture(EMPTY_TASTES_PICTURE, emptyTastes, phoneLooks)

    @Test
    fun fillAgain() = captureQuestion(TasteQuestion.FILL_AGAIN)

    @Test
    fun startOver() = captureQuestion(TasteQuestion.START_OVER)

    @Test
    fun reset() = captureQuestion(TasteQuestion.RESET)

    private fun captureQuestion(question: TasteQuestion) =
        capture(question.pictureName, filledTastes.copy(question = question), phoneLooks)

    private fun capture(name: String, state: TastesUiState, looks: List<PictureLook>) = looks.forEach { look ->
        iosPicture(look.pictureName(name), look) { TastesPicture(state, look.isDark) }
    }
}
