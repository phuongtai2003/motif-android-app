# Models on the phone: security report of the milestone

26 December 2026. Commit `89a1cd9` (pull request 6g), the last fix of Milestone 3 before the final test. This test used no device.

- **Round 1:** the four fixes of part 6, the state of every note of the milestone, and the usual checks.
- **Round 2:** the points for the phone. Another tester ran the app on the vivo and saved the files. This test read them. No code changed between rounds 1 and 2.
- **Round 3:** the fix of the network rule in 6g (decision 30), at `cf3b3c8`, and the answers of the developer.
- **Round 4:** the fix of problem 5, which round 3 had found, at `89a1cd9`.

**Rounds 1 and 2 ran on `a581aec`, and so did the devices.** Between `a581aec` and `89a1cd9` only three test files of `:architecture-tests` and three documents changed: no production file, no build file, no library. The coordinating session built the three APKs again on `89a1cd9`. Their SHA-256 are the same as those of the APKs that ran on the devices. So the results of rounds 1 and 2 hold for `89a1cd9`.

Security tester: Claude (Opus 5.6), did not build the feature. The four fixes are compared with `4df68c3`, the top of part 7. The code was read, probes ran on the computer, the release build was built again, and the builder's release APK was read. What is said about the phone comes from the tester's files.

`G` below is `data/generation/src/main/kotlin/dev/taiphuong/motif/data/generation`, and `D` is `domain/generation/src/main/kotlin/dev/taiphuong/motif/domain/generation`.

## Verdict

**Ready, at commit `89a1cd9`.** 0 must-fix and 0 should-fix problems. The five fixes of part 6 do what they were made for. On the GPU of the vivo, the log held no request and no reply, with a Gemma and with a Qwen model.

Round 3 found a gap that the first version of 6g had brought in, problem 5. It is closed in the same pull request, and round 4 saw it closed. No new gap was found in round 4. What the walk still leaves out is written in AC-73.

| # | New problem of part 6 | Severity | State |
|---|---|---|---|
| 1 | The network rule did not read Java files and other source folders, and does not know every way to open a connection | Note | The files: fixed in 6g. The other ways: kept (decision 30) |
| 2 | An engine whose close fails can stay in memory, and an `Error` leaves the session with a wrong belief for up to 60 seconds | Note | Kept (decision 30). No way to cause it was found |
| 3 | A Delete that waits also runs after the user picked or downloaded that model again | Note | Kept (decision 30). Hardly possible before Milestone 4 |
| 4 | When the app is left during a load, Android can freeze it, and the half-loaded model stays in memory | Note | Kept: "Known gap, note it" |
| 5 | The network rules and the model rules skipped a whole module when a folder in its path was named `docs` | Note | Fixed in 6g, `89a1cd9`. The `docs` folder at the top stays unread (AC-73) |

## What needs protecting

- **The model file.** Native code reads it, inside the app's own process.
- **The user's text.** There is none yet. The test screen uses 10 fixed requests. Typed text comes in Milestone 6.
- **Data volume, storage, memory and battery.** A file is 0.34 to 3.49 GB.
- **In:** taps, the reply of the server, files in `models/`, and the state that Android gives back. **Kept:** the picked model, one answer and the counts of the download, in private storage. The result files are in the app's external files folder. **Out:** requests to `huggingface.co` and the host it redirects to. No account, no token, no text of the user.

## The four fixes of part 6

### 6a. The names of the nav keys: holds

The release was built with the rule and once without it. The rule was put back (`probe-6a-keep-rule.txt`).

| Question | Answer |
|---|---|
| Which names does it keep? | The 7 nav keys and nothing else. Without the rule they were `uu0`, `m4`, `dw` and so on |
| Does it keep more than names? | No. Both builds have the same 6,364 classes in the mapping, and 5,424 classes and 26,343 methods with code in the APK. Members keep short names, and so do the serializer and the companion of `DetailNavKey`. `classes.dex` grew by 1,028 bytes. The APK has the same size |
| Did the manifest change? | No. The merged release manifest is the one saved in part 7, line for line |
| Is the builder's APK this code? | Yes. All files inside it are the same as in this test's own build. The test copy differs in `classes.dex` and the two profile files only |

**Can the name let another app in?** No way was found.

- Navigation 3 calls `Class.forName` when it reads the back stack (`NavKeySerializer`). The name comes from the saved state, which Android keeps for this app only.
- The only code of Motif that touches the start intent is `MainActivity.kt:32`. It empties the extras before `super.onCreate`, so AC-60 still holds. No screen has a deep link.
- The short names could be read from the APK before. So the full names give nothing away that helps an attacker.

That the screen comes back after Android ended the process needs a device (T-11 of the plan). This test did not see its result.

### 6b. The wildcard rule: holds, together with the format check

34 files were planted, one attack each. 32 of them compile. The two others name something that does not exist in the project. This is the state of `a581aec`, before 6g. The rules ran on them, and then `spotlessApply` and the rules again (`probe-6b-table.txt`, `probe-6b-spotless-apply.txt`, `probe-6b-after-format.txt`).

"Network 1" is "only ModelTransfer names a network library", "network 2" is "no file names another way to download", "wildcard" is the new rule, and "library" is the rule of `ModelRulesTest` about LiteRT-LM. "Format" is the ktlint rule `no-wildcard-imports`, which is part of `./gradlew check`.

| Planted | Caught by the architecture rules | Caught by the format check |
|---|---|---|
| `import android.app.*`, also in a feature, in `src/main/java`, or with two spaces and a tab | Wildcard | Yes |
| The same in a package named `build` | Wildcard | No |
| `import com.google.ai.edge.litertlm.*` | Wildcard and library | Yes |
| Spaces around the dots: `import android . app . *` | **No** | Yes |
| A comment inside the import, two places | **No** | Yes |
| The package in backticks: ``import android.`app`.*`` | **No** | Yes |
| A line break before the star. It compiles | **No** | Yes |
| `import android.app.*` in `src/debug` | **No.** Since 6g: wildcard | Yes |
| An import alias, the full name in the code, a `typealias`, `import android.app.DownloadManager.*` | Network 2 | Not needed |
| The full name or one import with spaces around a dot | **No** | The formatter takes the spaces out, and then network 2 catches it |
| `import android.webkit.*` | Network 2 | Yes |
| `import java.net.*`, `javax.net.ssl.*`, `android.net.http.*`, `okhttp3.*` | Network 1 | Yes |
| A Java file with `import com.google.ai.edge.litertlm.*` | Library | No |
| `import android.*` | No, but it does not compile | Not needed |

So no wildcard import in a Kotlin file passes `./gradlew check`. What does pass is problem 1.

All planted files were removed. `git status` was clean, and the rules passed again (`probe-6b-rules-clean.txt`).

### 6c. The close that throws: holds

The probes used a copy of the steps of `closeEngine` with the real `closeAndCatch` and the real `ModelSession` (`probe-6cd.txt`).

| The close throws | What happens |
|---|---|
| A `RuntimeException`, also the library's own `LiteRtLmJniException` by its type | Nothing leaves the engine. The next request loads again. A Delete goes on and deletes |
| A `CancellationException` | It is thrown on, as the conventions ask. See problem 2 |
| An `Error`, such as `OutOfMemoryError` | It is thrown on. See problem 2 |

- **The log line** is `Model close failed: <name of the list> (<class of the exception>)`. It holds no message (`G/LiteRtModelEngine.kt:164`). In a release build the class of the library is kept by name, so the line stays readable.
- **`startEngine`** now shows the first error. Before, the probe gave "Engine is not initialized." for every failed start. Now it gives the real text, and a start that fails for memory counts as `OUT_OF_MEMORY` and no longer as `UNKNOWN`.
- **What that text can show:** an error of the library can hold the path of the model file. It goes to the test screen and to `gpuError` of the result file, never to the log. The path names the app and the model, nothing about the user. The test screen needs a debuggable build.

### 6d. The Delete that can't be cancelled: holds

| Question | Answer of the probe |
|---|---|
| Is a Delete still lost when the screen is left? | No. It ran after the reply |
| Can it block for ever? | Yes, when the engine never answers: it still waited after 30 days of virtual time. It holds no lock while it waits, but it stays in the queue and keeps its ViewModel. When the reply ended, both waiting deletes ran, and the session was free. This is note 3 of part 5, which the developer keeps |
| Can it delete another model? | No. The id is taken at the tap. In 300 runs with 40 callers each and random cancels, 2,423 deletes were confirmed and the same 2,423 ran. None waited at the end, none ran during a reply |
| Can it run twice? | One tap runs once. Two confirmed deletes run twice. See problem 3 |
| Does it run after a new pick? | Yes. See problem 3 |
| Does it run from a screen that is already gone? | No |

### 6g. The network rules read every production file: holds

The tables of round 3 are about `cf3b3c8`, the first version of 6g. The table of round 4 is about `89a1cd9`.

The network rules now read the same files as the model rules (`ProductionFiles.kt`). In the project of today both the old and the new way read the same 180 files (`round-3/compare-clean.txt`). So the move lost nothing that exists.

**The four files that passed in round 1 are all caught and named** (T-23, `round-3/result-A.txt`):

| Planted | Caught by |
|---|---|
| Java file with `DownloadManager` | Network 2 |
| Java file with `new java.net.URL(...)` | Network 1 |
| Kotlin in `src/debug` with `DownloadManager` | Network 2 |
| Kotlin in `src/release` with `java.net.URI` | Network 1 |

The test also ran by itself, without `--rerun`, after these files were added. So Gradle does not hand out an old result.

**More attacks** (`round-3/plant3.py`, `round-3/result-BCD.txt`, `round-3/result-D.txt`):

| Planted | Result |
|---|---|
| Java in `src/main/java`: `DownloadManager`, `java.net.URL` | Caught, network 2 and network 1 |
| Java in `src/debug/java` with `import android.app.*;` | Caught, wildcard |
| Java in `src/release/java` with `android.webkit.WebView` | Caught, network 2 |
| `src/staging`, `src/benchmark`, `src/mainDebug`, `src/testing`, `src/tester`, `src/test-server`, `src/sharedTest` | Caught, network 2, all seven |
| `src/build`, `src/docs`, and packages named `build`, `docs` and `test` in `src/main/kotlin` | Caught, network 2, and network 1 for `test` |
| A linked file and a linked folder in `src/main/kotlin` | Caught, network 1 |
| Again from round 1: an import alias, `java.net.*`, the library's wildcard, a wildcard in a feature | Caught, network 2, network 1, wildcard and library, wildcard |
| Model rules: a model name in a Java file and in `src/debug`, the library in Java in `src/debug`, the engine in `src/debug` of a feature | Caught, all four, by the three rules of `ModelRulesTest` |
| **A module `:domain:docs`, one Kotlin and one Java file with `java.net`, and a model name** | **Not caught** at `cf3b3c8`. Problem 5, closed in round 4 |
| Java with the escape `java.\u006eet.URL` | Not caught. It compiles, but takes intent. Kept with problem 1 |
| A file outside `src`, in `data/generation/kotlin` | Not caught. It is compiled only when a build file adds the folder |
| `src/test`, `src/androidTestDebug`, `src/testFixtures` | Not read, as wanted. They are test folders |
| `src/testServer`, as if it were a build type | Not read. Android's Gradle plugin refuses such a build type: "BuildType names cannot start with 'test'" |
| `.kts` in `src/main/kotlin` | Not read. The compiler fails on it, so it can't ship |
| `.KT` and `.JAVA` in capitals | Not read. They are not compiled either |
| A `.gradle.kts` file in `build-logic` | Not read. It is build code, not part of the app |

The planted files in the standard source folders of `:data:generation`, `:domain:docs` and Feed were compiled, and their classes were there (`round-3/compiled-classes.txt`). The feature file that names the engine does not compile, because Feed does not depend on that module. The files in source folders that need a build type or a flavor of their own were not compiled.

**Round 4: which folders the walk enters** (`round-4/plant4.py`, `round-4/result-A.txt`, `result-B.txt`, `result-C-modules.txt`). Each module had a Kotlin and a Java file with `java.net`, and a model name in the Kotlin file.

| Planted | Result |
|---|---|
| Module `:domain:docs` | Caught. Network 1 names both files, the model rule names the Kotlin file |
| Module `:feature:docs:impl`, and in its `src/debug` a Kotlin file with `import android.app.*` | Caught. Network 1, the model rule, and wildcard for `src/debug` |
| Module in `domain/Docs2/docs/docs` | Caught. Network 1 and the model rule |
| Module in `domain/DOCS`, in capitals | Caught. Network 1 and the model rule |
| Module `:docs` at the top of the project | **Not read,** as AC-73 says. It compiles, and all rules pass. See problem 5 |
| `.kt` file directly in `docs/`, and one in `src/main/kotlin` of a copy inside the evidence folder | Not read, as wanted |
| Module `:domain:build` | Not read, as AC-73 says. It compiles, but `.gitignore` leaves the whole folder out, so it can't get into the repository by mistake |
| Folder `domain/.idea` with source files | Not read, as AC-73 says. It is a folder of a tool |

The modules named `docs` and `build` were added to the project and compiled (`round-4/compiled-classes.txt`). `domain/DOCS` and `domain/.idea` were not. On this Mac `DOCS` and `docs` are the same folder, so they were tried one after the other. After the walk changed, the rules still read the same 180 code files as before 6g (`round-4/compare-clean.txt`).

### The changed docs

`docs/project-overview.md`, `docs/motif.md`, `.claude/rules/conventions.md` and the feature documents of part 6 were searched in full. The added lines of the first three were also read, the very long ones only in part. There is no key, token, mail address, home folder or serial number.

**The serial number of the vivo by its value:** 0 tracked files, 0 commits of any branch in the local repository, 0 commit messages, 0 text files of the evidence of part 6. The backup refs that part 4 found are gone.

## Problems

### 1. Note: the network rule has other gaps than the wildcard. Partly fixed, the rest kept

- **State:** the first two rows of the table are fixed in 6g and seen with probes. The other rows are not part of it (decision 30) and stay a note. What follows is the finding of round 1, on `a581aec`.

- **Where:** `architecture-tests/src/test/kotlin/dev/taiphuong/motif/architecture/NetworkRulesTest.kt`, `productionFilesWith`. It reads the Kotlin files under `/src/main/` only. `ModelRulesTest`, next to it, reads Java files and every source folder except those of tests.
- **Probe:** nine more files, with single names and no wildcard. They compile, all architecture rules pass, and the format check passes (`probe-6b-single-names.txt`):

| Planted | Why it passes |
|---|---|
| A Java file with `DownloadManager`, or with `new java.net.URL(...).openStream()` | Java files are not read |
| Kotlin in `src/release` with `java.net.URI(...)`, or in `src/debug` with one import of `DownloadManager` | Only `src/main` is read |
| `getSystemService("download")` | The class is not named |
| `Class.forName("android.app." + "DownloadManager")` | The name is in two parts |
| `File("/").toURI().resolve("https://...").toURL().readText()` | It opens a connection without the text `java.net` |
| `MediaPlayer` with an `https` address, `Network.openConnection`, `SocketChannel` | The rule does not know these names |

- **Who could misuse it:** nobody from outside. Only a mistake of a later builder would open a second way to the network, and AC-8 would then be broken with a green test. The code of today has none of these: production code has no Java file and no `src/debug` or `src/release` folder. The release APK holds no use of `DownloadManager` or `android.webkit`.
- **Fix:** 6g reads the same files as `ModelRulesTest`. New names in the rule were not chosen. The rest takes intent.

### 2. Note, kept: what is left after an engine did not close

- **Where:** `G/LiteRtModelEngine.kt:157-166` and `closeLoadedEngine` in `D/ModelSession.kt`.
- **Native memory:** the engine is forgotten before the close is tried. The library frees its memory only at the end of its own `close`. When that throws before this point, the memory stays until the process ends, and nothing can free it. The next request loads a second engine next to it. The probe counted two open engines at once. With Gemma 4 E2B on a small phone, Android could end the app.
- **An `Error` or a `CancellationException`:** the engine is forgotten, but `ModelSession` still believes that the model is loaded. In the probe the next replies failed with "The model is not loaded." It healed after 60 seconds without a request.
- **Why it is only a note:** the library (0.21.0) throws in `close` when the engine is not initialized, or when it has open sessions. The app keeps only engines that started, and it opens no `Session`. An exception of the native code could not be ruled out. The state before 6c was worse: the exception ended the app.
- **Fix, if wanted:** none is needed now. For the second point, `closeLoadedEngine` can forget the model in a `finally`.

### 3. Note, kept: a waiting Delete does not look again at what the user did since

- **Where:** `D/usecase/DeleteModel.kt`, and the card, which shows "ready" while the Delete waits.
- **Probe, pick again:** Delete on a model, leave, come back, tap Use on the same model before the reply ends. The pick is stored and then the model is deleted.
- **Probe, two deletes:** Delete twice, with one more reply waiting between them. After the first delete the user starts a new download. The second delete still ran after it. By the code of `HuggingFaceModelRepository`, it stops that download and removes its bytes.
- **Why it is only a note:** the user confirmed each Delete, only that model is touched, and it can be downloaded again. Today the wait is only the end of a load or of a cancelled reply. From Milestone 4 on it can be a whole reply.
- **Is it new?** While the screen stayed open it could happen before. 6d adds the case where the user left. This is the price of the fix that the developer chose.
- **Fix, if wanted:** show "Deleting" on the card and lock its buttons. The developer chose no such state for part 6. Decide it again with Milestone 4.

### 4. Kept: a load that Android freezes stays in memory

- **Where:** `D/ModelSession.kt`, `closeAfterCurrentReply`, called from `onStop`. The close waits until the load has ended.
- **What happened on the vivo** (`block-a/e4b-leave-during-load.txt`, `block-a/log-app-pid2.txt`):

| Time | Event |
|---|---|
| 00:56:27 | Tap on Run, Gemma 4 E4B starts to load |
| 00:56:29 | Home key |
| 00:56:33 | Last line of the app. Android froze the process after it |
| 00:58:10 | Still frozen. Neither "Model loaded" nor "Model closed" in the log. At 00:57:48 the app held 392,038 kB, 190,357 kB of it swapped out |
| 00:58:11 | The app is opened again, and the load goes on |
| 00:58:13.027 | "Model loaded: Gemma 4 E4B" |
| 00:58:13.688 | "Model closed: Gemma 4 E4B", 0.7 seconds later. No second load followed |

- **What stays in memory:** a part of a public model. No request had been sent, and a request of today is one of the 10 fixed texts. So there is nothing private in it.
- **For how long:** until the app runs again or its process ends. It was watched for about 100 seconds only.
- **Who can end it:** the user, by opening the app or by ending it in Android's settings. Android, when it needs the memory. Another normal app can't read this memory.
- **Why it is only a note:** it costs memory, not data. A frozen process uses no processor time, and the order "loaded, then closed" is kept.
- **The developer's answer:** "Known gap, note it".
- **Look at it again in Milestone 6.** By reading, a reply can be frozen in the same way. Then a typed text would stay in the memory of the app until it runs again or ends. That is no way in for another app, but it is longer than the docs say: "closes the model when the app goes to the background".
- **Fix, if wanted:** none is needed now.

### 5. Note, fixed: a module with a folder named `docs` was not read

- **State:** fixed in 6g, `89a1cd9`, and seen with probes in round 4. The walk skips `docs` only at the top of the project. T-25 tests the choice.
- **What stays out:** a module `:docs` at the top of the project. Before 6g, the network rules read its Kotlin files. Now no rule about the network or the models does. AC-73 says so on purpose, because the evidence folders are there. This is P6-5a in the table. Such a module would show in `settings.gradle.kts`, next to the documents of the project. No fix is needed.

What follows is the finding of round 3, on `cf3b3c8`.

- **Where:** `architecture-tests/src/test/kotlin/dev/taiphuong/motif/architecture/ProductionFiles.kt`, `foldersWithoutProductionCode`. The walk skips every folder with one of these names, at any depth, unless it is inside a `src` folder.
- **Probe:** a module `:domain:docs` with a Kotlin file that opens `java.net.URI(...)` and holds a model name, and a Java file that opens `java.net.URL`. It compiles. All 31 architecture tests pass, and the format check passes (`round-3/result-D.txt`, `round-3/spotless-D.txt`). `:feature:docs:impl` would be skipped in the same way, by reading.
- **Is it new?** For the network rules, yes. Before 6g they asked Konsist for the files, and Konsist lists the Kotlin file of this module (`round-3/compare-BCD.txt`). So 6g loses a case that was covered. For the model rules it is older: they always walked like this, and parts 5 and 7 did not find it.
- **What it means for AC-73:** a Java file in such a module names a network library, and no test fails. No module of today has this name, so the criterion holds for the project of today.
- **Who could misuse it:** nobody from outside. As with problem 1, a mistake of a later builder would pass with a green test. `docs` is an ordinary name for a module.
- **The other names of the list** are no real gap. A folder `build` outside `src` is git-ignored, and the rest start with a dot.
- **Fix:** skip `docs` only at the top of the project. Round 3 tried this and proposed it (`round-3/suggested-fix.txt`), and `mayHoldProductionCode` now does it.

### Looked risky, but isn't

- **The kept names as a list of screens.** They are in a public repository anyway, and no screen can be opened by its name from outside.
- **The test copy of the release build** shows the button of the test screen. It is one changed line, never committed, not debuggable, and signed with the fake key. It lies in the git-ignored evidence only.
- **The signing key in the repository.** `app/keystore/fake-release.jks` and its password are public on purpose. Anybody could sign an update for a copy signed with it. No version was given to anyone, and the docs say that a real key is needed first.
- **`ModelSync` in the APK.** The keep rule for LiteRT-LM keeps it. No code of Motif names it.
- **The notification question holds the download back.** In both builds Android asked after the first tap on Download. In the release build nothing was loaded while the question was open. So the tap comes first, then the answer, then the traffic. That is the safe order. The code goes on after a "no" too (AC-15), which was not tried on the phone.
- **A pushed file shows only after "AI models" is opened again.** The list is read again on an event of the app, not of the folder. The size is checked each time a model is loaded, so an old card can't load a wrong file.
- **`closeAndCatch` hiding a failed close in `startEngine`.** The first error is thrown on, and an engine that never started holds no handle to free.

## The state of every note of the milestone

"Seen" means that this test read the fix in the code of `a581aec`, for P6-1 in `cf3b3c8`, and for P6-5 in `89a1cd9`. Part 1 had no problem, and part 2 has no security report. "P3-1" is problem 1 of part 3.

| # | Problem | Severity | State | Where, or by which decision | Seen |
|---|---|---|---|---|---|
| P3-1 | A broken server can make an endless download | Should fix, then note | **Fixed** | 3k (#83), 3l (#84) and 4k4 (#103). What is left is P4-6a to 6c | Yes, `ModelDownloadWorker.kt`, `RunHistoryStore.kt` |
| P3-2 | The request names the phone's model | Note | **Fixed** | 3k (#83) | Yes, `ModelTransfer.kt`, "Motif" |
| P3-3 | The engine's library has its own downloader | Note | **Fixed** by a rule | The rule in `NetworkRulesTest`, wildcard since 6b (#126) | Yes. What is left is P6-1a |
| P3-4 | One run without new bytes ends a long download | Note | **Fixed** | 3l (#84) | Yes, runs in a row, now 10 |
| P3-5 | A reply without a length is refused | Note | **Kept** | Part 3: "A 200 is taken only with the listed size". The real host sends the length (part 4) | Yes, `sendsExactly` |
| P3-6 | Runs with new bytes can count as without progress | Note | **Kept** | "Keep as built", after round 3 of part 3 | Yes, `keepProgress` |
| P4-1 | The short wait made the endless download larger | Should fix | **Fixed** | 4k4 (#103), `448f08e` | Yes, limit of 3 times the file |
| P4-2 | The serial number of the phone was in the plan | Should fix | **Fixed** in the repository | Rewritten branches of part 4 | Yes, 0 hits by value. Old commits on GitHub: "Leave it" (decision 31) |
| P4-3 | Short, changing names of the screens | Note | **Fixed** | 6a (#125), `1c4249c` | Yes, and in the APK |
| P4-4 | A wildcard import passes the network rule | Note | **Fixed** | 6b (#126), `d188cc6` | Yes, with probes |
| P4-5 | guava has a known vulnerability | High at osv.dev, low here | **Fixed** | 4k5 (#104), `d71f732` | Yes, 33.7.2-android in the release |
| P4-6 | The byte limit misses traffic, Stop does not end every reply | Note | **Fixed** for chunks, for a reply that never starts, and for Stop | 4k7 (#107), `7d1692b` | Yes, `sendsExactly`, `awaitReply`, `disconnectOnCancel` |
| P4-6a | Throw-away replies, then one new byte | Note | **Kept** | "Keep as built" | Yes, not changed |
| P4-6b | Traffic hidden in the encryption | Note | **Kept** | "Keep as built" | Yes, not changed |
| P4-6c | A very slow body | Note | **Kept** | "Keep as built" | Yes, not changed |
| P4-7 | Another app hands serialized data to the start screen | Note | **Fixed** | 4k8 (#108), `4c70dc1` | Yes, `MainActivity.kt:32` |
| P5-1 | The engine rule could be passed | Note | **Fixed** | 5f (#116) | Yes, `ModelRulesTest.kt` |
| P5-2 | An exception in the close ends the app | Note | **Fixed** for a `RuntimeException` | 6c (#127), `de2a112` | Yes, with probes. The rest is new problem 2 |
| P5-3 | A reply has no time limit | Note | **Kept** | Decision 27: not chosen. Milestone 6 decides it | Yes, the probe still waits |
| P5-4 | A Delete is lost when the screen is left | Note | **Fixed** | 6d (#128), `9e746fd` | Yes, with probes. The rest is new problem 3 |
| P7-1 | The rule can lose a model of the list | Note | **Fixed** | 7e (#123), `53268c0` | Yes, `ModelRulesTest.kt` |
| P7-2 | 4 GB for the small models without a try on a real phone | Note | **Kept** | "Keep 4 GB" | Yes, 4 in `models.json` |
| P7-3 | A checksum does not say that a file is safe | Note | **Open** | No decision was found. The docs name it | Yes, only size and SHA-256 are checked |
| P6-1 | The network rule reads only Kotlin in `src/main` | Note | **Fixed**, new | 6g, `cf3b3c8`. Problem 1 above | Yes, with probes |
| P6-1a | The network rule does not know every way to open a connection | Note | **Kept**, new | Decision 30: not part of the fix | Yes, with probes |
| P6-2 | An engine that did not close | Note | **Kept**, new | Decision 30: not chosen. Problem 2 above | Yes, with probes |
| P6-3 | A waiting Delete does not look again | Note | **Kept**, new | Decision 30: not chosen. Problem 3 above | Yes, with probes |
| P6-4 | A frozen load stays in memory | Note | **Kept**, new | "Known gap, note it", 26 December 2026 | Yes, in the log of the vivo |
| P6-5 | The rules skip a module with a folder named `docs` | Note | **Fixed**, new | 6g, `89a1cd9`. Problem 5 above | Yes, with probes |
| P6-5a | A module `docs` at the top of the project is not read | Note | **Kept**, new | AC-73 leaves it out on purpose. Decided by the coordinating session inside decision 30 | Yes, with a probe |

**In all: 30 rows. 17 fixed, 12 kept by decision, 1 open.** The open one is P7-3, a note. After this report was written, the developer asked for a fix of its first part, the file that somebody copies onto the phone: `plan-part-8.md` (decisions 32 to 34 of `requirements.md`). It was built on the same day: `security-report-part-8.md` gives the new state of the three parts of P7-3. The first part is closed for a release build that is signed with a private key; the other two stay notes. These sentences were added by the coordinating session.

**Older points that were never tried and stay open,** none with a number of its own:

| Point | From | State |
|---|---|---|
| A hostile file in the real engine | Part 1 | Open. Belongs to P7-3 |
| Another app and the folder `models/` on a device | Part 1 | Not tried. Android's rules refuse it |
| A redirect to HTTP and a wrong certificate on Android | Part 3 | By reading only. Both need a test server |
| The real `User-Agent` on Android | Part 3 | Not read on a device |
| The docs still name `/data/local/tmp/motif/` as the place for the model | Part 1 | Closed in 6e and 6f. One row of the history in `docs/motif.md` says that it is no longer read |
| The log with typed text, also of a failed reply | Part 5 | Milestone 6, before a user can type |

## The points for the phone

All files are in `evidence/part-6/vivo/` of the builder's worktree (git-ignored). The builds are from `a581aec`. This test did its own searches (`round-2/log-search.txt`) and did not use the tester's.

| # | Point | From | Result |
|---|---|---|---|
| 1 | A request or a reply in the log on the GPU, **Gemma** | Parts 5 and 7 | **Closed.** None found, in the release build with R8, in the debug build, and with no network |
| 2 | The same with **Qwen** | Part 7 | **Closed.** None found in two runs of Qwen3 0.6B, debug build |
| 3 | Delete of a loaded model with its cache | Parts 5 and 7 | **Closed for Qwen3 0.6B.** Closed first, then the file and both cache files were gone |
| 4 | Leaving the app during a load | Part 5 | **Closed with note 4.** "Model closed" follows, but only when the app runs again |
| 5 | Hosts and traffic of the download | Part 7 | **Closed,** as far as the phone shows it |
| 6 | The mark in the release build | Part 7 | **Closed.** "Recommended" on Gemma 4 E2B only. No "Model benchmark" in Feed |

### 1 and 2. The logs on the GPU

Five logs, 2,435 lines, some of them twice, because two logs of block A cover a part of the same process. With the numbers replaced, 195 different lines are left. Each was read (`round-2/log-each-line-once.txt`). All five result files say `GPU`, with 10 requests each and no GPU error.

| Searched for | Hits |
|---|---|
| The 10 requests, the component, styles and tones | 0 |
| Every text of 6 letters or more from the 50 saved replies, and all their colors | 0 |
| Every pair of words from the requests and the replies | 0 |
| Every three words in a row from the text of the prompt | 0 |
| Single words of 5 letters or more from requests and replies | Only "audio", in "audio encoder", a line of the library about a missing part of the model |
| Addresses, names of the download hosts, a signed query | 0 |
| Tokens, cookies, mail addresses, home folders, IP addresses, and words such as "SSID", "IMEI" or "serial" | 0 real hits. "Tokenizer", "signature=decode", "serialized data" and a version number of the graphics driver look like some |
| Control words of the models, "prompt", "template", "recipe" | 0 |

- **The search works.** Three planted lines (a request, a reply, a signed address) were found in a copy (`round-2/log-search-control.txt`).
- **The log covers the runs.** The Gemma logs hold one `mel_filterbank.cc` warning for each request, 10 for 10. So the log tells when a request ran, as on the CPU, but not what it said. Qwen does not write this line.
- **The download is in the log too,** in block A: the job's random id, the class of the worker, "cancelled" and "SUCCESS". No address and no model name. The download of the release build is in no log.
- **The app's own lines** are only "Model loaded" and "Model closed" with the name of the list. "Model close failed" did not appear.
- **What this does not say:** the 10 requests are short, fixed and all succeeded. A typed text and a failed reply are still for Milestone 6.

### 3. Delete of the loaded Qwen3 0.6B

- **Before:** the model file and two cache files, `<file name>_<time>_<size>_mldrift_program_cache.bin` and `..._mldrift_weight_cache.bin`. Both start with the file name and `_`, which is what the app looks for.
- **The order:** "Model closed: Qwen3 0.6B" at 00:52:30.926, the file gone at 00:52:31.007.
- **After:** nothing of the model is left in the cache folder or in `models/`. Gemma 4 E2B was not touched. What stays in the cache is an empty lock file of WorkManager.
- **Not seen:** the names of the cache files of Gemma on the GPU, and the cache folder of the release build, which Android does not show.

### 5. The download

- **Before the first tap, release build:** Android had no traffic entry for the app, 2 seconds before the tap (AC-8). For the debug build no such list was saved before the tap.
- **Hosts:** two connections, both on port 443. Their addresses are among those that the name lookup gave for `huggingface.co` and `us.aws.cdn.hf.co`. That is a match by address. The names inside the encrypted connection were not seen.
- **Amount:** Gemma 4 E2B: 2,574,929,466 bytes received for a file of 2,481,831,936. Qwen3 0.6B in the release build: 356,390,010 for 343,490,560. That is 3.8% more in both cases, about what the packet headers cost. So nothing was loaded twice.
- **Sent:** 13.4 MB during the download of Gemma, about 53 bytes for each packet. That is the size of an empty confirmation, so no data went up.
- **A second small entry** of 1,727 and 811 bytes has a tag of Android itself. The size fits name lookups. This was not checked further.
- **During the benchmark:** all counters are the same before and after, in all three runs that were measured. The run with Wi-Fi off had no active network at all, and 10 of 10 replies were valid. In the first run of block A the phone still had Wi-Fi in airplane mode, and the app did not use it.

### Private data in the evidence of the phone

`block-a/hosts.txt` and `block-b/hosts.txt` hold the public internet address of the phone's network. The folder is git-ignored, so it is not in the repository. **Don't copy these lines into the test report.** The screen dump of the lock screen (`t13-1-woken`) shows the code pad and no message or name. The coordinator searched the folder for the serial number by its value: 0 hits.

**Closed in round 1 already:** the keep rule (6a), the Qwen files in the plan of the phone, and the source and license of the models in `docs/motif.md` 7.3, with the sentence that no phone with 4 GB was tried.

## Checks

| Check | Result | How it was checked |
|---|---|---|
| Secrets | PASS | The tracked files searched for keys, tokens and home folders, and the added docs searched and read. The texts of `classes.dex` searched: no key, and only public addresses of libraries and `https://huggingface.co/`. The fake signing key is on purpose |
| Logs, crash reports, analytics | PASS | The app's own code has three log calls, all in `LiteRtModelEngine.kt`, with the name of the list. Five logs of the vivo on the GPU searched and read |
| Stored data | PASS | By reading. The pick and the answer, the history of the download, the jobs of WorkManager, and the result files. No text of the user. Part 6 adds none |
| Network | PASS | One place opens a connection, `ModelTransfer.kt`, to one fixed `https` address. No `usesCleartextTraffic`, no network security file, target SDK 37. On the phone: no traffic before the tap in the release build, and none during a benchmark |
| Open doors | PASS | Merged release manifest. Four exported parts: `MainActivity`, and three that need `BIND_JOB_SERVICE` or `DUMP` |
| Input from outside | PASS | Extras are dropped. `ModelInfo` checks each field. The list is inside the signed APK |
| Permissions | PASS | The same eight as in parts 3 to 7, in the manifest and in the APK |
| Backup | PASS | `allowBackup` is false, and all folders are left out |
| Libraries | PASS | No change of the version catalog, a Gradle file or `build-logic` since part 7. osv.dev was asked again for all 201 libraries of the release: no known vulnerability |
| Release build | PASS | `./gradlew assembleRelease` passes, not debuggable, no model file. The builder's APK has 68,661,530 bytes, SHA-256 starts with `a8ae6da9e7d8e3b8`. This test's own build has the same files inside |
| Release lint | PASS | `lintRelease`, 11 modules: 0 findings in the `Security` category |
| The project's tests | NOT RUN by this test, except `:architecture-tests`: 32 passed on `89a1cd9` | The coordinating session's saved results on `89a1cd9`, counted by this test: 877 tests, 0 failed, 0 skipped, `BUILD SUCCESSFUL` |
| WebView, login, biometrics, own encryption, sensitive screens, ads | Doesn't apply | The milestone has none of them |

## Not checked

- **The log with typed text, and of a failed reply.** Milestone 6. Also the log of Gemma 4 E4B during a reply, and of the two larger Qwen models.
- **The log of the release build during a download,** and with a Qwen model.
- **The cache files of Gemma on the GPU,** before and after a Delete.
- **A frozen load that lasts longer than 100 seconds,** and a reply that is frozen.
- **The names inside the encrypted connections** of the download.
- **The real engine** with a close that fails, and with a hostile or broken file. Its normal close was seen in the logs of the vivo. The probes of 6c used a copy of the steps of `closeEngine`, because the class needs the native library.
- **What the native code of the library does** when it fails while it frees its memory. Only its Java part was read.
- **The screen that comes back after Android ended the process,** in the release build. The tester of 6g does it.
- **The old commits on GitHub** with the serial number. This test did not ask GitHub, and the developer leaves them (decision 31).
- **Files in native code, layouts and libraries.** The network rules read Kotlin and Java only. The app has no native code of its own.
- **Pictures in the evidence** were not all looked at for private data. They are not in the repository.
- This looks for common mistakes. It is not a penetration test.

Evidence is in `evidence/part-6/security/` (git-ignored): the outputs named above, the code of the probes (`plant.py`, `SecurityProbeTest-6cd.kt.txt`), `release-manifest.xml`, `lint-release.txt`, `osv.txt`, `release-dependencies.txt` and `serial-search.txt` (counts only). Round 2 is in `round-2/` of the same folder: `search.py`, `log-search.txt`, `log-search-control.txt` and `log-each-line-once.txt`. Round 3 is in `round-3/`: `plant3.py`, `result.py`, `ZProbeTest.kt.txt`, the `result-*.txt` and `compare-*.txt` files, and the outputs of Gradle. Round 4 is in `round-4/`, with `plant4.py` and the same kinds of files. All probes were removed from the project.

## Answers of the developer

All of 26 December 2026.

- **Problems 1 to 3,** asked in one question: "Fix the network rule now". The two others were not chosen and stay notes (decision 30).
- **Problem 4,** a load that Android freezes: "Known gap, note it".
- **The old commits on GitHub** with the serial number: "Leave it" (decision 31).

## Questions for the developer

1. **P7-3,** a checksum does not say that a model file is safe: no decision was found. Keep it as a note?
   - Answer of the developer on 26 December 2026, added by the coordinating session: "Plan a fix", then "Private folder" and "Later, with Milestone 6". The plan is `plan-part-8.md`.
