package dev.taiphuong.motif.domain.practice.model

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.prompt.DetailKind

internal data class ReadGuess(
    val meanings: Set<Meaning> = emptySet(),
    val colors: List<NamedColor> = emptyList(),
)

internal sealed interface Meaning {
    data class Type(val type: ComponentType) : Meaning

    data class Block(val kind: BlockKind) : Meaning

    data object QuoteOfWidget : Meaning

    data class Font(val name: String) : Meaning

    enum class Corners : Meaning { ROUND, SHARP }

    enum class Space : Meaning { TIGHT, COMFORTABLE, AIRY }

    enum class Border : Meaning { ANY, THIN, THICK, NONE }

    data object SeeThrough : Meaning

    data object Dark : Meaning

    data object LightPage : Meaning
}

internal val colorKinds = setOf(
    DetailKind.BACKGROUND,
    DetailKind.PANELS,
    DetailKind.MAIN_COLOR,
    DetailKind.SECOND_COLOR,
    DetailKind.TEXT_COLOR,
)

internal data class NamedColor(
    val hex: String,
    val name: String? = null,
    val tone: Tone? = null,
    val words: String? = null,
    val allowedKinds: Set<DetailKind> = colorKinds,
)

internal enum class Tone { DARK, LIGHT }
