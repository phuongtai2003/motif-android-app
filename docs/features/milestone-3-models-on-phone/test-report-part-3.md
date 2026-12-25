# Milestone 3, part 3: The download test report

- **Run 1:** 25 December 2026, 01:16 to 01:25, commit `8ecba1c`, the last commit of pull request 3i. It holds 3a to 3i (#72 to #80)
- **Run 2:** the same day, 01:32 to 01:36, commit `f964cef`, pull request 3j (#81), on top of 3i. All Gradle checks ran again, and the two flows that 3j can change
- **Run 3:** the same day, 09:47 to 09:51, commit `26c34fa`, a merge of the reports with pull request 3k (#83, `df478ce`). All Gradle checks ran again, and `smoke.yaml`
- **Run 4:** the same day, 10:11 to 10:15, commit `70a257d`, a merge of the reports with pull request 3l (#84, `c5bc0a1`). All Gradle checks ran again, and `smoke.yaml`
- Branch: `milestone-3/3-reports`
- Emulator: `Pixel_10_Pro_XL`, Android 17. The vivo was not used
- Gradle ran in a git worktree of each commit, with no change to the code
- Tester: Claude (Opus 5.6), did not build the feature
- Evidence: `evidence/part-3/test/` is git-ignored, so the links only open in a local checkout. Files of run 2 have `3j` in their names, files of run 3 `3k`, files of run 4 `3l`

## Verdict

**Ready as a part without a screen, at `70a257d`.** Every criterion of part 3 passes in the half that this part can show. AC-18 passes with the limit that the developer chose. No test failed in any run.

- **Run 4:** 631 tests, 123 screenshot comparisons and `smoke.yaml` passed.
- **Run 3:** `smoke.yaml` passed. **Run 2:** `smoke.yaml` and `model-benchmark.yaml` passed.
- **Run 1:** 32 script tests, all six flows with the debug build, and `smoke.yaml` with the release code passed.

Later pull requests closed what the reports found. 3j closed the gap in T-27. 3k fixed the endless download from a plain fault, and the `User-Agent`. 3l answers the question of run 3: the developer said "Count in a row", and the job now does.

Three things to know before the merge:

- **The developer confirmed the one choice of 3l after run 4.** Progress is measured against the most bytes of the job. See "Questions for the developer".
- **No download has run on Android yet.** Nothing in the app starts one before part 4. The download is shown by unit tests on the computer only.
- **The release code ran on the emulator in run 1 only,** and with another signature (T-41, see "Flows"). The release builds of 3j, 3k and 3l were built but not started on a device.

## Criteria

Part 3 completes these, by `parts.md`:

The results hold for `70a257d`: every test named here ran again in run 4. What comes from the emulator says its run.

| AC | Result | How it was checked |
|---|---|---|
| AC-6 | PASS | T-36: the pick moves to the second model, then to none |
| AC-8 | PASS | T-39, and no production code calls `ModelRepository.download`. On the emulator, in run 1, Android counted no network bytes for the app after the six debug flows ([before](evidence/part-3/test/netstats-before.txt), [after](evidence/part-3/test/netstats-after.txt)). The address `https://huggingface.co` was read in `ModelTransfer.kt`; no test pins it |
| AC-9 | PASS. The clause about the security report was open in runs 1 and 2 | T-25. `security-report-part-3.md` lists the same eight permissions as the manifest below |
| AC-14 | Notification: PASS. "Goes on when the user leaves the app or the screen turns off": NOT VERIFIED | T-22 and T-23, by tests only, as planned. The rest waits for AC-49 in part 4 |
| AC-16 | PASS, by a test only, as planned | T-24 |
| AC-17 | PASS | T-6, T-7, T-8, T-14 |
| AC-18 | PASS, with the limit of 3l | T-10, T-11 and T-19: the bytes stay, the job answers "try again", and the next transfer goes on from them. The limit is shown by the extra tests of 3l: the fifth run in a row without progress ends the job as "Server error", and the partial file stays. WorkManager itself starting the next run was not tested |
| AC-19 | PASS | T-2, T-17 |
| AC-46 | PASS at `8ecba1c` (3i), `f964cef` (3j), `26c34fa` (3k) and `70a257d` (3l) | `check` passes. `settings.gradle.kts` and every ABI dump are the same as on `main`. The checks at the end of 3a to 3h were not repeated |

**What AC-18 and decision 15 have to say now.** `requirements.md` in this commit still has the rule of 3k. The main session rewrites it after this run. The new text has to cover:

- the limit is five runs in a row without progress, and not the fifth run of a job
- what progress is: the partial file is larger after the run than it ever was in this job
- a run with progress starts the count again, also when Android stopped it. A stopped run never adds to the count
- a new download is a new job and starts the count again
- the end is "Server error", the partial file stays, and a count that can't be saved ends the job the same way

### Half met by design

These wait for the screens of part 4. PASS here is for the data half only.

| AC | Data half | Proved by | Waits for part 4 |
|---|---|---|---|
| AC-10 | PASS | T-4, T-21, T-31 | The row that says how much is missing |
| AC-11 | PASS | T-5, T-35 | The warning and its confirmation |
| AC-12 | PASS | T-26, T-30, T-33 | The tap, the row and its bar |
| AC-13 | PASS. It was PARTLY in run 1 | T-27, with the new test of 3j | The row, and a real download that starts when Wi-Fi comes |
| AC-20 | PASS | T-3, T-18, T-42 | "Check failed" with Retry |
| AC-21 | PASS | T-12, T-13, T-20, T-43 | "No access" with Retry |
| AC-22 | PASS | T-32 | The buttons that are off |
| AC-23 | PASS | T-29, T-34 | Stop, Continue and Delete in the row |
| AC-24 | PASS | T-37, T-38 | The question before Delete |
| AC-25 | PASS | T-28, T-43 | The row after a real restart |

## The release manifest (T-25)

From the merged manifest of `./gradlew :app:processReleaseMainManifest` ([file](evidence/part-3/test/merged-manifest-release.xml)) and the merger report. It has eight `uses-permission` lines. The merged manifests of runs 2, 3 and 4 are the same, byte for byte:

| Permission | Declared by |
|---|---|
| `android.permission.INTERNET` | `:data:generation` |
| `android.permission.FOREGROUND_SERVICE` | `:data:generation`, and also `work-runtime` 2.12.0 |
| `android.permission.FOREGROUND_SERVICE_DATA_SYNC` | `:data:generation` |
| `android.permission.POST_NOTIFICATIONS` | `:data:generation` |
| `android.permission.WAKE_LOCK` | `work-runtime` 2.12.0 |
| `android.permission.ACCESS_NETWORK_STATE` | `work-runtime` 2.12.0 |
| `android.permission.RECEIVE_BOOT_COMPLETED` | `work-runtime` 2.12.0 |
| `dev.taiphuong.motif.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` | `androidx.core` 1.20.0. It is the app's own permission, with protection level `signature` |

```xml
<service
    android:name="androidx.work.impl.foreground.SystemForegroundService"
    android:directBootAware="false"
    android:enabled="@bool/enable_system_foreground_service_default"
    android:exported="false"
    android:foregroundServiceType="dataSync" />
```

`WorkManagerInitializer` is in neither the debug nor the release manifest.

## Test cases

Every named test ran and passed in runs 2, 3 and 4. All but the second test of T-27 also passed in run 1. The tester read the code of each one.

| ID | Result | Proved by |
|---|---|---|
| T-1 | PASS | `ModelFilesTest`: `a model with no partial file has 0 saved bytes`, `the models folder is made when the partial file is asked for`, `the saved bytes are the size of the partial file` |
| T-2 | PASS | `ModelFileCheckTest`: `a file with the size and the SHA-256 of the list is intact` |
| T-3 | PASS | `ModelFileCheckTest`: `a file that is one byte short is not intact`, `a file with the right size and one changed byte is not intact` |
| T-4 | PASS | `DownloadSpaceTest`: `nothing is missing when the rest of the file and the margin fit exactly`, `1 byte is missing when the free space is one byte less` |
| T-5 | PASS | `PhoneMemoryTest`: `a phone with exactly 12 GB has 12 GB`, `a phone with one byte less than 12 GB has 11 GB` |
| T-6 | PASS | `ModelTransferTest`: `a new download asks for the whole file and saves it`. 3k added a check of `User-Agent: Motif`. Every check of the case is still there |
| T-7 | PASS | `ModelTransferTest`: `a resumed download asks for the missing bytes and adds them` |
| T-8 | PASS | `ModelTransferTest`: `a server that ignores the range replaces the saved bytes` |
| T-9 | PASS | `ModelTransferTest`: `progress of a resumed download grows from the saved bytes to the full size`, `progress is reported only at the end when less than a second passes` |
| T-10 | PASS | `ModelTransferTest`: `a cut connection keeps the saved bytes and the next run completes the file` |
| T-11 | PASS | `ModelTransferTest`: `a server that stands still interrupts the download after the read timeout` |
| T-12 | PASS | `ModelTransferTest`: `a reply 401 is refused and keeps the saved bytes`, `a reply 403 is refused and keeps the saved bytes` |
| T-13 | PASS | `ModelTransferTest`: `a reply 500 is a server error and keeps the saved bytes`, `a range from another byte is a server error and keeps the saved bytes`. Since 3k the server of this test announces exactly the missing 200,000 bytes, from byte 50,000 and not from 100,000. So only the wrong start of the range can cause the error, and the test still proves its case |
| T-14 | PASS | `ModelTransferTest`: `a partial file with all bytes is complete without a request` |
| T-15 | PASS | The merged debug manifest of run 1 does not name `WorkManagerInitializer` |
| T-16 | PASS | `DownloadWorkDataTest`: `the saved bytes of a transfer are the same after writing and reading`, `the check is the same after writing and reading`, `empty data is a transfer with 0 saved bytes` |
| T-17 | PASS | `ModelDownloadWorkerTest`: `a file that matches the list gets its final name` |
| T-18 | PASS | `ModelDownloadWorkerTest`: `a file with another SHA-256 is deleted and the check has failed` |
| T-19 | PASS | `ModelDownloadWorkerTest`: `a cut connection is tried again and keeps the saved bytes` |
| T-20 | PASS | `ModelDownloadWorkerTest`: `a reply 403 fails with no access and keeps the saved bytes`, `a reply 500 fails with a server error and keeps the saved bytes` |
| T-21 | PASS | `ModelDownloadWorkerTest`: `too little free space fails with the missing bytes and without a notification or a request` |
| T-22 | PASS | `DownloadNotificationTest`, all 5 tests: `a transfer shows the saved part of the file and a stop button`, `the check shows a bar with no fixed part`, `the notification is in the channel for model downloads with low importance`, `saved bytes below a tenth of a GB are shown in MB`, `a tenth of a GB is shown in GB` |
| T-23 | PASS | `ModelDownloadWorkerTest`: `the notification is asked for before the first byte` |
| T-24 | PASS | `ModelDownloadWorkerTest`: `a refused notification does not stop the download` |
| T-25 | PASS | The merged release manifest, above. `security-report-part-3.md` lists every permission |
| T-26 | PASS | `DownloadJobsTest`: `a second start keeps the one job of the model` |
| T-27 | PASS. It was PARTLY in run 1 | `DownloadJobsTest`: `a started job waits for an unmetered network`, and new in 3j `a job that waits runs when the unmetered network is there`. The new test sees the job wait, tells WorkManager that the constraint is met, and sees the job end as succeeded. The worker in it does nothing. WorkManager's test driver only says "all constraints are met", so the first test is still the one that shows that the network has to be unmetered |
| T-28 | PASS | `DownloadJobsTest`: `an enqueued job waits`, `a running job transfers the saved bytes of its progress`, `a running job that checks the file is checking`, `a job that ended is idle` |
| T-29 | PASS | `DownloadJobsTest`: `a job that waits is idle after a stop` |
| T-30 | PASS | `HuggingFaceModelRepositoryDownloadTest`: `a download with enough space starts and waits with the saved bytes` |
| T-31 | PASS | The same class: `a download with too little space fails with the missing bytes and starts no job` |
| T-32 | PASS | The same class: `a second model is not downloaded while the first one waits` |
| T-33 | PASS | The same class: `a ready model is not downloaded again` |
| T-34 | PASS | The same class: `a stopped download keeps its partial file` |
| T-35 | PASS | The same class: `the memory of the phone is given in whole GB` |
| T-36 | PASS | The same class: `the pick moves to the next ready model when the picked one is deleted` |
| T-37 | PASS | The same class: `a deleted download leaves no partial file and no waiting job` |
| T-38 | PASS | `DeleteModelTest`: `the engine is closed before the picked model is deleted`, `another model is deleted and the engine stays open` |
| T-39 | PASS | `NetworkRulesTest`: `only ModelTransfer imports a network library`. It reads imports only, as the plan says |
| T-40 | PASS at `8ecba1c`, `f964cef`, `26c34fa` and `70a257d` | `check`. NOT VERIFIED at the ends of 3a to 3h |
| T-41 | PASS, with one difference | Six flows with the debug build and `smoke.yaml` on the release code with another signature, all in run 1. `smoke.yaml` and `model-benchmark.yaml` again with the debug build of 3j in run 2. `smoke.yaml` again with the debug builds of 3k in run 3 and of 3l in run 4 |
| T-42 | PASS | `DownloadFailuresTest`: `a reported failure is there for its model only`, `a forgotten failure is gone` |
| T-43 | PASS | `HuggingFaceModelRepositoryDownloadTest`: `a failure shows its reason and the saved bytes until the next download`, `a failure is forgotten after a restart`. The restart is a new repository object, not a new process |

### Extra tests of 3j

These six are not in the test table. They belong to the points 3, 4, 5 and 7 of "For part 3" in `security-report-part-1.md`. All ran and passed in run 2. Five of them passed again in runs 3 and 4. 3k replaced the sixth, about too many bytes.

| Point | Test | Does it prove what it says? |
|---|---|---|
| 3 | `ModelInfoTest`: `a repository that is not owner and name is rejected` | Yes. It tries `../evil`, `motif/..`, `small` and `motif/small/evil` |
| 3 | `ModelInfoTest`: `a revision that can move is rejected` | Yes for `main`, the only value it tries. An empty revision, capital letters and a wrong length have no test. The rule in the code, exactly 40 of `0-9a-f`, refuses them |
| 3 | `ModelInfoTest`: `the repository and the revision of a real model are accepted` | Yes, for E2B. `ModelCatalogTest` reads the real list with both models and passes too |
| 4 | `ModelInfoTest`: `the file names of folders are rejected` | Yes, for `.` and `..`. The second half of the point holds as well: `ModelFiles` deletes with `File.delete()` only |
| 5 | `ModelTransferTest`: `a server that sends too many bytes leaves a file of the listed size` | Yes, in run 2, for a new download. The test is gone: since 3k such a reply is refused, see below |
| 7 | `ModelFilesTest`: `a deleted model has no engine cache and everything else in the cache folder stays` | Yes. The file names in the test have the form of the two real cache files on the emulator, `gemma-4-E2B-it.litertlm_1797870533_2481831936.xnnpack_cache` and `..._mldrift_weight_cache.bin`. The engine and `ModelFiles` both use `context.cacheDir`, by reading the code. No model was deleted on a device |

Point 7 also asks whether a new file under an old name could use an old cache. No test covers that. `security-report-part-3.md` closes it by the name of the cache, which holds the time and the size of the file.

### Extra tests of 3k

These seven are not in the test table. They belong to problem 1 and note 2 of `security-report-part-3.md`, and to its remark about Stop and then Continue. All ran and passed in run 3. **The three of `ModelDownloadWorkerTest` are gone:** they set one run number and tested the rule that 3l replaced. The four of `ModelTransferTest` passed again in run 4. The `User-Agent` of note 2 is checked in the test of T-6.

| Class | Test | Does it prove what it says? |
|---|---|---|
| `ModelTransferTest` | `a reply 200 of another length is a server error and keeps the saved bytes` | Yes. The server answers 200 with 5 bytes, and the 100,000 saved bytes stay. This is the probe of the security report |
| `ModelTransferTest` | `a reply 206 of another length is a server error and keeps the saved bytes` | Yes. The range starts at the right byte and only its length is wrong, by one byte |
| `ModelTransferTest` | `a server that announces too many bytes is a server error and writes nothing` | Yes, for a new download. No partial file is made |
| `ModelTransferTest` | `a stopped download leaves the saved bytes alone when the reply comes late` | Yes. The server stops the download after it got the request and before it answers 200. Without the new check the file would be emptied when it is opened |
| `ModelDownloadWorkerTest` | `the fifth run without new bytes fails with a server error and keeps the saved bytes` | Yes. The server ignores the range and cuts the reply at the old size. The saved bytes stay because the reply is as long as they were. A reply that is cut earlier leaves fewer bytes, as before 3k |
| `ModelDownloadWorkerTest` | `the fourth run without new bytes is tried again` | Yes. With the test above it shows the limit exactly |
| `ModelDownloadWorkerTest` | `the fifth run with new bytes is tried again` | Yes, with one new byte |

- **The tests set the number of the run themselves.** That WorkManager counts the runs and keeps the number over a restart was not tested.
- **A reply with no `Content-Length`** is refused too, by the code. No test covers it.
- **The stop at the listed size inside the copy loop** has no test of its own any more. The check of the length now comes before it.

### Extra tests of 3l

These 15 are not in the test table. They belong to the rule "count in a row". All ran and passed in run 4. In the worker tests every run is a new worker on the same store and the same partial file.

| `ModelDownloadWorkerTest` | Does it prove what it says? |
|---|---|
| `the fifth run in a row without progress fails with a server error and keeps the saved bytes` | Yes. Runs 1 to 4 answer "try again" and run 5 fails, so the limit is exact |
| `a server that ignores the range and cuts at changing places is stopped` | Yes. With cuts at 10,000 and 90,000 bytes in turn, the seventh run ends the job. If progress were measured against the bytes before the run, every second run would start the count again |
| `a run that goes above the most saved bytes starts the count again` | Yes. After four runs without progress and one with a single new byte, four more runs may try again |
| `a stopped run that goes above the most saved bytes starts the count again` | Yes. The run is stopped at its last progress report, with all bytes in the partial file. The next count is 1 and not 5 |
| `a stopped run without progress adds nothing to the count` | Yes. The run is stopped before the reply. The next count is 4 and not 5 |
| `a new job starts the count again` | Yes. After four runs without progress, the first run of the new job may try again. Without the new start it would be the fifth |
| `a new job measures progress from the bytes that are there and not from the old job` | Yes. The old job had 80,000 bytes and the file has 40,000 at the start of the new job. Then 40,001 bytes count as progress |
| `a count that cannot be saved fails with a server error` | Yes. A folder is in the place of the store's file, and the first run already ends the job |

| `RunHistoryStoreTest` | Does it prove what it says? |
|---|---|
| `the count grows by one for its model only` | Yes |
| `a size above the most bytes is progress and starts the count again` | Yes. The same size a second time is no progress, so the new size was saved |
| `a size at or below the most bytes is not progress and leaves the count` | Yes, for the same size and for one byte less |
| `without a saved number the first byte is progress` | Yes, and 0 bytes are not |
| `a new job starts both numbers of its model again` | Yes. The count of the other model stays |
| `both numbers are still there after a restart` | Yes, for a new store on the same file. It is not a new process |
| `numbers that cannot be saved give no count and no progress` | Yes |

What the rule leaves without a test:

- **That WorkManager counts the runs of a job.** The first run of a job is known by `runAttemptCount` 0, and the tests set this number themselves. If it were 0 again in a later run, the count would start again each time.
- **The fifth run in a row in a new process,** and a process that Android kills during a run. By the plan, the next run then counts as progress once.
- **A server that cuts each reply a little later than the last.** Each run makes progress, so the job goes on. The plan and `security-report-part-3.md` name it as open.
- **A run that ends as "try again" outside the transfer,** for example when the file can't be renamed. These runs are not counted. They load no bytes again, by reading.

## Test runs

Run 4, at `70a257d`:

| Run | Result |
|---|---|
| `./gradlew check --rerun-tasks` | BUILD SUCCESSFUL in 1 min 2 s, 635 of 635 tasks executed. **631 tests, 0 failures, 0 errors, 0 skipped** |
| `./gradlew verifyRoborazziDebug --rerun-tasks` | BUILD SUCCESSFUL in 38 s, 250 of 250 tasks executed. **123 pictures compared, 123 unchanged** |
| `./gradlew assembleRelease --rerun-tasks` | BUILD SUCCESSFUL in 36 s, 482 of 482 tasks executed, R8 included |

Run 3, at `26c34fa`:

| Run | Result |
|---|---|
| `./gradlew check --rerun-tasks` | BUILD SUCCESSFUL in 1 min 5 s, 635 of 635 tasks executed. **619 tests, 0 failures, 0 errors, 0 skipped** |
| `./gradlew verifyRoborazziDebug --rerun-tasks` | BUILD SUCCESSFUL in 38 s, 250 of 250 tasks executed. **123 pictures compared, 123 unchanged** |
| `./gradlew assembleRelease --rerun-tasks` | BUILD SUCCESSFUL in 35 s, 482 of 482 tasks executed, R8 included |

Run 2, at `f964cef`:

| Run | Result |
|---|---|
| `./gradlew check --rerun-tasks` | BUILD SUCCESSFUL in 51 s, 635 of 635 tasks executed. **613 tests, 0 failures, 0 errors, 0 skipped** |
| `./gradlew verifyRoborazziDebug --rerun-tasks` | BUILD SUCCESSFUL in 36 s, 250 of 250 tasks executed. **123 pictures compared, 123 unchanged** |
| `./gradlew assembleRelease --rerun-tasks` | BUILD SUCCESSFUL in 44 s, 482 of 482 tasks executed, R8 included. Signed with the fake key |

Run 1, at `8ecba1c`:

| Run | Result |
|---|---|
| `./gradlew check --rerun-tasks --continue` | BUILD SUCCESSFUL in 56 s, 635 of 635 tasks executed. **606 tests, 0 failures, 0 errors, 0 skipped** |
| `./gradlew verifyRoborazziDebug --rerun-tasks` | BUILD SUCCESSFUL in 44 s, 259 of 259 tasks executed. **123 pictures compared, 123 unchanged** |
| `./gradlew assembleRelease --rerun-tasks` | BUILD SUCCESSFUL in 41 s, 482 of 482 tasks executed, R8 included. Signed with the fake key. A first call without `--rerun-tasks` found 480 tasks up to date, so it proved little |
| `./gradlew :app:processReleaseMainManifest :app:processDebugMainManifest` | BUILD SUCCESSFUL, up to date after the runs above |
| `python3 -m unittest discover -s scripts -p "test_*.py"` | **32 tests, OK** |

Tests of each module in run 4. Where the number changed, runs 1, 2 and 3 are in brackets, in this order:

| Module | Tests | | Module | Tests |
|---|---|---|---|---|
| `:app` | 4 | | `:domain:design` | 47 |
| `:architecture-tests` | 23 | | `:domain:generation` | 73 (69, 73, 73) |
| `:core:designsystem` | 31 | | `:domain:settings` | 2 |
| `:core:navigation` | 3 | | `:feature:benchmark:impl` | 33 |
| `:core:render` | 47 | | `:feature:detail:impl` | 152 |
| `:data:design` | 23 | | `:feature:feed:impl` | 41 |
| `:data:generation` | 114 (93, 96, 102) | | `:feature:settings:impl` | 30 |
| `:data:settings` | 8 | | **Total** | **631** (606, 613, 619) |

Run 2 had seven new tests: the second one of T-27 and the six extra ones of 3j. Run 3 has the seven extra ones of 3k, and the one of 3j that they replace is gone. Run 4 has the 15 of 3l, and three of 3k are gone. The script tests ran in run 1 only, because 3j, 3k and 3l changed no script. Part 2 ended with 538 tests. The WorkManager tests ran with Robolectric at SDK 37, which the plan had named as a risk.

## Flows

Each flow ran once in each run it belongs to, and passed. Device time, installs included: about 5 minutes in run 1, about 1 minute in run 2, and 15 seconds each in runs 3 and 4.

| Flow | Build | Run 1, `8ecba1c` | Time | Run 2, `f964cef` | Time | Run 3, `26c34fa` | Run 4, `70a257d` |
|---|---|---|---|---|---|---|---|
| `smoke.yaml` | Debug | PASSED | 14 s | PASSED | 14 s | PASSED | PASSED |
| `slider.yaml` | Debug | PASSED | 36 s | Not run | | Not run | Not run |
| `slider-ends.yaml` | Debug | PASSED | 126 s | Not run | | Not run | Not run |
| `blur.yaml` | Debug | PASSED. Both pictures were looked at: the edge of the circle behind the glass is soft at 24 dp and sharp at 0 dp | 26 s | Not run | | Not run | Not run |
| `appearance.yaml` | Debug | PASSED | 27 s | Not run | | Not run | Not run |
| `model-benchmark.yaml` | Debug | PASSED. Gemma 4 E2B on the CPU, 10 of 10 valid, slowest 4,661 ms, median 3,264 ms | 47 s | PASSED. The same model on the CPU, 10 of 10 valid, slowest 4,685 ms, median 3,047 ms | 46 s | Not run | Not run |
| `smoke.yaml` | Release code, signed with the debug key | PASSED, no crash in the log | Under 15 s | Not run | | Not run | Not run |

**Run 2 has two flows only,** because the others do not touch what 3j changed. The app builds the model list with the new checks of `ModelInfo`, and the benchmark found and ran the picked model, so the real list still passes them.

**Runs 3 and 4 have `smoke.yaml` only.** 3k and 3l change the transfer and the worker, and no screen reaches them. So these runs show that the app still starts, and nothing about 3k and 3l themselves. The new store is made only when a worker is made: after run 4 the emulator had no `run_history` file. That Hilt can give the store to the worker is checked by the build, not by this flow.

**The release build of run 1 had another signature.** The emulator holds the real E2B file and a build signed with the debug key. Android refuses an update with another key, and an uninstall would delete the model file. So the tester signed a copy of `app-release.apk` with this computer's debug key and installed it over the old build. Apart from the signature files, all 54 entries of the copy are the same as in `app-release.apk`. The APK with the fake key itself was built but not installed.

After run 4 the debug build of `70a257d` is installed. The model file is still there with its 2,481,831,936 bytes. Its two cache files were there after run 2. The test started no download. The benchmark flow added one result file to the emulator in each of runs 1 and 2.

## Problems found

No failure in any run.

| Found in | Problem | Now |
|---|---|---|
| Run 1 | T-27 did not prove its last clause: no test gave the job its network | **Closed by 3j** |
| Run 1 | No test pins the address `https://huggingface.co`, which AC-8 names. Every test of the transfer uses the address of the test server | Open |
| Run 2 | The stop at the listed size was tested for a new download only, not for a resumed one | **Closed by 3k** in another way: a reply of another length is refused before a byte is written, with a test for 200 and for 206 |
| Run 3 | AC-18 had no limit, and from the fifth run on the job of 3k gave up after a single run without new bytes | **Closed by 3l.** The developer decided "Count in a row". The text of `requirements.md` follows, see under "Criteria" |
| Run 3 | A server that sends a byte now and then never trips the read timeout. `security-report-part-3.md` lists it, and 3k and 3l do not change it. Found by reading | Open |
| Run 4 | A server that ignores the range and cuts each reply a little later than the last keeps the job going. The plan says so too | Open, known. It takes a server that wants it |

**What the limit of 3l means for the user.** The worker still can't tell a broken server from a connection that fails, such as a Wi-Fi that blocks the server. When the first five runs of a job all fail, the row will say "Server error" about 7 and a half minutes after the first run, plus the time of the runs. The user then has to tap Retry, and the saved bytes stay. In a long download one failed run no longer ends the job. Without any unmetered network the job waits, and that is no run. The time is calculated from WorkManager's waits of 30 seconds, doubled each time, and was not measured.

## Not verified

- A real download on Android: `HttpURLConnection` of Android, the redirect of Hugging Face, the notification on a screen, and Stop in the notification. AC-49 and AC-50 in part 4.
- That Hilt can build `ModelDownloadWorker` in the running app, in debug and with R8. The tests build it with their own factory. The release run only shows that the app starts.
- A job over a real restart of the app, and WorkManager starting a "try again" by itself.
- The release builds of 3j, 3k and 3l on a device. Run 1 started the release code of 3i.
- That Hugging Face sends a `Content-Length` of exactly the missing bytes to the app, for a 200 and for a 206. Since 3k a download fails without it. AC-50 will show it.
- WorkManager's count of the runs, over a restart too. The rule of 3l needs it to know the first run of a job.
- `RunHistoryStore` on Android: its file was never made on a device.
- The `User-Agent` that a phone really sends.
- The delete of the engine's cache on a device.
- A stop or a delete of a real job while bytes are being loaded or checked. 3k tests a stop of the transfer while it waits for the reply. The tests of the job stop and delete one that waits.
- `./gradlew check` at the commits of 3a to 3h.
- The release APK with its own signature on a device.
- Security. See `security-report-part-3.md`, whose version in this commit was written at `26c34fa`, before 3l. This report only says whether the tests of 3j, 3k and 3l prove their points.

## Questions for the developer

1. **Is "progress" the most bytes of the whole job?** You said "Count in a row", and 3l counts so. The builder chose what counts as progress: the partial file has to be larger than it ever was in this job, not only larger than before the run. With the other reading, a server that cuts at 10%, 90%, 10% and 90% would go on without end. The tester found nothing that speaks against it. **Answered on 25 December 2026, after run 4: "Keep as built".**
