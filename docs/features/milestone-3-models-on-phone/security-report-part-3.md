# Models on the phone, part 3: security report

25 December 2026. Commit `f964cef` on `milestone-3/3-reports`, compared with `main`. Emulator `emulator-5554`, Android 17, for reading only.

The report covers the change of part 3, "The download": pull requests 3a to 3j. No request went to a real host, and no download ran on Android. The probes ran on the computer against small servers on `127.0.0.1`.

`G` below is `data/generation/src/main/kotlin/dev/taiphuong/motif/data/generation`.

## Verdict

**Ready, at commit `f964cef`.** There is no must-fix problem. One should-fix problem is best closed in or before part 4, when a tap can start a download: a broken server can make the app load the same file again without end. A file with wrong bytes did not get its final name in any probe. All nine points of part 1 are closed, two of them with a remark.

## What needs protecting

- **The file that reaches the engine.** Native code reads it.
- **The user's data volume, storage and battery.** A download is 2.5 or 3.5 GB.
- **In:** the reply of the server, the files in `models/` of the app's external files folder, and the list inside the APK.
- **Kept:** WorkManager keeps the id of the model, the state of the job and the saved bytes in the app's private `no_backup` folder. The error is in memory only.
- **Out:** the address of the model file, the byte to start from, and the phone's standard `User-Agent` (problem 2). No token, no account, no text of the user.

## Problems

### 1. Should fix: a broken server can make an endless download

- **Where:** `G/ModelDownloadWorker.kt:57` and `G/ModelTransfer.kt:64-72`. New in part 3.
- **How it can be used:** by whoever controls the server or the host it redirects to, or by a plain fault there. The server ignores the range, answers 200 and cuts the reply just before the end. The app writes the file from byte 0 again, and the job answers "try again". Nothing counts the tries. A person in the Wi-Fi who can only cut the connection can't do this, because the real server respects the range and the saved bytes stay.
- **Proof:** the probe server cut each reply at 390 of 400 bytes. The job gave `Retry` at tries 0, 1, 10, 100 and 1000. Four of the five requests asked for the bytes from 390 on, and all five replies started again at 0.
- **How bad:** WorkManager waits 30 seconds, then doubles the wait up to 5 hours. By calculation that is up to 14 runs on the first day, about 35 GB for E2B, and about 12 GB a day after it. Only on an unmetered network. The user can tap Stop.
- **Two smaller forms of the same gap:**
  - A 200 with any other body also throws the saved bytes away. A reply of 5 bytes left a partial file of 5 bytes where 100 were saved. With a real file, up to 3.5 GB are lost.
  - The read timeout counts from byte to byte. A server that sends one byte each 59 seconds never trips it. The probe sent a byte each 100 ms with a timeout of 300 ms, and the transfer was still running after 4 seconds. Android's own limits for jobs are then the only end.
- **Suggested fix:** end the job as `ServerError` after a fixed number of tries (`runAttemptCount`) that saved no new bytes. Take a 200 only when its `Content-Length` is the listed size, and answer `ServerError` before the partial file is opened when it is not.

### 2. Note: the request names the phone's model

- **Where:** `G/ModelTransfer.kt:78-85`. No `User-Agent` is set, so Android adds its own.
- **What it tells:** the Android version, the phone's model and the build number, to `huggingface.co` and to the host it redirects to. Every app that uses `HttpURLConnection` and sets nothing does the same.
- **Proof:** the code of Android 17 on the emulator: `RuntimeInit.getDefaultUserAgent` puts `RELEASE_OR_CODENAME`, `Build.MODEL` and `Build.ID` into the text, and Android's HTTP code reads it from `http.agent`. The probe showed that the host after a redirect gets the `User-Agent` too. The real request on Android was not read.
- **Suggested fix:** one line, `setRequestProperty("User-Agent", "Motif")`.

### 3. Note: the engine's library has a downloader of its own, and the network rule does not see it

- **Where:** `com.google.ai.edge.litertlm.ModelSync` in `litertlm-android` 0.21.0. `app/src/main/keepRules/` keeps the whole package, so it is in the release APK. `NetworkRulesTest.kt:10` does not name it.
- **What it is:** Java code that can load a model over `http://` or `https://`, with redirects. Part 1 only looked at the native file and did not see it.
- **It does not run today.** In the release APK only `ModelSync` calls `ModelSync`. `Engine`, `Conversation` and `EngineConfig` do not use it, and no code of the project names it. The native code can only fetch through an object that Java gives it.
- **Why it matters:** a later call to `ModelSync` would open a connection without `ModelTransfer`, and the test would stay green. The rule also reads imports only, so `java.net.URL(...)` written in full would pass, as would Android's `DownloadManager` and `WebView`. A search found none of these in the project.
- **Suggested fix:** add `ModelSync` and `RangeFetcher` of `com.google.ai.edge.litertlm`, `android.app.DownloadManager` and `android.webkit` to the rule.

### Not a security problem, for the developer to know

- **Stop and then Continue at once can end in "Check failed".** A stop is noticed only between two blocks of bytes. When the first request still waits for its reply, for up to about 90 seconds, a second job can start. The late reply then empties the partial file under the second job (`G/ModelTransfer.kt:69`). The probe got a file of 400 bytes with wrong content. The SHA-256 check catches it, so the cost is a second download. A delete in the same moment leaves an empty `.part` file. One `ensureActive()` before the file is opened closes most of it.
- **A power cut right after the rename** could leave a file with the right size and missing content. The bytes are not forced to the disk before the check (`fd.sync()`), and a Ready file is never checked again. This is from reading, not from a probe.
- **A folder in the place of the partial file or of the final file** makes the job try again without end. It takes `adb` to put one there.

## The nine points of part 1

| # | Point | Result | Shown by |
|---|---|---|---|
| 1 | SHA-256 before the final name | Closed | `ModelDownloadWorker.kt:69`: `install` runs only after `isIntactFileOf`. Probe: right size and wrong content, from the server and planted as a partial file. Both ended as failed, and `models/` was empty |
| 2 | Never the full size under the final name | Closed | Bytes only go to `name.part` (`ModelFiles.kt:25`). The final name comes from a rename (`ModelFiles.kt:31`). Nothing reserves space |
| 3 | Check repository and revision | Closed | `Model.kt:29-30`. Probe: 9 bad repositories and 6 bad revisions, all refused, also with a line break at the end |
| 4 | Refuse `.` and `..`, delete with `File.delete()` | Closed | `Model.kt:33`, `ModelFiles.kt:35-41`. Probe: see "Delete" below |
| 5 | Stop at the listed size | Closed | `ModelTransfer.kt:71` and `126-133`. Probe: 5,300 bytes sent on a resume and 5,000 on a new download, for a listed size of 400. The file had 400 bytes both times. The resume had no test before |
| 6 | HTTPS only, after a redirect too | Closed, by reading | `ModelTransfer.kt:20`. No network security file and no `usesCleartextTraffic` in the release manifest, so Android refuses plain HTTP at target SDK 37. Android's own code sets `setFollowSslRedirects(false)`, so a redirect from HTTPS to HTTP is not followed and ends as `ServerError`. Not run on Android |
| 7 | Delete the engine's cache, no old cache for a new file | Closed | `ModelFiles.kt:41` and `44-45`. The name of the cache holds the file's time and size: `..._1797870533_2481831936...`. On the emulator these are exactly the time and size of the model file. A new file gets another time, so another cache |
| 8 | The engine's own traffic | Closed for what runs today | See "The engine's traffic". Remark: problem 3 |
| 9 | The permissions again | Closed | The next section |

## Permissions

Every `uses-permission` of the merged release manifest. The release APK holds the same eight.

| Permission | Declared by | Why |
|---|---|---|
| `INTERNET` | `:data:generation` | To load the model file |
| `FOREGROUND_SERVICE` | `:data:generation`, and also `work-runtime` | The notification that keeps the job alive |
| `FOREGROUND_SERVICE_DATA_SYNC` | `:data:generation` | Android 14 and later ask for it for the type `dataSync` |
| `POST_NOTIFICATIONS` | `:data:generation` | To show that notification. The user is asked in part 4 |
| `WAKE_LOCK` | `work-runtime` 2.12.0 | WorkManager keeps the phone awake during a job |
| `ACCESS_NETWORK_STATE` | `work-runtime` 2.12.0 | WorkManager sees whether the network is unmetered |
| `RECEIVE_BOOT_COMPLETED` | `work-runtime` 2.12.0 | WorkManager plans its jobs again after a restart of the phone |
| `dev.taiphuong.motif.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` | `androidx.core` 1.20.0 | The app's own permission, level `signature`. It keeps other apps away from receivers made in code |

This is what AC-9 allows, and none is more than the feature needs. No storage and no location permission. The four of `:data:generation` are where the developer decided to have them.

## Services, receivers and providers

| Component | Exported | Who can use it |
|---|---|---|
| `SystemForegroundService` (WorkManager) | No | Only the app, and who holds its `PendingIntent` |
| `SystemJobService` (WorkManager) | Yes | Only Android: it needs `BIND_JOB_SERVICE` |
| `DiagnosticsReceiver` (WorkManager) | Yes | Only who holds `DUMP`, such as `adb`. It asks for a report about jobs. By its code it starts no download, stops none and gives no file |
| `ForceStopRunnable$BroadcastReceiver` (WorkManager) | No | The app |
| `RescheduleReceiver` (WorkManager) | No, and off | The app |
| `MultiInstanceInvalidationService` (Room, for WorkManager) | No | The app |
| `InitializationProvider` (`androidx.startup`) | No | The app. `WorkManagerInitializer` is removed from it |

`MainActivity` and the `ProfileInstallReceiver` (needs `DUMP`) are the other two exported ones and are not new. There is no `FileProvider`. **No normal app can start or stop a download or reach a file through these.**

## The network, against a hostile server

Each line is a probe with a listed size of 400 bytes. "Kept" means that the 100 saved bytes did not change.

| The server | Result |
|---|---|
| Sends too many bytes, with or without a length | `Complete`, 400 bytes in the file |
| 206 without `Content-Range`, or from another byte | `ServerError`, kept |
| 416, or no HTTP at all | `ServerError`, kept |
| 200 with 5 bytes, with none, or with a broken chunk | `Interrupted`, **saved bytes lost** (problem 1) |
| Redirects to itself for ever | `Interrupted` after 21 requests. The job tries again later |
| Redirects to `file:`, or from HTTP to HTTPS (the test server has no HTTPS, so the other direction was only read) | `ServerError`, kept. The HTTPS target got no connection |
| Redirects to another host, same scheme | Followed. The second host gets `Range`, `Accept-Encoding` and `User-Agent`, and no cookie |

- **Any HTTPS host** can be reached through a redirect of `huggingface.co`. AC-8 allows it, and the SHA-256 makes the content safe.
- **The computer's `HttpURLConnection` is not Android's.** The number of redirects and some errors can differ on a phone.
- **No test pins the address** `https://huggingface.co`. It was read in the code and found in the release APK.
- **Timeouts:** 30 seconds to connect and 60 seconds to read.

## Looked risky, but isn't

- **Another app and the files.** The folder is `Android/data/<app>/files/models`. The lowest Android version is 12 (minSdk 31), where a normal app can't write there. It takes `adb` or a connected, unlocked phone. Such a person can plant a partial file (the check catches it) or a full file with the right size under the final name (Ready without a check, decision 6 of `requirements.md`).
- **The time between the check and the rename.** Only the same person with `adb` could swap the file there, and they can plant the final file directly.
- **Delete.** The probe had files with similar names. Gone were `small.model`, `small.model.part` and the files `small.model_*` in the cache. Still there were `small.model.bak`, `small.model2`, `other.model`, its partial file and its cache, a folder `small.model_dir`, and `benchmarks/`. A link was removed, and its target stayed.
- **File names with `?`, `#`, `%` or a space** are accepted by `Model.kt:31-33` and go into the address as they are. The list is inside the signed APK, so nobody else can set one.
- **The "Stop" `PendingIntent` is mutable.** WorkManager makes it so from Android 12 on. It names its service, its action and its job, so another app can't point it elsewhere. A holder, such as an app with notification access, can only stop the download. The one that opens the app is immutable and only opens `MainActivity`.
- **The notification** shows the model's name and the saved size. Nothing about the user.
- **The input of the job** is only the id of a model, and it is looked up in the list. The ids `../../x`, empty and unknown gave `failure` with no request.
- **Free space:** checked at the tap and at each run, so a full disk ends the job.
- **The log.** The app's own code has no log call. WorkManager logs the id of the job and the name of the worker class.
- **R8.** `ModelDownloadWorker` keeps its name in the release APK. The key that Hilt looks it up with is the same text, and its constructor is there. That it runs was not tried.
- **No debug door.** The fake server and `work-testing` are not in the release. No production code calls `download`, `stop` or `delete` of the repository yet.

## The engine's traffic

- **The tester's evidence holds.** The app has uid 10231. In both files of the tester it has no entry with bytes, only a line `set=1`, which is a state and no traffic. Other apps do have entries, so the counter works.
- **Read again at 01:40,** after run 2 with its own run of the model at 01:36: still no entry with bytes. The installed build had `INTERNET` granted.
- **The native files** of the release (arm64) import no network function: no `socket`, `connect`, `getaddrinfo` or `send`. They do import `dlopen`, so this is a strong sign and no proof.
- **Limits:** one emulator, one model, on the CPU. The GPU and a real phone were not looked at.

## Libraries

- **New in the release:** `work-runtime` 2.12.0 and `hilt-work` 1.4.0. WorkManager brings Room 2.7.0 and `androidx.sqlite` 2.5.0. `hilt-compiler` only runs during the build, and `work-testing` only in tests.
- **Checked:** the versions are pinned, the developer approved them (decision 3), and the project only loads from Google and Maven Central. The manifest and the R8 rules of `work-runtime` and `hilt-work` were read.
- **Not checked: known vulnerabilities.** The rule for this test was no request to a real host, so osv.dev was not asked. Gradle does not compare checksums of libraries, because the project has no `verification-metadata.xml`. That is older than part 3.

## Checks

| Check | Result | How it was checked |
|---|---|---|
| Secrets | PASS | All added lines searched, and the added production code read |
| Logs, crash reports, analytics | PASS | Search of all production code. WorkManager's lines read in the tester's log. They come from another app on the emulator, because Motif has run no job yet |
| Stored data | PASS | On the emulator WorkManager's database is in `no_backup` and holds 0 jobs. Backup is off |
| Network | PASS, with problems 1 and 2 | 18 transfer probes, and the code of Android 17 |
| Open doors | PASS | Merged release manifest, and WorkManager's code |
| Input from outside | PASS | Probes of files, ids and the fields of the list |
| Permissions | PASS | Merged manifest, merger report and the release APK |
| Libraries | INCONCLUSIVE | No look at known vulnerabilities, see above |
| Release build | PASS | `assembleRelease` passes, the APK is not debuggable and holds no model file. Not started by this test |
| Release lint | PASS | `:app` and `:data:generation`: no finding in the `Security` category |
| The project's tests | PASS | Run again: `:data:generation` 96, `:domain:generation` 73, `:architecture-tests` 23, no failure |
| WebView, login, biometrics, own encryption, sensitive screens, ads | Doesn't apply | Part 3 has none of them |

Evidence is in `evidence/part-3/security/`, with the probe as `SecurityProbeTest.kt.txt`. The folder is git-ignored. The probe was removed from the project.

## Not checked

- **Everything that needs the real host:** the redirect of Hugging Face, the host behind it, the real headers and the certificate check.
- **A download on Android:** the worker, the notification, Stop in it, a refused redirect to HTTP, and Android's time limit for the service.
- **The worker in the release build.** Only its name, its key and its constructor were read in the APK.
- **Known vulnerabilities** of the new libraries.
- **A very large header** from a hostile server, and how much memory it takes.
- **The engine with the GPU,** on a real phone, and the x86 native files.
- **A hostile file in the real engine,** still open from part 1.
- This looks for common mistakes. It is not a penetration test.

## For part 4

1. **Close problem 1** before or together with the first Download button.
2. **Delete only through `DeleteModel`,** never `ModelRepository.delete` alone, or the engine can still have the file open.
3. **Keep the network quiet until the tap** (AC-8). Read the network counter of uid 10231 again before and after the first screen.
4. **At the first real download (AC-49, AC-50)** look at the log, at the hosts, and at the notification with and without the permission.
5. **Run one download in the release build,** so that Hilt really makes the worker after R8.
6. **Ask osv.dev** about `work-runtime` 2.12.0, `hilt-work` 1.4.0, `room-runtime` 2.7.0 and `androidx.sqlite` 2.5.0.

## Questions for the developer

1. Should problem 1 be fixed in part 3, or at the start of part 4? No button can start a download before part 4.
2. How many tries without new bytes are right before the state becomes "Server error"?
3. May the request keep Android's `User-Agent` with the phone's model, or should it say only "Motif"?
