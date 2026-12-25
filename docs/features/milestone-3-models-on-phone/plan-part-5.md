# Milestone 3, part 5: the engine's lifetime plan

Status: Approved

Approved by the developer on 25 December 2026, together with every point of "Needs approval". The developer answered two questions with it. The answers are at the end, under "Answers of the developer".

Part 5 of `parts.md`, in five pull requests: 5a to 5e. `parts.md` named three. The plan cuts them into five, because two of the three would have come close to 400 lines ("Decisions to check" 1). It completes AC-7, AC-32, AC-33, AC-34, AC-35 and AC-36.

The builder follows `.claude/rules/preferences.md`, `conventions.md` and `clean-code.md`. That means: no comments, names that say what the code does, small functions, at most two levels of nesting, expected failures as sealed results, and `CancellationException` is never caught. Scratch files stay inside the project folder. Nothing is written to the system temp folder.

## Approach

- One new class, `ModelSession` in `:domain:generation`, owns the loaded engine. Every request to the model goes through it. It loads the picked model at the first request, uses the loaded engine again, loads again for another model or other settings, and closes the engine after 60 seconds without a request.
- The session has one lock. A request holds it from the load to the end of its reply. So one reply runs at a time, a close waits for the reply in progress, and two engines are never open. Requests wait in the order in which they come. A queue with an order of its own is a later milestone.
- The use cases stop talking to the engine. `GenerateRecipe`, `GenerateRecipeBatch`, `RunModelBenchmark`, `PickModel` and `DeleteModel` talk to the session. The test screen loads the engine the same way as every later request (AC-36), and no longer closes it at the end of a run.
- `MainActivity.onStop` tells the session that the app went to the background. The session closes the engine after the reply in progress.
- No module, no library, no permission and no nav key is added (AC-46). The session is a plain class with `@Singleton` and `@Inject`, so the Hilt module does not change.

Paths below use `K` for `src/main/kotlin/dev/taiphuong/motif` and `T` for `src/test/kotlin/dev/taiphuong/motif`.

| Letter | Path |
|---|---|
| `D`, `DT` | `domain/generation/K/domain/generation`, `domain/generation/T/domain/generation` |
| `G` | `data/generation/K/data/generation` |
| `CT` | `core/testing/K/core/testing` |
| `B`, `BT` | `feature/benchmark/impl/K/feature/benchmark/impl`, `feature/benchmark/impl/T/feature/benchmark/impl` |
| `BR` | `feature/benchmark/impl/src/main/res/values/strings.xml` |
| `ST` | `feature/settings/impl/T/feature/settings/impl` |
| `A`, `AT` | `app/K`, `app/T` |
| `RT` | `architecture-tests/T/architecture` |
| `E` | `docs/features/milestone-3-models-on-phone/evidence/part-5` (git-ignored) |

## Architecture

```mermaid
flowchart TD
    app[":app<br/>CHANGED: MainActivity.onStop tells MainViewModel,<br/>which asks the session to close"]
    bench[":feature:benchmark:impl<br/>CHANGED: the line for no model points to AI models,<br/>a second run says that the model was already loaded"]
    settings[":feature:settings:impl<br/>not changed: its ViewModels call PickModel and DeleteModel"]
    usecases["Use cases of :domain:generation<br/>CHANGED: GenerateRecipe, GenerateRecipeBatch, RunModelBenchmark,<br/>PickModel and DeleteModel use the session"]
    session["ModelSession in :domain:generation<br/>NEW: one lock, the loaded model, the 60 seconds"]
    contract["ModelEngine<br/>CHANGED: load takes the ModelFile"]
    repo["ModelRepository<br/>not changed: pickedFile()"]
    engine["LiteRtModelEngine in :data:generation<br/>CHANGED: reads the path from the ModelFile,<br/>one log line at load and one at close"]
    testing[":core:testing<br/>CHANGED: FakeModelEngine knows whether an engine is open"]
    rules[":architecture-tests<br/>CHANGED: only the session names the engine"]
    flows[".maestro<br/>NEW: engine-reuse.yaml"]

    app --> session
    bench --> usecases
    settings --> usecases
    usecases --> session
    session --> contract
    session --> repo
    engine -. implements .-> contract
    testing -. fake of .-> contract
    rules -. checks .-> usecases
    flows -. drives .-> bench
```

## Main flow

Two runs of the test screen within 60 seconds, then nothing. The failure is a request with no ready model.

```mermaid
sequenceDiagram
    participant S as Test screen
    participant R as RunModelBenchmark
    participant M as ModelSession
    participant P as ModelRepository
    participant E as ModelEngine

    S->>R: run 1 (settings)
    R->>M: load(settings)
    M->>P: pickedFile()
    alt no model is ready
        P-->>M: null
        M-->>R: Failed(MODEL_MISSING)
        R-->>S: "No model yet. Download one in Settings > AI models."
    else a model is ready
        P-->>M: ModelFile
        M->>E: load(modelFile, settings)
        E-->>M: Loaded(backend)
        M-->>R: Loaded(wasAlreadyLoaded = false)
        loop 10 requests
            R->>M: reply(settings, prompt, seed)
            M->>E: reply(prompt, seed)
            E-->>M: text
            M-->>R: text
        end
        R-->>S: Finished
    end
    Note over M: the 60 seconds start
    S->>R: run 2, 20 seconds later
    R->>M: load(settings)
    M->>P: pickedFile()
    P-->>M: the same ModelFile
    M-->>R: Loaded(wasAlreadyLoaded = true)
    Note over M,E: no second load
    R-->>S: Finished
    Note over M: 60 seconds with no request
    M->>E: close()
```

## Data and API

Signatures only. Everything is in `:domain:generation` unless a line says otherwise.

```kotlin
interface ModelEngine {
    suspend fun load(modelFile: ModelFile, settings: EngineSettings): EngineLoadResult
    suspend fun reply(prompt: String, seed: Int, jsonSchema: String? = null): EngineReply
    suspend fun close()
}

@Singleton
class ModelSession(engine: ModelEngine, modelRepository: ModelRepository, scope: CoroutineScope) {
    @Inject constructor(engine: ModelEngine, modelRepository: ModelRepository)

    suspend fun load(settings: EngineSettings): SessionLoadResult
    suspend fun reply(settings: EngineSettings, prompt: String, seed: Int, jsonSchema: String? = null): EngineReply
    suspend fun close()
    fun closeAfterCurrentReply()
    suspend fun <T> withModelClosed(id: ModelId, action: suspend () -> T): T
}

sealed interface SessionLoadResult {
    data class Loaded(
        val modelFile: ModelFile,
        val backend: Backend,
        val gpuError: String?,
        val wasAlreadyLoaded: Boolean,
    ) : SessionLoadResult

    data class Failed(val reason: FailureReason, val detail: String) : SessionLoadResult
}
```

- **The two constructors** follow `RunModelBenchmark`, which already has one for tests and one for Hilt. The one with `@Inject` makes the scope of the session: `CoroutineScope(SupervisorJob() + Dispatchers.Default)`. A test gives `backgroundScope`, so the 60 seconds run on virtual time.
- **`load`** is for a caller that wants to know the backend before its first reply. Today that is the benchmark only. `reply` loads by itself.
- **`close`** waits for the reply in progress, then closes. `PickModel` uses it.
- **`closeAfterCurrentReply`** returns at once and does the same in the scope of the session. `MainViewModel` uses it, because the scope of a ViewModel ends when the screen is closed.
- **`withModelClosed`** closes the engine when it holds this model, then runs the action, all inside the lock. `DeleteModel` uses it, so no request can load the file while it is deleted.

Changed signatures of the use cases:

```kotlin
class GenerateRecipe @Inject constructor(session: ModelSession) {
    suspend operator fun invoke(
        request: GenerationRequest,
        templates: List<TemplateManifest>,
        seed: Int,
        settings: EngineSettings = EngineSettings(),
    ): GenerationResult
}

class GenerateRecipeBatch @Inject constructor(session: ModelSession) {
    suspend operator fun invoke(
        requests: List<GenerationRequest>,
        template: TemplateManifest,
        seed: Int,
        settings: EngineSettings = EngineSettings(ReplyFormat.SHORT_BATCH),
    ): List<GenerationResult>
}

class RunModelBenchmark(session, generateRecipe, generateRecipeBatch, repository, templateRepository, timeSource)
class PickModel @Inject constructor(modelRepository: ModelRepository, session: ModelSession)
class DeleteModel @Inject constructor(modelRepository: ModelRepository, session: ModelSession)
```

- `GenerateRecipe` reads the reply format from `settings.replyFormat`. Its parameter `format` goes away.
- `RunModelBenchmark` no longer needs `ModelEngine` and `ModelRepository`. The model file of its report comes from `SessionLoadResult.Loaded`.

The benchmark says when it did not load (decision 2):

```kotlin
data class ModelLoaded(
    val loadMillis: Long,
    val backend: Backend,
    val gpuError: String?,
    val wasAlreadyLoaded: Boolean,
) : BenchmarkProgress

data class BenchmarkReport(..., val wasModelAlreadyLoaded: Boolean, ...)
```

The result file gets the key `"modelAlreadyLoaded"`, `true` or `false`, after `"loadMillis"`. The scripts in `scripts/` read their keys by name, so they need no change.

In `:app`:

```kotlin
internal class MainViewModel @Inject constructor(appearanceRepository, isModelChoicePending, modelSession: ModelSession) {
    fun onAppWentToBackground()
}
```

Texts of the test screen (`BR`):

| Name | Text | Change |
|---|---|---|
| `benchmark_model_missing` | No model yet. Download one in Settings > AI models. | New text, from `design.md`. Also shown when a run fails with "model missing" |
| `benchmark_model_push` | | Removed |
| `benchmark_failed_missing` | | Removed |
| `benchmark_already_loaded` | Model was already loaded, on %1$s | New. The value is the backend |

The two log lines, in `LiteRtModelEngine`, with `android.util.Log.i` and the tag `Motif`:

```
Model loaded: Gemma 4 E2B
Model closed: Gemma 4 E2B
```

## Behavior

**What is loaded**
- A loaded engine is known by its `ModelFile` and its `EngineSettings`. A request for the same two uses it again. A request for another model or for other settings closes it and loads again.
- The session compares the whole `EngineSettings`, not only the two values that the engine reads at load. It is simpler, and only the test screen changes settings.
- The session asks `pickedFile()` at each request. So a new pick is seen by the next request, with no message between the repository and the session.
- The session closes the loaded engine itself before it loads another. A test sees the order close, load. The fake counts every load that comes while an engine is open, and that count stays 0.
- The session is the only caller of `engine.load`, and it only loads what `pickedFile()` returns (point 3 of the security report of part 4). An architecture rule keeps every other class away from the engine.

**No model, and failures**
- With no ready model, a request fails with `FailureReason.MODEL_MISSING` and the detail "No model is ready.", and nothing is loaded (AC-35). An engine that is still loaded then, because its file is gone, is closed.
- A load that fails gives a reply `Failed` with the reason of the load. Nothing is loaded after it, and the next request tries again.

**The 60 seconds**
- They start when a request ends: a reply, a failed reply, a cancelled reply or a `load`. A new request stops them. So a reply of 90 seconds never closes its own engine.
- They only run while an engine is loaded.
- The wait is one named constant.

**Close**
- Every close goes through the lock, so it waits for the reply in progress. No close stops a reply.
- `close` with nothing loaded does nothing, and the engine is not called.
- A new pick: `PickModel` stores the pick, then calls `close`. The reply in progress ends with the old model, the engine closes, and the next request loads the new model (AC-7).
- Delete: the reply in progress ends, the engine closes when it holds this model, and the files go, all before the next request can start. A model that is not loaded is deleted with the engine left open.
- Background: `MainActivity.onStop` calls `MainViewModel.onAppWentToBackground` when the activity is not only turning (`isChangingConfigurations`). The test screen already cancels its run at the same moment, so on that screen the reply in progress ends as cancelled, and then the engine closes.
- The session does not refuse a load while the app is in the background. The nightly job of Milestone 7 needs one there.

**Cancel**
- A caller that is cancelled while it waits for the lock never runs.
- A cancelled reply ends the reply in the engine, as today. The engine stays loaded, and the 60 seconds start.
- A load is not stopped by a cancel. The engine can't stop it anyway. The load ends, the session knows what is loaded, and the cancel shows at the next step. So the session and the engine never disagree.

**Test screen**
- A run no longer closes the engine at its end, also not when it is cancelled or fails.
- The first run shows "Loaded in 3.2 s on GPU" as today. A run that found the model loaded shows "Model was already loaded, on GPU", and its result file has `"modelAlreadyLoaded": true` with the few milliseconds that the run waited.
- A run with no model emits `LoadingModel`, then `Failed(MODEL_MISSING)`. Today it emits only `Failed`.
- The missing template is still checked before anything is loaded.

**Log**
- One line when an engine was loaded and one when it was closed, each with the name of the model and nothing else. A failed load writes no line. A close with nothing loaded writes no line.

## Devices

- **`emulator-5554`** (`Pixel_10_Pro_XL`) holds the real E2B file and a build with the debug key. Never uninstall the app and never clear its data there. A debug build is installed over the old one with `adb -s emulator-5554 install -r`.
- **`Motif_No_Model`** on port 5556 is the second emulator, for `choose-model.yaml` only. A clear is allowed there, behind the guard `adb -s emulator-5556 emu avd name` answering `Motif_No_Model`.
- **The vivo** is plugged in but is not used in this part. Every `adb` and `maestro` call names its emulator. The serial of the vivo is never written into a file, a commit or a pull request.

## Steps

Each pull request ends with `./gradlew spotlessApply`, a read of what it changed, and `./gradlew check`. The steps name this once as "the usual end". A pull request that grows past about 400 changed lines of code and tests is cut again.

### Pull request 5a: `milestone-3/5a-model-session`

Hidden by: nothing uses the session.

- [x] 1. The plan and the cut of the part in the docs
      Files: `docs/features/milestone-3-models-on-phone/plan-part-5.md` (new), `docs/features/milestone-3-models-on-phone/parts.md` (change: part 5 has five pull requests with the names and lines of this plan)
      Check: the table of `parts.md` and "Decisions to check" 1 of this plan say the same
- [x] 2. `ModelEngine.load` takes the `ModelFile` (point 3 of the security report)
      Files: `D/ModelEngine.kt` (change), `G/LiteRtModelEngine.kt` (change: reads `modelFile.path`), `CT/FakeModelEngine.kt` (change: `loadedFiles` in place of `loadedPaths`, whether an engine is open, `loadsWhileOpen`, `closesDuringReply`), `D/usecase/RunModelBenchmark.kt` (change: passes the model file), `DT/usecase/RunModelBenchmarkTest.kt` (change: one assert)
      Check: `./gradlew :domain:generation:test :feature:benchmark:impl:testDebugUnitTest`
- [x] 3. `ModelSession`: load at the first request, use again, load again, no model (AC-32, AC-35)
      Files: `D/ModelSession.kt` (new: `ModelSession` and `SessionLoadResult`, with `load`, `reply` and `close`), `DT/ModelSessionTest.kt` (new: T-1 to T-9)
      Check: `./gradlew :domain:generation:test`, then the usual end

### Pull request 5b: `milestone-3/5b-session-closes`

Hidden by: nothing uses the session.

- [x] 4. The engine closes after 60 seconds without a request (AC-33)
      Files: `D/ModelSession.kt` (change), `DT/ModelSessionTest.kt` (change: T-10 to T-12, with virtual time)
      Check: `./gradlew :domain:generation:test`
- [x] 5. `closeAfterCurrentReply` and `withModelClosed` (AC-34, point 4 of the security report)
      Files: `D/ModelSession.kt` (change), `DT/ModelSessionTest.kt` (change: T-13 to T-15)
      Check: `./gradlew :domain:generation:test`, then the usual end

### Pull request 5c: `milestone-3/5c-pick-delete-use-session`

Hidden by: until 5d the engine is only loaded while a run of the test screen is in progress. Nobody can pick or delete then: the picker of the test screen is off, and "AI models" is not reached without leaving the test screen, which ends the run and closes the engine. So Use and Delete behave as before.

- [x] 6. `PickModel` closes through the session (AC-7)
      Files: `D/usecase/PickModel.kt` (change), `DT/usecase/PickModelTest.kt` (change: T-16, T-17)
      Check: `./gradlew :domain:generation:test`
- [x] 7. `DeleteModel` deletes inside `withModelClosed` (AC-24, point 4)
      Files: `D/usecase/DeleteModel.kt` (change), `DT/usecase/DeleteModelTest.kt` (change: T-18, T-19)
      Check: `./gradlew :domain:generation:test`
- [x] 8. The tests of the three ViewModels build both use cases with a session
      Files: `CT/ModelFixtures.kt` or a new small file in `CT` (a helper that makes a `ModelSession` for a test, if three test classes repeat the same lines), `BT/BenchmarkViewModelTest.kt`, `ST/AiModelsViewModelTest.kt`, `ST/ChooseModelViewModelTest.kt` (change: the constructor lines)
      Check: `./gradlew :feature:benchmark:impl:testDebugUnitTest :feature:settings:impl:testDebugUnitTest`, then the usual end

### Pull request 5d: `milestone-3/5d-requests-use-session`

Hidden by: nothing to hide. From here on the test screen keeps the model loaded for 60 seconds after a run.

- [x] 9. `GenerateRecipe` and `GenerateRecipeBatch` reply through the session (AC-35, AC-36)
      Files: `D/usecase/GenerateRecipe.kt`, `D/usecase/GenerateRecipeBatch.kt` (change), `DT/usecase/GenerateRecipeTest.kt`, `DT/usecase/GenerateRecipeBatchTest.kt` (change: T-20, T-21)
      Check: `./gradlew :domain:generation:test`
- [x] 10. `RunModelBenchmark` loads through the session and never closes (AC-32, AC-36)
      Files: `D/usecase/RunModelBenchmark.kt` (change: `session.load`, no `finally` with a close, the report takes the model file of the load), `DT/usecase/RunModelBenchmarkTest.kt` (change: T-22 to T-26), `BT/BenchmarkViewModelTest.kt` (change: the constructor, and the tests that counted a close)
      Check: `./gradlew :domain:generation:test :feature:benchmark:impl:testDebugUnitTest`
- [x] 11. An architecture rule: only the session names the engine (point 3)
      Files: `RT/ModelRulesTest.kt` (change: T-27. `ModelEngine` is named only in `ModelEngine.kt`, `ModelSession.kt`, `LiteRtModelEngine.kt` and `GenerationDataModule.kt`, and in `:core:testing`)
      Check: `./gradlew :architecture-tests:test`, then the usual end

### Pull request 5e: `milestone-3/5e-background-close`

Hidden by: nothing to hide.

- [x] 12. The test screen says "already loaded", and points to "AI models" with no model (AC-35, AC-36)
      Files: `D/Benchmark.kt` (change: `wasAlreadyLoaded` in `ModelLoaded`, `wasModelAlreadyLoaded` in `BenchmarkReport`), `D/usecase/RunModelBenchmark.kt` (change), `G/BenchmarkJson.kt` (change: the key `modelAlreadyLoaded`), `B/BenchmarkUiState.kt`, `B/BenchmarkViewModel.kt`, `B/BenchmarkScreen.kt` (change), `BR` (change: the table of "Data and API"), and their tests: `DT/usecase/RunModelBenchmarkTest.kt`, `data/generation/T/data/generation/BenchmarkJsonTest.kt`, `BT/BenchmarkViewModelTest.kt`, `BT/BenchmarkScreenTest.kt`, `BT/BenchmarkStates.kt` (change: T-28 to T-31)
      Check: `./gradlew :domain:generation:test :data:generation:testDebugUnitTest :feature:benchmark:impl:testDebugUnitTest`, then `./gradlew verifyRoborazziDebug`: the six pictures of the test screen still match
- [x] 13. The engine closes when the app goes to the background (AC-34)
      Files: `A/MainViewModel.kt` (change: `onAppWentToBackground`), `A/MainActivity.kt` (change: `onStop`), `AT/MainViewModelTest.kt` (change: T-32)
      Check: `./gradlew :app:testDebugUnitTest`
- [x] 14. One log line at load and one at close
      Files: `G/LiteRtModelEngine.kt` (change)
      Check: `./gradlew :data:generation:testDebugUnitTest :architecture-tests:test`. The lines are read on the emulator in step 16
- [x] 15. The flow `engine-reuse.yaml`
      Files: `.maestro/engine-reuse.yaml` (new: open the test screen, Run, wait for the end, Run again, the status says "Model was already loaded", wait for the end), `.claude/rules/conventions.md` (change: one line for the flow)
      Check: step 16
- [x] 16. The run on the emulator (AC-32, AC-33, AC-34)
      "Work on a device" below has the steps. Evidence in `E`, and the numbers in the description of the pull request
- [x] 17. The end of the part: all tests again
      `./gradlew check --rerun-tasks`, `./gradlew assembleRelease`, `python3 -m unittest discover -s scripts -p "test_*.py"`, and every flow once. The result files are copied to `E/end-of-part/` right after the run
      Check: the usual end, and `parts.md` says what is merged

## Work on a device

All on `emulator-5554`, debug build, in pull request 5e. The tester writes the output of each command into `E`.

| Step | What | Shows |
|---|---|---|
| 1 | `adb -s emulator-5554 shell ls -la` on `models/` of the app's external files folder: the E2B file with 2,481,831,936 bytes is there. Then `./gradlew assembleDebug` and `adb -s emulator-5554 install -r` | The device is ready, and the file stays |
| 2 | `adb -s emulator-5554 logcat -c`, then `maestro test --device emulator-5554 .maestro/engine-reuse.yaml` | Two runs in one start of the app. The second says "Model was already loaded" |
| 3 | Wait 70 seconds, then `adb -s emulator-5554 logcat -d -v time -s Motif:I` | Exactly one "Model loaded" line and one "Model closed" line, with the name of the model. The close is 60 seconds after the end of the second run, give or take 2 seconds (AC-32, AC-33) |
| 4 | `maestro test --device emulator-5554 .maestro/model-benchmark.yaml`, then `adb -s emulator-5554 shell input keyevent KEYCODE_HOME`, then the log again | A new "Model loaded" line, and a "Model closed" line within 2 seconds after the key (AC-34) |
| 5 | The whole log of the app during steps 2 to 4, without a filter | For the security test: what the engine itself writes, and that no line of the app holds a prompt or a reply |
| 6 | Every other flow once: `smoke.yaml`, `slider.yaml`, `slider-ends.yaml`, `blur.yaml`, `appearance.yaml` and `ai-models.yaml` on `emulator-5554`, and `choose-model.yaml` on `Motif_No_Model` | The end of the part |

`appearance.yaml` needs the default picks. On `emulator-5554` the tester writes down the three picks of the developer, sets the defaults by taps, runs the flow, and puts the three picks back by taps, with a screenshot before and after.

## Test cases

"unit" tests with a session run on virtual time and give the session `backgroundScope`. "UI" is a Compose test with Robolectric. "device" is the run above.

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-32 | unit | Given a ready and picked model and no loaded engine, when a request comes, then the engine loads the file of the picked model with the settings of the request, and the reply is the one of the engine | `ModelSessionTest` |
| T-2 | AC-32 | unit | Given a loaded engine, when a second request with the same settings comes, then no second load happens | `ModelSessionTest` |
| T-3 | AC-7 | unit | Given a loaded engine, when another model is picked and a request comes, then the engine closes, then loads the new file. `loadsWhileOpen` is 0 | `ModelSessionTest` |
| T-4 | Constraint "Later load settings" | unit | Given a loaded engine, when a request with other settings comes, then the engine closes and loads again with the new settings | `ModelSessionTest` |
| T-5 | AC-35 | unit | Given no ready model, when a request comes, then the reply is `Failed(MODEL_MISSING)` and the engine is never called. Given an engine that is still loaded, then it is closed | `ModelSessionTest` |
| T-6 | AC-35 | unit | Given a load that fails, then the reply is `Failed` with the reason of the load, and the next request loads again | `ModelSessionTest` |
| T-7 | AC-36 | unit | Given `load(settings)`, then the result holds the model file, the backend and the GPU error, with `wasAlreadyLoaded` false. Given a second `load`, then it is true and the engine is not loaded again | `ModelSessionTest` |
| T-8 | AC-7, AC-34 | unit | Given a reply in progress, when `close` is called, then the reply ends first and the engine closes after it. `closesDuringReply` is 0. Given nothing loaded, then `close` does not call the engine | `ModelSessionTest` |
| T-9 | Behavior "Cancel" | unit | Given a caller that is cancelled during the load, then the load ends, and the next request does not load again. Given two requests at once, then one reply runs at a time | `ModelSessionTest` |
| T-10 | AC-33 | unit | Given a loaded engine, when 59 seconds pass after the end of a reply, then it is still loaded. When 60 seconds have passed, then it is closed | `ModelSessionTest` |
| T-11 | AC-33 | unit | Given a request 59 seconds after the last one, then the engine stays, and it closes 60 seconds after the end of the new reply. Given a reply that takes 90 seconds, then the engine is not closed during it | `ModelSessionTest` |
| T-12 | AC-33 | unit | Given a request with no ready model, or a load that failed, then no close is called 60 seconds later. Given a cancelled reply, then the engine closes 60 seconds later | `ModelSessionTest` |
| T-13 | AC-34 | unit | Given a reply in progress, when `closeAfterCurrentReply` is called, then it returns at once, the reply ends, and then the engine closes | `ModelSessionTest` |
| T-14 | Point 4 | unit | Given the loaded model, when `withModelClosed` of its id runs, then the engine closes before the action. Given a request that comes during the action, then it starts only after the action | `ModelSessionTest` |
| T-15 | Point 4 | unit | Given another model than the loaded one, when `withModelClosed` runs, then the action runs and the engine stays loaded | `ModelSessionTest` |
| T-16 | AC-7 | unit | Given two ready models and a reply in progress, when the other model is picked, then the pick is stored, the reply ends with the old model, the engine closes, and the next request loads the new model. `loadsWhileOpen` is 0 | `PickModelTest` |
| T-17 | AC-4 | unit | Given a pick that is refused or can't be saved, then the engine stays loaded | `PickModelTest` |
| T-18 | AC-24, point 4 | unit | Given the loaded model and a reply in progress, when it is deleted, then the reply ends, the engine closes, and then the repository deletes | `DeleteModelTest` |
| T-19 | AC-24 | unit | Given a model that is not loaded, when it is deleted, then the engine stays loaded | `DeleteModelTest` |
| T-20 | AC-36 | unit | Given a request for a recipe, then the session gets the settings of the request, and the format of the reply comes from them. The tests of today still pass | `GenerateRecipeTest`, `GenerateRecipeBatchTest` |
| T-21 | AC-35 | unit | Given no ready model, then `GenerateRecipe` returns a failure with `MODEL_MISSING`, with no retry | `GenerateRecipeTest` |
| T-22 | AC-32, AC-36 | unit | Given two runs of the benchmark in a row, then the engine loads once and is not closed between them | `RunModelBenchmarkTest` |
| T-23 | AC-36 | unit | Given a second run with other settings, then the engine loads again | `RunModelBenchmarkTest` |
| T-24 | AC-35 | unit | Given no ready model, then the run ends with `Failed(MODEL_MISSING)` and nothing is loaded | `RunModelBenchmarkTest` |
| T-25 | AC-33 | unit | Given a run that is cancelled after 3 rows, then nothing is saved, the engine stays loaded, and it closes 60 seconds later | `RunModelBenchmarkTest` |
| T-26 | AC-36 | unit | Given a finished run, then its report holds the model file of the load | `RunModelBenchmarkTest` |
| T-27 | Point 3 | architecture | No production file outside the four named ones names `ModelEngine` | `ModelRulesTest` |
| T-28 | AC-36 | unit | Given a second run within 60 seconds, then `ModelLoaded` and the report say that the model was already loaded, and the result file has `"modelAlreadyLoaded": true` | `RunModelBenchmarkTest`, `BenchmarkJsonTest` |
| T-29 | AC-36 | UI | Given a run that found the model loaded, then the status reads "Model was already loaded, on CPU" and no "Loaded in" line | `BenchmarkScreenTest` |
| T-30 | AC-35 | UI | Given no ready model, then the screen reads "No model yet. Download one in Settings > AI models." and no text about `adb` | `BenchmarkScreenTest` |
| T-31 | AC-35 | UI | Given a run that failed with "model missing", then the status reads the same line | `BenchmarkScreenTest` |
| T-32 | AC-34 | unit | Given a loaded engine, when `onAppWentToBackground` is called, then the engine closes. Given a reply in progress, then it closes after the reply | `MainViewModelTest` |
| T-33 | AC-32, AC-33 | device | Steps 2 and 3 of "Work on a device" | `E/engine-reuse/` |
| T-34 | AC-34 | device | Step 4 | `E/background/` |
| T-35 | AC-46 | check | `./gradlew check` at the end of each pull request. No module is added, and no ABI dump changes | Pull request descriptions |
| T-36 | AC-57 | device | Step 6: every flow once | `E/end-of-part/` |

## Points of the earlier reports

Every point that an earlier report or plan gave to part 5 is a step above or has a reason here.

| Point | From | Where it goes |
|---|---|---|
| An extra in the start intent: read it by its name before the line of 4k8 | security part 4, "For part 5" 1 | Not needed. Part 5 reads no extra |
| Requests to the model: the log of the engine must not hold a typed text | security part 4, 2 | Nobody can type before Milestone 6. Step 5 of "Work on a device" keeps the whole log of three runs, and the security test of this part reads what the engine writes by itself |
| Load only through `pickedFile()` | security part 4, 3 | `ModelSession` is the only caller of `load`, and T-27 keeps it so |
| Close the engine before Delete, also while a request runs | security part 4, 4 | `withModelClosed`: T-14, T-15, T-18, T-19 |
| The delete of a ready model with its cache, and the keep rule | security part 4, 5 | Part 6, as the report says |
| The 4.5 seconds in which the screen stands still while E4B loads | test part 2, question 2, and plan of part 4 | Not in this part (decision 3). The load already runs off the main thread. Part 6 watches it on the vivo |
| `PickModel` closes the engine directly until part 5, and part 5 tests the reply in progress with virtual time | plan of part 1, decision 10 | T-8, T-16 |
| `DeleteModel` closes the engine only for the picked model until part 5 | plan of part 3, decision 11 | The session knows what is loaded: T-18, T-19 |
| The test screen keeps one fixed line until part 5 points to "AI models" | plan of part 1, decision 9 | Step 12, T-30, T-31 |
| The engine in the release build | test part 4, "Not verified" | Part 6 (AC-45). Here only `./gradlew assembleRelease` |

## Decisions to check

1. **Five pull requests, not three.** `parts.md` had 5a (330 lines), 5b (300) and 5c (150). The session alone comes to about 400 lines with its tests, and the change of all five use cases to about 450. So the session is cut into 5a and 5b, and the use cases into 5c and 5d. The estimates: 5a 250, 5b 170, 5c 170, 5d 250, 5e 230.
2. **A run that found the model loaded says so.** The screen shows "Model was already loaded, on GPU" in place of "Loaded in 0.0 s on GPU", and the result file gets `"modelAlreadyLoaded"`. Without it, a result file would hold a load time of a few milliseconds, which looks like a measurement. It costs about 40 lines. The other way: leave the screen and the file as they are. The developer chose the first way (answer 1).
3. **The 4.5 seconds of E4B are not in this part.** The question of the test report of part 2 is still open. The load already runs off the main thread, and this part does not change the load itself. The proposal: the final test of part 6 loads E4B on the vivo anyway (AC-42), and the tester taps during the load and reports whether Android says that the app does not respond. The other way: one extra run on the vivo in this part. The developer chose part 6 (answer 2).
4. **The lock of the session is the queue.** Requests wait in the order in which they come. The order of the brief, the user's requests before the feed, is left out by `parts.md`.
5. **The 60 seconds count from the end of the last request,** not from its start.
6. **`PickModel` waits for the reply in progress,** as today. A tap on Use during a reply shows its result after the reply, up to 15 seconds later. No screen can do that before Milestone 4.
7. **The session lives in `:domain:generation`, outside the `usecase` package,** because it is no use case: it keeps state. It gets `@Singleton` from `javax.inject`, which the rule for domain modules allows.
8. **`reply` of the session has four parameters,** one more than `clean-code.md` aims for. A request type would wrap three values that every caller has at hand.
9. **The log lines are in `LiteRtModelEngine`,** because a domain module can't use Android's log, and a logger interface would be a class with little value. No unit test reads them. The run on the emulator does.
10. **The background close goes through `MainViewModel`,** so a unit test covers it, and `MainActivity` gets one line.
11. **The test screen gets no button to "AI models",** only the line of `design.md`. A button would make `:feature:benchmark:impl` depend on `:feature:settings:api`.
12. **No new picture.** The test screen has no picture of the state without a model today. UI tests read the new texts, and the six pictures must still match.
13. **A security test runs at the end of the part.** The part changes when the engine closes, adds the first log lines of the app, and changes Delete.

## Needs approval

- **Git:** as in part 4. One branch and one pull request for each of 5a to 5e, with no attribution line. Each branch is on top of the one before, the base of each pull request is the branch below it, and only 5a targets `main`. The plan and the changed `parts.md` are the first commit of 5a. The reports of the part get their own pull request on top.
- **`emulator-5554`:** a debug build installed over the old one, and for `appearance.yaml` the defaults set by taps and the developer's three picks put back by taps. Nothing is uninstalled or cleared there.
- **`Motif_No_Model`:** started without a window for `choose-model.yaml`, and its app data cleared behind the guard.
- **Device time:** about 25 minutes in 5e, for the run of this part and every flow. The other four pull requests use no device.
- **Nothing else:** no library, no permission, no module, no download, and the vivo is not used.

## Risks

- **A test waits for the 60 seconds.** A session that gets the scope of the test itself keeps `runTest` open until its timer ends. Every test gives `backgroundScope`.
- **Hilt can't build the session.** `:domain:generation` has no Dagger step, so the app module writes the factory of the session, as it does for the use cases today. If the `@Singleton` on a class with two constructors is refused, `GenerationDataModule` gets one `@Provides` function for it, and the plan says so.
- **Two sessions.** If Hilt did not keep one session, two could load at once. `./gradlew assembleDebug` and the run on the emulator show one "Model loaded" line for two runs.
- **A pull request grows past 400 lines.** It is cut again and gets a name such as 5d2. 5d is the most likely.
- **The emulator runs the model on the CPU,** so a run takes about 40 seconds. The numbers of the test screen are not compared with the vivo.
- **The 60 seconds on a device** are read from the times of the log lines, which have a resolution of one millisecond but depend on when the last reply ended. The check allows 2 seconds.
- **The engine writes its own log lines.** If one holds a prompt or a reply, the security report says so, and the developer decides. The app can't change the lines of the library, only whether it asks for them.
- **`./gradlew check` fails in the developer's checkout** on a file that git ignores (part 1). The checks run on a clean copy of each commit, in a worktree.
- **The evidence folder is git-ignored,** and a builder in a worktree loses it with the worktree. Each number goes into the description of its pull request at once, and the files are copied to the main checkout.

## Answers of the developer

All from 25 December 2026.

1. **What a run shows that found the model loaded:** "Say already loaded". The screen reads "Model was already loaded, on GPU", and the result file gets the key `modelAlreadyLoaded` (decision 2).
2. **The 4.5 seconds in which the screen stands still while E4B loads:** "Part 6, final test". The tester taps during the load of E4B on the vivo and reports whether Android says that the app does not respond (decision 3). This answers question 2 of `test-report-part-2.md`.
3. **The plan and "Needs approval":** "Approve, start building".

## Changes to the plan

- **Step 3:** in 5a `ModelSession` has one constructor, without a scope. 5b adds the scope together with the 60 seconds that need it.
- **Step 3:** a close is not stopped by a cancel either, not only a load. Otherwise a caller that is cancelled during the close could leave the session with a wrong idea of what is loaded. No test case of the plan covers a cancel during the close.
- **Step 5:** `withModelClosed` is no request to the model, so it does not start the 60 seconds again. When it leaves another model open, the 60 seconds of that model go on.
- **Step 8:** no helper in `:core:testing`. The session is one constructor line in each test class.
- **Step 8:** the two tests of `AiModelsViewModelTest` that expect a close after Use and Delete now load the model through the session first. The session does not close an engine that it did not load.
- **Step 9:** the private `attempt` of `GenerateRecipe` became `toResult`, which only reads a reply. With the settings, `attempt` would have had seven parameters.
- **Step 10:** `FakeModelEngine.loadIgnoresCancellation` is removed. The session never stops a load, so no test needs it.
- **Step 12:** `BenchmarkStates.kt` is not changed. The two new states are written in their tests.
- **Step 13:** the tests of `MainViewModelTest` that ran without `runTest` now use it, because the session of the ViewModel needs `backgroundScope`.
- **Step 15:** the flow also checks "Loaded in" after the first run, and scrolls to "Saved to" at the end. "Run" is visible after a failed run too, so it alone does not show that the second run finished.
- **Step 17:** the builder ran the checks on the computer, and the tester ran the seven other flows. `model-benchmark.yaml` and `engine-reuse.yaml` did not run again at the end, because both ran once in step 16, one commit before the last one, which only renames a local variable. The pictures were compared once more on the last commit with `./gradlew verifyRoborazziDebug`, which the step does not name.
