# Milestone 4: security report (the whole milestone)

27 December 2026, commit `433c46d` on `milestone-4/6f-fix-round`. The first judgement was at `520bc6f`, the second at `73c5be1`. What changed after each was judged again: see "After the fix rounds". Part 6 is compared with `main` (`e0c7120`), and the release APK with the one of part 5.
Devices: none was changed. `emulator-5556` (`Motif_No_Model`, release build of `ac61bdd`) was only read, for a few seconds, in the first round. The later rounds used no device. The files of the real phone, a vivo V2352A with Android 16, were judged from the evidence that the planner saved. No screen was used.

Security tester: Claude (Opus), did not build the milestone. File names such as `s06` are the saved outputs in `docs/features/milestone-4-library/evidence/part-6/security/`, listed at the end. `vivo/` and `end-of-part/` are folders of `evidence/part-6/`. A claim that comes only from reading code says so.

## Verdict

**Ready.** 0 must fix, 0 should fix, 7 notes. This is also the result of test case T-15: **PASS**.

- **The name rule** does what AC-51 says, clause by clause, and nothing in the app writes a name without it. It now also accepts the arrow U+2194 after the joiner, and this lets nothing worse through. Names that look the same are a known gap (notes 1 and 2).
- **The phone:** the database can't be read as plain SQLite, its files are private, and the key is in the trusted environment of the phone. The test copy is not in the repository, and the phone ended with the clean debug build.
- **The release APK** has the same manifest as in part 5, line for line. So the permissions and components are the same.
- **Libraries:** OSV knows no flaw in any of the 218 library entries of the release.
- **Earlier notes:** 25 points of parts 1 to 5. 12 are done, 8 are open and accepted, 5 are moved to a later milestone.

| # | Finding | Rating | State at `433c46d` | Blocks merge? |
|---|---|---|---|---|
| 1 | The joiner U+200D is also accepted beside signs that are no emoji | Note (robustness) | **Settled in words.** AC-51 and the docs name the Unicode kinds as the code reads them. The names that can look the same are a known gap | No |
| 2 | A name can still look exactly like another one, for example "Jazz" with an emoji selector at its end | Note (robustness) | **A known gap, now named.** Not named: other kinds of spaces, and an accent as its own character | No |
| 3 | A debug build, or a build signed with the public fake key, can open the database | Note | Open. Moved to Milestone 11 | No |
| 4 | A design stays in the database after "Remove from saved" | Note (privacy) | Open. Moved to Milestone 5 | No |
| 5 | StrongBox has still run on no device | Note | **The two docs lines are fixed.** StrongBox stays a known gap, now named rightly | No |
| 6 | Eight open points were named only in the security reports | Note (docs) | **Fixed,** all eight are in `docs/project-overview.md` | No |
| 7 | The model files on the phone are readable for everyone by their mode, but not by their folder | Note | Known since Milestone 3, part 8. Nothing to do | No |

## What needs protecting

- **The saved designs and the names of collections,** the only text that the user types and the app keeps. Later also typed requests and pictures.
- **The passphrase of the database and its Keystore key.**
- **In:** taps and the keyboard. No link, file, intent or server gives this milestone a value.
- **Kept:** in the encrypted database. The saved state gets ids, scroll places, flags and a typed collection name (point 18 below).
- **Out:** nothing.

## Problems

**None found.**

## Notes

### Note 1 (robustness): the joiner passes beside signs that are no emoji

- **What the code does:** a run over every character (`r2-s04`) found that before the joiner the kinds "other symbol" and "modifier symbol" and U+FE0F are accepted, and after it the kind "other symbol" and the arrow U+2194. "Modifier symbol" holds the five skin tones and 120 other signs, such as `^`, a backtick and ´.
- **What AC-51 says now** (`ec03abb`): the same, on both sides of the joiner. It names `^` as an example, and says that the rule reads the kind and not whether a character is an emoji. **Every clause is exact.** The words "a skin tone", which were not exact at `73c5be1`, are gone.
- `docs/motif.md` line 1149, the known gap in `docs/project-overview.md` line 481 and the plan say the same.
- **Who could misuse it:** nobody but the user, because no name comes from outside.
- **What to do:** nothing.

### Note 2 (robustness): a name can still look like another one

- **Accepted beside an existing "Jazz"** (`s06`, and the same in `r2-s03`): "Jazz" with a selector U+FE0F, a filler U+3164, U+FFA0 or U+115F, a blank Braille pattern or a selector U+E0100 at its end, and with U+034F, U+180B or U+17B4 inside. And "Jazz" with a Cyrillic "а".
- **Accepted beside "Music app":** two spaces, a no-break space or a hair space between the words. **Accepted beside "Café":** the same word with the accent as its own character.
- **State:** the known gap in `docs/project-overview.md` line 480 now says that such a character can hide in a normal name, and names the Cyrillic letter. The spaces and the accent are not named. That is a detail.
- **Who could misuse it:** nobody but the user. A design never goes into a wrong place by itself, because the app works with ids and not with names.
- **What to do:** nothing now. **Milestone 11** lets names come from Supabase through the same rule (`docs/motif.md` line 1424), so think again there.

### Note 3 (carried): a debug build or a build signed with the fake key can open the database

- The release APK is still signed with `CN=Motif Fake Release Key` (`s08`). The key and its password are in the public repository (`s04`).
- **On the release build** `adb` reads nothing: "Permission denied" for the database, the passphrase file and the folder, and `run-as` answers "package not debuggable" (`s13`).
- **The real phone has a debug build now,** so `run-as` can read its files, as before the block. After the block its Feed shows the sample designs, and none is marked as saved in the lines that were kept (`vivo/state-after.txt`).
- **What to do:** as decided, a private key before the first real release. `docs/motif.md` puts it at the start of Milestone 11 (lines 1206 and 1449).

### Note 4 (carried): "Remove from saved" keeps the design

- `DesignDao` still has no delete. `docs/motif.md` line 1155 plans it: "From Milestone 5 on, delete unsaved designs after 30 days".
- Row 5 of the table of milestones in section 11 (line 1200) still does not name this delete. So it is easy to miss.
- **What to do:** build it in Milestone 5, before Milestone 6 stores a typed request and Milestone 10 a picture.

### Note 5 (carried): StrongBox

- The vivo names no StrongBox feature. So the fallback ran there, as AC-3 allows. The path with StrongBox has run on no device.
- The two lines of `docs/project-overview.md` that were out of date are fixed (`bb7f399`): line 453 says what the vivo showed, and line 431 has the OSV answer of 27 December 2026.

### Note 6 (docs): fixed

The eight points were 3, 4, 9, 17, 18, 19, 23 and 25 of the table below. All are in the known gaps of `docs/project-overview.md` now: lines 461 to 463, 486 and 499 to 502.

### Note 7 (known): the mode of the model files

- Both model files on the phone have the mode `-rw-rw-rw-`. `security-report-part-8.md` of Milestone 3 has this already, under "Who can read a model file": files that are copied with `run-as` get this mode, and files that the app downloads get `-rw-------`.
- It opens nothing. The data folder of the app above them is `drwx------` (`vivo/state-before.txt`), so no other app gets that far.
- **What to do:** nothing.

## 1. The name rule

The probe called the real `checkCollectionName`: 44 names at `520bc6f`, then the same 44 and 46 new ones at `73c5be1`, and every Unicode character on each side of the joiner. The first run was a scratch test that was deleted again (`scripts/ScratchNameProbeTest.kt.txt`). The second one called the compiled class from a small Java program (`scripts/Probe.java`).

**The wider rule** (`r2-s03`, `r2-s04`):

| Tried | Answer |
|---|---|
| The 44 names of the first round | All the same answers |
| 🙂‍↔️, with and without U+FE0F, and with a skin tone | Accepted, as AC-51 says |
| The joiner and the arrow after a letter, a digit or a space, and at the start | Refused |
| The joiner at the end, two joiners in a row, a joiner after the arrow | Refused |
| The arrow before the joiner | Refused. With U+FE0F between them it is accepted, as AC-51 says |
| Ten other arrows of the mathematical kind, and `+`, `<`, `=`, U+2212, U+221E, `$`, a letter, U+FE0F or a skin tone after the joiner | Refused |
| ↕ U+2195 and ⬌ U+2B0C after the joiner | Accepted. Both are of the kind "other symbol" |
| A zero width space or an override beside the arrow | Refused |
| Every character after the joiner | Only "other symbol" and U+2194 |
| Every character before the joiner | "Other symbol", "modifier symbol" (the five skin tones and 120 other signs) and U+FE0F, as AC-51 says (note 1) |
| Every control, format and separator character between two letters | Refused, all of them |

So the wider rule lets through one new kind of name: a sign with the arrow, with a joiner between them. It can look like the same name without the joiner. It hides no text and is the case of note 1. Nothing of AC-51, as it reads at `433c46d`, was found to be untrue.

| Question | Answer |
|---|---|
| Is what AC-51 names refused? | **Yes.** Also marks and overrides for the writing direction, the word joiner, tag letters, U+0085 and the null character (`s06`) |
| The order of trim and check | **Safe.** The name is trimmed first, and the trimmed name is checked and stored. A tab or a line separator at the end is cut off. A zero width space before a space at the end is refused |
| Two joiners in a row | Refused |
| Is there another caller that writes a name? | **No.** Only `CreateCollection` and `RenameCollection` call `create` and `rename` of the repository, and only `RoomCollectionRepository` calls the DAO. There is no import and no restore. The new `CollectionRulesTest` checks who calls the **check**, not who **writes** a name. A later file that calls the repository directly would not be found. That matters for the restore of Milestone 11 |
| Does the database guard it too? | Only against the same name: the index on `name` is unique, without regard to the case of the letters A to Z (`CollectionEntity.kt`). It does not know invisible characters |
| SQL | The name is a bound parameter in the insert and in `rename` (`CollectionDao.kt`) |
| The tests | `CollectionNameTest`, `CreateCollectionTest`, `RenameCollectionTest` and `CollectionNameDialogTest` passed, also at `73c5be1` (`s15`, `r2-s08`) |

**The gaps that the plan and the docs name.** Each is a note at most, because a name comes only from the user:

- **A letter or symbol that draws nothing,** and a name of only a selector or an accent. Confirmed. See note 2 for more.
- **The flags of England, Scotland and Wales, and Persian and some Indian words, are refused.** This is a matter of use and not of security. The England flag was tried and is refused.
- **An emoji that is newer than the tables of an old phone.** The rule then refuses it, which is the safe side.
- **A stored name is not checked again.** It harms nothing: no name was stored by a release to other people yet.

## 2. The files of the phone

| What | Found | Evidence |
|---|---|---|
| The database is not plain SQLite | **Yes.** The first bytes are `843a dd3c be12 5d89`, not `SQLite format 3` | `vivo/key/key-probe.txt` |
| Files in `databases/` | `motif.db`, `-shm`, `-wal` and `.lck` are `-rw-------` | `vivo/state-after.txt` |
| The passphrase file | In `no_backup/`, `-rw-------`, 60 bytes: 12 for the IV, 32 for the passphrase, 16 for the check of GCM | `vivo/key/key-probe.txt` |
| The other files there | The database of WorkManager. One of them is `-rw-rw----`, and its group is the app itself | the same file |
| Who made the key | The release build. The passphrase file is from 11:51, and the test copy started at 11:54 | the same file |
| The level of the key | 1, the trusted environment. The key is kept outside Android itself, but not in a chip of its own | the same file |
| The test copy | Adds one log line with the level only. No key and no passphrase is in it | `vivo/key/probe.diff` |
| Is the test copy in the repository? | **No.** The tag `MotifKeyProbe` is in no source file. `git log -S MotifKeyProbe --all` finds one commit, the plan that describes it. Of five APK files only the test copy holds the tag | `s03`, `s14` |
| The phone at the end | **The clean debug build.** The SHA-256 of the installed APK, `a249fa9f…`, is the one of `after-ac61bdd-debug.apk`. No line with the tag in the last start | `vivo/state-after.txt`, `vivo/apks/sha256-and-signers.txt` |

- The builds on the phone are from `ac61bdd`. Since then one source file of the app changed, `CollectionName.kt` in the second fix round. So by the code the phone still refuses 🙂‍↔️. The files, the key and the database are not touched by it, so this section holds.
- The scratch worktree is no longer in `git worktree list`. Its folder `.claude/worktrees/m4-part-6-phone` is still there with empty folders and no file. It is git-ignored and harmless.
- `vivo/key/first-start-logcat.txt` has only 10 chosen lines. So it does not prove that the first start on the phone logged nothing private. The log of the same code was searched in parts 4 and 5.

## 3. The release APK

Built from scratch on `73c5be1`, SHA-256 `d1d3ac58…`. The one of the first round was `49a1f7c1…`, from `520bc6f`. Both are compared with the evidence of part 5. The newest one, `aadc5863…` from `ec03abb`, equals the one of `73c5be1` except for the file that names the commit, and has the same signer. So the table holds for it too.

| What | Result | Evidence |
|---|---|---|
| Manifest | **The same, all 233 lines,** as at `520bc6f` and as in part 5 | `r2-s06`, `s07` |
| Permissions | The same seven of Android and the app's own one | `r2-s07` |
| Components | The same. Exported: `MainActivity` with the launcher filter, and one service and two receivers of the libraries, behind `BIND_JOB_SERVICE` or `DUMP` | `r2-s06` |
| Backup | `allowBackup` is false, and the extraction rules exclude every domain | `r2-s06` |
| Debuggable, plain HTTP | Neither is set. With target SDK 37 both are off | `r2-s06` |
| Signer | The same fake key (note 3) | `r2-s07` |
| Native libraries and assets, at `520bc6f` | 31 files with the same names as in part 5. Only the two start profiles have another size, by 56 and 3 bytes | `s09` |
| The six JSON files, at `520bc6f` | The same as in the repository, by SHA-256 | `s10` |
| `73c5be1` against `7e26fd5`, the first fix round | 180 entries in both. Three differ: `classes.dex` (8 bytes longer), one start profile, and the file that names the commit. So libraries and JSON files are the same. One source file of the app changed between the two | `fix-round-2/end-of-part/apk-compare.txt` |
| `ec03abb` against `73c5be1` | 180 entries in both. Only the file that names the commit differs | `fix-round-2/end-of-part-2/apk-compare.txt` |
| `7e26fd5` against `520bc6f` | The same, except for the file that names the commit | `fix-round/end-of-part/apk-compare.txt` |

## 4. Libraries

- **One batch question to OSV** with 218 names and versions, and nothing else (`s02-osv-request.json`). **No entry came back** for any of them.
- **The last part that asked** was part 3, for the four adaptive libraries. The list of all libraries is the same as in part 3: none new, none gone, none with another version (`s01`).
- guava is still at the fixed version 33.7.2-android.
- OSV was not asked again in the second round, because no build file and no version changed (`r2-s01`).
- An empty answer means that OSV knows nothing. It does not prove that a library has no flaw.

## 5. The state of every note of parts 1 to 5

"P2" is `security-report-part-2.md`, and so on. "Overview" is `docs/project-overview.md`, and "brief" is `docs/motif.md`. A note that several reports carry has one row.

| # | From | What it said | State now | Where |
|---|---|---|---|---|
| 1 | P1 note 1, P2 note 1, P3 note 3, P4 note 3, P5 note 3 | A debug build or a build with the fake key can open the database. A private key before the first release | **Moved** to Milestone 11 | Brief, lines 1206, 1449 and 1461. Overview, line 405. Note 3 |
| 2 | P1 note 2 | The error screen can lead to the loss of designs that can still be read | **Done** | `8c70a0a`: "Try again" and a softer text. That it was not tried with such a file is a known gap (Overview, line 456) |
| 3 | P1 note 3, P2 note 5, P3 to P5 note 4 or 5 | The passphrase stays in memory | **Open,** accepted | `DatabasePassphrase.kt`, `keptPassphrase`. Overview, line 461 |
| 4 | P1 note 4, P2 note 5, P4 note 5 | SQLCipher logs a status line | **Open,** accepted | A result code of the library, not the key. Overview, line 462 |
| 5 | P1 "Not checked", P2 to P5 "Part 6" | The key with StrongBox | **Open.** The fallback has now run on a real phone | `vivo/key/key-probe.txt`. Overview, line 453. Note 5 |
| 6 | P2, from the test report of part 1 | The saved logs held only chosen lines | **Done** | Parts 2 to 5 saved whole logs |
| 7 | P2 note 2, P3 note 4, P4 note 4, P5 note 2 | A copy stays after "Remove from saved". Build the delete before a row holds a typed text or a picture | **Moved** to Milestone 5 | Brief, line 1155. Note 4 |
| 8 | P2 note 3, P3 note 4, P4 note 5 | `saveCopy` trusts the stored component type | **Done** | `86a4b54`, `componentTypeOf`. Its test passed (`s15`) |
| 9 | P2 note 4, P3 note 4, P4 note 5, P5 note 4 | `adb` reads the screen of an unlocked phone | **Open,** accepted | True for every app. Overview, line 499 |
| 10 | P2 "For part 3" 1 | Nav keys hold ids only, and the plan says what goes into the saved state | **Done** | `f3c0d01`, the test `no nav key holds a text`. All eleven keys read |
| 11 | P2 "For part 3" 2 | Check the new pane libraries | **Done** | P3, and section 4 here |
| 12 | P2 "For part 3" 3 | `MainActivity` empties the extras, and there is no deep link | **Done,** still true | `MainActivity.kt`, line 32. The manifest has only the launcher filter |
| 13 | P3 note 1 | The plan did not name the saved pane width | **Done** | `86f8490` |
| 14 | P3 note 2 | The docs did not name `adaptive-navigation` | **Done** | `86f8490`. Overview, the row "Two panes" of the libraries |
| 15 | P2 and P3 "Part 4" | Bind the typed name in SQL, and keep it out of nav keys and logs. The key holds the id | **Done** | `CollectionDao.kt`, `CollectionNavKey.kt`. P4 searched the files and logs |
| 16 | P2 "For part 3", P3 "Part 5" | Values and locks stay in the ViewModel | **Done** | `9d4e73f`. The test `DetailViewModel has no SavedStateHandle` passed |
| 17 | P3 "Milestone 5" | A design that opens by itself starts no generation | **Moved** to the milestone in which a model makes designs | Overview, line 502. Today nothing in Detail can start one: `DetailRulesTest` |
| 18 | P4 note 1, P5 note 4 | A typed collection name can stay in the saved state after a process end | **Open,** accepted | `CollectionNameDialog.kt`, line 40. Overview, line 486 |
| 19 | P4 "Milestone 5" | A typed request must not stay in the saved state without a decision | **Moved** to Milestone 6, which builds the field for it | Overview, line 501 |
| 20 | P4 note 2, P5 note 4 | Invisible characters are accepted in a name | **Done** | `883924c`, `d56521b`, `9cac51b`. The rest is in Overview, lines 480 to 485, and in notes 1 and 2 |
| 21 | P4 "For later parts" | Refuse them when names can come from outside | **Done** early | The restore must use the same rule: brief, line 1424 |
| 22 | P5 note 1 | A change during a shuffle can be lost | **Open,** a known gap | Overview, line 493 |
| 23 | P5 "Milestone 5" | A new way to store a shuffled design keeps template and type together | **Moved** to Milestone 5 | Overview, line 500 |
| 24 | P2 "Input" | `save` answers `Written` for a design that is gone | **Open,** a known gap | Overview, line 466 |
| 25 | P2 and P4 "Not covered" | The log of a write that fails on a device was never seen | **Open** | The app logs nothing there. What SQLCipher logs is not known. Overview, line 463 |

**Done: 12** (2, 6, 8, 10 to 16, 20, 21). **Open: 8** (3, 4, 5, 9, 18, 22, 24, 25). **Moved: 5** (1, 7, 17, 19, 23).

## After the fix rounds

**What changed from `520bc6f` to `73c5be1`** (`r2-s01`). The commit after `520bc6f` holds only this report. Then came 18 commits:

- **One file of the app:** `CollectionName.kt`. The arrow U+2194 may stand after the joiner (`9cac51b`, decision 52).
- **Tests:** two new good names and one refused one, and architecture rules for the sheets, the panes in `:app` and the name check (`87a9641`).
- **Words:** AC-51, decisions 50 to 52, the known gaps, `docs/motif.md`, `conventions.md`, the plan and the test report.
- **Not changed:** no build file, version catalog, manifest, resource, asset, keep rule, signing file, schema or flow.

**What was judged again:** the name rule (section 1), notes 1, 2, 5 and 6, the release APK (section 3), and secrets in the new commits. The other parts rest on files that did not change.

**What changed from `73c5be1` to `433c46d`** (`r3-s01`): three commits, and no file outside `docs/` and `.claude/`. They hold this report, the new words of note 1 and the numbers of the last run. The code is the one that was judged at `73c5be1`. No secret and no word with the shape of a serial number is in them, apart from the window size and the starts of two SHA-256 values of this report (`r3-s02`).

**The runs passed on `ec03abb`.** I read them from the saved files and did not run them:

- **The full check from scratch:** exit 0, 1,427 tests, 0 failures. The release build, the comparison of the pictures and the Python tests passed too (`DONE.txt`, `test-counts.txt` and `check-output.txt` in `fix-round-2/end-of-part-2/`).
- **All thirteen flows:** exit 0, eleven of them with the new release build on `emulator-5556` (`fix-round-2/flows/runs.txt`). The installed APK there has the SHA-256 of the one from `ec03abb`, is not debuggable, and nothing saved and no collection was left (`state-after.txt`).

The check at `73c5be1` had failed because of this security test: Spotless also reads Kotlin files that git ignores, and a probe script in the evidence had a line that was too long. No file there ends in `.kt` any more (`r2-s05`), and `conventions.md` has a line about it now.

## Checks

| Check | Result | How it was checked |
|---|---|---|
| Secrets | PASS | No secret in the added lines or messages of `main..HEAD`. The only key in the tree is the fake one (`s04`). None in the newer commits (`r2-s02`, `r3-s02`) |
| The serial number of the phone | PASS | In no tracked file, no commit message and no change of `main..HEAD`, and in the history of no local or fetched branch. A control search with "V2352A" does find files (`s03`). For the newer commits the number itself was not searched, because no device was to be asked. Instead every word with the shape of a serial number was looked for. The only hits are a window size, 1280x800, and the starts of two SHA-256 values of this report (`r2-s02`, `r3-s02`) |
| Logs, crash reports, analytics | PASS | The only log calls are three in `LiteRtModelEngine.kt`, with the name of a model (`s05b`). `the database module never logs` passed (`s15`) |
| Stored data | PASS, with notes 3 and 4 | Section 2, `s13` |
| Backup | PASS | The settings in the APK (`s07`). The tries of part 1 were not repeated |
| Network | PASS | Part 6 adds no network code. No `http://` address in the main sources (`s05b`) |
| Open doors | PASS | The same manifest as in part 5 (`s07`) |
| Input from outside | PASS, with notes 1 and 2 | Section 1. No raw query. The only hand-written SQL is fixed (`s05b`) |
| Permissions | PASS | `s08` |
| Libraries | PASS | Section 4 |
| Release build | PASS | Not debuggable (`s07`, `s13`). Release lint of `:app`, `:feature:library:impl` and `:core:database` has no finding in the category Security (`s12`). The saved debug lint of all 14 modules has five warnings, about versions and a plural (`s11`) |
| Its own encryption | PASS | AES-256-GCM with a Keystore key and `SecureRandom`. Not changed in part 6 |
| The two changed flows | PASS | `shuffle.yaml` and `appearance.yaml` hold only names of samples, colors and themes |
| Tests | PASS | 1,427 tests, 0 failures, on `ec03abb` (`fix-round-2/end-of-part-2/test-counts.txt`), and the full `check` passed. At `520bc6f`: 1,417, 0 failures (`s15`). I did not run them again |
| WebView, login, biometrics, passwords or cards on screen, ads | Doesn't apply | The milestone has none |

## Not covered

- **The new release build on a device,** by this test. The flows ran with it, but I read only their results. What `adb` reads of a release build was tried with the one of `ac61bdd` (`s13`).
- **StrongBox.** The phone has none.
- **The files of the phone** were judged from saved text. I did not read the phone.
- **How a name looks on a screen.** The function was run on the computer. Notes 1 and 2 speak of how such names are normally drawn. The tables of Android can differ from those of the computer.
- **The log of the release build while a collection is made** was not taken again. Part 4 searched it, and part 6 adds no log call.
- **Release lint of the other 11 modules.** Part 5 ran it, and part 6 changes no Android code in them.
- **Decryption from inside the app, and a phone with root.** As in the earlier reports.
- This finds common mistakes. It is not a penetration test.

## State left

- `emulator-5556`: read only. The app was not running, and the window has its normal size.
- The project: only this report changed. The scratch test and `build/security-tmp/` are deleted.

## Evidence

In `docs/features/milestone-4-library/evidence/part-6/security/`, git-ignored. The scripts are in `scripts/`.

| File | What |
|---|---|
| `release-runtime-classpath.txt`, `s01-libraries.txt`, `s01-libraries-against-part-3.txt` | All libraries of the release, and the comparison with part 3 |
| `s02-osv-request.json`, `s02-osv-answer.json`, `s02-osv-status.txt`, `s02-osv-summary.txt` | The question to OSV and the answer |
| `s03-serial.txt`, `s04-secrets.txt` | The search for the serial number, and for secrets |
| `s05-calls.txt`, `s05b-log-sql.txt` | Saved state and network, then log calls and SQL. The log and SQL parts of `s05` are empty only because its search pattern did not work. `s05b` replaces them |
| `s06-name-rule.txt` | 44 names and the answer of the rule |
| `r2-s01-changes.txt`, `r2-s02-secrets-serial.txt` | Second round: what changed, and the search of the new commits |
| `r2-s03-name-rule.txt`, `r2-s04-name-sweep.txt` | Second round: 90 names, and every character on both sides of the joiner |
| `r2-s05-spotless-after-rename.txt` | Second round: the format check after the scripts were renamed |
| `r2-s06-release-manifest.txt`, `r2-s06-manifest-diff.txt`, `r2-s07-release-badging.txt` | Second round: manifest, permissions and signer of the new APK |
| `r2-s08-tests.txt` | Second round: the tests of the name rule and the database rules |
| `r3-s01-changes.txt`, `r3-s02-secrets-serial.txt` | Third round: what changed, and the search of the new commits |
| `s07-release-manifest.txt`, `s07-manifest-diff.txt`, `s08-release-badging.txt` | The manifest, its comparison with part 5, permissions and signer |
| `s09-apk-content.txt`, `s09-content-diff.txt`, `s10-assets-hash.txt` | What is inside the APK |
| `s11-lint.txt`, `s12-lint-release.txt` | Lint |
| `s13-release-adb-reads-5556.txt` | What `adb` reads of the release build |
| `s14-probe-in-apks.txt` | Which APK holds the tag of the test copy |
| `s15-tests.txt`, `s16-earlier-points.txt` | The tests behind the points, and the points in the code and the docs |

## Questions for the developer

None.
