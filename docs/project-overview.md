# Project overview

The app has three layers: presentation, domain and data. Presentation and data depend on domain. All modules except `:app` and `:architecture-tests` are shared for Android and iOS. What the app does and what comes next: [motif.md](motif.md). Where each screen, rule and file is: [CLAUDE.md](../CLAUDE.md).

## Modules

```mermaid
graph TD
    app[":app, iosApp/"] --> shared[":shared"]
    shared --> impl[":feature:x:impl"]
    shared --> data[":data:x"]
    impl --> api[":feature:x:api"]
    impl --> ui[":core:ui, render, designsystem, navigation"]
    impl --> domain[":domain:x"]
    ui --> domain
    data --> domain
    data --> storage[":core:database, datastore"]
    domain --> model[":core:model"]
    api --> model
```

| Module | What it holds |
|---|---|
| `:app` | Android start: Koin, WorkManager, `MotifActivity` |
| `iosApp/` | Xcode project with the app (`MotifApp.swift`), shared widget files (`MotifShared/`) and the `MotifWidget` extension (`MotifWidget/`), sharing App Group `group.dev.taiphuong.motif` |
| `:shared` | What both apps start with: `MotifApp`, first screen, database error, back stacks, bar and rail, panes, sheets, the list of Koin modules, the iOS framework |
| `:feature:onboarding` | Welcome, five steps, "Here's your taste". Tastes with its four screens and "Start over", which Settings opens |
| `:feature:feed` | Grid with type bar, Quick mix and Load more, and the last page of the reel |
| `:feature:create` | A typed request, read and made into a saved design |
| `:feature:detail` | The reel with its prompt sheet, and Customize: one design with its controls, prompt, locks, Shuffle and Remix |
| `:feature:library` | Saved, Collections, History, a collection, the sheet Add to collection |
| `:feature:practice` | A design to describe, and what the guess named and left out |
| `:feature:settings` | Settings, Appearance, AI models, Choose a model |
| `:feature:widget` | Home screen widgets on Android and iOS, the sheet for a countdown, for a city and for adding by hand |
| `:feature:benchmark` | The test screen for the models, debug only |
| `:domain:design` | Recipes, manifests, tokens, presets, validation, prompt compiler, shuffle, collections |
| `:domain:generation` | Models, `ModelSession`, recipe prompt and parser, `FillFeedPage`, the nightly designs |
| `:domain:practice` | Reading and scoring a guess, the average of past guesses, the pick of the next design |
| `:domain:settings` | Appearance |
| `:domain:taste` | Tastes, `ComboPicker`, the plan of a page, `AddQuickMix` |
| `:domain:widget` | Home screen widgets, page keys, days left, drawing ahead, `AddWidget`, `KeepWidgetsRight`, the weather of an hour, `KeepForecastsFresh` |
| `:data:design` | Designs and collections in Room, the JSON assets |
| `:data:generation` | `models.json`, downloads, the engine of each platform, the nightly job of each platform |
| `:data:practice` | Past guesses in Room, without their text |
| `:data:settings` | Appearance in DataStore |
| `:data:taste` | Picks, answers and what the app learned about themes, styles and tones, in Room. Sliders and the step of onboarding in DataStore |
| `:data:widget` | Home screen widgets, their drawn pages and their forecasts in `files/widgets/` on Android and `widgets/` inside App Group `group.dev.taiphuong.motif` on iOS (excluded from backup). Cities and forecasts from Open-Meteo |
| `:core:model` | Small types that several domains share |
| `:core:database` | Encrypted Room database, DAOs, passphrase |
| `:core:datastore` | `SavedPreferences`, which reads and saves DataStore values and goes on after a read error, and the folder of the files on iOS |
| `:core:designsystem` | Theme, font, icons, shared components, blur |
| `:core:render` | Draws a recipe, and the templates |
| `:core:ui` | Grids of designs, cells, "Remove from saved?" |
| `:core:navigation` | `Navigator` |
| `:core:testing` | Fakes and fixtures |
| `:architecture-tests` | Konsist rules |
| `build-logic` | Convention plugins, and the download of the iOS libraries |

## How one feature works

Feed opens the reel, and the reel opens Detail:

1. `MotifApp.kt` in `:shared` lists the entries of every feature.
2. `FeedEntry.kt` gets `FeedViewModel` from Koin and calls `FeedScreen`, which collects its state and effects. `FeedContent` draws the state.
3. `FeedViewModel` reads pages from `DesignRepository`, an interface in `:domain:design`. `RoomDesignRepository` in `:data:design` implements it.
4. A tap sends the intent `OpenDesign`, the ViewModel answers with the effect `ShowDetail`, and the entry calls `navigator.showDetail(ReelNavKey(id, list))`. The key comes from `:feature:detail:api`, so Feed never sees the `impl`.
5. "Customize" in the reel opens `DetailNavKey(id)`. `DetailEntry.kt` passes the key to `DetailViewModel`. Every edit is one `SetToken` intent: check the value, change the recipe, compile the prompt again.

## Models on the phone

- Model files are in the app's private folder `files/models`, on iOS in `Library/Application Support/models`. No model is in the APK or in git.
- Android downloads with WorkManager, also in the background. iOS downloads only while the app is in front.
- The iOS libraries (LiteRT-LM and SQLCipher) come from GitHub with pinned SHA-256 sums, into the git-ignored `engine/` and `cipher/`. Each worktree needs its own, not a link.
- To copy a model into a debug build on Android:

```
adb shell run-as dev.taiphuong.motif mkdir -p files/models
adb exec-in run-as dev.taiphuong.motif sh -c 'cat > files/models/<file name>' < models/<file name>
```

- `emulator-5554` (`Pixel_10_Pro_XL`) and the real Android phone hold model files. Never clear or uninstall the app there. `emulator-5556` (`Motif_No_Model`) is free to use.

## Testing strategy

| Level | Tools | Source set |
|---|---|---|
| Domain and data | `kotlin.test`, Turbine, `kotlinx-coroutines-test`, fakes of `:core:testing` | `commonTest` |
| ViewModels | The same | `commonTest` |
| Database | In-memory Room, not mocked. `sqlite-bundled` on the computer, SQLCipher on the iOS simulator | `commonTest` |
| Model download | A small local server, never Hugging Face | `commonTest` |
| Code for one platform | Android: JUnit 4 with Robolectric. iOS: `kotlin.test` | `androidHostTest`, `iosTest` |
| Compose behavior | Compose UI test with Robolectric | `androidHostTest` |
| Screenshot tests | Roborazzi, compared with baselines in `src/screenshots/`. Android with Robolectric, iOS on the simulator | `androidHostTest`, `iosTest` |
| Koin definitions | `MotifGraphTest`, `IosGraphTest` | `:app` `test`, `iosTest` |
| Architecture | Konsist | `:architecture-tests` |
| Public API of `api` modules | Kotlin ABI validation | `checkKotlinAbi` |
| Coverage | Kover, at least 80% of the lines in each `:domain:x` and `:data:x` module | `koverVerify`, part of `check` |
| Python scripts | `unittest` | `scripts/` |
| Whole journeys on a device | By hand, at the end of a milestone | None |

Rules:

- **`commonTest` is the default.** It runs on the computer and on the iOS simulator. A test goes into `androidHostTest` or `iosTest` only when it needs that platform.
- **Fakes, no mocking library.** Shared fakes are in `:core:testing`. A stub for one test stays `private` in it.
- **Check state, not calls.** A test reads the state or what the fake holds.
- **The database is never mocked,** and no test uses the real network, Keystore or Keychain.
- **The engine is a `FakeModelEngine`,** with virtual time. A real model runs only on the test screen or in `EngineBenchmarkTest`.
- **Coverage is a lower limit, not a goal.** Kover counts only the tests on the computer, so code for iOS is not in it. Koin modules are left out.
- **Screenshot tests** are named `XxxScreenshotTest`:
  - Screens: their main states in light and dark, and their sizes: phone, landscape, 200% font size and wide windows.
  - Templates: 280, 600 and 1200 dp wide, 200% font size, and the smallest and largest token values.
  - Each Android picture has an iOS twin of the same name, or a reason in `PictureRulesTest`.
  - Compare them when UI changed: `verifyRoborazziDebug`, and at the end of a part also `verifyRoborazziIosSimulatorArm64`. `check` draws them but compares nothing.
  - Record a new baseline only for an intended change.
- **A bug fix starts with a failing test.** Other tests come from the plan of the feature.
- **No end-to-end tests.** They took too long.

By hand, on a release build: open Feed, Detail, Library and Settings, save a design and restart, and download a model when that code changed. This covers what no test does: the entry builders, a restart, the Keystore, the Keychain and R8.

Commands are in `.claude/rules/conventions.md` and `.claude/rules/ios.md`.

## Known gaps

**Build**
- Pinned on purpose: Kotlin 2.4.21, ktlint 1.8.0 (Spotless doesn't know 2.0.0) and Robolectric 4.19-beta-1 (4.18.1 leaves pictures empty).
- `./gradlew assemble` fails in `:data:generation`. `check`, `assembleDebug` and `assembleRelease` work.
- The release build uses the public fake key. Never publish it.
- Four R8 keep rules are in `rules.keep`. A library with reflection can fail only in a release build, so start one after adding it.
- Vulnerabilities of libraries are checked by hand (osv.dev, last on 27 December 2026).
- Architecture rules go by known names. Reflection or text built at runtime gets past them.

**App**
- TalkBack says "20 designs added" again after each turn. Beyond that, TalkBack, VoiceOver and hardware keyboards were not tried.
- Cold start on a real Android phone is between 300 and 420 ms, depending on the day. The goal is 300 ms, and the cause is not known.
- Edits and locks in Detail are lost when the app is closed, or when the user taps another design beside it.
- A failed save from a cell shows no message. Detail does.
- A slider moved during a Shuffle is overwritten.
- The whole database is checked at each start. One damaged page brings the error screen, also when most designs could still be read. Damage that appears while the app runs ends it at the next read, and the next start shows that screen.

**Models**
- Leaving the app while a model loads can freeze it half loaded until the app is opened again.
- A right SHA-256 says which file it is, not that it is harmless.
- On a real Android phone the nightly job runs only after changed phone settings, and only while Motif is still open in the background.

**Widgets on Android**
- Some phones delete Motif's alarms for midnight and for the next hour of the weather when it leaves the screen. Android's own hourly update then brings the new day or hour, up to 1 hour 45 minutes late. Clock and date are never late.
- A phone that stops an app which is swiped away from the recent apps stops this too: the other widgets keep the old day, and weather its old hour, until Motif is opened, also after the 7 days of its forecast.
- Some launchers report a smaller area than they use and scale the widget down for its label, so the design has wide margins there.

**Workarounds that stay until a library is fixed**
- `PagedDesignGrid` asks for an empty cell again every 50 ms, because Paging 3.5.3 forgets a request that comes before the list is connected. 3.6.0-alpha01 does too.
- `LiteRtModelEngine` on iOS repeats a cancel every 100 ms, and `ModelSession` gives up on a reply after 60 s or 10 s after a cancel, because the engine can miss a cancel or hang.
- `HttpModelTransfer` and `HttpWeatherConnection` repeat `disconnect` until the read ends, because `HttpURLConnection` has no cancel. An HTTP library would end it.
- The GPU library of the engine is our own build in `litert-gpu/`, because Google's freezes the screen while a model loads. A fix of [issue 4315](https://github.com/google-ai-edge/LiteRT-LM/issues/4315) would end it. `EngineBuildTest` fails when the engine gets a new version without a new build.
- Guava is raised to 33.7.2 in `:data:generation`, until the engine brings a version without GHSA-xxph-c9ww-hj94.
- `AndroidHomeScreen` shows a smaller picture when Android refuses a widget's pictures as too large. Android sets that limit once, when the phone starts, so it is too low after a change of the screen's resolution or on an opened foldable. A limit that follows the screen would end it.
- `AndroidHomeScreen` opens "Add it by hand" when Motif is back in front within half a second after its request, because some launchers accept it, show no question and say nothing. An answer from Android about a refused request would end it.

**iOS**
- Only simulators were tried: no real speed, GPU, memory, locked Keychain or store review.
- Nobody has seen iOS start the nightly job. A simulator can't, and there is no iPhone yet.
- The Keychain item stays after the app is deleted, and a new install uses it again.
- A new iOS version can shift text and so change the pictures.
