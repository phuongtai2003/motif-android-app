# Milestone 6, part 2: a Feed that grows, security report

- 29 December 2026. Code: `2546e7d9` on `milestone-6/2o-reports`, compared with `33636846`. Step 29 of the plan
- Security tester: Claude, did not plan or build the change
- Devices: the emulator `Motif_No_Model`, Android 17 (API 37), with the debug build and then with the release build. No phone was used
- Evidence: `docs/features/milestone-6-onboarding-feed/evidence/part-2/security/` of the main checkout (git-ignored). File names below are in that folder

## Verdict

**Ready.** 0 must fix, 0 should fix, 3 notes. Two of the notes are older than this part.

The release build with R8 fills an empty Feed. The designs stay in the encrypted database, and the log holds none of their texts by default.

Note 2 is no way in for anybody, but it can lock a user out of the app. It should be fixed before the app is given to anybody.

## What needs protecting

- **In:** nothing from outside. The app makes designs from its own texts, palettes and styles.
- **Kept:** 20 new rows in the table `designs` with each quick mix, and also without a tap when Feed or a type is empty. They hold no words of the user. What the user saves is in the same database, as before.
- **Out:** nothing new.

## Problems

**None that must or should be fixed for this part.**

### Note 1, new: Paging can write whole designs to the log

- **Where:** `RoomDesignRepository.kt:46`, where the pages are made, with `FeedRow.kt` and `DesignEntity.kt:21`.
- **What happens:** Paging logs the first and the last row of a page when the level of its log is DEBUG. The level is off by default. With it on, the release build wrote the name, the texts, the colors and the field `userPrompt` of designs (`s14-log.txt`, `s14-log-paging-debug.txt`). On iOS this log is always off.
- **Misuse:** somebody with `adb` and an unlocked phone turns the level on and reads the log. The encryption of the database does not help against that.
- **Why it is only a note:** `userPrompt` is always empty today, and all other texts come from the app.
- **To do:** before Milestone 7 stores what a user types, keep `userPrompt` out of `FeedRow`, or give the row a `toString` without content. `docs/motif.md` says that this text never leaves the phone.

### Note 2, already there: a damaged database can lock the user out

- **Where:** `FeedViewModel.kt:98`, `:107` and `:115`. Nothing catches a read error there. The check at the start does not notice the damage, because it reads only the list of tables (`DatabaseFileCheck.kt`).
- **What happens:** see "The damaged database" below. The app can end at each start, and "Start fresh" is never offered.
- **Misuse:** none found. Other apps can't change the file. The crash texts hold no content of a design.
- **Older than this part:** the old Feed read all rows without a catch too. `project-overview.md` names the gap.
- **To do:** catch the read error in these three places, and offer "Start fresh" when the designs can't be read.

### Note 3, already there: the release is signed with the public fake key

- **Where:** `app/build.gradle.kts`, `signingConfigs`, and the key in `app/keystore/`. This part did not touch it.
- **Misuse:** anyone can sign a build with this key that installs over the app and reads its data.
- **To do:** replace the key before the app is given to anybody. That is planned for Milestone 12.

### What looked risky but isn't

| What | Why it is no problem |
|---|---|
| Feed could fill itself again and again | It adds a page only when a new read finds no design. A written page is always found by the next read. After a failure it waits for the user. In the release build 20 designs stayed 20 until the tap, and 40 stayed 40 after a restart |
| How much one tap writes | 20 rows in one transaction. The database file grew by 8,192 bytes. A second tap while it works adds nothing. There is no upper limit, but each page needs a tap. The brief plans to delete unsaved designs after 30 days |
| The database library logs the SQL of a failed read | It logs only the fixed text of the query, with `?` in place of each value |
| The paging code of Room builds SQL as text | It adds only its own whole numbers for `LIMIT` and `OFFSET`. The type stays a bound value |
| `Random.Default` | It only picks designs. The passphrase of the database comes from `SecureRandom` on Android and `SecRandomCopyBytes` on iOS |
| Messages of `require` that print tastes (`Feel.kt`, `Tastes.kt`) | Only the default values exist today. Look again when tastes are stored |
| Four components of the app are open to others | The same four as in part 1. `MainActivity` starts the app. The other three need a permission that only the system or `adb` has |

## The damaged database

Tried with the debug build. 16 bytes of one page were changed while the app was stopped, and the rest of the file stayed as it was (`s12-damaged-database.txt`, `damage.sh`).

| Damage | What the user sees |
|---|---|
| Page 15, which holds some of the designs | **It changes from start to start.** 6 of 8 starts: Feed says "Couldn't load your designs." with "Retry". 2 of 8 starts: the app ends |
| Page 2, which every read of a design needs | **The app ends at each start,** 2 of 2. Android says "Motif keeps stopping" |

- **"Your designs can't be opened" with "Start fresh" never came.** With page 2 damaged, the only way out is to clear the data of the app in the settings of Android. That removes all designs.
- **Nothing is deleted.** The app left all other pages of the designs as they were.
- **The crash texts hold no design content.** They say "database disk image is malformed (code 11)" and name code. 643 texts of the app were looked for, and none was found. In the log around the crash only the name of a table and four common words matched.
- "Retry" was not tapped.

## The encrypted file

Looked at with the debug build, because Android does not open the files of a release build (`s11-database-file.txt`).

| File | Result |
|---|---|
| `motif.db`, with 70 designs, the app stopped | No plain SQLite header, none of the 643 texts, and it looks like random bytes |
| `motif.db-wal`, right after a quick mix | The same for its pages. Only its own header and the page numbers are readable, which is normal |
| All other files of the app | No text of a design |

The unencrypted database of WorkManager was read with the same script. There it found the plain header, so the search works.

## The release build

`./gradlew :app:assembleRelease :app:lintRelease`, once: BUILD SUCCESSFUL in 1 min 55 s, with R8 (`s01-release-build-and-lint.txt`).

| What | Result |
|---|---|
| Size | 77,456,405 bytes, 148,299 more than in part 1 |
| SHA-256 | `a193978742ccc2b6c9b314bd4304382a536d946b1860604ceb88e4e591d1eee9`, the same for the installed app |
| Manifest | The same content as in part 1. One service of Room is at another place |
| Permissions | The same 8 |
| Debuggable, test only, exception for `http` | None |
| Backup | `allowBackup=false`, and the rules exclude everything, as before |
| Libraries | Six new entries: `paging-common`, `paging-compose` and `room3-paging`, each with its Android variant. No test library (`s05-libraries.txt`) |
| Test code, paths of the computer | None |
| Release lint | 0 errors, 8 warnings, all about newer versions. 0 security findings |

**On the emulator** (`s13-release-run.txt`), after an uninstall of the debug build:

1. The first start shows "Choose your AI model". After "Not now" Feed has 20 designs. So R8 kept `parseThemeTexts` and the paging code of Room.
2. "Quick mix" adds 20 more, after the others.
3. After a stop and a new start Feed has the same 40 designs in the same order.
4. The crash log is empty, and the test screen of the model is not offered.
5. The log of the app holds none of the 40 names and none of the 366 texts (`s14-log.txt`).

## Checks

| Check | Result | How it was checked |
|---|---|---|
| Secrets and personal data | PASS, note 3 | A search of 5,589 added lines, the history of the change and the commit messages: no key, home folder or device id. The 116 new or changed pictures hold no text in their metadata. Three were looked at, and all show made-up designs |
| Test flows and scripts | PASS | Read. They hold no secret and clear no data by themselves |
| Logs, crash reports, analytics | PASS, notes 1 and 2 | The log of the release build, and the crash texts of the damaged database. The diff adds no log line. The new error messages are fixed texts |
| Stored data, backup | PASS | "The encrypted file" above, and the manifest in the APK |
| Database queries | PASS | All new queries in `DesignDao.kt` are fixed texts with bound values |
| Network | PASS | No new address or connection. The only server address of the app is still `https://huggingface.co/` |
| Open doors | PASS | The merged manifest (`s03-manifest.txt`) |
| Input from outside | PASS | The part reads none |
| Permissions | PASS | `s02-apk.txt` |
| Libraries | PASS | osv.dev knows no flaw in the four new libraries and their Android variants (`s06-osv.txt`). An old library with known flaws was asked as a control, and it was reported. `paging-testing` is in tests only |
| Release build | PASS, note 3 | "The release build" above |
| WebView, login, biometrics, own encryption, cards or health data, ads | Doesn't apply | The part touches none of them |

## Not covered

- **A physical phone.** All runs were on one emulator.
- **iOS.** Its code was read, but no iOS app was started, no release was built, and no database was damaged there.
- **The files of the release build.** Android does not let anybody read them without root. The encryption was checked with the debug build, which has the same code for it.
- **Other kinds of damage,** such as a cut file or a full disk.
- This finds common mistakes. It is not a penetration test.

## Evidence

| File | What |
|---|---|
| `s01-release-build-and-lint.txt` | The whole output of the build and of lint |
| `s02-apk.txt` | Size, signer, permissions, comparison with the APK of part 1, searches in the APK |
| `s03-manifest.txt` | The merged manifest in the APK |
| `s04-lint-release.txt` | The report of release lint |
| `s05-libraries.txt` | All libraries of the release, and what is new since part 1 |
| `s06-osv.txt` | The answers of osv.dev |
| `s10-device-and-debug-build.txt` | The emulator, and the sum of the debug build on it |
| `s11-*` | The database file and its `-wal`, and two pictures |
| `s12-*`, `damage.sh` | The damaged database: results, crash texts, logs, pictures and the script |
| `s13-*`, `count_feed.py` | The run of the release build, its pictures and the script that counts Feed |
| `s14-*`, `check_log.py` | The log by default and with the level DEBUG for Paging |
| `s15-emulator-put-back.txt` | The emulator at the end |
| `check_db_file.py` | The search for texts in files |

## Questions for the developer

None.
