# MVI for every screen, plan

Status: Approved by the developer on 29 December 2026. Not started

**What gets better:** every screen has the same shape, State, Intent and Effect, and shows itself in a preview in Android Studio. Today three of eleven ViewModels take one `onAction`, eight have one function for each action, one-off events are fields of the state, and no screen has a preview.

The app looks and behaves as before.

**When to start,** agreed by the developer: after steps 27 to 30 of `docs/features/milestone-6-onboarding-feed/plan-part-2.md`, and before part 3 of Milestone 6. Part 3 changes Feed and Detail, and part 4 adds the screens of onboarding, so they then start in the new shape.

## Approach

1. Each ViewModel has `state`, one `onIntent(intent)`, and `effects` when it has one-off events. No base class: it would save about four lines in each ViewModel and hide how it works.
2. Each screen is split in two. `XxxScreen` holds the ViewModel, collects state and effects, and calls the callbacks. `XxxContent(state, onIntent)` only draws, so tests and previews use it without Koin.
3. The folders of a feature stay as they are.
4. One small shared composable, `CollectEffects`, collects the effects of every screen.

**The other shape** keeps the events in the state, as today, and only renames Action to Intent. Google recommends that one, because a `Channel` alone does not promise that an event arrives. It lost because you asked for Effect, and because each event needs a second intent that clears it (`DismissMessage`, `CollectionsOpened`). `CollectEffects` closes the gap, see AC-5.

## What a trial showed

Tried on 29 December 2026 in a copy of `main` (`fda4fc08`), which is deleted.

| Question | Answer |
|---|---|
| Does a preview draw our texts, icons, fonts, blur and paged designs? | Yes. Previews of Feed and of Settings were rendered and looked at |
| What does the build need? | `ui-tooling-preview` in `commonMain` and `ui-tooling` on `androidRuntimeClasspath`, as the Kotlin docs say for AGP 9. `ui-tooling` is not in the release classpath of `:app` |
| Do pictures and rules still pass? | Yes, the Android pictures of Feed and Settings, lint of both, all architecture tests and `spotlessCheck`. Both modules compile for iOS |
| Does an effect get lost? | No. Effects sent in the background and around a turn of the phone arrived once and in order |
| Not tried | A preview inside Android Studio. `android preview` can't read a shared module, so the trial rendered them through `:app` |

## Criteria

- **AC-1** Each of the 11 ViewModels exposes its state as a `StateFlow` of one immutable `XxxUiState` and takes every action through one `onIntent(intent: XxxIntent)`. The only other public function is `cellsOf` of `FeedViewModel`.
- **AC-2** One-off events are an `XxxEffect`, sent through a buffered `Channel` and read as `effects`. No state holds one: `message`, `designForCollections`, `isGone`, `hasLeft`, `showsPickFailure` and `showsSaveFailure` are gone, with the intents that cleared them.
- **AC-3** Each screen with a ViewModel has a stateful `XxxScreen` and a stateless `XxxContent`. The entry declares the destination and calls `XxxScreen`.
- **AC-4** Each of the 12 screens has at least one `@Preview` of its happy case, drawn without Koin.
- **AC-5** An effect that is sent in the background or during a turn arrives once and in order.
- **AC-6** All 289 Android and 289 iOS pictures match their baselines, with none recorded again, and every flow passes on both platforms.
- **AC-7** A ViewModel with another public function, an Intent or Effect outside its contract, or a screen without a preview fails `./gradlew :architecture-tests:test`.

## Architecture

```mermaid
flowchart LR
    entry["XxxEntry<br/>Koin, Navigator"] -->|"viewModel, callbacks"| screen["XxxScreen<br/>stateful, new role"]
    screen -->|"state, onIntent"| content["XxxContent<br/>stateless, new name"]
    preview["XxxPreview<br/>new"] --> content
    content -->|"XxxIntent"| vm["XxxViewModel"]
    vm -->|"state: StateFlow"| screen
    vm -->|"effects: Channel as Flow"| collect["CollectEffects<br/>new, :core:navigation"]
    collect --> screen
    screen -->|"onNavigate, onShowDetail, onBack"| entry
```

## Signatures

```kotlin
// core/navigation/.../CollectEffects.kt
// Collects from STARTED on, on Dispatchers.Main.immediate, so no effect is lost between two collectors
@Composable
fun <T> CollectEffects(effects: Flow<T>, onEffect: (T) -> Unit)

// FeedContract.kt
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

// FeedViewModel.kt
private val _effects = Channel<FeedEffect>(Channel.BUFFERED)
val effects: Flow<FeedEffect> = _effects.receiveAsFlow()
fun onIntent(intent: FeedIntent)

// FeedScreen.kt
@Composable
internal fun FeedScreen(
    viewModel: FeedViewModel,
    selectedDesign: DesignId?,
    selectsFirstDesign: Boolean,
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
```

## Intents and effects

| Screen | Intents | Effects |
|---|---|---|
| Feed | As above | `ShowDetail`, `Navigate` |
| Detail | The 13 of today without `CollectionsOpened` and `DismissMessage`, and `GoBack` | `ShowMessage(DetailMessage)`, `Navigate`, `GoBack` |
| Library, Saved | `OpenDesign`, `SetSaved`, `AddToCollection`, `SelectTag`, `ShowCollections` | `ShowDetail`, `Navigate`, `ShowCollections` |
| Library, Collections | `OpenCollection`, `ShowSaved`, `StartNaming`, `Create`, `DismissNaming` | `Navigate`, `ShowSaved` |
| Collection | The 7 of today without `DismissMessage`, and `OpenDesign`, `AddToCollection`, `GoBack` | `ShowDetail`, `Navigate`, `ShowMessage(CollectionMessage)`, `GoBack` (also when the collection is gone) |
| Add to collection | `SetInCollection`, `StartNaming`, `Create`, `DismissNaming` | None |
| Appearance | `PickMode`, `PickLightTheme`, `PickDarkTheme`, `GoBack` | `ShowSaveFailure`, `GoBack` |
| AI models | The 9 of today without `DismissPickFailure`, and `GoBack` | `ShowPickFailure`, `GoBack` |
| Choose a model | `Leave`, and those of AI models for the list | `OpenFeed`, and those of AI models |
| Model benchmark | `RefreshModels`, `PickModel`, `SetMultiTokenPrediction`, `SetReplyFormat`, `Run`, `Cancel`, `GoBack` (cancels first) | `GoBack` |
| Start of the app, with the database error | `TryAgain`, `StartFresh`, `LeaveApp` (from `onAppWentToBackground`) | None |
| Settings | No ViewModel, see "Decisions" | |

## Behavior

- **Send** with `_effects.trySend(...)`, so effects keep the order of the code. In Detail, "Saved as a new design" comes before the sheet opens.
- **Snackbars.** `XxxScreen` holds the `SnackbarHostState` and passes it to `XxxContent`. The texts are read while composing, as today, and a new message takes the place of the old one. Showing one never holds up the next effect.
- **Double taps.** The guards of today stay (`write`, `shuffle`, `creation`, `renaming`, `runJob`). `Leave` gets one, because `hasLeft` is gone.
- **What stays in the composable:** the questions "Remove from saved?" and "Delete?", the typed name and the open color. They are in `rememberSaveable` and survive a killed app, which a ViewModel does not.
- **The first design of two panes** is selected by the layout and not by the user. So `XxxScreen` calls `onShowDetail` directly, without an intent.
- **The button of the test screen** stays a callback that only `FeedEntry.kt` fills. `NavigationRulesTest` guards this line, so a release build can't show it.
- **`cellsOf(type)`** stays beside the state, because `PagingData` is a stream and does not belong in an immutable state.
- **Koin** stays in the entry: `FeedScreen(viewModel = koinViewModel(), ...)`. The picture has it as a default value of the screen, which `InjectionRulesTest` forbids here.
- **A contract declares only what its screen has,** so no empty Effect.

## Previews

- One file `XxxPreview.kt` beside each screen in `commonMain`, with `@Preview(widthDp = 412, heightDp = 915)`, `MotifTheme` in light mode and `XxxContent` with a filled state. The function is `internal`, so a test can draw it.
- `:core:ui` gets `preview/PreviewDesigns.kt` with four designs, for Feed, Saved and Collection. Production code can't use `:core:testing`.

| Preview | Happy case |
|---|---|
| Feed | Four designs, one saved, "All" selected, "Quick mix" ready |
| Detail | A music player card with its prompt and panels |
| Saved, Collection | Four saved designs. Saved also has three tags |
| Collections, Add to collection | Three collections. In the sheet the design is in one of them |
| Settings, Appearance | The two rows. The default appearance |
| AI models | One model in use, one downloading |
| Choose a model | Two models, one recommended, none installed |
| Model benchmark | One ready model, before a run |
| Database error | Before a failed try |

## Files

```
core/navigation/.../CollectEffects.kt                  new
core/ui/.../preview/PreviewDesigns.kt                  new
feature/<name>/impl/.../[<screen>/]
├── <Name>Contract.kt     Intent and Effect in place of Action and the event fields
├── <Name>ViewModel.kt    onIntent, effects
├── <Name>Screen.kt       XxxScreen (stateful) and XxxContent (stateless)
└── <Name>Preview.kt      new
feature/<name>/impl/.../navigation/<Name>Entry.kt      only the destination, Koin and the callbacks
shared/.../start/MainContract.kt                       from MainUiState.kt, with MainIntent
shared/.../start/DatabaseErrorContent.kt               from DatabaseErrorScreen.kt
architecture-tests/.../ViewModelRulesTest.kt, FeatureFolderRulesTest.kt    change
architecture-tests/.../PreviewRulesTest.kt             new
```

- `AddToCollectionSheet` keeps its name as the stateful part and gets `AddToCollectionContent`.
- **No test class changes its name or place,** because the name of a picture starts with them.
- The private `FeedContent` and `DetailContent` of today get other names, `FeedDesigns` and `DetailPanes`.

## Work packages

Each is one pull request. After 1 and 2, packages of different modules can be built side by side.

| # | Package | May change | Depends on | Done when |
|---|---|---|---|---|
| 1 | Base | `build-logic`, `gradle/libs.versions.toml`, `core/navigation`, `core/ui`, `core/render/build.gradle.kts`, `architecture-tests` | | Step 1 to 3 |
| 2 | Feed, the reference | `feature/feed/impl`, `.claude/rules` | 1 | Step 4 to 5 |
| 3 | Detail | `feature/detail/impl` | 2 | Step 6 |
| 4 | Library: Saved, Collections | `feature/library/impl` | 2 | Step 7 |
| 5 | Library: Collection, Add to collection | `feature/library/impl` | 4 | Step 8 |
| 6 | Settings, Appearance, Model benchmark | `feature/settings/impl`, `feature/benchmark/impl` | 2 | Step 9 |
| 7 | AI models, Choose a model | `feature/settings/impl` | 6 | Step 10 |
| 8 | Start of the app, and the end | `shared`, `app`, `architecture-tests`, `docs` | 3, 5, 7 | Step 11 to 12 |

Each of 2 to 8 also takes its screens off the list `notYetMvi` in `architecture-tests`. That one file is the only one that two packages may touch, one line each.

## Steps

### Pull request 1: Base
- [ ] 1. Previews can be drawn in every shared Compose module (AC-4)
      Files: `motif.shared.compose.gradle.kts`, `libs.versions.toml` (`compose-ui-tooling`), `core/render/build.gradle.kts` (its own line goes), `core/ui/.../preview/PreviewDesigns.kt` (new)
      Check: `./gradlew :core:render:testAndroidHostTest :core:ui:compileKotlinIosArm64`. You open `MusicCard03Preview.kt` in Android Studio once and see it drawn
- [ ] 2. `CollectEffects` with its test (AC-5)
      Files: `CollectEffects.kt` (new), `CollectEffectsTest.kt` (new), `core/navigation/build.gradle.kts`
      Check: `./gradlew :core:navigation:testAndroidHostTest`
- [ ] 3. The rules of AC-7, with the list `notYetMvi` that holds all 12 screens. A screen that is not on it must follow them
      Files: `ViewModelRulesTest.kt`, `FeatureFolderRulesTest.kt`, `PreviewRulesTest.kt` (new)
      Check: `./gradlew :architecture-tests:test`

### Pull request 2: Feed
- [ ] 4. Feed in the new shape, with its preview (AC-1 to AC-4)
      Files: the five files of Feed above and their tests
      Check: `./gradlew :feature:feed:impl:testAndroidHostTest :feature:feed:impl:verifyRoborazziDebug :architecture-tests:test`
- [ ] 5. The written rules describe the new shape, with Feed as the example
      Files: `conventions.md` (Screen, ViewModel, Entry builder, Message of a failed write, folder tree), `preferences.md` (one line)
      Check: read once

### Pull requests 3 to 7
Same check as step 4, with the module of the step.
- [ ] 6. Detail (AC-1 to AC-4)
- [ ] 7. Library: Saved and Collections (AC-1 to AC-4)
- [ ] 8. Library: Collection and Add to collection (AC-1 to AC-4)
- [ ] 9. Settings (only `SettingsContent` and a preview), Appearance and Model benchmark (AC-1 to AC-4)
- [ ] 10. AI models and Choose a model. `withNotificationQuestion` takes and gives `AiModelsIntent` (AC-1 to AC-4)

### Pull request 8: Start of the app
- [ ] 11. `MainIntent`, `DatabaseErrorContent` and its preview. `MotifApp` takes one `onIntent` in place of two callbacks (AC-1, AC-4)
      Files: `shared/.../start/`, `MotifApp.kt`, `MainActivity.kt`, `MainViewController.ios.kt`
      Check: `./gradlew :shared:testAndroidHostTest :shared:verifyRoborazziDebug :app:testDebugUnitTest :shared:compileKotlinIosArm64`
- [ ] 12. `notYetMvi` is empty and deleted, and the docs are in line (AC-7)
      Files: `architecture-tests`, `docs/project-overview.md`
      Check: `./gradlew :architecture-tests:test spotlessCheck`

After that, once: the `review` phase, then `testing` with every test, picture and flow on both platforms.

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-5 | UI | Effects 1 to 5, sent while shown, in the background and around a turn / the screen is back / each arrives once, in order | `CollectEffectsTest` (new) |
| T-2 | AC-1 | Unit | The existing cases of each ViewModel, through `onIntent` / same expectations | The 11 `XxxViewModelTest` |
| T-3 | AC-2 | Unit | A save, a failed write, "Everything is locked" / the intent / one `ShowMessage`, and nothing else in the state changes | `DetailViewModelTest`, `CollectionViewModelTest` |
| T-4 | AC-2 | Unit | A changed design / `AddToCollection` / `ShowMessage(SAVED_AS_NEW)`, then `Navigate` with the id of the copy. When the write fails, no `Navigate` | `DetailViewModelTest` |
| T-5 | AC-2 | Unit | A collection that is deleted or not stored / its state is read / `GoBack` | `CollectionViewModelTest` |
| T-6 | AC-2 | Unit | A pick that can't be saved / the intent / one failure effect | `AppearanceViewModelTest`, `AiModelsViewModelTest` |
| T-7 | AC-2 | Unit | `Leave` twice / the answer is stored / one `OpenFeed`, and none before | `ChooseModelViewModelTest` |
| T-8 | AC-1 | Unit | Each intent that opens a screen / sent / its effect with the right key | The ViewModel tests of Feed, Library and Collection |
| T-9 | AC-3 | UI | The existing screen tests, drawn with `XxxContent` / same expectations. Snackbars are shown through the `SnackbarHostState` | The existing `XxxScreenTest` |
| T-10 | AC-4 | UI | Each preview / drawn without Koin / one text of its happy case is shown | One `PreviewsTest` in each of the 6 modules (new) |
| T-11 | AC-6 | Screenshot | All baselines / compared, not recorded / all match | `verifyRoborazziDebug`, `verifyRoborazziIosSimulatorArm64` |
| T-12 | AC-6 | E2e | Every flow on both platforms / unchanged flow files / pass | `.maestro/` |
| T-13 | AC-7 | Architecture | A planted second function, a planted Effect in another file, a planted screen without a preview / the rule runs / each is found | `ViewModelRulesTest`, `FeatureFolderRulesTest`, `PreviewRulesTest` |

Tests of `DismissMessage` and `CollectionsOpened` go, because these intents are gone. T-3 and T-4 take their place.

## Decisions

1. **Settings gets no ViewModel.** Agreed by the developer. It is two rows that open a screen and has nothing to hold, and Kotlin has no data class without a property. It gets `SettingsContent` and a preview.
2. **`Action` becomes `Intent`,** as in your picture. In Android code the word can be mixed up with `android.content.Intent`. No shared code can import that one.
3. **Choose a model keeps two ViewModels.** Its list is the one of AI models, and one ViewModel would mean the download logic twice.
4. **Navigation goes through the ViewModel,** as in your picture: a tap is an intent, and the effect opens the screen.

## Approved with the plan

- **A library:** `org.jetbrains.compose.ui:ui-tooling` 1.13.0, for Android Studio only. `ui-tooling-preview`, which `:core:render` has already, moves to every shared Compose module.
- **Your own rule in `preferences.md`:** "A ViewModel uses MVVM or MVI, depending on its scale" becomes "Every ViewModel uses MVI: State, Intent and Effect. Every screen has at least one preview of its happy case."

## Risks

- **The fact this change is safe by:** no effect is lost or handled twice. T-1 checks it. An effect that waits while Android kills the app is lost, and so is a message today, because it is only in memory.
- **A picture changes** because a snackbar is now shown another way. Then the code is wrong, not the baseline.
- **Android Studio draws no preview** although the trial did. Step 1 finds out before any screen changes.
- **Milestone 6 goes on at the same time.** Part 3 would then change the same files of Feed and Detail, so the two should not overlap.
