# Milestone 5 parts

The milestone is too big for one pull request: every module changes its build, the injection changes in every layer, and a second app is added. It is cut into eight parts. Each part is cut again into small pull requests, stacked on each other, as in Milestones 3 and 4. The plan of a part names its pull requests for good. The lists below are a first cut.

A part is planned just before it is built, because the parts before it change the code it builds on.

Two rules hold for every part:

- **Android stays whole.** After each part `./gradlew check` passes, no Android picture differs from its baseline, and the Android app does what it did before.
- **A gate comes first.** Parts 2 to 5 each start with a gate of `requirements.md`. A gate that fails stops the part. The numbers are reported, and the developer decides.

A module moves to shared code in the part that first shows it on iOS. So a part moves the code, keeps Android as it is and adds the iOS side in one go.

## Overview

| Part | Goal | Depends on | Size | Status |
|---|---|---|---|---|
| 1 | Koin in place of Hilt, on Android | Nothing | L | Done |
| 2 | The build makes two platforms, and the pure modules run on iOS | 1 | M | Done |
| 3 | The models on iOS: files, download and engine | 2 | L | Done |
| 4 | The encrypted database and the stores on iOS | 2. Built after 3, because both change `:shared` and the build | L | Done |
| 5 | Feed and Detail on the simulator | 4 | L | Done |
| 6 | Library, collections, panes and sheets on iOS | 5 | L | Done |
| 7 | Settings, the model screens and the test screen on iOS | 3 and 6 | L | Done |
| 8 | The final test and the docs | 1 to 7 | M | Done. AC-5 is missed and accepted, see `test-report-part-8.md` |

Parts 3 and 4 don't need each other. Part 3 comes first because its gate has the most unknowns, and its answer can change the scope of the milestone.

## Part 1: Koin in place of Hilt

Goal: the Android app is wired by Koin, with no Hilt left, and looks and behaves the same.

Build:
- A first pull request with the docs only: the new row for Milestone 5 in `docs/motif.md` and the new numbers of the later milestones.
- The new library Koin, for the app, the ViewModels of Compose and the WorkManager worker.
- The 4 Hilt modules become Koin modules. The 11 ViewModels, 3 of them with a nav key, are built by Koin. `ModelDownloadWorker` gets its parts from Koin.
- The domain modules lose `javax.inject`. A use case is a plain class.
- A test that builds the whole graph and fails on a missing binding.
- The convention plugin `motif.hilt` goes, with its rule that lets only one KSP task run at a time.
- Architecture rules: no file names Hilt, Dagger or `javax.inject`. The rules about entry builders and about use cases get their new words.
- The release build with R8: `smoke.yaml` once, because a missing keep rule only shows there. The start time on the vivo, measured once.

Leave out: Kotlin 2.5.0, any shared source set, anything for iOS.

Touches: every `impl` module, every `data` module, `:core:database`, the two domain modules with use cases, `:app`, `:architecture-tests`, `build-logic`, `gradle/libs.versions.toml`, `.claude/rules/conventions.md`.

Completes: AC-7.

Also shows, before its part: AC-8 for the Android graph, and AC-5 with a first number.

Hidden by: nothing to hide. The user sees no change.

Done when: `./gradlew check` passes with the 253 pictures unchanged, the thirteen flows pass on the emulators, and a search finds no Hilt in the project.

## Part 2: two platforms, and the pure modules on iOS

Goal: the build knows Android and iOS, the modules without Android code run their tests on the simulator, and an empty iOS app starts.

Gate G1 first: one module builds for both platforms, and its test runs on the simulator, with AGP 9.5.3 and Xcode 27.3.

Build:
- Kotlin stays at 2.4.21. Gate G1 passed with it on 27 December 2026, and gate G2 too.
- The new convention plugin `motif.shared.library`, and `motif.feature.api` on top of it. The Compose plugins come in part 5, with the first modules that use them.
- `:core:model`, the three domain modules, the five feature `api` modules and `:core:testing` as shared modules. Their tests move to the shared test folder and run on the computer and on the simulator.
- The ABI check of the `api` modules for both targets.
- The new module `:shared`, which makes the iOS framework, and the Xcode project `iosApp/` with one screen that shows a value from shared code.
- The architecture rules read the new source folders.
- The commands for iOS in `.claude/rules/conventions.md`: build, start on a simulator, tests.

Leave out: every module with Android code, Compose screens on iOS, the database, the engine.

Touches: `build-logic`, `settings.gradle.kts`, `:core:model`, `:domain:*`, `:feature:*:api`, `:core:testing`, `:shared` (new), `iosApp/` (new), `:architecture-tests`.

Completes: AC-12.

Also shows, before its part: AC-10 for the domain tests, and AC-9 for the moved modules.

Hidden by: nothing to hide. The iOS app is given to nobody.

Done when: `./gradlew check` runs the domain tests on the simulator and passes, and the empty iOS app starts on the iPhone 18 Pro simulator with one command.

## Part 3: the models on iOS

Goal: on the simulator, shared code downloads a model file, checks it, loads it and gets valid recipes from it.

Gate G2 first: the engine loads Gemma 4 E2B in the simulator and answers once. If it fails, the part still builds the files, the download and the stores, and the iOS app goes on without the model (decision 9 of the requirements).

Build:
- `:data:generation` as a shared module. The model list, the rules and limits of the download, the file check and the stores of the pick and of the run history are shared.
- For iOS: the connection, the private folder of the model files with its backup flag, the free space, the memory of the phone, and SHA-256.
- For Android: the connection, the worker and the notification stay in the Android source folder and do what they did. Shared code reaches them through the interfaces `ModelTransfer` and `DownloadJobs`, and the rules of one run are now shared, in `DownloadRun`.
- The engine for iOS behind `ModelEngine`: the C library of LiteRT-LM, called from Kotlin, on the CPU only. No Swift class was needed.
- DataStore for iOS, with its file path.
- The JSON file of the model list as a generated Kotlin constant, not as a shared resource.
- The download tests against the shared code, on the computer and on the simulator.
- One run of the benchmark in the simulator, with the model file copied in from `models/` on the Mac, and its result saved.
- Architecture rules: one file names the engine library, and one file opens a connection, for each platform, Swift files included.
- Four places for these rules, from the security report of part 2 ("For later parts"), before the first connection: `architecture-tests/build.gradle.kts` lists `**/*.swift` and `**/project.pbxproj` as inputs. `ProductionFiles.kt` reads Swift files and `iosApp/iosApp/`. The network rules look for the names of the classes of iOS, such as `NSURLSession` and `URLSession`, not for imports. The project file and each `.plist`, `.xcconfig` and `.entitlements` file hold no `NSAppTransportSecurity`, no team, no signing identity, no profile and no `get-task-allow`.
- The rule of AC-9 (`SharedCodeRulesTest`) also fails when a file for one platform (`.android.kt`, `.ios.kt`) of a domain module or of `:core:model` declares a class, an interface or an object. Until then it looks only at the folder and at the end of the name (problem 1 of the test report of part 2).

Leave out: the screens "Choose a model", "AI models" and the test screen (part 7), a download in the background, the daily worker.

Touches: `:data:generation`, `:domain:generation`, `:shared`, `iosApp/`, `:architecture-tests`, `build-logic`.

Completes: AC-29, AC-30, AC-32.

Also shows, before its part: AC-11 for the engine and the connection, and AC-27 for the model files.

Hidden by: nothing to hide.

Done when: the benchmark run in the simulator gives at least 8 valid recipes of 10, and the download tests pass on both platforms.

It has seventeen pull requests, 3a to 3k. The plan had eleven. 3e, 3f, 3g and 3h were cut further while building, and 3j2 holds the fixes of the security test. The reasons for the generated constant, for the CPU and for the other choices are under "Decisions to check" in [plan-part-3.md](plan-part-3.md).

## Part 4: the encrypted database and the stores on iOS

Goal: on the simulator, the designs and collections are read from and written to an encrypted Room database, and the Appearance picks are stored.

Gate G3 first: Room opens a database through the own SQLCipher driver in the simulator, and the file is not plain.

Build:
- `:core:database`, `:data:design` and `:data:settings` as shared modules. The entities, the DAOs, the database class, the repositories and the sample designs are shared.
- For iOS: SQLCipher for iOS as a native library, the own driver, the passphrase in the Keychain, the place of the database file with its backup flag.
- For Android: `EncryptedDriver` and `KeystorePassphraseCipher` stay as they are.
- The schema file stays one file for both platforms.
- The templates, `presets.json` and `tokens.json` as generated Kotlin constants, not as shared resources.
- The DAO tests on the simulator too. There is no migration test, because the schema is at version 1.
- One test that reads the start of the database file.
- The error screen logic for a database that can't be opened, with the Keychain item deleted.
- Architecture rules: who may name Room, SQLCipher, the Keystore and the Keychain.
- The database rules learn the Keychain (`platform.Security`) and the log calls of iOS, `NSLog` and `os_log`.

From part 3:
- **SQLCipher for iOS** can come in as the engine library did: a task in the pattern of `EngineLibrary.kt` (now `IosLibraries.kt`), with a pinned SHA-256 of the archive and one over all unpacked files, the headers as an input of the binding, a `.def` file with only the headers it needs, and, if the library is a dynamic one, a task of `:shared` that copies it into the app. `NetworkRulesTest` allows a download in the build only in `EngineLibrary.kt`, and `ModelRulesTest` allows only `litertlm.def`. Both need an entry for the second library.
- **`SharedCodeRulesTest`** names the shared modules and the iOS libraries of each. The three modules of this part and `platform.Security` have to go in, or the rules don't read them.
- **DataStore for iOS exists already,** with its folder and its backup flag, but inside `:data:generation` (`PreferencesDataStore.ios.kt`, `IosDevice.ios.kt`). A data module can't use another one, so the shared part needs a place of its own. `docs/motif.md` section 5 names `core/datastore` for it, which does not exist yet.
- **The backup flag goes on a folder, never on a file.** DataStore replaces its file at each write, and the flag would be gone.

Leave out: every screen. The error screen is drawn in part 5.

Touches: `:core:database`, `:data:design`, `:data:settings`, `:shared`, `iosApp/`, `:architecture-tests`, `build-logic`.

Completes: AC-25, AC-27.

Also shows, before its part: AC-26 by tests. Its screen comes in part 5.

Hidden by: nothing to hide.

Done when: a test on the simulator writes a design, reads it after the database was closed and opened again, and finds no `SQLite format 3` at the start of the file.

It has twelve pull requests, 4a to 4k. 4j2 holds the fixes of the security test. The reasons for the settings of the Keychain item, for the generated constants and for the other choices are under "Decisions to check" in [plan-part-4.md](plan-part-4.md).

## Part 5: Feed and Detail on the simulator

Goal: the iOS app shows Feed with the 10 sample designs and opens Detail, drawn by the same code as on Android.

Gate G4 first: Maestro sees and taps a Compose screen on iOS, and Roborazzi records one picture there.

Build:
- The Compose Multiplatform plugin, and new convention plugins for a shared Compose library and a shared feature `impl`.
- `androidx.graphics:graphics-shapes` stays held at 1.0.1 for Android, as since part 1. Compose Multiplatform 1.13.0 asks for 1.1.0, and 1.1.0 changes 105 of the 253 Android pictures.
- The question to osv.dev about the new libraries and versions that come with Compose Multiplatform.
- `:core:designsystem`, `:core:navigation`, `:core:render` and `:core:ui` as shared Compose modules. Texts, icons and the font move to Compose resources.
- `:feature:feed:impl` and `:feature:detail:impl` as shared modules, with their ViewModels and their tests.
- The shell in `:shared`: the navigation, the back stacks, the start screens and the Koin modules. `:app` and `iosApp/` only start it. The nav keys are listed for saving.
- For each platform: the "Dynamic" theme (Android only), the mode of the app, the clipboard, the back handling.
- The database error screen on iOS.
- The harness for iOS pictures, and the iOS twins of the 105 pictures of the five modules.
- `smoke.yaml`, `slider.yaml`, `slider-ends.yaml`, `blur.yaml` and `shuffle.yaml` with their iOS steps.
- The Android pictures keep their names. Their folder and the task names change.

From part 3:
- **Koin starts for real on iOS,** once, with `allowOverride(false)` as on Android. `SharedModules.kt` of `:shared` opens a Koin of its own for a moment and closes it again. It goes, with `sharedCodeProof()`. Two graphs at once would open the DataStore files twice, and DataStore does not allow that.
- **`resumeDownloads()` at every opening of the app,** as `MainViewModel` does on Android. On iOS nothing else goes on with a download that the end of the app cut off.
- **The model closes when the app goes to the background,** as `onAppWentToBackground()` does on Android.

From part 4:
- **The error screen must offer "Start fresh".** The Keychain item stays when the app is deleted, a damaged one too, so a new install does not repair it. Only `startFresh()` does (note 4 of the security report of part 4).
- **The database is closed before "Start fresh" when it is open.** `startFresh()` only deletes files and the item.
- **The flow of the error screen** needs a way to delete the Keychain item: `xcrun simctl keychain <simulator> reset`. It deletes the items of every app there, so not on a simulator of the developer.
- **A test binary that reaches `databaseModule`** must link SQLCipher, as the one of `:core:database` does.
- **The start text goes** with `SharedModules.kt`, also its line with the number of designs.

Leave out: Library, collections, the bar and the rail, panes, sheets, Settings and the model screens.

Touches: the four presentation `core` modules, `:feature:feed:impl`, `:feature:detail:impl`, `:shared`, `:app`, `iosApp/`, `.maestro/`, `:architecture-tests`, `build-logic`, `gradle/libs.versions.toml`.

Completes: AC-14, AC-15, AC-16, AC-17, AC-20, AC-26.

Also shows, before its part: AC-33 and AC-34 for its pictures and flows.

Hidden by: the iOS app has no bar yet, so Library can't be reached. Save in Feed and in Detail works, because it writes to the database of part 4.

Done when: the five flows pass on the iPhone 18 Pro simulator, the 105 iOS pictures are recorded and looked at, and the Android pictures are unchanged.

## Part 6: Library, collections, panes and sheets on iOS

Goal: the iOS app has its bar or rail, Library with "Saved" and collections, the sheet "Add to collection", and two panes on an iPad.

Build:
- `:feature:library:impl` as a shared module, with its ViewModels and tests.
- The rest of the shell in `:shared`: the navigation suite, `PaneScenes.kt` and `SheetScenes.kt`.
- The iOS twins of the 80 pictures of Library and of the shell.
- `save.yaml`, `collections.yaml` and `panes.yaml` with their iOS steps. `panes.yaml` runs on the iPad Pro 13-inch simulator.
- A turn of the iPhone and of the iPad, once, for AC-23.
- The field for the name of a collection keeps its limit of 30 characters on iOS, also for a pasted text, because the name check is slow there for a very long name (note 3 of the security report of part 2).

From part 5:
- **"Start fresh" with two windows on the iPad.** Each window checks only its own state, so a second one could delete the database while it is open. Close this before the iPad work (note 3 of the security report of part 5).
- **A rule against log lines in the features.** A planted `println(prompt)` in Detail was not found (note 4). Three smaller gaps of the rules go with it: a logger for Koin on iOS, a nav key imported with `as`, and reading the clipboard (note 5).
- **Names of collections are the first text that users type on iOS.** Search for them in the log, in the saved states and in the pictures that iOS keeps of the last screen.
- **`slider-ends.yaml` on Android** failed once on `Motif_No_Model` and passed on the `Pixel_10_Pro_XL`: the panel was scrolled less than its fixed heights expect. Run it again on `Motif_No_Model`. If it fails, let it find the "Hue" slider by its name.
- **A cell of Feed in landscape** is missing from the accessibility tree of iOS until its title is scrolled into view. Try it with VoiceOver, and look whether Library does the same.

For the part that lets users type their own requests on iOS: iOS keeps a picture of the last screen in the container of the app, not encrypted, and "Start fresh" does not delete it (note 2). Decide then whether the app covers the screen when it goes to the background.

Leave out: Settings, the model screens, the test screen.

Touches: `:feature:library:impl`, `:shared`, `:app`, `iosApp/`, `.maestro/`, `:architecture-tests`.

Completes: AC-18, AC-19, AC-22, AC-23.

Hidden by: the iOS app has no way to Settings yet.

Done when: the three flows pass on the simulators, the 80 iOS pictures are recorded and looked at, and the Android pictures are unchanged.

## Part 7: Settings, the model screens and the test screen on iOS

Goal: the iOS app has Settings with Appearance and "AI models", "Choose a model" as its first screen, and the test screen in the debug build.

Build:
- `:feature:settings:impl` and `:feature:benchmark:impl` as shared modules, with their ViewModels and tests.
- For each platform: the question about notifications (Android only), the texts of a model card, the screen that stays on during a benchmark.
- The model code of part 3 behind the screens: a download from the card, the pick, the delete.
- The iOS twins of the 64 pictures of Settings and of the test screen.
- `appearance.yaml`, `ai-models.yaml`, `choose-model.yaml`, `model-benchmark.yaml` and `engine-reuse.yaml` with their iOS steps.
- One real download of the smallest model in the simulator, left halfway once.
- The graph test of part 1, for the iOS graph too.

From part 3:
- **The words of AC-28, before this part is judged by it.** It asks that the card says "Ready" after the download. The first downloaded model is picked at once, so its card says "In use", and only another ready model says "Ready". Android does the same. The developer decides about the words (problem 2 of the test report of part 3).
- **The time of the file check.** SHA-256 of the 2.48 GB took 49.5 seconds in a debug test on the simulator. Measure the release build. If it is too slow, the check gets a form of its own for iOS.
- **The free space.** The check keeps 500 MB spare, and the engine writes a cache of 788 MB at the first load. Decide whether the check counts it.
- **One real download over `https`.** Every download test on iOS used a server on the Mac with `http`.
- **The end of the app halfway through a download,** with the real app. So far a test plays it.
- **Without Wi-Fi** the card shows "downloading" for the first moment after a tap on Download, then "waiting for Wi-Fi". Look whether it can be seen, and decide.
- **The raw reason of a failed load** holds the path of the model file. No screen of the release app shows it. Today only the test screen of the debug build does.

From part 6:
- **The log rule reads only the screens.** A planted `println(name)` in `:data:design`, `:domain:design`, `:app` and `:core:designsystem` was not found. Let the rule read all production code, and allow only the two `LiteRtModelEngine` files (note 2 of the security report of part 6).
- **Three smaller gaps of the rules** go with it: reading the clipboard with `LocalClipboard`, a nav key by its full name or by a wildcard import, and `allowOverride(true)` in `MotifApplication.kt` of `:app` (note 3).
- **`engine-reuse.yaml` and `model-benchmark.yaml` on Android** were not run in the final test of part 6, because the emulator with the model file was in use. Part 6 changed no code of the models.
- **Old result folders** stay in `build/` after a module becomes shared, also with `--rerun-tasks`. Leave `testDebugUnitTest` and `roborazzi/debug` of that module out when the tests are counted.

Leave out: a download in the background, the notification on iOS.

Touches: `:feature:settings:impl`, `:feature:benchmark:impl`, `:data:generation`, `:shared`, `iosApp/`, `.maestro/`, `:architecture-tests`.

Completes: AC-8, AC-9, AC-10, AC-11, AC-13, AC-21, AC-24, AC-28, AC-31.

Hidden by: nothing to hide. After this part the iOS app holds everything of Milestone 4.

Done when: the five flows pass on the simulator, the 64 iOS pictures are recorded and looked at, a search finds no module outside `:app` and `:architecture-tests` that is Android only, and the Android pictures are unchanged.

## Part 8: the final test and the docs

Goal: both apps are proven from scratch, and the docs describe two platforms.

Build:
- Every check from scratch: the unit, screenshot and architecture tests on both platforms.
- The thirteen flows on the Android emulators and the thirteen on the iOS simulators.
- On Android: the build installed over a build of Milestone 4 on `emulator-5554`, and on the vivo the frame times, the start time and the size of the release APK.
- The security test of the iOS app.
- The docs: `docs/motif.md` (decisions, "Still open", progress, one line for the iOS side of each later milestone), `docs/project-overview.md`, `.claude/rules/conventions.md`, and `.claude/rules/preferences.md` if the developer agrees.
- The list of what no simulator can show, under "Not verified" in the test report and in "Known gaps".

From part 3:
- **The words of AC-1.** It reads as if `./gradlew check` compared the pictures. Only `./gradlew verifyRoborazziDebug` does, so AC-1 needs both runs, and the developer decides about its words.

From part 7:
- **The release build of the iOS app for the iPhone,** from a clean state. In part 7 the one for the simulator took 5 to 6 minutes, and Gradle warned that its memory was full.
- **A rule for the test screen.** Nothing holds that it stays out of the release: `showDeveloperTools = true` passed all rules. One rule: the two start files name `Platform.isDebugBinary` and `FLAG_DEBUGGABLE` (note 1 of the security report of part 7).
- **Rarer ways past the rules:** a nav key with another name, `rememberKoinModules`, and `openUri`, for which a rule is due before Create (note 2).
- **The swipe from the left edge** was tried by hand in part 5 only. Try it once more on the final app.
- **An almost full phone on iOS.** Nobody saw the card "Not enough space" there, and nobody knows what the engine does without room for its cache. A small disk image as the place of the files could show it.
- **The iOS app has no icon.** The home screen shows the empty grid of Xcode. The developer decides whether it gets one in this milestone.
- **Whole numbers on Android** in Library, Detail and `:core:ui` have the digits 0 to 9 in every language since parts 5 and 6, before that the digits of the phone. The developer decides whether to change it back, as Settings did.

Leave out: new code, except fixes that the tests ask for.

Touches: `docs/`, `.claude/rules/`, `.maestro/`, `scripts/`.

Completes: AC-1, AC-2, AC-3, AC-4, AC-5, AC-6, AC-33, AC-34, AC-35, AC-36, AC-37.

Hidden by: nothing to hide.

Done when: the test report and the security report of the milestone say ready.

## After Milestone 5

Milestone 5 has no real iPhone and gives the app to nobody. These points wait for the first iPhone and for the App Store:

- **The engine on an iPhone:** the GPU, the memory, the speed and the size of the release app. The code uses the CPU only until then.
- **The signature.** The library of the engine for the iPhone has none, also not one of Google. The first signed build has to sign it together with the app, and SQLCipher too, which so far has only the signature that it came with. The files of a signature (`*.p12`, `*.mobileprovision`, `*.cer`) and a key for App Store Connect (`*.p8`) are in `.gitignore`, and `IosProjectRulesTest` finds a team in every settings file of Xcode. The security test has to look at the signature of the library and at the entitlements of that build.
- **Mobile data and a personal hotspot.** The settings refuse both, but a simulator has neither.
- **The backup of iOS.** The flags are set and read back. No backup was made. Look into one of the first signed build, and restore it.
- **The Keychain while the phone is locked,** with the first signed build. The item can be read after the first unlock. It was not tried on the simulator.
- **A page "Licenses", before the app is given to anybody,** TestFlight included. The library of the engine is under the Apache License 2.0 and brings the notices of 160 other parts. The files are inside the app, but no screen shows them. SQLCipher has a licence in the style of BSD, which asks for its notice in the app too. Whether the Android app needs the same was not checked.
- **The App Store:** a privacy manifest, which neither the app nor the library of the engine has. SQLCipher brings its own. The app names functions for the free space and for the times of files, for which the store probably asks a reason. Compose brings the camera class of iOS into the app, and the store may ask for a text about the camera. The app never uses it. Both are general knowledge and were not tried (notes 1 and 3 of the security report of part 8).

These points wait for Create (Milestone 7), when a user of a release can load a model and write to it:

- **A prompt that is too long** fails on iOS with the reason "out of memory", because the library gives the same status for both. Limit the length of the request before it is sent, and do not tell the user that the memory is full on this status alone (note 4 of the security report of part 3).
- **The engine ends the whole app when its cache has no room.** This is the first step of Milestone 7, decided by the developer on 29 December 2026. The library calls `abort`, so no code of the app can catch it. A finished cache needs no room and a half written one does, and nothing tells them apart today. Android and a GPU were not tried. The probe of part 8 has the details (`plan-part-8.md`).
- **The picture of the last screen** that iOS keeps is not encrypted. Decide whether the app covers it before it shows the text of a user (note 2 of the security report of part 8).

One point has no milestone yet:

- **The cold start on the vivo** has a median of 420 ms, over the limit of 300 ms. The build of Milestone 4 had 418.5 and 410 ms in the same session and 258 ms on 27 December 2026. Why the phone is slower since then is not known.

## What each criterion belongs to

| Part | Completes | Shows before its part |
|---|---|---|
| 1 | AC-7 | AC-5, AC-8 |
| 2 | AC-12 | AC-9, AC-10 |
| 3 | AC-29, AC-30, AC-32 | AC-11, AC-27 |
| 4 | AC-25, AC-27 | AC-26 |
| 5 | AC-14, AC-15, AC-16, AC-17, AC-20, AC-26 | AC-33, AC-34 |
| 6 | AC-18, AC-19, AC-22, AC-23 | AC-33, AC-34 |
| 7 | AC-8, AC-9, AC-10, AC-11, AC-13, AC-21, AC-24, AC-28, AC-31 | AC-33, AC-34 |
| 8 | AC-1, AC-2, AC-3, AC-4, AC-5, AC-6, AC-33, AC-34, AC-35, AC-36, AC-37 | |

## Decisions to check

- **The gates sit inside parts 2 to 5, not in front of part 1.** Decided by the developer on 27 December 2026 (decision 13 of the requirements). So part 1 is built before any risk of iOS is known. Part 1 also has a use without iOS: it ends the pin of Kotlin 2.4.21.
- **Eight parts.** The skill for parts aims at two to six. Milestone 3 had eight. Parts 5, 6 and 7 could be one part, but it would move four feature modules and record 253 pictures in one go.
- **Shuffle and locks are in part 5,** because they live in Detail. Collections are in part 6.
- **A module moves when iOS first needs it.** The other way is to move every module first and add iOS after. Then the first iOS screen comes late, and gates G2 to G4 too.
