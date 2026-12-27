# Conventions

Brief and progress: `docs/motif.md`. Module map: `docs/project-overview.md`. The developer's own rules are in `preferences.md` and are not repeated here.

## Commands

| What | Command |
|---|---|
| Build | `./gradlew assembleDebug` |
| Release build, with R8 and signed with the fake key in `app/keystore/` | `./gradlew assembleRelease` |
| Unit, screenshot and architecture tests on the computer (debug variant only, each test runs once). It draws the pictures and does not compare them, `verifyRoborazziDebug` does | `./gradlew test` |
| Tests of the shared modules on the iOS simulator (needs Xcode, and no booted simulator) | `./gradlew iosSimulatorArm64Test` |
| Fetch the library of the model engine for iOS, or check the one that is there | `./gradlew :data:generation:fetchEngineLibrary` (every build for iOS that needs `:data:generation` runs it by itself. The first one downloads 100 MB into the git-ignored `engine/`. With the folder in place it needs no network) |
| Benchmark of the engine on the iOS simulator: 10 recipes, a cancelled reply and a reply with a JSON schema | `SIMCTL_CHILD_MOTIF_MODEL=<model file> SIMCTL_CHILD_MOTIF_WORK=<folder> ./gradlew :data:generation:iosSimulatorArm64Test --tests "*EngineBenchmarkTest*" --rerun -i` (needs Xcode and the file of Gemma 4 E2B. Both paths are absolute. Prints one row for each recipe and saves the result in `<folder>/benchmarks/`. The engine leaves a cache of 788 MB in the folder, so delete it after the run. Without the two variables the test only prints that it is skipped) |
| Run the tests of one module again | `./gradlew :domain:design:testAndroidHostTest --rerun` for a shared module on the computer, `./gradlew :domain:design:iosSimulatorArm64Test --rerun` for a shared module on the iOS simulator, `./gradlew :feature:feed:impl:testDebugUnitTest --rerun` for an Android module |
| Lint | `./gradlew lint` |
| Check the format of all Kotlin and Gradle files | `./gradlew spotlessCheck` |
| The tests, lint and the format check above, plus the ABI check. It compares no pictures, builds no APK and skips the benchmark of the engine. Needs Xcode, because it also compiles the shared modules for the iPhone, runs their tests on the iOS simulator and links the iOS framework | `./gradlew check` |
| Build the iOS app, install it and start it on the iPhone 18 Pro simulator | `scripts/run_ios.sh` (needs Xcode. The name of another simulator is its one argument. It boots the simulator without a window, and `open -a Simulator` shows it. After: `xcrun simctl shutdown "iPhone 18 Pro"`) |
| Fix the format of all Kotlin and Gradle files | `./gradlew spotlessApply` |
| Record screenshot baselines | `./gradlew recordRoborazziDebug` |
| Compare screenshots with the baselines (in its own call: together with `recordRoborazziDebug` it compares with the old baselines and fails) | `./gradlew verifyRoborazziDebug` |
| Check the ABI of feature `api` modules | `./gradlew checkKotlinAbi` |
| Update ABI dumps after an intended `api` change | `./gradlew updateKotlinAbi` |
| Architecture rules only | `./gradlew :architecture-tests:test` |
| End-to-end flows | `maestro test .maestro/smoke.yaml` (needs a device; passes on the `Pixel_10_Pro_XL` emulator. Add `--device <serial>` when more than one is connected) |
| Slider flow: a dragged slider changes the prompt | `maestro test .maestro/slider.yaml` (needs a device; passes on the `Pixel_10_Pro_XL` emulator) |
| Slider ends flow: a drag from the end of a slider does not leave Detail | `maestro test .maestro/slider-ends.yaml` (needs an emulator with gesture navigation. Its positions fit the `Pixel_10_Pro_XL`, and it passes there) |
| Blur flow: one picture with blur and one without, to look at | `maestro test --test-output-dir <folder> .maestro/blur.yaml` (needs a device; passes on the `Pixel_10_Pro_XL` emulator) |
| Appearance flow: the picks are still selected after a restart | `maestro test .maestro/appearance.yaml` (needs a device; passes on the `Motif_No_Model` emulator. Runs from any picks and leaves the default picks. So on a device with own picks, write them down before a run and put them back after it) |
| AI models flow: Settings opens the list with every model | `maestro test .maestro/ai-models.yaml` (needs a device; passes on an emulator with the `pixel_10_pro_xl` profile and no model file. Scrolls to each model, whichever card is first. Taps no button of a model card, so nothing is downloaded) |
| Save flow: a saved design is in Library, also after a restart, and Feed stays where the user left it | `maestro test .maestro/save.yaml` (needs a device on which nothing is saved; passes on the `Pixel_10_Pro_XL` emulator. Its first check fails when something is. Removes its save mark at the end) |
| Collections flow: a design that is put into a collection is saved and is still there after a restart, and it stays saved when the collection is deleted | `maestro test .maestro/collections.yaml` (needs a device on which nothing is saved and no collection exists; passes on the `Pixel_10_Pro_XL` emulator. Its first two checks fail when something is. Deletes its collection and removes its save mark at the end) |
| Shuffle flow: Shuffle keeps the colors of a locked panel, and says "Everything is locked" when every panel is locked | `maestro test .maestro/shuffle.yaml` (needs a device; passes on the `Pixel_10_Pro_XL` emulator. Also fails when Shuffle leaves the prompt as it was. Saves nothing) |
| Panes flow: Feed and Detail side by side in a wide window | `maestro test --device <serial> .maestro/panes.yaml` (needs an emulator on which nothing is saved, with a window of at least 840 x 480 dp; passes on the `Motif_No_Model` emulator with the window below. Before: `adb -s <serial> shell wm size 1280x800` and `adb -s <serial> shell wm density 160`. After, also when it fails: `adb -s <serial> shell wm size reset` and `adb -s <serial> shell wm density reset`) |
| Choose a model flow: the screen shows every model of the list until "Not now", then Feed is first | `maestro test --device <serial> .maestro/choose-model.yaml` (only for a second emulator with no model file, after `adb -s <serial> shell pm clear dev.taiphuong.motif`. Never clear a device that holds the model file. Taps no button of a model card) |
| Engine reuse flow: a second run of the test screen finds the model loaded | `maestro test --device <serial> .maestro/engine-reuse.yaml` (needs a debug build and a ready model on the device. Two runs, about 2 minutes on the `Pixel_10_Pro_XL` emulator) |
| Model benchmark flow: one run of the test screen ends with a result and a saved file | `maestro test --device <serial> .maestro/model-benchmark.yaml` (needs a debug build and Gemma 4 E2B on the device. Passes on the `Pixel_10_Pro_XL` emulator) |
| Frame times of a slider drag | `python3 scripts/frame_times.py slider --serial <serial> --design "Tidal Glass" --slider "Blur" --out <folder>` (needs a device and a build that is not debuggable. An emulator without a window needs `-gpu host`, or it draws with software graphics and the numbers mean nothing. `--help` explains the exit codes) |
| Frame times of a Feed scroll | `python3 scripts/frame_times.py feed --serial <serial> --out <folder>` (the same needs and exit codes) |
| Check saved runs of the model benchmark for speed and text | `python3 scripts/check_runs.py <result file>...` (`--help` explains the exit codes) |
| Compare two saved runs of the model benchmark without the names of their models | `python3 scripts/blind_comparison.py page --first <result file> --second <result file> --out <folder>` (writes `comparison.html`, to open in a browser, and `comparison-key.json`) |
| Count the picks of that comparison | `python3 scripts/blind_comparison.py count --key <folder>/comparison-key.json --picks "1A 2B 3A ..."` (one pick for each request) |
| Tests of the Python scripts (`./gradlew check` does not run them) | `python3 -m unittest discover -s scripts -p "test_*.py"` |

## Architecture

| Module | Layer | May depend on |
|---|---|---|
| `:app` | | Every module. Only `:app` depends on `impl` modules, and only `:app` and `:shared` depend on `data` modules |
| `:feature:x:impl` | Presentation | Its own `api`, other features' `api`, `:domain:*`, presentation `core` modules, `:core:model` |
| `:feature:x:api` | Presentation | `:core:model` only. A shared module (`motif.feature.api`), because ABI validation does not work in an Android library |
| `:core:designsystem`, `:core:navigation` | Presentation | Other `core` modules |
| `:core:render`, `:core:ui` | Presentation | `:domain:*`, `:core:model` and other presentation `core` modules |
| `:domain:x` | Domain | `:core:model` and other `:domain:*`. A shared module |
| `:core:model` | Domain | Nothing. A shared module |
| `:data:x` | Data | `:domain:*`, `:core:model`, `:core:database`, `:core:datastore`, `:core:common`. `:data:generation` is a shared module |
| `:core:database` | Data | No module of the project. Only `:data:*` modules may depend on it |
| `:core:testing` | Tests | `:domain:*`, `:core:model`. A shared module |
| `:shared` | | `:domain:*`, `:core:model`, `:data:generation`. For iOS only. It makes the framework of the iOS app, and no other module makes one, which `SharedCodeRulesTest` checks |

- The package is the module path: `:feature:feed:impl` is `dev.taiphuong.motif.feature.feed.impl`. Konsist reads the layer from the package, so keep them equal.
- Domain modules are shared modules (`motif.shared.library`), and their `src/commonMain` is pure Kotlin. No `android.*` or `androidx.*` imports, except `androidx.paging`.
- Reference feature: Feed opens Detail. `...` below stands for `src/main/kotlin/dev/taiphuong/motif/<module path>`, and in a shared module for `src/commonMain/kotlin/dev/taiphuong/motif/<module path>`. Copy its shape for a new feature:
  `feature/feed/api/.../FeedNavKey.kt`, `feature/feed/impl/.../FeedEntry.kt`, `FeedScreen.kt`, `FeedViewModel.kt`, `FeedUiState.kt`, then `domain/design/.../DesignRepository.kt` and `data/design/.../RoomDesignRepository.kt`.
- Create a module only when a milestone needs it. Apply a convention plugin from `build-logic/convention/src/main/kotlin/`, add the module to `settings.gradle.kts`, and add it to `docs/project-overview.md`.
- Convention plugins: `motif.android.application`, `motif.android.library`, `motif.android.compose`, `motif.android.screenshot`, `motif.shared.library` (Kotlin Multiplatform for Android and iOS, includes the serialization plugin, and has no lint: a shared module with a lot of Android code, such as `:data:generation`, also applies `com.android.lint`), `motif.jvm.library` (for `:architecture-tests` only), `motif.feature.api`, `motif.feature.impl`. `motif.spotless` goes on the root build only and covers every module.

## Code

- **Nav key:** `@Serializable` `XxxNavKey : NavKey` in `feature/x/api`. Example: `feature/detail/api/.../DetailNavKey.kt`. It holds ids at most and never a text, because the key is in the saved state. `NavigationRulesTest` checks this.
- **Entry builder:** `fun EntryProviderScope<NavKey>.xxxEntry(navigator: Navigator)` in `XxxEntry.kt` and the Koin module are the only public declarations in an `impl` module. Everything else is `internal`. It gets the ViewModel, collects the state and calls the screen. An entry that does not navigate takes no navigator, as `addToCollectionEntry()`. `:app` lists the entries in `app/.../MotifApp.kt`.
- **Koin module:** `val xxxModule: Module = module { ... }` in `XxxDataModule.kt`, `XxxDomainModule.kt` or `XxxFeatureModule.kt`, one per module, listed in `app/.../MotifModules.kt`. Write the class first and bind the interface to it (`single { Impl(get()) } bind Iface::class`), because `MotifGraphTest` reads the constructor of the class. Use `singleOf`, `factoryOf`, `viewModelOf` or `workerOf` for a class with one constructor, and a lambda for a class with two. Only `*Module.kt` (in a shared module also `*Module.android.kt` and `*Module.ios.kt`), `*Modules.kt`, `*Entry.kt`, `MotifApplication.kt`, `MainActivity.kt` and tests name Koin, which `InjectionRulesTest` checks. Example: `data/design/.../DesignDataModule.kt`.
- **Screen:** `XxxScreen(state, callbacks)` holds no ViewModel, so screenshot tests can draw it. It never navigates by itself.
- **ViewModel:** a plain `internal class XxxViewModel`, defined with `viewModelOf` in the `XxxFeatureModule.kt` of its module, with `private val _state = MutableStateFlow(XxxUiState())` and `val state = _state.asStateFlow()`. Start with MVVM, one public function per user action. Switch to MVI, one `onAction(action: XxxAction)` with a sealed interface, when a screen has more than about 5 actions (assumed).
- **Nav key arguments:** the whole nav key is a constructor parameter of the ViewModel, and the entry passes it with `koinViewModel<XxxViewModel> { parametersOf(key) }`. Koin fills a parameter by its type, so each nav key type exists once. Example: `feature/detail/impl/.../DetailEntry.kt`.
- **UiState:** one immutable data class with defaults, in `XxxUiState.kt`.
- **Domain models** check their rules in `init {}`. Example: `domain/design/.../Design.kt`.
- **Repository:** interface `XxxRepository` in `:domain:x`. The implementation is `internal` in `:data:x`, named after its source (`RoomDesignRepository`, `DataStoreAppearanceRepository`, not `DesignRepositoryImpl`), and bound to its interface in the Koin module of its data module, `XxxDataModule.kt`.
- **Use case:** a class in the package `domain.x.usecase`, named as a verb phrase with no suffix (`ObserveCart`), with a plain constructor and one `operator fun invoke`, and listed in the Koin module of its domain module, `XxxDomainModule.kt`. Write one only when it holds logic. A ViewModel may call a repository interface directly (assumed).
- **Use case package:** `domain.x.usecase` holds use case classes only. Result types and helpers go one package up, in `domain.x`, because the Konsist rule fails on any other declaration there.
- **Dependency injection:** Koin only, which `InjectionRulesTest` checks. `MotifApplication` starts it with `motifModules`. A domain module names Koin only in its `XxxDomainModule.kt`, so its other classes are plain Kotlin. A definition is built at its first use and never when Koin starts, which `DefinitionRulesTest` checks. A class that is built at the opening of the app takes a part that it does not need yet as `Lazy<Part>`, given with `inject()` in the module file. Example: `app/.../MainViewModel.kt`.
- **Errors:** expected failures are sealed result types, not exceptions. Never catch `CancellationException`.
- **Message of a failed write:** an enum value in a nullable `message` field of the UiState. A composable shows it in a snackbar and sends the action `DismissMessage`, which clears the field. Example: `feature/library/impl/.../CollectionMessageSnackbar.kt`.
- **Strings:** user-facing text goes in the `strings.xml` of the module that shows it.
- **Theme:** app screens take colors from `MaterialTheme.colorScheme` and text styles from `MaterialTheme.typography` (`MotifTypography`, in Google Sans Flex), both set by `MotifTheme`, and never name a font family. Their panels are opaque Material surfaces, such as a `Card`. Blur is only for the templates in `:core:render`, through `GlassBackdrop`, `glassSource()` and `glassBlur(radius, shape)` of `:core:designsystem`, the only module that imports Haze. The glass panel is a sibling of its source, never inside it. Templates only read `DesignTokens` and never the app theme.
- **Shared components:** use the ones of `:core:designsystem` before you build your own: `BackButton`, `ChoiceButtons` (one choice out of a few), `SwatchButton` (a color to pick), `StickerToggleButton` (an icon that is on or off, such as Save), `TitleBadge` (the title of a destination), `FittingTitle` (a title in a top bar that gets smaller when it does not fit), `ColorClouds` (the soft clouds behind Feed and Library), `Sticker` and `stickerShape()`, `MotifLoadingIndicator`, `MotifIcons` and `DisplayOnly` (content without touch, focus and screen reader). The experimental parts of Material are wrapped in its `ExperimentalMaterial.kt` only, which `ExperimentalRulesTest` checks. Example: `feature/settings/impl/.../AppearanceScreen.kt`.
- **Lists of designs:** draw them with `DesignGrid` of `:core:ui`, which takes a list of `DesignCell` (made by `toCells`) and sets its columns with `AtLeastColumns`. It keeps its own scroll place, also after a turn, so a caller passes no grid state. The title of its cells is `CellTitle`, which gets smaller before a word breaks. A design that is only looked at is a `DesignPreview` of `:core:render`. Example: `feature/library/impl/.../LibraryScreen.kt`.
- **Taking a save mark away:** a design that loses its save mark leaves its collections. So every place that can take the mark away shows `RemoveFromSavedDialog` of `:core:ui` first when the design is in a collection. `DesignGrid` does it by itself. Example: `feature/detail/impl/.../DetailScreen.kt`.
- **Name of a collection:** goes through `checkCollectionName` of `:domain:design`, and only the use cases `CreateCollection` and `RenameCollection` call it, which `CollectionRulesTest` checks. `CollectionNameDialog.kt` shows the `CollectionNameProblem` that comes back. Example: `domain/design/.../usecase/CreateCollection.kt`.
- **Database:** only `:core:database` names Room, SQLCipher and the Keystore, only data modules use it, and it never logs, which `DatabaseRulesTest` checks. A data module gets a DAO from Koin. A change of a table needs a new schema file in `core/database/schemas/` and a migration test. Example: `data/design/.../RoomCollectionRepository.kt`.
- **Shuffle:** goes through the use case `ShuffleDesign`, which calls the pure function `shuffleRecipe`. Styles and tones come only from `data/design/src/main/assets/presets.json`, through `TemplateRepository.presets()`. A test passes its own `Random` with a seed. Example: `domain/design/.../Shuffle.kt`.
- **Locks in Detail:** a lock is a `LockButton` in the colors of its panel, put at the end of a line with `LineWithLock`. Locks and changed values stay in `DetailViewModel` and never go into the saved state, which `DetailRulesTest` checks. Example: `feature/detail/impl/.../ControlPanels.kt`.
- **Under the Shuffle button:** a control at the end of a row of Detail can lie under the button until the panels are scrolled. So a test scrolls the panels to their end or uses a semantics action, and a flow scrolls the row well above the bottom before its tap. Example: `.maestro/shared/lock-panel.yaml`.
- **Bar and rail:** only `:app` names the navigation suite, which `NavigationRulesTest` checks. A screen never draws a bar of destinations itself.
- **Panes:** only `app/.../PaneScenes.kt` names the pane libraries and their opt-in. Outside `:app` only `TabletopFold.kt` of Detail names the adaptive library. `PaneRulesTest` checks all of this. A screen learns that two panes show from `LocalShowsTwoPanes` of `:core:navigation`. Read it inside the content of the entry and never pass it to the entry builder, because Navigation 3 keeps an entry with its first values. A list that is a left pane gets `selectedDesign` and draws `SelectFirstDesign`. Example: `feature/feed/impl/.../FeedEntry.kt`.
- **Sheets:** a screen that is a sheet has its own nav key and entry, and draws only its content. `app/.../SheetScenes.kt` is the only file that names `ModalBottomSheet`, which `NavigationRulesTest` checks. A new sheet goes into its `isSheet()`, from which `sheetMetadata` marks the entry. A sheet has no half stop, so one Back closes it. Example: `feature/library/impl/.../AddToCollectionEntry.kt`.
- **Views of one destination:** two screens that replace each other through `Navigator.showAsFirstScreen`, not one screen with two contents, so that Back works with two panes. Each view starts fresh. Example: "Saved" and "Collections" in `feature/library/impl/.../LibraryEntry.kt` and `CollectionListEntry.kt`.
- **Models:** held by `ModelRulesTest`:
  - Only `data/generation/models.json` names a model or a model file. The task `generateModelList` of the module writes it into the constant `MODEL_LIST_JSON`, which `ModelCatalog` reads.
  - Only `ModelSession` calls `ModelEngine`. Everything else asks the session or a use case.
  - Only the two `LiteRtModelEngine` files name the LiteRT-LM library, the one for iOS as the package `litertlm`.
  - Only `litertlm.def` names headers of the C library, and only three. `model_sync.h`, a downloader, is not one of them.
  - No Swift file names the library, and the Xcode project only links it.
- **Connections:** held by `NetworkRulesTest`:
  - Only `HttpModelTransfer` on Android and `UrlSessionModelTransfer` on iOS open a connection, and no Swift file does.
  - No file has a wildcard import of `com.google.ai.edge.litertlm`, `android.app` or `platform.posix`, because it would hide another way to download.
  - In the build files only `EngineLibrary.kt` starts a program or downloads, and the Xcode project names no `curl` or `wget`. A library that is not on Maven goes there, with one SHA-256 that is checked before the file is unpacked, and one over all its files that is checked at each build.
- **Model list:** a new entry or a new checksum goes into `models.json` only together with a look at what changed at its source, and with the new values in the test that pins them.
- **Version of the engine:** `litertlm` in the version catalog is the version for both platforms. A new one needs two new SHA-256 sums in `EngineLibrary.kt`, or the next build for iOS stops: the one of the archive, and the one over all files of the library. The second is what `find * -type f ! -name .DS_Store | xargs shasum -a 256 | LC_ALL=C sort | shasum -a 256` prints inside `CLiteRTLM.xcframework`. Then run the benchmark of the engine, which also cancels a reply at early moments.
- **Gradle:** versions live only in `gradle/libs.versions.toml`, pinned exactly. Project dependencies use typesafe accessors such as `projects.core.model`.
- **Source folders:** `src/main/kotlin` and `src/test/kotlin`. In a shared module `src/commonMain/kotlin` and `src/commonTest/kotlin`, `src/androidHostTest/kotlin` for tests that need Android and `src/iosTest/kotlin` for tests that need iOS.
- **Code for one platform:** a shared module declares an `expect` function in `src/commonMain`. Its `actual` functions are in `src/androidMain/kotlin`, in a file that ends in `.android.kt`, and in `src/iosMain/kotlin`, in a file that ends in `.ios.kt`. A class that only one platform has is in a file with the same ending, and the class keeps its name without it. `SharedCodeRulesTest` checks the places. Examples: `domain/design/src/androidMain/.../CharacterCategory.android.kt`, `data/generation/src/androidMain/.../ModelDownloadWorker.android.kt`.
- **A part of a data module that differs as a whole:** an interface in `src/commonMain` and one class for each platform, named after its source. Each platform has its own Koin module file. Example: `ModelTransfer` with `HttpModelTransfer` and `UrlSessionModelTransfer`.
- **Limits of code for one platform,** also held by `SharedCodeRulesTest`:
  - In a domain module and in `:core:model` such a file declares no class, interface or object, only functions.
  - Code for iOS there and in a feature `api` module names only `platform.Foundation` and `kotlinx.cinterop`. In `:data:generation` it may also name `platform.darwin`, `platform.posix` and `litertlm`.
- **iOS app:** the Xcode project is `iosApp/iosApp.xcodeproj`, and its Swift files are in `iosApp/iosApp/`. A new Swift file needs no line in the project file. A build phase runs `./gradlew :shared:embedAndSignAppleFrameworkForXcode :shared:embedEngineForXcode`, so a build with Xcode counts as a Gradle command. The second task copies the library of the model engine into the app. No name goes into the project file, and no team, signing identity, provisioning profile, `get-task-allow` or `NSAppTransportSecurity` into it or into a `.plist`, `.xcconfig` or `.entitlements` file, which `IosProjectRulesTest` checks. Example: `iosApp/iosApp/MotifApp.swift`.
- **Format:** when a feature is complete, run `./gradlew spotlessApply`, read what it changed, then run the final `./gradlew check`, which includes `spotlessCheck`. The style is ktlint's `android_studio` with lines up to 120 characters, set in `.editorconfig`. When ktlint can't fix a line, change it by hand instead of switching a rule off.

## Tests

- **Unit:** JUnit 4 (`org.junit.Test` in Android modules) with `kotlin.test` assertions, `kotlinx-coroutines-test` and Turbine. Named `XxxTest`, with test names as sentences in backticks. Example: `feature/feed/impl/src/test/.../FeedViewModelTest.kt`. A test in `src/commonTest` of a shared module also runs on the iOS simulator, so it imports `kotlin.test.Test` and nothing of JUnit, and its name has no comma. Example: `domain/design/src/commonTest/.../CollectionNameTest.kt`. Every `impl` module needs at least one test, or Gradle fails with "did not discover any tests".
- **Fakes, not mocks:** `FakeXxx` classes live in `:core:testing`. Example: `core/testing/.../FakeDesignRepository.kt`.
- **Screenshots:** Roborazzi with Robolectric, named `XxxScreenshotTest`, one image for light and one for dark. Baselines are saved in the module's `src/test/screenshots/`. Robolectric runs SDK 37, set in `src/test/resources/robolectric.properties`. Example: `feature/feed/impl/src/test/.../FeedScreenScreenshotTest.kt`.
- **Shell:** tests of the panes in `:app` draw `MotifShell` with stand-in screens, because the real entries need the started graph of the app. Example: `app/src/test/.../PaneScenesTest.kt`.
- **Architecture:** Konsist rules in `architecture-tests/src/test/kotlin/`. When a rule in this file or in `preferences.md` can be checked by code, add it there, with a test that plants a fault. `ProductionFiles.kt` finds the files to read, also Swift, the Xcode project, `.def` files and build files.
- **ABI:** each `feature:*:api` has two dumps, `feature/x/api/api/android/api.api` for Android and `feature/x/api/api/api.klib.api` for iOS. `check` runs `checkKotlinAbi`. Run `updateKotlinAbi` only when the change is intended.
- **Sample prompts:** `docs/sample-prompts.md` holds the compiled prompt of every sample design, and `SamplePromptsTest` in `:data:design` compares it. After an intended change to the wording, a manifest or a sample design, run `./gradlew :data:design:test`, read the new prompts, then run `cp data/design/build/sample-prompts.md docs/sample-prompts.md`.
- **End to end:** one Maestro flow per user journey in `.maestro/`. Example: `.maestro/smoke.yaml`.
- **Evidence:** `docs/features/<feature>/evidence/` is git-ignored. Copy the numbers that matter into the test report, because the evidence files are not in the repository. A Kotlin file that is saved there gets the ending `.kt.txt`, because Spotless reads every `*.kt` file outside `build/` and `.claude/`, and `./gradlew check` fails on its format.

## Avoid

- A mocking library.
- Colors or user-facing strings written directly in a feature composable.
- A `RemoteMediator`, or anything else that starts generation while scrolling (`docs/motif.md` 4.2).
- `GridCells.Adaptive` for design grids. It can drop to 1 column. Use `AtLeastColumns` of `:core:ui` (`docs/motif.md` 4.2).
- Anything in the "Do not build" list of `docs/motif.md` section 1.
- Starting the next milestone without being asked.
