# Motif overview

## What the app does

Motif is a personal Android app that generates interactive UI components for design inspiration, and shows the prompt that would get each one from an AI tool. A local model (Gemma 4 E2B through LiteRT-LM) picks a handwritten Compose template and fills in its values, so the app works offline. The full brief, the feature list and the progress are in [motif.md](motif.md).

## Modules

The app has three layers: presentation, domain and data. Presentation and data both depend on domain. `core` holds what is shared inside a layer. The modules that exist today are below. To keep the diagram readable, it leaves out `:core:testing`, `:architecture-tests`, some direct dependencies on `:core:model` and `:domain:design`, and those of `:app` on `:feature:feed:api`, `:core:designsystem` and `:core:navigation`.

```mermaid
graph TD
    app[":app"]
    subgraph Presentation
        feedImpl[":feature:feed:impl"]
        detailImpl[":feature:detail:impl"]
        benchmarkImpl[":feature:benchmark:impl"]
        settingsImpl[":feature:settings:impl"]
        feedApi[":feature:feed:api"]
        detailApi[":feature:detail:api"]
        benchmarkApi[":feature:benchmark:api"]
        settingsApi[":feature:settings:api"]
        designsystem[":core:designsystem"]
        navigation[":core:navigation"]
        render[":core:render"]
    end
    subgraph Domain
        domainDesign[":domain:design"]
        domainGeneration[":domain:generation"]
        domainSettings[":domain:settings"]
        model[":core:model"]
    end
    subgraph Data
        dataDesign[":data:design"]
        dataGeneration[":data:generation"]
        dataSettings[":data:settings"]
    end
    app --> feedImpl
    app --> detailImpl
    app --> dataDesign
    app --> benchmarkImpl
    app --> settingsImpl
    app --> dataGeneration
    app --> dataSettings
    app --> domainSettings
    feedImpl --> feedApi
    feedImpl --> detailApi
    feedImpl --> benchmarkApi
    feedImpl --> settingsApi
    feedImpl --> domainDesign
    feedImpl --> designsystem
    feedImpl --> navigation
    feedImpl --> render
    detailImpl --> detailApi
    detailImpl --> domainDesign
    detailImpl --> designsystem
    detailImpl --> navigation
    detailImpl --> render
    designsystem --> model
    render --> designsystem
    render --> domainDesign
    detailApi --> model
    benchmarkImpl --> benchmarkApi
    benchmarkImpl --> domainGeneration
    benchmarkImpl --> designsystem
    benchmarkImpl --> navigation
    settingsImpl --> settingsApi
    settingsImpl --> domainSettings
    settingsImpl --> designsystem
    settingsImpl --> navigation
    dataDesign --> domainDesign
    dataGeneration --> domainGeneration
    dataSettings --> domainSettings
    domainGeneration --> domainDesign
    domainDesign --> model
    domainSettings --> model
```

| Module | What it holds |
|---|---|
| `:app` | Hilt root, `MainActivity`, which keeps the splash screen until `MainViewModel` has read the stored `Appearance`, sets the icons of the system bars from the app's mode and tells Android the stored mode (`ApplicationNightMode.kt`), so that Android draws the splash screen of the next start in it, and `MotifApp`, which draws the app in the picked theme and lists every feature's entries in one `NavDisplay` |
| `:feature:feed:api`, `:feature:detail:api`, `:feature:benchmark:api`, `:feature:settings:api` | The feature's `NavKey`. Other features navigate with it. Pure Kotlin, with an ABI dump in `api/api.api` |
| `:feature:feed:impl` | The list of designs, each card with a live preview of its design: screen, ViewModel, UiState and the entry builder |
| `:feature:detail:impl` | The same for one design, plus the top bar with Back and Expand, the stage with the size switch, the prompt card with the Copy button, and a card for each control group, with the color picker |
| `:feature:benchmark:impl` | The Milestone 0 "Model benchmark" screen. Feed shows its entry in debug builds only |
| `:feature:settings:impl` | The Appearance screen: two preview tiles, each in the picked theme of its list, the mode in a button group, and one list of theme swatches for light mode and one for dark mode. A pick that cannot be saved shows a message in a snackbar. The palette button in Feed opens it |
| `:domain:design` | `Design` with its `Recipe`, `DesignRepository`, `TemplateRepository`, `TemplateManifest`, `TokenWording`, `Recipe.resolved`, the shared tokens, `validateRecipe`, `compilePrompt` with `CompiledPrompt`, `colorName` and the contrast helpers. Pure Kotlin. The compiled prompt of every sample design is in [sample-prompts.md](sample-prompts.md) |
| `:domain:generation` | `ModelEngine`, the recipe prompt, schema and parser, the 10 benchmark cases, and the use cases `GenerateRecipe`, `GenerateRecipeBatch` (benchmark only) and `RunModelBenchmark`. Pure Kotlin |
| `:domain:settings` | `Appearance`, the picked mode and the color theme for each mode, with their defaults and the rule which theme is in use, `AppearanceRepository`, and `AppearanceSaveResult`, which says whether a pick was saved. Pure Kotlin |
| `:data:design` | `InMemoryDesignRepository` with 10 sample recipes, `AssetTemplateRepository`, which reads the template manifests (`assets/templates/*.json`) and the prompt wording (`assets/tokens.json`), and their Hilt bindings |
| `:data:generation` | `LiteRtModelEngine` (LiteRT-LM, GPU then CPU), `FileBenchmarkRepository`, which saves each run as JSON, and their Hilt bindings |
| `:data:settings` | `DataStoreAppearanceRepository`, which stores the three choices by their enum names in a Preferences DataStore file, and its Hilt bindings. An unknown name, a damaged file or a file that cannot be read gives the defaults. After a read error, the next saved pick shows without a restart. A pick that cannot be written gives `AppearanceSaveResult.Failed` |
| `:core:model` | Kernel model: `DesignId`, `ColorTheme`, the four color themes of the app and `DYNAMIC`, the colors of the wallpaper, and `ThemeMode` (System, Light or Dark) |
| `:core:designsystem` | `MotifTheme`, a light and a dark Material color scheme for each `ColorTheme`, those of `DYNAMIC` made by Android (`ColorSchemes.kt`), the app font and `MotifTypography`, `MotifIcons`, the wrapped experimental parts of Material (`Sticker`, `stickerShape` and `MotifLoadingIndicator` in `ExperimentalMaterial.kt`), `BackButton`, `ChoiceButtons`, a connected button group for one choice out of a few, `SwatchButton`, a round color button that turns into a sticker with a check when it is picked, `ColorTheme.colorScheme(darkTheme)`, `DisplayOnly`, which shows its content without touch, focus and screen reader, `ColorClouds`, the soft clouds in the three container colors of the theme behind Feed, and the blur functions `GlassBackdrop`, `glassSource` and `glassBlur`, which only `:core:render` uses. The only module that uses Haze |
| `:core:render` | Draws a recipe: `DesignView`, `DesignFrame`, which scales a design so that a given size fits, by changing the density, and lays it out to fill its whole bounds, `DesignTokens`, `Slots`, `part()`, `TemplateRegistry` and the templates in `templates/`: `MusicCard03`, `Sampler01` and `CtaButton01`. Its tests check the template sources against the manifest files of `:data:design` |
| `:core:navigation` | `Navigator` |
| `:core:testing` | `MainDispatcherRule`, `FakeDesignRepository`, `FakeTemplateRepository`, `sampleDesign()`, the `musicCard03` manifest and `sampleTokenWording` fixtures, `FakeModelEngine`, `FakeBenchmarkRepository` and `FakeAppearanceRepository`. Pure Kotlin |
| `:architecture-tests` | Konsist rules for the whole project: layers, modules, visibility, ViewModels, use cases, Gradle files, glass, typography, experimental Material, the renderer and Detail |
| `build-logic` | Gradle convention plugins, one per module kind, in `build-logic/convention/src/main/kotlin`. `motif.spotless` is applied once, in the root build, and formats every module |

Planned modules are listed in [motif.md](motif.md) section 5. Each one is created when a milestone first needs it.

## Tech stack

Versions were the latest stable ones on 21 December 2026, and on 23 December 2026 for Spotless and ktlint. Kotlin and ktlint are older on purpose, see Known gaps.

| Area | Library | Version |
|---|---|---|
| Build | Android Gradle Plugin with built-in Kotlin | 9.5.3 |
| Build | Gradle (daemon on JDK 25, bytecode target Java 11) | 9.6.0 |
| Build | compileSdk 37.1, targetSdk 37, minSdk 31 | |
| Language | Kotlin | 2.4.21 (2.5.0 breaks Hilt, see Known gaps) |
| Code generation | KSP | 2.3.16 |
| UI | Compose BOM (UI 1.13.1, Material 3 1.5.0) | 2026.12.00 |
| UI | activity-compose, core-ktx, lifecycle | 1.13.1, 1.20.0, 2.11.1 |
| Background blur | Haze (`haze`, `haze-blur`) | 2.3.0 |
| App font | Google Sans Flex, one variable font file inside the app (see App font) | 5.000 |
| Navigation | Navigation 3 | 1.2.2 |
| Dependency injection | Hilt, hilt-lifecycle-viewmodel-compose | 2.61, 1.4.0 |
| Async | kotlinx-coroutines | 1.11.0 |
| Nav key serialization, recipe JSON | kotlinx-serialization (core and json) | 1.13.0 |
| On-device model | LiteRT-LM (`litertlm-android`) | 0.21.0 |
| Stored settings | DataStore (`datastore-preferences`) | 1.3.0 |
| `@Inject` in pure Kotlin modules | javax.inject | 1 |
| Unit tests | JUnit 4, kotlinx-coroutines-test, Turbine | 4.13.2, 1.11.0, 1.2.1 |
| Screenshot tests | Roborazzi with Robolectric | 1.82.0, 4.18.1 |
| Formatting | Spotless with ktlint (`android_studio` style, set in `.editorconfig`) | 8.12.0, 1.8.0 |
| Architecture tests | Konsist (needs Java 17, so `:architecture-tests` targets 17) | 0.18.1 |
| ABI check | Kotlin Gradle plugin `abiValidation` (`checkKotlinAbi`, `updateKotlinAbi`) | 2.4.21 |
| End-to-end tests | Maestro (from mobile.dev's Homebrew tap) | 2.14.0 |

Not in the version catalog yet, because no milestone has needed them: Paging 3.5.3, Room 3.0.3 with SQLCipher for Android 4.22.0 (encrypted database, motif.md section 9), WorkManager 2.12.0, Material 3 adaptive 1.3.0, Glance 1.2.0 and Palette 1.1.0.

## App font

The app's own text is set in Google Sans Flex. Designs drawn by `:core:render` keep the system's sans, serif and mono fonts.

| | |
|---|---|
| File | `core/designsystem/src/main/res/font/google_sans_flex.ttf`, 3,910,784 bytes, not edited |
| Version | 5.000 |
| Source | `GoogleSansFlex[ROND,opsz,slnt,wdth,wght].ttf` in `github.com/google/fonts`, folder `ofl/googlesansflex`, downloaded on 23 December 2026 |
| License | SIL Open Font License 1.1, in `core/designsystem/licenses/GoogleSansFlex-OFL.txt` |
| SHA-256 | `a9ac770798857d5e8ac593ced42b22e40a7c08cec98319f92b0eccc2783a77ba` |

`Type.kt` sets the weight axis for 400, 500, 600 and 700. It also sets the `ROND` axis to 100, for round letters, in `headlineMediumEmphasized`, `titleLargeEmphasized` and `titleSmallEmphasized`. The other axes keep the font's defaults.

## App icons

The app's icons are eight Material Symbols in the rounded style. Screens take them from `MotifIcons`.

| | |
|---|---|
| Files | `core/designsystem/src/main/res/drawable/ic_*.xml`, 0.5 to 1.7 KB each. Renamed, and their `android:tint` attribute is removed, because it needs a theme attribute the app does not have |
| Source | `symbols/android/<name>/materialsymbolsrounded/<name>_24px.xml` in `github.com/google/material-design-icons`, downloaded on 23 December 2026 |
| License | Apache License 2.0, in `core/designsystem/licenses/MaterialSymbols-NOTICE.txt`, with Google's name of each icon |

## How one feature works

The reference feature is Feed, which opens Detail. Paths are shortened: `...` stands for `src/main/kotlin/dev/taiphuong/motif/<module path>`.

1. `app/.../MotifApp.kt` creates the back stack with `FeedNavKey` as the start, creates a `Navigator`, and calls `feedEntry(navigator, showModelBenchmark)` and `detailEntry(navigator)` inside `entryProvider { }`.
2. `feature/feed/impl/.../FeedEntry.kt` registers the entry for `FeedNavKey`. It gets `FeedViewModel` from Hilt, collects its state and calls `FeedScreen`.
3. `feature/feed/impl/.../FeedViewModel.kt` reads the templates once, collects `DesignRepository.observeDesigns()`, makes one `FeedCard` per design with the type of its template and its recipe filled by `Recipe.resolved`, and writes the cards into `FeedUiState` with `_state.update { }`. A design whose template is missing gets no card. `FeedDesignCard.kt` draws the recipe with `DesignFrame` from `:core:render` inside `DisplayOnly`.
4. `domain/design/.../DesignRepository.kt` is the interface. `data/design/.../InMemoryDesignRepository.kt` implements it, and `DesignDataModule.kt` binds it with Hilt.
5. Tapping a design calls `navigator.navigate(DetailNavKey(design.id))`. `DetailNavKey` comes from `feature/detail/api`, so Feed never sees Detail's `impl` module.
6. `feature/detail/impl/.../DetailEntry.kt` registers the entry for `DetailNavKey` and passes the key to `DetailViewModel` through its assisted factory. The ViewModel reads `key.designId`, fills the recipe's missing values from its template with `Recipe.resolved`, compiles its prompt with `compilePrompt`, and handles every user action in one `onAction(DetailAction)`. `DetailScreen` picks the layout from its own size. `DetailTopBar.kt` holds Back, the title and Expand, which shows only when there is a design. `Stage.kt` draws the design with `DesignFrame` from `:core:render`, and `PromptPanel.kt` shows the prompt in a card: `PromptText.kt` holds the text and draws each phrase on the color of its control group, which `TokenPanel` in `TokenLabels.kt` names together with the sticker of the group, and `CopyButton.kt` the split button, whose menu holds "Include screen sizes". `ControlPanels.kt` shows one card per group, built from the same `Panel.kt` as the prompt card, with one row per token of the template, with its range from `sharedTokens` and its label from `TokenLabels.kt`. `LabeledValue.kt` puts a label beside the pill with its value, and `ColorRow.kt` holds a color row and `ColorPicker.kt` the picker that opens under it, whose sliders take their gradients from `ColorTracks.kt`. Every edit is one `SetToken` action: the ViewModel checks the value, changes the recipe and compiles the prompt again.

## Model benchmark (Milestone 0)

The model file is not in the APK or in git. Download `gemma-4-E2B-it.litertlm` from Hugging Face (`litert-community/gemma-4-E2B-it-litert-lm`) into the git-ignored `models/` folder, then push it once:

```
adb shell mkdir -p /storage/emulated/0/Android/data/dev.taiphuong.motif/files/models
adb shell chmod 2775 /storage/emulated/0/Android/data/dev.taiphuong.motif/files/models
adb push models/gemma-4-E2B-it.litertlm /storage/emulated/0/Android/data/dev.taiphuong.motif/files/models/
```

The `chmod` line is needed because a `models` folder made with `adb shell mkdir` belongs to `shell`, and on Android 17 the app can't read it until its mode is 2775.

The app also looks in `/data/local/tmp/motif/` (development only, removed in Milestone 5). Open Feed, tap "Model benchmark", then Run. Each finished run is saved as `benchmarks/benchmark-<date>-<time>.json` in the app's external files folder. Pull them with:

```
adb pull /storage/emulated/0/Android/data/dev.taiphuong.motif/files/benchmarks/ docs/features/milestone-0-gemma-test/evidence/
```

## Where to find things

| I want to change... | Go to |
|---|---|
| A screen or its ViewModel | `feature/<name>/impl` |
| How another feature opens a screen | `feature/<name>/api` (then run `./gradlew updateKotlinAbi`) |
| A business rule or a domain model | `domain/<name>` |
| Where data is stored or loaded | `data/<name>` |
| App colors, color themes, the app font, icons, stickers, the back button, button groups, the clouds behind Feed or the blur functions | `core/designsystem` |
| A template, or how a recipe is drawn | `core/render` |
| A template's default values or prompt, or the wording of a token | `data/design/src/main/assets` |
| The list of screens in the app | `app/.../MotifApp.kt` |
| A library version | `gradle/libs.versions.toml` |
| How a kind of module is built | `build-logic/convention` |
| The format rules of the code | `.editorconfig`, and `motif.spotless.gradle.kts` in `build-logic/convention` for which files they cover |
| An architecture rule | `architecture-tests/src/test/kotlin` and `.claude/rules/` |
| An end-to-end flow | `.maestro/` |
| How the frame times of a slider drag and of a Feed scroll are measured | `scripts/frame_times.py` |

## Tests

The final test of Milestone 2 ran every test again from scratch on 24 December 2026: 497 tests, all passed. 121 of them are screenshot tests, with one baseline image each.

| Module | Tests | Of these, screenshots |
|---|---|---|
| `:app` | 4 | |
| `:domain:design` | 47 | |
| `:domain:generation` | 57 | |
| `:domain:settings` | 2 | |
| `:data:design` | 23 | |
| `:data:generation` | 8 | |
| `:data:settings` | 8 | |
| `:core:designsystem` | 30 | 12 |
| `:core:render` | 47 | 18 |
| `:core:navigation` | 3 | |
| `:feature:feed:impl` | 41 | 22 |
| `:feature:detail:impl` | 152 | 45 |
| `:feature:benchmark:impl` | 26 | 4 |
| `:feature:settings:impl` | 30 | 20 |
| `:architecture-tests` | 19 | |

- `FeedSizesScreenshotTest`, `DetailSizesScreenshotTest` and `AppearanceSizesScreenshotTest` draw Feed, Detail and Appearance at 360, 412, 600, 840, 1280 and 1600 dp wide, at 915 x 412 landscape and at 200% font size, each in light and dark mode.
- The Maestro flows in `.maestro/` are `smoke.yaml` (Feed to Detail and back), `slider.yaml` (a slider changes the prompt), `blur.yaml` (two pictures, with and without blur), `slider-ends.yaml` (a drag from the end of a slider does not leave Detail, needs gesture navigation), `appearance.yaml` (the picks are still selected after a restart) and `model-benchmark.yaml` (needs the model file).
- `scripts/frame_times.py` drags a slider or scrolls Feed on a device for 2 seconds and reads the frame times that Android recorded.
- Frame times of the final test of Milestone 2, measured on 24 December 2026 on the vivo V2352A (Android 16, 120 Hz) with the build of `./gradlew assembleRelease`, with R8. One run of 2 seconds each. The goal is 90% of the frames within 32 ms:

  | Measured | Frames | Within 32 ms | 90th percentile |
  |---|---|---|---|
  | "Blur" of "Tidal Glass" | 119 | 99.2% | 26 ms |
  | "Corner radius" of "Tidal Glass" | 120 | 100% | 23 ms |
  | Scroll of Feed | 140 | 98.6% | 22 ms |

  The phone already had a release build with the fake key, so the new build went over it with `adb install -r` and the data of the app stayed.

## Known gaps

- ktlint is 1.8.0, not 2.0.0. ktlint 2 moved to new Maven coordinates, and Spotless 8.12.0 only knows the old ones (Spotless issue 3156). Move to 2.0.0 when a Spotless release supports it.
- The designs are sample data in memory, and edits in Detail are lost when the user leaves it. Of the brief's features, F3 (interactive design and live prompt) and F15 (the app's look and the Appearance screen) are built. The model benchmark screen is from Milestone 0.
- Kotlin is 2.4.21, not 2.5.0. With 2.5.0, Hilt 2.61 fails in `:app:hiltJavaCompileDebug`: "Provided Metadata instance has version 2.5.0, while maximum supported version is 2.4.0". Move to 2.5.0 when a Hilt release reads 2.5 metadata.
- AGP 9.5 brings Kotlin Gradle plugin 2.2.10 by default. `build-logic` depends on KGP 2.4.21, which raises it for the whole build.
- Feature `api` modules are pure Kotlin. Kotlin ABI validation does not work in an Android library with built-in Kotlin: `updateKotlinAbi` fails with "Cannot query the value of this provider because it has no value available", and `check` does not run `checkKotlinAbi`.
- The Feed grid uses `GridCells.Fixed` with 2, 3 or 4 columns, picked from the window's width by `feedColumns`. `AtLeastColumns` from motif.md 4.2 comes with the paged Feed.
- Hilt's KSP processor once deadlocked when two modules ran it at the same moment in one daemon. `motif.hilt` now runs KSP tasks one at a time. Remove that when Hilt fixes it.
- The ranges of the shared tokens are in code (`sharedTokens`) and again in `tokens.json`. A test in `:data:design` fails when they differ.
- In screenshot tests, the first frame is sometimes blank, and mostly so after a design with `glassSource()` and no blur was drawn in the same run. `TemplateScreenshotTest` and the pictures of Feed and of the model benchmark screen draw a second frame before they take the picture. Not seen on a device.
- Detail's panels can lose part of their scroll position when the phone is rotated. The first layout after a rotation has no system bar insets yet, so the range is shorter for a moment and the position is cut to it. Only a position near the end of the panels is affected. With a hardware keyboard, Android can also move the focus to another control after a rotation, and the panels scroll to it.
- A template's own state, such as playing or paused, resets when the phone is rotated.
- The release build is signed with a fake key, `app/keystore/fake-release.jks`. The key and its password are in the repository, which is public, so anyone can sign with it. Never publish the app with it. A build signed with it can't be installed over a debug build: the app must be uninstalled first, which deletes the model file and the saved results in its files folder.
- R8 works on the whole app in a release build. `app/src/main/keepRules/rules.keep` holds one rule, which keeps LiteRT-LM as it is: its native code finds Java classes by name, and the library ships no rules. A new library that finds classes by name may need a rule too. Such a crash shows only in a release build, so run the Maestro flows on one after adding a library. Crash logs of a release build need `app/build/outputs/mapping/release/mapping.txt` of the same build to be readable.
- Do not set `packageScope` in `app/build.gradle.kts` again. With `androidx.**`, `kotlin.**` and `kotlinx.**` in it, R8 left the classes that other code uses in their package and moved the rest away, and the app stopped at startup with `IllegalAccessError: Class kotlin.collections.l extended by class gq is inaccessible`.
- Frame times of Milestone 1: a 2-second slider drag on the vivo V2352A, "Tidal Glass", measured on a release build with R8 switched off and signed with the debug key. The numbers of Milestone 2, with R8, are in "Tests". The goal is 90% of the frames within 32 ms:

  | Code | Frames within 32 ms | 90th percentile |
  |---|---|---|
  | Before the drag speed fix, "Blur" and "Corner radius" | 46.6% to 56.0% | 44 to 48 ms |
  | After the fix, "Blur", first drag after the install | 74.0% | 38 ms |
  | After the fix, every other run of both sliders | 98.3% to 100% | 27 to 29 ms |

  An earlier measurement before the fix gave 51% to 83%. The cause of the one slow run after it is not known. A fresh start of the app did not repeat it. The debug build is several times slower: 5% to 27% before the fix. It was not measured again after it.
- The stage is always filled with the design's own background. In a low stage, Phone and Foldable look nearly the same, because the height limits both.
- The phrases of the prompt are not links for a screen reader. It gets one action for each phrase instead, and hears the selected phrase as the state of the prompt. TalkBack was not tested, and neither was reaching a phrase with a hardware keyboard.
- The Maestro flows `smoke.yaml`, `slider.yaml`, `blur.yaml`, `slider-ends.yaml` and `appearance.yaml` pass on the `Pixel_10_Pro_XL` emulator. No Maestro flow has passed on the vivo: in part 1 of Milestone 1 its helper app stopped answering there, and a later install of it was declined. On 23 December 2026 `smoke.yaml`, `slider.yaml` and `blur.yaml` ran there with the final code and all failed, because the helper stopped answering again (`DeviceServerDiedException`). Every install on the vivo needs a tap on the phone.
- The final test of Milestone 1 ran on the emulator only. Its verdict is "not ready" by the rule that every criterion must pass: AC-25 (Maestro on the phone) is FAIL and AC-29 (frame times on the phone, measured before the last stage change) is INCONCLUSIVE. The milestone was ticked in the brief by the developer before that test.
- The filled stage has been seen on the emulator only, not on the phone. The size screenshots are drawn on the computer.
- The color picker and Appearance have been tried on the emulator only, not on the phone.
- For one frame after a pick of the mode on Appearance, the Wi-Fi, battery and shield icons of the status bar keep their old color. The final test of Milestone 2 saw it on the emulator in three of three changes. The likely cause is that Android draws these icons one frame later. Not checked.
- TalkBack was not used on any screen. Tests check only the texts, roles and states that it reads. The switches of the model benchmark screen have no name for a screen reader, because their label is a separate text.
- The contrast of "Dynamic" is not checked, because its colors come from the wallpaper. `ColorSchemesTest` and `ColorCloudsTest` cover the four own themes.
- An app may keep only 200 dp of each screen edge free of Android's back gesture. When more than four sliders sit at the same end by the same edge, for example in a tall window on a tablet, a drag from the upper ones can still leave Detail. The developer accepted this rare case.
- At 360 dp wide and 200% font size, some titles in Feed break inside a word. The 200% pictures are drawn at 412 dp, so no test notices it.
- With a hardware keyboard, the focused card in Feed can sit half behind the top bar. The grid scrolls the card to the edge of the screen and does not count the bar.
- Feed can go back to its top when the phone is turned to landscape and back. The likely cause is the change of the number of columns.
- `GlassRulesTest` finds the blur functions of `:core:designsystem` and Haze. It does not notice Compose's own `Modifier.blur`, and it does not check `:core:designsystem` itself.
- DataStore 1.3.0 and the libraries it brings in, Okio and atomicfu, were not looked up in a vulnerability database.
- The app tells Android its stored mode with `UiModeManager.setApplicationNightMode`. So `isSystemInDarkTheme()` gives the mode of the app, which is the mode of the phone only when System is picked. `MainActivity` takes a change of the mode itself (`android:configChanges="uiMode"`) and is not created again for it. The first start after an update from a build without this still shows the splash screen in the mode of the phone. Seen on the emulator only.
- Open decisions are in the "Still open" list of [motif.md](motif.md) section 1.
