# Milestone 4, part 1: security report (the encrypted database)

26 December 2026, commit `c719b45` on `milestone-4/1e-part-1-reports`, compared with `main`.
Devices: `emulator-5554` (`Pixel_10_Pro_XL`, debug build of this part, read-only probes), `emulator-5556` (`Motif_No_Model`, release build, backup probes). The vivo was not used.

Security tester: Claude (Opus), did not build the feature. Everything below was checked by this test, not taken from the builder or the planner.

**Second round (26 December 2026).** Note 2 and question 2 are rewritten. The first round offered a **read-only** try of the database file; I checked the SQLite and SQLCipher source and a third T-17 case and found the read-only idea **wrong** — a read-only try would lose recoverable data that today's read-write try saves. The recommendation is withdrawn and the data-loss concern is moved to where it really is: the error screen can show for a database the next start would read. The withdrawn "null error handler" finding and its section are unchanged. Verdict unchanged: Ready.

## Verdict

**Ready.** 0 must-fix, 0 should-fix, 4 notes. One note (note 2) is a data-loss risk in the error-screen wording, for the developer to weigh; it is not a security hole and the content at risk today is regenerable samples.

The encryption works. A copy of the database file can't be read by `sqlite3` on the computer, its first bytes are not the SQLite header, and no sample text is in it in the clear. The passphrase is 32 random bytes, sealed with an AES-256-GCM Keystore key, kept only in `no_backup`, and never written in the clear or logged. No new permission, no new open door, no cleartext network. Both kinds of backup are refused or empty.

An earlier draft of this report raised a "should fix" about the file check handing SQLCipher a null error handler. I checked the bytecode and the tagged source and **withdrew it**: in this build SQLCipher's default handler deletes nothing, and a no-op handler would change nothing. See "Checked and found not a problem" below so the next reader does not raise it again.

The Milestone-3 condition still holds and is not fixed here: the "release" protections (adb refused, backup refused, passphrase private) hold **only while the signing key is private**. Today's release is signed with the public fake key in `app/keystore/`, so a debuggable re-sign can run as the app and read everything (note 1).

| # | Finding | Severity | State | Blocks merge? |
|---|---|---|---|---|
| 1 | Passphrase and encrypted content are obtainable with a debug build, or with a fake-key re-sign over the release build | Note | Carried from Milestone 3 part 8, problem 1 | No |
| 2 | The error screen can show for a database the next start would read, and its text ("can't be brought back", only "Start fresh") could lead a user to delete recoverable designs | Note (data-loss risk) | New | No |
| 3 | The plain passphrase stays in memory for the app's whole life and is never zeroed | Note | New, accepted by the plan | No |
| 4 | SQLCipher writes `Database keying operation returned:0` to Logcat on every open | Note | New, harmless | No |

## What needs protecting

- **The user's saved designs** (and, from later parts, collections, prompts, pictures). In this part the only content is the 10 sample designs, which are regenerable, so the data at risk today is low. The machinery it rides on is what matters for later parts.
- **The database passphrase** (32 bytes) and **the Keystore key** that seals it.
- **In:** nothing from outside yet — the rows are app-generated samples; no deep link, intent extra or network reaches the database.
- **Kept:** `databases/motif.db` (SQLCipher-encrypted), its `-wal`/`-shm`/`-lck` side files, and `no_backup/database-passphrase` (12-byte IV + GCM-sealed 32 bytes). The Keystore key under alias `motif-database-key`.
- **Out:** nothing. No backup, no network, no export, no new exported component.

## Problems

**None found** that this part added or made worse. The findings below are notes. The one thing that looked like a problem is explained under "Checked and found not a problem".

## Checked and found not a problem: the SQLCipher error handler does not delete the database

`EncryptedDriver.kt:15` builds `SQLCipherDriver(rawKey(key), null, null)` — a null `DatabaseErrorHandler`. SQLCipher then uses its own `DefaultDatabaseErrorHandler`. The worry was that its `onCorruption()` deletes the database file on a failed open, before the user confirms "Start fresh". I disassembled the 4.22.0 AAR (`net/zetetic/database/*.class`) and read the tagged source. Three independent facts show it deletes nothing here:

1. **`onCorruption` returns before deleting when a codec is present.** In `DefaultDatabaseErrorHandler.onCorruption`:
   ```
   27: invokestatic SQLiteDatabase.hasCodec:()Z
   30: ifeq  34      // only if hasCodec()==false does it fall through to the delete path
   33: return        // hasCodec()==true -> return, no delete
   41: ... deleteDatabaseFile
   ```
   So it is `if (hasCodec()) return;` — the delete is for the **non**-encrypted case.
2. **This build has a codec, so `hasCodec()` is true.** `SQLiteConnection.hasCodec()` is native `nativeHasCodec`, which in the `v4.22.0` source (`.../jni/sqlcipher/android_database_SQLiteConnection.cpp`) is `#ifdef SQLITE_HAS_CODEC return true; #else return false; #endif`, and `.../jni/sqlcipher/Android.mk` sets `-DSQLITE_HAS_CODEC` (and `-DSQLCIPHER_CRYPTO_LIBTOMCRYPT`) in the default build. The shipped `libsqlcipher.so` carries LibTomCrypt paths, confirming that default branch. So `onCorruption` always takes the early `return`.
3. **`onCorruption` is not even called for our failure.** In `SQLiteDatabase.open()` the exception table calls `onCorruption` only for `android.database.sqlite.SQLiteDatabaseCorruptException`:
   ```
   Exception table:
     from to target type
      0    4    7   Class android/database/sqlite/SQLiteDatabaseCorruptException   // -> onCorruption
      0   17   20   Class android/database/sqlite/SQLiteException                   // -> log + close + rethrow
   ```
   A wrong key or a damaged first page throws `SQLiteNotADatabaseException`, which `extends android.database.sqlite.SQLiteException` (confirmed by `javap -p`), **not** the corrupt exception, so it hits target 20: log, close, rethrow — no delete.

This matches the behaviour the planner observed (`t17` case 2): after a damaged-database open the main file `motif.db` was unchanged (same sha256). Passing a no-op handler instead of null would change nothing. The worry is withdrawn.

## Notes

### Note 1 (carried from Milestone 3 part 8, problem 1): debug build or fake-key re-sign reads everything

- **Release build, private key, no root — protected.** On `emulator-5556` (release build) `adb` runs as `uid=2000(shell)`: a direct `cat` of `no_backup/database-passphrase` was **denied** (`t20-runas-5554.txt`), `run-as` refuses a non-debuggable package, and backup is refused/empty (T-19 below). The passphrase file and the database are reachable only by the app's own uid.
- **Debug build — not protected.** On `emulator-5554` (debug build) `run-as dev.taiphuong.motif` read the sealed passphrase file (60 bytes) and the encrypted database header freely (`t20-runas-5554.txt`). To turn the sealed bytes into the **plain** passphrase, the Keystore key is needed. That key is non-exportable (an `AndroidKeyStore` AES key returns `null` from `getEncoded()`), but it needs **no user authentication and no unlocked device** (by design, AC-3), so any code running **as the app** can use it to unseal the passphrase and then decrypt the whole database. A debuggable build lets an attacker with `adb` run such code in the app process.
- **The fake key extends this to the "release" build.** Milestone 3 part 8 (problem 1, `security-report-part-8.md`) demonstrated that a debuggable build signed with the public fake key in `app/keystore/fake-release.jks` can be installed over the release build and run as the app. The same path gives that code the Keystore key and therefore the passphrase and all content. I confirmed both APKs here are signed with the same fake certificate (`apksigner verify --print-certs`: the release APK and a fake-key-signed APK share the same SHA-256 certificate digest). This holds **only while the signing key is private**; the first real release must use a key that is not in the repository.
- **What I could not execute:** I did not run in-process code that unseals the passphrase and decrypts the database. Building and signing such a probe was stopped by a safety classifier, and it is not needed — the mechanism is clear from the code (a no-user-auth key, usable by app-uid code) and from Milestone 3 part 8, which already proved the fake-key re-sign gives app-uid code execution.

### Note 2 (new, data-loss risk): the error screen can show for a database the next start would read

The app's own code deletes nothing before "Start fresh": `EncryptedDatabaseGate.kt:33-37` deletes only inside `startFresh()`, confirmed by reading it. The file check (`CipherFileCheck.canRead`) opens the file **read-write** (SQLCipher's driver uses flags `0x10000000` = `OPEN_READWRITE | OPEN_CREATE`; there is no read-only path in `:core:database`), and that read-write open sometimes removes the side files `motif.db-wal`/`-shm`. The first round of this report floated opening the file check **read-only** to make "deletes nothing" literal. I checked the source and a new test case and that idea is **wrong**: a read-write try is the data-preserving choice, and read-only would cause loss.

**Does today's read-write try lose data that could still be read? No — in all three T-17 cases:**
- **Case 1 (damaged passphrase):** SQLCipher is never called; every file is untouched (sha256 identical before and after). The database was never openable (no key). Nothing readable is lost by the code.
- **Case 3 (damaged first page, good log — `t17-case3-good-log-5556.txt`):** the first open fails to decrypt the main file's page 1 and shows the error screen, but on close SQLite checkpoints the good write-ahead log into the main file, which repairs it: `motif.db` grew from 4,096 to 49,152 bytes and the **next start showed all 10 designs**. The read-write try **recovered** the data. A read-only try could not have written the main file, so it would have left page 1 broken and shown the error screen at every start — and then "Start fresh" would delete designs that were recoverable.
- **Case 2 (damaged first page + damaged log header):** both the main file's page 1 and the log's own header were zeroed, so SQLite read the log as empty, could not replay it, and removed it. The raw bytes of ~10 designs were in that log, but with its header corrupt **SQLite cannot restore them**, so they are not app-readable; removing an unreadable log loses nothing the app could have brought back. (The first-round test report counts those raw bytes as data; the difference is whether a corrupted-header log is "readable". By the app it is not.) This is a doubly-damaged synthetic case.

**Why read-only would be worse, from the source** (builder's reading, checked by me in `build/builder-tmp/sqlsrc/`):
- `pager.c:5509` — when a hot rollback journal exists, `if (pPager->readOnly) { rc = SQLITE_READONLY_ROLLBACK; goto failed; }`. A read-only connection cannot roll a hot journal back; a read-write one takes the exclusive lock and recovers. SQLCipher surfaces this as `SQLiteReadOnlyDatabaseException`, which the check would read as "can't read" → the error screen for a recoverable database.
- Such a rollback journal can exist even though the steady state is WAL: in the 4.22.0 `SQLiteConnection.setWalModeFromConfiguration`, when no WAL flag is passed (SQLCipher's driver passes flags `0x10000000`, no `0x20000000`), it calls `setJournalMode(getDefaultJournalMode())` = `delete`, while Room then re-enables `WAL`; each switch rewrites page 1 under a rollback journal.

**So the real risk is not the files — it is the message.** In case 3 the file was already repaired while the error screen was up; a plain relaunch shows Feed. But the screen says the designs "can't be brought back" and offers only "Start fresh" (no "Try again"). A user who believes it and taps "Start fresh" deletes designs that a relaunch would have opened. The first-round **test report** raises the same for a transient Keystore `ProviderException` that the next start may pass (`test-report-part-1.md`, its question 2). Severity: a data-loss risk, worth fixing, but a product/UX decision, not a security hole, and the content at risk today is the regenerable samples — so it does not block merge. **Keep the read-write try** (do not switch to read-only). Possible fix: add a "Try again" that re-runs `open()` before the destructive "Start fresh", and soften the wording so it does not promise the data is unrecoverable.

### Note 3 (new, accepted by the plan): the passphrase stays in memory, never zeroed

`DatabasePassphrase` holds `keptPassphrase: ByteArray?` for the app's whole life (`DatabasePassphrase.kt:23`); `create()` and `unsealFile()` never zero their buffers, and there is no `fill(0)` anywhere. The plan states this openly. It matters only to an attacker who can already read the app's process memory, who by then can also use the Keystore key directly. Zeroing is impractical with a raw key that every Room connection needs. Note only; recommend accept.

### Note 4 (new, harmless): SQLCipher logs a keying status

On every open SQLCipher's Java writes `I SQLiteConnection: Database keying operation returned:0` to Logcat (three times per start in `t20-start-logcat-5554.txt`). I read the bytecode: the `%s` is the integer result code (`nativeKey` return, `0` = ok), **not** the key or passphrase. On a failed open it also writes `SQLiteLog: file is not a database` and a stack trace (planner's `t17`). I searched a fresh-start log and the planner's error-screen / Start-fresh log for `passphrase`, `motif-database-key`, sample titles and `tokensJson`: **0 real hits** (the matches in `t17` are the filename `database-passphrase` in `ls` output and its ciphertext sha256 prefix, not the secret). The app's own `:core:database` has no log line at all, enforced by `DatabaseRulesTest`. Out of the app's control (it is the library). Note only.

## T-10, T-19, T-20 — one line each

- **T-10 (AC-3, code review of the key and passphrase): PASS.** 32 bytes from `SecureRandom` (`DatabasePassphrase.kt:72`); stored only as IV + GCM-sealed bytes in `noBackupFilesDir`, written with an atomic move, never in the clear, never logged; AES-256-GCM Keystore key under fixed alias `motif-database-key`, StrongBox first then fallback, no user-auth and no unlocked-device requirement (`KeystorePassphraseCipher.kt:14,15,38-39,49-53`). Plain bytes live for the app's lifetime and are not zeroed (note 3) — acceptable here.
- **T-19 (AC-10, backup): PASS.** Both kinds tried on the release build, as in part 8. (1) `bmgr backupnow dev.taiphuong.motif` with the backup manager switched on for the try → **"Backup is not allowed"**. (2) `adb backup`, confirmed on the emulator screen → a **47-byte** archive whose payload decompresses to **1024 zero bytes** (an empty tar), with no app file, no `motif.db`, no side file and no `database-passphrase` (`t19-backup-5556.txt`). `allowBackup="false"` and `data_extraction_rules.xml` excludes every domain. Backup manager left disabled, as found.
- **T-20 (AC-2, AC-3, what adb can read): PASS with note 1.** Release build: `adb`/`run-as` denied. Debug build: `run-as` reads the sealed passphrase file and the encrypted database, and app-uid code (debug, or fake-key re-sign) can decrypt both — holds only while the signing key is private. Start, error-screen and Start-fresh logs hold no passphrase, key or design content; SQLCipher's `Database keying operation returned:0` is a status code, not the key. AC-2 confirmed directly: `sqlite3` on a copy → `file is not a database (26)`, header `8381 deb0 …` (not `SQLite format 3\0`), 0 plaintext sample titles.

## Checks

| Check | Result | How it was checked |
|---|---|---|
| AC-2: file unreadable off-device | PASS | `sqlite3` on a copy of the real db: `file is not a database (26)`; first 16 bytes `8381 deb0 40cc 526d …`; `strings` found 0 sample titles |
| AC-3: key and passphrase | PASS | Code review T-10 |
| AC-5: deletes nothing before confirm | PASS | App's own code deletes only in `startFresh()`; SQLCipher's default handler deletes nothing (codec build). The read-write try can recover an unclean database (case 3 repaired the main file); SQLite removes only its own `-wal`/`-shm`, after folding their readable contents into the main file. The open data-loss risk is the error-screen wording, not the files (note 2) |
| AC-10: no new permission, backup off | PASS | Merged release manifest: same 7 uses-permissions as `main` (+ the dynamic-receiver one); `allowBackup=false`; both backups refused/empty |
| Secrets | PASS | Added lines and test fixtures: no password, key, token, email, home path or serial. The schema file is only table DDL. The fake keystore is note 1 |
| Logs / analytics | PASS | Start and error logs carry no secret or design content; `:core:database` has no log line |
| Stored data | PASS, with note 1 | Encrypted db; passphrase in `no_backup`, mode `-rw-------`, app-uid only |
| Network / cleartext | Doesn't apply | No network code added; diff has no `http://`, TrustManager, HostnameVerifier or HTTP client |
| Open doors (exported) | PASS | Only `MainActivity` exported (launcher, unchanged); Room's `MultiInstanceInvalidationService` is `exported=false`; no new component |
| Input to SQL | PASS | All DAO queries use bound params (`:id`); no string concatenation; row JSON parsed by kotlinx.serialization, parse failure → row dropped (`DesignRows.kt`) |
| Permissions | PASS | Same set as `main` (`t12-release-apk.txt`) |
| Libraries | PASS | Room 3.0.3, androidx.sqlite 2.7.1, SQLCipher-android 4.22.0: see below |
| Release build | PASS | Not debuggable (`flags=0x0`, pkgFlags `HAS_CODE ALLOW_CLEAR_USER_DATA`); no test server or debug screen |
| Architecture rule | PASS | Read `DatabaseRulesTest`: pins Room/SQLCipher/Keystore and the "no log" rule to `:core:database`, and `core.database` use to data modules; self-checks that a planted file is caught |
| 16 KB alignment (AC-7) | PASS | `t12`: `libsqlcipher.so` LOAD `p_align 0x4000` on all four ABIs; app opens the db on the 16 KB emulator |
| WebView, login, biometrics, sensitive screens, ads | Doesn't apply | Part 1 has none |

### Libraries

- **SQLCipher for Android 4.22.0** (15 Dec 2026): newest stable; its GitHub Security Advisories page has **none published**. Its bundled SQLite is **3.55.0** (read from the `.so`, dated `2026-12-07`), newer than 3.54.0, which fixed the last batch of SQLite CVEs (sqlite.org lists 3.54.0 as the fix for CVE-2026-119371…119591 and nothing open above it). Crypto provider LibTomCrypt (community). The AAR adds `libsqlcipher.so` per ABI and a standard bundled proguard rule (`-keep … net.zetetic.database.** { *; }`, no new reflection surface for other apps); its manifest adds only `minSdkVersion 23`, no permission or component.
- **Room 3.0.3** and **androidx.sqlite 2.7.1**: OSV `query` returned `{}` (no known vulnerabilities) for both. Room's merged manifest adds two `MultiInstanceInvalidationService` entries, both `exported="false"`. One keep rule added by the app (`-keep class * extends androidx.room3.RoomDatabase { <init>(); }`) — benign, and Room's own library already ships it.

## Not checked

- **In-process decryption of the real database** via the Keystore (note 1): not executed — the probe build was stopped by a safety classifier and is not needed; the path is clear from code review and Milestone 3 part 8.
- **StrongBox path:** the emulators have no StrongBox, so only the fallback ran. The StrongBox key is for part 6 on the vivo.
- **A real phone and a build signed with a private key:** none exists; device probes were emulator-only.
- **A phone with root or an unlocked bootloader:** there the app's data is open to whoever has root, as always.
- **Later parts' content** (real user prompts, pictures, collections): this part stores only sample designs.
- This finds common mistakes; it is not a penetration test.

## State left on devices

- `emulator-5556`: release build still installed, `avd Motif_No_Model`, reaches **Feed** (verified after the backup probes; `Tidal Glass` visible). Backup manager left **disabled**, as found.
- `emulator-5554`: debug build untouched except a read-only `run-as` and one app restart; the real model file and the app's data were not changed.

## Files written (all under the git-ignored evidence folder)

- `docs/features/milestone-4-library/evidence/part-1/security/t20-runas-5554.txt` — what `run-as` / `adb` can read on the debug build
- `docs/features/milestone-4-library/evidence/part-1/security/t20-start-logcat-5554.txt` — fresh-start log
- `docs/features/milestone-4-library/evidence/part-1/security/t19-backup-5556.txt` — both backup attempts
- `docs/features/milestone-4-library/evidence/part-1/security/osv.txt` — library vulnerability queries
- This report: `docs/features/milestone-4-library/security-report-part-1.md` (not committed by this test)

## Questions for the developer

1. **Note 1 / fake key:** confirmed again — one sentence in the docs and a private key before the first real release, as decided in Milestone 3? Or bring the private key forward now?
2. **Note 2 (error-screen wording):** the file handling is fine and should stay read-write (read-only would lose recoverable data). The open question is the screen: it can appear for a database the next start would read (a repaired file, or a transient Keystore error), yet it says the designs "can't be brought back" and offers only "Start fresh". Add a "Try again" that re-runs `open()` before the destructive action, and soften the text? (Same as the test report's question 2.)
3. **Note 3 (passphrase in memory):** accept that the plain passphrase is not zeroed, given the raw-key design? (I recommend accept.)
