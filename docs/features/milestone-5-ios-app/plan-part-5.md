# Milestone 5, part 5: Feed and Detail on the simulator, plan

Status: Approved

Part 5 of `parts.md`. It completes AC-14, AC-15, AC-16, AC-17, AC-20 and AC-26, and shows AC-10, AC-33 and AC-34 for its modules, pictures and flows. The Android app keeps its behavior and its 253 pictures. The iOS app shows Feed and Detail, drawn by the same code.

## Gate G4: passed

Tried on 28 December 2026 in a throwaway Gradle project with copies of the real modules, and on a simulator made for the probe (iPhone 18 Pro, iOS 27.3). The outputs are in `evidence/part-5/gate-g4/`, with a `README.md` that names each file. The folder is not in git, so the numbers that matter are here.

| Question | Answer | Evidence |
|---|---|---|
| Does Maestro see and tap a Compose screen on iOS? | **Yes.** The real Feed and Detail ran from the shared code, with the 10 sample designs of the encrypted database. `smoke.yaml` passes all steps after one change: `tapOn: "Tidal Glass"` becomes `"Tidal Glass.*"`, because on iOS the cell is named "Tidal Glass, card". | `01` |
| Does Roborazzi record a picture there, and compare it? | **Yes,** with Roborazzi 1.84.0 and `roborazzi-compose-ios`. `recordRoborazziIosSimulatorArm64` draws `MusicCard03` with its glass panel: 720 x 1480, 79,099 bytes, 2 min 10 s with the link. The second run, `verifyRoborazziIosSimulatorArm64`, passes in 10 s. A changed title fails it | `02` |
| Does Android stay whole? | The six moved modules: 410 tests, the same number as today, and 105 baselines byte-equal. The Android-only modules against them: 471 tests, 148 pictures unchanged. One command, `./gradlew verifyRoborazziDebug lint`, passes for all. The release build with R8 works. The release app resolves 258 libraries in place of 245: 13 new, none gone, no version changed | `03`, `16`, `18` |
| Do the versions fit? | Compose Multiplatform 1.13.0 with Kotlin 2.4.21 and AGP 9.5.3. Navigation 3, lifecycle, Koin, Haze, the Expressive parts of Material and `graphics-shapes` compile for both iOS targets. The framework links for the iPhone and the simulator | `12`, `17` |
| The other criteria, tried once | `slider.yaml` and `blur.yaml` pass (blur 24 and blur 0 differ). Copy puts the prompt on the iOS clipboard. Shuffle keeps four locked colors. After `xcrun simctl keychain <simulator> reset` the error screen shows, no file changes, and "Start fresh" leads to Feed | `05` to `10` |
| A swipe from the left edge | **Not shown.** In Detail the back recognizer of Compose is on. Maestro can't make an edge swipe: 5 tries arrived as plain touches | `04` |

What the probe found, and the plan now knows:

- **`graphics-shapes`:** without the hold a shared module resolves 1.1.0 and 2 pictures of the design system change. A constraint on `androidMainImplementation` with the `strictly 1.0.1` of the catalog keeps all pictures.
- **Compose resources** refuse `@android:color/white` in an icon (`#FFFFFFFF` works, same picture). They do not unescape `%%` and `\'`: 18 Detail tests failed until the texts were `%1$d%` and `Couldn't save`. `Font()` is a composable, so the typography becomes a function.
- **Android-only calls in `commonMain`** compile for Android and fail for iOS. `compileCommonMainKotlinMetadata` finds them: 14 errors in Detail, none in the other five modules.
- **`CADisableMinimumFrameDurationOnPhone`:** without it the app stops at its start. `INFOPLIST_KEY_…` in the project file is ignored. A file `iosApp/Info.plist` with this one key, and `INFOPLIST_FILE = Info.plist;`, work.
- **Maestro on iOS:** a toggle has no `checked`, its state is a text ("Locked", "Not saved"). An open dialog hides the screen behind it. The iPhone shows four rows of a panel, and "Corner radius" is under the Shuffle button, so `shuffle.yaml` and `slider-ends.yaml` need own iOS steps.
- **`:shared` with an Android target:** `:app` used its `MainViewModel` and error screen, 65 app tests passed. `FeedViewModelTest` (7) and `MainViewModelTest` (27) pass from `commonTest` on both platforms. The test binary of `:shared` links without the engine and SQLCipher.
- OSV: 17 answers about new libraries, no finding. The list of what was asked was not saved, so step 2 asks again and saves the questions too.

## Approach

1. New convention plugins make a module a shared Compose module. The six modules move one by one, smallest first. Each move is `git mv` plus the few changes that iOS needs, so the Android pictures stay byte-equal.
2. Texts, icons and the font go to Compose resources. What differs by platform is an `expect` function with two small `actual` files.
3. `:shared` gets an Android target and holds what both apps start with: `MainViewModel`, the start screens, the error screen and the list of Koin modules. The iOS shell, one back stack with Feed and Detail, is in its `iosMain`. The bar, panes and sheets stay in `:app` until part 6.
4. iOS pictures are own small tests in `src/iosTest` with the names of the Android pictures. The flows get selectors that fit both platforms, and iOS steps where needed.

## Criteria

- AC-14 Given Feed, when the user opens a design and moves a slider, then the design and the prompt change. The back button and a swipe from the left edge both lead back to Feed.
- AC-15 Given a template with glass panels, when one picture with blur and one without are taken on the simulator, then the blur is seen.
- AC-16 Given Detail, when a drag starts on the end of a slider at the edge of the screen, then the slider moves and the app stays in Detail.
- AC-17 Given Detail, when the user taps the copy button, then the prompt is on the clipboard of iOS.
- AC-20 Given Detail with locked colors, when the user taps Shuffle, then the colors stay and the prompt changes. With everything locked the app says "Everything is locked".
- AC-26 Given the passphrase of the database, when the container, the log and the Keychain are read, then it is only in the Keychain, as an item that stays on this device. Given the item is deleted, then the app shows the error screen and deletes nothing before "Start fresh".

Shown for this part, completed later:

- AC-10 Given the tests of the domain modules and of the ViewModels, when `./gradlew check` runs on the Mac, then they run on the computer and on the iOS simulator, and pass on both.
- AC-33 Given each of the 253 Android pictures, when the iOS screenshot tests run, then a picture of the same name is drawn on the iOS simulator and matches its own baseline. Each new picture is looked at once. A picture of something that iOS does not have, such as "Dynamic", is named in the test report.
- AC-34 Given each of the thirteen flows, when its iOS run starts on a simulator, then it passes with the same checks. Where a step is for Android only, such as the Back key or `adb`, the flow has a step for iOS.

## Architecture

```mermaid
flowchart TD
    swift["iosApp: MotifApp.swift (changed)"] --> start
    app[":app (changed: uses :shared)"] --> main
    subgraph shared[":shared (changed: Android + iOS)"]
        start["iosMain: startMotif(), MainViewController() (new)"]
        main["commonMain: MainViewModel, DatabaseErrorScreen, sharedModules (moved from :app)"]
    end
    start --> main
    start --> feed[":feature:feed:impl (now shared)"]
    start --> detail[":feature:detail:impl (now shared)"]
    feed --> ui[":core:ui (now shared)"]
    detail --> ui
    ui --> render[":core:render (now shared)"]
    render --> ds[":core:designsystem (now shared, Compose resources)"]
    feed --> nav[":core:navigation (now shared)"]
    main --> data[":data:* and :domain:* (unchanged)"]
    plugins["build-logic: motif.shared.compose, motif.shared.feature (new)"] -.-> ds
```

## Main flow

```mermaid
sequenceDiagram
    participant S as MotifApp.swift
    participant K as startMotif()
    participant C as MainViewController()
    participant V as MainViewModel
    participant D as DesignStorage
    S->>K: init, once
    K->>K: startKoin, allowOverride(false), no logger
    S->>C: the root view
    C->>V: koinViewModel()
    V->>D: open()
    alt Ready
        V-->>C: FEED or CHOOSE_MODEL
        C->>C: NavDisplay: Feed, then Detail
    else Unreadable
        V-->>C: DATABASE_ERROR
        C->>C: DatabaseErrorScreen
        C->>V: onStartFresh(), after the question
        V->>D: startFresh()
        V-->>C: FEED
    end
    V->>V: resumeDownloads()
    C->>V: ON_STOP: onAppWentToBackground()
```

## Data and API

Version catalog, new: `composeMultiplatform = "1.13.0"` (the plugin `org.jetbrains.compose`, and `org.jetbrains.compose.runtime:runtime`, `.foundation:foundation`, `.ui:ui`, `.material3:material3`, `.components:components-resources`, `.ui:ui-test`, `.ui:ui-tooling-preview`), `org.jetbrains.androidx.navigation3:navigation3-ui` 1.2.0, `org.jetbrains.androidx.lifecycle:lifecycle-runtime-compose`, `-viewmodel-compose` and `-viewmodel-navigation3` 2.11.0, `org.jetbrains.compose.material3.adaptive:adaptive` 1.3.0, `androidx.navigationevent:navigationevent-compose` 1.1.1 (on Android already there through Navigation 3), `io.github.takahirom.roborazzi:roborazzi-compose-ios`. Changed: `roborazzi` 1.82.0 to 1.84.0.

`motif.shared.compose`: applies `motif.shared.library`, the Compose compiler, `org.jetbrains.compose`, Roborazzi and `com.android.lint`. It sets `kotlin { android { androidResources { enable = true } } }`, `compose.resources { packageOfResClass = motifNamespace() }`, `roborazzi { outputDir = src/screenshots; separateOutputDirs = true }`, the Compose BOM on `androidMain`, the hold of `graphics-shapes`, and the tasks `recordRoborazziDebug` and `verifyRoborazziDebug`, which depend on `…RoborazziAndroidHostTest`. `motif.shared.feature` applies it and adds what `motif.feature.impl` adds. The files that worked are in `evidence/part-5/gate-g4/probe-code/`.

Folders of a shared Compose module: `src/commonMain/kotlin`, `src/commonMain/composeResources/{values,drawable,font}`, `src/androidMain`, `src/iosMain`, `src/commonTest`, `src/androidHostTest`, `src/iosTest`. Baselines: `src/screenshots/androidHostTest/` and `src/screenshots/iosSimulatorArm64/`.

```kotlin
// :core:designsystem
object MotifIcons { val Back: DrawableResource = Res.drawable.ic_back … }
@Composable internal fun motifTypography(): Typography
@Composable internal expect fun dynamicColorScheme(darkTheme: Boolean): ColorScheme

// :feature:detail:impl
@Composable internal expect fun isKeyboardOpen(): Boolean
internal expect fun plainTextClip(label: String, text: String): ClipEntry
internal expect fun Modifier.withoutSystemGestures(area: (LayoutCoordinates) -> Rect): Modifier

// :shared, commonMain
class MainViewModel(…) : ViewModel()            // as today, public
@Composable fun DatabaseErrorScreen(hasTryAgainFailed: Boolean, onTryAgain: () -> Unit, onStartFresh: () -> Unit, …)
val sharedModules: List<Module>                 // SharedModules.kt

// :shared, iosMain
fun startMotif()                                // MotifApplication.ios.kt
fun MainViewController(): UIViewController      // MainViewController.ios.kt

// src/iosTest of each module with pictures: IosPicture.ios.kt
internal fun iosPicture(name: String, widthDp: Int, heightDp: Int, density: Float, fontScale: Float = 1f, content: @Composable () -> Unit)
```

`actual` on iOS: `dynamicColorScheme` gives the default theme. `isKeyboardOpen` is `WindowInsets.ime.getBottom(LocalDensity.current) > 0`. `plainTextClip` is `ClipEntry.withPlainText(text)`. `withoutSystemGestures` returns `this`, because Compose for iOS has no such area. The Android ones hold today's calls.

## Behavior

- **Android:** no screen, text, picture or saved state changes. `rememberNavBackStack` on Android stays as it is.
- **Koin on iOS** starts once, from `init` of the Swift app, with `allowOverride(false)` and no logger. `sharedModules` holds `MainViewModel`, the three data modules, the two domain modules, and the Feed and Detail modules. `motifModules` of `:app` is `sharedModules` plus the three Android-only feature modules.
- **Nav keys on iOS** are saved through a `SavedStateConfiguration` that lists `FeedNavKey` and `DetailNavKey`, because iOS has no reflection. A key holds ids only, as today. The app takes no start address: no URL type, no `onOpenURL`.
- **Start screen on iOS:** `DATABASE_ERROR` shows the error screen. `CHOOSE_MODEL` shows Feed until part 7 brings the screen.
- **No destination yet:** Settings and "Add to collection" have no entry on iOS before parts 6 and 7. The iOS shell has a fallback entry with one line, "Not on iOS yet", so a tap does not stop the app. The test screen is hidden with `showModelBenchmark = false`.
- **Back on iOS:** the back button, and the swipe from the left edge that Compose installs while a back handler is on. Detail uses `NavigationBackHandler` of `navigationevent-compose` in place of `BackHandler` of `activity-compose`, on both platforms.
- **Mode:** the iOS shell gives `ThemeMode` to `MotifTheme` and sets `overrideUserInterfaceStyle` of its view controller. "Dynamic" on iOS draws the default theme. Part 7 takes it out of the list.
- **Model:** `LifecycleEventEffect(ON_STOP)` calls `onAppWentToBackground()`. `resumeDownloads()` runs in `init` of `MainViewModel`, as today.
- **"Start fresh"** runs only from the error screen (`canRequestStorage()`), where the database is not open.
- **iOS pictures** are drawn by Skia in the test binary, at the size, density and font scale of their Android twin. They need not look like the Android ones to the pixel.

## Steps

Stacked pull requests: the base of each is the branch below it. After each one `./gradlew check` and `./gradlew verifyRoborazziDebug` pass. Rules for every move:

- `git mv` for each file. A moved picture is a 100% rename in `git diff --stat -M`. Add no `.png` that the step does not name: Gradle can put old pictures back into `src/test/screenshots`.
- The module goes into the lists of `SharedCodeRulesTest`. Every rule that names one of its paths gets the new path and still fails on its planted fault.
- The step changes the rows of `docs/project-overview.md` and `.claude/rules/conventions.md` that it makes wrong.
- `compileCommonMainKotlinMetadata` of the module passes: it finds Android-only calls that the Android compile hides.

### Pull request 5a: `milestone-5/5a-plan`

- [x] 1. This plan.

### Pull request 5b: `milestone-5/5b-shared-compose-plugin` (about 250 lines, 6 moved files)

- [x] 2. Catalog entries of "Data and API", Roborazzi 1.84.0, and the plugin `motif.shared.compose`. Ask osv.dev about each new library and about what `:shared` resolves for iOS, and save the questions and the answers as evidence.
      Files: `gradle/libs.versions.toml`, `build-logic/convention/build.gradle.kts`, `build-logic/convention/src/main/kotlin/motif.shared.compose.gradle.kts` (new)
      Check: `./gradlew verifyRoborazziDebug` passes with 1.84.0, no picture changes
- [x] 3. `:core:navigation` becomes the first shared Compose module: 2 files to `commonMain`, its tests to `androidHostTest`. `SharedCodeRulesTest` knows the two new plugins and the module, and allows only Compose in iOS code of a presentation module.
      Files: `core/navigation/**`, `architecture-tests/…/SharedCodeRulesTest.kt`
      Check: `./gradlew :core:navigation:testAndroidHostTest :core:navigation:compileCommonMainKotlinMetadata :core:navigation:compileKotlinIosArm64`, 21 tests

### Pull request 5c: `milestone-5/5c-designsystem-shared` (about 400 lines, 60 moved files)

- [x] 4. `:core:designsystem` moves. Icons, font and its text go to `composeResources`, the 20 icons with `#FFFFFFFF`. `MotifIcons` holds `DrawableResource`. `motifTypography()` and the two font functions are composables. `dynamicColorScheme` is `expect`. `Math.toDegrees` becomes Kotlin math. The 12 pictures move to `src/screenshots/androidHostTest/`.
      Files: `core/designsystem/**`, `ExperimentalRulesTest.kt`, `TypographyRulesTest.kt`, `GlassRulesTest.kt`
      Check: `./gradlew :core:designsystem:verifyRoborazziDebug :core:designsystem:compileCommonMainKotlinMetadata :core:designsystem:compileKotlinIosArm64`, 41 tests, 12 pictures renamed and none changed
- [x] 5. The Android-only users take the new icon type: `painterResource` of Compose resources and `DrawableResource` in place of `@DrawableRes Int` (about 12 places in Library, Settings, the test screen and `:app`). `motif.android.compose` adds `components-resources`.
      Files: `build-logic/…/motif.android.compose.gradle.kts`, the files that `grep -rln 'MotifIcons\|DrawableRes' feature/*/impl/src/main app/src/main` names
      Check: `./gradlew check verifyRoborazziDebug`, 253 pictures unchanged

### Pull request 5d: `milestone-5/5d-render-and-ui-shared` (about 300 lines, 80 moved files)

- [x] 6. `:core:render` moves, with `ui-tooling-preview` of JetBrains for its previews. Its tests read `src/commonMain/kotlin` and write to the new folder. 18 pictures move.
      Files: `core/render/**`, `RenderRulesTest.kt`
      Check: as step 4 for the module, 51 tests
- [x] 7. `:core:ui` moves. Its 20 texts and one plural go to Compose resources (`stringResource`, `pluralStringResource`). `@StringRes Int` becomes `StringResource`. 4 pictures move.
      Files: `core/ui/**`
      Check: as step 4 for the module, 38 tests

### Pull request 5e: `milestone-5/5e-feed-shared` (about 300 lines, 40 moved files)

- [x] 8. The plugin `motif.shared.feature`, and `:feature:feed:impl` moves with its 4 texts and 22 pictures. `FeedViewModelTest` goes to `commonTest`: `kotlin.test.Test`, and `Dispatchers.setMain` in `@BeforeTest` in place of `MainDispatcherRule`.
      Files: `build-logic/…/motif.shared.feature.gradle.kts` (new), `feature/feed/impl/**`, `DefinitionRulesTest.kt`, `InjectionRulesTest.kt`
      Check: `./gradlew :feature:feed:impl:verifyRoborazziDebug :feature:feed:impl:iosSimulatorArm64Test :feature:feed:impl:compileCommonMainKotlinMetadata`, 47 tests on the computer, 7 on the simulator (T-1)

### Pull request 5f: `milestone-5/5f-detail-shared` (about 500 lines, 90 moved files)

- [x] 9. `:feature:detail:impl` moves with its 59 texts and 49 pictures. Two texts change their escapes: `detail_unit_percent` is `%1$d%`, `detail_could_not_save` is `Couldn't save`. The three `expect` functions of "Data and API", `NavigationBackHandler`, and the hex text with `toString(16).uppercase().padStart(6, '0')`. `TokenLabels` holds `StringResource`. `DetailScreenTest` reads a text with `getString` of Compose resources.
      Files: `feature/detail/impl/**`, `PaneRulesTest.kt`, `DetailRulesTest.kt`
      Check: `./gradlew :feature:detail:impl:verifyRoborazziDebug :feature:detail:impl:compileCommonMainKotlinMetadata :feature:detail:impl:compileKotlinIosArm64`, 212 tests, 49 pictures renamed and none changed
- [x] 10. `DetailViewModelTest` goes to `commonTest`, as step 8. Its 9 names with a comma get a name without one.
      Check: `./gradlew :feature:detail:impl:testAndroidHostTest :feature:detail:impl:iosSimulatorArm64Test`, 40 tests on each (T-1)
- [x] 11. Run `slider-ends.yaml` and `slider.yaml` once on the `Pixel_10_Pro_XL` emulator, because rows of Detail moved.

### Pull request 5g: `milestone-5/5g-shared-start` (about 350 lines, 12 moved files)

- [x] 12. `:shared` applies `motif.shared.compose` and keeps its framework and its two embed tasks. `MainViewModel`, `MainUiState`, `StartScreen` and `DatabaseErrorScreen` move from `:app` to its `commonMain`, with the 8 texts of the error screen (`can't` without the backslash), their three test classes and `SilentDesignStorage`. `MainViewModelTest` goes to `commonTest`. The 4 pictures of the error screen move and get the new package in their name. `:app` depends on `:shared` and imports the four from there.
      Files: `shared/build.gradle.kts`, `app/build.gradle.kts`, `MainActivity.kt`, `MotifApp.kt`, `MotifModules.kt`, `shared/src/commonMain/**`, `shared/src/commonTest/**`, `shared/src/androidHostTest/**`, `shared/src/screenshots/androidHostTest/` (4 renamed), `app/src/main/kotlin/dev/taiphuong/motif/` (4 files leave), `app/src/main/res/values/strings.xml`
      Check: `./gradlew :shared:testAndroidHostTest :shared:iosSimulatorArm64Test`, 27 tests of `MainViewModelTest` on each (T-1, T-13)
- [x] 13. `SharedModules.kt` gets `sharedModules` in `commonMain`. `MotifModules.kt` of `:app` builds `motifModules` from it. The rules know that `:shared` serves both platforms, and that a Koin module file of `:shared` defines `MainViewModel`. The temporary Koin of iOS stays for this one pull request.
      Files: `shared/src/commonMain/…/SharedModules.kt`, the old iOS file of the temporary Koin under a name that the rules allow, `app/…/MotifModules.kt`, `DefinitionRulesTest.kt`, `InjectionRulesTest.kt`, `LayerRulesTest.kt`, `SharedCodeRulesTest.kt`
      Check: `./gradlew check verifyRoborazziDebug assembleRelease`, `MotifGraphTest` passes, the tests of `:app` and `:shared` together are the 106 of today

### Pull request 5h: `milestone-5/5h-ios-shell` (about 350 lines, and the project file)

- [x] 14. `startMotif()` and `MainViewController()` as in "Behavior". The temporary Koin and `SharedCodeProof.kt` go, with the start text and its number of designs. The Swift app calls `startMotif()` in `init` and shows the view controller with `.ignoresSafeArea()`.
      Files: `shared/src/iosMain/…/MotifApplication.ios.kt` (new), `MainViewController.ios.kt` (new), `SharedCodeProof.kt` and the old Koin file (deleted), `shared/src/commonMain/composeResources/values/strings.xml`, `iosApp/iosApp/MotifApp.swift`
      Check: `./gradlew :shared:linkDebugFrameworkIosSimulatorArm64 :shared:linkDebugFrameworkIosArm64`
- [x] 15. `iosApp/Info.plist` with the one key, and `INFOPLIST_FILE = Info.plist;` in both configurations. `IosProjectRulesTest` reads the file: only this key, no URL type, and no `onOpenURL` in Swift. `InjectionRulesTest` allows the two new files, `DefinitionRulesTest` reads the Koin start of iOS, and the log rule of `DatabaseRulesTest` still reads `:shared`.
      Files: `iosApp/Info.plist` (new), `iosApp/iosApp.xcodeproj/project.pbxproj`, `IosProjectRulesTest.kt`, `InjectionRulesTest.kt`, `DefinitionRulesTest.kt`, `NavigationRulesTest.kt`
      Check: `./gradlew :architecture-tests:test`, and `scripts/run_ios.sh`: Feed with 10 designs, a tap opens Detail (one screenshot as evidence)
- [x] 16. A test in `shared/src/iosTest` saves and reads each nav key through the list of the shell (T-14). Look up the functions of `androidx.savedstate.serialization` in the sources before use.
- [x] 17. The swipe is tried here, before any picture or flow is built on Detail: a swipe from the left edge in Detail leads to Feed (T-7), and a drag that starts on the thumb of "Corner radius" at 0 moves the slider (T-9). Maestro can't do either: see "Decisions to check", point 1. If the swipe takes the drag, stop and tell the developer (point 2).

### Pull request 5i: `milestone-5/5i-ios-pictures-core` (about 450 lines, 34 pictures)

- [x] 18. `IosPicture.ios.kt` in `src/iosTest` of the design system: `runSkikoComposeUiTest(size, density)` of `androidx.compose.ui.test.v2`, `setContent`, `waitForIdle()`, `onRoot().captureRoboImage(this, "$name.png")`. What an Android test and its twin both draw goes to `commonTest` as a composable. iOS twins of the 12 pictures, with the full Android file names. `PictureRulesTest`: every file in `src/screenshots/androidHostTest/` has one of the same name in `src/screenshots/iosSimulatorArm64/`, except a list in the test with a reason for each name.
      Files: `core/designsystem/src/iosTest/**`, `core/designsystem/src/commonTest/**`, `architecture-tests/…/PictureRulesTest.kt` (new)
      Check: `./gradlew :core:designsystem:recordRoborazziIosSimulatorArm64`, then in its own call `verifyRoborazziIosSimulatorArm64`. Look at each picture once (T-4, T-5)
- [x] 19. The same for `:core:render` (18) and `:core:ui` (4), each with its own `IosPicture.ios.kt`.

### Pull request 5j: `milestone-5/5j-ios-pictures-features` (about 600 lines, up to 75 pictures)

- [x] 20. The twins of Feed (22), Detail (49) and the error screen (4). A picture that iOS can't draw, such as one that needs the Android keyboard insets, goes into the list of `PictureRulesTest` and into the test report.
      Check: as step 18, and `./gradlew check`

### Pull request 5k: `milestone-5/5k-ios-flows` (about 250 lines)

- [x] 21. The five flows pass on both platforms. Selectors that fit both (`"Tidal Glass.*"`). Where they can't, `runFlow` with `when: platform: iOS` or `Android`: the state of a lock (`checked: true` on Android, `text: "Locked"` with `rightOf` on iOS), the positions of `slider-ends.yaml`, and the scroll to the four colors in `shuffle.yaml`.
      Files: `.maestro/smoke.yaml`, `slider.yaml`, `slider-ends.yaml`, `blur.yaml`, `shuffle.yaml`, `.maestro/shared/lock-panel.yaml`, `.claude/rules/flows.md`
      Check: each flow once on the iPhone 18 Pro simulator (`maestro --device <simulator> test …`) and once on the `Pixel_10_Pro_XL` emulator, one after the other (T-6, T-8, T-9, T-11)
- [x] 22. `scripts/ios_error_screen.sh` makes a simulator of its own, installs and starts the app, stops it, runs `xcrun simctl keychain <simulator> reset`, writes the SHA-256 sums of the files in the container, runs `.maestro/database-error-ios.yaml` (error screen, "Try again", sums unchanged, "Start fresh", Feed, restart, Feed) and deletes the simulator. It refuses a simulator that it did not make.
      Files: `scripts/ios_error_screen.sh` (new), `.maestro/database-error-ios.yaml` (new), `.claude/rules/flows.md`
      Check: one run (T-12)
- [x] 23. On the simulator, once: tap Copy, then `xcrun simctl pbpaste <simulator>` holds the prompt (T-10).

### Pull request 5l: `milestone-5/5l-docs` (about 200 lines)

- [x] 24. `./gradlew spotlessApply`. The docs: the module map and known gaps in `docs/project-overview.md`, the commands, the table of modules, the folders, the texts and the screenshot lines of `conventions.md`, `docs/motif.md`. The final numbers go in before the tester starts.
      Check: `./gradlew check`, `verifyRoborazziDebug`, `verifyRoborazziIosSimulatorArm64`, `assembleRelease` and the Python tests on the last commit, their outputs saved in `evidence/part-5/`

### Pull request 5m: `milestone-5/5m-part-5-reports`

- [x] 25. The security report, then the test report, the status in `parts.md` and the ticks of this plan.

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-10 | unit, both | The tests of the three ViewModels run from `commonTest` and pass on the computer and on the simulator: 7, 40 and 27 | `FeedViewModelTest`, `DetailViewModelTest`, `MainViewModelTest` |
| T-2 | Android whole | picture | `./gradlew verifyRoborazziDebug` passes, and `git diff --stat -M main` shows every Android picture as unchanged or as a 100% rename: 253 | all `*ScreenshotTest` |
| T-3 | Android whole | unit | Each moved module runs the number of tests it has today: 41, 21, 51, 38, 47, 212, and `:app` with `:shared` 106 | the result files |
| T-4 | AC-33 | architecture | An Android baseline of a shared module without an iOS file of the same name fails, unless the list names it. A planted missing file is found | `PictureRulesTest` |
| T-5 | AC-33 | picture | `verifyRoborazziIosSimulatorArm64` passes in a second run. Each new picture was looked at once | `src/iosTest/**` |
| T-6 | AC-14, AC-34 | e2e, both | `smoke.yaml`: Feed, Detail, Play, back button, Feed. `slider.yaml`: the dragged slider changes the prompt | `.maestro/` |
| T-7 | AC-14 | manual, iOS | In Detail a swipe from the left edge leads to Feed | step 17 |
| T-8 | AC-15, AC-34 | e2e, both | `blur.yaml`: the picture at blur 24 and the one at 0 are looked at, the blur is seen | `.maestro/blur.yaml` |
| T-9 | AC-16, AC-34 | e2e and manual | `slider-ends.yaml` on iOS: a drag from each end of "Corner radius" moves the value, also in landscape, and Detail stays. By hand: a drag that starts on the thumb at the left end moves the slider | `.maestro/slider-ends.yaml`, step 17 |
| T-10 | AC-17 | device, iOS | After a tap on Copy `xcrun simctl pbpaste` gives the prompt of "Tidal Glass" | step 23 |
| T-11 | AC-20, AC-34 | e2e, both | `shuffle.yaml`: the four locked colors stay, the prompt changes, then "Everything is locked" | `.maestro/shuffle.yaml` |
| T-12 | AC-26 | device, iOS | After the Keychain reset: the error screen, no sum of a file changes, also after "Try again". After "Start fresh": Feed with 10 designs, also after a restart | `scripts/ios_error_screen.sh` |
| T-13 | AC-26, part 3 | unit, both | An unreadable storage shows the error screen. "Start fresh" does nothing from another screen. `resumeDownloads()` runs at the start. The background call closes the model | `MainViewModelTest` |
| T-14 | saved state | unit, iOS | Each nav key of the iOS shell comes back equal through the saved state | `NavKeysTest` |
| T-15 | rules | architecture | The rules of steps 3, 13 and 15 fail on their planted faults | `:architecture-tests` |

## Points of earlier reports

| Point | Where |
|---|---|
| Koin starts once on iOS, `allowOverride(false)`, no logger (security 1 and 2, part 3) | Step 14 |
| The line `intent.replaceExtras` of `MainActivity` stays (security 1) | Step 13 touches the file and keeps it |
| No start address reaches a nav key (security 1 and 2) | Step 15 |
| Koin parameters only with a type of their own (security 1) | No new parameter. `DetailNavKey` stays the only one |
| Ask OSV when Compose Multiplatform comes in (security 2) | Step 2 |
| What iOS keeps of saved states and pictures of the app (security 2) | The security tester, list below |
| `DefinitionRulesTest` reads the new place of the Koin start, and the file name `MotifModules.kt` (test 1) | Steps 13 and 15. The file keeps its name |
| Compare pictures with `--rerun` (test 1) | The tester |
| `resumeDownloads()` at every opening, the model closes in the background (part 3) | `MainViewModel` is shared, steps 12 and 14, T-13 |
| The error screen offers "Start fresh" (security 4, note 4) | Step 12, T-12 |
| The database is closed before "Start fresh" (part 4) | No step: it runs only from the error screen. T-13 holds that |
| The flow of the error screen, not on a simulator of the developer (part 4) | Step 22 |
| A test binary that reaches `databaseModule` links SQLCipher (part 4) | No step: no iOS test names `sharedModules`. The probe linked the tests of `:shared` without it |
| The start text goes with the temporary Koin (part 4) | Step 14 |
| The log rule for `:shared` and Swift (security 4, note 2) | Step 15 keeps it |

## What the security tester looks at

- The new libraries for both platforms and the OSV answers. The 13 new entries of the Android release app.
- `Library/Saved Application State/` and `Library/SplashBoard/Snapshots/*.ktx` of the container, which the probe saw: what they hold of a prompt or a design.
- The clipboard: only the prompt, only after the tap.
- The log of the simulator during the flows: no prompt, no name of a design, no passphrase.
- `Info.plist` and the project file: one key, no URL type, no signing name.
- AC-26, first half: the passphrase is only in the Keychain. Part 4 showed it; the search in the container and the log is repeated here with the real screens.
- The error screen: nothing deleted before "Start fresh", and what it deletes.
- The rules of steps 3, 13 and 15 with own planted files.
- The Android release APK: same permissions, and the resources now under `assets/composeResources/`.

## Decisions to check

1. **The swipe from the left edge can't be tested by Maestro.** T-7 and the hand part of T-9 need the developer for two minutes in the Simulator window, or a tester with the iOS Simulator tool of the desktop app, which needs access from the developer. Recommended: the tool, with the hand as the way out.
2. **AC-16 on iOS has no free area.** Compose for iOS can't keep the back swipe away from a slider. The slider end is about 32 points from the edge, outside the usual edge area. If T-9 shows that the swipe takes the drag, the way out is more room at the start of the slider rows on iOS.
3. **The bar, panes, sheets and back stacks stay in `:app`** until part 6. `parts.md` puts "the navigation, the back stacks" into `:shared` now. Their code names the pane and sheet libraries, which part 6 moves. Part 5 shares the start: `MainViewModel`, the start screens, the Koin list.
4. **`:shared` gets an Android target and `:app` depends on it.** The table of modules says "for iOS only" today.
5. **The 4 pictures of the error screen get a new name,** because their test changes its package. Their bytes stay.
6. **Baselines move** to `src/screenshots/androidHostTest/` and `src/screenshots/iosSimulatorArm64/`. `./gradlew recordRoborazziDebug` and `verifyRoborazziDebug` keep working for all Android pictures.
7. **One `IosPicture.ios.kt` of about 8 lines in each module with pictures,** not a new test module. `:core:testing` can't hold it without bringing Compose into every test binary.
8. **"Not on iOS yet"** as a fallback screen for Settings and "Add to collection", in place of hiding the buttons with new parameters that part 6 and 7 would take out again.
9. **Lint** runs on the moved modules through `com.android.lint`, as on `:data:generation`. It no longer checks their texts and icons, which are not Android resources any more.
10. **Roborazzi 1.84.0** for Android too, one version for both platforms.

## Approved with the plan

The developer approved the plan with the decisions above on 28 December 2026: the part stays whole, the main session tries the edge swipe with the iOS Simulator tool, and everything in this list:

- New libraries: Compose Multiplatform 1.13.0 (the Gradle plugin, `runtime`, `foundation`, `ui`, `material3`, `components-resources`, `ui-test`, `ui-tooling-preview`), JetBrains Navigation 3 `navigation3-ui` 1.2.0, JetBrains lifecycle 2.11.0 (`lifecycle-runtime-compose`, `lifecycle-viewmodel-compose`, `lifecycle-viewmodel-navigation3`), JetBrains `material3.adaptive:adaptive` 1.3.0, `androidx.navigationevent:navigationevent-compose` 1.1.1 by name, `roborazzi-compose-ios` 1.84.0.
- Roborazzi 1.82.0 to 1.84.0.
- Build: two convention plugins, an Android target for `:shared`, the experimental `separateOutputDirs` of Roborazzi, the alias tasks.
- iOS project: `iosApp/Info.plist` and `INFOPLIST_FILE`.
- The Android release app: 13 more library entries, its texts, icons and font of six modules as files under `assets/composeResources/`.

## Risks

- **The part is big:** 13 pull requests, about 4,900 moved lines of code and 6,600 of tests, up to 109 new pictures. If it must be smaller, cut after 5h: Feed and Detail then run on the simulator. The iOS pictures and flows (5i to 5k) become a part of their own. Nothing in part 6 needs them first.
- **`check` gets slower:** each module with iOS tests links a test binary with Skia, about 2 minutes at the first run.
- **A blank picture once:** two pictures of the color themes were blank in the one run where other tests threw. Five later runs were clean. If it comes back, it is named in the report.
- **A rule that reads nothing:** a path in a rule that no longer exists passes silently. Each step checks its planted fault.
- **iOS pictures that can't be drawn:** large font and landscape are sizes and work. The keyboard pictures may need the list.
- **An iPhone was not tried.** Only the simulator, as in parts 2 to 4.

## Not verified

In the probe:

- The swipe from the left edge, and a real drag at the edge (points 1 and 2).
- Only 1 iOS picture was drawn. `iosPicture`, `PictureRulesTest` and a font scale on iOS were not tried.
- `overrideUserInterfaceStyle`, the nav key test, `slider-ends.yaml` with iOS positions, `shuffle.yaml` to its end and `scripts/ios_error_screen.sh` as a whole.
- `DetailViewModelTest` on the simulator. The other two ViewModel tests ran there.
- A release build of the iOS app, dark mode on the simulator, and a restart after iOS ended the app.

## Changes to the plan

- **5b, step 2:** the new Gradle plugin of Compose brings one more plugin into the build, `org.jetbrains.compose.hot-reload:hot-reload-gradle-plugin` 1.3.0. It is not in the app.
- **5b, step 2:** osv.dev was asked about 673 libraries, also those of the build tools and those that `:shared` resolves for iOS in the probe. No finding is about a new library. Six build tools that were there before (`guava`, `commons-lang3`, `jose4j`, `bcpkix-jdk18on`, `bcprov-jdk18on` and `jdom2`) have known flaws. None of these versions is in the app.
- **5b, step 3:** three files moved, not six. The Android release app has 8 of the 13 new entries now. The others come with the later moves.
- **5b, step 3:** `SharedCodeRulesTest` already accepts `motif.shared.feature`. The plugin itself comes with the first feature, in 5e.
- **5c, step 4:** `TypographyRulesTest.kt` and `GlassRulesTest.kt` did not change: they go by the package, not by the folder. Planted files in the shared folders still fail both. `SharedCodeRulesTest` got the module in its list.
- **5c, step 4:** `motifTypography()` remembers its text styles, so that a theme that is drawn again does not build them again.
- **5c, step 5:** Feed and Detail take the new `painterResource` too, because they use the icons before they become shared modules themselves.
- **5d, step 6:** `RenderRulesTest.kt` did not change, because it goes by the package. Planted files in the shared folders still fail its three rules. `SharedCodeRulesTest` got both modules in its list, and an example path in `NetworkRulesTest` follows the move.
- **5d, step 7:** `:core:ui` has 19 texts and one plural, not 20 and one.
- **5e, step 8:** `motif.shared.feature` gives its test libraries to `commonTest` only, because the Android tests of a shared module get them from there.
- **5e, step 8:** the example paths in `DatabaseRulesTest`, `NavigationRulesTest` and `PaneRulesTest` follow the move too, and `SharedCodeRulesTest` got the module in its list.
- **5e, step 8:** the test binary for iOS links faster than the 2 minutes in "Risks". The first link of Feed took 28 seconds together with what it compiles before. In a `./gradlew check --rerun-tasks` the link takes 9 seconds and the 7 tests 1 second.
- **5f, step 9:** `NavigationBackHandler` does not look at the lifecycle, as `BackHandler` does. An expanded design that is leaving the screen would take the next Back. So the handler is on only from `STARTED`. A new test in `DetailScreenTest` holds this: it passed with the old code, failed with the plain `NavigationBackHandler`, and passes now. So Detail has 213 tests on the computer, not 212.
- **5f, step 9:** `:feature:detail:impl` has 59 texts, before and after the move. The plan said 65, and 5l corrected it.
- **5f, step 9:** `DetailRulesTest.kt` did not change, because it goes by the package and the name of the class. Planted code in the shared folders still fails its rules. `SharedCodeRulesTest` got the module in its list.
- **5f, step 9:** the Android release app has three more library entries, `adaptive`, `adaptive-android` and `window-core` of JetBrains. With them all 13 new entries are there, the same list as in the probe.
- **5f, step 11:** both flows passed at the first run on `Pixel_10_Pro_XL` with the debug build. The heights in `slider-ends.yaml` did not change.
- **5g, step 12:** `SilentDesignStorage` is in `:core:testing`, not in `:shared`, because tests of both `:app` and `:shared` use it. It is there once instead of twice.
- **5g, step 12:** `:app` no longer names the three data modules, and it names `:domain:design` and `:domain:generation` for its tests only. They come with `:shared`.
- **5g, step 12:** `:shared:compileCommonMainKotlinMetadata` can't run, because it needs the one of `:data:generation`, which fails since part 4 (see "Known gaps" of the overview). The compile for the iPhone checks the common code of `:shared`.
- **5g, step 13:** the temporary Koin is in `TemporaryModules.ios.kt`. `SharedCodeProof.kt` is `SharedCodeProof.ios.kt` now, as the rules want it, so the Swift app calls `SharedCodeProof_iosKt`. Both go in 5h.
- **5g, step 13:** `LayerRulesTest` has a new rule: only `:app` imports from `:shared`. Without it a feature could reach the data modules through `:shared`. `InjectionRulesTest` needed new cases only.
- **5h, step 14:** `mainViewController()` starts with a small letter, because ktlint asks for it. The shell is in a file of its own, `MotifIosApp.ios.kt`, so that only the two files of the start name Koin.
- **5h, step 14:** the fallback screen has a back button above its line. Without it only the swipe would lead back, and that is not proven before step 17.
- **5h, step 14:** the list of nav keys has five keys, not two: also `SettingsNavKey` and `AddToCollectionNavKey`, which the fallback screen shows, and `BenchmarkNavKey`, which Feed names. Compose for iOS saves the back stack when the view leaves the window, and a key that is not in the list throws then. `NavigationRulesTest` has a new rule for it: each nav key that a shared screen names is in the list.
- **5h, step 15:** `SharedCodeRulesTest` changed too: only `MainViewController.ios.kt` may name `platform.UIKit`, and nothing else of iOS. `DatabaseRulesTest` did not change. Planted log lines in Kotlin and Swift still fail it.
- **5h, step 15:** `overrideUserInterfaceStyle` works, tried with a planted choice of dark mode on a light phone: the screen and the icons of the status bar change. The user can't choose a mode on iOS before part 7.
- **5h, step 17:** both work on the iPhone 18 Pro simulator, tried with the iOS Simulator tool. The swipe from the left edge leads to Feed, also at the height of a slider. A drag from the thumb of "Corner radius" at 0, and one from the first point of the slider's touch area (23 points from the edge), move the value from 0 to 19 dp and Detail stays. No more room at the start of the sliders is needed.
- **5i, step 18:** the first iOS pictures showed the app font 7% wider than on Android, also in the running app. iOS picks the optical size of a variable font by itself. `Type.kt` now holds the `opsz` axis at 18, the default of the font. No Android picture changed. The iOS baselines were recorded after it.
- **5i, step 18:** `iosPicture` of the design system has one more parameter, `stoppedAtMillis`, for the sheet with the moving progress bars. Only the one of `:core:render` has `fontScale`, because only its pictures use it.
- **5i, step 18:** the reasons in `PictureRulesTest` name a picture or the start of a path, so Feed, Detail and `:shared` have one line each until 5j. A reason that is not needed any more fails, so 5j has to delete them.
- **5i, step 19:** the iOS pictures of the templates use the preview recipes, because a test on iOS does not read the manifests. `TemplateRulesTest` holds that both are equal.
- **5i, step 19:** Gradle gets 4 GB of memory in place of 2 (`gradle.properties`). The test binaries for iOS that hold Compose are linked side by side, and `./gradlew check` stopped with "GC overhead limit exceeded". Linking all of them again failed after 2 min 50 s with 2 GB and passed in 21 s with 4 GB.
- **5i, step 19:** `./gradlew check` runs the 34 new iOS tests but takes no picture and compares none, because Roborazzi is off without its own tasks. `./gradlew check --rerun-tasks` took 3 min 15 s. `./gradlew verifyRoborazziIosSimulatorArm64` for all modules took 1 min 35 s.
- **5j, step 20:** all 75 pictures can be drawn on iOS, also the open copy menu and the two with a keyboard, so `PictureRulesTest` has no reason left. The keyboard is an inset of 242 dp, given through `LocalPlatformWindowInsets`, an internal API of Compose. The real keyboard of iOS was not tried.
- **5j, step 20:** `iosPicture` of Feed and Detail has one more parameter, `beforePicture`, which scrolls, taps or types before the picture is taken.
- **5j, step 20:** the 75 pictures have 28.3 MB, and their Android twins about 20 MB. They are at full size, as the plan says.
- **5j, step 20:** `./gradlew verifyRoborazziIosSimulatorArm64` for all modules took 5 min 34 s, 1 min 35 s before. `./gradlew check --rerun-tasks` took 2 min 17 s on the final code.
- **5j, step 20:** the blank picture of "Risks" came back, in `databaseErrorLight` on Android. It is the known blank first frame. `DatabaseErrorScreenScreenshotTest` and `ColorThemeScreenshotTest` now draw a second frame, as the pictures of Feed do. In a trial 38 of 40 first frames were blank, and none of 40 second frames. No baseline changed.
- **5k, step 21:** the state of a lock is read on iOS from the button itself, not with `rightOf`, which would also accept the lock of another panel. `.maestro/shared/assert-locked.yaml` (new) does it for both platforms. An unlocked button fails it.
- **5k, step 21:** `shuffle.yaml` needs no iOS step for the four colors. On both platforms it checks "Background" first and scrolls to the other rows after that.
- **5k, step 21:** `blur.yaml` and `slider.yaml` scroll their slider above the Shuffle button on both platforms. On the iPhone "Blur" came into view with 5 points on the screen, and the first run of `blur.yaml` failed there: the drag did not reach the slider.
- **5k, step 21:** a swipe of Maestro takes no variable in its positions, so `slider-ends.yaml` has each drag from the end of a slider once for each platform. On iOS an additional scroll brings the sliders to the heights of the emulator. On both platforms Detail now opens before the turn to landscape, because in landscape the cells of Feed have no name on iOS before a scroll.
- **5k, step 21:** `smoke.yaml` looks for `"Paper Lantern.*"` in `assertNotVisible`. The short name never matches on iOS, so the check would have passed always.
- **5k, step 22:** two flows, `database-error-ios.yaml` and `start-fresh-ios.yaml`, because a flow can't compare the files between "Try again" and "Start fresh". `smoke.yaml` runs before the reset and shows that the app works with its key.
- **5k, step 22:** the script leaves the four files of `Library/Caches/dev.taiphuong.motif/com.apple.metal/` out of the comparison. iOS writes this cache when the app draws, and they changed in the first run. The other 15 files, the database among them, did not change.
- **5k, step 22:** the script takes no argument, so nobody can give it a simulator. It also refuses to start when a simulator with its name is there already.
- **5l, step 24:** only documents changed. `spotlessApply` changed nothing. The five runs belong to the first commit of 5l, `68acdc1a`, and the second one only writes down their numbers. `assembleRelease` had little to do, because no code changed since the build before it, so its APK was not built from scratch.
- **5m, step 25:** the security test found one more entry in the manifest of the Android release app that no document named: the provider `org.jetbrains.compose.resources.AndroidContextProvider`, which `components-resources` brings. No other app can open it, and it returns no data (note 1 of the security report).
