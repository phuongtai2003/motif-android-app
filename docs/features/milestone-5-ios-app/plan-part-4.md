# Milestone 5, part 4: the encrypted database and the stores on iOS, plan

Status: Approved

Part 4 of `parts.md`. It completes AC-25 and AC-27 and shows AC-26 by tests, before its part. The Android app keeps its behavior, its files, its key and its schema. The iOS app still has no screen: it shows one more line of text from shared code.

## Gate G3: passed

Tried on 28 December 2026 in a throwaway Gradle project with copies of the real modules. The outputs are in `evidence/part-4/gate-g3/`, with a `README.md` that names each file. The folder is not in git, so the numbers that matter are here.

| Question | Answer | Evidence |
|---|---|---|
| Does Room open a database through an own SQLCipher driver in the simulator? | **Yes, at the first try.** A design is written through `DesignDao`, the database is closed, opened again and read. The file starts with `01d919a9…`, not with `SQLite format 3`. A wrong key fails with `SQLiteException: Error code: 26, message: file is not a database`, and `CipherFileCheck` gives `false` | `01` |
| Where does SQLCipher come from? | `SQLCipher.xcframework.zip` **4.22.0**, the version of Android, from the GitHub release of `sqlcipher/SQLCipher.swift`, the Swift package of Zetetic. 51,797,794 bytes. BSD-style licence. A dynamic framework: `ios-arm64` 1.57 MB, the simulator slice 3.14 MB. It needs only `Security` and `CoreFoundation` | `02` |
| Is the linked library SQLCipher? | `PRAGMA cipher_version` gives `4.22.0 community`, in the test binary and in the app. Neither links the system `libsqlite3`. All 23 `sqlite3_*` symbols are bound to `SQLCipher` | `01`, `02`, `03b` |
| The Keychain | **Not in a test binary:** -25291 with `--standalone`, -34018 inside a booted simulator. **In the real app it works,** with an ad-hoc signature, no team and no entitlement. `kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly` gives `pdmn = cku` and `sync = 0` | `03a`, `03b` |
| Room's compiler, schema, tests | KSP runs for Android and both iOS targets. Each writes a `1.json` that is byte-equal to the file of the repository. The 22 DAO tests pass from `commonTest` on the simulator, and 47 of 47 tests of the module on Android | `01`, `04c` |
| The JSON files | A Gradle task writes them into Kotlin constants, as part 3 does for the model list. 78 tests of `:data:design` pass from `commonTest` on both platforms | `05` |

What the probe found, and the plan now knows:

- **The real app** (`03b`). First start: no Keychain item, then one of 32 bytes, 10 sample designs, and `Library/Application Support/database/motif.db` starts with `8955e766…`. After a restart: the same item, 10 designs. The folders `database` and `datastore` carry the backup flag. No file holds `Tidal Glass` or `SQLite format 3`. With the item deleted the storage is `Unreadable` and the file keeps its bytes. After `startFresh()`: a new file, a new item, 10 designs.
- **Never `androidx.sqlite:sqlite-bundled` on iOS** (`02b`). With it the binary holds 292 `sqlite3_*` symbols of a plain SQLite 3.50.1, and the own driver calls those. Only `sqlite3_key` still comes from SQLCipher and returns code 1. A driver that checks that code fails loudly. One that does not would write a plain file.
- **Room 3.0.3 brings `sqlite-framework` for iOS.** Nothing calls its driver, so nothing of it is linked.
- **What Kotlin/Native refuses** (`04a`, `04b`): 90 errors in 6 files of `:core:database` and 30 in the two data modules. They are `java.io`, `java.security`, `javax.crypto`, the Keystore, Zetetic's driver, `Dispatchers.IO`, `@Synchronized`, `Context` and assets, `android.database.SQLException`, `System::currentTimeMillis`, and a missing `@ConstructedBy` on the database class.
- **No migration test exists:** the schema is at version 1. Room's `MigrationTestHelper` works on the simulator with the own driver (`04e`), for the day version 2 comes.
- **The archive** unpacks to 127 MB with 10 links, in the macOS slices. The two iOS slices alone: 21 files, no link, 23 MB.
- `sqlite3` and `sqlite3_stmt` are opaque, so Kotlin imports them from `cnames.structs`. `SQLiteException` has a restricted constructor: throw it with `androidx.sqlite.throwSQLiteException(code, message)`.
- OSV answers nothing for SQLCipher, also for the control (`06`). It does not know the library by these names.

## Approach

The three modules become shared modules in small steps, as `:data:generation` did in part 3: first the files move and no line changes, then the code that holds rules goes to `commonMain`. The entities, the DAOs, the database class, the gate, the repositories and the sample designs are shared. Three things stay per platform: the driver, the place of the passphrase, and the folders.

On iOS the driver is one Kotlin file over the C API of SQLCipher, and the passphrase is a Keychain item. A Gradle task fetches the library with pinned sums, as for the engine. The tests of today move to `commonTest`, so the same test runs on both platforms. Tests that need the Keystore file or Robolectric stay for Android, unchanged, and guard Android.

## Criteria

- AC-25 Given the app after its first start, when the database file in the app's container is read, then it does not start with `SQLite format 3`, and the app opens it again after a restart.
- AC-27 Given the database, the DataStore files and the model files, when their backup flag is read, then each is left out of the backup of iOS.
- AC-26 (shown by tests, its screen comes in part 5) Given the passphrase of the database, when the container, the log and the Keychain are read, then it is only in the Keychain, as an item that stays on this device. Given the item is deleted, then the app shows the error screen and deletes nothing before "Start fresh".

## Architecture

```mermaid
flowchart TD
  app["iosApp (changed: links SQLCipher)"] --> shared[":shared (changed)"]
  shared --> dd[":data:design (changed: shared)"]
  shared --> ds[":data:settings (changed: shared)"]
  shared --> dg[":data:generation (changed)"]
  dd --> db[":core:database (changed: shared)"]
  ds --> cds[":core:datastore (new)"]
  dg --> cds
  db --> common["commonMain: entities, DAOs, MotifDatabase, gate, file check"]
  db --> android["androidMain: DatabasePassphrase, Keystore, EncryptedDriver. Unchanged"]
  db --> ios["iosMain (new): EncryptedDriver, KeychainPassphrase, DatabaseFiles"]
  ios --> lib["SQLCipher.xcframework 4.22.0 (new, fetched by IosLibraries.kt)"]
  ios --> kc["Keychain"]
```

## Main flow

```mermaid
sequenceDiagram
  participant S as DesignStorage
  participant G as EncryptedDatabaseGate
  participant K as KeychainPassphrase
  participant D as EncryptedDriver (iOS)
  S->>G: open()
  G->>K: exists()
  alt file exists and no item
    G-->>S: Unreadable, nothing deleted
  else
    G->>K: readOrCreate()
    K-->>G: 32 bytes, or null when the Keychain fails
    G->>D: open(file), sqlite3_key, read sqlite_master
    D-->>G: a row, or SQLiteException code 26
    G-->>S: Ready or Unreadable
    S->>D: through Room: count, insert the 10 samples
  end
```

## Data and API

`:core:database`, `commonMain` (paths are `okio.Path`):

```kotlin
internal interface PassphraseStore { fun exists(): Boolean; fun read(): ByteArray?; fun readOrCreate(): ByteArray?; fun delete() }
internal fun interface DatabaseFileCheck { fun canRead(file: Path, passphrase: ByteArray): Boolean }
internal class CipherFileCheck(newDriver: (passphrase: () -> ByteArray?) -> SQLiteDriver) : DatabaseFileCheck
internal class EncryptedDatabaseGate(databaseFile: () -> Path, passphrase: PassphraseStore, fileCheck: DatabaseFileCheck, dispatcher: CoroutineDispatcher) : DatabaseGate
@ConstructedBy(MotifDatabaseConstructor::class) internal abstract class MotifDatabase : RoomDatabase()
internal expect object MotifDatabaseConstructor : RoomDatabaseConstructor<MotifDatabase>
```

`iosMain`:

```kotlin
internal class EncryptedDriver(passphrase: () -> ByteArray?) : SQLiteDriver
internal class KeychainPassphrase(service: String) : PassphraseStore
internal class DatabaseFiles(supportFolder: Path) { fun databaseFile(): Path }
val databaseModule: Module
```

`androidMain`: `DatabasePassphrase` keeps its name and code and gets `: PassphraseStore` and four `override`. `EncryptedDriver` is unchanged.

`:core:datastore`, `iosMain`:

```kotlin
fun applicationSupportFolder(): Path
fun createPreferencesDataStore(supportFolder: Path, fileName: String, scope: CoroutineScope): DataStore<Preferences>
```

`:data:design`, `commonMain`: `internal class AssetTemplateRepository : TemplateRepository` with no `Context`. It reads the generated `TOKENS_JSON`, `PRESETS_JSON` and `TEMPLATE_JSON_BY_FILE: Map<String, String>`.

Fixed values:

- **Library:** `https://github.com/sqlcipher/SQLCipher.swift/releases/download/4.22.0/SQLCipher.xcframework.zip`. SHA-256 of the archive `6f9bb444b0044ef5d05dd4fdcc85c0b4d4b5ce4ed938d7b6684c6b23fd4d960a`. Only `ios-arm64` and `ios-arm64_x86_64-simulator` are unpacked, into `cipher/ios/4.22.0/SQLCipher.xcframework/`. SHA-256 over all their files `475be81eb26868d936de01d282c0233896633ef89db4512a0506acc5ebbffa3d`.
- **Keychain item:** generic password, service `dev.taiphuong.motif.database`, account `database-passphrase`, 32 bytes from `SecRandomCopyBytes`, `kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly`, `kSecAttrSynchronizable` false.
- **Files on iOS:** `Library/Application Support/database/motif.db` and `Library/Application Support/datastore/settings.preferences_pb`. The backup flag is on the folders `database` and `datastore`.
- **Schema file:** SHA-256 `c96f7d3918fb3f10511018b02dbceab2d0a4bea0140ae4fa9d7479bdf12c56fc`, identity hash `84aeb22cdf04d316979ab5951d7b987c`.

## Behavior

- **Driver.** It opens with read, write and create, and gives the key as `x'<64 hex digits>'`, as on Android, so the file format is the same. It checks the result of `sqlite3_key`, and that `PRAGMA cipher_version` gives a row. If not, it closes and throws. So a build that links a plain SQLite can't write a file. `hasConnectionPool` stays `false`: Room opens its own connections, and each gets the key.
- **Errors** are `SQLiteException` with SQLite's code and message. No passphrase is an `IllegalStateException`, as on Android.
- **Keychain.** A read is found, missing or failed. `exists()` is `false` only for `errSecItemNotFound`. A failed read gives `null`, so the gate says `Unreadable`. No item is made after a failed read, and only `delete()` deletes. The passphrase is kept in memory after the first read, as on Android.
- **The gate keeps its logic.** A file without a passphrase is `Unreadable`, and nothing is deleted before `startFresh()`.
- **No log line** in our code of `:core:database`, on either platform. SQLCipher writes its own: after a wrong key three error lines go to the system log of iOS, such as `hmac check failed for pgno=1`. They hold no key, no path and no data (note 5 of `security-report-part-4.md`).
- **Templates** are parsed once, on `Dispatchers.Default`, so the first read stays off the main thread as today.
- **Koin on iOS.** The database closes and the scope of the settings store ends when Koin closes, because `:shared` still opens a Koin for a moment.
- **Android keeps** `databases/motif.db`, `no_backup/database-passphrase`, the key alias `motif-database-key`, the DataStore files `settings`, `models` and `run_history`, and schema version 1.

## Steps

Line counts are from `git diff -M --stat`. A moved file counts 0. A file moves in one commit and changes in the next. A pull request that grows past about 600 lines is split.

Rules for every builder and tester:

- Read `.claude/rules/conventions.md` and `.claude/rules/preferences.md` first. The files in `evidence/part-4/gate-g3/probe-files/` compiled in the gate. They are a start, not the final code.
- After each pull request `./gradlew check` passes and Android is unchanged: same pictures, same database file and key, same schema file.
- A file changes only where this plan says. One Gradle command at a time, never `./gradlew --stop`.
- Temporary files go into `build/<role>-tmp/` of the worktree, never into a temp folder of the system. No large test files. A Kotlin file saved as evidence ends in `.kt.txt`.
- No Android device is touched before step 23. A simulator is booted only for steps 19 and 23, and shut down after. No device serial, no simulator id and no access group prefix goes into a tracked file.
- A trial with planted code runs with `--no-build-cache`.
- The only download of a native binary is the one of step 6.
- A step that does not work as written: stop and report. Switch no test or rule off.
- No `sqlite-bundled` in any iOS source set.

### Pull request 4a: `milestone-5/4a-plan`

- [x] 1. This plan.

### Pull request 4b: `milestone-5/4b-database-shared-module` (about 90 lines, 26 moved files)

- [x] 2. `:core:database` applies `motif.shared.library`, `com.android.lint`, KSP and the Room plugin, with KSP for Android only. The nine files without Android code (the two DAOs, the three entities, `CollectionRow`, `DesignCollectionCount`, `DatabaseGate`, `DatabaseOpenResult`) move to `src/commonMain`. The other eight move to `src/androidMain` with the ending `.android.kt`. The tests move to `src/androidHostTest`. No line of them changes. `SharedCodeRulesTest` lists the module.
      Files: `core/database/build.gradle.kts`, `core/database/src/**`, `architecture-tests/.../SharedCodeRulesTest.kt`
      Check: `./gradlew check` and `./gradlew assembleRelease` pass. 47 tests in `:core:database:testAndroidHostTest`. `git status` shows no change under `core/database/schemas`.

### Pull request 4c: `milestone-5/4c-database-shared-code` (about 250 lines)

- [x] 3. `MotifDatabase` moves to `commonMain` with `@ConstructedBy` and the `expect object`. KSP also runs for the two iOS targets. The module gets `-Xexpect-actual-classes`.
- [x] 4. `PassphraseStore`, `DatabaseFileCheck`, `CipherFileCheck` and `EncryptedDatabaseGate` in `commonMain`, as in "Data and API", with okio. `DatabaseModule.android.kt` gives the gate `Dispatchers.IO` and the okio path of the same file, and gives `CipherFileCheck` the driver. The Android tests change only the lines that build the gate.
      Files: `core/database/src/commonMain/.../*.kt`, `DatabasePassphrase.android.kt`, `DatabaseModule.android.kt`, `EncryptedDatabaseGateTest.kt`, `core/database/build.gradle.kts`
      Check: `./gradlew check`. 47 tests. The schema file keeps its SHA-256 (T-13).

### Pull request 4d: `milestone-5/4d-ios-cipher-library` (about 200 lines)

- [x] 5. `EngineLibrary.kt` is renamed to `IosLibraries.kt`. Its fetch, its two checks and its unpack become one private function with the address, the two sums, the folder and the entries to unpack as parameters. The engine keeps its values.
- [x] 6. `registerFetchCipherLibrary()` and `cipherLibraryFolder()` with the values of "Data and API". The version is `sqlcipher` of the catalog, which is now the version for both platforms. `.gitignore` gets `/cipher/`. `ProductionFiles.kt` and the inputs of the architecture tests leave the folder out.
- [x] 7. `sqlcipher.def`: package `sqlcipher`, header `SQLCipher/sqlite3.h` only, `-DSQLITE_HAS_CODEC`. The build file gives both iOS targets the binding, and the test binary the linker options and the run path. `ModelRulesTest` allows this second definition with its one header. `NetworkRulesTest` names the new file name.
      Files: `build-logic/convention/src/main/kotlin/IosLibraries.kt`, `.gitignore`, `core/database/src/nativeInterop/cinterop/sqlcipher.def` (new), `core/database/build.gradle.kts`, `ModelRulesTest.kt`, `NetworkRulesTest.kt`, `ProductionFiles.kt`, `architecture-tests/build.gradle.kts`
      Check: `./gradlew check`. A dry run of `assembleDebug` and of `test` does not name the task. A wrong sum fails with both sums. With the folder in place the task passes with `--offline`.

### Pull request 4e: `milestone-5/4e-ios-driver` (about 420 lines)

- [x] 8. `EncryptedDriver.ios.kt`: driver, connection and statement over the C API, as in "Behavior". It is the only file that names `sqlcipher`.
- [x] 9. `DesignDaoTest`, `CollectionDaoTest` and `DesignRow.kt` move to `commonTest`: `kotlin.test`, `SQLiteException`, no comma in the 7 names that have one, and `expect fun testDriver()`. On the computer it is the bundled driver, on iOS the own driver with a fixed key.
- [x] 10. `EncryptedDriverTest` in `iosTest` (T-1 to T-3). Its files go into a new folder under okio's temporary folder, deleted after each test.
      Files: `core/database/src/iosMain/.../EncryptedDriver.ios.kt` (new), `core/database/src/commonTest/**`, `src/androidHostTest/.../TestDriver.android.kt` (new), `src/iosTest/**` (new), `SharedCodeRulesTest.kt` (the module may name `sqlcipher`)
      Check: `./gradlew check`. 22 DAO tests on each platform.

### Pull request 4f: `milestone-5/4f-ios-passphrase-and-files` (about 380 lines)

- [x] 11. `KeychainPassphrase.ios.kt`, the only file that names `platform.Security`.
- [x] 12. `DatabaseFiles.ios.kt` makes the folder `database` with the backup flag at each call. `DatabaseModule.ios.kt` as the Android one, with the Keychain, the own driver and `onClose`.
- [x] 13. Tests in `iosTest`: T-4, T-5 and T-6. They give a test folder and a store in memory. No test calls the Keychain, because it answers -25291 there.
      Files: three new files in `core/database/src/iosMain`, three in `src/iosTest`, `SharedCodeRulesTest.kt` (the module may name `platform.Security` and `platform.CoreFoundation`)
      Check: `./gradlew check`.

### Pull request 4g: `milestone-5/4g-datastore-and-settings` (about 330 lines, 4 moved files)

- [x] 14. New module `:core:datastore` with `PreferencesDataStore.ios.kt` and its test (T-7). `settings.gradle.kts` and the rules list it.
- [x] 15. `:data:generation` uses it. `IosDevice.dataStoreFolder()` and its test lines go. The file names stay.
- [x] 16. `:data:settings` becomes a shared module. `DataStoreAppearanceRepository` moves to `commonMain` with `okio.IOException`. The two Android files keep their lines. `SettingsDataModule.ios.kt` is new. The test moves to `commonTest` and opens its store with `createWithPath` (T-8).
      Files: `core/datastore/**` (new), `settings.gradle.kts`, `data/generation/src/iosMain/.../PreferencesDataStore.ios.kt`, `IosDevice.ios.kt`, `IosDeviceTest.kt`, `data/settings/**`, `SharedCodeRulesTest.kt`
      Check: `./gradlew check`. 8 tests of `:data:settings` on each platform.

### Pull request 4h: `milestone-5/4h-design-data-shared` (about 250 lines, 32 moved files)

- [x] 17. `:data:design` becomes a shared module, all code in `commonMain`. The five JSON files move to `data/design/assets/`. A task `generateAssetConstants` writes them into constants. `AssetTemplateRepository` loses its `Context`. `DatabaseWrites.kt` catches `androidx.sqlite.SQLiteException`. The three clocks are `kotlin.time.Clock`.
- [x] 18. 15 test files move to `commonTest`: `kotlin.test`, no comma in the 14 names that have one, the constants in place of files, `throwSQLiteException` in the two fake DAOs. `SamplePromptsTest` stays in `androidHostTest`. Its intro names the new folder, so `docs/sample-prompts.md` is copied again. `:core:render` and `scripts/benchmark_results.py` name the new folder.
      Files: `data/design/**`, `core/render/build.gradle.kts`, `core/render/src/test/.../TemplateFiles.kt`, `scripts/benchmark_results.py`, `docs/sample-prompts.md`, `SharedCodeRulesTest.kt`
      Check: `./gradlew check`. 79 tests on Android and 78 on iOS. The Python tests. `git diff docs/sample-prompts.md` shows the intro only.

### Pull request 4i: `milestone-5/4i-ios-app` (about 130 lines, and the project file)

- [x] 19. `:shared` depends on `:data:design` and `:data:settings`, and gets the task `embedCipherForXcode`. The script of the Xcode project calls it, and the project links `-framework SQLCipher`. `sharedCodeProof()` gets a third line: "Its database holds 10 designs." or "Its database can't be opened."
      Files: `shared/build.gradle.kts`, `shared/src/iosMain/.../SharedModules.kt`, `SharedCodeProof.kt`, `iosApp/iosApp.xcodeproj/project.pbxproj`
      Check: `./gradlew check`. `scripts/run_ios.sh` starts the app once and the line shows 10 designs.

### Pull request 4j: `milestone-5/4j-database-rules` (about 280 lines)

- [x] 20. `DatabaseRulesTest`, each rule with a planted text:
      - Only `KeychainPassphrase.ios.kt` names the Keychain (`platform.Security`, `SecItem…`, `kSec…`), also not `shared/src/iosMain`.
      - Only `EncryptedDriver.ios.kt` names `sqlcipher`.
      - The log calls learn `NSLog`, `os_log` and `print`.
      - No Swift file names `Security`, `SecItem`, `SQLCipher` or `sqlite3`.
      - The Xcode project only links SQLCipher.
      - No build file names `sqlite-bundled` outside `androidHostTest`.
- [x] 21. One run with real planted files. The output goes to `evidence/part-4/4j/`.
      Files: `architecture-tests/.../DatabaseRulesTest.kt`, `ProductionFiles.kt`

### Pull request 4j2: `milestone-5/4j2-security-fixes` (about 160 lines)

Notes 1, 2 and 3 of `security-report-part-4.md`, added after the security test.

- [x] 21a. `DatabaseRulesTest`, each rule with a planted text:
      - No production code names a driver of `androidx.sqlite.driver`, and no build file links the SQLite of iOS (`-lsqlite3`).
      - `shared/` never logs, with the same list of log calls as `:core:database`. No Swift file logs.
      - The Keychain item has `kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly` as its only access setting, and `kSecAttrSynchronizable` with `kCFBooleanFalse`.
- [x] 21b. One run with real planted files. The output goes to `evidence/part-4/4j2/`.
      Files: `architecture-tests/.../DatabaseRulesTest.kt`

### Pull request 4k: `milestone-5/4k-part-4-reports`

- [x] 22. Docs: `conventions.md` (commands, module table, Database, Models, Connections, Shuffle, version of SQLCipher), `docs/project-overview.md` (modules, where things are, the sentence about the Keychain rule), `docs/motif.md` (section 5, the encrypted database on iOS, G3), `requirements.md` (the JSON files of the data layer are generated constants, G3 is answered), `parts.md` (status, the Licenses line names SQLCipher, part 5 gets the points below).
- [x] 23. From scratch on the last commit, outputs in `evidence/part-4/final/`: `./gradlew check --rerun-tasks`, `verifyRoborazziDebug`, `assembleRelease`, the Python tests, the 13 flows, then T-10 and T-11.
- [x] 24. `test-report-part-4.md` and `security-report-part-4.md`. The tester writes after the security tester.

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-25, "Done when" | unit, iOS | A design is written through `DesignDao`, the database is closed and opened again. Then it is read, and the file does not start with `SQLite format 3` | `EncryptedDriverTest` |
| T-2 | AC-25 | unit, iOS | `PRAGMA cipher_version` gives a row | `EncryptedDriverTest` |
| T-3 | AC-26 | unit, iOS | A wrong key fails with code 26. `CipherFileCheck` gives `false` for it and for a plain file | `EncryptedDriverTest` |
| T-4 | AC-26 | unit, iOS | A file and an empty store: `Unreadable`, the bytes stay. Another passphrase: the same. After `startFresh()` file and passphrase are gone, then `Ready` | `EncryptedDatabaseGateOnIosTest` |
| T-5 | AC-27 | unit, iOS | The folder `database` has the flag and its parent has not. Again after the folder was deleted | `DatabaseFilesTest` |
| T-6 | Note 2 of part 1 | unit, iOS | Koin gives one store, one gate and one database | `DatabaseModuleTest` (iosTest) |
| T-7 | AC-27 | unit, iOS | The folder `datastore` has the flag, and the file is inside it | `core/datastore/src/iosTest/.../PreferencesDataStoreTest.kt` |
| T-8 | Goal | unit, both | The three picks are read by a new repository on the same file | `DataStoreAppearanceRepositoryTest` |
| T-9 | Goal, Android whole | unit, both | The 22 DAO tests and the 78 tests of `:data:design` have the same names on both platforms. On Android the gate, passphrase, module and schema tests pass unchanged | `commonTest`, `androidHostTest` |
| T-10 | AC-25, AC-26, AC-27 | simulator, one run | On a new simulator made for this test: the app shows 10 designs. `xxd -l 16` of `motif.db`. `xattr` of `database`, `datastore` and `models`. No file with "passphrase" in its name, and no log line of the database. After a restart again 10 designs. After `xcrun simctl keychain <it> reset`: "can't be opened", and the file keeps its bytes. Then the simulator is deleted | `scripts/run_ios.sh` |
| T-11 | Android data survives | emulator, one run | On `Motif_No_Model`: the build of `main`, a saved design, a collection and a theme pick. The build of part 4 is installed over it. All three are there, and `run-as` lists `databases/motif.db`, `no_backup/database-passphrase` and `files/datastore/settings.preferences_pb`. It removes what it saved | manual |
| T-12 | Rules | architecture | Each planted fault of step 20 is found | `DatabaseRulesTest`, `ModelRulesTest`, `SharedCodeRulesTest` |
| T-13 | One schema | command | After `./gradlew check`, `shasum -a 256` of `1.json` is `c96f7d39…56fc` | none |
| T-14 | Android whole | all | Step 23 passes, and the 253 pictures match | none |

## Points of earlier reports

| Point | Where |
|---|---|
| Security 1, note 2: the single passphrase and database, also for iOS | Android has it since `3ce79ec`. iOS: T-6 |
| Security 2, note 4 and line 242; security 3, lines 103 and 295; test 2, line 148; test 3, line 179: the Keychain and the log calls of iOS in the rules | Step 20 |
| Security 2, line 242: a library outside Maven has a pinned SHA-256, and OSV is asked in another way | Step 6. OSV by name is empty, so the security tester asks about SQLite 3.55.0 |
| Test 2, line 123: the sentence in `project-overview.md` | Step 22 |
| Test 3, line 41: AC-27 for the database | T-5, T-10 |
| Security 3: notices, privacy manifest, a new version of a library | Step 22. The framework brings its own `PrivacyInfo.xcprivacy` |
| `parts.md`: the migration test on the simulator | Not built. There is no migration at version 1 |

For part 5: the error screen needs a way to delete the item (`simctl keychain reset`). A test binary that reaches `databaseModule` must link SQLCipher. Koin for real removes `SharedModules.kt`.

## What the security tester looks at

- The archive and its two sums, the tag and the publisher. What the library imports and whether it connects.
- The container, the log and the Keychain file of the simulator: the passphrase is nowhere but in the item, with `pdmn = cku` and `sync = 0`.
- `motif.db`, `-wal` and `-shm`: no plain text.
- What `Unreadable` leaves behind, and what `startFresh()` deletes.
- The driver with a plain SQLite linked: it must refuse.
- The rules of step 20 with own planted files, Swift included.
- The release APK of Android: same permissions, same libraries except the assets that left.
- The backup flags after the folders were deleted and made again.

## Decisions to check

1. **The Keychain class has no test in `check`.** It can't run in a test binary. Its logic is small, the gate is tested with a store in memory, and T-10 shows the real one.
2. **`AfterFirstUnlockThisDeviceOnly`**, the twin of the Android key. `WhenUnlockedThisDeviceOnly` is stricter, but a start while the phone is locked would show the error screen with "Start fresh".
3. **Generated constants for the JSON files, not Compose resources** as `requirements.md` names. The plugin comes in part 5, and the tests need the files now. The files leave the `assets` of the APK.
4. **`:core:datastore` holds only iOS code.** The Android twins stay in their data modules.
5. **Three small copies of "a folder without backup"** (models, DataStore, database), because `:core:database` may use no module of the project. The other way is a `:core:common` and a changed rule.
6. **The driver asks `PRAGMA cipher_version` at each open.**
7. `EngineLibrary.kt` becomes `IosLibraries.kt`, and the library lives in a new ignored folder `cipher/`.
8. The interface is `PassphraseStore`, and the Android class keeps the name `DatabasePassphrase`.
9. T-10 uses a simulator that the tester makes and deletes, so no Keychain of the developer's simulators is reset.

## Approved with the plan

The developer approved the plan with these points and the picks above on 28 December 2026.

- SQLCipher for iOS 4.22.0 as a native library that the build downloads, with the two sums above.
- The new module `:core:datastore`.
- Build changes: KSP for the iOS targets, `-Xexpect-actual-classes` in `:core:database`, the renamed file, the folder `cipher/`.
- The JSON files move to `data/design/assets/`.
- The tester makes and deletes one simulator, and installs two builds on `Motif_No_Model`.

## Risks

- **A plain SQLite is linked one day.** The driver refuses, T-2 fails, and a rule forbids `sqlite-bundled`.
- **R8 and the shared database module.** `assembleRelease` runs in 4b and at the end, and T-11 starts the build.
- **The simulator is not a phone.** A locked phone, a real backup and a restore are not shown.
- **One version for both platforms.** A new SQLCipher needs two new sums, or the next build for iOS stops.
- **The licence** asks for its notice in the app. No screen shows it yet, as for the engine.
- `check` gets longer by three modules on the simulator.

## Not verified

- A real iPhone, the Keychain while the phone is locked, and what an iCloud backup holds.
- Compose resources for the JSON files.
- Known flaws of SQLCipher 4.22.0 and SQLite 3.55.0: OSV has no entry by these names.
- A migration, because there is none.

## Changes to the plan

- **4c, step 4:** `app/src/test/kotlin/dev/taiphuong/motif/MotifGraphTest.kt` changes too. Its two lists get `CoroutineDispatcher` and `Function1`, because `EncryptedDatabaseGate` and `CipherFileCheck` now take one of each and the module file writes them in place. The test is in `:app` and can't name these internal classes, so an exception for only those two is not possible. The cost: a missing dispatcher or a missing function with one parameter is no longer reported in any module.
- **4c, step 4:** `EncryptedDatabaseGate` has the small function `goOnWhenItFails`. okio throws an `IOException` where `java.io.File` returned `false`, so the gate catches it and behaves as before. No test covers a delete that fails.
- **4f, steps 11 to 13:** `KeychainPassphrase` treats an item that does not hold 32 bytes as a failed read, so it gives no passphrase and the item stays, as a damaged file does on Android. `src/iosTest` has two small helper files more, `FakePassphraseStore.kt` and `TestFolder.kt`, and `EncryptedDriverTest` uses the second one. `core/database/build.gradle.kts` gets `koin-core` for iOS.
- **4g, step 14:** `createPreferencesDataStore` also takes over the lines of `IosDevice` that replace a plain file with the name of the folder, so `:data:generation` behaves as before. No test covers this for the folder `datastore`, and none did before.
- **4g, step 15:** `IosDevice.supportFolder` is no longer private, because the two stores of `:data:generation` pass it on. `GenerationDataModuleTest` names the folder itself, and `data/generation/build.gradle.kts` gets the new module.
- **4g, step 16:** in `SharedCodeRulesTest` the list of shared modules is one text now, because the three copies became too long for a line.
- **4h, step 17:** `:core:database` declares `expect val databaseModule` in the new `DatabaseModule.kt` of `commonMain`, with `actual` in its two module files and `koin-core` in `commonMain`. Without it `:data:design:compileCommonMainKotlinMetadata` failed with "Unresolved reference 'databaseModule'", because the shared `DesignDataModule.kt` names it. `./gradlew check` does not see this: it compiles the shared code only together with the code of each platform. `./gradlew assemble` compiles it alone.
- **4i, step 19:** the two tasks that copy a library into the iOS app come from one function in `shared/build.gradle.kts`, so the lines of `embedEngineForXcode` moved into it. The Koin of `:shared` refuses two definitions of the same type with `allowOverride(false)`.
- **4j, step 20:** four small additions. The log calls also learn `printf` and `::println`. The rule of the Xcode project also reads the settings files (`.xcconfig`, `.plist`, `.entitlements`) and refuses every other SQLite, such as `-lsqlite3`. A rule on `gradle/libs.versions.toml` refuses an alias or a bundle that hides `sqlite-bundled`. `ModelRulesTest.kt` changes too: it shares the function for "only links" in `ProductionFiles.kt`, and one long line of a message is broken.
- **4j2, steps 21a and 21b:** a pull request that the plan did not have. It holds notes 1, 2 and 3 of the security report as rules.
- **4k, step 22:** the status of part 4 in `parts.md` is still "To do", because the final test is open. The security report is committed with the docs, before the test report.
