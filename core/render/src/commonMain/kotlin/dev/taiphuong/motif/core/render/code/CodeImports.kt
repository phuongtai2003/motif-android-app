package dev.taiphuong.motif.core.render.code

private val units = setOf("dp", "sp")

private val importedNames: Map<String, String> = """
    androidx.compose.animation.core: FastOutSlowInEasing LinearEasing animateFloatAsState spring tween
    androidx.compose.foundation: Canvas background border rememberScrollState verticalScroll
    androidx.compose.foundation.interaction: InteractionSource MutableInteractionSource collectIsPressedAsState
    androidx.compose.foundation.layout: Arrangement Box Column ColumnScope FlowRow IntrinsicSize Row Spacer
    androidx.compose.foundation.layout: fillMaxHeight fillMaxSize fillMaxWidth height padding size width widthIn
    androidx.compose.foundation.layout: wrapContentSize wrapContentWidth
    androidx.compose.foundation.selection: toggleable
    androidx.compose.foundation.shape: CircleShape GenericShape RoundedCornerShape
    androidx.compose.material3: LocalTextStyle Text
    androidx.compose.runtime: Composable CompositionLocalProvider mutableStateOf remember
    androidx.compose.ui: Alignment Modifier
    androidx.compose.ui.draw: clip
    androidx.compose.ui.geometry: Offset
    androidx.compose.ui.graphics: Brush Color Path Shape StrokeCap StrokeJoin graphicsLayer
    androidx.compose.ui.graphics.drawscope: Stroke
    androidx.compose.ui.layout: layout
    androidx.compose.ui.semantics: Role
    androidx.compose.ui.text: TextStyle
    androidx.compose.ui.text.font: FontFamily FontWeight
    androidx.compose.ui.text.style: LineHeightStyle TextAlign TextDecoration TextOverflow
    androidx.compose.ui.tooling.preview: Preview
    androidx.compose.ui.unit: Constraints Dp TextUnit dp sp
    dev.chrisbanes.haze: HazeInput hazeSource rememberHazeState
    dev.chrisbanes.haze.blur: HazeBlurStyle hazeBlur
    kotlin.math: PI cos sin
""".trim().lines().flatMap { line ->
    val (packageName, names) = line.trim().split(": ")
    names.split(' ').map { it to "$packageName.$it" }
}.toMap()

internal val importableNames: Set<String> = importedNames.keys

internal fun importsOf(code: String): List<String> {
    val words = wordsIn(code)
    val named = words.filter { it.isNameToImport(code) }.mapNotNull { importedNames[it.value] }
    val accessors = words.zip(words.drop(2)).filter { (_, word) -> word.value == "by" }.flatMap { (keyword, _) ->
        listOfNotNull(
            "androidx.compose.runtime.getValue",
            "androidx.compose.runtime.setValue".takeIf { keyword.value == "var" },
        )
    }
    return (named + accessors).distinct().sorted()
}

private fun MatchResult.isNameToImport(code: String): Boolean = when {
    value in units -> true
    value.first().isUpperCase() -> code.getOrNull(range.first - 1) != '.'
    else -> code.charAfterSpaces(range.last + 1) in setOf('(', '{', '<')
}

private fun String.charAfterSpaces(start: Int): Char? = (start..lastIndex).firstOrNull { get(it) != ' ' }?.let(::get)
