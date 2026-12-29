# Folders of domain, data and core, plan

Status: Approved

**What gets better:** the seven flat modules outside the features show what they are made of. `:domain:design` has 24 files in one folder today, and `:data:generation` 35 in three source sets.

The structure is in `.claude/rules/conventions.md`, under "Architecture". The behavior of the app does not change.

**Start after the last pull request of `docs/features/feature-folders/plan.md`.** Both plans change the imports of the same screens, so they can't run side by side. Milestone 5 is ticked and holds neither of them back. This plan was checked again on 29 December 2026 against `main` at `a4ebb88e`: since the trial below only documents changed.

## Approach

1. From the inside to the outside: domain, data with its database, then the design system and `:shared`. One or two modules for each pull request.
2. A script moves the files and corrects the package and the imports in the whole project. It is `evidence/move.py`, with the places in `evidence/layout.py`. The folder is not in git, so keep this worktree until the end. Without the script, "Files" below holds every place.
3. No declaration moves to another file, and no test changes what it checks.

## What a trial showed

Tried on 29 December 2026 in a copy of `main` (`a9837208`), which is deleted. **All seven modules were moved,** without the features plan before it.

| Question | Answer |
|---|---|
| Does everything build? | Yes, on Android, and the shared code and its tests compile for the iOS simulator |
| Do the tests pass? | Yes. 1,584 tests on the computer with 0 failures, the same number as in the final test of Milestone 5, all pictures match, `spotlessCheck` and `checkKotlinAbi` pass, and 36 tests of the Python scripts |
| Which rules hold a path? | `CollectionRulesTest`, `ModelRulesTest`, `NetworkRulesTest`, `DatabaseRulesTest`, `ExperimentalRulesTest`, `TypographyRulesTest`, `NavigationRulesTest` and `PaneRulesTest`. The changes are in `evidence/rules-and-script.diff` |
| What else holds a path? | **`scripts/blind_comparison.py` reads `BenchmarkCases.kt`.** `./gradlew check` does not run the tests of the scripts, so it would not notice |
| How big is it? | 492 files, 1,572 new and 1,128 old lines. Nearly all of them are imports |
| Not tried | The tests on the iOS simulator, the pictures of iOS, the release build with R8, and any device |

## Criteria

- **AC-1** Each file of the seven modules is in the place that "Files" names.
- **AC-2** Every unit, screenshot and architecture test and every test of the Python scripts passes, and no test was removed.
- **AC-3** Each of the 253 Android and 253 iOS pictures matches its baseline. 64 baselines get a new name, and no baseline gets new content.
- **AC-4** `ModelDownloadWorker`, `MotifDatabase`, `:core:model` and the feature `api` modules are where they were. The schema file and the ABI dumps are unchanged.
- **AC-5** The release build with R8 passes `smoke.yaml` on Android, and the iOS app passes it on a simulator.
- **AC-6** A folder with more than 12 production files in one source set, or a moved `ModelDownloadWorker` or `MotifDatabase`, fails `./gradlew :architecture-tests:test`.

## Files

A file marked with * has a file for each platform. (A) is for Android only and (I) for iOS only.

```
domain/design/
├── di/          DesignDomainModule
├── model/       Design, DesignCollection, DesignSource, ComponentType, Recipe, TemplateManifest, SharedTokens,
│                Presets, CompiledPrompt, TokenWording
├── repository/  DesignRepository, CollectionRepository, TemplateRepository, DesignStorage, DesignWriteResult,
│                CollectionWriteResult
├── rule/        CollectionName, CharacterCategory*, ColorNames, Contrast, PromptCompiler, RecipeValidator, Shuffle
└── usecase/     as today

domain/generation/
├── di/          GenerationDomainModule
├── model/       Model, GenerationRequest, GenerationResult, Benchmark, BenchmarkCases
├── repository/  ModelRepository, BenchmarkRepository
├── engine/      ModelEngine, ModelSession
├── rule/        RecipePrompt, ShortRecipe, RecipeParser, CheckReply
└── usecase/     as today

data/design/
├── di/          DesignDataModule
├── repository/  AssetTemplateRepository, RoomDesignRepository, RoomCollectionRepository, EncryptedDesignStorage,
│                DatabaseWrites, SampleDesigns
└── mapper/      DesignRows, CollectionRows, TemplateJson, PresetsJson

core/database/
├── MotifDatabase (never moves)
├── di/          DatabaseModule*
├── entity/      DesignEntity, CollectionEntity, CollectionDesignEntity, CollectionRow, DesignCollectionCount
├── dao/         DesignDao, CollectionDao
├── gate/        DatabaseGate, EncryptedDatabaseGate, DatabaseOpenResult, DatabaseFileCheck, EncryptedDriver*,
│                DatabaseFiles (I)
└── passphrase/  PassphraseStore, DatabasePassphrase (A), PassphraseCipher (A), KeystorePassphraseCipher (A),
                 KeychainPassphrase (I)

data/generation/
├── ModelDownloadWorker (A, never moves), IoDispatcher*
├── di/          GenerationDataModule*
├── repository/  HuggingFaceModelRepository, FileBenchmarkRepository, BenchmarkJson, ModelCatalog
├── engine/      LiteRtModelEngine*, BackendFallback, EngineClose
├── download/    DownloadRun, DownloadJobs, DownloadFailures, DownloadSpace, ModelTransfer, ModelFileCheck,
│                HttpModelTransfer (A), WorkManagerDownloadJobs (A), DownloadNotification (A), DownloadWorkData (A),
│                UrlSessionModelTransfer (I), CoroutineDownloadJobs (I), ActiveDownloadStore (I)
├── storage/     ModelFiles, ModelChoiceStore, RunHistoryStore, PreferencesDataStore*
└── device/      PhoneMemory, AndroidDevice (A), IosDevice (I)

core/designsystem/
├── GlassBlur, MotifIcons, Decimals*
├── theme/       MotifTheme, Type, ColorSchemes*, BlueberryColors, BubblegumColors, LimeSodaColors, TangerineColors
└── component/   BackButton, ChoiceButtons, ColorClouds, DisplayOnly, ExperimentalMaterial, FittingTitle,
                 StickerToggleButton, SwatchButton, TitleBadge

shared/
├── MotifApp, MotifScreens, MotifShell, SharedModules, MotifApplication (I), MainViewController (I)
├── navigation/  AppDestination, BackStacks*, MotifNavigation, NavigationPlace, SheetScenes, NavKeys (I)
├── pane/        PaneLayout, PaneScenes, PickADesign
└── start/       StartScreen, DatabaseErrorScreen, MainUiState, MainViewModel
```

**Tests** move with the code they test, with the fakes and helpers that only they use. These stay at the top of their module: the tests of the asset files in `:data:design` (`SamplePromptsTest`, `PresetsFileTest`, `PromptCoverageTest`, `SampleRecipesTest`, `ShuffleOfSamplesTest`, `TemplateFilesTest`, `TokenWordingFileTest`, with `AssetFiles` and `RawRecipes`), `ModelDownloadWorkerTest`, `SchemaFileTest`, `DecimalsTest`, `IosGraphTest`, `ShellPictures`, `TestDriver`, `TestFolder` and `IosPicture`.

## Steps

Every step has the same check, because a moved domain type changes imports in all layers. In the trial it took one minute with a warm cache:

```
./gradlew spotlessApply
./gradlew test verifyRoborazziDebug compileTestKotlinIosSimulatorArm64 spotlessCheck checkKotlinAbi
```

The script runs from the root of the project: `python3 -I docs/features/layer-folders/evidence/move.py <module>...`

| Pull request | Files changed in the trial |
|---|---|
| 1: `:domain:design` | 144 |
| 2: `:domain:generation` | 124 |
| 3: `:data:design` and `:core:database` | 75 |
| 4: `:data:generation` | 76 |
| 5: `:core:designsystem` | 137, 24 of them baselines |
| 6: `:shared` and the rule | 80, 40 of them baselines, plus the rule |

### Pull request 1: `:domain:design`

- [x] 1. Move the module (AC-1, AC-2)
      Files: as listed, `CollectionRulesTest.kt` (`COLLECTION_NAME`)
- [x] 2. Docs: the examples `DesignRepository.kt`, `Design.kt`, `Shuffle.kt`, `CharacterCategory.android.kt` and `CollectionNameTest.kt` in `conventions.md`, and `DesignRepository.kt` in `project-overview.md`

### Pull request 2: `:domain:generation`

- [x] 3. Move the module (AC-1, AC-2)
      Files: as listed, `ModelRulesTest.kt` (`filesThatMayNameTheEngine`), `scripts/blind_comparison.py` (`REQUESTS_FILE`)
      Check: also `python3 -m unittest discover -s scripts -p "test_*.py"`
- [x] 4. Docs: `ModelSession.kt` in `project-overview.md`

### Pull request 3: `:data:design` and `:core:database`

- [x] 5. Move `:data:design`. `AssetTemplateRepository` then imports the three generated constants (AC-1, AC-2)
- [x] 6. Move `:core:database`, without `MotifDatabase` (AC-1, AC-2, AC-4)
      Files: as listed, `DatabaseRulesTest.kt` (`IOS_PASSPHRASE`, `IOS_DRIVER`)
      Check: also no change below `core/database/schemas/`
- [x] 7. Docs: the examples `RoomDesignRepository.kt`, `DesignDataModule.kt` and `RoomCollectionRepository.kt` in `conventions.md`, and `RoomDesignRepository.kt` in `project-overview.md`

### Pull request 4: `:data:generation`

- [x] 8. Move the module, without `ModelDownloadWorker`. `DownloadNotification` then imports `R`, and `ModelCatalog` imports `MODEL_LIST_JSON` (AC-1, AC-2, AC-4)
      Files: as listed, `ModelRulesTest.kt` (five paths), `NetworkRulesTest.kt` (`ANDROID_TRANSFER`, `IOS_TRANSFER`), `DatabaseRulesTest.kt` (`ENGINE_FILE`)

### Pull request 5: `:core:designsystem`

- [x] 9. Move the module, with 24 baselines (AC-1 to AC-3)
      Files: as listed, `ExperimentalRulesTest.kt`, `TypographyRulesTest.kt`
- [x] 10. Docs: the example `ColorThemeScreenshotTest.kt` in `conventions.md`

### Pull request 6: `:shared` and the rule

- [x] 11. Move the module, with 40 baselines (AC-1 to AC-3)
      Files: as listed, `NavigationRulesTest.kt` (`SHEET_SCENES`, `IOS_NAV_KEYS`), `PaneRulesTest.kt` (`PANE_SCENES`)
- [x] 12. Add `FolderRulesTest.kt` to `:architecture-tests`, with a planted fault for each rule (AC-6): no folder holds more than 12 production files in one source set, and `ModelDownloadWorker` and `MotifDatabase` are in the package of their module
- [x] 13. Docs: the examples `NavKeys.ios.kt`, `MainViewModel.kt`, `PaneScenes.kt`, `SheetScenes.kt` and `PaneScenesTest.kt` in `conventions.md`. Take the sentences about the move out, and name the new test
      Check: also `./gradlew lint`

### End

- [ ] 14. The full run by the test table, once from scratch.

## Test cases

| ID | Covers | Level | Check |
|---|---|---|---|
| T-1 | AC-1, AC-4, AC-6 | architecture | `FolderRulesTest`, and its planted faults are found |
| T-2 | AC-2 | all | `./gradlew check`, and `python3 -m unittest discover -s scripts -p "test_*.py"`. The final test of Milestone 5 had 1,584 tests on the computer and 896 on the iOS simulator. The numbers are these plus the new ones of both plans |
| T-3 | AC-3 | screenshot | `./gradlew verifyRoborazziDebug`, then `./gradlew verifyRoborazziIosSimulatorArm64`. `git diff -M --stat` shows every `.png` as a rename without changed bytes |
| T-4 | AC-4 | ABI and schema | `./gradlew checkKotlinAbi`, and no change below `feature/*/api`, `core/model` and `core/database/schemas` |
| T-5 | AC-5 | end to end | `smoke.yaml` on Android with the release build, and on an iOS simulator. The other flows once each, as `preferences.md` asks at the end of a part |

## Decisions to check

1. **Folders by role, with the same names in every module:** `model/`, `repository/`, `rule/`, `usecase/`, as `usecase/` is today. Only what has no such role gets a folder by subject, such as `engine/`.
2. **`rule/` for pure functions,** such as the validator, the contrast, the prompt and Shuffle. They are not types and not use cases.
3. **The result of a call stays beside its interface,** in `repository/` and not in `model/`.
4. **Small modules stay flat:** `:domain:settings` 3 files, `:data:settings` 4, `:core:model` 4, `:core:navigation` 2, `:core:datastore` 1, `:core:ui` 9, and `:core:render` 8 with its folder `templates`. Folders with one file each would make them harder to read.
5. **`:core:testing` stays flat with 12 files.** Its names already sort into fakes and fixtures, and 61 files import it.
6. **The rule allows 12 files, not 10,** so that one more file does not force a split. `domain/design/model/` starts with 10, so Milestone 6 may have to split it by subject.

## Needs approval

The new rule of AC-6. No library, build file or table changes.

## Risks

- **What makes this safe:** the compiler finds every wrong import, and the names that it can't check are known. A search for class names in stored data, in text and in build files found `ModelDownloadWorker`, `MotifDatabase` and the paths in the rules and in `blind_comparison.py`. The rules for R8 in `app/src/main/keepRules/rules.keep` name no class of the project, only what a class extends or implements, so a move does not touch them. That WorkManager keeps the class name comes from how the library works and was not tried.
- **New code of a later milestone** gets conflicts in its imports. Merge open branches before each pull request.
- **Old pictures come back.** The old names stay in `build/intermediates/roborazzi/androidHostTest/`, and the first test run after a move saves them in the Gradle cache too, from where they come back into `src/screenshots/`. So clear that folder before the first run after a move, and if a cache entry holds them already, remove that entry too: `--rerun` does not replace it when the run has other inputs, such as one without `verifyRoborazziDebug`. Add pictures to git by name, and delete an untracked one with an old name.
- **The script knows only the files of today.** A file that is new since 29 December 2026 stays at the top of its module, without a message. Compare the list of files with `layout.py` before each step.
