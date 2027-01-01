package dev.taiphuong.motif.core.designsystem.text

fun String.fittedInto(textBefore: String, longestLength: Int): String {
    if (length <= longestLength) return this
    val textInFront = commonPrefixWith(textBefore)
    val textBehind = removePrefix(textInFront)
        .commonSuffixWith(textBefore.removePrefix(textInFront))
        .dropWhile { it.isLowSurrogate() }
    return take(longestLength - textBehind.length).dropLastWhile { it.isHighSurrogate() } + textBehind
}
