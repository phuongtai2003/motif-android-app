# Models on the phone, part 4: security report

25 December 2026. Commit `4c70dc1` on `milestone-3/4k8-start-without-extras`, compared with `main`. No device was used by this test.

The report covers the change of part 4, "The screens": pull requests 4a to 4k8. It was tested three times: up to 4k2, after the fixes of 4k3 to 4k5, and after the fixes of 4k7 and 4k8. This test sent no request to a real host. Its probes ran on the computer against small servers on `127.0.0.1`. What is said about a device comes from the builder's evidence files, which were read and compared with the code. The release APK that was read is the one of this commit (68,661,590 bytes, SHA-256 starts with `73f7f98bdf37539b`).

`G` below is `data/generation/src/main/kotlin/dev/taiphuong/motif/data/generation`, and `S` is `feature/settings/impl/src/main/kotlin/dev/taiphuong/motif/feature/settings/impl`.

## Verdict

**Ready, at commit `4c70dc1`.** There is no must-fix problem and no open should-fix problem. Problems 1, 2, 5 and 7 are fixed. Note 6 is partly fixed. Three notes are open: 3, 4 and what is left of 6. No request leaves the phone before a tap, and a file with wrong bytes did not get its final name in any probe.

**What this covers:** the app code at `4c70dc1`. The last two changes of app code are `7d1692b` (4k7, `ModelTransfer.kt`) and `4c70dc1` (4k8, `MainActivity.kt`), and the third test attacked both. The probes of the first two tests ran on older commits. Those that touch the download of a reply ran again.

| # | Problem | Severity | State now |
|---|---|---|---|
| 1 | The short wait of 4e3 made the endless download of part 3 about nine times larger | Should fix | **Fixed** in 4k4, commit `448f08e`. What the limit does not hold is note 6 |
| 2 | The serial number of the developer's phone was in the plan | Should fix | **Fixed** in the branches. Old commits can stay on GitHub for a while |
| 3 | The release build saves short, changing names of the screens | Note | Open. Older. Part 4 adds three screens |
| 4 | The network rule can be passed with a wildcard import | Note | Open. New rule |
| 5 | guava 33.5.0-android has a known vulnerability | High at osv.dev, low in this app | **Fixed** in 4k5, commit `d71f732` |
| 6 | The byte limit does not count all traffic, and Stop did not end every reply | Note | **Partly fixed** in 4k7, commit `7d1692b`. A hostile server can still cause traffic that is not counted. Stop now ends it |
| 7 | Another app could hand Java-serialized data to the start screen | Note | **Fixed** in 4k8, commit `4c70dc1` |

## What needs protecting

- **The file that reaches the engine.** Native code reads it.
- **The user's data volume, storage and battery.** A download is 2.5 or 3.5 GB, and part 4 adds the first button that starts one.
- **In:** taps, the reply of the server, the files in `models/`, and the state that Android gives back after it closed the app.
- **Kept:** new is one value, `choice_answered`, true or missing. It is in `files/datastore/models.preferences_pb`, next to the name of the picked model.
- **Out:** the address of the model file, the byte to start from and the `User-Agent` "Motif". No token, no account, no text of the user.

## Problems

### 1. Fixed: the short wait made the endless download much larger

- **What was wrong:** a server ignores the range and cuts its reply one byte later each time, or it ignores the range and Android stops each run. Every run then loaded the file from byte 0 again, and nothing ended the job. Part 3 called this a note, because the doubling wait kept it at about 12 GB a day after the first day. 4e3 replaced that wait with 10 seconds times the number of the run. By calculation the volume for E2B went from 32 GB to 278 GB on the first day, and for E4B from 45 GB to 363 GB.
- **The developer's answer:** "Limit bytes per download" (answer 16 of the plan, AC-58).
- **The fix:** 4k4, commit `448f08e`. `G/RunHistoryStore.kt` saves the bytes that all runs of a job received. `G/ModelDownloadWorker.kt` ends the job as "Server error" when they are above 3 times the size of the file. It looks after a cut and before each run.

The probes used a file of 400 bytes. They ran on the HTTP code of the computer and on Android's own HTTP code (from the Android 17 library of Robolectric). Both gave the same numbers here:

| Server | Before 4k4 | Now | Now, shown by |
|---|---|---|---|
| Ignores the range, one byte later each time | 60 loads in 60 runs, no end | Failed in run 4, 1,210 bytes, 3.0 times the file | `probe-5-limit-*.txt` |
| Ignores the range, Android stops each run | 12 of 12 runs loaded, no end | Four runs loaded 1,560 bytes, 3.9 times. The next run failed without a request | `probe-5-limit-*.txt` |
| Always cut at 390 of 400 | Failed in run 11 | Failed in run 4, 3.9 times | `probe-5-limit-*.txt` |
| Cuts chosen to stay just below the limit, then a whole file | Not tried | `Success` in run 5, 1,600 bytes, exactly 4.0 times | `probe-6-limit-*.txt` |
| Good server, 206, cut after every 20 bytes | Not tried | `Success` in run 20, 400 bytes, 1.0 times. No false alarm | `probe-6-limit-*.txt` |

`*` is `jvm` for the HTTP code of the computer and `android` for Android's own. The numbers "Before 4k4" are in `probe-4-files-and-worker.txt`.

**Three rows of the `probe-5-limit` files prove nothing:** "just below the limit", "good server, 206" and "Content-Length and chunked at once". That run used the folders of an earlier run, so the worker found a finished file and gave `Success` with 0 requests. The three rows ran again in new folders, and the `probe-6-limit` files hold the result.

- **Ways around the count that were tried:**
  - A new process with the saved file: the count stays, and the job failed in run 4 (`probe-5-files.txt`).
  - A second model: it has its own count (`probe-5-limit-*.txt`), and only one job runs at a time (by reading).
  - A job that starts again at run 0 without a tap: WorkManager 2.12.0 sets the run number back only for periodic work, and this job is not periodic.
  - An overflow: the count is a 64-bit number.
  - A reply with more bytes than the file: at most the missing bytes are read in a run.
- **What stays open, as the builder says:**
  - **A run whose process Android kills** saves nothing, so its bytes are not counted. If every run is killed, nothing ends the job. This comes from reading.
  - **A history file that is damaged after each run** starts the count at 0. The probe loaded 39 times the file in 40 runs and had no end (`probe-5-limit-*.txt`). The probe damaged the file by hand each time. A server can't do that.
  - **A false alarm:** a complete partial file with a count above the limit ends as failed in the next run. The file stays, and after a tap the job ended as `Success` with 0 requests (`probe-5-limit-*.txt`).

**The worst case now,** for file bytes that the app counts:

| | For one tap | A day without a new tap |
|---|---|---|
| E2B | Up to 9.93 GB (4 times 2.48 GB) | The same 9.93 GB, once. The job is over and does not start again by itself |
| E4B | Up to 13.94 GB (4 times 3.49 GB) | The same 13.94 GB, once |

Each new tap on Download, Continue or Retry allows this amount again. Note 6 is the exception.

### 2. Fixed: the serial number of the developer's phone was in the plan

- **What was wrong:** the serial number stood four times in `plan-part-4.md`, from the first commit of 4a. The repository is public, and 17 branches with it were pushed. It was never in `main`.
- **The developer's answer:** "Rewrite the branches".
- **The fix:** the text is now `<vivo-serial>` in every commit, and the branches were pushed again. The commit that adds the plan is now `345390e`.
- **Checked:** no commit in `main..HEAD` adds or removes the serial number, no file in any of these 61 commits holds it, and no commit message does. No `milestone-3/4*` branch holds it, here or in the last known state of the remote. There are no tags.
- **Found in the third test:** the rewrite left 18 backup refs in the local repository, under `refs/original/`. They still hold the old text. A normal push does not send them, but `git push --mirror` would. They can be deleted when nobody needs the old state any more.
- **What stays:** GitHub can still show the old commits for a while to someone who knows an old ID, for example from a pull request. Only GitHub support can remove them for good. Copies that others made can't be taken back.

### 3. Note: the release build saves short, changing names of the screens

- **Where:** `app/src/main/kotlin/dev/taiphuong/motif/MotifApp.kt:50`, `rememberNavBackStack`. Navigation 3 saves the class name of each screen and finds the class again with `Class.forName`. R8 renames these classes: in this APK (read again at `4c70dc1`) `ChooseModelNavKey` is `cw`, `AiModelsNavKey` is `m4`, and `FeedNavKey` is `uu0`.
- **What could happen:** the names can differ in the next version. If Android gives a saved state back after an update, the name can belong to another class, and the app could crash at that start.
- **Why it is only a note:** no attacker gains anything, because only Android and the app write this state. There is no released version yet. This is from reading and was not tried. It is older than part 4.
- **Fix:** a keep rule for the names of classes that implement `NavKey`, before the first real release.

### 4. Note: a wildcard import passes the network rule

- **Where:** `architecture-tests/src/test/kotlin/dev/taiphuong/motif/architecture/NetworkRulesTest.kt:12-17` and `37-38`.
- **What happens:** the rule looks for the full name `com.google.ai.edge.litertlm.ModelSync`. A file with `import com.google.ai.edge.litertlm.*` and a call to `ModelSync` does not hold that text. The same is true for `android.app.*`. Whether ktlint refuses such an import was not tried.
- **Why it is only a note:** no file does this today. Only a mistake of a later builder would.
- **Fix, if wanted:** the rule also refuses a wildcard import of these packages.

### 5. Fixed: guava 33.5.0-android has a known vulnerability

- **What was wrong:** osv.dev knows `GHSA-xxph-c9ww-hj94` (CVE-2026-102554, high). When `CompactHashMap`, `CompactHashSet` or `MapMakerInternalMap` are read from hostile Java-serialized data, they can use up the memory. The engine brings guava in, since part 3.
- **The developer's answer:** "Pin guava 33.7.2 now" (answer 17 of the plan).
- **The fix:** a constraint in `data/generation/build.gradle.kts`, commit `d71f732`. In the saved dependency lists, both requests for guava end at 33.7.2-android: 32.0.0-jre and 33.5.0-android. The saved answer of osv.dev for 33.7.2-android is empty.
- **In the release APK:** R8 removed the three classes. None of them is in its mapping file. So the hole can't be reached in this release build. A debug build holds all of guava, and there the pin counts.
- **Does anything read such data from outside?** Not any more. The start screen did, until 4k8: see problem 7. WorkManager also has code that reads it (`Data.fromByteArray` and two converters), but only from its own database, which other apps can't write. Nothing reads it from the network. The code of Motif itself has no such call.

### 6. Partly fixed: the byte limit does not count all traffic, and Stop did not end every reply

- **What was wrong:** the app counts the bytes that it reads from a reply. Android's HTTP code can load more and throw it away. Padded chunks and an endless row of `100 Continue` replies used this, and Stop did not end the second one.
- **The developer's answer:** "Fix both", for this note and note 7 (answer 18 of the plan, AC-59).
- **The fix:** 4k7, commit `7d1692b`, in `G/ModelTransfer.kt`. A reply with a `Transfer-Encoding` header is a server error. A reply must start within 30 seconds, all redirects included. Stop ends the connection.

The same probes before and after, with Android's HTTP code (`probe-7-android.txt`). "Sent" is what the server could write until the connection ended. Part of it can still have been in the buffers of the computer.

| Server | Before 4k7 | Now |
|---|---|---|
| Padded chunks | `Success`, 763,600 bytes for a file of 400 | Failed in run 1, no byte saved, at most 551,701 bytes sent |
| One chunk with a text that never ends, up to 20 MB | Not tried | Failed in run 1, 180,000 bytes sent |
| Endless `100 Continue`, with the limit of the app | No end while the server sent | The run ended after 30,021 ms |
| The same with a limit of 1 second, whole job | Not tried | Failed after 10 runs of 1 second |
| Stop during endless `100 Continue` | Back after 5.3 seconds, when the server had finished | Back after 3 ms. 1,030 bytes more, then nothing |
| Stop while the server says nothing | Not tried | Back after 1 ms |
| Stop while the body stands still | Not tried | Back after 6 ms, the 100 saved bytes stay |
| Redirects with 100 kB each, then cut at 390 | Failed in run 4, 3,601,560 bytes sent | The same. All redirects of a run now share the 30 seconds |

**Attacks on the fix that did not work:**

- **Other spellings.** Small and capital letters, `identity`, an empty value, `gzip, chunked`, a value on the next line and two such headers are all refused. A space or tab before the colon, a header that belongs to the line before it, `Transfer_Encoding` and a `Trailer` pass the check. But then Android does not read chunks either: it takes the first 400 bytes as the file, and the padding ends as wrong content. Nothing is hidden.
- **`Content-Encoding: gzip`** changes nothing. The bytes are counted as they come.
- **HTTP/2** is not possible. Android's code offers only HTTP/1.1 for HTTPS (by reading).
- **A body longer than its length:** the app read 400 bytes and closed the connection. The server had written 550,400 bytes.
- **Slow redirects** of 400 ms each ended at the limit of 1 second.
- **Stop and the saved bytes.** A good server and 29 stops at random times: no wrong byte, no byte saved after the stop, no saved byte missing in the count, slowest stop 5 ms. The next run ended as `Success`.
- **Stop and the exceptions.** All 60 stops of a slow transfer gave a `CancellationException`. Another 400 stops and 400 very short time limits in the middle of redirects and headers gave no other exception, and nothing hung (`probe-7-race-android.txt`).
- **A good download that is cut** every 20 bytes still ended as `Success` in run 20 with 400 bytes. A reply that starts just before the limit has as much time as before for its body.
- **The loop that disconnects** ends when the read ends. During the DNS lookup a disconnect does nothing, so there a stop waits for the lookup. That is by reading.

**What is left, each one a note:**

- **6a. Note: throw-away replies, then one new byte.** The byte counts as progress, so the rule of ten runs does not end the job. The probe had no end in 25 runs, with 25 bytes counted and 7,253,285 sent, at a limit of 1 second. By calculation for E2B, with 30 seconds in each run and the waits of WorkManager: 128 runs and 46 GB on the first day, 55 runs and 20 GB on the second, 9 GB on the seventh and 4 GB on the thirtieth. The builder's 46 GB is right.
- **6b. Note, found in the third test: traffic hidden in the encryption.** The server chooses how it packs the bytes into TLS records. With 1 byte in each record, a file of 4,000 bytes was `Complete`, 4,000 bytes were counted, and 157,782 came over the line, 39 times as much (`probe-7-tls.txt`, on the HTTP code of the computer only). TLS 1.3 also allows up to about 16 kB of padding in a record. That was not tried. The app can't see any of this, the 30 seconds do not cover it, and only the speed of the line and Android end it.
- **6c. Note: a very slow body.** A server that sends one byte before each 60 seconds pass keeps a run open without real traffic. It costs battery and keeps the notification. Android's 6 hours a day in the background end it, or Stop.
- **Why these are notes:** each needs control of Hugging Face or of the host it redirects to. HTTPS keeps others out. Stop works in all of them. No private data and no wrong file is involved.
- **Fix, if wanted:** count what Android counted for the app (`TrafficStats.getUidRxBytes`) in place of the bytes read. That would close 6a and 6b. A lowest speed for the body would close 6c.

**The worst case now, for traffic that is not counted.** By calculation, at the speed of the phone run:

| | For one tap | In a day without a new tap |
|---|---|---|
| A reply that never starts | 10 times 30 seconds: 3.6 GB for E2B, 3.3 GB for E4B | The same, once |
| 6a | No end | E2B 46 GB, then 20 GB on the second day. E4B 43 GB, then 18 GB |
| 6b | No limit in the app | About 260 GB in the 6 hours that Android allows in the background, at most about 1,036 GB. This is the same as before 4k7 |

### 7. Fixed: another app could hand Java-serialized data to the start screen

- **What was wrong:** any app can open the start screen. Hilt makes a `SavedStateHandle` for `MainViewModel`, and that step read all extras of the start intent.
- **The developer's answer:** "Fix both" (answer 18 of the plan, AC-60).
- **The fix:** 4k8, commit `4c70dc1`. `MainActivity` replaces the extras with an empty bundle before `super.onCreate`.
- **The probe,** now with the real `MainActivity` and Hilt (`probe-7-activity.txt`):

| Case | Result |
|---|---|
| A plain activity without the fix, to check the probe | The object was read once |
| The same with a class that does not exist | `BadParcelableException`. So the crash was real |
| `MainActivity` with the object | Started, 0 objects read, no extra left |
| `MainActivity` with a class that does not exist | Started |
| The object in a new intent while it runs, also when the activity is made again after it | 0 objects read |
| Made again from a saved state with the first intent | 0 objects read |
| The object inside the clip data, with a data address | 0 objects read |

- **Other ways in:** the three other exported parts of the release manifest need `BIND_JOB_SERVICE` or `DUMP`, which other apps can't get. The manifest did not change.

### Looked risky, but isn't

- **The new memory rule of 4k3** (`G/PhoneMemory.kt`, commit `01ced08`) can't hide a warning by a wide margin. It takes `totalMem` and rounds up to whole GB, so it adds less than 1 GB. A phone with 7.1 GB counts as 8 GB and gets no question for E2B. That is meant for phones sold with 8 GB. The old rule said "7 GB" for an emulator with 3.9 GB, and the new one says "4 GB". So the new rule warns more often. The question is advice, not a lock.

- **The id that waits for the notification dialog** is saved and read back (`S/NotificationQuestion.kt:24-27`). It is only compared with the list. An unknown id gives `NotNeeded` and starts nothing (`G/HuggingFaceModelRepository.kt:66-69`).
- **A download without an answer to the dialog.** The download goes on whatever the dialog returns. The user had tapped Download before it, and AC-15 asks for this.
- **The memory question can't be skipped by a fast tap.** The ViewModel waits for the first list (`S/AiModelsViewModel.kt:53-60`). In the release run the question showed and nothing was loaded before "Download anyway".
- **Delete can't remove something else.** The id is looked up in the list inside the signed APK, and the file name comes from there. `/`, `\`, `.` and `..` are refused (`domain/generation/.../Model.kt:32-33`). Only `File.delete()` is used (`G/ModelFiles.kt:34-45`). The probe left similar names, a folder, `benchmarks/` and the target of a link in place.
- **The cache files of the engine** are named `gemma-4-E2B-it.litertlm_1797870533_2481831936...` on the emulator. They start with the file name and `_`, which is what Delete looks for. The name of E2B is not the start of the name of E4B.
- **`MainActivity` can be opened by any app,** as every start screen. Its own code does not read its intent. A library did, until 4k8: see problem 7. The first screen comes from the rule only (`MainViewModel.kt:29-32`). No screen starts a download when it opens.
- **The test screen** is in the release APK, as before. Its button needs a debuggable app, and the release APK is not.
- **An old job goes on at the start of the app** after a force stop, because the app now makes the repository at each start. That is a download the user asked for and did not stop.
- **A stored answer that is lost or damaged** shows "Choose a model" once more. It starts nothing.
- **Another app that draws over the buttons.** The lowest Android version is 12, and since then Android blocks touches that go through a window of another app.

## Points of the earlier reports

| Point | From | Result | Shown by |
|---|---|---|---|
| Read the length of the real 200 and 206 (problem 5) | part 3, 1 | Closed | `header-check.txt`: 200 with 2,481,831,936 and 206 with 100 bytes and `bytes 2481831836-2481831935/2481831936`. Three whole downloads worked on a phone |
| The log | part 3, 1 | Closed | Three logs searched again (804, 290 and 369 lines): no address, no token. WorkManager writes the id of the job, the worker class and the saved bytes |
| The hosts | part 3, 1 | Closed, with a remark | `huggingface.co`, then `us.aws.cdn.hf.co`. The capture did not see the Wi-Fi of the emulator, so the names come from the redirect and the open connections of the emulator. Other connections there could not be tied to an app |
| The real `User-Agent` | part 3, 1 | **Open, by plan** | Not read on Android. Set in `G/ModelTransfer.kt:103`. The probe read "Motif" at both hosts |
| The notification with and without the permission | part 3, 1 | Closed | 0 notifications after "Don't allow", and the download ran. With the permission one, with "Stop", private on the lock screen |
| More than five Wi-Fi cuts, with a 206 each time (problem 1) | part 3, 2 | Closed for the real host | Six cuts, then three more with 4e3. The size never dropped. The server side is problem 1 above, now fixed |
| Delete only through `DeleteModel` | part 3, 3 | Closed | `S/AiModelsViewModel.kt:97`, and `ModelRulesTest.kt:54-60` |
| Keep the network quiet until the tap (AC-8) | part 3, 4 | Closed | The counter of the app had no entry on Feed, Settings and "AI models", after 36 seconds on "Choose a model" with Wi-Fi on, and while the dialog was open. Other apps had entries at the same time |
| One download in the release build | part 3, 5 | Closed | The build that is not debuggable loaded 23,274,545 bytes, stopped and deleted them. So Hilt makes the worker after R8. No whole file was loaded in that build |
| Ask osv.dev | part 3, 6 | Closed | See "Libraries" |
| The engine's own downloader (problem 3) | part 3 | Closed, with note 4 | `NetworkRulesTest.kt:12-35`. `ModelSync` is still in the APK, and no code of the project names it |
| Runs with new bytes that count as runs without progress (problem 6) | part 3 | Smaller | "Keep as built". With ten runs, the good server of the old probe now ends as `Success` in run 10. Before, the job failed in run 5 |
| The count of the runs and the store on Android | part 3 | Closed | Run count 8 after the cuts, and `run_history.preferences_pb` with `-rw-------` in a folder with `drwx------` |
| How long Android lets a run go on | part 3 | Closed for the two sizes | One run of 313 seconds on the phone, 137 seconds of it in deep sleep. The 6-hour limit was not reached |
| A redirect to HTTP, a wrong certificate | part 3 | **Open, by plan** | By reading only. Both need a test server |
| A very large header | part 3 | Closed for the computer | 2 MB of headers ended as `Interrupted`, with no file. Tried in the first test only |
| Delete of the engine's cache on a device | part 1, 7 | **Half open** | The names fit. The delete of a ready model on a device is planned for part 6 |
| A hostile file in the real engine, the GPU, the x86 files | parts 1 and 3 | **Open** | Part 4 does not touch the engine |
| Another app and the folder `models/` | part 1 | **Open** | By Android's rules it can't read it. Not tried |

Part 2 has no security report in this folder.

## The network

- **Only one place opens a connection:** `G/ModelTransfer.kt`, with the fixed address `https://huggingface.co`. Part 4 added the count of 4k4 and the three limits of 4k7. The address and the headers of the request are the same.
- **Plain HTTP is off.** The release manifest has no `usesCleartextTraffic` and no network security file, and the target SDK is 37. Release builds do not trust certificates that a user installs.
- **The hostile servers of part 3 ran again** after 4k4, 28 probes with the same results: too many bytes, no length, a wrong range, a redirect to `file:` or to another scheme, a redirect without end.
- **Wrong content with the right size** ended as failed, and `models/` was empty, from the server and as a planted partial file.
- **The limit of ten:** closed connections from the start end the job in run 10. The waits between them are 450 seconds together.

## The release build

- **The merged manifest is the same as at the end of part 3,** byte for byte. So the eight permissions, the services and the receivers of that report still hold. The three exported parts that are not `MainActivity` need a system permission: `BIND_JOB_SERVICE` or `DUMP`.
- **The Stop action** is WorkManager's own `PendingIntent` to a service that is not exported. The one that opens the app is immutable (`G/DownloadNotification.kt:47`).
- **Backup:** `allowBackup` is false, and the rules leave out all files for cloud and device transfer. The new value is in one of these files.
- **4k7 and 4k8 open nothing new.** The release APK holds the same files as the one of 4k5, and its manifest is the same. Robolectric is a library for tests only in `:app` and is not in the APK. `isIncludeAndroidResources` changes unit tests only.
- **R8** keeps the name of `ModelDownloadWorker`. No file of a model, no fake server and no test code is in the APK.

## Libraries

- **No new library in the release.** One version is new against part 3: guava 33.7.2-android (problem 5). `activity-compose` 1.13.1 was in `:app` already.
- **osv.dev was asked three times by the coordinator.** The first answer was empty for five versions. The second asked for the four Room and SQLite packages with their real names and for guava: only guava had an entry. The third, for guava 33.7.2-android, was empty. An empty answer means that nothing is known.

## Checks

| Check | Result | How it was checked |
|---|---|---|
| Secrets | PASS | All added lines searched, those of 4k3 to 4k8 on their own. The serial number of problem 2 is gone |
| Logs, crash reports, analytics | PASS | No log or print call in production code. Three device logs searched |
| Stored data | PASS | Storage code and the lists of the device runs |
| Network | PASS, with note 6 | Code, manifest, 28 transfer probes, the job probes, the probes of the byte limit and the attacks on 4k7 |
| Open doors | PASS | Release manifest of the APK, all `PendingIntent`s, the start intent with the real `MainActivity` |
| Input from outside | PASS | Probes of ids, file names and planted files. Saved state by reading |
| Permissions | PASS | The APK holds the same eight as part 3 |
| Libraries | PASS | Dependency lists and three answers of osv.dev read |
| Release build | PASS | APK of `4c70dc1` read. Not debuggable. The manifest is the same as before. The download ran on the emulator with the release build of 4k2 and, after this test, with the release build of 4k8 (`test-report-part-4.md`) |
| Lint | PASS | The debug reports: no finding in the `Security` category in 11 modules. Release lint was not run |
| The project's tests | NOT RUN | This test did not run them. The saved log of `./gradlew check` for 4k8 ends with `BUILD SUCCESSFUL` |
| WebView, login, biometrics, own encryption, sensitive screens, ads | Doesn't apply | Part 4 has none of them |

Evidence is in `evidence/part-4/security/`. The folder is git-ignored. The files of the second test start with `probe-5`, `probe-6` or `Security`, those of the third test with `probe-7`. The probes were removed from the project.

## Not verified

- **The byte limit on a device.** The probes ran on the computer and set the number of the run by hand. The volumes are by calculation.
- **A process that is killed in each run.**
- **The limits of 4k7 on a device,** a stop during a DNS lookup, and padding in TLS records (note 6). Two probes of 4k7 broke the HTTP code of the computer itself (`StackOverflowError` and `NullPointerException`). Android has other code, and the same probes ended well there.
- **An endless header line or chunk line.** Android keeps such a line in memory, so it could crash the app. Not tried.
- **A hostile extra sent to `MainActivity` on a device.** The probe ran on the computer.
- **A download in the release build after 4k4 to 4k8** was not read in this test. One ran with the release build of 4k8 afterwards, with Stop, Continue and a Wi-Fi cut: `test-report-part-4.md` has it. It did not trigger the new limits.
- **The old commits on GitHub.** This test did not ask GitHub.
- **The real `User-Agent`, a refused redirect to HTTP and a wrong certificate** on Android.
- **A saved state after an update** of the release build (note 3).
- **Delete of a ready model with its cache** on a device, and Stop while a file is checked.
- **A Wi-Fi cut during deep sleep.** The saved bytes stay, by the code.
- **A hostile file in the real engine,** and the engine's own code.
- This looks for common mistakes. It is not a penetration test.

## For part 5

1. **An extra in the start intent:** if a later part needs one, read it by its name before the line of 4k8, and check it.
2. **Requests to the model:** when the user can type, look at the log of the engine again. It must not hold the text.
3. **Load only through `pickedFile()`.** A file with the right name and size is Ready without a check (decision 6), so keep the engine away from any other path.
4. **Close the engine before Delete** also while a request runs, because part 5 makes that possible outside the test screen.
5. **For part 6:** the delete of a ready model with its cache, and the keep rule of note 3 before a real release.

## Answers of the developer

All from 25 December 2026.

- **Problem 1:** "Limit bytes per download".
- **Problem 2:** "Rewrite the branches".
- **Problem 5:** "Pin guava 33.7.2 now".
- **Notes 6 and 7:** "Fix both".

## Questions for the developer

1. **What is left of note 6:** a hostile Hugging Face could still cause traffic that the limit does not count. Keep it as built, because Stop now works and it needs control of that host? Or also count the traffic that Android measures for the app?
2. **Problem 2:** should GitHub support be asked to remove the old commits?
