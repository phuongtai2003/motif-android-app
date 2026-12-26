# Milestone 4, part 3: security report (two panes and the foldable)

26 December 2026, commit `f78ff8b` on `milestone-4/3g-part-3-reports`, compared with `main`. The last commit with code is `1888875`; after it only docs, rules and one Maestro flow changed (`s18`).
Device: `emulator-5556` (`Motif_No_Model`, release build of `1888875`, window of 1280 x 800 dp for the test). No other emulator and no real phone was used.

Security tester: Claude (Opus), did not build the part. File names such as `s07` are the saved outputs in `docs/features/milestone-4-library/evidence/part-3/security/`, listed at the end. A claim that comes only from reading code says so.

## Verdict

**Ready.** 0 must fix, 0 should fix, 4 notes. This is also the result of test case T-30: **PASS**.

- **Permissions and open doors.** The manifest of the release APK is the same as the one of part 2, line for line.
- **Libraries.** Three new libraries, not two: `adaptive-navigation` comes along with `adaptive-navigation3`. None has a permission, a component or a flaw known to OSV.
- **Saved state.** One new entry: the width of the left pane, as a few numbers. Nothing private.
- **Nav keys** hold ids only, and `MainActivity` still empties the extras of its intent.

| # | Finding | Rating | State | Blocks merge? |
|---|---|---|---|---|
| 1 | The plan says under "What is kept" that the saved state gets nothing new. It gets the pane width | Note (docs) | New, harmless. "Changes to the plan" already corrects it | No |
| 2 | `adaptive-navigation` 1.3.0 is a new library too, and neither the plan nor the docs name it | Note (docs) | New, harmless | No |
| 3 | A debug build, or a build signed with the public fake key, can open the database | Note | Carried from parts 1 and 2 | No |
| 4 | Other open notes of part 2: a copy stays after "Remove from saved", `saveCopy` trusts the stored component type, the screen can be read over `adb`, and the passphrase stays in memory | Note | Carried, not changed by this part | No |

## What needs protecting

- **The user's saved designs,** the passphrase of the database and its Keystore key. This part changes no file in `data`, `domain`, `:core:database` or `:core:datastore` (`s03`).
- **In:** taps, the size of the window and the state of the fold. No intent, link, file or server gives this part a value.
- **Kept:** the saved state of the activity, see below. No new file and no new column.
- **Out:** nothing.

## Problems

**None found.**

## Notes

### Note 1 (new, docs): the saved state gets the pane width

Harmless, see "The saved state" below. The section "What is kept" of `plan-part-3.md` still says "This part adds nothing". The entry "Step 4" in "Changes to the plan" says what is true. **What to do:** nothing, or one word in that section.

### Note 2 (new, docs): a third new library

`adaptive-navigation3` needs `adaptive-navigation`, so it is in the app as well (`s11`). It was checked like the others. **What to do:** nothing, or name it in the library table of `docs/project-overview.md`.

### Note 3 (carried): a debug build or a build signed with the fake key can open the database

As in `security-report-part-2.md`, note 1. The signing files did not change (`s03`). **What to do:** as decided, a private key before the first real release.

### Note 4 (carried): the other notes of part 2

- **"Remove from saved" keeps the row** (note 2 there). There is still no delete in the code (`s18`). It comes with Milestone 5.
- **`saveCopy` trusts the stored component type** (note 3 there). The line is still there, `RoomDesignRepository.kt:50` (`s18`). Fix it with part 5 at the latest.
- **`adb` reads the screen of an unlocked phone, and the passphrase stays in memory** (notes 4 and 5 there). Accepted.

## The questions of T-30

### 1. No new permission and no new component

- **The release APK:** the whole manifest was compared with the one saved in part 2. **All lines are the same** (`s02`). So are the permissions, the SDK versions and the start activity (`s01`).
- **Permissions:** the same seven of Android and the app's own `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. They come from `:data:generation`, WorkManager and `androidx.core` (`s01`, `s04`).
- **Components:** none comes from an adaptive library. The merger report names these libraries only for their `minSdkVersion` (`s04`). `MainActivity` is still the only activity, with the launcher filter only.
- **The library files themselves** have a manifest with only a `minSdkVersion`, and no keep rules (`s12`).

### 2. The new libraries

| Library, all 1.3.0 | State | OSV |
|---|---|---|
| `adaptive` | In the app since part 2, now named in the catalog | None known |
| `adaptive-layout` | New | None known |
| `adaptive-navigation3` | New | None known |
| `adaptive-navigation` | New, comes with `adaptive-navigation3` | None known |

- **OSV** was asked for each name with and without `-android` (`s14`). As a control, an old OkHttp that is not in the app was asked too, and OSV named its known flaw. Only public names and versions were sent.
- **Nothing else changed:** 212 entries before, 218 now. The six new ones are the three new libraries, each with its `-android` entry. No other library changed its version (`s11`).
- **Pinned:** the Compose BOM 2026.12.00 sets the versions (`s10`).
- **Code:** no class in the four names a connection, a WebView, a log, a file, reflection, an intent or the clipboard (`s12`).

### 3. Nav keys hold ids only

No `NavKey` file and no ABI dump changed (`s03`). `DetailNavKey` holds a `DesignId`, which is one number. The other seven keys hold nothing (`s07`).

The key of a screen now starts with its destination (`BackStacks.kt:58`). It is made of the names of the keys and the id of the design, so it holds nothing new that is private.

### 4. The saved state

What the app puts there, by the code (`s07`):

| What | New? |
|---|---|
| The two back stacks and the selected destination | No |
| Small values of the screens: scroll positions, the open color row, the model that waits for the notification answer, whether the "Start fresh" question shows | No |
| **The pane width,** from `rememberPaneExpansionState` in `PaneScenes.kt:48` | **Yes** |

**What exactly is saved for the pane width.** The sources of `adaptive-layout` 1.3.0 write one key and five values:

1. the kind of key: 0, the default one, with no value
2. the width of the first pane, as a whole number
3. the share of the first pane, as a decimal number
4. the place of a drag, as a whole number
5. the kind of anchor: here "from the start"
6. the place of the anchor: 400, 600 or 800, in dp

No id, title, tag or time is in it. It tells only how wide the window is. The app has no drag handle, so the user can't change the values.

**A change in what a number means:** with two panes the app opens the first design by itself. So the back stack can hold the id of a design that the user never tapped. It is the same kind of value as before.

**On the device:**

- Android names only the size of the saved state: 4,428 bytes with two panes and Detail open. Four `dumpsys` services hold no title, no prompt and no nav key (`s15`).
- The process was ended in the background. After the next start the app showed two panes with "Slow Harbor", the design that was selected before, and not the first one (`s15`). So the saved state is read back correctly.

### 5. `MainActivity` still empties the extras

- `MainActivity.kt` and its test did not change. The first line of `onCreate` is still `intent.replaceExtras(Bundle.EMPTY)`, and its test passed (`s08`).
- **Tried in the wide window,** because an app that opens a design by itself could have made this a new way in. Started with extras that name `BenchmarkNavKey`, `DetailNavKey` and design 3, and with the address `motif://detail/3`, the release build both times showed Feed with its **first** design, "Tidal Glass" (`s15`).

### 6. Nothing else was added

| What | Result |
|---|---|
| Deep link, intent filter, exported component, permission | None. `VIEW` and `SEND` without a component find no activity (`s02`, `s15`) |
| Network call, log line, file, intent, clipboard | None in the 381 added lines of the main sources. The same search finds 16 older files, so it works (`s05`) |
| Secrets | None in the added lines. The serial of the attached phone is in no commit of the part and in no tracked file (`s06`) |
| Backup rules, keep rules, build logic, signing files | Not changed (`s03`) |

### 7. The points of the earlier reports

**"For part 3" in `security-report-part-2.md`**

| Point | Done? |
|---|---|
| 1. Nav keys keep to ids, values that must live through a turn are in the ViewModel, and the plan says what goes into the saved state | **Yes.** Changed values stay in the ViewModel. The plan lists the saved state, with the correction of note 1 |
| 2. The new pane libraries: pinned, no permission, no component, OSV | **Yes,** and `adaptive-navigation` too |
| 3. `MainActivity` keeps emptying the extras, and no deep link comes | **Yes** |

`security-report-part-1.md` has no list for part 3. Its open points are in notes 3 and 4.

**"Points of earlier reports" in `plan-part-3.md`.** The test results are those of `end-of-part/test-results/`, copied in `s18`. I did not run the tests again.

| Point | Done? |
|---|---|
| Nav keys and saved state | **Yes,** see 3 and 4 |
| The new pane libraries | **Yes,** see 1 and 2 |
| Extras and deep links | **Yes,** see 5 and 6 |
| The grid comes back up to one row higher with a rail | **Yes, as planned:** with two panes the rail stays. For one pane it is still a known gap, and `docs/project-overview.md` says so |
| No test draws the bar at 200% font size | **Yes:** four pictures, two of the bar and two of the rail with two panes |
| Two stacks hold the same Detail key | **Yes:** "the same design in Feed and in Library keeps two values" passed |
| A wide window has up to 7 columns | **Yes:** the test for 2, 3 and 4 columns passed, and the pane pictures match |
| The first frame of the selected cell | **Yes, looked at** by the planner (`device-runs.md`). "Pick a design" shows for about a third of a second at a cold start. The developer decides if it stays |
| A foldable emulator | **Yes:** `Motif_Foldable` was made and T-28 ran on it (`device-runs.md`) |

## What looked risky but isn't

- **A design opens without a tap.** `SelectFirstDesign` only puts a `DetailNavKey` on the back stack. By the code, `DetailViewModel` only reads when it opens: it writes nothing, asks no model and downloads nothing.
- **An experimental API.** It only draws. A later version can change or remove it, which is a matter of upkeep and not of security. `PaneRulesTest` keeps it in one file.
- **The fold.** `TabletopFold.kt` reads only the place of the hinge. This needs no permission, and the value is not kept.

## Logs

The whole log of the device was saved over four starts of the release build, a tap on another design, two turns and the restart from the saved state (`s15`). 20 patterns were searched, the same as in part 2 (titles, slot texts, the prompt, tags, colors, column names, key material): **0 lines** (`s16`). SQLCipher still writes its known status line, which is a result code.

## Checks

| Check | Result | How it was checked |
|---|---|---|
| Secrets | PASS | `s06` |
| Logs, crash reports, analytics | PASS | `s05`, `s16`. The app has no analytics or crash reporting |
| Stored data | PASS, with notes 1, 3 and 4 | `s03`, `s07`, `s15` |
| Backup | PASS | The settings in the APK are the same as in part 2 (`s02`). No new try |
| Network | PASS | No network code in the part or in the new libraries (`s05`, `s12`) |
| Open doors | PASS | `s02`, `s04`, `s15` |
| Input from outside | PASS | `s08`, `s15` |
| Permissions | PASS | `s01`, `s02` |
| Libraries | PASS | `s10`, `s11`, `s12`, `s14` |
| Release build | PASS | Not debuggable, and the installed APK is the built one (`s17`). Release lint has no finding in the category Security in any of the 14 modules with a report (`s13`). Feed shows no button for the test screen (`s15`) |
| WebView, login, biometrics, its own encryption, passwords or cards on screen, ads | Doesn't apply | The part has none, and changes no encryption |

## Not covered

- **The content of the saved state on a device.** Only its size is visible without root. What it holds comes from the code of the app and the sources of the library.
- **What `adb` can read of the app's files, and the two kinds of backup.** Checked in parts 1 and 2. This part changes nothing there, so they were not repeated.
- **The debug build.** Only the release build was tried.
- **A real foldable and a real phone.** Part 6 uses the phone once.
- This finds common mistakes. It is not a penetration test.

## For later parts

- **Part 4 (collections):** as in `security-report-part-2.md`: bind the name that the user types in SQL, and keep it out of nav keys and logs. New from this part: a collection screen that becomes a left pane gets its destination and its key into the name of the screen, and that name is in the saved state. So its nav key must hold the id of the collection and never its name.
- **Part 5 (shuffle):** the fix of `saveCopy`. Values and locks that must live through a turn stay in the ViewModel.
- **Milestone 5:** the delete of designs that are not saved. When a design is made by the model, check that the first design that opens by itself starts no generation.
- **Before the first real release:** a private signing key.

## State left on the device

`emulator-5556`: the release build of `1888875` is still installed, with the same SHA-256 as the built file. The window is back to 1344 x 2992 px at 480 dpi, and rotation by the sensor is on (`s17`). Nothing was installed, cleared or saved.

## Evidence

In `docs/features/milestone-4-library/evidence/part-3/security/`, git-ignored. The first line of each file is its command, except for the log. The scripts are in `scripts/`. The comparisons use the saved outputs of part 2 in the worktree `m4-part-2`.

| File | What |
|---|---|
| `s01-release-badging.txt`, `s02-release-manifest.txt` | Permissions and manifest of the release APK, compared with part 2 |
| `s03-manifest-sources-diff.txt`, `s04-manifest-blame.txt` | Manifest sources, build files, nav keys and data modules against `main`, and where each manifest entry comes from |
| `s05-log-network-file-calls.txt`, `s06-secrets-and-serial.txt` | Calls and secrets in the added lines, and the serial of the phone |
| `s07-saved-state-code.txt` | What goes into the saved state, with the source of the library |
| `s08-mainactivity.txt` | `MainActivity`, its test and its result |
| `s09-lint-security.txt`, `s13-lint-release.txt` | Security findings of debug lint and release lint |
| `s10-dependencies.txt`, `s11-library-changes.txt` | All libraries of the release, and what changed since part 2 |
| `s12-new-library-aars.txt`, `s14-osv.txt` | The files of the adaptive libraries, and the answers of OSV |
| `s15-panes-steps.txt`, `s15-panes-logcat.txt`, `s16-log-search.txt` | Forged starts, two panes, turns and the restart on the release build, with the whole log and its search |
| `s17-end-state.txt`, `s18-earlier-points.txt` | State at the end, and the tests behind the earlier points |

## Questions for the developer

None that block the merge.
