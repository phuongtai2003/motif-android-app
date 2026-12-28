# Milestone 5, part 7: Settings, the model screens and the test screen on iOS, test report

- 28 December 2026, branch `milestone-5/7l-part-7-reports` at `77f01d4b`. The state before the part is `4f0223d6`
- Tester: Claude, did not plan or build the part
- Devices: an iPhone 18 Pro and an iPad Pro 13-inch (M5) simulator made for this test, the one of `scripts/ios_error_screen.sh` (all iOS 27.3), the emulator `Motif_No_Model` on port 5556 and, for two flows, `emulator-5554`. No phone
- Evidence is in `evidence/part-7/end-of-part/`, which is git-ignored. File names below are in that folder
- **"Ran"** means the tester ran it now. **"Read"** means the tester read an output of somebody else

## Verdict

**Ready. All criteria of this part pass. No check of the project failed.** One Android flow run did not start and was run again, a fault of the tester.

- **Tests (ran, from scratch):** 1568 passed on the computer and 896 on the iOS simulator, 0 failed, 0 skipped. Both are the numbers of the docs.
- **Pictures (ran):** 253 Android and 253 iOS pictures match their baselines.
- **Flows (ran):** iOS all 13 flows and `turn-ios`, Android 11 without the model file and 2 with it, and the error screen script.
- **The one real download (ran):** Qwen3 0.6B, stopped halfway, went on from the saved bytes, correct SHA-256, "In use".
- **Release apps (ran):** Android and iOS show no "Model benchmark". The Android crash log is empty.

## The full runs

| Run | Result | Time | File |
|---|---|---|---|
| `./gradlew check --rerun-tasks --continue` | BUILD SUCCESSFUL, 1555 of 1555 tasks run | 2 min 11 s (22:53:16 to 22:55:28) | `check.txt`, `check-results/`, `test-counts.txt` |
| `./gradlew verifyRoborazziDebug` | 253 compared, 253 unchanged | 49 s | `verify-android.txt`, `picture-counts-android.txt` |
| `./gradlew verifyRoborazziIosSimulatorArm64` | 253 compared, 253 unchanged | **5 min 46 s** (22:56:50 to 23:02:37), right after `check` | `verify-ios.txt`, `picture-counts-ios.txt` |
| `python3 -m unittest discover -s scripts -p "test_*.py"` | 36 passed | under 1 s | `python-tests.txt` |

- The iOS picture run had most compile outputs there already (390 tasks, 76 run). From an empty `build/` it was not measured.
- **Old result folder:** `feature/settings/impl/build/test-results/testDebugUnitTest` (184 tests) and `roborazzi/debug` (58 pictures) are older than this run and are left out.
- Every module except `:app` and `:architecture-tests`, 25 of 25, ran `compileAndroidMain`, `compileKotlinIosArm64` and `compileKotlinIosSimulatorArm64` (`compile-targets.txt`).
- Android pictures from `4f0223d6`: 64 renames at 100%, none changed. 64 iOS pictures are new. The 253 Android and 253 iOS file names match one to one.

## Criteria

| AC | Result | Ran or read | Proof | Limits |
|---|---|---|---|---|
| AC-8 | **PASS** | Ran | `MotifGraphTest` 2 (Android) and `IosGraphTest` 2 (iOS simulator), each with its case of a part without a definition | The two blind spots of decision 7 stay |
| AC-9 | **PASS** | Ran | 25 modules compile for the three targets. `SharedCodeRulesTest` 16, with its planted faults | A screen or view model with another name is not found (read: security note 2) |
| AC-10 | **PASS** | Ran | `check`: domain tests and view model tests on both platforms. Settings view models 31 and test screen 13 on each | |
| AC-11 | **PASS** | Ran and read | Ran: 156 architecture tests. Read: the security report planted a second engine file, a second connection and Swift faults, and the rules named them | Rarer ways are missed (read: security note 2) |
| AC-13 | **PASS** | Ran | `choose-model.yaml` on a new iPhone: five models, "Not now", Feed, also after a restart. A walk found the 10 sample designs by name and the bar (`looked/feed-end.png`) | The walk came after other flows, not right after "Not now" |
| AC-21 | **PASS** | Ran | `appearance.yaml` on iPhone and Android. A walk on the iPhone: four themes in each list, no "Dynamic", Dark and Blueberry change the look at once, status bar icons light on dark (`looked/appearance-light.png`, `appearance-dark-at-once.png`, `appearance-blueberry-at-once.png`, `feed-dark-after-restart.png`) | The status bar was looked at with a light system and a dark app |
| AC-24 | **PASS** | Ran | Debug: `model-benchmark.yaml` opens the test screen from Feed. Release: no "Model benchmark" in Feed and Settings, on iOS (`looked/ios-release-*.png`) and Android (`looked/release-*.png`) | No rule or test holds it (read: security note 1) |
| AC-28 | **PASS** | Ran | The download below. `looked/qwen-ready.png` shows "Ready" after Gemma was picked. `DownloadRunTest` 6 on both platforms: a file with another SHA-256 is deleted and never ready | The app was left by `simctl terminate`, not by another app in front |
| AC-31 | **PASS** | Ran | iOS: the second run found the model loaded. The last run was saved at 23:26:10, "Model closed" at 23:27:10.5. Android: closed at 23:36:48 | |

Shown for this part:

| AC | Result | Ran or read | What is shown | Limits |
|---|---|---|---|---|
| AC-33 | **PASS** | Ran and read | 253 iOS pictures, each with an Android picture of the same name. `reasonsWithoutIosPicture` is empty | That each new picture was looked at once is the builders' statement. The tester looked at 3 of the 64 pairs |
| AC-34 | **PASS** | Ran | All 13 flows pass on iOS | |

**What iOS does not have:** the theme "Dynamic". The Android pictures of Appearance (`AppearanceScreenScreenshotTest`, 4, and `AppearanceSizesScreenshotTest`, 16) are pictures of a screen that offers it, and their iOS twins offer four themes. One pair was looked at (`looked/pair-appearanceLight-*.png`): five swatches and four.

## Test cases

| ID | Result | How |
|---|---|---|
| T-1 | **PASS** | Ran: settings 185 (184 and the test of the review), benchmark 35, `:app` 10, `:shared` 96, architecture 156 (148 and 8 new) |
| T-2 | **PASS** | Ran: `verifyRoborazziDebug`, and `git diff -M 4f0223d6` shows 64 renames at 100% and no changed Android picture |
| T-3 | **PASS** | Ran: 5, 5, 21 and 13 tests, on the computer and on the simulator (`test-classes.txt`) |
| T-4 | **PASS** | Ran: `IosGraphTest` 2 |
| T-5 | **PASS** | Ran: the architecture tests |
| T-6 | **PASS** | Ran: `NavKeysTest` 1 on iOS, with 11 keys |
| T-7 | **PASS** | Ran: `DecimalsTest` 2 on both |
| T-8 | **PASS** | Ran: `DownloadSpaceTest` 4 on both |
| T-9 | **PASS** | Ran: the iOS comparison and `PictureRulesTest` 3 |
| T-10 | **PASS** | Ran: `choose-model.yaml`, `smoke.yaml` on iOS |
| T-11 | **PASS** | Ran: `appearance.yaml` on iPhone and Android, and the dark walk on the iPhone |
| T-12 | **PASS** | Ran: `ai-models.yaml` on iOS |
| T-13 | **PASS** | Ran: `model-benchmark.yaml` in the debug build (10 of 10 valid, slowest 3.3 s, median 3.1 s on the simulator). The iOS release app was built by the tester and looked at, not only read |
| T-14 | **PASS** | Ran: `engine-reuse.yaml`, and the log (`ios-iphone/engine-log.txt`) |
| T-15 | **PASS** | Ran: below |
| T-16 | **PASS** | Ran: `DownloadRunTest` |

## The real download (T-15, ran once)

iPhone simulator, debug build, after `choose-model` and `ai-models`, before any model file was copied in. Started by a tap on "Download Qwen3 0.6B".

| Question of the security report | Result | File |
|---|---|---|
| 1. Hosts in the log at level "debug" (11,849 lines) | `huggingface.co` (58) and `us.aws.cdn.hf.co` (60). Four connections, all to port 443. The names of Apple hosts in the log are entries of settings that iOS prints, not connections | `download/app-debug-log.txt`, `log-search.txt`, `log-host-lines.txt`, `apple-names.txt` |
| 2. `X-Amz`, `Signature`, `Policy=`, `Key-Pair` | 4 lines, all `initialActivationInteractionPolicy=` of UIKit. **No signed address** | `download/log-search.txt` |
| 3. `lsof` about once a second | 122 samples, 8 with a socket, only remote port 443, the first at 23:07:38 and the last at 23:07:53. None after it, until 23:09:37 | `download/sockets.txt`, `sockets-summary.txt` |
| 4. Bytes of the `.part` file | 153,501,696 at the last reading before the stop. 160,428,032 after `simctl terminate`, the same 5 s later and at the new start. Then 160,440,320 and up to 343,490,560. It never got smaller in 77 readings | `download/download-sizes.txt` |
| 5. SHA-256 of the finished file | `bf1aba9ce8d963124407353c6aa4cbf72eba78db21ae133de983eac672ce83e0`, equal to `models.json`. No `.part` file left | `download/sha256.txt` |
| 6. Files of the app | Nothing in `Library/Cookies` or `HTTPStorages`, no `fsCachedData`. `models`, `database` and `datastore` have the flag that keeps them out of the backup | `download/container-files.txt` |

After the new start the download went on by itself, with Feed on the screen. The card then said "In use" (`download/download-look/.../after-download.png`).

## Flows

The number is the count of completed lines in the output of Maestro.

| Device | Flow and steps |
|---|---|
| iPhone 18 Pro (`ios-iphone/`) | choose-model 22, ai-models 14, smoke 13, slider 13, blur 19, shuffle 64, appearance 38, save 48, collections 68, slider-ends 55, turn-ios 40, model-benchmark 9, engine-reuse 12 |
| iPad Pro 13-inch (`ios-ipad/`) | panes 24, turn-ios 40 |
| `Motif_No_Model`, debug build (`android/`) | choose-model 22, smoke 13, slider 15, slider-ends 49, blur 17, shuffle 61, save 46, collections 65, appearance 37, ai-models 14, panes 24 (window 1280x800, density 160, reset after) |
| `emulator-5554`, debug build (`android-model/`) | engine-reuse 12, model-benchmark 9 (10 of 10 valid, slowest 5.4 s, median 3.4 s) |
| The simulator of the script (`ios-error-screen.txt`) | smoke, database-error-ios, start-fresh-ios. No file changed on the error screen apart from the shader cache, 16 files compared |

The tester's own walks (`walk-flows/`), all passed at the first run: the download, the pick of Gemma 4 E2B, the 10 designs, dark mode, the release looks and the iPad looks.

**iPad looks (ran):** "Choose a model", Settings, Appearance and "AI models" (`ios-ipad/look-choose-model.png`, `looked/ipad-*.png`). Each shows its content in a centred column or in two columns, with nothing cut. "Wi-Fi" breaks after its hyphen in the intro of "AI models", as the build notes say for iOS.

## The release apps

- **Android:** the APK that was in place (77,308,106 bytes, SHA-256 `ad77cb3ce010b41c8b81bf5a70642cc880ca1042572f7bc97dba950be8df9c08`), a copy signed with the debug key of the Mac, installed with `install -r` over the debug build of `Motif_No_Model` (`release/setup.txt`). Feed, Settings and "AI models", no "Model benchmark". The crash log has 0 bytes, and the whole log has no "FATAL EXCEPTION", "Fatal signal" or ANR of the app. The debug build was installed again after it.
- **iOS:** built by the tester for the simulator (101 MB) and installed on the iPhone. The Kotlin framework came from earlier outputs, so the build took seconds, and its time and memory say nothing (`ios-release-build-tester.txt`).

## What failed or was retried

No test, picture comparison or flow failed on a step.

| What | Cause | Then |
|---|---|---|
| First `choose-model` run on `Motif_No_Model`: no Maestro session, 0 steps (`android/choose-model-first-try-no-session.txt`) | **The tester's fault.** The emulator was still starting, `adb install` failed ("Can't find service: package"), and the tester's command started the flows anyway. The device still had an older build | Waited, installed, cleared the data, ran again once: passed |
| `download/sockets.txt` has lines of `awk` errors between the samples | The tester's sampler, for samples with no socket | Counted only the sample lines |

`end-of-part/assembleRelease.txt` and `ios-release-build.txt` were in the folder before this run and are not its outputs.

## Devices

| Device | What was done | Left as |
|---|---|---|
| The two simulators of the tester | Made, used, with the two model files | Deleted. The list of simulators is the same as before (`simulators-before.txt`, `simulators-after.txt`) |
| `Motif_No_Model` | Debug build, release copy, debug build again | Window 1344x2992 and density 480, app data cleared, debug build. Stopped |
| `emulator-5554` | `install -r -t` of the debug APK, `engine-reuse` and `model-benchmark` once each. Nothing cleared or deleted | Running, debug build, the test screen open. It holds the new result files of these two flows |

The files in `models/` of the main checkout were only read and copied with `cp -c`.

## Not verified

- **A real iPhone or iPad,** and an iOS release for the iPhone.
- **A download while another app is in front,** without Wi-Fi, or with an almost full phone.
- **The card "Not enough space" on iOS,** and what the engine does without room.
- **E4B, Qwen2.5 1.5B and Qwen3 1.7B** on iOS in this run.
- **VoiceOver, other languages,** and the swipe from the left edge.
- **A turn of the phone during a run,** and leaving the test screen during a run, on iOS.
- **The digits of the phone in Arabic or Persian** on a device. `ModelTextsTest` 12 covers Android.
- **61 of the 64 new iOS pictures** were not looked at by the tester.

## For later parts

- **The iOS app has no icon.** The home screen shows the empty grid of Xcode (`download/after-terminate.png`).
- **Part 8:** the release build for the iPhone, with the memory of Gradle, from a clean state. The security report saw Gradle run out of 2.6 GiB.
- **With the next change of the rules:** notes 1 and 2 of the security report.
- **A real iPhone:** the download in the background and after iOS ends the app, the time of the file check, the Keychain and the pictures of iOS while the phone is locked.
- **`conventions.md`** has a time for 189 iOS pictures only. With 253, `verifyRoborazziIosSimulatorArm64` took 5 min 46 s after a `check`.
- **Testers:** `sys.boot_completed` is not enough before `adb install` on an emulator that just started.
