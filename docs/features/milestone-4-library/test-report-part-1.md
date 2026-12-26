# Milestone 4, part 1: The encrypted database test report

- 26 December 2026. Judged at `2976690`. The last commit with code is `9654e42`, and the checks ran on `9a1151d`. Only docs changed after `9654e42`
- Tester: Claude (Opus), did not build the part
- **How this test worked:**
  - The planner ran the checks, the flows and the device tests. The tester repeated none of them and ran no Gradle. The tester counted the tests from the XML files, read the changed code and its tests, and opened every picture of the part.
  - The tester made three small checks of its own, all read-only: the last release APK as a file, the installed apps and files on both emulators, and a search for the passphrase in the saved logs.
- Devices: `emulator-5554` (`Pixel_10_Pro_XL`, debug build) and `emulator-5556` (`Motif_No_Model`, debug and release build). Both have 16 KB pages. The vivo was not used
- Evidence is in `evidence/part-1/`, which is git-ignored, so the links only open in a local checkout. The tester's own files are in `evidence/part-1/tester/`

## Verdict

**Not ready, because of one clause of AC-5. The developer has to decide about it.** AC-1, AC-2, AC-3, AC-6, AC-7, AC-9 and AC-10 pass.

- **The clause:** "the app deletes nothing" before "Start fresh". With a damaged database file, two side files of the database were gone when the error screen showed. The main file was unchanged. See "AC-5: what was deleted".
- **Everything else in AC-5 works:** the error screen, the question, and "Start fresh" to a new database with the 10 designs.
- **Tests:** 941 passed, 0 failed, 0 skipped. All 163 pictures match their baselines.
- **Flows:** all nine passed.
- **One risk to know:** a database that is damaged further inside can make the app crash instead of showing the error screen. This comes from reading the code. It was not tested. See "Risks found in the code".

## Criteria

### Completed by this part

| AC | Result | The proof | Limits |
|---|---|---|---|
| AC-1 | **PASS** | On a new install of the release build, Feed shows the 10 designs in the order of the sample list ([t18-release-5556.txt](evidence/part-1/t18-release-5556.txt)). After a restart there are still 10, and the picture shows that the grid ends after "Lemon Press" ([t16-debug-5554.txt](evidence/part-1/t16-debug-5554.txt)). `EncryptedDesignStorageTest`: a second open adds nothing. `SchemaFileTest`: the three tables | The rows were counted in Feed, not in the table, because the file is encrypted. The two collection tables were not seen on a device |
| AC-2 | **PASS** | The first 16 bytes are `8381 deb0 40cc 526d 1e61 b853 0b0a 32aa`. `sqlite3` on a copy says "file is not a database (26)". Five words of the sample data were searched in the copies: 0 found. The tester read the first bytes again on the device: the same. Agrees with the security report | |
| AC-3 | **PASS** | Read in the code, `DatabasePassphrase.kt` and `KeystorePassphraseCipher.kt`: 32 bytes from `SecureRandom`, saved as IV and sealed bytes in `noBackupFilesDir`, AES-256-GCM, alias `motif-database-key`, StrongBox first and then without, no user and no unlocked device needed. The file on the device has 60 bytes: 12 for the IV, 32, and 16 for the check value. `DatabaseRulesTest` finds no log line in the module. Agrees with the security report | Only the way without StrongBox ran. Part 6 shows the other one |
| AC-5 | **FAIL**, one clause | See "AC-5: what was deleted". The other clauses pass | |
| AC-6 | **PASS** | `DatabaseRulesTest`, 5 tests. The tester searched the project too: outside `core/database`, only `data/design` uses the module | The rule reads Kotlin and Java files only. `app/src/main/keepRules/rules.keep` names Room's class for R8, which is needed and harmless |
| AC-7 | **PASS** | The four `libsqlcipher.so` files have an alignment of 0x4000, which is 16 KB, and `zipalign -P 16` passes. The release build opens its database on `emulator-5556` | The saved check was made on an earlier APK (`be10e16`). The tester repeated it on the last APK: the same result ([release-apk.txt](evidence/part-1/tester/release-apk.txt)) |
| AC-9 | **PASS** | `core/database/schemas/dev.taiphuong.motif.core.database.MotifDatabase/1.json` is in the repository. `SchemaFileTest`, 2 tests | |
| AC-10 | **PASS** | The permissions are the same as on `main`: 7 of Android and 1 of the app itself. The tester read them again in the last APK, with `allowBackup=false`. Both kinds of backup hold nothing: "Backup is not allowed", and an empty archive of 47 bytes ([t19-backup-5556.txt](evidence/part-1/security/t19-backup-5556.txt)) | The saved file about the backup is a written summary. The archive itself was not kept |

### Shown early or measured, completed by part 6

| AC | Result so far | The proof | What is missing |
|---|---|---|---|
| AC-8 | **INCONCLUSIVE.** The half that exists passes | The release build with R8 opens its database and shows the 10 designs, and `smoke.yaml` passes on it. `choose-model.yaml`, `ai-models.yaml` and `appearance.yaml` pass on it too | Saving a design, and the save flow. Both come in part 2 |
| AC-41 | **INCONCLUSIVE.** Measured on an emulator only | Median of six cold starts: 796 ms before, 695 ms after | The criterion asks for the test phone. See "The start time" |

## AC-5: what was deleted

From [t17-damage-5556.txt](evidence/part-1/t17-damage-5556.txt), on `emulator-5556` with the debug build:

| | Case 1: damaged passphrase file | Case 2: good passphrase file, damaged database |
|---|---|---|
| Error screen in place of Feed | Yes | Yes |
| `motif.db` after it showed | Unchanged, same SHA-256 | Unchanged, same SHA-256 |
| Passphrase file | Unchanged | Unchanged |
| `motif.db-wal` (the log of new changes) | Still there | **Gone. It had 70,072 bytes** |
| `motif.db-shm` (its index) | Still there | **Gone. It had 32,768 bytes** |
| "Start fresh" and the confirmation | Feed with the 10 designs, new database and new passphrase file | The same |

- **Why it is a FAIL:** the criterion says "the app deletes nothing" and names "the database can't be opened" as one of its cases. In that case two files of the database were deleted before the user tapped anything.
- **Who deletes them:** not the app's own code. `EncryptedDatabaseGate` deletes only in `startFresh()`. SQLite, inside the app, removes both files when it closes a database.
- **Where the tester does not agree with the security report:** it says that no data that could be brought back is lost. The log is not only a helper file. In this test `motif.db` had 4,096 bytes, which is one page, and the log had 70,072. So nearly all of the ten designs were in the log that was deleted.
- **How likely it is:** the test had also damaged the start of the log, so SQLite could not use it. With a good log SQLite would probably read it and open the database, or copy it into the main file first. Nobody tested that.
- **No unit test sees this.** `EncryptedDatabaseGateTest` says "nothing changes", but it uses a fake check of the file.
- **"The model files and the settings stay":** the one settings file on that emulator, `models.preferences_pb`, had the same size and time. There was no model file and no appearance file there. For those the proof is the code, which deletes only files it names, and the unit test with a file "settings" next to the database.

**What the developer has to decide:** accept it and change AC-5, for example to "the app keeps the main database file and the passphrase file", or change how the app tries the file, so that SQLite removes nothing. The second needs code and a new run of case 2. Whether SQLCipher's driver allows a read-only try was not checked.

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
| T-17 | PASS | Each sentence of the test case holds. It asks for "every file is still there" only for the damaged passphrase file. AC-5 asks for more |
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

| Device | At the end of this test |
|---|---|
| `emulator-5554` | The model file has 2,481,831,936 bytes and its old time, 12:20. The installed app is the debug APK of the build folder, by SHA-256 |
| `emulator-5556` | The release build of 14:19 |

The tester changed nothing on them.

## Changes to the plan

"Harmless" means: nothing that the user sees or that a criterion asks for gets worse.

| Change | In the plan's list? | The tester's view |
|---|---|---|
| Any `ProviderException` of the Keystore leads to the error screen | Yes | **The developer decides.** Better than a crash. But such an error can pass, and the screen says that the designs "can't be brought back" and offers only "Start fresh". There is no "Try again". A user could delete designs that a restart of the app would open |
| Errors of `count()` and `insertAll()` after a ready database are not caught | **No** | **The developer decides.** See "Risks found in the code" |
| A `KeyStoreException` on the delete of the key is ignored | Yes | Harmless. Both files are gone by then, and the next key replaces the old one. A unit test covers it |
| A known token with a value of the wrong type drops the whole row | **No** | Harmless now: only the app writes rows. It fits "a row that can't be read is left out". A test covers it. The design is then missing with no message, which matters more once the user saves designs |
| The title style and the centered texts of the error screen | **No** | Harmless. `design.md` gives no style for this title. It looks right in both pictures |
| The rule test in its own pull request, 1b-2 | Yes | Harmless |
| 1c and 1d swapped | **No** | Harmless. The first commit of the plan already has today's order, so the tester could not see the older one |
| The planner ran the device steps | Yes | Harmless. The outputs are saved |
| Six starts measured, not five | Yes | Harmless |
| `DatabaseGate` is an interface, `sqlite-bundled-jvm` in tests, the folder made before the try, the wider SQLite exception, only the gate makes a passphrase | Yes | Harmless. The code is as the list says |

The four changes marked "No" should go into the plan's list.

## Risks found in the code

Found by reading. Not tested, as the testing budget says.

- **A database that is damaged further inside.** The try of the file reads only its start. If a later part is damaged, the try says "Ready". Then `count()`, or the read of Feed, throws an error that nothing catches. The app would crash, probably at every start, and the user would never reach "Start fresh". A full storage at the first start could end the same way. This gap is not in the known gaps of `docs/project-overview.md`.
- **The text of the error screen is not always true.** It says that the key is gone or damaged. In case 2 the key was good and the file was damaged. The text is the one of `design.md`.

## Small points in the evidence

None changes a result.

- `t16-debug-5554.txt` has a line `sqlite3 exit=0` with no command and no output before the real answer. The next line is the refusal, with exit code 1.
- The exit code of `smoke.yaml` is missing in `t16-debug-5554.txt`. Every step says COMPLETED, and the run at 14:23 ended with 0.
- `t20-runas-5554.txt` has "denied (as expected)" for the release build, without the command and the device. The tester's look shows the refusal again.
- The saved log of T-17 holds only selected lines. So it can't prove that the whole log of the error screen and of "Start fresh" has no secret.
- `docs/motif.md` still says that the two reports of part 1 "are still to come".

## Not verified

- The key with StrongBox, and any run on a real phone. Planned for part 6.
- A Keystore that fails on a device, and a deleted key. Only the fake cipher shows them.
- A missing passphrase file with a database, on a device. A unit test covers it.
- A damaged database with a good log, and damage further inside the file.
- A "Start fresh" that is really cut in the middle, for example by the end of the process.
- "Start fresh" with a model file and picked colors on the device.
- "Start fresh" in the release build.
- A turn of the device and Back on the error screen, on a device. The open question after a turn has a unit test.
- The error screen at 200% font size, in landscape and on a wide window. The dialog has no picture.
- A full storage at the first start.
- The two collection tables with rows. Part 4 uses them.
- Getting the passphrase out of a debug build. The security report explains the way but did not try it.

## Questions for the developer

1. **AC-5:** accept that SQLite removes `motif.db-wal` and `motif.db-shm` when the database can't be opened, and change the words of AC-5? Or change the code so that nothing is removed?
2. **A Keystore error that may pass:** keep the error screen as it is, or add "Try again" or a softer text before the user can delete everything?
3. **A database that is damaged further inside:** show the error screen for it too, or keep the crash as a known gap for now? No user data is at risk in this part. That changes with Save in part 2.
