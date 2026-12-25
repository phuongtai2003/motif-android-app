# Milestone 3, part 4: The screens test report

- 25 December 2026. Commit `4c70dc1`, the top of pull request 4k8 (`milestone-3/4k8-start-without-extras`). It holds all 23 pull requests of the part, 4a to 4k8
- **Round 1** judged `d71f732` (4k5) and left AC-30, AC-54 and AC-57 open. **Round 2** judged `32c8b54` (4k6) and closed them. **Round 3,** this text, adds AC-59 (4k7) and AC-60 (4k8), with a new full run and new device runs on the build of 4k8
- After 4k5, production code changed in two files only: `ModelTransfer.kt` (4k7) and `MainActivity.kt` (4k8). A result from an older build below was kept when those two files do not touch it
- Tester: Claude (Opus 5.6), did not build the feature
- **How this test worked:** the tester ran no Gradle task, no flow and no device. Every result rests on saved evidence of the builder and the coordinator, which the tester opened and compared with the code
- Devices in the evidence: `emulator-5554` (Android 17, with the E2B file), `emulator-5556` (`Motif_No_Model`, 4 GB, no model file) and the vivo V2352A (Android 16)
- Evidence is in `evidence/part-4/`, which is git-ignored, so the links only open in a local checkout. `end-of-part/` below is a folder in it

## Verdict

**Ready, at `4c70dc1`. All 29 criteria pass.** AC-49 passes by the developer's decision, with two known limits.

- **Tests at `4c70dc1`:** 816 passed, 0 failed, 0 skipped. All 157 pictures match their baselines.
- **Flows on the build of 4k8:** with a model, all seven that can run there passed. Without a model, all seven passed in the debug build, and `smoke.yaml` also in the release build.
- **One real download in the release build of 4k8** passed Stop, Continue, a Wi-Fi cut, Stop and Delete.

Three things to know before the merge:

- **No whole file was loaded with the code of 4k4 or later.** The longest download since then stopped at 179 MB.
- **The limits of AC-59 are shown on the computer only,** with the HTTP code of Android. No hostile server was used with a device.
- **`appearance.yaml` needs the default picks at its start.** On a device with other picks it fails, as it did twice on 4k2.

## Criteria

The list is the one of `plan-part-4.md` and `parts.md`, AC-60 included. Test names are from the full run at `4c70dc1`.

### The two new criteria

| AC | Result | The proof | Limits |
|---|---|---|---|
| AC-59 | **PASS** | `ModelTransferTest` and `ModelTransferOnAndroidTest`, and the probes of the security test for the 30 seconds and the count. See the next table | Two limits in the wording, below the table |
| AC-60 | **PASS** | `MainActivityTest`: the real `MainActivity` with Hilt gets a Java-serialized object as an extra, and the object is never read. The same test failed on the old code | The security test also started it with a class that does not exist, with a new intent and from a saved state: it started each time, and nothing was read ([probe-7-activity.txt](evidence/part-4/security/probe-7-activity.txt)). Not sent on a device |

**AC-59, part by part:**

| Part | The project's tests | The device run (release build, real server) | Only the probes ([probe-7-android.txt](evidence/part-4/security/probe-7-android.txt)) |
|---|---|---|---|
| A reply with `Transfer-Encoding` is a server error, and no byte is saved | Yes, for a new and for a resumed download, with the right length | Only that the real server is not refused | The same with Android's HTTP code, and other spellings of the header |
| Stop ends the connection at once, and the saved bytes stay | Yes, for a reply that never starts and for one that stands still. The tests allow 5 seconds. They took 0.1 and 0.04 s | Stop while bytes were coming in, which also worked before. See AC-23 | 1 to 6 ms after the stop |
| A reply that does not start within 30 seconds ends | Yes, with a limit of 200 ms | No | The real limit: the run ended after 30,021 ms. Slow redirects share one limit |
| That run counts as a run without progress | The run ends as `Interrupted`, and the worker counts such runs (`ModelDownloadWorkerTest`) | No | The count went to 1, and the job failed after 10 such runs |

The tests of the first three parts failed on the old code (logs of the builder).

**Is the sentence met as written?** Yes for every reply that brings the file. Two cases are narrower than the words. Both come from reading the code, and neither is a fault:

- A reply 401 or 403 with this header ends as "No access", not as a server error. AC-21 asks for that, and no byte is saved.
- A stop, or the end of the 30 seconds, during the DNS lookup waits until the lookup ends. There is no connection to end yet.

### The three criteria that were open in round 1

| AC | Result | The proof | Limits |
|---|---|---|---|
| AC-30 | **PASS** | `ModelQuestionsTest`, four new tests: each question has exactly its two buttons, with the role button, their names and room for a finger. The other controls: `SettingsScreenTest`, `AiModelsAccessibilityTest`, `ModelCardStatesTest` | See "What the touch tests prove" |
| AC-54 | **PASS** | [open-points.md](evidence/part-4/end-of-part/open-points.md), 4k5, after `pm clear`: Download on "Choose a model", "Download anyway", "Downloading" with "Open Motif", a tap, Feed. With Feed open the file grew from 52,897,334 to 92,585,696 bytes in 3 s. After Stop at 179,113,958 bytes, Delete and a restart, Feed was first with no model, so the answer was stored. The tester looked at pictures `open-01` to `open-05` | "Waits for Wi-Fi" by tests: a started job waits first and gives `Started`, and `Started` stores the answer (`HuggingFaceModelRepositoryDownloadTest`, `DownloadModelTest`). Cancel: [memory-fix.md](evidence/part-4/end-of-part/memory-fix.md). Too little space: `DownloadModelTest` |
| AC-57 | **PASS** | All on the build of 4k8 ([build-4k8.md](evidence/part-4/end-of-part/build-4k8.md)). With a model: `smoke`, `slider`, `slider-ends`, `blur`, `appearance`, `ai-models` and `model-benchmark`. Without a model, after the data was cleared: `choose-model`, then `smoke`, `slider`, `slider-ends`, `blur`, `appearance` and `ai-models`. In the release build `smoke` met "Choose a model" and answered it | `appearance` ran with the default picks, set by taps before. `model-benchmark.yaml` needs a model and does not answer the screen. It is not one of the six flows that the plan names (T-63). The output file of `smoke` without a model holds the later release run. The debug run is in `build-4k8.md` only (exit 0, 19 s) |

**What the touch tests prove.** `assertControlsHaveRoomForAFinger()` reads the touch area of each control, not its drawn size. Compose makes the touch area of a small control at least 48 dp wide and high (this is how Compose works, not a result of this test). So:

- The tests prove what AC-30 and AC-56 ask for: 48 x 48 dp "to the touch", with no other control in that area.
- They do not prove that a control is drawn 48 dp large. A small button with free space around it passes, and a finger still has 48 dp there.
- When the builder made the buttons 20 x 20 dp, both touch tests failed. When the builder replaced them with clickable text, the role tests and the touch tests failed. The saved logs show this. They do not hold the text of the errors.

### The other criteria: PASS

| AC | The proof | Numbers and limits |
|---|---|---|
| AC-10 | `HuggingFaceModelRepositoryDownloadTest`: too little space gives the missing bytes and no job. `ModelCardStatesTest`: "Not enough space. Free up 1.3 GB." | Tests only |
| AC-11 | [memory-fix.md](evidence/part-4/end-of-part/memory-fix.md), 4k3: "Gemma 4 E2B asks for 8 GB of memory. This phone has 4 GB." | Cancel loaded 0 bytes. "Download anyway" started the download in the release build of 4k2 |
| AC-12 | [ac-50.md](evidence/part-4/ac-50.md), 4e: "Downloading · 0.3 of 2.5 GB" with a bar. `DownloadJobsTest`: a second start keeps the one job | The download also started and ran in the release build of 4k8 |
| AC-13 | [wifi-cuts.md](evidence/part-4/wifi-cuts.md), 4e: six Wi-Fi cuts with mobile data on. The card said "Waiting for Wi-Fi", the size stood still, and each download went on by itself | 1,979 size readings, never smaller than the one before. Waits after Wi-Fi came back: 6, 12, 96, 217, 457 and about 937 s. That is why 4e3 made the wait short. **On the final code** (release build of 4k8): one cut of 7.4 s with 5G on, "Waiting for Wi-Fi · 96 MB of 2.5 GB", the size stood still at 96,630,791, and the first new byte came 5.5 s after Wi-Fi was turned on. 507 size readings, no drop |
| AC-15 | [short-download.md](evidence/part-4/short-download.md), 4e: "Don't allow", then "Downloading · 10 MB" and "35 MB" | 0 bytes before the tap, 0 notifications. Stop at 50,106,713 bytes |
| AC-20 | `ModelDownloadWorkerTest`: a wrong SHA-256 deletes the file. `ModelCardStatesTest`: the sentence, Retry, no bar | Tests only |
| AC-21 | `ModelDownloadWorkerTest`: a reply 403 keeps the saved bytes. `ModelCardStatesTest`: the sentence, the bar, Retry | Tests only |
| AC-22 | `AiModelsViewModelTest` and `ModelCardStatesTest`: Download, Continue and Retry are off while another model is busy | Also seen on the emulator (4k2): Download of E4B is off while E2B loads |
| AC-23 | [build-4k8.md](evidence/part-4/end-of-part/build-4k8.md), release build: the work was cancelled 31 ms after the tap on Stop. The first reading, 39 ms after the tap, was 68,996,951 bytes. The size and the received bytes of the app then stood still. The card said "Paused · 68 MB of 2.5 GB" with Continue and Delete | Continue went on from the saved size about 1.0 s after the tap. Stop in the notification: [ac-50.md](evidence/part-4/ac-50.md), 4e |
| AC-24 | [delete.md](evidence/part-4/delete.md), 4f: Cancel kept 1,322,887,336 bytes, Delete left an empty folder. The same in the release build of 4k8. `DeleteModelTest`: the engine is closed first | Delete of a ready model and of a loaded engine: tests only |
| AC-25 | [ac-50.md](evidence/part-4/ac-50.md), 4e: opened again after a force stop, the card showed the running download | |
| AC-26 | `appearance.yaml` and `ai-models.yaml` on both emulators, 4k8 ([one of them](evidence/part-4/end-of-part/4k8-emulator-5556-ai-models.txt)) | |
| AC-27 | `ModelCardTest` and the six pictures of the card states. The picked card has a check mark and "In use", not only a color | "Slow on this phone" is shown with test data only. No model of the list carries it |
| AC-28 | `ModelCardStatesScreenshotTest`, 6 pictures, looked at by the tester. All 12 states are there in light and in dark | |
| AC-29 | `AiModelsSizesScreenshotTest` (16 pictures) and `SettingsScreenScreenshotTest` (4), looked at by the tester. No text is cut | In landscape and at 200% the list is longer than the window and scrolls, so a card meets the edge |
| AC-31 | Read in the code and compared with `design.md` by the tester | No fixed color and no fixed text in the two screens. Three differences from the names in `design.md` are in the plan (4k, step 41) |
| AC-49 | **By the developer's decision** (answer 15 of the plan, "Met, keep as built"). See "The vivo runs" | |
| AC-50 | [ac-50.md](evidence/part-4/ac-50.md), 4e, and [delete.md](evidence/part-4/delete.md), 4f | 304,141,716 bytes just before the force stop, 304,485,780 after it and 8 s later, 336,591,159 nine seconds after the app was opened again |
| AC-51 | [choose-model.yaml](evidence/part-4/end-of-part/4k8-emulator-5556-choose-model.txt) on 4k8: the screen shows, and shows again after a restart. `MainViewModelTest`: there is no start screen until the answer is read | That Feed never shows for a moment is from the test and the code, not from a video |
| AC-52 | [first-screen.md](evidence/part-4/step-35/first-screen.md), 4i: 0 bytes after 30 s on the screen. `ChooseModelScreenTest`: a card for every model, none in use | "AI models" and this screen draw the same list |
| AC-53 | `choose-model.yaml` on 4k8: "Not now" opens Feed, and Feed is first after a restart | Back from Feed: `NavigatorTest` only |
| AC-55 | [point-1.md](evidence/part-4/end-of-part/point-1.md), 4k2, and [build-4k8.md](evidence/part-4/end-of-part/build-4k8.md), 4k8: Feed is the first screen on `emulator-5554` | On 4k2 the settings file had 31 bytes, which is the pick alone. So no stored answer hid the screen |
| AC-56 | 6 pictures of "Choose a model", looked at by the tester. `ChooseModelScreenTest`: touch size, heading, and the name and role of the button | The bar at the bottom stays in view in all six. The list scrolls under it |
| AC-58 | `ModelDownloadWorkerTest`, four tests, and `RunHistoryStoreTest`, 4k4 | A server that cuts one byte later each time is stopped in the eighth run. Stopped runs end before one more request. A good download that is cut four times loads each byte once. A new job starts at 0. Tests only. **How the criterion is read:** "receives" means the bytes that the app reads from the reply. Decision 17 says so too. 4k7 closed the hidden text in chunks. Notes 6a and 6b of the security report are what a hostile server can still send without being counted |

**AC-46** applies to every pull request. At `4c70dc1`, `check` passes, `settings.gradle.kts` is the same as on `main`, and the ABI dump of `:feature:settings:api` gained only the three nav keys. The checks at the end of 4a to 4k4 and of 4k7 were not looked at again.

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

### On the computer, at `4c70dc1`

| Check | Result |
|---|---|
| `./gradlew check` | Passed in 58 s. All 640 tasks ran, none came from the cache. It includes lint, `spotlessCheck` and `checkKotlinAbi` |
| Unit, screenshot and architecture tests | 816 passed, 0 failed, 0 skipped, in 117 files of 15 modules |
| `./gradlew verifyRoborazziDebug` | Passed. 157 pictures compared, 157 unchanged |
| `./gradlew assembleDebug` and `assembleRelease` | Passed. The debug APK is the one that ran on the emulators, by SHA-256 |
| Tests of the Python scripts | 36 passed, at 4k3. No script changed after 4i |

The result files hold up. They were written from 20:20:56 to 20:21:46, after the last commit at 20:20:48, and no probe class of the security tester is in them. They are the copy in `end-of-part/test-results-4k8/`. The files in the `build/` folders were not counted. The seven new tests are six for the download and one for `MainActivity`.

By module: settings 175, detail 152, data-generation 137, domain-generation 79, render 47, domain-design 47, feed 41, designsystem 33, benchmark 33, architecture 25, data-design 23, app 9, data-settings 8, navigation 5, domain-settings 2.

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
| **4k8** | `emulator-5554` | Seven flows (debug) | Passed. `model-benchmark`: 10 of 10 replies valid, 0 retries, slowest 6,312 ms, median 3,330 ms, on the CPU. The model file and the picks were the same after the run |
| **4k8** | `emulator-5556` | Seven flows (debug), no model | Passed. The app moved 0 bytes |
| **4k8** | `emulator-5556` | `smoke` and one download (release) | Passed. Stop, Continue, a Wi-Fi cut, Stop at 114,603,105 bytes, Delete, empty folder. The app received 118.0 MB. No crash |

- In the release run of 4k2, the first try loaded nothing, because the notification question of Android was still open. This is not a fault.
- 179,113,958 bytes read "0.2 GB" on the card and in the delete question. That is right: from 0.1 GB on, the app writes GB with one decimal place, as the plan says.

## Problems found

No fault of the app is open.

1. **`appearance.yaml` depends on what is stored on the device.** Steps: pick Dark and Blueberry, then run the flow. Expected: the flow passes. Actual: it stops at its first check, as it did [twice on 4k2](evidence/part-4/end-of-part/flow-appearance-retry.txt). Cause: the flow needs the default picks at its start, and its header says so. With the defaults it passed. This is a weak point of the flow, not of the app. If wanted, the flow can set the defaults first.

### Where the documents say something else

Nothing is left. The points of rounds 1 and 2 were corrected before. The two places of round 3 (the release download in the security report, and AC-59 next to AC-21) were corrected in the commit that holds this round of the report.

### What the security report touches

`security-report-part-4.md` covers `4c70dc1` and says Ready. Three notes are open, and none is a must-fix or a should-fix.

- **Its problem 7** is fixed and became AC-60.
- **Note 6 is partly fixed** and became AC-59. What is left: replies that are thrown away and then one new byte (6a), traffic hidden in the encryption (6b), and a very slow body (6c). The first two touch how AC-58 is read. Each needs control of the server, and Stop ends all of them.
- **Note 3,** the short names of the saved screens after R8, is about the restored back stack, which nobody has tested.
- **Note 4** is about a rule for the code and touches no criterion.

## Not covered

Nobody has checked these. None is a criterion of its own.

**Download**
- A whole file with the code of 4k4 or later, and with it the check of the hash at the end. The vivo loaded whole files with 4e3. By hand: let one download finish on a phone with enough space and see "In use" or "Ready".
- The limits of AC-59 on a device: the refused header, the 30 seconds, and Stop while the server says nothing.
- A stop, or the 30 seconds, while the phone still looks up the address or opens the connection. No test and no probe has this case.
- AC-58 on a device. A run that has started may finish, so a job can load almost 4 times its file. A process that Android kills does not save its count.
- An extra from another app, sent to `MainActivity` on a device.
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
- The engine in the release build. `model-benchmark` ran in the debug build only.
- `docs/project-overview.md` is left for part 6.
