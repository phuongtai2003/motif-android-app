package dev.taiphuong.motif.core.render.code.swiftui

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.hasRoomForScene
import dev.taiphuong.motif.core.render.code.swiftui.reading.bigValueCode
import dev.taiphuong.motif.core.render.code.swiftui.reading.captionChip
import dev.taiphuong.motif.core.render.code.swiftui.reading.captionInCapitals
import dev.taiphuong.motif.core.render.code.swiftui.reading.chatCode
import dev.taiphuong.motif.core.render.code.swiftui.reading.checklistCode
import dev.taiphuong.motif.core.render.code.swiftui.reading.coloredBigValue
import dev.taiphuong.motif.core.render.code.swiftui.reading.coloredTitle
import dev.taiphuong.motif.core.render.code.swiftui.reading.filledBigValue
import dev.taiphuong.motif.core.render.code.swiftui.reading.filledHeader
import dev.taiphuong.motif.core.render.code.swiftui.reading.filledSides
import dev.taiphuong.motif.core.render.code.swiftui.reading.filledTags
import dev.taiphuong.motif.core.render.code.swiftui.reading.flower
import dev.taiphuong.motif.core.render.code.swiftui.reading.headerWithLine
import dev.taiphuong.motif.core.render.code.swiftui.reading.itemOnCard
import dev.taiphuong.motif.core.render.code.swiftui.reading.itemWithBox
import dev.taiphuong.motif.core.render.code.swiftui.reading.itemWithCircle
import dev.taiphuong.motif.core.render.code.swiftui.reading.itemWithSticker
import dev.taiphuong.motif.core.render.code.swiftui.reading.largeLine
import dev.taiphuong.motif.core.render.code.swiftui.reading.largeTitle
import dev.taiphuong.motif.core.render.code.swiftui.reading.linesCode
import dev.taiphuong.motif.core.render.code.swiftui.reading.listCode
import dev.taiphuong.motif.core.render.code.swiftui.reading.listWithLinesCode
import dev.taiphuong.motif.core.render.code.swiftui.reading.markedLine
import dev.taiphuong.motif.core.render.code.swiftui.reading.markedTitle
import dev.taiphuong.motif.core.render.code.swiftui.reading.messageInBubble
import dev.taiphuong.motif.core.render.code.swiftui.reading.messageWithLine
import dev.taiphuong.motif.core.render.code.swiftui.reading.outlinedTags
import dev.taiphuong.motif.core.render.code.swiftui.reading.pictureCode
import dev.taiphuong.motif.core.render.code.swiftui.reading.pictureInCircle
import dev.taiphuong.motif.core.render.code.swiftui.reading.pictureInFlower
import dev.taiphuong.motif.core.render.code.swiftui.reading.plainBigValue
import dev.taiphuong.motif.core.render.code.swiftui.reading.plainCaption
import dev.taiphuong.motif.core.render.code.swiftui.reading.plainParagraph
import dev.taiphuong.motif.core.render.code.swiftui.reading.plainPicture
import dev.taiphuong.motif.core.render.code.swiftui.reading.quote
import dev.taiphuong.motif.core.render.code.swiftui.reading.sceneCode
import dev.taiphuong.motif.core.render.code.swiftui.reading.sidesWithLine
import dev.taiphuong.motif.core.render.code.swiftui.reading.tableCode
import dev.taiphuong.motif.core.render.code.swiftui.reading.tableRow
import dev.taiphuong.motif.core.render.code.swiftui.reading.tableRowWithPadding
import dev.taiphuong.motif.core.render.code.swiftui.reading.tagsCode
import dev.taiphuong.motif.core.render.code.swiftui.reading.twoSidesCode
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.blocks.CountLines
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock

internal fun swiftUiPieceOf(
    placed: PlacedBlock,
    isAloneInRow: Boolean,
    countNumberLines: CountLines,
): BlockCode {
    val block = placed.block
    val isCentered = isAloneInRow && !placed.isOnPanel
    return when (placed.look) {
        BlockLook.HEADING_LARGE -> BlockCode("Title(text: ${block.text(0)})", largeTitle)

        BlockLook.HEADING_COLORED -> BlockCode("Title(text: ${block.text(0)})", coloredTitle)

        BlockLook.HEADING_MARKER -> BlockCode("Title(text: ${block.text(0)})", markedTitle)

        BlockLook.TEXT_PLAIN -> BlockCode("Paragraph(text: ${block.text(0)})", plainParagraph)

        BlockLook.TEXT_QUOTE -> BlockCode("Paragraph(text: ${block.text(0)})", quote)

        BlockLook.CAPTION_PLAIN -> BlockCode("Caption(text: ${block.text(0)})", plainCaption)

        BlockLook.CAPTION_CAPITALS -> BlockCode("Caption(text: ${block.text(0)})", captionInCapitals)

        BlockLook.CAPTION_CHIP -> BlockCode("Caption(text: ${block.text(0)})", captionChip)

        BlockLook.BIG_VALUE_PLAIN -> bigValueCode(placed, isCentered, countNumberLines, plainBigValue)

        BlockLook.BIG_VALUE_COLORED -> bigValueCode(placed, isCentered, countNumberLines, coloredBigValue)

        BlockLook.BIG_VALUE_FILLED -> bigValueCode(placed, isCentered, countNumberLines, filledBigValue)

        BlockLook.TWO_SIDES_LINE -> twoSidesCode(placed, countNumberLines, sidesWithLine)

        BlockLook.TWO_SIDES_FILLED -> twoSidesCode(placed, countNumberLines, filledSides)

        BlockLook.LINES_LARGE -> linesCode(block, largeLine)

        BlockLook.LINES_MARKER -> linesCode(block, markedLine)

        BlockLook.PICTURE_CIRCLE -> pictureCode(placed, pictureInCircle)

        BlockLook.PICTURE_FLOWER -> pictureCode(placed, pictureInFlower, flower)

        BlockLook.PICTURE_SCENE ->
            if (placed.hasRoomForScene()) sceneCode(placed) else pictureCode(placed, pictureInCircle)

        BlockLook.PICTURE_PLAIN -> pictureCode(placed, plainPicture)

        BlockLook.LIST_STICKERS -> listCode(placed, itemWithSticker)

        BlockLook.LIST_LINES -> listWithLinesCode(placed)

        BlockLook.LIST_CARDS -> listCode(placed, itemOnCard)

        BlockLook.CHECKLIST_BOXES -> checklistCode(placed, itemWithBox)

        BlockLook.CHECKLIST_CIRCLES -> checklistCode(placed, itemWithCircle)

        BlockLook.TABLE_LINES -> tableCode(block, headerWithLine, tableRow)

        BlockLook.TABLE_HEADER -> tableCode(block, filledHeader, tableRowWithPadding)

        BlockLook.TAGS_OUTLINED -> tagsCode(block, outlinedTags)

        BlockLook.TAGS_FILLED -> tagsCode(block, filledTags)

        BlockLook.CHAT_BUBBLES -> chatCode(placed, messageInBubble)

        BlockLook.CHAT_LINES -> chatCode(placed, messageWithLine)

        else -> error("${placed.look} has no SwiftUI code yet")
    }
}
