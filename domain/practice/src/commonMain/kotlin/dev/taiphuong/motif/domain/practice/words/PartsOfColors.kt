package dev.taiphuong.motif.domain.practice.words

import dev.taiphuong.motif.domain.design.prompt.DetailKind
import dev.taiphuong.motif.domain.practice.model.colorKinds

private val kindsByPartWord =
    listOf("text", "letter", "font", "type").associateWith { setOf(DetailKind.TEXT_COLOR) } +
        listOf("background", "page", "screen", "card", "panel", "box")
            .associateWith { setOf(DetailKind.BACKGROUND, DetailKind.PANELS) } +
        listOf("button", "accent").associateWith { setOf(DetailKind.MAIN_COLOR, DetailKind.SECOND_COLOR) }

internal fun kindsAllowedBy(words: List<String?>): Set<DetailKind> =
    words.firstNotNullOfOrNull(::kindsOfPartWord) ?: colorKinds

private fun kindsOfPartWord(word: String?): Set<DetailKind>? =
    word?.let { kindsByPartWord.entries.find { (partWord, _) -> it.isFormOf(partWord) }?.value }
