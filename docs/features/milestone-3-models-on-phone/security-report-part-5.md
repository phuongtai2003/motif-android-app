# Models on the phone, part 5: security report

25 December 2026. Commit `ab5a7e2` on `milestone-3/5e-background-close`, compared with `main` (`86c1376`). No device was used by this test.

Security tester: Claude (Opus 5.6), did not build the feature.

The report covers the change of part 5, "The engine's lifetime": pull requests 5a to 5e. The code was read, the saved log of the emulator was read, and probes ran on the computer with a fake engine. Nothing here ran the real engine. What is said about a device comes from the builder's evidence files.

`D` below is `domain/generation/src/main/kotlin/dev/taiphuong/motif/domain/generation`, and `G` is `data/generation/src/main/kotlin/dev/taiphuong/motif/data/generation`.

## Verdict

**Ready, at commit `ab5a7e2`.** There is no must-fix and no should-fix problem. There are four notes. The part opens nothing new to other apps, and the log of the three saved runs holds no prompt and no reply.

| # | Problem | Severity | State |
|---|---|---|---|
| 1 | The rule "only the session names the engine" can be passed in several ways | Note | Open. New rule. No file does it today |
| 2 | An exception while the engine closes would end the app | Note | Open. No way to cause it was found |
| 3 | A reply has no time limit. While the engine hangs, Delete, Use and every request wait | Note | Open. No way to cause it was found |
| 4 | A Delete that still waits is lost when the user leaves the screen | Note | Open. Short today, longer from Milestone 4 on |

## What needs protecting

- **The model file.** Native code reads it while the engine is open.
- **The user's text.** There is none yet. The benchmark uses 10 fixed requests. Milestone 6 brings typed text.
- **Memory and battery.** An open engine holds a model of 2.5 or 3.5 GB.
- **In:** taps, and the event that the app goes to the background. **Kept:** one new value in the result file. **Out:** two new log lines. Nothing new goes to the network.

## Problems

### 1. Note: the engine rule can be passed

- **Where:** `architecture-tests/src/test/kotlin/dev/taiphuong/motif/architecture/ModelRulesTest.kt:12-20`, `27-29` and `65-76`.
- **How it was tried:** the real `ModelRulesTest` ran on a small project folder with one planted file at a time (`probe-rule.txt`).

| Planted file | Rule |
|---|---|
| A feature that names `ModelEngine` | Caught |
| The same with an import alias | Caught |
| The same with a wildcard import | Caught |
| The same in a source folder named `docs` or `build` | **Not caught** |
| The same in `src/debug` or `src/release` | **Not caught** |
| The same in a Java file | **Not caught** |
| The same in a feature file named `ModelSession.kt` | **Not caught** |
| Another file of `:data:generation` that names `LiteRtModelEngine` | **Not caught** |
| Another file of `:data:generation` that names `Engine` of the library | **Not caught** |
| A feature that names `FakeModelEngine` | **Not caught** by this rule |

- **Why it is only a note:** no attacker gains anything. Only a mistake of a later builder would. Today the project has no Java file, no `src/debug` and no `src/release`, and only the four named files and the fake name the engine. `:core:testing` is only a `testImplementation`, so production code can't build with the fake.
- **Fix, if wanted:** compare whole paths in place of file names, skip `build` and `docs` only outside `src/`, read every source folder except the tests, also read `.java`, and add `LiteRtModelEngine` and `com.google.ai.edge.litertlm.Engine` to the names.

### 2. Note: an exception while the engine closes would end the app

- **Where:** `D/ModelSession.kt`, `closeAfterCurrentReply` and `scheduleIdleClose`. Both run in the session's own scope, and nothing there catches an exception. `SupervisorJob` keeps the scope alive but does not catch.
- **Probe:** with a fake engine that throws in `close()`, the exception reached the default handler of the process (`p1`). On Android that handler ends the app.
- **A half-closed engine** can't stay in use on Android, because the process ends. In the probe, where the process lives on, the lock was free again, the session still said "already loaded", and a later close ran.
- **Why it is only a note:** no input that causes it was found. The close of the library (0.21.0) throws when the engine is not initialized or has open sessions. The app keeps only an engine that started, and opens no session of that kind. A crash inside the native code would end the app with or without a catch.
- **`load` that throws:** `startWithFallback` turns a `RuntimeException` and an `OutOfMemoryError` into a failed load. The probe threw another kind of error, which reached the caller. The session then holds nothing, the lock is free, and the next request loads again (`p2`).
- **Fix, if wanted:** `LiteRtModelEngine.close` catches a `RuntimeException` of the library and forgets the engine.

### 3. Note: a reply has no time limit

- **Where:** `D/ModelSession.kt`, `runRequest`. The lock is held from the load to the end of the reply.
- **Probe:** with an engine that never answers, after one hour of virtual time the reply, the close and a Delete of the *other* model still waited (`p6`). Before part 5, only a Delete of the picked model waited for the engine.
- **Why it is only a note:** a reply is limited by its number of tokens, and the model file is checked after a download. No text that makes the engine hang is known. The user can end the app.
- **Fix, if wanted:** a time limit for a reply that also calls the engine's own cancel. It does not help when the native code ignores the cancel.

### 4. Note: a Delete that still waits is lost when the user leaves the screen

- **Where:** `D/usecase/DeleteModel.kt`, called in the scope of `AiModelsViewModel`.
- **Probe:** a Delete waited for a reply of 15 seconds and was cancelled after 5. The repository never got the call: "deletes that ran=0" (`p4`). The file stays, and nothing says so.
- **A pick is not lost.** It is stored before the wait, and the next request loads the new model.
- **Why it is only a note:** the file is a public model, not private data, and the list still shows it as ready. Today the wait is short: the test screen cancels its run when it is left, so only the end of a load or of a cancelled reply is left to wait for. From Milestone 4 on it can be a whole reply. The wait for the picked model is older than part 5.
- **Fix, if wanted:** run the delete in a scope that lives longer than the screen, or show "Deleting" until it is done.

### Looked risky, but isn't

- **`Engine is not initialized` as the GPU error.** `startEngine` (`G/LiteRtModelEngine.kt`) closes an engine that failed to start, and the library throws that text there. So it replaces the real error, and by reading also an `OutOfMemoryError`, which then counts as "unknown". This is older than part 5 and only hides the reason on the screen and in the result file.
- **A request inside `withModelClosed`** would block for good, because the lock can't be taken twice (`p5`). No code does it: the only caller is `DeleteModel`, and it calls only the repository, which does not know the session.
- **`onStop` belongs to one screen, not to the whole app.** If the app had two copies of `MainActivity`, hiding one would close the engine while the other is open. The cost is one more load.

## What was checked and is fine

### 1. The two log lines

- They are `Model loaded: <name>` and `Model closed: <name>`, written in `G/LiteRtModelEngine.kt:137` and `160`. These are the only log or print calls in production code. The release APK holds both texts too.
- The name is `modelFile.info.name`. It comes from `models.json`, which is inside the signed APK (`G/ModelCatalog.kt`). No user, server or file on the phone can set it. A planted file in `models/` only counts when its name and size are in the list, and the log still shows the name of the list.
- In the saved log: `Model loaded: Gemma 4 E2B` twice and `Model closed: Gemma 4 E2B` twice.

### 2. The whole log of the app

All 1,291 lines of `full-log/app-log.txt` were covered. With the numbers replaced, 118 different lines are left, and each was read (`app-log-each-line-once.txt`).

| Who | Lines | What they say |
|---|---|---|
| `tflite` | 916 | How the model is split for the CPU, and the path of the cache file |
| `litert` | 164 | Which accelerators start and stop, numbers of tensors |
| `native` | 54 | Missing sections of the model file, the GPU error with source file names of the library, one warning for each request |
| `Motif` | 4 | The two lines above |
| The rest | 153 | Android, the window, WorkManager without an id or a content, two divider lines |

- **No prompt and no reply.** Reading found none. A search for a phrase of each of the 10 requests ("ocean at dusk" and so on), for "recipe", "template", "music", for color values and for control words of the model gave 0 lines.
- **No token and no address.** 0 lines with `http://`, `https://`, `bearer`, `token=` or `hf_`.
- **Paths:** the install folder of the app, and `/data/user/0/dev.taiphuong.motif/cache/gemma-4-E2B-it.litertlm_1797870533_2481831936.xnnpack_cache`. It names the model and its size, and holds a number that looks like a file time. Nothing about the user.
- **What it does tell:** one `mel_filterbank.cc` warning for each request, 30 for 30 requests. So the log shows when a request ran, not what it said.
- **Who can read it:** a computer over `adb`, a bug report, and system apps. Another normal app can't.
- `full-log/notes.md` speaks of two processes. The file has three: 16460, 16725 and 17194. The first one wrote for about a second and loaded no model.

**Once a user can type:** on this path (CPU, short reply, success) the library writes nothing of the text, so a typed text would not be in the log either. Three things are open:

- **The GPU path was not seen.** The emulator falls back to the CPU. The library holds texts such as `LlmGpuArtisanExecutor::Prefill with the following arguments:`. Whether and when it writes them, and with what, can't be read from the file.
- **Failures were not seen.** The library has error texts that may quote its input, such as `Failed to parse JSON tool calls:`. Motif uses no tools. The app does not log an error of the library, but it puts it into the result (`detail`), and the test screen shows and saves it.
- **The amount can be lowered.** The library has `Engine.setNativeMinLogSeverity(LogSeverity)`. The app does not call it. It was not tried whether it covers all three tags.

### 3. Only the session loads the engine, and only the picked file

- `ModelSession.loadEngine` is the only call of `ModelEngine.load` in production code, and its file is always the answer of `modelRepository.pickedFile()` in the same request.
- `pickedFile()` builds the path from the list in the APK and checks the size.
- The rule holds for the normal cases. Its gaps are note 1.

### 4. Delete, pick, the 60 seconds and the background close

- **Random callers.** A strict fake engine reported each delete of an open model, each load while open, each close during a reply and each second reply at once.

| Probe | Loads | Closes | Replies | Deletes | Still waiting | Broken rules |
|---|---|---|---|---|---|---|
| 300 runs with 40 callers each, on virtual time, with the 60 seconds and with cancels (`p3a`) | 3,877 | 3,877 | 3,039 | 1,660 | 0 | 0 |
| 8,000 callers on real threads, with cancels (`p3b`) | 2,224 | 2,224 | 2,169 | 1,098 | 0 | 0 |

- **No deadlock by reading.** The locks are always taken in the same order: first the session, then the engine or the repository. The repository and the engine never call the session. `PickModel` has given the lock of the pick back before it asks for the one of the session.
- **A file can't be deleted by the app while the engine holds it.** `files.delete` is only reached through `DeleteModel`, inside the lock. Somebody with `adb` can still delete it. Then the next request closes the engine.
- **`NonCancellable`:** a load and a close always run to their end, also when the caller is cancelled. So the session always knows what is open. The price: a cancel during a load waits until the load ends. The caller then ends as cancelled, and the 60 seconds or the background close the engine.

### 5. `onStop`

- Going to the background only closes. Coming back loads nothing. A load needs a request, and today only a tap on "Run" makes one. So another app can't cause a circle of loads and closes.
- An app that covers this one can cost the user one more load for each run that the user starts.
- 10,000 closes with nothing loaded did not call the engine. 10,000 closes during one reply gave one close, after the reply (`p7`).
- `MainActivity` still empties its extras first, and part 5 reads none.

### 6. The result file

- The new key is `"modelAlreadyLoaded"`, true or false. The rest is as before: time, phone model, Android version, model file, settings, and the replies to the fixed requests. No name, account or id of the phone.
- It is in the app's external files folder, as before. Part 5 writes no other file.

### 7. Nothing that widens the app

- `git diff main..HEAD` is empty for the manifests, `gradle/`, all `build.gradle.kts` files, `build-logic/`, the R8 rules, the keystore folder and the ABI dumps.
- The merged release manifest has the same eight permissions as in the report of part 4. Four parts are exported: `MainActivity`, and three that need `BIND_JOB_SERVICE` or `DUMP`. It has no `debuggable` and no `usesCleartextTraffic`.
- No library changed, so osv.dev was not asked again.

### 8. The skill's list

| Check | Result | How it was checked |
|---|---|---|
| Secrets | PASS | All added lines searched. No key and no serial number of the phone |
| Logs, crash reports, analytics | PASS | Points 1 and 2. The GPU path is open |
| Stored data | PASS | Point 6 |
| Network | PASS | No network code in the diff |
| Open doors | PASS | Merged release manifest |
| Input from outside | PASS | No new input |
| Permissions | PASS | The same eight |
| Libraries | PASS | None added or updated |
| Release build | PASS | `./gradlew assembleRelease` ended with `BUILD SUCCESSFUL`. APK: 68,661,150 bytes, SHA-256 starts with `1be1d0c8d7bc3db4` |
| Release lint | PASS | `:app`, `:data:generation` and `:feature:benchmark:impl`: 0 findings in the `Security` category |
| The project's tests | NOT RUN | The saved log `end-of-part/check-rerun-tasks.txt` ends with `BUILD SUCCESSFUL in 1m 3s`, 640 tasks |
| WebView, login, biometrics, own encryption, sensitive screens, ads | Doesn't apply | Part 5 has none of them |

## The "For part 5" points of the report of part 4

| Point | Result |
|---|---|
| 1. An extra in the start intent | Closed. Part 5 reads none |
| 2. The log of the engine and typed text | Half open. The CPU path is clean. The GPU path and typed text are still to be read |
| 3. Load only through `pickedFile()` | Closed, with note 1 |
| 4. Close the engine before Delete, also during a request | Closed, with note 4 |
| 5. The delete of a ready model with its cache, and the keep rule | Still for part 6 |

## For part 6

1. **Read the whole log on the vivo,** where the engine runs on the GPU, during a run of the benchmark. Search it for the 10 requests and for parts of the replies. Do it with the release build if possible.
2. **Delete a loaded model on a device:** run the benchmark, open "AI models" within 60 seconds and delete it. The log must show "Model closed" first, and the model file and its cache files must be gone.
3. **Leave the app while a model loads,** and check that "Model closed" follows. E4B on the vivo loads slowly enough.
4. **From the report of part 4:** the keep rule for the names of the screens, before a real release.
5. **For Milestone 6, not part 6:** before a user can type, read the log again with a typed text, also for a failed reply. Decide then about `setNativeMinLogSeverity`, and keep `detail` of a failure out of logs and saved files.

## Not checked

- **The real engine.** All probes used a fake one. What it does when it is closed, hangs or crashes was not tried.
- **The log on the GPU, of the release build, and of a failed or cancelled reply.** There is no such log.
- **What the library would write.** Its compiled file was searched for texts, not taken apart.
- **A close in the background during a reply on a device.** Android can freeze an app in the background. Then the close could come late, and the memory stays in use until then. The builder's run had no reply in progress.
- **Two copies of `MainActivity`.** By reading only.
- **Other files of the evidence folder,** such as the logs of Maestro, were not searched for private data. They are not in the repository.
- This looks for common mistakes. It is not a penetration test.

Evidence is in `evidence/part-5/security/`: the output of the probes (`probe-session.txt`, `probe-rule.txt`), their code, the short form of the log, the manifest and the lint result. The folder is git-ignored. The probes were removed from the project. In the first run, `p3a` stopped because of the exception that `p1` causes on purpose, so it ran again alone.

## Questions for the developer

1. **Notes 1 to 4:** fix any of them now, or keep them as notes? None blocks the part. Note 1 is the cheapest, and note 4 should be decided before Milestone 4.
