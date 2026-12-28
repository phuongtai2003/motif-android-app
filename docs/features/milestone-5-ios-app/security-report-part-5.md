# Milestone 5, part 5: security report (Feed and Detail on the simulator)

28 December 2026. Code: `milestone-5/5m-part-5-reports` (commit `14f9ba27`), compared with `a5006111`, the state before pull request #235.
Device: one iPhone 18 Pro simulator with iOS 27.3 that the tester made for this and deleted. No Android device and no real phone was used.

Security tester: Claude (Opus), did not build the part. File names such as `s05` are the saved outputs, listed at the end. Each result says whether it comes from a run of the tester, from the builders' evidence or from reading only.

## Verdict

**Ready.** 0 must fix, 0 should fix, 6 notes. None has to be fixed before the part is done.

- **The passphrase is only in the Keychain.** The real key of the unchanged app was read with a debugger and then searched for. It is in no file of the app and in no log line.
- **The error screen deletes nothing** before the user confirms "Start fresh". After it, the old database and the old key are gone.
- **The clipboard** is empty until the tap on Copy, and then holds only the prompt.
- **The app writes no prompt and no design name to the log.**
- **The new libraries have no known flaw,** on both platforms.
- **The Android release** has the same permissions, signer and native libraries. Its manifest has one new entry, which is harmless (note 1).

| # | Note | What to do, and when |
|---|---|---|
| 1 | The Android manifest has a new provider that no document names | Name it in the plan. No code |
| 2 | iOS keeps a picture of the last screen, readable, in the container | Decide in the part that brings the user's own texts |
| 3 | With two windows on an iPad, "Start fresh" could run while the database is open | Before the iPad work of part 6 |
| 4 | A log line in Feed or Detail is not found by a rule | Widen the rule, in part 6 at the latest |
| 5 | Three smaller gaps in the rules | With note 4 |
| 6 | The Android release is signed with the public fake key | Carried. Milestone 12 |

## What needs protecting

- **The saved designs, their prompts and the passphrase.** Today they come from samples and from values that the user changes. The user's own texts come later.
- **Kept:** `database/`, `datastore/` and the Keychain item. New in this part: the pictures and saved states that iOS writes.
- **Out:** the prompt, over the clipboard, after a tap.

## Problems

**None found.**

### What looked risky but isn't

| What | Why it is no problem |
|---|---|
| Prompts and design names are in the log of the simulator | `testmanagerd` wrote them all, the test service that Maestro uses. The app wrote none (`s04`) |
| The app imports `NSLog` and `os_log` | The model engine and Compose use them. 23,807 lines of the app held no private data |
| `Library/Saved Application State/` | It holds only the ids of the window. No nav key, no design. After a restart the app shows Feed |
| A design id in a nav key | No address reaches the app: no URL type, no `onOpenURL` |
| `PlainTextClip` on Android | The same call and the same label as before, only in another file |
| `start-fresh-ios.yaml` removes saved designs | It needs the error screen, and the script works only on a simulator that it makes itself |

## Notes

### Note 1: a new provider in the Android manifest

- **What:** `org.jetbrains.compose.resources.AndroidContextProvider`, from `components-resources`. It is the only difference in the manifest (`s07`). The plan names the library, but not this entry, and the builders compared only the permissions.
- **Why it is harmless:** `exported=false`. By reading its bytecode, it only keeps the context of the app. A query gives nothing back, and it changes nothing.
- **To do:** one line in the plan, so that the next comparison does not stop at it.

### Note 2: the picture of the last screen

- **What:** when the app goes to the background, iOS saves a picture of the screen in `Library/SplashBoard/Snapshots/`. With Detail open it shows the title, the design and the first lines of the prompt (`s03`). The database is encrypted, this picture is not. "Start fresh" does not delete it.
- **Who could read it:** somebody who can read the container of the app. On a real iPhone the sandbox and the passcode stand before that. This was not tested.
- **Today** the picture holds a sample design. **To do:** when the user can type an own text (Create), decide whether the app covers its screen before it goes to the background.

### Note 3: "Start fresh" with two windows

- **What:** the app supports iPad and several windows (`UIApplicationSupportsMultipleScenes = true` in the finished app). The plan says that "Start fresh" runs only while the database is closed. `MainViewModel.canRequestStorage()` checks that for its own window only.
- **How it could go wrong** (by reading, not tried): two windows show the error screen. "Start fresh" in the first opens a new database. "Start fresh" in the second deletes that database while it is open. What the user saves after that is lost at the next start.
- **How likely:** very low. It needs an unreadable database, two windows and two confirmed questions. Nobody else can cause it.
- **Fix:** switch several windows off, or let `EncryptedDesignStorage.startFresh()` refuse when the database was opened already.

### Note 4: log lines in the shared screens

`println(prompt)` in a file of `:feature:detail:impl` passed all rules (`s06`). `DatabaseRulesTest` looks for log lines only in `:core:database`, in `:shared` and in Swift. The texts now pass through Feed and Detail, and on Android such a line goes to the system log. Today there is no such line. **Fix:** let the rule also read the `impl` modules of the features, `:core:ui` and `:core:render`.

### Note 5: three smaller gaps in the rules

All three were planted and not found (`s06`). None is in the code today.

| Planted | What it would do |
|---|---|
| `printLogger(...)` in place of `allowOverride(false)` in `MotifApplication.ios.kt` | Koin would log the names of its classes, and one definition could silently replace another. Two earlier reports ask for both settings |
| A nav key imported with `as` | The app would stop when iOS saves the back stack |
| Reading the clipboard in `MainViewController.ios.kt` | The file may name all of `platform.UIKit`. Allow only `UIViewController` and `UIUserInterfaceStyle` |

### Note 6 (carried): the fake key

The release APK is signed with the public key in `app/keystore/`. Replace it before the app is given to anybody (milestone 12).

## Points of earlier reports

| Point | Answer |
|---|---|
| Parts 1 and 2: `allowOverride(false)` and no logger on iOS | Done, by reading `MotifApplication.ios.kt`. No rule holds it, note 5 |
| Part 1: the line in `MainActivity` stays | Done. The diff of the file is one import |
| Parts 1 and 2: no start address reaches a nav key | Done. Planted addresses in Swift and in a property list are found |
| Part 1: Koin parameters only with an own type | Done, by reading. No new parameter |
| Part 2: ask OSV about Compose Multiplatform | Done, section 1 |
| Part 2: what iOS keeps of states and pictures | Answered, section 2 and note 2 |
| Part 4, notes 1 and 3: the plain database and the Keychain settings | The rules are in `DatabaseRulesTest`, and pass |
| Part 4, note 2: a log rule for `:shared` and Swift | Done. Planted lines in both are found. The features are missing, note 4 |
| Part 4, note 4: "Start fresh" on the error screen | Done, section 3 |
| Part 4: close the database before "Start fresh" | True for one window, not for two, note 3 |
| Part 4: the start text goes | Done. `SharedCodeProof` and the temporary Koin are gone, also from the finished app |

## 1. Libraries

Asked by the tester at osv.dev, with the libraries that Gradle resolves now (`s01`).

| What | Result |
|---|---|
| Android release | 256 libraries, 242 before the part. None is gone |
| iPhone framework | 164 libraries |
| Known flaws | None in all 363. As a control, `guava` 30.0 gives three |
| The new ones on Android | 13 of JetBrains, all in the plan, and `androidx.compose.ui:ui-tooling-preview` 1.13.1. The builders' list of 5b shows the last one before the part only as a constraint |
| Build tools | Not asked again. The builders found six older ones with known flaws. None of these versions is in the app |

SQLCipher, the model engine and the sources of the libraries did not change.

## 2. Files, log and clipboard on iOS

Run by the tester with the unchanged debug app. The key was read at the call of `sqlite3_key` and deleted after the test.

| What | Result |
|---|---|
| All 21 files of the container, app in the background on Detail | No hit for the key in five forms, a title, the prompt, `CREATE TABLE`, the plain header or a nav key. A control file was found (`s03`) |
| The same after "Start fresh" | No hit for the old key |
| Log of the whole simulator, 605,623 lines, 23,807 of the app | The key is in none. The app wrote no prompt and none of the ten titles (`s04`) |
| Keychain | One item, `pdmn = cku`, `sync = 0`: it stays on this device and out of iCloud |
| Clipboard | 0 bytes with Detail open and a design saved. 596 characters after Copy, equal to a prompt of `sample-prompts.md` |
| Backup | `database`, `datastore` and `models` carry the flag that keeps them out |

The log covers opening, saving, copying, `shuffle.yaml`, the error screen and "Start fresh".

## 3. The error screen

Run by the tester: the Keychain of the own simulator was reset (`s05`).

| Step | Result |
|---|---|
| "Try again", then "Start fresh" and Cancel, then the app ended with the question open | Still the error screen. All 14 files keep their SHA-256, the caches of iOS left out. No new Keychain item |
| "Start fresh" confirmed | A new `motif.db`, `-wal` and `-shm`, and a new Keychain item. No other file changed. Feed shows the samples, and the save mark from before is gone |

The builders' run of `scripts/ios_error_screen.sh` shows the same with 15 files, and Feed with 10 designs after a restart. By reading, the script resets only the Keychain of the simulator that it made.

## 4. The rules

Run by the tester with 10 planted faults, without the build cache (`s06`).

- **Found, 6 files with 7 broken rules:** a log line in `:shared`, a log line and a start address in Swift, an address type in a second property list, an import of `:shared` in a feature, a nav key that iOS can't save, and UIKit in a feature.
- **Not found, 4:** notes 4 and 5.
- On the clean code all 139 rules pass.

## 5. The finished apps

| What | iPhone release, not signed (`s08`) | Android release (`s07`) |
|---|---|---|
| Built by | The tester | The builders. The APK in the worktree was read |
| Open doors | No URL type, no file sharing, no exception for `http`, no background mode | One new provider, note 1 |
| Permissions | Asks for none | The same as before |
| SQLite | All 24 functions come from SQLCipher | `libsqlcipher.so`, as before |
| Libraries inside | SQLCipher and the engine equal the pinned ones | Native libraries equal |
| Test code, paths of the Mac | None | None |
| New files | Texts, icons and font under `compose-resources/` | The same under `assets/composeResources/`. All texts were read: only words of the screens |

The Android release was compared with an APK of part 2, because none of part 4 is kept.

**Not about security:** the iPhone release was built for the first time in this part. Gradle warned that it ran out of heap while linking, and still passed after 4 min 22 s.

## 6. The repository

40 commits and 3,753 added lines: no home folder, device id, mail address, team, key or signing name (`s02`). The 109 new pictures hold no text in their metadata. The project file has one new setting, `INFOPLIST_FILE`, and `Info.plist` one key.

## Checks

| Check | Result | How it was checked |
|---|---|---|
| Secrets | PASS | Sections 5 and 6 |
| Logs, crash reports, analytics | PASS, note 4 | Section 2 |
| Stored data, backup | PASS, note 2 | Sections 2 and 3 |
| Network | PASS | The part adds no connection. The network rules pass |
| Open doors | PASS, note 1 | Section 5 |
| Input from outside | PASS | No address, and the app never reads the clipboard |
| Permissions | PASS | Section 5 |
| Libraries | PASS | Section 1 |
| Release build | PASS, note 6 | Section 5 |
| Own encryption | PASS | Not changed. The Keychain item was looked at again |
| Architecture rules | PASS on the project, notes 4 and 5 | Section 4 |
| Release lint | NOT RUN | The lint reports of the builders' `check` hold no security finding |
| WebView, login, biometrics, ads | Doesn't apply | The part has none |

## For later parts

- **Part 6:** note 3 before the iPad, and notes 4 and 5. The name of a collection is the first text that the user types on iOS. Search for it in the log, the saved states and the pictures.
- **Create:** note 2.
- **Before the app is given to anybody:** the licence notices, the privacy manifest of the app, and note 6.
- **The first signed build on a phone:** the Keychain and the pictures of iOS while the phone is locked, a backup, and the memory of Gradle for the release.

## Not covered

- **A real iPhone:** a locked phone, file protection, a backup and its restore.
- **Two windows on an iPad.** Note 3 comes from reading.
- **The clipboard on other devices.** iOS can share it with the user's other devices. That was not tried.
- **The keyboard of iOS** in the hex field, and what it learns.
- **Android on a device.** Only the finished APK was read.
- **The source code of the new libraries.** Flaws that nobody reported would not be seen.
- This finds common mistakes. It is not a penetration test.

## State left

- The project: only this report is new. The planted files are gone.
- The simulator and `build/security-tmp/` are deleted. No other simulator and no Android device was started or changed.
- `iosApp/build/` holds a newer debug build of the same code.

## Evidence

In `docs/features/milestone-5-ios-app/evidence/part-5/security/`, git-ignored.

| File | What |
|---|---|
| `s01-libraries.txt` | Libraries and the OSV answers |
| `s02-repository.txt` | The search of the commits |
| `s03-container.txt`, `s03-clipboard.txt`, `s03-ios-snapshot-of-detail.png`, `s03-after-restart.png` | Files of the app, the clipboard, the picture that iOS keeps, the restart |
| `s04-log.txt` | The log |
| `s05-error-screen.txt`, `s05-after-start-fresh.png` | The error screen and "Start fresh" |
| `s06-rules.txt` | The planted faults that were found |
| `s07-android-apk.txt`, `s08-ios-release.txt` | The finished apps |
| `scripts/` | The searches |

## Questions for the developer

None.
