# Milestone 5, part 1: security report (Koin in place of Hilt)

27 December 2026, commit `813a96a` on `milestone-5/1e-part-1-reports`, compared with `4a5858c`, which was `main` when the test started. The code is the one of `6fb9a42`. The commits after it change documents only.
Device: `emulator-5556` (`Motif_No_Model`) with the release build of `6fb9a42`, 20 seconds in all. No other emulator and no real phone was used.

Security tester: Claude (Opus), did not build the part. File names such as `s05` are the saved outputs in `docs/features/milestone-5-ios-app/evidence/part-1/security/`, listed at the end. A claim that comes only from reading code says so. "Koin" is Koin 4.2.2. Its code was read from the source archives of Maven Central.

**`main` moved during the test.** At 16:15 `origin/main` went to `3dda967`, with the pull requests of 1b, 1c and 1d. Its files are the same as those of `6fb9a42`, so the judgement holds for it.

## Verdict

**Ready.** 0 must fix, 0 should fix, 6 notes.

- **The start intent:** nothing that another app puts into it reaches a ViewModel. The line in `MainActivity` that empties the extras is still needed, more than the plan says (note 3).
- **The database and its key:** one passphrase, one gate and one database, as with Hilt. No test holds this (note 2).
- **The release APK:** no new component, no new permission, the same signer. R8 removes all code of `appcompat` and `fragment`.
- **Libraries:** OSV knows no flaw in any of the 245 libraries of the release.
- **Logs:** Koin writes nothing, in the tests and on the emulator.

| # | Finding | Rating | State | Blocks merge? |
|---|---|---|---|---|
| 1 | Two definitions of one type in the same module file: the second one wins without a message, although `allowOverride(false)` is set | Note (robustness) | New | No |
| 2 | No test fails when the passphrase or the database is no longer one instance | Note (robustness) | New. Best fixed before part 4 | No |
| 3 | The plan says that nothing reads the start intent any more. For the screens this is not true | Note (docs) | New | No |
| 4 | `docs/project-overview.md` still says that 218 library entries were asked at osv.dev | Note (docs) | New | No |
| 5 | A second start of the app makes SQLCipher log the path of the database | Note | By the code older than part 1. Not named in the docs | No |
| 6 | A debug build or a build signed with the public fake key can open the database | Note | Carried. Milestone 12 | No |

## After fix round 1

27 December 2026, commit `1001ed7`, compared with `813a96a`. No device was used.

**The verdict stays: Ready.** 0 must fix, 0 should fix. Notes 1 to 5 are done, note 6 is carried. The rest of this report is the record of what was found first.

| # | State | What was checked |
|---|---|---|
| 1 | **Done.** The rule against `loadModules(` and `declare(` is left on purpose | "Behavior" and decision 6 of the plan now say "in another module file", and "Behavior" also names a module that is loaded after the start. The overview says the same in its known gaps. A search finds no `loadModules`, `loadKoinModules` or `declare(` in the Kotlin files |
| 2 | **Done** | `DatabaseModuleTest` holds the passphrase, the gate and the database. The trial for the gate was made here: with `factory` in place of `single`, `the gate is one instance` fails and the other 46 tests pass (`r2-s04`). Without the change all 47 pass (`r2-s05`). The trials for the passphrase and the database are the builder's, read and not run again |
| 3 | **Done** | The line and its second test are still there. The plan says why the screens need the line, and names Milestone 3 as the source |
| 4 | **Done** | The overview says 245, and keeps the older numbers with their dates |
| 5 | **Done** | The overview names the log line and its path, and says that the build of Milestone 4 was not tried |
| 6 | **Carried** | Milestone 12, as before |

**The corrected sentences say what this report found, no more and no less.** The two rows of "Points of earlier reports" are right now too.

**The round opened nothing new:**

- **Code:** no file in `src/main`, no keep rule and no version changed. The release APK has the same SHA-256 as the one tested first (`645297d0...`).
- **Libraries:** the release still has the same 245. Robolectric and JUnit are not among them (`r2-s02`).
- **The new test:** a scratch copy of its steps left no new file in the data folder of the app, no database file, no passphrase file and no passphrase in memory (`r2-s06`). By the code, the constructors do not touch the Keystore. Only `seal`, `unseal` and `deleteKey` do, and the test calls none of them.
- **Commits:** the four new ones hold no secret and no word that looks like a serial number (`r2-s07`).
- **All tests:** the saved results of `1001ed7` hold 1442 tests with 0 failures (read, not run again).

**Still open, and small:** no test holds that `DataStore` is one instance. Note 2 named it, but did not ask for a test.

## After fix round 2 and pull request 1f

27 December 2026, commit `adf7951`, compared with `78a558a`. Read only: no device, no Gradle and no planted fault, because other checks ran at the same time.

**The verdict stays: Ready.** 0 must fix, 0 should fix. One new note (7), about documents.

**Fix round 2** (`de91af8`, `11ed207`) adds one test and lines in documents. No production code.

**Pull request 1f** builds the model session and WorkManager later. By the code, nothing gets weaker:

| Question | Answer |
|---|---|
| Is the model still closed when the app goes to the background? | **Yes, in every case as before.** `onStop` did not change. `ModelSession` is a `single`, so the `Lazy` gives the same session that the use cases have. When nobody asked for it before, no model is loaded, and `onStop` builds an empty session and closes nothing. The close after 60 seconds, and before a delete, did not change |
| Can a download start without the user's wish? | **No.** `resumeDownloads()` starts WorkManager and puts no new job in. WorkManager plans only jobs that it has stored and that are not finished |
| Over mobile data? | **No change.** The condition "unmetered network" is stored with the job. In the saved log WorkManager kept the job waiting with Wi-Fi off |
| After Stop or Delete? | **It does not come back.** A stopped job is stored as cancelled, and WorkManager leaves cancelled jobs out (`r3-s02`). Delete stops the job before it deletes the files |
| With the database error screen? | The downloads resume there too, once. That is as before: WorkManager started before the database was opened. "Try again" and "Start fresh" do not call it again |
| What is different? | WorkManager starts after the database answered. When the user leaves before the first screen is known, `resumeDownloads()` is not called, and a cut-off download can wait for the next opening. That is no risk |

**The receiver of WorkManager (`RescheduleReceiver`)**

- **The explanation is right for 1f.** The log shows the process start, then `BOOT_COMPLETED` at the receiver on the main thread, then the start of WorkManager on the same thread, 0.14 s before the first screen (`who-starts-workmanager.txt`).
- **For the build before 1f it is not shown.** Its log has the main thread, but the search left out the lines of the receiver. The view model started WorkManager on the main thread too, so either can be the first.
- **It is no risk.** It is not exported and is off in the manifest. WorkManager switches it on only while it has unfinished work. Only Android may send `BOOT_COMPLETED`. All it does is start WorkManager, which keeps the conditions of each job.
- **It is not new.** It is in both manifests of the first round. This report did not name it: section 5 only says that "the other parts are not exported".

**Koin, notes 1 to 3**

- **Note 1:** no change. No type is defined twice, and nothing loads a module after the start.
- **Note 2:** no change. `inject()` looks a part up later and makes no second instance of a `single`. Its lock lets one thread build it.
- **Note 3:** no change. The line in `MainActivity` is still needed for the screens. A part behind `inject()` is looked up after the ViewModel is built, so it no longer sees the parameters of that call. That is a little less than before.
- **The graph check still sees both parts:** it looks inside `Lazy` for the real type (`r3-s02`).

**The rest**

- **Manifest and signer** of both release APKs are equal, read again from the files (`r3-s01`). No build file, catalog, manifest or keep rule changed since `1001ed7`, so the 245 libraries are the same.
- **Logs:** no log call was added.
- **Commits:** the ten commits hold no secret and no word that looks like a serial number (`r3-s03`).

### Note 7 (docs): some sentences say more than was shown

- `docs/project-overview.md`, line 114: "At every opening `resumeDownloads()` starts it on a background thread". Not after a force stop with a waiting download: there the receiver starts it first, on the main thread. The overview does not name the receiver.
- `docs/project-overview.md`, line 103, and `plan-part-1.md`, step 36: a cut-off download goes on because of `resumeDownloads()`. On Android 17 the receiver alone does it. That the call is needed on older versions was not shown on a device.
- `plan-part-1.md`, T-28 asks that the download "goes on from the saved bytes". Only the job came back. No byte was loaded. `lazy-parts.md` says so, but T-28 can't be ticked as it is written.
- `lazy-parts.md`: "the order explains the gap" is a guess. The numbers are right.
- **What to do:** correct the sentences. Nothing in the code.

**Not checked in this round:** no test was run again. That Android 12 to 14 do not send `BOOT_COMPLETED` after a force stop was not looked up or tried. A real download with 1f was not seen.

## What needs protecting

- **The saved designs and the names of collections,** and **the passphrase of the database with its Keystore key.** Part 1 builds the classes that hold them in a new way.
- **In:** taps, the keyboard, and the start intent, which any app can send. **Kept:** as before. **Out:** nothing new.

## Problems

**None found.**

## Notes

### Note 1 (robustness): a second definition in the same module file wins silently

- **What the plan says:** "A second definition of one type stops the start" (`plan-part-1.md`, "Behavior" and decision 6).
- **What Koin does:** the check of `allowOverride(false)` runs when modules are loaded (`InstanceRegistry.saveMapping`). Inside one `module { }` the second definition has already replaced the first one before that, in `Module.saveMapping`, which has no check.
- **Tried** (`s05`):

| Case, with `allowOverride(false)` | Result |
|---|---|
| Two definitions in two modules | `DefinitionOverrideException` |
| Two definitions in one module | No failure. The second one is used |
| `Koin.loadModules(...)` after the start, over `DesignStorage` | No failure. Its own `allowOverride` is true by default |

- **Today:** no type is defined twice in one file, and nothing in the app calls `loadModules` or `declare` (read in all eleven module files, and a search).
- **Who could misuse it:** nobody from outside. It is a mistake that a developer can make, for example with a second `DatabasePassphrase` in `DatabaseModule.kt`.
- **What to do:** correct the two sentences of the plan. A small rule in `InjectionRulesTest` could also forbid `loadModules(` and `declare(`.

### Note 2 (robustness): no test holds the single passphrase and the single database

- **What the plan says:** "T-3 and T-5 hold the parts that must be one instance" (Risks).
- **What they hold:** the repositories, `DesignStorage`, `ModelSession` and the stores of the models. `DatabasePassphrase`, `DatabaseGate`, `MotifDatabase` and `DataStore` are in neither list.
- **Tried** (`s06`): `single` was changed to `factory` for the passphrase and for the database in `DatabaseModule.kt`. Then all 100 tests of `:app`, 44 of `:core:database`, 79 of `:data:design` and the architecture tests ran. **All passed.** The change was reverted at once.
- **What such a mistake would do,** by reading the code: `DatabasePassphrase` keeps the passphrase in memory. After "Start fresh" the gate would make a new one, while the driver could still hold the old one. And each DAO would open its own database.
- **Hilt had no such test either.** But the plan now names tests for it that do not look at these parts.
- **What to do:** one test in `:core:database` that asks twice for the three parts, as `GenerationDataModuleTest` does. Part 4 rewrites this file for two platforms, so do it before part 4 at the latest.

### Note 3 (docs): the line that empties the extras still has work to do

- **What the plan says** ("while 1c was built"): "nothing reads the start intent when the ViewModel is built". That is true for `MainViewModel`.
- **For the screens it is not true.** Each entry gets its extras from the activity (`ViewModelStoreProvider`), and `koinViewModel` asks for them. The library then copies the arguments of the activity into a new bundle with `putAll`, and these arguments are the extras of the start intent.
- **Tried** (`s05`): in an activity without the line, an entry gets the key `evil` of the intent. In `MainActivity` it gets nothing.
- **So:** without the line, a broken or foreign object in the intent could be read again when a screen opens. On which versions of Android `putAll` really reads the object was not tried.
- **What to do:** keep the line and its second test. Correct the sentence in the plan, so that nobody takes the line for a leftover.

### Note 4 (docs): the number of libraries that were asked

- `docs/project-overview.md`, line 439, says 218. It is the list of Milestone 4, before Koin. The release has 245 now, and they were asked for this report (section 6).
- `evidence/part-1/dependencies.md` lists what went in 1d, but not the four `androidx.hilt` libraries that went in 1c. All of them are gone (`s01-libraries-diff.txt`).
- **What to do:** put the new number into the overview.

### Note 5: the path of the database in the log

- The app was started a second time while it ran. The new `MainActivity` opened the gate again, and SQLCipher wrote a warning with `/data/user/0/dev.taiphuong.motif/databases/motif.db`: it could not change the journal mode, because the database is open already (`s10`).
- **By the code it is not from part 1.** The gate, the file check and the driver did not change. It was not tried with the build of Milestone 4.
- **It gives away nothing:** the path is the same on every phone, and other apps can't read the log. No key and no name is in the line. Feed showed normally after it.
- **What to do:** name it in the known gaps, next to the line `Database keying operation returned:0`.

### Note 6 (carried): the fake key

- The release APK is signed with `CN=Motif Fake Release Key`, as before (`s04-apk-sha.txt`). A private key is planned at the start of Milestone 12 (`docs/motif.md`, lines 1207 and 1452).

## 1. The start intent

| Question | Answer |
|---|---|
| What does Koin pass to `MainViewModel`? | `ActivityVM.kt` of Koin gives the `CreationExtras` of the activity to its factory. The extras of the intent are one of them |
| Does the ViewModel get them? | No. `AndroidParametersHolder` turns them into a value only for a parameter of the type `SavedStateHandle`. No class of the app has one (`git grep`) |
| When are they read? | When the ViewModel is first used, inside `setContent`. That is after `replaceExtras` |
| And a ViewModel that takes a `SavedStateHandle` later? | In an activity without the line it gets the key `evil`. In `MainActivity` it gets nothing (`s05`) |
| Address, action and other parts of the intent | Nothing in the app reads them. No `onNewIntent`, and `MainActivity` uses `intent` in one line only |
| Do the two tests still hold what Milestone 3 asked for? | **Together, yes.** The first one passes without the line, as the plan says. The second one fails without it (`1c-guard-line-test-fails-without-the-line.txt`, read, not run again). Both passed here (`s07`) |

The finding is from `security-report-part-4.md` of Milestone 3, not from Milestone 4.

**On the emulator, with the release build** (`s10`): a cold start with extras that name `DetailNavKey` and `BenchmarkNavKey`, a start with the address `motif://detail/3`, and an intent sent to the running activity. All three showed Feed. `VIEW` without a component finds no activity. No crash.

## 2. Parameters by type

- **Koin also gives a parameter to nested parts.** While it builds a ViewModel, every part below it is first looked up in the parameters, before the definitions (`CoreResolverV2`). A test class two levels down got the nav key without being given it (`s05`).
- **It harms nothing in this app.** A parameter fits only when the value is of the type that is asked for. The values are three nav keys and `WorkerParameters`. All constructors were read: only the three ViewModels and the worker ask for these types, and nothing asks for `NavKey` or `Any`.
- **Where a nav key comes from:** from a tap, or from the saved state, which Android keeps and other apps can't write. It holds an id only. An id that does not exist shows an empty screen, as before.
- **For later:** a parameter must never have a common type such as `String`, `Long` or a function. Then Koin could put it into a part it was not meant for.

## 3. Logging

- **No logger is set,** and the default of Koin is `EmptyLogger` with the level `NONE`. Read in the source, in the compiled library with `javap`, and in the running app (`s05`).
- **In the release build** the loggers that write (`AndroidLogger`, `PrintLogger`) are not there. R8 removed them (`mapping-6fb9a42.txt`).
- **On the emulator:** none of the 1,489 lines names Koin. The extra text of the test intent is only in two lines of `adbd`, which log the command itself. No line has the word "passphrase".
- **Part 1 adds no log call.** The three calls in `LiteRtModelEngine.kt` are older and log the name of a model.
- **When a part can't be built,** the exception holds class names. No nav key and no user data is in it (read in the source).
- **`the database module never logs`** passed (`s07`).

## 4. The list of modules

- `androidContext()` is called before `modules(...)`, so a module that defined `Context` again would stop the start.
- 64 entries are in the running app (`s05`): 25 `single` and 39 `factory`, with an interface counted beside its class, and with the two that `androidContext()` adds. Each fits the table of the plan.
- Notes 1 and 2 say what the settings and the tests do not catch.

## 5. The worker

| Class name in the database of WorkManager | What Koin gives | What happens then |
|---|---|---|
| `ModelDownloadWorker` | The worker with its seven parts | It runs |
| Another worker class of the app | Nothing | WorkManager builds it itself, by reflection |
| A class that is no worker, such as `java.lang.Runtime` | Nothing | WorkManager refuses it (`ClassCastException`) |
| A class that does not exist | Nothing | WorkManager refuses it (`ClassNotFoundException`) |

- All four were tried (`s05`). The fallback belongs to WorkManager.
- **Nobody outside can choose the name.** It is in the private database of WorkManager. `SystemJobService` needs a permission that only Android has, `DiagnosticsReceiver` needs `DUMP`, and the other parts are not exported (`s04-manifest-part1.txt`).
- **In a debug build,** `run-as` could write that database. That is note 6.

## 6. Libraries

- **One question to OSV** with the 245 names and versions of the release, and one old guava version as a control (`s02-osv-request.json`). OSV named three flaws for the control and **none for the 245.**
- **The list** was made new from Gradle, and compared with the 218 of Milestone 4. New are the libraries of `dependencies.md`. Only `androidx.fragment` changed its version, from 1.5.4 to 1.8.9. guava stays at 33.7.2-android.
- **The files are the ones of Maven Central:** the SHA-1 of all 12 Koin and Stately files in the Gradle cache is the published one (`s03`).
- **Licences:** all Koin and Stately descriptions name the Apache License 2.0, as the plan says.
- **Repositories:** Google and Maven Central only, unchanged.
- **Koin switches off a warning of R8:** its rules hold `-dontwarn org.koin.**`. So a missing Koin class would not stop a release build. The flows with the release build would show it.

## 7. The release APK

| What | Result | Evidence |
|---|---|---|
| The APK | SHA-256 `645297d0…`, the same for the saved file, the last build and the one installed on the emulator | `s04-apk-sha.txt`, `s10` |
| Manifest | 7 lines differ, all of them numbers of resources that moved. Theme, label, the two icons, the extraction rules and the two switches of WorkManager point to the same resource | `s04-manifest-*.txt` |
| Permissions | The same | `s04-perm-*.txt` |
| Exported | The same: `MainActivity`, and one service and two receivers behind `BIND_JOB_SERVICE` or `DUMP` | `s04-manifest-part1.txt` |
| Backup, debuggable, plain HTTP | `allowBackup` is false. The other two are not set, so both are off | the same file |
| `appcompat`, `fragment` | No class of them is left in the build | `mapping-6fb9a42.txt` |
| Names that are kept | 16 classes of the app: the activity, the application, the database and its generated class, the worker and the 11 nav keys. No Koin class keeps its name | the same file |
| Private data in the file | None. `version-control-info` names no commit now, because the build ran in a worktree | read from both APKs |

`run-as` and `ls` get nothing from the release build: "package not debuggable" and "Permission denied" (`s10`).

## 8. The database and its key

| Part | Hilt | Koin | Same? |
|---|---|---|---|
| `DatabasePassphrase` | One, folder `noBackupFilesDir`, with the Keystore cipher | The same | Yes |
| `DatabaseGate` | One, with the path of `motif.db`, the passphrase and the file check | The same | Yes |
| `MotifDatabase` | One, with `EncryptedDriver(passphrase::read)` | The same | Yes |
| The two DAOs | New object each time, from the one database | The same | Yes |
| Cipher and file check | Made in place | Own definitions, one user each | Yes, neither keeps a state |

- **In the running app** each of the three is the same object when asked twice, the gate is the same by class and by interface, and it holds the one passphrase (`s05`).
- **Two threads at once** get one object, because Koin locks a `single` while it is built (read in `SingleInstanceFactory`).
- **No other file of `:core:database`** changed, except its build file.

## 9. The repository

- 34 commits, each looked at on its own, so also what was added and removed again (`s09`).
- **No key, password, e-mail address, home folder or network address** in the added lines and messages.
- **No serial number:** every word with the shape of one was looked for. All hits are names from the code. The number itself was not searched, because the phone was not to be asked.
- **No tracked file** is in an `evidence` folder. No APK, key file or picture is in the change.

## 10. The points of earlier reports

| Point in the plan | Done? | Proof |
|---|---|---|
| Unsaved designs are deleted after 30 days | **Yes, moved** | `docs/motif.md`, line 1155: "From Milestone 6 on". The row of Milestone 6 in section 11 (line 1201) still does not name it, as the last report said |
| Template and type stay together | **Yes, moved** | `docs/project-overview.md`, line 508, for Milestone 6 |
| A design that opens by itself starts no generation | **Moved to another milestone than the plan says** | Line 510 says Milestone 7. The plan says Milestone 6. Milestone 7 is right, because the model makes designs there |
| A typed request and the saved state | **Yes, moved** | Line 509, for Milestone 7 |
| The private signing key | **Yes, moved** | `docs/motif.md`, lines 1207 and 1452, for Milestone 12 |
| The start intent | **Yes** | Section 1, with note 3 |
| The database never logs | **Yes** | Section 3 |

**"No earlier report has a point about injection itself"** is not right. `security-report-part-3.md` of Milestone 3 asks for one download in the release build, so that the injection really makes the worker after R8. T-15 did this with Koin: the saved log names `ModelDownloadWorker`, and the text on the screen moved to 0.1 of 0.3 GB (`download/while-downloading.txt`, read, not run again).

## Checks

| Check | Result | How it was checked |
|---|---|---|
| Secrets | PASS | Section 9 |
| Logs, crash reports, analytics | PASS, with note 5 | Section 3 |
| Stored data | PASS, with notes 2 and 6 | Section 8 |
| Backup | PASS | The settings in the APK |
| Network | PASS | No network code changed, except that `ModelTransfer` lost its annotation |
| Open doors | PASS | Section 7 |
| Input from outside | PASS | Sections 1, 2 and 5 |
| Permissions | PASS | Section 7 |
| Libraries | PASS | Section 6 |
| Release build | PASS | Not debuggable. Release lint of `:app`, `:core:database` and the three data modules has no finding in the category Security (`s08`) |
| Tests | PASS | Run again here: `:app` 100, `:core:database` 44, `:data:design` 79, `:data:generation` 145, `:architecture-tests` 68. No failure (`s07`) |
| Its own encryption | PASS | Not changed |
| WebView, login, biometrics, passwords or cards on screen, ads | Doesn't apply | The part has none |

## For later parts

- **Part 2:** ask OSV again when Compose Multiplatform and new versions come in.
- **Part 4:** the test of note 2, before `DatabaseModule.kt` is rewritten, and the same test for iOS.
- **Part 5:** the Koin start moves to `:shared`. Keep `allowOverride(false)`, set no logger on iOS either, and keep the line in `MainActivity`. A start address of iOS must not reach a nav key.
- **Part 7:** the graph test for iOS. It has the same blind spots as notes 1 and 2.
- **Every part:** parameters for Koin only with a type of their own (section 2).

## Not covered

- **The real phone.** It was not touched.
- **`emulator-5554`** was not used. Nothing asked for it.
- **Android 12 and 13** with a foreign object in the intent (note 3). The tests run on SDK 37 only.
- **The download with Koin** was judged from saved text. No download was started.
- **The log during a download, a save or a new collection** was not read here. Part 1 adds no log call there.
- **OSV** knows only what was reported to it. An empty answer does not prove that a library has no flaw. The signatures of the libraries were not checked, only their SHA-1.
- **Release lint of the feature modules.** Only their injection lines changed.
- This finds common mistakes. It is not a penetration test.

## State left

- `emulator-5556`: the app runs and shows Feed. It was stopped once and started three times. Nothing was installed, cleared, saved or downloaded.
- The project: only this report is new. The test files and the changed `DatabaseModule.kt` are gone again, and `build/security-tmp/` is deleted.

## Evidence

In `docs/features/milestone-5-ios-app/evidence/part-1/security/`, git-ignored.

| File | What |
|---|---|
| `release-runtime-classpath.txt`, `s01-libraries.txt`, `s01-libraries-diff.txt` | All libraries of the release, and the comparison with Milestone 4 |
| `s02-osv-request.json`, `s02-osv-answer.json` | The question to OSV and the answer. The last entry is the control |
| `s03-checksums.txt` | SHA-1 of the Koin and Stately files against Maven Central |
| `s04-apk-sha.txt`, `s04-manifest-*.txt`, `s04-perm-*.txt`, `s04-entries-*.txt` | Both release APKs: checksum, signer, manifest, permissions, content |
| `s05-probe.txt` | What the scratch tests printed: extras, definitions, parameters, the database, the worker |
| `s06-mutation.diff`, `s06-mutation-result.txt` | The change of note 2, and the tests that still passed |
| `s07-tests.txt`, `s08-lint-release.txt` | The tests without any change, and release lint |
| `s09-secrets-serial.txt` | The search of the commits |
| `s10-device-5556.txt` | The starts on the emulator, and every log line of the app |
| `r2-s01` to `r2-s07` | Fix round 1: the libraries, the change of the gate and its result, the tests without it, the files of the new test, the search of the commits |
| `r3-s01` to `r3-s03` | Fix round 2 and 1f: both manifests and signers, the lines read in WorkManager and Koin, the search of the commits |
| `scripts/` | The scratch tests, the list of libraries and the device script |

## Questions for the developer

None.
