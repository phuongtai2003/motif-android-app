package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Rect
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.render.widget.LocalClock
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleClock
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.core.testing.fixture.sampleTokenWording
import dev.taiphuong.motif.core.testing.fixture.strawberryClock
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.blocks.readBlocks
import dev.taiphuong.motif.domain.design.blocks.toManifest
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenPhrase
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.TokenWording
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.prompt.vaguePromptOf
import dev.taiphuong.motif.domain.design.repository.DesignVersion
import dev.taiphuong.motif.domain.design.repository.VersionKind
import dev.taiphuong.motif.domain.design.rule.compilePrompt
import dev.taiphuong.motif.domain.generation.remix.RemixWish
import dev.taiphuong.motif.feature.detail.impl.prompt.PromptView

internal val musicCardDesign = sampleDesign(1, "Tidal Glass")
internal val musicCardState = stateOf(musicCardDesign.recipe)
internal val savedState = musicCardState.copy(design = musicCardDesign.copy(isSaved = true))
internal val notFoundState = DetailUiState(isLoading = false)
internal val smoothPressState = stateOf(
    musicCardDesign.recipe.copy(
        tokens = musicCardDesign.recipe.tokens + ("pressEase" to TokenValue.Option("smooth")),
    ),
)
internal val stateWithLocks = smoothPressState.copy(
    lockedTokens = setOf("bg", "surface", "primary", "accent", "text", "radius", "font", "pressDuration"),
    isTemplateLocked = false,
)

private val brothBuddyLines = """
    progress: 50 | Step 3 of 6 | 18 min left
    art: 🍜
    title: Rest the eggs in ice water
    > text: Two minutes are enough. The shell comes off in one piece, and the yolk stays soft.
    > stepper: Eggs | 4
    button: Next step
""".trimIndent()
private val ringRingLines = """
    button: Answer
    link: Not now
""".trimIndent()

internal val brothBuddyState = blocksStateOf(
    type = ComponentType.SCREEN,
    title = "Broth Buddy",
    lines = brothBuddyLines,
    tags = listOf("playful", "warm"),
    colors = listOf("#FFF4EC", "#FFFFFF", "#C8452B", "#F2A541", "#2B1712"),
    numbers = listOf(100, 0, 32, 18, 0),
    font = "sans",
    looks = listOf(BlockLook.PROGRESS_WAVE),
)
internal val brothBuddyWithLockedLooks = blocksStateOf(
    type = ComponentType.SCREEN,
    title = "Broth Buddy",
    lines = brothBuddyLines,
    tags = listOf("retro", "cool"),
    colors = listOf("#D6F1EC", "#FFFFFF", "#0B7A75", "#5B7FF0", "#0C2B2A"),
    numbers = listOf(100, 0, 8, 18, 2),
    font = "mono",
    looks = listOf(
        BlockLook.PROGRESS_STEPS,
        BlockLook.PICTURE_SCENE,
        BlockLook.HEADING_MARKER,
        BlockLook.STEPPER_JOINED,
        BlockLook.BUTTON_SHADOW,
    ),
).copy(areLooksLocked = true)
internal val brothBuddyAtMidnight = blocksStateOf(
    type = ComponentType.SCREEN,
    title = "Broth Buddy",
    lines = brothBuddyLines,
    tags = listOf("glassmorphism", "midnight"),
    colors = listOf("#1B1333", "#2C214D", "#C7A0FF", "#C2683A", "#F3EDFF"),
    numbers = listOf(20, 24, 28, 18, 1),
    font = "sans",
    looks = listOf(
        BlockLook.PICTURE_SCENE,
        BlockLook.TEXT_QUOTE,
        BlockLook.STEPPER_JOINED,
        BlockLook.BUTTON_OUTLINED,
    ),
)
internal val ringRingState = blocksStateOf(
    type = ComponentType.BUTTON,
    title = "Ring Ring",
    lines = ringRingLines,
    tags = listOf("brutalist", "warm"),
    colors = listOf("#FFD8C2", "#FFF7F0", "#C2410C", "#E8587A", "#3A150A"),
    numbers = listOf(100, 0, 2, 18, 4),
    font = "sans",
    looks = listOf(BlockLook.BUTTON_SHADOW),
)
internal val widgetState = arrangedStateOf(strawberryClock)

private val brothBuddyOriginal = versionOf(brothBuddyState, id = 1, VersionKind.First)
private val calmerState = brothBuddyState.withLook(
    colors = listOf("#FDFCFB", "#F2F0E9", "#C6735B", "#E0A87F", "#4A332D"),
    radius = 12,
    borderWidth = 0,
    font = "sans",
)
private val byHandState = calmerState.withLook(
    colors = listOf("#FDFCFB", "#F2F0E9", "#C6735B", "#E0A87F", "#4A332D"),
    radius = 32,
    borderWidth = 2,
    font = "serif",
)
private val darkerState = byHandState.withLook(
    colors = listOf("#121212", "#1E1E1E", "#C8705A", "#D9A380", "#E0E0E0"),
    radius = 32,
    borderWidth = 2,
    font = "serif",
)
private val calmerVersion = versionOf(calmerState, id = 2, VersionKind.Remix(RemixWish.CALMER.words))
private val byHandVersion = versionOf(byHandState, id = 3, VersionKind.ByHand)
private val darkerVersion = versionOf(darkerState, id = 4, VersionKind.Remix(RemixWish.DARKER.words))

internal val remixWorking = brothBuddyState.copy(
    remix = RemixUiState(hasModel = true, workingOn = RemixWish.CALMER.words),
)
internal val twoVersions = calmerState.copy(
    design = calmerVersion.design,
    versions = listOf(brothBuddyOriginal, calmerVersion),
)
internal val twoVersionsWorking = byHandState.copy(
    design = calmerVersion.design,
    versions = twoVersions.versions,
    remix = RemixUiState(hasModel = true, workingOn = RemixWish.DARKER.words),
)
internal val fourVersions = darkerState.copy(
    design = darkerVersion.design,
    versions = twoVersions.versions + byHandVersion + darkerVersion,
)
internal val remixWithoutModel = brothBuddyState.copy(remix = RemixUiState(hasModel = false))
internal val remixWithoutChange = brothBuddyState.copy(
    remix = RemixUiState(text = "asdf", hasModel = true, problem = RemixProblem.NOTHING_CHANGED),
)
internal val remixTooSlow = twoVersions.copy(
    remix = RemixUiState(text = "like a rainy evening", hasModel = true, problem = RemixProblem.TOO_SLOW),
)
internal val questionBeforeVersion = twoVersions.copy(
    recipe = byHandState.recipe,
    asksBefore = AfterChanges.ShowVersion(DesignId(1)),
)

internal val brothBuddyVagueState = brothBuddyState.withVaguePrompt(
    corners = "very rounded corners",
    border = "no border",
    otherDesigns = listOf(
        brothBuddyWith(
            colors = listOf("#0F4469", "#1A5A85", "#6FD0F5", "#7A6BE8", "#EAF6FF"),
            numbers = listOf(100, 0, 24, 20, 2),
            font = "sans",
            looks = listOf(BlockLook.PROGRESS_STEPS, BlockLook.BUTTON_SHADOW),
        ),
        brothBuddyWith(
            colors = listOf("#FFF6CC", "#FFFFFF", "#8A5560", "#9CD3F0", "#43332C"),
            numbers = listOf(100, 0, 36, 24, 1),
            font = "serif",
            looks = listOf(BlockLook.STEPPER_JOINED, BlockLook.BUTTON_OUTLINED),
        ),
        brothBuddyWith(
            colors = listOf("#0B0B14", "#16162A", "#39FF88", "#FF3DCB", "#F5F7FF"),
            numbers = listOf(100, 0, 28, 16, 0),
            font = "mono",
            looks = listOf(BlockLook.PICTURE_SCENE, BlockLook.STEPPER_JOINED),
        ),
    ),
)
internal val brothBuddyComposeState = brothBuddyState.copy(promptView = PromptView.COMPOSE)
internal val brothBuddySwiftUiState = brothBuddyState.copy(promptView = PromptView.SWIFT_UI)
internal val ringRingVagueState = ringRingState.withVaguePrompt(
    corners = "sharp corners",
    border = "thick border",
    otherDesigns = listOf(
        ringRingWith(
            colors = listOf("#EAF2F8", "#FFFFFF", "#0B6FA4", "#2BA6B8", "#0E2A3B"),
            font = "mono",
            looks = listOf(BlockLook.BUTTON_FILLED, BlockLook.SECOND_BUTTON_SOFT),
        ),
        ringRingWith(
            colors = listOf("#0B0B14", "#16162A", "#39FF88", "#FF3DCB", "#F5F7FF"),
            font = "sans",
            looks = listOf(BlockLook.BUTTON_OUTLINED),
        ),
        ringRingWith(
            colors = listOf("#FFF6CC", "#FFFFFF", "#B2405F", "#9CD3F0", "#43332C"),
            font = "serif",
            looks = listOf(BlockLook.BUTTON_SHADOW, BlockLook.SECOND_BUTTON_SOFT),
        ),
    ),
)

private fun DetailUiState.withVaguePrompt(corners: String, border: String, otherDesigns: List<Recipe>) = copy(
    vague = vaguePromptOf(
        recipe = checkNotNull(recipe),
        manifest = checkNotNull(manifest),
        wording = sampleTokenWording + mapOf(
            "radius" to onlyPhrase(corners),
            "borderWidth" to onlyPhrase(border),
            "surfaceAlpha" to onlyPhrase("fully solid"),
            "blur" to onlyPhrase("no background blur"),
        ),
        styles = setOf("playful", "brutalist"),
    ),
    otherDesigns = otherDesigns,
    promptView = PromptView.VAGUE,
)

private fun onlyPhrase(text: String) = TokenWording("px", listOf(TokenPhrase(text, max = 100)))

private fun brothBuddyWith(colors: List<String>, numbers: List<Int>, font: String, looks: List<BlockLook>) =
    checkNotNull(
        blocksStateOf(
            type = ComponentType.SCREEN,
            title = "Broth Buddy",
            lines = brothBuddyLines,
            tags = listOf("playful"),
            colors = colors,
            numbers = numbers,
            font = font,
            looks = looks,
        ).recipe,
    )

private fun ringRingWith(colors: List<String>, font: String, looks: List<BlockLook>) = checkNotNull(
    blocksStateOf(
        type = ComponentType.BUTTON,
        title = "Ring Ring",
        lines = ringRingLines,
        tags = listOf("brutalist"),
        colors = colors,
        numbers = listOf(100, 0, 2, 18, 4),
        font = font,
        looks = looks,
    ).recipe,
)

@Composable
internal fun DetailPicture(
    state: DetailUiState,
    darkTheme: Boolean,
    tabletopFold: Rect? = null,
) {
    MotifTheme(darkTheme = darkTheme) {
        Surface(color = MaterialTheme.colorScheme.background) {
            CompositionLocalProvider(LocalClock provides sampleClock) {
                DetailContent(
                    state = state,
                    snackbarHostState = remember { SnackbarHostState() },
                    tabletopFold = tabletopFold,
                    onIntent = {},
                )
            }
        }
    }
}

private fun stateOf(recipe: Recipe) = DetailUiState(
    design = musicCardDesign,
    recipe = recipe.resolved(musicCard03),
    manifest = musicCard03,
    swatches = recipe.resolved(musicCard03).distinctColors(),
    prompt = compilePrompt(recipe, musicCard03, sampleTokenWording, includeScreenSizes = true),
    isLoading = false,
    remix = RemixUiState(hasModel = true),
)

private fun blocksStateOf(
    type: ComponentType,
    title: String,
    lines: String,
    tags: List<String>,
    colors: List<String>,
    numbers: List<Int>,
    font: String,
    looks: List<BlockLook>,
): DetailUiState {
    val blocks = checkNotNull(readBlocks(lines, type)).copy(looks = looks.associateBy { it.kind })
    val colorTokens = listOf("bg", "surface", "primary", "accent", "text").zip(colors.map(TokenValue::Color))
    val numberTokens = listOf(
        "surfaceAlpha",
        "blur",
        "radius",
        "space",
        "borderWidth",
    ).zip(numbers.map(TokenValue::Number))
    val recipe = Recipe(
        template = ARRANGED_TEMPLATE,
        title = title,
        slots = emptyMap(),
        tokens = (colorTokens + numberTokens).toMap() + ("font" to TokenValue.Option(font)),
        tags = tags,
        blocks = blocks,
    )
    return arrangedStateOf(recipe)
}

private fun arrangedStateOf(design: Recipe): DetailUiState {
    val manifest = checkNotNull(design.blocks).toManifest(design.title)
    val recipe = design.resolved(manifest)
    return DetailUiState(
        design = Design(DesignId(1), recipe),
        recipe = recipe,
        manifest = manifest,
        swatches = recipe.distinctColors(),
        prompt = compilePrompt(recipe, manifest, sampleTokenWording, includeScreenSizes = true),
        isLoading = false,
        remix = RemixUiState(hasModel = true),
    )
}

private fun DetailUiState.withLook(
    colors: List<String>,
    radius: Int,
    borderWidth: Int,
    font: String,
): DetailUiState {
    val newTokens = listOf("bg", "surface", "primary", "accent", "text").zip(colors.map(TokenValue::Color)).toMap() +
        ("radius" to TokenValue.Number(radius)) +
        ("borderWidth" to TokenValue.Number(borderWidth)) +
        ("font" to TokenValue.Option(font))
    val newRecipe = checkNotNull(recipe).run { copy(tokens = tokens + newTokens) }
    return copy(
        recipe = newRecipe,
        swatches = newRecipe.distinctColors(),
        prompt = compilePrompt(newRecipe, checkNotNull(manifest), sampleTokenWording, includeScreenSizes = true),
    )
}

private fun versionOf(state: DetailUiState, id: Long, kind: VersionKind) =
    DesignVersion(Design(DesignId(id), checkNotNull(state.recipe)), kind)
