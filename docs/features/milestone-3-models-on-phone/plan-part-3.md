# Milestone 3, part 3: the download plan

Status: Approved

Approved by the developer on 25 December 2026, with three answers: a failed download forgets its error at a restart (decision 1), the permissions are in the manifest of `:data:generation` (decision 2), and git is done as in parts 1 and 2.

Part 3 of `parts.md`, in nine pull requests: 3a to 3i. It completes AC-6, AC-8, AC-9, AC-14, AC-16, AC-17, AC-18 and AC-19. It also builds the data half of AC-10, AC-12, AC-13, AC-20 to AC-25, which part 4 completes with the screen.

The builder follows `.claude/rules/preferences.md`, `conventions.md` and `clean-code.md`. That means: no comments, names that say what the code does, small functions, at most two levels of nesting, expected failures as sealed results, and `CancellationException` is never caught.

## Approach

- A download is one WorkManager job for each model. The job does four things in a row: it checks the free space, transfers the missing bytes into a partial file, checks the size and the SHA-256, and gives the file its final name. Only then does the file lookup of part 1 see the model as ready.
- The transfer is plain `HttpURLConnection`, as in the Gallery. It knows nothing about WorkManager, so it is tested on the computer against a small server in the test code.
- WorkManager keeps a job that waits or runs over a restart of the app. The repository reads its state as a flow and joins it with what the files say. Why a download failed is kept in memory only, so a restart forgets it, as `requirements.md` assumes. Our own code stores nothing about a download.
- The repository stays the only door for the screens of part 4: `download`, `stop`, `delete` and the states of the models. No screen and no button calls them in this part.
- The worker class holds the steps of a job and no rule of its own. Each rule lives in a small class that is tested without Android: the file check, the free space, the transfer.

Paths below use `K` for `src/main/kotlin/dev/taiphuong/motif` and `T` for `src/test/kotlin/dev/taiphuong/motif`. `D` is `domain/generation/K/domain/generation`, `DT` is `domain/generation/T/domain/generation`, `G` is `data/generation/K/data/generation`, `GT` is `data/generation/T/data/generation`, and `CT` is `core/testing/K/core/testing`.

## Architecture

```mermaid
flowchart TD
    app[":app<br/>CHANGED: MotifApplication gives WorkManager its worker factory,<br/>the manifest removes WorkManager's own start"]
    domain[":domain:generation<br/>NEW: DownloadFailure, ModelDownloadResult, DeleteModel<br/>CHANGED: ModelState, ModelRepository"]
    repo["HuggingFaceModelRepository<br/>CHANGED: download, stop, delete, states of a download"]
    jobs["DownloadJobs<br/>NEW: one unique job for each model, its state as a flow"]
    worker["ModelDownloadWorker<br/>NEW: space, transfer, check, final name"]
    transfer["ModelTransfer<br/>NEW: HttpURLConnection, Range, partial file"]
    check["ModelFileCheck, DownloadSpace, PhoneMemory<br/>NEW"]
    files["ModelFiles<br/>CHANGED: the partial file, the final name, delete"]
    note["DownloadNotification<br/>NEW: progress and Stop"]
    failures["DownloadFailures<br/>NEW: why a download failed, in memory"]
    testing[":core:testing<br/>CHANGED: FakeModelRepository"]
    rules[":architecture-tests<br/>NEW: NetworkRulesTest"]
    wm[("WorkManager<br/>keeps the jobs")]
    hf[("huggingface.co<br/>and the host it redirects to")]
    folder[("models/ folder<br/>name.part, then name")]

    app --> repo
    repo --> domain
    repo --> jobs
    repo --> files
    repo --> check
    repo --> failures
    jobs --> wm
    wm --> worker
    worker --> transfer
    worker --> check
    worker --> files
    worker --> note
    worker --> failures
    transfer --> hf
    files --> folder
    testing --> domain
    rules -.reads.-> transfer
```

Everything between `repo` and `note` is in `:data:generation` and is `internal`.

## Main flow

```mermaid
sequenceDiagram
    participant Caller as Caller (a screen of part 4, a test today)
    participant Repo as ModelRepository
    participant Jobs as DownloadJobs
    participant WM as WorkManager
    participant Worker as ModelDownloadWorker
    participant Transfer as ModelTransfer
    participant HF as huggingface.co
    participant Files as ModelFiles

    Caller->>Repo: download(E2B)
    Repo->>Repo: free space >= missing bytes + 500 MB?
    alt too little space
        Repo-->>Caller: NoSpace, state Failed(NoSpace)
    else enough space
        Repo->>Jobs: start(E2B)
        Jobs->>WM: enqueueUniqueWork(KEEP, unmetered)
        Repo-->>Caller: Started, state WaitingForWifi
    end
    WM->>Worker: doWork() when Wi-Fi is there
    Worker->>Worker: setForeground(notification), goes on if Android refuses
    Worker->>Transfer: download(info, partial file)
    Transfer->>HF: GET, Range: bytes=N-, Accept-Encoding: identity
    alt 206 with a range from N
        HF-->>Transfer: the bytes from N on
        Transfer->>Files: append to name.part
    else 200
        HF-->>Transfer: the whole file
        Transfer->>Files: write name.part from byte 0
    end
    Transfer-->>Worker: progress every second, state Downloading
    alt the connection ends early
        Transfer-->>Worker: Interrupted
        Worker-->>WM: retry, the partial file stays
    else all bytes are saved
        Transfer-->>Worker: Complete
        Worker->>Worker: size and SHA-256, state Checking
        alt both match
            Worker->>Files: name.part becomes name
            Worker-->>WM: success, state Ready, picked if nothing else is
        else one differs
            Worker->>Files: delete name.part
            Worker-->>WM: failure, state Failed(CheckFailed)
        end
    end
```

## Data and API

`:domain:generation`, changed and new:

```kotlin
sealed interface ModelState {
    data class NotInstalled(val savedBytes: Long = 0) : ModelState
    data class WaitingForWifi(val savedBytes: Long) : ModelState
    data class Downloading(val savedBytes: Long) : ModelState
    data object Checking : ModelState
    data object Ready : ModelState
    data class Failed(val reason: DownloadFailure, val savedBytes: Long) : ModelState
}

sealed interface DownloadFailure {
    data class NoSpace(val missingBytes: Long) : DownloadFailure
    data object NoAccess : DownloadFailure
    data object CheckFailed : DownloadFailure
    data object ServerError : DownloadFailure
}

sealed interface ModelDownloadResult {
    data object Started : ModelDownloadResult
    data object NoSpace : ModelDownloadResult
    data object OtherDownloadActive : ModelDownloadResult
    data object NotNeeded : ModelDownloadResult
}

interface ModelRepository {
    val models: Flow<List<ModelItem>>
    suspend fun pick(id: ModelId): ModelPickResult
    suspend fun pickedFile(): ModelFile?
    suspend fun download(id: ModelId): ModelDownloadResult
    suspend fun stop(id: ModelId)
    suspend fun delete(id: ModelId)
    fun phoneMemoryGb(): Int
}

class DeleteModel @Inject constructor(modelRepository: ModelRepository, engine: ModelEngine) {
    suspend operator fun invoke(id: ModelId)
}
```

`:data:generation`, new and all `internal`:

```kotlin
suspend fun File.isIntactFileOf(info: ModelInfo): Boolean

class DownloadSpace(freeBytes: () -> Long) {
    fun missingBytes(info: ModelInfo, savedBytes: Long): Long
}

class PhoneMemory(totalBytes: () -> Long) { fun totalGb(): Int }

sealed interface TransferResult { Complete, Interrupted, Refused, ServerError }

class ModelTransfer(baseAddress: String, connectTimeout: Duration, readTimeout: Duration) {
    suspend fun download(info: ModelInfo, partialFile: File, onProgress: suspend (Long) -> Unit): TransferResult
}

@HiltWorker
class ModelDownloadWorker(context, parameters, catalog, files, space, transfer, failures, runHistory, notification) : CoroutineWorker

class RunHistoryStore(dataStore: DataStore<Preferences>) {
    suspend fun startJob(id: ModelId, savedBytes: Long)
    suspend fun keepProgress(id: ModelId, savedBytes: Long): Boolean
    suspend fun addRunWithoutProgress(id: ModelId): Int?
}

class DownloadNotification(context: Context) {
    fun foregroundInfo(info: ModelInfo, progress: DownloadProgress, stop: PendingIntent): ForegroundInfo
}

class DownloadFailures {
    val byModel: StateFlow<Map<ModelId, DownloadFailure>>
    fun report(id: ModelId, failure: DownloadFailure)
    fun forget(id: ModelId)
}

sealed interface DownloadJobState { Idle, Waiting, Transferring(savedBytes), Checking }

class DownloadJobs(workManager: WorkManager) {
    fun start(id: ModelId)
    fun stop(id: ModelId)
    fun state(id: ModelId): Flow<DownloadJobState>
}
```

`ModelFiles` gets `partialFile(info)`, `partialBytes(info)`, `install(info)`, `deletePartial(info)` and `delete(info)`. Each class with an Android source has an `@Inject` constructor for the app and a plain one for tests, as `ModelFiles` has today.

## Behavior

The files:

- **The partial file** is `models/{file name}.part`. The app makes the `models` folder itself when it is missing.
- **The file check** compares the length first and reads the file only when the length is right. The SHA-256 is read in blocks, off the main thread, and can be cancelled between two blocks.
- **The final name** is given with a rename inside the folder. A file with the final name and a wrong size is replaced by it.
- **The free-space rule:** the bytes of the file that are still missing, plus 500 MB. `missingBytes` gives 0 when there is enough, and else how much is missing.
- **The memory of the phone** is read as the Gallery reads it: `advertisedMem` from Android 14, `totalMem` before it, divided by 1024³ and rounded down to a whole number. (Changed in part 4, pull request 4k3: `totalMem` on every version, rounded up. `advertisedMem` can be a size that Android rounded up in units of 1000, and a phone with 4 GB read 7.)

The transfer:

- **The address** is `{base address}/{repository}/resolve/{revision}/{file}?download=true`. The base address is `https://huggingface.co` in the app and the address of the test server in the tests.
- **The request** always carries `Accept-Encoding: identity` and `User-Agent: Motif`, so it says nothing about the phone. With N saved bytes above 0 it carries `Range: bytes=N-`. The connect timeout is 30 seconds and the read timeout 60 seconds, as in the Gallery.
- **206 with a `Content-Range` that starts at N and a `Content-Length` of exactly the missing bytes:** the bytes are added to the partial file. **200 with a `Content-Length` of exactly the listed size:** the partial file is written again from its first byte.
- **200 or 206 with another length or no length, or 206 with another range:** `ServerError`. This is decided before the partial file is opened, so the saved bytes stay.
- **401 or 403:** `Refused`. **Every other status:** `ServerError`. The partial file stays in both cases.
- **The connection ends before the last byte, a timeout, or any other `IOException`:** `Interrupted`. The saved bytes stay.
- **A partial file that already has all bytes:** `Complete`, with no request.
- **The end of the reply:** `Complete` when the partial file has at least the size of the list, else `Interrupted`. The transfer stops at the listed size (pull request 3j), so the partial file is never longer than the list says.
- **Progress** is reported at most once a second and once at the end. A stop is noticed between two blocks of bytes, and once more after the reply is there and before the partial file is opened. A stopped run whose reply comes late then does not touch the file.

The job:

- **One unique job for each model,** named by the model's id, with `ExistingWorkPolicy.KEEP`. A second `start` while the first job waits or runs changes nothing. After a job that ended, `start` makes a new one.
- **Only on an unmetered network** (`NetworkType.UNMETERED`). The job is not an expedited job.
- **The worker checks the free space again** at the start of each run, with the same rule. A disk that fills up during a download then ends as `Failed(NoSpace)` at the next run, and not as an endless row of retries.
- **Results:** `Interrupted` is "try again" with WorkManager's default wait, 30 seconds and then longer, as long as the rule of the next point allows it. `Refused`, `ServerError`, no space and a failed check are "failed". The worker reports the reason to `DownloadFailures` before it ends. A model id that is no longer in the list is "failed" with no reason.
- **The job gives up without progress:** a run made progress when the partial file is larger after the run than it ever was in this job. The fifth run in a row that ends as `Interrupted` without progress ends the job as `Failed(ServerError)`. The partial file stays. Part 4 raised the limit to ten runs (`plan-part-4.md`, answer 11).
  - `RunHistoryStore` keeps two numbers for each model in its own file, so they stay over a restart of the app: the most bytes that the partial file had in this job, and the count of runs in a row without progress.
  - A run with progress keeps its size as the most bytes and starts the count at 0. This holds for every ending of the transfer, also when Android stops the run. A stopped run never adds to the count.
  - The first run of a job (`runAttemptCount` is 0) starts both again: the count at 0, and the most bytes at the size of the partial file at that moment. Without a saved number the most bytes are 0.
  - A count that can't be saved ends the job as `Failed(ServerError)`. Progress that can't be saved is no progress. A start of both numbers that can't be saved is ignored.
- **Stop** cancels the job. The partial file stays, and the state is what the files say: not installed, with the saved bytes.
- **The notification** is asked for at the start of each run and again with each progress. When Android refuses the foreground service, the worker goes on. It catches `IllegalStateException` and then calls `ensureActive()`, because `CancellationException` is an `IllegalStateException` too and must go through.
- **The notification itself:** the channel "Model downloads" with low importance, Android's own download icon, the title "Downloading {name}", the text "1.9 of 3.5 GB" with a bar, or "Checking the file" with a bar that has no fixed part, and one action, "Stop". A tap opens the app through its launch intent. It is built with the platform's `Notification.Builder`, so no library is added.

The repository:

- **The state of a model,** in this order: a complete file is `Ready`. Else a job that waits is `WaitingForWifi`, a job that transfers is `Downloading`, a job that checks is `Checking`. Else a failure in `DownloadFailures` is `Failed`. Else `NotInstalled`. Each carries the bytes of the partial file where the type has them.
- **`download`:** a ready model or an id that is not in the list gives `NotNeeded`. Another model whose job waits or runs gives `OtherDownloadActive`. Too little space gives `NoSpace`, and the repository reports it to `DownloadFailures`. In these three cases no job starts. Else the job starts and the result is `Started`.
- **A failure is forgotten** at the next `download` or `delete` of its model, and at a restart of the app, because `DownloadFailures` lives in memory. It is one object for the worker and the repository, so a failure of a job that ran in the background shows when the app is opened in the same process.
- **`stop`** cancels the job of this model. **`delete`** cancels the job, removes the file and the partial file, and reads the models again, so the pick moves by the rule of part 1.
- **`DeleteModel`** closes the engine first when the model is the picked one, and then calls `delete`. Only the picked model can be loaded, because `PickModel` closes the engine at each new pick. Part 5 gives both the session.
- **After a restart** WorkManager still has the job. A job that waited or ran goes on. A job that failed counts as no job, so the row shows what the files say: not installed, with the saved bytes.

The project:

- **Permissions:** `INTERNET`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_DATA_SYNC` and `POST_NOTIFICATIONS`, and the service type `dataSync` on WorkManager's `SystemForegroundService`. They are declared in the manifest of `:data:generation`, next to the code that needs them. The question about notifications is part 4.
- **WorkManager starts with the app's own setup:** `MotifApplication` is its `Configuration.Provider` with Hilt's worker factory, and the manifest of `:app` removes `WorkManagerInitializer`.
- **The network rule:** no production Kotlin file other than `ModelTransfer.kt` imports from `java.net`, `javax.net`, `android.net.http`, `okhttp3` or `io.ktor`.

## Steps

### Pull request 3a: `milestone-3/3a-download-checks`

- [x] 1. The partial file of a model
      Files: `G/ModelFiles.kt` (change: `partialFile`, `partialBytes`, the folder is made when missing), `GT/ModelFilesTest.kt` (change)
      Check: `./gradlew :data:generation:testDebugUnitTest`
- [x] 2. The states and the failures of a download
      Files: `D/ModelRepository.kt` (change: `ModelState`, new `DownloadFailure`), `G/HuggingFaceModelRepository.kt` (change: `NotInstalled` carries the saved bytes), `CT/FakeModelRepository.kt`, `feature/benchmark/impl/T/feature/benchmark/impl/BenchmarkStates.kt`, `GT/HuggingFaceModelRepositoryTest.kt` (change)
      Check: `./gradlew :domain:generation:test :data:generation:testDebugUnitTest :feature:benchmark:impl:testDebugUnitTest`
- [x] 3. The file check (data half of AC-19 and AC-20)
      Files: `G/ModelFileCheck.kt` (new), `GT/ModelFileCheckTest.kt` (new)
      Check: `./gradlew :data:generation:testDebugUnitTest`
- [x] 4. The free-space rule and the memory of the phone (data half of AC-10 and AC-11)
      Files: `G/DownloadSpace.kt` (new), `G/PhoneMemory.kt` (new), `GT/DownloadSpaceTest.kt` (new), `GT/PhoneMemoryTest.kt` (new)
      Check: `./gradlew :data:generation:testDebugUnitTest`, then `./gradlew spotlessApply` and `./gradlew check`

### Pull request 3b: `milestone-3/3b-transfer`

- [x] 5. The small server of the tests
      Files: `GT/TestFileServer.kt` (new: serves one byte array on `ServerSocket`, answers a range or ignores it, and records the headers of each request)
      Check: used by step 6
- [x] 6. The transfer: a new download, a resume, a server that ignores the range (AC-17)
      Files: `G/ModelTransfer.kt` (new), `GT/ModelTransferTest.kt` (new)
      Check: `./gradlew :data:generation:testDebugUnitTest`, then `./gradlew spotlessApply` and `./gradlew check`

### Pull request 3c: `milestone-3/3c-transfer-errors`

- [x] 7. A connection that ends early and the two timeouts (AC-18)
      Files: `G/ModelTransfer.kt`, `GT/TestFileServer.kt` (change: can cut a reply and can stand still), `GT/ModelTransferTest.kt` (change)
      Check: `./gradlew :data:generation:testDebugUnitTest`
- [x] 8. 401, 403, another status, a wrong range, and a partial file that is complete (data half of AC-21)
      Files: `G/ModelTransfer.kt`, `GT/TestFileServer.kt` (change: can answer with a fixed status), `GT/ModelTransferTest.kt` (change)
      Check: `./gradlew :data:generation:testDebugUnitTest`, then `./gradlew spotlessApply` and `./gradlew check`

### Pull request 3d: `milestone-3/3d-workmanager-setup`

- [x] 9. WorkManager and `hilt-work` in the build
      Files: `gradle/libs.versions.toml` (change: `work-runtime` and `work-testing` 2.12.0, `androidx.hilt:hilt-work` and `androidx.hilt:hilt-compiler` 1.4.0), `app/build.gradle.kts` (change)
      Check: `./gradlew :app:assembleDebug`
- [x] 10. The app gives WorkManager its worker factory
      Files: `app/K/MotifApplication.kt` (change: `Configuration.Provider`), `app/src/main/AndroidManifest.xml` (change: `WorkManagerInitializer` removed)
      Check: `./gradlew :app:processDebugMainManifest` and the merged manifest has no `WorkManagerInitializer`. Then `./gradlew spotlessApply`, `./gradlew check` and `./gradlew assembleRelease`

### Pull request 3e: `milestone-3/3e-download-worker`

- [x] 11. Robolectric for the tests of `:data:generation`
      Files: `data/generation/build.gradle.kts` (change: `work-runtime`, `hilt-work`, the KSP processor of `androidx.hilt`, `work-testing` and `robolectric` for tests, Android resources in unit tests), `data/generation/src/test/resources/robolectric.properties` (new, `sdk=37`)
      Check: `./gradlew :data:generation:testDebugUnitTest`
- [x] 12. The progress of a job as WorkManager data, and the failures in memory
      Files: `G/DownloadWorkData.kt` (new: `DownloadProgress`, and both ways between it and `Data`), `G/DownloadFailures.kt` (new), `GT/DownloadWorkDataTest.kt` (new), `GT/DownloadFailuresTest.kt` (new)
      Check: `./gradlew :data:generation:testDebugUnitTest`
- [x] 13. `ModelDownloadWorker` (AC-18, AC-19, data half of AC-20 and AC-21)
      Files: `G/ModelDownloadWorker.kt` (new), `G/ModelFiles.kt` (change: `install`, `deletePartial`), `GT/ModelDownloadWorkerTest.kt` (new, with `TestListenableWorkerBuilder` and the server of step 5), `GT/ModelFilesTest.kt` (change)
      Check: `./gradlew :data:generation:testDebugUnitTest`, then `./gradlew spotlessApply` and `./gradlew check`

### Pull request 3f: `milestone-3/3f-download-notification`

- [x] 14. The notification (AC-14)
      Files: `G/DownloadNotification.kt` (new), `data/generation/src/main/res/values/strings.xml` (new: the channel, the title, the two texts, "Stop"), `GT/DownloadNotificationTest.kt` (new)
      Check: `./gradlew :data:generation:testDebugUnitTest`
- [x] 15. The worker shows it and goes on when Android refuses it (AC-14, AC-16)
      Files: `G/ModelDownloadWorker.kt` (change), `GT/ModelDownloadWorkerTest.kt` (change)
      Check: `./gradlew :data:generation:testDebugUnitTest`
- [x] 16. The permissions and the service type (AC-9)
      Files: `data/generation/src/main/AndroidManifest.xml` (change)
      Check: `./gradlew :app:processReleaseMainManifest` and the merged manifest has the four permissions and `dataSync` on `SystemForegroundService`. Then `./gradlew spotlessApply` and `./gradlew check`

### Pull request 3g: `milestone-3/3g-download-jobs`

- [x] 17. One unique job for each model, with its state as a flow (data half of AC-12, AC-13 and AC-25)
      Files: `G/DownloadJobs.kt` (new), `G/GenerationDataModule.kt` (change: provides `WorkManager`), `GT/DownloadJobsTest.kt` (new, with `WorkManagerTestInitHelper`)
      Check: `./gradlew :data:generation:testDebugUnitTest`, then `./gradlew spotlessApply` and `./gradlew check`

### Pull request 3h: `milestone-3/3h-repository-download`

- [x] 18. The contract: `download`, `stop`, the memory of the phone
      Files: `D/ModelRepository.kt` (change: three functions, new `ModelDownloadResult`), `CT/FakeModelRepository.kt` (change)
      Check: `./gradlew :domain:generation:test :core:testing:assemble`
- [x] 19. The repository starts and stops a download and shows its state (data half of AC-10, AC-12, AC-22, AC-23)
      Files: `G/HuggingFaceModelRepository.kt` (change), `GT/HuggingFaceModelRepositoryTest.kt` (change), `GT/HuggingFaceModelRepositoryDownloadTest.kt` (new, with Robolectric and `WorkManagerTestInitHelper`)
      Check: `./gradlew :data:generation:testDebugUnitTest :feature:benchmark:impl:testDebugUnitTest`, then `./gradlew spotlessApply` and `./gradlew check`

### Pull request 3i: `milestone-3/3i-delete-model`

- [x] 20. `delete` in the repository (AC-6, data half of AC-24)
      Files: `D/ModelRepository.kt` (change), `G/ModelFiles.kt` (change: `delete`), `G/HuggingFaceModelRepository.kt` (change), `CT/FakeModelRepository.kt` (change), `GT/HuggingFaceModelRepositoryDownloadTest.kt`, `GT/ModelFilesTest.kt` (change)
      Check: `./gradlew :data:generation:testDebugUnitTest`
- [x] 21. `DeleteModel` (data half of AC-24)
      Files: `D/usecase/DeleteModel.kt` (new), `DT/usecase/DeleteModelTest.kt` (new)
      Check: `./gradlew :domain:generation:test`
- [x] 22. A rule: only the transfer opens a network connection (AC-8)
      Files: `architecture-tests/src/test/kotlin/dev/taiphuong/motif/architecture/NetworkRulesTest.kt` (new)
      Check: `./gradlew :architecture-tests:test`, then `./gradlew spotlessApply` and `./gradlew check`
- [x] 23. The end of the part
      Check: `./gradlew check --rerun-tasks`, `./gradlew verifyRoborazziDebug`, `./gradlew assembleRelease`, the Python tests, every flow once on the emulator with the debug build, and `smoke.yaml` once with the release build

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-19 | unit | Given a model with no partial file, then its saved bytes are 0 and the `models` folder exists after the partial file is asked for. Given a partial file of 7 bytes, then the saved bytes are 7 | `ModelFilesTest` |
| T-2 | AC-19 | unit | Given a file with the size and the SHA-256 of the list, then the check passes | `ModelFileCheckTest` |
| T-3 | AC-20 | unit | Given a file that is one byte short, then the check fails. Given a file with the right size and one changed byte, then the check fails | `ModelFileCheckTest` |
| T-4 | AC-10 | unit | Given a model of 100 bytes with 40 saved and a margin of 500 MB, when the free space is 60 bytes plus the margin, then nothing is missing. When it is one byte less, then 1 byte is missing | `DownloadSpaceTest` |
| T-5 | AC-11 | unit | Given 12 × 1024³ bytes, then the phone has 12 GB. Given one byte less, then 11 GB | `PhoneMemoryTest` |
| T-6 | AC-17 | unit | Given no partial file, when the transfer runs, then the request has `Accept-Encoding: identity` and no `Range`, its path is `/{repository}/resolve/{revision}/{file}?download=true`, and the partial file holds the bytes of the server | `ModelTransferTest` |
| T-7 | AC-17 | unit | Given a partial file of N bytes, when the transfer runs, then the request has `Range: bytes=N-`, the reply is 206, and the partial file is the first N bytes followed by the rest | `ModelTransferTest` |
| T-8 | AC-17 | unit | Given a partial file of N wrong bytes and a server that ignores the range, when the reply is 200, then the partial file holds only the bytes of the server | `ModelTransferTest` |
| T-9 | AC-17 | unit | Given a transfer, then progress is reported with the saved bytes, and the last report is the full size | `ModelTransferTest` |
| T-10 | AC-18 | unit | Given a server that closes the connection after half of the bytes, then the result is `Interrupted` and the partial file keeps that half. When the transfer runs again against a whole server, then the file is complete | `ModelTransferTest` |
| T-11 | AC-18 | unit | Given a server that stands still and a read timeout of 200 ms, then the result is `Interrupted` and nothing is thrown | `ModelTransferTest` |
| T-12 | AC-21 | unit | Given a reply 401 or 403, then the result is `Refused` and the partial file is unchanged | `ModelTransferTest` |
| T-13 | AC-21 | unit | Given a reply 500, or a 206 whose range starts at another byte, then the result is `ServerError` and the partial file is unchanged | `ModelTransferTest` |
| T-14 | AC-17 | unit | Given a partial file with all bytes, then the result is `Complete` and the server gets no request | `ModelTransferTest` |
| T-15 | AC-9 | project | Given the merged manifest of the debug build after 3d, then it does not name `WorkManagerInitializer` | step 10 |
| T-16 | AC-19 | unit | Given a progress with saved bytes, or the check, when it is written to WorkManager data and read back, then it is the same value. Given empty data, then the progress is 0 saved bytes | `DownloadWorkDataTest` |
| T-42 | AC-20 | unit | Given a reported failure, then `byModel` holds it for that model only. When it is forgotten, then `byModel` is empty | `DownloadFailuresTest` |
| T-17 | AC-19 | unit | Given a server with the file of the list, when the worker runs, then the result is success, the file has its final name, and no partial file is left | `ModelDownloadWorkerTest` |
| T-18 | AC-20 | unit | Given a server whose file has the right size and another SHA-256, when the worker runs, then the result is failure, `CheckFailed` is reported for the model, and neither the file nor the partial file exists | `ModelDownloadWorkerTest` |
| T-19 | AC-18 | unit | Given a server that closes the connection early, when the worker runs, then the result is retry and the partial file keeps its bytes | `ModelDownloadWorkerTest` |
| T-20 | AC-21 | unit | Given a reply 403, then the result is failure and `NoAccess` is reported. Given a reply 500, then `ServerError` is reported. The partial file stays | `ModelDownloadWorkerTest` |
| T-21 | AC-10 | unit | Given too little free space, when the worker runs, then the result is failure, `NoSpace` with the missing bytes is reported, and the server gets no request | `ModelDownloadWorkerTest` |
| T-22 | AC-14 | unit | Given a progress of 1.9 of 3.5 GB, then the notification has the title "Downloading {name}", the text "1.9 of 3.5 GB", a bar at that part, one action "Stop", the channel "Model downloads" and the type `dataSync`. Given the check, then the text is "Checking the file" and the bar has no fixed part | `DownloadNotificationTest` |
| T-23 | AC-14 | unit | Given a worker run, then it asks for the foreground notification before the first byte is asked for | `ModelDownloadWorkerTest` |
| T-24 | AC-16 | unit | Given Android refuses the foreground notification, when the worker runs, then the result is still success and the file has its final name | `ModelDownloadWorkerTest` |
| T-25 | AC-9 | project | Given the merged manifest of the release build, then it has `INTERNET`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_DATA_SYNC` and `POST_NOTIFICATIONS`, and `SystemForegroundService` has the type `dataSync`. The security report lists every permission | step 16 |
| T-26 | AC-12 | unit | Given a start for a model, then one job exists for it. Given a second start, then there is still one job | `DownloadJobsTest` |
| T-27 | AC-13 | unit | Given a started job, then it asks for an unmetered network, and its state is `Waiting` until the network is there | `DownloadJobsTest` |
| T-28 | AC-25 | unit | Given the WorkManager states enqueued, running with progress, running with the check, failed, succeeded and cancelled, then the job states are `Waiting`, `Transferring`, `Checking`, `Idle`, `Idle` and `Idle` | `DownloadJobsTest` |
| T-29 | AC-23 | unit | Given a job that waits, when it is stopped, then its state is `Idle` | `DownloadJobsTest` |
| T-30 | AC-12 | unit | Given enough space, when a model is downloaded, then the result is `Started` and its state is `WaitingForWifi` with the bytes of the partial file | `HuggingFaceModelRepositoryDownloadTest` |
| T-31 | AC-10 | unit | Given too little space, when a model is downloaded, then the result is `NoSpace`, its state is `Failed(NoSpace)` with the missing bytes, and no job exists | `HuggingFaceModelRepositoryDownloadTest` |
| T-43 | AC-21 | unit | Given a failure that is reported for a model with a partial file, then its state is `Failed` with that reason and the saved bytes. When the model is downloaded again, then the failure is gone. Given a repository with new `DownloadFailures`, as after a restart, then the state is `NotInstalled` with the saved bytes | `HuggingFaceModelRepositoryDownloadTest` |
| T-32 | AC-22 | unit | Given one model whose job waits, when the other model is downloaded, then the result is `OtherDownloadActive` and no second job exists | `HuggingFaceModelRepositoryDownloadTest` |
| T-33 | AC-12 | unit | Given a ready model, when it is downloaded, then the result is `NotNeeded` and no job exists | `HuggingFaceModelRepositoryDownloadTest` |
| T-34 | AC-23 | unit | Given a job that waits and a partial file, when the model is stopped, then its state is `NotInstalled` with the saved bytes, and the partial file is still there | `HuggingFaceModelRepositoryDownloadTest` |
| T-35 | AC-11 | unit | Given a phone memory of 8 GB, then the repository says 8 | `HuggingFaceModelRepositoryDownloadTest` |
| T-36 | AC-6 | unit | Given two ready models and the first one picked, when the first is deleted, then its file is gone and the second is picked. When the second is deleted too, then no model is picked | `HuggingFaceModelRepositoryDownloadTest` |
| T-37 | AC-24 | unit | Given a model with a partial file and a job that waits, when it is deleted, then the partial file is gone, no job is left, and its state is `NotInstalled` with 0 bytes | `HuggingFaceModelRepositoryDownloadTest` |
| T-38 | AC-24 | unit | Given the picked model, when `DeleteModel` runs, then the engine closes before the repository deletes. Given another model, then the engine is not closed | `DeleteModelTest` |
| T-39 | AC-8 | architecture | Given the production code, then only `ModelTransfer.kt` imports from `java.net`, `javax.net`, `android.net.http`, `okhttp3` or `io.ktor` | `NetworkRulesTest` |
| T-40 | AC-46 | project | Given the end of each pull request, then `./gradlew check` passes | |
| T-41 | Done when | e2e | Given the emulator, then every flow passes once with the debug build, and `smoke.yaml` passes once with the release build | `.maestro/` |

AC-14 and AC-16 are shown by tests only until part 4, as `parts.md` says. AC-10 to AC-13 and AC-20 to AC-25 are completed in part 4. This part tests the half it builds.

## Decisions to check

1. **A failed download forgets its error at a restart.** Decided by the developer on 25 December 2026, as `requirements.md` assumes. WorkManager would keep the result of a job for about a day, so the reason is not put into the job at all. The worker and the repository report it to one object in memory, `DownloadFailures`. No cleanup of WorkManager is needed, and an error of a background run still shows while the process lives.
2. **The four permissions and the service type are in the manifest of `:data:generation`,** not of `:app`. Decided by the developer on 25 December 2026. They sit next to the only code that needs them. The merged manifest is the same either way.
3. **`download` gives a result** (started, no space, another download active, not needed), where the brief has no return value. Part 4 needs "started" for the answer to "Choose a model" (AC-54), and part 1 chose a result for `pick` for the same reason.
4. **`ModelState` differs from the sketch of the brief:** `WaitingForWifi` and `Failed` carry the saved bytes, because `design.md` shows "Waiting for Wi-Fi · 1.9 of 3.5 GB" and a bar and a Delete button on an error with a partial file.
5. **The memory of the phone is a function of `ModelRepository`,** `phoneMemoryGb()`. A second contract with its own fake for one number is more than the number is worth. Part 4 compares it with `memoryGb` of the model.
6. **The transfer takes its base address as a constructor value,** `https://huggingface.co` by default. This is how the tests reach the small server. It is not a switch: no setting, no build flag and no file can change it in the app (decision 7 of `requirements.md`).
7. **Every status other than 200, 206, 401 and 403 is `ServerError` with Retry,** also 429 and 503. `requirements.md` says so. The job does not try again by itself after them.
8. **The worker checks the free space again.** AC-10 only asks for the check at the tap. Without the second one, a full disk gives an endless row of retries.
9. **The job is not expedited,** where the Gallery's is. The tap on Download happens with the app in front, and Android starts a job of the app in front at once. One line less to reason about when AC-49 is measured.
10. **WorkManager's default wait between tries:** 30 seconds, then doubled, up to 5 hours. A stop by Android itself is not a try and has no wait.
11. **`DeleteModel` closes the engine only for the picked model,** until part 5 gives it the session, which knows what is loaded.
12. **The notification is built with the platform's `Notification.Builder`** and opens the app through the launch intent of the package, because `:data:generation` can't name `MainActivity`.
13. **The worker holds the steps of a job itself.** There is no class between the worker and the transfer, so its results are tested through `TestListenableWorkerBuilder` with Robolectric, as decision 3 of `requirements.md` planned.
14. **`parts.md` keeps its nine pull requests.** The estimates are 330, 350, 220, 80, 350, 230, 280, 300 and 220 lines. 3e is the one most likely to be cut again: steps 11 and 12 would then be their own pull request.

## Needs approval

- **Libraries, approved in decision 3 of `requirements.md`:** `androidx.work:work-runtime` 2.12.0, `androidx.work:work-testing` 2.12.0 for tests, `androidx.hilt:hilt-work` 1.4.0 and `androidx.hilt:hilt-compiler` 1.4.0. Robolectric, which is in the catalog since Milestone 1, is used by the tests of `:data:generation` for the first time.
- **Git:** as in parts 1 and 2, one branch and one pull request for each of 3a to 3i against `main`, each branch on top of the one before, made after the checks of the pull request pass, with no attribution line. The plan and the changed `parts.md` are the first commit of 3a. Approved by the developer on 25 December 2026.
- **The emulator at the end of the part:** every flow once with the debug build and `smoke.yaml` once with the release build, on `emulator-5554`. The vivo is not used in this part, and nothing is downloaded from Hugging Face.

## Risks

- **`HttpURLConnection` on the computer is not the one on the phone.** The tests run on the JDK's, the phone has Android's. They differ in details, such as how an early end of a reply shows. The rule "fewer bytes than the list means interrupted" covers both. AC-50 in part 4 is the first run on Android.
- **Robolectric at SDK 37 with `work-testing` is not checked** (`requirements.md`). If `WorkManagerTestInitHelper` does not work there, T-26, T-27 and T-29 are run at the highest SDK that works, and the report says which.
- **The KSP processor of `androidx.hilt`** runs beside Hilt's own in `:data:generation`. Kotlin is held at 2.4.21 because of Hilt. If the processor fails, work stops at 3e and the developer decides between a Hilt entry point in the worker and another version.
- **R8 and the worker.** Nothing starts a download in the release build before part 4, so this part only shows that the release build starts. AC-45 in part 6 is the real check.
- **A `models` folder that was made with `adb`** can have an owner that the app can't write to (part 1, pull request 1f). The partial file can't be made then, and the job tries again and again. The `chmod` line of `docs/project-overview.md` is the cure. The app makes the folder itself on a new install.
- **A pull request grows past 400 lines.** It is cut again and gets a name such as 3e2, as in part 2.
- **`./gradlew check` fails in the developer's checkout** on a file that git ignores (part 1). The checks run on a clean copy of each commit.
- **Android 16 can stop the job** after its quota, also with the notification. This part can't measure it. AC-49 in part 4 does.

## Changes to the plan

Pull request 3a:

- `HuggingFaceModelRepositoryTest` got one test that is not in the test table: a model that is not installed has the saved bytes of its partial file. Step 2 changes this in the repository, and no test case covered it.
- `partialFile` gives `null` when the phone has no external files folder, as `readyFile` does. The saved bytes are then 0 and the free space counts as 0.

Pull request 3b:

- `ModelTransfer` also takes a clock (`TimeSource`) as a constructor value, so that the tests of the progress don't sleep. The two timeouts come in 3c.
- T-9 is two tests: one with a clock that moves a second between two blocks, and one with a clock that stands still. The second one shows that progress is reported at most once a second.
- A 206 whose range starts at another byte already gives `ServerError` and writes nothing, because the bytes are added only when the range fits. Its test (T-13) comes in 3c.

Pull request 3c:

- `TestFileServer` takes a `ServerAnswer`, a small sealed type that says how it answers, instead of one flag for each case. It replaces the flag `ignoresRange` of 3b.
- A transfer that ends with an `IOException` gives no last progress report. The saved bytes are the size of the partial file.

Pull request 3e:

- `DownloadWorkData.kt` also holds the model id of a job, as the input data of the worker.
- `ModelFilesTest` got three tests that are not in the test table: `install` replaces the file with the final name, `install` without a partial file gives `false`, and `deletePartial` leaves the file with the final name.
- The worker tries again when the partial file can't be made, when the rename fails, and when the file can't be read during the check. The plan did not name these cases.

Pull request 3f:

- A run ends as success at its start, with no request and no notification, when the file with the final name is already there. Without this, a process that ends after the rename and before WorkManager saves the success would load the whole model again. It has its own test in `ModelDownloadWorkerTest`.
- The first progress of a run is the saved bytes of the partial file, sent together with the first notification.
- T-22 is five tests: the transfer, the check, the channel, and two for the size text.
- Saved bytes below 0.1 GB are written in whole MB, "40 MB of 3.5 GB", as `design.md` says for every size.
- The free space is checked before the first notification, so a run without enough space shows no notification.

Pull request 3g:

- `start` and `stop` of `DownloadJobs` are `suspend` functions. They end when WorkManager has saved the change, so the state that is read next is the new one.

Pull request 3h:

- `Downloading` carries the larger of the bytes that the job reported and the bytes of the partial file. A run that has not reported yet then does not show 0. It has its own test, which is not in the test table.
- Two downloads that are asked for at the same moment are handled one after the other, so that two models can't both start.
- T-43 is two tests: the failure until the next download, and the restart. One more test, which is not in the test table, shows that an open list of models follows a download, a stop and a failure.
- `HuggingFaceModelRepositoryTest` now runs with Robolectric, because the repository needs `DownloadJobs` and so a `WorkManager`. Its test cases are the same.

Pull request 3i:

- `ModelFiles.delete` removes the partial file first and the file with the final name after it. A job that gives the file its final name at that moment then leaves no file behind.
- A delete and a start of a download are handled one after the other, with the lock of 3h.
- The test of 3h with an open list of models also follows a delete.
- `NetworkRulesTest` expects exactly one file, `ModelTransfer.kt`. It also fails when that file moves or gets another name, so the rule can't pass by reading nothing.

Pull request 3j (not in the plan):

- T-27 has a second test in `DownloadJobsTest`: the network is there, and the job that waited runs. The test gives WorkManager a worker that does nothing, so no download starts.
- `ModelInfo` checks the repository (`owner/name`), the revision (40 lowercase hex characters) and the file names `.` and `..`. This closes points 3 and 4 of "For part 3" in the security report of part 1, which the plan had missed.
- The transfer stops at the listed size and is then `Complete`, so a server that sends more can't fill the storage, and the file check decides. This closes point 5 of the same section, which the plan had missed.
- `ModelFiles.delete` also removes the files that the engine keeps for this model in the cache folder of the app. This closes point 7 of the same section, which the plan had missed.

The end of the part (step 23):

- The tester ran it four times: at `8ecba1c` (3i), for what 3j changed at `f964cef`, for what 3k changed at `26c34fa`, and for what 3l changed at `70a257d`. The numbers are in `test-report-part-3.md`.
- `smoke.yaml` with the release build ran on the release code with another signature. The emulator holds the real model file and a build with the debug key, Android refuses an update with another key, and an uninstall would delete the model file. So the tester signed a copy of `app-release.apk` with the debug key of the computer. The APK with the fake key was built and not installed.
- The security test found no must-fix problem at `f964cef`, and one should-fix problem: a broken server that makes the app load the same file again without end. The developer said "fix it now as pull request 3k", and then "Count in a row" for the limit, which is pull request 3l. The security test ran again at `26c34fa` and at `70a257d`: the problem is a note now, and two forms of it are left. The developer was asked what counts as progress and said "Keep as built": more bytes than the partial file ever had in this job. One question waits for the developer: whether the two forms that are left are fine as they are (`security-report-part-3.md`).
- From 3j on the open pull requests were a stack. The developer asked on 25 December 2026 for each pull request to have the branch below it as its base, and no longer `main`. The order was 3j (#81), 3k (#83), 3l (#84) and the reports (#82). The developer merged #81, #83 and #84 the same day, so only the reports are open.

Pull request 3k (not in the plan):

It fixes problem 1 and note 2 of `security-report-part-3.md`.

- A reply is taken only when its `Content-Length` is exactly the bytes that are missing: the listed size for a 200, and the listed size minus the saved bytes for a 206. Every other reply is `ServerError` before the partial file is opened, so a short error page can't throw the saved bytes away. The test of 3j with a server that sends too many bytes now expects `ServerError` and no file.
- From the fifth run of a job on, a run that saved no new bytes ends the job as `ServerError`. This is not "five runs without new bytes in a row": the job has no counter of its own, so earlier runs that saved new bytes count as runs too.
  Pull request 3l replaces this point.
- The request carries `User-Agent: Motif`. Without it Android sends the phone's model and build number.
- A stopped run checks for the stop once more before it opens the partial file, so a late reply can't empty a file that a new job already writes. Its test cancels the download from the test server, just before the reply.

Pull request 3l (not in the plan):

- The job now counts its runs without progress in a row, as the developer decided on 25 December 2026. The rule of 3k counted every run, also runs that saved new bytes and runs that Android stopped. A long download on a Wi-Fi that drops four times then ended at the first failed connection.
- Progress is measured against the most bytes that the partial file had in this job, and not against the bytes before the run. A server that ignores the range and cuts at changing places, for example at 10%, 90%, 10% and 90%, saves more than before in every second run. The count would then never reach five, and the download would be endless again.
- `RunHistoryStore` is new. It keeps both numbers for each model in the DataStore file `run_history`, because WorkManager can start the next run in a new process.
- A count that can't be saved ends the job as `ServerError`, so a broken store does not bring the endless download back.
- When Android kills the process during a run, the store is not updated. The next run then finds a partial file above the saved number and counts that as progress once.
- Still open: a server that ignores the range and cuts each reply a little later than the last one makes progress each time, so the job goes on.
- `createModelChoiceDataStore` is now `createPreferencesDataStore`, in its own file `PreferencesDataStore.kt`, because two stores use it.
