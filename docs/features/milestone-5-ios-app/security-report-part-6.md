# Milestone 5, part 6: security report (Library, collections, panes and sheets on iOS)

28 December 2026. Code: `milestone-5/6k-part-6-reports` (commit `6e1ae4c2`), compared with `e97b9f34`, the state before part 6.
Devices: one iPhone 18 Pro and one iPad Pro 13-inch (M5) simulator with iOS 27.3, which the tester made for this and deleted. No Android device and no real phone was used.

Security tester: Claude (Opus), did not build the part. File names such as `r05` are the saved outputs, listed at the end. Each result comes from a run of the tester, unless it says "by reading" or "builders".

## Verdict

**Ready.** 0 must fix, 0 should fix, 4 notes. None has to be fixed before the part is done.

- **A typed collection name is in no file as text and in no log line of the app.** The only place outside the encrypted database is the picture that iOS keeps of the last screen (note 1).
- **The app reads the clipboard only when the user taps Paste.** Before that it only asks whether there is a text.
- **"Start fresh" in a second window deletes nothing.** Tried on the iPad with two real windows.
- **The new libraries have no known flaw,** on both platforms.
- **The Android release** has the same manifest, permissions, signer and native libraries as after part 5.
- **The rules of steps 10, 14 and 15** find every planted fault that they are meant to find.

| # | Note | Severity | What to do, and when |
|---|---|---|---|
| 1 | The picture of the last screen shows a collection name, also one that was typed and not saved | Low | Known, decision 9. Decide in the part with typed requests |
| 2 | A log line outside the screens is not found by a rule | Low | Widen the rule, in part 7 |
| 3 | Three smaller gaps in the rules | Low | With note 2 |
| 4 | The Android release is signed with the public fake key | Carried | Milestone 12 |

## What needs protecting

- **New: the name of a collection,** the first text that users type on iOS. It comes in by the keyboard or by Paste, and is kept in the encrypted database.
- **As before:** the saved designs, their prompts and the passphrase of the database.
- **Out:** nothing new. The part adds no connection, no share and no export.

## Problems

**None found.**

### What looked risky but isn't

| What | Why it is no problem |
|---|---|
| The typed names are in the log of the simulator | `testmanagerd` and the driver of Maestro wrote them, the test tools. The keyboard process `kbd` wrote "umbra" and "umbrage" as word suggestions, a detail of iOS. The app wrote none (`r04`) |
| The app touches the clipboard when the name field gets the focus | Compose asks only `numberOfItems` and `hasStrings`, to know whether to offer Paste. The text is not read (`r05`) |
| The typed name is in `rememberSaveable` | On iOS it did not reach a file. On Android the code did this before the part too |
| Four open components in the Android manifest | `MainActivity` is the start of the app. The other three are from libraries, and only the system or `adb` may call them (`BIND_JOB_SERVICE`, `DUMP`). None is new |
| `UIApplicationSupportsMultipleScenes` stays on | "Start fresh" is guarded in the storage now, section 3 |

## Notes

### Note 1: the picture of the last screen holds a name

- **What:** when the app goes to the background, iOS saves a picture of the screen in `Library/SplashBoard/Snapshots/`, not encrypted. With a collection open it shows its name. With the dialog open it shows the typed name, which was never saved (`r03-ios-snapshot-1-type.png`, `r03-ios-snapshot-2-create.png`).
- **How long:** in this test the next picture replaced it. After Detail went to the background, only the picture of Detail was left.
- **Who could read it:** somebody who can read the container of the app. On a real iPhone the sandbox and the passcode stand before that. This was not tested.
- **To do:** nothing now. The developer approved decision 9 of the plan. The part with typed requests decides whether the app covers its screen.

### Note 2: log lines outside the screens

- **What:** the rule of step 14 reads the features, `:core:ui` and `:core:render`, as planned. A planted `println(name)` passed all rules in `:data:design`, `:domain:design`, `:app` and `:core:designsystem` (`r08`).
- **Why it matters:** each collection name passes through `:data:design` and `:domain:design`. On Android such a line goes to the system log.
- **Today** no such line is in the code. The only log lines of the project are in the two `LiteRtModelEngine` files and name only the model.
- **Fix:** let the rule read all production code and allow only the two `LiteRtModelEngine` files. The place is `screenCode` in `DatabaseRulesTest.kt`.

### Note 3: three smaller gaps in the rules

All were planted and not found (`r08`). None is in the code today.

| Planted | What it would do |
|---|---|
| `LocalClipboard.current.getClipEntry()` when a screen of library opens | The app would read the clipboard without a tap. The rule of step 15 knows only UIKit, and Compose has its own way. Allow only `setClipEntry` |
| A nav key by its full name, or by `import ...settings.api.*` | The rule for `NavKeys.ios.kt` misses it, and the iOS app would stop when it saves the back stack |
| `allowOverride(true)` in `MotifApplication.kt` of `:app` | The new rule reads only the start on iOS. On Android one definition could replace another without a word |

### Note 4 (carried): the fake key

The release APK is signed with the public key in `app/keystore/`. Replace it before the app is given to anybody (milestone 12).

## Points of earlier reports

| Point | Answer |
|---|---|
| Part 5, note 1: the new provider | Still the only one, and named in the plan. The manifest did not change |
| Note 2: the picture of the last screen | Answered for names, note 1 |
| Note 3: "Start fresh" with two windows | Closed, section 3 |
| Note 4: log lines in the features | Closed for the screens. The rest is note 2 |
| Note 5: Koin logger, nav key with `as`, clipboard in `MainViewController.ios.kt` | Closed, all three are found. What is left is note 3 |
| Note 6: the fake key | Carried, note 4 |
| Search for a collection name on iOS | Done, section 2 |
| Part 2, note 3: the limit of 30, also pasted | Builders: a paste of 100 characters left "Jazz" and "4/30" (`6h/paste-100.txt`, read) |

## 1. Libraries

Asked by the tester at osv.dev, with the libraries that Gradle resolves now (`r01`).

| What | Result |
|---|---|
| Android release | 271 libraries, 258 before the part. 13 are new, none is gone, and the two `savedstate` wrappers went from 1.3.6 to 1.4.0. The list equals the builders' list of 6d |
| iPhone framework | 172 libraries, 164 in part 5 |
| Known flaws | None in all 377. As a control, `guava` 30.0 gives three |
| The builders' answers of 6d | Good: 15 questions, no flaw, and their control was found. They did not ask about the iPhone variants, so the tester did |

SQLCipher, the model engine and their pinned sums did not change.

## 2. A typed name on iOS

Run by the tester with the unchanged debug app and two rare names: one typed and never saved, one saved with a design in it. The app went to the background in the dialog, in the collection and in Detail, and was then restarted.

| What | Result |
|---|---|
| All 21 files of the container, after each of the four steps | No hit for the names in three encodings, for `CREATE TABLE`, the plain header or a nav key (`r03-container.txt`) |
| `Library/Saved Application State/` | Three files with ids of the window. No nav key, no name (`r03-saved-state.txt`). After a restart the app shows Feed |
| `Library/SplashBoard/Snapshots/` | The name can be read in the picture, note 1 |
| The whole data folder of the simulator, 8,426 files | The names are only in the log file of the simulator. The keyboard kept none (`r03-whole-simulator.txt`) |
| Log of the whole simulator, 1,036,288 lines, 39,807 of the app | The app wrote no name, no design title and no nav key (`r04`) |
| Saved back stack | Ids only. The nav keys of library hold a `DesignId`, a `CollectionId` or nothing, by reading. The architecture rule for texts in nav keys passes |
| Clipboard | With a debugger on every read of `UIPasteboard`: the text was read once, called by `paste` after the tap on Paste. Not at the start, not while typing, not after a return to the app (`r05`) |

## 3. "Start fresh" after the storage opened

- **By test:** the three tests of `EncryptedDesignStorageTest` about it pass, on the computer and on the iOS simulator. The builders saved that the two new ones failed first (`6e/step11-fail-first.txt`, read).
- **With two windows on the iPad** (`r06`): the Keychain of the own simulator was reset. The second window was opened with a debugger, by the call that iOS has for it.

| Step | Result |
|---|---|
| Both windows show the error screen | The old `motif.db` |
| "Start fresh" confirmed in window 2, then a design saved | A new `motif.db`, with another inode and time |
| "Start fresh" confirmed in window 1 | The same file, inode and time. Window 1 shows Feed with the save mark from window 2 |
| Restart | The design is still in "Saved" |

**Not about security:** window 1 still asks "Remove all saved designs? This can't be undone." and then removes nothing. That is harmless and very rare.

## 4. The rules

Run by the tester with own planted faults, without the build cache (`r08`).

- **Found, 10 planted faults by 11 rules:** a log line in library, in the renderer (`NSLog`) and in Settings (`Log.d`). The navigation suite, a pane library with its opt-in, and `ModalBottomSheet` in `:app`. A pane library in a second file of `:shared`. A nav key with `as`. A logger beside `allowOverride(false)`. `UIDevice` in `MainViewController.ios.kt`, and `UIPasteboard` in another file of `:shared`.
- **Not found, 8:** notes 2 and 3.
- On the clean code all 148 rules pass.

## 5. The finished apps

| What | Android release (`r07`) | iOS debug app (`r10`) |
|---|---|---|
| Built by | The tester: `assembleRelease` passed in 55 s (`end-of-part/assembleRelease.txt`) | The tester |
| Compared with | The APK of part 5 | The sources: `Info.plist` and the project file did not change |
| Manifest or property list | Equal | No URL type, no file sharing, no exception for `http`, no background mode |
| Permissions | Equal | Asks for none |
| Signer, native libraries | Equal | `cipher/`, `engine/` and their sums did not change, by the diff |
| New files | The texts of library, under `assets/composeResources/` | |
| Debuggable, test servers, paths of the Mac | None | Not looked at, it is a debug build |

Release lint shows no security finding (`r09`).

SHA-256 of the APK: `dc9097bf471a0f55c7d7414205db6d7ff8c6c8487c7a6cb3570a1a6987e2d532`.

## 6. The repository

21 commits and 2,396 added lines: no home folder, device id, mail address, key, team or signing name (`r02`). The 80 new pictures hold only their size in their metadata.

## Checks

| Check | Result | How it was checked |
|---|---|---|
| Secrets | PASS, note 4 | Sections 5 and 6 |
| Logs, crash reports, analytics | PASS, note 2 | Section 2 |
| Stored data, backup | PASS, note 1 | Sections 2 and 3. Android: `allowBackup` is off, as before |
| Network | PASS | The part adds no connection. The network rules pass |
| Open doors | PASS | Section 5 |
| Input from outside | PASS | No start address. The clipboard is read only at Paste |
| Permissions | PASS | Section 5 |
| Libraries | PASS | Section 1 |
| Release build | PASS, note 4 | Section 5, Android only |
| Own encryption | PASS | `:core:database` did not change |
| Architecture rules | PASS on the project, notes 2 and 3 | Section 4 |
| Release lint | PASS | Section 5 |
| WebView, login, biometrics, ads | Doesn't apply | The part has none |

## For later parts

- **Part 7:** notes 2 and 3. Every nav key of Settings and of the model screens must be in `NavKeys.ios.kt`. The model screens bring the download to the iOS app, so look at its connection and at its log lines.
- **Part 8:** build the iOS release again and look at it as in part 5.
- **Create:** note 1.
- **Before the app is given to anybody:** note 4, the licence notices and the privacy manifest of the iOS app.
- **The first signed build on a phone:** the Keychain and the pictures of iOS while the phone is locked, and a backup.

## Not covered

- **A real iPhone:** a locked phone, file protection, a backup and its restore.
- **The iOS release build.** It was not built in this part. The last look at one is in part 5.
- **The Android app on a device.** The release APK was read, not started. The tester starts it.
- **A second window made by hand** from the Dock of the iPad, and two windows side by side.
- **The clipboard on other devices,** and what the keyboard of a real iPhone learns.
- **The source code of the new libraries.** Flaws that nobody reported would not be seen.
- This finds common mistakes. It is not a penetration test.

## State left

- The project: only this report is new. The planted files are gone.
- Both simulators and `build/security-tmp/` are deleted. No other simulator and no Android device was started or changed.
- The release APK is in place in `app/build/outputs/apk/release/`. `iosApp/build/` holds a newer debug build of the same code.

## Evidence

In `docs/features/milestone-5-ios-app/evidence/part-6/security/`, git-ignored.

| File | What |
|---|---|
| `r01-libraries.txt` | Libraries and the OSV answers |
| `r02-repository.txt` | The search of the commits |
| `r03-container.txt`, `r03-saved-state.txt`, `r03-whole-simulator.txt`, `r03-ios-snapshot-*.png` | Files of the app and of the simulator, the pictures that iOS keeps |
| `r04-log.txt` | The log |
| `r05-clipboard.txt` | Every look at the clipboard, with its caller |
| `r06-two-windows.txt`, `r06-*.png` | "Start fresh" with two windows |
| `r07-android-apk.txt`, `r10-ios-info-plist.txt` | The finished apps |
| `r08-rules.txt` | The planted faults |
| `r09-release-lint.txt` | Release lint |
| `scripts/` | The searches, the flows and the planted files |

## Questions for the developer

None.
