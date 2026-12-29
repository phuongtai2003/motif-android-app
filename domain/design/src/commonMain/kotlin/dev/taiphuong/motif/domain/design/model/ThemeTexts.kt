package dev.taiphuong.motif.domain.design.model

data class ThemeTexts(val toneWords: Map<String, List<String>>, val themes: List<TextTheme>) {
    init {
        require(toneWords.isNotEmpty()) { "Theme texts need the words of at least one tone." }
        toneWords.forEach { (tone, words) ->
            require(tone.isNotBlank()) { "A tone needs a name." }
            require(words.isNotEmpty()) { "Tone $tone needs at least one word." }
        }
        require(themes.isNotEmpty()) { "Theme texts need at least one theme." }
    }
}

data class TextTheme(
    val name: String,
    val words: List<String>,
    val sets: Map<String, List<Map<String, String>>>,
) {
    init {
        require(name.isNotBlank()) { "A theme needs a name." }
        require(words.isNotEmpty()) { "Theme $name needs at least one word." }
        require(sets.isNotEmpty()) { "Theme $name needs sets for at least one template." }
        sets.forEach { (template, setsOfTemplate) ->
            require(setsOfTemplate.isNotEmpty()) { "Theme $name needs at least one set for template $template." }
        }
    }
}
