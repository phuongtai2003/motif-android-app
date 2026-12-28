# Motif overview

## What the app does

Motif is a personal app for Android and iOS that generates interactive UI components for design inspiration, and shows the prompt that would get each one from an AI tool. Both apps come from one shared code and have the same screens. The iOS app ran on the simulator only. The user picks a model from a list of five, and the app downloads it from Hugging Face. The model runs on the phone through LiteRT-LM. It picks a handwritten Compose template and fills in its values, so the app works offline after the download. The full brief, the feature list and the progress are in [motif.md](motif.md).

## Modules

The app has three layers: presentation, domain and data. Presentation and data both depend on domain. `core` holds what is shared inside a layer. The modules that exist today are below. Twenty-five of them are shared modules, which build for Android and for iOS: `:core:model`, the three domain modules, the five feature `api` modules, `:core:testing`, the three data modules, `:core:database`, `:core:datastore`, and `:core:navigation`, `:core:designsystem`, `:core:render`, `:core:ui`, `:feature:feed:impl`, `:feature:detail:impl`, `:feature:library:impl`, `:feature:benchmark:impl`, `:feature:settings:impl` and `:shared`, the ten with Compose. `:architecture-tests` runs on the computer, and `:app` is for Android only. To keep the diagram readable, it leaves out `:core:testing`, `:architecture-tests`, some direct dependencies on `:core:model` and `:domain:design`, and those of `:shared` on `:core:designsystem`, `:domain:settings`, `:core:navigation` and the five feature `api` modules (the one of the test screen in its iOS code only).

```mermaid
graph TD
    app[":app"]
    subgraph Presentation
        feedImpl[":feature:feed:impl"]
        detailImpl[":feature:detail:impl"]
        libraryImpl[":feature:library:impl"]
        benchmarkImpl[":feature:benchmark:impl"]
        settingsImpl[":feature:settings:impl"]
        feedApi[":feature:feed:api"]
        detailApi[":feature:detail:api"]
        libraryApi[":feature:library:api"]
        benchmarkApi[":feature:benchmark:api"]
        settingsApi[":feature:settings:api"]
        designsystem[":core:designsystem"]
        navigation[":core:navigation"]
        render[":core:render"]
        ui[":core:ui"]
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
        coreDatabase[":core:database"]
        coreDatastore[":core:datastore"]
    end
    subgraph bothApps[Start of both apps]
        shared[":shared"]
    end
    app --> shared
    app --> domainSettings
    feedImpl --> feedApi
    feedImpl --> detailApi
    feedImpl --> benchmarkApi
    feedImpl --> libraryApi
    feedImpl --> settingsApi
    feedImpl --> domainDesign
    feedImpl --> designsystem
    feedImpl --> navigation
    feedImpl --> ui
    detailImpl --> detailApi
    detailImpl --> libraryApi
    detailImpl --> domainDesign
    detailImpl --> designsystem
    detailImpl --> navigation
    detailImpl --> render
    detailImpl --> ui
    libraryImpl --> libraryApi
    libraryImpl --> detailApi
    libraryImpl --> domainDesign
    libraryImpl --> designsystem
    libraryImpl --> navigation
    libraryImpl --> ui
    designsystem --> model
    render --> designsystem
    render --> domainDesign
    ui --> render
    ui --> designsystem
    ui --> domainDesign
    detailApi --> model
    libraryApi --> model
    benchmarkImpl --> benchmarkApi
    benchmarkImpl --> domainGeneration
    benchmarkImpl --> designsystem
    benchmarkImpl --> navigation
    settingsImpl --> settingsApi
    settingsImpl --> feedApi
    settingsImpl --> domainSettings
    settingsImpl --> domainGeneration
    settingsImpl --> designsystem
    settingsImpl --> navigation
    dataDesign --> domainDesign
    dataDesign --> coreDatabase
    dataGeneration --> domainGeneration
    dataGeneration --> coreDatastore
    dataSettings --> domainSettings
    dataSettings --> coreDatastore
    domainGeneration --> domainDesign
    domainDesign --> model
    domainSettings --> model
    shared --> feedImpl
    shared --> detailImpl
    shared --> libraryImpl
    shared --> benchmarkImpl
    shared --> settingsImpl
    shared --> dataDesign
    shared --> dataGeneration
    shared --> dataSettings
    shared --> domainGeneration
    shared --> domainDesign
    shared --> model
```

| Module | What it holds |
|---|---|
| `:app` | Koin starts here. `MotifApplication` starts it with the Koin modules that `SharedModules.kt` of `:shared` lists. It gives WorkManager the worker factory of Koin. `MainActivity` keeps the splash screen until `MainViewModel` of `:shared` has read the stored `Appearance` and knows the first screen. It sets the icons of the system bars from the app's mode and tells Android the stored mode (`ApplicationNightMode.kt`), so that Android draws the splash screen of the next start in it. It drops the extras of the intent that starts it, and it asks for the model to be closed when the app goes to the background, which is when the view model first asks for the session. It draws `MotifApp` of `:shared`, and shows the test screen in a debuggable build only |
| `:feature:feed:api`, `:feature:detail:api`, `:feature:library:api`, `:feature:benchmark:api`, `:feature:settings:api` | The feature's `NavKey`, and four of them in `:feature:settings:api`: `SettingsNavKey`, `AppearanceNavKey`, `AiModelsNavKey` and `ChooseModelNavKey`. `:feature:library:api` has four too: `LibraryNavKey` for "Saved", `CollectionListNavKey` for "Collections", `CollectionNavKey` with the id of a collection, and `AddToCollectionNavKey` with the id of a design. Other features navigate with them. Shared modules, each with two ABI dumps: `api/android/api.api` for Android and `api/api.klib.api` for iOS |
| `:feature:feed:impl` | The grid of designs, each cell with a live preview of its design and a save button: screen, ViewModel, UiState and the entry builder. The menu of a long press opens the sheet "Add to collection" of Library. A shared module |
| `:feature:detail:impl` | The same for one design, plus the top bar with Back, Save, "Add to collection" and Expand, a question before a design leaves its collections with its save mark, a snackbar that says what a save did, the stage with the size switch, the card with the name of the template, the prompt card with the Copy button, a card for each control group, with the color picker, and the Shuffle button. Each row, each control group and the template has a lock (`LockButton.kt`), which keeps it from Shuffle. As the right pane it has no Back button. On a foldable that is half open with the fold level, the design is above the fold and the panels are below it: `TabletopFold.kt` reads the fold, and `AroundFold.kt` lays out the screen around it. A shared module. What differs between Android and iOS is in three small files for each: `Keyboard`, `PlainTextClip` and `SystemGestures` |
| `:feature:library:impl` | Library, with its files in the subfolders `saved`, `collectionlist`, `collection`, `addtocollection` and `components`, which holds what several screens use. It has two views, which `LibraryViewSwitch.kt` switches. "Saved" (`LibraryScreen.kt`) is the grid of the saved designs, the last saved first, with a row of chips that filters them by tag. "Collections" (`CollectionListScreen.kt`) has one card for each collection, the newest first, with its number of designs, and the button "New collection". Each view is a screen of its own that takes the place of the other, so it starts fresh. A card opens the collection (`CollectionScreen.kt`): its designs, and a menu with Rename and Delete. `AddToCollectionSheet.kt` is the sheet that puts one design into collections or takes it out, and can make a new one. `CollectionNameDialog.kt` asks for a name in all three places. Each view and a collection have an empty state. The bar and the rail of `:shared` open Library. A shared module |
| `:feature:benchmark:impl` | A shared module. The "Model benchmark" screen from Milestone 0, the test screen of the models. It picks one of the ready models, runs the 10 benchmark cases and says whether the model was already loaded. Feed shows its entry in a debug build only, on Android and on iOS. A run stops when the user leaves the app (`LeaveAppEffect`, one file for each platform: a turn of the phone does not stop it on Android), and the screen stays on during it |
| `:feature:settings:impl` | A shared module. Four screens, with their files in the subfolders `home`, `appearance`, `aimodels` and `choosemodel`, and in `components` what several screens use. Settings has two rows, Appearance and AI models, and the button in Feed's top bar opens it. Appearance has two preview tiles, each in the picked theme of its list, the mode in a button group, and one list of theme swatches for light mode and one for dark mode. A pick that cannot be saved shows a message in a snackbar. "AI models" (`AiModelsScreen.kt`) has one card for each model, with its size, its state and its buttons, and the recommended model comes first. "Choose a model" (`ChooseModelScreen.kt`) is the first screen of a new install. Both draw the cards with `ModelList.kt` and `ModelCard.kt` |
| `:domain:design` | `Design` with its `Recipe`, its save mark and its number of collections, `DesignCollection`, `CollectionRepository` with `CollectionWriteResult`, the rule for a name in `CollectionName.kt`, which also refuses invisible characters, `categoryOf`, which tells it the kind of a character and has one file for Android and one for iOS (`CharacterCategory.android.kt`, `CharacterCategory.ios.kt`), the use cases `CreateCollection` and `RenameCollection`, which check the name before they write, `DesignSource`, `DesignRepository`, which reads and saves designs, `DesignWriteResult`, which says whether a save was written, `DesignStorage`, which opens the saved designs or starts fresh, `TemplateRepository`, `TemplateManifest`, `TokenWording`, `Recipe.resolved`, `Recipe.usesToken`, which is false for a press duration that a spring does not use, the shared tokens, the presets with their styles, tones and palettes, which check their own values (`Presets.kt`), `shuffleRecipe` with `ShuffleLocks` and `ShuffleResult` (`Shuffle.kt`), the use case `ShuffleDesign`, which calls it with the templates and the presets, `validateRecipe`, `compilePrompt` with `CompiledPrompt`, `colorName` and the contrast helpers, with `colorBehindText`, which the validator and Shuffle share. A shared module. The compiled prompt of every sample design is in [sample-prompts.md](sample-prompts.md) |
| `:domain:generation` | The models: `ModelInfo` with the rule which model is recommended for the memory of the phone (`Model.kt`), `ModelRepository` with the state of each model, `ModelEngine`, and `ModelSession`, which loads the picked model, uses it again and closes it. The recipe prompt, schema and parser, and the 10 benchmark cases. The use cases `GenerateRecipe`, `GenerateRecipeBatch` (benchmark only), `RunModelBenchmark`, `DownloadModel`, `PickModel`, `DeleteModel` and `IsModelChoicePending`. A shared module |
| `:domain:settings` | `Appearance`, the picked mode and the color theme for each mode, with their defaults and the rule which theme is in use, `AppearanceRepository`, and `AppearanceSaveResult`, which says whether a pick was saved. A shared module |
| `:data:design` | A shared module. `RoomDesignRepository`, which reads the designs from the database, sets and removes the save mark, and stores a changed design as a saved copy with its parent. A design that loses its save mark leaves its collections. `RoomCollectionRepository`, which makes, renames, deletes and fills collections, `CollectionRows.kt`, which joins the designs with their numbers of collections, and `DesignRows.kt`, which turns a row into a design and a recipe into a row. `EncryptedDesignStorage`, which opens the database and puts the 10 sample recipes of `SampleDesigns.kt` into an empty one. After it was opened, `startFresh()` deletes nothing, so a second window can't remove a database in use. `AssetTemplateRepository`, which reads the template manifests (`assets/templates/*.json`), the prompt wording (`assets/tokens.json`) and the presets (`assets/presets.json`, with `parsePresets`). The Gradle task `generateAssetConstants` writes these JSON files into Kotlin constants, so they are no assets of the APK. And their Koin module `DesignDataModule.kt`, which includes the one of `:core:database` |
| `:data:generation` | A shared module. The list of models (`models.json`), which a Gradle task writes into a Kotlin constant, and `ModelCatalog`, which reads it. `HuggingFaceModelRepository`, which knows the state of each model, `ModelFiles` for the files, `ModelFileCheck.kt`, `ModelChoiceStore` for the picked model, `FileBenchmarkRepository`, which saves each run of the test screen as JSON, and the rules of a download in `DownloadRun` and `ModelTransfer.kt`. The engine, the download jobs, the connection, the device and the Koin module are written for each platform, see "Two platforms" under [Models on the phone](#models-on-the-phone). `WorkManagerDownloadJobs` takes WorkManager as `Lazy`, so building the repository does not start it. At every opening `resumeDownloads()` asks for it on a background thread, because WorkManager, when it starts, schedules a download again that a force stop cut off. On Android 17 it already runs by then in that one case: Android sends `BOOT_COMPLETED` to an app that was force-stopped, and the `RescheduleReceiver` of WorkManager starts it on the main thread, before the first screen. Older versions of Android were not tried. While "Choose a model" is not answered, WorkManager starts a little earlier, on a background thread too: the first screen then depends on the list of models, which reads the jobs. Its manifest asks for the permissions of the download |
| `:data:settings` | A shared module. `DataStoreAppearanceRepository`, which stores the three choices by their enum names in a Preferences DataStore file, and its Koin module, `SettingsDataModule.android.kt` and `SettingsDataModule.ios.kt`. An unknown name, a damaged file or a file that cannot be read gives the defaults. After a read error, the next saved pick shows without a restart. A pick that cannot be written gives `AppearanceSaveResult.Failed` |
| `:core:database` | A shared module. The encrypted Room database `motif.db`: the tables `designs`, `collections` and `collection_designs`, `DesignDao`, `CollectionDao`, and the schema file of version 1 in `schemas/`. `DatabaseGate` tries the file before Room opens it, and deletes the database only for "Start fresh". The driver, the place of the passphrase and the folder are written for each platform. On Android `EncryptedDriver` takes the driver of SQLCipher, and `DatabasePassphrase` keeps the passphrase in a file, sealed with a key of the Android Keystore. On iOS `EncryptedDriver` calls the C library of SQLCipher, `KeychainPassphrase` keeps the passphrase in the Keychain, and `DatabaseFiles` makes the folder. [motif.md](motif.md) section 9 says more. Only this module names Room, SQLCipher and the Keystore, and only data modules may use it. They get a DAO from Koin, through `DatabaseModule.kt`, and nothing reads the database before `DesignStorage.open()` answered `Ready`. A change of a table needs a new schema file and a migration test. The code of the module has no log line. SQLCipher writes lines of its own |
| `:core:datastore` | A shared module with code for iOS only: `createPreferencesDataStore`, which puts a Preferences DataStore file into the folder `datastore` and leaves the folder out of the backup, and `applicationSupportFolder`. `:data:generation` and `:data:settings` use it. On Android each of the two makes its own file |
| `:core:model` | Kernel model: `DesignId`, `CollectionId`, `ColorTheme`, the four color themes of the app and `DYNAMIC`, the colors of the wallpaper, and `ThemeMode` (System, Light or Dark). A shared module |
| `:core:designsystem` | `MotifTheme`, a light and a dark Material color scheme for each `ColorTheme`, those of `DYNAMIC` made by Android and on iOS the same as Lime Soda, and `offeredThemes`, the themes that a platform offers, without `DYNAMIC` on iOS (`ColorSchemes.kt`), `withDecimals`, which writes a number with its decimals in a text (`Decimals.kt`), the app font and `motifTypography()`, `MotifIcons`, the wrapped experimental parts of Material (`Sticker`, `stickerShape`, `MotifLoadingIndicator`, `MotifProgressBar` and `MotifBusyProgressBar` in `ExperimentalMaterial.kt`), `BackButton`, `ChoiceButtons`, a connected button group for one choice out of a few, `SwatchButton`, a round color button that turns into a sticker with a check when it is picked, `StickerToggleButton`, a plain icon that turns into a filled sticker when it is on, in the colors that its caller picks or those of the theme, `TitleBadge`, the tilted title of Feed and Library, `FittingTitle`, the title in the top bar of Detail and of a collection, which gets smaller when it does not fit, `ColorTheme.colorScheme(darkTheme)`, `DisplayOnly`, which shows its content without touch, focus and screen reader, `ColorClouds`, the soft clouds in the three container colors of the theme behind Feed and Library, and the blur functions `GlassBackdrop`, `glassSource` and `glassBlur`, which only `:core:render` uses. The only module that uses Haze |
| `:core:render` | Draws a recipe: `DesignView`, `DesignFrame`, which scales a design so that a given size fits, by changing the density, and lays it out to fill its whole bounds, `DesignPreview`, a design in 4:5 to look at only, laid out at 360 x 450 dp, `DesignTokens`, `Slots`, `part()`, `templateRegistry` and the templates in `templates/`: `MusicCard03`, `Sampler01` and `CtaButton01`. Its tests check the template sources against the manifest files of `:data:design`. A shared module |
| `:core:ui` | What several features show in the same way: `DesignGrid`, the grid of designs with a save button on each cell and a menu on a long press, which saves the place of its last scroll by itself and goes back to it when its size changes, but not during a scroll, and follows the design at that place when the list changes (`DesignGridPlace.kt`), `CellTitle`, the title of a cell, which gets smaller, down to 9 sp, before a word breaks, `RemoveFromSavedDialog`, the question before a design leaves its collections with its save mark, `DesignCell` with `toCells`, which turns designs into cells, and `AtLeastColumns`, which gives as many columns as cells of 180 dp fit and never fewer than 2. The cell of `selectedDesign` has an outline and is read as selected. `SelectFirstDesign` opens the first design of a list by itself. Feed and Library draw their designs with it. Detail uses only the question. A shared module |
| `:core:navigation` | `Navigator`, which holds one back stack for each destination and the selected destination. It opens a screen, goes back, puts a screen in the place of the current one, or selects a destination. Back on the first screen of another destination selects the first one, home. `showDetail` puts a design in the place of the open one, `showAsFirstScreen` makes a screen the only one of its destination, `goBackFrom` closes a screen with all that lie on it, and `keyAbove` finds the screen that lies on a list. `LocalShowsTwoPanes` tells a screen that two panes show. Only `:shared` sets it. A shared module |
| `:core:testing` | `MainDispatcherRule`, `FakeDesignRepository`, `FakeCollectionRepository`, `FakeDesignStorage`, `SilentDesignStorage`, a storage that never answers, `FakeTemplateRepository`, `sampleDesign()`, the `musicCard03` manifest, `sampleTokenWording` and `samplePresets` fixtures, `FakeModelEngine`, `FakeModelRepository`, five model fixtures (`ModelFixtures.kt`), `FakeBenchmarkRepository` and `FakeAppearanceRepository`. A shared module. `MainDispatcherRule` is a JUnit 4 rule for Android tests only, so it is in `src/androidMain` |
| `:shared` | A shared module. What both apps start with, and the iOS framework `Shared`. `MainViewModel` reads the stored `Appearance` and knows the first screen (`StartScreen.kt`): the database error, "Choose a model" or Feed. It opens the database through `DesignStorage` first. When it can't be read, `DatabaseErrorScreen` shows, with "Try again", which opens the database once more, and "Start fresh" behind a question. When the first screen is known, whichever it is, the view model calls `resumeDownloads()` of `ModelRepository` once, which starts WorkManager on Android (see `:data:generation`). It takes `ModelSession` as `Lazy`, so the opening does not build it. `SharedModules.kt` lists the Koin modules of both apps. `MotifApp` draws both apps: the picked theme, and then the error screen or `MotifScreens` with the entries of every feature. `MotifShell.kt` draws the entries in one `NavDisplay`, with the bar or the rail around it. `BackStacks.kt` keeps one saved back stack for each destination, Feed and Library, each with its own screens, ViewModels and scroll positions. `BackStacks.android.kt` and `BackStacks.ios.kt` make the saved lists, because iOS needs its list of nav keys for it. It puts the name of the destination into the key of each entry, so the same design can be open in both, and it gives each entry its role as a pane. `PaneLayout.kt` picks one pane or two from the window: two from 840 dp wide and 480 dp high, with a left pane of 400, 600 or 800 dp. `PaneScenes.kt` gives the pane library this layout, with Feed, "Saved" and a collection as left panes and Detail as the right one. "Collections" is no pane and fills the window. `PickADesign.kt` is the right pane when no design is open after 500 ms. `SheetScenes.kt` draws a screen that is a sheet over the screens below it, in one pane or two. The only one is "Add to collection". It has no half stop, so one Back closes it. `MotifNavigation` draws the bar or the rail around the screens, from `AppDestination.kt`. `NavigationPlace.kt` picks bar or rail from the window and says which screens show it. Only this module names the navigation suite and the pane libraries. The code for iOS starts the iOS app: `startMotif()` starts Koin with that list, and `mainViewController()` gives Swift the view with `MotifApp` in it, and with the test screen when the framework is a debug build (`Platform.isDebugBinary`). `NavKeys.ios.kt` lists the nav keys that iOS can save, because it has no reflection. The tasks `embedEngineForXcode` and `embedCipherForXcode` copy the model engine and SQLCipher into the app. The `check` of the module links the framework for the iPhone and for the simulator |
| `iosApp/` | Not a Gradle module: the Xcode project of the iOS app, with one Swift file, `MotifApp.swift`, which starts Koin once and shows the view controller of `:shared`. Its `Info.plist` holds one key, `CADisableMinimumFrameDurationOnPhone`, without which Compose stops the app at its start. Xcode makes the other keys. A build phase runs Gradle, which makes the framework and copies the model engine and SQLCipher into the app. The app links all three. It has the id `dev.taiphuong.motif` and needs iOS 18.0 |
| `:architecture-tests` | Konsist rules for the whole project: layers, modules, visibility, ViewModels, use cases, injection, Gradle files, glass, typography, experimental Material, the renderer, Detail, the models, the network, the database, the navigation suite, the nav keys, the panes, the sheets, the name of a collection, the shared modules with the one framework, and the Xcode project with its settings files. They also read Swift files, the definitions of the two C libraries and the build files |
| `build-logic` | Gradle convention plugins, one per module kind, in `build-logic/convention/src/main/kotlin`. `motif.spotless` is applied once, in the root build, and formats every module. `IosLibraries.kt` beside them fetches the two libraries for iOS, the model engine and SQLCipher |

Each module that gives parts to the app has one Koin module in one file, which lists them: the five `impl` modules (`FeedFeatureModule.kt`), `:domain:design` and `:domain:generation` (`DesignDomainModule.kt`), the three data modules (`DesignDataModule.kt`) and `:core:database` (`DatabaseModule.kt`). A definition says how Koin builds a part, and whether the app has one instance of it. `SharedModules.kt` of `:shared` lists them for both apps, with one for `MainViewModel`. The one of `:core:database` comes in through `DesignDataModule.kt`, because only data modules may use that module. `:data:generation`, `:data:settings` and `:core:database` have one file for each platform, such as `GenerationDataModule.android.kt` and `GenerationDataModule.ios.kt`. `:core:database` also declares its module in shared code, because the shared `DesignDataModule.kt` includes it.

Planned modules are listed in [motif.md](motif.md) section 5. Each one is created when a milestone first needs it.

## Tech stack

Versions were the latest stable ones on 21 December 2026, and on 23 December 2026 for Spotless and ktlint. WorkManager and guava were added on 25 December 2026, Room, SQLCipher and `androidx.sqlite` on 26 December 2026, and Koin on 27 December 2026, in place of Hilt. iOS came in on the same day. The plugins of a shared module are parts of the Kotlin and the Android Gradle plugin, and DataStore had brought okio before the project named it. The two new libraries are the model engine and SQLCipher for iOS, both native. Kotlin, ktlint and `graphics-shapes` are older on purpose, see Known gaps.

| Area | Library | Version |
|---|---|---|
| Build | Android Gradle Plugin with built-in Kotlin | 9.5.3 |
| Build | Gradle (daemon on JDK 25, bytecode target Java 11) | 9.6.0 |
| Build | compileSdk 37.1, targetSdk 37, minSdk 31 | |
| Language | Kotlin | 2.4.21 (not 2.5.0, see Known gaps) |
| Shared modules | Kotlin Multiplatform (`org.jetbrains.kotlin.multiplatform`), with the Android library plugin for it (`com.android.kotlin.multiplatform.library`), both applied by `motif.shared.library` | 2.4.21, 9.5.3 |
| iOS targets | Kotlin/Native for `iosArm64` (iPhone) and `iosSimulatorArm64` (simulator on a Mac with Apple silicon). Gradle downloads its compiler into `~/.konan` (1.6 GB) at the first iOS build | 2.4.21 |
| iOS app | Xcode, with the iPhone 18 Pro simulator on iOS 27.3. The app needs iOS 18.0 | 27.3 |
| Code generation | KSP, for Room in `:core:database` only | 2.3.16 |
| UI | Compose BOM (UI 1.13.1, Material 3 1.5.0) | 2026.12.00 |
| UI of the shared modules | Compose Multiplatform (`org.jetbrains.compose`), through `motif.shared.compose` and `motif.shared.feature`. On Android it leads to the libraries of the Compose BOM | 1.13.0 |
| UI | activity-compose, core-ktx, lifecycle | 1.13.1, 1.20.0, 2.11.1 |
| Background blur | Haze (`haze`, `haze-blur`) | 2.3.0 |
| App font | Google Sans Flex, one variable font file inside the app (see App font) | 5.000 |
| Navigation | Navigation 3 | 1.2.2 |
| Bar and rail | `org.jetbrains.compose.material3:material3-adaptive-navigation-suite`, in `:shared` only. On Android it brings in the one of androidx, whose version the Compose BOM sets: 1.5.0 | 1.13.0 |
| Two panes | Material 3 adaptive: `adaptive-layout` and `adaptive-navigation3`, both of `org.jetbrains.compose.material3.adaptive`, named in `PaneScenes.kt` of `:shared` only. `adaptive-navigation3` brings `adaptive-navigation` with it. On Android they bring in those of androidx, whose version the Compose BOM sets, the same one | 1.3.0 |
| The fold of a foldable | Material 3 adaptive: `adaptive`, named in `TabletopFold.kt` of `:feature:detail:impl` only. It comes from Compose Multiplatform, which leads to the library of the Compose BOM on Android | 1.3.0 |
| Back inside a screen of a shared module | `navigationevent-compose`, with `NavigationBackHandler` | 1.1.1 |
| Dependency injection | Koin: `koin-core` in `:domain:design`, `:domain:generation`, `:data:design`, `:core:database` and the iOS code of `:data:generation` and `:data:settings`, `koin-android` in `:app` and the Android code of `:data:generation`, `:data:settings` and `:core:database`, and `koin-compose-viewmodel` in the `impl` modules and `:shared` | 4.2.2 |
| Async | kotlinx-coroutines | 1.11.0 |
| Nav key serialization, recipe JSON | kotlinx-serialization (core and json) | 1.13.0 |
| On-device model | LiteRT-LM (`litertlm-android`) | 0.21.0 |
| On-device model on iOS | LiteRT-LM as a C library (`CLiteRTLM.xcframework`), not from Maven, see "The libraries for iOS" under [Models on the phone](#models-on-the-phone) | 0.21.0, from the same line of the version catalog |
| Library that LiteRT-LM brings in | guava. Pinned in `:data:generation`, because LiteRT-LM brings 33.5.0, which has a known vulnerability | 33.7.2-android |
| Model download | WorkManager (`work-runtime`) | 2.12.0 |
| Koin for workers | `koin-androidx-workmanager` | 4.2.2 |
| Stored settings, picked model, state of a download | DataStore (`datastore-preferences`) | 1.3.0 |
| Files in shared code: the models with their SHA-256, the database and the stores | okio, in the version that DataStore brings | 3.17.0 |
| Database | Room 3 (`androidx.room3`: `room3-runtime`, `room3-compiler` and its Gradle plugin) | 3.0.3 |
| Database driver interface | `androidx.sqlite` | 2.7.1 |
| Encryption of the database | SQLCipher for Android (`net.zetetic:sqlcipher-android`) | 4.22.0 |
| Encryption of the database on iOS | SQLCipher as a C library (`SQLCipher.xcframework` of `sqlcipher/SQLCipher.swift`), not from Maven, see "The libraries for iOS" under [Models on the phone](#models-on-the-phone) | 4.22.0, from the same line of the version catalog |
| Unit tests | JUnit 4, kotlinx-coroutines-test, Turbine | 4.13.2, 1.11.0, 1.2.1 |
| Unit tests of the shared modules | `kotlin.test` in place of JUnit, because they also run on the iOS simulator | 2.4.21 |
| Tests of the download worker | `work-testing` | 2.12.0 |
| Check of the Koin definitions | `koin-android-test`, in `:app` only | 4.2.2 |
| Tests of the DAO on the computer. On the iOS simulator the same tests use SQLCipher | `sqlite-bundled-jvm` of `androidx.sqlite` | 2.7.1 |
| Screenshot tests | Roborazzi with Robolectric | 1.84.0, 4.18.1 |
| Screenshot tests on the iOS simulator | `roborazzi-compose-ios`, with `runSkikoComposeUiTest` of Compose Multiplatform | 1.84.0, 1.13.0 |
| Formatting | Spotless with ktlint (`android_studio` style, set in `.editorconfig`) | 8.12.0, 1.8.0 |
| Architecture tests | Konsist (needs Java 17, so `:architecture-tests` targets 17) | 0.18.1 |
| ABI check | Kotlin Gradle plugin `abiValidation` (`checkKotlinAbi`, `updateKotlinAbi`), for Android and for iOS | 2.4.21 |
| End-to-end tests | Maestro (from mobile.dev's Homebrew tap) | 2.14.0 |

Not in the version catalog yet, because no milestone has needed them: Paging 3.5.3, Glance 1.2.0 and Palette 1.1.0.

## App font

The app's own text is set in Google Sans Flex. Designs drawn by `:core:render` keep the system's sans, serif and mono fonts.

| | |
|---|---|
| File | `core/designsystem/src/commonMain/composeResources/font/google_sans_flex.ttf`, 3,910,784 bytes, not edited |
| Version | 5.000 |
| Source | `GoogleSansFlex[ROND,opsz,slnt,wdth,wght].ttf` in `github.com/google/fonts`, folder `ofl/googlesansflex`, downloaded on 23 December 2026 |
| License | SIL Open Font License 1.1, in `core/designsystem/licenses/GoogleSansFlex-OFL.txt` |
| SHA-256 | `a9ac770798857d5e8ac593ced42b22e40a7c08cec98319f92b0eccc2783a77ba` |

`Type.kt` sets the weight axis for 400, 500, 600 and 700. It also sets the `ROND` axis to 100, for round letters, in `headlineMediumEmphasized`, `titleLargeEmphasized` and `titleSmallEmphasized`. It holds the `opsz` axis at 18, the default of the font. Without that iOS picks another optical size by itself, and the letters are about 7% wider. The other axes keep the font's defaults.

## App icons

The app's icons are twenty Material Symbols in the rounded style. Screens take them from `MotifIcons` and draw them with `painterResource` of `org.jetbrains.compose.resources`.

| | |
|---|---|
| Files | `core/designsystem/src/commonMain/composeResources/drawable/ic_*.xml`, 0.5 to 2.1 KB each. Renamed. Their `android:tint` attribute is removed, because it needs a theme attribute the app does not have, and their color is `#FFFFFFFF`, because Compose resources do not know `@android:color/white` |
| Source | `symbols/android/<name>/materialsymbolsrounded/<name>_24px.xml` in `github.com/google/material-design-icons`, downloaded on 23 December 2026, `ic_settings.xml` and `ic_model.xml` on 25 December 2026, `ic_feed.xml`, `ic_library.xml`, `ic_bookmark.xml`, `ic_bookmark_filled.xml`, `ic_add_to_collection.xml`, `ic_add.xml` and `ic_more.xml` on 26 December 2026, `ic_lock.xml`, `ic_lock_open.xml` and `ic_shuffle.xml` on 27 December 2026. The filled ones are `bookmark_fill1_24px.xml` and `lock_fill1_24px.xml` |
| License | Apache License 2.0, in `core/designsystem/licenses/MaterialSymbols-NOTICE.txt`, with Google's name of each icon |

The icon on the home screen, a dark M on a green sticker, is there once for each platform. On Android it is drawn by `ic_launcher_background.xml` and `ic_launcher_foreground.xml` in `:app`. On iOS it is the picture `AppIcon.png` in `iosApp/iosApp/Assets.xcassets`, which was made from these two files. So a change of one needs a change of the other.

## How one feature works

The reference feature is Feed, which opens Detail. Paths are shortened: `...` stands for `src/commonMain/kotlin/dev/taiphuong/motif/<module path>`, and in `:app` for `src/main/kotlin/dev/taiphuong/motif`.

1. `shared/.../MotifApp.kt` calls `MotifScreens`, which creates the back stacks, the one of Feed with `ChooseModelNavKey` or `FeedNavKey` as the start, and a `Navigator`. With that navigator `MotifApp.kt` calls `feedEntry(navigator, showModelBenchmark)`, `detailEntry(navigator)` and the entries of the other screens inside `entryProvider { }`. `MotifShell` draws them, in one pane or two.
2. `feature/feed/impl/.../FeedEntry.kt` registers the entry for `FeedNavKey`. It gets `FeedViewModel` from Koin with `koinViewModel`, collects its state and calls `FeedScreen`. When `LocalShowsTwoPanes` is true, it gives the screen the open design as `selectedDesign`, and it opens the first design by itself when none is open.
3. `feature/feed/impl/.../FeedViewModel.kt` reads the templates once, collects `DesignRepository.observeDesigns()`, turns the designs into cells with `toCells` of `:core:ui`, and writes them into `FeedUiState` with `_state.update { }`. A design whose template is missing gets no cell. `FeedScreen.kt` draws the cells with `DesignGrid` of `:core:ui`. A tap on a save button calls `onSavedChange`, which saves the design or removes its save mark. The mark changes when the repository sends the designs again, so a write that fails leaves it as it is.
4. `domain/design/.../DesignRepository.kt` is the interface. `data/design/.../RoomDesignRepository.kt` implements it with `DesignDao` of `:core:database`, and `DesignDataModule.kt` binds it to the interface with Koin. `MainViewModel` has opened the database with `DesignStorage` before Feed shows.
5. Tapping a design calls `navigator.showDetail(DetailNavKey(design.id))`. A Detail that is already open is replaced. `DetailNavKey` comes from `feature/detail/api`, so Feed never sees Detail's `impl` module.
6. `feature/detail/impl/.../DetailEntry.kt` registers the entry for `DetailNavKey` and passes the key to `DetailViewModel` with `parametersOf(key)` of Koin. The ViewModel reads `key.designId`, fills the recipe's missing values from its template with `Recipe.resolved`, compiles its prompt with `compilePrompt`, and handles every user action in one `onAction(DetailAction)`. `DetailScreen` picks the layout from its own size and from the fold. `DetailTopBar.kt` holds Back, which is left out with two panes, the title, which gets smaller when it does not fit, and Save, "Add to collection" and Expand, which show only when there is a design. `Stage.kt` draws the design with `DesignFrame` from `:core:render`, and `PromptPanel.kt` shows the prompt in a card: `PromptText.kt` holds the text and draws each phrase on the color of its control group, which `TokenPanel` in `TokenLabels.kt` names together with the sticker of the group, and `CopyButton.kt` the split button, whose menu holds "Include screen sizes". `TemplatePanel.kt` is the first card, with the name of the template and its lock. `ControlPanels.kt` shows one card per group, built from the same `Panel.kt` as the prompt card, with one row per token of the template, with its range from `sharedTokens` and its label from `TokenLabels.kt`. `LabeledValue.kt` puts a label beside the pill with its value, and `ColorRow.kt` holds a color row and `ColorPicker.kt` the picker that opens under it, whose sliders take their gradients from `ColorTracks.kt`. Every edit is one `SetToken` action: the ViewModel checks the value, changes the recipe and compiles the prompt again.
7. A tap on Save in Detail sends `ToggleSave`. A design that was not changed gets the save mark or loses it. A changed one is stored with `saveCopy` as a new design, and Detail then shows that copy. The opened design stays as it was. `DetailMessageSnackbar.kt` says what happened, also when the save failed. When the design is in a collection and would lose its save mark, `DetailScreen` asks with `RemoveFromSavedDialog` first. A tap on "Add to collection" stores a changed design in the same way. The state then names the design in `designForCollections`, and `DetailEntry.kt` opens the sheet for it.
8. A tap on a lock in Detail sends `SetTokenLocked`, `SetPanelLocked` or `SetTemplateLocked`, and `DetailUiState` holds the locks. They live as long as the ViewModel and never go into the saved state. A tap on Shuffle (`ShuffleButton.kt`) sends `Shuffle`. The ViewModel calls the use case `ShuffleDesign`, which reads the templates and the presets from `TemplateRepository`. `shuffleRecipe` then gives every open token a new value, from one style and one tone with which the text can be read. A token that the style does not name gets a value of its shared range. The result goes into the state as an edit does, so Save keeps it as a new design. When nothing can change, the message is "Everything is locked".
9. `feature/library/impl/.../saved/LibraryViewModel.kt` collects `DesignRepository.observeSavedDesigns()` and shows the cells in the same `DesignGrid`. `TagChips.kt` draws the chips that filter them by tag.
10. A long press on a cell opens its menu (`DesignCellMenu.kt` of `:core:ui`). "Add to collection" calls `navigator.navigate(AddToCollectionNavKey(id))`, and `SheetScenes.kt` of `:shared` draws that screen as a sheet. `AddToCollectionViewModel` reads the collections from `CollectionRepository` and writes each tick at once. A design that gets into a collection gets the save mark too.
11. The switch in Library calls `navigator.showAsFirstScreen` with the key of the other view. A card of "Collections" opens `CollectionNavKey`. `CollectionViewModel` handles its actions in one `onAction(CollectionAction)`. A new name goes through `CreateCollection` and a changed one through `RenameCollection`. Both ask `checkCollectionName` first, and `CollectionNameDialog.kt` says why a name is refused. When the collection is deleted, its state says `isGone`, and `CollectionEntry.kt` closes the screen.

## Models on the phone

No model file is in the APK or in git. The user downloads one in the app.

**Two platforms.** The rules are shared code. These parts are written for each platform:

| Part | Android | iOS |
|---|---|---|
| Engine | `LiteRtModelEngine` with the Android library, on the GPU, then the CPU | `LiteRtModelEngine` with the C library, on the CPU only |
| Download jobs | `WorkManagerDownloadJobs`, `ModelDownloadWorker` and `DownloadNotification`. They go on in the background | `CoroutineDownloadJobs` and `ActiveDownloadStore`. They run only while the app is in front |
| Connection | `HttpModelTransfer` | `UrlSessionModelTransfer` |
| Folders, free space, memory and name of the device, and the time for the name of a benchmark file | `AndroidDevice` | `IosDevice` |
| Koin module | `GenerationDataModule.android.kt` | `GenerationDataModule.ios.kt` |

Both apps show the same model screens: "Choose a model", "AI models" and, in a debug build, the test screen. On iOS there is no notification, and the only sign of a download is its card.

**The list.** `data/generation/models.json` names five models, in the order of the list: Gemma 4 E2B, Gemma 4 E4B, Qwen2.5 1.5B, Qwen3 1.7B and Qwen3 0.6B. It is the only place in the app's code that names a model. It has the format of the list in the Google AI Edge Gallery, plus three keys of Motif: `sha256`, `recommended` and `slow`. The mark "Recommended" goes to the first model that may have it and whose memory fits the phone: Gemma 4 E2B from 8 GB on, Qwen2.5 1.5B from 4 GB on, and no model below that.

**The files.** A model file lives in the app's private files folder, in `files/models`. Only the app can write there. In the debug build, `adb shell run-as` can write there too. A file that is not complete ends in `.part`. A model is ready when a file with the right name and the exact size is there. Delete also removes the files that the engine made for the model in the app's cache folder. On iOS the models are in `Library/Application Support/models`, with the folders `datastore` and `benchmarks` beside it. Each folder has a flag that keeps it out of the backup: `IosDevice` sets it on `models` and `benchmarks`, and `:core:datastore` on `datastore`. The cache of the engine is in `Library/Caches/engine`, which iOS never backs up.

**The download.**

1. The first start shows "Choose a model" until the user starts a download or taps "Not now". Later the list is in Settings, "AI models".
2. `DownloadModel` starts a job, on Wi-Fi only. One download runs at a time, and it needs free space for the missing bytes and 500 MB more, on iOS also for the cache of the engine, as large as the file. On Android a notification shows the progress and has a Stop button.
3. A job makes one or more runs. Each is a `DownloadRun`, which holds the rules in shared code: the free space, the limits, the check and the final name. It loads the file through `ModelTransfer`, whose two classes are the only ones that open a connection. `ModelTransfer.kt` holds the rules that say what a reply is good for. The address holds the exact revision of the model. After a cut or a Stop, the next run goes on from the saved bytes.
4. The job ends with an error after 10 runs in a row without progress, or when it has loaded more than 3 times the size of the file. On iOS a run without Wi-Fi ends at once and does not count, and the next one comes after 10 seconds. The other waits are those of WorkManager.
5. `ModelFileCheck.kt` compares the size and the SHA-256 with the list. Only then does the file get its real name. A wrong file is deleted.
6. `resumeDownloads()` goes on with a download that the end of the app cut off. On iOS `ActiveDownloadStore` remembers which one it was.

**The engine.** Every request goes through `ModelSession`, one at a time. The first request loads the picked model, and the next ones use it again. The session closes the model after 60 seconds without a request, when the app goes to the background, when the user picks another model, and before its file is deleted. It always waits for the reply that is running. The engine writes these lines to the log, on Android with the tag `Motif`. The last one is for Android only:

```
Model loaded: <name>
Model closed: <name>
Model close failed: <name> (<exception class>)
```

What is different on iOS is in [motif.md](motif.md) section 7.2.

**The libraries for iOS.** Android gets LiteRT-LM from Maven. For iOS it is a C library, `CLiteRTLM.xcframework`, with one part for the iPhone and one for the simulator. Kotlin calls it, and no Swift code does.

1. The task `fetchEngineLibrary` of `:data:generation` loads it from the release of LiteRT-LM on GitHub. The task is written in `IosLibraries.kt` of `build-logic`. Every build for iOS that needs this module runs it, and a build for Android never does. The first one downloads 100 MB. Then the library is in `engine/ios/<version>/` at the top of the project, with 96 MB. The folder is ignored by git, and `clean` leaves it there. Each worktree needs its own.
2. Two SHA-256 sums are pinned in the same file. The one of the archive is checked before it is unpacked, and the one over all files of the library each time the task runs. So a file that was changed, removed or added stops the build, also a header. The library is then deleted, and the next build fetches it again. When the library is a link or holds one, only the link is deleted, and the files behind it stay. That does not hold for a link higher up, such as `engine/` itself, so do not link that folder to the one of another worktree. Only a `.DS_Store` of Finder does not count. The headers are an input of the binding for Kotlin, so it is made again when one changes.
3. `litertlm.def` binds three headers of the library as the Kotlin package `litertlm`. The header of its downloader, `model_sync.h`, is not bound.
4. `Shared` is a static framework, so the app has to link the library itself and to bring it along. `embedEngineForXcode` of `:shared` copies the part that Xcode builds for into the app.

SQLCipher for iOS comes in the same way, from the release of `sqlcipher/SQLCipher.swift` on GitHub. `fetchCipherLibrary` of `:core:database` downloads 52 MB and unpacks only the two iOS parts, 23 MB, into `cipher/ios/<version>/`. `sqlcipher.def` binds one header, `sqlite3.h`, as the package `sqlcipher`, and `embedCipherForXcode` copies the library into the app.

**The test screen.** "Model benchmark" in Feed shows only in a debug build, on Android and on iOS. Pick a ready model and tap Run. Each finished run is saved as `benchmarks/benchmark-<date>-<time>.json` in the app's external files folder on Android, and in `Library/Application Support/benchmarks` on iOS. Pull the runs from Android with:

```
adb pull /storage/emulated/0/Android/data/dev.taiphuong.motif/files/benchmarks/ docs/features/<feature>/evidence/
```

The same 10 requests also run as the test `EngineBenchmarkTest` on the iOS simulator, with a model file that stays on the Mac. The command is in [conventions.md](../.claude/rules/conventions.md).

**A copied file, for development.** On Android only a debuggable build takes a file from the computer, because `run-as` does not work with a release build. The known gaps below say what that means while the release build has the fake key. Download the file at the revision that `models.json` names into the git-ignored `models/` folder, then copy it into the private folder of the app. The app takes it when its name and size are right. The SHA-256 is checked for downloads in the app only, so compare it yourself.

```
adb shell run-as dev.taiphuong.motif mkdir -p files/models
adb exec-in run-as dev.taiphuong.motif sh -c 'cat > files/models/<file name>' < models/<file name>
```

An open "AI models" screen shows a copied file only after the screen is opened again. On iOS a file can be copied into the app on a simulator. `.claude/rules/flows.md` holds the commands.

Until part 8 of Milestone 3, the model files were in the app's folder on the shared storage. The app does not read or delete a file there any more. To move one, read the free space first with `adb shell df -h /data`, because both copies are on the device for a moment. The shell reads the file and `run-as` writes it, because `run-as` can't read the old place:

```
adb shell run-as dev.taiphuong.motif mkdir -p files/models
adb shell "cat /storage/emulated/0/Android/data/dev.taiphuong.motif/files/models/<file name> | run-as dev.taiphuong.motif sh -c 'cat > files/models/<file name>'"
adb shell run-as dev.taiphuong.motif ls -l files/models
adb shell rm /storage/emulated/0/Android/data/dev.taiphuong.motif/files/models/<file name>
```

Run the last line only when the size of the new file is the one of the list.

## Where to find things

| I want to change... | Go to |
|---|---|
| A screen or its ViewModel | `feature/<name>/impl` |
| How another feature opens a screen | `feature/<name>/api` (then run `./gradlew updateKotlinAbi`) |
| A business rule or a domain model | `domain/<name>` |
| Where data is stored or loaded | `data/<name>` |
| App colors, color themes, the app font, icons, stickers, the back button, button groups, the save button, the title badge, the title that fits its bar, the clouds behind Feed and Library or the blur functions | `core/designsystem` |
| A template, or how a recipe is drawn | `core/render` |
| The grid of designs, its cell with its menu, or the question "Remove from saved?" | `core/ui` |
| "Saved", "Collections", a collection or the sheet "Add to collection" | `feature/library/impl`, in the subfolders `saved`, `collectionlist`, `collection` and `addtocollection` |
| The rule for the name of a collection | `CollectionName.kt` in `domain/design`, and `CharacterCategory.android.kt` and `CharacterCategory.ios.kt` for the kind of a character |
| Code of a shared module that needs Android or iOS | `src/androidMain` and `src/iosMain` of the module, in a file that ends in `.android.kt` or `.ios.kt`. `MainDispatcherRule.kt` of `:core:testing` is the one exception |
| A template's default values or prompt, the wording of a token, or the styles and color tones of Shuffle | `data/design/assets` |
| What Shuffle changes and how it picks | `Shuffle.kt` in `domain/design` |
| The locks or the Shuffle button | `LockButton.kt`, `ControlPanels.kt`, `TemplatePanel.kt` and `ShuffleButton.kt` in `feature/detail/impl` |
| A table or a query of the database, its passphrase or its key | `core/database`, with `DatabasePassphrase.android.kt` and `KeychainPassphrase.ios.kt` for the passphrase |
| The folder of the DataStore files on iOS | `core/datastore` |
| The database error screen | `DatabaseErrorScreen.kt` in `shared` |
| How a design is saved in a row, or the sample designs | `DesignRows.kt` and `SampleDesigns.kt` in `data/design` |
| The list of models | `data/generation/models.json` |
| The download of a model | `DownloadRun.kt`, `WorkManagerDownloadJobs.android.kt`, `ModelDownloadWorker.android.kt`, `CoroutineDownloadJobs.ios.kt`, `ModelTransfer.kt`, `HttpModelTransfer.android.kt` and `UrlSessionModelTransfer.ios.kt` in `data/generation` |
| When a model is loaded and closed | `domain/generation/.../ModelSession.kt` |
| How the engine is called | `LiteRtModelEngine.android.kt` and `LiteRtModelEngine.ios.kt` in `data/generation` |
| The libraries for iOS, the engine and SQLCipher: their sums, their headers and their way into the app | `IosLibraries.kt` in `build-logic/convention`, `litertlm.def` in `data/generation/src/nativeInterop/cinterop`, `sqlcipher.def` in the same folder of `core/database`, and `registerEmbedForXcode` in `shared/build.gradle.kts` |
| The folders, the free space or the memory of the device | `AndroidDevice.android.kt` and `IosDevice.ios.kt` in `data/generation` |
| "AI models" or "Choose a model" | `aimodels/AiModelsScreen.kt` and `choosemodel/ChooseModelScreen.kt` in `feature/settings/impl` |
| The list of screens in the app | `shared/.../MotifApp.kt` |
| The items of the bar and the rail, or the screens that show them | `AppDestination.kt` and `NavigationPlace.kt` in `shared` |
| When two panes show, and how wide the left one is | `PaneLayout.kt` in `shared` |
| Which screens are panes | `PaneScenes.kt` in `shared` |
| Which screens are sheets, and how a sheet opens and closes | `SheetScenes.kt` in `shared` |
| Detail on a foldable that is half open | `TabletopFold.kt` and `AroundFold.kt` in `feature/detail/impl` |
| A library version | `gradle/libs.versions.toml` |
| How a kind of module is built | `build-logic/convention` |
| The format rules of the code | `.editorconfig`, and `motif.spotless.gradle.kts` in `build-logic/convention` for which files they cover |
| An architecture rule | `architecture-tests/src/test/kotlin` and `.claude/rules/` |
| An end-to-end flow | `.maestro/` |
| The iOS app | `shared/src/iosMain` for its start and its shell, `iosApp/iosApp/MotifApp.swift`, and `iosApp/iosApp.xcodeproj` for the Xcode project |
| What both apps start with | `shared/src/commonMain` |
| What the iOS framework holds | `shared/build.gradle.kts` and `shared/src/iosMain` |
| How the iOS app is built and started with one command | `scripts/run_ios.sh` |
| How the error screen of the database is tried on iOS | `scripts/ios_error_screen.sh` |
| How the frame times of a slider drag and of a Feed scroll are measured | `scripts/frame_times.py` |
| How saved runs of the test screen are checked and compared | `scripts/check_runs.py` and `scripts/blind_comparison.py` |

## Tests

The final test of Milestone 4 ran every test again from scratch on 27 December 2026, three times: on commit `520bc6f`, with 1417 tests, after its first fix round on commit `7e26fd5`, and after its second fix round on commit `ec03abb`, both with the 1427 tests of the table. All passed each time. 253 of them are screenshot tests, with one baseline image each. The 36 tests of the Python scripts passed too.

| Module | Tests | Of these, screenshots |
|---|---|---|
| `:app` | 94 | 20 |
| `:domain:design` | 105 | |
| `:domain:generation` | 113 | |
| `:domain:settings` | 2 | |
| `:data:design` | 79 | |
| `:data:generation` | 143 | |
| `:data:settings` | 8 | |
| `:core:database` | 44 | |
| `:core:designsystem` | 41 | 12 |
| `:core:render` | 51 | 18 |
| `:core:ui` | 38 | 4 |
| `:core:navigation` | 21 | |
| `:feature:feed:impl` | 47 | 22 |
| `:feature:library:impl` | 146 | 64 |
| `:feature:detail:impl` | 212 | 49 |
| `:feature:benchmark:impl` | 35 | 6 |
| `:feature:settings:impl` | 184 | 58 |
| `:architecture-tests` | 64 | |

- Milestone 4 added these tests. The table above counts them:
  - `:core:database`: `DesignDaoTest` and `CollectionDaoTest` on an in-memory database, `SchemaFileTest`, `DatabasePassphraseTest` and `EncryptedDatabaseGateTest`.
  - `:domain:design`: `CollectionNameTest`, also for invisible characters and for emoji that are glued from several, such as 🙂‍↔️, `CreateCollectionTest` and `RenameCollectionTest`, which show that a refused name writes nothing, `PresetsTest`, `ShuffleTest` and `ShuffleDesignTest`. New cases in `DesignTest`, `ContrastTest` and `RecipeResolvedTest`.
  - `:data:design`: `DesignRowsTest`, `RoomDesignRepositoryTest`, `RoomCollectionRepositoryTest`, `EncryptedDesignStorageTest`, `SampleRecipesTest`, `PresetsJsonTest`, `PresetsFileTest`, which checks the names in `presets.json`, the values of one style and one tone, and the text contrast of every pair, and `ShuffleOfSamplesTest`, which shuffles each sample design 100 times with random locks.
  - `:core:designsystem`: `StickerToggleButtonTest`, and new cases in `ColorSchemesTest`.
  - `:core:render`: `DesignPreviewTest`.
  - `:core:ui`: `DesignCellTest`, also for the title of a cell, `AtLeastColumnsTest`, `DesignGridTest`, also for the menu of a cell and the place after a turn, `DesignGridScreenshotTest`, `SelectFirstDesignTest` and `RemoveFromSavedDialogTest`.
  - `:core:navigation`: new cases in `NavigatorTest` for two back stacks, the panes and the views of Library.
  - `:feature:feed:impl`: new cases in `FeedViewModelTest` and `FeedScreenTest` for Save, the selected cell and the menu.
  - `:feature:detail:impl`: new cases in `DetailViewModelTest` and `DetailScreenTest` for Save, collections, the fold, the locks and Shuffle, and new pictures in `DetailScreenScreenshotTest` and `DetailSizesScreenshotTest`.
  - `:feature:library:impl`, "Saved": `LibraryViewModelTest`, `LibraryScreenTest`, `LibraryScreenScreenshotTest` and `LibrarySizesScreenshotTest`.
  - `:feature:library:impl`, "Collections": `CollectionListViewModelTest`, `CollectionListScreenTest`, `CollectionListScreenScreenshotTest` and `CollectionListSizesScreenshotTest`.
  - `:feature:library:impl`, a collection: `CollectionViewModelTest`, `CollectionScreenTest`, `CollectionScreenScreenshotTest` and `CollectionSizesScreenshotTest`.
  - `:feature:library:impl`, the sheet and the name: `AddToCollectionViewModelTest`, `AddToCollectionSheetTest`, `AddToCollectionSheetScreenshotTest`, `CollectionNameDialogTest`, which reads the text of each refused name, and `CollectionNameDialogScreenshotTest`.
  - `:app`, all in `:shared` since Milestone 5: `DatabaseErrorScreenTest`, `DatabaseErrorScreenScreenshotTest`, `NavigationPlaceTest`, `MotifNavigationTest`, `MotifNavigationScreenshotTest`, `PaneLayoutTest`, `PaneScenesTest`, which checks the widths of the panes, Back, what a turn keeps and the sheet, and `PaneShellScreenshotTest`. The last two draw the real `MotifShell` with stand-in screens. New cases in `MainViewModelTest`.
  - `:architecture-tests`: `DatabaseRulesTest`. Only `:core:database` names Room, SQLCipher and the Keystore, only data modules use it, and it never logs.
  - `:architecture-tests`: `NavigationRulesTest`. Only `:shared` names the navigation suite, no nav key holds a text, and only `SheetScenes.kt` names `ModalBottomSheet`.
  - `:architecture-tests`: `PaneRulesTest`. Only `PaneScenes.kt` names the pane libraries and their opt-in, in `:shared` and in every other module, and outside `:shared` only `TabletopFold.kt` names the adaptive library.
  - `:architecture-tests`: `CollectionRulesTest`. Only `CreateCollection` and `RenameCollection` call `checkCollectionName`.
  - `:architecture-tests`: new cases in `RenderRulesTest`, `:core:ui` imports nothing from features or data, and in `DetailRulesTest`, `DetailViewModel` takes no `SavedStateHandle`, so values and locks stay out of the saved state.
- Part 1 of Milestone 5 added these tests. The table above does not count them:
  - `:app`: `MotifGraphTest`, which reads the constructor of every part and fails when one has no definition, and `MotifApplicationTest`, which builds every repository and use case in the started app, checks that a part with a state is one instance, checks the worker factory of WorkManager, and checks that the opening builds neither `ModelSession` nor WorkManager before the first screen is known. A new case in `MainActivityTest`: the extras of the start intent are gone after the start. New cases in `MainViewModelTest`: the opening does not build `ModelSession`, and the downloads resume once, when the first screen is known.
  - `:data:generation`: `GenerationDataModuleTest`, which builds the download worker with the worker factory of Koin. New cases for `HuggingFaceModelRepository`, which are in `HuggingFaceModelRepositoryOnAndroidTest` since part 3: the answer to "Choose a model" is read without WorkManager, and `resumeDownloads()` starts it on a background thread.
  - `:core:database`: `DatabaseModuleTest`, which checks that the passphrase, the gate and the database are one instance each.
  - `:architecture-tests`: `InjectionRulesTest`. Only module files, entry files and the files that start an app (`MotifApplication.kt`, `MainActivity.kt`, `MotifApplication.ios.kt` and `MainViewController.ios.kt`) name Koin, and no code, build file, version catalog, keep rule or manifest names Hilt, Dagger or `javax.inject`.
  - `:architecture-tests`: `DefinitionRulesTest`. Every ViewModel is named in a Koin module file of its own module, and every Koin module is in the list of `SharedModules.kt` or included by another module. No definition is built when Koin starts: no code names `createdAtStart` or `createEagerInstances`.
- At the end of part 1 of Milestone 5 (27 December 2026), every check ran again from scratch: 1456 tests, all passed, 253 of them screenshot tests whose pictures match the baselines of Milestone 4, and the 36 tests of the Python scripts. All thirteen flows passed on the final code, each at its first try: `engine-reuse.yaml` and `model-benchmark.yaml` with the debug build on the `Pixel_10_Pro_XL` emulator, and the other eleven with the release build on the `Motif_No_Model` emulator. The release APK has 77,261,472 bytes, 22,681 more than after Milestone 4, and no new component or permission. A download that was started in the release build ran, so the worker factory of Koin builds the worker with R8. The opening builds fewer parts since pull request 1f, but no faster start was measured. On the emulator, 18 cold starts each, in turns, had a median of 194 ms before 1f and 189.5 ms after. On the vivo, 12 cold starts each, in turns in one session, had a median of 344 ms with the release build of Milestone 4 and 353 ms with the one of part 1, with the same average (342 and 343 ms). So nothing shows that part 1 is slower or faster than Milestone 4. The limit of 300 ms was not met with either build that afternoon. The phone was warm (37 to 38 °C). In the morning the build of Milestone 4 had 258 ms. A session with the phone at rest still has to show the limit.
- Part 2 of Milestone 5 added these tests to `:architecture-tests`. The table above does not count them:
  - `SharedCodeRulesTest`. Every production file of a shared module is shared, or is in the folder of its platform with the platform in its name. Every shared module applies a shared plugin, and only `:shared` makes an iOS framework.
  - `UseCaseRulesTest`: a new case, which fails when the rule for use cases finds none.
- The tests in `src/commonTest` of a shared module run twice: on the computer (`testAndroidHostTest`) and on the iOS simulator (`iosSimulatorArm64Test`). `./gradlew check` runs both, and `./gradlew test` only the first. No simulator has to be started for it. Since part 2 of Milestone 5 these are the 220 tests of the three domain modules, since part 3 also most tests of `:data:generation`, and since part 4 the tests of the two DAOs, 78 of the 79 tests of `:data:design` and the 8 of `:data:settings`. Since part 5 the 7 tests of `FeedViewModel`, the 40 of `DetailViewModel` and the 27 of `MainViewModel` run there too, and since part 6 the 29 of the four view models of Library, and since part 7 the 31 of the three view models of Settings and the 13 of `BenchmarkViewModel`.
- The pictures of a shared module are drawn twice, on the computer and on the iOS simulator, each with its own baselines: `src/screenshots/androidHostTest/` and `src/screenshots/iosSimulatorArm64/`. Since part 7 of Milestone 5 all 253 have an iOS picture: `:core:designsystem` 12, `:core:render` 18, `:core:ui` 4, Feed 22, Detail 49, Library 64, Settings 58, the test screen 6 and `:shared` 20. `PictureRulesTest` has no reason for a missing one any more.
  - Record: `./gradlew recordRoborazziIosSimulatorArm64`. Compare, in its own call: `./gradlew verifyRoborazziIosSimulatorArm64`. Both work for one module too, as `:core:render:verifyRoborazziIosSimulatorArm64`.
  - What both tests draw is a composable in `src/commonTest`. The iOS test has the name of the Android test and calls `iosPicture`, in the `IosPicture.ios.kt` of its module, with the size, density and font scale of its Android twin. In Feed, Detail and the test screen its `beforePicture` scrolls, taps or types first, and in the pictures of the panes it moves the clock until "Pick a design" shows. In Settings and `:core:designsystem` `stoppedAtMillis` stops the clock after 1,000 ms, because a progress bar never stands still. A dialog has a `Box` of full size behind it on iOS, because without it the picture is empty.
  - `./gradlew check` runs the iOS tests but takes no pictures and compares none. It only finds a screen that throws.
- At the end of part 2 of Milestone 5 (27 December 2026), every check ran again from scratch on commit `e51e42d`: 1462 tests on the computer, 253 of them screenshot tests whose pictures match the baselines of Milestone 4, and 220 tests on the iOS simulator. All passed. `checkKotlinAbi` ran in the five `api` modules, and the framework was linked for the iPhone and for the simulator. `./gradlew check --rerun-tasks` took 82 to 97 seconds in the runs with iOS, and 90 seconds before iOS came in. The release build, the flows, the 36 tests of the Python scripts and the iOS app ran shortly before, with the code of commit `4d7bbba`. After it only one test and documents changed. The Python tests passed. The release build holds the same 245 libraries as before the part, and its APK has 77,261,472 bytes, exactly as after part 1. Its content is about 2.5 KB bigger, which fits into empty bytes that the APK had before. `scripts/run_ios.sh` built the iOS app and started it on the iPhone 18 Pro simulator, where it showed the sentence of `:shared`. All thirteen Maestro flows passed, each at its first run: `engine-reuse.yaml` and `model-benchmark.yaml` with the debug build on the `Pixel_10_Pro_XL` emulator, and the other eleven with the release build, with R8, on the `Motif_No_Model` emulator.
- Part 3 of Milestone 5 added these tests. The table above does not count them:
  - `:data:generation`, on both platforms: `DownloadRunTest`, which checks the rules of one run of a download, and new cases for the mark "Recommended" and for a redirect. The tests of the shared files moved to `src/commonTest`. One test server, `TestFileServer`, answers on both platforms, and only its sockets are written twice.
  - `:data:generation`, on iOS only: `IosDeviceTest`, also for the backup flag of the folders, `ModelTransferOnIosTest`, also for the settings that refuse mobile data, `CoroutineDownloadJobsTest`, also for a download that goes on after the end of the app, `GenerationDataModuleTest`, also for a recommended model, `LiteRtModelEngineTest`, and `EngineBenchmarkTest`, which runs only when it gets a model file.
  - `:data:generation`, on Android only: `PreferencesDataStoreTest`, which checks that the two DataStore files keep their names, `AndroidDeviceTest`, `BackendFallbackOnAndroidTest` and `HuggingFaceModelRepositoryOnAndroidTest`.
  - `:architecture-tests`: `IosProjectRulesTest`. The Xcode project and each `.plist`, `.xcconfig` and `.entitlements` file name no team, no signing identity, no profile, no `get-task-allow` and no exception for unsafe connections.
  - `:architecture-tests`: new cases in `NetworkRulesTest`, `ModelRulesTest` and `SharedCodeRulesTest`. They hold what may connect on iOS and in the build, who names the C library, which of its headers are bound, and what a file for one platform may hold and name. Each rule has a case with a planted fault.
- At the end of part 3 of Milestone 5 (28 December 2026), every check ran again from scratch on commit `3506a2e`: 1501 tests on the computer, 253 of them screenshot tests whose pictures match the baselines of Milestone 4, and 365 tests on the iOS simulator. All passed. The simulator has 366 now, because the test for a recommended model in `GenerationDataModuleTest` came after that run. `./gradlew check --rerun-tasks` took 1 minute and 50 seconds. The 36 tests of the Python scripts passed shortly before, on commit `3a1d0af`. After it only documents changed. `EngineBenchmarkTest` ran with Gemma 4 E2B on the simulator and gave 10 of 10 valid recipes without a retry, the slowest in 3.3 seconds, with a median of 2.9 seconds. `scripts/run_ios.sh` built the iOS app and started it, and it showed both sentences of `:shared`. The release APK has 77,309,732 bytes, 48,260 more than after part 2. All thirteen Maestro flows passed: `engine-reuse.yaml` and `model-benchmark.yaml` with the debug build on the `Pixel_10_Pro_XL` emulator, and the other eleven with the release build, with R8, on the `Motif_No_Model` emulator. Six of them were first started while `shuffle.yaml` still ran on the same emulator, and ended without a step. Started one after the other, each passed. In the release build one real download of 343 MB, Qwen3 0.6B, was checked, picked and deleted again.
- At the end of part 4 of Milestone 5 (28 December 2026), every check ran again from scratch on commit `6ac6ecb`: 1523 tests on the computer, 253 of them screenshot tests whose pictures match the baselines of Milestone 4, and 486 tests on the iOS simulator. All passed. `./gradlew check --rerun-tasks` took 1 minute and 41 seconds. The 36 tests of the Python scripts passed too. After it only documents changed. The engine benchmark of iOS did not run with a model. The iOS app showed 10 designs on a new simulator, also after a restart, and "can't be opened" after the Keychain was reset, with the database file unchanged. On Android a saved design, a collection and the theme picks were still there after the build of part 4 went over the one of part 3. The release APK has 77,306,167 bytes, 3,565 less than after part 3. All thirteen Maestro flows passed: `engine-reuse.yaml` and `model-benchmark.yaml` with the debug build on the `Pixel_10_Pro_XL` emulator, and the other eleven with the release build, with R8, on the `Motif_No_Model` emulator. `shuffle.yaml` needed a second run, because its emulator was not connected at the first one.
- Part 4 of Milestone 5 added these tests. The table above does not count them:
  - `:core:database`, on iOS only: `EncryptedDriverTest`, which writes a design, opens the database again and checks that the file is not plain, that the linked library is SQLCipher and that a wrong key fails, `EncryptedDatabaseGateOnIosTest`, `DatabaseFilesTest` for the backup flag, and `DatabaseModuleTest`.
  - `:core:datastore`: `PreferencesDataStoreTest`, which checks the folder and its backup flag.
  - `:architecture-tests`: new cases in `DatabaseRulesTest`. They hold who names the Keychain and the C library of SQLCipher, that no other SQLite is used or linked, that the Keychain item stays on this device, and that neither `:shared` nor a Swift file logs. Each rule has a case with a planted fault.
- Part 5 of Milestone 5 added these tests. The table above does not count them:
  - `:shared`, on iOS only: `NavKeysTest`, which checks that each nav key of the iOS app comes back equal through the saved state.
  - `:feature:detail:impl`: a new case in `DetailScreenTest`. Back is left to the app while an expanded design leaves the screen.
  - `:core:designsystem`, `:core:render`, `:core:ui`, `:feature:feed:impl`, `:feature:detail:impl` and `:shared`, on iOS only: the 109 pictures, one test for each.
  - `:architecture-tests`: `PictureRulesTest`. Each Android picture of a shared module has an iOS picture of the same name, or a reason in the test. A reason that is no longer needed fails too.
  - `:architecture-tests`: new cases in `LayerRulesTest`, only `:app` imports from `:shared`, in `NavigationRulesTest`, the iOS app can save every nav key that a shared screen names, in `IosProjectRulesTest`, one key in `Info.plist` and no start address, and in `InjectionRulesTest`, `DefinitionRulesTest` and `SharedCodeRulesTest`.
- At the end of part 5 of Milestone 5 (28 December 2026), before its final test, every check ran again from scratch on commit `68acdc1a`: 1536 tests on the computer, 253 of them screenshot tests whose pictures match the baselines of Milestone 4, and 670 tests on the iOS simulator, 109 of them pictures. All passed. `./gradlew check --rerun-tasks` took 4 minutes and 7 seconds. In 5j the same command took 2 minutes and 17 seconds, and the cause of the difference was not looked for. The comparison of the 109 iOS pictures, `./gradlew verifyRoborazziIosSimulatorArm64`, took 5 minutes and 45 seconds. The 36 tests of the Python scripts passed too. The release APK has 77,339,827 bytes, 33,660 more than after part 4. The release build was not made from scratch, because no code had changed since the one before it.
- Part 6 of Milestone 5 added these tests. The table above does not count them:
  - The 29 tests of the four view models of Library run on the iOS simulator too.
  - `:feature:library:impl` and `:shared`, on iOS only: 64 and 16 pictures, one test for each.
  - `:core:ui`: eight new cases in `DesignGridTest`. A grid that gets wider and narrow again shows the same place, a new size during a drag moves nothing, and the place follows its design when the list changes.
  - `:data:design`: two new cases in `EncryptedDesignStorageTest`. "Start fresh" deletes nothing after the storage was opened, and a second one keeps what the first one opened.
  - `:architecture-tests`: new cases for log lines in the features, `:core:ui` and `:core:render`, for the start of Koin on iOS, for a nav key that is imported with `as`, and for the names of UIKit.
- At the end of part 6 of Milestone 5 (28 December 2026), its final test ran every check again from scratch on commit `4e98cac6`: 1555 tests on the computer, 253 of them screenshot tests whose pictures match the baselines of Milestone 4, and 781 tests on the iOS simulator, 189 of them pictures. All passed. `./gradlew check --rerun-tasks` took 2 minutes and 54 seconds, and the comparison of the 189 iOS pictures right after it 5 minutes and 52 seconds. The 36 tests of the Python scripts passed too. Eight flows passed on the iPhone simulator, two on the iPad simulator and eleven on `Motif_No_Model`. `engine-reuse.yaml` and `model-benchmark.yaml` were not run, because the emulator with the model file was in use. The release APK has 77,327,107 bytes. It was started on `Motif_No_Model`, signed with the debug key.
- Part 7 of Milestone 5 added these tests. The table above does not count them:
  - The 31 tests of the three view models of Settings and the 13 of the test screen run on the iOS simulator too.
  - `:feature:settings:impl` and `:feature:benchmark:impl`, on iOS only: 58 and 6 pictures, one test for each.
  - `:shared`, on iOS only: `IosGraphTest`, which builds every part of the iOS app and fails when one is missing. `NavKeysTest` also saves `AppearanceNavKey`, `AiModelsNavKey` and `ChooseModelNavKey`.
  - `:core:designsystem`: `DecimalsTest`, which checks that a number in a text has the asked decimals and is rounded, and how a whole number is written.
  - `:feature:settings:impl`, on the computer only: a case in `ModelTextsTest` for a phone in Arabic, where both numbers of a model have the digits of the phone.
  - `:data:generation`: two new cases in `DownloadSpaceTest` for the cache of the engine, and one in the iOS `GenerationDataModuleTest`, which checks that the iOS app counts it.
  - `:architecture-tests`: one rule for log lines in all code, and new cases for the clipboard, for a definition that Koin gets after the start, for a wildcard import of a feature `api`, and for a ViewModel or a screen in a file for one platform or in `:app`.
- At the end of part 7 of Milestone 5 (28 December 2026), its final test ran every check again from scratch on commit `77f01d4b`: 1568 tests on the computer, 253 of them screenshot tests whose pictures match the baselines of Milestone 4, and 896 tests on the iOS simulator, 253 of them pictures. All passed. `./gradlew check --rerun-tasks` took 2 minutes and 11 seconds, and the comparison of the 253 iOS pictures right after it 5 minutes and 46 seconds. The 36 tests of the Python scripts passed too. All thirteen flows passed on iOS, twelve on the iPhone simulator and `panes.yaml` on the iPad simulator, and on Android, eleven on `Motif_No_Model` and `engine-reuse.yaml` and `model-benchmark.yaml` on the emulator with the model file.
- Part 8 of Milestone 5 added these tests. The table above does not count them:
  - `:core:ui`, `:feature:library:impl` and `:feature:detail:impl`, on the computer only: one case each for a phone in Arabic, in `RemoveFromSavedDialogTest`, `CollectionNameDialogTest` and `ColorPickerTest`.
  - `:architecture-tests`: new cases in `NavigationRulesTest` for the test screen in a release build and for the name and the place of a nav key, in `NetworkRulesTest` for code that opens an address or shares a text, and in `SharedCodeRulesTest` for a text that writes a number by itself. New lines in the cases of `InjectionRulesTest` and of the nav keys of iOS.
- The numbers of the final test of Milestone 5 come with the final test.
- `FeedSizesScreenshotTest`, `LibrarySizesScreenshotTest`, `DetailSizesScreenshotTest` and `AppearanceSizesScreenshotTest` draw Feed, Library, Detail and Appearance at 360, 412 and 600 dp wide, at 915 x 412 landscape and at 200% font size, each in light and dark mode. Appearance is also drawn at 840, 1280 and 1600 dp. Feed and Library are drawn as a pane of 400, 600 and 800 dp instead, and Detail as a pane of 344, 584 and 704 dp and half open at 701 x 841 dp. A collection has the sizes of Library, and "Collections" those of Appearance.
- The thirteen Maestro flows in `.maestro/` are:
  - `smoke.yaml`: Feed to Detail and back.
  - `save.yaml`: a saved design is in Library, also after a restart, and Feed stays where the user left it. It needs a device on which nothing is saved, and removes its save mark at the end.
  - `collections.yaml`: a design that is put into a collection is saved and is still there after a restart, and it stays saved when the collection is deleted. It needs a device on which nothing is saved and no collection exists, and removes its collection and its save mark at the end.
  - `shuffle.yaml`: Shuffle keeps the colors of a locked panel, and says "Everything is locked" when every panel is locked. It also fails when Shuffle leaves the prompt as it was. It saves nothing.
  - `panes.yaml`: Feed and Detail side by side, and "Pick a design" in Library. It needs an emulator on which nothing is saved, with a wide window, or the iPad simulator. The top of the file says how to set the window.
  - `slider.yaml`: a slider changes the prompt.
  - `slider-ends.yaml`: a drag from the end of a slider does not leave Detail. It needs gesture navigation.
  - `blur.yaml`: two pictures, with and without blur.
  - `appearance.yaml`: the picks are still selected after a restart. It runs from any picks and leaves the default picks, so on a device with own picks they are written down before a run and put back after it.
  - `ai-models.yaml`: Settings opens the list with all five models.
  - `choose-model.yaml`: "Choose a model" shows until "Not now", then Feed is first.
  - `model-benchmark.yaml`: one run of the test screen. It needs a debug build and Gemma 4 E2B on the device.
  - `engine-reuse.yaml`: a second run finds the model loaded. It needs a debug build and Gemma 4 E2B on the device.
- The files in `.maestro/shared/` are parts of other flows and do not run alone.
- All thirteen also run on iOS with the same checks: `panes.yaml` on the iPad Pro 13-inch simulator, and the others on the iPhone 18 Pro simulator. `choose-model.yaml` needs a new simulator, and `model-benchmark.yaml` and `engine-reuse.yaml` one with the file of Gemma 4 E2B. `turn-ios.yaml` is for iOS only and runs on both simulators: a turn keeps the place of Feed, the open design, its lock and its values. `database-error-ios.yaml` and `start-fresh-ios.yaml` are for iOS only and run only through `scripts/ios_error_screen.sh`, which makes a simulator for them and deletes it. `.claude/rules/flows.md` holds how.
- The flows use two emulators. `emulator-5554` (`Pixel_10_Pro_XL`) holds Gemma 4 E2B. **Never clear it and never uninstall the app there,** because that deletes the model file. `emulator-5556` (`Motif_No_Model`) has no model file. `choose-model.yaml` runs only there, after `adb -s emulator-5556 shell pm clear dev.taiphuong.motif`.
- In the final test of Milestone 3 (26 December 2026, commit `89a1cd9`), every check ran again from scratch: 877 tests, all passed, 161 of them screenshot tests with one baseline image each, and the 36 tests of the Python scripts. All nine flows of that time passed with the debug build. With the release build, seven passed on `emulator-5556`. The other two, `model-benchmark.yaml` and `engine-reuse.yaml`, need the test screen, which the release build does not show.
- At the end of part 2 of Milestone 4 (26 December 2026, code of commit `49e6bfd`), every check ran again from scratch: 1077 tests, all passed, 193 of them screenshot tests with one baseline image each, and the 36 tests of the Python scripts. All ten flows passed, each on its first run: `smoke.yaml`, `slider.yaml`, `slider-ends.yaml`, `blur.yaml`, `save.yaml`, `engine-reuse.yaml` and `model-benchmark.yaml` with the debug build on `emulator-5554`, and `choose-model.yaml`, `ai-models.yaml`, `appearance.yaml`, `smoke.yaml` and `save.yaml` with the release build on `emulator-5556`.
- At the end of part 3 of Milestone 4 (26 December 2026, code of commit `1888875`), every check ran again from scratch: 1145 tests, all passed, 207 of them screenshot tests with one baseline image each, and the 36 tests of the Python scripts. All eleven flows passed in 14 runs, each at its first try: `smoke.yaml`, `save.yaml`, `slider.yaml`, `slider-ends.yaml`, `blur.yaml`, `engine-reuse.yaml` and `model-benchmark.yaml` with the debug build on `emulator-5554`, `choose-model.yaml`, `smoke.yaml`, `save.yaml`, `ai-models.yaml`, `appearance.yaml` and `panes.yaml` with the release build on `emulator-5556`, and `panes.yaml` with the debug build there too. The foldable emulator `Motif_Foldable` showed two panes when open, and Detail around the fold when half open.
- At the end of part 4 of Milestone 4 (26 December 2026, commit `33dbef9`), every check ran again from scratch: 1316 tests, all passed, 251 of them screenshot tests with one baseline image each, and the 36 tests of the Python scripts. All twelve flows passed in 15 runs, each at its first try: `collections.yaml`, `smoke.yaml`, `save.yaml`, `slider.yaml`, `slider-ends.yaml`, `blur.yaml`, `engine-reuse.yaml` and `model-benchmark.yaml` with the debug build on `emulator-5554`, and `choose-model.yaml`, `ai-models.yaml`, `appearance.yaml`, `smoke.yaml`, `save.yaml`, `collections.yaml` and `panes.yaml` with the release build on `emulator-5556`. With the release build a collection and its design were still there after a restart of the emulator, and an open collection showed again after Android ended the process in the background.
- At the end of part 5 of Milestone 4 (27 December 2026, commit `4342536`), every check ran again from scratch: 1411 tests, all passed, 253 of them screenshot tests with one baseline image each, and the 36 tests of the Python scripts. All thirteen flows passed: `smoke.yaml`, `slider.yaml`, `slider-ends.yaml`, `blur.yaml`, `shuffle.yaml`, `save.yaml`, `engine-reuse.yaml` and `model-benchmark.yaml` with the debug build on `emulator-5554`, and `choose-model.yaml`, `smoke.yaml`, `save.yaml`, `collections.yaml`, `ai-models.yaml`, `appearance.yaml`, `shuffle.yaml` and `panes.yaml` with the release build on `emulator-5556`. Each passed at its first try, apart from `slider-ends.yaml`: its fixed drag heights no longer fitted the rows of Detail, which are higher with their locks, and it passed after they were measured again. `shuffle.yaml` ran with the release build in airplane mode. A drag of "Blur" with the release build had 96.8% of its frames within 32 ms.
- At the end of part 6 of Milestone 4, its final test (27 December 2026, commit `520bc6f`), every check ran again from scratch, with the numbers above. All thirteen flows passed: `engine-reuse.yaml` and `model-benchmark.yaml` with the debug build on `emulator-5554`, and `choose-model.yaml`, `smoke.yaml`, `save.yaml`, `collections.yaml`, `shuffle.yaml`, `slider.yaml`, `slider-ends.yaml`, `blur.yaml`, `appearance.yaml`, `ai-models.yaml` and `panes.yaml` with a new install of the release build on `emulator-5556`. Each passed at its first try, apart from `panes.yaml`: the commands that set the wide window had failed, so its first run was in the normal phone window. It passed at the second run, with the window set. Both builds were from commit `ac61bdd`, the last one that changed code of the app. The test report then failed two criteria on one clause each. AC-42: three rules had no architecture test. AC-51: its words said that the joiner is allowed between two emoji, and the code allows it between two symbols. In the fix round the three rules became ten tests in `:architecture-tests`, and the developer chose new words for AC-51. Every check then ran again from scratch on commit `7e26fd5`, and all passed. The flows did not run again then: no code of the app changed, and the release APK of `7e26fd5` equals the one that the flows ran, entry by entry, except for the file that names the commit. The second test report still failed AC-51: the name rule refused the emoji 🙂‍↔️, because Unicode counts its arrow U+2194 as a mathematical symbol. In the second fix round the rule got this arrow after the joiner, with a test that failed first, and AC-51 now names the Unicode kinds on both sides of the joiner. Every check then ran again from scratch on commit `ec03abb`, and all passed. All thirteen flows ran again too, on the same two emulators with builds of that commit, and each passed at its first run. One try before it, on commit `73c5be1`, had failed twice at `spotlessKotlinCheck`: a tester had saved a scratch Kotlin file in the git-ignored evidence folder while `check` ran. Every test passed in that try, and no flow ran. The measurements on the phone were not taken again. They are from the build of `ac61bdd`, and the name rule runs only when a collection gets a name. The third test report then passed all 51 criteria, and the security report says ready, with no problem that must be fixed.
- `scripts/frame_times.py` drags a slider or scrolls Feed on a device for 2 seconds and reads the frame times that Android recorded.
- Frame times of the final test of Milestone 2, measured on 24 December 2026 on the vivo V2352A (Android 16, 120 Hz) with the build of `./gradlew assembleRelease`, with R8. One run of 2 seconds each. The goal is 90% of the frames within 32 ms:

  | Measured | Frames | Within 32 ms | 90th percentile |
  |---|---|---|---|
  | "Blur" of "Tidal Glass" | 119 | 99.2% | 26 ms |
  | "Corner radius" of "Tidal Glass" | 120 | 100% | 23 ms |
  | Scroll of Feed | 140 | 98.6% | 22 ms |

  The phone already had a release build with the fake key, so the new build went over it with `adb install -r` and the data of the app stayed.
- Frame times of the final test of Milestone 4, measured on 27 December 2026 on the vivo V2352A with the release build of commit `ac61bdd`, with R8. One run of 2 seconds each, with the same goal:

  | Measured | Frames | Within 32 ms | 90th percentile |
  |---|---|---|---|
  | "Blur" of "Tidal Glass" | 119 | 99.2% | 26 ms |
  | Scroll of Feed | 136 | 100% | 12 ms |

- Start times on the vivo V2352A, measured on 27 December 2026 before and after the encrypted database came in. Both are release builds with R8. Six cold starts each, `TotalTime` of `am start -W`:

  | Build | Six starts | Median |
  |---|---|---|
  | Before the database, commit `3e38494` | 231, 223, 233, 223, 234 and 233 ms | 232 ms |
  | With the database, commit `ac61bdd` | 260, 247, 251, 271, 256 and 260 ms | 258 ms |

  The first start with the database made the key and the database. It took 287 ms and is not one of the six.
- For both measurements of Milestone 4 the release builds were signed with the debug key of the development machine instead of the fake key. So they went over the debug build on the phone, nothing was uninstalled, and the model files stayed.

## Known gaps

- ktlint is 1.8.0, not 2.0.0. ktlint 2 moved to new Maven coordinates, and Spotless 8.12.0 only knows the old ones (Spotless issue 3156). Move to 2.0.0 when a Spotless release supports it.
- The designs are ten sample designs in the encrypted database, and the copies that the user saved. Edits and locks in Detail are lost when the user leaves it or opens another design beside it without a tap on Save or "Add to collection", or when Android ends the process. Of the brief's features, F3 (interactive design and live prompt), F5 (bookmarks and collections), F6 (lock and shuffle) and F15 (the app's look and the Appearance screen) are built. No screen for users asks the model yet: only the test screen does. The list of models and the download are built, and generation from Feed comes in a later milestone.
- Kotlin is 2.4.21, not 2.5.0. Gates G1 and G2 of Milestone 5 passed with it, so it stays. Kotlin 2.4.21 knows Xcode up to 26.4 and Kotlin 2.5.0 up to 27.0, and the development machine has Xcode 27.3. So Kotlin was not tested with this Xcode by its makers. Only the Gradle task `xcodeVersion` prints that warning. A normal build says nothing.
- `androidx.graphics:graphics-shapes`, which draws the round and flower shapes of Material, is held at 1.0.1. The Compose library of Koin brings in 1.1.0, which draws these shapes a little differently: 105 of the 253 screenshots change. The strict version is in `gradle/libs.versions.toml`, and `motif.android.compose` and `motif.shared.compose` set it for every module that draws. Compose Multiplatform asks for 1.1.0 too, and the hold is only for Android.
- Koin finds a missing definition when the app runs, not when it is built. Tests in `./gradlew check` find it before that. `MotifGraphTest` finds a missing part that another part needs. `IosGraphTest` builds every part of the iOS app on the simulator and fails when one is missing. `DefinitionRulesTest` finds a ViewModel without a definition in its own module, and a Koin module that is neither in `sharedModules` nor included by another module. `GenerationDataModuleTest` finds a missing definition of the download worker. An entry that does not pass its nav key to a ViewModel that needs it is still found only when the screen opens. `MotifGraphTest` takes the three nav keys as given, and no test opens a screen through Koin. The Maestro flows open every screen.
- `allowOverride(false)` stops the start when two module files define the same type. It does not notice a second definition inside one module file, where the second one is used without a message, and it does not hold for a module that is loaded after the start. No type is defined twice today.
- AGP 9.5 brings Kotlin Gradle plugin 2.2.10 by default. `build-logic` depends on KGP 2.4.21, which raises it for the whole build.
- Feature `api` modules are shared modules, where Kotlin ABI validation works for Android and for iOS. They can't become Android libraries. In an Android library with built-in Kotlin `updateKotlinAbi` failed with "Cannot query the value of this provider because it has no value available", and `check` did not run `checkKotlinAbi`.
- The ranges of the shared tokens are in code (`sharedTokens`) and again in `tokens.json`. A test in `:data:design` fails when they differ.
- In screenshot tests, the first frame is sometimes blank, and mostly so after a design with `glassSource()` and no blur was drawn in the same run. `TemplateScreenshotTest`, `ColorThemeScreenshotTest`, `DesignGridScreenshotTest` and the pictures of Feed, of the error screen and of the model benchmark screen draw a second frame before they take the picture. In a trial with the error screen, 38 of 40 first frames were blank and none of 40 second frames. Not seen on a device, and not on iOS.
- The iOS pictures were recorded with the simulator of iOS 27.3. The templates use the system font, San Francisco, which comes with iOS, and `CoreText` draws all text. So another version of iOS can change the pictures without a change in the code. The comparison allows no different pixel. Two Macs were not compared.
- On iOS the templates look a little different from Android, in the pictures and in the app: the system font is wider, so some texts break earlier, and the weight "Medium" of "Maybe later" in the button pair looks like "Regular". At 200% font size iOS makes every text twice as big, and Android makes big texts grow less. So the title badge of Library is bigger there, and a long name of a collection can need three lines in place of two. In Detail some lines of the prompt break in another place, because iOS also breaks after a hyphen, as in "see-through", and "Wi-Fi" on the model screens can break there too. The same swipe scrolls Feed further than on Android.
- Detail's panels can lose part of their scroll position when the phone is rotated. The first layout after a rotation has no system bar insets yet, so the range is shorter for a moment and the position is cut to it. Only a position near the end of the panels is affected. With a hardware keyboard, Android can also move the focus to another control after a rotation, and the panels scroll to it.
- A template's own state, such as playing or paused, resets when the phone is rotated.
- The release build is signed with a fake key, `app/keystore/fake-release.jks`. The key and its password are in the repository, which is public, so anyone can sign with it. Never publish the app with it. A build signed with it can't be installed over a debug build: the app must be uninstalled first, which deletes the saved designs, the model file and the saved results in its files folder.
- R8 works on the whole app in a release build. `app/src/main/keepRules/rules.keep` holds three rules. One keeps LiteRT-LM as it is: its native code finds Java classes by name, and the library ships no rules. The second keeps the names of the nav keys: Navigation 3 saves the name of each key on the back stack and finds the class by that name when the app comes back. The third keeps the constructor of the Room database class, which Room calls by name. Room brings the same rule itself. A new library that finds classes by name may need a rule too. Such a crash shows only in a release build, so run the Maestro flows on one after adding a library. Crash logs of a release build need `app/build/outputs/mapping/release/mapping.txt` of the same build to be readable.
- Do not set `packageScope` in `app/build.gradle.kts` again. With `androidx.**`, `kotlin.**` and `kotlinx.**` in it, R8 left the classes that other code uses in their package and moved the rest away, and the app stopped at startup with `IllegalAccessError: Class kotlin.collections.l extended by class gq is inaccessible`.
- Frame times of Milestone 1: a 2-second slider drag on the vivo V2352A, "Tidal Glass", measured on a release build with R8 switched off and signed with the debug key. The numbers of Milestones 2 and 4, with R8, are in "Tests". The goal is 90% of the frames within 32 ms:

  | Code | Frames within 32 ms | 90th percentile |
  |---|---|---|
  | Before the drag speed fix, "Blur" and "Corner radius" | 46.6% to 56.0% | 44 to 48 ms |
  | After the fix, "Blur", first drag after the install | 74.0% | 38 ms |
  | After the fix, every other run of both sliders | 98.3% to 100% | 27 to 29 ms |

  An earlier measurement before the fix gave 51% to 83%. The cause of the one slow run after it is not known. A fresh start of the app did not repeat it. The debug build is several times slower: 5% to 27% before the fix. It was not measured again after it.
- The stage is always filled with the design's own background. In a low stage, Phone and Foldable look nearly the same, because the height limits both.
- The phrases of the prompt are not links for a screen reader. It gets one action for each phrase instead, and hears the selected phrase as the state of the prompt. TalkBack was not tested, and neither was reaching a phrase with a hardware keyboard.
- The nine Maestro flows of Milestone 3 pass on the emulators, `choose-model.yaml` on `Motif_No_Model` and the others on `Pixel_10_Pro_XL`. No Maestro flow has passed on the vivo: in part 1 of Milestone 1 its helper app stopped answering there, and a later install of it was declined. On 23 December 2026 `smoke.yaml`, `slider.yaml` and `blur.yaml` ran there with the final code and all failed, because the helper stopped answering again (`DeviceServerDiedException`). They were not tried there again in the final tests of Milestones 3 and 4. Every install on the vivo needs a tap on the phone.
- The final test of Milestone 1 ran on the emulator only. Its verdict is "not ready" by the rule that every criterion must pass: AC-25 (Maestro on the phone) is FAIL and AC-29 (frame times on the phone, measured before the last stage change) is INCONCLUSIVE. The milestone was ticked in the brief by the developer before that test.
- The filled stage has been seen on the emulator only, not on the phone. The size screenshots are drawn on the computer.
- The color picker and Appearance have been tried on the emulator only, not on the phone.
- For one frame after a pick of the mode on Appearance, the Wi-Fi, battery and shield icons of the status bar keep their old color. The final test of Milestone 2 saw it on the emulator in three of three changes. The likely cause is that Android draws these icons one frame later. Not checked.
- TalkBack was not used on any screen. Tests check only the texts, roles and states that it reads. The switches of the model benchmark screen have no name for a screen reader, because their label is a separate text.
- The contrast of "Dynamic" is not checked, because its colors come from the wallpaper. `ColorSchemesTest` and `ColorCloudsTest` cover the four own themes.
- An app may keep only 200 dp of each screen edge free of Android's back gesture. When more than four sliders sit at the same end by the same edge, for example in a tall window on a tablet, a drag from the upper ones can still leave Detail. The developer accepted this rare case.
- The title of a cell in Feed, Library or a collection gets smaller, down to 9 sp, before a word breaks. A word that is too long at 9 sp still breaks. A title with more words than fit in two lines ends with an ellipsis. The 200% pictures show it with the test title "Midnight Aquarium Lounge". All ten titles of the sample designs are whole at 360 dp wide and 200% font size (decisions 44 and 45 of the requirements of Milestone 4).
- With a hardware keyboard, the focused card in Feed can sit half behind the top bar. The grid scrolls the card to the edge of the screen and does not count the bar.
- In a window with one pane and a rail, Feed and Library can come back from Detail or Settings up to one row higher than the user left them. The rail goes away on those screens, so the grid that fades out is wider for a moment and can get one more column. A change between Feed and Library keeps the exact position. With two panes the rail stays beside Detail. Since part 5 of Milestone 4 the grid saves the place of its last scroll. This case was not tried again after that.
- `GlassRulesTest` finds the blur functions of `:core:designsystem` and Haze. It does not notice Compose's own `Modifier.blur`, and it does not check `:core:designsystem` itself.
- DataStore, LiteRT-LM and the libraries of Milestone 3 were looked up at osv.dev on 24 and 25 December 2026. guava was the only one with a known vulnerability, and it is pinned to a fixed version. On 26 December 2026 all 201 libraries of the release were asked again, and none had a known one. On 27 December 2026 all 218 library entries of the release were asked, and none had a known one. After Koin came in with part 1 of Milestone 5, all 245 libraries of the release were asked on the same day, and none had a known one. Nothing asks again by itself, and Gradle does not compare checksums of libraries. The library of the engine for iOS is the exception: its sums are pinned.
- The app tells Android its stored mode with `UiModeManager.setApplicationNightMode`. So `isSystemInDarkTheme()` gives the mode of the app, which is the mode of the phone only when System is picked. `MainActivity` takes a change of the mode itself (`android:configChanges="uiMode"`) and is not created again for it. The first start after an update from a build without this still shows the splash screen in the mode of the phone. Seen on the emulator only.
- **Not shown on a device yet, after the final test of Milestone 3:**
  - The engine in the release build itself, because that build does not show the test screen. A test copy of it, with one changed line, ran Gemma 4 E2B with R8 on the GPU of the vivo: 10 of 10 valid.
  - The Home key during a reply, and a turn of the screen while a model loads or is loaded. Unit tests cover the waiting.
  - The change to another model while the real engine holds one. A delete of a loaded model was seen on the vivo.
  - A close of the engine that fails.
  - The screen that comes back after Android ended the process of a release build, on the vivo or for another screen than "AI models". The emulator showed it for "AI models".
  - The order of the cards and the mark on a phone with 8 GB. They were seen on the vivo with 12 GB and on emulators with 4 GB.
  - Five model cards at other sizes than 412 dp and normal font size.
- **A load that Android freezes.** When the user leaves the app while a model loads, Android can freeze the app. On the vivo, Gemma 4 E4B then stayed half loaded, with about 392 MB, for about 100 seconds. The model was loaded and closed only when the app was opened again. How long Android keeps such an app, and whether it ends it when it needs the memory, is not known. The developer keeps this as a known gap.
- An engine whose close fails can stay in memory. No way to cause it was found. A Delete that waits for a reply still runs when the user picks or downloads that model again in the meantime (notes 2 and 3 of `security-report.md` of Milestone 3).
- Three small models ask for 4 GB of memory. They ran on emulators with 4 and 6 GB and on the vivo, which has more. No real phone with 4 GB was tried.
- A reply has no time limit. If the engine hangs, every later request, a change of the model and a delete wait for it (note 3 of the security report of part 5).
- While Gemma 4 E4B loads on the vivo, the screen can stand still for about 4.5 seconds. Part 2 and the final test both measured it. Android did not say that the app does not respond, also after a tap.
- The private models folder is closed only while the signing key is private. With the fake key of the repository, a debuggable build can be installed over the release build, and `run-as` then reads and writes the folder. The security test of part 8 did that, and the release build showed a file of zeros as "Ready" (`docs/features/milestone-3-models-on-phone/security-report-part-8.md`). Sign the first real release with a key that is not in the repository.
- In the debug build a copied model file is taken by name and size, without a checksum. Also, a right SHA-256 says that the file is the one of the list, not that its content is safe for the engine.
- The limits of a download count the bytes that the app reads. A hostile server could send traffic that the app does not see, or send a file very slowly. Stop ends both. The developer keeps this as built (notes 6a, 6b and 6c of the security report of part 4).
- A server reply without a length is refused, so a model that is sent that way can't be downloaded.
- LiteRT-LM holds a downloader of its own, `ModelSync`, and `model_sync.h` in the library for iOS. The app never calls it. `NetworkRulesTest` fails when a file names the class, and `ModelRulesTest` when the header is bound. The network rules read the Kotlin and Java files of every source folder that is not a test folder, in every module, the Swift files, the `.gradle.kts` files and `build-logic`. Only the folders `docs` and `engine` at the top of the project are not read. The rules do not see ways that take intent: a service asked for by a string, reflection, an address built without the text `java.net`, and classes that the rules do not name. In the script of the Xcode project they find only `curl` and `wget`, and they read no file in `scripts/`. Note 3 of the security report of part 3 of Milestone 5 lists other ways that they do not find yet, for example in Swift and in Gradle.
- In part 4, Android stopped two of three downloads on the vivo once, both with the screen off (`device_idle`). Both finished. One waited about 52 seconds before it went on, and the cause is not known. A Wi-Fi cut in deep idle was not tested. In the final test a download with the screen off was not stopped, but the phone was on USB power, so it was not in deep idle.
- **The database, after part 1 of Milestone 4:**
  - The Keystore key with StrongBox has run on no device. The vivo V2352A names no StrongBox feature, so the path without StrongBox ran there too, as on the emulators. Its key has the security level 1, the trusted environment.
  - `KeystorePassphraseCipher`, `EncryptedDriver` and `CipherFileCheck` have no unit test, because they need the Android Keystore and a native library. Runs on the emulators and on the vivo cover them. On iOS `EncryptedDriverTest` covers the driver and `CipherFileCheck`.
  - When the database can't be read, SQLite itself removes its write-ahead log and its index file (`motif.db-wal` and `motif.db-shm`) as it closes the file. A log that it can read is copied into `motif.db` first. The app's own code deletes nothing before "Start fresh". AC-5 says so since 26 December 2026 (decision 12 of the requirements of Milestone 4). A read-only try was looked at and not built: it can't roll back a journal that a killed app left.
  - The error screen can show for a database that the next start can read: with a damaged start of `motif.db` and a good log, SQLite repaired the file as it closed it. "Try again" is on the screen for this since part 2. It was not tried with such a file.
  - The try at the start reads only the start of the database file. Damage further inside is not seen there: a query of Room fails later, nothing catches it, and there is no way to "Start fresh" from there. The developer keeps this as a known gap (decision 14 of the requirements of Milestone 4).
  - `SQLCipherDriver` sets the journal mode to `delete` on each connection it opens, and Room sets it to `WAL` again. So each start leaves the write-ahead log and enters it again. Read from the source of SQLCipher 4.22.0, not measured.
  - The file `motif.db.lck` of Room stays after "Start fresh". It is empty.
  - The start time was measured on one real phone only, with six starts of each build, signed with the debug key. The numbers are in "Tests". A slower phone was not tried.
  - The passphrase of the database stays in the memory of the app while it runs, and is not overwritten (`DatabasePassphrase.kt`). Accepted.
  - SQLCipher writes the line `Database keying operation returned:0` to the log when it opens the database. The number is a result code, not the key. Accepted.
  - When the app is started a second time while it runs, the gate opens the database again, and SQLCipher logs a warning with the path `/data/user/0/dev.taiphuong.motif/databases/motif.db`: it could not change the journal mode, because the database is open already. The path is the same on every phone, other apps can't read the log, and no key and no name is in the line. Seen in the security test of part 1 of Milestone 5. By the code it is older than that part, but it was not tried with the build of Milestone 4.
  - The log of a write that fails on a device was never seen. The app logs nothing there (`DatabaseWrites.kt`). What SQLCipher logs then is not known.
- **Save and Library, after part 2 of Milestone 4:**
  - A save that fails in a cell of Feed or Library says nothing. The mark only stays as it was. Detail says "Couldn't save" (decision 15 of the requirements of Milestone 4).
  - `save` and `unsave` answer `Written` also for a design that is gone. Nothing in the app deletes a single design yet. `saveCopy` answers `Failed` when the parent is gone, and since part 5 also when the app does not know its component type.
  - The row of tag chips ends at the 16 dp around the grid, not at the edge of the screen. A row that is too long is cut there.
- **Two panes, after part 3 of Milestone 4:**
  - At a cold start the right pane is empty for a moment, while the grid and then Detail load. Since part 4, "Pick a design" shows there only when no design is open after 500 ms.
  - A change of the design in the right pane has no fade. The new design is there at once.
  - The app does not move the focus to the right pane (`shouldAutoFocusCurrentDestination = false` in `PaneScenes.kt`). The library's own move put it on a slider, and the panels of Detail scrolled to it. For a keyboard or a screen reader the focus stays where it was, for example on the tapped cell.
  - A Detail that opens while the device is already half open can show the layout without a fold for one frame, because it knows its place in the window only after its first layout.
  - The width of the left pane is set with the pane expansion state of the library. Its directive and `preferredPaneSize` could not set it: beside the rail the library makes both panes narrower, and Navigation 3 keeps an entry with its first metadata.
- **Collections, after part 4 of Milestone 4:**
  - The designs and the numbers of their collections come from two queries (`CollectionRows.kt`). For a moment a cell can show a new save mark with the old number. A tap on Save in that moment then skips "Remove from saved?". The stored data stays right.
  - In one pane the sheet lies over the message "Saved as a new design" of Detail. The user sees the save mark turn on, but not the message (decision 32 of the requirements of Milestone 4).
  - A row of the sheet keeps its mark without a message when a write fails, as the save mark of a cell does (decision 30).
  - After a tap in the sheet, a row can show the new number of designs with the old tick for a moment. It ends by itself, and the stored data is right. The developer accepted this (decision 37).
  - The 30 characters of a name are counted as Kotlin counts them, so most emoji count as 2.
  - A name can still draw nothing. A letter or symbol without a picture, such as the Hangul filler U+3164 or the blank Braille pattern U+2800, is accepted, and so is a name of only a selector or an accent. Such a character can also hide in a normal name: "Jazz" with an emoji selector at its end is accepted beside "Jazz". So is "Jazz" with a letter of another script that looks the same, such as a Cyrillic "а". The rule refuses control and format characters, line and paragraph separators, and half of a surrogate pair (decision 46).
  - The joiner U+200D is also accepted between two characters of the Unicode kind "other symbol" that are no emoji, such as two stars, and after a sign of the kind "modifier symbol" that is no skin tone, such as ^. So two names can look the same.
  - The flags of England, Scotland and Wales are refused in a name, because they are built from tag characters, which are format characters.
  - Words that need U+200C or U+200D between letters, as in Persian and in some Indian scripts, are refused in a name.
  - The unit tests on the computer use the Unicode tables of the JDK, and a phone those of Android. An emoji that is newer than the tables of an old phone has no kind there, so a joiner next to it is refused. On iOS the kind of a character up to U+FFFF comes from a table inside Kotlin/Native, which is older than the one of the JDK, and only above U+FFFF from iOS. So U+0890 and U+0891, two visible Arabic money signs, are accepted on iOS and refused on Android. This was compared with the JDK, not on a phone.
  - A name that was stored before the rule for invisible characters is not checked again.
  - When Android ends the process while the name dialog is open, the typed name stays in the saved state. After the restart the dialog is closed, and the next name dialog on that screen shows the old text (`CollectionNameDialog.kt`). Accepted.
  - A title much longer than those of the sample designs can lose a line in the top bar of Detail at 360 dp wide and 200% font size. Not tried with such a title.
  - The code that connects the parts in the entry builders, such as `CollectionEntry.kt`, has no unit test, because the real entries need the started graph of the app. `collections.yaml` and the looks on the emulator cover it.
- **Presets, locks and Shuffle, after part 5 of Milestone 4:**
  - A shuffle can give back the recipe that went in: every token is locked, the template lock is open, and Shuffle picks the current template. Detail then shows no change and no message.
  - With "Text" locked, it can be that no style and tone reach a text contrast of 4.5 to 1. Then the pair with the best contrast wins, because a lock wins over the contrast rule (decision 35).
  - The locks are kept by the name of the token, also for a token that a new template lacks. A new template can also bring a token that is not locked. So after a change from the music player card to the sample card, a locked "Shape" panel reads as open, because "Border width" is new.
  - A slider value that changes while a shuffle runs is replaced by the result of the shuffle.
  - The saved place of a grid is an index, not a design. When a design is added or removed above it and the grid is not scrolled after that, a new grid starts one design off.
  - While the design is expanded beside the place of the panels, the Shuffle button covers about 8 dp of its lower right corner. On a foldable that is half open, the size switch changes its width at once when the design is expanded.
  - Most pictures of the sizes of Detail show only the lock of the Template card, because they start at the top of the panels. Only those at 600 dp and in a pane of 704 dp show locks of "Colors". No picture shows the rows in a pane of 344 dp.
  - No test covers a second tap on Shuffle while a shuffle runs. The ViewModel ignores it.
- **From the security reports of Milestone 4:**
  - With an unlocked phone, `adb` can read what is on the screen, also of the release build. This is true for every app. Accepted.
  - For Milestone 6: a new way to store a shuffled design must keep its template and its component type together. Today only `saveCopy` stores one, and it takes the type from the parent.
  - For Milestone 7: a typed request must not stay in the saved state without a decision, as a typed collection name can today.
  - For Milestone 7, when a model makes designs in the app: the first design, which opens by itself beside Feed or Library, must start no generation. Today it can't, because Detail does not know the generation module (`DetailRulesTest`).
- **iOS, after part 8 of Milestone 5:**
  - `./gradlew check` needs Xcode, and Xcode runs only on a Mac. Without the folder `engine/` or `cipher/` it also needs a network. `./gradlew test` starts no iOS task. It was not tried on a computer without Xcode.
  - `./gradlew check` links the framework, but it does not build the iOS app. A mistake in the Swift file, in the Xcode project, in `embedEngineForXcode` or in `embedCipherForXcode` shows only in a build with Xcode, which `scripts/run_ios.sh` does.
  - The release build for the iPhone is a command of its own, in `.claude/rules/conventions.md`. It took 265 seconds from a clean state in the probe of part 8, with 6 GB of memory for Gradle. With 4 GB it took 327 seconds, and Gradle warned that its memory was nearly full. A computer with less memory can set a smaller number in its own `~/.gradle/gradle.properties`. The app of that build holds 7 paths of the computer that built it, all in debug information. `strip`, which an archive for the store runs, takes them out. The numbers of the final build come with the final test.
  - The iOS app shows every screen of the Android app. The color theme "Dynamic" and the notification of a download are for Android only. It ran only on simulators of the kinds iPhone 18 Pro, iPhone 17, iPad Pro 11-inch and iPad Pro 13-inch (M5). The project has no signing team.
  - **What no simulator can show,** and nobody tried:
    - A real iPhone or iPad: the speed, the memory and the GPU of the engine, the frame times, and the size after the store has cut the app.
    - A signed build, its entitlements and the store.
    - The Keychain and the files while the phone is locked, and a real backup with its restore.
    - Mobile data, a personal hotspot and a phone without Wi-Fi.
  - **What was not tried on the simulator either:** the real keyboard, VoiceOver, an iOS version other than 27.3 (the app allows 18.0), the app after iOS ended it in the background, and two windows on the iPad.
  - On an iPhone in landscape a cell of Feed or Library is missing from the accessibility tree of iOS until its title is scrolled into view. Seen with Maestro. VoiceOver was not tried.
  - The two pictures of Detail with a keyboard give Compose the height of a keyboard through `LocalPlatformWindowInsets`, an internal API that a new version of Compose can change. The real keyboard of iOS was not tried.
  - Maestro can't make the swipe from the left edge, so no flow covers it. It was tried by hand on the iPhone 18 Pro simulator in part 5, and again on 29 December 2026 on the final app: it leads from Detail back to Feed, also at the height of a slider, and a drag that starts on the end of a slider, 23 points from the edge, moves the slider. A drag that starts 11 points from the edge moves nothing. The swipe does not close the sheet "Add to collection": a swipe down or a tap beside it does.
  - The engine ran on the simulator only, on the processor of the Mac. In the app Gemma 4 E2B loaded, ran the 10 cases of the test screen and closed 60 seconds after the last run. The three Qwen models were loaded in the probe of part 7, and Gemma 4 E4B was never loaded on iOS.
  - Two real downloads were made on iOS, both of Qwen3 0.6B with 343 MB: in the probe of part 7 and in its final test. Both went on from the saved byte after the app was ended and started again, and the first one stood still while another app was in front. The tests use a server on the Mac, without `https`. A phone without Wi-Fi was not tried.
  - An almost full phone was tried in the probe of part 8, with the files of the app on a small disk image. The card of a model says how much space is missing, "Not enough space. Free up 0.9 GB.", with "Retry". But the engine ends the whole app when its cache has no room, and leaves a half written cache. The next run with room repairs it. The space check before a download keeps room for the cache, but the phone can fill up later, and iOS empties the cache folder when space is low. No code of the app can catch the end, because the library calls `abort`. Only the test screen loads the engine today, so no user can reach it before Milestone 7, whose first step decides about a check. It was tried with Qwen3 0.6B on the processor only. What the engine does then on Android, on a GPU or on a real iPhone is not known.
  - After a download the check of the file took 12 seconds for 2.48 GB, in a release build on the simulator. A real iPhone was not measured.
  - The code and the texts of the test screen are in the release build of both apps, but no button leads there. `NavigationRulesTest` fails when a start file or the button in Feed would show it in a release build.
  - On iOS a number in a text always has a dot, also in a language that writes a comma.
  - On Android the whole numbers in the texts of all screens have the digits of the phone again (`withPhoneDigits`), as in Milestone 4. iOS always writes 0 to 9. On both, the number at the end of a row of "Add to collection" has 0 to 9, as in Milestone 4. The descriptions of three models are fixed texts with "4 GB", so on Android a card in Arabic holds both kinds of digits. A phone in Arabic or Persian was not tried, only tests cover it.
  - The home screen shows the same icon as on Android. Icons by theme come with F16 in Milestone 10.
  - A simulator has no mobile network. So the tests check the settings that refuse mobile data and a hotspot, and make up the error that iOS gives then.
  - `scripts/run_ios.sh` starts the simulator without a window, and `open -a Simulator` shows it. The Xcode project was written by hand and never opened in the Xcode app.
  - `CollectionNameTest` holds invisible characters above U+FFFF, such as the tag characters in the flag of England, on the computer and on the iOS simulator. On iOS 27.3 all 127 format characters above U+FFFF are refused. Only iOS 27.3 was tried, and the app allows iOS 18.0.
  - On iOS the name check is slow for a very long name: 7.5 seconds for 10,000 characters of emoji that are glued from two, in a debug build on the simulator. With 30 characters it takes 22 ms. No user can reach it, because the field for the name of a collection refuses a change that makes the name longer than 30 characters. Tried on the simulator with 40 typed and 100 pasted characters.
  - `./gradlew assemble` for the whole project fails in `:data:generation:compileCommonMainKotlinMetadata`, because the shared code of the module does not compile on its own: it names `OutOfMemoryError` and `FileSystem.SYSTEM` of okio, which only the code of a platform knows. Seen in part 4. `check`, `assembleDebug` and `assembleRelease` work, because they compile it together with the code of a platform.
  - `KeychainPassphrase` has no test in `./gradlew check`, because iOS refuses the Keychain to a test binary. It was shown in the real app on the simulator, and `DatabaseRulesTest` reads the settings of its item. The Keychain of a locked phone and a real backup were not tried.
  - The Keychain item stays when the app is deleted, also a damaged one. So after an item of a wrong size a new install can't open its database either. "Start fresh" repairs it, on the error screen, which the iOS app has since part 5 (note 4 of the security report of part 4).
  - After a wrong key SQLCipher writes three error lines to the system log of iOS, such as `hmac check failed for pgno=1`. They hold no key, no path and no data. They stay on, because they help to find a fault (note 5 of the same report).
  - The rule against log lines knows the usual calls of Kotlin, Swift and iOS. A way that is not in its list, such as `fputs`, `puts` or `System.out.append`, is not found.
  - Other rules go by names too, and a name can always be avoided. A ViewModel named `XxxHolder` or a screen named `XxxPage` in a file for one platform is not found. The rule against opening an address does not find a link that is written as Markdown in a `Text` of SwiftUI.
  - What else was not shown is under "Not verified" in the plans of [part 3](features/milestone-5-ios-app/plan-part-3.md), [part 4](features/milestone-5-ios-app/plan-part-4.md), [part 5](features/milestone-5-ios-app/plan-part-5.md), [part 6](features/milestone-5-ios-app/plan-part-6.md), [part 7](features/milestone-5-ios-app/plan-part-7.md) and [part 8](features/milestone-5-ios-app/plan-part-8.md). What waits for the first iPhone and for the store is under "After Milestone 5" in [parts.md](features/milestone-5-ios-app/parts.md).
  - On iOS the library forgets a cancel that comes in about the first millisecond of a reply, so the engine repeats it. The engine of Android sends it once. Whether a cancel can be lost there too was not tried (note 2 of the security report of part 3).
  - A prompt that is too long for the model fails with "out of memory" as its reason on iOS (note 4 of the same report). Today no text of a user reaches the engine there.
  - When a folder was already built from a commit before `5521c26` and then gets a newer one, Kotlin can say "Unresolved reference 'MainDispatcherRule'", because the file moved to another source folder. `./gradlew :core:testing:compileAndroidMain --rerun` ends it. A build from scratch does not have the problem.
  - A link from scratch prints some hundred lines "warning: could not open ... stdlib-per-file-cache". The build passes.
- The time of a cold start on Android was not measured after part 5 of Milestone 5. Since then the app reads its font and its icons as Compose resources from the assets of the APK. The measurement on the vivo comes with the final test of Milestone 5 (AC-5). In Milestone 4 the same build had a median of 258 ms in the morning and 349 ms later on a warm phone, so the new build is measured in turns with the one of Milestone 4.
- Open decisions are in the "Still open" list of [motif.md](motif.md) section 1.
