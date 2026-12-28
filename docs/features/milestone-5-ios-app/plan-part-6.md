# Milestone 5, part 6: Library, collections, panes and sheets on iOS, plan

Status: Approved

Part 6 of `parts.md`. It completes AC-18, AC-19, AC-22 and AC-23, and shows AC-10, AC-33 and AC-34 for its module, pictures and flows. The developer also asked: "Group the files of library into subfolders." The Android app keeps its behavior and its 253 pictures, of which 80 get a new name. The iOS app gets its bar or rail, Library, the sheet and two panes.

## Probe: nothing stands in the way

Tried on 28 December 2026 in a copy of `main` and on two simulators made for the probe (iPhone 18 Pro and iPad Pro 13-inch (M5), iOS 27.3), all deleted now. The outputs are in `evidence/part-6/probe/` (`outputs/`, `shots/`, `diffs/`, `flows/`), with a `README.md` that names each file. The folder is not in git, so the numbers that matter are here.

| Question | Answer | Evidence |
|---|---|---|
| Do the files of library work in subfolders? | **Yes.** A commit that only moves the 45 files, with no line changed, builds and passes: 146 tests of library, 139 architecture tests, `spotlessCheck`. A second commit with the package lines, 34 imports and the 64 renamed pictures passes `verifyRoborazziDebug`. No rule needed a change | `a1.summary`, `a3-grouping-diff.txt` |
| Are there versions of the navigation suite and the pane libraries for iOS? | **Yes,** from JetBrains, all with `iosArm64` and `iosSimulatorArm64`: navigation suite 1.13.0, `adaptive-layout` and `adaptive-navigation3` 1.3.0. Their Android variants point at the androidx versions that the app resolves today | `diffs/5e85bde-…` |
| Do `PaneScenes.kt`, `SheetScenes.kt` and `MotifNavigation.kt` compile from `commonMain`? | **Yes,** for both platforms at the first try, and library too, also with `compileCommonMainKotlinMetadata`. Only the saved back stacks differ: `rememberNavBackStack(vararg)` and `NavKeySerializer` are for Android only | `gradle-and-xcode-ends.txt` |
| Does an Android picture change? | **No.** Library 64, `:shared` 20 (16 of the shell), Feed and `:core:ui`: all unchanged, after every change of the probe. 146 + 96 + 10 tests, as today | the same |
| What does the Android release app resolve? | 271 libraries in place of 258: 13 new wrappers of JetBrains, none gone. Two wrappers of `savedstate` go from 1.3.6 to 1.4.0. No androidx version changes | `d3-…` |
| Does the shell run on the iPhone? | **Yes.** Bar with Feed and Library. The probe versions of `save.yaml` (53 s) and `collections.yaml` (64 s) pass all steps at the first run: saved after a restart, the sheet, a swipe down that closes it, Feed keeps its scroll place behind Library | `e2` to `e5` |
| And on the iPad? | **Yes.** Rail, Feed or "Saved" beside Detail, the first design selected by itself, "Pick a design" in the empty Library, in portrait (1032 points) and landscape | `f1` to `f6` |
| What stays after a turn (AC-23)? | iOS does not build the screen again: the view controller, the composition, the ViewModels and the back stacks stay, and with them the design, the locks and the values. **The scroll place does not:** the grid keeps the index of its first cell, which is another row with another number of columns. Seven lines in `DesignGridPlace.kt` fix it: after two turns the screenshots are equal on the iPad, and on the iPhone but for 0.2% of the pixels | `f4`, `f5`, `g2` to `g5` |
| The limit of 30 characters on iOS | **Holds.** 40 typed characters stop at "30/30". A paste of 100 characters after "Jazz" is refused as a whole: "4/30" | `e5a`, `e6` |
| Size of the iOS pictures, and memory | 40 were recorded: 24 of library 16.1 MB (Android twins 12.6 MB), 16 of the shell 9.0 MB (6.8 MB). So all 80: **about 57 MB.** Each module needs about 50 s. Gradle stays inside its 4 GB | `i3-…` |

What the probe found, and the plan now knows:

- **Compose resources and subfolders:** `Res` and the texts are generated in the package of the module. Each file in a subfolder imports `Res` and each text it shows: 46 import lines.
- **`PictureRulesTest`** fails as soon as the Android pictures are in `src/screenshots/androidHostTest/` without iOS twins. So each move adds one reason, and the pictures step deletes it.
- **`NavigationRulesTest`** reads every `feature/*/impl/src/commonMain`, so it will ask for the nav keys of library in `NavKeys.ios.kt` (read, not run).
- **10 rules** fail after the shell moved, all because of a path (`PaneRulesTest` 5, `NavigationRulesTest` 4) or a missing twin.
- **A dialog on iOS** has no picture when nothing is behind it: the first root is empty. With a `Box` of full size behind it the picture shows the whole screen with the dialog. The Android twin shows only the dialog.
- **Maestro on iOS:** a selected cell is `selected: true` on the cell itself. An item of the bar or rail stands in for the Back key.
- **Imports by script:** `LibraryViewModel.kt` has a local `savedCells`, and must not get the import of the test helper.

## Approach

1. **Folders first, on the Android module.** One pull request with two commits: the moves, then the package lines. The pictures and the iOS twins then get their final names once.
2. Library becomes a shared module as Feed and Detail did: `git mv`, Compose resources, ViewModel tests to `commonTest`.
3. The nine shell files move from `:app` to `commonMain` of `:shared`. `:app` and the iOS shell both call one composable, `MotifScreens`, and give it their entries.
4. Then the guard for "Start fresh", the scroll place after a turn, the rules of the earlier reports, the 80 iOS pictures and the flows.

## Criteria

- **AC-18** Given a saved design, when the app is closed and opened again, then the design is in "Saved", and the tag chips filter it.
- **AC-19** Given a design that is put into a collection through the sheet "Add to collection", when the app is restarted, then it is still there. It stays saved when the collection is deleted, and the app asks before a design leaves its collections.
- **AC-22** Given an iPad simulator with a window of 840 dp or wider, when the app shows Feed or "Saved", then a rail is at the side, Detail is beside the list, and the first design is selected by itself.
- **AC-23** Given an iPhone or iPad simulator, when it is rotated, then the selected design, the edited values, the locks and the scroll place stay.
- **AC-10** (shown) Given the tests of the domain modules and of the ViewModels, when `./gradlew check` runs on the Mac, then they run on the computer and on the iOS simulator, and pass on both.
- **AC-33** (shown) Given each of the 253 Android pictures, when the iOS screenshot tests run, then a picture of the same name is drawn on the iOS simulator and matches its own baseline. Each new picture is looked at once.
- **AC-34** (shown) Given each of the thirteen flows, when its iOS run starts on a simulator, then it passes with the same checks. Where a step is for Android only, such as the Back key or `adb`, the flow has a step for iOS.

## Architecture

The folders of `:feature:library:impl`, below `…/feature/library/impl/`. Each folder adds its name to the package. Classes keep their names.

| Folder | Production files | Test files |
|---|---|---|
| (top) | `LibraryFeatureModule.kt` | 1: `SavedCells.kt` |
| `saved/` | `LibraryEntry`, `LibraryScreen`, `LibraryViewModel`, `LibraryUiState`, `TagChips` | 5: the four `Library…Test` and `ShowLibrary` |
| `collectionlist/` | `CollectionListEntry`, `CollectionListScreen`, `CollectionListViewModel`, `CollectionListUiState` | 5: the four `CollectionList…Test` and `ShowCollectionList` |
| `collection/` | `CollectionEntry`, `CollectionScreen`, `CollectionViewModel`, `CollectionUiState`, `CollectionAction`, `CollectionTopBar`, `CollectionMessage`, `CollectionMessageSnackbar` | 5: `CollectionScreenScreenshotTest`, `CollectionScreenTest`, `CollectionSizesScreenshotTest`, `CollectionViewModelTest`, `ShowCollection` |
| `addtocollection/` | `AddToCollectionEntry`, `AddToCollectionSheet`, `AddToCollectionViewModel`, `AddToCollectionUiState` | 3: the three `AddToCollection…Test` |
| `components/` | `CollectionNameDialog`, `EmptyState`, `LibraryScaffold`, `LibraryViewSwitch` | 2: the two `CollectionNameDialog…Test` |

- 26 production files and 21 test files. A test is in the folder of what it tests. `internal` reaches the whole module, so no declaration becomes public.
- The four entries change their package: `libraryEntry` to `…impl.saved`, and so on. `libraryFeatureModule` stays in `…impl`. Only `MotifApp.kt` of `:app` imports the entries, and later `MotifIosApp.ios.kt`.
- `:feature:library:api` stays as it is: four nav keys in one package, which is in both ABI dumps and in every saved back stack.
- A picture is named after its test class, so the 64 pictures become `dev.taiphuong.motif.feature.library.impl.<folder>.<TestClass>.<name>.png`. The bytes stay.

The shell after the move, all in `shared/src/commonMain/…/shared/` and all `internal` but one function:

| File | Note |
|---|---|
| `AppDestination.kt`, `MotifNavigation.kt`, `MotifShell.kt`, `NavigationPlace.kt`, `PaneLayout.kt`, `PaneScenes.kt`, `PickADesign.kt`, `SheetScenes.kt` | Moved from `:app`. `MotifNavigation.kt` is the only file that names the navigation suite, `PaneScenes.kt` the pane libraries, `SheetScenes.kt` `ModalBottomSheet` |
| `BackStacks.kt`, `BackStacks.android.kt`, `BackStacks.ios.kt` | Moved, with two `expect` functions for the saved state |
| `MotifScreens.kt` (new) | The one public composable. `MotifApp.kt` of `:app` stays and lists the 11 entries of Android |

## Data and API

New lines of the version catalog. No new version name:

```toml
compose-material3-adaptive-layout = { module = "org.jetbrains.compose.material3.adaptive:adaptive-layout", version.ref = "adaptiveMultiplatform" }
compose-material3-adaptive-navigation3 = { module = "org.jetbrains.compose.material3.adaptive:adaptive-navigation3", version.ref = "adaptiveMultiplatform" }
compose-material3-adaptive-navigation-suite = { module = "org.jetbrains.compose.material3:material3-adaptive-navigation-suite", version.ref = "composeMultiplatform" }
```

```kotlin
@Composable
fun MotifScreens(startKey: NavKey, entryProvider: (Navigator) -> (NavKey) -> NavEntry<NavKey>)

@Composable internal expect fun rememberSavedBackStack(firstKey: NavKey): NavBackStack<NavKey>
@Composable internal expect fun rememberSavedDestination(first: NavKey): MutableState<NavKey>
```

- Android keeps its two lines: `rememberNavBackStack(firstKey)` and `rememberSerializable(stateSerializer = NavKeySerializer())`.
- iOS passes the `savedNavKeys` of `NavKeys.ios.kt`: `rememberNavBackStack(savedNavKeys, firstKey)` and `rememberSerializable(configuration = savedNavKeys, stateSerializer = PolymorphicSerializer(NavKey::class))`.
- `NavKeys.ios.kt` gets `LibraryNavKey`, `CollectionListNavKey` and `CollectionNavKey`: 8 keys.
- `AppDestination.label` becomes a `StringResource`. The texts `destination_feed`, `destination_library` and `pick_a_design` move to the Compose resources of `:shared`.
- In library, `@StringRes Int` becomes `StringResource` in `CollectionMessageSnackbar.kt`, `LibraryViewSwitch.kt` and `CollectionNameDialog.kt`. 33 texts and 1 plural move. `\'` and `\"` lose their backslash.

## Behavior

- **Android:** nothing changes for the user.
- **iOS, iPhone:** bar with Feed and Library. Each has its own back stack. The gear still leads to "Not on iOS yet".
- **iOS, iPad:** rail, and two panes from 840 x 480 dp. The iPhone in landscape is too low for two panes and shows the rail.
- **The sheet** closes with a swipe down. iOS has no Back key.
- **Turn:** `DesignGridPlace` goes back to the end of the last scroll each time the size of the grid changes. This is what Android already does through the saved state.
- **"Start fresh"** does nothing when the storage was opened before in this run of the app, and answers "ready". The second window then shows Feed.
- **The name field** refuses a change that would make the name longer than 30 characters, typed or pasted. Shared code, no change.

## Steps

Stacked pull requests: the base of each is the branch below it. Rules for every move, as in part 5:

- `git mv` for each file. A moved picture is a 100% rename in `git diff --stat -M`. Add no `.png` that the step does not name: Gradle can put old pictures back.
- Every rule that names a moved path gets the new path and still fails on its planted fault.
- The step changes the lines of `docs/project-overview.md` and `conventions.md` that it makes wrong.
- The builder checks the modules that a pull request changed, each check once. The run of everything from scratch and of all flows is the tester's. Device time: at most 15 minutes for a pull request.

### Pull request 6a: `milestone-5/6a-plan`

- [x] 1. This plan.

### Pull request 6b: `milestone-5/6b-library-folders` (2 commits, 45 moved files, 64 renamed pictures, about 130 changed lines)

- [x] 2. Commit 1: `git mv` the 45 files into the folders of "Architecture". No line changes.
      Check: `git show --stat -M` shows 45 renames and 0 lines. `./gradlew :feature:library:impl:testDebugUnitTest --rerun`, 146 tests
- [x] 3. Commit 2: the package lines and the imports (`R`, `savedCells`, the components, the ViewModels in `LibraryFeatureModule.kt`), the four imports of `MotifApp.kt`, `git mv` of the 64 pictures to their new names, and the example paths of `conventions.md` and `docs/project-overview.md`.
      Files: `feature/library/impl/**`, `app/…/MotifApp.kt`, the two docs
      Check: `./gradlew :feature:library:impl:verifyRoborazziDebug :app:compileDebugUnitTestKotlin :architecture-tests:test spotlessCheck`: 146 tests, 64 pictures unchanged, no untracked `.png`

### Pull request 6c: `milestone-5/6c-library-shared` (about 250 lines, 110 moved files)

- [x] 4. `motif.shared.feature` for the module. `src/main/kotlin` to `src/commonMain/kotlin`, the texts to `composeResources/values/strings.xml`, `R` to `Res`, the three `StringResource` parameters. The module goes into the lists of `SharedCodeRulesTest` and the table of modules.
      Check: `./gradlew :feature:library:impl:compileAndroidMain :feature:library:impl:compileKotlinIosSimulatorArm64 :feature:library:impl:compileCommonMainKotlinMetadata`
- [x] 5. Tests: the four ViewModel tests (29 tests) and `SavedCells.kt` to `commonTest`, with `kotlin.test` and `Dispatchers.setMain`. 11 test names lose a comma, a dot or a bracket. The other 13 test classes and the three `Show*.kt` to `androidHostTest`, `robolectric.properties` beside them. The 64 pictures to `src/screenshots/androidHostTest/`. One reason in `PictureRulesTest` for the folder, until step 16.
      Check: `./gradlew :feature:library:impl:verifyRoborazziDebug` (146 tests, 64 unchanged), `:feature:library:impl:iosSimulatorArm64Test` (29 tests) (T-1, T-2, T-3)
- [x] 6. `:shared` depends on `:feature:library:impl`. `libraryFeatureModule` moves from `MotifModules.kt` to `SharedModules.kt`. The three nav keys into `NavKeys.ios.kt` and `NavKeysTest`.
      Check: `./gradlew :shared:iosSimulatorArm64Test :app:testDebugUnitTest --tests "*MotifGraphTest*" :architecture-tests:test` (T-13)

### Pull request 6d: `milestone-5/6d-shell-shared` (about 350 lines, 31 moved files)

- [x] 7. The three catalog lines and the dependencies of `shared/build.gradle.kts`. Ask osv.dev about the three libraries and the 13 new entries, and save questions and answers. Save the difference of `:app:dependencies --configuration releaseRuntimeClasspath`.
      Check: 13 new, none gone, only the two `savedstate` wrappers change
- [x] 8. `git mv` the nine shell files to `:shared`, package `dev.taiphuong.motif.shared`. The two `expect` functions with their `actual` files, `MotifScreens.kt`, the three texts. `MotifApp.kt` calls `MotifScreens`. `:app` drops the dependencies it names no more.
      Check: `./gradlew :shared:compileAndroidMain :shared:compileKotlinIosSimulatorArm64 :app:compileDebugKotlin`
- [x] 9. The six shell test classes to `shared/src/androidHostTest/…/shared/`, their 16 pictures to `shared/src/screenshots/androidHostTest/dev.taiphuong.motif.shared.<TestClass>.<name>.png`. Two reasons in `PictureRulesTest`, until step 17.
      Check: `./gradlew :shared:verifyRoborazziDebug :app:testDebugUnitTest`: 96 and 10 tests, 20 pictures unchanged (T-1, T-2)
- [x] 10. `PaneRulesTest` and `NavigationRulesTest` name `:shared` and the new paths of `PaneScenes.kt` and `SheetScenes.kt`. The lines "Bar and rail", "Panes", "Sheets" and "Shell" of `conventions.md`.
      Check: `./gradlew :architecture-tests:test`. The 10 rules of the probe pass, each planted fault is still found (T-14)

### Pull request 6e: `milestone-5/6e-ios-shell` (about 150 lines)

- [x] 11. `EncryptedDesignStorage` remembers that it was opened. `startFresh()` then returns `Ready` and calls no `gate.startFresh()`.
      Files: `data/design/…/EncryptedDesignStorage.kt`, `EncryptedDesignStorageTest.kt`
      Check: `./gradlew :data:design:testAndroidHostTest --rerun :data:design:iosSimulatorArm64Test` (T-12)
- [x] 12. `DesignGridPlace` scrolls to the end of the last scroll at each new size of the grid. A test in `DesignGridTest` makes the grid wider and narrow again, without the saved state.
      Files: `core/ui/…/DesignGridPlace.kt`, `core/ui/src/androidHostTest/…/DesignGridTest.kt`
      Check: `./gradlew :core:ui:verifyRoborazziDebug :feature:feed:impl:verifyRoborazziDebug`, no picture changes (T-9)
- [x] 13. `MotifIosApp.ios.kt` calls `MotifScreens` with the entries of Feed, Detail and the four of library, and the fallback "Not on iOS yet".
      Check: `scripts/run_ios.sh` and one look: bar and Library. `scripts/run_ios.sh "iPad Pro 13-inch (M5)"` and one look: rail and two panes

### Pull request 6f: `milestone-5/6f-rules` (about 200 lines)

- [x] 14. The log rule of `DatabaseRulesTest` also reads the `impl` modules of the features, `:core:ui` and `:core:render`. A planted `println(prompt)` in Detail is found.
- [x] 15. Three rules, each with a planted fault: `MotifApplication.ios.kt` holds `allowOverride(false)` and names no logger. No nav key is imported with `as`. `MainViewController.ios.kt` names only `UIViewController` and `UIUserInterfaceStyle` of `platform.UIKit`.
      Files: `architecture-tests/src/test/kotlin/…`, `conventions.md`
      Check: `./gradlew :architecture-tests:test` (T-14)

### Pull request 6g: `milestone-5/6g-ios-pictures` (about 700 lines, 80 pictures, about 57 MB)

- [x] 16. Library: what an Android test and its twin both draw becomes a composable in `commonTest` of its folder. `IosPicture.ios.kt`, the form of Detail, in `src/iosTest/…/impl/`. Eight test classes in `src/iosTest`, in the same folders and with the same names and sizes: 64 pictures. The dialog gets a `Box` of full size behind it. Delete the reason of step 5.
      Check: `./gradlew :feature:library:impl:recordRoborazziIosSimulatorArm64`, then in its own call `:feature:library:impl:verifyRoborazziIosSimulatorArm64`, and `:feature:library:impl:verifyRoborazziDebug`. Each picture is looked at once beside its twin (T-4, T-5)
- [x] 17. Shell: `ShellPictures.kt` in `commonTest` of `:shared`, the long `iosPicture`, two test classes with 16 pictures. `PaneShellScreenshotTest` moves the clock by `PickADesignWait` before the picture. Delete the reasons of step 9.
      Check: the same three tasks for `:shared`, and `./gradlew :architecture-tests:test --tests "*PictureRulesTest*"`

### Pull request 6h: `milestone-5/6h-ios-flows` (about 250 lines)

- [x] 18. `save.yaml` and `collections.yaml` for both platforms. Selectors as `"Tidal Glass.*"`. iOS steps through `runFlow` with `when: platform`: the state of Save as a text, the item "Feed" in place of the Back key, a swipe down that closes the sheet. New in `collections.yaml`, on both: 40 typed characters stop at "30/30", and a tap on the save mark of a design in a collection shows "Remove from saved?", which "Cancel" closes.
      Check: each once on the iPhone 18 Pro simulator and once on the `Pixel_10_Pro_XL` emulator (T-6, T-7)
- [x] 19. `panes.yaml`: on iOS `selected: true` on the cell, the item "Feed" of the rail in place of the Back key, and no `adb`.
      Check: once on the iPad Pro 13-inch (M5) simulator, once on `Motif_No_Model` with its window (T-8)
- [x] 20. `turn-ios.yaml` (new, iOS only): scroll Feed, open a design, change the lock of the template, Shuffle, keep the prompt. After a turn to landscape and after the turn back: the same design, lock and prompt, and the cell that was scrolled to. It ends upright, also when it fails. A row in `flows.md`.
      Check: once on the iPhone and once on the iPad simulator (T-10)
- [x] 21. Each once. 100 characters into `xcrun simctl pbcopy <simulator>`, then Paste after "Jazz" in the name field: "4/30" stays (T-11). `maestro hierarchy` of Library in landscape on the iPhone: what it says about the cells goes into `flows.md`. `slider-ends.yaml` on `Motif_No_Model`: if it fails, the flow finds "Hue" by its name and runs on both emulators.
      Files: `.maestro/**`, `.claude/rules/flows.md`

### Pull request 6i: `milestone-5/6i-docs` (about 150 lines)

- [x] 22. `./gradlew spotlessApply`. The docs: module map and graph of `docs/project-overview.md`, `conventions.md`, `flows.md` (eight flows on both platforms), `docs/motif.md`, and "84" to "80" in `parts.md`. The final numbers go in before the tester starts.
      Check: the modules this pull request changed. The full run from scratch is the tester's

### Pull request 6j: `milestone-5/6j-grid-place` (about 150 lines)

- [x] 23. Problem 1 of the review: the place of the grid follows its design when the list changes. Tests for a design that leaves or comes in above the place, also between two turns and through the saved state, for the design at the place that leaves, and for an emptied list.
      Files: `core/ui/…/DesignGridPlace.kt`, `DesignGrid.kt`, `core/ui/src/androidHostTest/…/DesignGridTest.kt`, `review-part-6.md`
      Check: `./gradlew :core:ui:verifyRoborazziDebug :feature:feed:impl:verifyRoborazziDebug :feature:library:impl:verifyRoborazziDebug :core:ui:compileKotlinIosSimulatorArm64 :architecture-tests:test spotlessCheck`, and `turn-ios.yaml` once on the iPhone and once on the iPad simulator

### Pull request 6k: `milestone-5/6k-part-6-reports`

- [ ] 24. The security report, then the test report, the status in `parts.md` and the ticks of this plan.

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | Android whole | unit | Each moved module runs the number of tests it has today: library 146, `:shared` with `:app` 106 (96 and 10), architecture 139 and the new ones | the result files |
| T-2 | Android whole | picture | `verifyRoborazziDebug` passes. `git diff --stat -M main` shows each of the 253 pictures as unchanged or as a 100% rename: 80 renames | all `*ScreenshotTest` |
| T-3 | AC-10, AC-18 | unit, both | The four ViewModel tests of library run from `commonTest` on the computer and on the simulator: 29, with the filter by a tag chip | `LibraryViewModelTest` and three more |
| T-4 | AC-33 | picture | `verifyRoborazziIosSimulatorArm64` passes in a second run for library (64) and `:shared` (20). Each new picture was looked at once | `src/iosTest/**` |
| T-5 | AC-33 | architecture | `PictureRulesTest` passes with no reason left | `PictureRulesTest` |
| T-6 | AC-18, AC-34 | e2e, both | `save.yaml`: a saved design is in "Saved", also after a restart. Feed keeps its place behind Library | `.maestro/save.yaml` |
| T-7 | AC-19, AC-34 | e2e, both | `collections.yaml`: the sheet puts a design into a collection, it is there after a restart, the app asks before the save mark goes, and the design stays saved when the collection is deleted. 40 typed characters stop at 30 | `.maestro/collections.yaml` |
| T-8 | AC-22, AC-34 | e2e, both | `panes.yaml` on the iPad: rail, Detail beside Feed, the first design selected, no Back button, "Pick a design" in the empty Library | `.maestro/panes.yaml` |
| T-9 | AC-23 | UI test | A grid that gets wider and narrow again shows the cell that was scrolled to at the same place | `DesignGridTest` |
| T-10 | AC-23 | e2e, iOS | `turn-ios.yaml` on the iPhone and the iPad: design, lock, prompt and scrolled cell stay after each turn | `.maestro/turn-ios.yaml` |
| T-11 | part 2, note 3 | device, iOS | A paste of 100 characters changes nothing in the name field | step 21 |
| T-12 | part 5, note 3 | unit, both | After a storage that opened, `startFresh()` deletes nothing and answers `Ready`. Before, it deletes as today | `EncryptedDesignStorageTest` |
| T-13 | saved state | unit, iOS | Each of the 8 nav keys comes back equal through the saved state | `NavKeysTest` |
| T-14 | rules | architecture | The rules of steps 10, 14 and 15 fail on their planted faults | `:architecture-tests` |

## Points of earlier reports

| Point | Answer |
|---|---|
| Security, part 5, note 3: "Start fresh" with two windows | Step 11, before the first iPad run of step 13 |
| Note 4: no rule finds a log line in a feature | Step 14 |
| Note 5: Koin logger on iOS, a nav key imported with `as`, the clipboard in `MainViewController.ios.kt` | Step 15 |
| Note 1: the provider `org.jetbrains.compose.resources.AndroidContextProvider` | No step. It is known to the next comparison of the manifest |
| Note 2: iOS keeps a picture of the last screen | No step. `parts.md` decides it in the part with typed requests. The security tester says what the picture holds of a collection name (decision 9) |
| The name of a collection, the first typed text on iOS | The security tester searches the log, the saved states and the pictures |
| Security, part 2, note 3: the limit of 30 on iOS, also pasted | Holds in the probe. Steps 18 and 21 |
| Security, part 2, note 2: four test lines | No step. They are in `CollectionNameTest.kt` already |
| Test report, part 5: `slider-ends.yaml` on `Motif_No_Model` | Step 21 |
| Test report, part 5: a cell in landscape without a name, VoiceOver | Step 21 reads the tree of Library. VoiceOver itself: decision 8 |

## What the security tester looks at

- The three new libraries, the 13 new entries of the Android release app, the two `savedstate` wrappers and the OSV answers.
- A typed collection name: the log of the simulator during the flows, `Library/Saved Application State/`, `Library/SplashBoard/Snapshots/`, and that no plain file of the container holds it.
- The saved back stack on iOS: ids only.
- The clipboard: the app reads it only when the user pastes.
- "Start fresh" after the storage opened: by the test, and once with two windows on the iPad if the tool allows it.
- The rules of steps 10, 14 and 15 with own planted files.
- `Info.plist` and the project file: unchanged. The Android manifest and permissions: unchanged.

## Decisions to check

1. **The folders.** The developer's sentence is read as: the flat files of `:feature:library:impl`, 26 of production and 21 of tests, go into subfolders, and each folder adds its name to the package. By screen: `saved`, `collectionlist`, `collection`, `addtocollection`, and `components` for what several screens use. The folder `saved` holds classes named `Library…`. Recommended: keep the class names, a rename would touch 80 pictures again and the docs.
2. **Folders first, in their own pull request with two commits.** Together with the move to a shared module the renames would hide among changed lines.
3. **80 Android pictures get a new name,** the 64 of library twice. Their bytes stay.
4. **`:feature:library:api` stays flat.**
5. **About 57 MB of new iOS pictures,** at full size as in part 5 (75 pictures, 28 MB). The other way is a lower density for the 48 size pictures of library on iOS. Recommended: full size, as their twins.
6. **Two `expect` functions for the saved back stacks,** so Android keeps its code and its saved state. The other way, one list of nav keys for both platforms, changes how Android saves.
7. **A change in `:core:ui` for AC-23,** which Android runs too. Without it the scroll place moves at every turn on iOS.
8. **VoiceOver is not tried.** `parts.md` asks for it, the requirements put it out of scope, and the simulator has none. Step 21 reads the accessibility tree.
9. **No cover for the picture that iOS keeps of the last screen.** It can show a collection name. Recommended: wait for the part with typed requests, as `parts.md` says.
10. **Note 3 is closed in the storage,** not by switching windows off, which needs a scene key in the project and leaves the storage without a guard. Two windows on the iPad are no criterion and are not tested further.
11. **`turn-ios.yaml` is a new flow for iOS only,** as `database-error-ios.yaml`. It is not one of the thirteen.
12. **`collections.yaml` gets two new checks on both platforms:** the limit of 30 and the question before the save mark goes.
13. **The count is 80,** not 84: the four pictures of the error screen got their twins in part 5.
14. **`MotifApp.kt` and its list of entries stay in `:app`** until part 7 moves Settings and the model screens.

## Needs approval

- New libraries: `org.jetbrains.compose.material3:material3-adaptive-navigation-suite` 1.13.0, `org.jetbrains.compose.material3.adaptive:adaptive-layout` 1.3.0 and `adaptive-navigation3` 1.3.0.
- The Android release app: 13 more library entries, and `org.jetbrains.androidx.savedstate` wrappers 1.4.0.
- Questions to osv.dev with names and versions of libraries only.
- Rules: the navigation suite, the pane libraries and `ModalBottomSheet` are named in `:shared`, no longer in `:app`.
- Behavior: decisions 7 and 10.

The developer approved the plan with all of this and with the decisions above on 28 December 2026.

## Risks

- **The part is big:** 10 pull requests, about 250 moves of 140 files and 80 new pictures. If it must be smaller, cut after 6e: the iOS app then has Library and panes. Pictures and flows become their own part.
- **A rule that reads nothing:** a path in a rule that no longer exists passes silently. Steps 10, 14 and 15 check their planted faults.
- **The scroll after a new size** could disturb a scroll on Android when the size of the grid changes for another reason. The Android pictures and tests of the probe did not change.

## Not verified

In the probe:

- The ViewModel tests of library on the simulator. The probe ran them on the computer only.
- 40 of the 80 iOS pictures. Not drawn: the 16 size pictures of the collection list, the 16 of one collection and their 8 screen pictures.
- The flows on Android after their change, `panes.yaml` to its end on the iPad, `turn-ios.yaml` as one flow, and "Remove from saved?" on iOS.
- Shuffle or a dragged slider before a turn. The probe changed a lock, which has the same owner. What the 6,442 pixels on the iPhone are.
- The guard of "Start fresh" and the four new rules. Two windows on the iPad.
- The tree of Library in landscape on the iPhone. On the iPad its cell has its name.
- A release build of the iOS app, and a restart after iOS ended the app.

## Notes from the build

- 28 December 2026, step 6: the three nav keys are in the first commit of 6c, before the move of library. `NavigationRulesTest` asks for them as soon as library has a `src/commonMain`.
- 28 December 2026, steps 4 to 6: the planted files of the rules follow library to `src/commonMain`. Two examples need a feature that only Android has, so in `DefinitionRulesTest` one names Settings now, and in `NavigationRulesTest` one names the benchmark.
- 28 December 2026, step 9: `:app` keeps `motif.android.screenshot` without a screenshot test, because the plugin also brings Robolectric. It drops eight dependencies, and three aliases of androidx leave the version catalog.
- 28 December 2026, step 12: the change of the probe had a fault. A new size during a drag stopped it for good, because a scroll by code may not interrupt a finger. So a new size during a scroll is skipped now, and a second test in `DesignGridTest` holds this.
- 28 December 2026, step 16: the states that both tests draw are in the picture files of `commonTest` too, as in Feed, so the Android tests lost their copies.
- 28 December 2026, steps 18 and 19: `shared/assert-saved.yaml` and `shared/assert-selected.yaml` are new. They read the save mark and the selected cell on both platforms.
- 28 December 2026, step 20: the scrolled cell is checked as a picture of the whole Feed, on which 1% may differ, not by its name. Feed is turned before a design is open, because on the iPhone Detail hides it. The app was also built once without the change of step 12: the flow failed on both simulators, with 41% (iPhone) and 21% (iPad) of the picture changed.
- 28 December 2026, step 21: `slider-ends.yaml` passed on `Motif_No_Model`, so it did not change. In Library in landscape on the iPhone a cell has no name until it is scrolled, as in Feed. A paste of 100 characters left "Jazz" and "4/30".
- 28 December 2026, step 23 (new): the review found that a turn moved the grid by one row when a design above the first cell had left the list. The place now belongs to the design, not to a number in the list. This also closes the same old problem of Android in the saved state. The reports are pull request 6k and step 24 now.
