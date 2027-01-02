package dev.taiphuong.motif.core.render.widget.pieces

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.testing.fixture.strawberryClock
import dev.taiphuong.motif.domain.widget.model.LiveText
import dev.taiphuong.motif.domain.widget.model.LiveTextName
import dev.taiphuong.motif.domain.widget.model.TextPlate
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w600dp-h1200dp-xxhdpi")
class TextPiecesTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `places single characters stacked vertically with advances to each sibling`() {
        val time = LiveText(
            name = LiveTextName.TIME,
            left = 10f,
            baseline = 80f,
            width = 140f,
            size = 48f,
            isBold = true,
            letterSpacing = -1f,
            color = -16777216,
            isCentered = false,
            isCapitals = false,
            plate = null,
        )
        val pieces = listOf(
            TextPiece(time, "0"),
            TextPiece(time, "1"),
            TextPiece(time, ":", isBetweenDigits = true),
            TextPiece(time, "–"),
        )
        val places = mutableMapOf<Int, PiecePlace>()

        composeRule.setContent {
            Box(Modifier.size(600.dp, 1200.dp)) {
                TextPieces(strawberryClock, pieces) { index, place -> places[index] = place }
            }
        }
        composeRule.waitForIdle()

        assertEquals(pieces.indices.toSet(), places.keys)
        var previousBottom = 0
        pieces.indices.forEach { index ->
            val place = places.getValue(index)
            assertTrue(place.width > 0 && place.height > 0 && place.advance > 0f)
            assertTrue(place.y >= previousBottom)
            assertEquals(setOf("0", "1", ":", "–"), place.advances.keys)
            previousBottom = place.y + place.height
        }
    }

    @Test
    fun `places a word on its plate with padding and without sibling advances`() {
        val plate = TextPlate(color = -16777216, radius = 10f, left = 4f, top = 12f, height = 28f)
        val weekday = LiveText(
            name = LiveTextName.WEEKDAY,
            left = 13f,
            baseline = 32f,
            width = 90f,
            size = 20f,
            isBold = true,
            letterSpacing = 0f,
            color = -1,
            isCentered = false,
            isCapitals = false,
            plate = plate,
        )
        val pieces = listOf(TextPiece(weekday, "Monday"), TextPiece(weekday, "Wednesday"))
        val places = mutableMapOf<Int, PiecePlace>()

        composeRule.setContent {
            Box(Modifier.size(600.dp, 1200.dp)) {
                TextPieces(strawberryClock, pieces) { index, place -> places[index] = place }
            }
        }
        composeRule.waitForIdle()

        val monday = places.getValue(0)
        val wednesday = places.getValue(1)
        assertTrue(wednesday.width > monday.width)
        assertEquals(emptyMap(), monday.advances)
        assertTrue(monday.left < 0f)
        assertTrue(wednesday.y >= monday.y + monday.height)
    }
}
