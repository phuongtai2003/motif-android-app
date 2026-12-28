# Milestone 5, part 8: security report of the milestone (the finished iOS app)

29 December 2026. Code: `milestone-5/8f-review-fixes` (commit `c0c17987`). Part 8 is compared with `b015dc96`, Android with the end of Milestone 4 (`ac61bdd`).
Device: one iPhone 18 Pro simulator with iOS 27.3, made for this and deleted. No phone and no Android emulator was used. No model was downloaded.

Security tester: Claude (Opus), did not build the milestone. File names such as `s05` are the saved outputs, listed at the end. Each result comes from a run of the tester, unless it says "by reading", "carried" or names an earlier report.

## Verdict

**Ready.** 0 must fix, 0 should fix, 5 notes. No note needs a change of the app code now.

AC-35 asks for four topics:

| Topic | Result | Where |
|---|---|---|
| **The Keychain** | **Good.** One item. It stays on this device, out of iCloud, and can be read after the first unlock. The key is in no file and no log line | Section 3 |
| **The files and the backup** | **Good.** The database and its `-wal` are encrypted. `database`, `datastore` and `models` have the flag that keeps them out of the backup. One picture of the last screen is not encrypted (note 2) | Section 3 |
| **The network** | **Good.** No connection without a tap on Download. The code of the connection did not change since the real download of part 7 | Section 4 |
| **The log** | **Good.** The app and its two libraries wrote no line in two walks through the release app | Section 5 |

- **The release app for the iPhone** builds with the command of `conventions.md`. It has no entitlement, no team, no address type and no permission text. After `strip` it holds no path of the computer.
- **The test screen can't be reached** in the release apps.
- **The Android release** has the permissions, signer and native libraries of Milestone 4. Its manifest has one new entry, a closed provider that is known since part 5.
- **No library has a known flaw.**

| # | Note | Severity | What to do, and when |
|---|---|---|---|
| 1 | Compose names the camera class of iOS in our app, and the app has no text that explains a use of the camera | Low, new | At the first upload to the store |
| 2 | iOS keeps a picture of the last screen, not encrypted | Low, carried | Milestone 7 decides |
| 3 | The app has no privacy manifest, and it calls functions for which Apple asks a reason | Before the store, carried | With the first signed build |
| 4 | Three ways past the new rules, one of them in no document | Low | With the next change of the rules |
| 5 | The Android release is signed with the public fake key | Carried | Milestone 12 |

## What needs protecting

- **Private data:** the saved designs, their prompts, the names of collections, and the passphrase of the database.
- **In:** taps, the keyboard, Paste after a tap, and a model file that is checked by its size and SHA-256.
- **Kept:** the encrypted database, two small files with settings, the model files, and the Keychain item. iOS adds pictures and states of the window.
- **Out:** the request for a model file after a tap on Download, and the prompt over the clipboard after a tap on Copy. Nothing else.

## Problems

**None found.**

### What looked risky but isn't

| What | Why it is no problem |
|---|---|
| 7 paths of the computer in the app for the iPhone | All are in the symbol table. `strip` removes them (section 2) |
| The texts, the entry and the nav key of the test screen are in the release apps | Only the button in Feed opens it, and a release build does not show the button. No address reaches the app |
| The headers of two libraries are in the iOS app, `model_sync.h` of the downloader too | They are public files of the libraries. No code of ours names the downloader, and `ModelRulesTest` holds this |
| The model engine imports `socket`, `connect` and `getaddrinfo` | Part 3 watched them during runs with a model: never called. The library is the same pinned one |
| The typed names are in the log of the simulator | `testmanagerd` wrote them, the test service of Apple that Maestro uses. The app wrote none |
| The log names `SecItemCopyMatching` | iOS writes the name of the call, not the value |
| New files under `assets/composeResources/` in the APK | They are the icons, the font and the texts that were Android resources before |
| `androidx.room` and `androidx.room3` each bring a service | Both are closed, and both were there in Milestone 4 |
| Four open components on Android | `MainActivity` starts the app. Only the system or `adb` may call the other three (`BIND_JOB_SERVICE`, `DUMP`) |

## Notes

### Note 1 (new): the camera class of iOS in the app

- **What:** the app links `AVFoundation` and names `AVCaptureDevice` and `defaultDeviceWithMediaType:` (`s15`). The code is `CaptureDeviceAvailabilityObserver` of Compose, which can tell a layout whether a camera or a microphone is there. No code of ours asks for it, and `Info.plist` has no text for the camera.
- **No risk for the user:** the app does not ask for the camera. No call to `AVCapture` and no question for a permission was in the log (`s09`). The call to ask for access is not in the app.
- **Why it matters:** the App Store reads which names an app uses, and it can ask for a text for the camera, or refuse the upload. This is general knowledge. It was not tried.
- **To do:** watch for it at the first upload. Until then, add no text for the camera, because the app does not use it.

### Note 2 (carried): the picture of the last screen

- **Seen again:** with the collection "Zantrimop" open, iOS saved a readable picture with this name in `Library/SplashBoard/Snapshots/` (`screens/ios-snapshot-1.png`). The database is encrypted, this picture is not.
- **Who could read it:** somebody who can read the container of the app. On a real iPhone the sandbox and the passcode stand before that. This was not tested.
- **To do:** `docs/motif.md` has the decision in the line of Milestone 7.

### Note 3 (carried): the privacy manifest

- The app and the model engine have none. SQLCipher has its own.
- **New detail:** Apple asks for a reason for some functions. The app names two kinds of them, the free space (`NSFileSystemFreeSize`) and the times of files (`stat`, `fstat`, `lstat`). The engine names the second kind (`s15`). That Apple asks for these is general knowledge.
- **To do:** it is under "After Milestone 5" in `parts.md`. The page "Licenses" and the signature of the engine are there too.

### Note 4: ways past the new rules

The patterns of the rules were tried on made-up lines, outside the project (`s16`). None of these is in the code.

| Line | Found? | In a document? |
|---|---|---|
| A key that names only another key type, such as `data object Planted : DetailFamilyNavKey` | No | **No** |
| `Intent("android.intent.action.SEND")`, the text of an action in quotes | No | In the plan, step 4. The known gaps don't name it |
| A link as Markdown in a `Text` of SwiftUI | No | Yes, in the known gaps |

The first could stop the iOS app when it saves the back stack, but no key of today is built that way. **To do:** name the first two in the known gaps, or widen the rules when they are changed again.

### Note 5 (carried): the fake key

The APK is signed with the public key in `app/keystore/`. Anyone can sign a build with it that goes over an installed one and reads its data. Replace it before the app is given to anybody (Milestone 12).

## 1. What changed in part 8

| Change | Security |
|---|---|
| 8b and 8f: rules and tests | No code of the app. What they do is in section 7 |
| 8b: Gradle gets 6 GB | No effect on the app |
| 8c: the digits of the phone in 8 texts | Only a number is written in another way. No new data, no log line |
| 8d: the icon | One picture of 1024 x 1024 without transparency. Its metadata holds only its size and color |
| Data, database, connection, start of the app, versions of libraries | No file changed since the test of part 7, by `git diff` |

**The repository:** 9 commits. Their added lines and messages hold no home folder, device id, mail address, key or name of a person.

## 2. The app for the iPhone

The command of `conventions.md`, exactly as written, after `./gradlew clean` and without `iosApp/build` (`final/iphone-build.txt`, summary in `s02`).

| What | Result |
|---|---|
| Exit code, time | 0, **249 seconds** |
| "heap space" in the output | **0 lines** |
| What Gradle did | 248 tasks: 211 ran, 20 came from its build cache, 17 were up to date. The 20 are compiled Kotlin code of the modules. `clean` does not empty that cache. The link of the app, which needs the memory, did run |
| Size | **107,836,951 bytes** in 57 files, **32,704,685 as a zip** |
| Kind | `arm64` only, for iOS 18.0 and newer |
| Icon | "AppIcon" for iPhone and iPad in `Assets.car`, and named in `Info.plist` |
| Signature, entitlements | Not signed, as the command says. No entitlement, no profile, no team. Only SQLCipher has the signature of its maker |
| `Info.plist` | No address type, no exception for `http`, no background mode, no file sharing, no permission text, no name of a person |
| Frameworks | Two, `CLiteRTLM` and `SQLCipher`. Both binaries are byte for byte the ones in the pinned folders, and the sums of both folders are the pinned ones |
| Headers | 10 of the engine and 2 of SQLCipher, 0.95 MB. Each framework also has a `module.modulemap` |
| Paths of the computer | **7 before `strip`,** all in the symbol table. **0 after it,** on a copy. The name of the user is not there either. Texts of Kotlin, which are stored in another form, hold none |
| Keys, test code | None |
| Addresses of the app's own code | Only `https://huggingface.co`. The others are in messages of libraries, fonts and file formats |

**The test screen:** its texts and class names are in the app. The value that shows its button is `Platform.isDebugBinary`, which is false in a release build. In the release app on the simulator the button was not in Feed, Detail or Settings.

## 3. The Keychain, the files and the backup

The release app ran on the simulator (`s08`). The first walk went through "Choose a model", Feed, Detail, Library, a new collection, the sheet, Settings, Appearance and "AI models". The second one picked "Dark" and made a second collection. The key was read with a debugger at the call of `sqlite3_key`, used for the searches, and deleted.

| What | Result |
|---|---|
| Keychain | One item, `pdmn = cku`, `sync = 0`: only on this device, after the first unlock, not in iCloud. A new start did not change it |
| `motif.db` | No plain header. `sqlite3` says "file is not a database" |
| `motif.db-wal` with 123,632 and with 12,392 bytes | No hit in the search below |
| Search of all files of the container, after both walks | **No hit** for the key in five forms, the two typed names, two titles, the prompt, `CREATE TABLE`, the plain header or a nav key. A control file was found |
| DataStore | `models.preferences_pb` holds `choice_answered`, `settings.preferences_pb` holds `mode DARK`. Nothing private |
| Flag against the backup | On `database`, `datastore` and `models`. A real backup was not made |
| Saved states | Three files with ids of the window. No nav key and no text |
| Pictures of the app | Note 2 |
| Cookies, stores of the network, `Documents`, `tmp` | Not there or empty |
| Clipboard | 614 bytes after the tap on Copy. When the app reads it was shown in part 6, and `DetailRulesTest` holds it |

The folder `benchmarks` and the cache of the engine were not made, because no model ran. Part 7 looked at them.

## 4. The network

- **In both walks** no internet socket in 98 samples, one each second (`s10`). The log of the app names no host and no connection (`s09`).
- **The app takes no address from outside:** two made-up address types were refused by iOS (`s11`).
- **By reading:** the two transfer classes and `models.json` did not change since part 7. The address is fixed, each model has a fixed commit, and the SHA-256 decides. iOS refuses plain `http`, because there is no exception.
- **Carried from the final test of part 7:** one real download. Only port 443, no signed address in the log, no socket after the end, the right SHA-256.

## 5. The log

The log of the whole simulator at the level "debug", from before the start of the app (`s09`).

| Walk | Lines | About the app | From the app's own code or its two libraries |
|---|---|---|---|
| First | 974,828 | 9,034 | **0** |
| Second | 265,757 | 11,244 | **0** |

The lines about the app come from iOS. None holds a typed name, a title, the prompt, a nav key, the path of the database or the key. With a model the app writes "Model loaded" and "Model closed" with the name of the model. Part 7 showed that.

## 6. Android

One `./gradlew assembleRelease` (`s06`, `s07`). It took 12 seconds, and 197 of 713 tasks came from the build cache.

| What | Now | Compared with Milestone 4 |
|---|---|---|
| Size | **77,308,106 bytes** | 77,238,791 |
| SHA-256 | `788f8dbaecc974b7cc5a6fdbe0a0030c34fa3942bd96960ae32041d11e627782` | |
| Permissions | 8: network, network state, two for the download in front, notifications, wake lock, start of the phone, and one of AndroidX | Equal |
| Manifest | `AndroidContextProvider` of Compose resources is new, `exported=false` | Else equal, without the numbers of resources |
| Open parts | 4, as above | Equal |
| Backup | `allowBackup=false`. All five folders are left out of the cloud and of a move to a new phone | Equal |
| Network rules | No exception for `http`. The only address of the app is `https://huggingface.co/` | Equal |
| Debuggable, test code, paths of the computer | None | Equal |
| Signer | The public fake key, note 5 | Equal |
| Native libraries | Same checksums | Equal |

**Release lint** has no security finding. `./gradlew lint` of the whole project passes, also after the last test change of 8f (`s12`, `s13`). It has 8 warnings, all about newer versions.

## 7. The new rules and the libraries

**Do the rules do what `conventions.md` says?** Yes, within note 4. By reading, and with one clean run: 167 architecture tests, 0 failed.

| Claim | Result |
|---|---|
| A nav key ends in `NavKey` and is in the `api` of a feature | Checked, note 4 |
| No later definition with `rememberKoinModules` | Checked |
| No text of Compose resources holds `%d` | Checked, `%s` without a number too |
| No code opens an address or shares a text | Checked by names, note 4. A search of the tester finds none in the project |
| Only a debug build shows the test screen, and only Feed opens it | Checked in both start files and in Feed. The value has to be passed by its name, or the list no longer fits and the rule fails |
| No test checks the icon | True |

**Libraries,** asked at osv.dev on 29 December 2026: 271 of the Android release and 172 of the iPhone framework, as many as in part 7. No known flaw in all 377. As a control, `guava` 30.0 gives three (`s14`). The model engine and SQLCipher are not on Maven. Their versions did not change, and their flaws were looked up in part 4.

## Points of earlier reports

Closed points without a rest are in one row for each part.

| Point | State today |
|---|---|
| **Milestone 4:** the fake key, and what a build signed with it can open | Open, Milestone 12, note 5 |
| Milestone 4: a design stays in the database after "Remove from saved" | Open, Milestone 6 deletes it after 30 days (`docs/motif.md`) |
| Milestone 4: StrongBox ran on no device | Open, a known gap |
| **Part 1:** notes 2 to 5 | Closed. The line in `MainActivity` that empties the extras is there |
| Part 1, note 1: a second definition in one module file wins silently | Open, a blind spot that was accepted. `allowOverride(false)` and the rule against later definitions hold the rest |
| Part 1: no test holds that DataStore is one instance | Not checked again. Low |
| Part 1, note 7: sentences in documents | The words of T-28 are corrected. The others were not read again |
| **Part 2:** notes 1, 2, 4 and 5 | Closed |
| Part 2, note 3: the name check is slow for a very long name | Known gap. The field takes 30 characters, also for a paste (part 6) |
| Part 2: what iOS keeps of states and pictures | Looked at again, section 3 and note 2 |
| **Part 3:** notes 1, 2, 5, 6 and 8 | Closed |
| Part 3, note 3: rare ways to connect | Open. Swift still has one file, and it opens no connection |
| Part 3, note 4: a prompt that is too long, and no raw reason on a screen | Open, Milestone 7. No text of a user reaches the engine |
| Part 3: licence notices, privacy manifest, signature of the engine | Open, "After Milestone 5", note 3 |
| **Part 4:** notes 1, 2 and 3 | Closed by rules |
| Part 4, note 4: a damaged Keychain item outlives the app | Known gap. "Start fresh" repairs it (part 5) |
| Part 4, note 5: SQLCipher logs three lines after a wrong key | Accepted. They hold no key and no data |
| **Part 5:** notes 1, 3, 4 and 5 | Closed |
| Part 5, note 2, and part 6, note 1: the picture of the last screen | Open, Milestone 7, note 2 |
| **Part 6:** notes 2 and 3 | Closed |
| **Part 7,** problem 1: lint crashed | Closed. Lint passes |
| Part 7, note 1: the test screen in a release | Closed by two rules, and by a look at the release app |
| Part 7, note 2: ways past the rules | Closed for four of the six rows. A name such as `…Holder`, and `puts` or `System.out.append`, are known gaps |
| Part 7, note 3: the real server | Closed by the final test of part 7 |
| Part 7: the build for the iPhone, and the memory of Gradle | Closed, section 2 |
| **Probe of part 8:** the engine ends the app when its cache has no room | Open, Milestone 7. No user can load a model in a release app today. No data is lost by it, by the probe |
| Parts 3 to 7: a locked phone, a real backup, a signed build, mobile data | Open, "After Milestone 5" |

## Checks

| Check | Result | How it was checked |
|---|---|---|
| Secrets | PASS, note 5 | Sections 1, 2 and 6 |
| Logs, crash reports, analytics | PASS | Section 5. The app has no crash report service and no analytics |
| Stored data, backup | PASS, note 2 | Sections 3 and 6. A real backup is NOT RUN |
| Network | PASS | Section 4 |
| Open doors | PASS | Sections 4 and 6 |
| Input from outside | PASS | By reading, and `s11` |
| Permissions | PASS, note 1 | Sections 2 and 6 |
| Libraries | PASS | Section 7 |
| Release build | PASS, notes 3 and 5 | Sections 2 and 6 |
| Own encryption | PASS | The code did not change. Section 3 |
| Architecture rules, lint | PASS, note 4 | Sections 6 and 7 |
| WebView, login, biometrics, ads | Doesn't apply | The app has none |

## Not covered

- **A real iPhone:** a locked phone, a backup and its restore, mobile data, and an app that is signed for a phone. For the first signed build.
- **The build for the iPhone was read, not started.** The app that ran was the release build for the simulator, from the same code.
- **A build without the cache of Gradle.** With an empty cache it takes longer.
- **A download and a run of a model** in this part. Part 7 did both, and the code is the same.
- **The Android app on a device.** The APK was read, not started. The final test starts it.
- **The error screen, two windows, and when the app reads the clipboard.** Parts 5 and 6 showed them.
- **The upload to the store,** so also notes 1 and 3.
- **The source code of the libraries.** Flaws that nobody reported would not be seen.
- This finds common mistakes. It is not a penetration test.

## State left

- The project: only this report is new. No code was changed.
- The simulator is deleted, and none is booted. The key, the copies of the container and the full logs are deleted. One full log had 243 MB for some minutes, more than the 200 MB that were allowed.
- `iosApp/build` holds the two new release builds, and the APK is in `app/build/outputs/apk/release/`.
- The `iosApp/build` from before is in `build/security/old/iosApp-build`. It was moved and not deleted.

## Evidence

In `docs/features/milestone-5-ios-app/evidence/part-8/`, git-ignored.

| File | What |
|---|---|
| `final/iphone-build.txt` | The whole output of the build for the iPhone |
| `security/s01-clean.txt`, `s02-iphone-build-summary.txt` | The clean state, and the numbers of that build |
| `s03-simulator-release-build.txt` | The release build for the simulator |
| `s04-iphone-app.txt`, `s05-iphone-strings.txt` | The app for the iPhone: files, `Info.plist`, signature, icon, paths, texts |
| `s06-assemble-release.txt`, `s07-*.txt` | The APK and the two manifests |
| `s08-container.txt` | Files, flags and the search. The Keychain item was printed on the screen only, and its values are in section 3 |
| `s09-log.txt`, `log-*-app-lines.txt.gz` | The log |
| `s10-*.txt`, `sockets-*.txt`, `s11-addresses.txt` | The first walk, the sockets, the made-up addresses |
| `s12-*.txt`, `s13-lint-all.txt` | Rules and lint |
| `s14-libraries.txt` | The libraries and the answer of osv.dev |
| `s15-camera-and-store.txt`, `s16-rule-patterns.txt` | Notes 1, 3 and 4 |
| `screens/` | 8 pictures of the walk and the picture that iOS keeps |
| `scripts/` | The two flows and the searches |

## Questions for the developer

None.
