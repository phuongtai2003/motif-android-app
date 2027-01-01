package dev.taiphuong.motif.core.testing.fixture

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.typesInFeed
import dev.taiphuong.motif.domain.design.blocks.readBlocks
import dev.taiphuong.motif.domain.design.model.ReadyMade

private const val SCREENS_OF_A_THEME = 4
private const val DESIGNS_OF_EACH_OTHER_TYPE = 2

private val themes = listOf(
    "music",
    "travel",
    "food",
    "fitness",
    "weather",
    "finance",
    "smart home",
    "social",
    "nature",
    "games",
    "learning",
    "wellness",
)

val sampleReadyMade: List<ReadyMade> = themes.flatMap { theme ->
    typesInFeed.flatMap { type ->
        val count = if (type == ComponentType.SCREEN) SCREENS_OF_A_THEME else DESIGNS_OF_EACH_OTHER_TYPE
        List(count) { index -> readyMade(theme, type, number = index + 1) }
    }
}

private fun readyMade(theme: String, type: ComponentType, number: Int): ReadyMade {
    val title = "$theme ${type.name.lowercase()} $number"
    val lines = "title: $title\nbutton: Open"
    return ReadyMade(theme, subject = title, title, checkNotNull(readBlocks(lines, type)) { "$title has no block." })
}
