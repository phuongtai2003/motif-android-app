# MVI for every screen, plan

Status: Approved by the developer on 29 December 2026. Built

Every screen gets the same shape, State, Intent and Effect, and a preview in Android Studio. The app looks and behaves as before.

**Start** after part 2 of Milestone 6, which is built, and before part 3.

## Approach

- Each ViewModel has `state`, one `onIntent(intent)`, and `effects` when it has one-off events. No base class.
- `XxxScreen` holds the ViewModel and collects state and effects. `XxxContent(state, onIntent)` only draws.
- `CollectEffects` in `:core:navigation` collects the effects of every screen.
- A trial showed that previews draw our texts, fonts, blur and paged designs, and that no effect is lost in the background or at a turn. The developer saw `MusicCard03Preview` draw in Android Studio on 29 December 2026.

## Criteria

- **AC-1** Each of the 11 ViewModels exposes one immutable `XxxUiState` as a `StateFlow` and takes every action through `onIntent`, its only public function.
- **AC-2** One-off events are an `XxxEffect` from a buffered `Channel`. No state holds one: `message`, `designForCollections`, `isGone`, `hasLeft`, `showsPickFailure` and `showsSaveFailure` are gone.
- **AC-3** Each screen with a ViewModel has an `XxxScreen` and an `XxxContent`. The entry only calls `XxxScreen`.
- **AC-4** Each of the 12 screens has at least one `@Preview` of its happy case, drawn without Koin.
- **AC-5** An effect sent in the background or during a turn arrives once and in order.
- **AC-6** All pictures on both platforms match their baselines, with none recorded again.
- **AC-7** An architecture test fails for another public function, an Intent or Effect outside its contract, or a screen without a preview.

## Signatures

```kotlin
@Composable
fun <T> CollectEffects(effects: Flow<T>, onEffect: (T) -> Unit)

internal sealed interface FeedIntent {
    data class OpenDesign(val id: DesignId) : FeedIntent
    data class SetSaved(val id: DesignId, val isSaved: Boolean) : FeedIntent
    data class AddToCollection(val id: DesignId) : FeedIntent
    data class SelectType(val type: ComponentType?) : FeedIntent
    data object QuickMix : FeedIntent
    data object OpenSettings : FeedIntent
}

internal sealed interface FeedEffect {
    data class ShowDetail(val id: DesignId) : FeedEffect
    data class Navigate(val key: NavKey) : FeedEffect
}

private val _effects = Channel<FeedEffect>(Channel.BUFFERED)
val effects: Flow<FeedEffect> = _effects.receiveAsFlow()
fun onIntent(intent: FeedIntent)

@Composable
internal fun FeedScreen(
    viewModel: FeedViewModel,
    openDesign: DesignId?,
    isOnTop: Boolean,
    onShowDetail: (DesignId) -> Unit,
    onNavigate: (NavKey) -> Unit,
    onModelBenchmarkClick: (() -> Unit)?,
)

@Composable
internal fun FeedContent(
    state: FeedUiState,
    cells: LazyPagingItems<DesignCell>,
    selectedDesign: DesignId?,
    onIntent: (FeedIntent) -> Unit,
    onModelBenchmarkClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
)

fun CoroutineScope.showMessage(snackbarHostState: SnackbarHostState, text: String)
```

- `CollectEffects` collects from STARTED on, on `Dispatchers.Main.immediate`.
- An entry gets the ViewModel from Koin, reads the `Navigator` and passes one callback for each kind of effect. No screen gets the `Navigator`. `openDesign` is the design above the screen, `isOnTop` says that nothing is above it.
- `XxxScreen` reads `LocalShowsTwoPanes`, the fold and the lifecycle. `XxxContent` gets them as values, and the `SnackbarHostState` when it has messages.
- `showMessage` is in `component/` of `:core:designsystem`. It launches in the scope of the screen, dismisses the message that is shown and shows the new one. The texts come from `stringResource`.
- A private composable that has the name `XxxContent` today is renamed after what it draws.

| Screen | Intents | Effects |
|---|---|---|
| Feed | As above | `ShowDetail`, `Navigate` |
| Detail | Those of today without `CollectionsOpened` and `DismissMessage`, and `GoBack` | `ShowMessage`, `Navigate`, `GoBack` |
| Saved | `OpenDesign`, `SetSaved`, `AddToCollection`, `SelectTag`, `ShowCollections` | `ShowDetail`, `Navigate`, `ShowCollections` |
| Collections | `OpenCollection`, `ShowSaved`, `StartNaming`, `Create`, `DismissNaming` | `Navigate`, `ShowSaved` |
| Collection | Those of today without `DismissMessage`, and `OpenDesign`, `AddToCollection`, `GoBack` | `ShowDetail`, `Navigate`, `ShowMessage`, `GoBack` |
| Add to collection | `SetInCollection`, `StartNaming`, `Create`, `DismissNaming` | None |
| Appearance | `PickMode`, `PickLightTheme`, `PickDarkTheme`, `GoBack` | `ShowSaveFailure`, `GoBack` |
| AI models | Those of today without `DismissPickFailure`, and `GoBack` | `ShowPickFailure`, `GoBack` |
| Choose a model | `Leave`, and those of AI models | `OpenFeed`, and those of AI models |
| Model benchmark | `RefreshModels`, `PickModel`, `SetMultiTokenPrediction`, `SetReplyFormat`, `Run`, `Cancel`, `GoBack` | `GoBack` |
| Start of the app | `TryAgain`, `StartFresh`, `LeaveApp` | None |

## Behavior

- Send with `trySend`, so effects keep their order. In Detail "Saved as a new design" comes before the sheet.
- `XxxScreen` holds the `SnackbarHostState`. A new message replaces the old one and never holds up the next effect.
- The guards against double taps stay. `Leave` gets one.
- Questions, a typed name and the open color stay in `rememberSaveable`.
- The first design of two panes is selected by the layout, so `XxxScreen` calls `onShowDetail` without an intent.
- The button of the test screen stays a callback that only `FeedEntry.kt` fills.
- Koin stays in the entry.
- A deleted collection sends one `GoBack`, though its flow can report it more than once.
- In Appearance and AI models a second failure replaces the first message. Today it waits behind it.

## Previews

`XxxPreview.kt` beside each screen in `commonMain`, `internal`, 412 x 915 dp, light, with a filled state. `:core:ui` gets `PreviewDesigns.kt` with four designs.

## Steps

One pull request for each heading. After 1 and 2, different modules can be built side by side. The list `notYetMvi` in `architecture-tests` holds the screens that are not done.

**1. Base**
- [x] 1. `ui-tooling-preview` in every shared Compose module, `ui-tooling` on `androidRuntimeClasspath`, `PreviewDesigns.kt` (AC-4). The developer opens `MusicCard03Preview.kt` in Android Studio once
- [x] 2. `CollectEffects` with its test (AC-5)
- [x] 3. The architecture rules, with `notYetMvi` (AC-7). A screen is each `XxxScreen`, `XxxContent` or `XxxSheet` that an entry or `MotifApp.kt` calls

**2. Feed, the reference**
- [x] 4. Feed in the new shape (AC-1 to AC-4)
- [x] 5. `conventions.md`, and in `preferences.md`: "Every ViewModel uses MVI: State, Intent and Effect. Every screen has at least one preview of its happy case."

**3 to 7**
- [x] 6. Detail
- [x] 7. Library: Saved, Collections
- [x] 8. Library: Collection, Add to collection. `AddToCollectionSheet` becomes `AddToCollectionScreen` and `AddToCollectionContent`
- [x] 9. Settings, Appearance, Model benchmark
- [x] 10. AI models, Choose a model

**8. Start of the app**
- [x] 11. `MainContract.kt` with `MainUiState` and `MainIntent`, `DatabaseErrorContent`, `MotifApp` with one `onIntent`
- [x] 12. `notYetMvi` is deleted

Check for each: the tests and `verifyRoborazziDebug` of the changed module, and `:architecture-tests:test`. At the end, every test and picture on both platforms once.

## Test cases

| ID | Covers | Given / when / then | Test file |
|---|---|---|---|
| T-1 | AC-5 | Effects sent while shown, in the background and around a turn / the screen is back / each arrives once, in order | `CollectEffectsTest` |
| T-2 | AC-1 | The existing cases / through `onIntent` / same results | The 11 `XxxViewModelTest` |
| T-3 | AC-2 | A save, a failed write, "Everything is locked" / the intent / one `ShowMessage` | `DetailViewModelTest`, `CollectionViewModelTest` |
| T-4 | AC-2 | A changed design / `AddToCollection` / message, then `Navigate` with the copy. Failed write: no `Navigate` | `DetailViewModelTest` |
| T-5 | AC-2 | A deleted collection / its state is read / one `GoBack` | `CollectionViewModelTest` |
| T-6 | AC-2 | A pick that can't be saved / the intent / one failure effect | `AppearanceViewModelTest`, `AiModelsViewModelTest` |
| T-7 | AC-2 | `Leave` twice / stored / one `OpenFeed` | `ChooseModelViewModelTest` |
| T-8 | AC-1 | An intent that opens a screen / sent / the right key | Feed, Library, Collection |
| T-9 | AC-3 | The existing screen tests / with `XxxContent`, and those of a message with `XxxScreen`, the real ViewModel and fakes / same results | The existing `XxxScreenTest` |
| T-10 | AC-4 | Each preview / drawn without Koin / one text is shown | One `PreviewsTest` for each module |
| T-11 | AC-6 | All baselines / compared / all match | Both picture tasks |
| T-12 | AC-7 | A planted fault for each rule / the rule runs / it is found | `ViewModelRulesTest`, `FeatureFolderRulesTest`, `PreviewRulesTest` |

## Decisions

1. Settings gets no ViewModel, only `SettingsContent` and a preview.
2. `Action` becomes `Intent`.
3. Choose a model keeps two ViewModels, because its list is the one of AI models.
4. Navigation goes through the ViewModel as an effect.
5. New library: `org.jetbrains.compose.ui:ui-tooling`, for Android Studio only.

## Risks

- A picture changes because a snackbar is shown another way: then the code is wrong, not the baseline.
- No test class changes its name or place, because the names of the pictures start with them.
