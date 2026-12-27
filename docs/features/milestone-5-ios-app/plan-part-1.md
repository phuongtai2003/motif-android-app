# Milestone 5, part 1: Koin in place of Hilt, plan

Status: Approved

Part 1 of `parts.md`. It completes AC-7. It also shows AC-8 for the Android graph, and gives a first number for AC-5 and AC-6. Nothing for iOS is built.

## Approach

- **The user sees no change.** Only the wiring changes. No screen, no stored data and no `api` module changes.
- **Koin comes in beside Hilt, then the app switches in one step, then Hilt goes.** Two graphs must never run in one process, because each would open its own DataStore on the same file. So one pull request moves every screen, the activity and the worker together.
- **Plain Koin, written by hand.** No Koin compiler plugin and no annotations. The plugin is tested up to Kotlin 2.4.20 and the project has 2.4.21.
- **Every module says what it gives.** A data, domain or feature module has one Koin module in one file. `:app` puts them in one list. A ViewModel, a use case and a repository name no injection library at all.
- **A class stays as it is.** Only its annotations go. A class with a second constructor for tests keeps both, and its Koin module calls the short one.
- **Each part lives as long as Hilt kept it.** `@Singleton` becomes `single`, everything else becomes `factory`. The table under "Data and API" names each one.
- **Three tests stand in for the compiler.** Hilt found a missing part at compile time. Koin finds it at run time. So one test reads every constructor, one test builds the real parts in the started app, and one test builds the worker. None of the three notices a ViewModel that has no definition, or a Koin module that is missing from the list, because no other part asks for a ViewModel. The test report found that, and an architecture rule holds both since fix round 2 (T-22, T-23).

## Architecture

```mermaid
flowchart TD
    subgraph app [":app"]
        Application["MotifApplication (changed): starts Koin, gives WorkManager the worker factory of Koin"]
        Activity["MainActivity (changed): MainViewModel from Koin"]
        Modules["MotifModules.kt (new): appModule and the list motifModules"]
    end
    subgraph features ["feature impl modules"]
        FeatureModule["XxxFeatureModule.kt (new): viewModelOf for each ViewModel"]
        Entry["XxxEntry.kt (changed): koinViewModel, with the nav key as a parameter"]
        ViewModel["XxxViewModel (changed): plain constructor"]
    end
    subgraph domain ["domain modules"]
        DomainModule["XxxDomainModule.kt (new): use cases, ModelSession"]
        UseCase["Use cases (changed): no javax.inject"]
    end
    subgraph data ["data modules"]
        DataModule["XxxDataModule.kt (changed): a Koin module in place of the Hilt module"]
        Worker["ModelDownloadWorker (changed): plain constructor"]
    end
    Database["core/database DatabaseModule.kt (changed): a Koin module"]
    Rules["architecture-tests (changed): InjectionRulesTest (new), VisibilityRulesTest"]
    Build["build-logic (changed): motif.hilt deleted"]

    Application --> Modules
    Modules --> FeatureModule
    Modules --> DomainModule
    Modules --> DataModule
    DataModule --> Database
    Entry --> ViewModel
    FeatureModule --> ViewModel
    DomainModule --> UseCase
    DataModule --> Worker
```

## Main flow

```mermaid
sequenceDiagram
    participant Android
    participant Application as MotifApplication
    participant Koin
    participant Activity as MainActivity
    participant Entry as an entry builder
    participant WorkManager

    Android->>Application: onCreate
    Application->>Koin: startKoin with motifModules, no second definition allowed
    Note over Koin: nothing is built yet
    Android->>Activity: onCreate
    Activity->>Koin: MainViewModel
    Koin-->>Activity: built with its repositories and the gate, ModelSession only as Lazy (1f)
    Activity->>Entry: the first screen
    Entry->>Koin: koinViewModel, with the nav key when the screen has one
    Koin-->>Entry: a ViewModel in the store of this entry
    Activity->>WorkManager: resumeDownloads, when the first screen is known, on a background thread (1f)
    WorkManager->>Application: workManagerConfiguration, at its first use
    Application-->>WorkManager: the worker factory of Koin
    WorkManager->>Koin: ModelDownloadWorker
    Koin-->>WorkManager: the worker with its seven parts

    alt a part has no definition
        Koin-->>Entry: an exception at run time
        Note over Koin: MotifGraphTest, MotifApplicationTest and DefinitionRulesTest fail before that, in ./gradlew check
    end
```

## Data and API

The library is Koin 4.2.2, with one version in `gradle/libs.versions.toml`:

| Artifact | Used by |
|---|---|
| `koin-core` | The two domain modules with use cases |
| `koin-android` | `:app`, the three data modules, `:core:database` |
| `koin-compose-viewmodel` | The feature `impl` modules, through `motif.feature.impl` |
| `koin-androidx-workmanager` | `:data:generation`, `:app` |
| `koin-android-test` | Tests of `:app` |

Every module file has one public property with its type written out, for example `val designDataModule: Module = module { ... }`.

| File | Definition | Kind |
|---|---|---|
| `core/database/.../DatabaseModule.kt`, `databaseModule` | `DatabasePassphrase`, `EncryptedDatabaseGate` as `DatabaseGate`, `MotifDatabase` | `single` |
| | `DesignDao`, `CollectionDao`, `KeystorePassphraseCipher` as `PassphraseCipher`, `CipherFileCheck` as `DatabaseFileCheck` | `factory` |
| `data/design/.../DesignDataModule.kt`, `designDataModule`, which includes `databaseModule` | `RoomDesignRepository` as `DesignRepository`, `RoomCollectionRepository` as `CollectionRepository`, `EncryptedDesignStorage` as `DesignStorage`, `AssetTemplateRepository` as `TemplateRepository` | `single` |
| `data/generation/.../GenerationDataModule.kt`, `generationDataModule` | `LiteRtModelEngine` as `ModelEngine`, `HuggingFaceModelRepository` as `ModelRepository`, `RunHistoryStore`, `ModelChoiceStore`, `DownloadFailures` | `single` |
| | `FileBenchmarkRepository` as `BenchmarkRepository`, `PhoneMemory`, `ModelFiles`, `ModelCatalog`, `DownloadSpace`, `ModelTransfer`, `DownloadJobs`, `DownloadNotification`, `WorkManager` | `factory` |
| | `ModelDownloadWorker` | `workerOf` |
| `data/settings/.../SettingsDataModule.kt`, `settingsDataModule` | `DataStore<Preferences>`, `DataStoreAppearanceRepository` as `AppearanceRepository` | `single` |
| `domain/design/.../DesignDomainModule.kt`, `designDomainModule` | `ShuffleDesign`, `CreateCollection`, `RenameCollection` | `factory` |
| `domain/generation/.../GenerationDomainModule.kt`, `generationDomainModule` | `ModelSession` | `single` |
| | `DeleteModel`, `DownloadModel`, `GenerateRecipe`, `GenerateRecipeBatch`, `RunModelBenchmark`, `IsModelChoicePending`, `PickModel` | `factory` |
| `feature/feed/impl/.../FeedFeatureModule.kt`, `feedFeatureModule` | `FeedViewModel` | `viewModelOf` |
| `feature/detail/impl/.../DetailFeatureModule.kt`, `detailFeatureModule` | `DetailViewModel` | `viewModelOf` |
| `feature/library/impl/.../LibraryFeatureModule.kt`, `libraryFeatureModule` | `LibraryViewModel`, `CollectionListViewModel`, `CollectionViewModel`, `AddToCollectionViewModel` | `viewModelOf` |
| `feature/settings/impl/.../SettingsFeatureModule.kt`, `settingsFeatureModule` | `AppearanceViewModel`, `AiModelsViewModel`, `ChooseModelViewModel` | `viewModelOf` |
| `feature/benchmark/impl/.../BenchmarkFeatureModule.kt`, `benchmarkFeatureModule` | `BenchmarkViewModel` | `viewModelOf` |
| `app/.../MotifModules.kt`, `appModule` and `motifModules` | `MainViewModel`. The list holds `appModule` and the ten modules above that `:app` can name. `databaseModule` comes in through `designDataModule`, because only a data module may depend on `:core:database` | `viewModel` with a lambda since 1f, because `viewModelOf` gives no `Lazy` |

How a definition is written:

```kotlin
val designDomainModule: Module = module {
    factoryOf(::ShuffleDesign)
}

val designDataModule: Module = module {
    includes(databaseModule)
    single { RoomDesignRepository(get(), get()) } bind DesignRepository::class
}
```

How a screen gets its ViewModel:

```kotlin
val viewModel = koinViewModel<FeedViewModel>()
val viewModel = koinViewModel<DetailViewModel> { parametersOf(key) }
```

How the app starts:

```kotlin
startKoin {
    allowOverride(false)
    androidContext(this@MotifApplication)
    modules(motifModules)
}
```

## Behavior

- **Class first, interface second.** A definition is written with the class as its type and the interface bound to it (`single { Impl(get()) } bind Iface::class`), never `single<Iface> { }`. The graph check reads the constructor of the type of a definition, and an interface has none.
- **One constructor: `singleOf`, `factoryOf`, `viewModelOf`, `workerOf`. Two constructors: a lambda that calls the short one.** A constructor reference of a class with two constructors does not compile.
- **A nav key is a parameter.** The three ViewModels with a nav key take it as a plain constructor parameter. Koin fills a parameter by its type, and each nav key type exists once.
- **A second definition of one type in another module file stops the start** (`allowOverride(false)`). Without it the later definition wins without a message. Koin does not notice a second definition inside one module file, and none that is loaded after the start: there the later one still wins without a message (security report, note 1). No type is defined twice today, and nothing loads a module after the start.
- **Koin gets no logger.** Nothing about the graph goes to logcat.
- **WorkManager still starts at its first use.** Since 1f that is `resumeDownloads()`, after the first screen is known, and no longer the building of `MainViewModel`. `MotifApplication` stays a `Configuration.Provider`. The manifest already removes the initializer of WorkManager, and this does not change.
- **Koin stops in `onTerminate`.** Android never calls it on a device. Robolectric calls it after each test, and a second `startKoin` in one process throws.
- **Where Koin may be named:** files with the name `*Module.kt` or `*Modules.kt`, entry files (`*Entry.kt`), `MotifApplication.kt`, `MainActivity.kt` and tests. An architecture rule holds this.
- **Hilt and Koin are both in the build for two pull requests.** After 1b the Koin modules exist and nothing uses them. After 1c the app runs on Koin, and the Hilt modules of the data modules are still compiled and not used. After 1d no Hilt is left.
- **What the rule about Hilt reads:** Kotlin files, Gradle files, the version catalog, the keep rules and the manifests. A document may name Hilt where it tells what the project had before.

## Steps

One Opus 5.6 builder per pull request, in one worktree (`.claude/worktrees/m5-part-1`), one at a time. Each pull request is based on the branch below it, and only 1a targets `main`. `...` stands for `src/main/kotlin/dev/taiphuong/motif/<module path>`, and `test/...` for the same path under `src/test/kotlin`. `evidence/` stands for `docs/features/milestone-5-ios-app/evidence/part-1/`.

Rules for every builder and tester of this part:

- Read `.claude/rules/clean-code.md`, `.claude/rules/conventions.md` and `.claude/rules/preferences.md` first. No comments in code.
- A class changes only where this plan says. No other cleanup.
- Split a pull request that grows past about 600 changed lines of code, and say so in the report.
- One Gradle command at a time in the worktree. To run a test again: `./gradlew :module:testDebugUnitTest --rerun`, and `./gradlew :module:test --rerun` in a pure Kotlin module.
- Temporary files go into `build/<role>-tmp/` of the worktree. Nothing is written or deleted outside the worktree, and never in the temp folder of the system. No large test files.
- A builder commits in the worktree and does not push. The planner reads the diff, runs the tests again, pushes the branch and opens the pull request.
- The planner runs every step on a device. Every `adb` and `maestro` call names its device. On the `Pixel_10_Pro_XL` emulator, which holds the model file: no uninstall, no cleared data, no build with the fake key. No serial of a real device goes into a tracked file.
- No attribution line in a commit or a pull request.
- A step that does not work as written: stop and report, with the output. Do not switch a test or a rule off.

### Pull request 1a: `milestone-5/1a-docs`

- [x] 1. The documents of the milestone as the first commit.
      Files: `docs/features/milestone-5-ios-app/requirements.md`, `parts.md`, `plan-part-1.md`
- [x] 2. The new Milestone 5 in the brief: its row in the milestone table and its line in the progress list. The old Milestones 5 to 11 become 6 to 12 in every line of `docs/motif.md` and `docs/project-overview.md`, starting with the highest number. One line says that reports written before 27 December 2026 use the old numbers. The files under `docs/features/` of earlier milestones stay as they are.
      Files: `docs/motif.md`, `docs/project-overview.md`
      Check: `grep -nE "Milestones? ([5-9]|1[0-2])\b" docs/motif.md docs/project-overview.md`, and every line of the result is read once. Then `./gradlew check`.

### Pull request 1b: `milestone-5/1b-koin-modules`

- [x] 3. Koin in the version catalog, and the proof that it builds with the versions of the project. The libraries that the release build holds are listed before and after.
      Files: `gradle/libs.versions.toml`, `app/build.gradle.kts`, `evidence/dependencies.md`
      Check: `./gradlew :app:assembleDebug`. `./gradlew :app:dependencies --configuration releaseRuntimeClasspath` before and after, with the new libraries named in the evidence file.
- [x] 4. The Koin module of the database, beside the Hilt module in the same file.
      Files: `core/database/.../DatabaseModule.kt` (change), `core/database/build.gradle.kts`
      Check: `./gradlew :core:database:testDebugUnitTest`
- [x] 5. The Koin modules of the three data modules, each beside its Hilt module in the same file, with the kinds of the table.
      Files: `data/design/.../DesignDataModule.kt`, `data/generation/.../GenerationDataModule.kt`, `data/settings/.../SettingsDataModule.kt` (change), their three `build.gradle.kts`
      Check: `./gradlew :data:design:testDebugUnitTest :data:generation:testDebugUnitTest :data:settings:testDebugUnitTest`
- [x] 6. The worker is built by the worker factory of Koin, and the five parts that Hilt kept as one instance are one instance. Tests T-4 and T-5.
      Files: `data/generation/test/.../GenerationDataModuleTest.kt` (new)
      Check: `./gradlew :data:generation:testDebugUnitTest --rerun`
- [x] 7. The Koin modules of the two domain modules, one package above `usecase`.
      Files: `domain/design/.../DesignDomainModule.kt`, `domain/generation/.../GenerationDomainModule.kt` (new), their two `build.gradle.kts`
      Check: `./gradlew :domain:design:test :domain:generation:test`
- [x] 8. The Koin modules of the five feature modules. `motif.feature.impl` adds `koin-compose-viewmodel`.
      Files: the five `XxxFeatureModule.kt` of the table (new), `build-logic/convention/src/main/kotlin/motif.feature.impl.gradle.kts`
      Check: `./gradlew assembleDebug`
- [x] 9. `appModule` and the list `motifModules`.
      Files: `app/.../MotifModules.kt` (new)
      Check: `./gradlew :app:assembleDebug`
- [x] 10. The graph check (AC-8). It reads every constructor of the list. A second test gives it a class whose part has no definition, and it must throw. The extra types of the check are in three lists, each a constant with a name that says what it holds: the nav keys, the types that only test constructors take, and the function type, for a function that a definition or a test writes in place, such as the one that gives the folder of the database. `DataStore` is not among them, and no type is named as text. Tests T-1 and T-2.
      Files: `app/test/.../MotifGraphTest.kt` (new), `app/build.gradle.kts`
      Check: `./gradlew :app:testDebugUnitTest --rerun`
- [x] 11. The rules. An `impl` or data module may have one more public declaration: a property of the type `Module`. Koin is named only in the files of "Behavior". Tests T-10 and T-11.
      Files: `architecture-tests/.../VisibilityRulesTest.kt` (change), `architecture-tests/.../InjectionRulesTest.kt` (new), `ModelRulesTest.kt` only when its list of files needs the new module file
      Check: `./gradlew :architecture-tests:test --rerun`
- [x] 12. The lines of `.claude/rules/conventions.md` that this pull request makes untrue: "Entry builder" and a new line "Koin module".
      Files: `.claude/rules/conventions.md`
- [x] 12a. `androidx.graphics:graphics-shapes` is held at 1.0.1 in every module that draws, with its version in the catalog. `MotifGraphTest` names no type as text: the cipher of the passphrase and the file check get their own definitions in `databaseModule`.
      Files: `gradle/libs.versions.toml`, the convention plugin for Compose in `build-logic/convention/src/main/kotlin/`, `core/database/.../DatabaseModule.kt`, `app/test/.../MotifGraphTest.kt`, `evidence/dependencies.md`
      Check: `./gradlew :app:dependencyInsight --dependency graphics-shapes --configuration releaseRuntimeClasspath` names 1.0.1. `./gradlew :app:testDebugUnitTest --rerun`
- [x] 13. `./gradlew spotlessApply`, a look at what it changed, then `./gradlew check`. Then `./gradlew verifyRoborazziDebug` in its own call: no picture differs.

### Pull request 1c: `milestone-5/1c-switch-to-koin`

- [x] 14. The app starts Koin and gives WorkManager the worker factory of Koin. `MainActivity` takes `MainViewModel` from Koin. `:app` loses `motif.hilt` and `hilt-work`.
      Files: `app/.../MotifApplication.kt`, `MainActivity.kt`, `MainViewModel.kt` (change), `app/build.gradle.kts`
      Check: `./gradlew :app:testDebugUnitTest --rerun`. `MainActivityTest` passes (T-7).
- [x] 15. The entry files that get a ViewModel call `koinViewModel`. The ten ViewModels of the features lose their Hilt annotations and the three `Factory` interfaces. `motif.feature.impl` loses `motif.hilt` and `hilt-lifecycle-viewmodel-compose`.
      Files: `FeedEntry.kt`, `DetailEntry.kt`, `LibraryEntry.kt`, `CollectionListEntry.kt`, `CollectionEntry.kt`, `AddToCollectionEntry.kt`, `BenchmarkEntry.kt`, `AppearanceEntry.kt`, `AiModelsEntry.kt`, `ChooseModelEntry.kt`, the ten `XxxViewModel.kt`, `motif.feature.impl.gradle.kts`
      Check: `./gradlew testDebugUnitTest`
- [x] 16. `ModelDownloadWorker` gets a plain constructor. `:data:generation` loses `hilt-work` and its compiler.
      Files: `data/generation/.../ModelDownloadWorker.kt`, `data/generation/build.gradle.kts`
      Check: `./gradlew :data:generation:testDebugUnitTest --rerun`
- [x] 17. The started app builds every repository, the stores behind them, `ModelSession` and every use case, and the parts that Hilt kept as one instance are one instance. WorkManager gets the worker factory of Koin. Tests T-3 and T-6.
      Files: `app/test/.../MotifApplicationTest.kt` (new)
      Check: `./gradlew :app:testDebugUnitTest --rerun`
- [x] 18. The lines of `.claude/rules/conventions.md` that this pull request makes untrue: "ViewModel", "Nav key arguments" and "Shell".
      Files: `.claude/rules/conventions.md`
- [x] 19. `./gradlew spotlessApply`, a look at what it changed, then `./gradlew check`. Then `./gradlew verifyRoborazziDebug` in its own call: no picture differs.
- [x] 20. By the planner: the debug build goes over the build on the `Pixel_10_Pro_XL` emulator, and `smoke.yaml` runs once. Test T-13.
      Files: `evidence/flows/`

### Pull request 1d: `milestone-5/1d-hilt-goes`

- [x] 21. The four Hilt modules go, and their files keep the Koin modules. The classes of the data modules and of `:core:database` lose `@Inject`, `@Singleton` and `@ApplicationContext`. The four build files lose `motif.hilt`. `:core:database` applies KSP itself, for Room.
      Files: the four module files, the data classes with an annotation, `core/database/build.gradle.kts`, `data/*/build.gradle.kts`
      Check: `./gradlew :core:database:testDebugUnitTest :data:design:testDebugUnitTest :data:generation:testDebugUnitTest :data:settings:testDebugUnitTest`
- [x] 22. The eleven domain files lose `javax.inject`. A use case is a plain class.
      Files: the three use cases of `domain/design`, the seven of `domain/generation`, `ModelSession.kt`, their two `build.gradle.kts`
      Check: `./gradlew :domain:design:test :domain:generation:test`
- [x] 23. The build logic loses Hilt: the plugin `motif.hilt`, the service that lets one KSP task run at a time, the Hilt plugin of the build logic, and the entries of Hilt, `hilt-work` and `javax.inject` in the catalog. The note at the Kotlin version says that part 2 decides about Kotlin 2.5.0.
      Files: `build-logic/convention/src/main/kotlin/motif.hilt.gradle.kts` (delete), `MotifBuild.kt`, `build-logic/convention/build.gradle.kts`, `gradle/libs.versions.toml`
      Check: `./gradlew assembleDebug`
- [x] 24. The rule of AC-7: no Kotlin file, Gradle file, catalog, keep rule or manifest names Hilt, Dagger or `javax.inject`. Test T-9.
      Files: `architecture-tests/.../InjectionRulesTest.kt` (change), `architecture-tests/build.gradle.kts`
      Check: `./gradlew :architecture-tests:test --rerun`
- [x] 25. The lines of `.claude/rules/conventions.md` that this pull request makes untrue: the list of convention plugins, "Repository", "Use case" and "Dependency injection".
      Files: `.claude/rules/conventions.md`
- [x] 26. `./gradlew spotlessApply`, a look at what it changed, then `./gradlew check`. Then `./gradlew verifyRoborazziDebug` in its own call: no picture differs.

### Pull request 1e: `milestone-5/1e-part-1-reports`

- [x] 27. The docs say what was built: the decision "Dependency injection" and the line about Kotlin 2.5.0 in `docs/motif.md`; the tech table, the row of `:app`, the walk through Feed and the known gaps about Hilt and KSP in `docs/project-overview.md`.
      Files: those two files
- [x] 28. The release build, measured once, against the build of `main`: the size of the APK (77,238,791 bytes before), the components and permissions of the merged manifest, and the name of `ModelDownloadWorker` in `mapping.txt`, which must stay `dev.taiphuong.motif.data.generation.ModelDownloadWorker`. Tests T-18 and T-19.
      Files: `evidence/release-build.md`
- [x] 29. By the planner, on the `Motif_No_Model` emulator with the release build: `smoke.yaml` (T-14). Then one download is started, its progress shows, and the data of the app is cleared (T-15).
      Files: `evidence/device-runs.md`
- [x] 30. By the planner: all thirteen flows, each once, on the emulators that `conventions.md` names for them. Test T-16.
      Files: `evidence/flows/`
- [x] 31. By the planner, with your OK: six cold starts of the release build on the vivo, as after Milestone 4 (`TotalTime` of `am start -W`). The build is signed with the debug key of the Mac and goes over the debug build. Test T-17.
      Files: `evidence/start-times.md`
- [x] 32. Every check again from scratch on the last commit, with its output in `evidence/end-of-part/`: `./gradlew check --rerun-tasks` with its result files, `./gradlew verifyRoborazziDebug`, `./gradlew assembleRelease`, the Python tests, and the search of T-20. Test T-12.
- [x] 33. The security report, then the test report, each by a new Opus 5.6 agent. The tester reads the finished security report.
      Files: `security-report-part-1.md`, `test-report-part-1.md`
- [x] 33a. Fix round 1, after the security report (no must-fix, notes 1 to 5): a test in `:core:database` holds that the passphrase, the gate and the database are one instance each (T-21). `docs/project-overview.md` gets the number of libraries that were asked at osv.dev (245), the log line of SQLCipher with the path of the database, and the limit of `allowOverride(false)`. This plan is corrected. Then every check runs from scratch again, and the security tester reads the change.
      Files: `core/database/src/test/.../DatabaseModuleTest.kt` (new), `docs/project-overview.md`, this plan
- [x] 33b. Fix round 2, after the test report (AC-8 for Android has a gap: a ViewModel without a definition fails no test). Two architecture rules: every ViewModel is named in a Koin module file of its own module (T-22), and every Koin module is in the list of `MotifModules.kt` or is included by another module file (T-23). `docs/project-overview.md` says which check finds which missing definition. Then every check runs from scratch again, and the tester reads the change.
      Files: `architecture-tests/src/test/.../DefinitionRulesTest.kt` (new), `docs/project-overview.md`, this plan

### Pull request 1f: `milestone-5/1f-parts-at-first-use`

Asked for by the developer on 27 December 2026: "make all of the DI lazily loaded, so that the app won't load every dependency upon opening."

What is true before it: no definition is built when Koin starts. Each one is built at its first use, and a ViewModel is built with its screen. But `MainViewModel` is built at every opening, and it asks for `ModelSession` and, through `IsModelChoicePending`, for `ModelRepository`. That one asks for `DownloadJobs`, and `DownloadJobs` for WorkManager. So WorkManager starts on the main thread at every opening, with its own database, before the first screen shows (the log of T-15 has it, before any tap). Hilt did the same.

- [x] 35. WorkManager starts at its first use. `DownloadJobs` takes `Lazy<WorkManager>`, and `generationDataModule` gives it with `inject()`. `ModelRepository` gets `resumeDownloads()`, which starts WorkManager on a background thread. Tests T-25 and T-26.
      Files: `DownloadJobs.kt`, `HuggingFaceModelRepository.kt`, `GenerationDataModule.kt`, `ModelRepository.kt`, `FakeModelRepository.kt`, their tests
- [x] 36. `MainViewModel` takes `Lazy<ModelSession>`, and asks for it only when the app goes to the background. After the first screen is known it calls `resumeDownloads()`, so WorkManager still starts at every opening, and with it the plan for a download that a force stop cut off (part 4 of Milestone 3 relies on that). Test T-24.
      Files: `MainViewModel.kt`, `MotifModules.kt`, `MainViewModelTest.kt`
- [x] 37. An architecture rule: no definition is built when Koin starts (`createdAtStart`, `createEagerInstances`). Test T-27.
      Files: `DefinitionRulesTest.kt`
- [x] 38. `conventions.md` (the line "Dependency injection") and `docs/project-overview.md` say what is built at the opening, and when a part is taken as `Lazy`.
- [x] 39. By the planner: the flows again on the new release build, the download that goes on after a force stop (T-28), and the start time of the build before and after, measured in turns (T-29).
- [x] 39a. Not planned: `MainActivityTest` no longer opens the real database. Its exception reached the next test in one full run.
      Files: `MainActivityTest.kt`, `MainViewModelTest.kt`, `SilentDesignStorage.kt` (new, from a class inside `MainViewModelTest`)
- [x] 39b. After the test report on 1f (Problem 2: no test holds the lazy wiring): a test opens the real wiring of the app and fails when Koin builds `ModelSession` or WorkManager with `MainViewModel` (T-30).
      Files: `MotifApplicationTest.kt`
- [x] 40. Every check from scratch on the last commit. The security tester and the tester read fix round 2 and this pull request.
- [x] 41. The ticks of this plan and the status of part 1 in `parts.md`.

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-8 | unit | Given the list `motifModules`, when the graph check reads every constructor, then each parameter has a definition, is a nav key or belongs to a test constructor | `app/test/.../MotifGraphTest.kt` |
| T-2 | AC-8 | unit | Given a module with a class whose part has no definition, when the same check runs, then it throws | `app/test/.../MotifGraphTest.kt` |
| T-3 | AC-8 | unit, Robolectric | Given the started app, when each repository, `DesignStorage`, `ModelSession` and each use case is asked for, then it is built. Asked twice, a part that Hilt kept as one instance is the same instance. The start itself shows that no type has two definitions | `app/test/.../MotifApplicationTest.kt` |
| T-4 | Android stays whole | unit, Robolectric | Given Koin with `generationDataModule`, when the worker factory of Koin is asked for `ModelDownloadWorker`, then it builds one | `data/generation/test/.../GenerationDataModuleTest.kt` |
| T-5 | Android stays whole | unit, Robolectric | Given the same Koin, when `ModelEngine`, `ModelRepository`, `RunHistoryStore`, `ModelChoiceStore` and `DownloadFailures` are asked for twice, then each is the same instance | `data/generation/test/.../GenerationDataModuleTest.kt` |
| T-6 | Android stays whole | unit, Robolectric | Given the started app, when WorkManager reads its configuration, then the worker factory is the one of Koin | `app/test/.../MotifApplicationTest.kt` |
| T-7 | Android stays whole | unit, Robolectric | Given a start intent with an object of another app, when `MainActivity` is created with Koin, then the object is never read, and the intent of the activity has no extra left | `app/test/.../MainActivityTest.kt` |
| T-9 | AC-7 | architecture | Given the whole project, when the rule runs, then no Kotlin file, Gradle file, catalog, keep rule or manifest names Hilt, Dagger or `javax.inject` | `architecture-tests/.../InjectionRulesTest.kt` |
| T-10 | Rule of this plan | architecture | Given the production code, when the rule runs, then only module files, entry files, `MotifApplication.kt` and `MainActivity.kt` import Koin | `architecture-tests/.../InjectionRulesTest.kt` |
| T-11 | Rule of this plan | architecture | Given an `impl` or data module, when the rule runs, then its public declarations are entry builders and properties of the type `Module` only | `architecture-tests/.../VisibilityRulesTest.kt` |
| T-12 | AC-1, early | all | Given the last commit, when `./gradlew check --rerun-tasks` and `./gradlew verifyRoborazziDebug` run, then all pass and the 253 pictures match their baselines | `evidence/end-of-part/` |
| T-13 | Android stays whole | e2e | Given the debug build after the switch, installed over the build of Milestone 4 on the `Pixel_10_Pro_XL` emulator, when `smoke.yaml` runs, then it passes | `.maestro/smoke.yaml` |
| T-14 | AC-2, early | e2e | Given the release build with R8 on the `Motif_No_Model` emulator, when `smoke.yaml` runs, then it passes | `.maestro/smoke.yaml` |
| T-15 | Android stays whole | manual, one emulator run | Given the release build on the `Motif_No_Model` emulator, when "Download" of the smallest model is tapped, then its progress shows, so the worker of Koin runs | `evidence/device-runs.md` |
| T-16 | AC-2, early | e2e | Given the last commit, when the thirteen flows run, then all pass | `.maestro/` |
| T-17 | AC-5, first number | manual, the vivo | Given the release build on the vivo, when the app starts cold six times, then the median is written down (258 ms after Milestone 4, the limit is 300 ms) | `evidence/start-times.md` |
| T-18 | AC-6, first number | manual | Given the release build, when its APK and its merged manifest are compared with those of `main`, then the size is written down, and no component or permission is new | `evidence/release-build.md` |
| T-19 | Android stays whole | manual | Given `mapping.txt` of the release build, when the line of `ModelDownloadWorker` is read, then the name is not changed, so a download that waits from the old build finds its worker | `evidence/release-build.md` |
| T-20 | AC-7 | manual | Given the last commit, when `git grep -niE "hilt|dagger|javax\.inject"` runs outside `docs/`, then it finds only `InjectionRulesTest.kt`, the rule of T-9, which has to name the words it looks for | `evidence/end-of-part/` |
| T-21 | Android stays whole | unit, Robolectric | Given Koin with `databaseModule`, when `DatabasePassphrase`, `DatabaseGate` and `MotifDatabase` are asked for twice, then each is the same instance. With `factory` in place of `single` the test fails | `core/database/test/.../DatabaseModuleTest.kt` |
| T-22 | AC-8 | architecture | Given the code, when the rule runs, then every class that is a ViewModel is named in a Koin module file of its own module. With the definition of one ViewModel taken away, the rule fails and names the class | `architecture-tests/test/.../DefinitionRulesTest.kt` |
| T-23 | AC-8 | architecture | Given the code, when the rule runs, then every Koin module is named in `MotifModules.kt` or in the `includes` of another module file. With one module taken out of the list, the rule fails and names it | `architecture-tests/test/.../DefinitionRulesTest.kt` |
| T-24 | Lazy parts | unit | Given `MainViewModel`, when the app opens, then its `ModelSession` is not built, and `resumeDownloads()` is called once, after the first screen is known. When the app goes to the background, then the session is asked for and closes the model | `app/test/.../MainViewModelTest.kt` |
| T-25 | Lazy parts | unit, Robolectric | Given the model repository, when it is built and asked whether the model choice is answered, then WorkManager is not asked for | `data/generation/test/.../HuggingFaceModelRepositoryTest.kt` |
| T-26 | Android stays whole | unit, Robolectric | Given the same repository, when `resumeDownloads()` is called, then WorkManager is asked for, on a background thread | `data/generation/test/.../HuggingFaceModelRepositoryDownloadTest.kt` |
| T-27 | Lazy parts | architecture | Given the code, when the rule runs, then no Koin definition is built at the start of Koin. A made-up module with `createdAtStart` is found | `architecture-tests/test/.../DefinitionRulesTest.kt` |
| T-28 | Android stays whole, AC-50 of Milestone 3 | manual, emulator | Given a download that `am force-stop` cut off, when the app is opened and nothing is tapped, then the job of the download is there again | `evidence/lazy-parts.md` |
| T-29 | AC-5 | manual, emulator, and the vivo with the developer's OK | Given the release build before and after this pull request, when both start cold in turns, then both medians are written down | `evidence/lazy-parts.md` |
| T-30 | Lazy parts | unit, Robolectric | Given the started app, when Koin builds `MainViewModel` and the storage has not answered yet, then `ModelSession` and WorkManager are not built. With `lazyOf(get())` in place of `inject()` for either of them, the test fails | `app/test/.../MotifApplicationTest.kt` |

No frame times are measured. This part draws nothing in another way.

## Points of earlier reports

| Point | From | In this plan |
|---|---|---|
| Unsaved designs are deleted after 30 days | Security reports of Milestone 4, for the old Milestone 5 | Step 2. It moves with its milestone, now Milestone 6. Nothing is built here |
| A shuffled design keeps its template and its type together in the store | Security reports of Milestone 4, for the old Milestone 5 | Step 2, the same |
| A design that opens by itself starts no generation | Security reports of Milestone 4, for the old Milestone 6 | Step 2. Now Milestone 7, as `docs/project-overview.md` says |
| A typed request never goes into the saved state | Security reports of Milestone 4, for the old Milestone 6 | Step 2. Now Milestone 7 |
| The private signing key | Security reports of Milestone 4, for the old Milestone 11 | Step 2. Now Milestone 12 |
| An object in the start intent is never read | `security-report-part-4.md` of Milestone 3, held by `MainActivityTest` | Step 14 and T-7. Koin builds the ViewModel of the activity now |
| The database never logs | `DatabaseRulesTest` | "Behavior": Koin gets no logger. The rule runs in every `check` |

One earlier report has a point about injection itself: `security-report-part-3.md` of Milestone 3 asks for one download in the release build, so that the injection really builds the worker with R8. Step 29 and T-15 do that with Koin.

## Decisions to check

1. **A domain module lists its own use cases in a Koin module.** So `koin-core` is in the two domain modules, where `javax.inject` is today. The other way is one list of all use cases in `:app`. Then the iOS app of part 5 needs the same list a second time.
2. **An `impl` or data module gets a second public declaration,** its Koin module. Today the entry builder is the only one. `VisibilityRulesTest` and `conventions.md` get the new words.
3. **A ViewModel, a use case and a repository name no injection library.** Koin is named only in module files, entry files, `MotifApplication.kt` and `MainActivity.kt`, and a rule holds it.
4. **The graph check has three tests, not one.** The check of Koin (T-1) reads constructors and does not look into a lambda. So T-3 builds the real parts in the started app, and T-4 builds the worker. No test builds the ten ViewModels of the features through Koin, because `:app` can't name them. T-1 reads their constructors, and the flows open every screen.
5. **The check gets three lists of types it does not look for:** the three nav keys, the two types that only test constructors take, and the function type. A function is written in place: the clock of a test constructor, or the folder that `databaseModule` gives to the passphrase. T-3 builds the parts of that module for real, so a mistake there still fails a test.
6. **A second definition of one type in another module file stops the start of the app.** It is a crash at the first start of a wrong build, in place of a silent wrong part. Inside one module file Koin gives no such crash (security report, note 1).
7. **Classes with two constructors stay as they are.** Twelve classes have a constructor for tests. Their definitions are lambdas, which the check reads less well than a constructor reference.
8. **No Koin compiler plugin, and not the Navigation 3 artifact of Koin.** The plugin does not list Kotlin 2.4.21. The artifact is marked experimental, and the entry builders work without it.
9. **WorkManager stays lazy,** with `MotifApplication` as `Configuration.Provider`. The call `workManagerFactory()` of Koin would start WorkManager at every app start, which costs start time.
10. **`MotifApplication` stops Koin in `onTerminate`.** It is there for the Robolectric tests only. A device never calls it.
11. **Old reports keep the old milestone numbers.** Only `docs/motif.md` and `docs/project-overview.md` get the new ones, with one line that says so.
12. **Five pull requests,** and Hilt and Koin together in the build for two of them. `conventions.md` changes in the pull request that changes the code, so the rules are true after every merge.
13. **Only the decision "Dependency injection" changes in `docs/motif.md` in this part.** The other rows, such as "Platform", change in the part that builds them.
14. **No full download in this part.** T-15 starts one and clears the app. A full download of the smallest model would show more and needs your OK.
15. **AC-7 reads code, build files and manifests.** A document may still say that the project had Hilt.
16. **`androidx.graphics:graphics-shapes` is held at 1.0.1.** Koin asks for the Compose of JetBrains, which asks for 1.1.0, and 1.1.0 draws the edges of the round and flower shapes a little differently: 105 of the 253 pictures change, each by less than 1%. The Material and foundation libraries of Android were built with 1.0.1. The other way is to take 1.1.0 and record 105 new baselines, which AC-1 does not allow. Part 2 meets the same question, because Compose Multiplatform 1.13.0 asks for 1.1.0 too.

## Needs approval

- **A new library: Koin 4.2.2** (Apache 2.0), five artifacts from Maven Central. `koin-android` brings `androidx.appcompat` 1.7.1 and `fragment-ktx` 1.8.9 with it. The release build has no AppCompat today, and Fragment 1.5.4 through Hilt. Step 28 measures what that does to the APK.
- **Libraries that go:** Hilt 2.61, `hilt-lifecycle-viewmodel-compose`, `hilt-work` and its compiler, `javax.inject`.
- **Changes of the build:** the convention plugin `motif.hilt` is deleted, `motif.feature.impl` changes, and the rule for one KSP task at a time goes. KSP stays for Room.
- **Changes of `.claude/rules/conventions.md`** in 1b, 1c and 1d.
- **The vivo,** once, for step 31: the release build signed with the debug key of the Mac, installed over the debug build. No uninstall.
- **Two emulators,** started by the planner. On `Motif_No_Model`: the release build with the fake key, one started download of some megabytes from Hugging Face, and its data cleared. The `Pixel_10_Pro_XL` emulator only gets a debug build over its build.
- Nothing else. No change of the database, of a stored file, of an `api` module or of a screen.

## Risks

| Risk | What we do |
|---|---|
| Koin 4.2.2 was built with Kotlin 2.3.20, Compose 1.10.2 and Navigation 3 1.0.1, and nobody has shown it with our newer versions | Step 3 is the first step of the code, and it only adds the library and builds. If it fails: stop and report. Koin 4.3.0-Beta1 is the second try, with your OK |
| The check of Koin reads Kotlin by reflection, and its reflection library is older than our Kotlin | Step 10 shows it. T-2 proves that the check can fail. If the check can't read our classes: stop and report |
| The check complains about the test constructors more than expected | The lists of step 10 grow only by types of test constructors. If any other part would have to go on a list: stop and report |
| Robolectric does not call `onTerminate`, and the second test of `:app` finds Koin started | Step 14 shows it at once, because `:app` has seven Robolectric test classes. Stop and report |
| A `single` is written where Hilt had no scope, or the other way round | The table of "Data and API" is the contract. T-3 and T-5 hold the repositories, the storage, the session and the stores of the models. T-21 holds the passphrase, the gate and the database, which the security report found without a test (note 2). The planner reads every module file against the table |
| WorkManager does not find the worker and falls back without a message | T-4, T-6 and the device run T-15 |
| R8 breaks something that only the release build shows | T-14, T-15 and T-19. The guide of Koin says that no keep rule is needed |
| AppCompat makes the APK larger | Step 28. More than 1 MB: stop and report, before the reports are written |
| The start gets slower | T-17. Above 300 ms: stop and report |
| Hilt without `@HiltAndroidApp` does not build in 1c, while the data modules still have their Hilt modules | The builder of 1c moves step 21 into 1c and says so. The pull request then grows, and is split at the data modules if it passes 600 lines |
| A milestone number is changed twice, or a line is missed | Step 2 starts with the highest number, and every found line is read once |
| A flow fails on the emulator for a reason of the emulator | One retry, then stop and report |

## Changes to the plan

- **27 December 2026, after the last test report, with your OK.** T-29 ran on the vivo too, with the build of Milestone 4 in place of the one from just before 1f: medians of 344 ms (Milestone 4) and 353 ms (1f), 12 cold starts each, in turns. No difference was shown, and both are over the limit of AC-5. It took six installs, not four: in the first try 1f got an incremental install, because `apksigner` had written an `.idsig` file beside the APK, and its number was not valid. AC-5 stays open for part 8, with the phone at rest.
- **27 December 2026, while 1f was tested.** Three things. First, T-28 asked that the download "goes on from the saved bytes". It now asks for the job only, because that is what ran: Wi-Fi was off, so that no second download was loaded. Milestone 3 showed that the bytes go on (AC-50), and the worker did not change. Second, on Android 17 a receiver of WorkManager brings the job back before `resumeDownloads()` does, so T-28 does not show that the call is needed. T-26 and the log of a normal opening show that the call starts WorkManager. No older version of Android was tried (security report, note 7). Third, one of 1455 tests failed in the first full run, because `MainActivityTest` opened the real database. The same trial fails on the code before 1f too. Step 39a repairs the test.
- **27 December 2026, a request of the developer after the test report.** All dependencies are to be built at their first use, so that opening the app does not build them. New pull request 1f, steps 35 to 41, tests T-24 to T-29. Two ways were not taken. `lazyModule` of Koin loads only the list of definitions in the background. It builds no part later than today, and it is still experimental. `Lazy` around every constructor parameter would add words to every class and save nothing, because a part that a screen needs is built with that screen anyway. So `Lazy` is used only where the opening asks for a part that it does not need yet. Step 34 is now step 41, and the testers read fix round 2 together with 1f.
- **27 December 2026, after the test report.** The report says "Ready" for what part 1 completes (AC-7 passes, 20 of 20 test cases pass as written), and names two criteria that the part only shows early. First, AC-8 for Android has a gap: the tester took the definition of `CollectionViewModel` away, and every test still passed, because `MotifGraphTest` reads only what the definitions need, and nothing needs a ViewModel. Fix round 2 (step 33b) closes it with two architecture rules, T-22 and T-23. The second rule also closes the known limit that a feature module can be missing from `motifModules`. Second, AC-5: the limit of 300 ms was not met in the session of step 31, with either build. No fix is planned here, because nothing points to part 1. A later session has to measure the build of Milestone 4 and the new build in turns. That is a question for the developer.
- **27 December 2026, after the security report.** The report says "Ready", with no problem to fix and six notes. Fix round 1 (step 33a) takes five of them. Note 1: `allowOverride(false)` notices a second definition only in another module file, so "Behavior" and decision 6 are corrected. Note 2: no test held the single passphrase, gate and database, so T-21 is new. Note 3: the line that empties the start intent is still needed for the screens, so the note of 1c is corrected, and the finding is from Milestone 3, not 4. Notes 4 and 5 go into `docs/project-overview.md`. Two rows of "Points of earlier reports" are corrected: the design that opens by itself belongs to Milestone 7, and one earlier report does have a point about injection. Not taken: a rule that forbids `loadModules(` and `declare(`, which the report names as possible. It is listed for the developer. The test of T-21 needed Robolectric as a test library of `:core:database`, which the catalog already has, and a `robolectric.properties` file with SDK 37, as the other modules have.
- **27 December 2026, step 31.** The phone got three installs, not one, each with the developer's tap. The first try of the first install was refused, because the prompt of the phone was not confirmed in time. Both measurements of part 1 were over the limit of 300 ms (medians 352 ms and 337 ms), so the planner asked, and the developer chose to measure the release build of Milestone 4 in the same session: 349 ms, against 258 ms in the morning. So the phone was slower, not the build. The developer also chose which build goes back: the debug build of part 1. Nothing was uninstalled or cleared. The numbers are in `evidence/part-1/start-times.md`.
- **27 December 2026, steps 28 to 30.** Three notes, by the planner. First: the download of step 29 loaded about 200 MB, not "some megabytes". The emulator loaded the 0.3 GB file of Qwen3 0.6B fast, and about 20 seconds passed before the clear, which deleted all of it. Second: the build of `main` in step 28 is the release build that the final test of Milestone 4 saved (`ec03abb`), because `main` has only documents after it. The manifests are compared as they are inside the two APKs. Third: the builds of steps 28 to 31 are made at `6fb9a42`, the last commit that changes code. The commits after it change documents only, which step 32 shows.
- **27 December 2026, step 20.** The planner ran two flows more than step 20 names, once each: `smoke.yaml` and `collections.yaml` with the release build of 1c on the `Motif_No_Model` emulator. No test opens a screen through Koin, and `collections.yaml` opens the two screens with a nav key that `smoke.yaml` does not reach. Both passed, with R8.
- **27 December 2026, before 1b started.** The graph check of step 10 gets a third list of extra types: the types that a definition of `databaseModule` builds itself in its lambda. The check of Koin reads the constructor of `DatabasePassphrase` and `EncryptedDatabaseGate`, and both take a function and a helper that the module creates in place, as the Hilt module does today. Step 10, decision 5 and one risk say so. T-3 builds these parts for real.
- **27 December 2026, while 1b was built.** The four files that hold a Hilt module and a Koin module write the type of the Koin module with its full name, `org.koin.core.module.Module`, because Hilt's `Module` is already imported there. `VisibilityRulesTest` takes both names. Step 21 can shorten them. `MotifGraphTest` names no type as text since step 12a.
- **27 December 2026, after the report of 1b.** Three changes, by the planner. First: `graphics-shapes` is held at 1.0.1 (decision 16, step 12a), so the pictures stay as AC-1 asks. Gradle named the cause: `koin-compose` asks for `org.jetbrains.compose.foundation`, which resolves to 1.13.0 and asks for `graphics-shapes` 1.1.0, while `androidx.compose.foundation` 1.13.1 and `material3` 1.5.0 ask for 1.0.1. Second: every pull request with code ends with `./gradlew verifyRoborazziDebug` (steps 13, 19 and 26), because `./gradlew check` does not compare pictures. Third: the cipher of the passphrase and the file check get their own definitions in `databaseModule`, so the graph check needs no type named as text (step 12a, step 10, decision 5, the table of "Data and API").
- **27 December 2026, the pictures of 1b.** Before step 12a, `./gradlew verifyRoborazziDebug` found 105 of the 253 pictures changed, because Koin brought in `graphics-shapes` 1.1.0. With the strict version 1.0.1 in `motif.android.compose` all 253 match their baselines, and none was recorded again.
- **27 December 2026, while 1c was built.** Two small changes. First: `MainActivityTest` (T-7) asks for the ViewModel through Koin with `getViewModel`, because the default factory of the activity was Hilt's and can't build it any more. A second test now holds the line `intent.replaceExtras(Bundle.EMPTY)` of `MainActivity`, which came from a security finding of Milestone 3 (`security-report-part-4.md`). With Koin the first test passes without that line, because nothing reads the start intent when `MainViewModel` is built. The line is still needed: each screen gets the extras of the activity when `koinViewModel` builds its ViewModel (security report, note 3). Second: the line "Database" of `conventions.md` said that a data module gets a DAO from Hilt, so step 18 changed it too. Hilt without `@HiltAndroidApp` builds, so step 21 stays in 1d.
- **27 December 2026, while 1d was built.** Two small changes. First: the search of T-20 finds one file, `InjectionRulesTest.kt`, because the rule of T-9 has to name the words it looks for. Second: `architecture-tests/build.gradle.kts` lists the version catalog, the keep rules and the manifests as inputs of the rules (step 24). Without that, Gradle would not run the rule again after a change of one of these files.
