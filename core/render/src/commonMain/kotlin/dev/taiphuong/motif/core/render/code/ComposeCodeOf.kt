package dev.taiphuong.motif.core.render.code

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.render.toDesignTokens
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.BlockPage
import dev.taiphuong.motif.domain.design.blocks.CountLines
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock
import dev.taiphuong.motif.domain.design.blocks.guessLinesInWidestFont
import dev.taiphuong.motif.domain.design.blocks.pageSizeOf
import dev.taiphuong.motif.domain.design.blocks.placeBlocks
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import kotlin.math.roundToInt

private const val BLUR_LIBRARY = "dev.chrisbanes.haze:haze-blur:2.3.0"

private val declaredFunction = Regex("""fun (?:Modifier\.)?(\w+)\(""")

fun composeCodeOf(recipe: Recipe): ComposeCode {
    val arrangement = checkNotNull(recipe.blocks) { "The template ${recipe.template} has no code yet." }
    val tokens = recipe.toDesignTokens()
    val size = pageSizeOf(arrangement.type)
    val space = tokens.space.value.roundToInt()
    val page = placeBlocks(arrangement, space, size.width, size.height, guessLinesInWidestFont)
    val hasPanels = page.panels.isNotEmpty()
    val values = codeValuesOf(tokens)
    val blocks = BlocksCode(arrangement, page, values, guessNumberLines(recipe.fontName()))
    val panelPieces = if (hasPanels) panelFunctions(tokens) else emptyList()
    val functions = (panelPieces.map { values.putInto(it, isOnPanel = true) } + blocks.functions)
        .joinToString("\n\n") { it.trim() }
    val name = functionNameOf(recipe.title, takenNames = importableNames + values.names + namesIn(functions))
    val content = PageCode(arrangement, page, tokens, blocks::callsOf).lines()
    val code = listOf(designFunction(name, recipe.fontName(), content), functions, preview(name, arrangement.type))
        .joinToString("\n\n")
    val body = values.definitionsFor(code).joinToString("\n") + "\n\n" + code + "\n"
    return ComposeCode(
        library = BLUR_LIBRARY.takeIf { hasPanels && tokens.isBlurred() },
        imports = importsOf(body),
        body = body,
    )
}

private class BlocksCode(
    arrangement: BlockArrangement,
    page: BlockPage,
    private val values: CodeValues,
    countNumberLines: CountLines,
) {
    private val codes: Map<PlacedBlock, BlockCode> = page.blocks.associateWith { placed ->
        val isAloneInRow = arrangement.rows.any { it.blocks.singleOrNull() == placed.block }
        codeOf(placed, isAloneInRow, countNumberLines)
    }

    private val namesWithTwoLooks: Set<String> = functionsOn(isPanel = false)
        .intersect(functionsOn(isPanel = true))
        .filter { values.putInto(it, isOnPanel = false) != values.putInto(it, isOnPanel = true) }
        .flatMap { function -> declaredFunction.findAll(function).map { it.groupValues[1] } }
        .toSet()

    val functions: List<String> = codes
        .flatMap { (placed, code) -> code.functions.map { named(values.putInto(it, placed.isOnPanel), placed) } }
        .distinct()

    fun callsOf(placed: PlacedBlock): List<String> = codes.getValue(placed).calls.map { named(it, placed) }

    private fun functionsOn(isPanel: Boolean): Set<String> =
        codes.filterKeys { it.isOnPanel == isPanel }.values.flatMap { it.functions }.toSet()

    private fun named(code: String, placed: PlacedBlock): String = code.replaceWords { word ->
        if (placed.isOnPanel && word in namesWithTwoLooks) word + ON_PANEL else word
    }
}

private fun designFunction(name: String, fontName: String, content: List<String>): String = """
@Composable
fun $name(modifier: Modifier = Modifier) {
    CompositionLocalProvider(
        LocalTextStyle provides TextStyle(
            fontFamily = FontFamily.$fontName,
            letterSpacing = 0.sp,
            lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
        ),
    ) {
${content.indented().indented().joinToString("\n")}
    }
}
""".trim()

private fun preview(name: String, type: ComponentType): String {
    val size = pageSizeOf(type)
    val height = if (type == ComponentType.SCREEN) ", heightDp = ${size.height.roundToInt()}" else ""
    return """
@Preview(widthDp = ${size.width.roundToInt()}$height)
@Composable
private fun ${name}Preview() {
    $name()
}
""".trim()
}

private fun Recipe.fontName(): String = when ((tokens["font"] as? TokenValue.Option)?.name) {
    "serif" -> "Serif"
    "mono" -> "Monospace"
    else -> "SansSerif"
}
