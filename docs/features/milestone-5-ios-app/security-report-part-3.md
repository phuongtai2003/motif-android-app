# Milestone 5, part 3: security report (the models on iOS)

27 December 2026. First round: commit `03cd934` on `milestone-5/3j-ios-rules`, compared with `cec64de`, the end of part 2. Second round, for the fixes: commit `83dffbb` on `milestone-5/3k-part-3-reports`, whose last commit of code is `0f6edcb`. Third round, only for note 8: commit `3a1d0af` on the same branch.
Device: an iPhone simulator with iOS 27.3 that this project made for tests. No Android emulator and no real phone was used. The runs with the model used the real file of Gemma 4 E2B on the processor of the Mac.

Security tester: Claude (Opus), did not build the part. File names such as `s05` are the saved outputs in `docs/features/milestone-5-ios-app/evidence/part-3/security/`, listed at the end. A claim that comes only from reading code says so.

## Verdict

**Ready.** 0 must fix, 0 should fix. Of the 8 notes, 1, 2, 5, 6 and 8 are fixed, and 3 is fixed for the ways that matter now. Notes 4 and 7 wait on purpose.

- **The library of the engine sends nothing home.** In 754 samples over five runs with the model, the process never had an internet socket. It also never called a function that connects.
- **The library is the published one.** Its pinned sums are right. A wrong, cut or redirected archive is refused before it is unpacked, and since the fix each changed, missing or new file too.
- **The download on iOS holds against a hostile server.** 34 downloads ran, and two more with a false certificate. None got a wrong byte into the file, a cookie back, or a connection with a false certificate.
- **The log** names the model that was loaded or closed. No prompt, no reply and no path from the app or the engine was in it.
- **The two apps for iOS** hold no team, no key, no test code and one copy of the library.
- **The Android release** has the same manifest, permissions, libraries and signer as before the part.
- **The repository:** 69 commits, with no secret, no device, no home folder and no binary.

| # | Finding | Rating | State | Blocks merge? |
|---|---|---|---|---|
| 1 | Only the two binaries of the unpacked library were checked. A changed header got its own code into the app | Note | **Fixed** (`78832b1`), checked | No |
| 2 | A cancel in about the first 2 milliseconds of a reply was lost. The whole reply ran, and the engine stayed busy until then | Note (robustness) | **Fixed** (`6267a83`), checked | No |
| 3 | The rules of 3j missed a team in an `.xcconfig` file, `curl` in the script of the Xcode project, and some ways to connect | Note | **Fixed for these** (`674e2bb`), checked. Rare ways stay open | No |
| 4 | A prompt that is too long is reported as "out of memory" on iOS | Note (robustness) | Open on purpose. It is in `parts.md` for Create | No |
| 5 | Two sentences of the plan were not right | Note (docs) | **Fixed,** read | No |
| 6 | `.gitignore` did not know signing files | Note | **Fixed** (`0f6edcb`), checked | No |
| 7 | The Android release is signed with the public fake key | Note | Carried. Milestone 12 | No |
| 8 | When the check deleted the library, it also deleted what a link in its folder pointed to, outside the project too | Note | **Fixed** (`88c28eb`), checked. It came from the fix of note 1 | No |

## What needs protecting

- **The prompt and the reply.** They are the user's own text. They stay in memory and go to the engine on the device.
- **The Mac of the developer and the app that it builds,** because the build now loads a program library from the internet.
- **In:** the model files from Hugging Face, checked with SHA-256, and the library from GitHub, checked with SHA-256. **Kept:** model files, partial files, the stored state of downloads, benchmark results, the cache of the engine. **Out:** the request for a model file, and nothing else.

## Problems

**None found.**

### What looked risky but isn't

| What | Why it is no problem |
|---|---|
| The binary imports `socket`, `connect`, `getaddrinfo`, `fork` and `execvp` | No run called them (section 3) |
| The word "telemetry" in the binary | It is part of the names of classes that measure the speed of TensorFlow Lite. No address belongs to it |
| `lgc22.prod.google.com` in the binary | The name of the machine at Google that built it |
| A symbolic link in the place of `models` is followed | Only somebody who can already write into the container of the app can put it there |
| A plain file with the name of a folder is deleted by `IosDevice` | The names are fixed and inside the app's own container. A link there is not deleted |
| Headers without an end block all connections of the process for about 30 seconds | Only the server of the model could do it. The app goes on, and the saved bytes stay |
| Control words such as `<end_of_turn>` in a prompt are obeyed | The user can only change their own reply |
| `curl` follows a redirect also to `http`, and reads the user's own `.curlrc` | The sum of the archive decides, not the way it came |

## Notes

### Note 1 (fixed): a changed header of the library

- **What was wrong:** the build compared only the two binaries of the unpacked library. Two lines more in `engine.h`, a C function that runs when a program starts, got into the test program and into the finished app. `git status` was empty. When the right header was back, the next build still held the function (`s04-changed-header.txt`).
- **How likely:** very low. A program that can write there could also change a source file. The difference is only that git shows that.
- **The fix:** `checkLibrary` in `EngineLibrary.kt` compares one sum over the path and the content of all 31 files, at each build. The headers are an input of the binding task.
- **Checked** (`s11-library-trials.txt`, `s12-changed-header.txt`): the same two lines now stop the build. So do one more character in `module.modulemap`, in `Info.plist` or in a binary, a header that is missing or new, and another case in a name. With the pinned sum changed by hand, the planted function got in, and it was gone at the next normal build. The pinned sum is the one that shell tools give.
- **What the sum does not see** (`s13-what-the-sum-misses.txt`). **None of it got code into the app:**

| Not seen | Why it is harmless |
|---|---|
| A `.DS_Store` with C code | No header names it, and it is not copied into the app |
| An empty folder | It is copied into the app, but holds nothing |
| A link to nothing, or a named pipe | No header names it. A link to nothing also stops the copy into the app |
| A link to a file with the right text | The text is right. With another text the build stops |
| A name with a line break | One file can stand for a second one, so `engine.h` could go away unseen. The build then stops, because the header is missing. With a named pipe in its place Gradle refuses to read the folder |

### Note 2 (fixed): a cancel at the start of a reply

- **What was wrong:** `sendCancellable` in `LiteRtModelEngine.ios.kt` sent the cancel once. When the engine had not begun its work yet, it forgot the cancel, and the whole reply ran. No data was at risk.
- **A correction of the first round:** its table said 0.2, 0.5 and 0.8 ms. These times were not real. `withTimeoutOrNull` rounds up to whole milliseconds: each time up to 1 ms took about 1.4 ms, and each from 1.3 to 2 ms about 2.8 ms. The builder found this, and it is right.
- **Measured again with real times** (`s14-cancel-again.txt`), with a reply of 3.3 to 5 seconds, six tries each:

| Cancel after, measured | up to 0.65 ms | 0.8 ms | 1.0 ms | 1.3 ms | 1.7 ms | 2.5 ms | 3.8 ms |
|---|---|---|---|---|---|---|---|
| Lost, before the fix | 0 of 24 | 3 | 6 | 6 | 2 | 0 | 0 |
| Lost, with the fix | 0 of 24 | 0 | 0 | 0 | 0 | 0 | 0 |

- Before about 0.8 ms the request has not reached the library, so the reply ends at once.
- **The fix:** `cancelUntilEnded` repeats the cancel every 100 ms until the reply has ended. Each reply then ended within 0.4 seconds, and the next one was right.
- **New risks that were looked for:**
  - **A call after the release:** none. Each call to the library was written down in one run: 62 conversations, 99 cancels. None came to a conversation that was already released, and none was released during its reply.
  - **The main thread:** no call ran on it.
  - **A library that never ends:** with all cancels held back, the loop sent up to 34 for one reply, one every 100 ms, and stopped when the reply was over. If the library never came back, the loop would not end either, and the engine would stay locked. By the code, this was so before the fix too.
- **Android** sends the cancel once. Whether it loses one was not tried. The overview says so.

### Note 3 (fixed for what matters now): the rules

The same 39 files were planted again, and the rules ran once (`s15-rules-again.txt`). **20 are found now, 13 were before** (`s10-rules.txt`).

| Planted | State |
|---|---|
| A team in `.xcconfig`, a team and `get-task-allow` in `.entitlements`, `NSAppTransportSecurity` in any `.plist` | **Found now** |
| `curl` in the script of the Xcode project | **Found now** |
| Kotlin: `dictionaryWithContentsOfURL`. Swift: `url.lines` and `url.resourceBytes` | **Found now** |
| Kotlin: `inputStreamWithURL`, `NSXMLParser(address)` | Open, rare |
| Swift: `.init(contentsOf:`, `InputStream(url:)`, `getStreamsToHost`, `CFReadStream`, `socket`, `AVPlayer(url:)`, and an Objective-C file | Open. Close them when Swift has more than one file |
| Gradle: `resources.text.fromUri`, `ant.get`, `apply(from = "https://...")`, a repository in a build file, a `.gradle` file | Open. Each is seen in a review |
| `platform.Security` and `NSLog` in `shared/src/iosMain` | Open, for part 4 |
| `scripts/*.sh`, a script in a shared scheme, and the line that names an `.entitlements` file | Open. Nobody runs the first two during a build, and the third file itself is read now |

### Note 4: a prompt that is too long

- **Tried** (`s05-engine-probe.txt`): a prompt of 40,013 tokens, where 4,096 fit. The engine refuses it with the status "resource exhausted".
- `orThrow` in `LiteRtModelEngine.ios.kt` turns this status into `OutOfMemoryError`, so the reason is `OUT_OF_MEMORY`. By the code, Android gives `UNKNOWN`.
- **How it could hurt:** a later screen could tell the user that the memory is full, or offer a smaller model. The app does not crash, and the next reply works.
- **Today** no prompt of a user reaches the engine on iOS.
- **What to do:** limit the length of the request before Create sends it, and do not take this status alone for a full memory.

### Note 5 (fixed): two sentences of the plan

Both are right now: a cancel is lost in about the first millisecond, and the library has no signature of Google. Only the pinned sums say where it comes from.

### Note 6 (fixed): signing files

`.gitignore` holds `*.p12`, `*.mobileprovision` and `*.cer`, and git ignores such files. None is in the repository.

### Note 7 (carried): the fake key

As in parts 1 and 2: `CN=Motif Fake Release Key`. A private key is planned for Milestone 12.

### Note 8 (fixed): the check deleted through links

- **What was wrong:** `checkLibrary` in `EngineLibrary.kt` deleted with a function of Kotlin that goes into linked folders. A link to a folder outside the library was put into it. The build stopped, as it should, but both files behind the link were gone. When the whole library was a link to a changed copy, all 31 files of that copy were gone (`s11-library-trials.txt`).
- **How likely:** low. Nothing in the project makes such a link.
- **The fix:** all three places that delete a folder use `deleteRecursively` of `kotlin.io.path`, which deletes a link and not what is behind it.
- **Checked** (`s16-links-again.txt`), without any download:

| Case | The build | Files behind the link |
|---|---|---|
| A link to a folder, or to a file, inside the library | Stops | All stay |
| The whole library is a link to a changed copy | Stops | All 31 stay |
| The whole library is a link to a right copy | Passes | All 31 stay |
| The folder `unfinished` is a link, and the library can't be fetched | Stops | All stay |
| One byte more in a binary, no link | Stops, and the library is deleted | |
| The right library | Passes | |
| `engine/` itself is a link to a folder with a changed library | Stops | **The library there is deleted.** A file beside it stays |

- **The last case can stay as it is.** Only the folder of the library goes, never something else that is there. It was changed, so it is of no use, and the next build fetches it again. The overview says not to make such a link.

## Earlier findings

| Finding | State now |
|---|---|
| Part 1, notes 1 to 5 | Done before. Part 3 does not change them |
| Part 2, notes 1 and 2 (two sentences, four lines of a test) | **Done.** Seen in the tree |
| Part 2, note 3 (a very long name on iOS) | Open, for part 6. Not touched |
| Part 2, note 4 (rules for iOS and Swift) | **Closed for the ways that it named.** What is left is in note 3 |
| Part 2, note 5 (team, signing files) | **Closed,** with notes 3 and 6 |

## 1. The library and the build

| Case | Result (`s03-library-task.txt`) |
|---|---|
| Another file in place of the archive | Refused by its sum, nothing is left, nothing was unpacked |
| A redirect to another host that gives another file | The same |
| A download that is cut | `curl` ends with an error, nothing is left |
| 404 | The same, and the message says what to do by hand |
| An archive with `..` in a path, a link and an absolute path, with a sum that was made right for the test | `unzip` drops the `..` and the first slash, and stops at the link. No file got outside the folder |
| One byte more in a binary that is already unpacked | Refused at the next build, and the library is deleted |
| A changed header that is already unpacked | Not noticed in the first round, refused since the fix (note 1) |

- **The sum comes first** (`fetchLibrary`). Only a checked archive is unpacked, and only a whole folder is moved to its place.
- **GitHub gives the same sum** for the file. Its release is not marked as fixed, so the owner could replace the file. The pinned sum would notice (`s01-library-source.txt`).
- **The headers** are those of the tag v0.21.0, except for the paths of includes and two comments. One file, `CLiteRTLM.h`, is not in their repository (`s01-headers-against-tag.txt`).
- **A swap between the check and the copy into the app:** possible for a program of the same user, by the code. The time is short, and such a program could change the sources instead. No fix is needed.

## 2. Known vulnerabilities

- **LiteRT-LM v0.21.0:** OSV was asked by commit, by repository with and without the tag, and under the names for Swift, Python, npm and Maven. No flaw is known. A control with an old zlib was found. The project has 0 published advisories, and GitHub's own list has 0 for the name (`s02-osv-engine.txt`).
- **What is inside it:** its notices name 160 other parts, ICU, zlib and protobuf among them. Their versions are not named, so nobody can ask for them. They read the model file, and that file has a pinned sum.
- **Libraries of Android:** the same 245 as before the part, and no known flaw (`s02-osv-libraries.txt`).
- **Libraries of iOS:** new are okio 3.17.0, DataStore 1.3.0 and what they need. No known flaw.
- **Build tools:** OSV names flaws for five old tools that only the build and the tests use, such as Guava 33.4.0 and Bouncy Castle 1.80.2. They are in neither app.

## 3. Does the library connect?

| Run | Samples | With an internet socket |
|---|---|---|
| Wrong files, odd prompts, cancels, closes | 77 | 0 |
| Many short cancels | 340 | 0 |
| `EngineBenchmarkTest`, from the start to the end, 10 of 10 replies valid | 211 | 0 |
| Two runs with the change of note 2, as a trial | 126 | 0 |

- **A second way to look:** a small library inside the process wrote down each call to connect, to ask for a host name, to start a program and to open a file for writing. In the runs with the model there was one kind of line: the engine writes its cache (`s05-connections.txt`). The same library saw every connection of the download tests, so it works.
- **A schema with an address in it** (`$ref` to a web page) is refused by the engine, and nothing was fetched.
- **The strings of the binary:** links to documents and names of data types. No host for data, no key.

## 4. Logs

| Moment | What was written |
|---|---|
| Load and close | "Model loaded: Gemma 4 E2B" and "Model closed: Gemma 4 E2B" |
| Reply, cancel | Nothing about the text |
| Failed load | The engine writes the reason, sizes, and names of its own functions to the error stream. No path of the user |
| Start of the app | iOS itself writes the path of the folders when their backup flag is set. It holds only random ids |

The prompts held a word that is easy to find. It was in none of 2,550 lines of the system log and not in the error stream (`s05-system-log.txt`, `s05-engine-error-stream.txt`). This is the same as on Android. One thing for later: the reason of a failed load holds the path of the model file. It goes to the caller, not to the log.

## 5. The connection of iOS

| Question | Answer (`s06-transfers.txt`, `s06-server.jsonl`) |
|---|---|
| Only `https`? | Yes. The address is fixed, and the finished `Info.plist` has no exception, so iOS refuses plain connections |
| The real address | Goes from `huggingface.co` to `us.aws.cdn.hf.co`, both `https` |
| False certificate | The connection ends after 6 ms, before any request (`s06-certificates.txt`) |
| Redirect to another protocol | Not followed: `file`, `data`, `ftp` and a change between `http` and `https` |
| Redirect to another host | Followed. It gets the same headers, no cookie and no address of the page before |
| What the server learns | `User-Agent: Motif`, `Accept-Language: en`, the IP address and the wanted file. Not the languages or the model of the phone |
| Cookies, passwords | A cookie is never sent back. A question for a password gets no answer, and the download says "refused" |
| Disk cache | iOS wrote no file of its own during the run |
| More bytes than announced | Only the wanted bytes are written |
| A packed reply, a length that is missing, negative or huge | Refused, 0 bytes |
| Odd `Content-Range`: another start, a longer number that begins with the right one, a negative one, none | Refused, the saved bytes stay |
| `Content-Range` with 60 KB of digits, or with strange text after the right start | Accepted, and the file was right. The SHA-256 decides at the end |

## 6. The files

- **Read back from a real start of the app** (`s07-app-run.txt`): `models` and `datastore` have the flag that keeps them out of the backup. `Library/Caches` was empty. `benchmarks` and the cache of the engine come only after a run with the model.
- **File names:** `..`, `.`, an empty name and each name with a slash are refused. The list is built into the app, so nobody outside can set a name.
- **A link in the place of a model file** is not "ready". Delete removes the link, not its target.
- **File protection:** the code sets no class, so iOS uses its default. A simulator can't show it. The model files are public, and the stores of today hold no private text.

## 7. The border to C

By the code, each handle has one owner and is released once. A conversation is released only after its reply has ended. The text of an error is read at once, on the same thread.

**Tried with the real model** and with a setting that fills released memory with a pattern (`s05-engine-probe.txt`). No crash:

| Given | Result |
|---|---|
| A zero character in the prompt | Arrives whole, because the prompt goes as JSON |
| Emoji, half of an emoji, text from right to left, quotes, an empty prompt | A reply each time |
| A schema that is no JSON, or with a wrong reference | "Failed", with a reason |
| A schema with a zero character | Cut there. Schemas come only from the app |
| No file, an empty file, a cut file, a file of random bytes | "Failed", with a reason |
| Cancels at eight moments, two closes, a reply after them | Right since the fix of note 2 |

**A known risk stays:** the header of the library says that calls on one conversation must not overlap, and the cancel does. It also says that a conversation must only be deleted after a cancel, and the fix cancels again. Nothing crashed in more than 200 calls to cancel in the second round.

## 8. The finished apps for iOS

| What | Release for the iPhone, not signed | Debug for the simulator |
|---|---|---|
| Build without a team | Works | Works |
| Team, entitlements, `get-task-allow` | None | None |
| Copies of the library | One, with the pinned sum | One, with the pinned sum |
| Test code, keys | None | None |
| Paths of the Mac | 3, in the debug symbols. Stripping as an archive does left 0 | Many, in the debug information |

Do not give a debug build to others, because its paths hold the name of the account. Evidence: `s07-ios-apps.txt`.

## 9. The repository

69 commits, 12,083 added lines and all messages were searched. No home folder, serial, id, team, key, mail address, model file or binary. The only team is the made-up `ABCDE12345` in tests (`s09-search.txt`).

## 10. The release build of Android

| What | Result (`s08-android-apk.txt`) |
|---|---|
| Manifest | Equal, line by line, 233 lines |
| Permissions, exported parts, backup, signer | The same |
| Native libraries | The same |
| Content | `assets/models.json` is gone, as planned. The code, its profile and five short names differ |
| The download worker | Has the same full class name in both builds, and its stored input has the same keys. So a job that an older app stored still finds it. By the code and the APK, not tried on a phone |
| Release lint of `:app`, and lint of `:data:generation` | 0 findings in the category Security |

## Checks

| Check | Result | How it was checked |
|---|---|---|
| Secrets | PASS | Sections 8 and 9 |
| Logs, crash reports, analytics | PASS | Section 4 |
| Stored data, backup | PASS | Section 6 |
| Network | PASS. Rare ways that the rules miss are in note 3 | Sections 3 and 5 |
| Open doors | PASS | Section 10. The iOS app has no URL scheme |
| Input from outside | PASS, with note 4 | Sections 5 to 7 |
| Permissions | PASS | Section 10. iOS asks for none |
| Libraries | PASS | Sections 1 and 2 |
| Release build | PASS | Sections 8 and 10 |
| Architecture rules | PASS | Run again on the unchanged tree of the second round: 105 tests, 0 failures |
| WebView, login, biometrics, own encryption, ads | Doesn't apply | The part has none |

**The criteria:** for the model code, the backup flag of AC-27 was seen on the two folders that exist after a start. The part of AC-11 about the engine library and about connections holds for the usual ways to write it (note 3).

## For later parts

- **The notices, before the app is given to anybody,** TestFlight included. LiteRT-LM is under the Apache License 2.0, and its framework holds the notices of 160 other parts. The files are inside the app, but no screen shows them. A page "Licenses" in Settings is the usual answer. `parts.md` names it now. Whether the Android app needs the same was not checked. This is no legal advice.
- **The first signed build:** look at the signature of the embedded framework, and at the entitlements. A key for App Store Connect (`*.p8`) is in `.gitignore` since `e0a31f8`.
- **The App Store:** neither the app nor the framework has a privacy manifest (`PrivacyInfo.xcprivacy`).
- **Part 4:** rules for `platform.Security`, and for `NSLog` in `shared/src/iosMain`.
- **Create:** note 4, and no raw reason of a failed load on a screen, because it holds a path. Both are in `parts.md`.
- **A new version of the library:** ask again what it connects to, and set all sums anew.

## The second round

- **What was looked at:** only what changed since `03cd934`: the four commits of 3j2, and the documents. The rest of this report is the record of the first round.
- **The documents** (`project-overview.md`, `conventions.md`, `motif.md` 7.2, `parts.md`, the plan): no sentence about security is untrue. The command for the sum in `conventions.md` gives the pinned sum.
- **The ten new commits** hold no home folder, no id, no key and no mail address.
- **Not run again,** because it exists for the same code: `./gradlew check` (1501 tests on the computer, 365 on the simulator) and the ten recipes with the model.

## Not covered

- **A real iPhone:** the graphics processor, the time of a cancel, the file protection, the memory limit, a download over the mobile network, and a backup.
- **A signed app.**
- **The versions of the 160 parts** inside the library, and its source code. A connection that starts only after days or only on a phone would not be seen.
- **Android on a device.** The cancel of note 2 and a stored job of an older app were not tried there.
- **OSV** knows only what was reported to it.
- This finds common mistakes. It is not a penetration test.

## State left

- The project: only this report is changed. All probes, planted files and trial changes are gone. The library in `engine/` has its pinned sum.
- The cache of the engine (788 MB) and `build/security-tmp/` are deleted.
- The simulator for tests is shut down. The app was installed on it before, and has the debug build of the first round.
- The first round left one test program with the planted function in the build cache that all worktrees share. The coordinator deleted it. The builds of the second round with planted code did not use that cache, and it holds nothing of them.

## Evidence

In `docs/features/milestone-5-ios-app/evidence/part-3/security/`, git-ignored.

| File | What |
|---|---|
| `s01-library-source.txt`, `s01-headers-against-tag.txt` | Sums, the release at GitHub, the headers |
| `s02-osv-engine.txt`, `s02-osv-libraries.txt` | The questions to OSV and the answers |
| `s03-library-task.txt`, `s04-changed-header.txt` | Wrong archives, and the changed header |
| `s05-engine-probe.txt`, `s05-benchmark.txt`, `s05-connections.txt` | The runs with the model, and what they called |
| `s05-cancel.txt` | Lost cancels in the first round. Its times below 2 ms are not real, see note 2 |
| `s05-engine-error-stream.txt`, `s05-system-log.txt` | The logs |
| `s06-transfers.txt`, `s06-server.jsonl`, `s06-calls.txt`, `s06-certificates.txt` | The hostile server |
| `s07-ios-apps.txt`, `s07-app-run.txt` | The two apps, and one start |
| `s08-android-apk.txt` | Both release APKs |
| `s09-search.txt`, `s10-rules.txt` | The search of the commits, and the planted files |
| `s11-library-trials.txt`, `s12-changed-header.txt`, `s13-what-the-sum-misses.txt` | Second round: the check of the library, and the deletion through links |
| `s14-cancel-again.txt` | Second round: cancels with real times, and each call to the library |
| `s15-rules-again.txt` | Second round: the planted files |
| `s16-links-again.txt` | Third round: the links of note 8 |
| `scripts/` | The scratch test and the scripts |

## Questions for the developer

None.
