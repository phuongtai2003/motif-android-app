package dev.taiphuong.motif.core.render.code

import dev.taiphuong.motif.core.render.code.reading.bigValueCode
import dev.taiphuong.motif.core.render.code.reading.captionChip
import dev.taiphuong.motif.core.render.code.reading.captionInCapitals
import dev.taiphuong.motif.core.render.code.reading.chatCode
import dev.taiphuong.motif.core.render.code.reading.checklistCode
import dev.taiphuong.motif.core.render.code.reading.coloredBigValue
import dev.taiphuong.motif.core.render.code.reading.coloredTitle
import dev.taiphuong.motif.core.render.code.reading.filledBigValue
import dev.taiphuong.motif.core.render.code.reading.filledSides
import dev.taiphuong.motif.core.render.code.reading.filledTags
import dev.taiphuong.motif.core.render.code.reading.flowerShape
import dev.taiphuong.motif.core.render.code.reading.itemOnCard
import dev.taiphuong.motif.core.render.code.reading.itemWithBox
import dev.taiphuong.motif.core.render.code.reading.itemWithCircle
import dev.taiphuong.motif.core.render.code.reading.itemWithSticker
import dev.taiphuong.motif.core.render.code.reading.largeLine
import dev.taiphuong.motif.core.render.code.reading.largeTitle
import dev.taiphuong.motif.core.render.code.reading.listCode
import dev.taiphuong.motif.core.render.code.reading.listWithLinesCode
import dev.taiphuong.motif.core.render.code.reading.markedLine
import dev.taiphuong.motif.core.render.code.reading.markedTitle
import dev.taiphuong.motif.core.render.code.reading.messageInBubble
import dev.taiphuong.motif.core.render.code.reading.messageWithLine
import dev.taiphuong.motif.core.render.code.reading.outlinedTags
import dev.taiphuong.motif.core.render.code.reading.pictureCode
import dev.taiphuong.motif.core.render.code.reading.pictureInCircle
import dev.taiphuong.motif.core.render.code.reading.pictureInFlower
import dev.taiphuong.motif.core.render.code.reading.plainBigValue
import dev.taiphuong.motif.core.render.code.reading.plainCaption
import dev.taiphuong.motif.core.render.code.reading.plainParagraph
import dev.taiphuong.motif.core.render.code.reading.plainPicture
import dev.taiphuong.motif.core.render.code.reading.quote
import dev.taiphuong.motif.core.render.code.reading.sceneCode
import dev.taiphuong.motif.core.render.code.reading.sidesWithLine
import dev.taiphuong.motif.core.render.code.reading.tableCode
import dev.taiphuong.motif.core.render.code.reading.tableWithHeader
import dev.taiphuong.motif.core.render.code.reading.tableWithLines
import dev.taiphuong.motif.core.render.code.reading.twoSidesCode
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.blocks.CountLines
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock

private const val NARROWEST_SCENE = 200f

internal class BlockCode(val calls: List<String>, val functions: List<String>) {
    constructor(call: String, vararg functions: String) : this(listOf(call), functions.toList())
}

internal fun codeOf(placed: PlacedBlock, isAloneInRow: Boolean, countNumberLines: CountLines): BlockCode {
    val block = placed.block
    val isCentered = isAloneInRow && !placed.isOnPanel
    return when (placed.look) {
        BlockLook.HEADING_LARGE -> BlockCode("Title(${block.text(0)})", largeTitle)

        BlockLook.HEADING_COLORED -> BlockCode("Title(${block.text(0)})", coloredTitle)

        BlockLook.HEADING_MARKER -> BlockCode("Title(${block.text(0)})", markedTitle)

        BlockLook.TEXT_PLAIN -> BlockCode("Paragraph(${block.text(0)})", plainParagraph)

        BlockLook.TEXT_QUOTE -> BlockCode("Paragraph(${block.text(0)})", quote)

        BlockLook.CAPTION_PLAIN -> BlockCode("Caption(${block.text(0)})", plainCaption)

        BlockLook.CAPTION_CAPITALS -> BlockCode("Caption(${block.text(0)})", captionInCapitals)

        BlockLook.CAPTION_CHIP -> BlockCode("Caption(${block.text(0)})", captionChip)

        BlockLook.BIG_VALUE_PLAIN -> bigValueCode(placed, isCentered, countNumberLines, plainBigValue)

        BlockLook.BIG_VALUE_COLORED -> bigValueCode(placed, isCentered, countNumberLines, coloredBigValue)

        BlockLook.BIG_VALUE_FILLED -> bigValueCode(placed, isCentered, countNumberLines, filledBigValue)

        BlockLook.TWO_SIDES_LINE -> twoSidesCode(placed, countNumberLines, sidesWithLine)

        BlockLook.TWO_SIDES_FILLED -> twoSidesCode(placed, countNumberLines, filledSides)

        BlockLook.LINES_LARGE -> BlockCode("CenteredLines(${block.texts()})", largeLine)

        BlockLook.LINES_MARKER -> BlockCode("CenteredLines(${block.texts()})", markedLine)

        BlockLook.PICTURE_CIRCLE -> pictureCode(placed, pictureInCircle)

        BlockLook.PICTURE_FLOWER -> pictureCode(placed, pictureInFlower, flowerShape)

        BlockLook.PICTURE_SCENE ->
            if (placed.frame.width > NARROWEST_SCENE) sceneCode(placed) else pictureCode(placed, pictureInCircle)

        BlockLook.PICTURE_PLAIN -> pictureCode(placed, plainPicture)

        BlockLook.LIST_STICKERS -> listCode(placed, itemWithSticker)

        BlockLook.LIST_LINES -> listWithLinesCode(placed)

        BlockLook.LIST_CARDS -> listCode(placed, itemOnCard)

        BlockLook.CHECKLIST_BOXES -> checklistCode(placed, itemWithBox)

        BlockLook.CHECKLIST_CIRCLES -> checklistCode(placed, itemWithCircle)

        BlockLook.TABLE_LINES -> tableCode(block, tableWithLines)

        BlockLook.TABLE_HEADER -> tableCode(block, tableWithHeader)

        BlockLook.TAGS_OUTLINED -> BlockCode("Tags(${block.texts()})", outlinedTags)

        BlockLook.TAGS_FILLED -> BlockCode("Tags(${block.texts()})", filledTags)

        BlockLook.CHAT_BUBBLES -> chatCode(block, messageInBubble)

        BlockLook.CHAT_LINES -> chatCode(block, messageWithLine)

        else -> error("${placed.look} has no code yet.")
    }
}

internal fun Block.text(index: Int): String = kotlinText(value(index))

internal fun Block.texts(): String = lines.first().joinToString { kotlinText(it) }

internal fun linesInColumn(lines: List<String>, gap: Int): List<String> = when {
    lines.size == 1 -> lines
    gap == 0 -> linesInside("Column", lines)
    else -> linesInside("Column(verticalArrangement = Arrangement.spacedBy($gap.dp))", lines)
}
