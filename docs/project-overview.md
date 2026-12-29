# Motif overview

## What the app does

Motif is a personal app for Android and iOS that generates interactive UI components for design inspiration, and shows the prompt that would get each one from an AI tool. Both apps come from one shared code and have the same screens. The iOS app ran on the simulator only. The user picks a model from a list of five, and the app downloads it from Hugging Face. The model runs on the phone through LiteRT-LM. It picks a handwritten Compose template and fills in its values, so the app works offline after the download. The full brief, the feature list and the progress are in [motif.md](motif.md).

## Modules

The app has three layers: presentation, domain and data. Presentation and data both depend on domain. `core` holds what is shared inside a layer. The modules that exist today are below. Twenty-six of them are shared modules, which build for Android and for iOS: `:core:model`, the four domain modules, the five feature `api` modules, `:core:testing`, the three data modules, `:core:database`, `:core:datastore`, and `:core:navigation`, `:core:designsystem`, `:core:render`, `:core:ui`, `:feature:feed:impl`, `:feature:detail:impl`, `:feature:library:impl`, `:feature:benchmark:impl`, `:feature:settings:impl` and `:shared`, the ten with Compose. `:architecture-tests` runs on the computer, and `:app` is for Android only. To keep the diagram readable, it leaves out `:core:testing`, `:architecture-tests`, some direct dependencies on `:core:model` and `:domain:design`, and those of `:shared` on `:core:designsystem`, `:domain:settings`, `:core:navigation` and the five feature `api` modules (the one of the test screen in its iOS code only).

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
        domainTaste[":domain:taste"]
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
    feedImpl --> domainTaste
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
    domainTaste --> domainDesign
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
    shared --> domainTaste
    shared --> model
```

| Module | What it holds |
|---|---|
| `:app` | Koin starts here. `MotifApplication` starts it with the Koin modules that `SharedModules.kt` of `:shared` lists. It gives WorkManager the worker factory of Koin. `MainActivity` keeps the splash screen until `MainViewModel` of `:shared` has read the stored `Appearance` and knows the first screen. It sets the icons of the system bars from the app's mode and tells Android the stored mode (`ApplicationNightMode.kt`), so that Android draws the splash screen of the next start in it. It drops the extras of the intent that starts it, and it asks for the model to be closed when the app goes to the background, which is when the view model first asks for the session. It draws `MotifApp` of `:shared`, and shows the test screen in a debuggable build only |
| `:feature:feed:api`, `:feature:detail:api`, `:feature:library:api`, `:feature:benchmark:api`, `:feature:settings:api` | The feature's `NavKey`, and four of them in `:feature:settings:api`: `SettingsNavKey`, `AppearanceNavKey`, `AiModelsNavKey` and `ChooseModelNavKey`. `:feature:library:api` has four too: `LibraryNavKey` for "Saved", `CollectionListNavKey` for "Collections", `CollectionNavKey` with the id of a collection, and `AddToCollectionNavKey` with the id of a design. Other features navigate with them. Shared modules, each with two ABI dumps: `api/android/api.api` for Android and `api/api.klib.api` for iOS |
| `:feature:feed:impl` | The grid of designs, each cell with a live preview of its design and a save button: screen, ViewModel, UiState and the entry builder. `TypeBar.kt` is the row of chips that shows one component type or all. `FeedFooter.kt` is the end of the grid, with "Quick mix", which adds 20 new designs, or "Retry" when they could not be written. A Feed or a type with no design makes its first 20 by itself, and `FeedProblem.kt` shows when that failed, or when the designs can't be read. The menu of a long press opens the sheet "Add to collection" of Library. A shared module |
| `:feature:detail:impl` | The same for one design, plus the top bar with Back, Save, "Add to collection" and Expand, a question before a design leaves its collections with its save mark, a snackbar that says what a save did, the stage with the size switch, the card with the name of the template, the prompt card with the Copy button, a card for each control group, with the color picker, and the Shuffle button. Each row, each control group and the template has a lock (`LockButton.kt`), which keeps it from Shuffle. As the right pane it has no Back button. On a foldable that is half open with the fold level, the design is above the fold and the panels are below it: `TabletopFold.kt` reads the fold, and `AroundFold.kt` lays out the screen around it. A shared module. What differs between Android and iOS is in three small files for each: `Keyboard`, `PlainTextClip` and `SystemGestures` |
| `:feature:library:impl` | Library, with the files of its screens in the subfolders `saved`, `collectionlist`, `collection` and `addtocollection`, what several screens use in `component`, the entry builders in `navigation` and the Koin module in `di`. It has two views, which `LibraryViewSwitch.kt` switches. "Saved" (`LibraryScreen.kt`) is the grid of the saved designs, the last saved first, with a row of chips that filters them by tag. "Collections" (`CollectionListScreen.kt`) has one card for each collection, the newest first, with its number of designs, and the button "New collection". Each view is a screen of its own that takes the place of the other, so it starts fresh. A card opens the collection (`CollectionScreen.kt`): its designs, and a menu with Rename and Delete. `AddToCollectionSheet.kt` is the sheet that puts one design into collections or takes it out, and can make a new one. `CollectionNameDialog.kt` asks for a name in all three places. Each view and a collection have an empty state. The bar and the rail of `:shared` open Library. A shared module |
| `:feature:benchmark:impl` | A shared module. The "Model benchmark" screen from Milestone 0, the test screen of the models. It picks one of the ready models, runs the 10 benchmark cases and says whether the model was already loaded. Feed shows its entry in a debug build only, on Android and on iOS. A run stops when the user leaves the app (`LeaveAppEffect`, one file for each platform: a turn of the phone does not stop it on Android), and the screen stays on during it |
| `:feature:settings:impl` | A shared module. Four screens, with their files in the subfolders `home`, `appearance`, `aimodels` and `choosemodel`, what several screens use in `component`, the entry builders in `navigation` and the Koin module in `di`. Settings has two rows, Appearance and AI models, and the button in Feed's top bar opens it. Appearance has two preview tiles, each in the picked theme of its list, the mode in a button group, and one list of theme swatches for light mode and one for dark mode. A pick that cannot be saved shows a message in a snackbar. "AI models" (`AiModelsScreen.kt`) has one card for each model, with its size, its state and its buttons, and the recommended model comes first. "Choose a model" (`ChooseModelScreen.kt`) is the first screen of a new install. Both draw the cards with `ModelList.kt` and `ModelCard.kt` in `aimodels/component` |
| `:domain:design` | `Design` with its `Recipe`, its save mark and its number of collections, `DesignCollection`, `CollectionRepository` with `CollectionWriteResult`, the rule for a name in `CollectionName.kt`, which also refuses invisible characters, `categoryOf`, which tells it the kind of a character and has one file for Android and one for iOS (`CharacterCategory.android.kt`, `CharacterCategory.ios.kt`), the use cases `CreateCollection` and `RenameCollection`, which check the name before they write, `DesignSource`, `DesignRepository`, which reads and saves designs and adds a page of new ones to Feed, `DesignWriteResult`, which says whether a save was written, `FeedWriteResult`, which says the same about a page, `DesignStorage`, which opens the saved designs or starts fresh, `TemplateRepository`, `TemplateManifest`, `TokenWording`, `Recipe.resolved`, `Recipe.usesToken`, which is false for a press duration that a spring does not use, the shared tokens, the presets with their styles, tones and palettes, which check their own values (`Presets.kt`), the texts and words of each theme and the words of each tone (`ThemeTexts.kt`), `newValue`, which picks the value of a token in the range of a style (`StyleValues.kt`), `shuffleRecipe` with `ShuffleLocks` and `ShuffleResult` (`Shuffle.kt`), the use case `ShuffleDesign`, which calls it with the templates and the presets, `validateRecipe`, `compilePrompt` with `CompiledPrompt`, `colorName` and the contrast helpers, with `colorBehindText`, which the validator and Shuffle share. A shared module. The compiled prompt of every sample design is in [sample-prompts.md](sample-prompts.md) |
| `:domain:generation` | The models: `ModelInfo` with the rule which model is recommended for the memory of the phone (`Model.kt`), `ModelRepository` with the state of each model, `ModelEngine`, and `ModelSession`, which loads the picked model, uses it again and closes it. The recipe prompt, schema and parser, and the 10 benchmark cases. The use cases `GenerateRecipe`, `GenerateRecipeBatch` (benchmark only), `RunModelBenchmark`, `DownloadModel`, `PickModel`, `DeleteModel` and `IsModelChoicePending`. A shared module |
| `:domain:settings` | `Appearance`, the picked mode and the color theme for each mode, with their defaults and the rule which theme is in use, `AppearanceRepository`, and `AppearanceSaveResult`, which says whether a pick was saved. A shared module |
| `:domain:taste` | What the user likes: `Feel` with the three feel sliders and `Tastes` with the weight of each theme, style and tone. `newTokens` makes the tokens of a new design from a style, a palette and the sliders (`NewTokens.kt`). `ComboPicker` picks the style, the tone, the template, the palette and the theme of a new design: 8 of 10 designs follow the weights, and a pair of template and palette comes again only when the tone has no other. `DesignMaterial` holds what it picks from. `planPage` plans a page of 20 new recipes with them (`PagePlan.kt`), each with a set of texts and a name of two words (`DesignNames.kt`) that no recent design has, while there is one. The use case `AddQuickMix` reads the newest 200 designs of Feed, plans a page after them and stores it in one call. "Quick mix" in Feed calls it. A shared module |
| `:data:design` | A shared module. `RoomDesignRepository`, which reads the designs from the database, sets and removes the save mark, stores a changed design as a saved copy with its parent, and puts a page of new designs at the end of Feed, each with the type of its template. A design that loses its save mark leaves its collections. `RoomCollectionRepository`, which makes, renames, deletes and fills collections, `CollectionRows.kt`, which joins the designs with their numbers of collections, and `DesignRows.kt`, which turns a row into a design and a recipe into a row. `EncryptedDesignStorage`, which opens the database and writes nothing into it. After it was opened, `startFresh()` deletes nothing, so a second window can't remove a database in use. `AssetTemplateRepository`, which reads the template manifests (`assets/templates/*.json`), the prompt wording (`assets/tokens.json`), the presets (`assets/presets.json`, with `parsePresets`) and the theme texts (`assets/theme-texts.json`, with `parseThemeTexts`), which `AddQuickMix` asks for. The Gradle task `generateAssetConstants` writes these JSON files into Kotlin constants, so they are no assets of the APK. And their Koin module `DesignDataModule.kt`, which includes the one of `:core:database` |
| `:data:generation` | A shared module. The list of models (`models.json`), which a Gradle task writes into a Kotlin constant, and `ModelCatalog`, which reads it. `HuggingFaceModelRepository`, which knows the state of each model, `ModelFiles` for the files, `ModelFileCheck.kt`, `ModelChoiceStore` for the picked model, `FileBenchmarkRepository`, which saves each run of the test screen as JSON, and the rules of a download in `DownloadRun` and `ModelTransfer.kt`. The engine, the download jobs, the connection, the device and the Koin module are written for each platform, see "Two platforms" under [Models on the phone](#models-on-the-phone). `WorkManagerDownloadJobs` takes WorkManager as `Lazy`, so building the repository does not start it. At every opening `resumeDownloads()` asks for it on a background thread, because WorkManager, when it starts, schedules a download again that a force stop cut off. On Android 17 it already runs by then in that one case: Android sends `BOOT_COMPLETED` to an app that was force-stopped, and the `RescheduleReceiver` of WorkManager starts it on the main thread, before the first screen. Older versions of Android were not tried. While "Choose a model" is not answered, WorkManager starts a little earlier, on a background thread too: the first screen then depends on the list of models, which reads the jobs. Its manifest asks for the permissions of the download |
| `:data:settings` | A shared module. `DataStoreAppearanceRepository`, which stores the three choices by their enum names in a Preferences DataStore file, and its Koin module, `SettingsDataModule.android.kt` and `SettingsDataModule.ios.kt`. An unknown name, a damaged file or a file that cannot be read gives the defaults. After a read error, the next saved pick shows without a restart. A pick that cannot be written gives `AppearanceSaveResult.Failed` |
| `:core:database` | A shared module. The encrypted Room database `motif.db`: the tables `designs`, `collections` and `collection_designs`, `DesignDao`, which stores a page at the end of Feed in one transaction, `CollectionDao`, and the schema file of version 1 in `schemas/`. `DatabaseGate` tries the file before Room opens it, and deletes the database only for "Start fresh". The driver, the place of the passphrase and the folder are written for each platform. On Android `EncryptedDriver` takes the driver of SQLCipher, and `DatabasePassphrase` keeps the passphrase in a file, sealed with a key of the Android Keystore. On iOS `EncryptedDriver` calls the C library of SQLCipher, `KeychainPassphrase` keeps the passphrase in the Keychain, and `DatabaseFiles` makes the folder. [motif.md](motif.md) section 9 says more. Only this module names Room, SQLCipher and the Keystore, and only data modules may use it. They get a DAO from Koin, through `DatabaseModule.kt`, and nothing reads the database before `DesignStorage.open()` answered `Ready`. A change of a table needs a new schema file and a migration test. The code of the module has no log line. SQLCipher writes lines of its own |
| `:core:datastore` | A shared module with code for iOS only: `createPreferencesDataStore`, which puts a Preferences DataStore file into the folder `datastore` and leaves the folder out of the backup, and `applicationSupportFolder`. `:data:generation` and `:data:settings` use it. On Android each of the two makes its own file |
| `:core:model` | Kernel model: `DesignId`, `CollectionId`, `ColorTheme`, the four color themes of the app and `DYNAMIC`, the colors of the wallpaper, and `ThemeMode` (System, Light or Dark). A shared module |
| `:core:designsystem` | `MotifTheme`, a light and a dark Material color scheme for each `ColorTheme`, those of `DYNAMIC` made by Android and on iOS the same as Lime Soda, and `offeredThemes`, the themes that a platform offers, without `DYNAMIC` on iOS (`ColorSchemes.kt`), `withDecimals` and `withPhoneDigits` (`Decimals.kt`), the app font and `motifTypography()`, `MotifIcons`, the wrapped experimental parts of Material (`Sticker`, `stickerShape`, `MotifLoadingIndicator`, `MotifProgressBar` and `MotifBusyProgressBar` in `ExperimentalMaterial.kt`), `BackButton`, `ChoiceButtons`, a connected button group for one choice out of a few, `SwatchButton`, a round color button that turns into a sticker with a check when it is picked, `StickerToggleButton`, a plain icon that turns into a filled sticker when it is on, in the colors that its caller picks or those of the theme, `TitleBadge`, the tilted title of Feed and Library, `FittingTitle`, the title in the top bar of Detail and of a collection, which gets smaller when it does not fit, `ColorTheme.colorScheme(darkTheme)`, `DisplayOnly`, which shows its content without touch, focus and screen reader, `ColorClouds`, the soft clouds in the three container colors of the theme behind Feed and Library, and the blur functions `GlassBackdrop`, `glassSource` and `glassBlur`, which only `:core:render` uses. The only module that uses Haze |
| `:core:render` | Draws a recipe: `DesignView`, `DesignFrame`, which scales a design so that a given size fits, by changing the density, and lays it out to fill its whole bounds, `DesignPreview`, a design in 4:5 to look at only, laid out at 360 x 450 dp, `DesignTokens`, `Slots`, `part()`, `templateRegistry` and the templates in `templates/`: `MusicCard03`, `Sampler01` and `CtaButton01`. Its tests check the template sources against the manifest files of `:data:design`, and `ThemeTextSheetsTest` draws the theme texts on request. A shared module |
| `:core:ui` | What several features show in the same way: `DesignGrid` for a list and `PagedDesignGrid` for pages with a footer, the grids of designs with a save button on each cell and a menu on a long press. What both share is in `DesignGridFrame.kt`. Each saves the place of its last scroll by itself and goes back to it when its size changes, but not during a scroll, and follows the design at that place when the list changes (`DesignGridPlace.kt`), `CellTitle`, the title of a cell, which gets smaller, down to 9 sp, before a word breaks, `RemoveFromSavedDialog`, the question before a design leaves its collections with its save mark, `DesignCell` with `toCells`, which turns designs into cells, and `AtLeastColumns`, which gives as many columns as cells of 180 dp fit and never fewer than 2. The cell of `selectedDesign` has an outline and is read as selected. `SelectFirstDesign` opens the first design of a list by itself. Feed and Library draw their designs with it. Detail uses only the question. A shared module |
| `:core:navigation` | `Navigator`, which holds one back stack for each destination and the selected destination. It opens a screen, goes back, puts a screen in the place of the current one, or selects a destination. Back on the first screen of another destination selects the first one, home. `showDetail` puts a design in the place of the open one, `showAsFirstScreen` makes a screen the only one of its destination, `goBackFrom` closes a screen with all that lie on it, and `keyAbove` finds the screen that lies on a list. `LocalShowsTwoPanes` tells a screen that two panes show. Only `:shared` sets it. A shared module |
| `:core:testing` | `MainDispatcherRule`, `FakeDesignRepository`, `FakeCollectionRepository`, `FakeDesignStorage`, `SilentDesignStorage`, a storage that never answers, `FakeTemplateRepository`, `sampleDesign()`, the manifests `musicCard03`, `sampler01` and `ctaButton01`, the fixtures `sampleTokenWording`, `samplePresets` with one style and one tone, `variedPresets` with three of each, and `sampleThemeTexts`, `FakeModelEngine`, `FakeModelRepository`, five model fixtures (`ModelFixtures.kt`), `FakeBenchmarkRepository` and `FakeAppearanceRepository`. A shared module. `MainDispatcherRule` is a JUnit 4 rule for Android tests only, so it is in `src/androidMain` |
| `:shared` | A shared module. What both apps start with, and the iOS framework `Shared`. `MainViewModel` reads the stored `Appearance` and knows the first screen (`StartScreen.kt`): the database error, "Choose a model" or Feed. It opens the database through `DesignStorage` first. When it can't be read, `DatabaseErrorScreen` shows, with "Try again", which opens the database once more, and "Start fresh" behind a question. When the first screen is known, whichever it is, the view model calls `resumeDownloads()` of `ModelRepository` once, which starts WorkManager on Android (see `:data:generation`). It takes `ModelSession` as `Lazy`, so the opening does not build it. `SharedModules.kt` lists the Koin modules of both apps. `MotifApp` draws both apps: the picked theme, and then the error screen or `MotifScreens` with the entries of every feature. `MotifShell.kt` draws the entries in one `NavDisplay`, with the bar or the rail around it. `BackStacks.kt` keeps one saved back stack for each destination, Feed and Library, each with its own screens, ViewModels and scroll positions. `BackStacks.android.kt` and `BackStacks.ios.kt` make the saved lists, because iOS needs its list of nav keys for it. It puts the name of the destination into the key of each entry, so the same design can be open in both, and it gives each entry its role as a pane. `PaneLayout.kt` picks one pane or two from the window: two from 840 dp wide and 480 dp high, with a left pane of 400, 600 or 800 dp. `PaneScenes.kt` gives the pane library this layout, with Feed, "Saved" and a collection as left panes and Detail as the right one. "Collections" is no pane and fills the window. `PickADesign.kt` is the right pane when no design is open after 500 ms. `SheetScenes.kt` draws a screen that is a sheet over the screens below it, in one pane or two. The only one is "Add to collection". It has no half stop, so one Back closes it. `MotifNavigation` draws the bar or the rail around the screens, from `AppDestination.kt`. `NavigationPlace.kt` picks bar or rail from the window and says which screens show it. Only this module names the navigation suite and the pane libraries. The code for iOS starts the iOS app: `startMotif()` starts Koin with that list, and `mainViewController()` gives Swift the view with `MotifApp` in it, and with the test screen when the framework is a debug build (`Platform.isDebugBinary`). `NavKeys.ios.kt` lists the nav keys that iOS can save, because it has no reflection. The tasks `embedEngineForXcode` and `embedCipherForXcode` copy the model engine and SQLCipher into the app. The `check` of the module links the framework for the iPhone and for the simulator |
| `iosApp/` | Not a Gradle module: the Xcode project of the iOS app, with one Swift file, `MotifApp.swift`, which starts Koin once and shows the view controller of `:shared`. Its `Info.plist` holds one key, `CADisableMinimumFrameDurationOnPhone`, without which Compose stops the app at its start. Xcode makes the other keys. A build phase runs Gradle, which makes the framework and copies the model engine and SQLCipher into the app. The app links all three. It has the id `dev.taiphuong.motif` and needs iOS 18.0 |
| `:architecture-tests` | Konsist rules for the whole project: layers, modules, the folders of a feature, visibility, ViewModels, use cases, injection, Gradle files, glass, typography, experimental Material, the renderer, Detail, the models, the network, the database, the navigation suite, the nav keys, the panes, the sheets, the name of a collection, the shared modules with the one framework, and the Xcode project with its settings files. They also read Swift files, the definitions of the two C libraries and the build files |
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
| UI | activity-compose, core-ktx, lifecycle (Android / Multiplatform) | 1.13.1, 1.20.0, 2.11.1 / 2.11.0 |
| Background blur | Haze (`haze`, `haze-blur`) | 2.3.0 |
| App font | Google Sans Flex, one variable font file inside the app (see App font) | 5.000 |
| Navigation | Navigation 3 (Android / Multiplatform) | 1.2.2 / 1.2.0 |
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
2. `feature/feed/impl/.../navigation/FeedEntry.kt` registers the entry for `FeedNavKey`. It gets `FeedViewModel` from Koin with `koinViewModel`, collects its state and calls `FeedScreen`. When `LocalShowsTwoPanes` is true, it gives the screen the open design as `selectedDesign`, and it opens the first design by itself when none is open.
3. `feature/feed/impl/.../FeedViewModel.kt` reads the pages of `DesignRepository.feed(type)` and turns their designs into cells with `toCells` of `:core:ui`. A design whose template is missing gets no cell. Each picked type begins with new pages, and the ones before stop. `FeedUiState` of `FeedContract.kt` holds them and the rest: the types, the selected one, the first design and the `MixState`. `FeedScreen.kt` draws the cells with `PagedDesignGrid` of `:core:ui`. A tap on "Quick mix" calls `onQuickMix`, which asks the use case `AddQuickMix` for a page of the selected type. The new designs come from the database, as every other change. When the first design is missing, `fillIfEmpty` reads it once more and then asks for a page in the same way. After a failure it waits for "Retry" or for another type. A tap on a save button calls `onSavedChange`, which saves the design or removes its save mark. The mark changes when the repository sends the designs again, so a write that fails leaves it as it is.
4. `domain/design/.../repository/DesignRepository.kt` is the interface. `data/design/.../repository/RoomDesignRepository.kt` implements it with `DesignDao` of `:core:database`, and `DesignDataModule.kt` binds it to the interface with Koin. `MainViewModel` has opened the database with `DesignStorage` before Feed shows.
5. Tapping a design calls `navigator.showDetail(DetailNavKey(design.id))`. A Detail that is already open is replaced. `DetailNavKey` comes from `feature/detail/api`, so Feed never sees Detail's `impl` module.
6. `feature/detail/impl/.../navigation/DetailEntry.kt` registers the entry for `DetailNavKey` and passes the key to `DetailViewModel` with `parametersOf(key)` of Koin. The ViewModel reads `key.designId`, fills the recipe's missing values from its template with `Recipe.resolved`, compiles its prompt with `compilePrompt`, and handles every user action in one `onAction(DetailAction)`. `DetailContract.kt` holds the state, the actions and the messages. `DetailScreen` picks the layout from its own size and from the fold. Its parts are in `component/`, with the subfolders `stage/`, `panel/`, `color/` and `prompt/`. `DetailTopBar.kt` holds Back, which is left out with two panes, the title, which gets smaller when it does not fit, and Save, "Add to collection" and Expand, which show only when there is a design. `Stage.kt` draws the design with `DesignFrame` from `:core:render`, and `PromptPanel.kt` shows the prompt in a card: `PromptText.kt` holds the text and draws each phrase on the color of its control group, which `TokenPanel` in `TokenLabels.kt` names together with the sticker of the group, and `CopyButton.kt` the split button, whose menu holds "Include screen sizes". `TemplatePanel.kt` is the first card, with the name of the template and its lock. `ControlPanels.kt` shows one card per group, built from the same `Panel.kt` as the prompt card, with one row per token of the template, with its range from `sharedTokens` and its label from `TokenLabels.kt`. `LabeledValue.kt` puts a label beside the pill with its value, and `ColorRow.kt` holds a color row and `ColorPicker.kt` the picker that opens under it, whose sliders take their gradients from `ColorTracks.kt`. Every edit is one `SetToken` action: the ViewModel checks the value, changes the recipe and compiles the prompt again.
7. A tap on Save in Detail sends `ToggleSave`. A design that was not changed gets the save mark or loses it. A changed one is stored with `saveCopy` as a new design, and Detail then shows that copy. The opened design stays as it was. `DetailMessageSnackbar.kt` says what happened, also when the save failed. When the design is in a collection and would lose its save mark, `DetailScreen` asks with `RemoveFromSavedDialog` first. A tap on "Add to collection" stores a changed design in the same way. The state then names the design in `designForCollections`, and `DetailEntry.kt` opens the sheet for it.
8. A tap on a lock in Detail sends `SetTokenLocked`, `SetPanelLocked` or `SetTemplateLocked`, and `DetailUiState` holds the locks. They live as long as the ViewModel and never go into the saved state. A tap on Shuffle (`ShuffleButton.kt`) sends `Shuffle`. The ViewModel calls the use case `ShuffleDesign`, which reads the templates and the presets from `TemplateRepository`. `shuffleRecipe` then gives every open token a new value, from one style and one tone with which the text can be read. A token that the style does not name gets a value of its shared range. The result goes into the state as an edit does, so Save keeps it as a new design. When nothing can change, the message is "Everything is locked".
9. `feature/library/impl/.../saved/LibraryViewModel.kt` collects `DesignRepository.observeSavedDesigns()` and shows the cells with `DesignGrid`. `ChoiceChips` of `:core:designsystem` draws the chips that filter them by tag, as it does the types of Feed.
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

The same 10 requests also run as the test `EngineBenchmarkTest` on the iOS simulator, with a model file that stays on the Mac. The command is in [ios.md](../.claude/rules/ios.md).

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
| The chips of the types, "Quick mix" or the failure in Feed | `TypeBar.kt`, `FeedFooter.kt` and `FeedProblem.kt` in `component/` of `feature/feed/impl` |
| When Feed fills itself | `fillIfEmpty` in `FeedViewModel.kt` in `feature/feed/impl` |
| How many designs Feed reads at once | `RoomDesignRepository.kt` in `data/design` |
| What a new design looks like, and what does not come twice | `ComboPicker.kt`, `NewTokens.kt` and `PagePlan.kt` in `domain/taste` |
| "Saved", "Collections", a collection or the sheet "Add to collection" | `feature/library/impl`, in the subfolders `saved`, `collectionlist`, `collection` and `addtocollection` |
| The rule for the name of a collection | `CollectionName.kt` in `domain/design`, and `CharacterCategory.android.kt` and `CharacterCategory.ios.kt` for the kind of a character |
| Code of a shared module that needs Android or iOS | `src/androidMain` and `src/iosMain` of the module, in a file that ends in `.android.kt` or `.ios.kt`. `MainDispatcherRule.kt` of `:core:testing` is the one exception |
| A template's default values or prompt, the wording of a token, or the styles and color tones of Shuffle | `data/design/assets` |
| The texts of a theme, or the words of the names | `theme-texts.json` in `data/design/assets`. `.claude/rules/conventions.md` has the command that draws them |
| What Shuffle changes and how it picks | `Shuffle.kt` in `domain/design` |
| The locks or the Shuffle button | `LockButton.kt`, `ControlPanels.kt` and `TemplatePanel.kt` in `component/panel/` of `feature/detail/impl`, and `ShuffleButton.kt` in its `component/` |
| A table or a query of the database, its passphrase or its key | `core/database`, with `DatabasePassphrase.android.kt` and `KeychainPassphrase.ios.kt` for the passphrase |
| The folder of the DataStore files on iOS | `core/datastore` |
| The database error screen | `DatabaseErrorScreen.kt` in `shared` |
| How a design is saved in a row | `DesignRows.kt` in `data/design` |
| The 10 sample designs, which only tests use | `SampleDesigns.kt` in `src/commonTest` of `data/design` |
| The list of models | `data/generation/models.json` |
| The download of a model | `DownloadRun.kt`, `WorkManagerDownloadJobs.android.kt`, `ModelDownloadWorker.android.kt`, `CoroutineDownloadJobs.ios.kt`, `ModelTransfer.kt`, `HttpModelTransfer.android.kt` and `UrlSessionModelTransfer.ios.kt` in `data/generation` |
| When a model is loaded and closed | `domain/generation/.../engine/ModelSession.kt` |
| How the engine is called | `LiteRtModelEngine.android.kt` and `LiteRtModelEngine.ios.kt` in `data/generation` |
| The libraries for iOS, the engine and SQLCipher: their sums, their headers and their way into the app | `IosLibraries.kt` in `build-logic/convention`, `litertlm.def` in `data/generation/src/nativeInterop/cinterop`, `sqlcipher.def` in the same folder of `core/database`, and `registerEmbedForXcode` in `shared/build.gradle.kts` |
| The folders, the free space or the memory of the device | `AndroidDevice.android.kt` and `IosDevice.ios.kt` in `data/generation` |
| "AI models" or "Choose a model" | `aimodels/AiModelsScreen.kt` and `choosemodel/ChooseModelScreen.kt` in `feature/settings/impl`. The cards of both are in `aimodels/component` |
| The list of screens in the app | `shared/.../MotifApp.kt` |
| The items of the bar and the rail, or the screens that show them | `AppDestination.kt` and `NavigationPlace.kt` in `shared` |
| When two panes show, and how wide the left one is | `PaneLayout.kt` in `shared` |
| Which screens are panes | `PaneScenes.kt` in `shared` |
| Which screens are sheets, and how a sheet opens and closes | `SheetScenes.kt` in `shared` |
| Detail on a foldable that is half open | `TabletopFold.kt` and `AroundFold.kt` in `component/stage/` of `feature/detail/impl` |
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

After part 2 of Milestone 6, every test ran again from scratch on 29 December 2026, on commit `2546e7d9`: 1729 tests on the computer and 996 on the iOS simulator. The newest ones are those of the new module `:domain:taste`, `NewDesignsTest`, `PagedDesignGridTest` and `FeedWithoutCellsTest`. None failed. Only `ThemeTextSheetsTest` was skipped, which draws the theme texts on request. All 289 Android pictures and all 289 iOS pictures match their baselines. The 36 tests of the Python scripts passed too.

| Module | Tests on the computer | Of these, screenshots | Tests on the iOS simulator | Of these, pictures |
|---|---|---|---|---|
| `:app` | 10 | | | |
| `:shared` | 96 | 20 | 50 | 20 |
| `:domain:design` | 105 | | 105 | |
| `:domain:generation` | 113 | | 113 | |
| `:domain:settings` | 2 | | 2 | |
| `:domain:taste` | 25 | | 25 | |
| `:data:design` | 94 | | 92 | |
| `:data:generation` | 163 | | 149 | |
| `:data:settings` | 8 | | 8 | |
| `:core:database` | 53 | | 39 | |
| `:core:datastore` | | | 1 | |
| `:core:designsystem` | 43 | 12 | 14 | 12 |
| `:core:render` | 52 | 18 | 18 | 18 |
| `:core:ui` | 60 | 4 | 4 | 4 |
| `:core:navigation` | 21 | | | |
| `:feature:feed:impl` | 120 | 58 | 86 | 58 |
| `:feature:library:impl` | 149 | 64 | 93 | 64 |
| `:feature:detail:impl` | 214 | 49 | 89 | 49 |
| `:feature:benchmark:impl` | 35 | 6 | 19 | 6 |
| `:feature:settings:impl` | 185 | 58 | 89 | 58 |
| `:architecture-tests` | 181 | | | |
| All | 1729 | 289 | 996 | 289 |

- **Shared unit tests:** tests in `src/commonTest` of a shared module run on both the computer (`testAndroidHostTest`) and the iOS simulator (`iosSimulatorArm64Test`). `./gradlew check` runs both; `./gradlew test` runs only the computer tests. No simulator needs to be booted beforehand.
- **Screenshot baselines (Android and iOS):** all 289 shared-module pictures are drawn and verified on both platforms (`src/screenshots/androidHostTest/` and `src/screenshots/iosSimulatorArm64/`), enforced by `PictureRulesTest`. Both tests render a shared composable in `src/commonTest`; the iOS test calls `iosPicture` (`IosPicture.ios.kt`) with the same size, density and font scale. `./gradlew check` runs the iOS tests to catch crashes, but does not compare pictures — run `verifyRoborazziDebug` and `verifyRoborazziIosSimulatorArm64` separately (see `.claude/rules/conventions.md` and `.claude/rules/ios.md`).
- **Screen sizes:** `FeedSizesScreenshotTest`, `LibrarySizesScreenshotTest`, `DetailSizesScreenshotTest` and `AppearanceSizesScreenshotTest` draw screens at 360, 412 and 600 dp wide, 915 x 412 landscape and 200% font size, in light and dark mode. Appearance and "Collections" are also drawn at 840, 1280 and 1600 dp; Feed, Library and a collection as panes of 400, 600 and 800 dp; and Detail as panes of 344, 584 and 704 dp plus half open at 701 x 841 dp.
- **End-to-end flows (Maestro):** fourteen cross-platform flows in `.maestro/` (`smoke`, `quick-mix`, `save`, `collections`, `shuffle`, `panes`, `slider`, `slider-ends`, `blur`, `appearance`, `ai-models`, `choose-model`, `model-benchmark`, `engine-reuse`), three iOS-only flows (`turn-ios`, `database-error-ios`, `start-fresh-ios`), and fourteen shared subflows in `.maestro/shared/`. See `.claude/rules/flows.md` for devices, preconditions and commands. On Android, `emulator-5554` (`Pixel_10_Pro_XL`) holds Gemma 4 E2B — **never clear it or uninstall the app there**. `emulator-5556` (`Motif_No_Model`) has no model file and is used for `choose-model.yaml` and release runs.
- **Milestone test history:** full per-milestone and per-part test runs, timings and APK/iOS build sizes live in `docs/features/milestone-*/test-report*.md`. At the end of Milestone 5 (commit `a9837208`), `./gradlew check --rerun-tasks` took 2m 56s, Android picture comparison 1m 14s, iOS picture comparison 6m 12s, the release APK was 77,308,106 bytes, and the iOS Release app was 107,836,951 bytes (32,704,685 zipped); all 13 flows passed on Android and iOS, plus `turn-ios.yaml` on iPhone and iPad simulators.
- **Latest frame times** (`scripts/frame_times.py`, 2-second runs on the vivo V2352A, Android 16, 120 Hz, release build with R8, commit `a0c31ea6`, 29 December 2026, before Feed read pages; goal is 90% within 32 ms):

  | Measured | Frames | Within 32 ms | 90th percentile |
  |---|---|---|---|
  | "Blur" of "Tidal Glass" | 120 | 100% | 27 ms |
  | Scroll of Feed | 139 | 100% | 14 ms |

- **Start times on the vivo V2352A** (`TotalTime` of `am start -W`, release builds with R8, signed with the debug key so the model files stayed on the phone; 6 cold starts each):

  | Date | Build | Six starts | Median |
  |---|---|---|---|
  | 27 Dec 2026 | Before database (`3e38494`) | 231, 223, 233, 223, 234, 233 ms | 232 ms |
  | 27 Dec 2026 | With database, Milestone 4 (`ac61bdd`) | 260, 247, 251, 271, 256, 260 ms (first start creating key/db: 287 ms) | 258 ms |
  | 29 Dec 2026 | Milestone 4 (`ac61bdd`), run 1 / run 3 | 361–515 ms / 344–509 ms | 418.5 ms / 410 ms |
  | 29 Dec 2026 | Milestone 5 (`a0c31ea6`), run 2 | 370, 394, 414, 426, 460, 506 ms | 420 ms |

  The 300 ms target was missed by both builds on 29 December 2026; see Known gaps.

## Known gaps

### Build, libraries and tooling

- **ktlint 1.8.0 (not 2.0.0):** ktlint 2 moved to new Maven coordinates, and Spotless 8.12.0 only knows the old ones (Spotless issue 3156). Move to 2.0.0 when Spotless supports it.
- **Kotlin 2.4.21 (not 2.5.0):** Kotlin 2.4.21 knows Xcode up to 26.4 and Kotlin 2.5.0 up to 27.0, while the development machine has Xcode 27.3. Only `./gradlew xcodeVersion` prints a warning; normal builds say nothing. AGP 9.5 brings KGP 2.2.10 by default, and `build-logic` raises it to 2.4.21 for the whole build.
- **`androidx.graphics:graphics-shapes` pinned at 1.0.1 (Android only):** Koin Compose and Compose Multiplatform pull in 1.1.0, which draws Material round/flower shapes slightly differently and changes 105 of 253 screenshots. The strict constraint is in `gradle/libs.versions.toml` and applied by `motif.android.compose` and `motif.shared.compose`.
- **Feature `api` modules must stay shared modules:** Kotlin ABI validation (`checkKotlinAbi` / `updateKotlinAbi`) works there for both platforms, whereas in an Android library with built-in Kotlin it failed and did not run under `check`.
- **Koin runtime wiring:** missing definitions fail at runtime, mitigated by `MotifGraphTest`, `IosGraphTest`, `DefinitionRulesTest` and `GenerationDataModuleTest`. An entry forgetting to pass its nav key is still only caught when the screen opens (covered by Maestro). `allowOverride(false)` catches duplicate types across module files, not two definitions of the same type inside one module file or modules loaded after start.
- **Duplicated shared-token ranges:** token ranges exist in both `sharedTokens` and `tokens.json`; a test in `:data:design` fails if they drift.
- **Blank first frame in Robolectric screenshots:** the first frame can be blank after a `glassSource()` without blur runs in the same process. Affected screenshot tests draw a second frame before capturing. Not seen on devices or iOS.
- **Release signing key:** `app/keystore/fake-release.jks` and its password are in the public repo. Never publish with it. It cannot install over a debug build without uninstalling first (which wipes saved designs, model files and benchmark results).
- **R8 keep rules:** `app/src/main/keepRules/rules.keep` holds three rules (LiteRT-LM native JNI lookups, Navigation 3 serialized nav key names, and Room's database constructor). New reflection-heavy libraries can fail only in release builds, so run Maestro on a release build after adding one. Crash logs need `app/build/outputs/mapping/release/mapping.txt` from the same build. Do not re-add `packageScope` in `app/build.gradle.kts` — with `androidx.**`, `kotlin.**` and `kotlinx.**`, R8 caused a startup `IllegalAccessError`.
- **Dependency vulnerability checks are manual:** all 245 release libraries were checked on osv.dev on 27 December 2026 (only `guava` had a known CVE and is pinned). Nothing re-checks automatically, and Gradle does not verify Maven checksums (only the two native iOS libraries in `IosLibraries.kt` have pinned SHA-256 sums).
- **Architecture test coverage limits:** `GlassRulesTest` does not catch Compose's own `Modifier.blur` and does not inspect `:core:designsystem`. `NetworkRulesTest` reads non-test Kotlin/Java sources, Swift files, `.gradle.kts` and `build-logic` (excluding top-level `docs`, `engine` and `cipher`, and `scripts/`), and checks only `curl`/`wget` in the Xcode project; it does not catch reflection, string-constructed intents/URLs, SwiftUI Markdown links or unlisted libraries (see Milestone 5 part 3 security report, note 3). The log-line, platform-naming and nav-key rules similarly go by known APIs/names and can be bypassed with intent.
- **`./gradlew assemble` fails in `:data:generation:compileCommonMainKotlinMetadata`:** `commonMain` references `OutOfMemoryError` and okio's `FileSystem.SYSTEM`, which only resolve with a platform target. `check`, `assembleDebug` and `assembleRelease` work.
- **Incremental build cache edge cases:** pulling across commit `5521c26` (where `MainDispatcherRule` moved) can fail until `./gradlew :core:testing:compileAndroidMain --rerun` runs. Clean iOS framework links print hundreds of `warning: could not open ... stdlib-per-file-cache` lines and still succeed.

### App state and UI

- **Current feature scope:** a new install makes 20 designs by itself and 20 more with each "Quick mix". An install from before that keeps its 10 sample designs, first in Feed (`DesignSource.SAMPLE`). All new designs are shuffled without a taste, because nothing asks for one yet, and nothing takes a design out of Feed again. Built features from the brief: F3 (interactive design and live prompt), F5 (bookmarks and collections), F6 (lock and shuffle), F15 (app look and Appearance), plus model catalog/download and debug benchmark screen. No user-facing screen generates from the model yet. Edits and locks in Detail are lost on leave, design switch or process death unless saved.
- **Rotation and state:** Detail's panels can clamp their scroll position near the end on rotation (first frame lacks system bar insets), and a hardware keyboard can move focus to another control. Template-internal state (e.g. play/pause) resets on rotation.
- **Stage and prompts:** the stage always fills with the design's background; in a short stage Phone and Foldable look nearly identical. Prompt phrases are screen-reader actions rather than links; TalkBack and hardware-keyboard navigation of phrases have not been tested.
- **Accessibility and hardware keyboard:** TalkBack has not been tested on any screen (tests check semantics text/roles/states only); switches on the benchmark screen lack screen-reader labels. With a hardware keyboard, a focused card in Feed can sit half behind the top bar.
- **Theme and system bars:** "Dynamic" contrast is not checked (`ColorSchemesTest` and `ColorCloudsTest` cover the four built-in themes). On Appearance mode changes, status bar icons lag by one frame on the emulator. `UiModeManager.setApplicationNightMode` keeps `isSystemInDarkTheme()` aligned with the app mode (`MainActivity` handles `uiMode` config changes); the first start after upgrading from an older build still uses the phone's mode for the splash screen.
- **Back gesture and layout edge cases:** Android limits back-gesture exclusion to 200 dp per edge, so if more than four sliders sit along one edge on a tall tablet, dragging the upper ones can still trigger Back (accepted). Cell titles shrink down to 9 sp before breaking a word, and ellipsize after two lines (the longest name of a new design, "Electric Passport", fits whole at 360 dp, and at 200% font scale at 412 dp; very long custom titles in Detail's top bar at 360 dp / 200% have not been tried). Library's tag chips clip at the 16 dp grid padding. In a one-pane window with a rail, returning to Feed/Library could previously shift by one row when the rail vanished; untested since the grid started saving its scroll index in Milestone 4 part 5.
- **Two panes:** cold start leaves the right pane blank briefly before "Pick a design" appears after 500 ms. Switching designs in the right pane has no fade. Auto-focus to the right pane is disabled (`shouldAutoFocusCurrentDestination = false`) so Detail doesn't scroll to a slider, leaving keyboard/screen-reader focus on the list cell. Opening Detail while already half-open can flash the unfolded layout for one frame. Left-pane width uses `paneExpansionState` rather than `preferredPaneSize`.
- **Feed, rare or not proven:** the failure of an empty Feed can show for a moment in a type that has designs, when a quick mix fails right after that type was picked. TalkBack says "20 designs added" twice more after each turn, because the mix still counts as added when the screen is made again (tried on the emulator; a return from Detail and VoiceOver were not). Two type changes in one go left Feed loading in a test that queues the work of the main thread, and never with the immediate one that the app has (not tried on iOS).
- **A damaged database can lock the user out:** a read error in `observeFirstOfFeed` ends the app, and the check at the start reads only the list of tables, so it does not notice the damage. With 16 changed bytes in one page the app ended at each start on the emulator, and "Start fresh" was never offered. Only clearing the app's data helps, which removes all designs. Feed before part 2 of Milestone 6 read without a catch too. Fix it before the app is given to anybody (`security-report-part-2.md` of Milestone 6).
- **Entry builders:** wiring code in `*Entry.kt` has no unit tests (requires the started Koin graph); covered by Maestro flows.

### Models and downloads

- **Engine lifecycle and freezing:** leaving the app while a model loads can cause Android to freeze the process mid-load (~392 MB held for ~100s with Gemma 4 E4B on the vivo until reopened; accepted). Loading Gemma 4 E4B on the vivo can pause the UI for ~4.5s (no ANR seen). A reply has no timeout, so a hung engine blocks subsequent requests, model switches and deletes. If `close()` fails, the engine may stay in memory, and a Delete waiting on a reply still executes if the user re-picks/re-downloads that model meanwhile (Milestone 3 security report notes 2–3).
- **Downloads and storage:** private `files/models` is only isolated while the signing key is private (the fake key allows a debuggable build + `run-as` to tamper with it). In debug builds, manually copied files are checked by name and size only (no SHA-256); even a valid SHA-256 only confirms file identity, not engine safety. Download limits count bytes read by the app (Stop aborts slow/stalled transfers; accepted), and replies without `Content-Length` are refused. Android `device_idle` paused two downloads briefly on the vivo (both finished); deep-idle Wi-Fi drops were not tested.
- **Untested device scenarios (Milestone 3):** real 4 GB and 8 GB phones (tested on 4/6 GB emulators and 12 GB vivo); Home key or rotation during an active reply/load; switching models while another is loaded in the real engine; failed engine close; release process death outside "AI models"; 5 model cards at widths other than 412 dp / normal font size; and running the engine directly in an unmodified release build (verified with a 1-line debug toggle on the vivo GPU: 10/10 valid).

### Database and security

- **Android Keystore and driver tests:** StrongBox has not run on a device (vivo V2352A uses TEE / security level 1). `KeystorePassphraseCipher`, `EncryptedDriver` and `CipherFileCheck` lack JVM unit tests (covered by Android device/emulator runs, and `EncryptedDriverTest` on iOS).
- **Startup gate and corruption:** opening a corrupted database causes SQLite to remove `-wal`/`-shm` on close (rolling in a readable log first; app code deletes nothing before "Start fresh"). If SQLite repairs the file on close, "Try again" can succeed on the next attempt (untested with a crafted file). The gate checks only the start of `motif.db`; deeper page corruption crashes a later Room query without a "Start fresh" path (accepted). `motif.db.lck` stays empty after "Start fresh". `SQLCipherDriver` sets journal mode to `delete` on open before Room switches back to `WAL` (from SQLCipher 4.22.0 source, not measured).
- **Passphrase and SQLCipher logs:** the passphrase stays in memory without zeroing (`DatabasePassphrase.android.kt`, accepted). SQLCipher logs `Database keying operation returned:0` (result code, accepted), and logs a warning with the fixed path `/data/user/0/dev.taiphuong.motif/databases/motif.db` if the gate re-opens an already-open DB on a second start. What SQLCipher logs on a failed write on device is unknown (app code in `DatabaseWrites.kt` logs nothing).
- **Save and collection write edge cases:** failed saves from a grid cell or collection-sheet tick stay unchanged without a snackbar (Detail shows "Couldn't save"). `save`/`unsave` return `Written` even for a missing design (no single-design delete exists yet); `saveCopy` returns `Failed` if the parent or component type is unknown. Designs and collection counts come from two queries (`CollectionRows.kt`), so a cell or sheet row can briefly show a stale count/tick before settling (stored data stays accurate).

### Collections and Shuffle

- **Collection name edge cases:** the 30-character limit counts UTF-16 code units (most emoji count as 2). Visually blank characters (e.g. U+3164, U+2800), combining marks, homoglyphs and trailing emoji selectors are allowed; U+200D is allowed between any two Unicode `OTHER_SYMBOL`/`MODIFIER_SYMBOL` characters (not strictly emoji), while subdivision flags (tag characters) and Persian/Indic ZWJ/ZWNJ letter joiners are refused. Unicode tables differ across JDK, Android versions and Kotlin/Native on iOS (up to U+FFFF, Kotlin/Native's older table accepts U+0890/U+0891 while Android refuses them). Names stored before the invisible-character rule are not re-validated. Killing the process while the name dialog is open preserves the typed text in saved state for the next dialog (`CollectionNameDialog.kt`, accepted).
- **Shuffle edge cases:** if all tokens are locked and the template lock is open, Shuffle can pick the same template and show no change or message. Locked "Text" overrides the 4.5:1 contrast rule (best available contrast wins). Locks persist by token name across template switches, so newly introduced tokens start unlocked. Moving a slider mid-shuffle is overwritten when the shuffle completes. A second tap on Shuffle while running is ignored (no unit test). Grid scroll restoration uses an index, so inserting/removing an item above shifts by one if unscrolled. Expanded Detail overlaps ~8 dp of its lower-right corner under the Shuffle button; half-open foldable size-switch width jumps when expanding. Size screenshots of Detail mostly show only the Template lock (none show rows in a 344 dp pane).

### iOS

- **Build and simulator limits:** `./gradlew check` requires Xcode on macOS (and network when `engine/` or `cipher/` is absent) and links the framework without building `iosApp` (use `scripts/run_ios.sh` to verify Swift/Xcode/embed steps). The unsigned iPhone Release build command is in `.claude/rules/ios.md` (~4m clean with 6 GB Gradle heap; 7 host paths remain in debug info until App Store `strip`). The project has no signing team and has run only on simulators (iPhone 18 Pro, iPhone 17, iPad Pro 11"/13" on iOS 27.3; minimum target is iOS 18.0).
- **Untested on a real iPhone/iPad or App Store:** on-device speed/memory/GPU/frame times/thinned size; signed entitlements and store review (Compose references the iOS camera class without an `Info.plist` usage string, and neither the app nor `CLiteRTLM` ships a privacy manifest for disk-space/file-timestamp APIs); Keychain and files while locked; real backup/restore; cellular/hotspot/offline Wi-Fi toggles; real hardware/software keyboard, VoiceOver, iOS versions below 27.3, background termination and iPad split-view windows.
- **Visual and interaction differences from Android:** iOS pictures are recorded on iOS 27.3 with zero-pixel tolerance, so iOS updates (`CoreText` / San Francisco) can shift baselines. San Francisco is wider (earlier wraps, "Medium" on "Maybe later" looks "Regular"), iOS scales all text uniformly at 200%, breaks after hyphens ("see-through", "Wi-Fi"), and scrolls Feed further per swipe. In iPhone landscape, off-screen grid cells are absent from the accessibility tree until scrolled into view. Keyboard screenshot tests use Compose's internal `LocalPlatformWindowInsets`. Left-edge back swipe cannot be automated in Maestro (tested manually on iPhone 18 Pro simulator; sheet closes via swipe-down or scrim tap). Decimal formatting always uses `.` and whole numbers always use ASCII digits `0–9` on iOS (on Android, `withPhoneDigits()` localizes screen counts, except "Add to collection" row counts and fixed `"4 GB"` model descriptions).
- **Engine, downloads and storage on iOS:** engine ran on Mac CPU in the simulator only (Gemma 4 E2B and three Qwen models; Gemma 4 E4B never loaded on iOS). If disk space runs out while the engine writes its cache, `CLiteRTLM` calls `abort()` and crashes the app (cannot be caught; only reachable from the debug benchmark screen before Milestone 7). Post-download SHA-256 took 12s for 2.48 GB in a simulator release build. A cancel within ~1 ms of starting a reply can be dropped by `CLiteRTLM`, so the engine retries it; an over-long prompt reports "out of memory" (Milestone 5 part 3 security report notes 2 and 4). Downloads were verified with Qwen3 0.6B (343 MB) and local HTTP test servers.
- **Keychain and name check on iOS:** `KeychainPassphrase` has no unit test (iOS denies Keychain to test binaries; verified in the simulator app and `DatabaseRulesTest`). Keychain items survive app deletion, including a corrupted item ("Start fresh" repairs it). SQLCipher logs three non-sensitive error lines (`hmac check failed for pgno=1`, etc.) on a wrong key. `CollectionName` is slow on adversarial 10,000-char inputs in debug (7.5s; 22 ms at 30 chars, which the UI enforces).

### Performance and device coverage

- **Cold start above 300 ms on the vivo:** on 29 December 2026, Milestone 5 median cold start was 420 ms and Milestone 4 was 418.5 / 410 ms in the same session (no Milestone 5 regression, but slower than the 258 ms measured on 27 December 2026; cause unknown).
- **Android phone vs emulator coverage:** Maestro's helper app repeatedly dies (`DeviceServerDiedException`) on the vivo V2352A, so Maestro flows run on emulators (`Pixel_10_Pro_XL` and `Motif_No_Model`) and iOS simulators rather than the vivo. The filled stage, color picker and Appearance have been verified on emulators only. Every `adb install` on the vivo requires a manual tap.

### For later milestones

- **Milestone 6:** any new path storing a shuffled design must keep its template and component type together (today only `saveCopy` does, copying the type from the parent).
- **Milestone 7:** typed prompts must not persist in saved state without an explicit decision (unlike the collection name dialog), and auto-opening the first design in two-pane mode must never trigger model generation (`DetailRulesTest` currently keeps Detail decoupled from generation).
- **Open product decisions:** see the "Still open" list in [motif.md](motif.md) section 1.
