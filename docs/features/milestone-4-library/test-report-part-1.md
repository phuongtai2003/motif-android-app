# Milestone 4, part 1: The encrypted database test report

- 26 December 2026. Judged at `61d10a5`. The last commit with code is `9654e42`, and the checks ran on `9a1151d`. Only docs changed after `9654e42`
- **Round 1** judged `2976690` and said "Not ready", because one clause of AC-5 did not hold. **Round 2**, this one, judged AC-5 again, after decision 12 changed its text, and read a third case of T-17. It changed one result: AC-5 passes. No code changed between the rounds. Round 2 read files only
- Tester: Claude (Opus), did not build the part
- **How this test worked:**
  - The planner ran the checks, the flows and the device tests. The tester repeated none of them and ran no Gradle. The tester counted the tests from the XML files, read the changed code and its tests, and opened every picture of the part.
  - The tester made three small checks of its own in round 1, all read-only: the last release APK as a file, the installed apps and files on both emulators, and a search for the passphrase in the saved logs.
- Devices: `emulator-5554` (`Pixel_10_Pro_XL`, debug build) and `emulator-5556` (`Motif_No_Model`, debug and release build). Both have 16 KB pages. The vivo was not used
- Evidence is in `evidence/part-1/`, which is git-ignored, so the links only open in a local checkout. The tester's own files are in `evidence/part-1/tester/`

## Verdict

**Ready. AC-1, AC-2, AC-3, AC-6, AC-7, AC-9 and AC-10 pass. AC-5 passes as changed by decision 12, not as it was first written.**

- **What changed in AC-5:** it said "the app deletes nothing". Now it says that the app's own code deletes nothing, and that the database file and the passphrase file stay until "Start fresh" is confirmed. SQLite may remove its log and the index of the log. The developer decided this ("Reword AC-5"). The code is the same.
- **Tests:** 941 passed, 0 failed, 0 skipped. All 163 pictures match their baselines.
- **Flows:** all nine passed.
- **Two risks stay open. They break no criterion and don't block this part,** because the database holds only the sample designs. Both should be decided before part 2, when the user can save designs:
  - The error screen can show for a database that the next start can read. It says that the designs "can't be brought back", and its only button leads to the delete. This was seen on the emulator.
  - A database that is damaged further inside can make the app crash instead of showing the error screen. This comes from reading the code. It was not tested.

## Criteria

### Completed by this part

| AC | Result | The proof | Limits |
|---|---|---|---|
| AC-1 | **PASS** | On a new install of the release build, Feed shows the 10 designs in the order of the sample list ([t18-release-5556.txt](evidence/part-1/t18-release-5556.txt)). After a restart there are still 10, and the picture shows that the grid ends after "Lemon Press" ([t16-debug-5554.txt](evidence/part-1/t16-debug-5554.txt)). `EncryptedDesignStorageTest`: a second open adds nothing. `SchemaFileTest`: the three tables | The rows were counted in Feed, not in the table, because the file is encrypted. The two collection tables were not seen on a device |
| AC-2 | **PASS** | The first 16 bytes are `8381 deb0 40cc 526d 1e61 b853 0b0a 32aa`. `sqlite3` on a copy says "file is not a database (26)". Five words of the sample data were searched in the copies: 0 found. The tester read the first bytes again on the device: the same. Agrees with the security report | |
| AC-3 | **PASS** | Read in the code, `DatabasePassphrase.kt` and `KeystorePassphraseCipher.kt`: 32 bytes from `SecureRandom`, saved as IV and sealed bytes in `noBackupFilesDir`, AES-256-GCM, alias `motif-database-key`, StrongBox first and then without, no user and no unlocked device needed. The file on the device has 60 bytes: 12 for the IV, 32, and 16 for the check value. `DatabaseRulesTest` finds no log line in the module. Agrees with the security report | Only the way without StrongBox ran. Part 6 shows the other one |
| AC-5 | **PASS**, as changed by decision 12. As first written, it failed in round 1 | See "AC-5, clause by clause" | The delete of the key, and that model files and picked colors stay, were not seen on a device |
| AC-6 | **PASS** | `DatabaseRulesTest`, 5 tests. The tester searched the project too: outside `core/database`, only `data/design` uses the module | The rule reads Kotlin and Java files only. `app/src/main/keepRules/rules.keep` names Room's class for R8, which is needed and harmless |
| AC-7 | **PASS** | The four `libsqlcipher.so` files have an alignment of 0x4000, which is 16 KB, and `zipalign -P 16` passes. The release build opens its database on `emulator-5556` | The saved check was made on an earlier APK (`be10e16`). The tester repeated it on the last APK: the same result ([release-apk.txt](evidence/part-1/tester/release-apk.txt)) |
| AC-9 | **PASS** | `core/database/schemas/dev.taiphuong.motif.core.database.MotifDatabase/1.json` is in the repository. `SchemaFileTest`, 2 tests | |
| AC-10 | **PASS** | The permissions are the same as on `main`: 7 of Android and 1 of the app itself. The tester read them again in the last APK, with `allowBackup=false`. Both kinds of backup hold nothing: "Backup is not allowed", and an empty archive of 47 bytes ([t19-backup-5556.txt](evidence/part-1/security/t19-backup-5556.txt)) | The saved file about the backup is a written summary. The archive itself was not kept |

### Shown early or measured, completed by part 6

| AC | Result so far | The proof | What is missing |
|---|---|---|---|
| AC-8 | **INCONCLUSIVE.** The half that exists passes | The release build with R8 opens its database and shows the 10 designs, and `smoke.yaml` passes on it. `choose-model.yaml`, `ai-models.yaml` and `appearance.yaml` pass on it too | Saving a design, and the save flow. Both come in part 2 |
| AC-41 | **INCONCLUSIVE.** Measured on an emulator only | Median of six cold starts: 796 ms before, 695 ms after | The criterion asks for the test phone. See "The start time" |

## AC-5, clause by clause

| Clause | Result | The proof |
|---|---|---|
| The app's own code deletes nothing | PASS | Read in the code: `EncryptedDatabaseGate` and `DatabasePassphrase` delete only in `startFresh()`, and only a confirmed "Start fresh" calls it. `EncryptedDesignStorageTest`: an unreadable database leads to no call of `startFresh` |
| The database file and the passphrase file are not deleted before the confirmation | PASS | Both are there in all three cases below, after the error screen showed. A missing passphrase file: `EncryptedDatabaseGateTest` |
| The error screen with "Start fresh" shows in place of Feed | PASS | All three cases, each with a picture |
| SQLite may copy its log into the database file and remove the log and its index | Fits | This is what cases 2 and 3 show. The database file may change, and in case 3 it did |
| After the confirmation the database, the passphrase file and the key are deleted | PASS | Cases 1 and 2: both files have a new SHA-256. The question comes first, and Cancel calls nothing: `DatabaseErrorScreenTest`. The key: only the code and `EncryptedDatabaseGateTest` with a fake cipher |
| A new database with the sample designs is made, and Feed opens | PASS | Cases 1 and 2: Feed with the 10 designs in order. If the model question has no answer yet, "Choose a model" comes before Feed, as on every start |
| The model files and the settings stay | PASS | The code deletes only files it names, and a file "settings" next to the database stays in the unit test. On the emulator `models.preferences_pb` kept its size and time. It had no model file and no picked colors |

### The three cases

On `emulator-5556` with the debug build of `9654e42`. Cases 1 and 2 are in [t17-damage-5556.txt](evidence/part-1/t17-damage-5556.txt), case 3 is in [t17-case3-good-log-5556.txt](evidence/part-1/t17-case3-good-log-5556.txt).

| | Case 1 | Case 2 | Case 3, new |
|---|---|---|---|
| Damaged | The passphrase file | The start of `motif.db` and the start of its log | The start of `motif.db` only. The log is good |
| Error screen | Yes | Yes | Yes |
| `motif.db`, before and after the error screen | 49,152 bytes, unchanged | 4,096 bytes, unchanged | **4,096 bytes, then 49,152** |
| Passphrase file | Unchanged | Unchanged | Unchanged |
| `motif.db-wal`, the log | Still there, 0 bytes | 70,072 bytes, then gone | 70,072 bytes, then gone |
| `motif.db-shm`, its index | Still there | 32,768 bytes, then gone | 32,768 bytes, then gone |
| What came next | "Start fresh": 10 designs in a new database | "Start fresh": 10 designs in a new database | **A second start without "Start fresh": Feed with the 10 designs** |

"Unchanged" means the same SHA-256.

- **What case 3 shows:** with a good log, SQLite copied the log into the database file before it removed it. So nothing was lost, and the file was repaired while the error screen was up. Round 1 guessed that such a database might open at once. That was wrong: the first start shows the error screen.
- **What case 3 does not show:** "Start fresh" was not tapped, so nothing is known about it in this state. It is one kind of damage, on one emulator, with a debug build. The designs were counted by their titles in Feed.
- **Case 2 is the one with a loss.** Nearly all of the ten designs were in the log that was removed. But its start was damaged too, so SQLite could not read it, and the app had no way to bring the designs back. The security report now says the same. The new AC-5 allows this.
- **No unit test sees the side files.** `EncryptedDatabaseGateTest` uses a fake check of the file.

### The read-only try

Round 1 asked if the app could try the file without the right to write. The builder looked at it and did not build it. The tester read two of its reasons in the saved source of SQLite, and they hold:

- A connection that can only read stops when a killed app left an unfinished change (`SQLITE_READONLY_ROLLBACK` in `pager.c`). A good database would then show the error screen.
- The copy of the log into the database file happens when a connection closes (`sqlite3WalClose` in `wal.c`). It needs the right to write, so in case 3 the repair would not happen.

The tester did not check the third point, how often SQLCipher's driver leaves such an unfinished change possible.

## The start time

Six cold starts of the release build on `emulator-5556`, in ms ([before](evidence/part-1/start-time-before.txt), [after](evidence/part-1/start-time-after.txt)):

| | Runs | Median | Average |
|---|---|---|---|
| Before, `3e38494` | 642, 806, 737, 785, 809, 830 | 796 | 768 |
| After, `9654e42` | 871, 607, 685, 741, 683, 704 | 695 | 715 |

- **What it shows:** no big slowdown on this emulator. The splash screen stays until the database answered, so the time includes the open.
- **What it can't show:** that the app got faster. The database adds work, so the difference is noise. The runs of one build differ by up to 264 ms, more than the 101 ms between the two medians. All six "before" runs came first, about half an hour earlier.
- **What it leaves out:** the very first start, which makes the key and puts the designs in. And Feed first draws its loading state, so the time does not say when the designs show.
- **What AC-41 asks for:** both numbers on the test phone. This part had to measure only the time before, and did more. Part 6 needs a build from before the database to measure "before" on the vivo.

## Test cases

| ID | Result | Shown by |
|---|---|---|
| T-1 | PASS | `DesignDaoTest`, 5 tests |
| T-2 | PASS | `SchemaFileTest`, 2 tests |
| T-3 | PASS | `DatabasePassphraseTest`, 10 tests, with a fake cipher |
| T-4 | PASS | `EncryptedDatabaseGateTest`, 10 tests. The plan calls the file `DatabaseGateTest`. The "cut" is made by hand: the test deletes the database file itself |
| T-5 | PASS | `EncryptedDesignStorageTest`: "an unreadable database makes the storage unreadable, and nothing is deleted or written", "starting fresh opens the storage again" |
| T-6 | PASS | `MainViewModelTest`, 14 tests, 6 of them about the storage |
| T-7 | PASS | `DatabaseErrorScreenTest`, 6 tests |
| T-8 | PASS | `DatabaseErrorScreenScreenshotTest`, 2 pictures, both unchanged. Looked at: they show the ghost sticker, the two texts of `design.md` and the button, in the middle |
| T-9 | PASS | `DatabaseRulesTest`, 5 tests. The planted files are found |
| T-10 | PASS | The security report, and the tester's own reading of the code |
| T-11 | PASS | The app starts and shows Feed ([t11-debug-5556.txt](evidence/part-1/t11-debug-5556.txt)). `motif.db` had 0 bytes here, so this run shows that the library loads, not that it reads encrypted data. T-16 and T-18 show that |
| T-12 | PASS | `zipalign`, the alignment and the permissions ([t12-release-apk.txt](evidence/part-1/t12-release-apk.txt)). Made on the APK of 1c, repeated by the tester on the last one |
| T-13 | PASS | `DesignRowsTest`, 6 tests |
| T-14 | PASS | `RoomDesignRepositoryTest`, 4 tests |
| T-15 | PASS | `EncryptedDesignStorageTest`, 8 tests with those of T-5 |
| T-16 | PASS | 10 designs in order before and after the restart, the first 16 bytes, `sqlite3`, `smoke.yaml`. The 10 rows were counted in Feed |
| T-17 | PASS | Each sentence of the test case holds, in cases 1 and 2. Case 3 was added after round 1. It shows the error screen too. The picture was looked at: it is the same screen |
| T-18 | PASS | New install of the release build, 10 designs in order, `smoke.yaml` ended with 0 |
| T-19 | PASS | The security report. See AC-10 |
| T-20 | PASS | The security report says what can be read. The release build refuses `run-as` and `ls`: the tester saw both ([devices.txt](evidence/part-1/tester/devices.txt)). Whether the passphrase can be got from a debug build was answered from the code, not tried. Two longer logs (519 and 5,698 lines) hold no passphrase, no key name and no text of a design |
| T-21 | PASS | See "Test runs" |

## Test runs

| Check, by the planner | Result |
|---|---|
| `./gradlew check --rerun-tasks` on `9a1151d` | Passed in 1 min 30 s. 690 of 690 tasks ran |
| Unit, screenshot and architecture tests in it, counted by the tester | 941 passed, 0 failed, 0 errors, 0 skipped, in 130 files of 16 modules. The same as `README.txt`. They ran at 14:23 and 14:24, after the commit at 14:23 |
| `./gradlew verifyRoborazziDebug` | Passed. 163 pictures, 163 unchanged. The tests of all seven modules with pictures ran again |
| `./gradlew assembleRelease` | Passed twice. The first run built nothing new. The second, `:app:assembleRelease --rerun-tasks`, ran all 489 tasks |
| Tests of the Python scripts | 36 passed |

By module: settings 184, detail 152, data-generation 143, domain-generation 113, render 47, domain-design 47, data-design 41, feed 41, architecture 38, benchmark 35, designsystem 33, database 27, app 25, data-settings 8, navigation 5, domain-settings 2.

**The first release build does not matter any more.** The release tests on the emulator used the APK of 14:08. The tester compared it with the one built from scratch at 14:31: all 164 files inside have the same checksum ([release-apk-compared.txt](evidence/part-1/tester/release-apk-compared.txt)). So those tests hold for the final build.

### Flows

Each ran once in this round and ended with 0.

| Flow | Device and build | Time |
|---|---|---|
| `smoke.yaml` | `emulator-5554`, debug | 28 s |
| `slider.yaml` | `emulator-5554`, debug | 52 s |
| `slider-ends.yaml` | `emulator-5554`, debug | 141 s |
| `blur.yaml` | `emulator-5554`, debug. Both pictures looked at: a sharp edge at 0 dp, a soft one at 24 dp | 36 s |
| `engine-reuse.yaml` | `emulator-5554`, debug | 88 s |
| `model-benchmark.yaml` | `emulator-5554`, debug | 54 s |
| `ai-models.yaml` | `emulator-5556`, release | 20 s |
| `appearance.yaml` | `emulator-5556`, release | 38 s |
| `choose-model.yaml` | `emulator-5556`, release | 26 s |

`ai-models.yaml` and `appearance.yaml` ran on the other emulator than the plan says. This is harmless. Neither needs a model file, the release build is the stricter one, and the developer's picks on `emulator-5554` were not touched.

### The state of the devices

| Device | At the end of round 1 |
|---|---|
| `emulator-5554` | The model file has 2,481,831,936 bytes and its old time, 12:20. The installed app is the debug APK of the build folder, by SHA-256 |
| `emulator-5556` | The release build of 14:19 |

The tester changed nothing on them. After that, the planner put the debug build on `emulator-5556` for case 3. The tester did not look at a device in round 2.

## Changes to the plan

"Harmless" means: nothing that the user sees or that a criterion asks for gets worse.

| Change | In the plan's list? | The tester's view |
|---|---|---|
| Any `ProviderException` of the Keystore leads to the error screen | Yes | **Still open, question 1.** Better than a crash. But such an error can pass, and the screen then says something that is not true |
| Errors of `count()` and `insertAll()` after a ready database are not caught | Yes, since round 2 | **Still open, question 2.** See "Open risks" |
| A `KeyStoreException` on the delete of the key is ignored | Yes | Harmless. Both files are gone by then, and the next key replaces the old one. A unit test covers it |
| A known token with a value of the wrong type drops the whole row | Yes, since round 2 | Harmless now: only the app writes rows. It fits "a row that can't be read is left out". A test covers it. The design is then missing with no message, which matters more once the user saves designs |
| The title style and the centered texts of the error screen | Yes, since round 2 | Harmless. `design.md` gives no style for this title. It looks right in both pictures |
| The rule test in its own pull request, 1b-2 | Yes | Harmless |
| 1c and 1d swapped | No, and it need not be | Not a change to the approved plan. The first commit of the plan already has today's order |
| AC-5 has new words, and the read-only try was not built | Yes, since round 2 | Decided by the developer. See "AC-5, clause by clause" |
| The planner ran the device steps | Yes | Harmless. The outputs are saved |
| Six starts measured, not five | Yes | Harmless |
| `DatabaseGate` is an interface, `sqlite-bundled-jvm` in tests, the folder made before the try, the wider SQLite exception, only the gate makes a passphrase | Yes | Harmless. The code is as the list says |

## Open risks

None breaks a criterion of this part, and none blocks it. Today "Start fresh" costs nothing, because it brings the same ten sample designs back. From part 2 on it can delete designs that the user saved.

- **The error screen can show for a database that the next start can read.**
  - Seen in case 3: closing the app and opening it again would have been enough. A Keystore error that passes would look the same to the user. That one was not tested.
  - The screen says that the key is gone or damaged and that the designs "can't be brought back". In case 3 both were wrong. The only button leads to the delete.
  - The text is the one of `design.md`. A "Try again" button was offered together with the new AC-5 and is not built now.
- **A database that is damaged further inside.** Found by reading, not tested. The try of the file reads only its start. If a later part is damaged, the try says "Ready". Then `count()`, or the read of Feed, throws an error that nothing catches. The app would crash, probably at every start, and the user would never reach "Start fresh". A full storage at the first start could end the same way. The damage inside the file is in the known gaps of `docs/project-overview.md` since round 2.

## Small points

None changes a result.

- **Settled since round 1:** `t16-debug-5554.txt` now explains its two `sqlite3 exit` lines. The first call says nothing, and the second is the refusal.
- The exit code of `smoke.yaml` is missing in `t16-debug-5554.txt`. Every step says COMPLETED, and the run at 14:23 ended with 0.
- `t20-runas-5554.txt` has "denied (as expected)" for the release build, without the command and the device. The tester's look shows the refusal again.
- The saved logs of T-17 hold only selected lines. So they can't prove that the whole log of the error screen and of "Start fresh" has no secret.
- **Two sentences in the docs are out of date:**
  - `docs/motif.md`, the line of Milestone 4: the test report "waits for the developer's decision about one clause of AC-5".
  - `plan-part-1.md`, "Behavior", "When the result is Unreadable": "Nothing is deleted in any of these cases." This is the old AC-5.

## Not verified

- The key with StrongBox, and any run on a real phone. Planned for part 6.
- A Keystore that fails on a device, and a deleted key. Only the fake cipher shows them.
- A missing passphrase file with a database, on a device. A unit test covers it.
- Damage further inside the database file.
- "Start fresh" after case 3, and any of the three cases in the release build.
- What a killed app leaves behind in the middle of a change, on a device.
- A "Start fresh" that is really cut in the middle, for example by the end of the process.
- "Start fresh" with a model file and picked colors on the device.
- A turn of the device and Back on the error screen, on a device. The open question after a turn has a unit test.
- The error screen at 200% font size, in landscape and on a wide window. The dialog has no picture.
- A full storage at the first start.
- The two collection tables with rows. Part 4 uses them.
- Getting the passphrase out of a debug build. The security report explains the way but did not try it.

## Answers of the developer

From 26 December 2026, passed on by the coordinating session. It is decision 12 of `requirements.md`.

| Question | Answer |
|---|---|
| AC-5: change the words and keep the code, or the same with a "Try again" button on the error screen? | "Reword AC-5" |

## Questions for the developer

Neither blocks this part. Both should have an answer before part 2 lets the user save designs.

1. **The text of the error screen:** it can say "can't be brought back" about designs that the next start would show. "Try again" is not built now. Should it come with part 2, or at least a softer text that says to close and open the app first?
2. **A database that is damaged further inside:** show the error screen for it too, or keep the likely crash as a known gap?
