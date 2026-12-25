# Models on the phone, part 3: security report

25 December 2026. Branch `milestone-3/3-reports`, compared with `main`.

- **Run 1:** commit `f964cef`, pull requests 3a to 3j. The whole report. Emulator `emulator-5554`, Android 17, for reading only.
- **Run 2:** commit `26c34fa`, which adds pull request 3k (#83). 3k fixes problem 1 and note 2 of run 1. All probes ran again, with new ones for 3k. No device.

The report covers the change of part 3, "The download". No request went to a real host, and this test ran no download on Android. The probes ran on the computer against small servers on `127.0.0.1`. Line numbers are those of `26c34fa`, unless a line says otherwise.

`G` below is `data/generation/src/main/kotlin/dev/taiphuong/motif/data/generation`.

## Verdict

**Ready, at commit `26c34fa`.** There is no must-fix and no open should-fix problem. The should-fix problem of run 1, an endless download from a broken server, is smaller now: a plain fault ends after five runs, and only a server that is built for it can still go on. That rest is a note. A file with wrong bytes did not get its final name in any probe of either run. All nine points of part 1 are closed, two of them with a remark.

3k has one side effect that needs an answer: from the fifth run on, a single run that is cut off before it saves a byte ends the download (problem 4).

| # | Problem | At `f964cef` | At `26c34fa` |
|---|---|---|---|
| 1 | Endless download from a broken server | Should fix | **Smaller, now a note** |
| 2 | The request names the phone's model | Note | **Closed** |
| 3 | The engine's library has its own downloader | Note | Note, unchanged |
| 4 | One run without new bytes can end a long download | Not there | **Note, new with 3k** |
| 5 | A reply without a length is always refused | Not there | **Note, new with 3k** |

## What needs protecting

- **The file that reaches the engine.** Native code reads it.
- **The user's data volume, storage and battery.** A download is 2.5 or 3.5 GB.
- **In:** the reply of the server, the files in `models/` of the app's external files folder, and the list inside the APK.
- **Kept:** WorkManager keeps the id of the model, the state of the job and the saved bytes in the app's private `no_backup` folder. The error is in memory only.
- **Out:** the address of the model file, the byte to start from, and since 3k the `User-Agent` "Motif" (problem 2). No token, no account, no text of the user.

## Problems

### 1. Was should fix, now a note: a broken server can make an endless download

**Found at `f964cef`.** A server that ignores the range, answers 200 and cuts the reply just before the end made the app write the file from byte 0 again, without end. Nothing counted the tries: the job gave `Retry` at tries 0, 1, 10, 100 and 1000. By calculation that was up to 14 runs and about 35 GB on the first day for E2B, and about 12 GB a day after it. It takes control of the server or of the host it redirects to, or a plain fault there.

**At `26c34fa`,** the three forms again:

| Form | State | Numbers |
|---|---|---|
| The server ignores the range and always cuts at 390 of 400 bytes | **Closed** | `Retry` in runs 1 to 4, failed in run 5, 390 bytes kept. By calculation at most 5 loads for one tap: about 12 GB for E2B and 17 GB for E4B, where it was without end |
| A 200 with a short body, an empty body or a broken chunk | **Closed** for a wrong or missing length | `ServerError` after one request, and the 100 saved bytes stay. Before, 5, 0 and 0 bytes were left |
| A slow reply | **Unchanged** | One byte each 100 ms with a read timeout of 300 ms: still running after 4 seconds, for a new download and for a resume |

**What is left:**

- **A server that cuts each reply a little later than the last.** It ignores the range and gives one byte more each time. The job was still at `Retry` after 60 of 60 runs, and each run started at byte 0. With a real file the cost is the old one, about 12 GB a day after the first day. A plain fault does not do this for long: a run that ends earlier than the one before ends the job from run 5 on. So it takes a server that wants it (`G/ModelDownloadWorker.kt:68-76`).
- **A 200 that announces the listed size and is then cut** still throws the saved bytes away (`G/ModelTransfer.kt:72`). The probe had 100 saved bytes, and 0 and 5 were left. AC-17 asks for this: a 200 is written from the first byte.
- **The slow reply** holds the job, the notification and the Wi-Fi awake. It loads little. Stop works between two bytes.
- A server that respects the range and gives one new byte each run also goes on (60 of 60 runs). It loads no byte twice, so it costs little.

**Why only a note now:** it takes the real host or the host behind it, the user sees the notification and can tap Stop, and it only runs on an unmetered network. No wrong file gets in.

**If more is wanted:** a highest number of runs for one job, or no second 200 for a job that has saved bytes. A limit for the whole time of a run would close the slow form.

### 2. Closed: the request named the phone's model

**Found at `f964cef`.** No `User-Agent` was set, so Android added the Android version, the phone's model and the build number. This was read in the code of Android 17 (`RuntimeInit.getDefaultUserAgent`).

**At `26c34fa`** the request says `User-Agent: Motif` (`G/ModelTransfer.kt:85`). The probe read it at the first host and at the host after a redirect: "Motif" both times, and nothing about the phone or the computer. Both texts are in the release APK. The hosts now see the name of the app, which is what the developer chose. The request on Android was not read.

### 3. Note: the engine's library has a downloader of its own, and the network rule does not see it

- **Where:** `com.google.ai.edge.litertlm.ModelSync` in `litertlm-android` 0.21.0. `app/src/main/keepRules/` keeps the whole package, so it is in the release APK. `NetworkRulesTest.kt:10` does not name it.
- **What it is:** Java code that can load a model over `http://` or `https://`, with redirects. Part 1 only looked at the native file and did not see it.
- **It does not run today.** In the release APK only `ModelSync` calls `ModelSync`. `Engine`, `Conversation` and `EngineConfig` do not use it, and no code of the project names it. The native code can only fetch through an object that Java gives it.
- **Why it matters:** a later call to `ModelSync` would open a connection without `ModelTransfer`, and the test would stay green. The rule also reads imports only, so `java.net.URL(...)` written in full would pass, as would Android's `DownloadManager` and `WebView`. A search found none of these in the project.
- **Suggested fix:** add `ModelSync` and `RangeFetcher` of `com.google.ai.edge.litertlm`, `android.app.DownloadManager` and `android.webkit` to the rule.

### 4. Note, new with 3k: one run without new bytes can end a long download

- **Where:** `G/ModelDownloadWorker.kt:68-76`.
- **What happens:** the rule counts runs of the job, not runs without new bytes. From run 5 on, the first run that is interrupted and saved nothing ends the job as "Server error". The probe had four runs that each saved 50 new bytes, then one closed connection: failed in run 5.
- **Runs that Android stops count too.** By WorkManager's code each start adds one, and a stop does not take it back. So four times out of the Wi-Fi during a download of several GB are enough to get to run 5. This is from reading.
- **Who can use it:** someone who can disturb the Wi-Fi, such as the owner of the network. They need no key and no certificate. With a connection that always closes, the job ended in run 5. With WorkManager's waits of 30 seconds to 4 minutes that is about 8 minutes. Before 3k such a job went on by itself when the disturbance ended.
- **What it costs:** the saved bytes stay in every such probe, and a tap starts a new job at run 1. So it is a nuisance and no loss. The text "Server error" is wrong in this case.
- **It is not quite what the developer was asked.** The proposal said "after 5 tries without new bytes". The code ends after one such try, when it is the fifth run or a later one. The plan says so openly. See the question at the end.
- **If the proposal is meant word for word:** the job has to remember how many runs in a row saved nothing.

### 5. Note, new with 3k: a reply without a length is always refused

- **Where:** `G/ModelTransfer.kt:113-119`.
- **What happens:** a reply with all the right bytes, but with no `Content-Length` or sent in chunks, is `ServerError` in the first run. At `f964cef` a 200 of this kind was taken.
- **Why it matters:** no attacker gains anything, and refusing is the safe side. But when Hugging Face or the host behind it leaves the length out, no download works at all. HTTP allows that. Nobody has read the headers of the real host yet, because no test may ask it.
- **What to do:** read the length of the real 200 and the real 206 in the first real download (AC-50).

### Not a security problem, for the developer to know

- **Stop and then Continue at once: closed by 3k.** At `f964cef` a late reply of the stopped run emptied the partial file under the new job, and the check failed. Now the stopped run looks for the stop once more before it opens the file (`G/ModelTransfer.kt:71`). The same probe gave 400 right bytes.
- **Delete while the first request waits: closed by 3k.** It left an empty `.part` file. Now it leaves no file.
- **One wrong 200 ends the job at once.** At `f964cef` the job tried again by itself. Now it is "Server error" with the saved bytes kept, as for a 500 or 503 (decision 7 of the plan).
- **A power cut right after the rename** could leave a file with the right size and missing content. The bytes are not forced to the disk before the check (`fd.sync()`), and a Ready file is never checked again. This is from reading, not from a probe. Unchanged.
- **A folder in the place of the partial file** now ends the job in run 5, as "Server error". **A filled folder in the place of the final file** still makes the job try again without end (`Retry` in run 101). It takes `adb` to put one there.
- **AC-18 in `requirements.md`** still says that the job tries again by itself after a lost connection. Since 3k that holds up to run 4, and later only after new bytes.

## The nine points of part 1

| # | Point | Result | Shown by |
|---|---|---|---|
| 1 | SHA-256 before the final name | Closed | `ModelDownloadWorker.kt:81`: `install` runs only after `isIntactFileOf`. Probe: right size and wrong content, from the server and planted as a partial file. Both ended as failed, and `models/` was empty |
| 2 | Never the full size under the final name | Closed | Bytes only go to `name.part` (`ModelFiles.kt:25`). The final name comes from a rename (`ModelFiles.kt:31`). Nothing reserves space |
| 3 | Check repository and revision | Closed | `Model.kt:29-30`. Probe: 9 bad repositories and 6 bad revisions, all refused, also with a line break at the end |
| 4 | Refuse `.` and `..`, delete with `File.delete()` | Closed | `Model.kt:33`, `ModelFiles.kt:35-41`. Probe: see "Delete" below |
| 5 | Stop at the listed size | Closed | `ModelTransfer.kt:74` and `131-142`. Run 1: 5,300 bytes sent on a resume and 5,000 on a new download, for a listed size of 400. The file had 400 bytes both times. Since 3k a reply that announces too much is refused before the file is opened. One that announces the right size and sends more still ends at 400 |
| 6 | HTTPS only, after a redirect too | Closed, by reading | `ModelTransfer.kt:20`. No network security file and no `usesCleartextTraffic` in the release manifest, so Android refuses plain HTTP at target SDK 37. Android's own code sets `setFollowSslRedirects(false)`, so a redirect from HTTPS to HTTP is not followed and ends as `ServerError`. Not run on Android |
| 7 | Delete the engine's cache, no old cache for a new file | Closed | `ModelFiles.kt:41` and `44-45`. The name of the cache holds the file's time and size: `..._1797870533_2481831936...`. On the emulator these are exactly the time and size of the model file. A new file gets another time, so another cache |
| 8 | The engine's own traffic | Closed for what runs today | See "The engine's traffic". Remark: problem 3 |
| 9 | The permissions again | Closed | The next section |

## Permissions

Every `uses-permission` of the merged release manifest. The release APK of run 1 holds the same eight. The manifest of `26c34fa` is the same, byte for byte.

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

Each line is a probe at `26c34fa` with a listed size of 400 bytes. "Kept" means that the 100 saved bytes did not change. The last column says what was different at `f964cef`.

| The server | Result at `26c34fa` | At `f964cef` |
|---|---|---|
| Announces too many bytes, on a resume | `ServerError`, kept | `Complete`, cut at 400 bytes |
| Sends 5,000 bytes without a length | `ServerError`, no file | `Complete`, cut at 400 bytes |
| Announces the right size and sends more | `Complete`, 400 right bytes | Not probed |
| Sends all right bytes without a length or in chunks | `ServerError`, nothing written (problem 5) | Not probed |
| 206 without `Content-Range`, or from another byte | `ServerError`, kept | The same |
| 416, or no HTTP at all | `ServerError`, kept | The same |
| 200 with 5 bytes, with none, or with a broken chunk | `ServerError`, kept | `Interrupted`, saved bytes lost |
| 200 with a negative length | `ServerError`, kept | `Complete` |
| 200 with the listed length, then cut | `Interrupted`, **saved bytes lost** (problem 1) | Not probed |
| Closes the connection with no reply | `Interrupted`, kept. Failed in run 5 (problem 4) | Not probed |
| Says gzip and sends plain bytes | `Complete`, 400 right bytes | The same |
| Sends one byte at a time | Still running after 4 seconds (problem 1) | The same |
| Redirects to itself for ever | `Interrupted` after 21 requests | The same |
| Redirects to `file:`, or from HTTP to HTTPS (the test server has no HTTPS, so the other direction was only read) | `ServerError`, kept. The HTTPS target got no connection | The same |
| Redirects to another host, same scheme | Followed. The second host gets `Range`, `Accept-Encoding` and `User-Agent: Motif`, and no cookie | The same, with the standard `User-Agent` |

- **Any HTTPS host** can be reached through a redirect of `huggingface.co`. AC-8 allows it, and the SHA-256 makes the content safe.
- **The computer's `HttpURLConnection` is not Android's.** The number of redirects, some errors, and how it reads a length together with chunks can differ on a phone.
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
| Network | PASS, with notes 1, 4 and 5 | 18 transfer probes in run 1 and 28 in run 2, 7 probes of a whole job in run 2, and the code of Android 17 |
| Open doors | PASS | Merged release manifest, and WorkManager's code |
| Input from outside | PASS | Probes of files, ids and the fields of the list |
| Permissions | PASS | Merged manifest, merger report and the release APK |
| Libraries | INCONCLUSIVE | No look at known vulnerabilities, see above |
| Release build | PASS | `assembleRelease` passes in both runs, the APK is not debuggable and holds no model file. Not started by this test |
| Release lint | PASS | Run 1 only. `:app` and `:data:generation`: no finding in the `Security` category |
| The project's tests | PASS | Run again at `26c34fa`: `:data:generation` 102, `:domain:generation` 73, `:architecture-tests` 23, no failure. In run 1 `:data:generation` had 96 |
| WebView, login, biometrics, own encryption, sensitive screens, ads | Doesn't apply | Part 3 has none of them |

Evidence is in `evidence/part-3/security/`, with the probe as `SecurityProbeTest.kt.txt`. Files of run 2 have `3k` in their names. The folder is git-ignored. Both probes were removed from the project.

## Not checked

- **Everything that needs the real host:** the redirect of Hugging Face, the host behind it, the certificate check, and the real headers. Since 3k the download depends on one of them, `Content-Length`. Whether the hosts serve a client named "Motif" was not tried either.
- **How WorkManager counts the runs on a phone:** the number of the run was set by hand in the probes. That it grows with each start was read in WorkManager's code.
- **3k on a device:** run 2 used none. The network counter was read at `f964cef` only.
- **A download on Android:** the worker, the notification, Stop in it, a refused redirect to HTTP, and Android's time limit for the service.
- **The worker in the release build.** Only its name, its key and its constructor were read in the APK.
- **Known vulnerabilities** of the new libraries.
- **A very large header** from a hostile server, and how much memory it takes.
- **The engine with the GPU,** on a real phone, and the x86 native files.
- **A hostile file in the real engine,** still open from part 1.
- This looks for common mistakes. It is not a penetration test.

## For part 4

1. **At the first real download (AC-49, AC-50)** read the `Content-Length` of the real 200 and the real 206 first (problem 5). Then look at the log, at the hosts, at the `User-Agent`, and at the notification with and without the permission.
2. **Cut the Wi-Fi more than four times** in that download, and see when the job gives up (problem 4).
3. **Delete only through `DeleteModel`,** never `ModelRepository.delete` alone, or the engine can still have the file open.
4. **Keep the network quiet until the tap** (AC-8). Read the network counter of the app's uid again before and after the first screen.
5. **Run one download in the release build,** so that Hilt really makes the worker after R8.
6. **Ask osv.dev** about `work-runtime` 2.12.0, `hilt-work` 1.4.0, `room-runtime` 2.7.0 and `androidx.sqlite` 2.5.0.

## Questions for the developer

**Answered on 25 December 2026,** with "fix it now as pull request 3k", to a proposal with these three points:

1. When to fix problem 1: now, as pull request 3k.
2. How many tries: the job ends as "Server error" after 5 tries without new bytes. A 200 is taken only with the listed size.
3. The `User-Agent`: only "Motif".

**Open:**

1. Is it right that from the fifth run on a single run without new bytes ends the download (problem 4)? The proposal can also be read as five such tries in a row. AC-18 needs new words in either case.
