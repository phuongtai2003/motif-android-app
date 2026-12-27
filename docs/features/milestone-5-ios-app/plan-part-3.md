# Milestone 5, part 3: the models on iOS, plan

Status: Approved

Part 3 of `parts.md`. It completes AC-29, AC-30 and AC-32. It shows AC-11 and AC-27 for the model code, before their part. The Android app keeps its behavior, its stored files and its screens. The iOS app still has no screen of its own: it shows one more line of text from shared code.

## Gate G2: passed

Tried on 27 December 2026 in a throwaway Gradle project with copies of the real modules, outside the build of Motif. The outputs are in `evidence/part-3/gate-g2/`, with a `README.md` that names each file. The evidence folder is not in git, so the numbers that matter are here.

| Question | Answer | Evidence |
|---|---|---|
| Does the engine load Gemma 4 E2B in the iOS simulator and answer once? | **Yes, at the first try.** The C library `CLiteRTLM` of LiteRT-LM v0.21.0, called from Kotlin through cinterop, CPU backend, Kotlin 2.4.21. First load 3530 ms, reply "Blue" in 485 ms. Second load 203 ms, because the engine wrote a cache | `01`, README |
| Does a real recipe prompt give a valid recipe? | **10 of 10 valid, 0 retries,** with the real `RunModelBenchmark`, `ModelSession`, `GenerateRecipe` and the real prompt of `music_card_03`. Slowest 4496 ms, median 2917 ms, about 32 tokens per second. A second run: 10 of 10, median 2853 ms | `05`, `05b` |
| The download | 100,604,215 bytes, SHA-256 equal to the pinned `1bc82b9f…c7fa5ec5`. The Swift package was not needed | README |
| Kotlin | 2.4.21 for everything. 2.5.0 was not tried and nothing needs it | |

What the probe found, and the plan now knows:

- **The library.** A dynamic framework, C API 1.2.0, smallest iOS 15.0, with the slices `ios-arm64` (51.2 MB) and `ios-arm64-simulator` (47.5 MB). `:shared` is a static framework, so the app itself has to link `CLiteRTLM` and to copy it into its `Frameworks` folder. The probe app did both, started on the iPhone 18 Pro simulator, loaded the model and answered. The debug app is 52.7 MB, of which the library is 46.25 MB (`08`, `09`).
- **The API** (`00`). Engine settings take the model path, a backend as text (`"cpu"`, `"gpu"`), a cache folder, the token limit and a benchmark switch. A conversation takes a sampler (top K, top P, temperature, seed), the limit of output tokens, the thinking switch and a JSON schema constraint. A message goes in as JSON and the reply comes back as JSON, in one blocking call. `litert_lm_conversation_cancel_process` ends a running reply. The numbers of a reply come from `litert_lm_conversation_get_benchmark_info`. The last error is a text of the thread.
- **The GPU backend kills the process in the simulator** (signal 11, two runs of two, `06`). No error comes back, so the fallback of Android (GPU, then CPU) can't work there. See decision 2.
- **Cancel works** (`05`). A reply that is cancelled after 1500 ms ends at 1521 ms. Without the cancel it takes 16342 ms. The next reply works. The header says that calls on one handle must not overlap, and the cancel call does overlap with the blocking send. It worked in the one try.
- **The cache.** The engine writes `gemma-4-E2B-it.litertlm_<numbers>.xnnpack_cache`, **788,412,736 bytes**, into the cache folder at the first load. The folder must exist, or the load fails with `INVALID_ARGUMENT` (`05a`). The name starts with the file name and `_`, as on Android, so `ModelFiles.delete` removes it with the same rule.
- **Memory** (`07`). After one load and one reply the app has a footprint of 328 MB. The resident size is 2013 MB, because the model file is mapped.
- **The log** (`05`, `08b`). The library writes one warning to the error stream ("NPU accelerator could not be loaded"). In the system log of the app there is no line of the library, and no prompt or reply.
- **`model_sync.h`** is a downloader: the app gives it a callback that fetches byte ranges. The plan binds only `engine.h`, `conversation.h` and `error_reporter.h`, so Kotlin can't name it. The binary imports `socket`, `connect`, `getaddrinfo`, `send` and `recv`. Nothing shows that it connects. The security tester looks.
- **Kotlin/Native refuses the real files** (`02`): 279 errors for the 16 files that are not pure Kotlin. They are `java.io.File`, `java.security.MessageDigest`, `java.net`, `java.time`, `android.*`, WorkManager, `Dispatchers.IO` and the file functions of DataStore for Android. With okio and small functions per platform, the shared forms compile for iOS and for Android (`11`, `probe-files/commonMain/`).
- **DataStore 1.3.0 works on iOS** (`03`), with `PreferenceDataStoreFactory.createWithPath`. It brings okio 3.17.0, which the Android app already holds. The real stores work. A store that can't write returns `false` and does not throw, as on Android.
- **SHA-256 with okio is correct and slow in a debug binary** (`03`): 49.5 seconds for the 2.48 GB file, about 50 MB per second. See the risks.
- **The simulator reports the Mac** (`03`): 194 GB free and 32 GB of memory. So the test of the "Recommended" table gives the memory as a number.
- **The backup flag** (`03`). `NSURLIsExcludedFromBackupKey` on a folder: `false`, set, then `true`. A file in the folder reports `false` for itself. iOS leaves out what is in a folder with the flag. So the flag goes on folders, never on a file that is replaced at each write.
- **`NSURLSession` does what `ModelTransfer` does** (`04`, `04b`): a new download, a resume with `Range`, a server that ignores the range, a connection that ends early, a redirect that keeps the range, 403, a chunked reply, a reply that stops, no reply, a file that is already complete and a stop from the caller. It adds two headers by itself: `Accept: */*` and `Accept-Language` with the languages of the device. No cookie. The address `http://127.0.0.1` worked in the test binary with no setting.
- **A test can start its own server** with posix sockets (`10`). A resume against it was complete and intact.
- **The model list works as a generated Kotlin constant** (`11`): a Gradle task writes the JSON into a constant, and the test binary reads all five models with no bundle. Compose resources were not tried. See decision 5.
- **A test reaches a file of the Mac.** The simulator test runs with `xcrun simctl spawn --standalone` and needs no booted simulator. It reads the model from `models/` of the checkout, so nothing is copied. A variable `SIMCTL_CHILD_X` of the shell reaches the test as `X`.
- **A module can call `withHostTest` only once.** The plugin `motif.shared.library` calls it, so the plugin has to set `isIncludeAndroidResources` for the Robolectric tests.
- **`SharedCodeRulesTest` asks for a platform name in every file outside `commonMain`.** So each file that stays for Android gets the ending `.android.kt`. The classes keep their names.

## Approach

`:data:generation` becomes a shared module in small steps. First its files move and no line changes. Then the files that hold rules (files, check, stores, list, download run, repository) go to `commonMain`, one group per pull request, with okio in place of `java.io`. What needs a platform stays a small file per platform: the connection, the engine, the folders, the numbers of the device and the WorkManager parts.

The tests of today move to `commonTest` with their code, so the same test runs on the computer and on the iOS simulator. That is the proof of AC-29. Tests that need Android (WorkManager, Robolectric, the notification) stay in `androidHostTest`, unchanged, and guard the behavior of Android.

The engine for iOS is one Kotlin file that calls the C library. A Gradle task fetches the library, checks its SHA-256 and unpacks it. The benchmark of AC-30 is a simulator test with the real engine and the model file of the Mac.

Why this way: each step is small, and the tests that exist say at each step that Android did not change. The other way, one copy of the code for iOS, would give two forms of the download rules.

## Architecture

```mermaid
flowchart TB
    subgraph common["data/generation, commonMain"]
        repo["HuggingFaceModelRepository"]
        run["DownloadRun (new, from the worker)"]
        files["ModelFiles, ModelFileCheck (okio)"]
        stores["ModelChoiceStore, RunHistoryStore"]
        list["ModelCatalog + generated list"]
        transferApi["ModelTransfer (interface, results, reply rules)"]
        jobsApi["DownloadJobs (interface)"]
        bench["FileBenchmarkRepository, BenchmarkJson"]
    end
    subgraph android["androidMain (changed only where named)"]
        aTransfer["HttpModelTransfer"]
        aJobs["WorkManagerDownloadJobs, ModelDownloadWorker, DownloadNotification"]
        aEngine["LiteRtModelEngine (unchanged)"]
        aDevice["AndroidDevice: folders, StatFs, memory, DataStore files"]
        aKoin["GenerationDataModule.android.kt"]
    end
    subgraph ios["iosMain (new)"]
        iTransfer["UrlSessionModelTransfer"]
        iJobs["CoroutineDownloadJobs"]
        iEngine["LiteRtModelEngine, C library by cinterop"]
        iDevice["IosDevice: folders, backup flag, free space, memory, DataStore files"]
        iKoin["GenerationDataModule.ios.kt"]
    end
    lib["CLiteRTLM.xcframework, fetched and checked by Gradle (new)"]
    app["iosApp: links and embeds CLiteRTLM (changed)"]
    repo --> jobsApi --> run --> transferApi
    run --> files
    aTransfer -.-> transferApi
    iTransfer -.-> transferApi
    aJobs -.-> jobsApi
    iJobs -.-> jobsApi
    iEngine --> lib
    app --> lib
```

## Main flow

A download on iOS, with its most important failure.

```mermaid
sequenceDiagram
    participant R as HuggingFaceModelRepository (shared)
    participant J as CoroutineDownloadJobs (iOS)
    participant D as DownloadRun (shared)
    participant T as UrlSessionModelTransfer (iOS)
    participant F as ModelFiles + file check (shared)
    R->>R: enough space? (DownloadSpace)
    R->>J: start(model)
    J->>J: remember the active download
    loop one run, then a wait, until Installed or Failed
        J->>D: run(model)
        D->>D: file ready? enough space? loaded more than 3 times the size?
        D->>T: download(info, partial file, listener)
        T-->>D: Complete, Interrupted, NoNetwork, Refused or ServerError
        alt Complete
            D->>F: SHA-256 of the partial file
            alt sum is right
                D->>F: install (rename into "models")
                D-->>J: Installed
            else sum is wrong
                D->>F: delete the partial file
                D-->>J: Failed(CheckFailed), at once, no second load
            end
        else Interrupted with progress
            D-->>J: TryAgain
        else Interrupted without progress
            D-->>J: TryAgain, or Failed(ServerError) at the tenth such run in a row
        else NoNetwork
            D-->>J: NoNetwork, not counted. J waits 10 seconds
        else Refused or ServerError
            D-->>J: Failed(NoAccess) or Failed(ServerError)
        end
    end
    J->>J: forget the active download, report a failure to DownloadFailures
    J-->>R: state of the job (flow)
```

## Data and API

New or changed declarations. Everything is `internal`, as today.

```kotlin
// commonMain/ModelTransfer.kt
internal interface ModelTransfer {
    suspend fun download(info: ModelInfo, partialFile: Path, listener: TransferListener): TransferResult
}
internal expect fun modelTransfer(
    baseAddress: String,
    readTimeout: Duration,
    replyTimeout: Duration,
    timeSource: TimeSource,
): ModelTransfer
internal fun interface TransferListener {
    suspend fun onProgress(savedBytes: Long)
    fun onReceived(newBytes: Int) = Unit
}
internal sealed interface TransferResult   // Complete, Interrupted, NoNetwork (new, only iOS returns it), Refused, ServerError
internal data class ReplyHead(val status: Int, val contentLength: Long, val contentRange: String?, val hasTransferEncoding: Boolean)
internal fun ReplyHead.startFor(info: ModelInfo, savedBytes: Long): ReplyStart

// commonMain/DownloadJobs.kt
internal interface DownloadJobs {
    suspend fun start(id: ModelId)
    suspend fun stop(id: ModelId)
    suspend fun resumeCutOffDownloads()
    fun state(id: ModelId): Flow<DownloadJobState>
}

// commonMain/DownloadRun.kt, one run of a download: the rules that ModelDownloadWorker holds today
internal class DownloadRun(files: ModelFiles, space: DownloadSpace, transfer: ModelTransfer, runHistory: RunHistoryStore) {
    suspend fun run(info: ModelInfo, isFirstRunOfJob: Boolean, show: suspend (DownloadJobState) -> Unit): RunEnding
}
internal sealed interface RunEnding   // Installed, TryAgain, Failed(reason), as today, and NoNetwork (new)

// iosMain/ActiveDownloadStore.ios.kt
internal class ActiveDownloadStore(dataStore: DataStore<Preferences>) {
    suspend fun remember(id: ModelId)
    suspend fun forget(id: ModelId)
    suspend fun read(): ModelId?
}

// commonMain, constructors without a Context
internal class ModelFiles(cacheFolder: () -> Path? = { null }, filesFolder: () -> Path, fileSystem: FileSystem = FileSystem.SYSTEM)
internal suspend fun Path.isIntactFileOf(info: ModelInfo, fileSystem: FileSystem = FileSystem.SYSTEM): Boolean
internal class ModelChoiceStore(dataStore: DataStore<Preferences>)
internal class RunHistoryStore(dataStore: DataStore<Preferences>)
internal class DownloadSpace(freeBytes: () -> Long)
internal class PhoneMemory(totalBytes: () -> Long)
internal class FileBenchmarkRepository(benchmarksFolder: () -> Path, device: () -> DeviceInfo, now: () -> SaveTime)
internal expect val ioDispatcher: CoroutineDispatcher

// iosMain/LiteRtModelEngine.ios.kt
internal class LiteRtModelEngine(cacheFolder: () -> Path) : ModelEngine
```

`start` and `stop` are `suspend` and return when the operation is done, as today: `deleteModel` of the repository stops the job and then deletes the files. `resumeCutOffDownloads` is today's `startWorkManagerToRescheduleCutOffDownloads`, which is not `suspend`. It becomes `suspend` because iOS reads a store there. `DownloadRun.run` counts the received bytes of one run in a local value, as one worker object does today. The builder reads `DownloadJobs.kt` and `ModelDownloadWorker.kt` first and keeps their names.

Folders on iOS:

| What | Folder | Backup |
|---|---|---|
| Model files and `.part` files | `Library/Application Support/models/` | Flag on the folder |
| DataStore files `models.preferences_pb`, `run_history.preferences_pb` (it also holds the key `active_download` of iOS) | `Library/Application Support/datastore/` | Flag on the folder |
| Benchmark results | `Library/Application Support/benchmarks/` | Flag on the folder |
| Cache of the engine | `Library/Caches/engine/` | iOS never backs up `Caches` |

The library on the Mac: `engine/ios/0.21.0/CLiteRTLM.xcframework/` at the root of the checkout, ignored by git, like `models/`.

## Behavior

- **Android stays whole.** Same classes at run time, same files: `files/models/`, `files/datastore/models.preferences_pb`, `files/datastore/run_history.preferences_pb`, the engine cache in the cache folder, the benchmark files in the external files folder. The class name `dev.taiphuong.motif.data.generation.ModelDownloadWorker` does not change, because WorkManager stores it for a waiting job. All 253 pictures and all ABI dumps stay as they are. The APK loses one file, the asset `models.json`, in pull request 3c: the list is then inside the code.
- **One connection file and one engine file per platform.** Android: `ModelTransfer.android.kt` and `LiteRtModelEngine.android.kt`. iOS: `ModelTransfer.ios.kt` and `LiteRtModelEngine.ios.kt`. The build has one more: the task that fetches the library.
- **The iOS engine** uses the CPU backend (decision 2), creates the cache folder before the load, sets the log level of the library to warning, logs only `Model loaded: <name>` and `Model closed: <name>`, and never a prompt or a reply. Sampler, token limit, thinking off and the JSON schema are set as on Android. Each reply runs in a new conversation. A cancel calls `litert_lm_conversation_cancel_process`, again every 100 ms until the reply has ended (step 44b), and then deletes the conversation. A close can fail and goes through `EngineClose` as on Android.
- **The iOS transfer** sends `User-Agent: Motif`, `Accept-Encoding: identity` and `Range`, with an ephemeral session: no cookie store and no cache. It writes only the bytes that the model still misses, and never more than the size in the list. It classifies a reply with the shared `ReplyHead.startFor`, the same rules as Android.
- **The iOS transfer reports progress as Android does:** at most once a second and once at the end, with the time source that the test gives.
- **A download on iOS runs while the app is in front** (decision 9). `CoroutineDownloadJobs` does what WorkManager does on Android:
  - **One job per model.** `start` does nothing when a job of the model runs, as `ExistingWorkPolicy.KEEP`. It looks the model up in the list, and an unknown id starts nothing.
  - **Runs and waits.** It calls `DownloadRun.run` again after each `TryAgain`. Before run number n+1 it waits n times 10 seconds, the linear backoff that Android asks WorkManager for (`MIN_BACKOFF_MILLIS` is 10 seconds). The state is `Waiting` during the wait, as an enqueued job on Android. The wait is a constructor value, and the job runs in the scope that it gets, so a test uses the virtual time of `runTest` and waits for nothing.
  - **No Wi-Fi.** After a run that ends as `RunEnding.NoNetwork` the state is `Waiting`, and the next run comes after a constant 10 seconds. Such a run does not raise the linear wait and has no last try. The state stays `Waiting` during the next run too, until that run saves new bytes, checks the file or ends in another way, so the card does not jump to `Transferring` every 10 seconds.
  - **Failures.** On `RunEnding.Failed` it calls `DownloadFailures.report`, as the worker does on Android.
  - **Stop.** `stop` cancels the job and returns only when its coroutine has ended (`cancelAndJoin`), so no late write brings the partial file back after `deleteModel`.
  - **The active download.** Today's run history can't say which download was started: it keeps `most_bytes`, `loaded_bytes` and `runs_without_progress`, and nothing clears them. So iOS gets `ActiveDownloadStore`, with the key `active_download` (the id of the model) in the DataStore file `run_history`, through the same DataStore object as `RunHistoryStore`. It is set in `start`, before the first run. It is cleared in `stop`, on `Installed` and on `Failed`. It stays when the app ends and during a wait. One key is enough, because the repository refuses a second download.
  - **After a restart** `resumeCutOffDownloads()` reads the key and starts that model again, with `isFirstRunOfJob = false`, so the limits go on counting. After a stop or a failure the key is gone and nothing starts. That is what AC-28 asks for. Part 7 shows it in the app, on the simulator.
- **Wi-Fi only on iOS too.** Android asks WorkManager for `NetworkType.UNMETERED`, and the card says "waiting for Wi-Fi" (`ModelState.WaitingForWifi`) while the job waits. On iOS the session of `UrlSessionModelTransfer` sets `allowsCellularAccess = false`, `allowsExpensiveNetworkAccess = false` (a personal hotspot counts as expensive) and `waitsForConnectivity = false`. When no allowed network is there, the task ends at once with an error that says so, and the transfer returns `TransferResult.NoNetwork`. `DownloadRun` ends with `RunEnding.NoNetwork`, which is not a run without progress, the job shows `DownloadJobState.Waiting`, and the shared `toModelState` makes `WaitingForWifi` of it, the same state as on Android. A refused connection, an unknown host, a lost connection and a timeout are `Interrupted`, as on Android. Low Data Mode is not refused (decision 15). **A simulator has no mobile network,** so this part shows only the three settings of the session, the result for made-up errors, and the state after `NoNetwork`. The real error on mobile data needs a real iPhone, and Milestone 5 has none.
- **The backup flag** is set each time the app builds its folders, so a folder that was made again has it.
- **Limits** stay in shared code, with the meaning of today. A run that is interrupted without progress is tried again, and the tenth such run in a row fails with `ServerError`. A run that ends as `NoNetwork` does not count. When the job has received more than 3 times the size of the file, it fails with `ServerError`: that stops a server that starts the file again and again. A file with a wrong SHA-256 is deleted and fails with `CheckFailed` at once. It is never loaded again by itself. 500 MB spare space, checked by the repository before the start and again inside each run. Blocks of 1 MiB for the check.
- **A ready file.** `ModelFiles.readyFile` asks today: is it a file, can it be read (`File.canRead()`), has it the size of the list. okio has no `canRead`. The shared form asks: is it a regular file, has it the size, and does it open for reading (it opens a source and closes it). That is the same answer for a file of the app, on Android too, and it costs one open per model each time the list is read. No test of today covers a file that can't be read, and this plan adds none.
- **The benchmark test skips itself** when the variable `MOTIF_MODEL` is not set, so `./gradlew check` passes on a Mac without the model file. A skipped test proves nothing: the proof of AC-30 is the output with the ten rows and the saved file.

## Steps

Line counts are from `git diff -M --stat`. A moved file counts 0. Pull request 3b only moves. In the later pull requests a file that goes to `commonMain` moves in one commit and changes in the next, so the review shows the change alone. A pull request that grows past about 600 lines is split.

Rules for every builder and tester of this part:

- Read `.claude/rules/clean-code.md`, `.claude/rules/conventions.md` and `.claude/rules/preferences.md` first. Simple code, clear names, no comments, no class that adds little.
- The files in `evidence/part-3/gate-g2/probe-files/` show what compiled in the gate. They are a start and not the final code: they were written fast, and the builder holds them to the rules above.
- A file changes only where this plan says. No other cleanup.
- One Gradle command at a time in the worktree, and never `./gradlew --stop`. `xcodebuild` calls Gradle too.
- Temporary files go into `build/<role>-tmp/` of the worktree. Nothing is written or deleted outside the worktree, and never in the temp folder of the system. No large test files. The model files in `models/` of the main checkout are read only.
- A Kotlin file that is saved as evidence ends in `.kt.txt`.
- A builder commits in the worktree and does not push. No attribution line in a commit or a pull request.
- A simulator is booted only for a step that needs it and shut down after it. No Android emulator is touched before step 45. On the `Pixel_10_Pro_XL` emulator, which holds the model file: no uninstall, no cleared data, no build with the fake key. No serial of a device goes into a tracked file.
- A download of a native binary: only the one of step 26. Any other needs a question to the developer.
- A step that does not work as written: stop and report, with the output. Do not switch a test or a rule off, and record no picture again.
- A new parameter that Koin fills has a type of its own. Two `() -> Path` or two `DataStore<Preferences>` in one graph are told apart by a named definition in the module file or built inside the lambda of the module, never by order.

### Pull request 3a: `milestone-5/3a-plan`

- [x] 1. This plan.
      Files: `docs/features/milestone-5-ios-app/plan-part-3.md`

### Pull request 3b: `milestone-5/3b-generation-shared-module` (about 150 lines, and about 45 moved files)

`:data:generation` becomes a shared module. Its files move and no line of them changes.

- [x] 2. The build file applies `motif.shared.library`, with the same libraries: the shared ones in `commonMain`, WorkManager, `koin-android`, `koin-androidx-workmanager` and `litertlm-android` in `androidMain`, the guava constraint as today, the test libraries in `androidHostTest`. `kotlin { android { androidResources { enable = true } } }` for the manifest, the asset and the strings. The plugin sets `withHostTest { isIncludeAndroidResources = true }`.
      Files: `data/generation/build.gradle.kts`, `build-logic/convention/src/main/kotlin/motif.shared.library.gradle.kts`
- [x] 3. `git mv`: the four pure files `BackendFallback.kt`, `EngineClose.kt`, `BenchmarkJson.kt`, `DownloadFailures.kt` to `src/commonMain/kotlin/...`. The other 17 files to `src/androidMain/kotlin/...` with the ending `.android.kt`. `AndroidManifest.xml`, `assets/` and `res/` to `src/androidMain/`. The 21 files of the test folder (20 test classes and `TestFileServer.kt`) and `src/test/resources/` to `src/androidHostTest/`.
      Files: all of `data/generation/src/`
- [x] 4. The paths in the rules and the documents follow: `ModelRulesTest.kt` and `NetworkRulesTest.kt` (the paths of `models.json`, `LiteRtModelEngine`, `FileBenchmarkRepository`, `GenerationDataModule` and `ModelTransfer`), `InjectionRulesTest.kt` and `DefinitionRulesTest.kt` (a module file may end in `.android.kt` or `.ios.kt`), `.claude/rules/conventions.md`, `docs/project-overview.md`, `docs/motif.md`.
      Files: the six named, `architecture-tests/src/test/kotlin/dev/taiphuong/motif/architecture/`
      Check: `./gradlew check` passes. `:data:generation` runs 147 tests in 20 classes, as in the last run of part 2. No keep rule and no test names a file class of the module (`...Kt`), because the new file names change those. `./gradlew verifyRoborazziDebug --rerun` : 253 pictures unchanged. `./gradlew assembleRelease`, and the list of libraries of the release build is equal to the one before step 2 (saved as evidence before the step).

### Pull request 3c: `milestone-5/3c-shared-files` (about 450 lines)

The files, the check, the list, the space and the memory become shared.

- [x] 5. `okio = "3.17.0"` goes into `gradle/libs.versions.toml`, and `commonMain` of the module names it. It is the version that DataStore brings.
      Files: `gradle/libs.versions.toml`, `data/generation/build.gradle.kts`
- [x] 6. `IoDispatcher.kt` in `commonMain` with `internal expect val ioDispatcher`, and its two actual files. Android gives `Dispatchers.IO`, iOS gives `Dispatchers.IO` of Kotlin/Native.
      Files: `data/generation/src/commonMain/.../IoDispatcher.kt`, `src/androidMain/.../IoDispatcher.android.kt`, `src/iosMain/.../IoDispatcher.ios.kt` (all new)
- [x] 7. `ModelFiles` and `ModelFileCheck` go to `commonMain` and use okio: `Path` in place of `File`, `atomicMove` for the install (it returns `false` when the move throws, as `renameTo` does today), a missing partial file has 0 bytes, `readyFile` as the Behavior section says, `HashingSource.sha256` for the sum, blocks of 1 MiB and `ensureActive` as today. The Android callers (`ModelTransfer.android.kt`, `ModelDownloadWorker.android.kt`, `HuggingFaceModelRepository.android.kt`, `LiteRtModelEngine.android.kt` only where it reads a path) change `File` to `Path` at the call.
      Files: `ModelFiles.kt`, `ModelFileCheck.kt`, the four callers
- [x] 8. `DownloadSpace` and `PhoneMemory` go to `commonMain` with only the constructor that takes a function. A new `AndroidDevice.android.kt` holds what read the phone: `StatFs`, `ActivityManager`, the folders `filesDir` and `cacheDir`.
      Files: `DownloadSpace.kt`, `PhoneMemory.kt`, `AndroidDevice.android.kt` (new), `GenerationDataModule.android.kt`
- [x] 9. The list. `models.json` moves to `data/generation/models.json`. A task `generateModelList` in the build file writes it into the constant `MODEL_LIST_JSON` of a generated file in `commonMain`. `ModelCatalog` goes to `commonMain` and reads the constant. `ModelRulesTest` and the documents name the new path. The test that pins the values of the list stays and still reads every value.
      Files: `data/generation/models.json` (moved), `data/generation/build.gradle.kts`, `ModelCatalog.kt`, `ModelRulesTest.kt`, `.claude/rules/conventions.md`, `docs/project-overview.md`, `docs/motif.md`
- [x] 10. The tests of these files go to `commonTest`: `ModelFilesTest`, `ModelFileCheckTest`, `ModelCatalogTest`, `DownloadSpaceTest`, `PhoneMemoryTest`. They import `kotlin.test.Test`, have no comma in a name, and make their folder under `FileSystem.SYSTEM_TEMPORARY_DIRECTORY` and delete it. `PhoneMemoryTest` gets the byte counts of phones with 12, 8, 6, 4 and 3 GB (T-9).
      Files: the five test files
      Check: `./gradlew check` passes. `./gradlew :data:generation:testAndroidHostTest --rerun` and `./gradlew :data:generation:iosSimulatorArm64Test --rerun` run the five test classes. `ModelDownloadWorkerTest`, `ModelTransferTest` and the repository tests pass unchanged. 253 pictures unchanged.

### Pull request 3d: `milestone-5/3d-shared-stores` (about 350 lines)

- [x] 11. `ModelChoiceStore` and `RunHistoryStore` go to `commonMain`. Their one constructor takes a `DataStore<Preferences>`. `PreferencesDataStore.android.kt` keeps making the two stores of Android with `preferencesDataStoreFile`, so the files keep their place. They catch `okio.IOException`, which is `java.io.IOException` on Android.
      Files: `ModelChoiceStore.kt`, `RunHistoryStore.kt`, `PreferencesDataStore.android.kt`, `GenerationDataModule.android.kt`
- [x] 12. `FileBenchmarkRepository` goes to `commonMain`: it takes the folder, the device and the time as functions and writes with okio. `AndroidDevice.android.kt` gives the external files folder, `Build` and the time of `java.time`, in the same two formats as today. `DeviceInfo` keeps its keys (decision 7).
      Files: `FileBenchmarkRepository.kt`, `AndroidDevice.android.kt`, `GenerationDataModule.android.kt`
- [x] 13. Tests to `commonTest`: `ModelChoiceStoreTest`, `RunHistoryStoreTest`, `BenchmarkJsonTest`, `BackendFallbackTest`, `EngineCloseTest`, `DownloadFailuresTest`. The store tests make their DataStore with `PreferenceDataStoreFactory.createWithPath` in a test folder. One Android test stays and reads that the two files of Android are still `datastore/models.preferences_pb` and `datastore/run_history.preferences_pb`.
      Files: the six test files, `src/androidHostTest/.../PreferencesDataStoreTest.kt` (new)
      Check: as step 10, for these classes.

### Pull request 3e: `milestone-5/3e-shared-transfer` (about 600 lines)

The connection on both platforms, behind one interface, with the tests of today on both.

- [x] 14. `ModelTransfer.kt` in `commonMain`: the interface, `TransferResult`, `TransferListener` with the new `onWaitingForNetwork()` that does nothing by default, `ReplyHead` and `startFor`, the progress of once a second, the address of a file, the constants. The rules of a reply move out of the Android class, word for word.
      Files: `data/generation/src/commonMain/.../ModelTransfer.kt` (new)
- [x] 15. Android: the class becomes `HttpModelTransfer : ModelTransfer` in `ModelTransfer.android.kt`, with the `actual fun modelTransfer`. It keeps its five constructor values (address, connect timeout, read timeout, reply timeout, time source). It fills a `ReplyHead` from `HttpURLConnection` and asks `startFor`. It never calls `onWaitingForNetwork()`: WorkManager waits for Wi-Fi on Android. Nothing else changes.
      Files: `ModelTransfer.android.kt`, `ModelDownloadWorker.android.kt`, `GenerationDataModule.android.kt`, `NetworkRulesTest.kt` (the message)
      Check of 3e: `./gradlew check` passes. `ModelTransferTest`, `ModelTransferOnAndroidTest` and `ModelDownloadWorkerTest` pass on the computer without a changed assertion.

### Pull request 3e2: `milestone-5/3e2-shared-test-server` (about 280 lines)

One test server for the transfer of both platforms.

- [x] 17. The test server. `TestFileServer.kt` in `commonTest` declares what a test needs (the port, the requests it got, its behaviors, stop) and `expect fun startTestFileServer`. The server of today moves to `androidHostTest` as the Android actual. A new one with posix sockets is the iOS actual (`probe-files/iosTest/TestFileServer.kt.txt` shows the sockets).
      Files: `src/commonTest/.../TestFileServer.kt` (new), `src/androidHostTest/.../TestFileServer.android.kt`, `src/iosTest/.../TestFileServer.ios.kt` (new)
      Check: `./gradlew check` passes with the tests of 3e, by name and number.

### Pull request 3e3: `milestone-5/3e3-ios-transfer` (about 450 lines)

The connection of iOS and the rule that keeps it in one file.

- [x] 16. iOS: `UrlSessionModelTransfer` in `ModelTransfer.ios.kt`, as the Behavior section says. Start from `probe-files/iosMain/ModelTransfer.kt.txt`. The probe file reports progress only at the end, has no time source, lets iOS use any network and does not tell a missing network from a server that is down: all four change here.
      Files: `data/generation/src/iosMain/.../ModelTransfer.ios.kt` (new)
- [x] 18. `ModelTransferTest` goes to `commonTest` with its 19 cases and gets its transfer from `modelTransfer`. A case that can't be written for `NSURLSession` stays in `androidHostTest`, and the report of the builder names it and says why. `ModelTransferOnAndroidTest` stays. New cases for iOS only: the session refuses mobile and expensive networks and does not wait for a network, and an error gives `NoNetwork` or `Interrupted` (T-24).
      Files: `ModelTransferTest.kt`
- [x] 18a. The rule for this connection, moved here from step 36: only the file of `UrlSessionModelTransfer` names `NSURLSession`, and no production file names another way to connect that step 36 lists. With its planted fault (T-16).
      Files: `NetworkRulesTest.kt`
      Check: `./gradlew check` passes. `ModelTransferTest` passes on the computer and on the simulator (T-1 to T-4). `ModelDownloadWorkerTest` passes unchanged.

### Pull request 3f: `milestone-5/3f-shared-download` (about 380 lines)

One run of a download is shared code, with its rules tested on both platforms.

- [x] 19. `DownloadRun.kt` in `commonMain` takes one run out of `ModelDownloadWorker`, line for line: `runHistory.startJob` at the first run of a job, the ready file, the space check, the limit of loaded bytes, the transfer, the history that is kept even when the run is stopped, the check, install or delete, the count of runs without progress, `RunEnding`. `TransferResult.NoNetwork` gets its own ending, `RunEnding.NoNetwork`, which does not count as a run without progress. The worker maps it to `Result.retry()`, though `HttpModelTransfer` never returns it. `DownloadProgress` and its mapping to `Data` stay for Android. The worker keeps what is WorkManager: the model of its input, `runAttemptCount == 0` as `isFirstRunOfJob`, the notification and `setProgress` from the states that the run shows, `DownloadFailures.report`, and the mapping of `RunEnding` to a `Result`. `ModelDownloadWorkerTest` is not changed and passes: that is the proof that Android behaves the same.
      Files: `src/commonMain/.../DownloadRun.kt` (new), `ModelDownloadWorker.android.kt`, `GenerationDataModule.android.kt`
- [x] 19a. The tests of the run, moved here from step 22. A new `DownloadRunTest` in `commonTest` has five cases against the test server, each a twin of a case of `ModelDownloadWorkerTest`: an intact file gets its final name (T-6); a file with another SHA-256 is deleted and the check has failed, at once (T-5); too little space fails with the missing bytes and without a request (T-7); the tenth run in a row without progress fails with a server error and keeps the saved bytes (T-25); a server that ignores the range and cuts at changing places is stopped by the limit of loaded bytes (T-26). One case more, with a transfer that always returns `NoNetwork`: eleven runs in a row each end as `NoNetwork`, and none is counted (T-24).
      Files: `src/commonTest/.../DownloadRunTest.kt` (new)
      Check: `./gradlew check` passes, `ModelDownloadWorkerTest` with its 21 cases among it.

### Pull request 3f2: `milestone-5/3f2-shared-repository` (about 440 lines)

The jobs of a download behind an interface, and the repository in shared code.

- [x] 20. `DownloadJobs.kt` in `commonMain`: the interface and `DownloadJobState`. The class of Android becomes `WorkManagerDownloadJobs` in `DownloadJobs.android.kt`, with the same request: `NetworkType.UNMETERED`, linear backoff, `ExistingWorkPolicy.KEEP`. Its `resumeCutOffDownloads()` is today's `startWorkManagerToRescheduleCutOffDownloads()`. `DownloadWorkData.android.kt` and `DownloadNotification.android.kt` stay.
      Files: `src/commonMain/.../DownloadJobs.kt` (new), `DownloadJobs.android.kt`, `GenerationDataModule.android.kt`
- [x] 21. `HuggingFaceModelRepository` goes to `commonMain`: `ioDispatcher`, a path as text from okio, `resumeCutOffDownloads()` of the interface.
      Files: `HuggingFaceModelRepository.kt`
- [x] 22. Tests. Both repository tests run with Robolectric and the real WorkManager of the test helper today. The cases that pass with a `FakeDownloadJobs` (new, in the test folder of the module) go to `commonTest`. The cases that read WorkManager itself, such as "resumed downloads start WorkManager on a background thread" and "a deleted download leaves no partial file and no waiting job", stay in `androidHostTest` with the real `WorkManagerDownloadJobs`. No case is dropped: the report of the builder lists where each of the 25 cases went. The case "too little space" of the repository is in the repository test too (T-7). The "Recommended" table with 12, 8, 6, 4 and 3 GB is in the repository test (T-9). `DownloadJobsTest` and `ModelDownloadWorkerTest` stay for Android.
      Files: the two repository tests, `src/androidHostTest/.../HuggingFaceModelRepositoryOnAndroidTest.kt` (new), `src/commonTest/.../FakeDownloadJobs.kt` (new)
      Check: `./gradlew check` passes. The six cases of AC-29 pass on the computer and on the simulator: copy the two test reports into the evidence folder. 253 pictures unchanged.

### Pull request 3g: `milestone-5/3g-ios-device` (about 270 lines)

The folders, the two DataStore files and the numbers of the device on iOS.

- [x] 23. `IosDevice.ios.kt`: the four folders of the table above, made if missing, with the backup flag on the three folders in `Application Support`. Free bytes of the volume, physical memory, the time in the two formats of the benchmark file, and the device for `DeviceInfo`. `PreferencesDataStore.ios.kt`: the two DataStore files with `createWithPath` and the handler for a damaged file, as on Android. Start from `probe-files/iosMain/IosDevice.kt.txt`.
      Files: `data/generation/src/iosMain/.../IosDevice.ios.kt`, `data/generation/src/iosMain/.../PreferencesDataStore.ios.kt` (new), `ModelFiles.kt` (the name of the folder `models` is `internal`)
- [x] 23a. The tests of the device, moved here from step 25. `IosDeviceTest`: the three folders have the flag, also after they are deleted and built again (T-10); a second DataStore instance reads the value of the first, for both files; a damaged file is replaced by an empty one; a plain file with the name of a folder makes room for the folder; the cache folder of the engine is made; the free space and the memory are read; the time and the system have the form of the benchmark file.
      Files: `src/iosTest/.../IosDeviceTest.kt` (new)
      Check: `./gradlew check` passes. `./gradlew :data:generation:iosSimulatorArm64Test --rerun` shows the class (T-10).

### Pull request 3g2: `milestone-5/3g2-ios-download-jobs` (about 560 lines)

The jobs of a download on iOS.

- [x] 24. `ActiveDownloadStore` and `CoroutineDownloadJobs`, as the Behavior section says: one job per model, runs and linear waits, the constant wait of 10 seconds after `NoNetwork` with the state `Waiting` that stays, failures to `DownloadFailures`, a `stop` that waits for the end of the coroutine and keeps the partial file, the active download, and `resumeCutOffDownloads()`. `toDownloadJobState()` for a `DownloadProgress` moves from `WorkManagerDownloadJobs.android.kt` to `DownloadJobs.kt`, because both platforms need it.
      Files: `data/generation/src/iosMain/.../ActiveDownloadStore.ios.kt`, `data/generation/src/iosMain/.../CoroutineDownloadJobs.ios.kt` (new), `DownloadJobs.kt`, `WorkManagerDownloadJobs.android.kt`
- [x] 25. Tests on the simulator: `CoroutineDownloadJobsTest`, in virtual time: a download against the test server ends as ready and the key is gone; a run that is cut waits 10 seconds with the state `Waiting` and then goes on from the saved byte; after `stop` the coroutine has ended, the partial file is there, and `resumeCutOffDownloads()` starts nothing; after a failure the reason is in `DownloadFailures` and `resumeCutOffDownloads()` starts nothing; after an end of the app halfway (the scope is cancelled without `stop`, and a new object reads the same store) `resumeCutOffDownloads()` goes on from the saved byte; runs that end as `NoNetwork` follow each other after 10 seconds, the third one too, the state is `Waiting` all the time and never `Transferring`, and a cut run after them waits 10 seconds, so the linear wait did not grow.
      Files: `src/iosTest/.../CoroutineDownloadJobsTest.kt` (new)
      Check: `./gradlew check` passes. `./gradlew :data:generation:iosSimulatorArm64Test --rerun` shows the class (T-8, T-8b, T-24).

### Pull request 3h: `milestone-5/3h-ios-engine-library` (about 150 lines)

The library of the engine and its binding for Kotlin.

- [x] 26. The library. A task `fetchEngineLibrary`, written once in `build-logic/convention/src/main/kotlin/EngineLibrary.kt`, puts `CLiteRTLM.xcframework` into `engine/ios/<version>/` at the root. The version is `litertlm` of the catalog. It downloads `https://github.com/google-ai-edge/LiteRT-LM/releases/download/v0.21.0/CLiteRTLM.xcframework.zip`, compares its SHA-256 with the pinned `1bc82b9f478bd4dff4435adf8c23ebf499aa1891c44240a79476b916c7fa5ec5` **before** it unpacks, and unpacks into an empty folder. Each time it runs it also compares the two binaries with their pinned sums (`5f8f57d7…282f0` for `ios-arm64`, `c652a72b…08b15` for the simulator, in full in the README of the gate). A wrong sum deletes what it fetched and fails with both sums in the message. With the folder in place it needs no network. Without the folder and without network it fails with one clear message that names the address, the folder and the sum. Only the cinterop tasks and the embed task of step 32 depend on it, so an Android build never runs it. `.gitignore` gets `/engine/`, with the slash in front, so that only the folder at the root is ignored and never a package folder with the name `engine`.
      Files: `build-logic/convention/src/main/kotlin/EngineLibrary.kt` (new), `.gitignore`
- [x] 27. cinterop. `litertlm.def` binds `engine.h`, `conversation.h` and `error_reporter.h` only, package `litertlm`. The build file gives both iOS targets the cinterop and gives the test binary the linker options and the run path of the slice. `gradle.properties` gets `kotlin.mpp.enableCInteropCommonization=true`, because `iosMain` is shared by two targets.
      Files: `data/generation/src/nativeInterop/cinterop/litertlm.def` (new), `data/generation/build.gradle.kts`, `gradle.properties`
      Check: `./gradlew check` passes, and it compiles and links with the library. A dry run of `assembleDebug` and of `test` does not name the task. An interrupted download leaves no folder. A wrong sum fails with both sums. With the folder in place the task passes with `--offline`.

### Pull request 3h2: `milestone-5/3h2-ios-engine` (about 600 lines)

The engine, the Koin module of iOS and the run with the model.

- [x] 28. `LiteRtModelEngine` in `LiteRtModelEngine.ios.kt`, as the Behavior section says. Start from `probe-files/iosMain/LiteRtModelEngine.kt.txt`: it is 362 lines and holds a field for the probe only (`lastRawReply`). Make it shorter and clearer where that is easy. `ModelRulesTest` allows this file to name the library.
      Files: `data/generation/src/iosMain/.../LiteRtModelEngine.ios.kt` (new), `ModelRulesTest.kt`
- [x] 29. `GenerationDataModule.ios.kt`: the Koin module of iOS, the same list as Android without the worker and the notification, with the iOS classes (decision 6). `RunHistoryStore` and `ActiveDownloadStore` get the same DataStore object of the file `run_history`, because DataStore allows one object per file.
      Files: `data/generation/src/iosMain/.../GenerationDataModule.ios.kt` (new)
- [x] 30. Tests on the simulator. `GenerationDataModuleTest` builds `ModelRepository` and `ModelEngine` from the module (T-14). `LiteRtModelEngineTest`: a model file that does not exist gives a failed load and no crash (T-13). `EngineBenchmarkTest` reads `MOTIF_MODEL` and `MOTIF_WORK`, and skips itself with one printed line when they are not set. It runs `RunModelBenchmark` with the real engine, `ModelSession`, `FileBenchmarkRepository` and `FakeTemplateRepository` of `:core:testing`, whose `musicCard03` is pinned to the real template by `TemplateFilesTest`. It prints each row and asserts at least 8 valid (T-11). A second case cancels a long reply and asks once more (T-12).
      Files: `src/iosTest/.../GenerationDataModuleTest.kt`, `LiteRtModelEngineTest.kt`, `EngineBenchmarkTest.kt` (new)
- [x] 31. One run with the model: `SIMCTL_CHILD_MOTIF_MODEL=<main checkout>/models/gemma-4-E2B-it.litertlm SIMCTL_CHILD_MOTIF_WORK=<worktree>/build/builder-tmp/engine ./gradlew :data:generation:iosSimulatorArm64Test --tests "*EngineBenchmarkTest*" --rerun -i`. Copy the ten rows, the summary and the saved JSON file into `evidence/part-3/`. Then delete the work folder: it holds a cache of 788 MB.
      Check: `./gradlew check` passes without the variables. The run of step 31 shows 10 rows, at least 8 valid, and the saved file. `.claude/rules/conventions.md` gets the command.

### Pull request 3i: `milestone-5/3i-ios-app` (about 150 lines, and the project file of Xcode)

- [x] 32. `:shared` depends on `:data:generation`. A task `embedEngineForXcode` copies the slice that Xcode builds for (`PLATFORM_NAME`) into `$TARGET_BUILD_DIR/$FRAMEWORKS_FOLDER_PATH`. `sharedCodeProof()` gets one more line from the real code: the number of models of the list, and the recommended model for the memory of the device.
      Files: `shared/build.gradle.kts`, `shared/src/iosMain/.../SharedCodeProof.kt`
- [x] 33. The project file: the build phase runs `./gradlew :shared:embedAndSignAppleFrameworkForXcode :shared:embedEngineForXcode`, the framework search path gets `$(TARGET_BUILD_DIR)/$(FRAMEWORKS_FOLDER_PATH)`, and the linker flags get `-framework CLiteRTLM`. `probe-files/build/project.pbxproj.diff.txt` is the whole change. No team, no signing identity.
      Files: `iosApp/iosApp.xcodeproj/project.pbxproj`
- [x] 34. The table of `conventions.md` and the layer rule: `:shared` may depend on `:data:generation`.
      Files: `.claude/rules/conventions.md`, `architecture-tests/src/test/kotlin/dev/taiphuong/motif/architecture/LayerRulesTest.kt` or `SharedCodeRulesTest.kt`, where the rule is
      Check: `./gradlew check` passes. `scripts/run_ios.sh`, one picture of the app with the new line (T-15), the size of `Motif.app` and of `CLiteRTLM.framework` inside it, then `xcrun simctl shutdown "iPhone 18 Pro"`.

### Pull request 3j: `milestone-5/3j-ios-rules` (about 400 lines)

The rules of AC-11 for the model code. Each rule gets a test that plants a fault in a text and sees the rule find it, as `SharedCodeRulesTest` does today.

- [x] 35. What the rules read. `architecture-tests/build.gradle.kts` adds `**/*.swift`, `**/project.pbxproj`, `**/*.def` and `**/Info.plist` to its inputs. `ProductionFiles.kt` also gives the Swift files of `iosApp/iosApp/`, the `.def` files and the project file.
      Files: `architecture-tests/build.gradle.kts`, `ProductionFiles.kt`
- [x] 36. Connection, Kotlin. The part for iOS is done in step 18a. What is left is the last sentence. Only `ModelTransfer.ios.kt` names `NSURLSession`. No production file names `NSURLConnection`, `dataWithContentsOfURL`, `stringWithContentsOfURL`, `platform.Network`, `platform.CFNetwork`, `WKWebView`, or the posix calls `socket`, `connect`, `getaddrinfo`. In `build-logic` only `EngineLibrary.kt` names `java.net`.
      Files: `NetworkRulesTest.kt`
- [x] 37. Connection, Swift and project. No Swift file names `URLSession`, `import Network`, `WebKit`, `AsyncImage`, `Data(contentsOf:` or `String(contentsOf:`. The project file and each `Info.plist` hold no `NSAppTransportSecurity`, no `DEVELOPMENT_TEAM`, no `CODE_SIGN_IDENTITY` and no `PROVISIONING_PROFILE`.
      Files: `NetworkRulesTest.kt`, a new `IosProjectRulesTest.kt`
- [x] 38. Engine. In Kotlin only `LiteRtModelEngine.ios.kt` names the package `litertlm`. Only `litertlm.def` names the headers, and it names none but the three of step 27. No Swift file names `CLiteRTLM`. The project file names it only as a linker flag.
      Files: `ModelRulesTest.kt`
- [x] 39. Shared code. Problem 1 of test report 2: the rule fails when a `.android.kt` or `.ios.kt` file of a domain module or of `:core:model` declares a class, an interface or an object. And the libraries of iOS: a domain file in `iosMain` imports only `platform.Foundation`. `:data:generation` in `iosMain` imports only `platform.Foundation`, `platform.UIKit`, `platform.darwin`, `platform.posix`, `kotlinx.cinterop` and `litertlm`.
      Files: `SharedCodeRulesTest.kt`
      Check: `./gradlew :architecture-tests:test --rerun` passes, with one planted fault found per rule (T-16 to T-21). `./gradlew check` passes.

### Pull request 3j2: `milestone-5/3j2-security-fixes` (111 new lines, 49 removed)

The fixes for `security-report-part-3.md`, one commit each. This is step 44. It comes from the branch of 3j, and 3k takes it in with a merge commit.

- [x] 44a. Note 1, a changed header of the library. One pinned sum over the path and the content of every file of the unpacked library replaces the two sums of the binaries. It is checked each time `fetchEngineLibrary` runs. A `.DS_Store` does not count. The folder `Headers` is an input of the binding task.
      Files: `EngineLibrary.kt`, `data/generation/build.gradle.kts`
      Check: with a changed header the old build passes, and the planted code gets into the test program and stays there when the right header is back. With the fix a changed, a missing and a new header, one byte more in a binary and one byte more in `LICENSE` stop the build, and the library is deleted. With a `.DS_Store` in three places the build passes. With the check left out by hand the binding is made again when a header changes, and again when the right one is back.
- [x] 44b. Note 2, a lost cancel. The engine of iOS repeats the cancel every 100 ms until the reply has ended. The case about the cancel (T-12) also cancels after 0.2, 0.5, 0.8 and 1 ms.
      Files: `LiteRtModelEngine.ios.kt`, `EngineBenchmarkTest.kt`
      Check: with the old engine the case fails, because a cancel after 0.8 and 1 ms is lost and 15.7 seconds of a reply of 16.6 seconds still run. With the new engine each of these replies ends within 0.3 seconds, and the next reply is right. A trial with 51 cancels at other moments: the slowest ended after 280 ms, and none of the 117 calls to cancel came after the release of its conversation. 10 of 10 recipes are valid.
- [x] 44c. Note 3, the rules. `IosProjectRulesTest` reads every `.plist`, `.xcconfig` and `.entitlements` file, and also finds `get-task-allow` and the names that a settings file has for a team, a certificate and a profile. `NetworkRulesTest` finds `curl` and `wget` in the project file, every name with `ContentsOfURL` in Kotlin, and `.lines` and `.resourceBytes` in Swift. The new endings are inputs of the test task. The other rows of note 3 stay open.
      Files: `ProductionFiles.kt`, `IosProjectRulesTest.kt`, `NetworkRulesTest.kt`, `architecture-tests/build.gradle.kts`
      Check: 12 planted files are found, one for each new form, and three harmless files with the new endings are not.
- [x] 44d. Note 6. `*.p12`, `*.mobileprovision` and `*.cer` are in `.gitignore`.
      Check: `./gradlew check` passes with 1501 tests on the computer, 2 of them new, and 365 on the iOS simulator.

### Pull request 3k: `milestone-5/3k-part-3-reports`

- [x] 40. Documents with the final facts: `docs/project-overview.md` (the module, the library, the rules that are closed), `.claude/rules/conventions.md` (commands, the rules for models and for one platform), `docs/motif.md` section 7 (the engine on iOS, CPU only, the cache), `parts.md` (what this plan decided, and the points for parts 4, 5 and 7 from the risks below).
- [x] 41. On the last commit, before the testers start: the outputs of `./gradlew verifyRoborazziDebug --rerun`, `./gradlew assembleRelease` and `python3 -m unittest discover -s scripts -p "test_*.py"` go into `evidence/part-3/3k/`.
      Check, on commit `a62617b`: all three pass. The 253 pictures match, and the checksums of their baselines are those of `main`. The 36 Python tests pass.
- [x] 42. The library task, by hand, once each: with one changed character in the pinned sum the task fails and names both sums; with the folder in place and the network off, `./gradlew :data:generation:compileKotlinIosSimulatorArm64` passes (T-22). Take the change back.
- [x] 43. Security test, with the list below. Report: `security-report-part-3.md`. Three rounds: the part, the fixes of 3j2, and note 8. Verdict: ready, no problem. Notes 4 and 7 are open on purpose, and of note 3 the rare ways to connect.
- [x] 44. Fixes for what the security tester found: steps 44a to 44d in pull request 3j2, and here 44e and 44f. Notes 4 and 7 stay open, and of note 3 the rare ways to connect, as the report says.
- [x] 44e. Note 5, two sentences of this plan: the one about a cancel right after the start is right now, and the one about the signature was corrected before. The documents follow the fixes, and `parts.md` has the new points of the report: the page "Licenses", a prompt that is too long, and the raw reason of a failed load.
- [x] 44f. Note 8, a deletion that follows links, from the second round of the security test. The three places that delete a folder use `deleteRecursively` of `kotlin.io.path`, which deletes a link and not what is behind it. `.gitignore` also gets `*.p8`, a key for App Store Connect.
      Files: `EngineLibrary.kt`, `.gitignore`
      Check: a link inside the library, the whole library as a link to a changed copy, and the folder `unfinished` as a link. Before the fix all files behind the links were gone (2, 31 and 2). With it the build stops, the link is gone, and all files behind it are there. A changed binary still stops the build, the right library passes, and a missing `engine/` still ends with the message about the network. `./gradlew spotlessCheck :architecture-tests:test :data:generation:compileKotlinIosSimulatorArm64` passes.
- [x] 45. Final test, after the security report: everything from scratch, `./gradlew check --rerun-tasks`, every picture, every Maestro flow on the emulators, and step 31 once more. One verdict per criterion. Report: `test-report-part-3.md`.
      Result, on commit `3506a2e`: ready. AC-29, AC-30 and AC-32 pass, with 27 of 27 test cases, 1501 tests on the computer, 365 on the simulator, 253 unchanged pictures, 13 of 13 flows and 10 of 10 recipes. It found three low problems: 45a closes the first, the second waits in `parts.md` for part 7, and the third stays open.
- [x] 45a. Not planned: problem 1 of the test report. With memory 0 in the Koin module of iOS no model was recommended, and every test passed. `GenerationDataModuleTest` (T-14) now has one more test for AC-32: a model is recommended for the memory of the simulator. It does not name the model, because the memory is that of the Mac.
      Files: `GenerationDataModuleTest.kt`
      Check: with memory 0 the new test fails and the other three pass. Without the fault all four pass. `./gradlew :data:generation:iosSimulatorArm64Test --rerun :architecture-tests:test --rerun spotlessCheck` passes, with 146 and 105 tests.
- [x] 46. The status of part 3 in `parts.md`.
      Result: part 3 is "Done". Parts 7 and 8 have the words of AC-28 and AC-1, which the developer decides. `requirements.md` did not change.

## Test cases

One proof per criterion. "Both" means `testAndroidHostTest` on the computer and `iosSimulatorArm64Test` on the simulator.

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-29 | unit, both | No partial file / download / the file is complete and intact | `commonTest/ModelTransferTest.kt` |
| T-2 | AC-29 | unit, both | A partial file / download / the request has the range, the file is intact | same |
| T-3 | AC-29 | unit, both | A server that ignores the range / download / the file starts again and is intact | same |
| T-4 | AC-29 | unit, both | A connection that ends early / download / `Interrupted`, the bytes are kept | same |
| T-5 | AC-29 | unit, both | A file with a wrong SHA-256 / run / the partial file is deleted and the run fails with `CheckFailed` at once, never ready | `commonTest/DownloadRunTest.kt` |
| T-6 | AC-29 | unit, both | An intact file / run / it is in `models` and ready | same |
| T-7 | AC-29 | unit, both | Too little space / download asked, and a run / refused with the missing bytes, no job starts, no request | `commonTest/HuggingFaceModelRepositoryDownloadTest.kt`, `commonTest/DownloadRunTest.kt` |
| T-8 | AC-28, early | unit, simulator | The app ends halfway / `resumeCutOffDownloads()` / the download goes on from the saved byte. After a stop or a failure / the same call / nothing starts | `iosTest/CoroutineDownloadJobsTest.kt` |
| T-8b | the jobs of iOS | unit, simulator | A cut run / next run / it comes after a wait of 10 seconds in virtual time, state `Waiting`. Runs without a network / next run / it comes after a constant 10 seconds, state `Waiting` all the time, the linear wait did not grow. A failure / end / the reason is in `DownloadFailures`. `stop` / returns / the coroutine has ended | same |
| T-9 | AC-32 | unit, both | Phones with 12, 8, 6, 4 and 3 GB / list is built / "Recommended" follows the table of Android | `commonTest/HuggingFaceModelRepositoryTest.kt`, `commonTest/PhoneMemoryTest.kt` |
| T-10 | AC-27, early | unit, simulator | The folders of models, DataStore and benchmarks / flag is read / each is left out of the backup | `iosTest/IosDeviceTest.kt` |
| T-11 | AC-30 | one simulator run | Gemma 4 E2B / benchmark of 10 recipes / at least 8 valid, times in a saved file | `iosTest/EngineBenchmarkTest.kt` |
| T-12 | engine | same run | A long reply / cancel after 0.2, 0.5, 0.8 and 1 ms and after a quarter of its time / it ends early each time and the next reply works | same |
| T-13 | engine | unit, simulator | A model file that does not exist / load / a failure, no crash | `iosTest/LiteRtModelEngineTest.kt` |
| T-14 | Koin | unit, simulator | The iOS module / get repository and engine / both are built | `iosTest/GenerationDataModuleTest.kt` |
| T-15 | the library in the app | one simulator run | The app / start / it shows the line with the list and the recommended model | picture |
| T-16 | AC-11 | architecture | A second Kotlin file with `NSURLSession` / rule / fails | `NetworkRulesTest.kt` |
| T-17 | AC-11 | architecture | A Swift file with `URLSession` / rule / fails | same |
| T-18 | AC-11 | architecture | A second file that names `litertlm`, a `.def` with `model_sync.h`, a Swift file with `CLiteRTLM` / rule / fails | `ModelRulesTest.kt` |
| T-19 | report 2 | architecture | A project file or a settings file of Xcode with a team, an identity, a profile, `get-task-allow` or `NSAppTransportSecurity` / rule / fails | `IosProjectRulesTest.kt` |
| T-20 | Problem 1 | architecture | A class in a `.ios.kt` file of a domain module / rule / fails | `SharedCodeRulesTest.kt` |
| T-21 | report 2 | architecture | A domain file in `iosMain` that imports `platform.UIKit` / rule / fails | same |
| T-22 | the library | manual, once | A wrong pinned sum / fetch / fails. Folder in place, no network / compile / passes | output |
| T-24 | Wi-Fi only | unit, simulator; the run on both | The session of the iOS transfer / its settings are read / no mobile network, no expensive network, no wait for a network. An error that names a missing network, and one of the server / result / `NoNetwork`, and `Interrupted`. A refused port / download / `Interrupted`. A run without a network / ending / `NoNetwork`, not counted. The job after it / state / `Waiting`, which the list shows as `WaitingForWifi` | `iosTest/ModelTransferOnIosTest.kt`, `commonTest/DownloadRunTest.kt`, `iosTest/CoroutineDownloadJobsTest.kt` |
| T-25 | the limits, shared | unit, both | Ten runs in a row without progress / tenth run / `ServerError`, the saved bytes are kept | `commonTest/DownloadRunTest.kt` |
| T-26 | the limits, shared | unit, both | A server that ignores the range and cuts at changing places / runs / stopped with `ServerError` when more than 3 times the size was received | same |
| T-23 | Android stays whole | unit and screenshot | The tests of today that stay (`ModelDownloadWorkerTest` with its 21 cases, `DownloadJobsTest`, `DownloadWorkDataTest`, `ModelTransferOnAndroidTest`, `DownloadNotificationTest`, `GenerationDataModuleTest`, and the repository cases that read WorkManager) / run / pass unchanged. 253 pictures and all ABI dumps unchanged | they exist |

## Rules that read a path or a folder

| Rule | Reads today | After this part |
|---|---|---|
| `ModelRulesTest` | `data/generation/src/main/assets/models.json`, `.../src/main/kotlin/.../LiteRtModelEngine.kt`, `FileBenchmarkRepository.kt`, `GenerationDataModule.kt` | `data/generation/models.json`, `LiteRtModelEngine.android.kt` and `.ios.kt`, `AndroidDevice.android.kt` for the external files folder, the two module files, `litertlm.def`, the Swift files, the project file and the build files |
| `NetworkRulesTest` | `data/generation/src/main/kotlin/.../ModelTransfer.kt` | `HttpModelTransfer.android.kt`, `UrlSessionModelTransfer.ios.kt`, the Swift files, the project file, the build files, and in `build-logic` `EngineLibrary.kt` as the only one that downloads |
| `IosProjectRulesTest` | | New: the project file and each `.plist`, `.xcconfig` and `.entitlements` file |
| `InjectionRulesTest`, `DefinitionRulesTest` | Files named `*Module.kt` | Also `*Module.android.kt` and `*Module.ios.kt` |
| `ProductionFiles.kt` | `.kt` and `.java` under `src/` | Also `.swift`, `.def`, `project.pbxproj`, `.plist`, `.xcconfig`, `.entitlements` and the build files, without `docs/` and `engine/` at the top of the project |
| `SharedCodeRulesTest` | Every file outside `commonMain` has its platform in its name | The same, and it now reads a data module too. Also what a file of the domain for one platform declares, and which libraries of iOS a shared module names |

## Points of earlier reports

| Point | Where |
|---|---|
| Security report 1: parameters for Koin only with a type of their own | The rules for every builder |
| Security report 2: `architecture-tests/build.gradle.kts` reads Swift and the project file | Step 35 |
| Security report 2: `ProductionFiles.kt` reads Swift and `iosApp/iosApp/` | Step 35 |
| Security report 2: network rules for iOS names in Kotlin and Swift | Steps 36 and 37 |
| Security report 2: no `NSAppTransportSecurity`, no `DEVELOPMENT_TEAM`, no signing identity | Step 37 |
| Security report 2: which iOS libraries a domain file may import | Step 39 |
| Security report 2: a library outside Maven has a pinned SHA-256, and OSV is asked in another way | Step 26, and the security list below |
| Security report 3: notes 1, 2, 3, 5, 6 and 8 | Step 44 |
| Security report 3: notes 4 and 7, and the rare ways of note 3 | Open. Note 4 is in `parts.md` for Create, note 7 is Milestone 12, and the table of note 3 says when each way is worth closing |
| Test report 1: compare the pictures with `--rerun` | The checks of 3b, 3c, 3f and step 41 |
| Test report 2: the four rule places, and Problem 1 | Steps 35 to 39 |
| `project-overview.md`: the Keychain rule | Not here. It is part 4, with the database |

## What the security tester looks at

- The binary: the address, the three pinned sums, that the sum is checked before the unpack, and what happens with a wrong one. Known vulnerabilities of LiteRT-LM v0.21.0: there is no Maven name, so ask OSV by the GitHub repository and tag, and read the security advisories of `google-ai-edge/LiteRT-LM`.
- Does the library connect? It imports socket calls and holds `http://` and `https://`. Watch the connections of a process that loads the model and answers. The app of step 34 had none (`3i/running-app.txt`), but it loads no model.
- `model_sync.h` and `experimental.h` are not bound, and the rule of step 38 holds that.
- What the engine and the app log: no prompt, no reply, no path of the user.
- The headers of the iOS transfer (decision 11), the redirect to another host, no cookie, no cache on disk.
- The backup flag on the three folders, and what is in `Library/Caches`.
- The project file: no team, no identity, no change to App Transport Security. The embedded library has no signature of Google: the binary for the iPhone has none at all, and the one for the simulator only the one that a linker writes.
- The notices: the framework holds `LICENSE` and `third_party_licenses.bundle`. Does the app have to show them?
- Android: the same APK content except the asset `models.json`, the same libraries in the release build.

## Decisions to check

1. **The C library through cinterop, not the Swift package.** It worked at the first try, it keeps the engine in Kotlin behind `ModelEngine`, and Swift stays free of model code. Other option: the Swift package, with a bridge from Kotlin to Swift.
2. **CPU only on iOS in this part.** The GPU backend kills the simulator process, and a crash can't fall back. No real iPhone was tried. The first run on a real iPhone tries the GPU. Milestone 5 has no iPhone, so that is after it. Other option: GPU first on a device and CPU in the simulator, which needs code that tells them apart and can't be tested now.
3. **The library is fetched by Gradle and is not in git.** 96 MB unpacked, in `/engine/` like `models/`. Two pinned sums, one for the archive and one for all unpacked files (step 44a). Other options: commit it (the repository grows by about 100 MB for each version), or the Swift Package Manager (then Kotlin can't see the headers).
4. **An interface `ModelTransfer` and one `expect fun`,** not an `expect class`, which Kotlin still calls Beta. The two classes are named after their source: `HttpModelTransfer`, `UrlSessionModelTransfer`.
5. **The model list is a generated Kotlin constant, not a Compose resource.** `requirements.md` names Compose resources for JSON files. They need the Compose plugin of part 5 in a data module, and were not tried. The constant needs one small task, works in a test binary with no bundle, and keeps one `models.json`. The templates and presets of part 4 can still choose Compose resources.
6. **Two Koin module files, one per platform,** each a flat list. About ten lines are equal in both. Other option: one shared list that includes a platform module through `expect`.
7. **`DeviceInfo` keeps its three keys.** On iOS `android` holds `iOS 27.3` and `sdk` is 0, so the file of Android and `scripts/check_runs.py` don't change. Other option: a new key for the system, which changes both.
8. **okio for files and SHA-256 on both platforms.** The Android code changes from `java.io` to okio under the tests of today. Other option: keep `java.io` on Android and write the file code twice.
9. **A download on iOS runs only while the app is in front,** and goes on from the saved byte at the next start. AC-28 asks for no more. Other option: a background session of iOS, which is a second download design. On Android the download goes on in the background, so here the two platforms differ for the user.
10. **The backup flag goes on folders,** the DataStore folder included, because DataStore replaces its file at each write and a flag on the file would be lost.
11. **The iOS transfer sets `Accept-Language` to a fixed value,** so the languages of the device don't go to the server. Android sends no such header. The test server reads the header in one case of `ModelTransferTest` for iOS. Other option: leave what `NSURLSession` sends.
12. **`:shared` depends on `:data:generation` now,** and the app shows one line from it, so the linked and embedded library is proven in this part and not first in part 5.
13. **Eleven pull requests.** The four that only make code shared (3c to 3f) could be two, but each would pass 600 lines.
14. **iOS remembers the active download in its own small store,** `ActiveDownloadStore`, with the key `active_download` in the DataStore file `run_history`. Other option: three functions in the shared `RunHistoryStore`, which Android would never call.
15. **Wi-Fi only through the settings of the session,** and Low Data Mode is not refused. Android's `UNMETERED` does not look at Data Saver either. The session does not wait for a network: the transfer returns `NoNetwork` and the job tries again every 10 seconds, so the card shows "waiting for Wi-Fi" only when the network is missing. Other options: `waitsForConnectivity = true`, which also waits for a server that is down, also set `allowsConstrainedNetworkAccess = false`, or watch the network with `NWPathMonitor`, which is a second file that names a network library.
16. **The wait between two runs on iOS is n times 10 seconds,** the linear backoff of Android. WorkManager stops the growth at 5 hours. iOS has no such stop, because the app is in front and the user can stop the download. After a run without a network the wait is always 10 seconds.

## Approved with the plan

The developer approved the plan on 27 December 2026, these five points with it.

- The build downloads a native binary on each Mac that compiles for iOS (step 26). The developer allowed this download for the gate. The task makes it a part of the build.
- A new line in the version catalog: okio 3.17.0. The app already holds this version through DataStore.
- `gradle.properties`: `kotlin.mpp.enableCInteropCommonization=true`.
- The APK loses the asset `models.json` (decision 5), and `requirements.md` changes its choice for this file.
- One real download of the smallest model, on the `Motif_No_Model` emulator at the end of the part. It shows the changed Android download with the real WorkManager and the real server. The model is deleted in the app after it.

## Risks

| Risk | What we do |
|---|---|
| Only the simulator was tried. A real iPhone has less memory, and the engine may behave in another way | Milestone 5 is proven on the simulator only (decision 2 of the requirements). Nothing in this part claims more |
| SHA-256 took 49.5 s for 2.48 GB in a debug binary | Part 7 measures the release build in the simulator. If it is too slow there, the check gets an iOS form with CommonCrypto. The interface does not change |
| The engine cache is 788 MB for E2B with the CPU, and the space check keeps only 500 MB spare | Part 7, which has the first download from a card, decides whether the space check counts it. The number is in `docs/motif.md` section 7.2 |
| Cancel overlaps with the blocking call, against the note in the header | T-12 runs it in each benchmark run. No crash in any run so far, also not in the trial of step 28 with eight cancels, in the security test, and in the trial of step 44b with 51 cancels. A crash there stops the part and goes to the developer |
| The move changes the names of file classes on Android (`ModelFileCheckKt` becomes `ModelFileCheck_androidKt`) | Answered in step 4: no keep rule and no test names one. The worker class keeps its name |
| A waiting download job of an installed app meets the new worker | The class name and its input keys did not change, and no case of `ModelDownloadWorkerTest` did. No waiting job of an older build was tried |
| Koin rules and `MotifGraphTest` read file names and constructors | Answered in step 4: the two patterns changed, and `MotifGraphTest` passes |
| Kotlin 2.4.21 says that it is tested up to Xcode 26.4, and this is 27.3 | It worked in both gates. A build failure after an Xcode update is reported, not worked around |
| The library for the iPhone is not signed. A real iPhone needs it signed with the app | It belongs to the first signed build, after Milestone 5. The simulator takes the library as it is |
| `./gradlew check` on a Mac without network and without `engine/` fails | The message of step 26 says what to do. The folder survives `clean` |
| The download of iOS stops when the user leaves the app, and iOS may end the app there. On Android it goes on | Decision 9. The active download and T-8 make it go on at the next start. Part 7 shows it in the app, on the simulator |
| The benchmark test skips itself without the model, so a green `check` is no proof of AC-30 | The proof is the output of step 31 with ten rows and the file |

## Not verified

- A real iPhone or iPad: GPU, memory limits, speed, the signature, the backup itself.
- Compose resources for the model list.
- Kotlin 2.5.0 with cinterop.
- Whether the library connects to a server on a real iPhone, or only after days. In the simulator the security test saw no connection in five runs with the model.
- App Transport Security inside the app. The tests use `http://127.0.0.1` in a test binary. The app only uses `https`.
- The error that iOS gives when only mobile data or a hotspot is there. Apple's documentation names it, and the tests make it up. It can only be seen on a real iPhone, which Milestone 5 does not have.
- The iOS transfer over `https` and HTTP/2, and with the real server. The tests use HTTP/1.1 on the Mac.
- A model file that can't be read. No test of today covers it, on any platform.
- The device slice `ios-arm64` at run time. `check` links the framework for it, and in 3i the whole app was built for the iPhone without a signature. It never ran.
- The speed of SHA-256 on an Android phone with okio against `MessageDigest`. On the Mac both took about the same time (step 7).
- The size of a release build of the iOS app.
- The privacy manifest and the notices that the App Store asks for. The library brings no privacy manifest.

## Changes to the plan

- **Step 2, one more plugin.** `data/generation/build.gradle.kts` also applies `com.android.lint`, which is a part of AGP and no new library. The plugin for shared modules has no lint task for the code of a module, so without this line `./gradlew check` would no longer look at the 17 Android files and the manifest. With it, lint finds nothing, as before the move, and it finds a planted call that needs Android 14. The ten shared modules of part 2 have no lint either. They had none before part 2.
- **Step 3, one changed line.** `ModelCatalogTest` reads `models.json` by its path, so that path follows the move. It changes in the commit after the move, and every file of the move itself is a rename of 100%. The commit of the move does not build alone: the build file follows in the next one.
- **Step 4, one more rule.** `SharedCodeRulesTest` reads `:data:generation` from now on, as the table "Rules that read a path or a folder" says for the end of the part. So a file for one platform needs its ending from this pull request on.
- **Step 7, no parameter for the file system.** `ModelFiles` and `isIntactFileOf` always use `FileSystem.SYSTEM`. Nobody would pass another one, and behind the folders it would take the place of the last lambda in `ModelFiles { folder }`.
- **Step 7, `ModelTransfer` does not change yet.** It still takes a `File`, which the worker makes from the path. So `ModelTransferTest` passes unchanged. The type changes in step 14.
- **Step 7, one line in the setup of three tests.** `ModelDownloadWorkerTest` and the two repository tests give `ModelFiles` a path: `folder.root.toOkioPath()`. No case and no assertion changes.
- **Step 7, the check reads smaller blocks.** okio gives at most 8 KB for each read, whatever the caller asks for, so the check looks for a cancel more often. On the Mac the 2.48 GB file took 1.4 to 1.5 seconds, and 1.2 to 1.5 seconds with the old code.
- **Step 7, a link is not a ready file.** okio does not follow a link that has the name of a model file, and `File` did. The app makes no links.
- **Step 9, one more file.** `architecture-tests/build.gradle.kts` names the new place of `models.json`, or the rules would not run again after a change of the list.
- **Step 10, one test stays for Android.** The case about the size that Android has rounded up reads `ActivityManager`, so it is in the new `AndroidDeviceTest`. `TestFolder.kt` in `commonTest` is new too: it makes the folder of a shared test.
- **Step 12, the folder can be missing.** `FileBenchmarkRepository` takes `benchmarksFolder: () -> Path?`, not `() -> Path`. Android gives no external files folder when the storage is not there, and the test screen says so today.
- **Step 12, the rule about the external files folder names another file.** `ModelRulesTest` now allows `AndroidDevice.android.kt`, because that file asks Android for the folder, and not `FileBenchmarkRepository.kt`, as the table "Rules that read a path or a folder" says. `AndroidDevice` also gives the folder of the model files, so a new case in `AndroidDeviceTest` checks that this one is the private folder of the app.
- **Step 12, one text of a failure.** When the folder `benchmarks` can't be made, the test screen shows `IOException: failed to create directory`, where it showed `FileNotFoundException: ... (No such file or directory)`. Name, place, times and content of the file are the same, and so are the texts of the other three failures that were compared.
- **Step 13, one more test for Android.** `BackendFallbackTest` threw the exception of the Android library. In `commonTest` it throws one of Kotlin, and the new `BackendFallbackOnAndroidTest` keeps the case with the exception of the library.
- **Step 13, one more shared file.** `TestDataStore.kt` in `commonTest` opens the DataStore of both store tests.
- **Pull request 3e is three pull requests.** Steps 14 and 15 are 3e, step 17 is 3e2, and steps 16, 18 and 18a are 3e3, because all of them together pass 600 lines. `ModelTransferTest` already uses okio and moves in 3e3. So decision 13 now means thirteen pull requests.
- **Step 36, one part comes earlier.** The security report of part 2 wants the rule before the first connection of iOS. So the rule about `NSURLSession` and the other names that connect goes into 3e3, as step 18a. Swift, the project file and the engine stay in 3j.
- **Steps 14 and 15, no `expect fun modelTransfer` in `commonMain`.** Each platform has its own Koin module, which names its own class, so only the shared tests would call this function. It goes to `commonTest` in 3e3, with its actual functions in the test folders of the platforms.
- **Steps 15 and 16, the names of the files.** The format check wants a file with one class to have the name of the class. So the files are `HttpModelTransfer.android.kt` and `UrlSessionModelTransfer.ios.kt`. Where this plan says `ModelTransfer.android.kt` and `ModelTransfer.ios.kt`, it means these two.
- **Step 17, one server for both platforms.** `TestFileServer` with all its answers is in `commonTest`, and only the sockets are written twice, behind `expect fun openTestServerSocket`. There is no `startTestFileServer`.
- **Steps 16, 19 and 24, no task that waits for a network.** The plan wanted `waitsForConnectivity = true` and `onWaitingForNetwork()`. The builder found that such a task also waits when the server refuses the connection or its name is not found, and that it does not find a server that comes back: 45 seconds were tried. So iOS could not tell a missing Wi-Fi from a server that is down, and the card could say "waiting for Wi-Fi" for days. Now the task ends at once, the transfer returns `NoNetwork` only for an error that names a missing network, and the job tries again. `onWaitingForNetwork()` is gone from `TransferListener`. The Behavior section, decisions 15 and 16, steps 16, 18, 19, 22, 24 and 25, T-8b and T-24 follow. `ModelDownloadWorker` handles the new value: it tries again and does not count the run.
- **Step 16, the limits of time.** The transfer measures the reply timeout and the read timeout itself, with the values of Android, because the read timeout of Android does not run while the app writes. `timeoutIntervalForRequest` of iOS is 1 hour, so it does not end a transfer before them. Its default is 60 seconds.
- **Step 16, blocks in order and never more than one.** The delegate of the session hands each block to the coroutine and waits until it is taken, so only the coroutine writes. iOS stops reading from the connection while the delegate waits. With 2,500 MB the memory of the test process grew by 16 MB.
- **Step 16, redirects.** A redirect to another protocol is not followed, as on Android, and ends as `ServerError`. A redirect to another host gets the same headers as the first request, on both platforms.
- **Step 18, one assertion for Android only.** All 19 cases run on both platforms. When a connection is cut, `NSURLSession` drops the bytes that it holds and has not given out yet, so the file can end earlier than the sent bytes. The shared case checks that the file holds the start of the model and that the next run completes it. A new case in `ModelTransferOnAndroidTest` keeps the strict check that every sent byte is there.
- **Step 18, more cases.** One shared case for the redirect to another protocol. `ModelTransferOnIosTest` has nine cases: the settings of the session, the language, three for the result of an error, a refused port, the reply timeout, a stop, and a file that can't grow.
- **Step 18, the case about the progress waits for the reader.** On a busy Mac `NSURLSession` can give all missing bytes in one block. Then the first report is already the full size, and the case failed in 39 of 100 runs on the simulator beside 36 busy processes. Now the server sends the first half of the missing bytes, waits until the test has seen a report, and then sends the rest. No assertion changed. The fix came with 3f.
- **Step 18a, two names more.** The rule also refuses `contentsOfURL`, the form that Kotlin gives `dataWithContentsOfURL` in `NSData.create`, and a wildcard import of `platform.posix`, which would hide `socket`.
- **Pull request 3f is two pull requests.** Step 19 and its tests, now step 19a, are 3f. Steps 20 to 22 are 3f2. Together they pass 600 lines. So decision 13 now means fourteen pull requests.
- **Step 19, a run shows a `DownloadProgress`, not a `DownloadJobState`.** A run can only transfer or check. It never waits and is never idle, and with `DownloadJobState` the worker would need two cases that can't happen. So `DownloadProgress` is in `DownloadRun.kt`, and only its mapping to `Data` stays for Android. The job of iOS in step 24 makes a `DownloadJobState` of it, with the small function that Android has for this.
- **Step 19, the setup of `ModelDownloadWorkerTest`.** The worker takes one `DownloadRun` in place of `ModelFiles`, `DownloadSpace`, `ModelTransfer` and `RunHistoryStore`. So `workerFor`, which builds the worker in the test, puts the same four parts into a `DownloadRun`. No case and no assertion changes.
- **Step 19a, the server of T-26 stands still.** Its twin on Android is the case that cuts one byte later each time and ends in the eighth run, because only that one reaches the limit of loaded bytes. The case with the words "changing places" ends through the count of runs. In the shared case the server sends one byte more each time and then stands still, and the read timeout ends the run. With a cut connection the number of runs would change on iOS, because `NSURLSession` drops bytes that it has not given out yet (step 18). One `DownloadRun` does all eight runs, so the case also fails when a run counts the bytes of the run before it.
- **Step 20, the name of the file and of one function.** The file of Android is `WorkManagerDownloadJobs.android.kt`, for the reason of steps 15 and 16. `startWorkManagerToRescheduleCutOffDownloads` stays as a private function behind `resumeCutOffDownloads()`, because its name says why the line only asks for WorkManager. `DownloadJobsTest` names the new class in one line of its setup, and none of its cases changes.
- **Step 22, where the 25 cases of the repository went.** 20 are in `commonTest` and run on both platforms. Five are in the new `HuggingFaceModelRepositoryOnAndroidTest` with the real WorkManager, and only the new class name changed in them: the answer to the model choice is read without WorkManager, a stopped download keeps its partial file, a deleted download leaves no waiting job, resumed downloads start WorkManager on a background thread, and an open list follows a download, a stop, a failure and a delete. A stop and a list that follows it are the work of the job, so a fake would only repeat what the test told it. Step 25 tests a stop on iOS.
- **Step 22, the fake decides nothing.** `FakeDownloadJobs` keeps a list of the started models and shows the state that the test gives it. A start does not make it wait. So three shared cases have another setup: "a download with enough space" reads the list of started models and then lets the job wait, "a second model is not downloaded" lets the first job wait, and "a failure shows its reason" needs no stop. The name of one case lost its comma, which Kotlin/Native does not take.
- **Step 22, one new case for T-9.** The repository gives the mark "Recommended" with the real list for 12, 8, 6, 4 and 3 GB. No test did this with the real list before.
- **Pull request 3g is two pull requests.** Step 23 and its tests, now step 23a, are 3g. Steps 24 and 25 are 3g2. Together they pass 600 lines. So decision 13 now means fifteen pull requests.
- **Step 23, the DataStore files have a file of their own.** `PreferencesDataStore.ios.kt` has the name and the shape of its Android twin. Its two functions take the scope from outside, because a test has to close the first DataStore before it opens the second.
- **Step 23, a plain file with the name of a folder.** On iOS `readyFile` and `partialBytes` throw "Not a directory" when `models` is a plain file. `IosDevice` deletes such a file and makes the folder. The app never makes one, so nothing of the user is lost. A folder that can't be made throws nothing in `IosDevice`: the list shows the models as not installed, as on Android.
- **Step 23, the time of a benchmark file in the zone UTC** ends in `Z`, as on Android. The probe of the gate wrote `+00:00`.
- **Step 24, the wait is a constant.** The Behavior section says that the wait is a constructor value. The tests use virtual time, so nobody would pass another one.
- **Step 24, the name of the file.** It is `CoroutineDownloadJobs.ios.kt`, for the reason of steps 15 and 16.
- **Step 24, the order of the writes in a stop.** `stop` first forgets the active download and then ends the coroutine. An app that is killed between the two starts nothing at its next start. In the other order it would start the download that the user has stopped.
- **Step 24, a start and a stop go to their end when their caller is gone,** as an operation of WorkManager does. The user can leave the screen right after a tap on Stop. Without this the card would show the download for ever.
- **Step 24, an unexpected error in a run.** The job ends, the active download is forgotten, and the card shows the model as not installed, with its saved bytes and without a reason. WorkManager does the same with a worker that throws.
- **Step 25, more cases.** A stop right after the start, a stop during a wait, the order of the writes in a stop, a stop whose caller is gone, an unexpected error, a second start, a stop of another model, and a model that is not in the list. The case about the end of the app also reads the loaded bytes: they go on counting, so a resumed job is not the first run of a new one.
- **Step 25, a run that is cut is made up in the test.** `NSURLSession` drops bytes when a connection is cut (step 18), so the saved byte would not be known. The run after it loads from the test server.
- **Pull request 3h is two pull requests.** Steps 26 and 27 are 3h. Steps 28 to 31 are 3h2. Together they pass 600 lines. So decision 13 now means sixteen pull requests.
- **Step 26, `curl` and `unzip` of the Mac, not `java.net`.** `NetworkRulesTest` reads `build-logic` too, and it refuses `java.net` there until step 36. `InjectionRulesTest` refuses `javax.inject`, which a task needs for the services of Gradle. So the task starts the two programs, which are a part of macOS, and both rules stay as they are. Step 36 then has no exception to make for `EngineLibrary.kt`, but no rule sees its `curl` either.
- **Step 26, the task always runs.** It names no output, because Gradle makes the folder of an output before the task starts, and an empty folder would count as fetched. So each build for iOS compares the two binaries, which takes less than a second.
- **Step 27, the libraries of the build file.** `iosMain` names `koin-core`, which Android gets through `koin-android`. It came with step 29.
- **Step 28, the JSON schema needs a provider.** The engine of the gate only switched the constrained decoding on. The first try with a schema showed that this does nothing: the model answered in plain text, also to a schema that is not JSON, and no error came. The C library has no provider by default. The engine now names `LlGuidance` when a request has a schema. The app asks with a schema only in the format "JSON schema" of the test screen.
- **Step 28, a close does not go through `EngineClose`.** `litert_lm_engine_delete` gives no result and throws nothing that Kotlin can catch, so there is no failure to catch or to log.
- **Step 28, no callback and no `StableRef`.** The engine uses the blocking call. Each handle has one owner: `memScoped` releases the settings, the configs, the sampler, the arguments, the reply and the numbers when the function ends, `replyInNewConversation` releases the conversation in its `finally`, and `closeModel` releases the engine. A counter in a short trial saw 116 handles made and 116 released, none twice, over replies, errors, eight cancels, two failed loads and a close during a reply.
- **Step 28, a cancel right after the start.** The library can't stop while it reads the prompt. With a short prompt a cancel from 2 to 600 ms after the start ended within 0.3 seconds. In about the first millisecond the library forgot it, and the whole reply ran. The security test found this, and step 44b repeats the cancel. During the text it ended after 4 to 21 ms. With a long prompt on a slow phone the first part takes longer.
- **Step 28, `ModelRulesTest` allows two files,** the engine of iOS and `GenerationDataModule.ios.kt`, as the table "Rules that read a path or a folder" says.
- **Step 29, the scope is a definition with a name,** and `onClose` cancels it. So a test that closes its Koin also closes the DataStore files, and the next test can open them again.
- **Step 30, `IosDevice.deviceInfo` asks no `UIDevice`.** Apple marks `UIDevice` for the main thread, and `FileBenchmarkRepository` asks on `ioDispatcher`. To wait for the main thread would stop for ever when that thread waits for the benchmark, as in the test. `ProcessInfo`, which Apple calls thread-safe, gives the version, now always with three numbers (`iOS 27.3.0`). The model comes from the system call `uname`: `arm64` in the simulator, and on an iPhone its exact kind in place of only "iPhone".
- **Step 30, more cases.** The three stores of the Koin module use two files, and the parts that keep a state are one instance. The run with the model has a third case for the JSON schema.
- **Step 30, no fixed time in the case about the cancel.** The test measures the whole reply first, cancels the same reply after a quarter of that time, and wants its end before half of it.
- **Step 31, the result.** 10 of 10 recipes are valid without a retry, the slowest took 4336 ms and the median is 2884 ms. The gate had 4496 ms and 2917 ms. A long reply of 16.3 seconds was cancelled after 4.06 seconds and ended 16 ms later, and the next reply was right.
- **Step 26, a missing binary.** When one of the two binaries was missing, the task ended with a `FileNotFoundException`, and so did each build after it. Now it says which file is missing and deletes the folder, as for a wrong sum, so the next build fetches the library again.
- **Step 32, one more file.** `sharedCodeProof()` reads the list through `ModelRepository`, because the classes of a data module are `internal`. Only a file of Koin modules may name Koin, so the reading is in the new `SharedModules.kt`. It opens a Koin of its own and closes it again. It starts no download and loads no model. Without a model on the device it writes no file and only makes the empty folders `models` and `datastore`. With a ready model and no saved pick, the repository saves the pick, as on Android.
- **Step 32, the task owns one folder.** The task of the gate copied into `Frameworks` as a whole and would have deleted any other framework there. It now copies into `Frameworks/CLiteRTLM.framework`.
- **Step 33, the signature of the library.** It is not signed by Google, as the risks and the security list say. The binary for the iPhone has no signature at all, and the one for the simulator has the one that a linker writes without an identity. The simulator takes it. The first signed build, after Milestone 5, has to sign the binary for the iPhone.
- **Step 34, no rule in code.** No test says what `:shared` may depend on. So the table of `conventions.md` changes, and in `LayerRulesTest` only the words of one message.
- **Step 34, another simulator.** The picture is from a simulator of its own, "Motif Part 3", with the same device type. The iPhone 18 Pro was in use by the developer. `Motif.app` has 55.4 MB in the debug build for the simulator, and 46.2 MB of it are the library.
- **Step 35, the folder `engine/` is left out.** It holds the unpacked library, which is not our code, with an `Info.plist` of its own. The rules skip it only at the top of the project, as `docs/`. `ProductionFiles.kt` also gives the build files, which `SharedCodeRulesTest` found by itself before, and `readAll`, which fails when a rule finds no file to read.
- **Step 36, no exception for `java.net`.** `EngineLibrary.kt` starts `curl` (step 26). So the rule says that no other file of the build starts a program, names `curl`, or opens a connection with `java.net` or `toURL`. It reads `build-logic` and every `.gradle.kts` file.
- **Step 36, planted faults that stay.** Step 18a was checked by hand only. The rule for `NSURLSession` and the one for the other ways to connect now have their test with a planted fault.
- **Step 37, a little wider.** In Swift the rule finds every `Type(contentsOf:)`, not only `Data` and `String`. In the project file it also finds `DevelopmentTeam`, the older form of the team.
- **Step 38, two more places.** A `.def` file that binds every header (`*` or `modules`) is found, and so is a build file that names a header. In Swift and in the project file the rule also finds `LiteRTLM` and `LiteRT-LM`, the names of the Swift package.
- **Step 39, `kotlinx.cinterop` in the domain.** The plan allows a domain file only `platform.Foundation`, but `CharacterCategory.ios.kt` of part 2 needs `kotlinx.cinterop` to read the answer of Foundation. It is a part of Kotlin and brings no library of iOS, so the rule allows it. The rule also reads a name that is written out in the code without an import, and it reads the `api` modules.
- **Step 39, `platform.UIKit` is not on the list of `:data:generation`.** Nothing uses it since step 30.
- **Step 40, `requirements.md` stays as it is.** It holds no sentence that is wrong now. The rows under "Risks", "Not verified", "Rules that read a path or a folder" and "What the security tester looks at" say what the building has shown.
- **Step 42, the network of the Mac stayed on.** Gradle ran with `--offline`, and `curl` had a proxy that does not exist, so a download would have failed. The compile passed. With one changed character in the pinned sum of the simulator binary the task failed, named both sums and deleted the folder. The change of one character in the sum of the archive was tried in 3h.
- **Step 44, one pull request more.** The fixes for the security report are 3j2, so the code stays apart from the documents. So decision 13 now means seventeen pull requests.
- **Step 44a, what steps 26 and 42 say about the two binaries** is true for 3h to 3j. Since then one sum covers every file, and one message says that a file was changed, removed or added. The message no longer names the file.
- **Step 44b, the early moments are real now.** `withTimeoutOrNull` rounds a time up to whole milliseconds. So the tries of the security report at 0.2, 0.5 and 0.8 ms were all at 1 ms. The case now sleeps on the thread of the test and then cancels. At 0.2 ms the reply had not reached the library yet and ended at once. At 0.5 ms it was so in some runs. So the lost moments begin at about 0.5 ms.
- **Step 44c, three names more than the report asks for.** `teamID`, `signingCertificate` and `provisioningProfiles` are the names in the `.plist` file that an export of the app takes. `team-identifier` is the name in an `.entitlements` file.
- **Step 44f, a link above the library is still followed.** When `engine/` itself is a link to the folder of another worktree, a failed check deletes the library there. This was tried once after the fix. Nothing in the project makes such a link, and `docs/project-overview.md` says not to make one.
- **After the test report, problem 3 stays open.** When a file has the wrong content, some tests fail without a reason, because the message holds the bytes of both files and Gradle throws it away. Compare the bytes with a yes-or-no check when somebody works on these tests.
- **After the test report, `conventions.md`.** The rows of `./gradlew test` and `./gradlew check` now say that neither of them compares the pictures, and that `check` builds no APK and skips the benchmark of the engine.
