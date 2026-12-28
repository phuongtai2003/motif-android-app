# Milestone 5, part 5: Feed and Detail on the simulator, test report

- 28 December 2026, branch `milestone-5/5m-part-5-reports` at `7bae4e8b`. `git diff --stat 68acdc1a` shows only four documents (`.claude/rules/conventions.md`, `plan-part-5.md`, `security-report-part-5.md`, `project-overview.md`), so the full runs on `68acdc1a` still hold
- Tester: Claude, did not plan or build the part
- Devices: the iPhone 18 Pro simulator and the simulator of the error script (iOS 27.3), the emulators `Motif_No_Model` and `Pixel_10_Pro_XL` (both Android 17). No phone
- Evidence is in `evidence/part-5/`, which is git-ignored. File names below are in that folder
- **"Ran"** means the tester ran it now. **"Read"** means the tester read the builders' output or result files. **"Report"** means it is taken from `security-report-part-5.md`

## Verdict

**Ready. All criteria of this part pass. One Android flow did not pass cleanly.**

- **`slider-ends` on Android** failed on `Motif_No_Model` and passed on its one retry, on `Pixel_10_Pro_XL`, the device that `flows.md` names for it. It is not a clean pass. See "What failed or was retried".
- **The swipe from the left edge (AC-14)** was not run by the tester. It rests on the written record of step 17, which has no picture of the swipe itself.
- **Tests (read):** 1536 passed on the computer and 670 on the iOS simulator, 0 failed, 0 skipped, counted from the 273 result files.
- **Pictures:** the comparisons of both platforms passed (read). The 253 Android pictures are unchanged, 109 of them moved (ran, with git).
- **Flows (ran):** iOS 5 of 5 at the first run, and the two of the error screen. Android 13 of 13, `slider-ends` on the second run.

## Criteria

| AC | Result | How | Proof and limits |
|---|---|---|---|
| AC-14 | **PASS** | Ran and read | Ran: `smoke` (back button) and `slider` on iOS. Read: the swipe from the left edge leads to Feed, rows 1 and 5 of `step-17/README.md`, on the app of `ce805d2`. After it the only change in the app code is three lines in `Type.kt` |
| AC-15 | **PASS** | Ran | `blur` on iOS. At 24 dp the edge of the circle behind the panel is soft, at 0 dp sharp (`test/ios/out-blur/`) |
| AC-16 | **PASS** | Ran and read | Ran: `slider-ends` on iOS, 55 steps, portrait and landscape. Maestro makes no edge swipe on iOS, so this alone does not show that the drag wins. Read: `step-17/02-after-the-drag-from-the-left-end.png` shows "19 dp" and Detail after a drag from 23 points. A start between 1 and 23 points was not tried |
| AC-17 | **PASS** | Ran | The clipboard of the simulator held a marker before. After a tap on Copy it holds 596 characters, the prompt under "Tidal Glass" in `sample-prompts.md` (`test/ios/copy.txt`, `clipboard.txt`) |
| AC-20 | **PASS** | Ran | `shuffle` on iOS, 64 steps (`test/ios/shuffle.txt`) |
| AC-26 | **PASS** | Ran and report | Ran: `scripts/ios_error_screen.sh`. After the Keychain reset the error screen, also after "Try again", none of the 15 compared files changed, then "Start fresh" and the ten designs, also after a restart (`test/ios/error-screen.txt`, `error-screen/`). The script leaves out the shader cache of iOS. Report: the key is in no file and no log line, and the Keychain item stays on this device (sections 2 and 3). The tester did not read the Keychain or the log |

Shown for this part, completed later:

| AC | Result for this part | How | What is shown, and what is left |
|---|---|---|---|
| AC-10 | **PASS** | Read | Domain tests on both platforms: design 105 and 105, generation 113 and 113, settings 2 and 2. ViewModels of Feed, Detail and the start: 7, 40 and 27 on each. The ViewModels of Library, Settings and the benchmark still run on Android only |
| AC-33 | **PASS** | Read and ran | 109 of the 253 Android pictures have an iOS twin of the same name (ran: the names were compared). `verifyRoborazziIosSimulatorArm64` passed (read). No picture of the six shared modules needs a reason: the list in `PictureRulesTest` is empty. The other 144 come with later parts |
| AC-34 | **PASS** | Ran | 5 of the 13 flows run on iOS and pass. The other 8 are for Android only until parts 6 and 7. `slider-ends` checks less on iOS, see AC-16 |

The tester looked at three iOS pictures beside their Android twins: `FeedScreenScreenshotTest.feedLight`, `DetailScreenScreenshotTest.detailDark` and `DatabaseErrorScreenScreenshotTest.databaseErrorLight`. Layout, colors, texts and the app font agree. Seen differences: the text inside a design uses the font of each system and is a little wider on iOS, one line of the prompt breaks at another place, and the error screen sits a few pixels lower. The other 106 pairs were not looked at by the tester.

## Test cases

| ID | Result | How |
|---|---|---|
| T-1 | **PASS** | Read: `FeedViewModelTest` 7, `DetailViewModelTest` 40, `MainViewModelTest` 27, on both platforms |
| T-2 | **PASS** | Read: `verifyRoborazziDebug`, 501 of 501 tasks run. Ran: from `a5006111`, the state before the part, the pictures are 109 renames at 100% and 109 new ones, none changed. `main` already holds the part, so the comparison is not with `main` |
| T-3 | **PASS** | Read: design system 41, navigation 21, render 51, ui 38, Feed 47, Detail 213 (212 and one new test, see "Changes to the plan"), `:app` 65 and `:shared` 41, together 106 |
| T-4 | **PASS** | Read: `PictureRulesTest` 3 passed, and a planted missing file is found (`5i/01-missing-picture-fails.txt`) |
| T-5 | **PASS** | Read: `final/03-verify-roborazzi-ios.txt`. That each new picture was looked at once is the builders' statement, with their sheets in `5i/` and `5j/` |
| T-6 | **PASS** | Ran: `smoke` and `slider` on both platforms |
| T-7 | **PASS** | Read: `step-17/README.md`, rows 1 and 5. Not run by the tester |
| T-8 | **PASS** | Ran: `blur` on both platforms, the four pictures looked at |
| T-9 | **PASS** | Ran: `slider-ends` on iOS. Read: the drag by hand, `step-17/`. The Android run of this flow is under "What failed or was retried" |
| T-10 | **PASS** | Ran, see AC-17 |
| T-11 | **PASS** | Ran: `shuffle` on both platforms |
| T-12 | **PASS** | Ran, see AC-26. The script deleted its simulator |
| T-13 | **PASS** | Read: `MainViewModelTest` 27 on both platforms |
| T-14 | **PASS** | Read: `NavKeysTest` 1 on iOS |
| T-15 | **PASS** | Read: 139 architecture tests pass, and the planted faults fail (`5b/07-planted-files-fail.txt`, `5g/03-planted-files-fail.txt`, `5h/planted-faults.txt`). The security report planted more and found four faults that no rule sees (notes 4 and 5) |

## Flows

### iOS

All on the debug build that `scripts/run_ios.sh` made and started, on the iPhone 18 Pro simulator. The last two on the simulator of the script.

| Flow | Result | Steps |
|---|---|---|
| `smoke` | pass | 13 |
| `slider` | pass | 13 |
| `slider-ends` | pass | 55 |
| `blur` | pass | 19 |
| `shuffle` | pass | 64 |
| `database-error-ios`, `start-fresh-ios` | pass | In the script |

### Android

All on the debug build of `assembleDebug`. Part 4 ran the flows on `Motif_No_Model` with the release build.

| Flow | Device | Steps | Flow | Device | Steps |
|---|---|---|---|---|---|
| `choose-model` | No_Model | 22 | `collections` | No_Model | 48 |
| `smoke` | No_Model | 13 | `ai-models` | No_Model | 14 |
| `slider` | No_Model | 15 | `panes` | No_Model | 17 |
| `slider-ends` | No_Model, **failed**. Pixel, passed | 28, 49 | `appearance` | No_Model | 30 |
| `blur` | No_Model | 17 | `engine-reuse` | Pixel | 12 |
| `shuffle` | No_Model | 61 | `model-benchmark` | Pixel | 9 |
| `save` | No_Model | 40 | | | |

Both crash logs of Android are empty.

## What failed or was retried

### `slider-ends` on Android, first run

- **Steps:** `maestro --device <Motif_No_Model> test .maestro/slider-ends.yaml`, debug build, after `pm clear` and three other flows.
- **Expected:** after the drag to the left, "Hue, 0°".
- **Actual:** the value stayed at 176°. The part of the flow with "Corner radius" in portrait had passed. The landscape part was not reached.
- **Seen:** in the screenshot of the failed step the Hue slider is at about 82% of the height, and the flow drags at 76%, between the hex field and the label "Hue" (`test/android/slider-ends.txt`, `out-slider-ends/`).
- **Retry:** passed, 49 steps, on `Pixel_10_Pro_XL` (`test/android/slider-ends-retry-5554.txt`).
- **Cause: not known.** The panel was probably scrolled less than the fixed positions expect. The retry changed the device, so it does not tell a flaky flow from a difference of this device or of its fresh install. Part 4 passed it on `Motif_No_Model` with the release build.
- **To do:** run it again on `Motif_No_Model`. If it fails there again, the flow should scroll to "Hue" by its name, or `flows.md` should keep it on the Pixel.

### Events of the builders' runs

| When | What | Seen by the tester |
|---|---|---|
| 5j | The Android test process of `:feature:detail:impl` was killed once (exit 137), and the picture `databaseErrorLight` was blank in the same run | `5j/06-verify-android.txt`. The retry and the final run passed (`07`, `11`). The blank first frame is described in "Changes to the plan", and the test now draws a second frame |
| 5k | An emulator restarted | Told to the tester in the brief. No saved output that the tester read shows it |

No other run of the tester failed or was repeated.

### Time on devices

About 28 minutes, from the start on the simulator to the last flow: about 12 on iOS and 15 on Android. The budget for a pull request is 15.

## What was changed on the devices

| Device | Change | Left as |
|---|---|---|
| iPhone 18 Pro simulator | The debug app installed, flows, Copy. A marker was put on its clipboard first | The clipboard holds the prompt. Shut down |
| "Motif Error Screen" | Made and deleted by the script | Gone. The list of simulators is the same as before |
| `Motif_No_Model` | The release build with the fake key that was there was uninstalled, the debug build installed, data cleared once. Window size and density set for `panes` and reset | Debug build. Default picks of `appearance`. Size 1344x2992, density 480, rotation 0, as before. Shut down |
| `Pixel_10_Pro_XL` | Debug build installed over the old one. `slider-ends`, `engine-reuse`, `model-benchmark` | The model file has 2,481,831,936 bytes and the same date before and after. The two DataStore files and the passphrase file have the same SHA-256. The time of `motif.db` changed, not its size. Three new benchmark result files of 28 December. Size, density and rotation as before. Shut down |

## Not verified

- **A real iPhone,** and a release build of the iOS app on a simulator.
- **The swipe from the left edge,** on this day's build, by the tester.
- **A drag that starts between 1 and 23 points** from the edge on iOS.
- **Dark mode in the running iOS app,** and a restart after iOS ended the app.
- **The real keyboard of iOS.** The pictures use an inset in its place.
- **The release APK and the Android release app on a device.** `assembleRelease` ran 38 of 707 tasks, so the APK was not built from scratch. It has 77,339,827 bytes, under the 85 MB of AC-6 (read).
- **The full runs of `check`, both picture comparisons, the release build and the 36 Python tests** were not repeated by the tester.
- **The planted faults** were not planted again.
- **The other 106 pairs of pictures.**
- **The notes of the security report,** among them "Start fresh" with two windows.
