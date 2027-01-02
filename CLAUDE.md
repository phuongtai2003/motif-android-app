# Motif

A personal app for Android and iOS, in Kotlin with Compose Multiplatform. It makes UI designs offline with a model on the phone, and shows the prompt that would get each one from an AI tool.

The rules in `.claude/rules/` load by themselves, `clean-code.md` and `ios.md` only with the files they are for. Commands, module rules and the feature to copy are in `conventions.md`.

## Find a file

- A Gradle path is a folder, and the package repeats it: the code of `:feature:feed:impl` is in `feature/feed/impl/src/commonMain/kotlin/dev/taiphuong/motif/feature/feed/impl/`.
- Files are named after what they hold, so search by name first: `git ls-files '*Feed*.kt'`.
- Only platform code is in `androidMain` and `iosMain`. Tests are in `commonTest`, `androidHostTest` and `iosTest`, and in `test` for `:app` and `:architecture-tests`.

## Find what the user sees

Screens are in `feature/<name>/impl`, and the logic is in `domain/<name>`:

| In the app | Screen | Logic |
|---|---|---|
| Feed, type bar, Quick mix | `feed`: `FeedScreen` | `taste`: `PlanFeedPage`, `AddQuickMix` |
| Load more, last page of the reel | `feed`: `LoadMoreFooter`, `LastPageContent` | `generation`: `LoadMore`, `FillFeedPage` |
| Reel, Prompt sheet | `detail`: `ReelScreen`, `PromptScreen` | `design`: `ObserveIdsOfList`, `PromptCompiler`, `VaguePrompt` |
| Customize, locks, Shuffle | `detail`: `DetailScreen` | `design`: `ShuffleDesign`, `Shuffle` |
| Remix in Customize | `detail`: `RemixPanel` | `generation`: `RemixDesign` |
| "Compose" and "SwiftUI" in the Prompt sheet and in Customize | `detail`: `PromptPanel`, `CodePanel` | `core/render`: `composeCodeOf` and `swiftUiCodeOf` in `code/` |
| Create | `create`: `CreateScreen` | `generation`: `ReadDesignRequest`, `CreateDesign` |
| "Add to home screen" in the reel and its sheet, widgets on the home screen | `widget`: `AddWidgetScreen`, `HomeWidgetReceiver` | `widget`: `AddWidget`, `KeepWidgetsRight` |
| "Design of the day" in Library and its sheet | `widget`: `DesignOfTheDayScreen` | `widget`: `AddWidget`, `FollowSavedDesigns` |
| Saved, Collections, History | `library`: one folder each | `design`: `DesignRepository`, `CollectionRepository` |
| Practice, the fourth place | `practice`: `PracticeScreen` | `practice`: `CheckGuess`, `PickPracticeDesign` |
| Save, "Not for me" | `core/ui`: `DesignGridCell`, `DesignCellMenu` | `taste`: `RateDesign` |
| Welcome, Tastes, "Start over" | `onboarding`: `OnboardingScreen`, `TastesScreen`, `StartOverScreen` | `taste`: `MakeTasteDesigns`, `ChangeTaste` |
| Appearance, app icon | `settings`: `AppearanceScreen` | `settings`: `AppearanceRepository` |
| AI models, Choose a model | `settings`: `AiModelsScreen`, `ChooseModelScreen` | `generation`: `ModelRepository`, `DownloadModel` |
| New designs at night | `settings`: `SettingsScreen` | `generation`: `MakeNightlyDesigns` |
| Test screen for models, debug only | `benchmark`: `BenchmarkScreen` | `generation`: `RunModelBenchmark` |
| The design itself | `core/render`: `DesignView` | `design`: `Recipe`, `blocks/` |

A new screen gets its row here.

## Find the rest

| I want to change... | Go to |
|---|---|
| How another feature opens a screen | `feature/<name>/api`, then `./gradlew updateKotlinAbi` |
| Where data comes from | `data/<name>` |
| Templates and their prompts, ready-made designs, styles, tones, theme texts, the words for each token | `data/design/assets` |
| The prompt of a design made of blocks | `ArrangementManifest.kt`, `BlockSentences.kt` in `domain/design` |
| What Motif asks the model | The files `*Prompt.kt` and `ShortRecipe.kt` in `domain/generation`, and `GuessPrompt.kt` in `domain/practice` |
| How the model starts, runs and stops | `ModelSession.kt` in `domain/generation` |
| The engine, downloads, the job at night | `data/generation` |
| The list of models | `data/generation/models.json` |
| A table, a query or the passphrase | `core/database` |
| Panes, sheets, bar and rail | `PaneLayout.kt`, `SheetScenes.kt`, `AppDestination.kt` in `shared` |
| The libraries for iOS | `IosLibraries.kt` in `build-logic`, and the two `.def` files |
| A library version | `gradle/libs.versions.toml` |

## Read only when you need it

| For | Read |
|---|---|
| What a feature must do, what comes next | `docs/motif.md`. Long, so search for the feature's number, such as `F8` |
| The milestone in work | Its folder in `docs/features/`: `parts.md` if there is one, then the plan of your part |
| One feature from tap to data, test strategy, known gaps | `docs/project-overview.md` |
| What earlier milestones left open | `docs/history.md` |

Generated, so skip them in a search and never edit them by hand: `docs/sample-prompts.md`, `docs/theme-texts.md` and the `.api` files.
