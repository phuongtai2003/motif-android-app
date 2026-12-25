# Milestone 3, part 4: The screens test report

- 25 December 2026. Commit `32c8b54`, the top of pull request 4k6 (`milestone-3/4k6-question-buttons`). It holds all 21 pull requests of the part, 4a to 4k6
- **Round 1** judged `d71f732` (4k5) and left AC-30, AC-54 and AC-57 open. **Round 2,** this text, judges them again with a new full run and new device runs. The other results were kept: 4k6 changes only `ModelQuestionsTest.kt` and documents, so the app is the same
- The debug APK and the release APK of 4k6 have the same SHA-256 as those of 4k5. A device run on "4k5" below is a run of the final app
- Tester: Claude (Opus 5.6), did not build the feature
- **How this test worked:** the tester ran no Gradle task, no flow and no device. Every result rests on saved evidence of the builder and the coordinator, which the tester opened and compared with the code
- Devices in the evidence: `emulator-5554` (Android 17, with the E2B file), `emulator-5556` (`Motif_No_Model`, 4 GB, no model file) and the vivo V2352A (Android 16)
- Evidence is in `evidence/part-4/`, which is git-ignored, so the links only open in a local checkout. `end-of-part/` below is a folder in it

## Verdict

**Ready, at `32c8b54`. All 27 criteria pass.** AC-49 passes by the developer's decision, with two known limits.

- **Tests at `32c8b54`:** 809 passed, 0 failed, 0 skipped. All 157 pictures match their baselines.
- **Flows on the final app:** with a model, all seven flows that can run there passed. Without a model, `choose-model.yaml` (debug) and `smoke.yaml` (release) passed.
- **One real download on the final app** started, went on behind Feed, stopped and was deleted. No whole file was loaded with the code of 4k4 or later.

Three things to know before the merge:

- **`appearance.yaml` needs the default picks at its start.** On a device with other picks it fails, as it did twice on 4k2.
- **The other flows without a model ran on older builds,** 4i and 4k2.
- **The byte limit of AC-58 counts the bytes that the app reads.** A hostile server can send more over the line. See AC-58 and note 6 of the security report.

## Criteria

The list is the one of `plan-part-4.md` and `parts.md`, AC-58 included. Test names are from the full run at `32c8b54`.

### The three criteria that were open in round 1

| AC | Result | The proof | Limits |
|---|---|---|---|
| AC-30 | **PASS** | `ModelQuestionsTest`, four new tests: each question has exactly its two buttons, with the role button, their names and room for a finger. The other controls: `SettingsScreenTest`, `AiModelsAccessibilityTest`, `ModelCardStatesTest` | See "What the touch tests prove" |
| AC-54 | **PASS** | [open-points.md](evidence/part-4/end-of-part/open-points.md), 4k5, after `pm clear`: Download on "Choose a model", "Download anyway", "Downloading" with "Open Motif", a tap, Feed. With Feed open the file grew from 52,897,334 to 92,585,696 bytes in 3 s. After Stop at 179,113,958 bytes, Delete and a restart, Feed was first with no model, so the answer was stored. The tester looked at pictures `open-01` to `open-05` | "Waits for Wi-Fi" by tests: a started job waits first and gives `Started`, and `Started` stores the answer (`HuggingFaceModelRepositoryDownloadTest`, `DownloadModelTest`). Cancel: [memory-fix.md](evidence/part-4/end-of-part/memory-fix.md). Too little space: `DownloadModelTest` |
| AC-57 | **PASS** | With a model, 4k5: [appearance.yaml](evidence/part-4/end-of-part/open-emulator-5554-appearance.txt) passed on its first run after the picks were set to the defaults. `slider`, `slider-ends`, `blur`, `ai-models`, `smoke` and `model-benchmark` passed too. Without a model: [choose-model.yaml](evidence/part-4/end-of-part/open-emulator-5556-choose-model.txt) on 4k5, `smoke` on 4k5 (release), and `slider`, `slider-ends`, `blur`, `appearance` and `ai-models` on 4i | The criterion does not ask for one build, so the runs on 4i count. `model-benchmark.yaml` needs a model and does not answer the screen. The plan names six other flows (T-63), and it is not one of them |

**What the touch tests prove.** `assertControlsHaveRoomForAFinger()` reads the touch area of each control, not its drawn size. Compose makes the touch area of a small control at least 48 dp wide and high (this is how Compose works, not a result of this test). So:

- The tests prove what AC-30 and AC-56 ask for: 48 x 48 dp "to the touch", with no other control in that area.
- They do not prove that a control is drawn 48 dp large. A small button with free space around it passes, and a finger still has 48 dp there.
- When the builder made the buttons 20 x 20 dp, both touch tests failed. When the builder replaced them with clickable text, the role tests and the touch tests failed. The saved logs show this. They do not hold the text of the errors.

### The other criteria: PASS

| AC | The proof | Numbers and limits |
|---|---|---|
| AC-10 | `HuggingFaceModelRepositoryDownloadTest`: too little space gives the missing bytes and no job. `ModelCardStatesTest`: "Not enough space. Free up 1.3 GB." | Tests only |
| AC-11 | [memory-fix.md](evidence/part-4/end-of-part/memory-fix.md), 4k3: "Gemma 4 E2B asks for 8 GB of memory. This phone has 4 GB." | Cancel loaded 0 bytes. "Download anyway" started the download in the release build of 4k2 |
| AC-12 | [ac-50.md](evidence/part-4/ac-50.md), 4e: "Downloading · 0.3 of 2.5 GB" with a bar. `DownloadJobsTest`: a second start keeps the one job | |
| AC-13 | [wifi-cuts.md](evidence/part-4/wifi-cuts.md), 4e: six Wi-Fi cuts with mobile data on. The card said "Waiting for Wi-Fi", the size stood still, and each download went on by itself | 1,979 size readings, never smaller than the one before. Waits after Wi-Fi came back: 6, 12, 96, 217, 457 and about 937 s. That is why 4e3 made the wait short |
| AC-15 | [short-download.md](evidence/part-4/short-download.md), 4e: "Don't allow", then "Downloading · 10 MB" and "35 MB" | 0 bytes before the tap, 0 notifications. Stop at 50,106,713 bytes |
| AC-20 | `ModelDownloadWorkerTest`: a wrong SHA-256 deletes the file. `ModelCardStatesTest`: the sentence, Retry, no bar | Tests only |
| AC-21 | `ModelDownloadWorkerTest`: a reply 403 keeps the saved bytes. `ModelCardStatesTest`: the sentence, the bar, Retry | Tests only |
| AC-22 | `AiModelsViewModelTest` and `ModelCardStatesTest`: Download, Continue and Retry are off while another model is busy | Also seen on the emulator (4k2): Download of E4B is off while E2B loads |
| AC-23 | [ac-50.md](evidence/part-4/ac-50.md), 4e: Stop gives "Paused · 1.3 of 2.5 GB" | 1,319,744,577 bytes stayed. Continue by a test, `a paused download can be continued`. The security test found one hostile reply that Stop does not end at once (its note 6). The real server does not send it |
| AC-24 | [delete.md](evidence/part-4/delete.md), 4f: Cancel kept 1,322,887,336 bytes, Delete left an empty folder. `DeleteModelTest`: the engine is closed first | Delete of a ready model and of a loaded engine: tests only |
| AC-25 | [ac-50.md](evidence/part-4/ac-50.md), 4e: opened again after a force stop, the card showed the running download | |
| AC-26 | `appearance.yaml` and `ai-models.yaml` on `emulator-5556` ([step-35/](evidence/part-4/step-35/flow-ai-models.txt)) | |
| AC-27 | `ModelCardTest` and the six pictures of the card states. The picked card has a check mark and "In use", not only a color | "Slow on this phone" is shown with test data only. No model of the list carries it |
| AC-28 | `ModelCardStatesScreenshotTest`, 6 pictures, looked at by the tester. All 12 states are there in light and in dark | |
| AC-29 | `AiModelsSizesScreenshotTest` (16 pictures) and `SettingsScreenScreenshotTest` (4), looked at by the tester. No text is cut | In landscape and at 200% the list is longer than the window and scrolls, so a card meets the edge |
| AC-31 | Read in the code and compared with `design.md` by the tester | No fixed color and no fixed text in the two screens. Three differences from the names in `design.md` are in the plan (4k, step 41) |
| AC-49 | **By the developer's decision** (answer 15 of the plan, "Met, keep as built"). See "The vivo runs" | |
| AC-50 | [ac-50.md](evidence/part-4/ac-50.md), 4e, and [delete.md](evidence/part-4/delete.md), 4f | 304,141,716 bytes just before the force stop, 304,485,780 after it and 8 s later, 336,591,159 nine seconds after the app was opened again |
| AC-51 | `choose-model.yaml` on 4k2: the screen shows, and shows again after a restart. `MainViewModelTest`: there is no start screen until the answer is read | That Feed never shows for a moment is from the test and the code, not from a video |
| AC-52 | [first-screen.md](evidence/part-4/step-35/first-screen.md), 4i: 0 bytes after 30 s on the screen. `ChooseModelScreenTest`: a card for every model, none in use | "AI models" and this screen draw the same list |
| AC-53 | `choose-model.yaml` on 4k2: "Not now" opens Feed, and Feed is first after a restart | Back from Feed: `NavigatorTest` only |
| AC-55 | [point-1.md](evidence/part-4/end-of-part/point-1.md), 4k2, and [final-build.md](evidence/part-4/end-of-part/final-build.md), 4k5: Feed is the first screen on `emulator-5554` | On 4k2 the settings file had 31 bytes, which is the pick alone. So no stored answer hid the screen |
| AC-56 | 6 pictures of "Choose a model", looked at by the tester. `ChooseModelScreenTest`: touch size, heading, and the name and role of the button | The bar at the bottom stays in view in all six. The list scrolls under it. |
| AC-58 | `ModelDownloadWorkerTest`, four tests, and `RunHistoryStoreTest`, 4k4 | A server that cuts one byte later each time is stopped in the eighth run. Stopped runs end before one more request. A good download that is cut four times loads each byte once. A new job starts at 0. Tests only. **How the criterion is read:** "receives" means the bytes that the app reads from the reply. The probes of the security test sent extra data that Android drops before the app sees it, and it is not counted |

**AC-46** applies to every pull request. At `32c8b54`, `check` passes, `settings.gradle.kts` is the same as on `main`, and the ABI dump of `:feature:settings:api` gained only the three nav keys. The checks at the end of 4a to 4k4 were not looked at again.

**AC-14** had an open half in part 3: the download goes on when the user leaves the app or the screen turns off. Run 3 on the vivo shows the screen half.

### The vivo runs (AC-49)

All three used the debug build of 4e3. The SHA-256 of each file was right, and each download needed one run of the worker.

| Run | Model | Time | Screen | Did Android stop the job? |
|---|---|---|---|---|
| 1 | E2B | 207 s | On during the whole download | No |
| 2 | E2B | 258 s | Off after 14 s. The developer turned it on 34 s before the end | Once, `device_idle`. The entry started again about 52 s later |
| 3 | **E4B** | 313 s, 137 s of it in deep idle | Off 16 s after the tap, until after the end | Once, `device_idle`. The worker went on in its foreground service |

- The criterion names E2B. The run that finished with the screen off and untouched used E4B, 3,486,040,064 bytes. The developer chose this model for run 3.
- The longest gaps between two progress lines in the log of run 3 were 1.43 s during the download, 1.71 s between the first two and 7.0 s at its end, when the file was checked.
- **Known limits that the developer accepted:** the 52 s of run 2 are not explained, and a Wi-Fi cut in deep idle was not tested.

## Test runs

### On the computer, at `32c8b54`

| Check | Result |
|---|---|
| `./gradlew check` | Passed in 54 s. All 635 tasks ran, none came from the cache. It includes lint, `spotlessCheck` and `checkKotlinAbi` |
| Unit, screenshot and architecture tests | 809 passed, 0 failed, 0 skipped, in 115 files of 15 modules |
| `./gradlew verifyRoborazziDebug` | Passed. 157 pictures compared, 157 unchanged |
| `./gradlew assembleDebug` and `assembleRelease` | Passed. Both APKs are the same files as at 4k5 |
| Tests of the Python scripts | 36 passed, at 4k3. No script changed after 4i |

The result files hold up. They were written from 19:55:38 to 19:56:25, after the last commit at 19:55:30, and no probe class of the security tester is in them. They are the copy in `end-of-part/test-results-4k6/`. The files in the `build/` folders were not counted.

By module: settings 175, detail 152, data-generation 131, domain-generation 79, render 47, domain-design 47, feed 41, designsystem 33, benchmark 33, architecture 25, data-design 23, app 8, data-settings 8, navigation 5, domain-settings 2.

### On devices, by build

| Build | Device | What ran | Result |
|---|---|---|---|
| 4e | `emulator-5556` | Permission, force stop at 304 MB, six Wi-Fi cuts, Stop | Passed. The app used 1.36 GB |
| 4e3 | `emulator-5556` | Three Wi-Fi cuts with the short wait | First byte 5.1, 4.8 and 4.7 s after Wi-Fi was on. The planned wait was already over each time, so the wait itself was not seen |
| 4e3 | vivo | Three downloads | See above |
| 4f | `emulator-5556` | Delete with Cancel and with confirm | Passed |
| 4i | `emulator-5556` | First screen, `choose-model` and six other flows, `frame_times.py feed` with the release build | Passed. 111 frames, 99.1% within 32 ms |
| 4k2 | `emulator-5554` | Seven flows | Six passed, `appearance.yaml` failed twice |
| 4k2 | `emulator-5556` | `choose-model` and `appearance` (debug), `smoke` and one download (release) | Passed. The download grew from 2,009,697 to 23,026,517 bytes, then Stop and Delete |
| 4k3 | `emulator-5556` | The memory question | Passed: 4 GB, no longer 7 |
| 4k5 | `emulator-5554` | `smoke` and `model-benchmark` (debug) | Passed. 10 of 10 replies valid, 0 retries, slowest 4,827 ms, median 3,283 ms, on the CPU |
| 4k5 | `emulator-5554` | `appearance`, `slider`, `slider-ends`, `blur`, `ai-models` (debug) | Passed, each on its first run: 46, 40, 134, 32 and 19 s. The picks were set to the defaults before and put back after |
| 4k5 | `emulator-5556` | `smoke` (release) | Passed, and it answered "Choose a model" |
| 4k5 | `emulator-5556` | `choose-model` and the download of AC-54 (debug) | Passed. The app received 185.7 MB. No crash |

- In the release run of 4k2, the first try loaded nothing, because the notification question of Android was still open. This is not a fault.
- 179,113,958 bytes read "0.2 GB" on the card and in the delete question. That is right: from 0.1 GB on, the app writes GB with one decimal place, as the plan says.

## Problems found

No fault of the app is open.

1. **`appearance.yaml` depends on what is stored on the device.** Steps: pick Dark and Blueberry, then run the flow. Expected: the flow passes. Actual: it stops at its first check, as it did [twice on 4k2](evidence/part-4/end-of-part/flow-appearance-retry.txt). Cause: the flow needs the default picks at its start, and its header says so. With the defaults it passed. This is a weak point of the flow, not of the app. If wanted, the flow can set the defaults first.

### Where the documents say something else

Nothing is left. The points of round 1 were corrected in `32c8b54`. The four small points of round 2 (the flows that ran without a model, the evidence paths of T-61, T-64 and T-74, and the sentence about the new tests of 4k6) were corrected in the commit that adds this report.

### What the security report touches

`security-report-part-4.md` covers `32c8b54` and says Ready. Four notes are open, and none is a must-fix or a should-fix.

- **Note 6 touches AC-58 and AC-23.** Extra data in a reply is not counted, and an endless reply before the real one does not end at Stop. In one probe the worker came back 5.3 s after the stop, when the server had finished. Only someone who controls the server can do this.
- **Its problem 1,** the endless download, is closed by AC-58.
- **Its note 3,** the short names of the saved screens after R8, is about the restored back stack, which nobody has tested.
- **Its note 7:** another app can hand data to the start screen. No criterion is about it.
- Its note 4 is about a rule for the code and touches no criterion.

## Not covered

Nobody has checked these. None is a criterion of its own.

**Download**
- A whole file, or a Wi-Fi cut, with the code of 4k4 or later. The runs on 4k5 loaded 179 MB with no cut. By hand: start a download on `emulator-5556`, cut Wi-Fi once, and see the size go on.
- AC-58 on a device. A run that has started may finish, so a job can load almost 4 times its file. A process that Android kills does not save its count.
- "Open Motif" while the download waits for Wi-Fi. Tests cover the parts of it.
- A first download that is started with no Wi-Fi at all. Only cuts and a unit test cover it.
- "No space", "No access" and "Check failed" on a device.
- After Delete, the run history on the phone still holds the old "most bytes". A new job starts again from the bytes that are there, by a unit test.

**Screens**
- TalkBack. Tests read what a screen reader gets, but nobody listened.
- The back stack after Android closed the app and gave its state back.
- The bar at the bottom of "Choose a model" in themes other than the default one.
- "Choose a model" in dark mode at sizes other than 412 dp. The criterion does not ask for it.

**Phones and builds**
- A phone with 8 or 12 GB that shows no memory question. Only unit tests cover it. A phone whose system keeps more than 1 GB for itself would read one GB too low.
- `slider`, `slider-ends`, `blur`, `appearance` and `ai-models` without a model on the final build.
- The engine in the release build. `model-benchmark` ran in the debug build only.
- `docs/project-overview.md` is left for part 6.
