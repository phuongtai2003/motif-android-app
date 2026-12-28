# Milestone 5, part 7: security report (Settings, the model screens and the test screen on iOS)

28 December 2026. Code: `milestone-5/7l-part-7-reports` (commit `2bcd3731`), compared with `4f0223d6`, the state before part 7.
Device: one iPhone 18 Pro simulator with iOS 27.3, which the tester made for this and deleted. No Android device and no real phone was used. No model was downloaded.

Security tester: Claude (Opus), did not build the part. File names such as `r05` are the saved outputs, listed at the end. Each result comes from a run of the tester, unless it says "by reading", "probe" or "reviewer".

## Verdict

**After the final test:** problem 1 is fixed, and the real download closed note 3. See `test-report-part-7.md`.

**Ready on security.** 0 must fix, 0 should fix, 4 notes.

**One problem that is not about security must be fixed before the final test:** lint crashes on a line of a new test, so `./gradlew check` can't pass.

- **The test screen can't be reached in the release app of iOS.** Feed and Settings show no button for it. On Android the release is not debuggable, which hides it there.
- **The connection code did not change.** The app opened no connection while the model screens were open or a model ran. The part with the real server waits for the download of the final test.
- **The log** holds only "Model loaded: Qwen3 0.6B" and "Model closed: Qwen3 0.6B" from the app.
- **No library is new,** and none has a known flaw.
- **The Android release** has the same permissions, open parts, signer and native libraries as after part 6.

| # | Finding | Severity | What to do, and when |
|---|---|---|---|
| Problem 1 | Lint crashes on `(-8).withPhoneDigits()` in `DecimalsTest.kt` | Build, not security. Blocks `check` | Fix before the final test |
| Note 1 | No test or rule holds that the test screen stays out of the release | Low | Before the app is given to anybody |
| Note 2 | The rules of steps 11 and 12 miss some rarer ways | Low | With the next change of the rules |
| Note 3 | The connection to the real server was judged from the code, the tests and the probe | Open point | The final test saves what is listed in section 2 |
| Note 4 | The Android release is signed with the public fake key | Carried | Milestone 12 |

## What needs protecting

- **As before:** the saved designs, their prompts, the names of collections and the passphrase of the database.
- **New on iOS:** which model the user picks, and that a file comes from the internet and is then run by the engine. The replies of the test screen are answers to ten fixed requests, not text of the user.
- **Out:** the request for a model file, and nothing else. The part adds no share and no export.

## Problems

**About security: none found.**

### Problem 1 (build): lint crashes on a new test

- **Where:** `core/designsystem/src/commonTest/kotlin/dev/taiphuong/motif/core/designsystem/DecimalsTest.kt:23`, `assertEquals("-8", (-8).withPhoneDigits())`. New, from `b24b866a`, the fix of the first problem of the review.
- **What happens:** `:core:designsystem:lintAnalyzeAndroidHostTest` ends with a `StackOverflowError` inside lint. It failed in 3 of 3 runs (`r01a`, `r01c`, `r01d`).
- **The cause is proven:** with `val negative = -8` and `negative.withPhoneDigits()` the same task passes (`r01e`). The change is undone.
- **Why it matters:** `./gradlew lint` fails, and `./gradlew check` runs the same task (`r01f`, a dry run). The app itself is fine, and `assembleRelease` passes. The saved outputs of 7k name no lint task.
- **Fix:** give the number a name, as in the trial.
- **Fixed** in `77f01d4b`: the line is out of the test, because no text of the app has a negative number. `./gradlew lint` passes, and the final test ran `./gradlew check` from scratch without a failure.

### What looked risky but isn't

| What | Why it is no problem |
|---|---|
| The entry, the texts and the nav key of the test screen are in both release apps | Only the button in Feed opens that key (`FeedEntry.kt:36`), and the app takes no address from outside. Known, decision 2 |
| "Saved to:" on the test screen shows a path of the app | Only in a debug build |
| The saved runs on iOS hold replies, the kind of phone and the iOS version | The replies belong to fixed requests. The folder is left out of the backup (`r03`) |
| The log of iOS names `SecItemCopyMatching` three times | iOS writes the name of the call, not the value |
| Addresses with `http://` in the texts of the iOS binary | They are names in fonts, licences and file formats. iOS refuses plain connections |
| `INTERNET`, the two `FOREGROUND_SERVICE` permissions and `POST_NOTIFICATIONS` on Android | They belong to the download and did not change |
| Four open components in the Android manifest | `MainActivity` is the start of the app. The other three are from libraries, and only the system or `adb` may call them (`BIND_JOB_SERVICE`, `DUMP`). None is new |

## Notes

### Note 1: nothing holds that the test screen stays out of the release

- **What:** `showDeveloperTools = true` in `MainViewController.ios.kt:37` passed all architecture rules (`r08`, E03). By reading, no test looks at the value in `MainActivity.kt` either.
- **Who could misuse it:** nobody today. A mistake there would show every user a screen with raw reasons and paths.
- **Fix:** one rule: the two start files name `Platform.isDebugBinary` and `FLAG_DEBUGGABLE`, and no file sets `showDeveloperTools` or `showModelBenchmark` to `true`.

### Note 2: what the rules miss

All were planted, none is in the code today (`r08`).

| Planted | What it would do |
|---|---|
| A nav key whose name does not end in `NavKey`, a key declared in `:shared` itself, or a new key named only in `src/iosMain` | The iOS app would stop when it saves the back stack |
| A line in `NavKeys.ios.kt` that is only a comment | The rule takes it as listed. By reading, `NavKeysTest` would still fail for a key that it holds |
| `rememberKoinModules { }` of Koin for Compose in an entry | It adds definitions after the start, which step 12 wants to forbid. Only the rule for public functions failed, because of the shape of the planted function |
| A view model or a screen for one platform with another name (`…Holder`, `…Page`) | The other app would not have it |
| `System.out.append(name)` and `puts` of `platform.posix` | A log line. The overview names this gap already |
| `LocalUriHandler.current.openUri("https://…?q=$name")` | A text could leave the app through the browser. Decide on a rule before Create |

### Note 3: the connection to the real server

See section 2. What the final test should save is listed there.

### Note 4 (carried): the fake key

The release APK is signed with the public key in `app/keystore/`. Replace it before the app is given to anybody (milestone 12).

## Points of earlier reports

| Point | Answer |
|---|---|
| Part 6, note 2: a log line outside the screens | **Closed.** Planted in `:data:design`, `:domain:design`, `:app`, `:core:designsystem` and Swift, all found |
| Part 6, note 3: `getClipEntry` of Compose | **Closed.** Found by two rules, in Swift too |
| Part 6, note 3: a nav key by its full name or by a wildcard | **Closed.** Both found. What is left is in note 2 |
| Part 6, note 3: `allowOverride(true)` in `:app` | **Closed.** Found |
| Part 6: every nav key of Settings and of the model screens in `NavKeys.ios.kt` | **Closed.** All 11 keys of the project are there and in `NavKeysTest`, which passes |
| Part 6: the connection and the log lines of the model screens | **Log closed,** section 3. **Connection:** good by code, tests and probe, open until the real download (note 3) |
| Part 1: the graph test for iOS, with the blind spots of its notes 1 and 2 | **Done.** `IosGraphTest` passes. The reviewer saw it fail for a missing part. The blind spots stay, decision 7. `loadModules` and `declare` have a rule |
| Part 3, note 3: rare ways to connect that the rules miss | Still open. Swift still has one file, and no build file changed in that way |
| Part 3: no raw reason of a failed load on a screen | Only the test screen shows it, decision 6. That screen is not in the release |
| Part 3 and later: the notices, a page "Licenses", the privacy manifest of the app | Still open, "For later parts" |
| Part 3, note 4: a prompt that is too long | For Create. No request of a user reaches the engine yet |
| Parts 5 and 6: the picture of the last screen | Not changed. These screens show no text of the user |
| The fake key | Carried, note 4 |

## 1. The rules

Run with own planted faults, without the build cache (`r08`). 27 faults: 24 new files and 3 changed lines.

- **Found, 16:** the log lines, the clipboard, the nav keys and `allowOverride(true)` from the table above. Also `loadKoinModules` in `:shared`, a screen for iOS only, a view model for Android only, a module without a shared plugin, a second `NSURLSession` in Settings, `dataWithContentsOfURL` in `:data:generation`, the engine library in `:shared`, and `URLSession`, `print` and `UIPasteboard` in Swift.
- **Not found by the rule that is meant for it, 11:** notes 1 and 2.
- **On the clean code** all 156 rules pass (`r14`).

For AC-11 this shows that a second file that names the engine or opens a connection is found, Swift included, for the usual ways to write it.

## 2. The connection

**By reading:** `UrlSessionModelTransfer`, `HttpModelTransfer` and `models.json` did not change in this part. Only the free-space check did.

| Question | Answer |
|---|---|
| Where to? | The fixed address `https://huggingface.co`, with a fixed commit for each model. No screen can change it |
| Another host after a redirect? | Yes, but only with the same protocol. The SHA-256 decides at the end, so another host can't bring in a changed file |
| What leaves the phone? | `User-Agent: Motif`, `Accept-Language: en`, the wanted file and byte. No cookie, no store on the disk |
| Wi-Fi only? | Yes, mobile and expensive networks are off |
| Tests | 66 tests of the transfer, the download run, its jobs and the free space pass on the simulator, against a server on the Mac without `https` (`r14`) |
| The probe | Two hosts: `huggingface.co`, then `us.aws.cdn.hf.co`. Four connections in two starts of the app, and no signed address in these lines (`r13`) |
| Without a tap on Download | No line of the app with a host in the log. No internet socket in 21 samples of the release app and 135 of the debug app, the run with the model included (`r04`, `r05`) |

**What the final test should save during the real download,** so that note 3 can be closed:

1. **The log of the app at the level "debug"** for the whole download, with the lines that name a host. Good: only `huggingface.co` and hosts below `hf.co`.
2. **A search of that log** for `X-Amz`, `Signature`, `Policy=` and `Key-Pair`. Good: 0 lines, so no signed address is in the log.
3. **`lsof -nP -a -p <pid> -i`** once a second, until a minute after the end. Good: only port 443, and no socket after the card says "In use".
4. **The bytes of the `.part` file** before and after the app is ended. Good: it never gets smaller.
5. **The SHA-256 of the finished file** against `models.json`, and that no `.part` file is left.
6. **The list of all files of the app** after it. Good: nothing in `Library/Cookies` or `Library/HTTPStorages`, no `fsCachedData`, and `models` has the flag that keeps it out of the backup.

## 3. The app on the simulator

The release app was driven from the first screen through Feed, Settings, Appearance and "AI models". Then the debug app ran the ten requests of the test screen with a local copy of Qwen3 0.6B, and stayed open for 65 seconds more.

| What | Result |
|---|---|
| Release: "Model benchmark" | Not visible in Feed and in Settings (`r05`, `r06-release-*.png`) |
| Release: log | 1,434 lines of the process, all from iOS, none from the app's own code (`r04`) |
| Debug: log | 25,743 lines. From the app only "Model loaded" and "Model closed". No text of the ten replies, no path of a file, no nav key (`r04`) |
| Files | No nav key and no plain database text in any file of the container (`r03`) |
| Backup | `models`, `benchmarks`, `datastore` and `database` have the flag that leaves them out (`r03`) |

## 4. The finished apps

| What | Android release (`r07`) | iOS release for the simulator (`r12`) |
|---|---|---|
| Build | `assembleRelease` passes (`end-of-part/assembleRelease.txt`) | Passes in 5 minutes. Gradle ran out of its 2.6 GiB of memory at the end and warned (`r10`) |
| Compared with | The APK of part 6 | The sources: `Info.plist` and the Xcode project did not change |
| Manifest or property list | The same. Only three inner numbers of resources differ | No URL type, no exception for `http`, no background mode, no file sharing |
| Permissions | Equal | Asks for none |
| Signer, native libraries | Equal | Signed only for the Mac, no team, no entitlements. Both libraries have the sum of the pinned folders |
| New files | The texts of Settings and of the test screen, under `assets/composeResources/` | The same texts |
| Debuggable, test code, keys, paths of the Mac | None | None |
| Size | 77,308,106 bytes | 101 MB |

SHA-256 of the APK: `ad77cb3ce010b41c8b81bf5a70642cc880ca1042572f7bc97dba950be8df9c08`.

**Release lint** shows no security finding (`r09-lint.txt`). For `:app` it ran without the task of problem 1.

## 5. Libraries

Asked by the tester at osv.dev, with the libraries that Gradle resolves now (`r01-libraries.txt`): 271 for the Android release and 172 for the iPhone, both as many as in part 6, and the iPhone list is equal to that one. No known flaw in all 377. As a control, `guava` 30.0 gives three. The model engine and SQLCipher did not change.

## 6. The repository

20 commits: no home folder, device id, mail address, key, team or signing name in the added lines and messages (`r02`). The 64 new pictures hold only their size and color in their metadata.

## Checks

| Check | Result | How it was checked |
|---|---|---|
| Secrets | PASS, note 4 | Sections 4 and 6 |
| Logs, crash reports, analytics | PASS | Section 3 |
| Stored data, backup | PASS | Section 3. Android: `allowBackup` is off, as before |
| Network | PASS, note 3 | Section 2 |
| Open doors | PASS | Section 4 |
| Input from outside | PASS | By reading: a file that comes in is checked by its size and SHA-256 before it is used |
| Permissions | PASS | Section 4 |
| Libraries | PASS | Section 5 |
| Release build | PASS, notes 1 and 4 | Sections 3 and 4 |
| Architecture rules | PASS on the project, notes 1 and 2 | Section 1 |
| Release lint, security | PASS | Section 4 |
| Lint of the whole project | **FAIL,** problem 1 | `r01a`, `r01c`, `r01d` |
| WebView, login, biometrics, ads | Doesn't apply | The part has none |
| Own encryption | PASS | `:core:database` did not change |

## For later parts

- **The final test of this part:** the six points of section 2, after problem 1 is fixed.
- **Part 8:** the iOS release for the iPhone, and the memory of Gradle for it. Notes 1 and 2, when the rules are changed again.
- **Create:** the picture of the last screen, a rule for `openUri`, no raw reason of a failed load on a screen, and the length of a request.
- **Before the app is given to anybody:** notes 1 and 4, the licence notices of the model engine and of SQLCipher on a screen, and the privacy manifest of the iOS app.
- **The first signed build on a phone:** the Keychain and the pictures of iOS while the phone is locked, a backup, and a download with mobile data only.

## Not covered

- **The real server.** Its certificate, its redirect and its headers were not seen by this tester (note 3).
- **A real iPhone,** and an iOS release for the iPhone.
- **The Android app on a device.** The release APK was read, not started. The final test starts it.
- **An almost full phone.** The new free-space check has tests, but nobody saw its card on iOS.
- **The error stream of the engine** was not read again. Part 3 did that with the same library.
- **The source code of the libraries.** Flaws that nobody reported would not be seen.
- This finds common mistakes. It is not a penetration test.

## State left

- The project: only this report is new. All planted files and the trial change are gone.
- The simulator, the copy of the model and its cache are deleted. No Android device was started or changed. The model files of the project were only read.
- The release APK is in place in `app/build/outputs/apk/release/`.

## Evidence

In `docs/features/milestone-5-ios-app/evidence/part-7/security/`, git-ignored.

| File | What |
|---|---|
| `r01a-lint-crash.txt`, `r01c-lint-again.txt`, `r01d-lint-rest.txt` | The three runs with the crash of lint |
| `r01b-assemble-release.txt` | The Android release build |
| `r01e-lint-with-named-value.txt`, `r01f-check-dry-run.txt` | The trial without the crash, and the lint tasks of `check` |
| `r01-libraries.txt` | Libraries and the OSV answers |
| `r02-repository.txt` | The search of the commits |
| `r03-container.txt` | Files of the app and their backup flag |
| `r04-log.txt` | The log |
| `r05-flows-and-sockets.txt`, `r06-*.png` | The two flows, the sockets and four pictures |
| `r07-android-apk.txt`, `r12-ios-release-app.txt` | The finished apps |
| `r08-rules.txt` | The planted faults. Read the exact lists at its end: E02 and E03 count as not found |
| `r09-lint.txt`, `r09b-app-release-lint.txt` | Lint |
| `r10-ios-release-build.txt`, `r11-ios-debug-build.txt` | The iOS builds |
| `r13-probe-hosts.txt` | The hosts in the log of the probe |
| `r14-clean-tests.txt` | The rules and the tests on the clean code |
| `scripts/` | The planted files, the flows and the searches |

## Questions for the developer

None.
