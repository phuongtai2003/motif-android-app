# Milestone 4, part 5: security report (presets, locks and Shuffle)

27 December 2026, commit `4342536` on `milestone-4/5j-part-5-reports`, compared with `37c7519`, the end of part 4. The two APK files are from `560d9b0`. After it only a test, a Maestro flow and documents changed (`s01`).
Device: `emulator-5556` (`Motif_No_Model`): the release build, then the debug build, then the release build again. No other emulator and no real phone was used.

Security tester: Claude (Opus), did not build the part. File names such as `s07` are the saved outputs in `docs/features/milestone-4-library/evidence/part-5/security/`, listed at the end. A claim that comes only from reading code says so.

## Verdict

**Ready.** 0 must fix, 0 should fix, 4 notes.

- **`saveCopy` is fixed.** An unknown component type now gives `Failed`, and no row is written. Its test failed before the fix and passes now.
- **Values and locks stay in the ViewModel.** On both builds a changed value was gone after a process end. On the debug build a lock was tried too, and it was gone as well.
- **The saved state** gets the place of a grid: two whole numbers.
- **Permissions, components, libraries:** no manifest, build file or version changed. The part adds no network, file or log call.

| # | Finding | Rating | State | Blocks merge? |
|---|---|---|---|---|
| 1 | A change that is made while a shuffle still runs can be overwritten by its result | Note (robustness) | New | No |
| 2 | A copy stays in the database after "Remove from saved". Shuffle makes it easy to save many copies | Note (privacy) | Carried from part 2 | No |
| 3 | A debug build, or a build signed with the public fake key, can open the database | Note | Carried from parts 1 to 4 | No |
| 4 | Other open notes: a typed name can stay in the saved state, invisible characters in a name, `adb` reads the screen of an unlocked phone, the passphrase stays in memory | Note | Carried, not changed by this part | No |

## What needs protecting

- **The saved designs,** now also with shuffled values, a shuffled template and new tags. The names of collections, the passphrase of the database and its Keystore key. This part does not change how they are kept.
- **In:** taps, and `presets.json`, which is inside the APK. No intent, link, download or server gives this part a value.
- **Kept:** a shuffled design only after a tap on Save or "Add to collection", in the encrypted database. No new table, column or file.
- **Out:** nothing.

## Problems

**None found.**

## Notes

### Note 1 (new, robustness): a change during a shuffle can be lost

- `DetailViewModel.shuffle()` takes the recipe and the locks at the tap. It then reads the presets on another thread and writes the whole new recipe over the shown one.
- So a slider that moves in between loses its new value. A lock that is tapped in between is kept, but the value under it can be the shuffled one.
- **Who could misuse it:** nobody. It is not a security problem. Nothing that is saved is lost, and the time is short, because the files are read once and then kept.
- Found by reading. Not seen on the device.
- **What to do:** nothing now.

### Note 2 (carried): "Remove from saved" keeps the copy

- As in `security-report-part-2.md`, note 2. `DesignDao` still has no delete.
- New is only how easy it is: each shuffle that is followed by Save adds a row. The row holds values, sample texts and preset tags, and no text that the user typed.
- **What to do:** the delete in Milestone 5, as planned.

### Note 3 (carried): a debug build or a build signed with the fake key can open the database

As in `security-report-part-2.md`, note 1. The release APK is still signed with `CN=Motif Fake Release Key` (`s05`), and the signing files did not change (`s01`). **What to do:** as decided, a private key before the first real release.

### Note 4 (carried): the other notes

- **A typed collection name can stay in the saved state** after a process end, and **invisible characters are accepted** in a name (part 4, notes 1 and 2). The code of collections did not change.
- **`adb` reads the screen of an unlocked phone,** and **the passphrase stays in memory** (part 2, notes 4 and 5). Accepted.

## The main questions

### 1. `saveCopy`

- `RoomDesignRepository.componentTypeOf` looks for the stored name among the known types and answers null for any other. `saveCopy` then answers `Failed` before the insert. No `ComponentType.valueOf` is left there.
- **The test:** `a copy of a design with an unknown component type fails and writes nothing` uses the type "HOLOGRAM" and checks the answer and the rows.
- **It failed first,** with `No enum constant …ComponentType.HOLOGRAM` (`evidence/part-5/fail-first/save-copy-type.txt`). It passed in the full run on `4342536` (`s08`).
- Save and "Add to collection" both go through this function, so both are covered. By the code, the user sees "Couldn't save".

### 2. Values and locks

- They are fields of `DetailUiState`, inside `DetailViewModel`. The ViewModel has no `SavedStateHandle`, and `DetailRulesTest` now checks that (`s08`).
- **Tried on the debug build** (`s11`):

| Moment | Blur | Lock of "Spacing" |
|---|---|---|
| Before | 24 dp | On |
| After Shuffle | 20 dp | On, "Spacing" still 20 dp |
| After a turn to landscape and back | 20 dp | On |
| After a process end in the background | 24 dp | **Off** |

- **On the release build** the values did the same: "Corner radius" went from 32 to 15 dp, stayed 15 dp after a turn, and was 32 dp again after a process end (`s10`). The lock after a process end was only read on the debug build.
- So neither is in the saved state. If they were, they would have come back.

### 3. The saved state

| What | New? | Where |
|---|---|---|
| **The place of a grid:** the number of the first cell in view, and how far it is scrolled, in pixels | **Yes, own code** | `DesignGridPlace.kt`, `DesignGridPlaceSaver` |
| The open color row, by the name of its token | No | `DetailScreen.kt:132` |
| Whether a question is open, and the id of the design for "Remove from saved?" | No | `DetailScreen.kt:76`, `DesignGrid.kt:34` |
| Nav keys with ids | No. No key changed | `s01` |

- The place is a list of two whole numbers (`s17`). It holds no id, title or tag. It says only how far a grid was scrolled.
- Android shows only the size of the saved state: 4,744 bytes on the release build and 5,544 on the debug build, with Detail open (`s10`, `s11`).

### 4. `presets.json`

- It is read from the APK only. The file in the release APK is the one in the repository, by SHA-256 (`s06`), and it equals the JSON of section 6.8 of the brief (`s07`).
- The types refuse a range outside the shared token, an unknown option, a wrong set of colors and an empty list. A color must be `#RRGGBB`.
- A broken file would stop the app at the first shuffle. Nobody can change the file without building another APK, and `PresetsFileTest` reads the real one.

### 5. What Shuffle writes

- **Values:** each one comes from a checked preset, a shared range or the old recipe.
- **Template:** only one of the same component type can be picked. So the type of the parent, which `saveCopy` writes, still fits the new template.
- **Tags:** preset names and the old tags, at most 4. They are stored as JSON through a bound parameter, as before. No DAO changed (`s01`).
- **30 taps on Shuffle,** sent at nearly the same moment: the same process still ran, and the locked colors were the same (`s09`). By the code, a tap while a shuffle runs is ignored.

### 6. The icons

The three files have 803, 1,178 and 1,044 bytes. Each is one `vector` with one `path`, and has no link, entity or other element. The notice counts twenty icons, and there are twenty files. I did not compare them with the files at their source.

## What `adb` and the log show

- **Release build:** `run-as` answers "package not debuggable", the data folder "Permission denied", and the app has no folder in shared storage. Nine `dumpsys` calls hold none of the searched words (`s10`).
- **Debug build,** after a shuffled copy was saved: all 11 files were copied and searched for 20 words (titles, styles, tones, templates, tokens, colors) in 8-bit and 16-bit text, and in base64 for the longer ones. **No hit in any file.** As a control, the same search finds `SQLite format 3` in the database of WorkManager. `sqlite3` answers "file is not a database (26)" on a copy of `motif.db` (`s12`).

| Log | Lines | Lines of the app with a title, style, value or key material |
|---|---|---|
| Release build | 27,043 | 0 |
| Debug build | 10,437 | 0 |

The other hits are the marker of this test, the line of `adbd` that repeats it, and the tool that reads the screen (`s16`). SQLCipher still writes its known status line.

## What looked risky but isn't

- **`kotlin.random.Random`** is not safe for keys. Here it only picks colors and sizes.
- **`first { … }` in `withReadableText`** would throw if neither black nor white could be read. One of the two always reaches about 4.58 to 1, which is above 4.5.
- **`templates.first { … }`** would throw for an unknown template. By the code, Detail shows "This design no longer exists" for such a design, with no Shuffle button.
- **A design that is deleted during a shuffle:** `withShuffled` does nothing when no design is shown.
- **The new section about Supabase in `docs/motif.md`** is a plan for Milestone 11. No code of this part belongs to it.

## The points of the earlier reports

| Point | Found |
|---|---|
| Parts 2, 3 and 4, "Part 5": the fix of `saveCopy` | **Closed,** see 1 |
| Parts 2 and 3, "Part 5": values and locks of a shuffle stay in the ViewModel | **Closed,** see 2 |
| Part 2, "For part 3": say in the plan what goes into the saved state | **Closed** for the locks and the place of the grid (step 27 of the plan) |
| Part 3: `MainActivity` keeps emptying the extras | **Still true.** The file did not change. Two forged starts showed Feed (`s10`) |
| Parts 3 and 4: nav keys hold ids only | **Still true.** No key changed, and the rule passed (`s08`) |
| Part 1, note 2: "Try again" on the error screen | Closed in part 2. This part only adds a test of its size |
| Part 1, notes 3 and 4: passphrase in memory, status line of SQLCipher | Accepted, unchanged |
| Part 2, "Part 6": the key with StrongBox | Open, not for this part |
| Parts 2 to 4, "Milestone 5": the delete of designs, before a row holds a typed prompt or a picture | Open, not for this part (note 2) |
| Part 3, "Milestone 5": a design that opens by itself starts no generation | Open, not for this part. Shuffle calls no model |
| Part 4, "Milestone 5": a typed prompt does not stay in the saved state without a decision | Open, not for this part |
| Part 4: refuse invisible characters when names can come from outside | Open, not for this part |
| Parts 1 to 4: a private signing key before the first real release | Open, as decided (note 3) |

## Checks

| Check | Result | How it was checked |
|---|---|---|
| Secrets | PASS | None in the added lines. The hits are sentences about the planned backup (`s02`). The serial of the attached phone is in no tracked file and in no commit of the part (`s03`) |
| Logs, crash reports, analytics | PASS | `s02`, `s16`. The app has no analytics or crash reporting |
| Stored data | PASS, with notes 2 and 3 | `s10`, `s12` |
| Backup | PASS | `allowBackup` is false and the extraction rules are set (`s05`). No new try |
| Network | PASS | No network code in the 788 added main lines (`s02`) |
| Open doors | PASS | The same components as part 4 describes (`s04`, `s05`). Forged starts: `s10`. Motif has no filter for `VIEW` or `SEND` |
| Input from outside | PASS | See 4 and 5. The part takes none |
| Permissions | PASS | The same seven of Android and the app's own one (`s05`) |
| Libraries | PASS | No build file, version catalog or build logic changed (`s01`). So OSV was not asked again |
| Release build | PASS | Not debuggable, and the installed APK is the built one (`s13`). Release lint has no finding in the category Security in any of the 14 modules with a report (`s15`) |
| Tests | PASS | Read from the planner's full run on `4342536`: 1,411 tests, 0 failures (`s08`). I did not run them again |
| Its own encryption | PASS | Not changed. The files are still unreadable (`s12`) |
| WebView, login, biometrics, passwords or cards on screen, ads | Doesn't apply | The part has none |

## Not covered

- **The manifest line by line against part 4.** The evidence of part 4 is in another worktree, which was not to be touched. The sources did not change, and both have 233 lines.
- **The content of the saved state on a device.** Only its size is visible. What it holds comes from the code and from the process end in 2.
- **A stored design with an unknown component type on a device.** Only the unit test shows it.
- **An open template lock on a device.** It was only read in the code, and the unit tests cover it.
- **The icons against their source,** and a new question to OSV.
- **A real phone and a phone with root.** Part 6 uses the phone once.
- This finds common mistakes. It is not a penetration test.

## For later parts

- **Part 6 (the phone):** the key with StrongBox.
- **Milestone 5:** the delete of designs that are not saved. When Feed is filled by Shuffle, rows come without a tap on Save, so the delete matters more. `saveCopy` takes the component type from the parent. A new way to store a shuffled design must keep template and type together too.
- **Before the first real release:** a private signing key.

## State left on the device

`emulator-5556`: the release build is installed, with the same SHA-256 as `build/apks/app-release.apk`. It is a **new install** at "Choose your AI model", with nothing saved. The window has its normal size, airplane mode is off, and rotation by the sensor is on (`s13`). `/sdcard/ui.xml` was there before this test and was left.

The device was used for about 8 minutes. The first run (`s09`) stopped after the process end, because its script could only scroll down. The second run (`s10`) did the rest.

## Evidence

In `docs/features/milestone-4-library/evidence/part-5/security/`, git-ignored. The scripts are in `scripts/`.

| File | What |
|---|---|
| `s01-changed-config.txt` | Config, database and nav key files that changed (none), and what changed after the APK files |
| `s02-calls-secrets.txt`, `s03-serial.txt` | Calls and secrets in the added lines, and the serial of the phone |
| `s04-release-manifest.txt`, `s05-release-badging.txt`, `s06-apk-content.txt` | Manifest, permissions, signature and files of the release APK |
| `s07-presets.txt` | `presets.json` compared with the brief |
| `s08-tests.txt`, `s08-planner-commit-after.txt` | Results of the tests behind the points, from the planner's run |
| `s09-release-steps.txt`, `s10-release-steps.txt`, `s10-release-logcat.txt` | The steps on the release build and the log |
| `s11-debug-steps.txt`, `s11-debug-logcat.txt`, `s12-debug-files.txt` | The steps on the debug build, its log and the search of its files |
| `s13-end-state.txt` | State at the end |
| `s14-lint-release-output.txt`, `s15-lint-security.txt` | Release lint |
| `s16-log-search.txt`, `s17-saved-state-code.txt` | The search of the logs, and what goes into the saved state |

## Questions for the developer

None.
