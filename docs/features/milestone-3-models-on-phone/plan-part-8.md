# Milestone 3, part 8: model files in the private folder plan

Status: Approved

Part 8 of `parts.md`, in two pull requests: 8a and 8b. It is the fix that the developer asked for on 26 December 2026 for note P7-3 of `security-report.md`, "a checksum does not say that a model file is safe" (decisions 32 and 33 of `requirements.md`).

**It is built now.** The plan was written at commit `79ff431` for Milestone 6 (decision 33). On 26 December 2026 the developer asked to build it at once and approved the plan (decision 34). No code changed in between: step 1 was checked at commit `33a5f51`, and `getExternalFilesDir` is in the three places that the step names.

It completes AC-74 to AC-78, and it changes the place of AC-48.

## Approach

- **What the note says.** P7-3 has three parts. Only the first one can be closed inside the app:
  1. A file that somebody copies onto the phone is taken when its name and its exact size are in the list (decision 6). Today the models folder is in the app's external files folder, and a computer with `adb` can write there, also in the release build.
  2. The SHA-256 says that a file is the one that was looked at when the list was written. It does not say who made the file, or that it is harmless.
  3. The native code of LiteRT-LM reads the file with the rights of the app. LiteRT-LM 0.21.0 is the newest version (read on 26 December 2026), so an update brings nothing today.
- **The fix: the model files move into the app's private files folder.** Android lets only the app write there. In the release build `adb` can't reach it. The app itself writes a file with its final name only after the size and the SHA-256 match (AC-19). So in the release build every ready file is a checked file.
- **Why not a SHA-256 check of a copied file.** The developer was offered it and chose the private folder. A check that is done once, and then remembered, does not see a file that is changed after the check. The private folder needs less code and has no such gap.
- **Development keeps its short way.** In the debug build `adb shell run-as` can write the private folder, so a file from the computer is still copied onto a device with one command. There the name and the exact size are enough, as today.
- **No code that moves old files.** The app is not released. Only the three devices of the developer hold files in the old place. They are moved with `adb`, once.
- **Parts 2 and 3 of the note stay notes.** The docs get one rule for part 2: a new checksum goes into the list only together with a look at what changed.

## Architecture

```mermaid
flowchart TD
    subgraph app["The app"]
        Worker["ModelDownloadWorker (changed: one case less)"]
        Repo["HuggingFaceModelRepository"]
        Files["ModelFiles (changed: the folder)"]
        Space["DownloadSpace (changed: the folder)"]
        Engine["LiteRtModelEngine"]
        Benchmarks["FileBenchmarkRepository (not changed)"]
    end
    Private[("files/models in the app's own data (new place)")]
    Old[("models in the external files folder (old place, no longer read)")]
    ExternalResults[("benchmarks in the external files folder")]
    Rule["ModelRulesTest (new rule)"]
    Adb["A computer with adb"]

    Worker -->|"the partial file, then the checked file"| Files
    Repo -->|"which files are ready"| Files
    Files --> Private
    Space -->|"free bytes"| Private
    Repo -->|"path of the picked file"| Engine
    Engine -->|"reads"| Private
    Benchmarks --> ExternalResults
    Adb -.->|"debug build: run-as"| Private
    Adb -.->|"release build: refused by Android"| Private
    Adb -->|"can write, nobody reads"| Old
    Rule -.->|"only FileBenchmarkRepository may name the external folder"| app
```

## Main flow

```mermaid
sequenceDiagram
    actor User
    participant App as The app (release build)
    participant Worker as ModelDownloadWorker
    participant Folder as files/models (private)
    participant Engine as LiteRtModelEngine
    actor Other as A computer with adb

    User->>App: Download
    App->>Worker: start the job
    Worker->>Folder: write <file>.part
    Worker->>Worker: size and SHA-256 match (AC-19)
    Worker->>Folder: give the file its final name
    App-->>User: Ready
    User->>App: Run
    App->>Engine: path of the picked file
    Engine->>Folder: read the file

    Other-xFolder: write a file with a name and size of the list
    Note over Other,Folder: Android refuses: "run-as: package not debuggable",<br/>and "Permission denied" for the shell
    Other->>Other: writes to the old place in the external folder
    Note over App,Other: the app never reads the old place,<br/>so the model stays "Download"
```

## Data and API

`ModelFiles`, in `:data:generation`. The folder can't be missing any more, so the type loses its `?`:

```kotlin
internal class ModelFiles(
    private val cacheFolder: () -> File? = { null },
    private val filesFolder: () -> File,
) {
    @Inject
    constructor(@ApplicationContext context: Context) : this(
        cacheFolder = { context.cacheDir },
        filesFolder = { context.filesDir },
    )

    fun readyFile(info: ModelInfo): File?
    fun partialFile(info: ModelInfo): File
    fun partialBytes(info: ModelInfo): Long
    fun install(info: ModelInfo): Boolean
    fun deletePartial(info: ModelInfo)
    fun delete(info: ModelInfo)
}
```

`DownloadSpace`, in `:data:generation`. The injected constructor reads the free bytes of the same folder:

```kotlin
@Inject
constructor(@ApplicationContext context: Context) : this({ StatFs(context.filesDir.path).availableBytes })
```

The new architecture rule, in `ModelRulesTest`:

```kotlin
@Test
fun `only the benchmark results name the external files folder`()
```

It fails when a production file other than `FileBenchmarkRepository.kt` names `getExternalFilesDir`, `getExternalFilesDirs`, `externalCacheDir`, `externalMediaDirs`, `obbDir` or `Environment.getExternal`. It reads `productionCodeFiles` of `ProductionFiles.kt`, as the other rules do.

No domain type changes. `ModelFile.path` stays a plain path.

## Behavior

- **The place.** `files/models` in the app's own data: `/data/user/0/dev.taiphuong.motif/files/models`. The partial file of a download is in the same folder, so the final name is given with a rename.
- **The old place is never read.** A file in `models/` of the external files folder is not Ready and is never given to the engine, whatever its name and size (AC-77). The app does not delete it either.
- **The release build.** Only the app writes the folder, and only through the download job. A file gets its final name after the check of AC-19.
- **The debug build.** A file that is copied in with `run-as` is Ready when its name and its exact size are in the list. It gets no SHA-256 check (decision 6, now for the private folder). An open "AI models" screen shows it after the screen is opened again, as today.
- **Free space.** Read where the file is saved. On the phones of today the private folder and the external folder are on the same storage, so the numbers do not change.
- **Delete, Stop, Continue, the pick, "Check failed", the engine's cache files:** not changed.
- **Backup.** `data_extraction_rules.xml` already keeps every file of the app out of a backup and out of a move to another phone. So the plain files folder is enough.
- **Uninstall and "Clear storage"** remove the model files, as before.
- **The benchmark results** stay in the external files folder. They are written by the test screen, which only a debuggable build shows, and they are pulled with `adb` as evidence.
- **Not part of this:** a SHA-256 check of a copied file, an engine in its own process, a signature on a model file.

## Steps

8a is built on `main`. 8b sits on 8a, and its pull request has the branch of 8a as its base.

### PR 8a: `milestone-3/8a-private-model-folder`

- [x] 1. Read the files of this plan again: `ModelFiles.kt`, `DownloadSpace.kt`, `ModelDownloadWorker.kt`, their tests, `ModelRulesTest.kt`, and the doc lines of step 5. If one of them moved or changed its shape, update this plan first and tell the developer.
      Files: none
      Check: `grep -rn "getExternalFilesDir" --include='*.kt' data app feature core domain` lists the three places of today: `ModelFiles.kt`, `DownloadSpace.kt`, `FileBenchmarkRepository.kt`
- [x] 2. The model files live in the private files folder. Rename `externalFilesFolder` to `filesFolder`, give it `context.filesDir`, and remove the case "no folder": `partialFile` returns a `File`, `install` loses its early return, and the worker loses `?: return RunEnding.TryAgain`. In `ModelFilesTest` the test "no model is ready without the external files folder" goes, because the case does not exist any more. The other tests keep their names and pass (AC-74, AC-76, AC-77)
      Files: `data/generation/src/main/kotlin/dev/taiphuong/motif/data/generation/ModelFiles.kt` (change), `.../ModelDownloadWorker.kt` (change), `data/generation/src/test/kotlin/dev/taiphuong/motif/data/generation/ModelFilesTest.kt` (change), and every test that builds a `ModelFiles` (change of one parameter name)
      Check: `./gradlew :data:generation:testDebugUnitTest --rerun`
- [x] 3. The free space is read from the private files folder (AC-74)
      Files: `data/generation/src/main/kotlin/dev/taiphuong/motif/data/generation/DownloadSpace.kt` (change)
      Check: `./gradlew :data:generation:testDebugUnitTest --rerun`. `DownloadSpaceTest` does not change, because it gives its own number
- [x] 4. The architecture rule: only `FileBenchmarkRepository.kt` names the external files folder (AC-77)
      Files: `architecture-tests/src/test/kotlin/dev/taiphuong/motif/architecture/ModelRulesTest.kt` (change)
      Check: `./gradlew :architecture-tests:test --rerun`
- [x] 5. The docs say where the files are, how a file is copied in the debug build, and what is left of the note (AC-78):
      - `docs/project-overview.md`: "The files", "A pushed file, for development" with the commands of "The commands" below, and the line about the pushed file in the list of known gaps.
      - `docs/motif.md`: the three lines that name the external files folder for models (in sections 9 and 11 today), and the line of "Still open" that this plan adds.
      - `.claude/rules/conventions.md`, under "Code": "**Model list:** a new entry or a new checksum goes into `models.json` only together with a look at what changed at its source, and with the new values in the test that pins them."
      Files: `docs/project-overview.md` (change), `docs/motif.md` (change), `.claude/rules/conventions.md` (change)
      Check: `grep -n "external files folder" docs/project-overview.md docs/motif.md` names the benchmark results only
- [x] 6. `./gradlew spotlessApply`, read what it changed, then `./gradlew check` (AC-46)
      Files: none
      Check: `./gradlew check`
- [x] 7. `emulator-5554`, once, with the debug build of this branch installed over the old one. No uninstall and no clear:
      1. "AI models" shows Gemma 4 E2B with "Download", although the file is still in the old place (T-4).
      2. Move the file with the command of "The commands". Compare the size of the new file with the list, and only then delete the old file.
      3. "AI models", opened again, shows it as Ready (T-5).
      4. `maestro test --device emulator-5554 .maestro/engine-reuse.yaml` passes: the engine loads the file from the private folder (T-6).
      Files: none
      Check: the three results, saved in `evidence/part-8/emulator-5554/`

### PR 8b: `milestone-3/8b-private-model-folder-reports`

- [x] 8. Every automatic check again from scratch on the last commit with code: `./gradlew check --rerun-tasks`, `./gradlew verifyRoborazziDebug`, `./gradlew assembleRelease`, `./gradlew assembleDebug` and the Python tests. Save the outputs at once (AC-46)
      Files: none
      Check: the saved outputs in `evidence/part-8/end-of-part/`
- [x] 9. `Motif_No_Model`, release build: download Qwen3 0.6B (343 MB) in the app. Then show where the file is, and that `adb` can't reach it (T-7, T-8). Then every flow once on the two emulators (T-10). The flows that need a device with no model file run on `Motif_No_Model` after the clear and before the download. `appearance.yaml` runs there too, because it needs the default picks, and the picks of the developer on `emulator-5554` stay as they are
      Files: none
      Check: `evidence/part-8/emulators/`
- [x] 10. The vivo, debug build: move Gemma 4 E2B and Gemma 4 E4B into the private folder, then one run of the test screen with E2B on the GPU (T-9)
      Files: none
      Check: `evidence/part-8/vivo/`, and `python3 scripts/check_runs.py <result file>` exits with 0
- [x] 11. The test of the part: `test-report-part-8.md`, with a result for AC-74 to AC-78 and the changed AC-48
      Files: `docs/features/milestone-3-models-on-phone/test-report-part-8.md` (new)
      Check: the report has a row for each of the six criteria
- [x] 12. The security test of the part: `security-report-part-8.md`. It tries the folder of the release build (T-8), plants a file for the new rule (T-3), runs the probe with a broken file (T-11), and gives the new state of P7-3
      Files: `docs/features/milestone-3-models-on-phone/security-report-part-8.md` (new)
      Check: the report names a state for each of the three parts of P7-3
- [x] 13. `parts.md`, the line of "Still open" in `docs/motif.md` and the known gap in `docs/project-overview.md` say what was built and what stays a note
      Files: `docs/features/milestone-3-models-on-phone/parts.md` (change), `docs/motif.md` (change), `docs/project-overview.md` (change)
      Check: `./gradlew check`

### Changes to the plan

- **Steps 4 and 6.** In the checkout of the developer, `./gradlew check` and `./gradlew spotlessApply` fail on one file that is not in git: `docs/features/milestone-2-app-look/evidence/security/part-6-retry-probe-test.kt`, left by an earlier security test. Spotless and `VisibilityRulesTest` read it, because it ends in `.kt`. So the checks of these steps ran in a clean worktree of the same commit, where they pass. The file was not touched.
- **Step 5.** `grep` still finds "external files folder" in one more line of `docs/motif.md`: the table that compares Motif with the AI Edge Gallery. It is the place of the Gallery, not of Motif.
- **Step 7.** The file is the picked model, so "AI models" shows it as "In use", which only a ready model can be.
- **Step 8.** `./gradlew verifyRoborazziDebug` took the 30 pictures of `:core:designsystem` and `:core:render` from the Gradle cache. These two modules ran once more with `--rerun`, so all 161 pictures were really compared.
- **Step 9.** On `Motif_No_Model` the external files folder of the app does not exist at all after the download, so there is no `models` folder in it. The downloaded model shows as "In use", because it is the only ready one.
- **Steps 9 and 10.** Step 10 ran before step 9, while the checks of step 8 ran on the computer.
- **Step 11.** The tester ran no Gradle and no flow again. It judged from the saved result files and looked at `emulator-5554` and the vivo, read-only.
- **Step 12.** The security test found one thing that the plan did not see: with the fake key of the repository, a debuggable build goes over the release build and `run-as` then writes the private folder. It is a should-fix for the first real release, and the docs of step 13 say so. The probe T-11 ended with an error on the screen and no crash. The new rule misses four spellings, which stay a note.
- **Step 13.** AC-48 and decision 6 in `requirements.md`, line 17 of `docs/motif.md` and one sentence in `security-report.md` changed too, because they still named the old place or Milestone 6.
- **After the tests.** The second round of the test failed the last sentence of AC-75, because of the fake key. The developer accepted the limit and changed AC-75 (decision 35 of `requirements.md`). The rule stays as it is. The probe file of Milestone 2 that made `./gradlew check` fail in the developer's checkout is renamed to `part-6-retry-probe-test.kt.txt`, so the checks of later work run in the checkout again: `./gradlew check` in the checkout at `4c3c124` ended with exit code 0, 877 tests, 0 failed.

### The commands

All of them were tried on 26 December 2026 with a file of 11 bytes on `Motif_No_Model`, and `run-as` answered on both emulators and on the vivo.

A file from the computer, in the debug build. One copy, with no file in between:

```
adb shell run-as dev.taiphuong.motif mkdir -p files/models
adb exec-in run-as dev.taiphuong.motif sh -c 'cat > files/models/<file name>' < models/<file name>
```

A file that is already on the device in the old place. It is copied on the device and not over USB. `run-as` itself can't read the old place ("Permission denied"), so the shell reads and `run-as` writes:

```
adb shell run-as dev.taiphuong.motif mkdir -p files/models
adb shell "cat /storage/emulated/0/Android/data/dev.taiphuong.motif/files/models/<file name> | run-as dev.taiphuong.motif sh -c 'cat > files/models/<file name>'"
adb shell run-as dev.taiphuong.motif ls -l files/models
adb shell rm /storage/emulated/0/Android/data/dev.taiphuong.motif/files/models/<file name>
```

While both copies are there, the device needs the size of the file as free space. Read `adb shell df -h /data` first.

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-74, AC-76 | Unit | Given a `ModelFiles` with a files folder, then the ready file, the partial file, the install and the delete are all inside `models` of that folder. A file with the exact size is ready, and one that is a byte short is not | `ModelFilesTest` (changed) |
| T-2 | AC-74 | Unit | Given the worker and the repository with the changed `ModelFiles`, then every test of the download and of the list passes as before | `ModelDownloadWorkerTest`, `HuggingFaceModelRepositoryTest`, `HuggingFaceModelRepositoryDownloadTest` |
| T-3 | AC-77 | Unit, and a probe of the security tester | Given the production files of today, then only `FileBenchmarkRepository.kt` names the external files folder. Given a planted file that names `getExternalFilesDir`, then the rule fails and names it | `ModelRulesTest`, and `evidence/part-8/security/` |
| T-4 | AC-77 | Emulator run | Given `emulator-5554` with the E2B file in the old place and the new build, when "AI models" opens, then Gemma 4 E2B shows "Download" and is not Ready | Evidence file with the screen as text |
| T-5 | AC-76, AC-48 | Emulator run | Given the file is moved into the private folder with `run-as`, when "AI models" is opened again, then Gemma 4 E2B is Ready with no download | Evidence file with the screen as text and `ls -l` of the folder |
| T-6 | AC-74 | e2e | Given the moved file, when `engine-reuse.yaml` runs, then both runs of the test screen pass | `.maestro/engine-reuse.yaml` |
| T-7 | AC-74 | Emulator run | Given the release build on `Motif_No_Model`, when Qwen3 0.6B is downloaded in the app, then it is Ready, and the external files folder holds no `models` folder | Evidence file with the screen as text and `ls` of the external files folder |
| T-8 | AC-75 | Emulator run | Given the release build with that file, when a computer runs `adb shell run-as dev.taiphuong.motif ls files/models`, `adb shell ls /data/user/0/dev.taiphuong.motif/files/models` and `adb shell touch` on a file there, then Android refuses all three | Evidence file with the three answers |
| T-9 | AC-74, AC-76 | Phone run | Given the vivo with the debug build and Gemma 4 E2B moved into the private folder, when the test screen runs once, then the GPU is used, at least 8 of 10 recipes are valid and each takes less than 15 seconds | Result file, and `check_runs.py` |
| T-10 | AC-46 | Automatic checks and e2e | Given the last commit with code, then all tests pass from scratch, the pictures match, both builds pass, the Python tests pass, and every flow passes once on the emulators | `evidence/part-8/end-of-part/` and `evidence/part-8/emulators/` |
| T-11 | P7-3, part 3. No criterion | Probe of the security tester | Given the debug build on `Motif_No_Model` and a file of 343,490,560 zero bytes with the file name of Qwen3 0.6B in the private folder, when the test screen runs, then the report says what the engine did: an error on the screen, or a crash of the app | `evidence/part-8/security/` |
| T-12 | AC-78 | Reading | Given the end of the part, then the three docs say where the files are, give the commands, and say what is left of the note | `test-report-part-8.md` |

## Decisions to check

1. **`filesDir`, not `noBackupFilesDir`.** Both work. Backup is already off for every file of the app, and `files/models` is the same name as before, one level away.
2. **No code moves old files.** The devices of the developer are moved with `adb` (steps 7 and 10). An old file that is forgotten only takes space.
3. **The debug build still takes a copied file by name and size.** A debuggable build gives its data to whoever has `adb`, so a check there protects nothing. Only the release build is closed.
4. **The benchmark results stay in the external files folder.** They hold the 10 fixed requests and their replies, no text of a user, and only a debuggable build writes them.
5. **The rule for a new checksum** goes into `.claude/rules/conventions.md`. It is a rule for the person who changes the list. No test can check it.
6. **The probe with a broken file (T-11) is part of the plan.** Part 1 planned it and it never ran. It closes no criterion: it only shows whether the native code fails safely. It uses the smallest model, so the file is 343 MB of zeros. Say so if it should stay out.
7. **One run on the vivo.** It shows that a real phone loads a model from the private folder on the GPU. If the phone is not at hand, the part can end without it, and the report says so.
8. **Milestone 6 is not a milestone for hardening.** It is "Gemma generator in the app's flow, Create with requests in the user's own words". This part was first planned as its first work. Since decision 34 it is built now, as the last part of Milestone 3. The reply without a time limit (P5-3) and the log with typed text still wait for Milestone 6.

## Needs approval

- **The move of the E2B file on `emulator-5554`.** This is the emulator that is never cleared. The file is copied on the device, its size is compared, and only then the old copy is deleted. It needs 2.5 GB of free space for a moment. On 26 December 2026 the emulator had 4.5 GB free.
- **The vivo:** one install with a tap on the phone, the move of two files (2.48 GB and 3.49 GB, one after the other), and one run of the test screen. The phone was not picked in the question of 26 December 2026. A little later the developer wrote "the vivo device is attached". The session reads that as the approval of step 10 and said so.
- **Approved on 26 December 2026:** the move on `emulator-5554`, the work on `Motif_No_Model`, the probe T-11, and two stacked pull requests that the session opens and the developer merges.
- **`Motif_No_Model`:** the release build with the fake key, a clear before it, and a download of 343 MB.
- **AC-48 and decision 6 change their place:** "a file in `models/`" becomes "a file in the private models folder, in the debug build".
- No new library, no change of the build, no change of a database.

## Risks

- **The code changes before this is built.** No longer a risk: the part is built right after the plan, and step 1 found the code as the plan describes it.
- **Until it is merged, the gap is open.** A computer with `adb` can place a file with a name and size of the list, also in the release build. The app is not released, and the phone must have USB debugging on and must trust the computer.
- **The copy on the device fails halfway.** The old file is deleted only after the size of the new one is right. A wrong size means: delete the new file and copy again.
- **Too little free space on a device for two copies.** Then the file is copied from the computer with the first command, after the old one is deleted.
- **`run-as` stops working on the vivo** after a system update. Then the model is downloaded in the app, which needs Wi-Fi and 2.48 GB of traffic.
- **A flow or a script names the old folder.** Today none does: only the docs and three Kotlin files do (read on 26 December 2026). Step 1 checks it again.
- **Maestro does not work on the vivo.** The run of step 10 uses `adb` taps, as in part 6.
- **What can't run here today:** nothing. Both emulators are started by the session, and the vivo is attached.
