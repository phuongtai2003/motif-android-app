# Milestone 5, part 3: security report (the models on iOS)

27 December 2026, commit `03cd934` on `milestone-5/3j-ios-rules`, compared with `cec64de`, the end of part 2.
Device: an iPhone simulator with iOS 27.3 that this project made for tests. No Android emulator and no real phone was used. The runs with the model used the real file of Gemma 4 E2B on the processor of the Mac.

Security tester: Claude (Opus), did not build the part. File names such as `s05` are the saved outputs in `docs/features/milestone-5-ios-app/evidence/part-3/security/`, listed at the end. A claim that comes only from reading code says so.

## Verdict

**Ready.** 0 must fix, 0 should fix, 7 notes. Notes 1 to 3 are best fixed now, because each fix is small.

- **The library of the engine sends nothing home.** In 754 samples over five runs with the model, the process never had an internet socket. It also never called a function that connects.
- **The library is the published one.** Its three pinned sums are right. A wrong, cut or redirected archive is refused before it is unpacked.
- **The download on iOS holds against a hostile server.** 34 downloads ran, and two more with a false certificate. None got a wrong byte into the file, a cookie back, or a connection with a false certificate.
- **The log** names the model that was loaded or closed. No prompt, no reply and no path from the app or the engine was in it.
- **The two apps for iOS** hold no team, no key, no test code and one copy of the library.
- **The Android release** has the same manifest, permissions, libraries and signer as before the part.
- **The repository:** 69 commits, with no secret, no device, no home folder and no binary.

| # | Finding | Rating | State | Blocks merge? |
|---|---|---|---|---|
| 1 | Only the two binaries of the unpacked library are checked. A changed header gets its own code into the app, and neither the build nor git says a word | Note | New. Best fixed now | No |
| 2 | A cancel in the first millisecond of a reply is lost. The whole reply runs, and the engine stays busy until then | Note (robustness) | New. Best fixed now | No |
| 3 | The rules of 3j miss a team in an `.xcconfig` file, `curl` in the script of the Xcode project, and some ways to connect | Note | New. Best fixed before the first signed build | No |
| 4 | A prompt that is too long is reported as "out of memory" on iOS | Note (robustness) | New. Before the prompt of a user reaches the engine | No |
| 5 | Two sentences of the plan are not right | Note (docs) | New | No |
| 6 | `.gitignore` does not know signing files | Note | Carried from part 2, note 5. Before the first signed build | No |
| 7 | The Android release is signed with the public fake key | Note | Carried. Milestone 12 | No |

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

### Note 1: a changed header of the library

- **Where:** `checkBinaries` in `build-logic/convention/src/main/kotlin/EngineLibrary.kt`, lines 63 to 74. It compares the two binaries. The headers, `module.modulemap` and `Info.plist` have no sum of their own. They are covered only by the sum of the archive, once, before it is unpacked.
- **Tried** (`s04-changed-header.txt`): two lines were added to `engine.h` in the unpacked folder, a C function that runs when a program starts. After the binding was made again, the build passed, `git status` was empty, and **the function ran in the test program. Its text was also in the finished app.**
- **A second effect:** Gradle does not know the headers as an input. When the right header was back, the next normal build still held the planted function. Only making the binding again removed it.
- **How it could hurt:** a program on the Mac that can write into the project puts code into the app, and no diff shows it. A person can also change a header by accident while looking at it.
- **How likely:** very low. Such a program could also change a source file or Gradle itself. The difference is only that git shows those.
- **Smallest fix:** in `checkBinaries`, compare one more pinned sum for all other files of the two slices. Then name the headers as an input of the binding task, so that a right header is noticed too. This was not tried.

### Note 2: a cancel in the first millisecond

- **Where:** `sendCancellable` in `LiteRtModelEngine.ios.kt`, lines 158 to 172. The cancel is sent once. When the engine has not begun its work yet, it forgets the cancel. The code then waits for the whole reply.
- **Measured** (`s05-cancel.txt`), with a reply of 100 tokens that takes 3.7 seconds, six tries each:

| Cancel after | 0.2 ms | 0.5 ms | 0.8 ms | 1 ms | 1.3 ms | 1.6 ms | 2 ms | 3 ms |
|---|---|---|---|---|---|---|---|---|
| Lost, today | 6 | 6 | 6 | 4 | 0 | 0 | 0 | 0 |
| Lost, with the change below | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |

- **How it could hurt:** the next reply waits, and the phone computes for nothing. With the 512 tokens of a normal reply that was about 17 seconds on the Mac. No data is at risk.
- **How likely:** low. Someone has to leave at the very moment when the reply starts. On a slower phone this moment may be longer. That was not measured.
- **Smallest fix:** repeat the cancel every 100 ms until the reply has ended. The change was tried, all cancels then ended within about 0.3 seconds, and the next reply was right. It was taken back, and it is saved at the end of `s05-cancel.txt`.
- **Android** has the same shape of code (`LiteRtModelEngine.android.kt`, `sendCancellable`). Whether it loses a cancel was not tried.

### Note 3: what gets around the rules of 3j

39 files were planted, and the rules ran once (`s10-rules.txt`). 13 were found. These are the ones that got through:

| Planted | Worth closing now? |
|---|---|
| `iosApp/Signing.xcconfig` with a team, `.entitlements` with a team and `get-task-allow` | **Yes.** This is the usual place for a team, and the first signed build comes soon |
| `App.plist` with `NSAppTransportSecurity`. Only names that end in `Info.plist` are read | **Yes,** with the same change |
| `curl ... \| sh` in the script of the Xcode project | **Yes.** One more word for a file that is already read |
| Kotlin: `dictionaryWithContentsOfURL`, `inputStreamWithURL`, `NSXMLParser(address)` | The first, yes. The others are rare |
| Swift: `url.lines`, `url.resourceBytes`, `.init(contentsOf:`, `InputStream(url:)`, `getStreamsToHost`, `CFReadStream`, `socket`, `AVPlayer(url:)`, and an Objective-C file | `url.lines` is the one that somebody would really write. Close them when Swift has more than one file |
| Gradle: `resources.text.fromUri`, `ant.get`, `apply(from = "https://...")`, a repository in a build file, a `.gradle` file | Later. Each is seen in a review |
| `platform.Security` and `NSLog` in `shared/src/iosMain` | Part 4, with the Keychain |
| `scripts/*.sh`, and a script in a shared scheme of Xcode | No. Nobody runs them during a build today |

- **Found:** `URLSession`, `NSData(contentsOf:`, `String(contentsOf:`, the same over two lines, a team in the project file, `CFStreamCreatePairWithSocketToHost`, `CFNetwork`, `dataWithContentsOfURL`, `AVPlayer` in Kotlin, `WKWebView`, the C library in `:shared`, a second `.def` file, and `Runtime.exec` in a build file.
- **Smallest fix,** three lines:
  - `ProductionFiles.kt`: read every `.plist`, `.xcconfig` and `.entitlements` file for `IosProjectRulesTest`, and add `get-task-allow` to its words.
  - `NetworkRulesTest.kt`: look for `curl` and `wget` in the project file, and for `ContentsOfURL` without the word border before it. No file of today has these words.
  - `architecture-tests/build.gradle.kts`: list the new endings as inputs. Else Gradle keeps the old result.

### Note 4: a prompt that is too long

- **Tried** (`s05-engine-probe.txt`): a prompt of 40,013 tokens, where 4,096 fit. The engine refuses it with the status "resource exhausted".
- `orThrow` in `LiteRtModelEngine.ios.kt` turns this status into `OutOfMemoryError`, so the reason is `OUT_OF_MEMORY`. By the code, Android gives `UNKNOWN`.
- **How it could hurt:** a later screen could tell the user that the memory is full, or offer a smaller model. The app does not crash, and the next reply works.
- **Today** no prompt of a user reaches the engine on iOS.
- **What to do:** limit the length of the request before Create sends it, and do not take this status alone for a full memory.

### Note 5: two sentences of the plan

- **Line 605 of `plan-part-3.md`:** a cancel ended within 0.3 seconds "at every moment that was tried, from 1 to 600 ms". At 1 ms it was lost in 4 of 6 tries here (note 2).
- **Line 485:** "The embedded framework keeps the signature of Google until Xcode signs the app." The framework for the iPhone has no signature at all. The one for the simulator has only the mark that the linker makes (`s01-library-source.txt`, `s07-ios-apps.txt`). So only the pinned sum says where the file comes from.

### Note 6 (carried): signing files

`.gitignore` still does not know `*.p12`, `*.mobileprovision` and `*.cer`. No such file exists today. Add the three lines before the first signed build.

### Note 7 (carried): the fake key

As in parts 1 and 2: `CN=Motif Fake Release Key`. A private key is planned for Milestone 12.

## Earlier findings

| Finding | State now |
|---|---|
| Part 1, notes 1 to 5 | Done before. Part 3 does not change them |
| Part 2, notes 1 and 2 (two sentences, four lines of a test) | **Done.** Seen in the tree |
| Part 2, note 3 (a very long name on iOS) | Open, for part 6. Not touched |
| Part 2, note 4 (rules for iOS and Swift) | **Closed for the ways that it named.** What is left is in note 3 |
| Part 2, note 5 (team, signing files) | The team is held in the project file and in `Info.plist`. Notes 3 and 6 are left |

## 1. The library and the build

| Case | Result (`s03-library-task.txt`) |
|---|---|
| Another file in place of the archive | Refused by its sum, nothing is left, nothing was unpacked |
| A redirect to another host that gives another file | The same |
| A download that is cut | `curl` ends with an error, nothing is left |
| 404 | The same, and the message says what to do by hand |
| An archive with `..` in a path, a link and an absolute path, with a sum that was made right for the test | `unzip` drops the `..` and the first slash, and stops at the link. No file got outside the folder |
| One byte more in a binary that is already unpacked | Refused at the next build, and the library is deleted |
| A changed header that is already unpacked | **Not noticed** (note 1) |

- **The sum comes first** (lines 40 to 43). Only a checked archive is unpacked, and only a whole folder is moved to its place.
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
| The two runs with the change of note 2 | 126 | 0 |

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
| Cancels at eight moments, two closes, a reply after them | Right, except for note 2 |

**A known risk stays:** the header of the library says that calls on one conversation must not overlap, and the cancel does. Nothing crashed in the 65 cancels that ran here with the code of today.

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
| Network | PASS, with note 3 for the rules | Sections 3 and 5 |
| Open doors | PASS | Section 10. The iOS app has no URL scheme |
| Input from outside | PASS, with note 4 | Sections 5 to 7 |
| Permissions | PASS | Section 10. iOS asks for none |
| Libraries | PASS, with note 1 | Sections 1 and 2 |
| Release build | PASS | Sections 8 and 10 |
| Architecture rules | PASS | Run again on the unchanged tree: 103 tests, 0 failures |
| WebView, login, biometrics, own encryption, ads | Doesn't apply | The part has none |

**The criteria:** for the model code, the backup flag of AC-27 was seen on the two folders that exist after a start. The part of AC-11 about the engine library and about connections holds for the usual ways to write it (note 3).

## For later parts

- **The notices, before the app is given to anybody,** TestFlight included. LiteRT-LM is under the Apache License 2.0, and its framework holds the notices of 160 other parts. The files are inside the app, but no screen shows them. A page "Licenses" in Settings is the usual answer. No document plans one yet. Whether the Android app needs the same was not checked. This is no legal advice.
- **The first signed build:** notes 3 and 6. Then look at the signature of the embedded framework, and at the entitlements.
- **The App Store:** neither the app nor the framework has a privacy manifest (`PrivacyInfo.xcprivacy`).
- **Part 4:** rules for `platform.Security`, and for `NSLog` in `shared/src/iosMain`.
- **Create:** note 4. Also show no raw reason of a failed load, because it holds a path.
- **A new version of the library:** ask again what it connects to, and set all sums anew.

## Not covered

- **A real iPhone:** the graphics processor, the time of a cancel, the file protection, the memory limit, a download over the mobile network, and a backup.
- **A signed app.**
- **The versions of the 160 parts** inside the library, and its source code. A connection that starts only after days or only on a phone would not be seen.
- **Android on a device.** The cancel of note 2 and a stored job of an older app were not tried there.
- **OSV** knows only what was reported to it.
- This finds common mistakes. It is not a penetration test.

## State left

- The project: only this report is new. All probes, planted files and trial changes are gone, and `git status` shows no changed file. The library in `engine/` has its pinned sums.
- The cache of the engine (788 MB) and `build/security-tmp/` are deleted.
- The simulator for tests is shut down. The app was installed on it before, and now has the debug build of this commit.
- **One thing is left outside the worktree.** The trial of note 1 put one test program with the harmless planted function into the build cache that all worktrees of this Mac share. Its key starts with `624476918bc1`. A build with the right headers does not take it: the next build took the clean one. Gradle deletes unused entries by itself. It can also be deleted by hand.

## Evidence

In `docs/features/milestone-5-ios-app/evidence/part-3/security/`, git-ignored.

| File | What |
|---|---|
| `s01-library-source.txt`, `s01-headers-against-tag.txt` | Sums, the release at GitHub, the headers |
| `s02-osv-engine.txt`, `s02-osv-libraries.txt` | The questions to OSV and the answers |
| `s03-library-task.txt`, `s04-changed-header.txt` | Wrong archives, and the changed header |
| `s05-engine-probe.txt`, `s05-benchmark.txt`, `s05-connections.txt` | The runs with the model, and what they called |
| `s05-cancel.txt` | Lost cancels today and with the change, and the change |
| `s05-engine-error-stream.txt`, `s05-system-log.txt` | The logs |
| `s06-transfers.txt`, `s06-server.jsonl`, `s06-calls.txt`, `s06-certificates.txt` | The hostile server |
| `s07-ios-apps.txt`, `s07-app-run.txt` | The two apps, and one start |
| `s08-android-apk.txt` | Both release APKs |
| `s09-search.txt`, `s10-rules.txt` | The search of the commits, and the planted files |
| `scripts/` | The scratch test and the scripts |

## Questions for the developer

None. Notes 1 to 3 have a small fix each, and the developer decides whether they go into 3k or wait.
