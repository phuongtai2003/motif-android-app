# Milestone 4, part 4: security report (collections)

26 December 2026, commit `820f363` on `milestone-4/4j-part-4-reports`, compared with `main`. The last full run of the tests was on `33dbef9`; after it only documents changed (`s14`).
Device: `emulator-5556` (`Motif_No_Model`): the release build, then the debug build, then the release build again. No other emulator and no real phone was used.

Security tester: Claude (Opus), did not build the part. File names such as `s07` are the saved outputs in `docs/features/milestone-4-library/evidence/part-4/security/`, listed at the end. A claim that comes only from reading code says so.

## Verdict

**Ready.** 0 must fix, 0 should fix, 5 notes. This is also the result of test case T-38: **PASS**, with one precision in note 1.

- **The name of a collection** is in no file of the data folder as plain text, in no log line of the app and in no nav key.
- **SQL:** every text is a bound parameter. Names that look like SQL were stored as names and changed nothing else.
- **Permissions, components, libraries:** the manifest of the release APK is the same as the one of part 3, line for line, and the 218 library entries are the same.

| # | Finding | Rating | State | Blocks merge? |
|---|---|---|---|---|
| 1 | After a process end with the name dialog open, the typed text stays in the saved state although the dialog is closed, and the next name dialog on that screen shows it | Note | New, planned | No |
| 2 | A name of only invisible characters is accepted, and two names can look the same | Note (robustness) | New | No |
| 3 | A debug build, or a build signed with the public fake key, can open the database, which now also holds the first text that the user types | Note | Carried from parts 1 to 3 | No |
| 4 | A copy stays in the database after "Remove from saved" | Note (privacy) | Carried from part 2. "Add to collection" is a second way to make such a copy | No |
| 5 | Other open notes: `saveCopy` trusts the stored component type, `adb` reads the screen of an unlocked phone, the passphrase stays in memory | Note | Carried | No |

## What needs protecting

- **The names of collections,** the first text that the user types and the app keeps. A name can say something about a client or a project.
- **Which designs are in which collection,** the saved designs, the passphrase of the database and its Keystore key.
- **In:** the keyboard and taps. No intent, link, file or server gives this part a value.
- **Kept:** in the encrypted database, in the tables `collections` and `collection_designs`. The saved state gets ids, flags, and a typed text (note 1).
- **Out:** nothing.

## Problems

**None found.**

## Notes

### Note 1 (new): a typed text can stay in the saved state after its dialog is gone

- **Seen on the release build:** "Violet Otter 5820" was typed in "New collection", and the process was ended in the background. After the next start the dialog was closed. A tap on "New collection" opened it with "Violet Otter 5820" in the field. After "Cancel" the next dialog was empty (`s03`).
- **So** between that start and the next dialog the text is kept without a dialog on the screen. T-38 says "only while the name dialog is open". The table "What is kept" of the plan says what the app really does: "The text field is restored, the dialog is closed".
- **Why it is harmless:** Android keeps the saved state outside the app, and `adb` sees only its size (`s03`). The text is one that the user typed there.
- **What to do:** nothing.

### Note 2 (new, robustness): invisible characters in a name

- `checkCollectionName` trims spaces only. By its rules a name of one zero width space or one right-to-left mark is not empty, so it is accepted and looks empty. "Jazz" and "Jazz" with an invisible mark are two names (`s13`).
- A right-to-left override can also turn letters around in the question `Delete "…"?`.
- **Who could misuse it:** nobody but the user, because no name comes from outside. The app does not crash: the check of a stored name uses the same rule for spaces.
- **What to do:** nothing now. It matters when a name can come from somewhere else, such as an import.
- Found by reading and by running the same rules on the computer. Not tried on the device, because `adb` types only simple letters.

### Note 3 (carried): a debug build or a build signed with the fake key can open the database

As in `security-report-part-2.md`, note 1. The signing files did not change (`s05`). **What to do:** as decided, a private key before the first real release.

### Note 4 (carried): "Remove from saved" keeps the copy

As in `security-report-part-2.md`, note 2. New is only the second way to make a copy: "Add to collection" on a design with changed values (decision 23). There is still no delete of a design (`s14`). A deleted collection does lose its row, with its name. **What to do:** the delete in Milestone 5.

### Note 5 (carried): three small ones

- **`saveCopy` trusts the stored component type.** The line is still there, `RoomDesignRepository.kt:56`, and "Add to collection" now calls it too. Decision 17 puts the fix into part 5.
- **`adb` reads the screen of an unlocked phone,** so also the name of an open collection (`s01`). Accepted.
- **The passphrase stays in memory,** and SQLCipher writes its known status line (`s04`). Accepted.

## The points of T-38

| Point | Result | Evidence |
|---|---|---|
| 1. The name is in no file as plain text | **PASS** | `s01`, `s15` |
| 2. The name is in no log line | **PASS** | `s04`, `s16` |
| 3. The name is in no nav key | **PASS** | `s18`, `s14` |
| 4. Every text is a bound parameter | **PASS** | `s07`, `s03` |
| 5. The saved state holds ids, and the typed text only while the dialog is open | **PASS**, with note 1 | `s18`, `s03` |
| 6. `MainActivity` empties the extras | **PASS** | `s05`, `s18`, `s03`, `s14` |
| 7. No new permission, component or library | **PASS** | `s05`, `s09` |

### 1. The files

- **Release build, with "Quartz Heron 7391" as it was left for this test:** `adb` can't read the data folder ("Permission denied"), and `run-as` answers "package not debuggable". The app has no folder in shared storage, and no file there that `adb` can read holds a word of the name. 15 `dumpsys` calls hold no word of it (`s01`). So the files of the release build itself could not be searched.
- **Debug build of the same code:** the same collection was made with "Tidal Glass" in it, and other names were made, renamed and deleted. A text was left in an open dialog, and the process was ended. Then all 11 files were copied. 12 words were searched in 8-bit, 16-bit and base64 text (base64 for the longer ones): **no hit in any file** (`s15`).
- **Control:** the same search finds `SQLite format 3` in the database of WorkManager.
- `motif.db` starts with `7a80 3965 5d34 4ca3`, which is not the SQLite header. `sqlite3` answers "file is not a database (26)" on a copy with its log.

### 2. The log

| Log | Lines | Lines of the app or the system with a name |
|---|---|---|
| Release build as found, after a restart and with the collection open | 7,701 | 0 |
| Release build, while "Quartz Heron 7391" was made for this test (step 35 of the plan), and after the restart | 5,289 and 540 | 0 |
| Release build: make, refuse, rename, delete, process end, forged starts | 62,620 | 0 |
| Debug build: the same, and a design put into the collection | 19,163 | 0 |

The only hits are the lines of `adbd` that repeat the typing commands of this test, and digits inside time stamps. They show that the search works. The part adds no log or print call in its 1,827 added main lines (`s06`).

### 3. The nav keys

`CollectionNavKey` holds a `CollectionId` and `AddToCollectionNavKey` a `DesignId`, each one number. `CollectionListNavKey` holds nothing (`s18`). `no nav key holds a text` passed, and so did the test that a planted key with a text is found (`s14`). The rule reads the text of the files, so it does not find a text inside another class that a key holds. The plan says so, and there is no such key.

### 4. SQL

- **Generated code:** `CollectionDao_Impl.kt` has fixed SQL texts with `?` and no text put into them. The name goes through `bindText` in the insert and in `rename`. All other values are numbers through `bindLong`. The debug and release files are the same (`s07`).
- **No raw query** takes a value. The only hand-written statement is the fixed one of the file check (`s07`).
- **The check without regard to case** is Kotlin code, `CollectionName.kt`. The unique index is the second guard.
- **Tried on both builds** (`s03`, `s12`): `x'); DROP TABLE designs;--` and `%_ "it's" \ $(id)` were shown as typed. The first one was then changed by a rename and deleted. All designs and the other collections were still there. "quartz heron 7391" was refused as taken.

### 5. The saved state

| What this part adds | Where |
|---|---|
| The ids in the nav keys | The back stacks |
| The typed text, or null when nothing was typed | `CollectionNameDialog.kt:40` |
| Whether a question is open | `CollectionScreen.kt:36`, `DetailScreen.kt:69` |
| The id of the design for "Remove from saved?" | `DesignGrid.kt:34` |

By the code, opening "Rename" does not write the stored name there, because the field takes it from the state until the user types. This agrees with "What is kept" in the plan. On the device only the size is visible: 5,312 bytes with a typed text (`s03`).

### 6. `MainActivity`

The file and its test did not change. The first line of `onCreate` is still `intent.replaceExtras(Bundle.EMPTY)`, and its test passed. Started with extras that name `CollectionNavKey` and `AddToCollectionNavKey`, and with the address `motif://collection/1`, the release build showed Feed both times. `VIEW` and `SEND` without a component find no activity (`s03`).

### 7. Permissions, components, libraries

- All 233 lines of the manifest of the release APK are the same as in part 3 (`s05`). No code or build file changed between the commit of that APK and `main`, so this is also the comparison with `main`.
- No manifest, keep rule, backup rule, build logic, signing file or version catalog changed (`s05`).
- 218 library entries before and now, none new, gone or with another version (`s09`). `:domain:design` now names `javax.inject`, which was in the app already. Because nothing changed, OSV was not asked again.

## What looked risky but isn't

- **The two snackbar texts of decision 33** are the fixed texts "Couldn't delete" and "Couldn't remove", picked by an enum with two values. They hold no name, no id and no error text of the database (read in `CollectionMessageSnackbar.kt`).
- **The length.** The field took 30 of 31 typed letters (`s03`). A pasted text that is too long is refused as a whole, so no emoji is cut in half, and `checkCollectionName` checks the length again. Read in the code.
- **A question that comes back after a process end** is still only a question. Nothing is deleted without its tap (read in the code).
- **The keyboard** may learn a name, as in any normal text field. The name is not a password, so this is fine.
- **Android's picture of the last screen** can show the name of a collection. `adb` can't read that folder without root (`s01`).

## The points of the earlier reports

| Point | Found |
|---|---|
| Part 2 and 3, "Part 4": bind the typed name in SQL, also in the check without regard to case | **Done,** see 4 |
| Part 2 and 3, "Part 4": keep the name out of nav keys and logs | **Done,** see 2 and 3 |
| Part 2, "Part 4": repeat the search of the data folder with a made-up name | **Done,** see 1 |
| Part 3, "Part 4": the key of a collection screen holds the id, because it is in the name of the screen and in the saved state | **Done,** see 3 and 5 |
| Part 2 and 3, "Part 5": the fix of `saveCopy`, values and locks of a shuffle in the ViewModel | Open, for part 5 (decision 17) |
| Part 2, "Part 6": the key with StrongBox | Open, for part 6 |
| Part 2 and 3, "Milestone 5": the delete of designs, before a row holds a typed prompt or a picture | Open. A collection name is neither, and its row can be deleted |
| Part 3, "Milestone 5": a design that opens by itself starts no generation | Open. In this part a collection with two panes also selects its first design. By the code this only puts a nav key on the back stack |
| Part 2 and 3, "Before the first real release": a private signing key | Open, as decided |
| Part 1 has no list for later parts | Its open points are in notes 3 and 5 |

## Checks

| Check | Result | How it was checked |
|---|---|---|
| Secrets | PASS | None in the added lines. The serial of the attached phone is in no commit of the part and in no tracked file (`s06`) |
| Logs, crash reports, analytics | PASS | `s04`, `s06`, `s16`. The app has no analytics or crash reporting |
| Stored data | PASS, with notes 1, 3 and 4 | `s01`, `s15` |
| Backup | PASS | The settings in the APK are the same as before (`s05`). No new try |
| Network | PASS | The part adds no network code (`s06`) and changes no setting (`s05`) |
| Open doors | PASS | `s03`, `s05` |
| Input from outside | PASS, with note 2 | `s03`, `s07`, `s13` |
| Permissions | PASS | `s05` |
| Libraries | PASS | `s09` |
| Release build | PASS | Not debuggable, and the installed APK is the built one (`s17`). Release lint has no finding in the category Security in any of the 14 modules with a report (`s10`) |
| Its own encryption | PASS | Not changed. The files are still unreadable (`s15`) |
| WebView, login, biometrics, passwords or cards on screen, ads | Doesn't apply | The part has none |

## Not covered

- **The files of the release build.** Closed without root, see 1. The debug build has the same code for storing.
- **The content of the saved state on a device.** Only its size is visible. What it holds comes from the code and from note 1.
- **Emoji, right-to-left marks and a pasted text on a device.** Only read and calculated (`s13`).
- **The log of a write that fails on a device.** It needs a full disk, and large files are forbidden here. The app itself logs nothing.
- **A real phone and a phone with root.** Part 6 uses the phone once.
- This finds common mistakes. It is not a penetration test.

## For later parts

- **Part 5 (shuffle):** the fix of `saveCopy`. It is now behind two buttons, Save and "Add to collection".
- **Part 6 (the phone):** the key with StrongBox.
- **Milestone 5:** the delete of designs that are not saved, before a row holds a typed prompt or a picture. A prompt that is typed must not stay in the saved state as in note 1 without a decision.
- **When names can come from outside,** such as an import: refuse invisible characters (note 2).
- **Before the first real release:** a private signing key.

## State left on the device

`emulator-5556`: the release build is installed, with the same SHA-256 as the built file. It is a **new install** at "Choose your AI model", with nothing saved. "Quartz Heron 7391" is gone with the uninstall. The window has its normal size (`s17`). `/sdcard/ui.xml` was there before this test and was left.

The device was used for about 12 minutes. The first start of the debug steps ran on the release build by mistake, because a shell error skipped the install. It stopped at the refused name and changed nothing that is reported here. The second run is the one in `s12`.

## Evidence

In `docs/features/milestone-4-library/evidence/part-4/security/`, git-ignored. The scripts are in `scripts/`. The comparisons use the saved outputs of part 3 in the worktree `m4-part-3`.

| File | What |
|---|---|
| `s01-release-adb-reads.txt`, `s02-release-logcat-as-found.txt` | What `adb` reads of the release build, and its log, before anything changed |
| `s03-release-steps.txt`, `s03-release-logcat.txt`, `s04-release-log-search.txt` | Odd names, rename, delete, process end and forged starts on the release build, the whole log and the search |
| `s05-manifest.txt` | Permissions and manifest compared with part 3, and config files against `main`. The badging list there is longer only because this test kept more kinds of lines |
| `s06-calls-secrets.txt` | Calls, secrets and the serial in the diff |
| `s07-sql.txt` | SQL texts and bound values of the generated DAO |
| `s08-dependencies.txt`, `s09-library-changes.txt` | All libraries of the release, and what changed since part 3 |
| `s10-lint-release.txt` | Release lint |
| `s11-debug-install.txt`, `s12-debug-steps.txt`, `s12-debug-logcat.txt`, `s16-debug-log-search.txt` | The debug build, its steps, its log and the search |
| `s13-names.txt` | The name rules with invisible characters and emoji |
| `s14-tests-and-points.txt` | Results of the tests behind the points, and the open notes in the code |
| `s15-debug-data-folder.txt` | The files of the debug build and the search |
| `s17-end-state.txt` | State at the end |
| `s18-saved-state-code.txt` | What goes into the saved state, and the nav keys |

## Questions for the developer

None that block the merge.
