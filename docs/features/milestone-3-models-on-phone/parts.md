# Milestone 3 parts

Status: Agreed with the developer on 24 December 2026, together with `plan-part-1.md`.

The brief (`docs/motif.md` section 11) lists eight rows, 3a to 3h. This file keeps their order and cuts them into small pull requests, because the developer asked on 24 December 2026 to split a part when it is large. A pull request stays under about 400 changed lines of code and tests. When one grows past that while it is built, it is cut again and gets a name such as 1b2.

After the first plan was shown, the developer asked on the same day that no model is fixed in the app and that the user chooses one at the start (decisions 8 to 11 of `requirements.md`). That added the "Choose a model" screen: three pull requests in part 4 (4g to 4i), and more work in its last two.

Part 2 was cut into three pull requests when it was planned, on 24 December 2026. The developer chose a card preview and picks inside the comparison page, and the scripts got tests, so one pull request would have come to about 550 lines. While it was built, 2b grew past 400 lines and was cut again into 2b and 2b2, so part 2 has four.

Part 4 was planned on 25 December 2026. The old 4d, the "AI models" screen, would have come to about 800 lines with its tests, so it was cut into 4d, 4d2 and 4d3, and the plan had thirteen pull requests. 4e2 and 4e3 were added on the same day, after the plan was approved, and 4f was cut into 4f and 4f2 while it was built, so part 4 had sixteen. 4k2 was cut from 4k for the headings of the top bars, so part 4 had seventeen. 4k3 was added for a bug found at the end of the part, so it had eighteen. 4k4 was added after the security test of the part, so it had nineteen. 4k5 was added for a known vulnerability in a library, so it had twenty. 4k6 was added after the test report, so it had twenty-one. 4k7 was added after round 2 of the security test, so it had twenty-two, and 4k8 for the same reason, so it has twenty-three.

Part 5 was planned on 25 December 2026. The session with its tests would have come to about 400 lines, and the change of the five use cases to about 450. So the old 5a was cut into 5a and 5b, and the old 5b into 5c and 5d. The old 5c is 5e, and the plan of part 5 had five pull requests. 5f was added after the security test of the part, when the developer asked for its note 1 to be fixed, so part 5 has six.

Part 7 was added on 25 December 2026, after part 5, when the developer asked for more models, for phones with less memory (decisions 19 to 26 of `requirements.md`). It is built before part 6, so that the docs and the final test of the milestone cover it. Its plan had four pull requests: the mark by memory, the candidates in the list, the measurement with its result, and the screens with the longer list. 7e was added after the security test of the part, when the developer asked on 26 December 2026 for its note 1 to be fixed, so part 7 has five. It was built on 25 December 2026, when the developer said "Part 7 first, then part 6". Three of the four candidates stayed in the list (decision 24).

Part 6 was planned on 26 December 2026, after part 7 was built. The first cut gave it two pull requests, the docs and the final test. The developer then asked that four notes of the security reports are fixed before the final test (decision 27 of `requirements.md`): the names of the screens in the release build, a wildcard import that passes the network rule, an exception while the engine closes, and a Delete that is lost when the screen is left. Each fix has its own pull request, and the docs are cut in two, so part 6 had seven. An eighth came during the final test: the security test of the milestone found that the network rules read only Kotlin files under `src/main`, and the developer asked that this is fixed before the last pull request (decision 30). The fix is 6g, and the final test moved to 6h.

The pull requests are named by part and letter, as in Milestone 2. The row names of the brief are not used for them, because part 3 has its own 3a to 3i.

| Row of the brief | Part | Pull requests |
|---|---|---|
| 3a, the list and the pick | 1 | 1a to 1f |
| 3b, E4B measured | 2 | 2a to 2c |
| 3c, states and checks | 3 | 3a |
| 3d, the transfer | 3 | 3b, 3c |
| 3e, the worker | 3 | 3d to 3i |
| 3f, the screen | 4 | 4a to 4f with 4d2, 4d3 and 4f2, 4j, 4k, 4k2, 4k3, 4k4, 4k5, 4k6, 4k7, 4k8 |
| Not in the brief: "Choose a model" | 4 | 4g to 4i |
| 3g, the engine's lifetime | 5 | 5a to 5f |
| Not in the brief: smaller models | 7 | 7a to 7e |
| Not in the brief: four fixes from the security reports | 6 | 6a to 6d |
| Not in the brief: a fix from the security test of the milestone | 6 | 6g |
| 3h, docs and final test | 6 | 6e, 6f and 6h |

## Overview

| Part | Goal | Depends on | Size | Pull requests | Plan | Status |
|---|---|---|---|---|---|---|
| 1. The list and the pick | The app knows a list of models, remembers the picked one, and the engine loads its file | Nothing | M | 6 | `plan-part-1.md` | Done: pull requests #61 to #66 are merged. The reports and a stronger test for T-13 came after the merge, in their own pull request |
| 2. Gemma 4 E4B measured | E4B is measured on the vivo, and the list says what the result means | 1 | S | 4 | `plan-part-2.md` | Done: measured on 24 and 25 December 2026, E4B stays in the list with no mark (decision 14). Pull requests #68 to #71 are merged |
| 3. The download | A background job brings a model file onto the phone, resumes it and checks it. No screen yet | 1 | L | 12 | `plan-part-3.md` | Built, tested and security tested on 25 December 2026: `test-report-part-3.md` and `security-report-part-3.md`, both Ready at `70a257d`. Pull requests #72 to #81, #83 (3k) and #84 (3l) are merged. The reports are in #82, which is merged too. The last question, about the two forms that are left of the endless download, was answered after the six Wi-Fi cuts of part 4: keep as built (`security-report-part-3.md`) |
| 4. The screens | The user is asked to choose a model at the start, reaches the list from Feed, and downloads, stops, picks and deletes a model | 3 | L | 23 | `plan-part-4.md` | Built, tested and security tested on 25 December 2026: `test-report-part-4.md` and `security-report-part-4.md`, both Ready at `4c70dc1`. Pull requests #85 to #108 are merged. The reports of the first rounds are in #106, and the reports after 4k7 and 4k8 are in #109. Both are merged. Three notes of the security report are open (3, 4 and what is left of 6), with questions for the developer |
| 5. The engine's lifetime | The engine loads at the first request, is used again, and closes when nobody needs it | 1, 3 | M | 6 | `plan-part-5.md` | Built, tested and security tested on 25 December 2026: `test-report-part-5.md` and `security-report-part-5.md`, both Ready at `4ec86c5`. Pull requests #110 (5a) to #114 (5e) are merged. The reports of the first round are in #115, and 5f (#116) fixes note 1 of the security report, as the developer asked on 25 December 2026, and holds the reports of the later rounds. Both are merged. Three notes of the security report are open (2, 3 and 4), with one question for the developer |
| 6. Fixes, docs and final test | Five notes of the security reports are fixed, the project docs are right, and the milestone passes on the phone | 2, 4, 5, 7 | M | 8 | `plan-part-6.md` | Built, tested and security tested on 26 December 2026: `test-report.md` and `security-report.md`, both Ready. The flows and the phone ran at `a581aec`, and the automatic checks ran again at `89a1cd9`, the last commit with code, with the same APKs. The plan is in #124, and pull requests #125 (6a) to #130 (6f) are in main. All seven were merged on 26 December 2026. 6g (#131) makes the network rules read every production file, as the developer asked on 26 December 2026 (decision 30). 6h is on top of it and holds the two reports and the numbers in the docs. Notes 2 and 3 of the security report stay notes, and a load that Android freezes is a known gap |
| 7. Smaller models | The list has models for phones with less memory, and the "Recommended" mark follows the memory of the phone | 1, 3, 4, 5 | M | 5 | `plan-part-7.md` | Built, tested and security tested on 25 and 26 December 2026: `test-report-part-7.md` and `security-report-part-7.md`, both Ready at `4ae3b16`. The plan is in #117, which is merged. Pull requests #118 (7a) to #121 (7d) are merged. The reports of the first round are in #122, and 7e (#123) fixes note 1 of the security report, as the developer asked on 26 December 2026, and holds the reports of the second round. Both are merged. Qwen2.5 1.5B, Qwen3 1.7B and Qwen3 0.6B stay in the list, each for phones with 4 GB, and SmolLM2 360M left it (decision 24). Of the three notes of the security report, note 1 is fixed, note 2 is kept by the developer's decision, and note 3 is open with no question |
| 8. Model files in the private folder | A model file is in a folder that only the app can write, so in the release build every ready file is a checked file | 3, 6 | S | 2 | `plan-part-8.md` | Planned and built on 26 December 2026 (decision 34 replaced decision 33). Tested: AC-74 to AC-78 and the changed AC-48 pass, AC-75 as changed by decision 35: it holds while the signing key is private (`test-report-part-8.md`) |

The parts are built one after the other, in this order: 1, 3, 4, 5, 7, 6. Part 8 was planned after the final test and is built last (decision 34). They share `:data:generation`, `:core:testing` and `:app`, so no two of them run at the same time. Part 2 is work on the phone with almost no code. It can be done at any time after part 1 and before part 6, when the developer has the phone free.

Each part is planned just before it is built, because the parts before it change the code it builds on. All seven parts have a plan.

## Pull requests

"Lines" is an estimate of changed code and test lines. Pictures and docs are not counted.

| PR | Branch | What it does | Lines |
|---|---|---|---|
| 1a | `milestone-3/1a-model-list` | The model types, the list with both models as `models.json` in the assets, in the format of the Gallery's list, the code that reads it, a test that pins its values, and the code that finds a model file in `models/`. Nothing uses them yet | 330 |
| 1b | `milestone-3/1b-pick-store` | The contract of the model repository, its fake for tests, and the pick stored in its own DataStore file | 260 |
| 1c | `milestone-3/1c-model-repository` | The repository: the models with their state, the pick, the first ready model picked by itself, a pick that moves when its file is gone | 290 |
| 1d | `milestone-3/1d-benchmark-runs-pick` | The benchmark and the test screen ask the repository for the picked model. The test screen shows its name, and the result file names it | 330 |
| 1e | `milestone-3/1e-engine-loads-path` | The engine loads the path it is given. `MODEL_FILE_NAME`, `/data/local/tmp/motif/` and `ModelFileStatus` are gone. An architecture rule keeps model names inside the list | 220 |
| 1f | `milestone-3/1f-test-screen-pick` | `PickModel`, and a picker on the test screen for the ready models. A new pick closes the engine | 300 |
| 2a | `milestone-3/2a-run-check` | A script that reads the result files of the test screen and says for each run whether it passes the speed gate and the text rules, with its tests. The `chmod` line for a pushed model file in the docs | 260 |
| 2b | `milestone-3/2b-blind-comparison` | A script that makes the page for the blind comparison, with the texts and the color swatches of each recipe and buttons for the picks, with its tests | 378 |
| 2b2 | `milestone-3/2b2-card-and-count` | A small card for each recipe on that page, and the count of the picks, with their tests | 136 |
| 2c | `milestone-3/2c-e4b-result` | The result of the measurement: the new line about E4B in the list, with its test, decision 14 and the measured speed in the docs, and `test-report-part-2.md` | 4 |
| 3a | `milestone-3/3a-download-checks` | The download states and failures, the file check (size and SHA-256), the free-space rule and the memory of the phone | 330 |
| 3b | `milestone-3/3b-transfer` | The transfer with `HttpURLConnection`: a new download, a resume, a server that ignores the range. A small test server in the test code | 350 |
| 3c | `milestone-3/3c-transfer-errors` | A connection that ends early, timeouts, 401, 403, another error, and a partial file that is already complete | 220 |
| 3d | `milestone-3/3d-workmanager-setup` | WorkManager and `hilt-work` in the build. `MotifApplication` gives WorkManager its worker factory. The release build still starts | 80 |
| 3e | `milestone-3/3e-download-worker` | `ModelDownloadWorker`: transfer, check, final name, and its results: done, try again, failed with a reason | 350 |
| 3f | `milestone-3/3f-download-notification` | The notification with progress and Stop, the three permissions, the service type, and a job that goes on when Android refuses the notification | 230 |
| 3g | `milestone-3/3g-download-jobs` | One unique job for each model, only on an unmetered network, with its state as a flow | 280 |
| 3h | `milestone-3/3h-repository-download` | The repository starts and stops a download and shows its state. One download at a time | 300 |
| 3i | `milestone-3/3i-delete-model` | Delete: the engine closes first, both files go, the pick moves. An architecture rule: only the transfer opens a connection | 220 |
| 4a | `milestone-3/4a-progress-bar-icons` | `MotifProgressBar` and two icons in `:core:designsystem` | 160 |
| 4b | `milestone-3/4b-settings-screen` | The two nav keys and the Settings screen with its two sticker cards and its pictures. No button leads to it yet | 290 |
| 4c | `milestone-3/4c-ai-models-viewmodel` | The ViewModel of "AI models" with its state. Nothing on screen changes | 290 |
| 4d | `milestone-3/4d-model-card` | The texts of a model, and the card of a model that is not installed, ready or in use, with Download and Use. No screen shows it yet | 290 |
| 4d2 | `milestone-3/4d2-download-states` | The card of a download and of the four errors, with the progress bar, Stop, Continue and Retry. No screen shows it yet | 260 |
| 4d3 | `milestone-3/4d3-ai-models-screen` | The list of the cards, and the "AI models" screen with its entry. No button leads to it yet | 250 |
| 4e | `milestone-3/4e-feed-opens-settings` | Feed's button opens Settings. The question about notifications at Download. The flows | 230 |
| 4e2 | `milestone-3/4e2-free-up-rounds-up` | The size in "Not enough space. Free up 1.3 GB." rounds up, so that freeing it is enough | 40 |
| 4e3 | `milestone-3/4e3-short-retry-wait` | A download waits 10 seconds before it tries again, and 10 seconds longer after each run. It ends after ten runs in a row without progress, not after five | 79 |
| 4f | `milestone-3/4f-delete-memory-questions` | Delete with its question, and the memory question | 389 |
| 4f2 | `milestone-3/4f2-busy-buttons` | Download, Continue and Retry are off while another model is busy | 85 |
| 4g | `milestone-3/4g-choose-model-rule` | The answer to "Choose a model", stored in the file of the pick, and the rule that says whether the screen shows: no ready model and no answer yet. `DownloadModel`, which stores the answer when a download starts, and two architecture rules. No screen yet | 274 |
| 4h | `milestone-3/4h-choose-model-screen` | The screen: the title, the cards of "AI models", "Not now" and "Open Motif". A started download and a tap on the button store the answer. Nothing opens the screen yet | 382 |
| 4i | `milestone-3/4i-start-with-choice` | `ChooseModelNavKey` and its entry. The app opens on "Choose a model" when the rule says so, and the splash screen stays until it knows. `Navigator` can put one screen in place of another. Every flow and `scripts/frame_times.py` answer the screen, and a new flow shows it once | 257 |
| 4j | `milestone-3/4j-state-pictures` | A picture of every state of a model card in light and dark, the size pictures of "AI models", and the pictures of "Choose a model" | 259 |
| 4k | `milestone-3/4k-touch-screen-reader` | Tests of the touch targets and of what a screen reader gets on the three screens, and the review of the components. Also the color of the bar on "Choose a model" and the size in the delete question | 369 |
| 4k2 | `milestone-3/4k2-top-bar-headings` | The titles of the top bars of Settings, "AI models" and Appearance are headings for a screen reader | 34 |
| 4k3 | `milestone-3/4k3-phone-memory` | The memory of the phone is the size it is sold with, so the memory question names the right size and does not warn when there is enough | 50 |
| 4k4 | `milestone-3/4k4-download-byte-limit` | A download that has loaded more than 3 times the size of its file ends as "Server error" | 170 |
| 4k5 | `milestone-3/4k5-pin-guava` | guava, which the engine brings in, is pinned to a version without a known vulnerability | 8 |
| 4k6 | `milestone-3/4k6-question-buttons` | Tests of the touch size, role and name of the buttons in the two questions of "AI models", and corrections of the documents. The flows of the end of the part ran on the build of 4k5, which is also the build of 4k6, because 4k6 changes no production code. With a model on the emulator: `smoke.yaml`, `slider.yaml`, `slider-ends.yaml`, `blur.yaml`, `appearance.yaml`, `ai-models.yaml` and `model-benchmark.yaml`. Without a model: `choose-model.yaml`, and `smoke.yaml` in the release build. `slider.yaml`, `slider-ends.yaml`, `blur.yaml`, `appearance.yaml` and `ai-models.yaml` passed without a model on the build of 4i, and `appearance.yaml` also on 4k2. `model-benchmark.yaml` needs a model. `test-report-part-4.md` has the numbers | 33 |
| 4k7 | `milestone-3/4k7-reply-limits` | A reply with a `Transfer-Encoding` header is refused, Stop ends the connection at once, and a reply must start within 30 seconds | 190 |
| 4k8 | `milestone-3/4k8-start-without-extras` | The start screen drops the extras of its intent, so an object that another app puts there is never read. Holds the end of the part: all tests again | 49 |
| 5a | `milestone-3/5a-model-session` | `ModelSession`: load at the first request, use again, load again for another model or other settings, and a close that waits for the reply in progress. `ModelEngine.load` takes the model file. Nothing uses the session yet | 302 |
| 5b | `milestone-3/5b-session-closes` | The session closes the engine after 60 seconds without a request, closes after the reply in progress when it is asked to, and closes a model before an action on its file | 222 |
| 5c | `milestone-3/5c-pick-delete-use-session` | `PickModel` and `DeleteModel` close through the session. Delete runs while no request can load the file | 195 |
| 5d | `milestone-3/5d-requests-use-session` | Every request goes through the session: the recipes and the benchmark, which no longer loads and closes the engine itself. An architecture rule: only the session names the engine | 280 |
| 5e | `milestone-3/5e-background-close` | The engine closes when the app goes to the background. A log line for load and close. The test screen says when the model was already loaded, and points to "AI models" when no model is there. A new flow, the run on the emulator, and the end of the part: all tests again | 204 |
| 5f | `milestone-3/5f-engine-rule` | The architecture rule "only the session names the engine" reads every production source folder and Java files and compares whole paths. A second rule: only `LiteRtModelEngine.kt` names the library that runs the models. Gradle runs the rules again for every file that they read. No production code changes | 50 |
| 7a | `milestone-3/7a-recommended-by-memory` | The "Recommended" mark is on the first model of the list that may carry it and fits the memory of the phone. The key `recommended` of the list now means "may be recommended". The recommended card comes first on both screens | 160 |
| 7b | `milestone-3/7b-candidates-in-list` | The four candidates in `models.json`, with a test that pins their values. The architecture rule reads the names of the models from the list, and Gradle runs it again when the list changes. Nothing is measured yet | 166 |
| 7c | `milestone-3/7c-measured-list` | The measurement on the emulators with 4 and 6 GB and on the vivo, and its result in the list: three candidates stay, each with 4 GB, and SmolLM2 360M leaves | 57 |
| 7d | `milestone-3/7d-long-list` | The two screens with the list of five models: tests and pictures of a list that scrolls, the two flows, one real download of Qwen2.5 1.5B on the emulator with 4 GB, and the end of the part: all tests again | 81 |
| 7e | `milestone-3/7e-rule-reads-spaced-keys` | The architecture rule reads every model of the list, also when a key has white space around its colon, and it fails when it reads fewer names than file names. The reports of the second round | 26 |
| 6a | `milestone-3/6a-keep-nav-key-names` | A keep rule holds the names of the nav keys in the release build, so a saved screen can be found again after an update | about 5 |
| 6b | `milestone-3/6b-wildcard-import-rule` | The network rule refuses a wildcard import of the two packages that hold another way to download | about 25 |
| 6c | `milestone-3/6c-engine-close-failure` | An exception while the engine closes does not leave the engine: it is forgotten and the close is logged as failed. A failed start shows its first error | about 70 |
| 6d | `milestone-3/6d-delete-outlives-screen` | A confirmed Delete goes on when the user leaves "AI models" | about 30 |
| 6e | `milestone-3/6e-overview-and-rules` | `docs/project-overview.md` and `.claude/rules/conventions.md` describe the list, the download, the engine's lifetime and the new screens | docs |
| 6f | `milestone-3/6f-brief` | `docs/motif.md`: sections 1, 4.1, 5, 7.1 to 7.3, 11, 12 and 14 | docs |
| 6g | `milestone-3/6g-network-rule-reads-every-source` | The network rules read Java files and every source folder that is not a test folder, as the model rules do | about 40 |
| 6h | `milestone-3/6h-final-test` | All tests again, all flows, the final test on the phone, `test-report.md` and `security-report.md`, and the numbers in the docs | docs |
| 8a | `milestone-3/8a-private-model-folder` | The model files and the free space use the app's private files folder, an architecture rule keeps the external files folder for the benchmark results only, and the docs give the new commands. Built, pull request #134 | about 40 |
| 8b | `milestone-3/8b-private-model-folder-reports` | All tests again, the release build on the emulator, one run on the vivo, `test-report-part-8.md` and `security-report-part-8.md`. Built, on top of 8a | docs |

## Work on a device

| When | Device | What | Needs |
|---|---|---|---|
| 1f | Emulator | The changed flow `model-benchmark.yaml`, once | The E2B file pushed to the emulator with `adb`. It is in `models/` on the computer |
| Part 2 | vivo V2352A | The six measurements of E4B | The developer's OK for the download of 3.49 GB to the computer, the phone, and the developer's eyes for the comparison of 10 pairs |
| After 4e | Emulator | AC-50: the real E2B file, the app closed after about 300 MB | About 300 MB of traffic. The device time is longer than 15 minutes if the network is slow |
| After 4e | vivo V2352A | AC-49: one real download of E2B with the screen off | The developer's OK, the phone, 2.48 GB of traffic. Every install on the vivo needs a tap on the phone |
| 4i | Emulator | AC-57: the new flow `choose-model.yaml` and the five changed flows, each once | An emulator with no model file, so the screen shows. `model-benchmark.yaml` is not changed: with a model on the device the screen does not show |
| 5e | Emulator | AC-32 to AC-34: two runs of the test screen load the model once, the log shows the close 60 seconds after the second run, and a close when the app goes to the background. Every flow once | The emulator with the E2B file, and the second emulator for `choose-model.yaml` |
| 7c | `Motif_No_Model`, with 4 GB and then with 6 GB | AC-62: one run of the test screen for each candidate and each memory size, with the memory of the app and the log | The developer's OK for the download of 3.29 GB to the computer. About 45 minutes of device time |
| 7c | vivo V2352A | AC-62: one run for each candidate that passed on the emulator | The developer's OK and the phone. An install on the vivo needs a tap on the phone |
| 7d | `Motif_No_Model` and `emulator-5554` | AC-66: one real download of the model that is recommended with 4 GB. Every flow once | Up to 1.6 GB of traffic |
| 6h | `emulator-5554` and `Motif_No_Model` | Every flow once with the debug build, seven flows with the release build, and AC-69: the screen that comes back after Android ended the process | About 25 minutes of device time |
| 6h | vivo V2352A | AC-40 to AC-45 in two blocks, the debug build and then the release build, and the points that the security reports left for the phone | The developer's OK and the phone: four installs with a tap each, about 3.2 GB of traffic, about 90 minutes. The first uninstall deletes the five model files on the phone |
| 8a | `emulator-5554` | AC-76 and AC-77: the E2B file in the old place is not Ready, it is moved into the private folder with `adb`, then it is Ready and the engine loads it | The developer's OK for the move of the file on the emulator that is never cleared. 2.5 GB of free space for a moment |
| 8b | `Motif_No_Model` | AC-74 and AC-75: a download of 343 MB in the release build, and `adb` is refused at the private folder. Every flow once | 343 MB of traffic |
| 8b | vivo V2352A | The two model files moved into the private folder, and one run of the test screen on the GPU | The developer's OK and the phone. One install with a tap |

If AC-49 shows that the vivo stops the job so often that the download cannot finish with the screen off, work stops there, and the developer decides about a user-initiated data transfer job. Only `:data:generation` would change, because the screens talk to the repository and not to the job.

## Part 1: The list and the pick

Goal: the app knows a list of models, remembers the picked one, and the engine loads the file of the picked model.

Build:
- The types `ModelId`, `ModelInfo`, `ModelState` (not installed, ready), `ModelItem` and `ModelFile`, and the contract `ModelRepository` in `:domain:generation`.
- The list with Gemma 4 E2B and Gemma 4 E4B as `models.json` in the assets of `:data:generation`, with a test that pins every value.
- The file lookup: a file in `models/` with a name of the list and the exact size of the list is ready.
- The pick in its own Preferences DataStore file. The first ready model is picked by itself. Only a ready model can be picked. A pick whose file is gone moves to another ready model.
- `ModelEngine.load` takes the path of the file. `MODEL_FILE_NAME`, `DEVELOPMENT_MODEL_DIR` and `ModelFileStatus` go away.
- `RunModelBenchmark` runs the picked model and names it in its result file.
- `PickModel`: the pick changes, then the engine closes. Part 5 proves that a reply in progress ends first.
- The test screen shows the picked model and a picker for the ready ones. `FakeModelRepository` in `:core:testing`.
- An architecture rule: only the list names a model or a model file.

Leave out:
- Every download state and Delete (part 3).
- The "AI models" screen and "Choose a model" (part 4). The test screen keeps its `adb push` text until part 5.
- Loading at the first request and the 60 seconds (part 5). The benchmark still loads the engine itself and closes it at the end of a run.

Touches: `:domain:generation`, `:data:generation`, `:core:testing`, `:core:designsystem` (`ChoiceButtons`), `:feature:benchmark:impl`, `:architecture-tests`, `.maestro/model-benchmark.yaml`.

Completes: AC-1, AC-2, AC-3, AC-4, AC-5, AC-37, AC-48. It builds the first half of AC-6 (the pick moves when its file is gone), AC-7 (a new pick closes the engine) and AC-36 (the test screen names and picks the model).

Hidden by: nothing to hide. The test screen shows in debug builds only.

Done when: `./gradlew check` passes. On the emulator with the E2B file pushed, the test screen names "Gemma 4 E2B" and a run passes.

Different from the brief: `/data/local/tmp/motif/` goes away here and not with the engine's lifetime. The new file lookup would otherwise carry a second folder through 20 pull requests.

## Part 2: Gemma 4 E4B measured

Goal: E4B is measured on the vivo against E2B, and the list says what the result means.

Build:
- The E4B file on the vivo, pushed with `adb`.
- The six measurements of "Measuring E4B" in the brief: speed and valid recipes, correct text, memory, loading, multi-token prediction, better recipes.
- A script that reads the saved replies: every color is `#RRGGBB`, and no run has more than 2 repairs. It also checks the speed gate of each run.
- A script that makes one page for the blind comparison: the E2B and the E4B recipe of each of the 10 requests side by side, with their texts, their colors as swatches and a small card drawn with these colors, in a random order and without the model names. The developer picks in the page and pastes one line of picks. The key is in a second file, and the script counts the picks with it.
- The `chmod 2775` line for a `models` folder made with `adb`, in `docs/project-overview.md` (the question of part 1, answered by the developer on 24 December 2026). The app makes the folder itself in part 3.
- The result in the list, by decision 2: recommended, or "Slow on this phone", or off the list. The result is decision 14: E4B stays second, with no mark and the line "Larger model, slower".
- The size of the engine's cache, for the free-space margin of decision 5. The cache of E4B is about 17 MB, far below 400 MB, so the margin of 500 MB stays.
- `test-report-part-2.md` with every number.

Leave out: a change to the prompt, the parser or the 10 requests. One round of changes is allowed if a run is too slow or runs out of memory: first multi-token prediction, then `maxNumTokens` at 2048.

Touches: `scripts/`, the list in `:data:generation`, `docs/`, `.claude/rules/conventions.md`.

Completes: AC-38, AC-39.

Hidden by: nothing to hide.

Done when: the test report holds the six results, and the list and its test match them.

## Part 3: The download

Goal: a background job brings a model file onto the phone over Wi-Fi, goes on after a stop, and checks the file before it gets its final name. No screen uses it yet.

Build:
- The states waiting for Wi-Fi, downloading, checking and failed, and the failures no space, no access, check failed and server error.
- The file check: size, then SHA-256. The free-space rule: the missing bytes plus 500 MB. The memory of the phone.
- The transfer with `HttpURLConnection`: a partial file, `Range`, `Accept-Encoding: identity`, 206 and 200, timeouts. Tests against a small server in the test code, never against Hugging Face.
- WorkManager and `hilt-work`. `ModelDownloadWorker`: transfer, check, final name. A lost connection means "try again", a refusal or a failed check means "failed".
- The notification with progress and Stop, the permissions `INTERNET`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_DATA_SYNC` and `POST_NOTIFICATIONS`, and the service type `dataSync`.
- One unique job for each model, on an unmetered network only. One download at a time.
- `ModelRepository` gets `download`, `stop` and `delete`. `DeleteModel` closes the engine first.
- An architecture rule: only the transfer opens a network connection.

Leave out:
- Every screen, the question about notifications and the memory question (part 4).
- A run on a device. No button starts a download before part 4.

Touches: `:domain:generation`, `:data:generation`, `:core:testing`, `:app` (`MotifApplication`, the manifest), `gradle/libs.versions.toml`, `build-logic`, `:architecture-tests`.

Completes: AC-6, AC-8, AC-9, AC-14, AC-16, AC-17, AC-18, AC-19. Until part 4, only tests show AC-14 and AC-16.

Hidden by: no screen and no button calls the download.

Done when: `./gradlew check` and `./gradlew assembleRelease` pass, and the release build starts on the emulator.

## Part 4: The screens

Goal: the user is asked to choose a model when the app starts with none, reaches the list of models from Feed, and downloads, stops, continues, picks and deletes a model.

Build:
- `MotifProgressBar` and the icons `Settings` and `Model` in `:core:designsystem`.
- `SettingsNavKey` and `AiModelsNavKey`. The Settings screen with two sticker cards.
- The "AI models" screen of `design.md`: a card for each model, every state, the mark and the note, the two questions.
- Feed's button opens Settings. The flow `appearance.yaml` goes through Settings, and a new flow opens "AI models".
- The question about notifications at the tap on Download.
- After 4e, the two runs on a device: AC-50 on the emulator and AC-49 on the vivo.
- "Choose a model" (`design.md`): the answer stored in the file of the pick, the rule that says whether the screen shows, `ChooseModelNavKey`, and the screen with the cards of "AI models" and one button at the bottom.
- The start of the app: `:app` waits with the splash screen until it knows the first screen, then opens on "Choose a model" or on Feed. "Not now" and "Open Motif" put Feed in its place.
- A shared sub-flow that taps "Not now" when it is there, used by the five flows that start in Feed, and the same step in `scripts/frame_times.py`. A new flow `choose-model.yaml`.
- Pictures of every state in light and dark, the size pictures, the tests of touch targets and of what a screen reader gets, for all three screens.

Leave out:
- The text of the test screen that points to "AI models" (part 5).
- Onboarding (Milestone 5), which will open "Choose a model" as its last step.

Touches: `:core:designsystem`, `:core:navigation`, `:feature:settings:api` and `impl`, `:feature:feed:impl`, `:domain:generation`, `:data:generation`, `:core:testing`, `:app` (`MotifApp.kt`, `MainActivity`, `MainViewModel`), `.maestro/`, `scripts/frame_times.py`.

Completes: AC-10, AC-11, AC-12, AC-13, AC-15, AC-20 to AC-31, AC-49, AC-50, AC-51 to AC-60.

Hidden by: Settings and "AI models" are not linked from Feed until 4e. From 4e on, every button that shows also works. Delete and the memory question come with 4f. Nothing opens "Choose a model" until 4i.

Done when: `./gradlew check` passes, the flows pass on the emulator, a new install on the emulator opens on "Choose a model", and the two runs of AC-49 and AC-50 are in the test report of the part.

## Part 5: The engine's lifetime

Goal: the engine loads at the first request, is used again for the next ones, and closes when nobody needs it.

Build:
- `ModelSession` in `:domain:generation`: it loads the picked model at the first request, uses the loaded engine again, loads again when the picked model or the load settings differ, and closes after 60 seconds without a request.
- `GenerateRecipe`, `GenerateRecipeBatch`, `RunModelBenchmark`, `PickModel` and `DeleteModel` use the session and no longer the engine itself.
- `MainActivity` tells the session when the app goes to the background.
- A request with no ready model fails with "model missing". The test screen then points to "AI models".
- One log line when the engine loads and one when it closes, with the name of the model and nothing else.

Leave out: the order of requests in a queue, and picture input (later milestones).

Touches: `:domain:generation`, `:data:generation` (the engine and the result file), `:core:testing`, `:feature:benchmark:impl`, `:app` (`MainActivity`, `MainViewModel`), `:architecture-tests`, `.maestro/`.

Completes: AC-7, AC-32, AC-33, AC-34, AC-35, AC-36. AC-7 is here because only the session can show in a unit test that a reply in progress ends before the engine closes.

Hidden by: nothing to hide.

Done when: `./gradlew check` passes. On the emulator, two runs of the test screen within 60 seconds load the model once, and the log shows the close 60 seconds after the second run.

## Part 6: Fixes, docs and final test

Goal: four notes of the security reports are fixed, the project docs are right, and the milestone passes its final test on the phone.

Build:
- A keep rule for the names of the nav keys in the release build (AC-69).
- The network rule refuses a wildcard import of `com.google.ai.edge.litertlm` and `android.app` (AC-70).
- An exception while the engine closes does not leave `LiteRtModelEngine` (AC-71).
- A confirmed Delete goes on when the screen is left (AC-72).
- The network rules read Java files and every source folder that is not a test folder (AC-73).
- `docs/project-overview.md`, `docs/motif.md` and `.claude/rules/conventions.md` describe what was built.
- `docs/motif.md` 4.1: onboarding ends with "Choose a model", in place of the offer "Turn on AI designs" for one model (decision 10).
- `docs/motif.md` section 11: the list is `models.json` in the format of the Gallery's list (decisions 12 and 13), and sections 1, 7.3 and 11 name the five models with their measured values (AC-68).
- Every unit, screenshot and architecture test again from scratch, and every flow on the emulators, seven of them also with the release build.
- On the vivo: a new install with no pushed file, which opens on "Choose a model", a real download from there with the screen off, one stop halfway, a second model, the pick after a restart, the benchmark in airplane mode, and the engine closed after 60 seconds. Then the release build with R8, and a test copy of it for the test screen (decision 29).
- `test-report.md` and `security-report.md`.

Leave out:
- Milestone 4.
- A time limit for a reply (decision 27).
- A "Deleting" state on a card.

Touches: `app/src/main/keepRules/rules.keep`, `:architecture-tests`, `:data:generation` (the engine), `:domain:generation` (`DeleteModel`), `docs/`, `.claude/rules/conventions.md`.

Completes: AC-40 to AC-47, the second half of AC-68, and AC-69 to AC-73.

Hidden by: nothing to hide.

Done when: the test report has a result for every acceptance criterion, and the security report has no open must-fix problem.

## Part 7: Smaller models

Goal: the list has models for phones with less memory, each one measured, and the "Recommended" mark is on the model that fits the memory of the phone.

Build:
- The mark by memory: the first model of the list that may be recommended and whose memory is not above the memory of the phone carries the mark. No model fits: no mark. The recommended card comes first on "Choose a model" and "AI models".
- The four candidates of decision 19 in `models.json`: Qwen2.5 1.5B, Qwen3 1.7B, SmolLM2 360M and Qwen3 0.6B, pinned by revision and SHA-256.
- The architecture rule of AC-2 reads the names and file names of the list, so it knows every model without a change.
- The measurement: each candidate once on the emulator with 4 GB, once with 6 GB, and once on the vivo, with the benchmark, the prompt and the 10 requests of today.
- The result in the list, by decisions 2, 14 and 20: a candidate with wrong text, thinking text, fewer than 8 valid recipes or a memory kill leaves the list. The others stay, with 4 or 6 GB as their memory, and with "Slow on this phone" when the vivo needs 15 seconds or more for a recipe.
- Tests and pictures of both screens with the longer list, the two flows, and one real download of a small model on the emulator with 4 GB.
- `test-report-part-7.md` and `security-report-part-7.md`.

Leave out:
- A prompt, a parser or settings of its own for one model. A model that needs them is not listed.
- Gemma 3 1B and every other model that needs a login.
- A note on a card other than "Slow on this phone", and a filter or a search in the list.
- `docs/motif.md` and `docs/project-overview.md` (part 6, AC-68).

Touches: `:domain:generation`, `:data:generation` (the list, the catalog, the repository), `:core:testing`, `:feature:settings:impl`, `:architecture-tests`, `.maestro/`.

Completes: AC-61 to AC-67, and the first half of AC-68. It changes AC-1 and AC-27. The second half of AC-68, the brief, is part 6.

Hidden by: nothing to hide. From 7b to 7c the list shows candidates that are not measured yet. The developer is the only user, and the stack is merged as one.

Done when: `./gradlew check` passes, the test report holds the three runs of every candidate, the list and its test match them, and on the emulator with 4 GB a small model is recommended, downloads and writes recipes. If no candidate passes, the list stays at two models, and the part ends with the mark by memory and the report.

## Part 8: Model files in the private folder

Planned on 26 December 2026, after the final test of the milestone, first for Milestone 6 (decision 33). The developer then asked to build it at once (decision 34).

Built on 26 December 2026 in two pull requests: 8a with the code, the rule and the docs, and 8b with the checks from scratch, the device runs and both reports. `test-report-part-8.md`: AC-74, AC-76, AC-77, AC-78 and the changed AC-48 pass. AC-75 holds for every direct try with `adb`. Its last sentence did not hold with the signing key of today, so the developer changed it: it holds while the signing key is private (decision 35). `security-report-part-8.md`: no must-fix problem, and one should-fix, which is the same point: the folder is closed only while the signing key is private, and the release build of today has the fake key of the repository. The files on `emulator-5554` and on the vivo are moved.

Goal: a model file is in a folder that only the app can write. In the release build a file gets there only through the download job, after its size and its SHA-256 match. This closes the first part of note P7-3 of `security-report.md`, while the signing key is private (decision 35).

Build:
- `ModelFiles` and `DownloadSpace` use the app's private files folder in place of the external files folder.
- An architecture rule: only the file for the benchmark results names the external files folder.
- The docs: where the files are, the commands that copy a file in the debug build, and the rule for a new checksum.
- The files on the three devices of the developer are moved with `adb`, once.
- `test-report-part-8.md` and `security-report-part-8.md`.

Leave out:
- A SHA-256 check of a copied file. In the debug build the name and the exact size are enough, as today (decision 6).
- Code that moves old files. The app is not released.
- An engine in its own process, and a signature on a model file. The other two parts of P7-3 stay notes.
- The benchmark results. They stay in the external files folder.

Touches: `:data:generation`, `:architecture-tests`, `docs/`, `.claude/rules/conventions.md`.

Completes: AC-74 to AC-78. It changes the place of AC-48.

Hidden by: nothing to hide. After the update a file in the old place is not Ready any more, on the developer's devices only.

Done when: `./gradlew check` passes, in the release build on the emulator `adb` is refused at the models folder, a downloaded model is Ready there, and on `emulator-5554` the moved E2B file is Ready and the engine loads it.
