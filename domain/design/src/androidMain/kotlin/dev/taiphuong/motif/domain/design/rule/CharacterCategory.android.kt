package dev.taiphuong.motif.domain.design.rule

internal actual fun categoryOf(wholeCharacter: String): CharCategory =
    CharCategory.valueOf(Character.getType(wholeCharacter.codePointAt(0)))
