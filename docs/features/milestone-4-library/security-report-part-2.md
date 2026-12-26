# Milestone 4, part 2: security report (the cell, Save and Library)

26 December 2026, commit `400710d` on `milestone-4/2j-part-2-reports`, compared with `main`.
Devices: `emulator-5556` (`Motif_No_Model`, release build, then debug build, then release build again), `emulator-5554` (`Pixel_10_Pro_XL`, debug build, read only). The developer's phone was not used.

Security tester: Claude (Opus), did not build the part. File names such as `s15` are the saved outputs in `docs/features/milestone-4-library/evidence/part-2/security/`, listed at the end. A claim that comes only from reading code says so.

## Verdict

**Ready.** 0 must fix, 0 should fix, 5 notes. This is also the result of test case T-35: **PASS**.

- **What `adb` can read.** Release build: no file of the app. Debug build: every file, but the database and its log are encrypted, and no other file holds a design, a title or a tag. Code that runs as the app can still open the database (note 1).
- **Logs.** No line holds a design, a title, a prompt, a tag or key material, in both builds, while a design was saved and saved as a copy and while Library filtered by a tag. In the release build also while save marks were removed.
- **Permissions and open doors.** No new permission, and no new component, intent filter or deep link.

| # | Finding | Rating | State | Blocks merge? |
|---|---|---|---|---|
| 1 | A debug build, or a build signed with the public fake key, can open the database, which now holds what the user saved | Note | Carried from part 1, note 1. Worth more from now on | No |
| 2 | "Remove from saved" keeps the row. A copy with the user's changes then shows nowhere and can't be deleted by itself | Note (privacy) | New, planned in `requirements.md` | No |
| 3 | `saveCopy` crashes the app when the stored component type is not a known one | Note (robustness) | New | No |
| 4 | With an unlocked phone, `adb` reads the screen of the release build, the whole prompt included | Note | Not new, true for every app | No |
| 5 | The passphrase stays in memory, and SQLCipher logs a status line | Note | Carried from part 1, notes 3 and 4, accepted | No |

## What needs protecting

- **The user's saved designs:** the save marks and, new in this part, copies with the values that the user set. No text that the user typed is stored yet: a copy keeps the title of its parent, and `userPrompt` is null (`DesignRows.kt`).
- **The passphrase of the database and the Keystore key** that seals it. This part does not change them.
- **In:** taps only. No intent, link, file or server gives this part a value.
- **Kept:** in the encrypted database. The saved state of the activity holds nav keys, and the only one with a value is `DetailNavKey` with a design id (`s25`).
- **Out:** nothing.

## Problems

**None found.**

## Notes

### Note 1 (carried): a debug build or a build signed with the fake key can open the database

- **Release build, no root: closed.** `adb` runs as `shell`. The data folder, `motif.db` and `database-passphrase` answer "Permission denied", and `run-as` answers "package not debuggable" (`s14`).
- **Debug build: the files are open.** `run-as` copied the whole data folder, with the encrypted database and the sealed passphrase of 60 bytes (`s23`). The files alone are not enough, because the Keystore key can't be copied. Code that runs as the app can use that key.
- **The fake key makes the release build as open as a debug build.** The release APK is signed with `CN=Motif Fake Release Key`, the certificate of `app/keystore/fake-release.jks`, which is in the repository (`s29`). Milestone 3 part 8 showed that a debuggable build with that key installs over the release build.
- **Who could misuse it:** someone with the unlocked phone, USB debugging on, and the public key. What changed in this part is the value of the data: it is no longer only samples.
- **What to do:** as decided, a private key before the first real release. `docs/project-overview.md` already says never to publish with this one.
- **Not done:** I did not decrypt the database from inside the app. The path is known from the code and from Milestone 3 part 8.

### Note 2 (new, privacy): "Remove from saved" keeps the copy in the database

`RoomDesignRepository.unsave` writes null into `bookmarkedAt`, and `DesignDao` has no delete (`s26`). A copy that Save made has no feed, so after its mark is removed it shows nowhere, but it stays in the encrypted database until "Start fresh" or until the app's data is cleared. `requirements.md` says this openly ("Assumptions"), and the delete after 30 days comes with Milestone 5.

Today the row holds colors, sizes and sample texts, so the harm is small. It grows when a row holds a prompt or a picture. **What to do:** nothing now. Milestone 5 must build the delete, and no later part may store a typed prompt or a picture before it exists.

### Note 3 (new, robustness): `saveCopy` trusts the stored component type

`RoomDesignRepository.kt:50` calls `ComponentType.valueOf(parentRow.componentType)`. For an unknown name it throws `IllegalArgumentException`, and `failedOnSqlException` only catches `SQLException`, so the app would crash instead of showing "Couldn't save". `toDesign()` does not read this column, so such a design would still open in Detail. Found by reading, not tried.

Nobody outside can use it: only the app writes the column, always from the enum. It could happen after a later version renames or removes a component type. **What to do:** copy the text of the parent's column as it is, or answer `Failed`. Any later change is fine.

### Note 4: with an unlocked phone, `adb` reads what is on the screen

`uiautomator` read the titles, the tags and the full prompt of an open design from the release build (`s15-release-5556-steps.txt`). This holds for every app that does not hide its screen, and it needs an unlocked phone with USB debugging allowed. Designs are not data for which `FLAG_SECURE` is worth its cost. Accept.

### Note 5 (carried): passphrase in memory, and a status line of SQLCipher

This part changes neither. SQLCipher still writes `Database keying operation returned:0`, a result code and not the key (`s16`, `s22`).

## The questions of T-35 and the plan

### What `adb` can read

| What | Release build | Debug build |
|---|---|---|
| Database, `-wal`, `-shm`, `.lck` | Denied (`s14`) | Readable, encrypted. The first bytes of the file are `419c ac54 9068 e4e6`, not the SQLite header. `sqlite3` answers "file is not a database (26)", with and without the log beside it (`s23`) |
| Passphrase file | Denied (`s14`) | Readable, sealed, 60 bytes (`s23`) |
| Preferences | Denied, as the whole folder | Readable, not encrypted. On `emulator-5556` they hold only `choice_answered` (`s23`) |
| Shared storage | No folder of the app (`s14`) | Not looked at |
| Saved state | Only its size: 5,040 bytes (`s18`) | Not looked at. The code is the same |
| `dumpsys dbinfo` | Names only the database of WorkManager, not `motif.db` and none of its queries (`s17`) | Not looked at |
| 14 other `dumpsys` services | No title, tag or prompt. The one hit is the word `mBackStackNesting` of Android itself (`s17`) | Not looked at |

The data folder of the debug build was searched for 10 words from designs, tags, columns and the source `EDIT`, in 8-bit and 16-bit text, after two designs were saved, one of them a copy: **no hit in any file**. The same search did find `SQLite format 3` in the database of WorkManager, so the search works (`s23`). The part adds no new kind of file.

`emulator-5554` was only read: the first bytes there are `8381 deb0 40cc 526d`, also not the SQLite header (`s24`).

### Logs

The whole log of the device was saved from the start of the app through a save in Feed, the filter by the tag "harbor", a changed slider and "Saved as a new design":

- Release build: `s15-release-5556-logcat.txt`, search in `s16`. Removing three save marks: `s20-release-unsave-logcat.txt`.
- Debug build: `s21-debug-5556-logcat.txt`, search in `s22`.

20 patterns were searched (titles, slot texts, the start of the prompt, tags, colors, column names, `passphrase`, the key alias, `PRAGMA key`, 64 hex digits): **0 lines** in each. As a control, the same titles are found in the marker lines that the test wrote (`s30`).

In the code, the part adds no log or print call. The three `Log` calls of the app are in `LiteRtModelEngine.kt` and name a model (`s04`).

### Permissions and open doors

- **Permissions:** the release APK has the same seven Android permissions and the app's own `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` that part 1 reported (`s01`). They come from `:data:generation`, WorkManager and `androidx.core` (`s12`).
- **Components:** `MainActivity` is the only activity, exported with the launcher filter only. The other exported components are one service and two receivers of WorkManager and ProfileInstaller, behind `BIND_JOB_SERVICE` or `DUMP` (`s02`).
- **Against `main`:** no manifest, backup rule, keep rule, build logic or signing file changed (`s03`). `main` itself was not built.
- **Backup and debugging:** `allowBackup` is false and the extraction rules are set (`s02`). The installed release build is not debuggable (`s31`).

### The new library

- `material3-adaptive-navigation-suite` 1.5.0 brings one library that was not there before, `androidx.compose.material3.adaptive:adaptive` 1.3.0. `androidx.window` 1.5.0 was already there through Compose UI (`s07`, `s08`).
- **Pinned:** the catalog names no version, but the Compose BOM 2026.12.00 is pinned and sets both (`s07`).
- **Manifest:** both add only a `minSdkVersion`: no permission and no component. No class in either names a connection, a WebView, a log, a file or reflection (`s10`).
- **Known vulnerabilities:** none at OSV for either, or for `androidx.window` (`s09`).

### Icons

The four files are one `vector` with one `path` each, 466 to 1,345 bytes. They have no other element, no entity and no link, and the path data holds only numbers and path letters (`s11`). I did not compare them with the files at their source.

### Input

- **SQL:** every value in a DAO query is a bound parameter, and there is no raw query (`s26`). Tags never reach SQL: `LibraryViewModel` filters a list in memory by equality. So a title or a tag with quotes, `%` or an emoji can't change a query. Read in the code, not tried, because the app has no field for a title or a tag.
- **A write that fails:** SQLCipher throws Android's own `SQLiteException` classes, also for a full disk. They are children of `android.database.SQLException`, which the repository catches (`s28`).
- **A design that is gone:** by the code, `saveCopy` answers `Failed`. `save` answers `Written` although no row changed, which is a known gap and harms nothing.

### Saved state and forged nav keys

- The saved state holds the two back stacks, the selected destination and small values of the screens. The one in Detail is the name of the color row that is open (`s25`, `s32`). No title, tag, recipe or prompt is put into it.
- **No nav key can come from outside.** `MainActivity` empties the extras of its intent before anything reads them, as on `main` (`s32`). Started with extras that name `BenchmarkNavKey` and `DetailNavKey`, and with the address `motif://detail/11`, the release build showed Feed. `VIEW` and `SEND` without a component find no activity (`s19`).
- `selectDestination` only gets a key from the two items of the bar.

### Release build and secrets

- **Debug tools:** the only way to the test screen is the button in Feed, which exists only in a debuggable build. The bar has Feed and Library only (`s27`). In the release build Feed shows Settings and no such button (`s15`). The code of the test screen is in the release APK, as before, but nothing opens it.
- **Release lint:** no finding in the category Security in any of the 14 modules with a report (`s13`).
- **Secrets:** no key, token, email or home path in the added lines. The hits are XML namespaces, Kotlin names and the sentence about the fake key in the docs (`s05`). The serial of the attached phone is in no commit of the part and in no tracked file (`s06`).

## What became of the points of part 1

| Point of `security-report-part-1.md` | Now |
|---|---|
| Note 1: debug build or fake key | Open, as decided. See note 1 |
| Note 2: the error screen could lead to the loss of designs that can be read | **Handled.** "Try again" calls only `DesignStorage.open()`, and "Start fresh" is the second button and still asks first (`MainViewModel.kt`, `DatabaseErrorScreen.kt`, read in the code). I did not damage a database again |
| Note 3: passphrase in memory | Accepted, unchanged |
| Note 4: status line of SQLCipher | Accepted, unchanged |
| "The saved logs held only selected lines" (test report) | **Handled.** The whole logs are saved (`s15`, `s20`, `s21`) |

## Checks

| Check | Result | How it was checked |
|---|---|---|
| Secrets | PASS | `s05`, `s06`. The fake key is note 1 |
| Logs, crash reports, analytics | PASS | `s04`, `s15` to `s22`. The app has no analytics or crash reporting |
| Stored data | PASS, with notes 1 and 2 | `s14`, `s23`, `s24` |
| Backup | PASS | Settings in the APK (`s02`), unchanged since `main` (`s03`). The two backup tries of part 1 were not repeated |
| Network | PASS | No network code in the diff or in the new libraries (`s10`) |
| Open doors | PASS | `s02`, `s03`, `s12`, `s19` |
| Input from outside | PASS, with note 3 | `s19`, `s26` |
| Permissions | PASS | `s01`, `s12` |
| Libraries | PASS | `s07` to `s10` |
| Release build | PASS | `s13`, `s27`, `s31` |
| Its own encryption | PASS | Not changed by this part. The files are still unreadable (`s23`) |
| WebView, login, biometrics, passwords or cards on screen, ads | Doesn't apply | The part has none |

## Not covered

- **The log of a write that fails on a device,** for example with full storage. It needs a large file, which is forbidden here. The repository logs nothing. What SQLCipher logs then was not seen.
- **Decryption from inside the app** (note 1), and an install of a build signed with the fake key over this release build. Milestone 3 part 8 showed the second.
- **The content of the saved state on a device.** Only its size is visible without root. What it holds comes from the code.
- **The merged manifest of `main`.** Only the sources were compared.
- **A real phone, StrongBox and a phone with root.** Part 6 uses the phone once.
- This finds common mistakes. It is not a penetration test.

## For part 3

1. **Two panes and the back stacks:** keep nav keys to ids. A selected design, changed values or locks that must live through a turn belong in the ViewModel. Values that go into the saved state leave the encrypted database, so say so in the plan.
2. **The new pane libraries** (`adaptive-layout`, `adaptive-navigation3`): the same check as here: pinned, no permission, no component, OSV.
3. **`MainActivity` must keep emptying the extras** of its intent, and no deep link comes with the panes.

## For later parts

- **Part 4 (collections):** the first text that the user types goes into the database. Bind it in SQL, also in the check for a name without regard to case. Keep it out of nav keys and logs. Repeat the search of `s23` with a made-up collection name.
- **Part 5 (shuffle):** a new source or template makes note 3 more likely. Fix it there at the latest.
- **Part 6 (the phone):** the key with StrongBox.
- **Milestone 5:** the delete of designs that are not saved (note 2), before a row holds a typed prompt or a picture.
- **Before the first real release:** a private signing key (note 1).

## State left on the devices

- `emulator-5556`: the release APK of this commit, with the same SHA-256 as the built file (`s01`, `s31`). It is a **new install**: "Choose your AI model" shows, and nothing is saved. The saved "Tidal Glass" from before this test is gone with the uninstall.
- `emulator-5554`: nothing installed, changed or tapped. The model file is there with 2,481,831,936 bytes (`s31`).

## Evidence

In `docs/features/milestone-4-library/evidence/part-2/security/`, git-ignored. The first line of each file is its command, and the scripts are in `scripts/`.

| File | What |
|---|---|
| `s01-release-badging.txt`, `s02-release-manifest.txt` | Permissions and manifest of the release APK, hashes of both APKs |
| `s03-manifest-sources-diff.txt`, `s12-manifest-blame.txt` | Manifest sources and build files against `main`, and where each entry comes from |
| `s04-log-calls.txt`, `s05-secrets-diff.txt`, `s06-serial-in-diff.txt` | Log calls, secrets and the phone's serial in the diff |
| `s07-dependencies.txt`, `s08-window-parent.txt`, `s09-osv.txt`, `s10-new-library-aars.txt` | The new library |
| `s11-icons.txt`, `s13-lint-release.txt` | The icon files, release lint |
| `s14-release-adb-reads-5556.txt` | What `adb` reads of the release build |
| `s15-release-5556-steps.txt`, `s15-release-5556-logcat.txt`, `s16-release-log-search.txt` | Save, filter and copy on the release build, with the whole log |
| `s17-release-system-services-detail-open.txt`, `s18-release-system-services-in-background.txt` | What system services tell about the app |
| `s19-release-forged-intents.txt` | Forged intents |
| `s20-release-unsave-steps.txt`, `s20-release-unsave-logcat.txt`, `s20-release-unsave-log-search.txt` | Save marks removed |
| `s21-debug-5556-steps.txt`, `s21-debug-5556-logcat.txt`, `s22-debug-log-search.txt` | The same steps on the debug build |
| `s23-debug-run-as-5556.txt`, `s24-debug-5554-read-only.txt` | The files of the debug build |
| `s25-saved-state-code.txt`, `s26-sql-code.txt`, `s27-debug-tools-release.txt`, `s32-open-color.txt` | Code searches |
| `s28-sqlcipher-exceptions.txt`, `s29-signing.txt` | Exceptions of SQLCipher, signing certificates |
| `s30-diff-of-design-words-in-tests-control.txt`, `s31-end-state.txt` | Control of the log search, state at the end |

## Questions for the developer

None that block the merge. Note 3 is a small fix: now, or with part 5?
