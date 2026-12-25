# Milestone 3, part 6: fixes, docs and final test plan

Status: Approved

Approved by the developer on 26 December 2026, together with every point of "Needs approval". The answers of the developer are at the end, under "Answers of the developer".

Part 6 of `parts.md`, in eight pull requests: 6a to 6h. The plan had seven. During the final test the developer asked for one more fix (decision 30): it is 6g, and the final test moved to 6h. It is the last part of the milestone and is built after part 7, on top of pull request 7e (#123).

It completes AC-40 to AC-47, the second half of AC-68, and the new AC-69 to AC-73. `parts.md` planned two pull requests for it, the docs and the final test. On 26 December 2026 the developer asked that four notes of the security reports are fixed first (decision 27 of `requirements.md`), so the part now changes production code and has four more pull requests. The docs are cut in two, because `docs/motif.md` alone has about ten places to change.

## Approach

- **Fixes first, each in its own pull request** (6a to 6d). Each is small, and none needs another one. They are stacked in this order only so that the stack has one line.
- **Docs after the fixes** (6e, 6f), so that they describe the code as it ends.
- **The final test last** (6h). The testing phase runs it, with a tester that did not build the fixes. The security test of the whole milestone runs with it.
- **Each fix is the smallest change that closes its note.** No new class, no new state on a card, no new module, library or permission.
- **The final test follows the testing budget** of `preferences.md`: every automatic test again from scratch, every flow once, one run for each check on the phone, and a carry-over rule for criteria that an earlier part proved.

## Architecture

No module is new. Four files of production code or rules change, and one small file is new.

```mermaid
graph TD
    subgraph App
        keep["rules.keep (changed, 6a): the names of nav keys stay"]
    end
    subgraph Presentation
        viewModel["AiModelsViewModel (not changed): starts DeleteModel in its own scope"]
    end
    subgraph Domain
        deleteModel["DeleteModel (changed, 6d): goes on when its caller is cancelled"]
        session["ModelSession (not changed)"]
    end
    subgraph Data
        engine["LiteRtModelEngine (changed, 6c): a close that throws does not leave it"]
        closeHelper["closeAndCatch in EngineClose.kt (new, 6c)"]
    end
    subgraph Rules
        networkRule["NetworkRulesTest (changed, 6b): refuses a wildcard import"]
    end
    viewModel --> deleteModel
    deleteModel --> session
    session --> engine
    engine --> closeHelper
```

## Main flow

A Delete that waits for a reply, while the user leaves "AI models" (6d), with a close that throws (6c):

```mermaid
sequenceDiagram
    actor User
    participant ViewModel as AiModelsViewModel
    participant Delete as DeleteModel
    participant Session as ModelSession
    participant Engine as LiteRtModelEngine
    participant Repository as ModelRepository

    Note over Session,Engine: a reply of the loaded model is in progress
    User->>ViewModel: confirms Delete
    ViewModel->>Delete: invoke(id), in the scope of the screen
    Delete->>Session: withModelClosed(id), not cancellable from here on
    User->>ViewModel: leaves the screen, its scope is cancelled
    Note over Delete,Session: before 6d the wait ended here and nothing was deleted
    Engine-->>Session: the reply ends
    Session->>Engine: close()
    alt the library closes the engine
        Engine-->>Session: closed, log "Model closed"
    else the library throws a RuntimeException
        Engine-->>Session: returns all the same, the engine is forgotten, log "Model close failed"
    end
    Session->>Repository: delete(id)
    Repository-->>Session: the file and its cache files are gone
```

## Data and API

```
# app/src/main/keepRules/rules.keep (6a), one more line
-keepnames class * implements androidx.navigation3.runtime.NavKey
```

```kotlin
// :architecture-tests, NetworkRulesTest.kt (6b)
private val wildcardImports = Regex("""\bimport\s+(com\.google\.ai\.edge\.litertlm|android\.app)\.\*""")
fun `no file imports a whole package that holds another way to download`()
fun `a wildcard import of these packages is found, and an import of one class is not`()

// :data:generation, EngineClose.kt (new, 6c)
internal fun closeAndCatch(close: () -> Unit): RuntimeException?

// :data:generation, LiteRtModelEngine.kt (6c)
private fun closeEngine() {
    val engineToClose = engine ?: return
    engine = null
    val error = closeAndCatch { engineToClose.close() }
    // one log line: "Model closed: <name>", or "Model close failed: <name> (<class of the exception>)"
}

// :domain:generation, usecase/DeleteModel.kt (6d)
suspend operator fun invoke(id: ModelId) = withContext(NonCancellable) {
    session.withModelClosed(id) { modelRepository.delete(id) }
}
```

No public signature changes. `ModelEngine`, `ModelSession`, `ModelRepository`, the ViewModels and every `api` module stay as they are.

## Behavior

- **Nav key names (6a).** The seven nav keys are `FeedNavKey`, `DetailNavKey`, `BenchmarkNavKey`, `SettingsNavKey`, `AppearanceNavKey`, `ChooseModelNavKey` and `AiModelsNavKey`. The rule names the interface, so a later nav key is kept without a change. The rule keeps names only. R8 still shrinks and optimizes these classes.
- **Wildcard import (6b).** The rule reads production files only, as the two rules next to it. It refuses the import in every file, also in `LiteRtModelEngine.kt` and `ModelTransfer.kt`. It does not refuse `import android.app.Activity` or a wildcard import of a package below, such as `android.app.job.*`.
- **A close that throws (6c).**
  - `closeAndCatch` catches a `RuntimeException` and returns it. A `CancellationException` passes through, as everywhere in this file. An `Error`, such as an `OutOfMemoryError`, passes through too.
  - The engine is forgotten before the close is tried. So after a failed close the next request loads again, and no second close is tried on the same engine.
  - The log line of a failed close holds the name of the model and the class of the exception, not its message. `security-report-part-5.md` asks to keep the detail of a failure out of the log.
  - `startEngine` closes an engine that failed to start through the same helper. Today the library throws "Engine is not initialized" there, and that text replaces the real error on the test screen and in the result file. After 6c the first error is thrown.
- **Delete (6d).**
  - Once `DeleteModel` is called, a cancel of its caller no longer stops it. It waits for the reply in progress, closes the engine if it holds this model, and deletes.
  - The screen is not needed for it. The list is a flow of the repository, so the card is gone the next time "AI models" opens.
  - While the delete waits, the card still shows the model as ready, as today. A second Delete in that time deletes nothing more. No "Deleting" state is added.
  - When the process ends during the wait, the file stays, as today.
- **Docs (6e, 6f).** They describe the code at the end of 6d. A number that the final test measures is written in 6h, not before.
- **Final test (6h), by the testing budget:**
  - Run again from scratch, on the last commit of 6f: `./gradlew check --rerun-tasks`, `./gradlew verifyRoborazziDebug` in its own call, `./gradlew assembleRelease`, and the tests of the Python scripts. The outputs are saved at once, and a later commit that changes code means they run again.
  - Flows: the nine flows once with the debug build. The seven flows that need no test screen once with the release build on `Motif_No_Model`.
  - Test new: AC-40 to AC-47, AC-68 and AC-69 to AC-73.
  - Carry over: every other criterion keeps the result of the part that proved it, when one of these holds, and the report says which. (a) It was judged on pictures, their baseline files did not change since the commit of that report, and they match now. (b) The source files it rests on did not change since that commit (`git log <commit>..HEAD -- <files>` is empty). (c) They changed, and one line says why the change cannot touch the criterion. When none holds, the criterion is tested again at the cheapest level that proves it.
- **The phone, in two blocks.** Maestro does not work on the vivo, so the tester uses `adb` taps and reads the screen with `uiautomator`. The coordinating session asks the developer before each block, because every install needs a tap on the phone.
  - **Block A, the debug build:**
    1. Uninstall the app. This deletes the five model files on the phone. Install the debug build of the last commit (tap 1). It opens on "Choose a model", and "Recommended" is on Gemma 4 E2B only, which is the first card.
    2. Tap Download on Gemma 4 E2B over Wi-Fi and turn the screen off. At about half, tap Stop, save the size of the partial file, then tap Continue. The size of the file is read every 10 seconds, which shows any time the transfer stands still. At the end the file has the size and the SHA-256 of the list.
    3. Download Qwen3 0.6B. Pick it, run the test screen, which names it, then stop and start the app: it is still picked. The whole log of the app is saved during this run.
    4. Within 60 seconds after that run, delete Qwen3 0.6B on "AI models". The cache folder is listed before and after. The log must say "Model closed" first.
    5. Push Gemma 4 E4B over USB and pick it. Start a run and tap the screen while it loads, to see whether Android says that the app does not respond. Start another run and leave the app while it loads: "Model closed" must follow.
    6. Pick Gemma 4 E2B, turn airplane mode on, and run the benchmark. `scripts/check_runs.py` reads the result file. Then wait 60 seconds: the log says "Model closed", and `dumpsys meminfo` is saved before and after.
  - **Block B, the release build:**
    1. Uninstall, and install the APK of `./gradlew assembleRelease` (tap 2). It opens on "Choose a model" with the same mark. Feed has no button "Model benchmark".
    2. Download Qwen3 0.6B there. On "AI models" it is ready and picked.
    3. Build the test copy (decision 29) and install it over the release build (tap 3). Push Gemma 4 E2B over USB, pick it, and run the benchmark on the GPU. The whole log of the app is saved during this run.
    4. Put the phone back: uninstall, install the debug build (tap 4), and push Gemma 4 E2B and Gemma 4 E4B (decision 28).
- **The test copy of the release build.** `MainActivity.showsDeveloperTools` returns `true` in the working folder, `./gradlew assembleRelease` builds it, the APK is copied to the evidence folder, and `git checkout` puts the line back. `git status` is clean before and after. The report holds the one-line diff and the SHA-256 of both APKs. The copy is not debuggable and R8 works on it as on the release build.
- **What the security test of the milestone gets from the phone.** One session uses the phone, the tester's. It saves the raw files that the security test reads: the two whole logs, the two lists of the cache folder, and the traffic that Android counted for the app. The security tester can ask for one more capture.

## Steps

### PR 6a: `milestone-3/6a-keep-nav-key-names`

- [x] 1. Keep the names of the nav keys in the release build (AC-69). Read the reference of Navigation 3 1.2.2 for `rememberNavBackStack` and R8 first, and use its own rule if it gives one
      Files: `app/src/main/keepRules/rules.keep` (change)
      Check: T-1, then `./gradlew check`
      Stop: when `mapping.txt` still renames a nav key after two tries, stop and report

### PR 6b: `milestone-3/6b-wildcard-import-rule`

- [x] 2. The network rule refuses a wildcard import of `com.google.ai.edge.litertlm` and of `android.app` (AC-70)
      Files: `architecture-tests/src/test/kotlin/dev/taiphuong/motif/architecture/NetworkRulesTest.kt` (change)
      Check: T-2, T-3, `./gradlew :architecture-tests:test --rerun`, then `./gradlew check`

### PR 6c: `milestone-3/6c-engine-close-failure`

- [x] 3. `closeAndCatch` runs a close and returns the `RuntimeException` that it threw (AC-71)
      Files: `data/generation/src/main/kotlin/dev/taiphuong/motif/data/generation/EngineClose.kt` (new), `data/generation/src/test/kotlin/dev/taiphuong/motif/data/generation/EngineCloseTest.kt` (new)
      Check: T-4
- [x] 4. `LiteRtModelEngine` forgets the engine before it closes it, closes through `closeAndCatch` in `closeEngine` and in `startEngine`, and writes one log line for a close that failed (AC-71)
      Files: `data/generation/src/main/kotlin/dev/taiphuong/motif/data/generation/LiteRtModelEngine.kt` (change)
      Check: T-5, `./gradlew :data:generation:testDebugUnitTest --rerun`, then `./gradlew check`

### PR 6d: `milestone-3/6d-delete-outlives-screen`

- [x] 5. `DeleteModel` goes on when its caller is cancelled (AC-72). A bug fix, so its test fails first
      Files: `domain/generation/src/main/kotlin/dev/taiphuong/motif/domain/generation/usecase/DeleteModel.kt` (change), `domain/generation/src/test/kotlin/dev/taiphuong/motif/domain/generation/usecase/DeleteModelTest.kt` (change)
      Check: T-6, `./gradlew :domain:generation:test --rerun`, then `./gradlew check`

### PR 6e: `milestone-3/6e-overview-and-rules`

- [x] 6. The module map (AC-47). What changes in `docs/project-overview.md`:
      - "What the app does": the user picks a model from a list of five, and the app downloads it. Today it names Gemma 4 E2B only.
      - "Modules": the diagram and the table against `settings.gradle.kts` and the Gradle files, with the rows of `:app`, `:domain:generation`, `:data:generation`, `:feature:settings` and `:feature:benchmark` as they are after part 6.
      - "Tech stack": WorkManager and Hilt for workers are in the version catalog now.
      - "Model benchmark (Milestone 0)" becomes a section about the models on the phone: the list in `models.json`, where a model file lives, the download and its check, the engine's lifetime with its two log lines, the test screen that shows only in a debuggable build, and how a file is pushed for development. `/data/local/tmp/motif/` is gone.
      - "Where to find things": rows for the list, the download, the session and the two new screens.
      - "Tests": the nine flows and the two emulators, with the rule that `emulator-5554` is never cleared. The test counts come in step 17.
      - "Known gaps": the two keep rules, what the security reports leave open, and what no device run has shown.
      Files: `docs/project-overview.md`
      Check: T-8. `grep -n "/data/local/tmp" docs/project-overview.md` finds nothing, every module of `settings.gradle.kts` has a row, and every file and class named in the file exists in the code
- [x] 7. The project rules (AC-47): every flow of `.maestro/` has a row in the table of commands, and "Code" gets the four rules about models that the architecture tests hold: a model is named only in `models.json`, only `ModelSession` calls `ModelEngine`, only `LiteRtModelEngine` names the library, and only `ModelTransfer` opens a connection, with no wildcard import of the two packages of 6b
      Files: `.claude/rules/conventions.md`
      Check: T-8. Every name in the file exists in the code, and `preferences.md` is unchanged

### PR 6f: `milestone-3/6f-brief`

- [x] 8. The brief, sections 1, 4.1 and 5 (AC-47, AC-68):
      - Section 1: the AI row says that the user picks from a list of five models, which is no longer only Gemma 4, and that the mark follows the memory of the phone. "Still open" loses the lines that Milestone 3 settled and gets the ones it leaves.
      - Section 4.1: onboarding ends with "Choose a model", in place of the offer "Turn on AI designs. 2.6 GB" for one model (decision 10).
      - Section 5: the project structure against the modules of today.
      Files: `docs/motif.md`
      Check: T-8. `grep -n "always E2B\|Turn on AI designs" docs/motif.md` finds nothing
- [x] 9. The brief, sections 7.1 to 7.3 (AC-47, AC-68):
      - 7.1: `ModelEngine` as it is built, and `ModelSession` in front of it.
      - 7.2: the setup against `LiteRtModelEngine`, with the two keep rules.
      - 7.3: the five models with their repository and license, the download in place of the push, and the sentence that no phone with 4 GB was tried. `/data/local/tmp/motif/` is gone.
      Files: `docs/motif.md`
      Check: T-8. The interface in 7.1 is the one of `ModelEngine.kt`, and 7.3 names every model of `models.json`
- [x] 10. The brief, sections 11, 12 and 14 (AC-47, AC-68):
      - Section 11, Milestone 3: the list is `models.json` in the format of the Gallery's list (decisions 12 and 13). The table of two models becomes a table of five, with the measured values of every model that stays, taken from the test reports of parts 2 and 7 and from Milestone 0. The code sketch has `canBeRecommended`. The rows 3a to 3h say in which part each was built. "To decide" becomes what was decided.
      - Section 12: the nine flows.
      - Section 14: the pages of the three Qwen models.
      - The tick of Milestone 3 is step 17.
      Files: `docs/motif.md`
      Check: T-8. `grep -n "isRecommended\|both models" docs/motif.md` finds nothing, and every measured value in section 11 is in a test report

### PR 6g: `milestone-3/6g-network-rule-reads-every-source`

Added on 26 December 2026, when step 16 had found the gap and the developer said "Fix the network rule now" (decision 30). Its steps have the numbers 18 to 20, because steps 11 to 16 ran before it. It is built below the final test, so that the last pull request of the part holds the reports.

- [x] 18. The network rules read the same files as the model rules: Kotlin and Java files of every source folder that is not a test folder (AC-73)
      Files: `architecture-tests/src/test/kotlin/dev/taiphuong/motif/architecture/ProductionFiles.kt` (new), `NetworkRulesTest.kt` (change), `ModelRulesTest.kt` (change)
      Check: T-22. `./gradlew :architecture-tests:test --rerun`, then `./gradlew check`
- [x] 19. Run the commands of step 11 again on the commit of step 18, build the three APKs again, and compare them with the files that ran on the devices (AC-46)
      Files: evidence folder `evidence/part-6/end-of-part-2/`
      Check: T-24
- [x] 20. One more round of the security test for step 18. The test report gets its row for AC-73 and the numbers of step 19
      Files: `security-report.md`, `test-report.md`
      Check: T-23
- [x] 21. The file walk skips `docs` only at the top of the project, so a module in a folder named `docs` is read (AC-73). A fault of step 18 that round 3 of the security test found, so its test fails first
      Files: `architecture-tests/src/test/kotlin/dev/taiphuong/motif/architecture/ProductionFiles.kt` (change), `NetworkRulesTest.kt` (change)
      Check: T-25. `./gradlew :architecture-tests:test --rerun`, then `./gradlew check`
- [x] 22. Steps 19 and 20 again for the commit of step 21
      Files: evidence folder `evidence/part-6/end-of-part-3/`, `security-report.md`, `test-report.md`
      Check: T-24 again, T-26

### PR 6h: `milestone-3/6h-final-test`

- [x] 11. Run every automatic check from scratch on the last commit of 6f, and save the outputs with the commit (AC-46)
      Files: evidence folder `evidence/part-6/end-of-part/`
      Check: T-9
- [x] 12. The flows on the emulators: nine with the debug build, then seven with the release build on `Motif_No_Model`, and the screen that comes back after Android ended the process (AC-45, AC-57, AC-67, AC-69)
      Files: evidence folder
      Check: T-10, T-11
- [x] 13. Block A on the vivo, with the debug build (AC-40 to AC-44). **The coordinating session asks the developer for the phone at that time**
      Files: evidence folder
      Check: T-12 to T-16, T-19
- [x] 14. Block B on the vivo, with the release build and its test copy, and the phone put back (AC-45). **The coordinating session asks the developer again**
      Files: evidence folder
      Check: T-17, T-18
- [x] 15. Write the test report of the milestone, with a result for each of the 73 criteria
      Files: `docs/features/milestone-3-models-on-phone/test-report.md` (new)
      Check: T-20. 73 rows, each with its proof, or with the report it is carried over from and the reason
- [x] 16. The security test of the milestone: the four fixes, the points that the reports of parts 5 and 7 left for part 6, and one table with the state of every note of the milestone
      Files: `docs/features/milestone-3-models-on-phone/security-report.md` (new)
      Check: T-21. No must-fix problem is open
- [x] 17. Put the numbers into the docs: the test counts and the values of the phone in `docs/project-overview.md` and `docs/motif.md`, the status in `parts.md`, and the tick of Milestone 3 in `docs/motif.md`. **The tick only when both reports say "Ready". Otherwise the developer decides**
      Files: `docs/project-overview.md`, `docs/motif.md`, `docs/features/milestone-3-models-on-phone/parts.md`
      Check: the numbers in the docs are the numbers of the test report

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-69 | Build output | Given `./gradlew assembleRelease`, then `mapping.txt` maps each of the seven nav keys to its own name | Evidence file with the seven lines |
| T-2 | AC-70 | Architecture | Given the text `import android.app.*` or `import com.google.ai.edge.litertlm.*`, then the pattern of the rule finds it. Given `import android.app.Activity` or `import android.app.job.*`, then it does not | `NetworkRulesTest` |
| T-3 | AC-70 | Architecture | Given the production code of today, then no file has such an import | `NetworkRulesTest` |
| T-4 | AC-71 | Unit | Given a close that throws an `IllegalStateException`, then `closeAndCatch` returns it and throws nothing. Given a close that works, then it returns null. Given a close that throws a `CancellationException`, then it is thrown on | `EngineCloseTest` |
| T-5 | AC-71 | Review | Given `LiteRtModelEngine`, then `closeEngine` forgets the engine before the close, both closes go through `closeAndCatch`, the log line of a failed close holds no message of the exception, and `startEngine` throws the first error | `test-report.md` |
| T-6 | AC-72 | Unit, fails first | Given a reply of 1 second in progress and a delete of the loaded model that waits for it, when the caller of the delete is cancelled, then the reply ends, the engine closes, and the repository deletes the model: the events are load, reply, close, delete | `DeleteModelTest` |
| T-7 | AC-46 | Automatic | Given the end of each pull request, then `./gradlew check` passes. No `api.api` and no `settings.gradle.kts` changes, and no module, library or permission is added | Gradle output, `git diff --stat` |
| T-8 | AC-47, AC-68 | Review | Given the three docs, then they describe the list, the download, the engine's lifetime and the two screens, section 4.1 ends with "Choose a model", sections 1, 7.3 and 11 name the five models with their measured values, every name in them exists in the code, and the searches of steps 6 to 10 find nothing | `test-report.md` |
| T-9 | AC-46 | Unit, architecture, screenshot | Given the whole project, then `./gradlew check --rerun-tasks` passes, every picture matches its baseline, `./gradlew assembleRelease` passes, and the tests of the Python scripts pass | All tests |
| T-10 | AC-57, AC-67 | End to end | Given the debug build, then `choose-model.yaml` passes on `Motif_No_Model`, and the eight other flows pass on `emulator-5554` | `.maestro/` |
| T-11 | AC-45, AC-69 | End to end, release build | Given the release build on `Motif_No_Model`, then `choose-model`, `smoke`, `slider`, `slider-ends`, `blur`, `appearance` and `ai-models` pass. Given "AI models" is open, when the app goes to the background, `adb shell am kill` ends its process and the app is opened again, then "AI models" shows | `.maestro/`, evidence file |
| T-12 | AC-40 | Manual, phone | Given a new install of the debug build with no pushed file, then the first screen is "Choose a model". When Download is tapped on Gemma 4 E2B on Wi-Fi and the screen is turned off, then the model becomes ready, with the size and the SHA-256 of the list | Evidence: screen dumps, file sizes, `sha256sum` |
| T-13 | AC-41 | Manual, phone | Given that download at about half, when Stop and then Continue is tapped, then the partial file never gets smaller than at the stop, and the file passes the check | Evidence: file sizes over time |
| T-14 | AC-42 | Manual, phone | Given Gemma 4 E2B and Qwen3 0.6B are ready, when Qwen3 0.6B is picked, then the next run of the test screen names it. When the app is stopped and started, then it is still picked | Evidence: result file, screen dump |
| T-15 | AC-43 | Manual, phone | Given airplane mode and Gemma 4 E2B picked, when the benchmark runs, then at least 8 of 10 recipes are valid and each takes under 15 seconds | `scripts/check_runs.py` on the result file |
| T-16 | AC-44 | Manual, phone | Given the end of that run, when 60 seconds pass, then the log says "Model closed: Gemma 4 E2B", and the memory of the app is smaller than before | Evidence: log, two outputs of `dumpsys meminfo` |
| T-17 | AC-45 | Manual, phone, release build | Given a new install of the release build, then the first screen is "Choose a model", "Recommended" is on Gemma 4 E2B only, and Feed has no button "Model benchmark". When Qwen3 0.6B is downloaded, then "AI models" shows it ready and picked | Evidence: screen dumps |
| T-18 | AC-45 | Manual, phone, test copy | Given the test copy over the release build and Gemma 4 E2B pushed and picked, when the benchmark runs, then it uses the GPU and passes the gate of T-15, and the log has "Model loaded" and "Model closed" | `scripts/check_runs.py`, log |
| T-19 | The points for part 6 of the security reports | Manual, phone | Given the two whole logs, then a search for the 10 requests and for parts of the replies finds nothing. Given a loaded Qwen3 0.6B, when it is deleted within 60 seconds, then "Model closed" comes first and the file and its cache files are gone. Given Gemma 4 E4B loads, when the app is left, then "Model closed" follows. Given a tap during that load, then the report says whether Android showed "not responding" | Evidence: logs, two lists of the cache folder |
| T-20 | The 59 other criteria | Automatic, or carried over | Given the test reports of parts 1 to 5 and 7, then each criterion has a result, with the test that ran again, or with the report it comes from and the reason why it still holds | `test-report.md` |
| T-21 | The whole milestone | Security test | Given the code at the end of 6f and the files of T-19, then no must-fix problem is open, and every note of the reports of parts 1 to 7 has a state | `security-report.md` |
| T-22 | AC-73 | Unit (architecture) | Given the paths of a Kotlin file and a Java file under `src/main`, of files under `src/debug` and `src/release`, of files under `src/test`, `src/testDebug` and `src/androidTest`, and of a build file, when they are filtered for production code, then only the first four stay. Given the project of today, then the three network rules pass as before, and `ModelTransfer.kt` is still the only file that names a network library | `NetworkRulesTest.kt` |
| T-23 | AC-73 | Probe, by the security tester | Given four planted files, a Java file that names `DownloadManager`, a Java file that opens a `java.net.URL`, and Kotlin files in `src/debug` and `src/release` that name a downloader, when `./gradlew :architecture-tests:test --rerun` runs, then it fails and names each of them. Before the fix all four passed (`probe-6b-single-names.txt` of round 1). The files are removed afterwards | Evidence: `evidence/part-6/security/round-3/` |
| T-25 | AC-73 | Unit (architecture), fails first | Given the folders `docs`, `domain/docs`, `domain/docs/src/main/kotlin`, `core/model/build`, `.git`, and a package named `build` and one named `docs` under `src/main/kotlin`, when the walk is asked whether a folder may hold production code, then all may but `docs`, `core/model/build` and `.git`. Before the fix `domain/docs` may not | `NetworkRulesTest.kt` |
| T-26 | AC-73 | Probe, by the security tester | Given a planted module `:domain:docs` with a Kotlin file and a Java file that name `java.net`, and a model name in one of them, when `./gradlew :architecture-tests:test --rerun` runs, then the network rules and the model rules fail and name the files. Before the fix they passed (`round-3/result-D.txt`). The module is removed afterwards | Evidence: `evidence/part-6/security/round-4/` |
| T-24 | AC-46 | Command | Given the commit of step 18, then every command of T-9 passes again from scratch. The debug build, the release build and its test copy have the same SHA-256 as the files that ran on the devices, or, where a hash differs, the same files inside. So the results of the devices hold for this commit | Evidence: `evidence/part-6/end-of-part-2/` |

## Decisions to check

- **A Delete can't be cancelled, and the card gets no "Deleting" state.** One line in the use case, as `ModelSession` already does for a load and a close. Not chosen: a state on the card that the repository must hold. It needs a new state in the domain, a new text and new pictures, for a wait that is short today.
- **`ModelSession` is not changed for 6c.** The fix is where the library is called, as the note asks. After 6c the engine of the app does not throw a `RuntimeException` from `close`, so the session needs no catch.
- **6c also changes `startEngine`,** which the note does not ask for. The same helper is used at the second place where the app closes an engine, so that a failed start shows its real error. The test screen and the result file then show another text for a GPU that fails to start, and a start that fails for memory is reported as "out of memory" and no longer as "unknown". Say no, and step 4 leaves `startEngine` as it is.
- **The log line of a failed close** holds the class of the exception and not its message.
- **The wildcard rule names two packages,** those of `ModelSync`, `RangeFetcher` and `DownloadManager`. The other names of the network rule are packages themselves, so a wildcard import of them already holds the text that the rule looks for.
- **The keep rule is not checked by a test.** The proof is the mapping file (T-1) and one run on the emulator (T-11).
- **The test screen in the release build (decision 29).** The release build has no way to the test screen. A test copy with one line changed, never committed, runs the engine with R8 on the GPU. Not chosen: a debuggable release build, because R8 optimizes less in it, and a permanent switch in the build, because it would be a way to the test screen in a real release.
- **The order on the phone.** The debug build first, with the long download, then the release build. Qwen3 0.6B is downloaded twice, 0.34 GB each time, so that the release build has a real download of its own.
- **Seven of the nine flows run on the release build.** `model-benchmark.yaml` and `engine-reuse.yaml` need the test screen.
- **One session uses the phone.** The security tester reads the files it saved and does not use the phone.
- **The carry-over rule** of the final test, under "Behavior". It is the rule of Milestone 2.
- **The tick of Milestone 3** is set in 6h only when both reports say "Ready".
- **Not fixed, by decision 27:** a reply has no time limit. Also kept as they are: 4 GB for the three small models without a try on a real phone, and what is left of note 6 of `security-report-part-4.md`.

## Needs approval

- **The phone.** Block A and block B, on two calls of the coordinating session:
  - Two uninstalls during the test and one more to put the phone back. The first one deletes the five model files that are on the phone now, and the data of the app.
  - Four installs, each with a tap on the phone.
  - About 3.2 GB of traffic over Wi-Fi: Gemma 4 E2B once (2.48 GB) and Qwen3 0.6B twice (0.34 GB each).
  - Airplane mode on and off. The tester tries `adb shell cmd connectivity airplane-mode`. When the phone refuses, the developer is asked to switch it.
  - About 90 minutes of device time in all, most of it the download.
- **The test copy of the release build** (decision 29): one line changed in the working folder, built, and put back. Nothing of it is committed.
- **`Motif_No_Model` (`emulator-5556`):** `pm clear`, an uninstall and the release build, each behind the check of the emulator's name. At the end it has the debug build again.
- **`emulator-5554`:** never cleared and never uninstalled. For `appearance.yaml` the tester reads the developer's picks from the screen, sets the default picks by taps, runs the flow, and puts the picks back, with a picture before and after.
- **Emulator time above the 15 minutes** in 6h: about 25 minutes, for nine flows with the debug build and seven with the release build.
- **`.claude/rules/conventions.md`** changes in step 7. `preferences.md` does not change.
- **`requirements.md`** gets decisions 27 to 29 and AC-69 to AC-72. They are in the pull request of this plan.
- **The tick of Milestone 3** in `docs/motif.md`, step 17.
- **Git:** as in part 7. One branch and one pull request for each of 6a to 6h, pushed and opened with `gh`, with no attribution line. Each is on top of the one before, and 6a is on top of the pull request of this plan, `milestone-3/6-plan`, which is on top of 7e (#123). A fix after the final test gets its own pull request on top.

## Risks

- **`-keepnames` may not hold a name.** R8 can still merge or remove a class. T-1 shows it, and step 1 has a stop rule.
- **The names of the screens change once, with 6a.** A state that an older release build saved can't be read by the new one. No version was released, so nobody has such a state.
- **Nothing makes the real library throw in `close`.** So the changed lines of `LiteRtModelEngine` are proved by reading (T-5) and by the normal close on the phone (T-16, T-18), not by a failed close on a device.
- **A Delete that can't be cancelled holds its ViewModel** until the reply in progress has ended. Today that is the rest of a cancelled reply. From Milestone 4 on it can be a whole reply.
- **The download on the phone may stop.** Android 16 limits the running time of a WorkManager job, and the transfer stood still three times on the emulator in part 7. The job goes on by itself, and the sizes over time show every stop. When Gemma 4 E2B is not ready after the job gave up twice, AC-40 fails, and the developer decides.
- **No Maestro on the vivo.** The tester taps by position, read from a screen dump before each tap. A tap that misses is seen in the next dump.
- **The engine may fail on the GPU under R8.** Nothing has shown it so far. T-18 is the first run of this kind, and a failure there goes back to implementation.
- **The hosts of the download** will most likely stay unseen. The phone is not rooted, and Android does not tell them. The tester tries once and reports.
- **The docs are long.** `docs/motif.md` has about ten places to change. T-8 checks names against the code and runs the searches of the steps, but only a reader finds a sentence that is out of date.
- **The stack is long:** 7a to 7e, the plan and 6a to 6h, fifteen pull requests with the reports. They are merged from the bottom up, with merge commits.
- **A problem in the final test** goes back to implementation, for at most two rounds. A change of code after step 11 means that the automatic checks and the flows it can touch run again.

## Changes to the plan

- **Step 6, more places than named.** The engine writes three log lines, not two: the third came with 6c. Three more places in `docs/project-overview.md` were wrong because of Milestone 3 and are corrected: the first screen in "How one feature works", the number of icons in "App icons" (ten), and the line in "Known gaps" that no library was looked up in a vulnerability database.
- **Step 9, the license of Gemma 4 E4B.** No document of the project named it, so the license tag of each of the five models was read from the public API of Hugging Face on 26 December 2026. All five say `apache-2.0` and need no login.
- **Step 10, the speed of Gemma 4 E2B.** The 3.9 seconds of the brief stand in no test report. Section 11 has the values of the E2B run of `test-report-part-2.md`: 4.0 seconds for the middle recipe and 4.7 for the slowest.
- **Steps 11 to 14, who runs Gradle.** The coordinating session ran the commands of step 11 on `a581aec` and built the three APKs before a tester started: the debug build, the release build and its test copy. The testers install these files and run no Gradle, so no build can change a result file while a flow runs. The release build was built once more after the line of the test copy was put back, and it has the same SHA-256 as before.
- **Step 12, the start command after the process ended.** `monkey -p dev.taiphuong.motif -c android.intent.category.LAUNCHER 1` stops on `Motif_No_Model` before it starts the app. The one retry added `--pct-syskeys 0` and repeated only the start.
- **Step 13, the screen stays on after the first download.** The vivo locks when the screen is turned off, and then asks for the fingerprint or the password. Gemma 4 E2B was downloaded with the screen off: it went off 17 seconds after the tap and stayed off until the file was complete, apart from the few seconds in which the tester woke the phone and found it locked. After that the developer unlocked the phone, and no step turns the screen off any more. The phone was on USB power, so it was not in deep idle.
- **Step 13, Stop and Continue on Qwen3 0.6B (T-13).** The phone was locked when Gemma 4 E2B was at half, so Stop could not be tapped. The check ran on the download of Qwen3 0.6B, with no more traffic than approved.
- **Step 13, airplane mode does not cut Wi-Fi on the vivo.** The phone keeps Wi-Fi on in airplane mode, so the first run of T-15 had a network that the app did not use: its traffic counters stood still. The run was repeated once with Wi-Fi turned off by `adb` too.
- **Step 13, the load that Android froze.** When the app was left one second into the load of Gemma 4 E4B, Android froze the process. The model was loaded and closed only when the app was opened again, 100 seconds later. This is a known gap, not a failure: Android may end a frozen process when it needs the memory.
- **A fix after step 16, in its own pull request (decision 30).** The security test found that the network rules read only Kotlin files under `src/main`. Steps 18 to 20 and T-22 to T-24 were added, with AC-73 and decisions 30 and 31 in `requirements.md`. What the two rule tests share moves to `ProductionFiles.kt`, unchanged: `projectRoot`, `productionFiles`, `productionCodeFiles`, `pathInProject(file)`, and the new `isProductionSource(pathInProject)`, which holds the check of the source folder that `ModelRulesTest` had inside its file walk. `NetworkRulesTest` no longer asks Konsist for the files. The fix changes only test code of `:architecture-tests`, so the APKs do not change, and the flows and the phone are not run again: step 19 shows it by the SHA-256 of the APKs. Not part of the fix: new names in the rule, and the ways around it that take intent.
- **A fault of the fix (steps 21 and 22).** Round 3 of the security test found that the shared file walk skips every folder named `docs`, also the folder of a module (note P6-5). For the network rules this was new: before 6g they read the Kotlin files of such a module. Step 21 closes it in the same pull request: `mayHoldProductionCode(folderInProject)` holds the choice of the walk, skips `docs` only at the top of the project, and has a test of its own (T-25). The other skipped names stay: a folder named `build` outside `src` is the output of a module, and the others are folders of tools. The coordinating session decided this without a question, because it is inside decision 30, and told the developer. The commands of step 19 and the probe of the security test run again for the new commit.
- **Two sentences of the test report changed by the coordinating session.** The tester wrote that the docs of step 17 were not committed yet. They are committed together with the report, so the sentence under "Three things to know" and the limit of AC-47 now say that the tester read them before their commit. No result changed.
- **Step 14 again, one line for the docs.** `docs/project-overview.md` now says that the app must be opened once after a new install before a file is pushed, and that an open "AI models" screen shows a pushed file only after it is opened again. Both were found on the phone.
- **The answer to the one question of the security report, added to the report by the coordinating session.** `security-report.md` asked whether P7-3 stays a note. The developer answered after the report was written (answer 18). One sentence under its table of notes and one under its question now point to `plan-part-8.md`. The state of the note stays "Open", because nothing is built.
- **Step 22, the result.** On `89a1cd9` all 640 tasks of `./gradlew check --rerun-tasks` ran and 877 tests passed: the 875 of `a581aec` and the two new tests of T-22 and T-25. The 161 pictures did not change, both builds passed, and the 36 Python tests passed. The three APKs have again the same SHA-256 as the files that ran on the devices. For the debug build Gradle found nothing to do and kept its file, and it took most of the release build from its cache, because nothing that the app is built from changed. So the same SHA-256 says that the app is the same, not that it was built a second time from nothing. Round 4 of the security test planted a module `:domain:docs`, and the rules caught it. What the walk still leaves out is in AC-73: a module in the `docs` folder at the top of the project, the build outputs and the folders of tools.
- **Step 19, the result.** On `cf3b3c8` all 640 tasks of `./gradlew check --rerun-tasks` ran and 876 tests passed, one more than on `a581aec`: the new test of T-22. The 161 pictures did not change, both builds passed, and the 36 Python tests passed. The debug build, the release build and its test copy have the same SHA-256 as the files that ran on the emulators and on the phone, and `mapping.txt` is the same file. So no flow and no step on the phone was run again.
- **The base of 6g and 6h.** While the final test ran, the developer merged the pull requests of parts 7 and 6 up to 6f (#118 to #130) into `main`. The tree of `main` is the tree of `a581aec`. So 6g (#131) is opened against `main`, and 6h is on top of 6g.
- **Step 14, the model files of the phone at the end.** A new install has no folder for its files. The tester opened the debug build once so that it made the folder, made `models/` in it as `docs/project-overview.md` says, pushed Gemma 4 E2B and Gemma 4 E4B, and opened the app again. Android has not asked this install about notifications yet: it asks at the next download.

## Answers of the developer

All from 26 December 2026.

Before the plan was written:

1. **The keep rule for the names of the screens:** "Build it now".
2. **Which other open notes are fixed before the final test:** "Wildcard import rule, Exception in engine close, Delete that is lost". A time limit for a reply was not chosen.
3. **The second model on the phone:** "Qwen3 0.6B by download, E4B by adb push".
4. **The phone after the test:** "Debug build, E2B and E4B pushed".

With the plan:

5. **The plan and every point of "Needs approval":** "Approve all".
6. **`startEngine` in 6c:** "Include". Step 4 changes both places where the app closes an engine.
7. **The test screen in the release build (decision 29):** "Test copy".
8. **The fix of 6d:** "Not cancellable".

During the final test:

9. **Block A on the phone:** "Ready, start now".
10. **The screen after the phone locked itself:** "Unlocked, keep screen on".
11. **Where Stop and Continue runs, after Gemma 4 E2B finished before Stop could be tapped:** "On Qwen3 0.6B".
12. **Who answered the notification question of Android:** "Yes, I tapped Allow".
13. **The benchmark with Wi-Fi off too:** "Repeat, tester switches Wi-Fi".
14. **The load that Android froze when the app was left:** "Known gap, note it".
15. **Block B on the phone:** "Ready, start it".
16. **The three new notes of the security report (the network rule, an engine that did not close, a waiting Delete):** "Fix the network rule now". The other two stay notes (decision 30).
17. **The old commits on GitHub that held the serial number of the phone:** "Leave it" (decision 31).
18. **The open note P7-3, a checksum does not say that a model file is safe:** "Plan a fix". Then, for the file that somebody copies onto the phone: "Private folder". And for the time: "Later, with Milestone 6" (decisions 32 and 33). The plan is `plan-part-8.md`. Nothing of it is built in part 6.
