# Milestone 5, part 4: the encrypted database and the stores on iOS, test report

- 28 December 2026, judged at `6ac6ecb` on `milestone-5/4k-part-4-reports`. After `32bfc13`, the commit of the security test, only `DatabaseRulesTest` and documents changed
- Tester: Claude, did not plan or build the part
- **Who ran what:** the tester ran T-10, T-11, the 13 flows and `assembleDebug`. `check`, the picture comparison, the release build, the Python tests and the schema sum were run before the tester started. The tester read their outputs and result files
- Devices: the own simulator "Motif final 4" (iPhone 18 Pro, iOS 27.3), the emulators `Motif_No_Model` and `Pixel_10_Pro_XL` (both Android 17). No phone
- Evidence is in `evidence/part-4/final/`, which is git-ignored. File names below are in that folder

## Verdict

**Ready. AC-25 and AC-27 pass, AC-26 passes as far as part 4 goes, and Android is whole.**

- **Tests:** 1523 passed on the computer and 486 on the iOS simulator, 0 failed, 0 skipped. **Pictures:** 253 of 253 unchanged. **Flows:** 13 of 13 passed, `shuffle` on its second run.
- **Test cases:** T-1 to T-14 pass.
- **Problems:** none in the app. Two small points in documents.
- **AC-26 is not finished:** its error screen on iOS comes in part 5.

## Criteria

| AC | Result | Proof | Limits |
|---|---|---|---|
| AC-25 | **PASS** | On a new simulator `motif.db` starts with `4b04 2487 f5f3 bdd8`, not with `SQLite format 3`, and no file of the container starts with that header. After a restart the app again says "10 designs" (`t10/files.txt`, `t10/T-10-first-start.png`, `T-10-after-restart.png`). `EncryptedDriverTest` passes | A simulator only |
| AC-26, the part of part 4 | **PASS** | No file with "passphrase" in its name, and no line about the database in the log of the app. After `keychain reset`: "can't be opened", also at the next start, and `motif.db` keeps its SHA-256 (`t10/bytes.txt`, two `T-10-after-keychain-reset*.png`, two `log-*.txt`). `EncryptedDatabaseGateOnIosTest`: nothing is deleted before `startFresh()`, then `Ready` | **The Keychain item was not read by the tester.** That it holds the key and stays on the device is from the security report (sections 3 and 5) and from `DatabaseRulesTest` |
| AC-26, the error screen | **NOT RUN** | The iOS app has no screens. Part 5 | |
| AC-27 | **PASS** | The folders `database`, `datastore` and `models` of the real app have the backup flag, their parent has not (`t10/files.txt`). `DatabaseFilesTest`, `PreferencesDataStoreTest` and `IosDeviceTest` pass | `datastore` and `models` were empty in the app. That a DataStore file lies inside the folder is shown by `PreferencesDataStoreTest`. No backup was made |

## "Done when" of `parts.md`

| What | Result | Proof |
|---|---|---|
| A test on the simulator writes a design, reads it after the database was closed and opened again, and finds no `SQLite format 3` at the start of the file | **PASS** | `EncryptedDriverTest`, "a design is read after the database was closed and its file is not plain", in the iOS result files |

## Android stays whole

- **Data survives (T-11):** the build of the end of part 3 had a saved design, a collection "Kept shelf" with a second design, Dark and Blueberry. The build of part 4 went over it with `adb install -r`. All were there. The passphrase file has the same SHA-256 and `motif.db` the same first 16 bytes. `databases/motif.db`, `no_backup/database-passphrase` and `files/datastore/settings.preferences_pb` are in their places (`t11/files-before.txt`, `files-after.txt`, `install-before.txt`, `install-after.txt`).
- **The developer's emulator:** the debug build went over the old one on `Pixel_10_Pro_XL`. Before and after, the model file has 2,481,831,936 bytes and the date 2026-12-26 12:20. The two DataStore files and the passphrase file have the same SHA-256 (`device-5554/`).
- **Flows and pictures:** all pass. Both crash logs are empty.
- **Release APK:** 77,306,167 bytes, under the 85 MB of AC-6, and it holds none of the JSON files as assets.

## Test cases

| ID | Result | How |
|---|---|---|
| T-1, T-2, T-3 | **PASS** | `EncryptedDriverTest`, 4 tests, iOS. Result files read |
| T-4 | **PASS** | `EncryptedDatabaseGateOnIosTest`, 2 tests, iOS |
| T-5 | **PASS** | `DatabaseFilesTest`, 2 tests, iOS |
| T-6 | **PASS** | `DatabaseModuleTest`, 3 tests, iOS |
| T-7 | **PASS** | `PreferencesDataStoreTest` of `:core:datastore`, 1 test, iOS |
| T-8 | **PASS** | `DataStoreAppearanceRepositoryTest`, 8 tests on each platform |
| T-9 | **PASS** | The 22 DAO tests have the same names on both platforms. 78 tests of `:data:design` too, and the computer has one more, `SamplePromptsTest`. On Android the passphrase, module and schema tests are unchanged. `EncryptedDatabaseGateTest` changed only in how the gate is built. `MotifGraphTest` changed as "Changes to the plan" says |
| T-10 | **PASS** | Run by the tester, see the criteria. The simulator was deleted, and the list of simulators is the same as before |
| T-11 | **PASS** | Run by the tester, see above. What it saved went with the uninstall before the flows |
| T-12 | **PASS** | `DatabaseRulesTest` 27, `ModelRulesTest` 17, `SharedCodeRulesTest` 9, all passed. Planted files were not planted again |
| T-13 | **PASS** | `schema.txt`: `c96f7d39…56fc` |
| T-14 | **PASS** | `check --rerun-tasks` with 1206 of 1206 tasks run, 253 pictures unchanged, 36 Python tests, 13 flows |

## Flows

| Flow | Build | Device | Steps | Flow | Build | Device | Steps |
|---|---|---|---|---|---|---|---|
| `engine-reuse` | debug | Pixel | 12 | `slider` | release | No_Model | 15 |
| `model-benchmark` | debug | Pixel | 9 | `slider-ends` | release | No_Model | 44 |
| `choose-model` | release | No_Model | 22 | `blur` | release | No_Model | 17 |
| `smoke` | release | No_Model | 13 | `appearance` | release | No_Model | 30 |
| `save` | release | No_Model | 40 | `ai-models` | release | No_Model | 14 |
| `collections` | release | No_Model | 48 | `panes` | release | No_Model | 17 |
| `shuffle` | release | No_Model | 51 | | | | |

The two pictures of `blur` were looked at: the edge of the circle behind the panel is soft at 24 dp and sharp at 0 dp.

## What happened during the runs

- **`shuffle`, first run:** it ran no step, "Device with id emulator-5556 is not connected" (`flows/shuffle-first-run-device-not-connected.txt`). The tester had shut down the other emulator at about that time, which is the likely cause, not proven. The one retry passed.
- **T-11, the setup on the old build, two mistakes of the tester:** the setup made the collection from the sheet and did not then tap it, so the collection stayed empty and the check for the second design failed, twice. A third, small flow put the design in. This happened on the old build, before the build of part 4 was installed.
- **Device time:** about 16 minutes from the first step on the simulator to the last flow, a little over the aim of 15.

## Documents

Two small points. Nothing that was seen contradicts the other new sentences that were compared: three sentences in the iOS app, the backup flags, no JSON assets, the test counts of 220, 78 of 79 and 8.

| Place | Point |
|---|---|
| `security-report-part-4.md`, "Verdict" and notes 1 to 3 | They read as open. Pull request 4j2 added rules for them, which the report, written on the commit before, does not say |
| `parts.md`, part 4, "From part 3" | It names `EngineLibrary.kt`, which is now `IosLibraries.kt`. It is advice from before the part, so it may stay |

Still to come, on purpose: the status of part 4 in `parts.md`, the ticks of steps 23 and 24, and the numbers of this test in `project-overview.md`.

## Not verified

- **A real iPhone:** the Keychain of a locked phone, a signed app, a backup and its restore.
- **The error screen and "Start fresh" on iOS.** Part 5.
- **A pick of a theme in the iOS app.** The app has no screen for it. T-7 and T-8 cover the store.
- **The model benchmark on iOS.** `EngineBenchmarkTest` ran without the model file, so it counts as passed and only printed that it is skipped.
- **The release build and the picture comparison from scratch.** `assembleRelease` ran 16 of 689 tasks and `verifyRoborazziDebug` 32 of 433, the others were up to date. The nine picture test tasks did run. The APK was made at 01:47. The commits after that hold only tests of the rules and documents.
- **`./gradlew assemble` for the whole project,** which `project-overview.md` says fails. Not run.
- **A failed delete in `startFresh()`,** as "Changes to the plan" says.
