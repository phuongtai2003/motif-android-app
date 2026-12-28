# Milestone 5: Compose Multiplatform, the app on iOS

Status: Clarified

## Summary

Today Motif is an Android app. Its 24 modules hold 276 Kotlin files, and its screens are written in Jetpack Compose.

After this milestone the same code builds two apps: the Android app, which looks and behaves as it does today, and an iOS app that holds everything built up to Milestone 4. That is Feed, Detail, Library with collections, lock and shuffle, Settings with Appearance and "AI models", the model download, the engine and the test screen. The screens, the ViewModels, the domain rules and most of the data code are written once, in Compose Multiplatform and Kotlin Multiplatform.

It is for the developer, who is the app's only user. The developer asked for it on 27 December 2026. It goes in as a new Milestone 5, before more Android-only code is written. Today's Milestones 5 to 11 move up by one.

The iOS app is proven on the simulator only. The developer has no iPhone to test on and no Apple developer account. What only a real iPhone can show is listed under "Out of scope".

## Flow

Main path, on an iPhone simulator:

1. The developer runs one command on the Mac. It builds the iOS app, installs it on the simulator and starts it.
2. The app shows "Choose a model" with the five models, as on Android. "Not now" leads to Feed.
3. Feed shows the 10 sample designs in the grid, with the bar for Feed and Library below.
4. A tap on a design opens Detail. A slider changes the design and the prompt. The glass panels of a template show blur.
5. The user saves a design, puts it into a collection, locks the colors and taps Shuffle. Everything behaves as on Android.
6. In Settings the user picks a theme and a mode in Appearance, and downloads a model in "AI models".
7. In the debug build the test screen loads the model and makes 10 recipes.
8. The user closes the app and opens it again. The saved designs, the collections, the picks and the model file are still there.

Other paths:

- **Android:** nothing changes for the user. A build of this milestone that is installed over a build of Milestone 4 keeps every saved design, collection, pick and model file.
- **iPad, 840 dp and wider:** a rail, and Feed or "Saved" beside Detail, as on an Android tablet.
- **Back on iOS:** the back button of a screen, or a swipe from the left edge.
- **"Dynamic" theme:** it needs the wallpaper colors of Android, so the lists on iOS do not offer it.
- **Download on iOS:** it runs while the app is open. When the user leaves the app, it pauses, and it goes on from the same place when the app is opened again.
- **The database can't be opened on iOS,** for example because its key is gone from the Keychain: the same error screen as on Android, with "Try again" and "Start fresh".
- **A gate fails** (see "Feasibility"): the part stops, the numbers are reported, and the developer decides.
- **The engine gate fails:** the iOS app goes on without the model. Its model screens, "Choose a model", "AI models" and the test screen, stay hidden on iOS, and AC-13, AC-24, AC-28, AC-30 and AC-31 are open for iOS until the milestone of Create tries the engine again.

## Acceptance criteria

**Android stays as it is**

- AC-1 Given the finished milestone, when `./gradlew check` and then `./gradlew verifyRoborazziDebug` run from scratch, then every unit, screenshot and architecture test passes, and each of the 253 Android pictures matches the baseline it had at the end of Milestone 4.
- AC-2 Given the final code, when the thirteen Maestro flows run on the Android emulators, then all pass, the release build with R8 among them.
- AC-3 Given a device with saved designs, a collection, own Appearance picks, a picked model and its file from the build of Milestone 4, when the build of this milestone is installed over it, then all of them are still there.
- AC-4 Given the release build with R8 on the vivo V2352A, when "Blur" is dragged and Feed is scrolled, then each draws at least 90% of its frames within 32 ms.
- AC-5 Given the release build on the vivo V2352A, when the app is started cold six times, then the median with the database is at most 300 ms (258 ms after Milestone 4).
- AC-6 Given the release build, when its APK is measured, then it is at most 85 MB (about 77 MB after Milestone 4).

**Injection**

- AC-7 Given the whole project, when the architecture tests run, then no file names Hilt, Dagger or `javax.inject`.
- AC-8 Given a class that Koin must build and that has no binding, when the tests run, then a test fails, for the Android graph and for the iOS graph.

**Shared code**

- AC-9 Given every module except `:app` and `:architecture-tests`, when it is built, then it compiles for Android, for the iPhone and for the iOS simulator. An architecture rule fails when a screen, a ViewModel, a use case or a domain model is outside the shared source set.
- AC-10 Given the tests of the domain modules and of the ViewModels, when `./gradlew check` runs on the Mac, then they run on the computer and on the iOS simulator, and pass on both.
- AC-11 Given the architecture rules of today, when the architecture tests run, then they read every source set. For iOS they also fail when a second file names the engine library or opens a connection, Swift files included.
- AC-12 Given a changed nav key of a feature `api` module, when `./gradlew check` runs without a new dump, then `checkKotlinAbi` fails, for the Android and the iOS target.

**The iOS app on the simulator**

- AC-13 Given a new install, when the app starts, then "Choose a model" lists the five models, and "Not now" leads to Feed with the 10 sample designs and the bar with Feed and Library.
- AC-14 Given Feed, when the user opens a design and moves a slider, then the design and the prompt change. The back button and a swipe from the left edge both lead back to Feed.
- AC-15 Given a template with glass panels, when one picture with blur and one without are taken on the simulator, then the blur is seen.
- AC-16 Given Detail, when a drag starts on the end of a slider at the edge of the screen, then the slider moves and the app stays in Detail.
- AC-17 Given Detail, when the user taps the copy button, then the prompt is on the clipboard of iOS.
- AC-18 Given a saved design, when the app is closed and opened again, then the design is in "Saved", and the tag chips filter it.
- AC-19 Given a design that is put into a collection through the sheet "Add to collection", when the app is restarted, then it is still there. It stays saved when the collection is deleted, and the app asks before a design leaves its collections.
- AC-20 Given Detail with locked colors, when the user taps Shuffle, then the colors stay and the prompt changes. With everything locked the app says "Everything is locked".
- AC-21 Given Appearance, when the user looks at the two theme lists, then each has the four own themes and no "Dynamic". A picked theme and mode change the look at once, the icons of the status bar included, and are still picked after a restart.
- AC-22 Given an iPad simulator with a window of 840 dp or wider, when the app shows Feed or "Saved", then a rail is at the side, Detail is beside the list, and the first design is selected by itself.
- AC-23 Given an iPhone or iPad simulator, when it is rotated, then the selected design, the edited values, the locks and the scroll place stay.
- AC-24 Given the debug build, when the user opens Feed, then the test screen can be reached. Given the release build, then it can't, as on Android.

**The database on iOS**

- AC-25 Given the app after its first start, when the database file in the app's container is read, then it does not start with `SQLite format 3`, and the app opens it again after a restart.
- AC-26 Given the passphrase of the database, when the container, the log and the Keychain are read, then it is only in the Keychain, as an item that stays on this device. Given the item is deleted, then the app shows the error screen and deletes nothing before "Start fresh".
- AC-27 Given the database, the DataStore files and the model files, when their backup flag is read, then each is left out of the backup of iOS.

**The models on iOS**

- AC-28 Given "AI models", when the user taps Download on the smallest model, then the file comes into the private folder of the app and the card says "In use", or "Ready" when another model is picked. Given the user leaves the app halfway and comes back, then the download goes on from the same byte. A file with a wrong SHA-256 is never "Ready".
- AC-29 Given the download tests of today (a new download, a resume, a server that ignores the range, a connection that ends early, a wrong SHA-256, too little space), when they run against the shared download code, then they pass on the computer and on the iOS simulator.
- AC-30 Given Gemma 4 E2B in the simulator, when the benchmark makes 10 recipes, then at least 8 are valid, with one retry allowed. The times are saved to a file. They do not count, because the simulator uses the Mac.
- AC-31 Given a loaded model, when 60 seconds pass without a request, then the engine closes. A second run before that finds the model loaded.
- AC-32 Given phones with 12, 8, 6, 4 and 3 GB of memory, when the model list is built on iOS, then the mark "Recommended" follows the same table as on Android.

**Tests and docs**

- AC-33 Given each of the 253 Android pictures, when the iOS screenshot tests run, then a picture of the same name is drawn on the iOS simulator and matches its own baseline. Each new picture is looked at once. A picture of something that iOS does not have, such as "Dynamic", is named in the test report.
- AC-34 Given each of the thirteen flows, when its iOS run starts on a simulator, then it passes with the same checks. Where a step is for Android only, such as the Back key or `adb`, the flow has a step for iOS.
- AC-35 Given the iOS app, when the security test of the milestone ends, then its report covers the Keychain, the files and the backup, the network and the log, and says ready.
- AC-36 Given `.claude/rules/conventions.md`, when the developer reads the command table, then it holds the commands for iOS: build and start on a simulator, the tests, the screenshots and the flows.
- AC-37 Given `docs/motif.md`, `docs/project-overview.md` and the rules, when the milestone ends, then they describe two platforms: the decisions, the new Milestone 5, the new numbers of the later milestones, and for each later milestone one line that says what its iOS side needs.

## Constraints

- **Simulator only.** No iPhone and no Apple developer account. Nothing is signed. The target for a real iPhone only has to compile.
- **The Mac.** Apple silicon with Xcode 27.3. The iOS tests run only on a Mac, so `./gradlew check` needs Xcode from this milestone on.
- **One look.** The iOS app has the Material look of the Android app. No native iOS bars or controls.
- **Android data survives.** The paths of the database, the DataStore files and the model files on Android do not change, and the schema of the database stays at its version.
- **Rules.** The three layers, the `api` and `impl` split, the testing budget and the "Do not build" list of `docs/motif.md` stay as they are. Simulator time counts as device time.
- **Privacy.** As on Android: no network use except the model download, no analytics, and nothing in a backup.
- **No new feature.** A screen does on iOS what it does on Android, and nothing more.

## Feasibility

**Verdict: feasible if four gates pass.** Each gate is the first step of its part. A gate that fails stops the part.

| Gate | Question | Part |
|---|---|---|
| G1 | Does a module build for Android and iOS, and does its test run on the simulator, with AGP 9.5.3 and Xcode 27.3? | 2 |
| G2 | Does the model engine load Gemma 4 E2B in the simulator and answer once? | 3 |
| G3 | Does Room open a database through an own SQLCipher driver in the simulator, with a file that is not plain? | 4 |
| G4 | Does Maestro see and tap a Compose screen on iOS, and does Roborazzi record a picture there? | 5 |

G1 and G2 passed on 27 December 2026 and G3 on 28 December 2026. G4 passed on 28 December 2026 (part 5). The answers are in the plans of the parts.

Pages were read on 27 December 2026. "Not checked" means no page or code proved it.

| Need | What we found | Verdict |
|---|---|---|
| Compose on iOS | Compose Multiplatform 1.13.0 is stable. It is built on Compose 1.13.0 and Material 3 1.5.0, the versions the app resolves today | OK |
| The toolchain | The Kotlin table lists AGP up to 9.3.1 for Kotlin 2.4.21 and up to 9.4.1 for Kotlin 2.5.0, and Xcode 26.4 and 27.0. The project has AGP 9.5.3 and Xcode 27.3, above both | Risk, G1 |
| Android library modules | With AGP 9 a shared module uses `com.android.kotlin.multiplatform.library`. It has one variant, and its computer tests live in `src/androidHostTest`. The app module can't be shared, so `:app` stays an Android app | OK. Task names and folders change |
| Expressive Material | `LoadingIndicator` and `MaterialShapes` are in the shared API and still experimental, as today. `androidx.graphics.shapes` on iOS: not checked | Risk, small |
| Navigation 3, panes, bar and rail | JetBrains publishes Navigation 3 1.2.0, `adaptive-navigation3` 1.3.0 and the navigation suite 1.13.0 for iOS. Nav keys must be listed by hand for saving, because iOS has no reflection. A swipe from the left edge goes back | OK |
| Slider ends on iOS | Whether an area can be kept free of the back swipe: not checked | Risk for AC-16 |
| Blur | Haze 2.3.0 names full support for iOS | OK |
| Room on iOS | Room 3.0.3 supports iOS. There a DAO function must be `suspend` or return a `Flow`. Every function of `DesignDao` and `CollectionDao` is one of the two | OK |
| Encrypted database on iOS | Zetetic and AndroidX have no SQLCipher driver for Room on iOS. The developer chose an own driver, and it works in the simulator. `EncryptedDriver` and the place of the passphrase in `:core:database` are what differs | OK, G3 passed |
| Key of the database | The Android Keystore has no twin in shared code. The iOS Keychain holds the passphrase. It works in the real app on the simulator, and not in a test binary | OK |
| DataStore | 1.3.0 supports iOS, with a path that the app gives | OK |
| Injection | Hilt has no iOS support and no date for it. Koin 4.2.2 supports iOS. It finds a missing binding at run time, so AC-8 asks for a test. 11 ViewModels, 38 files with `@Inject`, 4 Hilt modules and 1 worker change | OK |
| Download | `ModelTransfer` uses `HttpURLConnection`, and `ModelDownloadWorker` uses WorkManager. Both are Android only. iOS gets its own connection code, and the rules and limits move to shared code | OK |
| Engine | LiteRT-LM has a Swift package, 0.21.0 as on Android, marked "Early Preview". Its Swift classes can't be called from Kotlin: none is open to Objective-C. Its C library `CLiteRTLM.xcframework` ships nine headers and a slice for the arm64 simulator. Users report that they call it from Kotlin, one of them with 0.21.0. Google has not tried that. `ModelEngine` in `:domain:generation` has no Android type, so iOS can get its own implementation | Risk, G2 |
| Engine in the simulator | Users report that the simulator runs the CPU backend only, and that the GPU backend fails there. One report names a failure with a small token limit. For 0.21.0: not checked | Risk, G2. The GPU on iOS can't be shown |
| Downloader of the engine | The C library holds `model_sync.h`, a downloader of its own, as the Android library does. The network rule must forbid it on iOS too | OK |
| Model files | The docs use the same `gemma-4-E2B-it.litertlm` for iOS. The five files are on the Mac in `models/` | OK |
| Texts, icons, font | 234 uses of `R.string`, 4 plurals, 20 vector drawables and one variable font move to Compose resources. An open bug report names a crash with a variable font on iOS (CMP-10171) | Risk, small |
| Android screenshot tests | Robolectric tests of shared composables run from the Android test folder. The task becomes `verifyRoborazziAndroidHostTest` | OK |
| iOS screenshot tests | Roborazzi for iOS is experimental. Each picture needs its file name, and a test sets the size itself, not Robolectric | Risk, G4 |
| Flows on iOS | Compose gives a test tag to iOS as an accessibility id, which Maestro reads. Maestro names no support for Compose Multiplatform, and reports differ | Risk, G4 |
| Architecture rules | Konsist reads source sets as folders. It can't read Swift, so a plain text check covers Swift files | OK |
| ABI check | The Kotlin plugin supports shared modules. It is experimental, and its settings differ in Kotlin 2.5.0 | Risk, small |
| Domain code | No `java.*` import in `:core:model` and `:domain:*`. 11 files import `javax.inject` | OK |
| Data code | 20 files of the data layer import `java.io`, `java.net`, `java.security` or `java.time` | OK. Work, no blocker |

## Tech choices

New libraries are marked. Each needs the developer's yes.

| Decision | Options | Recommended | Why |
|---|---|---|---|
| UI toolkit | Compose Multiplatform 1.13.0 | It (new) | Asked for by the developer |
| Injection | Metro, Koin, kotlin-inject | Koin 4.2.2 (new) | Decided by the developer |
| Kotlin version | Stay on 2.4.21, or 2.5.0 | 2.5.0, when G1 needs it | Hilt was the reason for 2.4.21. Xcode 27 is listed for 2.5.0 only |
| Android plugin of shared modules | Old library plugin with an opt-in, or the new one | `com.android.kotlin.multiplatform.library` | The old way ends with AGP 10 |
| Shell of both apps | Keep it in `:app`, or a new shared module | A new module `:shared` (name assumed) with the navigation, the scenes and the Koin modules. `:app` and the Xcode project `iosApp/` only start it | An Android app module can't be shared |
| Database driver on iOS | Own driver, community driver, iOS file protection | Own driver over SQLCipher for iOS (new, native) | Decided by the developer. Same file format as on Android |
| Passphrase on iOS | A Keychain item, or a key in the Secure Enclave | A Keychain item for this device only | Works in the simulator. No passphrase file is needed |
| Files in shared code | okio, kotlinx-io | okio (new as a named library) | DataStore for iOS already brings it |
| Connection on iOS | `NSURLSession` in iOS code, or Ktor on both | `NSURLSession`. Android keeps its code | The Android download is security tested. No new library |
| Engine on iOS | The C library called from Kotlin, or an own Swift class that wraps the Swift package and is handed to Kotlin | The C library from Kotlin (new, native: `CLiteRTLM.xcframework` 0.21.0). The Swift class only if G2 fails with it | No Swift code of our own, and Konsist can check who names the library |
| JSON files of the data layer | Compose resources, own loaders for each platform, or a generated constant | Generated constants: the model list since part 3, the templates, the wording and the presets since part 4 | The files are needed before the Compose plugin comes in part 5, and the tests read them on both platforms |
| iOS pictures | Roborazzi for iOS | It (new: `roborazzi-compose-ios`, and 1.84.0 in place of 1.82.0) | Decided by the developer |
| iOS flows | Maestro with steps for each platform, or XCUITest | Maestro | The thirteen flows exist |

Libraries that leave: Hilt, its Gradle plugin, `hilt-work`, `hilt-lifecycle-viewmodel-compose` and `javax.inject`.

## Out of scope

- Everything that needs a real iPhone: signing, the engine on the GPU, the speed and the memory of the engine, the memory limit of iOS for one app and the entitlements that raise it, frame times, and the file protection of a locked phone.
- The App Store and TestFlight.
- A download that goes on while the app is closed, and a notification for it.
- Detail around the fold of a foldable iPhone. The app treats it as a window of its size.
- A look or a control of iOS itself, and VoiceOver. TalkBack was not tested either.
- The state of a screen after iOS ended the app. It starts at Feed.
- Desktop and web.
- The iOS side of the later milestones, such as the daily worker and the sign-in. Each is planned in its milestone. This milestone only writes one line for each into the brief.
- Any change of what the Android app does.

## Assumptions

- The bundle id is `dev.taiphuong.motif`.
- The flows run on the iPhone 18 Pro simulator, and the panes flow on the iPad Pro 13-inch simulator.
- The Keychain and the backup flag behave in the simulator as on a phone.
- The mark "Recommended" on iOS uses the memory of the phone, as on Android. An iPhone gives one app less than that. Without a device the right table for iOS is not known.
- The 253 pictures are counted from the baseline folders on 27 December 2026.
- Baselines of iOS can change with a new Xcode or a new Compose Multiplatform. Then they are recorded again and looked at.

## Open questions

None.

## Decisions

Answers of the developer on 27 December 2026.

1. The port is a new Milestone 5, now. Today's Milestones 5 to 11 move up by one.
2. The iOS app is tested on the simulator only.
3. The first iOS version holds everything built up to Milestone 4, the model download and the engine included. The engine is checked early, as a gate.
4. The iOS app has the same Material look.
5. Koin replaces Hilt on both platforms.
6. The database on iOS is encrypted with SQLCipher through an own driver, with the key in the Keychain.
7. The model download on iOS runs in the app, with resume.
8. iOS gets a second set of screenshot baselines.
9. When the engine gate fails, the iOS app goes on without the model, with its model screens hidden.
10. The limits for Android are right: a cold start of at most 300 ms on the vivo (AC-5) and a release APK of at most 85 MB (AC-6).
11. The lowest iOS version is 18.0.
12. The last part may change `.claude/rules/preferences.md` for two platforms. The developer reviews the lines in its pull request.
13. Part 1 is built first, so the gates stay inside parts 2 to 5. The developer asked for part 1 on 27 December 2026.
14. The engine on iOS runs on the CPU only until there is a real iPhone, because the GPU backend ends the app in the simulator. The build downloads the engine library for iOS and checks its pinned SHA-256 (approved with the plan of part 3).
15. SQLCipher for iOS comes in the same way: the build downloads it and checks two pinned sums. The JSON files of the data layer are generated constants, not Compose resources (approved with the plan of part 4 on 28 December 2026).
16. The words of AC-28 and AC-24 follow what the Android app does: the first downloaded model is picked at once and says "In use", and the test screen is reached from Feed. On iOS the free-space check counts the size of the model file once more, as room for the cache of the engine (approved with the plan of part 7 on 28 December 2026).
