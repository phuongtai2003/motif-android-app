package dev.taiphuong.motif.domain.taste.rule

import dev.taiphuong.motif.domain.design.model.TextTheme
import dev.taiphuong.motif.domain.design.model.ThemeTexts
import dev.taiphuong.motif.domain.design.model.TonePreset

internal fun ThemeTexts.designNames(tone: TonePreset, theme: TextTheme): List<String> =
    toneWords.getValue(tone.name).flatMap { toneWord -> theme.words.map { "$toneWord $it" } }
