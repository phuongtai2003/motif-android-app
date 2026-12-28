# Milestone 5, part 7: Settings, the model screens and the test screen on iOS, plan

Status: Approved

Part 7 of `parts.md`. It completes AC-8, AC-9, AC-10, AC-11, AC-13, AC-21, AC-24, AC-28 and AC-31, and shows AC-33 and AC-34 for its pictures and flows. After it the iOS app holds everything of Milestone 4. The Android app keeps its behavior and its 253 pictures, of which 64 move and 58 of those get a new name.

## Probe: nothing stands in the way

Tried on 28 December 2026 in a copy of `main` and on one simulator made for the probe (iPhone 18 Pro, iOS 27.3), both deleted now. The outputs are in `evidence/part-7/probe/`, with a `README.md` that names each file. The folder is not in git, so the numbers that matter are here.

| Question | Answer | Evidence |
|---|---|---|
| Can `:feature:settings:impl` and `:feature:benchmark:impl` be shared modules? | **Yes,** with no new library. They compile for Android, the iPhone and the simulator. 184 and 35 tests on the computer, as today. 31 and 13 ViewModel tests also pass on the simulator. All 64 Android pictures are unchanged | `b-*.txt`, `diffs/2-…` |
| Can both apps have one list of entries? | **Yes.** `MotifApp.kt` moves to `:shared` and both apps call it. `MotifIosApp.ios.kt`, the text "Not on iOS yet" and `MotifModules.kt` go | `c-tests.txt` |
| The start on iOS (AC-13) | **Works.** "Choose your AI model" is first, with Gemma 4 E2B recommended. "Not now" leads to Feed | `shots/d1-first-s.png` |
| The five flows, unchanged, on iOS | Four pass: `choose-model` 34 s, `ai-models` 28 s, `model-benchmark` 52 s, `engine-reuse` 78 s. `appearance` fails at one kind of check and passes with an iOS form of it: a theme is `selected: true` there, not `checked: true` | `flows/` |
| One real `https` download (AC-28) | **Works.** Qwen3 0.6B, 343,490,560 bytes, equal to the known file. With another app in front it stood still for 35 s at 202,342,400 bytes. After `simctl terminate` at 207,056,896 bytes and a new start, the file went on from that byte and never got smaller. The card then said "In use" | `e-download-sizes.txt` |
| Pick and delete | **Work.** A second ready model says "Ready", a pick makes it "In use", "Delete" asks and removes the file | `flows/pick.txt` |
| The engine closes after 60 s (AC-31) | **Yes.** The last run ended at 20:57:32, "Model closed" at 20:58:33. The second run finds the model loaded | `e-engine-log.txt` |
| Does the screen stay on during a run? | **Yes.** iOS says `isIdleTimerDisabled` YES in the run and NO after it | `f-idle-timer.txt` |
| Time of the file check | **12 seconds** for 2.48 GB in a release build on the simulator. A debug test needed 49.5. The card says "Checking the file" | `g-*.txt` |
| The release app (AC-24) | Feed and Settings show no "Model benchmark". The code and the texts of the test screen are still in the app, as in the Android APK. The app has 101 MB, 46 of them the engine | `g-release-build.txt` |
| **Size of the engine cache** | **As large as the model file for the Qwen models:** 339 of 343 MB, 974 of 977 MB, 1,553 of 1,598 MB. For Gemma 4 E2B 788 of 2,482 MB. The space check keeps 500 MB | `k-cache-sizes.txt` |
| A graph test for iOS (AC-8) | **Works** with a test that builds all 53 definitions on the simulator. It fails when `ModelTransfer` has no definition. The test program must link the engine and SQLCipher | `h-graph*.txt` |
| The wider rules on today's code | All pass, each at the first try | `i-rules.txt` |
| Can iOS draw all 64 pictures? | Five were recorded, the hard kinds among them: a moving progress bar and the message of a failed save. They match in a second run. About 1.5 times the size of the Android ones, so **about 9 MB** for 64 | `j-*` |

What the probe found, and the plan now knows:

- **Compose resources know no `%1$.1f`.** Six texts have such a number. They take `%1$s`, and `withDecimals` writes the number. Android keeps the comma of its language.
- **`PictureRulesTest`** fails while the iOS twins are missing, so each move adds a reason and the pictures step deletes it.
- **`NavigationRulesTest`** asks for the nav keys of Settings in `NavKeys.ios.kt` as soon as the module has a `src/commonMain`.
- **Five test names have a comma.** The compiler for iOS refuses it.
- **A damaged model file** gives "status 3, INVALID_ARGUMENT: Invalid magic number or failed to read:" on the test screen. No path is in it. No other screen shows the raw reason.
- **`scripts/ios_error_screen.sh`** still passes, because its first flow answers "Choose a model".

## Approach

1. **Folders first, on the Android module,** in two commits, as library in part 6. The pictures then get their final names once.
2. Settings, then the test screen, become shared modules: `git mv`, Compose resources, ViewModel tests to `commonTest`.
3. `MotifApp.kt` moves to `:shared`. From here the iOS app has all screens.
4. Then the graph test, the rules, the space check, the pictures and the flows.

If the part must be smaller, cut after 7e: the iOS app is then complete, and tests, rules, pictures and flows become their own part.

## Criteria

- **AC-8** Given a class that Koin must build and that has no binding, when the tests run, then a test fails, for the Android graph and for the iOS graph.
- **AC-9** Given every module except `:app` and `:architecture-tests`, when it is built, then it compiles for Android, for the iPhone and for the iOS simulator. An architecture rule fails when a screen, a ViewModel, a use case or a domain model is outside the shared source set.
- **AC-10** Given the tests of the domain modules and of the ViewModels, when `./gradlew check` runs on the Mac, then they run on the computer and on the iOS simulator, and pass on both.
- **AC-11** Given the architecture rules of today, when the architecture tests run, then they read every source set. For iOS they also fail when a second file names the engine library or opens a connection, Swift files included.
- **AC-13** Given a new install, when the app starts, then "Choose a model" lists the five models, and "Not now" leads to Feed with the 10 sample designs and the bar with Feed and Library.
- **AC-21** Given Appearance, when the user looks at the two theme lists, then each has the four own themes and no "Dynamic". A picked theme and mode change the look at once, the icons of the status bar included, and are still picked after a restart.
- **AC-24** Given the debug build, when the user opens Feed, then the test screen can be reached. Given the release build, then it can't, as on Android.
- **AC-28** Given "AI models", when the user taps Download on the smallest model, then the file comes into the private folder of the app and the card says "In use", or "Ready" when another model is picked. Given the user leaves the app halfway and comes back, then the download goes on from the same byte. A file with a wrong SHA-256 is never "Ready".
- **AC-31** Given a loaded model, when 60 seconds pass without a request, then the engine closes. A second run before that finds the model loaded.
- **AC-33** (shown) Given each of the 253 Android pictures, when the iOS screenshot tests run, then a picture of the same name is drawn on the iOS simulator and matches its own baseline. Each new picture is looked at once. A picture of something that iOS does not have, such as "Dynamic", is named in the test report.
- **AC-34** (shown) Given each of the thirteen flows, when its iOS run starts on a simulator, then it passes with the same checks. Where a step is for Android only, such as the Back key or `adb`, the flow has a step for iOS.

## Architecture

The folders of `:feature:settings:impl`, below `…/feature/settings/impl/`. Each folder adds its name to the package. Classes keep their names. A test is in the folder of what it tests.

| Folder | Production files |
|---|---|
| (top) | `SettingsFeatureModule`. Tests: `ScreenReader`, `TouchTargets` |
| `home/` | `SettingsEntry`, `SettingsScreen` |
| `appearance/` | `AppearanceEntry`, `AppearanceScreen`, `AppearanceUiState`, `AppearanceViewModel`, `PreviewTile`, `ThemeList` |
| `aimodels/` | `AiModelsAction`, `AiModelsEntry`, `AiModelsScreen`, `AiModelsUiState`, `AiModelsViewModel`, `ModelButtons`, `ModelCard`, `ModelList`, `ModelProgress`, `ModelQuestions`, `ModelStates`, `ModelTexts`, `NotificationQuestion` |
| `choosemodel/` | `ChooseModelEntry`, `ChooseModelScreen`, `ChooseModelUiState`, `ChooseModelViewModel` |
| `components/` | `IconSticker`, `SaveFailureMessage`, `SettingsTopBar` |

29 production files and 26 test files. The 5 production files of `:feature:benchmark:impl` stay flat. Both `api` modules stay as they are.

What differs between the platforms:

| Part | Android | iOS |
|---|---|---|
| Question about notifications (`NotificationQuestion`) | As today | No question, the action goes on at once |
| Leaving the app in a run (`LeaveAppEffect`) | As today: a turn of the phone does not stop the run | `ON_STOP` stops the run |
| Screen stays on | Both: `Modifier.keepScreenOn()` of Compose, in place of the `View` | |
| Themes in Appearance (`offeredThemes`) | Five, with "Dynamic" | Four |
| Test screen | `FLAG_DEBUGGABLE`, as today | `Platform.isDebugBinary` |

## Data and API

```kotlin
// :core:designsystem
expect fun Double.withDecimals(count: Int): String
expect val hasDynamicColors: Boolean
val offeredThemes: List<ColorTheme>

// :feature:settings:impl, aimodels
@Composable internal expect fun withNotificationQuestion(onAction: (AiModelsAction) -> Unit): (AiModelsAction) -> Unit

// :feature:benchmark:impl
@Composable internal expect fun LeaveAppEffect(onLeave: () -> Unit)

// :shared, public now. MotifScreens becomes internal
@Composable fun MotifApp(
    appearance: Appearance, startScreen: StartScreen, hasTryAgainFailed: Boolean,
    showDeveloperTools: Boolean, onTryAgain: () -> Unit, onStartFresh: () -> Unit,
)

// :data:generation, step 13
internal class DownloadSpace(cacheBytes: (ModelInfo) -> Long = { 0 }, freeBytes: () -> Long)
```

- `withDecimals` on Android is `String.format(Locale.getDefault(), "%.${count}f", this)`. On iOS it is plain Kotlin with a dot, because a screen module may not name a library of iOS.
- The functions of `ModelTexts.kt` become composables that call `stringResource`.
- `NavKeys.ios.kt` gets `AiModelsNavKey`, `AppearanceNavKey` and `ChooseModelNavKey`: 11 keys.
- `SharedModules.kt` lists `settingsFeatureModule` and `benchmarkFeatureModule`.
- No table, no stored file and no format changes.

## Behavior

- **Android:** nothing changes for the user.
- **iOS, first start:** "Choose a model", then Feed. The gear opens Settings with Appearance and "AI models".
- **iOS, download:** only while the app is in front. It goes on from the saved byte when the app is in front again or starts again. No notification.
- **iOS, too little space** (decision 3): the card asks for the rest of the file, 500 MB, and room for the cache of the engine.
- **iOS, test screen:** in Feed of a debug build, as on Android.

## Steps

Stacked pull requests: the base of each is the branch below it. Rules for every move, as in part 6:

- `git mv` for each file. A moved picture is a 100% rename in `git diff --stat -M`. Add no `.png` that the step does not name: Gradle can put old pictures back.
- Every rule that names a moved path, also in a planted example, gets the new path and still fails on its planted fault.
- The step changes the lines of `docs/project-overview.md` and `conventions.md` that it makes wrong.
- The builder checks the modules that a pull request changed, each check once. The run of everything from scratch and of all flows is the tester's. Device time: at most 15 minutes for a pull request.

### Pull request 7a: `milestone-5/7a-plan`

- [x] 1. This plan. The new words of AC-28 and AC-24 in `requirements.md` (decisions 1 and 2).

### Pull request 7b: `milestone-5/7b-settings-folders` (2 commits, 55 moved files, 58 renamed pictures, about 160 changed lines)

- [x] 2. Commit 1: `git mv` the files into the folders of "Architecture". No line changes.
      Check: `git show --stat -M` shows renames and 0 lines
- [x] 3. Commit 2: package lines, 48 imports, the four imports of `MotifApp.kt`, the 58 pictures under their new names, the example paths in `conventions.md` (lines "Shared components" and "Unit") and `docs/project-overview.md` ("AI models").
      Check: `./gradlew :feature:settings:impl:verifyRoborazziDebug :app:compileDebugUnitTestKotlin :architecture-tests:test spotlessCheck`: 184 tests, 58 pictures unchanged (T-1, T-2)

### Pull request 7c: `milestone-5/7c-settings-shared` (about 400 lines, 110 moved files)

- [x] 4. The three nav keys in `NavKeys.ios.kt` and `NavKeysTest`. `withDecimals`, `hasDynamicColors` and `offeredThemes` in `:core:designsystem` (`Decimals*.kt`, `ColorSchemes*.kt`), with `DecimalsTest` in `commonTest`: 2.48 with 1 and 2 decimals, 0.05, 9.96 with 1 decimal, 0.
      Check: `./gradlew :core:designsystem:testAndroidHostTest :core:designsystem:iosSimulatorArm64Test :shared:iosSimulatorArm64Test` (T-6, T-7)
- [x] 5. `motif.shared.feature` for the module. Code to `src/commonMain/kotlin`, texts to `composeResources/values/strings.xml` (`\'` loses its backslash, `%1$.1f` becomes `%1$s`), `R` to `Res`, `NotificationQuestion` for each platform, `ThemeList` draws `offeredThemes`. The module goes into the lists of `SharedCodeRulesTest`.
      Check: `./gradlew :feature:settings:impl:compileAndroidMain :feature:settings:impl:compileKotlinIosArm64 :feature:settings:impl:compileCommonMainKotlinMetadata`
- [x] 6. Tests: the three ViewModel tests (31) to `commonTest`, with `kotlin.test`, `Dispatchers.setMain` and no comma in a name. The others to `androidHostTest` with `robolectric.properties`. `ModelTextsTest` reads its texts through a composable. The 58 pictures to `src/screenshots/androidHostTest/`. One reason in `PictureRulesTest`, until step 14.
      Check: `./gradlew :feature:settings:impl:verifyRoborazziDebug :feature:settings:impl:iosSimulatorArm64Test :architecture-tests:test`: 184 and 31 tests, no picture changes (T-1, T-2, T-3)

### Pull request 7d: `milestone-5/7d-benchmark-shared` (about 200 lines, 20 moved files)

- [x] 7. The same for `:feature:benchmark:impl`: `LeaveAppEffect` for each platform, `Modifier.keepScreenOn()`, `withDecimals` in the texts. `BenchmarkViewModelTest` (13) to `commonTest`, 6 pictures, one reason, until step 15.
      Check: `./gradlew :feature:benchmark:impl:verifyRoborazziDebug :feature:benchmark:impl:iosSimulatorArm64Test :feature:benchmark:impl:compileKotlinIosArm64 :architecture-tests:test`: 35 and 13 tests, no picture changes

### Pull request 7e: `milestone-5/7e-one-app` (about 250 lines)

- [x] 8. `MotifApp.kt` to `shared/src/commonMain/…/shared/`. `MainActivity` and `MainViewController.ios.kt` call it. iOS passes `showDeveloperTools = Platform.isDebugBinary`. Delete `MotifIosApp.ios.kt`, the text `not_on_ios_yet` and `MotifModules.kt`. `MotifApplication` and `MotifGraphTest` use `sharedModules`. `:app` drops the project dependencies it names no more (8 in the probe). Examples in `InjectionRulesTest` and `DefinitionRulesTest`.
      Check: `./gradlew :app:testDebugUnitTest :app:assembleDebug :shared:verifyRoborazziDebug :shared:iosSimulatorArm64Test :architecture-tests:test`: 10, 96 and 48 tests. Save the difference of `:app:dependencies --configuration releaseRuntimeClasspath`: no new entry
- [x] 9. Delete the convention plugins `motif.feature.impl` and `motif.android.library`, which no module uses now, and their names in `conventions.md`.
      Check: `./gradlew :app:assembleDebug`, then `scripts/run_ios.sh` and one look: "Choose a model", Settings, Appearance, "AI models", the test screen

### Pull request 7f: `milestone-5/7f-graph-and-rules` (about 350 lines)

- [x] 10. `IosGraphTest` in `shared/src/iosTest`. It opens a Koin of its own with `allowOverride(false)` and `sharedModules`, holds `Dispatchers.Main`, builds each definition of `koin.instanceRegistry` with the three nav keys as parameters, and closes it. A second test plants a class with a missing part. `shared/build.gradle.kts` links `CLiteRTLM` and `SQLCipher` into the test program of the simulator and lets it depend on the two fetch tasks.
      Check: `./gradlew :shared:iosSimulatorArm64Test`. Once with the line of `UrlSessionModelTransfer` taken out, with `--no-build-cache`: the test fails. Save the output (T-4)
- [x] 11. `SharedCodeRulesTest`: every module but `:app` and `:architecture-tests` applies a shared plugin, without a list of names. In a file for one platform no class is named `…ViewModel` and no function `…Screen`. `:core:testing` stays out of the rule for places, because its `MainDispatcherRule.kt` is for JUnit.
      Check: `./gradlew :architecture-tests:test --tests "*SharedCodeRulesTest*"`, each with a planted fault (T-5)
- [x] 12. Four rules, each with planted faults: (a) no production file has a log line, only the two `LiteRtModelEngine` files. (b) `LocalClipboard` only in `CopyButton.kt`, and no file names `getClipEntry`, `nativeClipboard`, `ClipboardManager`, `primaryClip` or `UIPasteboard`. (c) a nav key counts by its import and by its full name, a wildcard import of a feature `api` is a fault, and `shared/src/commonMain` is read too. (d) both files that start Koin have `allowOverride(false)` and no logger, and no production file calls `loadModules`, `loadKoinModules` or `declare`.
      Files: `DatabaseRulesTest`, `NavigationRulesTest`, `InjectionRulesTest`, one place for (b), `conventions.md`
      Check: `./gradlew :architecture-tests:test`

### Pull request 7g: `milestone-5/7g-space-for-the-cache` (about 60 lines)

- [x] 13. `DownloadSpace` also counts `cacheBytes(info)`. The iOS module passes the size of the file, Android nothing. Section 7.2 of `docs/motif.md` gets the four measured sizes.
      Files: `data/generation/…/DownloadSpace.kt`, `GenerationDataModule.ios.kt`, `DownloadSpaceTest.kt`, `docs/motif.md`
      Check: `./gradlew :data:generation:testAndroidHostTest :data:generation:iosSimulatorArm64Test` (T-8)

### Pull request 7h: `milestone-5/7h-ios-pictures` (about 600 lines, 64 pictures, about 9 MB)

- [x] 14. Settings: what an Android test and its twin both draw goes to `commonTest`. `IosPicture.ios.kt` in the form of `:core:designsystem`, with `stoppedAtMillis` and also `fontScale`. The pictures with a progress bar stop at 1,000 ms. 58 pictures with the names, sizes and densities of the Android tests. Delete the reason of step 6.
- [x] 15. The test screen: 6 pictures. Delete the reason of step 7.
      Check for both: `recordRoborazziIosSimulatorArm64` of the module, then in its own call `verifyRoborazziIosSimulatorArm64`, then `verifyRoborazziDebug` and `PictureRulesTest`. Each picture is looked at once beside its twin (T-9). Expected differences: no "Dynamic", and in the two `saveFailure` pictures no space for a navigation bar

### Pull request 7i: `milestone-5/7i-ios-flows` (about 120 lines)

- [x] 16. `appearance.yaml`: on iOS a theme is `selected: true`, and "Dynamic" is not visible. The step goes into a shared flow for both platforms. The other four flows change only their header.
      Check: on a new simulator, in this order and each once: `choose-model`, `ai-models`, `appearance`. Then the model file with `cp -c` into `Library/Application Support/models/` of the app (`xcrun simctl get_app_container <id> dev.taiphuong.motif data`), and `model-benchmark` and `engine-reuse`. `appearance.yaml` once on `Motif_No_Model` (T-10 to T-14). Delete the simulator after it: the model and its cache need 3.3 GB
- [x] 17. `.claude/rules/flows.md`: all thirteen flows run on both platforms, how the model file gets into a simulator, and that `choose-model.yaml` needs a new simulator.

### Pull request 7j: `milestone-5/7j-docs` (about 150 lines)

- [x] 18. `./gradlew spotlessApply`. The module table, graph and known gaps of `docs/project-overview.md`, the module lines, commands and rules of `conventions.md`, `docs/motif.md` (line "The app has no screen for it before part 7"). The final numbers go in before the tester starts.
      Check: `./gradlew spotlessCheck`. The full run from scratch is the tester's

### Pull request 7k: `milestone-5/7k-review-fixes` (about 150 lines without the review)

- [x] 19. The two problems of `review-part-7.md`, with the review. `withPhoneDigits` beside `withDecimals` writes the whole numbers in the texts of Settings and of the test screen, so Android shows one kind of digits again. The rule for ViewModels and screens in `SharedCodeRulesTest` also reads `app/src/main/`.
      Check: the tests of `:core:designsystem` on both platforms, the Android and iOS pictures of Settings and of the test screen, all architecture tests, `./gradlew spotlessCheck`

### Pull request 7l: `milestone-5/7l-part-7-reports`

- [ ] 20. The security report, then the test report, the status in `parts.md` and the ticks of this plan.

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | Android whole | unit | Each module runs the number of tests it has today: settings 184, benchmark 35, `:app` 10, `:shared` 96, architecture 148 and the new ones | the result files |
| T-2 | Android whole, AC-33 | picture | `verifyRoborazziDebug` passes, and `git diff --stat -M main` shows each of the 253 pictures as unchanged or as a 100% rename | all `*ScreenshotTest` |
| T-3 | AC-10 | unit, both | The ViewModel tests of Settings (31) and of the test screen (13) pass on the computer and on the simulator | the four `*ViewModelTest` |
| T-4 | AC-8 | unit, iOS | Every definition of the iOS graph can be built, and a planted missing part fails | `IosGraphTest` |
| T-5 | AC-9, AC-11 | architecture | The rules of steps 11 and 12 fail on their planted faults. No module but two is without a shared plugin | `:architecture-tests` |
| T-6 | saved state | unit, iOS | Each of the 11 nav keys comes back equal through the saved state | `NavKeysTest` |
| T-7 | texts | unit, both | A number has the asked decimals and is rounded | `DecimalsTest` |
| T-8 | decision 3 | unit, both | With a cache as large as the file, nothing is missing when both and 500 MB fit, and 1 byte is missing with one byte less. Without a cache as today | `DownloadSpaceTest` |
| T-9 | AC-33 | picture, iOS | `verifyRoborazziIosSimulatorArm64` passes in a second run for the 64 pictures, and `PictureRulesTest` has no reason left | `src/iosTest/**` |
| T-10 | AC-13, AC-34 | e2e, iOS | `choose-model.yaml` on a new simulator: five models, "Not now", Feed, also after a restart. `smoke.yaml` sees the sample designs and the bar | `.maestro/` |
| T-11 | AC-21, AC-34 | e2e, both | `appearance.yaml`: Dark and Blueberry stay after a restart. On iOS no "Dynamic". One look at the status bar in dark mode | `.maestro/appearance.yaml` |
| T-12 | AC-34 | e2e, iOS | `ai-models.yaml` | `.maestro/ai-models.yaml` |
| T-13 | AC-24, AC-34 | e2e, iOS | `model-benchmark.yaml` in the debug build. In the release build Feed and Settings show no "Model benchmark" | `.maestro/`, one look |
| T-14 | AC-31, AC-34 | e2e, iOS | `engine-reuse.yaml`: the second run finds the model loaded. The log says "Model closed" 60 s after the last run | `.maestro/`, the log |
| T-15 | AC-28 | device, iOS | One real download of Qwen3 0.6B on the final code, by the tester. Halfway `simctl terminate`, then a start: the size of the file never gets smaller. The card says "In use" | the sizes by time |
| T-16 | AC-28 | unit, both | A file with a wrong SHA-256 is deleted and never ready. The test is there today | `DownloadRunTest` |

## Points of earlier reports

| Point | Answer |
|---|---|
| Part 3, problem 2: the words of AC-28 | Decision 1, step 1 |
| Part 3: time of the file check | Measured: 12 s in a release build. No step, decision 4 |
| Part 3: free space and the cache | Measured, larger than thought. Decision 3, step 13 |
| Part 3: one real download over `https`, and the end of the app halfway | Shown in the probe. T-15 shows it on the final code |
| Part 3: "downloading" for a moment without Wi-Fi | Decision 5 |
| Part 3: the raw reason of a failed load | Only the test screen shows it. Decision 6 |
| Part 3, problem 1: a model is recommended on the simulator | No step. `GenerationDataModuleTest` has the check |
| Part 3, problem 3: a very long message of a failed byte comparison | No step. This part does not touch those tests |
| Part 3: size of an iOS release build | 101 MB for the simulator |
| Part 1: AC-8 for iOS. Security, part 1, notes 1 and 2: blind spots of the graph test | Step 10. The blind spots stay: decision 7. `loadModules` and `declare` get a rule in step 12 |
| Part 2: AC-9 and AC-10 for the other modules, problem 1 | Steps 5 to 7 and 11. Problem 1 was closed in part 3 |
| Plan of part 5: "Dynamic" goes out of the list, the user can pick a mode, `CHOOSE_MODEL` shows its screen | Steps 4, 5 and 8 |
| Security, part 6, note 2: the log rule reads only the screens | Step 12 (a) |
| Security, part 6, note 3: clipboard, nav keys, `allowOverride` in `:app` | Step 12 (b), (c), (d) |
| Security, part 6: nav keys of Settings, connection and log lines of the model screens | Step 4, and the security tester |
| Part 6: `engine-reuse.yaml` and `model-benchmark.yaml` on Android were not run | The tester, on the emulator with the model when it is free |
| Part 6: old result folders in `build/` | The tester leaves `testDebugUnitTest` and `roborazzi/debug` of the two modules out when counting |
| Part 6, review: a scroll that ends in one step | No step. It stays open, this part does not touch the grid |
| Security, parts 5 and 6: iOS keeps a picture of the last screen | No step. The part with typed requests decides it. These screens show no text of the user |
| Security, part 3: a page "Licenses", and no raw reason in Create | No step. Both belong to later work |

## What the reviewer, the security tester and the tester should know

- **Reviewer:** the six texts with numbers, `LeaveAppEffect` when the phone is turned, a tap on Back during a run, `IosGraphTest` as a test that could pass without building anything (the probe built 53 definitions).
- **Security tester:** the connection of the real app (`huggingface.co`, then a host below `hf.co`), no log line but the ones of the two engine files, which name only the model, the test screen in a release build of both apps, and own planted files for steps 11 and 12. `Info.plist`, the Xcode project, the Android manifest and the permissions stay unchanged.
- **Tester:** the real download (T-15) needs 343 MB of network and is made once. The release build for the simulator takes about 6 minutes. Look at Settings on the iPad once, the probe did not. A model and its cache go after use.

## Decisions to check

1. **The words of AC-28.** The first downloaded model is picked at once, so its card says "In use", on Android too. Recommended: "…and the card says 'In use', or 'Ready' when another model is picked." The rest of the sentence stays.
2. **The words of AC-24.** On Android the button "Model benchmark" is in Feed, not in Settings. Recommended: write "opens Feed", and keep both apps the same. The code of the test screen stays in the iOS release, as in the APK, where nobody can reach it.
3. **The space check on iOS counts the cache.** The cache was up to 99% of the file for the three Qwen models and 32% for Gemma 4 E2B. Today the check leaves 500 MB after the download. That is too little for the cache of Gemma 4 E2B (788 MB), Qwen3 1.7B (974 MB) and Qwen2.5 1.5B (1,553 MB). Recommended: on iOS count the size of the file once more. This is simple and safe, but asks 1.7 GB too much for E2B. The other ways: a measured number for each model in `models.json`, which needs a run with E4B too, or no change. What the engine does without room was not tried. Android stays as it is: `docs/motif.md` gives 17 MB for E4B there.
4. **No own SHA-256 for iOS.** 12 seconds, once after a download of 2.48 GB, with a text on the card. A real iPhone was not measured. Recommended: leave it.
5. **"Downloading" before "waiting for Wi-Fi" stays.** iOS answers at once when no network is there, and a test holds that the later tries, every 10 seconds, show no change. To hide the first moment, every normal download would first say "waiting for Wi-Fi". Not looked at, because the simulator uses the network of the Mac.
6. **The raw reason stays on the test screen.** It helps there, and the release app can't show it.
7. **The graph test does not see two mistakes:** a second definition of a class in the same module file, which wins silently (tried), and `factory` where `single` is meant. Recommended: accept both, as for Android.
8. **Folders for Settings.** 29 production files are flat today. The change is 58 renamed pictures and about 160 lines in its own pull request. Recommended: do it now, because the pictures move in this part anyway. The test screen stays flat.
9. **The two unused convention plugins go.** The two docs lines that name them change.
10. **No release build of the iOS app in `check`.** It takes 6 minutes, and Gradle warned that its memory was full. Part 8 builds it for the iPhone and looks at the memory.

## Needs approval

- New libraries: none.
- Network: one real download of Qwen3 0.6B (343 MB) from its listed source, by the tester.
- Behavior: decision 3, on iOS only.
- Words of the requirements: decisions 1 and 2.
- Rules: the log rule reads all production code. `MotifModules.kt` and the two plugins go. The rule for shared modules has no list of names any more.
- About 9 MB of new pictures in git.

The developer approved the plan with all of this and with the decisions above on 28 December 2026, decisions 3 and 8 as recommended.

## Risks

- **A rule that reads nothing** passes silently. Steps 11 and 12 check their planted faults.
- **`IosGraphTest` uses an internal part of Koin** (`instanceRegistry`). A new Koin version can break the test, not the app. It makes an empty folder `database` in the simulator that Gradle uses.
- **The test program of `:shared` links two more libraries.** It needs the folders `engine/` and `cipher/`, as the builds of the two modules do.

## Not verified

In the probe:

- 59 of the 64 iOS pictures. Not drawn: the size pictures, the large font, the screen of "Choose a model" and the test screen.
- The iPad, landscape, and the flows on Android after the change of `appearance.yaml`.
- A phone without Wi-Fi, a full phone, and a real iPhone: speed of the check, warmth, and the end of the app by iOS itself.
- E4B on iOS: its cache and whether it loads.
- The rule for `…ViewModel` and `…Screen` of step 11 as a test. A search finds no such file today.
- The difference of the libraries of the Android release app, and its release build.
- Other languages on iOS: `withDecimals` always writes a dot there.

## Notes from the build

- 28 December 2026, step 4: `:core:designsystem` had no test in `commonTest`, so its build file now names `kotlin-test` there. The library is in the project already.
- 28 December 2026, steps 5 and 6 are one commit, because the module does not build its tests between them.
- 28 December 2026, step 6: the examples of an Android module and of an Android unit test in `conventions.md` are now those of `:feature:benchmark:impl`. Step 7 makes them wrong again and has to change them.
- 28 December 2026, step 6: `spotlessCheck` ran too, because three lines of the move were longer than 120 characters.
- 28 December 2026, step 7: the example of a unit test for Android in `conventions.md` is now one of `:app`, the only Android module that is left. In `NavigationRulesTest` the planted screen that is not shared is now one of `:app` too.
- 28 December 2026, step 8: `:app` drops 9 project dependencies, not 8. `:core:designsystem` was named only by `MotifApp.kt`. No entry of the release libraries is new or gone, compared with `main`.
- 28 December 2026, step 9: the planted example in `SharedCodeRulesTest` still names `motif.android.library`. Step 11 rewrites that rule and its example.
- 28 December 2026, step 10: `IosGraphTest` asserts no number. It checks that each module of `sharedModules` gave at least one part that was built. `app/build.gradle.kts` keeps `androidx.navigation3.runtime`, because `MotifGraphTest` does not compile without it.
- 28 December 2026, step 11: the rule for the places of files and the one for the libraries of iOS have no list of module names any more either, so a new module is checked from its first file.
- 28 December 2026, step 12: the three log rules for the database, `:shared` and the screens are now one rule for all code. The rules for the clipboard are in `DetailRulesTest`, because the copy button is in Detail. They read Swift files too.
- 28 December 2026, step 13: one more test in the iOS `GenerationDataModuleTest` checks that the module of the iOS app really counts the cache.
- 28 December 2026, step 14: with the large font the texts of iOS are larger than on Android, because iOS doubles every size and Android makes large texts grow less. "Wi-Fi" can break after its hyphen on iOS, as in the wide pictures of "AI models". Both come from the platform, and the names, order and colors are the same.
- 28 December 2026, step 16: only the check of the dark theme is a shared flow, `shared/assert-dark-theme.yaml`, because it is used three times. The one of the light theme is used once and stays in `appearance.yaml`, with the check that iOS shows no "Dynamic". `model-benchmark.yaml` had no header and has one now.
- 28 December 2026, step 18: the number of tests on the computer, 1565, is the 1555 of the final test of part 6 plus the 10 new tests. The result files of every module that part 7 changed were compared with it. The other modules did not run again, because the full run is the tester's. All architecture tests ran in this step too, because pull request 7h changed one of them after their last run.
- 28 December 2026, step 19: added after the review, so the reports are now step 20 in pull request 7l. `KeepSplashScreen()` in `MainActivity.kt` is now `KeepSplashVisible()`, because the rule takes a function named `…Screen` for a screen. The texts with a `%1$d` in Library, Detail and `:core:ui` are from parts 5 and 6 and did not change. They are a known gap in `docs/project-overview.md`. Three new tests: 1568 on the computer and 896 on the iOS simulator.
- 28 December 2026, step 19: lint stopped with a `StackOverflowError` on a call on a negative number in brackets in `DecimalsTest`. No text of the app has a negative number, so that line is out of the test.
