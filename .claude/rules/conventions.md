# Conventions

## Commands

| What | Command |
|---|---|
| Build, release build | `./gradlew assembleDebug`, `./gradlew assembleRelease` |
| Tests on the computer | `./gradlew test` |
| Tests of one module | `./gradlew :domain:design:testAndroidHostTest`, `./gradlew :app:testDebugUnitTest` (`--rerun` to run again) |
| Architecture rules | `./gradlew :architecture-tests:test` |
| Coverage of `domain` and `data`, report of one module | `./gradlew koverVerify`, `./gradlew :domain:design:koverHtmlReport` |
| Format | `./gradlew spotlessApply` |
| Full check, needs Xcode. Compares no pictures | `./gradlew check` |
| Compare or record Android pictures, in separate calls | `./gradlew verifyRoborazziDebug`, `./gradlew recordRoborazziDebug` |
| Update the ABI dumps of `api` modules | `./gradlew updateKotlinAbi` |
| Python scripts | `python3 -m unittest discover -s scripts -p "test_*.py"` |
| Frame times on a device | `python3 scripts/frame_times.py feed --serial <serial> --out <folder>` (`--help` for more) |
| Sheets of the theme texts and the ready-made designs | `MOTIF_THEME_SHEETS=<absolute folder> ./gradlew :core:render:testAndroidHostTest --tests "*SheetsTest*" --rerun` |

Before a change is done: the tests of each changed module, `spotlessApply`, `:architecture-tests:test`, and `koverVerify` when `domain` or `data` changed. Before a pull request: `./gradlew check`, and `verifyRoborazziDebug` when UI changed. For changes in `*.md` only, run nothing.

## Architecture

| Module | May depend on |
|---|---|
| `:app` | `:shared`, `:core:model`, `:domain:settings` |
| `:shared` | Everything except `:app` |
| `:feature:x:impl` | Its own `api`, other features' `api`, `:domain:*`, presentation `core` modules, `:core:model` |
| `:feature:x:api` | `:core:model` |
| `:core:designsystem`, `:core:navigation` | `:core:model`, presentation `core` modules |
| `:core:render`, `:core:ui` | The same and `:domain:*` |
| `:domain:x` | `:core:model`, other `:domain:*` |
| `:core:model`, `:core:database`, `:core:datastore` | No module of the project |
| `:data:x` | `:domain:*`, `:core:model`, `:core:database`, `:core:datastore` |
| `:core:testing` | `:domain:*`, `:core:model` |

- The package is the module path: `:feature:feed:impl` starts with `dev.taiphuong.motif.feature.feed.impl`. A subfolder adds its name.
- `commonMain` of a domain module is pure Kotlin. The one exception is `androidx.paging`.
- A new module gets a plugin from `build-logic` (`motif.shared.library`, `motif.shared.compose`, `motif.shared.feature` or `motif.feature.api`), a line in `settings.gradle.kts` and one in `docs/project-overview.md`.

Folders:

```
feature/<name>/impl/          domain/<name>/        data/<name>/
├── navigation/ XxxEntry.kt   ├── di/               ├── di/
├── di/ XxxFeatureModule.kt   ├── model/            ├── repository/
├── XxxContract.kt            ├── repository/       ├── mapper/
├── XxxViewModel.kt           ├── rule/             └── <subject>/
├── XxxScreen.kt              ├── usecase/
└── component/                └── <subject>/
```

- A feature with several screens has one folder for each. A contract and a ViewModel import nothing from `component/`.
- A folder holds at most 12 production files. Small modules stay flat.
- `ModelDownloadWorker`, `DailyDropWorker`, `HomeWidgetReceiver`, `MotifDatabase`, the iOS widget kind `"motif"` and the App Group `group.dev.taiphuong.motif` never move or change their name, because the phone stores them.

## Code

Reference feature: Feed. Copy its shape.

- **Nav key:** `@Serializable XxxNavKey` in `feature/x/api`, with ids only. Also add it to `NavKeys.ios.kt` and `NavKeysTest`.
- **Entry:** `EntryProviderScope<NavKey>.xxxEntry(navigator)` gets the ViewModel from Koin and calls `XxxScreen` with one callback for each kind of effect. Entry and Koin module are the only public parts of an `impl`.
- **Koin:** one module file for each module, listed in `SharedModules.kt`. Only `*Module.kt`, `*Entry.kt` and the start files name Koin. Write `single { Impl(get()) } bind Iface::class`. Nothing is built when Koin starts.
- **Screen:** `XxxScreen(viewModel, callbacks)` collects state and effects (`CollectEffects`) and never gets the `Navigator`. `XxxContent(state, onIntent)` only draws.
- **Preview:** `XxxPreview.kt` beside the screen draws `XxxContent` with a filled state, without Koin. 412 x 915 dp, light.
- **ViewModel:** `_state.update { }` on one immutable `XxxUiState`, one public `onIntent(XxxIntent)`, and `effects` for one-off events: an `XxxEffect` from a buffered `Channel`, sent with `trySend`. Navigation is an effect. The nav key is a constructor parameter.
- **Repository:** an interface in the domain, an `internal` class in data, named after its source (`RoomDesignRepository`).
- **Use case:** a class with `operator fun invoke`, named as a verb phrase, only when it holds logic. `usecase/` holds nothing else.
- **Errors:** sealed result types. Never catch `CancellationException`. A failed write sends an effect, and the screen shows it with `showMessage`.
- **Locks and edits in Detail:** only in `DetailViewModel`, never in saved state.
- **Back inside a screen:** `NavigationBackHandler`, enabled only from `Lifecycle.State.STARTED`.
- **Texts:** in `composeResources/values/strings.xml` of the module. No `%d`: use `%1$s` with `withPhoneDigits()`.
- **Theme:** colors and text styles from `MaterialTheme`. Templates read only `DesignTokens`. Blur is only for templates, the navigation bar and round buttons over a design.
- **Looks of blocks:** who changes a look in `:core:render` also changes its export code in `code/compose/` and `code/swiftui/`.
- **Shared components:** look into `:core:designsystem` and `:core:ui` before building one. Lists of designs use `DesignGrid` or `PagedDesignGrid`.
- **Icons:** `MotifIcons`, in `composeResources/drawable/` with the color `#FFFFFFFF`.
- **Collections:** a design that would leave them shows `RemoveFromSavedDialog` first. Names go through `CreateCollection` and `RenameCollection`.
- **Saves:** only `RateDesign` calls `save`, `unsave`, `saveCopy`, `saveCreated`, `addDesign`, `hide` and `show` of the repositories, so that each one teaches.
- **Database:** only `:core:database` names Room and SQLCipher. A changed table needs a schema file and a migration test.
- **Models:** only `models.json` names a model, and only `ModelSession` calls the engine.
- **Network:** only `HttpModelTransfer`, `UrlSessionModelTransfer`, `HttpWeatherConnection`, `UrlSessionWeatherConnection` and, in Swift, `WeatherForecast.swift` open a connection. Only `WeatherCredit.kt` opens an address, always the same one. Nothing shares text or asks for the phone's location. Ask first.
- **Logs:** none, except the model name in `LiteRtModelEngine`.
- **Panes, sheets, bar and rail:** only `:shared` names their libraries. A new sheet goes into `isSheet()`.
- **Platform code:** `expect` in `commonMain`, `actual` in `Xxx.android.kt` and `Xxx.ios.kt`. No screen or ViewModel for one platform. Swift stays small: the start of the app and the widget extension.
- **Gradle:** versions only in `libs.versions.toml`, `implementation` only, typesafe accessors.
- **Skills:** `.claude/skills/` comes from `github.com/android/skills` (commit `c3391a1f`) and stays unmodified. These rules win over it.

## Tests

The strategy is in `docs/project-overview.md`.

- Name: `XxxTest`, with sentences in backticks. In `commonTest` use `kotlin.test.Test` and no commas in names.
- ViewModel tests call `Dispatchers.setMain` and `resetMain`.
- `XxxScreenshotTest` for pictures, on both platforms. Baselines are in `src/screenshots/`.
- After a change of prompts or theme texts, run `./gradlew :data:design:testAndroidHostTest`, read the output and copy it: `cp data/design/build/sample-prompts.md docs/` or `cp data/design/build/theme-texts.md docs/`.
- A rule that code can check goes into `architecture-tests`, with a test that plants a fault.

## Avoid

- A mocking library, and end-to-end tests.
- Colors or texts written directly in a composable.
- `GridCells.Adaptive`, `RemoteMediator`, or generation while scrolling, except by `LoadMore`.
- Anything on the "Do not build" list of `docs/motif.md`.
- Workarounds: a wait or retry that hides a race, an error caught and forgotten, reflection, a suppressed warning, a loosened test, a library held back. Fix the cause instead. When it lies in a library or a phone, ask first, keep the workaround in one place with a test, and list it under "Known gaps" in `docs/project-overview.md` with what would end it.
