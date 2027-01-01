package dev.taiphuong.motif.domain.practice.model

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.blocks.BlockKind

internal data class ReadGuess(
    val meanings: Set<Meaning> = emptySet(),
    val colors: List<NamedColor> = emptyList(),
)

internal sealed interface Meaning {
    data class Type(val type: ComponentType) : Meaning

    data class Block(val kind: BlockKind) : Meaning

    data class Font(val name: String) : Meaning

    enum class Corners : Meaning { ROUND, SHARP }

    enum class Space : Meaning { TIGHT, COMFORTABLE, AIRY }

    enum class Border : Meaning { ANY, THIN, THICK, NONE }

    data object SeeThrough : Meaning

    data object Dark : Meaning

    data object LightPage : Meaning
}

internal data class NamedColor(
    val hex: String,
    val name: String? = null,
    val tone: Tone? = null,
    val words: String? = null,
)

internal enum class Tone { DARK, LIGHT }
