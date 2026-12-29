# Conventions

Brief and progress: `docs/motif.md`. Module map: `docs/project-overview.md`. Both are long, so list their headings with `grep -n '^#'` and read only the sections you need. The developer's own rules are in `preferences.md` and are not repeated here. iOS commands and platform rules: `ios.md`. End-to-end flows: `flows.md`.

## Commands

| What | Command |
|---|---|
| Build | `./gradlew assembleDebug` |
| Release build, with R8 and signed with the fake key in `app/keystore/` | `./gradlew assembleRelease` |
| Unit, screenshot and architecture tests on the computer (debug variant only, each test runs once). Draws the pictures and does not compare them; `verifyRoborazziDebug` does | `./gradlew test` |
| Run the tests of one module again | `./gradlew :domain:design:testAndroidHostTest --rerun` for a shared module on the computer, `./gradlew :app:testDebugUnitTest --rerun` for `:app` (for iOS, see `ios.md`) |
| Lint | `./gradlew lint` |
| Check or fix the format of all Kotlin and Gradle files | `./gradlew spotlessCheck` / `./gradlew spotlessApply` |
| Full check: tests (computer and iOS simulator), lint, Spotless, ABI check and iOS framework link. Compares no pictures, builds no APK and skips the engine benchmark. Needs Xcode | `./gradlew check` |
| Record or compare Android screenshot baselines (in separate calls: together they compare against the old baselines and fail) | `./gradlew recordRoborazziDebug` / `./gradlew verifyRoborazziDebug` |
| Check or update ABI dumps of feature `api` modules | `./gradlew checkKotlinAbi` / `./gradlew updateKotlinAbi` |
| Architecture rules only | `./gradlew :architecture-tests:test` |
| iOS builds, simulator tests, native libraries, engine benchmark and iOS pictures | See `.claude/rules/ios.md` |
| End-to-end flows (Android and iOS) | `maestro test --device <serial> .maestro/<flow>.yaml`. Read `.claude/rules/flows.md` first: it says which device each flow needs, what it leaves behind, and which device must never be cleared |
| Draw the sheets of the theme texts, one picture for each theme and one for a template that only one theme has | `MOTIF_THEME_SHEETS="$PWD/docs/features/milestone-6-onboarding-feed/evidence/theme-texts" ./gradlew :core:render:testAndroidHostTest --tests "*ThemeTextSheetsTest*" --rerun` (absolute path; `--rerun` is needed because Gradle does not see the env var; without it the test is skipped) |
| Frame times of a slider drag or Feed scroll (needs a non-debuggable build; headless emulator needs `-gpu host`; `--design` takes any name on the first screen of Feed, and a button has no "Blur"; `--help` explains exit codes) | `python3 scripts/frame_times.py slider --serial <serial> --design "<name>" --slider "Corner radius" --out <folder>` / `python3 scripts/frame_times.py feed --serial <serial> --out <folder>` |
| Check or blind-compare saved benchmark runs | `python3 scripts/check_runs.py <result file>...`; `python3 scripts/blind_comparison.py page --first <file> --second <file> --out <folder>`; `python3 scripts/blind_comparison.py count --key <folder>/comparison-key.json --picks "1A 2B ..."` |
| Tests of the Python scripts (`./gradlew check` does not run them) | `python3 -m unittest discover -s scripts -p "test_*.py"` |

## Architecture

| Module | Layer | May depend on |
|---|---|---|
| `:app` | | `:shared`, `:core:model` and `:domain:settings`, and more in its tests. Only `:app` and `:shared` may depend on `impl` modules and on `data` modules |
| `:feature:x:impl` | Presentation | Its own `api`, other features' `api`, `:domain:*`, presentation `core` modules, `:core:model`. A shared module (`motif.shared.feature`) |
| `:feature:x:api` | Presentation | `:core:model` only. A shared module (`motif.feature.api`), because ABI validation does not work in an Android library |
| `:core:designsystem`, `:core:navigation` | Presentation | `:core:model` and other presentation `core` modules. Shared modules |
| `:core:render`, `:core:ui` | Presentation | `:domain:*`, `:core:model` and other presentation `core` modules. Shared modules |
| `:domain:x` | Domain | `:core:model` and other `:domain:*`. A shared module |
| `:core:model` | Domain | Nothing. A shared module |
| `:data:x` | Data | `:domain:*`, `:core:model`, `:core:database`, `:core:datastore`. A shared module |
| `:core:database`, `:core:datastore` | Data | No module of the project. Only `:data:*` modules may depend on them. Shared modules |
| `:core:testing` | Tests | `:domain:*`, `:core:model`. A shared module |
| `:shared` | | `:domain:*`, `:core:*`, `:data:*`, every feature `impl` and `api`. A shared module with what both apps start with. Only `:app` imports it, which `LayerRulesTest` checks. It makes the framework of the iOS app, and no other module makes one, which `SharedCodeRulesTest` checks |

- The package starts with the module path: `:feature:feed:impl` starts with `dev.taiphuong.motif.feature.feed.impl`. Konsist reads the layer from this part, so never change it. Subfolders below it are allowed, and each one adds its name to the package.
- Domain modules are shared modules (`motif.shared.library`), and their `src/commonMain` is pure Kotlin. No `android.*` or `androidx.*` imports, except `androidx.paging`.
- Reference feature: Feed opens Detail. `...` below stands for `src/commonMain/kotlin/dev/taiphuong/motif/<module path>`, and in `:app` for `src/main/kotlin/dev/taiphuong/motif`. Copy its shape for a new feature:
  `feature/feed/api/.../FeedNavKey.kt`, `feature/feed/impl/.../navigation/FeedEntry.kt`, `di/FeedFeatureModule.kt`, `FeedContract.kt`, `FeedViewModel.kt`, `FeedScreen.kt`, then `domain/design/.../repository/DesignRepository.kt` and `data/design/.../repository/RoomDesignRepository.kt`.
- Folders of a feature `impl` module. A new feature starts with them. `FeatureFolderRulesTest` checks the places of the entries, the Koin module, the state, the actions and the messages, and that a contract and a ViewModel use nothing from `component/`.

  ```
  feature/<name>/impl/
  ├── navigation/            the entry builders, XxxEntry.kt
  ├── di/                    the Koin module, XxxFeatureModule.kt
  ├── <Name>Contract.kt      XxxUiState, XxxAction and XxxMessage, as far as the screen has them
  ├── <Name>ViewModel.kt
  ├── <Name>Screen.kt
  └── component/             composables that only this feature uses, and their helpers
  ```

  - A folder exists only when it holds a file. With more than about ten files, `component/` gets subfolders named after what they are about, such as `color`, with at least two files each.
  - A feature with several screens has one subfolder for each screen, with its contract, ViewModel, screen and own `component/`. `navigation/`, `di/` and the `component/` for what several screens use stay at the top. A screen without state has no contract.
  - A contract and a ViewModel import nothing from `component/`. A helper that they need stays beside them.
  - Tests are in the same folders as the code they test. The name of a picture starts with the package of its test, so a moved screenshot test needs its baselines renamed on both platforms.
- Folders of the other modules. `FolderRulesTest` checks that no folder holds more than 12 production files in one source set, and that `ModelDownloadWorker` and `MotifDatabase` keep their full class name.

  ```
  domain/<name>/                              data/<name>/
  ├── di/          XxxDomainModule.kt         ├── di/          XxxDataModule.kt
  ├── model/       the types                  ├── repository/  the repositories and what only they use
  ├── repository/  the interfaces that data   ├── mapper/      from rows and JSON to the types of domain
  │                implements, and the        └── <subject>/   the rest, such as download/ or engine/
  │                results of their calls
  ├── rule/        pure functions, such as
  │                shuffleRecipe
  ├── usecase/     one class for each action
  └── <subject>/   the rest, such as engine/
  ```

  - A `core` module and `:shared` have `di/` when they have a Koin module of their own, and name their other folders after their subject, such as `theme/` or `passphrase/`.
  - A module with up to about ten files stays flat, apart from `usecase/`. A folder with more than about ten files is split by subject.
  - `ModelDownloadWorker` and `MotifDatabase` never move and never get another name. WorkManager keeps the full class name of a worker on the phone, so a download that waits during an update of the app would fail. Room names its schema folder after the full class name of the database.
  - The constants that a build file generates (`MODEL_LIST_JSON`, `TOKENS_JSON` and others), `R` and `Res` stay in the package of the module. A file in a subfolder imports them.
- Create a module only when a milestone needs it. Apply a convention plugin from `build-logic/convention/src/main/kotlin/`, add the module to `settings.gradle.kts`, and add it to `docs/project-overview.md`.
- Convention plugins: `motif.android.application`, `motif.android.compose` and `motif.android.screenshot` (the three for `:app` only; `:app` currently has no screenshot tests of its own), `motif.shared.library` (Kotlin Multiplatform for Android and iOS, includes serialization, no lint: a shared module with a lot of Android code, such as `:data:generation`, also applies `com.android.lint`), `motif.shared.compose` (`motif.shared.library` with Compose Multiplatform, Compose resources, Roborazzi and lint, for a shared presentation module), `motif.shared.feature` (`motif.shared.compose` with what a feature `impl` needs), `motif.feature.api`, `motif.jvm.library` (for `:architecture-tests` only). `motif.spotless` goes on the root build only and covers every module.

## Code

- **Nav key:** `@Serializable` `XxxNavKey : NavKey` in `feature/x/api`. Example: `feature/detail/api/.../DetailNavKey.kt`. It holds ids at most and never a text, because the key is in the saved state. Its name ends in `NavKey`, and it is declared only in the `api` of a feature. Also add every new nav key to `shared/src/iosMain/.../navigation/NavKeys.ios.kt` and `NavKeysTest` (see `ios.md`), and never import a nav key with `as` or a wildcard. `NavigationRulesTest` checks this, except `NavKeysTest`.
- **Entry builder:** `fun EntryProviderScope<NavKey>.xxxEntry(navigator: Navigator)` in `XxxEntry.kt` and the Koin module are the only public declarations in an `impl` module. Everything else is `internal`. It gets the ViewModel, collects the state and calls the screen. An entry that does not navigate takes no navigator, as `addToCollectionEntry()`. `shared/.../MotifApp.kt` lists the entries for both apps.
- **Koin module:** `val xxxModule: Module = module { ... }` in `XxxDataModule.kt`, `XxxDomainModule.kt` or `XxxFeatureModule.kt`, one per module, listed in `shared/.../SharedModules.kt`. Write the class first and bind the interface to it (`single { Impl(get()) } bind Iface::class`), because `MotifGraphTest` reads the constructor of the class. Use `singleOf`, `factoryOf`, `viewModelOf` or `workerOf` for a class with one constructor, and a lambda for a class with two. Only `*Module.kt` (in a shared module also `*Module.android.kt` and `*Module.ios.kt`), `*Modules.kt`, `*Entry.kt`, `MotifApplication.kt`, `MainActivity.kt`, `MotifApplication.ios.kt`, `MainViewController.ios.kt` and tests name Koin, which `InjectionRulesTest` checks. Example: `data/design/.../di/DesignDataModule.kt`.
- **Screen:** `XxxScreen(state, callbacks)` holds no ViewModel, so screenshot tests can draw it. It never navigates by itself.
- **ViewModel:** a plain `internal class XxxViewModel`, defined with `viewModelOf` in the `XxxFeatureModule.kt` of its module, with `private val _state = MutableStateFlow(XxxUiState())` and `val state = _state.asStateFlow()`. Start with MVVM, one public function per user action. Switch to MVI, one `onAction(action: XxxAction)` with a sealed interface, when a screen has more than about 5 actions.
- **Nav key arguments:** the whole nav key is a constructor parameter of the ViewModel, and the entry passes it with `koinViewModel<XxxViewModel> { parametersOf(key) }`. Koin fills a parameter by its type, so each nav key type exists once. Example: `feature/detail/impl/.../navigation/DetailEntry.kt`.
- **UiState:** one immutable data class with defaults, in `XxxContract.kt`.
- **Domain models** check their rules in `init {}`. Example: `domain/design/.../model/Design.kt`.
- **Repository:** interface `XxxRepository` in `:domain:x`. The implementation is `internal` in `:data:x`, named after its source (`RoomDesignRepository`, `DataStoreAppearanceRepository`, not `DesignRepositoryImpl`), and bound to its interface in `XxxDataModule.kt`.
- **Use case:** a class in `domain.x.usecase`, named as a verb phrase with no suffix (`CreateCollection`, `ShuffleDesign`), with a plain constructor and one `operator fun invoke`, listed in `XxxDomainModule.kt`. Write one only when it holds logic; a ViewModel may call a repository interface directly.
- **Use case package:** `domain.x.usecase` holds use case classes only. The Konsist rule fails on any other declaration there, so a type goes into `model/`, the result of a repository call into `repository/`, and a helper into `rule/`.
- **Dependency injection:** Koin only, which `InjectionRulesTest` checks. `MotifApplication` and `MotifApplication.ios.kt` start it with `sharedModules`, `allowOverride(false)` and no logger, and no code adds a definition later with `loadModules`, `loadKoinModules`, `rememberKoinModules` or `declare`. A domain module names Koin only in its `XxxDomainModule.kt`. Every definition is built at its first use and never when Koin starts (`DefinitionRulesTest`). A class built at app start takes a part it does not need yet as `Lazy<Part>`, given with `inject()`. Example: `shared/.../start/MainViewModel.kt`.
- **Errors:** expected failures are sealed result types, not exceptions. Never catch `CancellationException`.
- **Message of a failed write:** an enum value in a nullable `message` field of the UiState. A composable shows it in a snackbar and sends `DismissMessage`, which clears the field. Example: `feature/library/impl/.../collection/component/CollectionMessageSnackbar.kt`.
- **Strings:** user-facing text goes in the `strings.xml` of the module that shows it, in `src/commonMain/composeResources/values/` for shared Compose modules. Compose resources take text as written, so write `%1$s%` and `Couldn't`, not `%%` and `\'`. They always write 0 to 9 for `%d`, so no text there holds one (`SharedCodeRulesTest`): write `%1$s` and pass `number.withPhoneDigits()` of `:core:designsystem`.
- **Back inside a screen:** a shared module uses `NavigationBackHandler` of `navigationevent-compose`. It does not check the lifecycle like `BackHandler` does, so enable it only from `Lifecycle.State.STARTED`. Example: `feature/detail/impl/.../DetailScreen.kt`.
- **Icons:** `MotifIcons` holds `DrawableResource`, so every module draws an icon with `painterResource` of `org.jetbrains.compose.resources`, not `androidx.compose.ui.res`. A new icon goes into `composeResources/drawable/` of `:core:designsystem`, with colors as `#FFFFFFFF` and never `@android:color/...`.
- **Theme:** app screens take colors from `MaterialTheme.colorScheme` and text styles from `MaterialTheme.typography` (`motifTypography()`, in Google Sans Flex), both set by `MotifTheme`, and never name a font family. Their panels are opaque Material surfaces, such as a `Card`. Blur is only for templates in `:core:render`, through `GlassBackdrop`, `glassSource()` and `glassBlur(radius, shape)` of `:core:designsystem`, the only module that imports Haze. The glass panel is a sibling of its source, never inside it. Templates only read `DesignTokens` and never the app theme.
- **Shared components:** use `:core:designsystem` before building your own: `BackButton`, `ChoiceButtons` (one choice out of a few), `ChoiceChips` (one choice out of a row that scrolls, such as the types of Feed), `SwatchButton` (a color to pick), `StickerToggleButton` (an icon that is on or off, such as Save), `TitleBadge` (destination title), `FittingTitle` (a top-bar title that shrinks when it does not fit), `ColorClouds` (soft clouds behind Feed and Library), `Sticker`, `stickerShape()`, `MotifLoadingIndicator`, `MotifProgressBar`, `MotifBusyProgressBar`, `MotifIcons` and `DisplayOnly` (content without touch, focus and screen reader). Experimental Material APIs are wrapped in `ExperimentalMaterial.kt` only (`ExperimentalRulesTest`). Example: `feature/settings/impl/.../appearance/AppearanceScreen.kt`.
- **Lists of designs:** draw them with `DesignGrid` of `:core:ui`, which takes a list of `DesignCell` (made by `toCells`), or with `PagedDesignGrid` when the list is read in pages, as Feed is. That one takes `LazyPagingItems<DesignCell>` and an optional footer. Both set their columns with `AtLeastColumns` and keep their own scroll place, also after a turn, so callers pass no grid state. The paging numbers are set once, in `RoomDesignRepository`. Placeholders stay on, because without them a save moves the list (`docs/motif.md` 4.2). Cell titles use `CellTitle`, which shrinks before a word breaks. A design that is only looked at is a `DesignPreview` of `:core:render`. Example: `feature/library/impl/.../saved/LibraryScreen.kt`, and `feature/feed/impl/.../FeedScreen.kt` for pages.
- **Taking a save mark away:** a design that loses its save mark leaves its collections. Every place that can take the mark away shows `RemoveFromSavedDialog` of `:core:ui` first when the design is in a collection. `DesignGrid` and `PagedDesignGrid` do it by themselves. Example: `feature/detail/impl/.../DetailScreen.kt`.
- **Name of a collection:** goes through `checkCollectionName` of `:domain:design`, and only `CreateCollection` and `RenameCollection` call it (`CollectionRulesTest`). `CollectionNameDialog.kt` shows the returned `CollectionNameProblem`. Example: `domain/design/.../usecase/CreateCollection.kt`.
- **Database:** only `:core:database` names Room, SQLCipher and the Keystore, and only data modules use it (`DatabaseRulesTest`; for iOS Keychain/SQLCipher rules, see `ios.md`). `sqlite-bundled` is only for `androidHostTest`. A data module gets a DAO from Koin. A table change needs a new schema file in `core/database/schemas/` and a migration test. Example: `data/design/.../repository/RoomCollectionRepository.kt`.
- **Shuffle:** goes through `ShuffleDesign`, which calls `shuffleRecipe`. Styles and tones come only from `data/design/assets/presets.json`, through `TemplateRepository.presets()`. Tests pass a seeded `Random`. Example: `domain/design/.../rule/Shuffle.kt`.
- **Locks in Detail:** a lock is a `LockButton` in its panel's colors, placed at the end of a line with `LineWithLock`. Locks and changed values stay in `DetailViewModel` and never go into saved state (`DetailRulesTest`). Example: `feature/detail/impl/.../component/panel/ControlPanels.kt`.
- **Under the Shuffle button:** a control at the end of a row in Detail can lie under the Shuffle button until the panels are scrolled. Tests scroll the panels to their end or use a semantics action, and flows scroll the row well above the bottom before tapping. Example: `.maestro/shared/lock-panel.yaml`.
- **Bar and rail:** only `:shared` names the navigation suite (`NavigationRulesTest`). A screen never draws a bar of destinations itself.
- **Panes:** only `shared/.../pane/PaneScenes.kt` names the pane libraries and their opt-in; outside `:shared` only `TabletopFold.kt` of Detail names the adaptive library (`PaneRulesTest`). A screen reads `LocalShowsTwoPanes` of `:core:navigation` inside the entry content, never as an entry-builder parameter (Navigation 3 keeps an entry's first values). A left-pane list takes `selectedDesign` and draws `SelectFirstDesign`. Example: `feature/feed/impl/.../navigation/FeedEntry.kt`.
- **Sheets:** a sheet screen has its own nav key and entry and draws only its content. `shared/.../navigation/SheetScenes.kt` is the only file that names `ModalBottomSheet` (`NavigationRulesTest`). Add a new sheet to its `isSheet()`, from which `sheetMetadata` marks the entry. A sheet has no half stop, so one Back closes it. Example: `feature/library/impl/.../navigation/AddToCollectionEntry.kt`.
- **Views of one destination:** two screens that replace each other through `Navigator.showAsFirstScreen`, not one screen with two contents, so Back works with two panes. Each view starts fresh. Example: "Saved" and "Collections" in `LibraryEntry.kt` and `CollectionListEntry.kt`.
- **Models** (`ModelRulesTest`):
  - Only `data/generation/models.json` names a model or a model file. `generateModelList` writes it into `MODEL_LIST_JSON`, which `ModelCatalog` reads.
  - Only `ModelSession` calls `ModelEngine`; everything else asks the session or a use case.
  - Only the two `LiteRtModelEngine` files name the LiteRT-LM library (and on iOS, see `ios.md` for cinterop headers and native library upgrades).
  - A new entry or checksum goes into `models.json` only after checking what changed at its source, together with updated pinned values in its test.
- **Connections** (`NetworkRulesTest`):
  - Only `HttpModelTransfer` (Android) and `UrlSessionModelTransfer` (iOS) open a network connection, and no Swift file does.
  - No wildcard import of `com.google.ai.edge.litertlm`, `android.app` or `platform.posix`.
  - In build files only `IosLibraries.kt` starts a program or downloads. Any library not on Maven goes there with two pinned SHA-256 sums (archive and unpacked files).
- **Addresses and sharing:** no Kotlin or Swift file opens an address or shares text (`openUri`, `LinkAnnotation`, `ACTION_VIEW`, `ACTION_SEND`, `openURL`, `Link`, `ShareLink`), because that sends data out of the app. Ask the developer first (`NetworkRulesTest`).
- **Test screen:** debug builds only. `MainActivity` and `MainViewController.ios.kt` pass `showDeveloperTools`, and no other code supplies a value. Only the button in Feed opens it (`NavigationRulesTest`).
- **Gradle:** versions live only in `gradle/libs.versions.toml`, pinned exactly. Project dependencies use typesafe accessors (`projects.core.model`). Upgrading `litertlm` or `sqlcipher` also needs updated iOS checksums in `IosLibraries.kt` (see `ios.md`).
- **Source folders:** `src/main/kotlin` and `src/test/kotlin` in `:app`. In shared modules: `src/commonMain/kotlin`, `src/commonTest/kotlin`, `src/androidHostTest/kotlin` (Android tests) and `src/iosTest/kotlin` (iOS tests).
- **Log lines:** no code logs, including Swift. Only the two `LiteRtModelEngine` files log, with the model name and never user text (`DatabaseRulesTest`).
- **Clipboard:** only `CopyButton.kt` of Detail names `LocalClipboard`, and no code reads the clipboard (`DetailRulesTest`).
- **Code for one platform** (`SharedCodeRulesTest`):
  - Declare `expect` functions in `src/commonMain`, with `actual` implementations in `src/androidMain/kotlin/.../*.android.kt` and `src/iosMain/kotlin/.../*.ios.kt`. A platform-only class uses the same file suffix and keeps its class name without it. Checked in every module except `:app` and `:core:testing`.
  - When a whole data component differs by platform, put an interface in `src/commonMain`, one class per platform named after its source, and a platform Koin module file (e.g. `ModelTransfer` with `HttpModelTransfer` and `UrlSessionModelTransfer`).
  - Domain modules and `:core:model` declare no class, interface or object in platform files, only functions.
  - No platform file (and nothing in `:app`'s `src/main`) holds a `XxxViewModel` class or `XxxScreen` function. For allowed iOS platform imports, see `ios.md`.
- **Skills from Google:** `.claude/skills/` holds `litert-lm`, `navigation-3` and `jetpack-compose-performance` from `github.com/android/skills` at commit `c3391a1fd07434c7d4e4b34838cbca26e5f569d0` (24 December 2026). Use them for API facts; this file and `preferences.md` win on any conflict (versions come from the version catalog — `litert-lm` names 0.20.0; samples use `AndroidViewModel`, Hilt and `_state.value = `, while Motif uses `LiteRtModelEngine`, Koin and `_state.update { }`; they cover Android only, so check iOS for shared code; use the performance skill on a named file or measured problem, not a whole-app scan). Keep their files unmodified and committed. To update: `android skills update --all --agent=claude-code --project=.`, inspect `git diff`, and update the commit hash above (updates do not delete files Google removed). To add one: `android skills add <name> --agent=claude-code --project=.` and copy `LICENSE.txt` into its folder. Always pass `--agent=claude-code` so it does not create a top-level `skills/` folder.
- **Format:** when a feature is complete, run `./gradlew spotlessApply`, inspect the diff, then run the final `./gradlew check` (which includes `spotlessCheck`). Style is ktlint `android_studio` with 120-character lines (`.editorconfig`). Fix lines ktlint can't auto-format by hand instead of disabling rules.

## Tests

- **Unit:** JUnit 4 (`org.junit.Test` in `:app` and `src/androidHostTest`) with `kotlin.test` assertions, `kotlinx-coroutines-test` and Turbine. Named `XxxTest`, with test names as sentences in backticks. In `src/commonTest` (runs on both JVM and iOS simulator), import `kotlin.test.Test` only (no JUnit) and avoid commas in test names; ViewModel tests call `Dispatchers.setMain` in `@BeforeTest` and `resetMain` in `@AfterTest` (`MainDispatcherRule` is Android-only). Every `impl` module needs at least one test, or Gradle fails with "did not discover any tests".
- **Fakes, not mocks:** `FakeXxx` classes live in `:core:testing`. Example: `core/testing/.../fake/FakeDesignRepository.kt`.
- **Screenshots:** Roborazzi with Robolectric, named `XxxScreenshotTest`, light and dark. Baselines live in each shared module's `src/screenshots/androidHostTest/` (every shared-module picture also needs an iOS twin in `src/screenshots/iosSimulatorArm64/`; see `ios.md`). Robolectric runs SDK 37, configured in `src/androidHostTest/resources/robolectric.properties` (and `app/src/test/resources/robolectric.properties` for `:app` unit tests). Example: `feature/feed/impl/src/androidHostTest/.../FeedScreenScreenshotTest.kt`.
- **Shell:** tests of the panes in `:shared` draw `MotifShell` with stand-in screens, because real entries need the started app graph. Example: `shared/src/androidHostTest/.../pane/PaneScenesTest.kt`.
- **Architecture:** Konsist rules in `architecture-tests/src/test/kotlin/`. When a rule in this file or `preferences.md` can be checked by code, add it there with a test that plants a fault. `ProductionFiles.kt` discovers Kotlin, Java, Swift, Xcode project, `.def`, Compose strings and build files.
- **ABI:** each `feature:*:api` has two dumps: `feature/x/api/api/android/api.api` and `feature/x/api/api/api.klib.api`. `check` runs `checkKotlinAbi`. Run `updateKotlinAbi` only when a change is intended.
- **Sample prompts:** `docs/sample-prompts.md` holds the compiled prompt of every sample design (`SamplePromptsTest` in `:data:design`). After an intended change to wording, a manifest or a sample design, run `./gradlew :data:design:test`, inspect the output, then run `cp data/design/build/sample-prompts.md docs/sample-prompts.md`.
- **Theme texts:** `docs/theme-texts.md` holds every text and word of `data/design/assets/theme-texts.json` (`ThemeTextsDocumentTest` in `:data:design`). After changing text, run `./gradlew :data:design:testAndroidHostTest`, inspect the rows, run `cp data/design/build/theme-texts.md docs/theme-texts.md`, and redraw the sheets.
- **End to end:** one Maestro flow per user journey in `.maestro/`. Platform differences go into `runFlow` with `when: platform` (example: `.maestro/panes.yaml`). Add every new flow to `.claude/rules/flows.md`.
- **Evidence:** `docs/features/<feature>/evidence/` is git-ignored. Copy key numbers into the test report. Save any scratch Kotlin file there as `.kt.txt` so Spotless does not fail `./gradlew check` on it.

## Avoid

- A mocking library.
- Colors or user-facing strings written directly in a feature composable.
- A `RemoteMediator`, or anything else that starts generation while scrolling (`docs/motif.md` 4.2).
- `GridCells.Adaptive` for design grids. It can drop to 1 column. Use `AtLeastColumns` of `:core:ui` (`docs/motif.md` 4.2).
- Anything in the "Do not build" list of `docs/motif.md` section 1.
- Starting the next milestone without being asked.
