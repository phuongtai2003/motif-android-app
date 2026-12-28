# Feature folders, plan

Status: Waiting for review

**What gets better:** someone who opens a feature sees at once where its entry, its Koin module, its state and its screen are, and Detail is no longer 32 files in one folder.

The structure is in `.claude/rules/conventions.md`, under "Architecture". This plan moves the five features to it. The behavior of the app does not change.

**Milestone 5 is ticked, so this plan can start as soon as it is approved.** It was checked again on 29 December 2026 against `main` at `a4ebb88e`: since the trial below only documents changed, and every file, test and picture that this plan names is there. Finish it before Milestone 6, which adds code to Feed.

## Approach

1. One feature after the other, the smallest first: Feed and Benchmark, Detail, Library, Settings.
2. Files move with `git mv`. In a moved file only the package and the imports change. The exceptions are the merged contracts and four small declarations, both listed below.
3. The existing tests hold the behavior. No test changes what it checks.
4. The rule that keeps the structure comes last, when every feature follows it.

## What a trial showed

Tried on 29 December 2026 in a copy of `main` (`a9837208`), which is deleted. Feed was moved, and the three state files of Detail were merged into `DetailContract.kt`. Nothing else was tried.

| Question | Answer |
|---|---|
| Do the moved files build and pass? | Yes. Feed 47 tests, Detail 214, architecture 167 (after the path below was changed), and `:shared` compiles for Android |
| Which architecture rules break? | For Feed only `NavigationRulesTest`, which holds the path of `FeedEntry.kt`. By reading: the same test holds `BenchmarkEntry.kt`, `DetailRulesTest` holds `CopyButton.kt`, `PaneRulesTest` holds `TabletopFold.kt` |
| Does ktlint accept `FeedContract.kt`? | **No.** The rule `filename` wants a file with one class named after the class. `DetailContract.kt`, with several classes, passes |
| Does an exemption in `.editorconfig` help? | Yes. But `spotlessCheck` does not notice a change of `.editorconfig` and repeats its old result, until it runs once with `./gradlew :spotlessKotlin --rerun` |

## Criteria

- **AC-1** Each file of a feature `impl` module is in the place that "Files" names.
- **AC-2** Every unit, screenshot and architecture test passes, and no test was removed.
- **AC-3** Each of the 199 Android and 199 iOS pictures of the features matches its baseline. 28 baselines get a new name, and no baseline gets new content.
- **AC-4** The feature `api` modules and their ABI dumps are unchanged.
- **AC-5** The release build with R8 starts and passes `smoke.yaml` on Android, and the iOS app passes it on a simulator.
- **AC-6** A file in the wrong folder fails `./gradlew :architecture-tests:test`.

## Files

Paths are below `src/commonMain/kotlin/dev/taiphuong/motif/feature/<name>/impl/`. A file marked with * also has a file in `androidMain` and in `iosMain`, which moves to the same package. A contract without a note was the `XxxUiState` of the same name.

```
feed/impl/
├── navigation/  FeedEntry
├── di/          FeedFeatureModule
└── FeedContract (was FeedUiState), FeedViewModel, FeedScreen

benchmark/impl/
├── navigation/  BenchmarkEntry
├── di/          BenchmarkFeatureModule
├── BenchmarkContract (was BenchmarkUiState), BenchmarkViewModel, BenchmarkScreen
└── component/   LeaveAppEffect*

detail/impl/
├── navigation/  DetailEntry
├── di/          DetailFeatureModule
├── DetailContract (was DetailUiState, DetailAction, DetailMessage, DesignSize)
├── DetailViewModel, DetailScreen, TokenLabels
└── component/   DetailTopBar, DetailMessageSnackbar, ShuffleButton, LowWindow, Keyboard*
    ├── stage/   Stage, AroundFold, TabletopFold
    ├── panel/   Panel, ControlPanels, TemplatePanel, LabeledValue, LockButton, EdgeSafeSlider, SystemGestures*
    ├── color/   ColorRow, ColorPicker, ColorMath, ColorTracks
    └── prompt/  PromptPanel, PromptText, CopyButton, PlainTextClip*

library/impl/
├── navigation/  LibraryEntry, CollectionListEntry, CollectionEntry, AddToCollectionEntry
├── di/          LibraryFeatureModule
├── component/   CollectionNameDialog, EmptyState, LibraryScaffold, LibraryViewSwitch (was components/)
├── saved/            LibraryContract, LibraryViewModel, LibraryScreen, component/ TagChips
├── collectionlist/   CollectionListContract, CollectionListViewModel, CollectionListScreen
├── collection/       CollectionContract (was CollectionUiState, CollectionAction, CollectionMessage),
│                     CollectionViewModel, CollectionScreen,
│                     component/ CollectionTopBar, CollectionMessageSnackbar
└── addtocollection/  AddToCollectionContract, AddToCollectionViewModel, AddToCollectionSheet

settings/impl/
├── navigation/  SettingsEntry, AppearanceEntry, AiModelsEntry, ChooseModelEntry
├── di/          SettingsFeatureModule
├── component/   IconSticker, SaveFailureMessage, SettingsTopBar (was components/),
│                ContentMaxWidth (new), AnimatedColor (new)
├── home/        SettingsScreen
├── appearance/  AppearanceContract, AppearanceViewModel, AppearanceScreen,
│                component/ PreviewTile, ThemeList, GroupHeading (new)
├── aimodels/    AiModelsContract (was AiModelsUiState, AiModelsAction), AiModelsViewModel, AiModelsScreen,
│                ModelStates,
│                component/ ModelButtons, ModelCard, ModelList, ModelProgress, ModelQuestions, ModelTexts,
│                           NotificationQuestion*
└── choosemodel/ ChooseModelContract, ChooseModelViewModel, ChooseModelScreen
```

**Four declarations move to another file,** because a component must not import from the file of a screen, or from another screen that has nothing to do with it:

| Declaration | From | To |
|---|---|---|
| `PanelGap` | `DetailScreen.kt` | `detail/impl/component/panel/Panel.kt` |
| `ContentMaxWidth` | `SettingsScreen.kt` | `settings/impl/component/ContentMaxWidth.kt` |
| `GroupHeading` | `AppearanceScreen.kt` | `settings/impl/appearance/component/GroupHeading.kt` |
| `animated` | `PreviewTile.kt` | `settings/impl/component/AnimatedColor.kt` |

**Tests that move,** in every source set where they exist. All other tests stay.

| Tests | To | Baselines to rename (Android + iOS) |
|---|---|---|
| `ColorMathTest`, `ColorTracksTest`, `ColorPickerTest`, `ColorPickerScreenshotTest` | `detail/impl/component/color/` | 6 + 6 |
| `EdgeSafeSliderTest` | `detail/impl/component/panel/` | |
| `PromptTextTest` | `detail/impl/component/prompt/` | |
| `CollectionNameDialogTest`, `CollectionNameDialogScreenshotTest`, `CollectionNameDialogPicture` | `library/impl/component/` | 2 + 2 |
| `ModelCardTest`, `ModelCardStatesTest`, `ModelCardStatesScreenshotTest`, `ModelQuestionsTest`, `ModelTextsTest`, `NotificationQuestionTest` | `settings/impl/aimodels/component/` | 6 + 6 |

## Behavior that must stay

- **The feature `api` modules don't move.** The class name of a nav key is in the saved state of the app.
- **`Res` stays in the package of the module.** A file in a subfolder imports it and each text by name, as Library and Settings do today.
- **An `expect` function and its two `actual` functions stay in one package,** so the three files move in one step.

## Steps

Each step leaves the project building. "The checks of `x`" are:

```
./gradlew :feature:x:impl:testAndroidHostTest :feature:x:impl:compileKotlinIosSimulatorArm64 :shared:testAndroidHostTest :architecture-tests:test spotlessCheck
```

### Pull request 1: Feed and Benchmark

- [ ] 1. Add the exemption for `*Contract.kt` to `.editorconfig`, below the one of `RecipeValidator.kt`, and move Feed (AC-1, AC-2)
      Files: `FeedEntry.kt`, `FeedFeatureModule.kt`, `FeedUiState.kt`, `.editorconfig`, `MotifApp.kt` and `SharedModules.kt` in `:shared`, `NavigationRulesTest.kt` (`FEED_ENTRY`)
      Check: `./gradlew :spotlessKotlin --rerun` once, then the checks of `feed`
- [ ] 2. Move Benchmark (AC-1, AC-2)
      Files: `BenchmarkEntry.kt`, `BenchmarkFeatureModule.kt`, `BenchmarkUiState.kt`, the three `LeaveAppEffect` files, the same two files of `:shared`, `NavigationRulesTest.kt` (`filesOfTheTestScreen`)
      Check: the checks of `benchmark`
- [ ] 3. Docs: the reference feature and the example of "Panes" in `conventions.md`, the lines of Feed under "How one feature works" in `project-overview.md`, and the line of `feature/<name>/impl` in section 5 of `motif.md`
      Check: read the diff

### Pull request 2: Detail

- [ ] 4. Make `DetailContract.kt` out of the four files, and move `DetailEntry` and `DetailFeatureModule` (AC-1, AC-2)
      Files: these six files, and the two files of `:shared`
      Check: the checks of `detail`
- [ ] 5. Move `component/color/` and `component/prompt/`, with their tests and 12 baselines (AC-1 to AC-3)
      Files: as listed, `DetailRulesTest.kt` (`COPY_BUTTON`)
      Check: the checks of `detail`, then `./gradlew :feature:detail:impl:verifyRoborazziDebug` in its own call
- [ ] 6. Move `component/panel/`, `component/stage/` and the rest of `component/`, with `EdgeSafeSliderTest` and `PanelGap` (AC-1, AC-2)
      Files: as listed, `PaneRulesTest.kt` (`TABLETOP_FOLD`)
      Check: the checks of `detail`
- [ ] 7. Docs: the examples of "Nav key arguments" and "Locks in Detail" in `conventions.md`, and the lines of Detail in `project-overview.md` ("How one feature works", "Where to find things")
      Check: read the diff

### Pull request 3: Library

- [ ] 8. Move `navigation/` and `di/`, make the four contracts, and move the parts of each screen into its `component/` (AC-1, AC-2)
      Files: as listed, and the two files of `:shared`
      Check: the checks of `library`
- [ ] 9. Rename `components/` to `component/`, with its tests and 4 baselines (AC-1 to AC-3)
      Check: the checks of `library`, then `./gradlew :feature:library:impl:verifyRoborazziDebug` in its own call
- [ ] 10. Docs: the examples of "Message of a failed write", "Sheets" and "Views of one destination" in `conventions.md`, and the row of `:feature:library:impl` in `project-overview.md`
      Check: read the diff

### Pull request 4: Settings and the rule

- [ ] 11. Move `navigation/`, `di/` and `component/`, make the three contracts, and move the parts of Appearance, with the three declarations from the table (AC-1, AC-2)
      Files: as listed, and the two files of `:shared`
      Check: the checks of `settings`
- [ ] 12. Move `aimodels/component/`, with its tests and 12 baselines (AC-1 to AC-3)
      Check: the checks of `settings`, then `./gradlew :feature:settings:impl:verifyRoborazziDebug` in its own call
- [ ] 13. Add `FeatureFolderRulesTest.kt` to `:architecture-tests`, with a planted fault for each rule (AC-6):
      `*Entry.kt` is only in `navigation/`, and `*FeatureModule.kt` only in `di/`. A class named `XxxUiState`, `XxxAction` or `XxxMessage` is declared only in a `*Contract.kt`. A contract and a ViewModel import nothing from `component`
      Check: `./gradlew :architecture-tests:test`
- [ ] 14. Docs: take the sentences about the move out of `conventions.md` and name the new test there. Update the row of `:feature:settings:impl` and the row of "AI models" in `project-overview.md`
      Check: read the diff, then `./gradlew lint`

### End

- [ ] 15. The full run by the test table, once from scratch.

## Test cases

| ID | Covers | Level | Check |
|---|---|---|---|
| T-1 | AC-1, AC-6 | architecture | `FeatureFolderRulesTest`, and its planted faults are found |
| T-2 | AC-2 | all | `./gradlew check`. The final test of Milestone 5 had 1,584 tests on the computer and 896 on the iOS simulator. The numbers are these plus the new ones |
| T-3 | AC-3 | screenshot | `./gradlew verifyRoborazziDebug`, then `./gradlew verifyRoborazziIosSimulatorArm64`. `git diff -M --stat` shows every `.png` as a rename without changed bytes |
| T-4 | AC-4 | ABI | `./gradlew checkKotlinAbi`, and no change below `feature/*/api` |
| T-5 | AC-5 | end to end | `smoke.yaml` on Android with the release build, and on an iOS simulator. The other flows once each, as `preferences.md` asks at the end of a part |

## Decisions to check

1. **"Intents" and "effects" keep our names.** The contract holds `XxxUiState`, `XxxAction` and `XxxMessage`. A one-time event such as a snackbar stays a field of the state. A stream of effects would change behavior, so it would be a change of its own.
2. **Every screen with state gets a `XxxContract.kt`,** also when it holds one class. Six of the ten contracts do: Feed, Saved, Collections, Add to collection, Appearance and Choose a model.
3. **In Library and Settings the folders per screen stay.** `navigation/` and `di/` are once at the top, not once for each screen.
4. **Two helpers stay beside their contract:** `TokenLabels.kt` in Detail and `ModelStates.kt` in AI models. The state uses them, and it should not depend on `component/`.
5. **The model cards stay in `aimodels/component/`,** although "Choose a model" draws them too. They take the state and the actions of AI models.

## Needs approval

- An exemption from ktlint's `filename` rule for `*Contract.kt` in `.editorconfig`. `conventions.md` prefers a change by hand to a rule that is off, and `RecipeValidator.kt` has the only exemption so far. Without it, the six screens of decision 2 keep `XxxUiState.kt`.

## Risks

- **What makes this safe:** no class of an `impl` module is stored or looked up by its name. A search for `@Serializable`, `::class.qualifiedName`, `::class.simpleName` and `javaClass` in their production code found nothing. T-5 checks it in the release build.
- **Old pictures come back.** The Gradle cache can put a picture with its old name into `src/screenshots/` again. Add pictures to git by name, and delete an untracked one with an old name.
- **An open branch** that changes a feature gets conflicts. Merge it before the pull request of that feature.

## Not in this plan

The modules outside the features have no screen, so this structure does not fit them. Domain, data, `core` and `:shared` have their own plan, `docs/features/layer-folders/plan.md`, which starts after this one.
