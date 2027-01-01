package dev.taiphuong.motif.core.render.code.compose

import dev.taiphuong.motif.core.render.code.BlockCode
import dev.taiphuong.motif.core.render.code.compose.numbers.barsAsSteps
import dev.taiphuong.motif.core.render.code.compose.numbers.barsCode
import dev.taiphuong.motif.core.render.code.compose.numbers.curveCode
import dev.taiphuong.motif.core.render.code.compose.numbers.curveLine
import dev.taiphuong.motif.core.render.code.compose.numbers.curveWithArea
import dev.taiphuong.motif.core.render.code.compose.numbers.curveWithDots
import dev.taiphuong.motif.core.render.code.compose.numbers.gaugeCode
import dev.taiphuong.motif.core.render.code.compose.numbers.onlyStars
import dev.taiphuong.motif.core.render.code.compose.numbers.playerCode
import dev.taiphuong.motif.core.render.code.compose.numbers.playerWithBar
import dev.taiphuong.motif.core.render.code.compose.numbers.playerWithSound
import dev.taiphuong.motif.core.render.code.compose.numbers.progressBar
import dev.taiphuong.motif.core.render.code.compose.numbers.progressCode
import dev.taiphuong.motif.core.render.code.compose.numbers.progressInPieces
import dev.taiphuong.motif.core.render.code.compose.numbers.progressWave
import dev.taiphuong.motif.core.render.code.compose.numbers.ringCode
import dev.taiphuong.motif.core.render.code.compose.numbers.slimBars
import dev.taiphuong.motif.core.render.code.compose.numbers.smallThickRing
import dev.taiphuong.motif.core.render.code.compose.numbers.smallThinRing
import dev.taiphuong.motif.core.render.code.compose.numbers.smoothPath
import dev.taiphuong.motif.core.render.code.compose.numbers.solidBars
import dev.taiphuong.motif.core.render.code.compose.numbers.starsCode
import dev.taiphuong.motif.core.render.code.compose.numbers.starsWithNumber
import dev.taiphuong.motif.core.render.code.compose.numbers.thickRing
import dev.taiphuong.motif.core.render.code.compose.numbers.thinRing
import dev.taiphuong.motif.core.render.code.compose.numbers.wavePath
import dev.taiphuong.motif.core.render.code.compose.reading.bigValueCode
import dev.taiphuong.motif.core.render.code.compose.reading.captionChip
import dev.taiphuong.motif.core.render.code.compose.reading.captionInCapitals
import dev.taiphuong.motif.core.render.code.compose.reading.chatCode
import dev.taiphuong.motif.core.render.code.compose.reading.checklistCode
import dev.taiphuong.motif.core.render.code.compose.reading.coloredBigValue
import dev.taiphuong.motif.core.render.code.compose.reading.coloredTitle
import dev.taiphuong.motif.core.render.code.compose.reading.filledBigValue
import dev.taiphuong.motif.core.render.code.compose.reading.filledHeader
import dev.taiphuong.motif.core.render.code.compose.reading.filledSides
import dev.taiphuong.motif.core.render.code.compose.reading.filledTags
import dev.taiphuong.motif.core.render.code.compose.reading.flowerShape
import dev.taiphuong.motif.core.render.code.compose.reading.headerWithLine
import dev.taiphuong.motif.core.render.code.compose.reading.itemOnCard
import dev.taiphuong.motif.core.render.code.compose.reading.itemWithBox
import dev.taiphuong.motif.core.render.code.compose.reading.itemWithCircle
import dev.taiphuong.motif.core.render.code.compose.reading.itemWithSticker
import dev.taiphuong.motif.core.render.code.compose.reading.largeLine
import dev.taiphuong.motif.core.render.code.compose.reading.largeTitle
import dev.taiphuong.motif.core.render.code.compose.reading.listCode
import dev.taiphuong.motif.core.render.code.compose.reading.listWithLinesCode
import dev.taiphuong.motif.core.render.code.compose.reading.markedLine
import dev.taiphuong.motif.core.render.code.compose.reading.markedTitle
import dev.taiphuong.motif.core.render.code.compose.reading.messageInBubble
import dev.taiphuong.motif.core.render.code.compose.reading.messageWithLine
import dev.taiphuong.motif.core.render.code.compose.reading.outlinedTags
import dev.taiphuong.motif.core.render.code.compose.reading.pictureCode
import dev.taiphuong.motif.core.render.code.compose.reading.pictureInCircle
import dev.taiphuong.motif.core.render.code.compose.reading.pictureInFlower
import dev.taiphuong.motif.core.render.code.compose.reading.plainBigValue
import dev.taiphuong.motif.core.render.code.compose.reading.plainCaption
import dev.taiphuong.motif.core.render.code.compose.reading.plainParagraph
import dev.taiphuong.motif.core.render.code.compose.reading.plainPicture
import dev.taiphuong.motif.core.render.code.compose.reading.quote
import dev.taiphuong.motif.core.render.code.compose.reading.sceneCode
import dev.taiphuong.motif.core.render.code.compose.reading.sidesWithLine
import dev.taiphuong.motif.core.render.code.compose.reading.tableCode
import dev.taiphuong.motif.core.render.code.compose.reading.tableRow
import dev.taiphuong.motif.core.render.code.compose.reading.tableRowWithPadding
import dev.taiphuong.motif.core.render.code.compose.reading.twoSidesCode
import dev.taiphuong.motif.core.render.code.compose.touching.buttonCode
import dev.taiphuong.motif.core.render.code.compose.touching.buttonWithShadow
import dev.taiphuong.motif.core.render.code.compose.touching.calendarCode
import dev.taiphuong.motif.core.render.code.compose.touching.calendarWithCircles
import dev.taiphuong.motif.core.render.code.compose.touching.calendarWithTiles
import dev.taiphuong.motif.core.render.code.compose.touching.choiceCode
import dev.taiphuong.motif.core.render.code.compose.touching.choiceInRows
import dev.taiphuong.motif.core.render.code.compose.touching.choiceOfChips
import dev.taiphuong.motif.core.render.code.compose.touching.fieldCode
import dev.taiphuong.motif.core.render.code.compose.touching.fieldWithLine
import dev.taiphuong.motif.core.render.code.compose.touching.filledButton
import dev.taiphuong.motif.core.render.code.compose.touching.filledField
import dev.taiphuong.motif.core.render.code.compose.touching.floatingNavigation
import dev.taiphuong.motif.core.render.code.compose.touching.joinedChoiceCode
import dev.taiphuong.motif.core.render.code.compose.touching.joinedStepper
import dev.taiphuong.motif.core.render.code.compose.touching.keysAsTiles
import dev.taiphuong.motif.core.render.code.compose.touching.keysCode
import dev.taiphuong.motif.core.render.code.compose.touching.loaderCode
import dev.taiphuong.motif.core.render.code.compose.touching.loaderDots
import dev.taiphuong.motif.core.render.code.compose.touching.loaderRing
import dev.taiphuong.motif.core.render.code.compose.touching.loaderWave
import dev.taiphuong.motif.core.render.code.compose.touching.navigationCode
import dev.taiphuong.motif.core.render.code.compose.touching.navigationWithLine
import dev.taiphuong.motif.core.render.code.compose.touching.navigationWithPill
import dev.taiphuong.motif.core.render.code.compose.touching.outlinedButton
import dev.taiphuong.motif.core.render.code.compose.touching.outlinedField
import dev.taiphuong.motif.core.render.code.compose.touching.outlinedKeys
import dev.taiphuong.motif.core.render.code.compose.touching.roundKeys
import dev.taiphuong.motif.core.render.code.compose.touching.roundSwitch
import dev.taiphuong.motif.core.render.code.compose.touching.secondButtonCode
import dev.taiphuong.motif.core.render.code.compose.touching.sliderAsBlock
import dev.taiphuong.motif.core.render.code.compose.touching.sliderCode
import dev.taiphuong.motif.core.render.code.compose.touching.sliderWithThumb
import dev.taiphuong.motif.core.render.code.compose.touching.softSecondButton
import dev.taiphuong.motif.core.render.code.compose.touching.squareSwitch
import dev.taiphuong.motif.core.render.code.compose.touching.stepperCode
import dev.taiphuong.motif.core.render.code.compose.touching.stepperWithRoundButtons
import dev.taiphuong.motif.core.render.code.compose.touching.switchCode
import dev.taiphuong.motif.core.render.code.compose.touching.underlinedSecondButton
import dev.taiphuong.motif.core.render.code.hasRoomForScene
import dev.taiphuong.motif.core.render.code.stretchedHeight
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.blocks.CountLines
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock

internal fun composePieceOf(
    placed: PlacedBlock,
    isAloneInRow: Boolean,
    countNumberLines: CountLines,
): BlockCode {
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
            if (placed.hasRoomForScene()) sceneCode(placed) else pictureCode(placed, pictureInCircle)

        BlockLook.PICTURE_PLAIN -> pictureCode(placed, plainPicture)

        BlockLook.LIST_STICKERS -> listCode(placed, itemWithSticker)

        BlockLook.LIST_LINES -> listWithLinesCode(placed)

        BlockLook.LIST_CARDS -> listCode(placed, itemOnCard)

        BlockLook.CHECKLIST_BOXES -> checklistCode(placed, itemWithBox)

        BlockLook.CHECKLIST_CIRCLES -> checklistCode(placed, itemWithCircle)

        BlockLook.TABLE_LINES -> tableCode(block, headerWithLine, tableRow)

        BlockLook.TABLE_HEADER -> tableCode(block, filledHeader, tableRowWithPadding)

        BlockLook.TAGS_OUTLINED -> BlockCode("Tags(${block.texts()})", outlinedTags)

        BlockLook.TAGS_FILLED -> BlockCode("Tags(${block.texts()})", filledTags)

        BlockLook.CHAT_BUBBLES -> chatCode(block, messageInBubble)

        BlockLook.CHAT_LINES -> chatCode(block, messageWithLine)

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

        BlockLook.CHOICE_CHIPS -> choiceCode(block, choiceOfChips)

        BlockLook.CHOICE_ROWS -> choiceCode(block, choiceInRows)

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

internal fun PlacedBlock.heightWhenStretched(): String = stretchedHeight()?.let { ", height = $it.dp" }.orEmpty()
