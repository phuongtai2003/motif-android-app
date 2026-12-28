# Milestone 5, part 8: the final test of the milestone, test report

- 29 December 2026. Code: `a9837208`, the same as `main`. The docs are as of `01a2251a`, which changes documents only
- Tester: Claude, did not plan or build the part
- Devices: an iPhone 18 Pro and an iPad Pro 13-inch (M5) simulator made for this test (iOS 27.3), the emulator `Motif_No_Model` on port 5556 and, for two flows, `emulator-5554`. No phone
- Evidence is in `evidence/part-8/`, which is git-ignored. File names below are in that folder. The tester's own outputs are in `final/`
- **"Ran"** means the tester ran it. **"Read"** means the tester read an output of somebody else

## Verdict

**Ready. All criteria pass except AC-5, which fails: the median cold start is 420 ms, the limit is 300 ms. The developer accepts it, because the build of Milestone 4 had 418.5 and 410 ms in the same session.**

- **Tests (ran, from scratch):** 1584 passed on the computer and 896 on the iOS simulator, 0 failed, 0 skipped.
- **Pictures (ran):** 253 Android and 253 iOS pictures match their baselines.
- **Flows (ran):** iOS all 13 flows and `turn-ios`. Android 11 with the release build with R8 and 2 with the debug build.
- **Update from Milestone 4 (ran):** everything is kept, to the debug and to the release build.
- **Phone (read):** frame times pass, the start time does not.
- **One disturbance:** another session used the same emulator. The runs on it were made again. See "The disturbance and the retries".

## The full runs

| Run | Result | Time | File in `final/` |
|---|---|---|---|
| `./gradlew check --rerun-tasks --continue`, after `clean` | BUILD SUCCESSFUL, 1555 of 1555 tasks run | 2 min 56 s | `check.txt`, `check-results/`, `test-counts.txt` |
| `./gradlew verifyRoborazziDebug --rerun-tasks --no-build-cache` | 253 compared, 253 unchanged, 516 of 516 tasks run | 1 min 14 s | `verify-android.txt`, `picture-counts-android.txt` |
| `./gradlew verifyRoborazziIosSimulatorArm64 --no-build-cache` | 253 compared, 253 unchanged. All nine iOS test tasks ran | 6 min 12 s | `verify-ios.txt`, `picture-counts-ios.txt` |
| `./gradlew assembleRelease assembleDebug --rerun-tasks --no-build-cache` | release 77,308,106 bytes, debug 125,129,627 bytes | 1 min 1 s | `assemble.txt`, `apk-sizes.txt` |
| `python3 -m unittest discover -s scripts -p "test_*.py"` | 36 passed | under 1 s | `python-tests.txt` |

- The iOS comparison ran right after `check`, so most compile outputs were there (390 tasks, 76 run).
- **Tests against part 7:** 16 more on the computer (1568 then), the same 896 on the simulator. There are 17 new test names and one rule test that was replaced: architecture 156 to 167, `:core:ui` 46 to 47, Detail 213 to 214, Library 146 to 149 (`test-diff-part7.txt`).
- Android baselines against `ac61bdd`, the end of Milestone 4: 253 renames at 100%, no changed picture. The one new Android-side `.png` is the iOS app icon (`png-diff-ac61bdd.txt`).

## Criteria of this part

| AC | Result | Ran or read | Proof | Limits |
|---|---|---|---|---|
| AC-1 | **PASS** | Ran | `check` and the Android comparison above. 253 baselines unchanged since Milestone 4 | |
| AC-2 | **PASS** | Ran | 11 flows with the release build with R8, `engine-reuse` and `model-benchmark` with the debug build | The two need the test screen, which the release build does not show |
| AC-3 | **PASS** | Ran | The corrected check flow, 28 of 28 steps on each update. Saved design, collection, Dark, Blueberry, both model files and the picked model are there (`final/update-again/`) | Sizes before the first start could be read for the debug build only |
| AC-4 | **PASS** | Read | vivo V2352A, release build: "Blur" 120 frames, 100.0% within 32 ms, p90 27 ms. Feed 139 frames, 100.0%, p90 14 ms (`vivo/frames-slider.txt`, `vivo/frames-feed.txt`) | One run each |
| AC-5 | **FAIL, accepted** | Read | Median of Milestone 5: 420 ms. Milestone 4 in the same session: 418.5 ms before and 410 ms after, 412.5 ms over all 12 starts. The limit is 300 ms (`vivo/README.md`, `vivo/starts-*.txt`) | Decision 6 of the plan: accepted when the new median is at most 20 ms over the old one. It is 7.5 ms over |
| AC-6 | **PASS** | Ran | The release APK has 77,308,106 bytes. The limit is 85 MB | |
| AC-33 | **PASS** | Ran and read | 253 iOS pictures match. The tester looked at the 61 pictures of part 7 that no tester had seen (`final/ios-pictures-61.txt`, `final/ios-pictures/`). Part 7 looked at the other 3 of its 64 | For the pictures of parts 5 and 6, that each was looked at once is the builders' statement, with a few pairs seen by testers |
| AC-34 | **PASS** | Ran | All 13 flows pass on iOS | |
| AC-35 | **PASS** | Read | `security-report-part-8.md`: the Keychain, the files and the backup, the network and the log. Verdict "Ready", 0 must fix, 0 should fix, 5 notes | The tester did not repeat the security test |
| AC-36 | **PASS** | Read | The command table of `conventions.md` has build and start on a simulator, the tests on the simulator, record and compare of the iOS pictures, the flows, and the release build for the iPhone | |
| AC-37 | **PASS** | Read | `docs/motif.md` (platform in "Decisions", Milestone 5 in "Milestones", one line for each of the Milestones 6 to 13), `docs/project-overview.md` (tests per platform, times, known gaps) and `preferences.md` (both platforms). The numbers agree with the tester's outputs | The tick of Milestone 5 and the status in `parts.md` come after this verdict. The lines for Milestones 6 to 13 come from reading |

**What iOS does not have:** the theme "Dynamic". The iOS pictures of Appearance show four themes in each list, and their Android twins show five.

## All criteria of the milestone

Each verdict was read in the report that holds it.

| AC | Verdict | Report |
|---|---|---|
| AC-1 | PASS | part 8 |
| AC-2 | PASS | part 8 |
| AC-3 | PASS | part 8 |
| AC-4 | PASS | part 8 |
| AC-5 | **FAIL, accepted** | part 8 |
| AC-6 | PASS | part 8 |
| AC-7 | PASS | part 1 |
| AC-8 | PASS | part 7 |
| AC-9 | PASS | part 7 |
| AC-10 | PASS | part 7 |
| AC-11 | PASS | part 7 |
| AC-12 | PASS | part 2 |
| AC-13 | PASS | part 7 |
| AC-14 | PASS | part 5 (the swipe was read) |
| AC-15 | PASS | part 5 |
| AC-16 | PASS | part 5 |
| AC-17 | PASS | part 5 |
| AC-18 | PASS | part 6 |
| AC-19 | PASS | part 6 |
| AC-20 | PASS | part 5 |
| AC-21 | PASS | part 7 |
| AC-22 | PASS | part 6 |
| AC-23 | PASS | part 6 |
| AC-24 | PASS | part 7 |
| AC-25 | PASS | part 4 |
| AC-26 | PASS | part 5 |
| AC-27 | PASS | part 4 |
| AC-28 | PASS | part 7 |
| AC-29 | PASS | part 3 |
| AC-30 | PASS | part 3 |
| AC-31 | PASS | part 7 |
| AC-32 | PASS | part 3 |
| AC-33 | PASS | part 8 |
| AC-34 | PASS | part 8 |
| AC-35 | PASS | part 8 |
| AC-36 | PASS | part 8 |
| AC-37 | PASS | part 8 |

## Test cases

| ID | Result | How |
|---|---|---|
| T-1 | **PASS** | Ran: 1584 and 896, 0 failed, 0 skipped. The plan expected about 1,570 and 896 |
| T-2 | **PASS** | Ran: 253 unchanged, and 253 renames at 100% since `ac61bdd`. Run twice, see the retries |
| T-3 | **PASS** | Ran: 253 unchanged, and the 61 pictures on sheets beside their Android twins |
| T-4 | **PASS** | Ran: 77,308,106 bytes |
| T-5 | **PASS** | Ran: 11 flows, release build with R8. Run again after the disturbance |
| T-6 | **PASS** | Ran: 2 flows on `emulator-5554`. 10 of 10 replies valid, median 3063 ms, slowest 4478 ms |
| T-7 | **PASS** | Ran: 13 flows and `turn-ios` on a new iPhone, `panes` and `turn-ios` on a new iPad |
| T-8 | **PASS** | Ran: the update, with a corrected check flow. See below |
| T-9 | **AC-4 pass, AC-5 fail** | Read: the phone block of the main session and the developer |
| T-10 | **PASS** | Read: the security tester's build from a clean state, no "heap space" in the output. `arm64`, the icon is in it, 107,836,951 bytes. 249 s, 20 of 248 tasks from the build cache (`final/iphone-build.txt`, `final/iphone-app.txt`) |
| T-11 | **PASS** | Read: the planted faults make the rules fail (`build/`, `review/`, `review-fixes/`). Ran: the 167 architecture tests pass on the final code |
| T-12 | **PASS** | Ran: the digit tests, in T-1 |
| T-13 | **PASS** | Ran: the home screen of the new iPhone shows the icon (`final/ios-iphone/home-screen-2.png`) |
| T-14 | **PASS** | Read: the security report |
| T-15 | **PASS** | Read: AC-36 and AC-37 above |
| T-16 | **PASS** | Ran: 36 tests |

## The update (T-8)

On `Motif_No_Model`: a clean install of the debug build of Milestone 4 (`ec03abb`), then a collection, a saved design, Dark and Blueberry, and the files of Qwen3 0.6B and 1.7B. Then the new build with `install -r`. It ran once to the debug build and once to the release build, signed with the debug key of the computer.

- **The plan says to pick Qwen3 1.7B. That is a slip.** With both files the old build uses 1.7B by itself, and the flow `pick-old.yaml` taps the other one. So the picked model is 0.6B. That is the stronger check, because it is not the default.
- **The temporary check flow of the probe was wrong.** It asserts "In use" before it scrolls to it. It failed at that step twice on the debug build (one retry) and once on the release build. The other steps passed, and the pictures showed the line (`final/update-debug/`, `final/update-release/`).
- **The tester corrected a copy of the flow** (`final/update-again/check-new-fixed.yaml`, `flow-diff.txt`). It is a flow of the evidence, not of the project. It swipes first, then asserts "In use" below "Qwen3 0.6B" and the button "Use Qwen3 1.7B". No other step changed. Both updates passed it, 28 of 28 steps.
- **Sizes:** on the debug update all files had the same size before the first start. A release app can't list its files. There the files were read after the start, through the debug build. Database, settings, passphrase and both model files have the same size. The new app had added one profile file and written its WorkManager log.
- The SHA-256 of the installed `base.apk` was the one of the tester's file before and after each block.

## Flows

The number is the count of completed lines in the output of Maestro.

| Device | Flow and steps |
|---|---|
| iPhone 18 Pro (`final/ios-iphone/`) | choose-model 22, smoke 13, slider 13, blur 19, shuffle 64, ai-models 14, appearance 38, save 48, collections 68, slider-ends 55, turn-ios 40, model-benchmark 9, engine-reuse 12 |
| iPad Pro 13-inch (`final/ios-ipad/`) | panes 26, turn-ios 40 |
| `Motif_No_Model`, release build (`final/android-release/`) | choose-model 22, smoke 13, slider 15, slider-ends 49, blur 17, shuffle 61, save 46, collections 65, appearance 37, ai-models 14, panes 24 (window 1280x800, density 160, reset after) |
| `emulator-5554`, debug build (`final/android-model/`) | engine-reuse 12, model-benchmark 9 |

- All passed at their first counted run. The Android crash log is empty.
- On the iPhone simulator 10 of 10 replies were valid, median 2964 ms, slowest 3574 ms. The next load took 220 ms and then 14 ms, so the loaded model was found.
- `check_runs.py` says "speed: FAIL" for both emulator and simulator only because they ran on the CPU. No criterion uses these times.

## The disturbance and the retries

**The disturbance.** Another Claude session of the developer used `Motif_No_Model` by mistake.

- It started that emulator at 00:54:59. It installed Motif four times between 00:56 and about 01:00 and started it until about 01:02. It also built in the main checkout at about 00:54, which wrote to the shared Gradle cache.
- The tester's own start of the emulator failed, and the tester did not see that before it sent commands. From 01:00:41 they reached the other session's device: an uninstall of Motif, an install that failed, `logcat -c`, 11 flows that stopped at the launch, and a window size that was set and reset.
- Those outputs are in `final/disturbed/` and count for nothing. All of T-5 ran again from 01:03:58, after the other session had stopped. T-8 had not started before.
- From then on each block has the SHA-256 of its APK and of the installed one. T-5's app is not debuggable.
- The other results stay valid. `check` ran with `--rerun-tasks`, the pictures and the APK without the build cache, and `emulator-5554` held the tester's build.

**Retries and faults of the tester.**

| What | Cause | Then |
|---|---|---|
| First `verifyRoborazziDebug` passed, but five test tasks came FROM-CACHE | The build cache | Run again without any cache: 253 unchanged (`final/verify-android-partly-from-cache.txt`) |
| `check_runs.py` stopped with "No module named" | The tester started it with `python3 -I` | Started the normal way |
| `check-new` failed three times | The flow, see above | Corrected copy |
| `final/update-debug/flows.txt` says "exit 0" for the two failed runs | The tester's script printed the exit of `date` | A line below them says so |

No test, picture comparison or flow of the project failed.

## The phone (read)

The block of the main session and the developer, on the vivo V2352A. A is the release build of Milestone 4, B the release build of the final app code. After B's commit only tests and documents changed. All builds were compiled as `speed-profile`, thermal status 0, on AC power.

| Order | Build | Six cold starts, sorted | Median |
|---|---|---|---|
| 1 | A | 361 374 411 426 442 515 ms | 418.5 ms |
| 2 | B | 370 394 414 426 460 506 ms | 420 ms |
| 3 | A | 344 359 406 414 416 509 ms | 410 ms |

After the update on the phone: the saved design and both model files were there, and E2B was "In use" (`vivo/README.md`). The phone had no collection.

## What was read and not run again

Its code did not change after part 7 (`test-report-part-7.md`):

- The real download that stops halfway and goes on.
- The engine that closes after 60 seconds.
- The time of the file check.
- `scripts/ios_error_screen.sh`, the error screen of the database.
- The release app of iOS without the test screen.
- The iOS graph on its own. `IosGraphTest` also ran in T-1.

Read from others in this part: the phone (T-9), the iPhone build (T-10), the planted faults (T-11), the swipe from the left edge (`swipe/README.md`: it leads from Detail to Feed, a drag from the end of a slider moves the slider, and it does not close a sheet) and the security report.

## Devices

| Device | What was done | Left as |
|---|---|---|
| The two simulators of the tester | Made, used, one model file | Deleted. The list of simulators is the same as before |
| `Motif_No_Model` | Release build, Milestone 4 build, debug build | Running, because it belongs to the other session. App data cleared, debug build, window 1344x2992 and density 480 |
| `emulator-5554` | `install -r -t` of the debug APK, two flows. Nothing cleared or deleted | Running, debug build, the test screen open, new result files. The model file has 2,481,831,936 bytes before and after |

The files in `models/` were only read and copied.

## Not verified

The plan's list. The tester found nothing that closes one of these points. The known gaps of `project-overview.md` name them too.

- **A real iPhone or iPad:** speed, memory and GPU of the engine, frame times, the size after the store has cut the app.
- **A signed build,** its entitlements, and the store.
- **The Keychain and the files while the phone is locked,** a real backup and its restore.
- **Mobile data and a personal hotspot.** A phone without Wi-Fi.
- **The real keyboard, VoiceOver,** and an iOS version other than 27.3. The app allows 18.0.
- **The app after iOS ended it in the background,** and two windows on the iPad.
- **Gemma 4 E4B on iOS.**
- **What the engine does without room for its cache** on Android, on a GPU and on a real iPhone, and whether iOS empties the cache folder at a bad moment. This test did not try it.
- **The digits of a phone in Arabic or Persian** on a device. Unit tests cover them and passed.
- **The lines about the later milestones.** They come from reading.

## For a person to look at

- **Large text on iOS is bigger than on Android** in the pictures at 200%. It shows most in `ChooseModelSizesScreenshotTest.largeFont` (picture 56 of `final/ios-pictures/`, on sheet 5): the title and the card wrap earlier, and less fits above "Not now". The screen scrolls. No criterion asks for the same size.
- **The start time on the vivo.** Both builds are far over 300 ms, and why the phone is slower than on 27 December is not known. It is worth a new measurement on a cool day.
- **A real iPhone,** before anybody else gets the app.
- **Security notes 1 to 5** of `security-report-part-8.md`, for the store and for Milestone 7.
