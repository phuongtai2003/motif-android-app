# Models on the phone, part 8: security report

26 December 2026, commit `0d227e5` on `milestone-3/8b-private-model-folder-reports`, compared with `main`. Devices: `emulator-5556` (`Motif_No_Model`, Android 17, SDK 37, a `user` build without root) for every probe, and `emulator-5554` for one look at file modes. The vivo was not used.

Security tester: Claude (Opus 5.6), did not build the feature.

**The device ran the code of this part.** The release build on `emulator-5556` was compared with one that this test built from `0d227e5`: the same 162 entries with the same sizes and checksums, and the same `classes.dex` (`apk-identity/installed-vs-worktree.txt`).

## Verdict

**Ready.** 0 must-fix problems, 1 should-fix, 4 notes.

The move does what it was made for. In the release build, `adb` could not list, read, write, delete or back up the private models folder, and a file in the old place is ignored.

**One condition belongs to that.** It holds only while nobody else has the signing key of the app. The release build of today is signed with the fake key, which is in the public repository. With it, this test got a file of zeros into the folder of the release build, and the app showed it as "Ready" (problem 1).

| # | Problem | Severity | State |
|---|---|---|---|
| 1 | With the public fake key, a computer with `adb` still gets into the private folder of the release build | Should fix, before the first real release | The key was already there and is documented. That it opens this folder is new |
| 2 | The new rule does not see every way to the external storage | Note | New. What is left takes intent |
| 3 | The probe with zeros only reached the first check of the engine | Note | Belongs to P7-3, part 3 |
| 4 | A checksum does not say that a file is harmless | Note | P7-3, part 2. Kept |
| 5 | In the debug build a copied file is taken by name and size | Note | Decided (plan, "Decisions to check" 3) |

## P7-3, the three parts

| Part | State | Reason |
|---|---|---|
| 1. A file that somebody copies onto the phone is taken by name and size | **Closed for a release build that is signed with a private key, on a phone without root.** Not closed for a build with the fake key, and open on purpose in the debug build | `adb` was refused in every direct try, and the old place is not read. Problem 1 is the way that is left. No build with a private key exists yet, so this rests on Android's answer to a build with another key: "signatures do not match" |
| 2. The SHA-256 does not say that a file is harmless | **Kept as a note** | Nothing in the app can close it. `conventions.md` now asks for a look at what changed before a new checksum goes into the list. No test can check that |
| 3. The native code reads the file with the rights of the app | **Kept as a note** | The engine still runs in the app's process. It refused a file of zeros with an error and no crash. That says nothing about a file that is made to do harm |

## What needs protecting

- **The phone and the app's data, from a model file.** Native code reads it, inside the app's own process.
- **In:** the download, and in the debug build a file from `run-as`. **Kept:** `files/models` in the app's own data. **Out:** nothing new. There is no text of a user yet.

## Problems

### 1. Should fix: the fake key opens the private folder of the release build

- **Where:** `app/build.gradle.kts`, `signingConfigs`, and `app/keystore/fake-release.jks`. Both are older than this part. `docs/project-overview.md` already says that anyone can sign with the key and that the app must never be published with it.
- **How it can be misused:** Android accepts an update that has the same key, and it keeps the data of the app. Somebody with `adb` access to a phone that holds the fake-key build can therefore:
  1. build the app as debuggable and sign it with the key from the repository,
  2. install it over the release build with `adb install -r`,
  3. read and write the folder with `run-as`,
  4. install the normal release build over it again.
- **What was seen** (`t8-install-over/probe.txt`):

| Step | Answer |
|---|---|
| Debug build, another key, `install -r` over the release build | `INSTALL_FAILED_UPDATE_INCOMPATIBLE: Existing package dev.taiphuong.motif signatures do not match newer version` |
| Debuggable build with the fake key, `install -r` | `Success` |
| `run-as ... head -c 8` on the downloaded model | `LITERTLM`, so it was read |
| `run-as ... truncate -s 977184032` with the file name of Qwen3 1.7B | exit 0 |
| The normal release build, `install -r` | `Success` |
| `run-as ... ls files/models` | `run-as: package not debuggable: dev.taiphuong.motif` |
| "AI models" in the release build | Qwen3 1.7B: **"Ready"**, with "Use" and "Delete" |

- **So AC-75 holds as it is tested in the plan, but its last sentence does not hold with the fake key:** "a model file gets there only through the app, after the check of AC-19".
- **Why it is not a must-fix:** the app is not released. The phone needs USB debugging on and must trust the computer. No data of a user is in the app yet.
- **The fix:** sign the first real release with a key that is not in the repository. Until then, one sentence in the docs of step 13: the folder is closed only when the key is private.

### 2. Note: the new rule does not see every way to the external storage

Twelve files were planted in `:data:generation` in a clean worktree, and the real rule ran (`t3-rule/`). Without a plant it passes. With them, "only the benchmark results name the external files folder" fails and names 8 of the 12:

| Named by the rule | Not named |
|---|---|
| `getExternalFilesDir`, `getExternalFilesDirs`, `externalCacheDir`, `externalMediaDirs`, `obbDir` | The path as text: `File("/sdcard/Android/data/dev.taiphuong.motif/files/models")` |
| `Environment.getExternalStorageDirectory()` | `Environment.getStorageDirectory()` |
| The same function, imported and called without `Environment` | `StorageManager`, `primaryStorageVolume.directory` |
| `ContextCompat.getExternalFilesDirs` | The name put together from two strings, by reflection |

- By reading: `FileBenchmarkRepository.kt` is left out as a whole file, so the rule would not see a second use there.
- **Why it is only a note:** nobody writes one of these by accident when `filesDir` is at hand, and no production file does today.
- **Fix, if wanted:** add `/sdcard`, `/storage/emulated` and `Android/data` as text to the pattern. That is the only one of the four that could happen without intent.

### 3. Note: the probe with zeros only reached the first check of the engine

T-11 ran once, with the debug build and 343,490,560 zero bytes under the file name of Qwen3 0.6B, made inside the emulator (`t11/`). The app showed the model as picked and gave the file to the engine. At the first look, 4 seconds after "Run", the screen said:

> The model could not start: GPU: LiteRtLmJniException: Failed to create engine: INVALID_ARGUMENT: Invalid magic number or failed to read: . CPU: LiteRtLmJniException: Failed to create engine: INVALID_ARGUMENT: Invalid magic number or failed to read:

- **No crash:** the process was the same before the run and in all 6 looks after it. The whole log has no fatal signal, no exception that ended the app and no "not responding".
- **No hang:** "Run" could be tapped again.
- **What this does not say:** the engine stopped at the first bytes, on both backends. The code behind that check, which reads the sections, the word list and the weights, never saw a broken file. A file with a right start and a broken or hostile rest was not tried.

### 4 and 5. Notes that stay

- **A checksum does not say that a file is harmless.** See P7-3, part 2.
- **The debug build takes a copied file by name and size.** T-11 shows what that means: a file of zeros was the picked model and reached the native code. Whoever has `adb` on a phone with a debug build decides what the engine reads. They could read and change everything else of the app there too, so a check would protect nothing.

## T-8: the folder of the release build

All tries ran as `uid=2000(shell)`, with SELinux enforcing, on the release build with Qwen3 0.6B that the app had downloaded. All commands and answers are in `t8-access/access.txt`, `t8-backup/backup.txt` and `t8-uninstall-keep-data/probe.txt`. `adb root` was not used.

| Try | Answer |
|---|---|
| `run-as ... ls -la files/models`, also with `--user 0`, and a write with `sh -c` | `run-as: package not debuggable: dev.taiphuong.motif` |
| `ls` of `files/models` under `/data/user/0`, `/data/data`, `/data/user_de/0` and `/data_mirror/data_ce/null/0` | `Permission denied`, four times |
| `ls`, `find`, `stat` and `du` in the app's data | `Permission denied` |
| Read: `cat`, `head`, `cp`, `adb pull` | `Permission denied` |
| Read through `/proc/<pid>/root` and `/proc/<pid>/fd` | `Permission denied` |
| Write: `touch`, `echo >`, `mkdir`, `adb push` | `Permission denied` |
| Change: `rm`, `mv`, `ln -s`, `chmod` | `Permission denied` |
| `su -c id` | `su: inaccessible or not found` |
| `content query`, `content read` | `Could not find provider`, and `Permission Denial: ... not exported` |
| `am dumpheap`, `am attach-agent` | `Process not debuggable: dev.taiphuong.motif` |
| `bmgr backupnow`, with the backup manager switched on for the try | `Package dev.taiphuong.motif with result: Backup is not allowed` |
| `adb backup`, confirmed on the screen | A file of 47 bytes. Unpacked: 1,024 zero bytes, no file of the app |
| `pm uninstall -k`, which keeps the data, then the debug build | `INSTALL_FAILED_UPDATE_INCOMPATIBLE`. The kept data stayed closed |
| A debuggable build with the same key | **Works.** Problem 1 |

**The old place (AC-77).** Two files with a name and the exact size of the list were made inside the emulator in `/storage/emulated/0/Android/data/dev.taiphuong.motif/files/models/`, readable for everyone (`t8-old-place/`). They are Qwen3 0.6B, the smallest entry, and Qwen3 1.7B, because Qwen3 0.6B was already on the device as a real download.

- With the download in the private folder: Qwen3 1.7B showed "Not installed" and "Download".
- After Delete in the app, with files only in the old place: all five models showed "Not installed" and "Download".
- This part ran twice on the release build: first on the one the device had, and after problem 1 on this test's own build of the same code.
- The app does not delete a file in the old place, as the plan says. Uninstalling does.

## Who can read a model file

| | Folder `files/models` | Model file |
|---|---|---|
| Downloaded by the app | `drwx------` | `-rw-------` |
| Copied with `run-as` (both emulators) | `drwxrwxrwx` | `-rw-rw-rw-` |

The difference is real but opens nothing: the folder above them, the app's data folder, is `drwx------` in both cases, so only the app's own user gets that far. The app and `run-as` are the same user. The modes of the download were read with the debuggable build of problem 1, which kept the files.

## Checks

| Check | Result | How it was checked |
|---|---|---|
| Secrets | PASS | Added lines searched: no key, token, mail address, home folder or serial number. The fake key is problem 1 |
| Logs, crash reports, analytics | PASS | No log call added. The three of the app write the name of the list only. In T-11 the detail of the failure was on the screen, and the app wrote no line about it |
| Stored data | PASS, with the condition of problem 1 | T-8, and the modes above |
| Network | PASS | No network code in the diff |
| Open doors | PASS | The merged release manifest is the same as the one saved in part 6, line for line |
| Input from outside | PASS for the release build | The download still gets its final name only after size and SHA-256 match (by reading). A `.part` file goes through the same check |
| Permissions | PASS | The same eight |
| Backup | PASS | `allowBackup` is false, and both kinds of backup were tried |
| Libraries | Doesn't apply | None added or updated |
| Release build | PASS | Built from `0d227e5`. Not debuggable. The installed one has the flags `HAS_CODE ALLOW_CLEAR_USER_DATA` only |
| Release lint | PASS | `:app` and `:data:generation`: 0 findings in the `Security` category |
| The tests of the changed modules | PASS | `:data:generation` and `:architecture-tests`: 176 tests, 0 failed. The whole suite was not run by this test |
| WebView, login, biometrics, own encryption, sensitive screens, ads | Doesn't apply | Part 8 has none of them |

**Read in the diff and fine:** `ModelFiles`, `DownloadSpace` and `ModelDownloadWorker` all use `context.filesDir`. The only production file that still names the external files folder is `FileBenchmarkRepository.kt`, for the results. The case "no folder" is gone, and nothing else depended on it.

## Not checked

- **A file with a right start and a broken or hostile rest** in the real engine (note 3).
- **A build with a private key.** None exists.
- **A phone with root, or with an unlocked boot loader.** There the folder is open to whoever has root.
- **The release build on a real phone.** T-8 ran on an emulator only.
- **Another app on the same phone** that tries the folder. Android's rules and the mode `drwx------` refuse it (by reading).
- **T-11 on a real GPU.** On the emulator both backends stopped at the same first check.
- This looks for common mistakes. It is not a penetration test.

Evidence is in `evidence/part-8/security/` (git-ignored), one folder for each probe, with the scripts. The worktree of the probes was removed.

`emulator-5556` now holds the debug build of `0d227e5`, with an empty `files/models`, no file in the old place, and the backup manager switched off as before.

## Questions for the developer

1. **Problem 1:** is one sentence in the docs enough for now, with a private key before the first real release? Or should the release build get a private key from outside the repository already?
2. **Note 2:** should the rule also catch the path written as text? It is a small change of one pattern.
