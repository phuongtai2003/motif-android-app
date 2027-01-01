package dev.taiphuong.motif.core.render.code.compose

import dev.taiphuong.motif.core.render.code.wordsIn

private val namesOfProperties = setOf("dp", "sp", "contentDescription")

private val importedNames: Map<String, String> = """
    androidx.compose.animation.core: FastOutSlowInEasing LinearEasing animateDpAsState animateFloat
    androidx.compose.animation.core: animateFloatAsState infiniteRepeatable rememberInfiniteTransition spring tween
    androidx.compose.foundation: Canvas background border clickable rememberScrollState verticalScroll
    androidx.compose.foundation.interaction: InteractionSource MutableInteractionSource collectIsPressedAsState
    androidx.compose.foundation.layout: Arrangement Box Column ColumnScope FlowRow IntrinsicSize Row Spacer
    androidx.compose.foundation.layout: aspectRatio fillMaxHeight fillMaxSize fillMaxWidth height heightIn offset
    androidx.compose.foundation.layout: padding size width widthIn wrapContentSize wrapContentWidth
    androidx.compose.foundation.selection: selectable selectableGroup toggleable
    androidx.compose.foundation.shape: CircleShape GenericShape RoundedCornerShape
    androidx.compose.material3: LocalTextStyle Text
    androidx.compose.runtime: Composable CompositionLocalProvider mutableIntStateOf mutableStateOf remember
    androidx.compose.ui: Alignment BiasAlignment Modifier
    androidx.compose.ui.draw: clip clipToBounds
    androidx.compose.ui.geometry: Offset Size
    androidx.compose.ui.graphics: Brush Color Path Shape StrokeCap StrokeJoin graphicsLayer
    androidx.compose.ui.graphics.drawscope: DrawScope Stroke
    androidx.compose.ui.layout: layout
    androidx.compose.ui.semantics: Role clearAndSetSemantics contentDescription semantics
    androidx.compose.ui.text: TextStyle
    androidx.compose.ui.text.font: FontFamily FontWeight
    androidx.compose.ui.text.style: LineHeightStyle TextAlign TextDecoration TextOverflow
    androidx.compose.ui.tooling.preview: Preview
    androidx.compose.ui.unit: Constraints Dp TextUnit dp sp
    dev.chrisbanes.haze: HazeInput HazeState hazeSource rememberHazeState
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
    value in namesOfProperties -> true
    value.first().isUpperCase() -> code.getOrNull(range.first - 1) != '.'
    else -> code.charAfterSpaces(range.last + 1) in setOf('(', '{', '<')
}

private fun String.charAfterSpaces(start: Int): Char? = (start..lastIndex).firstOrNull { get(it) != ' ' }?.let(::get)
