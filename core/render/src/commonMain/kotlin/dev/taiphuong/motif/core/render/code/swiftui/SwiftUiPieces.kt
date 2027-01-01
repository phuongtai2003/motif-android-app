package dev.taiphuong.motif.core.render.code.swiftui

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.hasRoomForScene
import dev.taiphuong.motif.core.render.code.swiftui.numbers.barsAsSteps
import dev.taiphuong.motif.core.render.code.swiftui.numbers.barsCode
import dev.taiphuong.motif.core.render.code.swiftui.numbers.curveCode
import dev.taiphuong.motif.core.render.code.swiftui.numbers.curveLine
import dev.taiphuong.motif.core.render.code.swiftui.numbers.curveWithArea
import dev.taiphuong.motif.core.render.code.swiftui.numbers.curveWithDots
import dev.taiphuong.motif.core.render.code.swiftui.numbers.gaugeCode
import dev.taiphuong.motif.core.render.code.swiftui.numbers.onlyStars
import dev.taiphuong.motif.core.render.code.swiftui.numbers.playerCode
import dev.taiphuong.motif.core.render.code.swiftui.numbers.playerWithBar
import dev.taiphuong.motif.core.render.code.swiftui.numbers.playerWithSound
import dev.taiphuong.motif.core.render.code.swiftui.numbers.progressBar
import dev.taiphuong.motif.core.render.code.swiftui.numbers.progressCode
import dev.taiphuong.motif.core.render.code.swiftui.numbers.progressInPieces
import dev.taiphuong.motif.core.render.code.swiftui.numbers.progressWave
import dev.taiphuong.motif.core.render.code.swiftui.numbers.ringCode
import dev.taiphuong.motif.core.render.code.swiftui.numbers.slimBars
import dev.taiphuong.motif.core.render.code.swiftui.numbers.smallThickRing
import dev.taiphuong.motif.core.render.code.swiftui.numbers.smallThinRing
import dev.taiphuong.motif.core.render.code.swiftui.numbers.smoothPath
import dev.taiphuong.motif.core.render.code.swiftui.numbers.solidBars
import dev.taiphuong.motif.core.render.code.swiftui.numbers.starsCode
import dev.taiphuong.motif.core.render.code.swiftui.numbers.starsWithNumber
import dev.taiphuong.motif.core.render.code.swiftui.numbers.thickRing
import dev.taiphuong.motif.core.render.code.swiftui.numbers.thinRing
import dev.taiphuong.motif.core.render.code.swiftui.numbers.wavePath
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
import dev.taiphuong.motif.core.render.code.swiftui.touching.buttonCode
import dev.taiphuong.motif.core.render.code.swiftui.touching.buttonWithShadow
import dev.taiphuong.motif.core.render.code.swiftui.touching.calendarCode
import dev.taiphuong.motif.core.render.code.swiftui.touching.calendarWithCircles
import dev.taiphuong.motif.core.render.code.swiftui.touching.calendarWithTiles
import dev.taiphuong.motif.core.render.code.swiftui.touching.choiceInRowsCode
import dev.taiphuong.motif.core.render.code.swiftui.touching.choiceOfChipsCode
import dev.taiphuong.motif.core.render.code.swiftui.touching.fieldCode
import dev.taiphuong.motif.core.render.code.swiftui.touching.fieldWithLine
import dev.taiphuong.motif.core.render.code.swiftui.touching.filledButton
import dev.taiphuong.motif.core.render.code.swiftui.touching.filledField
import dev.taiphuong.motif.core.render.code.swiftui.touching.floatingNavigation
import dev.taiphuong.motif.core.render.code.swiftui.touching.joinedChoiceCode
import dev.taiphuong.motif.core.render.code.swiftui.touching.joinedStepper
import dev.taiphuong.motif.core.render.code.swiftui.touching.keysAsTiles
import dev.taiphuong.motif.core.render.code.swiftui.touching.keysCode
import dev.taiphuong.motif.core.render.code.swiftui.touching.loaderCode
import dev.taiphuong.motif.core.render.code.swiftui.touching.loaderDots
import dev.taiphuong.motif.core.render.code.swiftui.touching.loaderRing
import dev.taiphuong.motif.core.render.code.swiftui.touching.loaderWave
import dev.taiphuong.motif.core.render.code.swiftui.touching.navigationCode
import dev.taiphuong.motif.core.render.code.swiftui.touching.navigationWithLine
import dev.taiphuong.motif.core.render.code.swiftui.touching.navigationWithPill
import dev.taiphuong.motif.core.render.code.swiftui.touching.outlinedButton
import dev.taiphuong.motif.core.render.code.swiftui.touching.outlinedField
import dev.taiphuong.motif.core.render.code.swiftui.touching.outlinedKeys
import dev.taiphuong.motif.core.render.code.swiftui.touching.roundKeys
import dev.taiphuong.motif.core.render.code.swiftui.touching.roundSwitch
import dev.taiphuong.motif.core.render.code.swiftui.touching.secondButtonCode
import dev.taiphuong.motif.core.render.code.swiftui.touching.sliderAsBlock
import dev.taiphuong.motif.core.render.code.swiftui.touching.sliderCode
import dev.taiphuong.motif.core.render.code.swiftui.touching.sliderWithThumb
import dev.taiphuong.motif.core.render.code.swiftui.touching.softSecondButton
import dev.taiphuong.motif.core.render.code.swiftui.touching.squareSwitch
import dev.taiphuong.motif.core.render.code.swiftui.touching.stepperCode
import dev.taiphuong.motif.core.render.code.swiftui.touching.stepperWithRoundButtons
import dev.taiphuong.motif.core.render.code.swiftui.touching.switchCode
import dev.taiphuong.motif.core.render.code.swiftui.touching.underlinedSecondButton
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

        BlockLook.BARS_SOLID -> barsCode(placed, solidBars)

        BlockLook.BARS_SLIM -> barsCode(placed, slimBars)

        BlockLook.BARS_STEPS -> barsCode(placed, barsAsSteps)

        BlockLook.CURVE_LINE -> curveCode(placed, curveLine, smoothPath)

        BlockLook.CURVE_AREA -> curveCode(placed, curveWithArea, smoothPath)

        BlockLook.CURVE_DOTS -> curveCode(placed, curveWithDots)

        BlockLook.RING_THIN -> ringCode(placed, large = thinRing, small = smallThinRing)

        BlockLook.RING_THICK -> ringCode(placed, large = thickRing, small = smallThickRing)

        BlockLook.RING_GAUGE -> gaugeCode(placed)

        BlockLook.PROGRESS_BAR -> progressCode(block, progressBar)

        BlockLook.PROGRESS_WAVE -> progressCode(block, progressWave, wavePath)

        BlockLook.PROGRESS_STEPS -> progressCode(block, progressInPieces)

        BlockLook.PLAYER_BAR -> playerCode(block, playerWithBar)

        BlockLook.PLAYER_SOUND -> playerCode(block, playerWithSound)

        BlockLook.STARS_STARS -> starsCode(block, onlyStars)

        BlockLook.STARS_NUMBER -> starsCode(block, starsWithNumber)

        BlockLook.BUTTON_FILLED -> buttonCode(placed, filledButton)

        BlockLook.BUTTON_OUTLINED -> buttonCode(placed, outlinedButton)

        BlockLook.BUTTON_SHADOW -> buttonCode(placed, buttonWithShadow)

        BlockLook.SECOND_BUTTON_UNDERLINED -> secondButtonCode(placed, underlinedSecondButton)

        BlockLook.SECOND_BUTTON_SOFT -> secondButtonCode(placed, softSecondButton)

        BlockLook.FIELD_OUTLINED -> fieldCode(placed, outlinedField)

        BlockLook.FIELD_FILLED -> fieldCode(placed, filledField)

        BlockLook.FIELD_LINE -> fieldCode(placed, fieldWithLine)

        BlockLook.SWITCH_ROUND -> switchCode(block, roundSwitch)

        BlockLook.SWITCH_SQUARE -> switchCode(block, squareSwitch)

        BlockLook.SLIDER_THUMB -> sliderCode(placed, sliderWithThumb)

        BlockLook.SLIDER_BLOCK -> sliderCode(placed, sliderAsBlock)

        BlockLook.STEPPER_ROUND -> stepperCode(block, stepperWithRoundButtons)

        BlockLook.STEPPER_JOINED -> stepperCode(block, joinedStepper)

        BlockLook.KEYS_TILES -> keysCode(placed, keysAsTiles)

        BlockLook.KEYS_OUTLINED -> keysCode(placed, outlinedKeys)

        BlockLook.KEYS_ROUND -> keysCode(placed, roundKeys)

        BlockLook.CHOICE_JOINED -> joinedChoiceCode(placed)

        BlockLook.CHOICE_CHIPS -> choiceOfChipsCode(block)

        BlockLook.CHOICE_ROWS -> choiceInRowsCode(block)

        BlockLook.CALENDAR_CIRCLE -> calendarCode(placed, calendarWithCircles)

        BlockLook.CALENDAR_TILES -> calendarCode(placed, calendarWithTiles)

        BlockLook.NAVIGATION_PILL -> navigationCode(placed, navigationWithPill)

        BlockLook.NAVIGATION_FLOATING -> navigationCode(placed, floatingNavigation)

        BlockLook.NAVIGATION_LINE -> navigationCode(placed, navigationWithLine)

        BlockLook.LOADER_RING -> loaderCode(block, loaderRing)

        BlockLook.LOADER_DOTS -> loaderCode(block, loaderDots)

        BlockLook.LOADER_WAVE -> loaderCode(block, loaderWave, wavePath)
    }
}
