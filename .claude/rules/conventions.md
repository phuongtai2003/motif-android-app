# Conventions

Brief and progress: `docs/motif.md`. Module map: `docs/project-overview.md`. Both are long, so list their headings with `grep -n '^#'` and read only the sections you need. The developer's own rules are in `preferences.md` and are not repeated here.

## Commands

| What | Command |
|---|---|
| Build | `./gradlew assembleDebug` |
| Release build, with R8 and signed with the fake key in `app/keystore/` | `./gradlew assembleRelease` |
| Unit, screenshot and architecture tests on the computer (debug variant only, each test runs once). It draws the pictures and does not compare them, `verifyRoborazziDebug` does | `./gradlew test` |
| Tests of the shared modules on the iOS simulator (needs Xcode, and no booted simulator) | `./gradlew iosSimulatorArm64Test` |
| Fetch the two libraries for iOS, the model engine and SQLCipher, or check the ones that are there | `./gradlew :data:generation:fetchEngineLibrary` and `./gradlew :core:database:fetchCipherLibrary` (every build for iOS that needs the module runs its task by itself. The first one downloads 100 MB into the git-ignored `engine/`, or 52 MB into `cipher/`. With the folder in place it needs no network) |
| Benchmark of the engine on the iOS simulator: 10 recipes, a cancelled reply and a reply with a JSON schema | `SIMCTL_CHILD_MOTIF_MODEL=<model file> SIMCTL_CHILD_MOTIF_WORK=<folder> ./gradlew :data:generation:iosSimulatorArm64Test --tests "*EngineBenchmarkTest*" --rerun -i` (needs Xcode and the file of Gemma 4 E2B. Both paths are absolute. Prints one row for each recipe and saves the result in `<folder>/benchmarks/`. The engine leaves a cache of 788 MB in the folder, so delete it after the run. Without the two variables the test only prints that it is skipped) |
| Run the tests of one module again | `./gradlew :domain:design:testAndroidHostTest --rerun` for a shared module on the computer, `./gradlew :domain:design:iosSimulatorArm64Test --rerun` for a shared module on the iOS simulator, `./gradlew :app:testDebugUnitTest --rerun` for `:app` |
| Lint | `./gradlew lint` |
| Check the format of all Kotlin and Gradle files | `./gradlew spotlessCheck` |
| The tests, lint and the format check above, plus the ABI check. It compares no pictures, builds no APK and skips the benchmark of the engine. Needs Xcode, because it also compiles the shared modules for the iPhone, runs their tests on the iOS simulator and links the iOS framework | `./gradlew check` |
| Build the iOS app, install it and start it on the iPhone 18 Pro simulator | `scripts/run_ios.sh` (needs Xcode. The name of another simulator is its one argument. It boots the simulator without a window, and `open -a Simulator` shows it. After: `xcrun simctl shutdown "iPhone 18 Pro"`) |
| Try the error screen of the database on iOS, on a simulator that the script makes and deletes | `scripts/ios_error_screen.sh` (needs Xcode and Maestro, takes no argument, about 2 minutes) |
| Release build of the iOS app for the iPhone, not signed, so it can't be installed | `cd iosApp && xcodebuild -project iosApp.xcodeproj -scheme iosApp -configuration Release -sdk iphoneos -destination generic/platform=iOS -derivedDataPath build CODE_SIGNING_ALLOWED=NO build` (needs Xcode, about 5 minutes from a clean state. The app is `iosApp/build/Build/Products/Release-iphoneos/Motif.app`. The folder must be named `build`, because `IosProjectRulesTest` reads every `.plist` in another one) |
| End-to-end flows on iOS | `maestro --device <simulator id> test .maestro/<flow>.yaml`, after `scripts/run_ios.sh`. The id is in `xcrun simctl list devices booted`. Read `.claude/rules/flows.md` before: it says which simulator each flow needs |
| Fix the format of all Kotlin and Gradle files | `./gradlew spotlessApply` |
| Record screenshot baselines | `./gradlew recordRoborazziDebug` |
| Compare screenshots with the baselines (in its own call: together with `recordRoborazziDebug` it compares with the old baselines and fails) | `./gradlew verifyRoborazziDebug` |
| Record the iOS baselines of the shared modules, on the iOS simulator (needs Xcode, and no booted simulator) | `./gradlew recordRoborazziIosSimulatorArm64` |
| Compare the iOS pictures with their baselines (in its own call too, about 6 minutes after a `check`. `./gradlew check` does not do it) | `./gradlew verifyRoborazziIosSimulatorArm64` |
| Draw the sheets of the theme texts, one picture for each theme and one for a template that only one theme has | `MOTIF_THEME_SHEETS="$PWD/docs/features/milestone-6-onboarding-feed/evidence/theme-texts" ./gradlew :core:render:testAndroidHostTest --tests "*ThemeTextSheetsTest*" --rerun` (the path is absolute. Without `--rerun` Gradle may say `UP-TO-DATE` and draw nothing, because it does not see the variable. Without the variable the test is skipped, so `./gradlew test` and `check` report one skipped test) |
| Check the ABI of feature `api` modules | `./gradlew checkKotlinAbi` |
| Update ABI dumps after an intended `api` change | `./gradlew updateKotlinAbi` |
| Architecture rules only | `./gradlew :architecture-tests:test` |
| End-to-end flows | `maestro test --device <serial> .maestro/<flow>.yaml`. Read `.claude/rules/flows.md` before you run or change a flow: it says which device each flow needs, what it leaves behind, and which flow must never run on a device that holds the model file |
| Frame times of a slider drag | `python3 scripts/frame_times.py slider --serial <serial> --design "Tidal Glass" --slider "Blur" --out <folder>` (needs a device and a build that is not debuggable. An emulator without a window needs `-gpu host`, or it draws with software graphics and the numbers mean nothing. `--help` explains the exit codes) |
| Frame times of a Feed scroll | `python3 scripts/frame_times.py feed --serial <serial> --out <folder>` (the same needs and exit codes) |
| Check saved runs of the model benchmark for speed and text | `python3 scripts/check_runs.py <result file>...` (`--help` explains the exit codes) |
| Compare two saved runs of the model benchmark without the names of their models | `python3 scripts/blind_comparison.py page --first <result file> --second <result file> --out <folder>` (writes `comparison.html`, to open in a browser, and `comparison-key.json`) |
| Count the picks of that comparison | `python3 scripts/blind_comparison.py count --key <folder>/comparison-key.json --picks "1A 2B 3A ..."` (one pick for each request) |
| Tests of the Python scripts (`./gradlew check` does not run them) | `python3 -m unittest discover -s scripts -p "test_*.py"` |

## Architecture

| Module | Layer | May depend on |
|---|---|---|
| `:app` | | `:shared`, `:core:model` and `:domain:settings`, and more in its tests. Only `:app` and `:shared` may depend on `impl` modules and on `data` modules |
| `:feature:x:impl` | Presentation | Its own `api`, other features' `api`, `:domain:*`, presentation `core` modules, `:core:model`. A shared module (`motif.shared.feature`) |
| `:feature:x:api` | Presentation | `:core:model` only. A shared module (`motif.feature.api`), because ABI validation does not work in an Android library |
| `:core:designsystem`, `:core:navigation` | Presentation | Other `core` modules. Shared modules |
| `:core:render`, `:core:ui` | Presentation | `:domain:*`, `:core:model` and other presentation `core` modules. Shared modules |
| `:domain:x` | Domain | `:core:model` and other `:domain:*`. A shared module |
| `:core:model` | Domain | Nothing. A shared module |
| `:data:x` | Data | `:domain:*`, `:core:model`, `:core:database`, `:core:datastore`, `:core:common`. A shared module |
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
- Convention plugins: `motif.android.application`, `motif.android.compose` and `motif.android.screenshot` (the three for `:app` only), `motif.shared.library` (Kotlin Multiplatform for Android and iOS, includes the serialization plugin, and has no lint: a shared module with a lot of Android code, such as `:data:generation`, also applies `com.android.lint`), `motif.shared.compose` (`motif.shared.library` with Compose Multiplatform, Compose resources, Roborazzi and lint, for a shared module of the presentation layer), `motif.shared.feature` (`motif.shared.compose` with what the `impl` module of a feature needs), `motif.feature.api`, `motif.jvm.library` (for `:architecture-tests` only). `motif.spotless` goes on the root build only and covers every module.

## Code

- **Nav key:** `@Serializable` `XxxNavKey : NavKey` in `feature/x/api`. Example: `feature/detail/api/.../DetailNavKey.kt`. It holds ids at most and never a text, because the key is in the saved state. Its name ends in `NavKey`, and it is declared only in the `api` of a feature. `NavigationRulesTest` checks this.
- **Nav keys on iOS:** every nav key that a shared screen names is also listed in `shared/src/iosMain/.../navigation/NavKeys.ios.kt` and in its test `NavKeysTest`, or the iOS app stops when it saves the back stack. A nav key is never imported with `as` or with a wildcard, or the rule misses it. `NavigationRulesTest` checks this, but not `NavKeysTest`.
- **Entry builder:** `fun EntryProviderScope<NavKey>.xxxEntry(navigator: Navigator)` in `XxxEntry.kt` and the Koin module are the only public declarations in an `impl` module. Everything else is `internal`. It gets the ViewModel, collects the state and calls the screen. An entry that does not navigate takes no navigator, as `addToCollectionEntry()`. `shared/.../MotifApp.kt` lists the entries for both apps.
- **Koin module:** `val xxxModule: Module = module { ... }` in `XxxDataModule.kt`, `XxxDomainModule.kt` or `XxxFeatureModule.kt`, one per module, listed in `shared/.../SharedModules.kt`. Write the class first and bind the interface to it (`single { Impl(get()) } bind Iface::class`), because `MotifGraphTest` reads the constructor of the class. Use `singleOf`, `factoryOf`, `viewModelOf` or `workerOf` for a class with one constructor, and a lambda for a class with two. Only `*Module.kt` (in a shared module also `*Module.android.kt` and `*Module.ios.kt`), `*Modules.kt`, `*Entry.kt`, `MotifApplication.kt`, `MainActivity.kt`, their counterparts for iOS `MotifApplication.ios.kt` and `MainViewController.ios.kt`, and tests name Koin, which `InjectionRulesTest` checks. Example: `data/design/.../di/DesignDataModule.kt`.
- **Screen:** `XxxScreen(state, callbacks)` holds no ViewModel, so screenshot tests can draw it. It never navigates by itself.
- **ViewModel:** a plain `internal class XxxViewModel`, defined with `viewModelOf` in the `XxxFeatureModule.kt` of its module, with `private val _state = MutableStateFlow(XxxUiState())` and `val state = _state.asStateFlow()`. Start with MVVM, one public function per user action. Switch to MVI, one `onAction(action: XxxAction)` with a sealed interface, when a screen has more than about 5 actions (assumed).
- **Nav key arguments:** the whole nav key is a constructor parameter of the ViewModel, and the entry passes it with `koinViewModel<XxxViewModel> { parametersOf(key) }`. Koin fills a parameter by its type, so each nav key type exists once. Example: `feature/detail/impl/.../navigation/DetailEntry.kt`.
- **UiState:** one immutable data class with defaults, in `XxxContract.kt`.
- **Domain models** check their rules in `init {}`. Example: `domain/design/.../model/Design.kt`.
- **Repository:** interface `XxxRepository` in `:domain:x`. The implementation is `internal` in `:data:x`, named after its source (`RoomDesignRepository`, `DataStoreAppearanceRepository`, not `DesignRepositoryImpl`), and bound to its interface in the Koin module of its data module, `XxxDataModule.kt`.
- **Use case:** a class in the package `domain.x.usecase`, named as a verb phrase with no suffix (`ObserveCart`), with a plain constructor and one `operator fun invoke`, and listed in the Koin module of its domain module, `XxxDomainModule.kt`. Write one only when it holds logic. A ViewModel may call a repository interface directly (assumed).
- **Use case package:** `domain.x.usecase` holds use case classes only. The Konsist rule fails on any other declaration there, so a type goes into `model/`, the result of a repository call into `repository/`, and a helper into `rule/`.
- **Dependency injection:** Koin only, which `InjectionRulesTest` checks. `MotifApplication` starts it with `sharedModules`, and `MotifApplication.ios.kt` starts it on iOS, both with `allowOverride(false)` and no logger, and no code adds a definition later with `loadModules`, `loadKoinModules`, `rememberKoinModules` or `declare`. The same test checks this. A domain module names Koin only in its `XxxDomainModule.kt`, so its other classes are plain Kotlin. A definition is built at its first use and never when Koin starts, which `DefinitionRulesTest` checks. A class that is built at the opening of the app takes a part that it does not need yet as `Lazy<Part>`, given with `inject()` in the module file. Example: `shared/.../start/MainViewModel.kt`.
- **Errors:** expected failures are sealed result types, not exceptions. Never catch `CancellationException`.
- **Message of a failed write:** an enum value in a nullable `message` field of the UiState. A composable shows it in a snackbar and sends the action `DismissMessage`, which clears the field. Example: `feature/library/impl/.../collection/component/CollectionMessageSnackbar.kt`.
- **Strings:** user-facing text goes in the `strings.xml` of the module that shows it, in a module with `motif.shared.compose` or `motif.shared.feature` in `src/commonMain/composeResources/values/`. Compose resources take a text as it is, so write `%1$s%` and `Couldn't` there, not `%%` and `\'`. They always write 0 to 9 for a `%d`, so no text there holds one, which `SharedCodeRulesTest` checks: write `%1$s` and pass `number.withPhoneDigits()` of `:core:designsystem`.
- **Back inside a screen:** a shared module uses `NavigationBackHandler` of `navigationevent-compose`. It does not look at the lifecycle, as `BackHandler` does, so turn it on only from `Lifecycle.State.STARTED`. Without that a screen that is leaving takes the next Back. Example: `feature/detail/impl/.../DetailScreen.kt`.
- **Icons:** `MotifIcons` holds `DrawableResource`, so every module draws an icon with `painterResource` of `org.jetbrains.compose.resources`, not with the one of `androidx.compose.ui.res`. A new icon goes into `composeResources/drawable/` of `:core:designsystem`, with colors as `#FFFFFFFF` and never as `@android:color/...`.
- **Theme:** app screens take colors from `MaterialTheme.colorScheme` and text styles from `MaterialTheme.typography` (`motifTypography()`, in Google Sans Flex), both set by `MotifTheme`, and never name a font family. Their panels are opaque Material surfaces, such as a `Card`. Blur is only for the templates in `:core:render`, through `GlassBackdrop`, `glassSource()` and `glassBlur(radius, shape)` of `:core:designsystem`, the only module that imports Haze. The glass panel is a sibling of its source, never inside it. Templates only read `DesignTokens` and never the app theme.
- **Shared components:** use the ones of `:core:designsystem` before you build your own: `BackButton`, `ChoiceButtons` (one choice out of a few), `SwatchButton` (a color to pick), `StickerToggleButton` (an icon that is on or off, such as Save), `TitleBadge` (the title of a destination), `FittingTitle` (a title in a top bar that gets smaller when it does not fit), `ColorClouds` (the soft clouds behind Feed and Library), `Sticker` and `stickerShape()`, `MotifLoadingIndicator`, `MotifIcons` and `DisplayOnly` (content without touch, focus and screen reader). The experimental parts of Material are wrapped in its `ExperimentalMaterial.kt` only, which `ExperimentalRulesTest` checks. Example: `feature/settings/impl/.../appearance/AppearanceScreen.kt`.
- **Lists of designs:** draw them with `DesignGrid` of `:core:ui`, which takes a list of `DesignCell` (made by `toCells`) and sets its columns with `AtLeastColumns`. It keeps its own scroll place, also after a turn, so a caller passes no grid state. The title of its cells is `CellTitle`, which gets smaller before a word breaks. A design that is only looked at is a `DesignPreview` of `:core:render`. Example: `feature/library/impl/.../saved/LibraryScreen.kt`.
- **Taking a save mark away:** a design that loses its save mark leaves its collections. So every place that can take the mark away shows `RemoveFromSavedDialog` of `:core:ui` first when the design is in a collection. `DesignGrid` does it by itself. Example: `feature/detail/impl/.../DetailScreen.kt`.
- **Name of a collection:** goes through `checkCollectionName` of `:domain:design`, and only the use cases `CreateCollection` and `RenameCollection` call it, which `CollectionRulesTest` checks. `CollectionNameDialog.kt` shows the `CollectionNameProblem` that comes back. Example: `domain/design/.../usecase/CreateCollection.kt`.
- **Database:** only `:core:database` names Room, SQLCipher and the Keystore, and only data modules use it, which `DatabaseRulesTest` checks. On iOS only `KeychainPassphrase` names the Keychain, only `EncryptedDriver` names the C library `sqlcipher`, and no other SQLite is used or linked: `sqlite-bundled` is only for `androidHostTest`. A data module gets a DAO from Koin. A change of a table needs a new schema file in `core/database/schemas/` and a migration test. Example: `data/design/.../repository/RoomCollectionRepository.kt`.
- **Shuffle:** goes through the use case `ShuffleDesign`, which calls the pure function `shuffleRecipe`. Styles and tones come only from `data/design/assets/presets.json`, through `TemplateRepository.presets()`. A test passes its own `Random` with a seed. Example: `domain/design/.../rule/Shuffle.kt`.
- **Locks in Detail:** a lock is a `LockButton` in the colors of its panel, put at the end of a line with `LineWithLock`. Locks and changed values stay in `DetailViewModel` and never go into the saved state, which `DetailRulesTest` checks. Example: `feature/detail/impl/.../component/panel/ControlPanels.kt`.
- **Under the Shuffle button:** a control at the end of a row of Detail can lie under the button until the panels are scrolled. So a test scrolls the panels to their end or uses a semantics action, and a flow scrolls the row well above the bottom before its tap. Example: `.maestro/shared/lock-panel.yaml`.
- **Bar and rail:** only `:shared` names the navigation suite, which `NavigationRulesTest` checks. A screen never draws a bar of destinations itself.
- **Panes:** only `shared/.../pane/PaneScenes.kt` names the pane libraries and their opt-in. Outside `:shared` only `TabletopFold.kt` of Detail names the adaptive library. `PaneRulesTest` checks all of this. A screen learns that two panes show from `LocalShowsTwoPanes` of `:core:navigation`. Read it inside the content of the entry and never pass it to the entry builder, because Navigation 3 keeps an entry with its first values. A list that is a left pane gets `selectedDesign` and draws `SelectFirstDesign`. Example: `feature/feed/impl/.../navigation/FeedEntry.kt`.
- **Sheets:** a screen that is a sheet has its own nav key and entry, and draws only its content. `shared/.../navigation/SheetScenes.kt` is the only file that names `ModalBottomSheet`, which `NavigationRulesTest` checks. A new sheet goes into its `isSheet()`, from which `sheetMetadata` marks the entry. A sheet has no half stop, so one Back closes it. Example: `feature/library/impl/.../navigation/AddToCollectionEntry.kt`.
- **Views of one destination:** two screens that replace each other through `Navigator.showAsFirstScreen`, not one screen with two contents, so that Back works with two panes. Each view starts fresh. Example: "Saved" and "Collections" in `LibraryEntry.kt` and `CollectionListEntry.kt` of `feature/library/impl/.../navigation/`.
- **Models:** held by `ModelRulesTest`:
  - Only `data/generation/models.json` names a model or a model file. The task `generateModelList` of the module writes it into the constant `MODEL_LIST_JSON`, which `ModelCatalog` reads.
  - Only `ModelSession` calls `ModelEngine`. Everything else asks the session or a use case.
  - Only the two `LiteRtModelEngine` files name the LiteRT-LM library, the one for iOS as the package `litertlm`.
  - Only `litertlm.def` names headers of the C library, and only three. `model_sync.h`, a downloader, is not one of them. `sqlcipher.def` of `:core:database` names only `sqlite3.h`, and there is no third `.def` file.
  - No Swift file names the library, and the Xcode project only links it.
- **Connections:** held by `NetworkRulesTest`:
  - Only `HttpModelTransfer` on Android and `UrlSessionModelTransfer` on iOS open a connection, and no Swift file does.
  - No file has a wildcard import of `com.google.ai.edge.litertlm`, `android.app` or `platform.posix`, because it would hide another way to download.
  - In the build files only `IosLibraries.kt` starts a program or downloads, and the Xcode project names no `curl` or `wget`. A library that is not on Maven goes there, with one SHA-256 that is checked before the file is unpacked, and one over all its files that is checked at each build.
- **Addresses and sharing:** no Kotlin or Swift file opens an address or shares a text, for example with `openUri`, `LinkAnnotation`, `ACTION_VIEW`, `ACTION_SEND`, `openURL`, or `Link` and `ShareLink` of SwiftUI, because that sends data out of the app. Ask the developer first. `NetworkRulesTest` checks this.
- **Test screen:** only a debug build shows it. `MainActivity` and `MainViewController.ios.kt` ask whether the build is a debug build and pass the answer on as `showDeveloperTools`, and no code gives another value. Only the button in Feed opens the screen, when that answer is yes. `NavigationRulesTest` checks this.
- **Model list:** a new entry or a new checksum goes into `models.json` only together with a look at what changed at its source, and with the new values in the test that pins them.
- **Version of the engine and of SQLCipher:** `litertlm` and `sqlcipher` in the version catalog are the versions for both platforms. A new one needs two new SHA-256 sums in `IosLibraries.kt`, or the next build for iOS stops: the one of the archive, and the one over all files of the library. The second is what `find * -type f ! -name .DS_Store | xargs shasum -a 256 | LC_ALL=C sort | shasum -a 256` prints inside `CLiteRTLM.xcframework`, or inside `SQLCipher.xcframework` with only its two iOS slices. After a new engine run its benchmark, which also cancels a reply at early moments. After a new SQLCipher look at the flaws and the imports again (`security-report-part-4.md` of Milestone 5).
- **Gradle:** versions live only in `gradle/libs.versions.toml`, pinned exactly. Project dependencies use typesafe accessors such as `projects.core.model`.
- **Source folders:** `src/main/kotlin` and `src/test/kotlin` in `:app`. In a shared module `src/commonMain/kotlin` and `src/commonTest/kotlin`, `src/androidHostTest/kotlin` for tests that need Android and `src/iosTest/kotlin` for tests that need iOS.
- **Log lines:** no code logs, also not in Swift. Only the two `LiteRtModelEngine` files do, with the name of the model and never a text of the user. `DatabaseRulesTest` checks who logs.
- **Clipboard:** only `CopyButton.kt` of Detail names `LocalClipboard`, and no code reads the clipboard, which `DetailRulesTest` checks.
- **Code for one platform:** a shared module declares an `expect` function in `src/commonMain`. Its `actual` functions are in `src/androidMain/kotlin`, in a file that ends in `.android.kt`, and in `src/iosMain/kotlin`, in a file that ends in `.ios.kt`. A class that only one platform has is in a file with the same ending, and the class keeps its name without it. `SharedCodeRulesTest` checks the places, in every module but `:app` and `:core:testing`. Examples: `domain/design/src/androidMain/.../rule/CharacterCategory.android.kt`, `data/generation/src/androidMain/.../ModelDownloadWorker.android.kt`.
- **A part of a data module that differs as a whole:** an interface in `src/commonMain` and one class for each platform, named after its source. Each platform has its own Koin module file. Example: `ModelTransfer` with `HttpModelTransfer` and `UrlSessionModelTransfer`.
- **Limits of code for one platform,** also held by `SharedCodeRulesTest`:
  - In a domain module and in `:core:model` such a file declares no class, interface or object, only functions.
  - In every module it holds no class named `XxxViewModel` and no function named `XxxScreen`, and neither does any file in `src/main` of `:app`.
  - Code for iOS there, in `:shared` and in a feature `api` module names only `platform.Foundation` and `kotlinx.cinterop`. In `:data:generation` it may also name `platform.darwin`, `platform.posix` and `litertlm`, and in `:core:database` `platform.Security`, `platform.CoreFoundation` and `sqlcipher`. In a shared module of the presentation layer it names none of them, only Compose. `MainViewController.ios.kt` of `:shared` names only `UIViewController` and `UIUserInterfaceStyle` of `platform.UIKit`, and no other file does.
- **iOS app:** the Xcode project is `iosApp/iosApp.xcodeproj`, and its Swift files are in `iosApp/iosApp/`. A new Swift file needs no line in the project file. A build phase runs `./gradlew :shared:embedAndSignAppleFrameworkForXcode :shared:embedEngineForXcode :shared:embedCipherForXcode`, so a build with Xcode counts as a Gradle command. The last two tasks copy the model engine and SQLCipher into the app. No name goes into the project file, and no team, signing identity, provisioning profile, `get-task-allow` or `NSAppTransportSecurity` into it or into a `.plist`, `.xcconfig` or `.entitlements` file. `iosApp/Info.plist` holds one key, and the app takes no address from outside: no URL type and no `onOpenURL`. `IosProjectRulesTest` checks all of this. The icon is `iosApp/iosApp/Assets.xcassets/AppIcon.appiconset/AppIcon.png`, 1024 x 1024 and without transparency, which no test checks. Example: `iosApp/iosApp/MotifApp.swift`.
- **Skills from Google:** `.claude/skills/` holds `litert-lm`, `navigation-3` and `jetpack-compose-performance` from `github.com/android/skills`, at commit `c3391a1fd07434c7d4e4b34838cbca26e5f569d0` of 24 December 2026. Use them for facts about an API. When they disagree with this file or `preferences.md`, the project wins:
  - Versions come from the version catalog. `litert-lm` names 0.20.0 of the engine, which is older than ours.
  - Their samples put the engine into an `AndroidViewModel`, use Hilt and write `_state.value = `. Here only the two `LiteRtModelEngine` files name the engine, Koin builds the classes, and state changes with `_state.update { }`.
  - They know Android only. Check on iOS too when the code is shared.
  - The performance skill is for a named file or a measured problem, not for a scan of the whole app.
  - Their files stay as they came. To update one, replace its folder with the one of a newer commit, read what changed, and write the new commit here.
- **Format:** when a feature is complete, run `./gradlew spotlessApply`, read what it changed, then run the final `./gradlew check`, which includes `spotlessCheck`. The style is ktlint's `android_studio` with lines up to 120 characters, set in `.editorconfig`. When ktlint can't fix a line, change it by hand instead of switching a rule off.

## Tests

- **Unit:** JUnit 4 (`org.junit.Test` in `:app` and in `src/androidHostTest`) with `kotlin.test` assertions, `kotlinx-coroutines-test` and Turbine. Named `XxxTest`, with test names as sentences in backticks. Example: `app/src/test/.../ApplicationNightModeTest.kt`. A test in `src/commonTest` of a shared module also runs on the iOS simulator, so it imports `kotlin.test.Test` and nothing of JUnit, and its name has no comma. Example: `domain/design/src/commonTest/.../rule/CollectionNameTest.kt`. The test of a ViewModel there calls `Dispatchers.setMain` in `@BeforeTest` and `resetMain` in `@AfterTest`, because `MainDispatcherRule` is for Android tests only. Example: `feature/feed/impl/src/commonTest/.../FeedViewModelTest.kt`. Every `impl` module needs at least one test, or Gradle fails with "did not discover any tests".
- **Fakes, not mocks:** `FakeXxx` classes live in `:core:testing`. Example: `core/testing/.../FakeDesignRepository.kt`.
- **Screenshots:** Roborazzi with Robolectric, named `XxxScreenshotTest`, one image for light and one for dark. Baselines are saved in the module's `src/screenshots/androidHostTest/`. Robolectric runs SDK 37, set in `src/androidHostTest/resources/robolectric.properties`, or in `src/test/resources/` of `:app`. Example: `feature/feed/impl/src/androidHostTest/.../FeedScreenScreenshotTest.kt`.
- **iOS pictures:** each Android picture of a shared module has an iOS twin of the same name in `src/screenshots/iosSimulatorArm64/`, which `PictureRulesTest` checks. What both draw is a composable in `src/commonTest`, and the test in `src/iosTest` calls `iosPicture` of `IosPicture.ios.kt`. A dialog needs a `Box` of full size behind it there, or its picture is empty. A picture with a moving progress bar stops the clock with `stoppedAtMillis`, as in `feature/settings/impl/src/iosTest/.../AiModelsScreenScreenshotTest.kt`. A picture that iOS can't draw gets a reason in `PictureRulesTest`. Look at each new one beside its Android twin. Example: `core/designsystem/src/iosTest/.../theme/ColorThemeScreenshotTest.kt`.
- **Shell:** tests of the panes in `:shared` draw `MotifShell` with stand-in screens, because the real entries need the started graph of the app. Example: `shared/src/androidHostTest/.../pane/PaneScenesTest.kt`.
- **Architecture:** Konsist rules in `architecture-tests/src/test/kotlin/`. When a rule in this file or in `preferences.md` can be checked by code, add it there, with a test that plants a fault. `ProductionFiles.kt` finds the files to read, also Swift, the Xcode project, `.def` files and build files.
- **ABI:** each `feature:*:api` has two dumps, `feature/x/api/api/android/api.api` for Android and `feature/x/api/api/api.klib.api` for iOS. `check` runs `checkKotlinAbi`. Run `updateKotlinAbi` only when the change is intended.
- **Sample prompts:** `docs/sample-prompts.md` holds the compiled prompt of every sample design, and `SamplePromptsTest` in `:data:design` compares it. After an intended change to the wording, a manifest or a sample design, run `./gradlew :data:design:test`, read the new prompts, then run `cp data/design/build/sample-prompts.md docs/sample-prompts.md`.
- **Theme texts:** `docs/theme-texts.md` holds every text and word of `data/design/assets/theme-texts.json`, and `ThemeTextsDocumentTest` in `:data:design` compares it. After a changed text run `./gradlew :data:design:testAndroidHostTest`, read the new rows, run `cp data/design/build/theme-texts.md docs/theme-texts.md`, and draw the sheets again with the command above.
- **End to end:** one Maestro flow per user journey in `.maestro/`. Example: `.maestro/smoke.yaml`. A flow for both platforms puts a step that differs into `runFlow` with `when: platform`. Example: `.maestro/panes.yaml`. A new flow gets a row in `.claude/rules/flows.md`.
- **Evidence:** `docs/features/<feature>/evidence/` is git-ignored. Copy the numbers that matter into the test report, because the evidence files are not in the repository. A Kotlin file that is saved there gets the ending `.kt.txt`, because Spotless reads every `*.kt` file outside `build/` and `.claude/`, and `./gradlew check` fails on its format.

## Avoid

- A mocking library.
- Colors or user-facing strings written directly in a feature composable.
- A `RemoteMediator`, or anything else that starts generation while scrolling (`docs/motif.md` 4.2).
- `GridCells.Adaptive` for design grids. It can drop to 1 column. Use `AtLeastColumns` of `:core:ui` (`docs/motif.md` 4.2).
- Anything in the "Do not build" list of `docs/motif.md` section 1.
- Starting the next milestone without being asked.
