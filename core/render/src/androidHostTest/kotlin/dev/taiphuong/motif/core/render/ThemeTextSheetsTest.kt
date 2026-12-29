package dev.taiphuong.motif.core.render

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import java.io.File
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val SHEETS_FOLDER_VARIABLE = "MOTIF_THEME_SHEETS"
private const val SHEET_TAG = "sheet"
private const val PNG_QUALITY = 100

private val previewWidth = 240.dp
private val previewHeight = 300.dp
private val rowNameWidth = 96.dp
private val headerHeight = 20.dp
private val gap = 4.dp

private typealias SetsByTemplate = Map<String, List<Map<String, String>>>

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1080dp-h1960dp-xhdpi")
class ThemeTextSheetsTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var shownSheet by mutableStateOf<Sheet?>(null)
    private val drawnFrame = mutableIntStateOf(0)

    @Test
    fun `a sheet for each theme and each template of one theme is drawn when a folder is named`() {
        val path = System.getenv(SHEETS_FOLDER_VARIABLE).orEmpty()
        assumeTrue("$SHEETS_FOLDER_VARIABLE names no folder", path.isNotEmpty())
        val folder = File(path)
        require(folder.isAbsolute) { "$SHEETS_FOLDER_VARIABLE needs an absolute path, not \"$path\"." }
        folder.mkdirs()

        composeRule.setContent {
            shownSheet?.let { SheetPicture(it, Modifier.drawBehind { drawnFrame.intValue }) }
        }
        readSheets().forEach { sheet ->
            show(sheet)
            sheet.rowNames.forEach { composeRule.onNodeWithText(it).assertIsDisplayed() }
            writePicture(folder.resolve(sheet.fileName))
        }
    }

    private fun show(sheet: Sheet) {
        shownSheet = sheet
        composeRule.waitForIdle()
        drawnFrame.intValue++
        composeRule.waitForIdle()
    }

    private fun writePicture(file: File) {
        val picture = composeRule.onNodeWithTag(SHEET_TAG).captureToImage().asAndroidBitmap()
        file.outputStream().use { picture.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, it) }
    }
}

private enum class SheetFont(val option: String, val space: Int) {
    SANS(option = "sans", space = 20),
    MONO(option = "mono", space = 24),
}

private class SheetColumn(val title: String, val recipes: List<Recipe>)

private class Sheet(name: String, sets: SetsByTemplate) {
    val fileName = "${name.replace(' ', '-')}.png"
    val rowNames = (1..sets.values.maxOf { it.size }).map { "$name $it" }
    val columns = sets.flatMap { (template, texts) ->
        SheetFont.entries.map { font -> SheetColumn(font.option, texts.map { recipeOf(template, it, font) }) }
    }
}

private fun recipeOf(template: String, texts: Map<String, String>, font: SheetFont): Recipe {
    val defaults = defaultsOf(template)
    return defaults.copy(
        slots = texts,
        tokens = defaults.tokens +
            ("font" to TokenValue.Option(font.option)) +
            ("space" to TokenValue.Number(font.space)),
    )
}

private fun defaultsOf(template: String): Recipe = templateFiles.single { it.id == template }.defaults

private fun readSheets(): List<Sheet> {
    val setsByTheme = readSetsByTheme()
    val templatesOfOneTheme = setsByTheme.values.flatMap { it.keys }
        .groupingBy { it }.eachCount()
        .filterValues { it == 1 }.keys
    val sheetsOfThemes = setsByTheme.mapValues { (_, sets) -> sets - templatesOfOneTheme }
        .filterValues { it.isNotEmpty() }
        .map { (theme, sets) -> Sheet(theme, sets) }
    val sheetsOfTemplates = setsByTheme.values.flatMap { it.entries }
        .filter { it.key in templatesOfOneTheme }
        .map { (template, sets) -> Sheet(defaultsOf(template).title, mapOf(template to sets)) }
    return sheetsOfThemes + sheetsOfTemplates
}

private fun readSetsByTheme(): Map<String, SetsByTemplate> {
    val file = Json.parseToJsonElement(projectRoot.resolve("data/design/assets/theme-texts.json").readText())
    return file.jsonObject.getValue("themes").jsonObject.mapValues { (_, theme) ->
        theme.jsonObject.getValue("sets").jsonObject.mapValues { (_, sets) -> sets.jsonArray.map(::readSet) }
    }
}

private fun readSet(set: JsonElement): Map<String, String> =
    set.jsonObject.mapValues { (_, text) -> text.jsonPrimitive.content }

@Composable
private fun SheetPicture(sheet: Sheet, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.testTag(SHEET_TAG).background(Color.White),
        horizontalArrangement = Arrangement.spacedBy(gap),
    ) {
        RowNames(sheet.rowNames)
        sheet.columns.forEach { DesignColumn(it) }
    }
}

@Composable
private fun RowNames(names: List<String>) {
    Column(Modifier.width(rowNameWidth), verticalArrangement = Arrangement.spacedBy(gap)) {
        Box(Modifier.height(headerHeight))
        names.forEach { name ->
            Box(Modifier.size(rowNameWidth, previewHeight), contentAlignment = Alignment.Center) { Text(name) }
        }
    }
}

@Composable
private fun DesignColumn(column: SheetColumn) {
    Column(Modifier.width(previewWidth), verticalArrangement = Arrangement.spacedBy(gap)) {
        Box(Modifier.height(headerHeight)) { Text(column.title) }
        column.recipes.forEach { DesignPreview(it) }
    }
}
