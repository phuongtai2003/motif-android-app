package dev.taiphuong.motif.feature.widget.impl.homescreen

private val leadingDays = Regex("""^(\s*[Dd][Aa][Yy])[Ss](\b.*)""")

internal fun countdownCaptionForVoice(daysLeft: Int, caption: String): String =
    if (daysLeft == 1) leadingDays.replaceFirst(caption, "$1$2") else caption
