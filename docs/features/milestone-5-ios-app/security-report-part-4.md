# Milestone 5, part 4: security report (the encrypted database and the stores on iOS)

28 December 2026. Code: `milestone-5/4j-database-rules` (commit `32bfc13`), compared with `2c8ca80`.
Device: one iPhone 17 simulator with iOS 27.3 that the tester made for this and deleted. No Android device and no real phone was used.

Security tester: Claude (Opus), did not build the part. File names such as `s05` are the saved outputs, listed at the end. A claim that comes only from reading code says so.

## Verdict

**Ready.** 0 must fix, 0 should fix, 6 notes. None blocks the merge.

- **The database is encrypted, and so is its `-wal`.** No title, no table definition and no plain SQLite header is in any file of the app.
- **The passphrase is only in the Keychain.** A known test key was not in the container, and the app and its libraries wrote it to no log.
- **A failed or damaged Keychain item never makes a new key** and never touches the file.
- **A plain SQLite can't write through the driver.** Both of its checks were made to fail alone, and each one refused.
- **The library is the published one,** and it can't connect: it imports no network function.
- **The Android release** has the same manifest, permissions, signer and native libraries.

| # | Note | What to do, and when |
|---|---|---|
| 1 | The rules miss two ways to a database without encryption | Add both to `DatabaseRulesTest`, now or in part 5 |
| 2 | No rule stops a log line in `shared/src/iosMain` or in Swift | A rule in part 5, before screens hold the user's text |
| 3 | No test or rule holds the settings of the Keychain item | A small rule, now or in part 5 |
| 4 | The Keychain item outlives the app, a damaged one too | Part 5 must have "Start fresh" on the error screen |
| 5 | SQLCipher writes its own lines to the system log | Correct the sentence in the docs. No code |
| 6 | The Android release is signed with the public fake key | Carried. Milestone 12 |

**After this report** (added by the main session, not tested again by the security tester): pull request 4j2 added rules for notes 1, 2 and 3 to `DatabaseRulesTest`, each with a planted fault that it finds. The sentence of note 5 is corrected in the plan. Note 4 is in `parts.md` for part 5.

## What needs protecting

- **The saved designs, collections and their names,** and the passphrase that opens them.
- **In:** the samples now, the user's own text from part 5 on. **Kept:** `database/motif.db` with its side files, the Keychain item, and `datastore/`, which holds the color themes, the picked model and the run history in plain form. **Out:** nothing.

## Problems

**None found.**

### What looked risky but isn't

| What | Why it is no problem |
|---|---|
| The Keychain item is still there after the app was deleted | iOS does that. The file is gone, and the next install makes a new file with the same key. It opens and holds 10 designs (`s03`) |
| `sqlite3_open_v2` makes a file before the key is checked | The file has 0 bytes when the driver refuses (`s04`) |
| `motif.db.lck` stays after `startFresh()` | An empty lock file of Room |
| Two `KeychainPassphrase` at the same moment | With 8 at once, some got no key and none got a different one (`s05`). The app has one instance |
| The library can load extensions (`ENABLE_LOAD_EXTENSION`) | It is off for each connection until code switches it on, and no code does |
| The tag of the SQLCipher release has a signature that GitHub can't check | The pinned sum is the one in the publisher's own `Package.swift`, and the framework is signed by a team |
| The test key was in the log of the simulator twice | iOS logged the start setting with which the tester passed it in (`s07`) |

## Notes

### Note 1: two ways to a plain database that the rules miss

- **What:** `androidx.sqlite.driver.NativeSQLiteDriver` comes with Room and uses the plain SQLite of iOS. With it in place of `EncryptedDriver` in `DatabaseModule.ios.kt:20` the module compiles, and no rule names it. `-lsqlite3` in a `build.gradle.kts` is not found either (`s08`).
- **How likely:** low. Somebody must write it. By reading the code: the first start would write a plain file, and the second would call it unreadable, because the gate always uses `EncryptedDriver`. A plain library alone is refused by the driver.
- **Fix:** in `DatabaseRulesTest`, let no production file name `androidx.sqlite.driver`, and no build file name `lsqlite3`.

### Note 2: log lines outside the database module

`NSLog` in `shared/src/iosMain` and `Logger()` of `OSLog` in a Swift file were not found (`s08`). The report of part 3 asked for the first. Today neither place holds private data or logs. **Fix:** one rule for both places in part 5.

### Note 3: the settings of the Keychain item

`KeychainPassphrase.ios.kt:110` and `:130` keep the key on this device and out of iCloud. Another constant there would let the key leave the device, and `check` would stay green, because the class can't run in a test binary. **Fix:** a rule that the file names `kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly` as its only access value, and `kCFBooleanFalse` for `kSecAttrSynchronizable`.

### Note 4: a damaged item can't be repaired by installing the app again

The item outlives the app. So after an item of a wrong size, also a new install says "can't be opened" (the gate refuses without a file too, by the test of a failed Keychain in `s04`). `startFresh()` repairs it (`s05`). **To do:** the error screen of part 5 must reach `startFresh()`.

### Note 5: the lines of SQLCipher

With a wrong key the library writes three lines to the system log, such as `hmac check failed for pgno=1`. They hold no key, no path and no data (`s07`). The plan says "No log line in `:core:database`", which is true only for our own code. `PRAGMA cipher_log_level = NONE` would switch them off, but they help to find a fault. **To do:** correct the sentence.

### Note 6 (carried): the fake key

The release APK is signed with the public key in `app/keystore/`. Replace it before the app is given to anybody (milestone 12).

## Earlier findings

| Point | State |
|---|---|
| Part 3: a rule for `platform.Security` | Done, and it finds planted files in Kotlin and Swift |
| Part 3: a rule for `NSLog` in `shared/src/iosMain` | Open, note 2 |
| Part 2: a library outside Maven has a pinned sum | Done, section 1 |

## 1. The library

| What | Result (`s01`) |
|---|---|
| Sum of the archive | Pinned, equal to the sum GitHub gives for the file, and to the one in `Package.swift` of the tag |
| Sum over all unpacked files | Equal to the pinned one, before and after the test. No link in the folder |
| Network | No `socket`, `connect`, `getaddrinfo` or `CFNetwork` among the imports of either slice. It needs only `libSystem`, `CoreFoundation` and `Security` |
| Temporary data | `TEMP_STORE=2`: in memory by default, so not in a plain file |
| Threads | `THREADSAFE=1` |
| Privacy manifest | Inside. No tracking, no collected data |

A wrong archive and a changed file were tried by the builder (`evidence/part-4/4d/`) and not again. The code of the check is the one tested in part 3.

## 2. Known flaws

- **SQLite 3.55.0** (7 December 2026) is the newest release. The list of the SQLite project names no flaw that is fixed after 3.54.0. That page is from 18 November, so it is older than 3.55.0.
- **The NVD** gives one entry for 3.55.0, CVE-2022-31631. It is a flaw of PHP. As a control, 3.50.1 gives 15.
- **SQLCipher:** the NVD has three entries, fixed in 4.4.1, 4.4.3 and 4.15.0. The project has no advisory on GitHub. 4.22.0 is the newest stable release.
- No other library is new, and no version changed.

Evidence: `s11-known-flaws.txt`.

## 3. The Keychain and the gate, in the real app

A build with a probe ran the real classes in the process of the app (`s05`, `s06`). The failed read ran in a test binary, where iOS refuses the Keychain (`s04`).

| Case | Result |
|---|---|
| Missing item, no file | One new item of 32 bytes, `pdmn = cku`, `sync = 0`. A second instance reads the same |
| Missing item, with a file | `Unreadable`. No new item, the file stays |
| Failed read, with and without a file | `Unreadable`. No item, no change to the file |
| Item of 0, 16 or 33 bytes | `Unreadable`. The item and the file stay |
| Another key of 32 bytes | `Unreadable`. All files keep their bytes. The unchanged app says "can't be opened" |
| `startFresh()` after a wrong size, a wrong key and a missing item | Database, `-wal`, `-shm` and item are gone. The next open makes a new key and is `Ready`. The unchanged app then shows 10 designs |
| 8 threads on one instance | One key |
| App deleted and installed again | Same item, new file, 10 designs |

## 4. The driver

| Linked library | Result (`s04`) |
|---|---|
| SQLCipher, as in the project | Opens. Texts with a zero character, half a character pair, an emoji and SQL come back right |
| The SQLite of iOS before SQLCipher | Refused by the check of `sqlite3_key`, code 21 |
| Only the SQLite of iOS, with a made-up `sqlite3_key` that says OK | Refused by `cipher_version` |

## 5. Files, backup and log

- **Files:** with the database open and a `-wal` of 70,072 bytes, all 12 files of the container were searched for the key in five forms, a sample title, `CREATE TABLE` and the plain header. No hit. A control file with the key was found.
- **Backup:** `database`, `datastore` and `models` carry the flag, also after a new install. A folder that is deleted and made again gets it again, by a test of the builder that was read.
- **Log:** 6,782 lines of the app. The key is in none of them.

## 6. The finished apps

| What | iPhone release, not signed (`s09`) | Android release (`s10`) |
|---|---|---|
| SQLite | All 24 functions come from SQLCipher, none from another library | `libsqlcipher.so`, as before |
| Test code, paths of the Mac | None | Not searched |
| Open doors | No URL scheme, no file sharing, no exception for `http` | Manifest equal in all 233 lines |
| Content | The framework equals the pinned one | The five JSON files left `assets`, as planned |

## 7. The repository

20 commits and 1,676 added lines: no home folder, id, team, key, mail address, access group or binary (`s02`).

## Checks

| Check | Result | How it was checked |
|---|---|---|
| Secrets | PASS | Sections 6 and 7 |
| Logs, crash reports, analytics | PASS, notes 2 and 5 | Section 5 |
| Stored data, backup | PASS | Sections 3 and 5 |
| Network | PASS | Section 1. The part adds no connection |
| Open doors | PASS | Section 6 |
| Input from outside | PASS | The key is the only text put into a call, always as 64 hex digits. Values are bound |
| Permissions | PASS | Section 6. iOS asks for none |
| Libraries | PASS | Sections 1 and 2 |
| Release build | PASS, note 6 | Section 6 |
| Own encryption | PASS | SQLCipher with a random key of 32 bytes from `SecRandomCopyBytes`, kept in the Keychain |
| Architecture rules | PASS on the project (the 7 rules that failed named only planted files). 8 of 12 planted faults were found | `s08`. The other 4 are notes 1 and 2 |
| Release lint | NOT RUN | The brief left Gradle checks of the whole project to the tester |
| WebView, login, biometrics, ads | Doesn't apply | The part has none |

## For later parts

- **Part 5:** "Start fresh" on the error screen (note 4), and a log rule for `:shared` and Swift (note 2). If "Start fresh" can ever run while the database is open, close the database first: `startFresh()` only deletes files.
- **Part 5:** the start text shows only a count. Remove it together with `SharedModules.kt`.
- **Before the app is given to anybody:** the licence notice of SQLCipher in the app, and the app's own privacy manifest.
- **The first signed build on a phone:** the Keychain while the phone is locked, and a backup.
- **A new version of SQLCipher:** ask the SQLite list again, set both sums anew, and look at its imports.

## Not covered

- **A real iPhone:** a locked phone, file protection, the Secure Enclave, a real backup and its restore.
- **`startFresh()` through a button,** because the app has none, and while Room is open.
- **A failed Keychain read inside the real app.** It was shown only in a test binary.
- **Android on a device.** Its code for the key only moved, by reading. The tester opens an old database with the new build.
- **The source code of SQLCipher.** Flaws that nobody reported would not be seen.
- This finds common mistakes. It is not a penetration test.

## State left

- The project: only this report is new. `cipher/` has its pinned sum.
- The simulator and `build/security-tmp/` are deleted. No other simulator was started or changed.
- One entry with planted code is in the Gradle build cache that all worktrees share: `~/.gradle/caches/build-cache-1/32a89c148936193f28252afc0dc10625`. It can't be used for unchanged code. It was left, because it is outside the worktree.

## Evidence

In `docs/features/milestone-5-ios-app/evidence/part-4/security/`, git-ignored.

| File | What |
|---|---|
| `s01-library.txt` | Sums, release, imports and options of SQLCipher |
| `s02-repository.txt` | The search of the commits |
| `s03-real-app.txt`, `s03-real-app-after-reinstall.png` | The unchanged app: two starts, deleted, installed again |
| `s04-driver-and-library.txt` | The driver with three linked libraries, and the failed Keychain |
| `s05-keychain-and-gate.txt` | The Keychain cases and `startFresh()` in the process of the app |
| `s06-known-key.txt`, `s06-wrong-key.png`, `s06-after-start-fresh.png` | The search for a known key, and the wrong key |
| `s07-log.txt` | The log |
| `s08-rules.txt` | The planted files |
| `s09-ios-release.txt`, `s10-android-apk.txt` | The finished apps |
| `s11-known-flaws.txt` | SQLite, NVD and GitHub |
| `scripts/` | The probes |

## Questions for the developer

None.
