# Milestone 3, part 1: the list and the pick plan

Status: Approved

Approved by the developer on 24 December 2026.

Part 1 of `parts.md`, in six pull requests: 1a to 1f. It completes AC-1, AC-2, AC-3, AC-4, AC-5, AC-37 and AC-48, and builds the first half of AC-6, AC-7 and AC-36.

The builder follows `.claude/rules/preferences.md`, `conventions.md` and `clean-code.md`. That means: no comments, names that say what the code does, small functions, at most two levels of nesting, and `_state.update { }` in every ViewModel.

## Approach

- A new install has no model. No model file is in the APK, and the app picks nothing before a file is on the phone. The list holds names, addresses, sizes and checksums only (decisions 8 and 9 of `requirements.md`). The "Choose a model" screen that asks the user at the start is part 4.
- The list of models is a JSON file, `models.json`, in the assets of `:data:generation`, in the format of the Gallery's list (decisions 12 and 13). `ModelCatalog` reads it once, as `AssetTemplateRepository` reads the templates. Everything else asks the list, so no Kotlin code names a model, a file or a size.
- A model is ready when a file with its name and its exact size lies in `models/` of the app's external files folder. That is the whole rule in this part. Downloads and the SHA-256 check come in part 3.
- The pick is one stored id in its own Preferences DataStore file. The repository reads it once and keeps it in memory, so a read error can't freeze the pick, as it did with the settings file in Milestone 2.
- The engine stops looking for a file. It loads the path it is given, and the benchmark gets that path from the repository.
- The benchmark still loads the engine at the start of a run and closes it at the end. Loading at the first request and the 60 seconds are part 5.

Paths below use `K` for `src/main/kotlin/dev/taiphuong/motif` and `T` for `src/test/kotlin/dev/taiphuong/motif`. `D` is `domain/generation/K/domain/generation`, `DT` is `domain/generation/T/domain/generation`, `G` is `data/generation/K/data/generation`, `GT` is `data/generation/T/data/generation`, `B` is `feature/benchmark/impl/K/feature/benchmark/impl` and `BT` is `feature/benchmark/impl/T/feature/benchmark/impl`.

## Architecture

```mermaid
flowchart TD
    bench[":feature:benchmark:impl<br/>CHANGED: shows and picks the model"]
    design[":core:designsystem<br/>CHANGED: ChoiceButtons can be disabled"]
    domain[":domain:generation<br/>NEW: ModelInfo, ModelItem, ModelRepository, PickModel<br/>CHANGED: ModelEngine, RunModelBenchmark"]
    data[":data:generation<br/>NEW: ModelCatalog, ModelFiles, ModelChoiceStore, HuggingFaceModelRepository<br/>CHANGED: LiteRtModelEngine, BenchmarkJson"]
    testing[":core:testing<br/>NEW: FakeModelRepository, model fixtures<br/>CHANGED: FakeModelEngine"]
    rules[":architecture-tests<br/>NEW: ModelRulesTest"]
    list[("assets/models.json<br/>NEW: the list of models")]
    files[("models/ folder<br/>files pushed with adb")]
    store[("DataStore file 'models'<br/>one id")]

    bench --> domain
    bench --> design
    data --> domain
    data --> list
    data --> files
    data --> store
    testing --> domain
    rules -.reads.-> data
```

## Main flow

```mermaid
sequenceDiagram
    actor Dev as Developer
    participant Screen as Test screen
    participant VM as BenchmarkViewModel
    participant Pick as PickModel
    participant Repo as ModelRepository
    participant Run as RunModelBenchmark
    participant Engine as ModelEngine

    Dev->>Screen: opens the test screen
    VM->>Repo: models.first()
    Repo-->>VM: E2B ready and picked, E4B ready
    Screen-->>Dev: "Model: Gemma 4 E2B", picker with two buttons
    Dev->>Screen: taps Gemma 4 E4B
    VM->>Pick: invoke(E4B)
    Pick->>Repo: pick(E4B)
    Repo-->>Pick: Picked
    Pick->>Engine: close()
    VM->>Repo: models.first()
    Screen-->>Dev: "Model: Gemma 4 E4B"
    Dev->>Screen: taps Run
    VM->>Run: invoke(settings)
    Run->>Repo: pickedFile()
    alt a model is ready
        Repo-->>Run: ModelFile(E4B, path)
        Run->>Engine: load(path, settings)
        Run->>Engine: reply(...) ten times
        Run->>Engine: close()
    else no model is ready
        Repo-->>Run: null
        Run-->>VM: Failed(MODEL_MISSING)
        Screen-->>Dev: "Model file not found"
    end
```

## Data and API

`:domain:generation`, new:

```kotlin
@JvmInline value class ModelId(val value: String)

data class ModelInfo(
    val name: String,
    val description: String,
    val repository: String,
    val revision: String,
    val fileName: String,
    val sizeBytes: Long,
    val sha256: String,
    val memoryGb: Int,
    val isRecommended: Boolean = false,
    val isSlow: Boolean = false,
) {
    val id: ModelId get() = ModelId(name)
}

data class ModelFile(val info: ModelInfo, val path: String)

sealed interface ModelState {
    data object NotInstalled : ModelState
    data object Ready : ModelState
}

data class ModelItem(val info: ModelInfo, val state: ModelState, val isPicked: Boolean)

sealed interface ModelPickResult {
    data object Picked : ModelPickResult
    data object NotReady : ModelPickResult
    data object NotSaved : ModelPickResult
}

interface ModelRepository {
    val models: Flow<List<ModelItem>>
    suspend fun pick(id: ModelId): ModelPickResult
    suspend fun pickedFile(): ModelFile?
}

class PickModel @Inject constructor(models: ModelRepository, engine: ModelEngine) {
    suspend operator fun invoke(id: ModelId): ModelPickResult
}
```

`:domain:generation`, changed:

```kotlin
interface ModelEngine {
    suspend fun load(modelPath: String, settings: EngineSettings): EngineLoadResult
    suspend fun reply(prompt: String, seed: Int, jsonSchema: String? = null): EngineReply
    suspend fun close()
}

data class BenchmarkReport(val modelFile: ModelFile, ...)
```

`ModelEngine.modelFile()` and `ModelFileStatus` are deleted.

`:data:generation`, new and all `internal`:

```kotlin
fun parseModelCatalog(json: String): List<ModelInfo>
class ModelCatalog(readJson: () -> String) { val models: List<ModelInfo> }
class ModelFiles(folder: () -> File?) { fun readyFile(info: ModelInfo): File? }
class ModelChoiceStore(dataStore: DataStore<Preferences>) {
    suspend fun readPick(): ModelId?
    suspend fun savePick(id: ModelId?): Boolean
}
class HuggingFaceModelRepository(catalog: ModelCatalog, files: ModelFiles, choiceStore: ModelChoiceStore) : ModelRepository
```

Each has an `@Inject` constructor for the app and a plain one for tests, as `RunModelBenchmark` has today.

## Behavior

- **`ModelInfo` checks itself** in `init`: a name, a description and a file name that are not empty, a file name with no `/` or `\`, a size above 0, a SHA-256 of 64 lowercase hex characters, a memory above 0, and never recommended and slow at once.
- **`models.json`** has the format of the Gallery's list: `{"models": [...]}` with one object for each model. The keys of the Gallery are `name`, `description`, `modelId` (the repository), `commitHash` (the revision), `modelFile` (the file name), `sizeInBytes` and `minDeviceMemoryInGb`. Three keys are ours: `sha256`, and `recommended` and `slow`, which can be left out and are then false. A key that the app does not know is ignored, so an entry copied from the Gallery can keep its other keys. A missing key fails with the name of the key. The name of a model is its id, as in the Gallery. `ModelCatalog` reads the file at the first use and keeps the result. The repository asks for it off the main thread. A file that can't be read is a mistake in the app, not a state for the user: it fails at the first read, and the test of the real file finds it before a release.
- **The list:** Gemma 4 E2B first and recommended, then Gemma 4 E4B, with the values of the table in `docs/motif.md` section 11. The descriptions are "Fast, for most phones" and "Better designs, slower". `slow` is false for both until part 2. "Recommended" is a mark that a screen shows. No code picks or downloads a model because of it.
- **Ready:** the file exists, is a normal file, can be read, and its length is exactly `sizeBytes`. Every other case is not installed. When the external files folder is not there, no model is ready.
- **A new install:** no model is ready, so no model is picked, `pickedFile()` gives nothing, and Run on the test screen is off.
- **The app picks by itself** when the stored pick is missing, not in the list or not ready, and at least one model is ready. A model is only ready after the user downloaded it or pushed its file. It takes the first ready model in the order of the list and stores it. So the pick does not jump when a model earlier in the list becomes ready later.
- **`pick`:** a model that is not ready gives `NotReady` and changes nothing. A pick that can't be written gives `NotSaved` and changes nothing. A read error of the stored pick counts as no pick.
- **`models` is read again** at the start of each collection and after each pick. A file pushed with `adb` while the app is open shows the next time the test screen comes to the front, as today.
- **`PickModel`** stores the pick and then closes the engine. With `NotReady` or `NotSaved` the engine stays as it is.
- **The test screen** ignores a pick while a run is in progress, and a pick of the model that is picked already. A pick that could not be saved shows no message here, because the screen is a developer tool. "AI models" shows one in part 4.
- **The picker** shows only with two or more ready models. With one, the line with its name is enough.
- **No model is ready:** the test screen says "Model file not found" and one fixed line that tells the developer to push a file with `adb`. Run is off. The lines with the path and the command go away, because the command named the E2B file.
- **The result file** keeps its keys. `modelFile.name` is the file name and `modelFile.bytes` the size of the model that ran, so old and new runs can be compared.

## Steps

### Pull request 1a: `milestone-3/1a-model-list`

- [x] 1. The model types (AC-1)
      Files: `D/Model.kt` (new: `ModelId`, `ModelInfo`, `ModelFile`), `DT/ModelInfoTest.kt` (new)
      Check: `./gradlew :domain:generation:test`
- [x] 2. The list with both models (AC-1)
      Files: `data/generation/src/main/assets/models.json` (new), `G/ModelCatalog.kt` (new), `GT/ModelCatalogTest.kt` (new, reads the real file from `src/main/assets`, as `AssetFiles.kt` of `:data:design` does)
      Check: `./gradlew :data:generation:testDebugUnitTest`
- [x] 3. Which model file is ready (AC-48, AC-37)
      Files: `G/ModelFiles.kt` (new), `GT/ModelFilesTest.kt` (new, with `TemporaryFolder`)
      Check: `./gradlew :data:generation:testDebugUnitTest`, then `./gradlew spotlessApply` and `./gradlew check`

### Pull request 1b: `milestone-3/1b-pick-store`

- [x] 4. The contract of the repository
      Files: `D/ModelRepository.kt` (new: `ModelState`, `ModelItem`, `ModelPickResult`, `ModelRepository`)
      Check: `./gradlew :domain:generation:assemble`
- [x] 5. The fake and the fixtures for tests
      Files: `core/testing/K/core/testing/FakeModelRepository.kt` (new), `core/testing/K/core/testing/ModelFixtures.kt` (new: two `ModelInfo` values and a `ModelFile`)
      Check: `./gradlew :core:testing:assemble`
- [x] 6. The stored pick (AC-5)
      Files: `data/generation/build.gradle.kts` (change: `datastore-preferences`, and `kotlinx-coroutines-test` for tests), `G/ModelChoiceStore.kt` (new), `GT/ModelChoiceStoreTest.kt` (new, built like `DataStoreAppearanceRepositoryTest`)
      Check: `./gradlew :data:generation:testDebugUnitTest`, then `./gradlew spotlessApply` and `./gradlew check`

### Pull request 1c: `milestone-3/1c-model-repository`

- [x] 7. The repository (AC-3, AC-4, AC-5, first half of AC-6)
      Files: `G/HuggingFaceModelRepository.kt` (new), `GT/HuggingFaceModelRepositoryTest.kt` (new, with small files and a list of two small models)
      Check: `./gradlew :data:generation:testDebugUnitTest`
- [x] 8. Hilt binds the repository
      Files: `G/GenerationDataModule.kt` (change)
      Check: `./gradlew :app:assembleDebug`, then `./gradlew spotlessApply` and `./gradlew check`

### Pull request 1d: `milestone-3/1d-benchmark-runs-pick`

- [x] 9. The benchmark and the test screen ask the repository for the picked model (first half of AC-36)
      Files: `D/Benchmark.kt` (change: `modelFile: ModelFile`), `D/usecase/RunModelBenchmark.kt` (change), `G/BenchmarkJson.kt` (change), `B/BenchmarkViewModel.kt`, `B/BenchmarkUiState.kt`, `B/BenchmarkScreen.kt`, `B/BenchmarkEntry.kt` (change), `feature/benchmark/impl/src/main/res/values/strings.xml` (change: "Model: %1$s (%2$.2f GB)", the fixed `adb` line, two strings removed), `DT/usecase/RunModelBenchmarkTest.kt`, `GT/BenchmarkJsonTest.kt`, `BT/BenchmarkViewModelTest.kt`, `BT/BenchmarkScreenTest.kt`, `BT/BenchmarkStates.kt` (change)
      Check: `./gradlew :domain:generation:test :data:generation:testDebugUnitTest :feature:benchmark:impl:testDebugUnitTest`
- [x] 10. The pictures of the test screen with the new model line
      Files: the changed baselines in `feature/benchmark/impl/src/test/screenshots/`
      Check: `./gradlew :feature:benchmark:impl:recordRoborazziDebug`, look at each changed picture once, then `./gradlew spotlessApply` and `./gradlew check`

### Pull request 1e: `milestone-3/1e-engine-loads-path`

- [x] 11. The engine loads the path it is given (AC-2, AC-37)
      Files: `D/ModelEngine.kt` (change: `load(modelPath, settings)`, `modelFile()` and `ModelFileStatus` deleted), `G/LiteRtModelEngine.kt` (change: `MODEL_FILE_NAME`, `DEVELOPMENT_MODEL_DIR` and the lookup deleted), `D/usecase/RunModelBenchmark.kt` (change), `core/testing/K/core/testing/FakeModelEngine.kt` (change: `FOUND_MODEL_FILE` deleted, the loaded paths are recorded), and the tests that used them
      Check: `./gradlew :domain:generation:test :data:generation:testDebugUnitTest :feature:benchmark:impl:testDebugUnitTest`
- [x] 12. A rule that keeps model names inside the list (AC-2, AC-37)
      Files: `architecture-tests/src/test/kotlin/dev/taiphuong/motif/architecture/ModelRulesTest.kt` (new), `architecture-tests/build.gradle.kts` (change: `strings.xml` files are inputs of the test task)
      Check: `./gradlew :architecture-tests:test`, then `./gradlew spotlessApply` and `./gradlew check`

### Pull request 1f: `milestone-3/1f-test-screen-pick`

- [x] 13. `PickModel` (first half of AC-7)
      Files: `D/usecase/PickModel.kt` (new), `DT/usecase/PickModelTest.kt` (new)
      Check: `./gradlew :domain:generation:test`
- [x] 14. `ChoiceButtons` can be disabled
      Files: `core/designsystem/K/core/designsystem/ChoiceButtons.kt` (change: `enabled: Boolean = true`), `core/designsystem/T/core/designsystem/ChoiceButtonsTest.kt` (change)
      Check: `./gradlew :core:designsystem:testDebugUnitTest`
- [x] 15. The picker on the test screen (first half of AC-36)
      Files: `B/BenchmarkViewModel.kt`, `B/BenchmarkUiState.kt`, `B/BenchmarkScreen.kt`, `B/BenchmarkEntry.kt`, `strings.xml` (change), `BT/BenchmarkViewModelTest.kt`, `BT/BenchmarkScreenTest.kt`, `BT/BenchmarkScreenScreenshotTest.kt`, `BT/BenchmarkStates.kt` (change), two new baselines
      Check: `./gradlew :feature:benchmark:impl:testDebugUnitTest`, record, look at the two new pictures once
- [x] 16. The flow names the picked model
      Files: `.maestro/model-benchmark.yaml` (change)
      Check: push `models/gemma-4-E2B-it.litertlm` to the emulator's `models/` folder, then `maestro test --device emulator-5554 .maestro/model-benchmark.yaml`, once. Then `./gradlew spotlessApply` and `./gradlew check`

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-1 | unit | Given the real `models.json`, then E2B and E4B have the repository, revision, file name, size, SHA-256 and memory of the brief | `ModelCatalogTest` |
| T-2 | AC-1 | unit | Given the real `models.json`, then exactly one model is recommended, and no name and no file name is there twice | `ModelCatalogTest` |
| T-26 | AC-1 | unit | Given an entry with keys that the app does not know and without `recommended` and `slow`, then it is read and both are false. Given an entry without `sha256`, then the list can't be read, and the message names the key | `ModelCatalogTest` |
| T-3 | AC-1 | unit | Given a `ModelInfo` with an empty name, a file name with a slash, a size of 0, a SHA-256 of 63 characters, or recommended and slow at once, then it can't be created | `ModelInfoTest` |
| T-4 | AC-48 | unit | Given a file with a name of the list and the exact size, then it is ready. Given one byte less, then it is not | `ModelFilesTest` |
| T-5 | AC-37 | unit | Given no folder, or a folder with that name in place of the file, then no model is ready | `ModelFilesTest` |
| T-6 | AC-5 | unit | Given a saved id, when a new store opens the same file, then it reads that id. Given `savePick(null)`, then it reads nothing | `ModelChoiceStoreTest` |
| T-7 | AC-5 | unit | Given a file that can't be read, then the pick is empty. Given a file that can't be written, then `savePick` gives false and nothing is thrown | `ModelChoiceStoreTest` |
| T-8 | AC-3 | unit | Given no pick and only the second model ready, then it is picked and stored. When the first model becomes ready, then the pick stays | `HuggingFaceModelRepositoryTest` |
| T-9 | AC-4 | unit | Given a model that is not ready, when it is picked, then the result is `NotReady` and the list is unchanged | `HuggingFaceModelRepositoryTest` |
| T-10 | AC-5 | unit | Given a pick, when a new repository opens the same store and folder, then the same model is picked | `HuggingFaceModelRepositoryTest` |
| T-11 | AC-6, first half | unit | Given the file of the picked model is gone and another model is ready, then that one is picked. Given none is ready, then none is picked | `HuggingFaceModelRepositoryTest` |
| T-12 | AC-5 | unit | Given a stored id that is not in the list, then the first ready model is picked | `HuggingFaceModelRepositoryTest` |
| T-13 | AC-4 | unit | Given a pick that can't be written, then the result is `NotSaved` and the old pick stays | `HuggingFaceModelRepositoryTest` |
| T-14 | AC-36, first half | unit | Given a picked model, when the benchmark runs, then the engine loads the path of that model, and the report holds its file | `RunModelBenchmarkTest` |
| T-15 | AC-36, first half | unit | Given no ready model, when the benchmark runs, then it fails with `MODEL_MISSING` and the engine loads nothing | `RunModelBenchmarkTest` |
| T-16 | AC-36, first half | unit | Given a report, then the JSON holds the file name and the bytes of the model that ran, under the keys of Milestone 0 | `BenchmarkJsonTest` |
| T-17 | AC-2, AC-37 | architecture | Given the production code and the string resources, then no Kotlin file and no `strings.xml` holds the word "gemma" or a name that ends in `.litertlm`, so `models.json` is the only place, and no file holds `/data/local/tmp/motif` | `ModelRulesTest` |
| T-18 | AC-7, first half | unit | Given a ready model, when `PickModel` runs, then the pick is stored and after it the engine is closed. Given `NotReady` or `NotSaved`, then the engine is not closed | `PickModelTest` |
| T-19 | AC-36, first half | unit | Given the ViewModel, when a model is picked, then the state shows the new pick. Given a run in progress, or the model that is picked already, then nothing happens | `BenchmarkViewModelTest` |
| T-20 | AC-36, first half | UI | Given one ready model, then the screen shows "Model: Gemma 4 E2B (2.48 GB)" and no picker. Given none, then "Model file not found" shows and Run is off | `BenchmarkScreenTest` |
| T-21 | AC-36, first half | UI | Given two ready models, then the picker shows both names with the picked one selected, a tap calls the pick, and during a run the picker is disabled | `BenchmarkScreenTest` |
| T-22 | AC-36, first half | screenshot | Given two ready models, then the test screen with the picker is held in light and in dark. The changed pictures of the finished run are looked at once | `BenchmarkScreenScreenshotTest` |
| T-23 | AC-36, first half | UI | Given disabled `ChoiceButtons`, then a tap selects nothing and a screen reader gets "disabled" | `ChoiceButtonsTest` |
| T-24 | AC-36, first half | e2e | Given the emulator with the E2B file, when the flow runs, then the screen names "Gemma 4 E2B", a run ends, and "Saved to" shows | `.maestro/model-benchmark.yaml` |
| T-25 | AC-46 | project | Given the end of each pull request, then `./gradlew check` passes | |

AC-6, AC-7 and AC-36 are completed in parts 3 and 5. This part tests the half it builds.

## Decisions to check

1. **`/data/local/tmp/motif/` goes away in 1e**, not with the engine's lifetime as the brief says. A file there is no longer found. The file on the vivo is in the app's folder, so it stays.
2. **The app stores the pick it makes by itself.** Without that, a pick would jump from E4B to E2B when E2B becomes ready later, because E2B is first in the list.
3. **`ModelInfo` has two values more than the sketch of the brief:** `description`, the line about the model, and `isSlow`, for the note of decision 2. The name and the description of a model are in `models.json`, as in the Gallery, and not in string resources.
4. **`pick` gives a result** (picked, not ready, not saved) and not nothing. Milestone 2 learned in pull request 6a that a save can fail.
5. **`ModelState` starts with two states,** not installed and ready. Part 3 adds the others when a download exists.
6. **`ModelRepository` gets `pickedFile()`,** which the sketch of the brief does not have. The engine needs the path, and only the data layer knows it.
7. **The repository does not watch the DataStore file.** It reads the pick once and changes its own copy after a save.
8. **`ModelChoiceStore` builds its own DataStore** for the file `models`. `:data:settings` already gives Hilt a `DataStore<Preferences>` without a name, and a second one would clash. The store is named for what the user chose about models, because part 4 puts a second value into the same file: the answer to "Choose a model".
9. **The test screen loses the path and the `adb push` command** when no model is there. One fixed line stays until part 5 points to "AI models".
10. **`PickModel` closes the engine directly** until part 5 gives it the session. A reply in progress is finished first by the lock inside `LiteRtModelEngine`, which a unit test can't reach. Part 5 tests it with virtual time.
11. **"Recommended" chooses nothing.** It is a value of the list that part 4 shows as a mark. The user chooses a model on "Choose a model" or in "AI models" (decisions 8 and 11 of `requirements.md`).
12. **The list is a JSON file in the assets,** in the format of the Gallery's list, read by hand with the JSON element API, as `:data:design` reads its templates. Android library modules of this project don't apply the serialization plugin.
13. **The name of a model is its id,** as in the Gallery. From 1b on the name of the picked model is stored on the phone. A model that gets a new name in a later version of the app counts as not picked, and the first ready model is picked again.
14. **Six pull requests,** one more than the first cut of `parts.md`, because the change of the engine was cut in two: first the benchmark asks the repository, then the engine loses its own lookup.

## Needs approval

- **No new library.** `:data:generation` starts to use `datastore-preferences`, which is in the version catalog since Milestone 2.
- **Git:** as in Milestone 2, one branch and one pull request for each of 1a to 1f, made after the checks of the pull request pass, with no attribution line. Say so if you want to do git yourself.
- **One run on the emulator** in 1f, with the E2B file pushed to it. About 2.5 GB over `adb` and a run on the CPU.

## Risks

- **A pull request grows past 400 lines.** 1d touches eleven files. If it does, the pictures of step 10 become their own pull request.
- **The device time of 1f.** The push of 2.5 GB and a benchmark on the emulator's CPU can come close to 15 minutes. If the flow fails once, it is run a second time and then reported.
- **The emulator has too little room** for the file. Then the flow is reported as not run, with the free space it found.
- **The first frame of a picture can be blank** (known gap). The pictures of the test screen already draw a second frame.
- **Hilt's KSP run** once hung with two modules at the same time (known gap). `motif.hilt` already runs it one at a time.
- **A value class in a Hilt factory** fails (see `conventions.md`). `ModelId` is not passed through an assisted factory in this part.

## Changes to the plan

- **1a, the list is a JSON file in the Gallery's format:** the developer asked for it while 1a was built (decisions 12 and 13 of `requirements.md`). The first version of 1a had the list as Kotlin values, an id of its own for each model and an enum for the line about a model. Steps 1 and 2 were done again.
- **1a, `ModelFiles`:** the constructor parameter is `externalFilesFolder`, not `folder`. The class adds `models/` itself, so the tests cover that part of the path too.
- **1a, `./gradlew check` ran on a clean copy of the commit:** in the developer's checkout `spotlessApply` and `check` fail because of a file that git ignores, `docs/features/milestone-2-app-look/evidence/security/part-6-retry-probe-test.kt`. ktlint and `VisibilityRulesTest` read it. The files of the pull request were formatted one at a time with `-PspotlessIdeHook`, and `check` passed on a clean copy, which does not have that file.
- **1b, the fixtures name no real model:** `ModelFixtures.kt` has `smallModel`, `largeModel` and `smallModelFile`, with file names that end in `.model`. `:core:testing` keeps its code in `src/main`, so the rule of T-17 in 1e may read it.
- **1c, a pick that the app makes by itself and can't write:** the first ready model still counts as picked, but the repository doesn't keep it in memory, because its copy changes only after a save. It tries to store the pick again at the next read. Until a save works, the pick can move when an earlier model becomes ready.
- **1c, step 8 proves less than planned:** the app builds, but nothing injects `ModelRepository` yet, so Dagger leaves it out of the graph. The build of 1d is the first that makes the whole chain of list, files and store.
- **1d, the engine still finds its file by itself:** `ModelEngine.load` takes no path until 1e, so the benchmark asks the repository for the picked model, but can't give its path to the engine. T-14 is tested for the report only. Its other half, the engine loads the path of the picked model, belongs to step 11. Until then the report names the picked model, and the engine always loads Gemma 4 E2B.
- **1d, `data/generation/build.gradle.kts`:** the tests of `:data:generation` use `:core:testing` now, for `smallModelFile` in `BenchmarkJsonTest`.
- **1e, the engine no longer reports a missing file by itself:** `load` does not look at the path before it starts. `RunModelBenchmark` still fails with `MODEL_MISSING` when no model is ready. A file that is removed between that check and the load gives `UNKNOWN` with the error of the library.
- **1e, `LiteRtModelEngine.load` is split in two:** `load` holds the lock and closes the old engine, and the new private function `openEngine` starts the new one. With the path as a parameter the old one-line signature was too long.
- **1e, the rule of T-17 leaves out the package of the library:** `com.google.ai.edge.litertlm` is in the imports of `LiteRtModelEngine` and is not a model file. Every other `.litertlm` breaks the rule. The rule walks the files itself, as `GradleRulesTest` does, because Konsist also reads `docs/` and does not read `strings.xml`.
- **1f, `strings.xml` did not change:** the picker shows only the names of the models, which come from `models.json`, so step 15 needed no new text.
- **1f, a pick and a run wait for each other:** a run that starts while a pick is still being stored waits for it, because the pick closes the engine and would stop the run. A second pick before the first one ends is ignored. The plan names only the pick during a run. No test covers this wait.
- **1f, the flow waited for a text below the screen edge:** `model-benchmark.yaml` waited for "PASS|FAIL", but the summary is the last item of a lazy list and does not exist until the list is scrolled to it. The flow never ran before this part: Maestro was missing in Milestone 0, and the emulator had no model file in Milestone 2. The flow now checks that the button reads "Cancel", waits until it reads "Run" again, and then scrolls to the summary and to "Saved to".
- **1f, a `models` folder made with `adb shell mkdir` can't be read by the app on the emulator (Android 17):** the folder gets the owner `shell` and the mode `drwxrws---`, and the app is not in its group, so the pushed file was not ready. `adb shell chmod 2775` on the folder fixed it. Before 1e, `/data/local/tmp/motif/` was the way around this. `docs/project-overview.md` gives the commands without `chmod`. Open for the developer: add the `chmod` line to the docs, or let the app make `models/` itself. It matters for part 3 too, where the download writes into `models/`.
- **1f, three runs of the flow, not one:** the first run failed on the folder above, the second on the wait of the flow, and the third, with the changed flow, passed in 49 seconds. About 7 of the 15 minutes of device time were used.
- **1f, after the test report:** the test for T-13 was too weak (P-1), because its old pick was never stored. It now picks and stores the second model, lets the next save fail with a small `FakeFailingDataStore` in `HuggingFaceModelRepositoryTest.kt`, and checks that the second model is still picked. It failed when a failed save was made to forget the pick. Production code did not change.
- **Part 1, two differences that the test report found missing here:** the screen tests of T-20 use the made-up models of `:core:testing`, so the real text "Model: Gemma 4 E2B (2.48 GB)" is held only by the flow, and the flow does not check the size. And an empty list of models means "not read yet" on the test screen, so no panel shows before the first read.
- **Part 1, `./gradlew check` does not compare the pictures:** it draws them, and `verifyRoborazziDebug` compares them with the baselines. In 1d and 1f the builder ran `verifyRoborazziDebug` for `:feature:benchmark:impl`. The tester ran it for the whole project at the end: 123 pictures, 123 unchanged.
- **Part 1, the reports came after the merge:** the developer merged #61 to #66 on 24 December 2026, with #66 at commit `4ad6b83`. The stronger test for T-13 and the two reports were pushed a few minutes later, so they are in a seventh pull request, `milestone-3/1-reports`. `main` after the merges has the same files as `4ad6b83`, the commit of the first test round.
