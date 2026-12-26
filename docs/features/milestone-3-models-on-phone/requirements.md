# Milestone 3: the models on the phone

Status: Clarified

## Summary

Today the model file gets onto the phone with `adb`, its name is fixed in the code, and only the test screen of Milestone 0 loads it. After this milestone the app does all of it itself. A new install has no model: none is in the APK, and none is picked. When the app starts and no model is ready, a "Choose a model" screen asks the user to choose one. Settings gets an "AI models" screen with the same list of models. The user downloads one or more of them over Wi-Fi and picks the one to use. The app checks each download before it uses it, loads the picked model at the first request, and closes it when nobody needs it.

It is for the developer, who is the app's only user. The developer asked for it on 24 December 2026 and chose a list of models over one fixed model. The way of working comes from Google's AI Edge Gallery (commit `8f9a716`). The brief is `docs/motif.md` section 11, "Milestone 3".

The milestone comes this early so that onboarding (Milestone 5) and Create (Milestone 6) find it done. Onboarding will end with the "Choose a model" screen of this milestone (decision 10). No screen of this milestone generates a design. Only the test screen asks the model for recipes.

On 25 December 2026, after part 5, the developer asked for more models: two are too few, and the list has nothing for an older phone with less memory. Part 7 measures four smaller models that need no login, keeps those that pass in the list, and puts the "Recommended" mark on the model that fits the memory of the phone (decisions 19 to 26, AC-61 to AC-68). Three of the four stayed: Qwen2.5 1.5B, Qwen3 1.7B and Qwen3 0.6B (decision 24).

On 26 December 2026, before the final test, the developer asked that part 6 also fixes four notes of the security reports: the names of the screens in the release build, a wildcard import that passes the network rule, an exception while the engine closes, and a Delete that is lost when the screen is left (decision 27, AC-69 to AC-72). Decision 28 says how the final test on the phone gets its models, and decision 29 how it reaches the test screen in the release build.

On the same day the security test of the milestone found that the network rules read only Kotlin files under `src/main`. The developer asked that this is fixed before the last pull request (decision 30, AC-73). Decision 31 closes the question about the old commits on GitHub.

## Flow

Main path:

1. The user opens the app after a new install. No model is ready, so the first screen is "Choose a model", in place of Feed. It shows each model with its name, its size, its state and one line about what it is good for. One model is marked as recommended: the best one that fits the memory of this phone (decision 22). Nothing has been downloaded, and nothing is chosen for the user.
2. The user taps Download on a model. On Android 13 and later the app asks for the notification permission, if it does not have it.
3. The app checks the free space and the memory of the phone, then starts a background job. The row shows the progress, and so does a notification. The button at the bottom of the screen changes from "Not now" to "Open Motif". The user can stay, go on to Feed, or leave the app.
4. When all bytes are there, the row shows "Checking". The app compares the size and the SHA-256 of the file with the list. Then the file gets its final name and the row shows "Ready".
5. The first model that is ready is picked by itself. With two ready models, the user taps the other one to pick it.
6. Later the user reaches the same list from Feed, through Settings and "AI models". There the user downloads a second model, stops and continues a download, picks and deletes.
7. On the test screen, the first run loads the picked model. Later runs use the loaded model again. After 60 seconds without a request, or when the app goes to the background, the model leaves the memory.

Other paths:

- **Not now:** the user taps "Not now" on "Choose a model". Feed opens, and the app works without a model. The screen does not show again by itself. The offer stays in Settings, under "AI models".
- **The app is closed on "Choose a model" with no answer:** the next start shows the screen again. The back button of Android leaves the app and is no answer.
- **A model is ready when the app starts:** "Choose a model" does not show.
- **Too little free space:** the row says how much is missing, and no download starts. On "Choose a model" this is no answer, and the screen stays.
- **Less memory than the model asks for:** the app warns, and the user can go on or cancel.
- **No Wi-Fi:** the row shows "Waiting for Wi-Fi". The download starts when an unmetered network is there. It never uses mobile data.
- **The connection drops, the app is closed, or Android stops the job:** the next run goes on from the bytes that are already saved.
- **Stop:** the user taps Stop. The partial file stays. The row offers Continue and Delete.
- **The file check fails:** the app deletes the file and shows an error with Retry.
- **The server refuses (401 or 403) or answers with another error:** the row shows the error with Retry.
- **The notification permission is denied:** the download runs, and only the screen shows the progress.
- **Another model while one downloads:** its Download button is off.
- **Delete:** the app asks first. Then it closes the model if it is loaded, and removes the file and any partial file. If it was the picked model, another ready model is picked. With none left, the app has no model again.
- **A new pick while a recipe is written:** the recipe is finished with the old model. Then the old model closes, and the next request loads the new one.
- **No model is ready:** the test screen says so and points to "AI models".
- **Restart:** the pick, the ready files and the partial files are found again. A download that was running goes on.
- **A file pushed with `adb`:** a file in `models/` with a name and the exact size of the list shows as Ready, with no download. Since part 8 the place is `files/models` in the app's private folder, and the file is copied with `adb shell run-as` (AC-76).
- **A model that is slow on the test phone:** its row carries the note "Slow on this phone". It can still be downloaded and picked.
- **A phone with little memory:** the "Recommended" mark is on a smaller model. A larger model can still be downloaded, after the memory warning. On a phone with less memory than every model asks for, no model is marked.

## Acceptance criteria

The list and the pick:

- **AC-1** Given the app, then the list holds Gemma 4 E2B and Gemma 4 E4B with the repository, revision, file name, size, SHA-256 and memory of the table in `docs/motif.md` section 11, and exactly one model is recommended. A unit test pins the values. Decision 2 can take E4B off the list. (Changed by part 7: the list also holds the smaller models of AC-63, and which model carries the mark depends on the phone, AC-64.)
- **AC-2** Given the code, then `MODEL_FILE_NAME` is gone, and no production code outside the list names a model, a model file or a model size.
- **AC-3** Given no model is picked, when a model becomes ready, then it is picked.
- **AC-4** Given a model that is not ready, when the app is asked to pick it, then the pick does not change.
- **AC-5** Given a pick, when the app is closed and opened again, then the same model is picked.
- **AC-6** Given the picked model is deleted and another model is ready, then that one is picked. Given none is ready, then no model is picked.
- **AC-7** Given two ready models and a loaded engine, when the user picks the other model, then a reply in progress ends with the old model, the engine closes, and the next request loads the new model. At no time are two engines open.
- **AC-48** Given a file in the private models folder that was not downloaded by the app (since part 8 this needs a build that `adb` can open with `run-as`, which is the debug build, see AC-75 and AC-76; before part 8 the place was `models/` in the external files folder), with a file name of the list, then it is Ready when its size is exactly the size of the list. With another size it is never given to the engine.

The download:

- **AC-8** Given a start of the app and any use of it without a tap on Download or Continue, then the app opens no network connection. Only the download code can open one, and only to `https://huggingface.co` and the hosts it redirects to.
- **AC-9** Given the merged manifest of the release build, then the permissions this milestone adds are `INTERNET`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_DATA_SYNC` and `POST_NOTIFICATIONS`, plus those that WorkManager declares for itself. The security report lists every permission.
- **AC-10** Given less free space than the missing bytes of the file plus 500 MB, when the user taps Download, then no job starts and the row says how much space is missing.
- **AC-11** Given a phone with less memory than the model asks for, when the user taps Download, then a warning names both numbers, and the download starts only after the user confirms.
- **AC-12** Given the user taps Download with enough space, then one unique background job for this model starts, and the row shows the saved bytes of the total and a progress bar. A second tap starts no second job.
- **AC-13** Given no unmetered network, then the row shows "Waiting for Wi-Fi", no byte is loaded over a metered network, and the download starts by itself when an unmetered network is there.
- **AC-14** Given a download in progress, then a notification shows its progress, and the download goes on when the user leaves the app or the screen turns off.
- **AC-15** Given the app runs on Android 13 or later without the notification permission, when the user taps Download, then it asks for it. Given the user says no, then the download still runs and the row shows the progress.
- **AC-16** Given Android refuses the foreground notification because the job starts in the background, then the job goes on without it and does not fail.
- **AC-17** Given a partial file of N bytes, when the download runs again, then the request asks for the bytes from N on, with `Accept-Encoding: identity`. Given the reply is 206 with a range that starts at N, then the new bytes are added to the partial file. Given the reply is 200, then the file is written again from its first byte.
- **AC-18** Given the connection ends before the last byte, then the saved bytes stay, and the job tries again by itself from them. Decision 15 sets a limit: the tenth run in a row without progress ends the job as "Server error". The saved bytes stay then too.
- **AC-19** Given a download has saved all bytes, then the app compares the size and the SHA-256 with the list. Only when both match does the file get its final name and the state Ready.
- **AC-20** Given the size or the SHA-256 of a download does not match, then the app deletes the file, the state is "Check failed" with Retry, and the engine is never given this file.
- **AC-21** Given the server replies 401 or 403, then the state is "No access" with Retry, and the partial file stays.
- **AC-22** Given one model is downloading, waiting for Wi-Fi or being checked, then Download and Continue are off for every other model.
- **AC-23** Given a download in progress, when the user taps Stop, then the job ends, the partial file stays, and the row offers Continue and Delete with the saved bytes.
- **AC-24** Given a model with a file or a partial file, when the user taps Delete and confirms, then both files are removed and the engine is closed first if it has this model loaded. Given the user cancels, then nothing changes.
- **AC-25** Given the app was closed while a download ran, when it is opened again, then the row shows the true state of that download, and a stopped or failed download can go on from its saved bytes.
- **AC-50** Given the emulator and the real E2B file from Hugging Face, when the app is closed after about 300 MB, then the download goes on from the saved bytes. The run ends with Stop and Delete. Evidence: the size of the partial file before and after.
- **AC-49** Given the app can start a download, then one real download of E2B runs on the vivo V2352A with the screen off, before the rest of the "AI models" screen is built. The report says whether it finished, how long it took, and how often and why Android stopped the job. If the download cannot finish with the screen off, work stops and the developer decides about another kind of job.
- **AC-58** Given a download job, then it counts the bytes it receives from the server over all its runs, also in a run that Android stops and also when a reply 200 writes the file again. Given Android kills the process during a run, then the bytes of that run are not counted, because the run can't save anything. Given the count is above 3 times the size of the file and the file is not complete, when a run is cut or a next run starts, then the job ends as "Server error" with Retry, does not try again by itself, and the saved bytes stay. Given a new tap on Download, Continue or Retry, then a new job starts and its count starts at 0. Decision 16 gives the reason.
- **AC-59** Given a download, when the reply has a `Transfer-Encoding` header, then it is a server error, also with the right length (a reply 401 or 403 stays "No access", AC-21), and no byte of it is saved. Given a download that waits for a reply or for its next bytes, when it is stopped, then the connection ends at once and the saved bytes stay. Given a request, when the reply has not started within 30 seconds, all redirects included, then the connection ends, and the run counts as a run without progress (AC-18). Decision 17 gives the reasons.

Choose a model:

- **AC-51** Given a start of the app with no ready model and no answer yet, then the first screen is "Choose a model", and Feed does not show before it. Given the app is closed on it with no answer, then it shows again at the next start.
- **AC-52** Given "Choose a model", then it shows every model of the list with the card of "AI models": the same texts, states, buttons and questions. No model is chosen for the user, and AC-8 holds: no connection opens before a tap on Download.
- **AC-53** Given the user taps "Not now", then Feed opens in place of the screen, and Back from Feed does not lead to it. At every later start the first screen is Feed, also with no ready model.
- **AC-54** Given the user taps Download on a card and the download runs or waits for Wi-Fi, then the question counts as answered, and the button at the bottom reads "Open Motif". A tap on it opens Feed, and the download goes on. Given the download does not start, because of too little space or a Cancel in the memory question, then the question is not answered.
- **AC-55** Given a start of the app with at least one ready model, then "Choose a model" does not show.
- **AC-56** Given "Choose a model" at 412 dp wide in light and in dark mode, at 360 dp wide, at 915 x 412 landscape and at 200% font size, then no text or control is cut, and the button at the bottom stays in view. Every control has at least 48 x 48 dp to the touch, and a test reads the title as a heading and the name and the role of the button at the bottom.
- **AC-57** Given the emulator with a new install and no model, when the new flow runs, then "Choose a model" shows, "Not now" opens Feed, and after a restart Feed is the first screen. Every other flow answers the screen when it shows, and passes with and without a model on the device.

The screens:

- **AC-26** Given Feed, when the user taps the Settings button, then a Settings screen opens with two rows, Appearance and AI models, and each row opens its screen. Back leads from each screen to the one before.
- **AC-27** Given the "AI models" screen, then each model shows its name, its size in GB, its state and one line about what it is good for. The recommended model (from part 7 on, the model of AC-64) carries a "Recommended" mark, a slow model carries the note "Slow on this phone", and the picked model is marked by more than color.
- **AC-28** Given each state of a model (not installed, partial file, waiting for Wi-Fi, downloading, checking, ready, ready and picked, each of the four errors, and a model with the note), then a screenshot test holds the row in light and in dark mode.
- **AC-29** Given the "AI models" screen at 360, 412, 600, 840, 1280 and 1600 dp wide, at 915 x 412 landscape and at 200% font size, in light and in dark mode, then no text or control is cut. Given Settings at 412 dp and at 200% font size, then the same holds.
- **AC-30** Given Settings and "AI models", then every control has at least 48 x 48 dp to the touch, and a test reads the name, the role and the state of each control as a screen reader gets them.
- **AC-31** Given both screens, then they are built from Material components and the shared components of `:core:designsystem`, take every color from the theme and every text from string resources, and `design.md` names the component of each control.

The engine:

- **AC-32** Given a ready and picked model and no loaded engine, when a request comes, then the engine loads this model and answers. Given a second request within 60 seconds, then no second load happens.
- **AC-33** Given a loaded engine, when 60 seconds pass without a request, then the engine closes. A unit test with virtual time shows it.
- **AC-34** Given a loaded engine, when the app goes to the background, then the engine closes after the reply in progress, if there is one.
- **AC-35** Given no model is ready, when a request comes, then it fails with "model missing" and nothing is loaded.
- **AC-36** Given the test screen, then it shows the name of the picked model, lets the developer pick among the ready models, and loads the engine the same way as every other request. Its result file names the model that ran.
- **AC-37** Given the code, then `/data/local/tmp/motif/` is no longer read. A model file is only looked for in `models/` of the app's external files folder. Since part 8 it is `models/` of the app's private files folder (AC-74).

Gemma 4 E4B:

- **AC-38** Given the vivo V2352A with the E4B file, then the six measurements of "Measuring E4B" in `docs/motif.md` section 11 are made, and their numbers are in the test report.
- **AC-39** Given the result of AC-38, then the list follows decision 2. E4B passes all six: E4B is recommended. E4B is only too slow: it stays with the note "Slow on this phone", and E2B is recommended. E4B writes wrong text or Android kills the app for memory: E4B leaves the list. E4B is only not better than E2B: it stays without a note, and E2B is recommended. Decision 14 says how the result was read: a color in another notation, which the app replaces with the default color of the template, is not "wrong text".

Smaller models (part 7):

- **AC-61** Given the four candidates of decision 19, then each one is in `models.json` with the repository, revision, file name, size and SHA-256 of the table "The candidates" in "Feasibility", and a unit test pins the values. Given the file of a candidate on the computer, then its size and its SHA-256 are those of the list.
- **AC-62** Given a candidate, then it is measured with the benchmark of the test screen, with the same prompt and the same 10 requests as every model: one run on the emulator with 4 GB of memory, one run on the emulator with 6 GB, and one run on the vivo V2352A. For each run the test report holds the backend, the valid recipes of 10, the repairs, the slowest recipe, the memory of the app during the run, and whether Android killed the app. `scripts/check_runs.py` checks each saved run, and the tester reads the saved replies for garbled words and for thinking text. The speed rule of the script counts on the vivo only (AC-63). The report puts a run of Gemma 4 E2B on an emulator with 4 GB next to them, from the saved runs of part 5.
- **AC-63** Given the results of AC-62, then the list follows decision 2, as decision 20 says:
    - A candidate stays in the list when, on the emulator with 6 GB, Android does not kill the app, at least 8 of 10 recipes are valid, no word is garbled and no reply holds thinking text. Otherwise it leaves the list.
    - Its memory in the list is 4 GB when all of this also holds on the emulator with 4 GB. Otherwise it is 6 GB.
    - It carries the note "Slow on this phone", and can't be recommended, when a recipe on the vivo takes 15 seconds or more.
- **AC-64** Given a phone, then at most one card carries the "Recommended" mark: the first model, in the order of the list, that the list allows to be recommended and whose memory is not above the memory of the phone, read as for AC-11. Given no model fits, then no card carries the mark. A unit test shows phones with 12, 8, 6, 4 and 3 GB. Gemma 4 E2B carries the mark from 8 GB on, and Gemma 4 E4B never does (decision 14). The mark is the same on "Choose a model" and on "AI models".
- **AC-65** Given the list after the measurement, then its order is Gemma 4 E2B, Gemma 4 E4B, and then the smaller models from the largest file to the smallest. Each smaller model has one line that says for which phones it is. Given a phone where the recommended model is not the first of the list, then both screens show its card first, and the other cards keep the order of the list.
- **AC-66** Given the emulator with 4 GB of memory and a new install, when Download is tapped on the model that is recommended there, then the real download from Hugging Face makes it ready, it is picked, and a run of the test screen names it.
- **AC-67** Given the list with all its models, then "Choose a model" and "AI models" show every card by scrolling, AC-29 and AC-56 still hold, and the button at the bottom of "Choose a model" stays in view. The flows `ai-models.yaml` and `choose-model.yaml` pass with the longer list.
- **AC-68** Given the code, then AC-2 holds for the smaller models too: no production code outside the list names one of them or its file, and the architecture rule knows their names. Given the end of the milestone (AC-47), then `docs/motif.md` says in sections 1, 7.3 and 11 that the list is no longer only Gemma 4, with the measured values of every model that stays.

Fixes before the final test (part 6):

- **AC-69** Given the release build, then R8 keeps the name of every class that is a nav key: `mapping.txt` maps each of them to its own name. Given the release build and an open screen other than the first one, when Android ends the process in the background and the app is opened again, then that screen shows again.
- **AC-70** Given a production file with `import com.google.ai.edge.litertlm.*` or `import android.app.*`, then the architecture tests fail and name the file. Such an import would hide `ModelSync`, `RangeFetcher` or `DownloadManager` from the rule behind AC-8. No file of today has one.
- **AC-71** Given the library throws a `RuntimeException` while the engine closes, then no exception leaves `LiteRtModelEngine`: the engine is forgotten, the log says that the close failed, and the next request loads again. Given an engine fails to start and its close throws too, then the failed load reports the first error, not the error of the close.
- **AC-72** Given the user confirmed Delete on "AI models" and the delete still waits for the engine, when the screen is left, then the model is closed and deleted all the same. Given the process ends during the wait, then the file stays, as today.
- **AC-73** Given a production file in Java, or a production file in a source folder other than `src/main`, such as `src/debug` or `src/release`, when it names a network library or another way to download, or has a wildcard import of AC-70, then the architecture tests fail and name the file. A file in a test folder does not count. No file of today is such a file. The rules read every module, whatever its folder is called: only the `docs` folder at the top of the project, the build outputs and the folders of tools are left out.

Planned after the final test, and built on the same day as part 8 (decisions 32 to 34). The final test of the milestone did not judge these five, and `plan-part-8.md` holds their test cases:

- **AC-74** Given a model that the app downloads, then its partial file and its ready file are in `files/models` of the app's own data, which only the app can write. Nothing is written to `models/` in the app's external files folder. The free space for a download is read from the same place.
- **AC-75** Given the release build, when a computer with `adb` tries to list, read or write the private models folder, then Android refuses. So a model file gets there only through the app, after the check of AC-19, while the signing key of the build is private. A build with the fake key of the repository can be replaced by a debuggable build with the same key, and that one opens the folder to `adb` (changed by decision 35).
- **AC-76** Given the debug build, when the developer copies a file with a file name and the exact size of the list into the private models folder with `adb shell run-as`, then it is Ready with no download. This is AC-48 at the new place.
- **AC-77** Given a file with a file name and the exact size of the list in the old place, `models/` in the app's external files folder, then it is not Ready and is never given to the engine. An architecture test fails when a production file other than the one for the benchmark results names the external files folder.
- **AC-78** Given the end of part 8, then `docs/project-overview.md` and `docs/motif.md` say where the model files are and how a file is copied in the debug build, and `.claude/rules/conventions.md` says that a new checksum goes into the list only together with a look at what changed.

The milestone on the phone:

- **AC-40** Given a new install on the vivo V2352A with no file pushed by `adb`, then the app opens on "Choose a model". When the user taps Download there on Wi-Fi and turns the screen off, then the model becomes ready.
- **AC-41** Given that download is stopped once halfway, by Stop or by closing the app, then it goes on from the saved bytes and the file still passes the check.
- **AC-42** Given two ready models on the phone, when the other one is picked, then the next run of the test screen names the new model, and the pick is still there after a restart.
- **AC-43** Given airplane mode and the recommended model, then the benchmark passes the gate of Milestone 0: at least 8 of 10 valid recipes, each under 15 seconds.
- **AC-44** Given that run has ended, when 60 seconds pass without a request, then the engine is closed. The log of the app and the memory of the app show it.
- **AC-45** Given the release build with R8, then the download, "Choose a model", the "AI models" screen and the test screen work as in the debug build.

The project:

- **AC-46** Given the end of each pull request, then `./gradlew check` passes. No module is added. The ABI dump of `:feature:settings:api` changes only by the new nav keys.
- **AC-47** Given the end of the milestone, then `docs/project-overview.md`, `docs/motif.md` and `.claude/rules/conventions.md` describe the model list, the download, the engine's lifetime and the new screens. `docs/motif.md` 4.1 says that onboarding ends with "Choose a model", in place of the offer for one model (decision 10).
- **AC-60** Given another app opens Motif with extras in the start intent, then the app drops them before anything reads them, and it starts as without them. Decision 18 gives the reason.

## Constraints

- **Network:** the tap on Download or Continue is the only thing that starts network use. HTTPS only. No login, no token, no analytics. The app is offline again after the download.
- **Wi-Fi only:** `NetworkType.UNMETERED`. A download over mobile data is not offered.
- **No model in a new install:** no model file is in the APK, and no model is picked or downloaded before the user chooses one. The list in the app holds names, addresses, sizes and checksums only (decision 9).
- **The app works without a model:** "Choose a model" can be left with "Not now". Feed, Detail and Appearance never need a model.
- **One at a time:** one download at a time, and one engine at a time, because two models don't fit into memory together.
- **Files:** `models/{file}` in the app's external files folder, as today. Since part 8: `models/{file}` in the app's private files folder. The file names come from the list only. Android backup stays off.
- **Never load an unchecked download:** a downloaded file gets its final name only after the size and the SHA-256 match. A file pushed with `adb` is checked by its size only (decision 6).
- **Errors:** no space, no access, a failed check and a server error are states of a model, not exceptions.
- **Same prompt for every model:** the prompt, the parser, the validation and the 10 requests of the benchmark do not change, so the numbers stay comparable with Milestone 0.
- **Later load settings:** a loaded engine is known by its model and its load settings, and a request with other settings loads it again. The test screen needs this today for multi-token prediction. Picture input (`docs/motif.md` 7.7, Milestone 10) is then one more setting, not a new design. The brief got 7.7 on 24 December 2026, after this file was drafted. Nothing else in this file changes by it.
- **Architecture:** no new module. The list, the download and the job are in `:data:generation`, their contract in `:domain:generation`, the screens in `:feature:settings`. Data modules don't depend on each other, so the pick has its own DataStore file. The answer to "Choose a model" is a second value in that file. `:app` decides which screen is first.
- **Code rules:** `.claude/rules/preferences.md`, `conventions.md` and `clean-code.md`.
- **Pull requests:** small ones. A part that grows past about 400 changed lines of code and tests is split.
- **Device:** E4B can only be measured on the vivo V2352A. Its download of 3.49 GB and each use of the phone need the developer's OK. Device time is at most 15 minutes for each pull request, apart from the real downloads of AC-49 and AC-40.
- **Android limits:** a foreground service of type `dataSync` may run 6 hours in 24 hours. From Android 16 a WorkManager job keeps to the job quota also while its notification shows.
- **Smaller models (part 7):** only a model whose file Hugging Face gives without a login, in the `.litertlm` format, under a license that allows this use. All four candidates are under Apache 2.0 (their model cards, read on 25 December 2026). "Same prompt for every model" holds for them too: a model that needs its own prompt is not listed.
- **No thinking text:** a reply is the recipe and nothing else. The Qwen3 files think unless the engine turns it off (their model cards). The app already asks for no thinking (`docs/motif.md` 7.2). If a Qwen3 file still writes its thinking, its "no thinking" file is measured in its place when there is one (Qwen3 0.6B has one). Otherwise the model leaves the list.
- **Devices of part 7:** the emulator `Motif_No_Model`, started with 4 GB and then with 6 GB of memory, and the vivo V2352A. `emulator-5554` keeps its E2B file and is not used for the measurement. Each candidate file is loaded to the computer once, 3.29 GB in all, and pushed with `adb`. The download and each use of the vivo need the developer's OK.
- **Old phones:** `minSdk` stays 31 (Android 12), because the blur needs it. "Older, weaker" means less memory, not an older Android.

## Feasibility

**Verdict: feasible if** the download job survives the screen-off time of a real download on the test phone (Android 16). AC-49 measures it early. Everything else was checked and is OK. If the phone stops the job again and again, the job has to change to a user-initiated data transfer job, which is a second code path.

| Need | What we found | OK, risk or blocked |
|---|---|---|
| Both files without a login | Asked on 24 December 2026 with `curl`: `huggingface.co/.../resolve/{revision}/{file}?download=true` answers 302 to `us.aws.cdn.hf.co` with no login | OK |
| Size and SHA-256 of the list | The same reply carries `x-linked-size` 2481831936 and 3486040064 and `x-linked-etag` `3bbd6af6…7415` and `5fe10535…bd1d`. They match the brief | OK |
| Resume | A request with `Range: bytes=100-199` and `Accept-Encoding: identity` got 206, `content-range: bytes 100-199/2481831936` and 100 bytes, for both files. The redirect address is signed, so each run must ask `huggingface.co` again | OK |
| Redirect with `HttpURLConnection` | The Gallery downloads the same files with `HttpURLConnection` (`worker/DownloadWorker.kt`). Not checked on a device by us | OK |
| WorkManager | 2.12.0 is the stable release (23 September 2026). `work-runtime-ktx` is empty since 2.9.0, so the app depends on `work-runtime`. It needs compileSdk 33 and minSdk 24 | OK |
| Hilt builds the worker | `androidx.hilt:hilt-work` 1.4.0 (1 July 2026) with KSP. `MotifApplication` must give WorkManager its worker factory, and the manifest must remove WorkManager's default start. The XML of that removal was not read | OK, one detail not checked |
| Foreground notification | The manifest must declare `SystemForegroundService` with `foregroundServiceType="dataSync"`, as the Gallery does. From Android 12 the service can't start while the app is in the background, so a job that Android restarts later can lose its notification (AC-16) | OK |
| 6-hour limit of `dataSync` | For apps that target Android 15 or later. At 1 MB a second, 3.49 GB needs about one hour | OK |
| Job quota of Android 16 | The Android 16 page: jobs that run with a foreground service "adhere to the job runtime quota", for all apps, and "This change impacts tasks scheduled using WorkManager". The page on long-running workers points to user-initiated data transfer jobs. How long the vivo lets the job run was not measured | Risk, measured by AC-49 |
| User-initiated data transfer | From Android 14, through `JobScheduler` only. "There is currently no Jetpack library that supports UIDT jobs." Motif starts at Android 12, so it would be a second path beside WorkManager | Risk if needed |
| Notification permission | "Apps don't need to request the POST_NOTIFICATIONS permission" to run a foreground service. Without it the user sees the job in the Task Manager only | OK |
| Free space and memory | `StatFs.availableBytes` and `ActivityManager.MemoryInfo`, as the Gallery does (`DownloadStorageManager.kt`, `MemoryWarning.kt`). The Gallery reads `advertisedMem` from Android 14 and `totalMem` before it, with no rounding. On Android 12 and 13 a "12 GB" phone reports a little less and would get the warning. (Changed in part 4, pull request 4k3: the app reads `totalMem` on every version and rounds it up to a whole GB, because `advertisedMem` can be a size that Android rounded up in units of 1000.) | OK |
| The engine loads a given file | `LiteRtModelEngine` finds its one file itself (`MODEL_FILE_NAME`, `DEVELOPMENT_MODEL_DIR`), and `RunModelBenchmark` loads and closes the engine itself. Both change. `EngineConfig` takes any path | OK |
| The pick in DataStore | `:data:settings` owns the `settings` file, and a data module can't use another one. `:data:generation` gets its own Preferences file with the library that is already in the catalog | OK |
| Screens in `:feature:settings` | It has one screen and one nav key today. It needs `:domain:generation`. Feed opens `AppearanceNavKey` today, and will open the new Settings key | OK |
| Tests of the transfer | Unit tests of an Android module run on the computer's Java, so `HttpURLConnection` talks to a small server on `ServerSocket` in the test code. No library is needed | OK |
| A device run before the screen exists | The worker has no button until the first pull request of the screen. So the two device runs of the worker (AC-50 and AC-49) come right after that pull request | OK |
| The first screen depends on stored data | `MainActivity` already keeps the splash screen until the appearance is read (`KeepSplashScreen`), and `MotifApp` gives the back stack its first key (`rememberNavBackStack(FeedNavKey)`). The same wait can cover the answer and the model files. `Navigator` has no way to put one screen in place of another, so it gets one | OK |
| The flows with a new first screen | All six flows start with `launchApp` and expect Feed. `scripts/frame_times.py` starts `MainActivity` and looks for a design. On a device with no model each one meets "Choose a model" first, so each one must answer it | OK, known work |
| The Gallery's list and picker | Read again at commit `8f9a716` on 24 December 2026 (`data/ModelAllowlist.kt`, `ui/modelmanager/ModelManagerViewModel.kt`, `ui/common/ModelPicker.kt`, `model_allowlists/1_0_25.json`). The file is `{"models": [...]}`. An entry needs `name`, `modelId`, `modelFile`, `commitHash`, `description` and `sizeInBytes`, and can have `minDeviceMemoryInGb`. The address is `https://huggingface.co/$modelId/resolve/$commitHash/$modelFile?download=true`. The Gallery loads the file from GitHub, with a saved copy, and has no checksum. Its picker shows name, state and size, marks the selected model with a check, warns about low memory, and keeps the last model in DataStore. Its list names a newer revision of both Gemma 4 files than the brief | OK |
| R8 | A release build keeps only what it can see is used. WorkManager and Hilt ship their own rules (not checked). The flows run once on a release build (AC-45) | Risk |
| Robolectric with SDK 37 and WorkManager's test library | Not checked | Risk |
| The emulator | It has too little memory for E4B. Whether its network counts as unmetered, and whether it has room for 3 GB, was not checked | Risk |

**Part 7, the smaller models. Verdict: feasible if** at least one candidate loads in LiteRT-LM 0.21.0 and writes valid recipes with the prompt of today. Nothing shows that yet, so AC-62 measures before anything else is built on it. If none passes, the list stays at two models, and only the mark by memory (AC-64) is left of the part.

| Need | What we found | OK, risk or blocked |
|---|---|---|
| Small models in the Gallery | Its list `model_allowlists/1_0_25.json`, read again on 25 December 2026 at commit `8f9a716`: the chat models are Gemma 4 E2B and E4B, Gemma 3n E2B (3.66 GB) and E4B (4.92 GB), and Gemma3-1B-IT (0.58 GB, for phones with 6 GB). The two models with 270M are trained for one task each | The Gallery has one small chat model |
| Gemma3-1B-IT without a login | A request for `gemma3-1b-it-int4.litertlm` got 401 on 25 December 2026, and the Hugging Face API says "gated" | Blocked without a sign-in (decision 19) |
| The four candidates without a login | A request for each file got 302 to `us.aws.cdn.hf.co` with `x-linked-size`, `x-linked-etag` and `x-repo-commit`, on 25 December 2026. The values are in the table below | OK |
| Their license | Apache 2.0 on each model card | OK |
| LiteRT-LM 0.21.0 loads them | The cards ask for LiteRT-LM 0.18.0 or newer, and 0.19.0 for the GPU path of the Qwen3 files. The app has 0.21.0. No candidate was loaded by us | Risk, AC-62 |
| Thinking off for Qwen3 | The cards: thinking is on unless `enable_thinking` is false. The app sets a thinking budget of 0. Whether 0.21.0 turns one into the other was not checked. `litert-community/Qwen3-0.6B-int4` has a file with thinking off (347,251,840 bytes) | Risk, AC-62 |
| Memory of the candidates | The cards, on the CPU of a Pixel 8a with a prompt of 1,355 tokens: Qwen3 0.6B peaked at about 1.9 GB, and the larger INT8 file of Qwen3 1.7B at about 3.3 GB. Motif's prompt has about 75 tokens | Risk for the emulator with 4 GB |
| A list with more than two models | `ModelCatalog` reads any number of entries. `ModelCatalogTest` pins two models and "exactly one model is recommended". `ai-models.yaml` names both Gemma models. `ModelRulesTest` only knows the name "gemma" | OK, known work |
| The mark by memory | `ModelCard` shows the mark from `isRecommended` of the list. `ModelRepository.phoneMemoryGb()` gives the memory, rounded up to a whole GB (`PhoneMemory`) | OK |
| Emulators with 4 and 6 GB | Both emulators run with 4,096 MB today (`hw.ramSize` in their `hardware-qemu.ini`). `MemTotal` on `emulator-5554` is 4,061,984 kB, which the app reads as 4 GB. The emulator has the option `-memory` for 6 GB. `Motif_No_Model` is arm64 with a data partition of 10 GB. Not started with the option by us | OK, one detail not checked |
| Gemma 4 E2B with 4 GB | It runs on `emulator-5554`, which has 4 GB, on the CPU (the runs of part 5: the middle recipe took 2.9 seconds, the slowest 3.3, against about 3.9 seconds on the GPU of the vivo). The Gallery asks for 8 GB for it. So on an emulator the memory alone does not rule a model out. What a weak phone gains from a small model is mostly speed and a smaller download | No blocker. AC-62 puts E2B next to the candidates |
| Speed on a weak phone | No weak phone is here, and the computer's CPU is not a phone's | Not checked (decision 21) |

The candidates (values of Hugging Face on 25 December 2026; every repository is under `litert-community/`):

| | Qwen3 0.6B | SmolLM2 360M | Qwen3 1.7B | Qwen2.5 1.5B |
|---|---|---|---|---|
| Repository | `Qwen3-0.6B` | `SmolLM2-360M-Instruct` | `Qwen3-1.7B` | `Qwen2.5-1.5B-Instruct` |
| Revision | `8d42ab5f1db14cad987fac57aeb17d070f9e180d` | `327625a06971d1333da38549f7680e30ced80a6e` | `3e71fdc616e563401dead2e0992fbf39c79390f6` | `60257f9f1d00ca1f24cc5ce3b829b4139be1ca2b` |
| File | `Qwen3-0.6B_dynamic_wi4b32_afp32.litertlm` | `SmolLM2_360M_instruct.litertlm` | `Qwen3-1.7B_dynamic_wi4b32_afp32.litertlm` | `Qwen2.5-1.5B-Instruct_multi-prefill-seq_q8_ekv4096.litertlm` |
| Size in bytes | 343,490,560 | 373,719,040 | 977,184,032 | 1,597,922,856 |
| SHA-256 | `bf1aba9ce8d963124407353c6aa4cbf72eba78db21ae133de983eac672ce83e0` | `8e2834da211b439751af968ed650febdde5a8cb8d88bc6c1a3059f049caa5c2e` | `2a72330b504a6596d53a2c00923c57173b10f1b83e6a541213ffec08d1fc5de8` | `c4a9b7289365ab80fe599b844b77ad253eb3c53fb0e5d963d699146a6f01255e` |

## Tech choices

| Decision | Options | Chosen | Why |
|---|---|---|---|
| The job | WorkManager; a user-initiated data transfer job from Android 14 with WorkManager below; an own foreground service | WorkManager (decision 1) | One path for Android 12 to 16, the Gallery does the same, and the resume covers a job that Android stops. **New library, approved: `androidx.work:work-runtime` 2.12.0** |
| How the worker gets its parts | `androidx.hilt:hilt-work`; a Hilt entry point inside the worker | `hilt-work` (decision 3) | Constructor injection as everywhere else, and the daily worker of Milestone 7 needs it too. **New libraries, approved: `androidx.hilt:hilt-work` and `androidx.hilt:hilt-compiler` 1.4.0** |
| Tests of the worker | `androidx.work:work-testing`; no test of the worker class | `work-testing` (decision 3) | The job's results (done, try again, failed) are logic. **New test library, approved: `androidx.work:work-testing` 2.12.0** |
| The transfer | `HttpURLConnection`; OkHttp | `HttpURLConnection` | No library, and the Gallery shows that it is enough |
| The test server | A small server on `ServerSocket` in the test code; OkHttp's MockWebServer | The small server | No library. It needs about 70 lines |
| The list | Values in Kotlin; a JSON file in the assets, in the format of the Gallery's list | The JSON file (decisions 12 and 13) | The developer's choice. A model is added or changed with no change to Kotlin code, an entry of the Gallery's list can be copied, and `:data:design` reads its templates the same way. A test pins the values |
| The pick | An own Preferences file in `:data:generation`; a new `:core:datastore` module | The own file | No new module |
| The answer to "Choose a model" | A stored yes or no; worked out from the files at each start | A stored yes or no, in the file of the pick | "Not now" leaves no file behind, so only a stored value can remember it |
| Where "Choose a model" lives | `:feature:settings:impl`, with the cards of "AI models"; a new onboarding module | `:feature:settings:impl` | The cards and their ViewModel are there. Onboarding (Milestone 5) opens it by its nav key |
| The list on "Choose a model" | The list in the app; a JSON file from a server | The list in the app (decision 9) | No network before a tap on Download, and a list that can't be changed from outside |
| "The app went to the background" | `MainActivity.onStop`; `ProcessLifecycleOwner` | `MainActivity.onStop` | The app has one activity, so no library is needed |
| The notification icon | Android's own `stat_sys_download`; a new icon file | Android's own | `:data:generation` can't use the icons of `:core:designsystem` |
| SHA-256 | `java.security.MessageDigest`, read in blocks | The same | Part of Java |
| Which model carries the mark (part 7) | A value of the list, as today; worked out from the list and the memory of the phone | From the list and the memory (decision 22) | The list says which models may be recommended, and the phone says which one fits |
| Emulators with little memory (part 7) | `Motif_No_Model` started with `-memory`; a new emulator for each size | The option | No new emulator |

## Out of scope

- The Create screen, and any generation outside the test screen.
- Reading a typed request or a picture (`docs/motif.md` 7.7, Milestones 6 and 10), and a field in the list that says whether a model reads pictures.
- The order of requests in the queue (`docs/motif.md` 7.2).
- A list that is loaded from the internet (decision 9), the Gallery's test list in `/data/local/tmp/`, and adding a model file by hand in the app.
- The other keys of the Gallery's list: default settings, task types, picture and audio input, files for single chips, updates of a model.
- A download over mobile data.
- Updating an installed model to a new revision.
- AICore and Gemini Nano.
- A sign-in to Hugging Face.
- Onboarding itself (Milestone 5). This milestone builds the screen that onboarding will end with, and shows it at the start of the app until then.
- A way to bring "Choose a model" back after it was answered. The same list is in Settings.
- A navigation bar (Milestone 4). Settings is reached from Feed.
- Measuring a slow connection and connecting again, as the Gallery does.
- A user-initiated data transfer job, unless AC-49 fails and the developer asks for it.
- A SHA-256 check of a file that was pushed with `adb` (decision 6).
- A test server address or any other test-only switch in the app (decision 7).
- A note for a model other than "Slow on this phone" (decision 2).
- Gemma 3 1B, and every other model that needs a login (decision 19).
- A prompt, a parser or settings of its own for one model.
- More candidates than the four of decision 19.
- A measurement on a real phone with little memory, and Android below 12.

## Assumptions

- The recommended model is E2B. It stayed so after E4B was measured (decision 14). From part 7 on this holds for a phone with 8 GB or more, and AC-64 says the rest.
- A size is shown in GB with one decimal place, counted with 1000: 2.5 GB and 3.5 GB.
- The line about a model is the `description` of its entry in `models.json`, as in the Gallery. The texts are ours: "Fast, for most phones" for E2B and "Larger model, slower" for E4B. The line of E4B was "Better designs, slower" until it was measured (decision 14).
- The note "Slow on this phone" is a value of the list, set from the measurement on the vivo. The app does not measure the speed itself.
- The notification has the model's name, a progress bar and a Stop action. A tap on it opens the app.
- The memory of the phone is read as the Gallery reads it. The warning compares whole GB.
- The app asks for the notification permission at each tap on Download while it does not have it. Android itself stops showing the question after the second no.
- A failed state is not kept over a restart of the app. After a restart the row shows what the files say: not installed, a partial file, or ready.
- While the job waits to try again after a lost connection, the row shows the same waiting state as without Wi-Fi.
- While a model downloads or is checked, its own row offers Stop only. Delete comes after Stop.
- A file with a name of the list and a wrong size counts as not installed. A download replaces it, and Delete removes it.
- A stored pick whose model is no longer in the list counts as no pick.
- A run of the test screen that is still going when the app goes to the background ends as cancelled, and the test screen keeps the screen on while it runs.
- The Maestro flow `model-benchmark.yaml` is changed to the picked model. It still needs a model file on the device.
- New icons for the screens, if `MotifIcons` lacks them, come from Google's Material Symbols, as in Milestone 2.
- The measurement of E4B can be done at any time before the final test, because the other pull requests do not need its result.
- A download counts as an answer to "Choose a model" as soon as its job is accepted: it runs or it waits for Wi-Fi. A tap on Download in "AI models" counts the same way.
- The answer stays when the last model is deleted later. The app then has no model and does not ask again.
- The button at the bottom reads "Open Motif" after a download has started, not "Continue" as in the drawing that the developer picked. A card with a paused download already has a Continue button, and one word must not mean two things on one screen.
- The "Recommended" mark is a hint on a card. It does not choose a model.
- Until the app knows whether to show "Choose a model", the splash screen stays, as it does today until the appearance is read.
- While "Choose a model" shows, the test screen can't be reached, because its button is in Feed.
- The flows answer the screen through one shared sub-flow that taps "Not now" when it is there. `scripts/frame_times.py` does the same.
- Part 7: for Qwen3 0.6B and Qwen3 1.7B the measured file is the INT4 file, the smaller one of each repository. The card of Qwen3 0.6B recommends it.
- Part 7: a larger file is taken as the better model, so the smaller models are in the list from the largest to the smallest.
- Part 7: "valid" counts after the repairs of the app, as in decision 14. The number of repairs is in the report and takes no model off the list.
- Part 7: a model that Android kills on the emulator with 6 GB does not help a weak phone, so it leaves the list, also when it runs on the vivo.
- Part 7: the 15 seconds are judged on the vivo only. The speed on the emulators is in the report without a verdict.
- Part 7: the candidates are in the list from the first pull request of the part until the measurement. The developer is the only user.
- Part 7: the lines of the new cards are ours and come with the plan.

## Open questions

None.

## Decisions

All by the developer on 24 December 2026, except decisions 14 to 26, which are from 25 December 2026, and decisions 27 to 29, which are from 26 December 2026. Decisions 1 to 7 come from the clarification of this file. Decisions 8 to 11 came after the first plan was shown, when the developer asked that no model is fixed in the app and that the user chooses.

1. **The job is a WorkManager job, and it is tested early.** One real download with the screen off runs on the vivo as soon as the app can start a download, not only in the final test (AC-49). The worker has no button before the first pull request of the screen, so "as soon as" means right after that pull request. This reading is ours and is shown again with the plan.
2. **A model that misses the gate stays only when it is just slow.** Too slow: it stays with the note "Slow on this phone" and is never recommended. Wrong text or a memory kill: it leaves the list. Not better than E2B: it stays without a note. This replaces the proposal of the brief to take a slow model off the list.
3. **New libraries are approved:** `androidx.work:work-runtime` 2.12.0, `androidx.hilt:hilt-work` and `androidx.hilt:hilt-compiler` 1.4.0, and `androidx.work:work-testing` 2.12.0 for tests. The brief names `work-runtime-ktx`, which is empty since WorkManager 2.9.0.
4. **The way into "AI models" is a Settings screen.** Feed's Appearance button becomes a Settings button. Settings has two rows: Appearance and AI models.
5. **Free space:** the missing bytes plus 500 MB. The measurement of E4B also measures the engine's cache, and the number changes if it is far off.
6. **A file pushed with `adb` is still used** when its name and its exact size are in the list (AC-48). Only downloads get the SHA-256 check. Since part 8 this holds for the private models folder, which a debuggable build opens to `adb` (decision 32). `security-report-part-8.md` shows what that means while the release build has the fake key.
7. **The device run of the worker uses the real E2B file** from Hugging Face on the emulator, closed after about 300 MB (AC-50). No test server and no test-only code in the app. This replaces "a small test file" of the brief.
8. **A new install has no model, and the user chooses.** When the app starts and no model is ready, it opens on "Choose a model". The screen shows at each start until the user taps Download on a model or taps "Not now". After that it never shows by itself again, and the offer stays in Settings under "AI models". The app works without a model.
9. **The list of models stays in the app.** The name, address, size and SHA-256 of Gemma 4 E2B and E4B are in one file inside the app (decision 12). No model file is in the APK. A list from a server was turned down: it needs a hosted file, a network at the first start and a check that nobody changed it.
10. **Onboarding (Milestone 5) will end with the same screen,** in place of the offer "Turn on AI designs" for the recommended model only. The brief (`docs/motif.md` 4.1) is changed in the docs pull request of this milestone.
11. **"Choose a model" uses the model cards of "AI models",** each with its own Download button, and one button at the bottom. The other drawing, one selected card and one large Download button, was turned down.
12. **The list is a JSON file,** `models.json` in the assets of `:data:generation`, not Kotlin values. The developer asked for it on 24 December 2026, while pull request 1a was built. The file is part of the app. It is not loaded from a server (decision 9). No Kotlin code names a model.
13. **The list and the picking work as in the Gallery.** The developer said on 24 December 2026: "just do the model picking same as Google AI Edge Gallery, and that's good".
    - The same: the format of the file (`{"models": [...]}` with the keys `name`, `modelId`, `modelFile`, `commitHash`, `description`, `sizeInBytes` and `minDeviceMemoryInGb`), so an entry of the Gallery's list can be copied. The name of a model is also its id. The address is built from `modelId`, `commitHash` and `modelFile`. The list shows each model with its name, its size and its state, the best model is first, the picked one has a check, a phone with too little memory gets a warning, and the pick is kept in DataStore.
    - Different, and why: the file is inside the app and is not loaded from GitHub (decision 9 and AC-8). The developer saw this difference and said "Keep in app" on 24 December 2026. Three keys are ours: `sha256`, which is needed for the check of a download (AC-19), and `recommended` and `slow` for the mark and the note (decision 2). The model is picked with a Use button and not with a tap on the row (the drawing that the developer picked). The warning about memory comes at Download and not at the pick, so it comes before 3.5 GB are loaded. The values stay those of the brief, because the numbers of Milestone 0 were measured with that file.
14. **E4B stays in the list, with no mark and no note.** Decided on 25 December 2026, after E4B was measured on the vivo.
    - Measured: E4B passed speed (medians of 8.0 to 9.1 seconds for a recipe, E2B 4.0 seconds) and memory. It failed the text rules, because `surface` was written as `rgba(...)` and not as `#RRGGBB` in 2 of 10 recipes and each run had 4 repairs, where 2 are allowed. No word was garbled, and all 10 recipes were valid after the repairs of the app. In the blind comparison the developer picked E4B in 5 of 10, where 6 are needed.
    - Decided: "Keep E4B, no mark". E4B stays second in the list, not recommended, with the line "Larger model, slower". E2B stays first and recommended.
    - Why: a color in another notation is not "wrong text". The app does not read `rgba(...)`: it uses the default color of the template for that key, so the recipe stays valid but loses the surface color of the model. Parts 4 and 6 then still have two real models for the checks on the phone (AC-22, AC-42).
    - This changes how decision 2 and AC-39 are read: "wrong text" takes a model off the list only when it is more than such a color. E4B counts as "not better than E2B". The decision gives no new limit for the number of repairs of a later model.
15. **A download that makes no progress ends.** Decided on 25 December 2026, after the security test of part 3.
    - Found: a server that ignores the range and cuts each reply near the end made the app load the same file again without end (`security-report-part-3.md`, problem 1).
    - Decided: "fix it now as pull request 3k", to this proposal: the job ends as "Server error" after 5 tries without new bytes, a reply 200 is accepted only with the listed size, and the `User-Agent` says only "Motif".
    - Built in pull request 3k: a reply is taken only when its `Content-Length` is exactly the bytes that are missing. From the fifth run of a job on, a run that saved no new bytes ended the job as "Server error".
    - Asked again, because the limit of 3k also counted the runs that saved new bytes and the runs that Android stopped: a long download on a Wi-Fi that drops four times ended at the first failed connection. Decided: "Count in a row".
    - Built in pull request 3l, which replaces the limit of 3k:
        - The tenth run in a row without progress ends the job as "Server error" (the fifth until pull request 4e3 of part 4). The saved bytes stay, and a new download goes on from them.
        - A run made progress when the partial file is larger after the run than it ever was in this job.
        - A run with progress starts the count again, also when Android stopped it. A run that Android stops never adds to the count.
        - A new download is a new job and starts the count again.
        - There is no limit for runs with progress.
        - A count that can't be saved ends the job the same way.
    - Asked after the security test of 3l: what counts as progress. Decided: "Keep as built". Progress is measured against the most bytes of the job. The other reading, "more bytes than before this run", lets a server that ignores the range and cuts at changing places go on without end. The known cost of the reading as built: after a reply 200 that threw saved bytes away, the runs after it count as without progress until the file is larger than before, so a good download can end in a rare case (`security-report-part-3.md`, problem 6).
    - This changes AC-18: the job tries again by itself only within this limit.
16. **A download that loads too much ends.** Decided on 25 December 2026, after the security test of part 4.
    - Found: a server that ignores the range and cuts its reply a little later each time gives every run a few new bytes, so the limit of decision 15 never ends the job. With the short wait between runs, that is up to about 280 GB on the first day for Gemma 4 E2B, by calculation (`security-report-part-4.md`, problem 1).
    - Decided: "Limit bytes per download". The limit is 3 times the size of the file. A good download loads its file about once, also with many Wi-Fi cuts, so it stays far below. AC-17 and AC-18 stay as they are.
    - Built in pull request 4k4 (AC-58). A tap is a new yes of the user, so a new job starts its count at 0.
    - Known costs: the run that passes the limit may finish, so one job can load almost 4 times the file. The bytes of a run whose process is killed are not counted.
17. **A reply that hides its traffic or never starts is ended.** Decided on 25 December 2026, after round 2 of the security test of part 4.
    - Found: the count of AC-58 holds only the bytes that the app reads. The HTTP code of Android can load more and throw it away, and Stop did not end a reply that never starts (`security-report-part-4.md`, note 6).
    - Decided: "Fix both", for this note and note 7. Built in pull request 4k7 (AC-59):
        - A reply with a `Transfer-Encoding` header is refused. With `chunked`, each chunk can carry extra text that is never counted. The real server sent a length and no such header in every run.
        - Stop ends the connection. Before, a stopped download ended only when the server sent something or the read timeout of 60 seconds passed.
        - A reply must start within 30 seconds, over all redirects of a run. Before, a server could send `100 Continue` without end, because each one started the read timeout again.
    - The tenth run in a row without progress still ends the job, so a server that never starts a reply gets at most ten times 30 seconds for each tap. A server that sends one new byte after each wait, or hides traffic in the encryption, is not held by this: notes 6a and 6b of `security-report-part-4.md`.
    - Known cost: a network that needs more than 30 seconds to connect and to get the first reply ends the run, and the job tries again.
18. **The start screen takes nothing from other apps.** Decided on 25 December 2026, with decision 17.
    - Found: any app can open the start screen. Hilt then reads all extras of the intent for the `SavedStateHandle` of `MainViewModel`, also a Java-serialized object, which can probably crash the app at that start (`security-report-part-4.md`, note 7).
    - Decided: "Fix both". Built in pull request 4k8 (AC-60): `MainActivity` drops the extras before `super.onCreate`. The app uses none.
    - A later feature that needs an extra, such as a link from a notification, has to read it by its name before this line, and check it.
19. **More models, for phones with less memory, and without a login.** The developer said on 25 December 2026, after part 5: "add some more models like the google ai edge app, 2 models are too few, we need to have some more support for older,weaker devices."
    - Found: the Gallery's list has one small chat model, Gemma 3 1B (0.58 GB, for phones with 6 GB). Hugging Face gives its file only after a login, and Motif has no sign-in. Gemma 3n is larger than Gemma 4 E2B.
    - Decided: "Open models, no login". Four candidates are measured: Qwen3 0.6B, SmolLM2 360M, Qwen3 1.7B and Qwen2.5 1.5B. All are under Apache 2.0 and come from the same Hugging Face account as the Gemma 4 files.
    - This changes the brief, which says "Gemma 4 on the phone" (`docs/motif.md` section 1), and decision 9 and AC-1, which name two models.
20. **The same rules as for E4B.** Decision 2 holds for every candidate, read as decision 14 reads it. Wrong text or a memory kill: not listed. Only too slow: listed with the note "Slow on this phone". The developer saw that fewer than four, or none, may be added.
21. **Measured on emulators with 4 and 6 GB, and once on the vivo.** No weak phone is here. The developer saw the limit: the speed on the computer's CPU says little about an old phone, and the test report says so.
22. **The "Recommended" mark follows the memory of the phone.** Decided: "By phone memory". The first model of the list that may be recommended and fits the memory of the phone carries the mark. A phone with 6 GB sees a small model marked, and the vivo still sees Gemma 4 E2B. This changes AC-1, where exactly one model of the list was recommended, and AC-27.
23. **The recommended card comes first.** Asked with the plan of part 7. Decided: "Recommended first". On a phone where the recommended model is not the first of the list, both screens show its card first, and the other cards keep the order of the list (AC-65). A phone with little memory then does not open with two models that are too large for it.
24. **Three smaller models stay, and SmolLM2 360M leaves.** Decided on 25 December 2026, after the measurement of part 7 (`test-report-part-7.md`).
    - Measured: all four candidates loaded, wrote 10 of 10 valid recipes and were not killed, on the emulator with 4 GB and with 6 GB. No reply held thinking text. Qwen2.5 1.5B, Qwen3 1.7B and Qwen3 0.6B then passed the speed rule on the GPU of the vivo: their slowest recipes took 10.3, 4.6 and 2.6 seconds.
    - SmolLM2 360M met every written rule, but all 10 replies were the example of the prompt, whatever the request. The developer: "Remove it". So decision 20 gets one more rule: a model that copies the example for every request is not listed. It had no run on the vivo.
    - Qwen3 0.6B wrote odd words, such as "MoorlightRadio", "AfterHugeMusic" and "NorwegianLamp" for northern lights. The developer: "Keep it, not garbled". So "garbled" means broken letters or digits, not a wrong word.
    - Each of the three is listed with 4 GB of memory and may be recommended. This changes AC-61 and AC-63, which speak of four candidates: `models.json` holds three of them.
25. **Qwen2.5 1.5B stays before Qwen3 1.7B.** The order of the smaller models is by file size (AC-65). On the emulator's CPU Qwen2.5 1.5B was the faster one, and the developer said: "Keep: Qwen2.5 1.5B first". On the GPU of the vivo Qwen3 1.7B was faster (3.9 against 5.2 seconds for the middle recipe), with 6 repairs against 2. Asked again with these numbers, the developer said: "Keep Qwen2.5 1.5B first". So on a phone with 4 to 7 GB the mark is on Qwen2.5 1.5B.
26. **The architecture rules run again when the list changes.** Since 7b the rule of AC-2 reads `models.json`, so `architecture-tests/build.gradle.kts` names that file as an input of its tests. This follows pull request 5f, where the developer asked that Gradle runs the rules again for every file that they read. It is the one line of a build file that part 7 changes, and it adds no module and no library (AC-46).
27. **Four notes of the security reports are fixed in part 6, before the final test.** Asked on 26 December 2026, with the plan of part 6.
    - The keep rule for the names of the screens (`security-report-part-4.md`, note 3): "Build it now". R8 gives the nav keys short names that can change with every build, and Navigation 3 saves these names. A keep rule holds them (AC-69).
    - Which other open notes: "Wildcard import rule, Exception in engine close, Delete that is lost". These are note 4 of `security-report-part-4.md` (AC-70), and notes 2 and 4 of `security-report-part-5.md` (AC-71 and AC-72).
    - Not chosen: a time limit for a reply (`security-report-part-5.md`, note 3). It stays a note, and the security report of the milestone lists it as open.
    - Asked with the plan, for two of the fixes. The engine: "Include", so a failed start also closes its engine without hiding the first error (AC-71). The Delete: "Not cancellable", and no "Deleting" state on the card (AC-72).
    - So part 6 changes production code, and its fixes are built before the docs and the final test.
28. **How the final test on the phone gets its models.** Asked on 26 December 2026.
    - The second model of AC-42: "Qwen3 0.6B by download, E4B by adb push". Gemma 4 E2B (2.48 GB) and Qwen3 0.6B (0.34 GB) come by a real download. Gemma 4 E4B comes over USB and is only for the checks of a slow load.
    - The phone after the test: "Debug build, E2B and E4B pushed". The new install of AC-40 deletes the five files that are on the phone today. They stay in `models/` on the computer.
29. **The test screen of AC-45 runs in a test copy of the release build.** Asked with the plan of part 6 on 26 December 2026.
    - Found: the button "Model benchmark" shows only in a build that is debuggable (`MainActivity`), and the release build is not. So the release build has no way to the test screen, and this is wanted (`security-report-part-1.md`).
    - Decided: "Test copy". The release build itself proves "Choose a model", the download and "AI models", and that the button does not show. For the engine with R8 on the GPU, the same commit is built once more with one line changed that is never committed: the button shows. That copy is signed with the same key, so it installs over the release build and keeps its files. This changes AC-45, which reads as if the release build showed the test screen.
30. **The network rules read every production file.** Asked on 26 December 2026, after the first round of the security test of the milestone.
    - Found (`security-report.md`, note 1): the rules behind AC-8 and AC-70 read only Kotlin files under `src/main`. A Java file, or a file in `src/debug` or `src/release`, could open a second way to the network with a green test. The rules for the names of the models already read Java files and every source folder that is not a test folder.
    - Decided: "Fix the network rule now". The network rules read the same files as the model rules (AC-73). The fix gets its own pull request, below the final test.
    - Not part of it: the ways that take intent, which the same note lists. They are a service asked for by a string, reflection, an address built without the text `java.net`, and classes that the rule does not name. They stay in the note.
    - Round 3 of the security test found a fault of this fix (note P6-5): the file walk that the network rules now share with the model rules skips every folder named `docs`, so a module in such a folder would not be read. The old network rules read the Kotlin files of such a module. The project has no such module. It is closed in the same pull request: the walk skips `docs` only at the top of the project. The coordinating session decided this, because it is inside what "Fix the network rule now" asks for, and told the developer.
    - Notes 2 and 3 of that report were asked in the same question and were not chosen: an engine that did not close, and a waiting Delete that does not look again at what the user did since. They stay notes.
31. **The old commits with the serial number of the phone stay as they are.** Asked on 26 December 2026. The serial number of the vivo was in commits of part 4. The branches were rewritten, and no file and no commit of a branch holds it now. GitHub may still serve the old commits to someone who knows their hash, and only GitHub support can remove them (`security-report-part-4.md`, question 1). The developer said: "Leave it".
32. **The model files move into the app's private folder.** Asked on 26 December 2026, after the final test. Note P7-3 of `security-report.md`, "a checksum does not say that a model file is safe", was the one open note of the milestone. The developer said: "Plan a fix".
    - The note has three parts. A file that somebody copies onto the phone is taken by its name and its exact size (decision 6), and a computer with `adb` can write the models folder also in the release build. The SHA-256 does not say who made a file. The native code of LiteRT-LM reads the file with the rights of the app, and 0.21.0 is its newest version.
    - Offered for the first part: the private folder, a SHA-256 check of a copied file that is done once and remembered, or only a rule in the docs. Decided: "Private folder" (AC-74 to AC-77). In the debug build a file is still copied with `adb shell run-as`, and decision 6 holds there. In the release build nobody but the app writes the folder.
    - The other two parts stay notes. The docs get the rule that a new checksum goes into the list only together with a look at what changed (AC-78).
33. **Part 8 is built later, with Milestone 6.** Asked in the same question. Offered: part 8 now, on top of the final test, or later. Decided: "Later, with Milestone 6". Only `plan-part-8.md` is written now. Milestone 6 is the first milestone that sends text typed by a user to a model, and part 8 is its first work. The question called Milestone 6 "the hardening milestone", which it is not: it is the generator in the app's flow. The plan says so under "Decisions to check", for the developer to confirm. Until part 8 is built, P7-3 stays open.
34. **Part 8 is built now, not with Milestone 6.** On 26 December 2026, after `plan-part-8.md` was merged, the developer asked: "check & implement the milestone 3 part 8 for me". Asked once more because of decision 33. Offered: approve and build now, approve and keep for Milestone 6, or change the plan first. Decided: "Approve, build now". This replaces decision 33. In the same round: the device work runs on `emulator-5554` and on `Motif_No_Model`, the vivo was not picked and waits, the probe with a broken file (T-11) runs, and the session opens two stacked pull requests.
35. **AC-75 holds while the signing key is private.** Asked on 26 December 2026, after the security test of part 8. It showed that Android refuses every direct try with `adb` on the release build, but also that a debuggable build signed with the fake key of the repository goes over the release build, and `run-as` then writes the private models folder. Offered: accept the limit and name the condition in AC-75, give the release build a private key now, or keep AC-75 as failed. Decided: "Accept, amend AC-75". The fake key stays until the first real release, which is signed with a key that is not in the repository. In the same round: the new architecture rule is not made wider, what it misses stays a note ("Leave as note"), and the git-ignored probe file of Milestone 2 that made `./gradlew check` fail in the developer's checkout is renamed to `.kt.txt`.
