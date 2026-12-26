# Milestone 3, part 8: Model files in the private folder test report

- 26 December 2026. Judged at `4c3c124`. The last commit with code is `c82388f`, and the checks ran on `3694ed9`. Only docs changed after `c82388f`
- **Round 1** judged `0d227e5`. **Round 2** read the docs of step 13 (`a2bb5ee`) and the finished `security-report-part-8.md`. It changed two results: T-12 passed, and AC-75 failed in its last sentence. **Round 3** judged AC-75 again, after decision 35 changed its text (`4c3c124`). Round 3 read files only
- Tester: Claude (Opus 5.6), did not build the part
- **How this test worked:**
  - The builder ran the checks, the flows and the device runs. The tester ran none of them again, and ran no Gradle. The tester opened the saved files, counted the tests from the XML files, and read the changed code and its tests.
  - The tester looked at `emulator-5554` and at the vivo, read-only: the files, the hash of the installed app, the engine's cache files and the screen "AI models".
  - `emulator-5556` belonged to the security tester. What this report says about it comes from saved files.
- Devices: `emulator-5554` (`Pixel_10_Pro_XL`, Android 17, debug build), `emulator-5556` (`Motif_No_Model`, Android 17, release build), and the vivo V2352A (`<vivo-serial>`, Android 16, debug build)
- Evidence is in `evidence/part-8/`, which is git-ignored, so the links only open in a local checkout. The tester's own files are in `evidence/part-8/tester/`

## Verdict

**Ready. AC-74, AC-76, AC-77, AC-78 and the changed AC-48 pass. AC-75 passes as changed by decision 35, not as it was first written.**

- **The limit that stays:** the private folder is closed only while the signing key is private. The release build of today has the fake key of the public repository, so it does not have that protection. The developer accepted this until the first real release ("Accept, amend AC-75"). See "AC-75 and the signing key".
- **What holds on the release build of today:** Android refused every direct try with `adb` to list, read or write the folder.
- **Tests:** 877 passed, 0 failed, 0 skipped. All 161 pictures match their baselines.
- **Flows:** all nine passed on their first run.
- **The engine loads the file from the private folder,** on the emulator and on the vivo. The tester found a direct proof: see "Which file the engine loaded".

T-3's planted file and T-11 are in `security-report-part-8.md`.

## Criteria

| AC | Result | The proof | Limits |
|---|---|---|---|
| AC-74 | **PASS** | `ModelFiles` gets `context.filesDir`, and every path of it is inside `models` there. `ModelFilesTest` and `ModelDownloadWorkerTest` cover the partial and the ready file. In the release build Qwen3 0.6B was downloaded in the app in 49 seconds and is "In use", and the app has no external files folder at all ([6-external-folder.txt](evidence/part-8/emulators/no-model/6-external-folder.txt)) | The free space is shown by one line of code only, `StatFs(context.filesDir.path)`. No test covers that line. The `.part` file was not seen on a device. "Only the app can write" has the same condition as AC-75 |
| AC-75 | **PASS**, as changed by decision 35. As first written, its last sentence failed in round 2 | On the release build Android refuses `run-as`, `ls` and `touch` ([7-adb-refused.txt](evidence/part-8/emulators/no-model/7-adb-refused.txt)). The builder did not try to read the file. The security tester did, on the same APK, and `cat`, `head`, `cp` and `adb pull` are refused ([access.txt](evidence/part-8/security/t8-access/access.txt)). After AC-19: only the worker gives a file its final name, and `ModelDownloadWorkerTest` deletes a file with another SHA-256. The condition about the key: a build with another key is refused, and a debuggable build with the fake key opens the folder ([probe.txt](evidence/part-8/security/t8-install-over/probe.txt)) | No build with a private key exists, so none was tried. Tried on one emulator with a `user` image. A phone with root is not covered. The release build was not tried on the vivo |
| AC-76 | **PASS** | On `emulator-5554` the E2B file was copied with `run-as`, and "AI models" shows it as "In use" with no download ([6-moved-file-is-ready.txt](evidence/part-8/emulator-5554/6-moved-file-is-ready.txt)). On the vivo E2B is "In use" and E4B is "Ready". The tester saw both screens | The files were copied from the old place on the device. The command that copies from the computer was tried by the builder with 11 bytes only |
| AC-77 | **PASS** | With the file of the exact size only in the old place, Gemma 4 E2B shows "Not installed" and "Download" ([4-old-place-shows-download.txt](evidence/part-8/emulator-5554/4-old-place-shows-download.txt)). The path of the engine comes from `readyFile`, which only looks in the private folder. The new rule passes, and only `FileBenchmarkRepository.kt` matches its pattern | That the rule fails on a planted file: `security-report-part-8.md` |
| AC-78 | **PASS** | `docs/project-overview.md` names `files/models` and gives the commands. `docs/motif.md` names the place, says that a copy works in the debug build only, and points to the commands. `conventions.md` has the rule for a new checksum | Older lines in two other files are out of date: see "Problems found" |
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
| T-12 | PASS | Round 2. The place and the commands were right before. `docs/motif.md` now lists what is left: the fake key, the copied file in the debug build, the checksum and the native code, and the gaps of the rule. `docs/project-overview.md` names the first three. The tester compared these lines with the saved files of the security test, and they match |

## AC-75 and the signing key

From the saved run of the security test on `emulator-5556`, read by the tester ([probe.txt](evidence/part-8/security/t8-install-over/probe.txt)):

| Step | Answer |
|---|---|
| A debuggable build with the fake key, installed over the release build | `Success`, and the data stays |
| `run-as` makes a file of zeros with the name and the size of Qwen3 1.7B | exit 0 |
| The normal release build, installed over it again | `Success` |
| "AI models" in the release build | Qwen3 1.7B is "Ready" |

- **As first written, AC-75 failed.** Its last sentence said without a condition that a model file gets into the folder only through the app. This run showed the opposite.
- **As it is written now, it passes.** Decision 35 added "while the signing key of the build is private", and says what a build with the fake key allows. Both halves have a proof:
  - With the fake key, the folder can be opened: the table above.
  - With another key, Android refused the first step: "signatures do not match newer version". So somebody without the key can't go this way.
- **What this rests on:** the refusal was seen with a debug build over the build with the fake key. A release build with a private key was not tried, because none exists.
- **What has to happen:** sign the first real release with a key that is not in the repository. Until then every build that is given away has this gap.

## Which file the engine loaded

The flows show that a model was loaded, but not from which place. LiteRT-LM writes its cache files with the time and the size of the model file in their names, so the tester compared them ([devices.txt](evidence/part-8/tester/devices.txt)):

| Device | Time of the file in the private folder | In the name of the cache file | Size in both |
|---|---|---|---|
| `emulator-5554` | 1798262430 (12:20:30, the move) | 1798262430 | 2,481,831,936 |
| vivo | 1798262840 (12:27:20, the move) | 1798262840 | 2,481,831,936 |

The old copy on the emulator had a time of 21 December. So the engine read the new file on both.

## The file of the release build

The builder could not read the size or the SHA-256 of the downloaded file, because the release build refuses it. The security test read both later, with the debuggable build over it, before it planted anything:

- 343,490,560 bytes, and the SHA-256 `bf1aba9c...ce83e0`. Both are the values of `models.json`.
- The time of the file is 12:42, the time of the builder's download.

So the file that the release build downloaded is the file of the list.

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

None that is open in the code of the part. Around it:

- **`./gradlew check` failed in the developer's checkout,** because of a file of Milestone 2 that is not in git, `part-6-retry-probe-test.kt`. It is renamed to `part-6-retry-probe-test.kt.txt`, as the developer decided. The tester saw the new name, and no `.kt` file is left in `docs`. The tester did not run `check` after that.
- **The wrong lines in the docs that round 2 named are corrected,** all seven points: `docs/motif.md` line 17, three places in `parts.md`, and three in `requirements.md`.
- **Two older sentences still leave out the condition about the key.** Both files name it in another place, so nobody is misled for long:
  - `docs/project-overview.md`, "A copied file, for development": "Only the debug build takes a file from the computer". The known gaps of the same file say more.
  - `parts.md`, the goal of part 8: "In the release build a file gets there only through the download job", and "This closes the first part of note P7-3". The paragraph above it names the condition.
- **`Motif_No_Model` was uninstalled and installed again,** not only cleared as the plan says. A clean start is the same, and the evidence shows it openly.

## Not verified

- The free space read on a device, and "not enough space" at the new place.
- The `.part` file in the private folder on a device, and Stop, Continue and Delete there. Unit tests cover them.
- A copy of a whole model file from the computer with the first command of the docs.
- A file with a wrong size in the private folder of a real device.
- A run of the test screen with the downloaded file: the release build has no test screen.
- The release build on the vivo, a phone with root, and a release build with a private key.
- Gemma 4 E4B from the private folder. It is "Ready" on the vivo, but it was not run.

## Answers of the developer

All from 26 December 2026, passed on by the coordinating session. Decision 35 of `requirements.md` holds them too.

| Question | Answer |
|---|---|
| AC-75: accept the limit until the first real release, or a private key now? | "Accept, amend AC-75" |
| The gaps of the new rule, from `security-report-part-8.md` | "Leave as note" |
| The probe file of Milestone 2 that made `check` fail | "Rename to .kt.txt". Done |

## Questions for the developer

None.
