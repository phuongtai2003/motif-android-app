# Milestone 3, part 8: Model files in the private folder test report

- 26 December 2026. Judged at `0d227e5`. The last commit with code is `c82388f`, and the checks ran on `3694ed9`. Only docs changed after `c82388f`
- Tester: Claude (Opus 5.6), did not build the part
- **How this test worked:**
  - The builder ran the checks, the flows and the device runs. The tester ran none of them again, and ran no Gradle. The tester opened the saved files, counted the tests from the XML files, and read the changed code and its tests.
  - The tester looked at `emulator-5554` and at the vivo, read-only: the files, the hash of the installed app, the engine's cache files and the screen "AI models".
  - `emulator-5556` belonged to the security tester. What this report says about it comes from saved files.
- Devices: `emulator-5554` (`Pixel_10_Pro_XL`, Android 17, debug build), `emulator-5556` (`Motif_No_Model`, Android 17, release build), and the vivo V2352A (`<vivo-serial>`, Android 16, debug build)
- Evidence is in `evidence/part-8/`, which is git-ignored, so the links only open in a local checkout. The tester's own files are in `evidence/part-8/tester/`

## Verdict

**Ready. AC-74 to AC-78 and the changed AC-48 pass.** One test case is still open: T-12 also asks the docs to say what is left of the note, and today two of them still say that the fix is not built. Step 13 of the plan changes that, so it has to land before 8b is merged.

- **Tests:** 877 passed, 0 failed, 0 skipped. All 161 pictures match their baselines.
- **Flows:** all nine passed on their first run.
- **The engine loads the file from the private folder,** on the emulator and on the vivo. The tester found a direct proof: see "Which file the engine loaded".

T-3's planted file and T-11 are in `security-report-part-8.md`.

## Criteria

| AC | Result | The proof | Limits |
|---|---|---|---|
| AC-74 | **PASS** | `ModelFiles` gets `context.filesDir`, and every path of it is inside `models` there. `ModelFilesTest` and `ModelDownloadWorkerTest` cover the partial and the ready file. In the release build Qwen3 0.6B was downloaded in the app in 49 seconds and is "In use", and the app has no external files folder at all ([6-external-folder.txt](evidence/part-8/emulators/no-model/6-external-folder.txt)) | The free space is shown by one line of code only, `StatFs(context.filesDir.path)`. No test covers that line. The `.part` file was not seen on a device |
| AC-75 | **PASS** | On the release build Android refuses `run-as`, `ls` and `touch` ([7-adb-refused.txt](evidence/part-8/emulators/no-model/7-adb-refused.txt)). The builder did not try to read the file. The security tester did, on the same APK, and `cat`, `head`, `cp` and `adb pull` are refused ([access.txt](evidence/part-8/security/t8-access/access.txt)). After AC-19: only the worker gives a file its final name, and `ModelDownloadWorkerTest` deletes a file with another SHA-256 | On one emulator with a `user` image. A phone with root is not covered. The release build was not tried on the vivo |
| AC-76 | **PASS** | On `emulator-5554` the E2B file was copied with `run-as`, and "AI models" shows it as "In use" with no download ([6-moved-file-is-ready.txt](evidence/part-8/emulator-5554/6-moved-file-is-ready.txt)). On the vivo E2B is "In use" and E4B is "Ready". The tester saw both screens | The files were copied from the old place on the device. The command that copies from the computer was tried by the builder with 11 bytes only |
| AC-77 | **PASS** | With the file of the exact size only in the old place, Gemma 4 E2B shows "Not installed" and "Download" ([4-old-place-shows-download.txt](evidence/part-8/emulator-5554/4-old-place-shows-download.txt)). The path of the engine comes from `readyFile`, which only looks in the private folder. The new rule passes, and only `FileBenchmarkRepository.kt` matches its pattern | That the rule fails on a planted file: `security-report-part-8.md` |
| AC-78 | **PASS** | `docs/project-overview.md` names `files/models` and gives the commands. `docs/motif.md` names the place, says that a copy works in the debug build only, and points to the commands. `conventions.md` has the rule for a new checksum | Two lines about the open gap are out of date: see T-12 |
| AC-48, at the new place | **PASS** | A file with the exact size is ready: AC-76. A file one byte short is not ready: `ModelFilesTest`. The code asks for an equal size, so a longer file is not ready either | A wrong size was not tried on a device, and no test has a longer file |

## Test cases

| ID | Result | Shown by |
|---|---|---|
| T-1 | PASS | `ModelFilesTest`, 11 tests, all passed. The removed test covered "no folder", which can't happen any more |
| T-2 | PASS | `ModelDownloadWorkerTest` 21, `HuggingFaceModelRepositoryTest` 11, `HuggingFaceModelRepositoryDownloadTest` 12, all passed |
| T-3 | First half PASS | The rule passes on today's files. It does not pass by accident: the tester ran its pattern over the production files, and it finds exactly the one file that is allowed. The planted file: see `security-report-part-8.md` |
| T-4 | PASS | "Not installed" and "Download", with 2,481,831,936 bytes in the old place and no private folder yet |
| T-5 | PASS | "In use" after the move, 2,481,831,936 bytes in the private folder. "In use" is what a ready model shows when it is also the picked one |
| T-6 | PASS | `engine-reuse.yaml` passed after the move, and again in the full round. The second run said "Model was already loaded" |
| T-7 | PASS | Tapped at 12:41:22, "In use" at 12:42:11. See "The file of the release build" |
| T-8 | PASS | All three commands refused, each with exit code 1. More tries: `security-report-part-8.md` |
| T-9 | PASS | GPU, 10 of 10 valid, slowest 5.2 s. See "The run on the vivo" |
| T-10 | PASS | See "Test runs" |
| T-11 | Not judged here | See `security-report-part-8.md` |
| T-12 | **Open until step 13** | The place and the commands are in the docs. What is left of the note is not right yet. "Still open" in `docs/motif.md` and the known gaps in `docs/project-overview.md` say that the fix is "planned and not built". The first one also says that a copied file is taken "also in the release build", which is no longer true |

## Which file the engine loaded

The flows show that a model was loaded, but not from which place. LiteRT-LM writes its cache files with the time and the size of the model file in their names, so the tester compared them ([devices.txt](evidence/part-8/tester/devices.txt)):

| Device | Time of the file in the private folder | In the name of the cache file | Size in both |
|---|---|---|---|
| `emulator-5554` | 1798262430 (12:20:30, the move) | 1798262430 | 2,481,831,936 |
| vivo | 1798262840 (12:27:20, the move) | 1798262840 | 2,481,831,936 |

The old copy on the emulator had a time of 21 December. So the engine read the new file on both.

## The file of the release build

Nobody outside the app can read the size or the SHA-256 of the downloaded file, which is what AC-75 asks for. Two things in the app stand for it:

- "In use" needs a file with exactly 343,490,560 bytes.
- The worker gives a file its final name only after the SHA-256 matches. This is shown by unit tests, not by this download.

## The run on the vivo

Computed again from the result file: Gemma 4 E2B on the GPU, loaded in 12.5 s, 10 of 10 valid, 0 retries, 2 repairs, slowest 5,170 ms, median 3,788 ms. `check_runs.py` ended with 0.

- **The build is the right one.** No file of the builder says which build was on the phone. The tester read its SHA-256: it is the debug APK of the checks.
- **No app log was saved,** and the log of the phone has no line of Motif for this run any more. The result file and the cache file above are enough for T-9.

## Test runs

| Check, by the builder | Result |
|---|---|
| `./gradlew check --rerun-tasks` on `3694ed9`, in a clean worktree | Passed in 58 s. All 640 tasks ran |
| Unit, screenshot and architecture tests in it, counted by the tester | 877 passed, 0 failed, 0 errors, 0 skipped, in 120 files of 15 modules. They ran at 12:27, after the commit at 12:24 |
| `./gradlew verifyRoborazziDebug` | Passed. 161 pictures, 161 unchanged |
| `./gradlew assembleRelease`, `./gradlew assembleDebug` | Both passed |
| Tests of the Python scripts | 36 passed |

**The 30 pictures from the cache.** In the first run `:core:designsystem` (12) and `:core:render` (18) came from the Gradle cache. In a second run the tests of both modules really ran, and all 30 are unchanged. The other 131 were compared in the first run. So all 161 count.

By module: settings 184, detail 152, data-generation 143, domain-generation 113, render 47, domain-design 47, feed 41, benchmark 35, designsystem 33, architecture 33, data-design 23, app 11, data-settings 8, navigation 5, domain-settings 2.

### Flows

Each ran once and passed. No log of a flow holds a crash. "Skipped" in six of them is only the answer to "Choose your AI model", which was not on the screen.

| Flow | Device and build | Time |
|---|---|---|
| `smoke.yaml` | `emulator-5554`, debug | 19 s |
| `slider.yaml` | `emulator-5554`, debug | 40 s |
| `slider-ends.yaml` | `emulator-5554`, debug | 133 s |
| `blur.yaml` | `emulator-5554`, debug. Both pictures looked at: a sharp edge at 0 dp, a soft one at 24 dp | 32 s |
| `engine-reuse.yaml` | `emulator-5554`, debug | 80 s |
| `model-benchmark.yaml` | `emulator-5554`, debug | 49 s |
| `choose-model.yaml` | `emulator-5556`, release | 19 s |
| `ai-models.yaml` | `emulator-5556`, release | 19 s |
| `appearance.yaml` | `emulator-5556`, release | 37 s |

**`check_runs.py` ends with 1 for the three results of `emulator-5554`.** This is not a failure of the part. The only problem it names is "the backend is CPU, not GPU", because that emulator has no GPU for the engine. All three have 10 of 10 valid, the slowest recipe took 4.9 s, and the text rule passes. The speed rule is met on the vivo.

### The state of the devices

| Device | At the end of this test |
|---|---|
| `emulator-5554` | E2B in the private folder, "In use". The old `models` folder is empty. Debug build of the checks |
| vivo | E2B and E4B in the private folder, "In use" and "Ready". The old `models` folder is empty. Debug build of the checks |

The tester changed nothing on them. Both apps were left on Feed.

## Problems found

None in the app. Four points around it:

- **`./gradlew check` fails in the developer's checkout.** The cause is not this part: the file `docs/features/milestone-2-app-look/evidence/security/part-6-retry-probe-test.kt`, which is not in git, is read by Spotless and by `VisibilityRulesTest`. In a clean worktree everything passes. The file is still there.
- **The text of AC-48 still says "a file in `models/`".** AC-76 gives the new place, but AC-48 itself does not name it.
- **The two outdated lines of T-12.**
- **`Motif_No_Model` was uninstalled and installed again,** not only cleared as the plan says. A clean start is the same, and the evidence shows it openly.

## Not verified

- The free space read on a device, and "not enough space" at the new place.
- The `.part` file in the private folder on a device, and Stop, Continue and Delete there. Unit tests cover them.
- A copy of a whole model file from the computer with the first command of the docs.
- A file with a wrong size in the private folder of a real device.
- A run of the test screen with the downloaded file: the release build has no test screen.
- The release build on the vivo, and a phone with root.
- Gemma 4 E4B from the private folder. It is "Ready" on the vivo, but it was not run.

## Questions for the developer

1. May the file `part-6-retry-probe-test.kt` be deleted or renamed, so that `./gradlew check` passes in your checkout again?
