# Milestone 5, part 8: the final test and the docs, plan

Status: Approved

Part 8 of `parts.md`, the last one. It completes AC-1 to AC-6 and AC-33 to AC-37. Every other criterion of the milestone has a PASS in a test report of parts 1 to 7. After this part the milestone can be ticked. It holds little new code: three small changes that the developer decides about, and new rules.

## Probe: one finding in the engine, the rest works

Tried on 28 and 29 December 2026 in two copies of `main` (commit `b015dc96`), on one simulator made for the probe (iPhone 18 Pro, iOS 27.3) and on `Motif_No_Model`. The copies and the simulator are deleted. The outputs are in `evidence/part-8/probe/`, with a `README.md`. The folder is not in git, so the numbers that matter are here.

| Question | Answer | Evidence |
|---|---|---|
| Release build for the iPhone, from a clean state, no signing | **Passes.** 327 s with today's 4 GB for Gradle, with the warning about memory. **265 s with 6 GB, no warning.** With 4 GB Gradle cleaned its whole memory 117 times, with 6 GB 12 times. The process took at most 6.1 and 6.9 GB of the Mac | `a-iphone-*` |
| Its size | 107,663,715 bytes, 32,825,903 as a zip. The engine is 51 MB, our code 49 MB | `a-iphone-app.txt` |
| Paths of the Mac in it | 7, all in debug information. `strip`, which an archive for the store does, removes them all | `a-iphone-paths.txt` |
| An almost full phone: the card | **Works.** With the files of the app on a disk image of 300 MB, the card says "Not enough space. Free up 0.9 GB." with "Retry" | `c-full-phone/` |
| An almost full phone: the engine | **The engine ends the app** when its cache does not fit. The cache file stays half written. With room again the next run repairs it and works | `c-full-phone/4-crash.txt` |
| An update from Milestone 4 (AC-3) | **Works.** Collection, saved design, Dark, Blueberry, the picked model and both model files were there after the debug build of part 7 and again after the release build. Every file had the same size after the first install | `h-update/` |
| Four new rules on today's code | Pass. A planted `showDeveloperTools = true` is found | `d-digits-and-rules-2.txt` |
| Digits of the phone in Library, Detail and `:core:ui` | 8 texts, 7 places. About 30 changed lines without tests. **No Android picture changes** | the same, `trial/digits.diff` |
| An icon for iOS | **Can be made from the Android drawables** with tools on this Mac. It is on the home screen of the simulator and in the iPhone build. All architecture rules pass unchanged | `icon/icon-draft.png`, `e-icon-home-screen.png` |

What the probe found, and the plan now knows:

- **The crash of the engine** is inside the library (`MMapWeightCacheProvider::LookUpOrInsert` calls `abort`), so no code of ours can catch it. The space check before a download keeps room for the cache. But the phone can fill up later, and iOS empties the cache folder when space is low. Only the test screen loads the engine today, and only a debug build shows it. So no user can reach this before Milestone 7. It was tried on the processor of the simulator with Qwen3 0.6B. The Android app uses the same library and was not tried.
- **`IosProjectRulesTest` reads every `.plist` below `iosApp/`** except in folders named `build`. So a build must use `-derivedDataPath build`, as `run_ios.sh` does.
- **An old APK of Milestone 4 is kept,** so AC-3 needs no scratch worktree: `app-debug-ec03abb.apk`, the last code of Milestone 4, signed with the debug key of this Mac. It and the release APK A of the phone block are in `docs/features/milestone-4-library/evidence/part-6/` of the main checkout (`fix-round-2/end-of-part-2/` and `vivo/apks/`).

## Approach

1. The small code changes first, then the docs without final numbers. Then the app code is final.
2. The phone block as early as possible, then review, security test, the full run, the numbers, the report, the tick.
3. No new feature. A problem that a test finds is fixed in 8f or written down for the developer.

## Criteria

- **AC-1** Given the finished milestone, when `./gradlew check` and then `./gradlew verifyRoborazziDebug` run from scratch, then every unit, screenshot and architecture test passes, and each of the 253 Android pictures matches the baseline it had at the end of Milestone 4.
- **AC-2** Given the final code, when the thirteen Maestro flows run on the Android emulators, then all pass, the release build with R8 among them.
- **AC-3** Given a device with saved designs, a collection, own Appearance picks, a picked model and its file from the build of Milestone 4, when the build of this milestone is installed over it, then all of them are still there.
- **AC-4** Given the release build with R8 on the vivo V2352A, when "Blur" is dragged and Feed is scrolled, then each draws at least 90% of its frames within 32 ms.
- **AC-5** Given the release build on the vivo V2352A, when the app is started cold six times, then the median with the database is at most 300 ms (258 ms after Milestone 4).
- **AC-6** Given the release build, when its APK is measured, then it is at most 85 MB (about 77 MB after Milestone 4).
- **AC-33** Given each of the 253 Android pictures, when the iOS screenshot tests run, then a picture of the same name is drawn on the iOS simulator and matches its own baseline. Each new picture is looked at once. A picture of something that iOS does not have, such as "Dynamic", is named in the test report.
- **AC-34** Given each of the thirteen flows, when its iOS run starts on a simulator, then it passes with the same checks. Where a step is for Android only, such as the Back key or `adb`, the flow has a step for iOS.
- **AC-35** Given the iOS app, when the security test of the milestone ends, then its report covers the Keychain, the files and the backup, the network and the log, and says ready.
- **AC-36** Given `.claude/rules/conventions.md`, when the developer reads the command table, then it holds the commands for iOS: build and start on a simulator, the tests, the screenshots and the flows.
- **AC-37** Given `docs/motif.md`, `docs/project-overview.md` and the rules, when the milestone ends, then they describe two platforms: the decisions, the new Milestone 5, the new numbers of the later milestones, and for each later milestone one line that says what its iOS side needs.

## Architecture

No new module, class or library. The changed places:

| What | Where |
|---|---|
| Rules | `architecture-tests/src/test/kotlin/…/`: `InjectionRulesTest`, `NavigationRulesTest`, `NetworkRulesTest`, `SharedCodeRulesTest` |
| Digits | `RemoveFromSavedDialog` (`:core:ui`), `CollectionListScreen`, `AddToCollectionSheet`, `CollectionNameDialog` (`:feature:library:impl`), `ColorPicker`, `ControlPanels` (`:feature:detail:impl`), and the `strings.xml` of the three modules |
| Icon | `iosApp/iosApp/Assets.xcassets/` (new) and one line in both build settings of the target in `project.pbxproj` |
| Memory | `gradle.properties` |

## Data and API

No table, nav key, `api` module or stored value changes. No ABI dump changes.

## Behavior

- Android in a language with own digits, such as Arabic, shows them in Library, Detail and "Remove from saved?" again, as in Milestone 4. In English nothing changes. iOS keeps 0 to 9.
- iOS shows the icon "Sticker M".

## Steps

Who does what: a **builder** the steps 1 to 14 and 19, the **main session** with the developer the phone and the swipe, and a new agent each for the review, the security test and the test.

### Pull request 8a: `milestone-5/8a-plan`

- [x] 1. This plan. The words of AC-1 (decision 1), and "G4 passed on 28 December 2026 (part 5)" in place of "G4 is open" in `requirements.md`. Check the date in `plan-part-5.md` first.
      Check: `git diff --stat main` shows two files

### Pull request 8b: `milestone-5/8b-rules-and-memory` (about 120 lines)

Start from `evidence/part-8/probe/trial/TrialRulesTest.kt.txt`. Each rule goes into the test that already holds its topic, and gets a test with a planted fault. Planted code runs with `--no-build-cache`.

- [x] 2. `NavigationRulesTest`, the test screen: the values given to `showDeveloperTools` and `showModelBenchmark` in all production code are exactly `showsDeveloperTools`, `Platform.isDebugBinary` and `showDeveloperTools`, and `MainActivity.kt` holds `applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0`. Plant `true` in either start file.
- [x] 3. `NavigationRulesTest`, nav keys: each class or object that is a `NavKey` has a name that ends in `NavKey` and is in `feature/x/api`. There are 11 today. `SceneStrategy<NavKey>` is no key. A line in `NavKeys.ios.kt` that is a comment does not count.
- [x] 4. `InjectionRulesTest`: `rememberKoinModules` joins `loadModules` and `loadKoinModules`. `NetworkRulesTest`: no Kotlin or Swift production file names `openUri`, `UriHandler`, `LocalUriHandler`, `LinkAnnotation`, `ACTION_VIEW`, `ACTION_SEND`, `openURL`, `SFSafariViewController` or `UIActivityViewController`. The message says: "Opening an address or sharing a text sends data out of the app. Ask the developer first."
      Check for 2 to 4: `./gradlew :architecture-tests:test`
- [x] 5. `gradle.properties`: `-Xmx6g` in place of `-Xmx4096m`, all else stays.
      Check: `./gradlew assembleDebug`. The iPhone build is the tester's

### Pull request 8c: `milestone-5/8c-digits` (about 90 lines, only with decision 3)

- [x] 6. `%1$d` and `%2$d` become `%1$s` and `%2$s` in the 8 texts: `remove_from_saved_collections`, `library_design_count` (one and other), `library_name_length`, `detail_unit_dp`, `_percent`, `_ms`, `_degrees`. The callers pass `number.withPhoneDigits()`. The plural still gets the number as its quantity. The change is in `trial/digits.diff`. `collection.designCount.toString()` in `AddToCollectionSheet.kt` stays, it had 0 to 9 in Milestone 4 too.
- [x] 7. One Android test for each of the three modules with `@Config(qualifiers = "ar-rEG")`: "It also leaves its ٢ collections.", "٥/٣٠", and "٢٤ dp" with "١٤%". They are in the diff too.
- [x] 8. `SharedCodeRulesTest`: no `strings.xml` below `composeResources` holds `%d` or `%1$d`, because Compose always writes 0 to 9 there. The line in "Strings" of `conventions.md` says so.
      Check for 6 to 8: `./gradlew :core:ui:verifyRoborazziDebug :feature:library:impl:verifyRoborazziDebug :feature:detail:impl:verifyRoborazziDebug :architecture-tests:test`

### Pull request 8d: `milestone-5/8d-ios-icon` (about 30 lines and one picture, only with decision 4)

- [x] 9. `Assets.xcassets/Contents.json`, `AppIcon.appiconset/Contents.json` and `AppIcon.png` (1024 x 1024, no transparency), and `ASSETCATALOG_COMPILER_APPICON_NAME = AppIcon;` in the Debug and the Release settings of the target. All four are in `evidence/part-8/probe/icon/`. The picture comes from `ic_launcher_background.xml` and `ic_launcher_foreground.xml`.
- [x] 10. `./gradlew spotlessApply`, read what it changed, then lint. This is the last pull request with code, or 8c when there is no 8d.
      Check: `scripts/run_ios.sh` on a new simulator and one look at the home screen, `./gradlew :architecture-tests:test`, then `./gradlew lint spotlessCheck`

### Pull request 8e: `milestone-5/8e-docs` (about 150 lines)

- [x] 11. `conventions.md`: two commands are missing. The release build for the iPhone: `cd iosApp && xcodebuild -project iosApp.xcodeproj -scheme iosApp -configuration Release -sdk iphoneos -destination generic/platform=iOS -derivedDataPath build CODE_SIGNING_ALLOWED=NO build` (about 5 minutes from a clean state, not signed, and the folder must be named `build`). And the flows on iOS: `maestro --device <simulator id> test .maestro/<flow>.yaml`, today only in `flows.md`. The new rules of 8b and 8c get their words.
- [x] 12. `docs/motif.md`: "A personal Android app" at the top becomes Android and iOS. The row "Platform", "Stop after each one so it can be checked on the phone" (iOS: on the simulator), the line that an app for a real iPhone was not measured, "Still open" (the thirteen flows on both platforms, the crash of the engine without room, no real iPhone, the signature), and the lines below under "iOS side of the later milestones" as a new column or a list after the table in section 11.
- [x] 13. `docs/project-overview.md`: line 5, the known gaps about the test screen, the digits, the icon, the full phone and the start time, "iOS, after part 8", and what no simulator can show (see "Not verified"). Places for final numbers say "comes with the final test".
- [x] 14. `preferences.md` with the text below, only as the developer approves it.
      Check for 11 to 14: `./gradlew spotlessCheck`, and each new command was run once as it is written, or its source in the evidence is named

**The app code is final here.**

### Phone block and swipe (no pull request, main session)

- [x] 15. The phone, see "The phone block". Outputs to `evidence/part-8/vivo/`.
- [x] 16. The swipe from the left edge on the final app: Detail to Feed, a drag from the end of a slider, and a sheet. Maestro can't make it. The main session does it with the iOS Simulator tool on a new simulator, as in step 17 of part 5: a swipe that starts within 3 points of the left edge. The tool asks the developer for access. Without access the developer does it by hand in the Simulator app, about 2 minutes. One picture after each swipe to `evidence/part-8/swipe/`.

### Pull request 8f: `milestone-5/8f-review-fixes`

- [x] 17. A new agent reviews 8b to 8e and writes `review-part-8.md`. A builder fixes what it proves. With changed code: the tests of the changed modules, and lint again. The phone is asked for again only when a fix touches the start of the app, or the drawing of Feed or of Detail.

### Security test and full run (no pull request)

- [x] 18. A new agent does the security test of the milestone. Then a new agent, the tester, does the full run from scratch by the test table and saves every output to `evidence/part-8/final/` at once. The tester writes no report yet.

### Pull request 8g: `milestone-5/8g-final-numbers`

- [x] 19. A builder writes the final numbers from the saved outputs into `docs/project-overview.md` and `docs/motif.md`. No tick yet.
      Check: each number is found in a file of `evidence/part-8/`. `./gradlew spotlessCheck`

### Pull request 8h: `milestone-5/8h-milestone-reports`

- [x] 20. The security report, then the test report of the milestone. The tester reads the docs of 8g for AC-36 and AC-37.
- [x] 21. Only when both say Ready: the tick and the text of Milestone 5 in `docs/motif.md`, the status in `parts.md`, "After Milestone 5" with the new points, and the ticks of this plan. The main session does this.

## The phone block

One block of about 20 minutes. The phone is attached, awake and not hot. **The developer taps 4 times** on the phone, each time within a few seconds after the message. Nothing is uninstalled, no data is deleted, the screen is never turned off by a command, and Wi-Fi stays as it is.

Before the developer comes, the main session has these three APKs ready, each signed with the debug key of this Mac, with `--v4-signing-enabled false` and no `.idsig` file beside it: **A**, the release build of Milestone 4 (`after-ac61bdd-release-debugkey.apk`), **B**, the release build of the final code, and **C**, the debug build of the final code. No table changed between A and B, so A can open the data of B.

| Step | What | Minutes |
|---|---|---|
| 1 | Write down the temperature and the thermal status. Wait until the status is 0 | 1 to 5 |
| 2 | Tap 1: install A over the app. `cmd package compile -m speed-profile -f`. Six cold starts | 3 |
| 3 | Tap 2: install B. The same compile. Six cold starts | 3 |
| 4 | On B: `python3 scripts/frame_times.py feed`, then `slider --design "Tidal Glass" --slider "Blur"`. One look at Feed, Library and "AI models": the data is still there | 4 |
| 5 | Tap 3: install A. Compile, six cold starts | 3 |
| 6 | Tap 4: install C, so that the phone holds the debug build of the final code | 2 |

`adb install --no-incremental -r`. The order A, B, A shows both orders with one install less. A start is `am force-stop`, 3 seconds, `am start -W`, 4 seconds, as in `start-times.sh` of Milestone 4. The first start after an install is not counted.

- **AC-4** passes with at least 90% for both. In Milestone 4 they were 100% and 99.2%.
- **AC-5** passes with a median of B of at most 300 ms. On 27 December the same build of Milestone 4 had 258 ms in the morning and 349 ms later, on a warm phone. When A is over 300 ms too, see decision 6. This is the first measurement since the font and the icons are read from the assets, so a real slowdown is possible.
- **When the phone does not come:** AC-4 and AC-5 are INCONCLUSIVE in the test report, and the milestone is not ticked. All other steps go on. The block can be done any day later with the same three APKs, and then only the report, the numbers and the tick change. An emulator can't replace it, its times mean nothing. The other way is a decision of the developer to tick with these two open, as for Milestone 1.

## Test cases

The tester starts from a clean state (`./gradlew clean`, then `--rerun-tasks`), with no booted simulator for `check`. Every row runs once.

| ID | Covers | Level | Given / when / then | How |
|---|---|---|---|---|
| T-1 | AC-1 | all tests | `check` passes: about 1,570 tests on the computer and 896 on the simulator. Fewer needs a reason | `./gradlew check --rerun-tasks` |
| T-2 | AC-1 | picture | The 253 Android pictures match. `git diff -M ac61bdd` shows each baseline as unchanged or as a 100% rename | `./gradlew verifyRoborazziDebug`, in its own call |
| T-3 | AC-33 | picture, iOS | The 253 iOS pictures match. The 61 pictures of part 7 that no tester saw are looked at once, on sheets beside their Android twins. "Dynamic" is named in the report | `./gradlew verifyRoborazziIosSimulatorArm64` |
| T-4 | AC-6 | build | The release APK is at most 85 MB. Part 7: 77,308,106 bytes | `./gradlew assembleRelease` |
| T-5 | AC-2 | e2e | 11 flows with the **release** build with R8 on `Motif_No_Model`. For `panes` the window is set and set back as `flows.md` says | `.maestro/` |
| T-6 | AC-2 | e2e | `engine-reuse` and `model-benchmark` with the debug build on `emulator-5554` | `install -r -t`, never uninstall, clear or a build with the fake key |
| T-7 | AC-34 | e2e, iOS | The 13 flows and `turn-ios` on a new simulator, `panes` on a new iPad. `choose-model` first, then the model file | `.maestro/` |
| T-8 | AC-3 | device | See below | `Motif_No_Model` |
| T-9 | AC-4, AC-5 | phone | Read from `evidence/part-8/vivo/`. The tester judges, but does not run it again | step 15 |
| T-10 | part 7 | build | The release build for the iPhone from a clean state passes without "heap space" in the output. Size, `arm64`, the icon is in it | the command of step 11 |
| T-11 | rules | architecture | The rules of steps 2 to 4 and 8 fail on their planted faults | `:architecture-tests` |
| T-12 | digits | unit | The three tests of step 7 | in T-1 |
| T-13 | icon | look | The home screen shows it | in T-7 |
| T-14 | AC-35 | report | The security report has the four topics and says ready | read |
| T-15 | AC-36, AC-37 | read | The command table and the docs hold what the criteria ask. A line for each of the Milestones 6 to 13 | read |
| T-16 | scripts | unit | The Python tests pass | `python3 -m unittest discover -s scripts -p "test_*.py"` |

**T-8, the update.** `Motif_No_Model` may be uninstalled and cleared. `emulator-5554` no longer holds a build of Milestone 4, so it can't show AC-3. Install `app-debug-ec03abb.apk`. Run `make-old-data.yaml` from `probe/trial/`: a collection, a saved design in it, Dark and Blueberry. Copy Qwen3 0.6B and 1.7B into `files/models` with `adb exec-in run-as`, and pick 1.7B with `pick-old.yaml`. Write down the size of every file. Install the final debug build with `-r`, and compare the sizes before the first start. Run `check-new.yaml` and `end-new.yaml`. Then the same with the final release build, signed with the debug key. In the end clear the app, so that the model copies are gone.

**What may be read from part 7 and not run again,** because its code does not change: the real download with an end halfway, the engine that closes after 60 seconds, the time of the file check, the error screen script, the 53 definitions of the iOS graph on their own, and the release app that starts without the test screen on iOS. Must run again: everything above. In part 7 the 11 flows ran with the debug build, so they don't count for AC-2.

## Points of earlier reports

| Point | Answer |
|---|---|
| Part 3, row 1 of its documents: the words of AC-1 | Decision 1, step 1 |
| Parts 1 to 4: AC-1, AC-2 and AC-6 at the end, pictures compared from scratch | T-1, T-2, T-4 to T-6 |
| Part 1: AC-5 again in turns with the build of Milestone 4 | The phone block, A, B, A |
| Part 1: AC-3 with a saved design, a collection and own picks | T-8, and it worked in the probe |
| Part 1: AC-4 | The phone block |
| Part 5: the release APK on a device after Compose resources | The phone block, T-5 |
| Part 5, step 17, and part 7: the swipe from the left edge, drags from 1 to 23 points | Step 16 |
| Part 6: `engine-reuse` and `model-benchmark` on Android, the release app | Done in part 7, again in T-6 and T-10 |
| Part 6: a scroll that ends in one step | No step. No way of a user leads there |
| Part 7, note 1: a rule for the test screen | Step 2 |
| Part 7, note 2: rarer ways past the rules | Steps 3 and 4. Not worth a rule: a ViewModel named `…Holder`, a screen named `…Page`, `System.out.append` and `puts`. A name can always be avoided, and the known gap says so |
| Part 7: release build for the iPhone, memory of Gradle | Step 5, T-10 |
| Part 7: an almost full phone | Shown in the probe, decision 2 |
| Part 7: no icon | Decision 4 |
| Part 7: whole numbers on Android | Decision 3 |
| Part 7, test report: 61 iOS pictures not looked at by the tester | T-3 |
| Part 2, security: iOS keeps saved states and pictures of the app in its container | The security tester looks at them once more. The decision about the picture of the last screen is for Milestone 7 |
| Part 2: `assemble` of the whole project fails | Stays in the known gaps. No command of the project needs it |
| Part 3: E4B on iOS, memory of the engine | No step. The Mac's memory says nothing about an iPhone |
| Parts 3 and 7: length of a request, no raw reason on a screen | Milestone 7, already in "After Milestone 5" |
| Parts 3, 4 and 5: licences, privacy manifest, signature, locked Keychain, real backup | "After Milestone 5" |
| Part 7, note 4: the fake key of the Android release | Milestone 12 |

## What the reviewer, the security tester and the tester should know

- **Reviewer:** a rule that passes because it reads no file, the plural that must keep its number as quantity, and a sentence in the docs that no evidence supports.
- **Security tester:** the final iOS app as a whole, for AC-35: the Keychain item, the files and the flag against backup, the connection, the log, saved states and pictures. Also the iPhone build: entitlements, `Info.plist`, paths of the Mac (7 before `strip`, 0 after), and the headers of two libraries that lie in it.
- **Tester:** Android and iOS runs one after the other, one Gradle user at a time. `sys.boot_completed` comes before the emulator takes an install. Save each result before the next run. Files of evidence with Kotlin code end in `.kt.txt`.

## Text for the docs

**iOS side of the later milestones** (step 12):

- **6:** Onboarding, combo picker and Feed are shared code. Check first that `androidx.paging` works on iOS. A thumbnail needs its own way to draw and store a file there.
- **7:** The first request of a user on iOS. Limit its length, never log it, and decide about the picture of the last screen that iOS keeps. Check the free space before the engine loads, because without room for its cache the engine ends the app. The first real iPhone tries the GPU.
- **8:** iOS has no WorkManager. `BGProcessingTask` runs when iOS wants, and maybe never, so the daily designs may only come while the app is open. The notification uses `UNUserNotificationCenter`.
- **9:** Templates, sections and palettes are shared. Each new picture gets an iOS twin, and texts can be a little wider or narrower in the fonts of iOS.
- **10:** Export and style tags are shared. The app icon by theme (F16) needs alternate icons, and iOS shows a message at each change.
- **11:** Pictures come from `PHPickerViewController`, sharing into the app needs its own extension, and a widget needs WidgetKit in Swift. Palette and Glance are for Android only.
- **12:** Sign-in needs another way than the Credential Manager, and probably an address type, which `IosProjectRulesTest` forbids today. Needs a signed app. The store may also ask for Sign in with Apple.
- **13:** F19 to F21 are shared. For F22 the library must run the search model on iOS too, and only one engine at a time.

These come from reading, not from a trial. Each milestone checks its line in its own plan.

**`preferences.md`** (step 14, decision 5). Every other line stays:

| Today | New |
|---|---|
| "Local database: Room, encrypted, with its key protected by the Android Keystore." | "Local database: Room, encrypted. On Android its key is protected by the Android Keystore, on iOS its passphrase is in the Keychain of this device only." |
| "App UI: … so it feels native to Android, with dark and light mode." | "App UI: … so it feels native to Android, with dark and light mode. The iOS app has the same look." |
| (new, after "Clean architecture") | "One code for two apps: screens, ViewModels, domain and data are shared. Code for one platform only where the platform needs it." |
| "Tests: unit tests, Maestro for end-to-end tests and Roborazzi for screenshot tests." | the same, with "on Android and iOS" at its end |
| "Device behavior: one emulator run." | "Device behavior: one run on an emulator or a simulator." |
| "End of a part: … and every flow." | "End of a part: … and every flow, on both platforms." |

## Decisions to check

1. **The words of AC-1.** `check` draws the pictures but does not compare them. Recommended: "Given the finished milestone, when `./gradlew check` and then `./gradlew verifyRoborazziDebug` run from scratch, then every unit, screenshot and architecture test passes, and each of the 253 Android pictures matches the baseline it had at the end of Milestone 4."
2. **The engine ends the app when its cache has no room.** Recommended: no code now, a known gap and a first step of Milestone 7. No user can reach it today, and the right check is not simple: a finished cache needs no room, a half written one does, and nothing tells them apart. Milestone 7 also tries Android and the GPU. The other way is a check now, in its own pull request.
3. **Digits of the phone on Android.** Recommended: yes, 8c. It brings back what Milestone 4 had, and the pictures stay. Without it, Settings and Library write different digits in the same app.
4. **The iOS icon.** Recommended: yes, 8d, with the draft `evidence/part-8/probe/icon/icon-draft.png`. It is the Android icon. Icons by theme stay with F16.
5. **`preferences.md`.** The table above. Recommended: take it as it is.
6. **AC-5 when both builds are over 300 ms.** Recommended: the tester writes FAIL with both numbers, and the developer accepts it when the median of B is at most 20 ms over the one of A. Then the phone is the reason and not this milestone. The words of AC-5 stay.
7. **6 GB for Gradle.** The Mac has 32 GB. Recommended: yes. It ends the warning and saves a minute in the iPhone build. A computer with 16 GB can set less in its own `~/.gradle/gradle.properties`.
8. **AC-3 on `Motif_No_Model`,** not on `emulator-5554` as `parts.md` says, because that one holds a newer build. Recommended: yes.
9. **No build of the iOS app in `check`.** It takes 5 minutes. Recommended: leave it, and the command goes into the table.
10. **The tick without the phone.** Recommended: wait for the phone.

The developer answered on 29 December 2026: the plan is approved with decisions 1 to 9 as recommended. In short:

- AC-1 has its new words.
- The crash of the engine gets no code now. It is a known gap and the first step of Milestone 7.
- The digits of the phone come back on Android (8c), and iOS gets the icon of the draft (8d).
- `preferences.md` changes exactly as the table above says.
- AC-5 follows the rule of 20 ms when both builds are over 300 ms.
- Gradle gets 6 GB, AC-3 runs on `Motif_No_Model`, and `check` builds no iOS app.
- Decision 10: the phone comes when we ask for it, after the app code is final. The tick waits for it.

## Needs approval

- New libraries: none. Network: none, no download.
- Behavior: decision 3 (Android, only in languages with own digits) and decision 4 (iOS).
- Rules: the four of steps 2 to 4, and the one of step 8 with decision 3.
- `preferences.md`: decision 5. Words of the requirements: decision 1.
- `gradle.properties`: decision 7.
- The phone: 4 installs with a tap each and about 20 minutes. The release build of Milestone 4 is on it for a short time.
- The iOS Simulator tool for the swipe, which asks for access.
- `emulator-5554`: the final debug build over the one of today, with `install -r -t`, and two flows.

The developer approved all of this on 29 December 2026.

## Risks

- **AC-5 fails.** The likely reason would be the Compose resources. First compare A and B. A fix is new code and its own plan.
- **The phone is hot or not there.** See the phone block.
- **A test finds a fault late.** Then 8f gets the fix, and only what the fix touches runs again. `check` and both picture runs count as touched by every change of code.

## Not verified

This list also goes into the test report and into the known gaps.

- **A real iPhone or iPad:** the speed, the memory and the GPU of the engine, the frame times, the size after the store has cut the app.
- **A signed build,** its entitlements, and the store.
- **The Keychain and the files while the phone is locked,** a real backup and its restore.
- **Mobile data and a personal hotspot.** A phone without Wi-Fi.
- **The real keyboard, VoiceOver,** and an iOS version other than 27.3. The app allows 18.0.
- **The app after iOS ended it in the background,** and two windows on the iPad.
- **Gemma 4 E4B on iOS.**
- **What the engine does without room for its cache** on Android, on a GPU and on a real iPhone, and whether iOS empties the cache folder at a bad moment.
- **The digits of a phone in Arabic or Persian** on a device. Tests cover them.
- **The lines about the later milestones.** They come from reading.

## Notes from the build

- 29 December 2026, step 3: an interface that is a `NavKey` counts too, or a class of its family would be missed. The rule compares no number of keys, so a new key needs no change of the rule. The probe counted 11.
- 29 December 2026, step 4: the rule reads the names in the list. Another way, such as `UIApplication.shared.open(address)` in Swift or the text of an Android action in quotes, is not found.
- 29 December 2026, step 8: a rule needs the files that it reads, so `ProductionFiles.kt` has a list of the `strings.xml` files of Compose resources now.
- 29 December 2026, steps 6 and 7: the three new tests failed before the change and passed after it. In a row of "Add to collection" a screen reader hears the digits of the phone, and the number on the screen stays 0 to 9, as in Milestone 4.
- 29 December 2026, step 10: `./gradlew lint` found no error. It has 8 warnings, all in `:app` and all about newer versions of libraries and of Gradle.
- 29 December 2026, step 11: the two new commands did not run again here. The one for the iPhone ran in the probe with another name of the folder (`a-iphone-4g.txt` and `a-iphone-6g.txt`), and T-10 runs it as it is written. The one for the flows is the one of `flows.md`, which the final test of part 7 used.
- 29 December 2026, step 16: the swipe leads from Detail to Feed, and a drag from the end of a slider moves the slider. A drag that starts 11 points from the edge moves nothing. The swipe from the edge does not close a sheet, a swipe down or a tap beside it does.
- 29 December 2026, step 17: the six problems of the review are fixed, all in tests, rules and docs. No code of the app changed. The rule of step 4 finds `UIApplication.shared.open` in Swift now, and also `Link`, `ShareLink`, `ACTION_SENDTO` and `ACTION_SEND_MULTIPLE`.
- 29 December 2026, step 18: another session used `Motif_No_Model` by mistake during the first Android flows, so they were run again from the start.
- 29 December 2026, step 18, T-8: the flow `pick-old.yaml` picks Qwen3 0.6B, not 1.7B as the test table says. The first check flow looked for "In use" before it had scrolled to it and failed there. A corrected copy passed all 28 steps after both updates.
- 29 December 2026, step 15: the start is over 300 ms with both builds, so decision 6 holds. The build of this milestone is 7.5 ms over the one of Milestone 4.
