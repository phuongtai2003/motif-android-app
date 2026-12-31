package dev.taiphuong.motif.feature.create.impl

import androidx.compose.runtime.Composable
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.model.DesignWishes
import dev.taiphuong.motif.domain.generation.engine.FailureReason

internal const val MILLIS_UNTIL_BAR_MOVED = 700L

private val loginRequest = DesignWishes(ComponentType.SCREEN, theme = "nature")

private val loginWishes = previewWishes.copy(
    text = "A login screen for a plant shop",
    read = loginRequest,
    wishes = loginRequest,
    choices = allChoices,
)

internal fun stateWith(request: CreateRequest) = CreateUiState(request.text, hasModel = true, request)

internal val previewDismissed =
    previewDone.copy(request = (previewDone.request as CreateRequest.Done).copy(isDismissed = true))

internal fun stateWithChooser(wish: Wish, styles: List<String> = previewWishes.wishes.styles): CreateUiState {
    val found = previewWishes.copy(wishes = previewWishes.wishes.copy(styles = styles), choices = allChoices)
    return previewDone.copy(
        request = (previewDone.request as CreateRequest.Done).copy(found = found),
        openTile = wish,
    )
}

internal val chooserOfEveryType = previewDone.copy(
    text = loginWishes.text,
    canArrange = true,
    request = (previewDone.request as CreateRequest.Done).copy(found = loginWishes),
    openTile = Wish.TYPE,
)

internal enum class CreatePictureState(val state: CreateUiState, val isKeyboardOpen: Boolean = false) {
    START(CreateUiState(hasModel = true, canArrange = true)),
    KEYBOARD(CreateUiState(previewWishes.text, hasModel = true), isKeyboardOpen = true),
    KEYBOARD_AFTER_DONE(previewDone, isKeyboardOpen = true),
    READING(stateWith(CreateRequest.Reading(previewWishes.text))),
    MAKING(stateWith(CreateRequest.Making(previewWishes))),
    DONE(previewDone),
    DISMISSED(previewDismissed),
    CHANGED(previewDone.copy(text = "A simple weather card for a sunny morning")),
    CANCELED(stateWith(CreateRequest.Canceled(previewWishes))),
    FAILED(stateWith(failedWith(previewWishes, CreateProblem.Model(FailureReason.TIMED_OUT)))),
    NO_TEMPLATE(stateWith(failedWith(loginWishes, CreateProblem.NoTemplate(ComponentType.SCREEN)))),
    NO_MODEL(CreateUiState(hasModel = false)),
    CHOOSER_TYPE(chooserOfEveryType),
    CHOOSER_THEME(stateWithChooser(Wish.THEME)),
    CHOOSER_STYLE(stateWithChooser(Wish.STYLE, styles = listOf("minimal", "retro"))),
    CHOOSER_COLORS(stateWithChooser(Wish.COLORS)),
}

internal enum class CreateLook(
    val widthDp: Int = 412,
    val heightDp: Int = 915,
    val density: Float = 2f,
    val fontScale: Float = 1f,
    val keyboardDp: Int = 268,
    val isDark: Boolean = false,
) {
    LIGHT,
    DARK(isDark = true),
    LANDSCAPE(widthDp = 915, heightDp = 412, keyboardDp = 242),
    LANDSCAPE_DARK(widthDp = 915, heightDp = 412, keyboardDp = 242, isDark = true),
    LARGE_FONT(fontScale = 2f),
    LARGE_FONT_DARK(fontScale = 2f, isDark = true),
    WIDTH_360(widthDp = 360, heightDp = 800),
    WIDTH_360_DARK(widthDp = 360, heightDp = 800, isDark = true),
    WIDTH_600(widthDp = 600, heightDp = 960, density = 1.5f),
    WIDTH_600_DARK(widthDp = 600, heightDp = 960, density = 1.5f, isDark = true),
    PANE_400(widthDp = 400, heightDp = 900),
    PANE_400_DARK(widthDp = 400, heightDp = 900, isDark = true),
    PANE_600(widthDp = 600, heightDp = 800, density = 1.5f),
    PANE_600_DARK(widthDp = 600, heightDp = 800, density = 1.5f, isDark = true),
    PANE_800(widthDp = 800, heightDp = 1000, density = 1.5f),
    PANE_800_DARK(widthDp = 800, heightDp = 1000, density = 1.5f, isDark = true),
}

private val phoneLooks = listOf(CreateLook.LIGHT, CreateLook.DARK)

private val turnedAndLargeFontLooks = listOf(
    CreateLook.LANDSCAPE,
    CreateLook.LANDSCAPE_DARK,
    CreateLook.LARGE_FONT,
    CreateLook.LARGE_FONT_DARK,
)

private val statesAtEachWidth = listOf(CreatePictureState.START, CreatePictureState.DONE, CreatePictureState.FAILED)

private val statesInLandscapeAndLargeFont = statesAtEachWidth +
    listOf(CreatePictureState.KEYBOARD, CreatePictureState.MAKING, CreatePictureState.NO_MODEL)

internal data class CreatePictureCase(val state: CreatePictureState, val look: CreateLook) {
    val name: String get() = "create.${state.name.lowercase()}.${look.name.lowercase()}"

    override fun toString(): String = name
}

internal val phonePictures: List<CreatePictureCase> = casesOf(CreatePictureState.entries, phoneLooks)

internal val sizePictures: List<CreatePictureCase> =
    casesOf(statesInLandscapeAndLargeFont, turnedAndLargeFontLooks) +
        casesOf(statesAtEachWidth, CreateLook.entries - phoneLooks.toSet() - turnedAndLargeFontLooks.toSet()) +
        casesOf(
            listOf(CreatePictureState.CHOOSER_STYLE),
            turnedAndLargeFontLooks + CreateLook.WIDTH_360 + CreateLook.PANE_800,
        ) +
        casesOf(
            listOf(CreatePictureState.CHOOSER_TYPE),
            listOf(CreateLook.LARGE_FONT, CreateLook.WIDTH_360, CreateLook.PANE_800),
        )

private fun casesOf(states: List<CreatePictureState>, looks: List<CreateLook>) =
    states.flatMap { state -> looks.map { look -> CreatePictureCase(state, look) } }

private fun failedWith(found: FoundWishes, problem: CreateProblem) =
    CreateRequest.Failed(found.text, found, problem)

@Composable
internal fun CreatePicture(
    state: CreateUiState,
    isDark: Boolean = false,
    onIntent: (CreateIntent) -> Unit = {},
) {
    MotifTheme(darkTheme = isDark) { CreateContent(state, onIntent) }
}
