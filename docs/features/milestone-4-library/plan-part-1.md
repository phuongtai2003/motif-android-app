# Milestone 4, part 1: the encrypted database plan

Status: Approved

Part 1 of `parts.md`, in six stacked pull requests: 1a, 1b, 1b-2, 1c, 1d and 1e. It completes AC-1, AC-2, AC-3, AC-5, AC-6, AC-7, AC-9 and AC-10 of `requirements.md`, and it shows AC-8 early, because a missing R8 rule or a library that does not load shows only on a device.

After this part the app looks the same as today. The 10 sample designs come from an encrypted database, and a database that can't be opened leads to an error screen with "Start fresh".

Written at commit `3e38494` on 26 December 2026. Kotlin code follows `.claude/rules/clean-code.md`, `conventions.md` and `preferences.md`.

## Approach

- **One new module, `:core:database`,** holds Room 3, SQLCipher and the Android Keystore. Nothing else names them. `:data:design` gets a DAO from Hilt, the usual shape of Room with Hilt, so a repository is tested with a fake DAO and needs no database.
- **The passphrase is read when Room opens the file, not when Hilt builds the graph.** A small driver of our own asks for the passphrase inside `open`, which Room calls on its own thread. So nothing reads a file or the Keystore on the main thread.
- **The app asks "can the database be opened?" once, before the first screen is known.** `DatabaseGate.open()` reads or makes the passphrase and tries the file with SQLCipher directly. Room has not touched the file at that moment. So after "Start fresh" the same Room object works with the new file, and the app needs no restart.
- **Presentation sees a domain interface.** `MainViewModel` asks `DesignStorage` of `:domain:design`, which `:data:design` implements. The error screen is a third start screen in `:app`, next to "Choose a model" and Feed.
- **The sample designs are the first content.** When the `designs` table is empty at the open, the 10 sample recipes are put in. Nothing deletes a design in this milestone, so this happens once.
- **Risky things come early.** The third pull request opens the encrypted file on an emulator with 16 KB pages. The fourth one, the first in which Room reads real rows, runs the release build with R8.

## Architecture

```mermaid
flowchart TD
    subgraph appModule[":app"]
        MainVM["MainViewModel (changed: asks the storage first)"]
        MotifApp["MotifApp (changed: third start screen)"]
        ErrorScreen["DatabaseErrorScreen (new)"]
    end
    subgraph domain[":domain:design"]
        Storage["DesignStorage (new interface)"]
        RepoIface["DesignRepository (not changed)"]
    end
    subgraph data[":data:design"]
        EncStorage["EncryptedDesignStorage (new)"]
        RoomRepo["RoomDesignRepository (new, replaces InMemoryDesignRepository)"]
        Rows["DesignRows: row to design and back (new)"]
        Samples["SampleDesigns: the 10 recipes (moved)"]
    end
    subgraph database[":core:database (new)"]
        Gate["DatabaseGate"]
        Dao["DesignDao"]
        Db["MotifDatabase, version 1"]
        Driver["EncryptedDriver"]
        Pass["DatabasePassphrase"]
        Cipher["KeystorePassphraseCipher"]
    end
    File[("databases/motif.db, encrypted")]
    PassFile[("no_backup/database-passphrase, encrypted")]
    Keystore[("Android Keystore: AES-256-GCM key")]

    MainVM --> Storage
    MotifApp --> ErrorScreen
    EncStorage -.implements.-> Storage
    RoomRepo -.implements.-> RepoIface
    EncStorage --> Gate
    EncStorage --> Dao
    EncStorage --> Samples
    RoomRepo --> Dao
    RoomRepo --> Rows
    Dao --> Db
    Db --> Driver
    Driver --> Pass
    Gate --> Pass
    Gate --> File
    Pass --> Cipher
    Pass --> PassFile
    Cipher --> Keystore
    Driver --> File
```

## Main flow

```mermaid
sequenceDiagram
    participant A as MainViewModel
    participant S as EncryptedDesignStorage
    participant G as DatabaseGate
    participant P as DatabasePassphrase
    participant D as DesignDao (Room)

    A->>S: open()
    S->>G: open()
    G->>P: read()
    alt first start: no passphrase file and no database file
        P->>P: 32 random bytes, sealed with the Keystore key, saved
    else the file can't be decrypted, or it is gone while a database exists
        P-->>G: Unreadable
        G-->>S: Unreadable
        S-->>A: Unreadable
        A->>A: start screen = database error
        Note over A: "Start fresh" and a confirmation
        A->>S: startFresh()
        S->>G: startFresh(): delete database, passphrase file, key
        S->>S: open() again, as a first start
    end
    G->>G: try the file with SQLCipher and the passphrase
    G-->>S: Ready
    S->>D: count()
    opt the table is empty
        S->>D: insertAll(10 sample designs)
    end
    S-->>A: Ready
    A->>A: start screen = Choose a model or Feed
```

## Data and API

```kotlin
// :core:database, package dev.taiphuong.motif.core.database

@Entity(tableName = "designs")                 // indices: (feedId, position), bookmarkedAt, parentId
data class DesignEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val templateId: String,
    val componentType: String,
    val title: String,
    val tokensJson: String,
    val slotsJson: String,
    val tagsJson: String,
    val source: String,
    val parentId: Long?,
    val userPrompt: String?,
    val feedId: Long?,
    val position: Long?,
    val createdAt: Long,
    val seenAt: Long?,
    val bookmarkedAt: Long?,
    val hiddenAt: Long?,
    val thumbnailPath: String?,
)

@Entity(tableName = "collections")             // unique index on name, compared without case
data class CollectionEntity(val id: Long = 0, val name: String, val createdAt: Long)

@Entity(tableName = "collection_designs")      // key: both ids. Both are foreign keys that delete with their row
data class CollectionDesignEntity(val collectionId: Long, val designId: Long, val addedAt: Long)

@Dao
interface DesignDao {
    fun observeFeed(): Flow<List<DesignEntity>>          // in a feed, not hidden, by feedId and position
    fun observeDesign(id: Long): Flow<DesignEntity?>
    suspend fun count(): Int
    suspend fun insertAll(designs: List<DesignEntity>)
}

sealed interface DatabaseOpenResult {
    data object Ready : DatabaseOpenResult
    data object Unreadable : DatabaseOpenResult
}

class DatabaseGate {
    suspend fun open(): DatabaseOpenResult
    suspend fun startFresh()                             // deletes the database, the passphrase file and the key
}

internal interface PassphraseCipher {                    // KeystorePassphraseCipher, and a fake in tests
    fun seal(passphrase: ByteArray): SealedPassphrase
    fun unseal(sealed: SealedPassphrase): ByteArray
    fun deleteKey()
}

// :domain:design

sealed interface DesignStorageState {
    data object Ready : DesignStorageState
    data object Unreadable : DesignStorageState
}

interface DesignStorage {
    suspend fun open(): DesignStorageState
    suspend fun startFresh(): DesignStorageState
}

enum class DesignSource { SAMPLE, DAILY, PROMPT, REMIX, SHUFFLE, MIX, PICTURE }

// :app
internal enum class StartScreen { DATABASE_ERROR, CHOOSE_MODEL, FEED }
```

`Design` and `DesignRepository` of the domain do not change in this part. Part 2 adds what Save needs.

A row holds its tokens as one JSON object, such as `{"bg":"#0E2A33","radius":32,"font":"serif"}`, its slots as an object of texts and its tags as a list. The type of a token value comes from `sharedTokens`, as in `TemplateJson.kt`.

## Behavior

- **The key.** AES-256-GCM in the Android Keystore, alias `motif-database-key`. It is asked for with StrongBox first. When that throws `StrongBoxUnavailableException`, it is made without. No user authentication, no unlocked device.
- **The passphrase.** 32 bytes from `SecureRandom`. The file `database-passphrase` in `noBackupFilesDir` holds the IV and the sealed bytes, nothing else. The plain bytes are never written and never logged. `:core:database` has no log line at all.
- **How SQLCipher gets it.** As a raw key, so SQLCipher does not run its slow key derivation, which only helps a passphrase that a person typed. The bytes stay in memory while the app runs, because Room opens more than one connection.
- **When the result is Unreadable.** The passphrase file can't be decrypted. Or the file is gone while a database file exists. Or SQLCipher can't read the database file with the passphrase. The app's own code deletes nothing in any of these cases, and the database file and the passphrase file are kept. SQLite may copy its log into the database file and remove the log and its index (AC-5 as changed by decision 12).
- **A passphrase file without a database file** is Ready. Room makes a new database with it. This is the state after a "Start fresh" that was cut short.
- **"Start fresh"** deletes in this order: the database and its side files, the passphrase file, the key. It can be run again after a cut. Model files and DataStore files are not touched.
- **Only these failures are caught:** `GeneralSecurityException` and `IOException` around the passphrase, and `SQLiteException` around the try of the file. `CancellationException` is never caught.
- **The gate tries the file at every open,** also when there is no file yet. So a native library that does not load shows at the first start, as a crash, and not later.
- **A second call of `open()`** while the first one runs waits for it. A second tap on "Start fresh" does nothing while the first one runs.
- **Nothing reads the database before `open()` answered Ready.** Feed and Detail show only after the start screen is known. A later worker (Milestone 7) must call `open()` first.
- **The first content.** Each sample design gets `feedId` 1, its place in the list as `position`, the source `SAMPLE`, the type of its template, and the time of the insert. All ten go in with one call, in one transaction.
- **A row that can't be read,** for example with JSON that does not parse, is left out of the list. A token that the shared tokens don't know is dropped. Neither stops the app.
- **The splash screen** stays until the storage answered, as it stays today for the appearance and the model question.
- **Turning the device** on the error screen keeps the open confirmation. Back leaves the app.

## Steps

One Opus 5.6 builder for each pull request, in one worktree, one at a time. Each pull request has the branch below it as its base. Only 1a has `main`. Every pull request ends with `./gradlew check` passing and leaves the app working.

Rules for every builder and tester of this part:

- Read `.claude/rules/clean-code.md`, `conventions.md` and `preferences.md` first, and follow them. Reread the diff before the end.
- A pull request that grows past about 600 changed lines, without pictures and the schema file, is split. Stop and say where.
- One Gradle command at a time in the worktree. A rerun of unit tests uses `testDebugUnitTest --rerun`.
- Temporary files stay inside the worktree, never in the system temp folder. No large probe files.
- Every `adb` and `maestro` call names its device. Never an uninstall or a clear on `emulator-5554`. No use of the vivo, and no serial number in a tracked file.
- Commits and pull requests have no attribution lines. A pull request is opened only when the developer says so.

### Pull request 1a: `milestone-4/1a-database-module`

The module with its tables. Nothing uses it yet.

- [x] 1. The documents of this plan go in as the first commit: `requirements.md`, `design.md`, `parts.md`, `plan-part-1.md`.
      Files: `docs/features/milestone-4-library/*.md`
      Check: `git status` shows nothing else.
- [x] 2. The libraries and the module. Add Room 3 (`room3-runtime`, `room3-compiler`, the Gradle plugin `androidx.room3`), SQLCipher and `androidx.sqlite` to the catalog, each pinned exactly. Take the `androidx.sqlite` version that Room 3.0.3 resolves to, and not less than 2.7.0. Make `:core:database` with `motif.android.library`, `motif.hilt` and the Room plugin, with its schema folder.
      Files: `gradle/libs.versions.toml` (change), `build-logic/convention/build.gradle.kts` (change), `settings.gradle.kts` (change), `core/database/build.gradle.kts` (new)
      Check: `./gradlew :core:database:assembleDebug`, and `./gradlew :core:database:dependencies --configuration debugRuntimeClasspath` shows one version of `androidx.sqlite`.
- [x] 3. Show first that a DAO test runs on the computer: one entity, one DAO, one test with an in-memory database and `BundledSQLiteDriver`. One try and one retry. If it does not run, use Robolectric with `AndroidSQLiteDriver` and write the reason into the pull request.
      Files: `core/database/src/test/kotlin/dev/taiphuong/motif/core/database/DesignDaoTest.kt` (new)
      Check: `./gradlew :core:database:testDebugUnitTest --rerun`
- [x] 4. The three entities, `MotifDatabase` of version 1, `DesignDao` with its four functions, and the schema file (AC-9, half of AC-1). Tests T-1 and T-2.
      Files: `core/database/src/main/kotlin/dev/taiphuong/motif/core/database/DesignEntity.kt`, `CollectionEntity.kt`, `CollectionDesignEntity.kt`, `DesignDao.kt`, `MotifDatabase.kt` (all new), `core/database/schemas/**/1.json` (new, written by the build), `core/database/src/test/.../DesignDaoTest.kt`, `SchemaFileTest.kt` (new)
      Check: `./gradlew :core:database:testDebugUnitTest --rerun`, then `./gradlew spotlessApply` and `./gradlew check`.

### Pull request 1b: `milestone-4/1b-encrypted-open`

The passphrase, the key and the encrypted open. The app still does not open the database.

- [x] 5. `PassphraseCipher` with `KeystorePassphraseCipher`, `SealedPassphrase`, and `DatabasePassphrase`, which reads or makes the passphrase (AC-3). Test T-3 with a fake cipher.
      Files: `core/database/src/main/.../PassphraseCipher.kt`, `KeystorePassphraseCipher.kt`, `DatabasePassphrase.kt` (new), `core/database/src/test/.../DatabasePassphraseTest.kt`, `FakePassphraseCipher.kt` (new)
      Check: `./gradlew :core:database:testDebugUnitTest --rerun`
- [x] 6. `EncryptedDriver`, which loads the native library once and opens a file with the raw key. Read the SQLCipher API page for the form of a raw key before writing it. `DatabaseModule` gives `MotifDatabase` and `DesignDao` to Hilt. `DatabaseGate` with `open()` and `startFresh()` (AC-5, the data half). Test T-4 with a fake cipher and a fake try of the file.
      Files: `core/database/src/main/.../EncryptedDriver.kt`, `DatabaseModule.kt`, `DatabaseGate.kt`, `DatabaseOpenResult.kt` (new), `core/database/src/test/.../DatabaseGateTest.kt` (new)
      Check: `./gradlew :core:database:testDebugUnitTest --rerun`
- [x] 7. The keep rule of Room for R8. Read the rules that the SQLCipher AAR brings, and add none of our own unless the release run of step 16 fails.
      Files: `app/src/main/keepRules/rules.keep` (change)
      Check: `./gradlew assembleRelease`
### Pull request 1b-2: `milestone-4/1b-2-database-rules`

The architecture rules of the database. Split from 1b, which had grown past 600 changed lines.

- [x] 8. `DatabaseRulesTest` (AC-6, and the "never logged" of AC-3): only `core/database` names Room, SQLCipher and the Keystore. Only data modules name `core.database`. `core/database` names no log. One test plants a file and shows that the rule finds it. Test T-9.
      Files: `architecture-tests/src/test/kotlin/dev/taiphuong/motif/architecture/DatabaseRulesTest.kt` (new)
      Check: `./gradlew :architecture-tests:test --rerun`, then `./gradlew spotlessApply` and `./gradlew check`.

### Pull request 1c: `milestone-4/1c-database-at-start`

The app opens the encrypted file at its start and has the error screen. Feed still reads the designs from memory, and Room is not used yet.

- [x] 9. The start time before the database, for AC-41: the release build of `main` on `emulator-5556`, five cold starts with `adb shell am start -W`. Save the output.
      Files: `docs/features/milestone-4-library/evidence/part-1/start-time-before.txt` (new, not in git)
      Check: five `TotalTime` values are in the file.
- [x] 10. `DesignStorage` and `DesignStorageState` in the domain, `EncryptedDesignStorage` in the data module with its binding, and `FakeDesignStorage`. Test T-5.
      Files: `domain/design/src/main/.../DesignStorage.kt` (new), `data/design/src/main/.../EncryptedDesignStorage.kt` (new), `DesignDataModule.kt` (change), `data/design/build.gradle.kts` (change), `core/testing/src/main/.../FakeDesignStorage.kt` (new), `data/design/src/test/.../EncryptedDesignStorageTest.kt`, `FakeDesignDao.kt` (new)
      Check: `./gradlew :data:design:testDebugUnitTest --rerun`
- [x] 11. The start of the app (AC-5): `MainViewModel` asks the storage before the model question and has `onStartFresh()`. `StartScreen.DATABASE_ERROR`. `MotifApp` shows `DatabaseErrorScreen` for it, and starts its screens again after "Start fresh". The screen and its dialog follow `design.md`, with their texts in the strings of `:app`. `:app` gets the screenshot plugin. Tests T-6, T-7 and T-8.
      Files: `app/src/main/kotlin/dev/taiphuong/motif/MainViewModel.kt`, `StartScreen.kt`, `MotifApp.kt` (change), `DatabaseErrorScreen.kt` (new), `app/src/main/res/values/strings.xml` (change), `app/build.gradle.kts` (change), `app/src/test/.../MainViewModelTest.kt` (change), `DatabaseErrorScreenTest.kt`, `DatabaseErrorScreenScreenshotTest.kt` (new), `app/src/test/screenshots/*.png` (new)
      Check: `./gradlew :app:testDebugUnitTest --rerun`, `./gradlew recordRoborazziDebug`, look at each new picture once, then `./gradlew verifyRoborazziDebug` in its own call.
- [x] 12. The risky things that need no Room, once. On the release APK, with no device (T-12: AC-7, AC-10): `zipalign -c -P 16 -v 4`, the alignment of `libsqlcipher.so`, and the permissions of the merged manifest before and after. On `emulator-5556`, whose image has 16 KB pages, with the debug build (T-11: AC-7): the app starts and shows Feed, which it does only after SQLCipher opened the file. Guard before every call there: `adb -s emulator-5556 emu avd name` answers `Motif_No_Model`. The release build of step 9 is uninstalled first, which this emulator allows.
      Files: `docs/features/milestone-4-library/evidence/part-1/` (not in git)
      Check: the outputs and one screenshot are in the folder. If the library is not aligned or does not load: stop and report.
- [x] 13. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull request 1d: `milestone-4/1d-designs-from-database`

Feed and Detail read the designs from the database.

- [x] 14. `DesignSource` in the domain. The sample recipes move to `SampleDesigns.kt`. `DesignRows.kt` turns a row into a design and a recipe into a row. Test T-13: every sample recipe is the same after a way through a row.
      Files: `domain/design/src/main/.../DesignSource.kt` (new), `data/design/src/main/.../SampleDesigns.kt` (new), `DesignRows.kt` (new), `TemplateJson.kt` (change: share the reading of a token value), `data/design/src/test/.../DesignRowsTest.kt` (new), `SampleRecipesTest.kt` (new, from `InMemoryDesignRepositoryTest.kt`), `SamplePromptsTest.kt` (change)
      Check: `./gradlew :data:design:testDebugUnitTest --rerun`. `docs/sample-prompts.md` must not change.
- [x] 15. `RoomDesignRepository`, bound in place of `InMemoryDesignRepository`, which is deleted with its test. `EncryptedDesignStorage.open()` puts the sample designs in when the table is empty (AC-1). Tests T-14 and T-15.
      Files: `data/design/src/main/.../RoomDesignRepository.kt` (new), `EncryptedDesignStorage.kt`, `DesignDataModule.kt` (change), `InMemoryDesignRepository.kt` (delete), `data/design/src/test/.../RoomDesignRepositoryTest.kt` (new), `EncryptedDesignStorageTest.kt` (change), `InMemoryDesignRepositoryTest.kt` (delete)
      Check: `./gradlew :data:design:testDebugUnitTest --rerun`
- [x] 16. The devices, once. On `emulator-5554`, with the debug build of this branch installed over the old one, no uninstall and no clear (T-16: AC-1, AC-2): Feed shows the 10 designs, `smoke.yaml` passes, the first 16 bytes of the database file, `sqlite3` on a copy of the file, a restart of the app and the count of rows after it. On `emulator-5556`, behind the guard of step 12, with the debug build (T-17: AC-5): damage the passphrase file with `run-as`, start, see the error screen, see that no file was deleted, tap "Start fresh", confirm, see Feed with the 10 designs. Then the other way: keep the passphrase file, overwrite the start of the database file, start, and see the error screen again. Then the release build there, after an uninstall of the debug build (T-18: AC-8 early): it starts, Feed shows the 10 designs, and `smoke.yaml` passes.
      Files: `docs/features/milestone-4-library/evidence/part-1/` (not in git)
      Check: the outputs and the screenshots are in the folder. If the release build does not start, find the missing keep rule, add it, and run once more. The copy of the database file stays in the evidence folder and is deleted after the security test.
- [x] 17. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull request 1e: `milestone-4/1e-part-1-reports`

- [x] 18. The docs say what was built: the module map, the libraries, the tests and the known gaps in `docs/project-overview.md`; section 9 and "Still open" in `docs/motif.md` (the column `addedAt`, the source `SAMPLE`, the raw key); the reference feature in `.claude/rules/conventions.md`, which names `InMemoryDesignRepository.kt`; the status in `parts.md`.
      Files: `docs/project-overview.md`, `docs/motif.md`, `.claude/rules/conventions.md`, `docs/features/milestone-4-library/parts.md` (change)
- [x] 19. Every automatic check again from scratch on the last commit with code, with the outputs saved in `evidence/part-1/end-of-part/`: `./gradlew check --rerun-tasks` with its result files, `./gradlew verifyRoborazziDebug`, `./gradlew assembleRelease`, and the tests of the Python scripts. Then the start time after the database, as in step 9, and the nine flows once: `choose-model.yaml` on `emulator-5556`, the others on `emulator-5554`. Before `appearance.yaml` the picks there are set to the defaults by taps, and the developer's picks are put back after it.
- [x] 20. The security test of the part: `security-report-part-1.md`. It runs before the tester gives a verdict on AC-2, AC-3, AC-5 and AC-10.
- [x] 21. The test of the part: `test-report-part-1.md`, with a result for each criterion of this part and each test case.

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-1 | unit | Given rows in a feed, hidden rows and rows without a feed, when the feed is observed, then only the first kind comes back, by feed and position. Given an id, then its row comes back, and nothing for an unknown id. Given a new row, then the observer gets the new list | `core/database/.../DesignDaoTest.kt` |
| T-2 | AC-9 | unit | Given the schema file of version 1 in the repository, then it has the three tables, and `designs` has every column of section 9 of the brief | `core/database/.../SchemaFileTest.kt` |
| T-3 | AC-3 | unit | Given no file, when the passphrase is read, then it has 32 bytes and a file exists. Given a second read, then the same bytes come back. Given the file, then it does not hold the plain bytes. Given two stores, then their passphrases differ. Given a damaged file, then the result is Unreadable and the file is as before | `core/database/.../DatabasePassphraseTest.kt` |
| T-4 | AC-5 | unit | Given no passphrase file and a database file, then Unreadable, and both files are as before. Given a passphrase file and no database file, then Ready. Given a file that SQLCipher can't read, then Unreadable. Given `startFresh()`, then the database file, the passphrase file and the key are gone, a file next to them is still there, and the next open is Ready. Given `startFresh()` that is cut after the first delete, then the next open is Ready | `core/database/.../DatabaseGateTest.kt` |
| T-5 | AC-5 | unit | Given a gate that is Unreadable, when the storage opens, then it answers Unreadable and writes nothing. Given `startFresh()`, then the gate is asked to start fresh and the storage opens again | `data/design/.../EncryptedDesignStorageTest.kt` |
| T-6 | AC-5 | unit | Given an unreadable storage, then the start screen is the database error, and the model question is not asked. Given a ready storage, then the start screen is as before. Given no answer of the storage yet, then there is no start screen. Given `onStartFresh()`, then the storage starts fresh once and the start screen is "Choose a model" or Feed | `app/.../MainViewModelTest.kt` |
| T-7 | AC-5 | UI | Given the error screen, when "Start fresh" is tapped, then the dialog shows and nothing is called. Given Cancel, then nothing is called. Given the confirming button, then the callback runs once. The title is a heading, and both buttons have their name and role | `app/.../DatabaseErrorScreenTest.kt` |
| T-8 | AC-5 | UI | Given the error screen at 412 dp wide, then one picture in light and one in dark mode match their baselines | `app/.../DatabaseErrorScreenScreenshotTest.kt` |
| T-9 | AC-6, AC-3 | architecture | Given a file outside `core/database` that names Room, SQLCipher or the Keystore, then the rule fails. Given a file outside a data module that names `core.database`, then the rule fails. Given a log call in `core/database`, then the rule fails. Given a planted file, then the rule finds it | `architecture-tests/.../DatabaseRulesTest.kt` |
| T-10 | AC-3 | review | Given the code of the key and the passphrase, then it is as "Behavior" says: StrongBox first, no user authentication, the plain bytes never written | Security report |
| T-11 | AC-7 | device | Given the debug build on `emulator-5556`, whose image has 16 KB pages, then the app starts and shows Feed. So the library of SQLCipher loaded and opened the file | Evidence of step 12 |
| T-12 | AC-7, AC-10 | build | Given the release APK, then `zipalign` passes for 16 KB pages and `libsqlcipher.so` is aligned to at least 16 KB. Given the merged manifest, then it has the same permissions as before the part | Evidence of step 12 |
| T-13 | AC-1 | unit | Given each of the 10 sample recipes, when it is turned into a row and back, then it is equal. Given a row with JSON that does not parse, then it gives no design. Given a row with an unknown token, then the token is dropped | `data/design/.../DesignRowsTest.kt` |
| T-14 | AC-1 | unit | Given rows in the fake DAO, then the repository gives their designs in the same order, and nothing for an unknown id | `data/design/.../RoomDesignRepositoryTest.kt` |
| T-15 | AC-1 | unit | Given an empty table, when the storage opens, then the 10 sample designs are in it, in today's order, each with the type of its template, feed 1, its position and the source `SAMPLE`. Given a second open, then nothing is added | `data/design/.../EncryptedDesignStorageTest.kt` |
| T-16 | AC-1, AC-2 | device | Given the debug build on `emulator-5554`, then Feed shows the 10 designs and `smoke.yaml` passes. The first 16 bytes of the database file are not the header of SQLite, and `sqlite3` can't read a copy. After a restart the table still has 10 rows | Evidence of step 16 |
| T-17 | AC-5 | device | Given the debug build on `emulator-5556` with a damaged passphrase file, then the error screen shows and every file is still there. Given "Start fresh" and the confirmation, then Feed shows the 10 designs from a new database, and the settings files are as before. Given a good passphrase file and a database file with a damaged start, then the error screen shows too | Evidence of step 16 |
| T-18 | AC-8 early | device | Given the release build on `emulator-5556`, then it starts, Feed shows the 10 designs and `smoke.yaml` passes | Evidence of step 16 |
| T-19 | AC-10 | security | Given the release build, when a backup is tried as in part 8 of Milestone 3, then it holds neither the database nor the passphrase file | Security report |
| T-20 | AC-2, AC-3 | security | Given a debug build and `adb`, then the report says what can be read: the encrypted database file, the sealed passphrase file, and whether the passphrase can be got. Given the logs of a start, then they hold no passphrase | Security report |
| T-21 | The project | all | Given the last commit with code, then `./gradlew check --rerun-tasks`, the picture comparison, the release build, the Python tests and the nine flows pass | Evidence of step 19 |

No frame times in this part: nothing new draws during a drag or a scroll. The start time is measured, because the database is opened before the first screen.

## Points of earlier reports

| Point | Where | What this plan does |
|---|---|---|
| "A waiting Delete of a model also runs after the user picked that model again. Decide it again with Milestone 4" | `security-report.md` of Milestone 3, note 3 | Nothing. The reason was "from Milestone 4 on it can be a whole reply", but no screen of Milestone 4 asks the model. It moves to Milestone 6, with Create. The developer can overrule this |
| The fake signing key opens the private folder of a release build | `security-report-part-8.md` of Milestone 3, problem 1 | The same holds for the database: with the fake key, a debuggable build goes over the release build and runs as the app. The security test of this part says so. The fix stays "a real key before the first real release" |
| The rule for the external files folder does not see every way | `security-report-part-8.md`, note 2 | The database is in `databases/` and the passphrase in `no_backup/`. The security test looks for any other place |
| Backup | `security-report-part-8.md`, checks | T-19 tries both kinds of backup again, now with a database |

## Decisions to check

1. **Two things are in the schema that section 9 of the brief does not name:** `addedAt` in `collection_designs`, for "the last added first" of AC-20, and a unique index on the name of a collection, without regard to case, for AC-18. They are in version 1 so that part 4 needs no schema change.
2. **Version 1 has all columns of `designs` but only three of the five tables.** `tag_weights` and `guess_attempts` come with their milestones, each as a tested schema change.
3. **The sample designs get the source `SAMPLE`,** a seventh value next to the six of the brief.
4. **The passphrase goes to SQLCipher as a raw key.** The brief says "give it to SQLCipher". A raw key skips a key derivation that costs start time and adds nothing to 32 random bytes.
5. **The error screen is in `:app`,** not in a feature module, because it is a start screen with no navigation. `:app` gets the screenshot plugin for it.
6. **The sample designs go in when the table is empty,** not by a flag "done once". Milestone 5 replaces this by the fill with shuffled designs.
7. **A row that can't be read is left out,** and the app goes on.
8. **The plan documents are the first commit of pull request 1a,** as in Milestone 3.
9. **The note about a waiting Delete of a model moves to Milestone 6** (table above).
10. **No use of the vivo in this part.** The key with StrongBox and the start time on a real phone are for part 6.

## Needs approval

- **New libraries:** `androidx.room3:room3-runtime`, `room3-compiler` and the Gradle plugin `androidx.room3`, all 3.0.3. `net.zetetic:sqlcipher-android` 4.22.0. `androidx.sqlite:sqlite`, and `sqlite-bundled` for tests, in the version that Room 3.0.3 brings.
- **A new module:** `:core:database`.
- **Build changes:** the Room plugin in `build-logic`, the screenshot plugin on `:app`, one more keep rule.
- **A schema, version 1.** From the first merge on, every change of a table needs a schema change with a test.
- **On `emulator-5556`:** an uninstall each time the build changes between debug and release, and a damaged passphrase file. On `emulator-5554`: only an install over the old build.
- **Git:** five branches and five stacked pull requests, without the attribution lines, as in Milestone 3.

## Risks

| Risk | What we do |
|---|---|
| SQLCipher's library is not aligned for 16 KB pages | Step 12 checks it on the release APK and on an emulator. Both emulators here have an image with 16 KB pages. If it fails: stop and report, with the version of SQLCipher that fixes it, if there is one |
| R8 removes something that Room or SQLCipher finds by name | Step 16 runs the release build in the first pull request in which Room reads real rows. A missing rule is added and the run repeated once |
| `BundledSQLiteDriver` does not run in the unit test of an Android module | Step 3 tries it first. Fallback: Robolectric with `AndroidSQLiteDriver` |
| Room 3.0.3 and SQLCipher 4.22.0 want different versions of `androidx.sqlite` | Step 2 reads the resolved version. If they don't fit: stop and report |
| The driver does not take a raw key | Step 6 reads the API page first. Fallback: the 32 bytes as a normal passphrase, and the start time of step 19 says what it costs |
| Room keeps a broken state after "Start fresh" | The gate tries the file before Room touches it, so Room never saw the old file. T-17 shows it on the emulator |
| The Keystore can't run in a unit test | The logic is tested with a fake cipher. The real cipher is small, read by the security tester (T-10) and run on the emulators (T-16, T-17) |
| The emulator has no StrongBox | Only the path without it runs here. The vivo shows the other one in part 6 |
| A debuggable build can use the key of the app | Decided in Milestone 3: a debuggable build gives its data to whoever has `adb`. The security report says what that means for the database |
| The start gets slower | Steps 9 and 19 measure it on the emulator. Part 6 measures it on the vivo |
| A copy of the database file in the evidence folder | The folder is not in git. The copy holds only sample designs, and it is deleted after the security test |

## Changes to the plan

- **Step 3:** the DAO tests use `androidx.sqlite:sqlite-bundled-jvm`, not `sqlite-bundled`. In an Android module `sqlite-bundled` resolves to the Android library, and its native library does not load on the computer (`UnsatisfiedLinkError`). The driver is still `BundledSQLiteDriver`.
- **Step 6:** the try of the file is in its own file, `DatabaseFileCheck.kt`, with the interface and its SQLCipher version. The unit test replaces it.
- **Step 7:** Room 3.0.3 already brings the same keep rule in its library, so our line in `rules.keep` repeats it. SQLCipher brings its own rules too.
- **Step 6, T-4:** a "Start fresh" that is cut after the first delete is Ready at the next open only when the passphrase file can be decrypted. With a damaged passphrase file the error screen shows again, and "Start fresh" can be run again.
- **Step 5:** a `ProviderException` of the Keystore, while the passphrase is read or made, also gives Unreadable, so the user sees the error screen and not a crash (decided by the planner on 26 December 2026, to be shown to the developer).
- **Step 5:** a key that can't be deleted (`KeyStoreException`) does not stop "Start fresh". Both files are gone by then, and the next first start makes a new key under the same alias (decided by the planner on 26 December 2026, to be shown to the developer).
- **Step 6:** only the gate makes a passphrase. The driver of Room only reads it, so a read of the database before `open()` fails with an `IllegalStateException`.
- **Step 6:** the try of the file catches `androidx.sqlite.SQLiteException`, the name of `android.database.SQLException` on Android and the parent of `android.database.sqlite.SQLiteException`, because a statement of SQLCipher's driver can throw it.
- **Step 6:** the gate makes the folder of the database before the try, because SQLCipher does not.
- **Step 8:** it is its own pull request, 1b-2, on top of 1b. With the fixes of the review 1b had 677 changed lines, more than the 600 of the builders' rules.
- **Step 16, T-17:** one more case on the emulator: a database file with a damaged start. No other test runs the real catch of SQLCipher's exception.
- **Step 10:** `DatabaseGate` is now a public interface, and its class is the internal `EncryptedDatabaseGate`. So the test of the storage uses a fake gate, and `:core:database` shows nothing more than before.
- **Steps 9, 12 and 16:** the planner runs the device steps, not the builder, because a phone is attached next to the emulators.
- **Step 9:** six cold starts were measured, not five, after one "Not now" on "Choose a model", so that the first screen is Feed: 642, 806, 737, 785, 809 and 830 ms.
- **Step 16, T-17:** the two cases ran twice, because the file listings of the first run failed on an option that the emulator's `ls` does not know. Both runs showed the same screens.
- **Step 16, T-17, a finding for the developer:** with a good passphrase file and a damaged database, the app's own code deletes nothing, but SQLite removes its write-ahead log and its index file (`motif.db-wal`, `motif.db-shm`) when it closes the file it could not read. The main file `motif.db` stays as it is. In the test the log had been made unreadable too, so SQLite could not copy its pages into the main file first. AC-5 says "the app deletes nothing". Open: accept this and say so in AC-5, or make the try of the file read-only.
- **Step 19:** the start time after the database was measured in step 16, in the same emulator session as the time before: 871, 607, 685, 741, 683 and 704 ms (median 695), against 642, 806, 737, 785, 809 and 830 ms before (median 796). It is measured again only if code changes after `9654e42`.
- **Step 19, the runs:** they were made on `9a1151d`, the commit of step 18, which changed only docs after the last commit with code (`9654e42`). `./gradlew check --rerun-tasks`: 941 tests, 0 failures. The picture comparison, the Python tests (36) and the nine flows passed, each once. The first `./gradlew assembleRelease` found R8 and the packaging up to date, so the planner ran `./gradlew :app:assembleRelease --rerun-tasks` after the flows: it passed, and the APK has the same size as the one of 1d (76,722,015 bytes).
- **Step 19, the flows, changed by the planner:** `ai-models.yaml` and `appearance.yaml` ran on `emulator-5556` with the release build, together with `choose-model.yaml`, and not on `emulator-5554`. The app there was newly installed, so it had the default picks, and the developer's picks on `emulator-5554` were not touched. The other six flows ran on `emulator-5554` with the debug build, and the model file there is unchanged (2,481,831,936 bytes).
- **Step 20:** the security report says "Ready", with no problem that must or should be fixed, and four notes. Its first draft held one problem that the planner sent back: it said that SQLCipher's default error handler can delete the database. The bytecode of SQLCipher 4.22.0 shows the opposite for a build with a codec, and the tester checked this and withdrew the problem. The first draft also had only one of the two kinds of backup of Milestone 3, part 8. The second one was added.
- **Step 21, first round:** the test report says "Not ready", because of one clause of AC-5. The criterion says "the app deletes nothing" when the database can't be opened. In case 2 of T-17 the files `motif.db-wal` (70,072 bytes) and `motif.db-shm` (32,768 bytes) were gone after the error screen showed. Every other criterion of the part and every test case passes. Step 21 stays open until the developer has decided about AC-5.
- **A fix that was looked at and not built:** a read-only try of the database file, so that SQLite removes nothing. The builder read the source of SQLite and SQLCipher 4.22.0 and stopped, and the planner agrees:
  - A read-only connection can't roll back a rollback journal that a killed app left (`SQLITE_READONLY_ROLLBACK`). A good database would then show the error screen at every start, and "Start fresh" would delete good designs. Today's read-write try rolls the journal back.
  - Such a journal can exist although Room uses a write-ahead log: `SQLCipherDriver.open` sets the journal mode to `delete` on each connection it opens, and Room sets it to `WAL` again. Each change writes the first page with a rollback journal. So each start leaves the write-ahead log and enters it again. Read from the source, not measured.
  - A read-only try still leaves two cases where a file goes: a damaged database that also has such a journal (the second, read-write try would be needed there), and a database file of 0 bytes with a log.
- **A third case of T-17, run by the planner on 26 December 2026 with the build of `9654e42` (`evidence/part-1/t17-case3-good-log-5556.txt`):** the first 1,024 bytes of `motif.db` zeroed and the log left good. The first start showed the error screen. As SQLite closed the file, it copied the log into the main file (`motif.db` grew from 4,096 to 49,152 bytes) and removed the log and its index. The next start showed Feed with the 10 designs. So today's read-write try lost nothing there and repaired the file, and a read-only try would have left the error screen at every start. It also shows that the error screen can come up for a database that a second start can read, while its text says the designs "can't be brought back".
- **For the developer, AC-5:** no change of the code makes "the app deletes nothing" true in every case. The planner's proposal: keep the read-write try and say in AC-5 what holds: the app's own code deletes nothing, and the database file and the passphrase file stay until "Start fresh" is confirmed. SQLite may copy its log into the database file and remove the log and its index.
- **Decisions of the planner during the build that this list did not name yet:** the title of the error screen uses `headlineMediumEmphasized` and its texts are centered (`design.md` left both open). A row with a known token of the wrong type gives no design, and the other rows still show. An error of `count()` or `insertAll()` after the database answered "Ready" is not caught.
- **Two more points of the test report for the developer:** a Keystore error that may pass leads to the same error screen, which has no "Try again". And the try reads only the start of the file, so damage further inside is not seen at the start: a query of Room then fails later, and nothing catches it.
- **AC-5, decided by the developer on 26 December 2026 ("Reword AC-5"):** the code stays as it is, and AC-5 now says what the app keeps (decision 12 of `requirements.md`). The offer to add a "Try again" button to the error screen with it was not taken. The test report gets a second round against the new words.
- **Step 21, second round:** the test report says "Ready". AC-5 passes as changed by decision 12. AC-8 and AC-41 stay open on purpose: later parts complete them. Two risks stay for the developer to decide before part 2: the error screen can show for a database that the next start can read, and damage further inside the database is not seen at the start.

