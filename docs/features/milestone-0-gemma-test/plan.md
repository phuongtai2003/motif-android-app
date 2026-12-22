# Milestone 0: Gemma speed and quality test plan

Status: Approved

Approved by the developer on 21 December 2026, with decision 1 and both extras. The phone for the run is the attached vivo V2352A (Snapdragon 8s Gen 3, Android 16, 12 GB memory).

## Approach

- The model sits behind one small interface, `ModelEngine`, in a new `:domain:generation` module. `:data:generation` implements it with LiteRT-LM. This is the only code that needs a phone.
- Everything else is pure Kotlin and is tested on the computer with a fake engine: the prompt, the reply parser, the recipe validator, the retry, the timing and the PASS or FAIL gate.
- Two use cases hold the logic. `GenerateRecipe` makes one recipe, with one retry. `RunModelBenchmark` loads the model, makes 10 recipes, saves the result and closes the model.
- The screen is a new feature, `:feature:benchmark`, built like Feed and Detail. Feed shows its entry in debug builds only.
- The prompt, parser and validator are the ones Milestones 5 and 6 will use, so a later run measures the same code.

Paths below use `K` for `src/main/kotlin/dev/taiphuong/motif` and `T` for `src/test/kotlin/dev/taiphuong/motif`.

## Architecture

```mermaid
flowchart TD
    app[":app<br/>changed"]
    feedImpl[":feature:feed:impl<br/>changed: debug-only entry"]
    benchApi[":feature:benchmark:api<br/>NEW: BenchmarkNavKey"]
    benchImpl[":feature:benchmark:impl<br/>NEW: screen, ViewModel"]
    domGen[":domain:generation<br/>NEW: ModelEngine, prompt, parser,<br/>GenerateRecipe, RunModelBenchmark"]
    domDesign[":domain:design<br/>changed: Recipe, TemplateManifest,<br/>validateRecipe, contrast"]
    dataGen[":data:generation<br/>NEW: LiteRtModelEngine,<br/>FileBenchmarkRepository"]
    testing[":core:testing<br/>changed: FakeModelEngine,<br/>FakeBenchmarkRepository"]
    litert(["LiteRT-LM 0.21.0<br/>NEW library"])

    app --> feedImpl
    app --> benchImpl
    app --> dataGen
    feedImpl --> benchApi
    benchImpl --> benchApi
    benchImpl --> domGen
    domGen --> domDesign
    dataGen --> domGen
    dataGen --> litert
    testing --> domGen
```

## Main flow

```mermaid
sequenceDiagram
    actor Dev as Developer
    participant VM as BenchmarkViewModel
    participant Run as RunModelBenchmark
    participant Gen as GenerateRecipe
    participant Eng as ModelEngine
    participant Repo as BenchmarkRepository

    Dev->>VM: tap Run
    VM->>Run: invoke(settings)
    Run->>Eng: load(settings)
    alt GPU starts
        Eng-->>Run: Loaded(GPU)
    else GPU fails, CPU starts
        Eng-->>Run: Loaded(CPU, gpuError)
    else both fail
        Eng-->>Run: Failed(reason, detail)
        Run-->>VM: Failed. Nothing is saved
    end
    Run-->>VM: ModelLoaded(loadMillis, backend)
    loop 10 fixed requests, one at a time
        Run->>Gen: invoke(request, templates, seed)
        Gen->>Eng: reply(prompt)
        Eng-->>Gen: text
        Gen->>Gen: parse, then validate
        opt not valid
            Gen->>Eng: reply(prompt + the error)
            Eng-->>Gen: text
            Gen->>Gen: parse, then validate
        end
        Gen-->>Run: Success or Failure
        Run-->>VM: RowFinished(time, valid, retry, repairs)
    end
    Run->>Repo: save(report)
    Repo-->>Run: file path
    Run-->>VM: Finished(summary, path)
    Run->>Eng: close()
```

Cancel, Back and going to the background all cancel the coroutine. `RunModelBenchmark` closes the engine in `finally`, and nothing is saved.

## Data and API

`:domain:design` (new types next to `Design`)

```kotlin
data class Recipe(
    val template: String,
    val title: String,
    val slots: Map<String, String>,
    val tokens: Map<String, TokenValue>, // only what the recipe sets. The template's defaults fill the rest
    val tags: List<String>,
)

/** A recipe as the model wrote it. Nothing is checked yet. */
data class RawRecipe(
    val template: String?,
    val title: String?,
    val slots: Map<String, String>,
    val tokens: Map<String, String>,
    val tags: List<String>,
)

sealed interface TokenValue {
    data class Color(val hex: String) : TokenValue   // #RRGGBB, checked in init
    data class Number(val value: Int) : TokenValue
    data class Option(val name: String) : TokenValue
}

sealed interface TokenSpec {
    data object Color : TokenSpec
    data class Number(val min: Int, val max: Int) : TokenSpec
    data class Option(val options: List<String>) : TokenSpec
}

/** The shared tokens of brief 6.2. In code until tokens.json arrives in Milestone 1. */
val sharedTokens: Map<String, TokenSpec>

data class SlotSpec(val maxLength: Int, val default: String)

data class TemplateManifest(
    val id: String,
    val component: String,
    val styles: List<String>,
    val slots: Map<String, SlotSpec>,
    val tokens: Map<String, TokenValue>, // the defaults. Also says which tokens the template uses
)

fun validateRecipe(raw: RawRecipe, templates: List<TemplateManifest>): ValidationResult

sealed interface ValidationResult {
    data class Valid(val recipe: Recipe, val repairs: List<String>) : ValidationResult
    data class Invalid(val error: String) : ValidationResult
}
```

`:domain:generation` (new)

```kotlin
/** The model on this phone. Only one is loaded at a time. */
interface ModelEngine {
    fun modelFile(): ModelFileStatus
    suspend fun load(settings: EngineSettings): EngineLoadResult   // tries the GPU, then the CPU
    suspend fun reply(prompt: String, seed: Int, jsonSchema: String? = null): EngineReply // one new conversation per call
    suspend fun close()                                            // safe when nothing is loaded
}

data class EngineSettings(
    val maxOutputTokens: Int = 512,
    val temperature: Double = 1.0,
    val topK: Int = 64,
    val topP: Double = 0.95,
    val multiTokenPrediction: Boolean = false,
    val jsonFormat: Boolean = false, // send a JSON schema with every request (AC-17)
)

/** What the library measured for one reply. Null when it can't tell (AC-16). */
data class ReplyStats(val outputTokens: Int, val tokensPerSecond: Double, val firstTokenMillis: Long)

enum class Backend { GPU, CPU }
enum class FailureReason { MODEL_MISSING, OUT_OF_MEMORY, INVALID_OUTPUT, UNKNOWN }

sealed interface ModelFileStatus {
    data class Found(val path: String, val name: String, val sizeBytes: Long) : ModelFileStatus
    data class Missing(val expectedPath: String) : ModelFileStatus
}
sealed interface EngineLoadResult {
    data class Loaded(val backend: Backend, val gpuError: String?) : EngineLoadResult
    data class Failed(val reason: FailureReason, val detail: String) : EngineLoadResult
}
sealed interface EngineReply {
    data class Text(val text: String, val stats: ReplyStats?) : EngineReply
    data class Failed(val reason: FailureReason, val detail: String) : EngineReply
}

data class GenerationRequest(
    val component: String,
    val styles: List<String>,
    val theme: String,
    val tone: String,
    val userPrompt: String? = null,
    val recentTitles: List<String> = emptyList(),
)

sealed interface GenerationResult {
    // reply and stats belong to the last attempt
    data class Success(val recipe: Recipe, val usedRetry: Boolean, val repairs: List<String>, val reply: String, val stats: ReplyStats?) : GenerationResult
    data class Failure(val reason: FailureReason, val detail: String, val usedRetry: Boolean, val reply: String, val stats: ReplyStats?) : GenerationResult
}

fun buildRecipePrompt(request: GenerationRequest, templates: List<TemplateManifest>): String  // brief 7.5
fun buildRetryPrompt(firstPrompt: String, error: String): String
fun buildRecipeSchema(templates: List<TemplateManifest>): String  // JSON schema of one recipe, for ResponseFormat.json
fun parseRecipe(reply: String): ParseResult   // Parsed(raw: RawRecipe) or Failed(error: String)

data class BenchmarkRow(
    val number: Int, val millis: Long, val valid: Boolean, val usedRetry: Boolean,
    val repairs: Int, val error: String?, val reply: String, val stats: ReplyStats?,
)
data class BenchmarkSummary(
    val validCount: Int, val retryCount: Int, val slowestMillis: Long, val medianMillis: Long, val passed: Boolean,
)
data class BenchmarkReport(
    val modelFile: ModelFileStatus.Found, val backend: Backend, val gpuError: String?,
    val settings: EngineSettings, val loadMillis: Long, val rows: List<BenchmarkRow>, val summary: BenchmarkSummary,
)
fun summarize(rows: List<BenchmarkRow>): BenchmarkSummary

sealed interface BenchmarkProgress {
    data object LoadingModel : BenchmarkProgress
    data class ModelLoaded(val loadMillis: Long, val backend: Backend, val gpuError: String?) : BenchmarkProgress
    data class RowFinished(val row: BenchmarkRow) : BenchmarkProgress
    data class Finished(val report: BenchmarkReport, val savedPath: String) : BenchmarkProgress
    data class Failed(val reason: FailureReason, val detail: String) : BenchmarkProgress
}

interface BenchmarkRepository {
    /** Saves the report and returns the path of the new file. */
    suspend fun save(report: BenchmarkReport): String
}

// Package ...domain.generation.usecase. It holds use case classes only (a Konsist rule).
class GenerateRecipe @Inject constructor(engine: ModelEngine) {
    suspend operator fun invoke(
        request: GenerationRequest, templates: List<TemplateManifest>, seed: Int, jsonFormat: Boolean = false,
    ): GenerationResult
}
class RunModelBenchmark @Inject constructor(engine: ModelEngine, generateRecipe: GenerateRecipe, repository: BenchmarkRepository) {
    operator fun invoke(settings: EngineSettings): Flow<BenchmarkProgress>
}
```

Presentation

```kotlin
@Serializable data object BenchmarkNavKey : NavKey                         // :feature:benchmark:api
fun EntryProviderScope<NavKey>.benchmarkEntry(navigator: Navigator)        // :feature:benchmark:impl

internal class BenchmarkViewModel   // MVVM, 5 actions:
    // refreshModelFile(), setMultiTokenPrediction(on: Boolean), setJsonFormat(on: Boolean), run(), cancel()

fun EntryProviderScope<NavKey>.feedEntry(navigator: Navigator, showModelBenchmark: Boolean)  // changed
@Composable fun MotifApp(showDeveloperTools: Boolean)                                        // changed
```

Saved file. The shape only, with made-up values:

```json
{
  "savedAt": "2026-12-22T09:41:07+07:00",
  "device": { "model": "V2352A", "android": "16", "sdk": 36 },
  "modelFile": { "name": "gemma-4-E2B-it.litertlm", "bytes": 2481831936 },
  "backend": "GPU",
  "gpuError": null,
  "settings": { "maxOutputTokens": 512, "temperature": 1.0, "topK": 64, "topP": 0.95, "multiTokenPrediction": false, "jsonFormat": false },
  "loadMillis": 0,
  "rows": [
    { "number": 1, "millis": 0, "valid": true, "usedRetry": false, "repairs": 1, "error": null, "reply": "...",
      "outputTokens": 0, "tokensPerSecond": 0.0, "firstTokenMillis": 0 }
  ],
  "summary": { "valid": 0, "retried": 0, "slowestMillis": 0, "medianMillis": 0, "passed": false }
}
```

LiteRT-LM 0.21.0 signatures, read from the published library file on 21 December 2026. Read the official page again before writing `LiteRtModelEngine` (brief 7.2):

```
EngineConfig(modelPath, backend, visionBackend, audioBackend, maxNumTokens, maxNumImages, cacheDir, activationDataType, speculativeDecodingConfig)
Backend.GPU()   Backend.CPU()
Engine(config)  initialize()  isInitialized()  createConversation(ConversationConfig)  close()
ConversationConfig(systemInstruction, initialMessages, tools, samplerConfig, automaticToolCalling, channels, extraContext,
                   loraConfig, prefillPrefaceOnInit, maxOutputToken, thinkingConfig, enableResponseFormat, ...)
SamplerConfig(topK: Int, topP: Double, temperature: Double, seed: Int)
ThinkingConfig(enableThinking: Boolean, thinkingTokenBudget: Int)
Conversation.sendMessage(String): Message   sendMessageAsync(String): Flow<Message>   cancelProcess()   close()
Conversation.sendMessage(String, extraContext, repetitionPenaltyConfig, noRepeatNgramConfig, suppressTokensConfig,
                         maxOutputTokens: Int?, thinkingConfig, responseFormat: ResponseFormat): Message
ResponseFormat.json(schema: String)   ConversationConfig.enableResponseFormat   ExperimentalFlags.enableConversationConstrainedDecoding
ExperimentalFlags.enableBenchmark   Conversation.getBenchmarkInfo(): BenchmarkInfo
BenchmarkInfo: lastDecodeTokenCount, lastDecodeTokensPerSecond, timeToFirstTokenInSecond
SpeculativeDecodingConfig(mode: OFF | ON | ADAPTIVE)   ExperimentalFlags.enableSpeculativeDecoding
LiteRtLmJniException : RuntimeException
```

## Behavior

**Screen**
- The screen shows, from top to bottom: Back and the title, the model file (name and size, or the expected path and the `adb push` command), the "Multi-token prediction" and "JSON format" switches (both off at first), Run or Cancel, the load line (time and backend, plus the GPU error if the CPU was used), the rows, the summary and the path of the saved file.
- Run is off while the model file is missing and while a run is active. A second tap on Run does nothing.
- The model file is looked up again every time the screen comes to the front, so it appears after an `adb push` without restarting the app.
- The screen stays on while the model loads and while requests run.
- Colors come from `MaterialTheme`, panels are `GlassSurface`, and all text is in the module's `strings.xml`.

**Run**
- The 10 requests are a fixed list in `BenchmarkCases.kt`: "music player card" with 10 different mixes of theme, style and color tone. Styles and tones use the names of brief 6.8.
- Request number n uses seed n, so two runs with the same model and prompt can be compared.
- `recentTitles` holds the titles of the valid recipes made so far in this run.
- A row's time starts before the prompt is built and ends after validation. It covers the retry. Time is measured with a monotonic clock that tests can replace.
- When the engine fails during a request, that row is invalid with the error text, and the run goes on.
- PASS needs at least 8 valid rows and every row under 15,000 ms. A row of exactly 15,000 ms fails. The median of 10 rows is the mean of the 5th and 6th.
- The report is saved only when all 10 rows are finished.

**Recipe**
- Retry: once. The second prompt is the first prompt plus the error and a reminder to reply with one JSON object.
- Parser: remove code fences, then take the first complete JSON object. Braces inside strings don't count. A cut-off object fails with a clear error.
- Validator (brief 7.6): unknown template is invalid. Unknown tokens and slots are dropped. Numbers are rounded to whole numbers and clamped. A bad color or option falls back to the template's default. Slot text is trimmed, loses its line breaks and is cut to `maxLength`. A missing title falls back to the template's component name. Tags are made lowercase and cut to 4.
- Contrast: `text` against `surface` blended over `bg` with `surfaceAlpha` must reach 4.5 to 1. If it doesn't, `text` becomes near-black or near-white, whichever reads better.
- Every change the validator makes is one entry in `repairs`.
- The duplicate check of brief 7.6 is left out. It needs the database of Milestone 3.

**Engine**
- `LiteRtModelEngine` is a singleton. `load` closes any engine that is still open first. A mutex lets one call run at a time, and all calls run on `Dispatchers.IO`.
- Model file: `<external files>/models/gemma-4-E2B-it.litertlm` first, then `/data/local/tmp/motif/gemma-4-E2B-it.litertlm`. The second place is only for development and goes away in Milestone 5, when the app downloads the file.
- GPU first. If `initialize()` throws, close that engine, start the CPU, and keep the GPU error text.
- Thinking is off (`ThinkingConfig(false, 0)`), `maxOutputToken` is 512, and the sampler uses the settings and the seed.
- When the coroutine is cancelled during a reply, call `Conversation.cancelProcess()`. Never catch `CancellationException`.
- `LiteRtLmJniException` and `IllegalStateException` become `Failed` results. `OutOfMemoryError` becomes `OUT_OF_MEMORY`.
- The two `uses-native-library` lines for the GPU go in the manifest of `:data:generation`.
- Token speed (AC-16): turn on `ExperimentalFlags.enableBenchmark` before the engine starts and read `getBenchmarkInfo()` after each reply. If that throws or gives nothing, `stats` is null and the reply still counts.
- JSON format (AC-17): when `jsonSchema` is given, send it as `ResponseFormat.json(schema)` and set what the library needs for it (`enableResponseFormat`, `enableConversationConstrainedDecoding`). The schema names the template ids, the slots and the tokens of the given templates. It is experimental: an error becomes a `Failed` reply, never a crash.

**Lifecycle**
- Cancel, Back and the app going to the background cancel the run. Rotation doesn't: the entry skips the cancel when the activity is only changing configuration.
- After a cancel, the finished rows stay on screen and the state says cancelled.

**Debug only**
- `MainActivity` reads `ApplicationInfo.FLAG_DEBUGGABLE` and passes it down as `showDeveloperTools`. No `BuildConfig` is needed.
- `FeedScreen` gets `onModelBenchmarkClick: (() -> Unit)?`. `null` hides the entry.

**Notes for the build**
- Declarations in `:data:generation` and `:feature:benchmark:impl` are `internal`, except `benchmarkEntry`.
- Result types such as `GenerationResult` live in `domain.generation`, not in `domain.generation.usecase`.
- A Compose test of the loading state must stop the test clock, because the progress indicator never comes to rest.
- The two Feed screenshot baselines must not change.

## Steps

- [x] 1. Recipe types, shared tokens, validator and contrast in `:domain:design` (AC-7)
      Files: `domain/design/K/domain/design/Recipe.kt` (new), `TemplateManifest.kt` (new), `SharedTokens.kt` (new), `RecipeValidator.kt` (new), `Contrast.kt` (new), `domain/design/T/domain/design/RecipeValidatorTest.kt` (new), `ContrastTest.kt` (new)
      Check: `./gradlew :domain:design:test`
- [x] 2. New module `:domain:generation`: engine interface, request and result types, prompt, recipe schema and parser (AC-6, AC-7, AC-16, AC-17)
      Files: `settings.gradle.kts` (change), `gradle/libs.versions.toml` (change: `kotlinx-serialization-json`, `javax-inject`), `domain/generation/build.gradle.kts` (new), `domain/generation/K/domain/generation/ModelEngine.kt` (new), `GenerationRequest.kt` (new), `GenerationResult.kt` (new), `RecipePrompt.kt` (new), `RecipeParser.kt` (new), `domain/generation/T/domain/generation/RecipePromptTest.kt` (new), `RecipeParserTest.kt` (new)
      Check: `./gradlew :domain:generation:test`
- [x] 3. `GenerateRecipe` with one retry, and the fake engine (AC-6, AC-16, AC-17)
      Files: `domain/generation/K/domain/generation/usecase/GenerateRecipe.kt` (new), `core/testing/build.gradle.kts` (change), `core/testing/K/core/testing/FakeModelEngine.kt` (new), `domain/generation/T/domain/generation/usecase/GenerateRecipeTest.kt` (new)
      Check: `./gradlew :domain:generation:test`
- [x] 4. Benchmark types, the 10 cases, the summary and `RunModelBenchmark` (AC-2, AC-3, AC-4, AC-6, AC-8, AC-9, AC-10, AC-12, AC-13, AC-16, AC-17)
      Files: `domain/generation/K/domain/generation/Benchmark.kt` (new), `BenchmarkCases.kt` (new), `BenchmarkRepository.kt` (new), `usecase/RunModelBenchmark.kt` (new), `core/testing/K/core/testing/FakeBenchmarkRepository.kt` (new), `domain/generation/T/domain/generation/BenchmarkSummaryTest.kt` (new), `BenchmarkCasesTest.kt` (new), `usecase/RunModelBenchmarkTest.kt` (new)
      Check: `./gradlew :domain:generation:test :architecture-tests:test`
- [x] 5. New module `:data:generation`: LiteRT-LM engine, backend fallback, result file and Hilt module (AC-2, AC-3, AC-9, AC-11, AC-12, AC-13, AC-16, AC-17)
      Files: `settings.gradle.kts` (change), `gradle/libs.versions.toml` (change: `litertlm-android` 0.21.0), `data/generation/build.gradle.kts` (new), `data/generation/src/main/AndroidManifest.xml` (new), `data/generation/K/data/generation/LiteRtModelEngine.kt` (new), `BackendFallback.kt` (new), `FileBenchmarkRepository.kt` (new), `BenchmarkJson.kt` (new), `GenerationDataModule.kt` (new), `data/generation/T/data/generation/BackendFallbackTest.kt` (new), `BenchmarkJsonTest.kt` (new)
      Check: `./gradlew :data:generation:testDebugUnitTest :data:generation:assembleDebug :architecture-tests:test`
- [x] 6. New feature `:feature:benchmark`: nav key, state, ViewModel, screen and entry (AC-1, AC-2, AC-3, AC-5, AC-8, AC-10, AC-11, AC-12, AC-13, AC-17)
      Files: `settings.gradle.kts` (change), `feature/benchmark/api/build.gradle.kts` (new), `feature/benchmark/api/K/feature/benchmark/api/BenchmarkNavKey.kt` (new), `feature/benchmark/api/api/api.api` (new, from `updateKotlinAbi`), `feature/benchmark/impl/build.gradle.kts` (new), `feature/benchmark/impl/K/feature/benchmark/impl/BenchmarkEntry.kt` (new), `BenchmarkScreen.kt` (new), `BenchmarkViewModel.kt` (new), `BenchmarkUiState.kt` (new), `feature/benchmark/impl/src/main/res/values/strings.xml` (new), `feature/benchmark/impl/T/feature/benchmark/impl/BenchmarkViewModelTest.kt` (new), `BenchmarkScreenTest.kt` (new), `BenchmarkScreenScreenshotTest.kt` (new), `feature/benchmark/impl/src/test/resources/robolectric.properties` (new), `feature/benchmark/impl/src/test/screenshots/` (new baselines, light and dark)
      Check: `./gradlew :feature:benchmark:impl:testDebugUnitTest checkKotlinAbi`
- [x] 7. Wire it in: debug-only entry on Feed, the app's entry list and dependencies (AC-14, AC-15)
      Files: `feature/feed/impl/build.gradle.kts` (change), `feature/feed/impl/K/feature/feed/impl/FeedEntry.kt` (change), `FeedScreen.kt` (change), `feature/feed/impl/src/main/res/values/strings.xml` (change), `feature/feed/impl/T/feature/feed/impl/FeedScreenScreenshotTest.kt` (change), `FeedScreenTest.kt` (new), `app/build.gradle.kts` (change), `app/K/MotifApp.kt` (change), `app/K/MainActivity.kt` (change)
      Check: `./gradlew :feature:feed:impl:testDebugUnitTest verifyRoborazziDebug assembleDebug`
- [x] 8. Maestro flow and documents
      Files: `.maestro/model-benchmark.yaml` (new), `docs/project-overview.md` (change: new modules, how to push the model and pull the result), `docs/motif.md` (change: sections 5, 7.1, 7.2 and 7.3 match what was built and verified, plus "Progress" and "Still open"), `.claude/rules/conventions.md` (change: the `usecase` package holds use case classes only)
      Check: read the changed sections against the code
- [x] 9. Whole project check (AC-14, AC-15)
      Check: `./gradlew check assembleDebug verifyRoborazziDebug`. Then `aapt2 dump permissions app/build/outputs/apk/debug/app-debug.apk` shows no `INTERNET`, and after `./gradlew :app:processReleaseMainManifest` the merged release manifest has no `android:debuggable="true"`.
- [x] 10. Run on the attached phone (vivo V2352A)
      Install the debug APK, open "Model benchmark" once, and push the model with the command the screen shows. Run three times with both switches off, once with "Multi-token prediction" on, and once with "JSON format" on. Pull the `benchmarks/` folder into `docs/features/milestone-0-gemma-test/evidence/`.
      Check: the gate of brief section 11. Report the numbers whether it passes or not.

## Changes to the plan

Made during the build on 22 December 2026. All are small.

1. **`GenerationResult` fields** are `lastReply` and `lastStats`, not `reply` and `stats`. The new rule "no comments in code" removed the comment that said they belong to the last attempt, so the name says it.
2. **`BenchmarkRepository.save` returns `SaveResult`** (`Saved(path)` or `Failed(detail)`) instead of a path, and `BenchmarkProgress.Finished` carries it. A full disk or a missing external folder is an expected failure, so it is a sealed result, not an exception that would crash the screen.
3. **Multi-token prediction uses `EngineConfig.speculativeDecodingConfig`** (`SpeculativeDecodingMode.ON` or `OFF`). In LiteRT-LM 0.21.0 `ExperimentalFlags.enableSpeculativeDecoding` is deprecated with "Use EngineConfig.speculativeDecodingConfig instead". The docs page still shows the flag.
4. **The engine catches `RuntimeException`** (after rethrowing `CancellationException`) and `OutOfMemoryError`, not only `LiteRtLmJniException` and `IllegalStateException`, so an undocumented part (JSON format, benchmark info) can never crash the app.
5. **Konsist layer rule:** domain test files may also import `:core:testing`. The plan puts `FakeModelEngine` in `:core:testing` and `GenerateRecipeTest` in `:domain:generation`, and the old rule rejected that import in domain tests. Production domain files are checked as before.
6. **The `music_card_03` manifest** is in `BenchmarkCases.kt` from step 3 on, because `GenerateRecipeTest` uses it.
7. **The two `uses-native-library` lines** are in `:data:generation` as planned, but the LiteRT-LM library's own manifest already declares them. The merged manifest lists each twice, which is harmless.
8. **Repairs** use a plural string resource (lint `PluralsCandidate`).
9. **The example recipe in the prompt has its own design title**, "Tidal Glass" as in brief 6.7, instead of the first slot's default. With the two equal, the smoke run's replies left out the top-level title (9 of 10). This corrects the example to match the brief. No other prompt wording changed. `RecipePromptTest` checks that the example title differs from every slot value.
10. **Run after Cancel waits for the cancelled run to finish.** `Engine.initialize()` can't be interrupted, so a run cancelled during the load is still inside `load`. `BenchmarkViewModel.run()` now joins the previous job inside the new coroutine before it starts, so the old run's `close()` can't close the new engine. `FakeModelEngine` got `loadIgnoresCancellation` to reproduce it, and `BenchmarkViewModelTest` checks the order load, close, load, close.

## Test cases

Unit, UI and screenshot tests run on the computer. "Device" tests run on the attached phone.

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-1 | UI | Given a missing model file, then the screen shows the expected path and the `adb push` command, and Run is disabled | `BenchmarkScreenTest` |
| T-2 | AC-1 | unit | Given the engine reports `Missing`, when the ViewModel refreshes, then the state holds the expected path. When it reports `Found` on the next refresh, then Run is allowed | `BenchmarkViewModelTest` |
| T-3 | AC-2 | unit | Given a fake load that takes 3 s, when the benchmark runs, then it emits `LoadingModel`, then `ModelLoaded` with 3,000 ms and the backend | `RunModelBenchmarkTest` |
| T-4 | AC-2 | UI | Given the loading state, then a progress indicator and "Loading model" are shown. Given a loaded state, then the load time and the backend are shown | `BenchmarkScreenTest` |
| T-5 | AC-2 | device | Given the model on the phone, when Run is tapped, then the indicator keeps moving while the model loads and the app shows no "not responding" dialog | manual |
| T-6 | AC-3, AC-11 | unit | Given the GPU start throws, then the CPU is started and the GPU error text is kept. Given both throw, then the result is `Failed` with the last error | `BackendFallbackTest` |
| T-7 | AC-3 | unit + UI | Given the engine loads on the CPU with a GPU error, then the state and the screen show "CPU" and the error | `BenchmarkViewModelTest`, `BenchmarkScreenTest` |
| T-8 | AC-4 | unit | When the benchmark runs, then the engine gets exactly 10 first prompts, each naming `music_card_03`, never two at once, and each `RowFinished` arrives before the next prompt is sent | `RunModelBenchmarkTest` |
| T-9 | AC-4 | unit | The case list has 10 different requests, and the manifest matches brief 6.4 with every default inside the shared ranges | `BenchmarkCasesTest` |
| T-10 | AC-5 | UI | Given rows of each kind, then a row shows its number, seconds, valid or invalid, the retry mark, the repair count and the error text | `BenchmarkScreenTest` |
| T-11 | AC-6 | unit | Given a first reply that can't be parsed, then the second prompt contains the error, and a valid second reply gives `Success` with `usedRetry`. Given two bad replies, then `Failure(INVALID_OUTPUT)`. Given another template id, then the retry names that error. The engine is never asked a third time | `GenerateRecipeTest` |
| T-12 | AC-6 | unit | Given replies that take 2 s each and a retry, then the row's time is 4,000 ms | `RunModelBenchmarkTest` |
| T-13 | AC-7 | unit | Code fences, text before and after, braces inside strings and two objects in a row all give the first object. A cut-off object and a reply with no object fail with a clear error | `RecipeParserTest` |
| T-14 | AC-7 | unit | Numbers are clamped, a bad color or option uses the default, unknown tokens and slots are dropped, slot text is trimmed and cut, and each change adds one repair. An unknown template is invalid | `RecipeValidatorTest` |
| T-15 | AC-7 | unit | Text with low contrast becomes near-black or near-white, whichever reads better. Text with enough contrast is not changed | `ContrastTest`, `RecipeValidatorTest` |
| T-16 | AC-6 | unit | The prompt names the template id, the slots with their maximum length, each token with its range, the titles to avoid and one example recipe | `RecipePromptTest` |
| T-17 | AC-8 | unit | 8 valid rows under 15 s pass. 7 valid rows fail. 10 valid rows with one at 15,000 ms fail. The valid count, retry count, slowest and median are right | `BenchmarkSummaryTest` |
| T-18 | AC-8 | UI | Given a finished state, then the summary shows the valid count, the retry count, the slowest and median time, and PASS or FAIL | `BenchmarkScreenTest` |
| T-19 | AC-9 | unit | The JSON holds the date, phone model, Android version, model file name and size, backend, settings, load time, every row and the summary | `BenchmarkJsonTest` |
| T-20 | AC-9 | unit | After the 10th row the report is saved exactly once, and `Finished` carries the path. The ViewModel shows the path | `RunModelBenchmarkTest`, `BenchmarkViewModelTest` |
| T-21 | AC-9 | device | After a run, a file with a time-stamped name is in `benchmarks/`, `adb pull` gets it, and its numbers match the screen | manual |
| T-22 | AC-10 | unit | Given a run cancelled after 3 rows, then the engine is closed once, nothing is saved, and the ViewModel keeps the 3 rows and says cancelled | `RunModelBenchmarkTest`, `BenchmarkViewModelTest` |
| T-23 | AC-10 | device | Cancel stops the run within about 2 seconds. Pressing Home during a run cancels it. Rotating the phone doesn't | manual |
| T-24 | AC-11 | unit + UI | Given the load fails, then the state and the screen show the reason, Run is allowed again, and nothing is saved | `BenchmarkViewModelTest`, `BenchmarkScreenTest` |
| T-25 | AC-12 | unit | Given the switch is on, then `load` gets `multiTokenPrediction = true`, and the report and the JSON record it | `BenchmarkViewModelTest`, `RunModelBenchmarkTest`, `BenchmarkJsonTest` |
| T-26 | AC-12 | device | A run with the switch on finishes, and its file records the switch | manual |
| T-27 | AC-13 | unit | Two runs in a row call `load` twice and `close` twice, with a `close` between the two loads. `run()` during a run starts nothing | `RunModelBenchmarkTest`, `BenchmarkViewModelTest` |
| T-28 | AC-14 | build | The debug APK has no `INTERNET` permission | step 9 command |
| T-29 | AC-15 | UI + build | Given no click handler, then Feed shows no "Model benchmark". Given one, then it shows it and a tap calls it. The merged release manifest is not debuggable | `FeedScreenTest`, step 9 command |
| T-30 | AC-2, AC-4, AC-8, AC-9 | e2e | Open the app, tap "Model benchmark", tap Run, wait up to 5 minutes for PASS or FAIL, then the saved path is visible | `.maestro/model-benchmark.yaml` |
| T-31 | look | screenshot | The finished screen in light and in dark mode | `BenchmarkScreenScreenshotTest` |
| T-32 | rules | architecture | The Konsist rules and the ABI check pass with the new modules. The two Feed baselines are unchanged | `./gradlew check verifyRoborazziDebug` |
| T-33 | the gate | device | On the attached phone, with both switches off, at least 8 of 10 recipes are valid and each takes under 15 seconds | manual, step 10 |
| T-34 | AC-16 | unit | Given the engine reports stats, then the row and the JSON hold the token count, tokens a second and time to first token. Given it reports none, then the fields are null and the row is still valid | `RunModelBenchmarkTest`, `BenchmarkJsonTest` |
| T-35 | AC-16 | device | The rows of a saved file from the phone hold the three numbers, or the report says why the library gave none | manual, step 10 |
| T-36 | AC-17 | unit | The schema names the template id, every slot and every token of the template. Given the switch is on, then every `reply` call gets the schema and the report records the switch. Given it is off, then no call gets a schema | `RecipePromptTest`, `GenerateRecipeTest`, `RunModelBenchmarkTest`, `BenchmarkViewModelTest`, `BenchmarkJsonTest` |
| T-37 | AC-17 | device | A run with "JSON format" on finishes without a crash, and its file records the switch. Its valid count and times are reported next to a run with the switch off | manual, step 10 |

## Decisions to check

All were accepted with the approval on 21 December 2026.

1. **A use case instead of the `DesignGenerator` interface.** Brief 7.1 has `DesignGenerator` as an interface in domain, with `GemmaDesignGenerator` in data and a `FakeDesignGenerator`. This plan puts only the model behind an interface (`ModelEngine`) and makes `GenerateRecipe` a class in domain. Two reasons. `preferences.md` says a use case is a class in domain, not an interface with an implementation in data. And the prompt, the parser and the retry are plain logic, so they can be tested on the computer and a fake engine is all that tests and previews need. The cost: the prompt builder and the JSON parser move from `data/generation` to `domain/generation`, and sections 5 and 7.1 of the brief change.
2. **The feature is called `benchmark`** and is a module of its own. Its entry sits on Feed in debug builds only. It can move to Settings when Settings exists.
3. **Token numbers are whole numbers.** A decimal from the model is rounded.
4. **Each request has a fixed seed**, its own number. Runs can be compared, but one run says less about how much the model varies.
5. **The saved file keeps every raw reply.** The screen doesn't show them. Without a renderer, reading them is the only way to judge the quality of a valid recipe.
6. **A second place for the model file,** `/data/local/tmp/motif/`, in case `adb push` into the app's folder is refused on this phone. It goes away in Milestone 5.
7. **A missing title or bad tags are repaired,** not rejected. Only an unknown template or unreadable JSON makes a recipe invalid.
8. **Background cancels the run, rotation doesn't.**

## Extras

Both come from reading the library file. Neither is in the brief or in the docs. The developer said yes to both, and they are part of the steps above (AC-16 and AC-17).

- **Extra 1: token speed in the saved file.** Each row would also record the output token count, tokens a second and time to first token, from `Conversation.getBenchmarkInfo()`. Gain: a slow row can be explained (long reply or slow model), and two models can be compared by speed, not only by total time. Cost: three optional fields, about 20 lines in the engine, one more test. If the call fails on the phone, the fields stay empty.
- **Extra 2: a "JSON format" switch.** When on, each request carries a JSON schema of the recipe (`ResponseFormat.json`), so the library only lets the model write matching JSON. Gain: Milestone 0 shows whether this removes invalid replies and what it costs in speed, which decides how much Milestones 5 and 6 lean on the retry. Cost: a schema builder with its test, one more switch, one more setting in the file. It is experimental and can't be tried before the phone run. It is off by default, and an error shows as an invalid row.

## Needs approval

- **New library:** `com.google.ai.edge.litertlm:litertlm-android:0.21.0`, named in the brief. It brings LiteRT 2.5.0, Gson 2.14.0 and `kotlin-reflect` 2.4.0, and adds about 10 MB of native code for each ABI.
- **New artifact:** `org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0`, the same version as the serialization core already in the catalog.
- **New artifact:** `javax.inject:javax.inject:1`, for `@Inject` in pure Kotlin domain modules.
- **Build:** four new modules in `settings.gradle.kts` and one new ABI dump.
- Nothing here is hard to undo. No stored data changes.

## Risks

- **Maestro is not installed.** T-30 can't run until it is. The other device tests run on the attached phone by hand or through `adb`.
- **The phone may be slower than the gate allows.** The published numbers are for a Galaxy S26 Ultra, and this phone has a Snapdragon 8s Gen 3. If the gate fails, the next things to try are the multi-token switch and a shorter prompt. Step 10 reports the numbers either way.
- **The engine code only runs on the phone.** The signatures were read from the library file, but how it behaves was not seen. `LiteRtModelEngine` stays small, and everything around it is tested with the fake.
- **A GPU failure might crash the app instead of throwing.** Then the fallback can't catch it. If that happens on the phone, add a "CPU only" switch and report it.
- **`adb push` into the app's folder may be refused.** Then push to `/data/local/tmp/motif/` (decision 6).
- **Release builds:** the library ships no R8 rules. Milestone 0 runs in debug only. Keep rules for a release build belong to Milestone 5.
- **Lint may warn about 16 KB page alignment** of the native library. If it does, the warning is reported, not hidden.
- **A warm phone is slower.** Step 10 runs three times and keeps all three files.
