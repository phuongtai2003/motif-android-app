# Models on the phone, part 3: security report

25 December 2026. Branch `milestone-3/3-reports`, compared with `main`.

- **Run 1:** commit `f964cef`, pull requests 3a to 3j. The whole report. Emulator `emulator-5554`, Android 17, for reading only.
- **Run 2:** commit `26c34fa`, which adds pull request 3k (#83). 3k fixes problem 1 and note 2 of run 1. All probes ran again, with new ones for 3k. No device.
- **Run 3:** commit `70a257d`, which adds pull request 3l (#84). 3l counts the runs without progress in a row, which answers the open question of run 2. All probes ran again, with new ones for 3l. On the emulator only a list of the app's private files was read.

The report covers the change of part 3, "The download". No request went to a real host, and this test ran no download on Android. The probes ran on the computer against small servers on `127.0.0.1`. Line numbers are those of `70a257d`, unless a line says otherwise.

`G` below is `data/generation/src/main/kotlin/dev/taiphuong/motif/data/generation`.

## Verdict

**Ready, at commit `70a257d`.** There is no must-fix and no open should-fix problem. 3l closes problem 4: a long download no longer ends at one failed connection. It opens no new way in. The endless download of run 1 is a note since 3k, and two forms of it are left. A file with wrong bytes did not get its final name in any probe of the three runs. All nine points of part 1 are closed, two of them with a remark.

One choice of 3l waited for the developer: what counts as progress (problem 6). The developer answered after run 3: "Keep as built". The last question, at the end, was answered in part 4: keep as built.

| # | Problem | At `f964cef` | At `26c34fa` | At `70a257d` |
|---|---|---|---|---|
| 1 | Endless download from a broken server | Should fix | Note, smaller | **Note, smaller again.** Two forms are left |
| 2 | The request names the phone's model | Note | Closed | **Closed** |
| 3 | The engine's library has its own downloader | Note | Note | **Note, unchanged** |
| 4 | One run without new bytes can end a long download | Not there | Note, new with 3k | **Closed** |
| 5 | A reply without a length is always refused | Not there | Note, new with 3k | **Note, unchanged** |
| 6 | Runs with new bytes can count as runs without progress | Not there | Not there | **Note, new with 3l** |

## What needs protecting

- **The file that reaches the engine.** Native code reads it.
- **The user's data volume, storage and battery.** A download is 2.5 or 3.5 GB.
- **In:** the reply of the server, the files in `models/` of the app's external files folder, and the list inside the APK.
- **Kept:** WorkManager keeps the id of the model, the state of the job and the saved bytes in the app's private `no_backup` folder. Since 3l the file `run_history` in the app's private files holds two numbers for each model: the most bytes of the job, and the runs without progress in a row. The error is in memory only.
- **Out:** the address of the model file, the byte to start from, and since 3k the `User-Agent` "Motif" (problem 2). No token, no account, no text of the user.

## Problems

### 1. Was should fix, now a note: a broken server can make an endless download

**Found at `f964cef`.** A server that ignores the range, answers 200 and cuts the reply just before the end made the app write the file from byte 0 again, without end. Nothing counted the tries: the job gave `Retry` at tries 0, 1, 10, 100 and 1000. By calculation that was up to 14 runs and about 35 GB on the first day for E2B, and about 12 GB a day after it. It takes control of the server or of the host it redirects to, or a plain fault there.

**At `26c34fa` and `70a257d`.** For run 3 one real store counted the runs, as in the app.

| Form | At `26c34fa` | At `70a257d` |
|---|---|---|
| Ignores the range, always cuts at 390 of 400 bytes | Ended in run 5 | **Closed.** Ends in run 6: the first run made progress, then five without. By calculation at most 6 loads for one tap, about 15 GB for E2B and 21 GB for E4B |
| Ignores the range, cuts at changing places (40, 360, 40, 360) | Not probed | **Closed.** Ends in run 7 |
| Ignores the range, cuts one byte later each time | Without end, 60 of 60 runs | **Open.** The same, 60 of 60 runs |
| Ignores the range, and Android stops each run before its end | Not probed. By reading: without end | **Open.** 12 of 12 stopped runs, each loaded from byte 0 again, and the count stayed 0 |
| Respects the range, one new byte each run | Without end, 60 of 60 runs | The same. It loads no byte twice, so it costs little |
| 200 with the listed length, cut at once, 100 bytes saved | `Retry` in the one run probed, saved bytes lost | Ends in run 5. The saved bytes are still lost, as AC-17 asks |
| 200 with a short body, an empty body or a broken chunk, and no right length | **Closed.** `ServerError`, saved bytes kept | **Closed.** The same |
| Slow reply, one byte each 100 ms with a read timeout of 300 ms | Still running after 4 seconds | **Unchanged** |

**The two forms that are left:**

- **One byte later each time.** With a real file this still costs about 12 GB a day after the first day. It takes a server that is built for it.
- **Stopped by Android each time.** A run that Android stops never adds to the count, on purpose (`G/ModelDownloadWorker.kt:66-79`). When the server also ignores the range, each run starts at byte 0. **This one needs no hostile server:** a host without support for ranges, together with a Wi-Fi that drops or is too slow for one run, is enough. Run 2 said that a plain fault always ends. That was not right. How long Android lets a run go on, and so how much is loaded, was not measured.

**Why this is a note:** the address points to Hugging Face, whose support for ranges the whole resume depends on. The user sees the notification and can tap Stop. It only runs on an unmetered network, and no wrong file gets in.

**If more is wanted:** a job that has saved bytes and gets a 200 a second time could end as `ServerError`. That closes both forms, because both need a server that ignores the range. It changes AC-17. A limit for the whole time of a run would close the slow form.

### 2. Closed: the request named the phone's model

**Found at `f964cef`.** No `User-Agent` was set, so Android added the Android version, the phone's model and the build number. This was read in the code of Android 17 (`RuntimeInit.getDefaultUserAgent`).

**Since `26c34fa`** the request says `User-Agent: Motif` (`G/ModelTransfer.kt:85`). The probe read it at the first host and at the host after a redirect: "Motif" both times, and nothing about the phone or the computer. Both texts are in the release APK. The hosts now see the name of the app, which is what the developer chose. The request on Android was not read.

### 3. Note: the engine's library has a downloader of its own, and the network rule does not see it

- **Where:** `com.google.ai.edge.litertlm.ModelSync` in `litertlm-android` 0.21.0. `app/src/main/keepRules/` keeps the whole package, so it is in the release APK. `NetworkRulesTest.kt:10` does not name it.
- **What it is:** Java code that can load a model over `http://` or `https://`, with redirects. Part 1 only looked at the native file and did not see it.
- **It does not run today.** In the release APK only `ModelSync` calls `ModelSync`. `Engine`, `Conversation` and `EngineConfig` do not use it, and no code of the project names it. The native code can only fetch through an object that Java gives it.
- **Why it matters:** a later call to `ModelSync` would open a connection without `ModelTransfer`, and the test would stay green. The rule also reads imports only, so `java.net.URL(...)` written in full would pass, as would Android's `DownloadManager` and `WebView`. A search found none of these in the project.
- **Suggested fix:** add `ModelSync` and `RangeFetcher` of `com.google.ai.edge.litertlm`, `android.app.DownloadManager` and `android.webkit` to the rule.

### 4. Closed: one run without new bytes could end a long download

**Found at `26c34fa`.** The rule of 3k counted every run of the job, also runs with new bytes and runs that Android stopped. From run 5 on, the first run without new bytes ended the job. The probe had four good runs and then one closed connection: failed in run 5.

**At `70a257d`** the runs without progress are counted in a row (`G/ModelDownloadWorker.kt:87-91`). The same probe again:

| Case | Result |
|---|---|
| Four good runs, one closed connection, then a good server | `Success` in run 6 |
| Four good runs, then only closed connections | Failed in run 9, 300 bytes kept |
| Only closed connections from the start | Failed in run 5, 100 bytes kept |
| Four closed connections, then five new bytes, over and over | Still going after 60 runs |

**What it takes now to end a download:** five failed runs in a row without progress. With WorkManager's waits, by calculation:

- From the start of a job: 30 seconds, 1, 2 and 4 minutes, so about 8 minutes, plus the time of the tries.
- After four good runs: about 2 hours. The waits grow with every run of the job, also with good ones, up to 5 hours each.

So someone who disturbs the Wi-Fi can still end a new download in about 8 minutes, when no byte gets through in all that time. That is the rule the developer chose. The saved bytes stay, and a tap goes on from them. The text "Server error" does not name the real cause.

### 5. Note, new with 3k: a reply without a length is always refused

- **Where:** `G/ModelTransfer.kt:113-119`.
- **What happens:** a reply with all the right bytes, but with no `Content-Length` or sent in chunks, is `ServerError` in the first run. At `f964cef` a 200 of this kind was taken.
- **Why it matters:** no attacker gains anything, and refusing is the safe side. But when Hugging Face or the host behind it leaves the length out, no download works at all. HTTP allows that. Nobody has read the headers of the real host yet, because no test may ask it.
- **What to do:** read the length of the real 200 and the real 206 in the first real download (AC-50).

### 6. Note, new with 3l: runs with new bytes can count as runs without progress

- **Where:** `G/RunHistoryStore.kt:39-48`.
- **What happens:** progress is measured against the most bytes that the file ever had in this job. When a 200 throws saved bytes away, the runs after it have to get above the old size first. The probe had 300 saved bytes, one 200 that was cut at 40, and then a good server that gave 40 new bytes in each run: 80, 120, 160, 200. The job ended in run 5, although four runs in a row had saved new bytes.
- **Who can use it:** only the server, and it must send one 200 that is cut. A person in the Wi-Fi can't make the real server do that.
- **What it costs:** a tap. The 200 bytes stayed, and a new job starts with the size that is there.
- **Why it is so:** the other reading, "more than before this run", would let the server that cuts at changing places go on without end. The builder chose this on purpose. **The developer answered after run 3: "Keep as built".**

### What 3l could have opened, and did not

- **Another app or a backup can't read or change the store.** It is `files/datastore/run_history.preferences_pb` in the app's private storage. On the emulator that folder belongs to the app alone (`drwx------`). The file is not there yet, because no job has run. `allowBackup` is false, and the rules leave out all files.
- **It holds no user data:** the model's name from the list and two numbers. They stay after a delete.
- **Model ids can't collide.** Each key is a fixed start and the id behind it. The ids `x`, `most_bytes/x`, `runs_without_progress/x`, `../x` and an empty one gave ten different keys, and no file outside the store.
- **A server can't lower the numbers.** It can only start the count again by giving more bytes than ever before in this job.
- **Old numbers do no harm.** A new job over old numbers (390 bytes, count 4) started again at 100 bytes and count 0. When that start could not be saved, the job ended at its first failed run. That is the safe side.
- **A new process keeps the count.** With the store opened again after each run, the job still ended in run 6.
- **A broken store file** is replaced by an empty one, and the job then gets one more row of tries: broken once, it ended in run 10 and not in run 6. Only a file that breaks after every run brings the endless download back (20 of 20 runs). That takes access to the app's private files.
- **A stopped job is not held open.** The worker saves its progress even when it is stopped (`NonCancellable`, `G/ModelDownloadWorker.kt:84-85`). The 12 stopped runs ended about 100 ms after the stop, and this time holds the wait for the server's next byte. None of them gave a result, so the stop is not hidden.
- **Stop, then Continue at once.** The old run and the new job write the same numbers. The new job still ended as `Success` with the whole file. When its reply was cut at 200 bytes, it was counted once as without progress, because the old run had already saved the size 200. It costs one of five tries and no more.
- **Delete during a run** left no file. The new job sets the numbers again.

### Not a security problem, for the developer to know

- **A store that can't be written** ends the job as "Server error" at the first run that is cut off, also after 100 new bytes. A run that loads the whole file still ends as `Success`. Nobody can cause this from outside.
- **Stop and then Continue at once: closed by 3k.** At `f964cef` a late reply of the stopped run emptied the partial file under the new job, and the check failed. Now the stopped run looks for the stop once more before it opens the file (`G/ModelTransfer.kt:71`). The same probe gave 400 right bytes, at `26c34fa` and `70a257d`.
- **Delete while the first request waits: closed by 3k.** It left an empty `.part` file. Now it leaves no file.
- **One wrong 200 ends the job at once.** At `f964cef` the job tried again by itself. Since 3k it is "Server error" with the saved bytes kept, as for a 500 or 503 (decision 7 of the plan).
- **A power cut right after the rename** could leave a file with the right size and missing content. The bytes are not forced to the disk before the check (`fd.sync()`), and a Ready file is never checked again. This is from reading, not from a probe. Unchanged.
- **A folder in the place of the partial file** ends the job in run 5, as "Server error". **A filled folder in the place of the final file** still makes the job try again without end (`Retry` in run 101), because only a cut transfer counts. It takes `adb` to put one there.
- **AC-18 and decision 15 of `requirements.md`** get new words after this run. They should say: five runs in a row, what counts as progress, that a run stopped by Android never adds to the count, that a tap starts a new count, that the saved bytes stay, and that there is no limit for runs with progress.

## The nine points of part 1

| # | Point | Result | Shown by |
|---|---|---|---|
| 1 | SHA-256 before the final name | Closed | `ModelDownloadWorker.kt:96`: `install` runs only after `isIntactFileOf`. Probe: right size and wrong content, from the server and planted as a partial file. Both ended as failed, and `models/` was empty |
| 2 | Never the full size under the final name | Closed | Bytes only go to `name.part` (`ModelFiles.kt:25`). The final name comes from a rename (`ModelFiles.kt:31`). Nothing reserves space |
| 3 | Check repository and revision | Closed | `Model.kt:29-30`. Probe: 9 bad repositories and 6 bad revisions, all refused, also with a line break at the end |
| 4 | Refuse `.` and `..`, delete with `File.delete()` | Closed | `Model.kt:33`, `ModelFiles.kt:35-41`. Probe: see "Delete" below |
| 5 | Stop at the listed size | Closed | `ModelTransfer.kt:74` and `131-142`. Run 1: 5,300 bytes sent on a resume and 5,000 on a new download, for a listed size of 400. The file had 400 bytes both times. Since 3k a reply that announces too much is refused before the file is opened. One that announces the right size and sends more still ends at 400 |
| 6 | HTTPS only, after a redirect too | Closed, by reading | `ModelTransfer.kt:20`. No network security file and no `usesCleartextTraffic` in the release manifest, so Android refuses plain HTTP at target SDK 37. Android's own code sets `setFollowSslRedirects(false)`, so a redirect from HTTPS to HTTP is not followed and ends as `ServerError`. Not run on Android |
| 7 | Delete the engine's cache, no old cache for a new file | Closed | `ModelFiles.kt:41` and `44-45`. The name of the cache holds the file's time and size: `..._1797870533_2481831936...`. On the emulator these are exactly the time and size of the model file. A new file gets another time, so another cache |
| 8 | The engine's own traffic | Closed for what runs today | See "The engine's traffic". Remark: problem 3 |
| 9 | The permissions again | Closed | The next section |

## Permissions

Every `uses-permission` of the merged release manifest. The release APK of run 1 holds the same eight. The manifests of `26c34fa` and `70a257d` are the same, byte for byte, and the release APK of `70a257d` was read again: eight.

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

Each line is a probe with a listed size of 400 bytes. "Kept" means that the 100 saved bytes did not change. All probes ran at `26c34fa` and again at `70a257d`, with the same results. The last column says what was different at `f964cef`.

| The server | Result at `26c34fa` and `70a257d` | At `f964cef` |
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
| Closes the connection with no reply | `Interrupted`, kept. Failed in run 5 when it goes on so from the start (problem 4) | Not probed |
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
| Stored data | PASS | At `f964cef` WorkManager's database on the emulator was in `no_backup` and held 0 jobs. The store of 3l is in private storage and holds no user data. Backup is off |
| Network | PASS, with notes 1, 5 and 6 | 18 transfer probes in run 1, 28 in runs 2 and 3. Probes of a whole job: 7 in run 2, 21 in run 3 and 4 with a stop or a delete. The code of Android 17 |
| Open doors | PASS | Merged release manifest, and WorkManager's code |
| Input from outside | PASS | Probes of files, ids and the fields of the list |
| Permissions | PASS | Merged manifest, merger report and the release APK |
| Libraries | INCONCLUSIVE | No look at known vulnerabilities, see above |
| Release build | PASS | `assembleRelease` passes in all three runs, the APK is not debuggable and holds no model file. Not started by this test |
| Release lint | PASS | Run 1 only. `:app` and `:data:generation`: no finding in the `Security` category |
| The project's tests | PASS | Run again at `70a257d`: `:data:generation` 114, `:domain:generation` 73, `:architecture-tests` 23, no failure. `:data:generation` had 96 in run 1 and 102 in run 2 |
| WebView, login, biometrics, own encryption, sensitive screens, ads | Doesn't apply | Part 3 has none of them |

Evidence is in `evidence/part-3/security/`, with the probe as `SecurityProbeTest.kt.txt`. Files of run 2 have `3k` in their names, files of run 3 `3l`. The folder is git-ignored. All probes were removed from the project.

## Not checked

- **Everything that needs the real host:** the redirect of Hugging Face, the host behind it, the certificate check, and the real headers. Since 3k the download depends on one of them, `Content-Length`. Whether the hosts serve a client named "Motif" was not tried either.
- **How WorkManager counts the runs on a phone:** the number of the run was set by hand in the probes. That it grows with each start was read in WorkManager's code.
- **3k and 3l on a device:** no job ran there, so the store file was never seen on Android. The network counter was read at `f964cef` only.
- **How long Android lets one run go on,** and how WorkManager starts the next run after a stop. The "stopped by Android" of the probe was a cancel from the test.
- **A download on Android:** the worker, the notification, Stop in it, a refused redirect to HTTP, and Android's time limit for the service.
- **The worker in the release build.** Only its name, its key and its constructor were read in the APK.
- **Known vulnerabilities** of the new libraries.
- **A very large header** from a hostile server, and how much memory it takes.
- **The engine with the GPU,** on a real phone, and the x86 native files.
- **A hostile file in the real engine,** still open from part 1.
- This looks for common mistakes. It is not a penetration test.

## For part 4

1. **At the first real download (AC-49, AC-50)** read the `Content-Length` of the real 200 and the real 206 first (problem 5). Then look at the log, at the hosts, at the `User-Agent`, and at the notification with and without the permission.
2. **Cut the Wi-Fi more than five times** in that download. It should go on. Look whether each stopped run goes on from its saved bytes with a 206, because a 200 would load the file again each time (problem 1).
3. **Delete only through `DeleteModel`,** never `ModelRepository.delete` alone, or the engine can still have the file open.
4. **Keep the network quiet until the tap** (AC-8). Read the network counter of the app's uid again before and after the first screen.
5. **Run one download in the release build,** so that Hilt really makes the worker after R8.
6. **Ask osv.dev** about `work-runtime` 2.12.0, `hilt-work` 1.4.0, `room-runtime` 2.7.0 and `androidx.sqlite` 2.5.0.

## Questions for the developer

**Answered on 25 December 2026,** with "fix it now as pull request 3k", to a proposal with these three points:

1. When to fix problem 1: now, as pull request 3k.
2. How many tries: the job ends as "Server error" after 5 tries without new bytes. A 200 is taken only with the listed size.
3. The `User-Agent`: only "Motif".

The question of run 2, whether one run without new bytes may end a download from the fifth run on: **"Count in a row".** Built in pull request 3l, which closes problem 4.

The question of run 3, what counts as progress (problem 6): **"Keep as built".** Progress stays: more bytes than the file ever had in this job. The cost was known: this reading ends a good download in a rare case. The other reading, more bytes than before this run, lets a server that cuts at changing places go on without end.

The question whether the two forms that are left of problem 1 are fine as they are, or whether a second 200 should end a job that has saved bytes: **keep as built.** The developer chose to decide after six Wi-Fi cuts on an emulator in part 4. They were made on 25 December 2026. All six resumes went on from the saved bytes, so the host never answered 200 to a resume. AC-17 does not change.

**Open:** nothing.
