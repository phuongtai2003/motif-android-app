# Motif

A personal app for Android and iOS, in Kotlin with Compose Multiplatform. It makes UI designs offline with a model on the phone, and shows the prompt that would get each one from an AI tool.

The rules in `.claude/rules/` load by themselves. Commands, module rules and the feature to copy are in `conventions.md`, those for iOS in `ios.md`.

## Find a file

- A Gradle path is a folder, and the package repeats it: the code of `:feature:feed:impl` is in `feature/feed/impl/src/commonMain/kotlin/dev/taiphuong/motif/feature/feed/impl/`.
- Files are named after what they hold, so search by name first: `git ls-files '*Feed*.kt'`.
- Only platform code is in `androidMain` and `iosMain`. Most tests are in `commonTest`, the others in `androidHostTest` and `iosTest`.

## Find what the user sees

Screens are in `feature/<name>/impl`, and the logic is in `domain/<name>`:

| In the app | Screen | Logic |
|---|---|---|
| Feed, type bar, Quick mix | `feed`: `FeedScreen` | `taste`: `PlanFeedPage`, `AddQuickMix` |
| Load more | `feed`: `LoadMoreFooter` | `generation`: `LoadMore`, `FillFeedPage` |
| Reel, Prompt sheet | `detail`: `ReelScreen`, `PromptScreen` | `design`: `PromptCompiler`, `VaguePrompt` |
| Customize, locks, Shuffle | `detail`: `DetailScreen` | `design`: `ShuffleDesign`, `RecipeValidator` |
| Create | `create`: `CreateScreen` | `generation`: `ReadDesignRequest`, `CreateDesign` |
| Saved, Collections, History | `library`: one folder each | `design`: `DesignRepository`, `CollectionRepository` |
| Save, "Not for me" | `core/ui`: `DesignCell` | `taste`: `RateDesign` |
| Welcome, Tastes, "Start over" | `onboarding`: one folder each | `taste`: `MakeTasteDesigns`, `ChangeTaste` |
| Appearance, app icon | `settings`: `AppearanceScreen` | `settings`: `AppearanceRepository` |
| AI models, downloads | `settings`: `AiModelsScreen` | `generation`: `ModelRepository`, `ModelSession` |
| New designs at night | `settings`: `SettingsScreen` | `generation`: `MakeNightlyDesigns` |
| The design itself | `core/render`: `DesignView` | `design`: `Recipe`, `blocks/` |

A new screen gets its row here.

## Find the rest

| I want to change... | Go to |
|---|---|
| How another feature opens a screen | `feature/<name>/api`, then `./gradlew updateKotlinAbi` |
| Where data comes from | `data/<name>` |
| Template defaults, prompts, styles, tones, theme texts | `data/design/assets` |
| The list of models | `data/generation/models.json` |
| A table, a query or the passphrase | `core/database` |
| Panes, sheets, bar and rail | `PaneLayout.kt`, `SheetScenes.kt`, `AppDestination.kt` in `shared` |
| The libraries for iOS | `IosLibraries.kt` in `build-logic`, and the two `.def` files |
| A library version | `gradle/libs.versions.toml` |

## Read only when you need it

| For | Read |
|---|---|
| What a feature must do, what comes next | `docs/motif.md`. Long, so search for the feature's number, such as `F8` |
| The milestone in work | `parts.md` in its folder in `docs/features/`, then the plan of your part |
| One feature from tap to data, test strategy, known gaps | `docs/project-overview.md` |
| What earlier milestones left open | `docs/history.md` |

Generated, so skip them in a search and never edit them by hand: `docs/sample-prompts.md`, `docs/theme-texts.md` and the `.api` files.
