# Models on the phone, part 1: security report

24 December 2026. Commit `4ad6b83` on `milestone-3/1f-test-screen-pick`, compared with `main`. No device.

The report covers only the change of part 1, "The list and the pick": pull requests 1a to 1f.

## Verdict

**Ready, at commit `4ad6b83`.** No must-fix and no should-fix problem was found. The app still can't reach the network, and nothing new is open to other apps. In a release build nothing on screen leads to the code that loads a model. Part 3 has to close the points under "For part 3" before a downloaded file is used. Nothing was tried on a device.

## What needs protecting

Part 1 handles no private data. What matters is which file reaches the engine, because the engine is native code that reads a file of several GB.

- **In:** `models.json` inside the APK, a file in `models/` of the app's external files folder, and a tap on the picker.
- **Kept:** the name of the picked model, in a Preferences file in the app's private storage. The engine keeps its cache in the app's private cache folder, as before.
- **Out:** nothing leaves the phone. The result file of the test screen stays in `benchmarks/` of the app's external files folder. It holds the time, the phone's model name and Android version, the file name and size of the model, the settings, the timings, the replies to the 10 fixed requests, and error texts of the engine. It has no text from the user. An error text can hold the path of the model file.

## Problems

None found.

### Looked risky, but isn't

- **A file with the right size and other content is Ready** (`ModelFiles.kt:20`). A probe confirmed it: 100 wrong bytes under the right name count as ready, and such a file can be picked by itself (`HuggingFaceModelRepository.kt:67`). This is decision 6 of `requirements.md`. By Android's rules since Android 11, another normal app can't write into this folder. It takes `adb`, or a computer connected to the unlocked phone. The engine only loads it after a tap on Run, and only a debug build has that button. Before part 1 the size was not checked at all, so the new rule is stricter.
- **A link is followed.** The probe showed that a link in `models/` to a file outside it is Ready when the size fits. Making one takes the same access as putting a file there, and the engine reads it with the app's own rights only. Whether Android's shared storage allows a link at all was not tried.
- **A folder, a dead link, or a file of another size** is not Ready. The probe tried one byte less, one byte more and a file of 8 MB for a listed size of 100 bytes. The lookup reads only the size and never the content, so the size of a file makes no difference to it.
- **A file name could leave the `models` folder** (`Model.kt:27`). It can't today. Names with `/` or `\` are refused. `..` and `.` are accepted, but they are folders and so never Ready. The list is inside the signed APK, so nobody else can change it. See "For part 3".
- **A changed pick file could point elsewhere** (`ModelChoiceStore.kt:37`). The stored text is only compared with the names of the list. With `../../outside` stored, the probe got the first ready model of the list.
- **The test screen is part of the release APK** (`MotifApp.kt:61`). The only way to it is the button in Feed, which shows when the app is debuggable (`MainActivity.kt:29`). The release APK is not. There is no deep link, and `MainActivity` does not read its intent. This is older than part 1 and did not change.
- **The old folder `/data/local/tmp/motif/`** is no longer read, which closes one way in. An architecture rule keeps it out.

### Not a security problem, for the developer to know

- **Two docs still say that the app looks in `/data/local/tmp/motif/`:** `docs/project-overview.md:178` and `docs/motif.md:909`. The code no longer does.
- **The `chmod` for a folder made with `adb`** (see the plan, 1f): if it goes into the docs, keep `2775` and don't use `777`. It is better when the app makes `models/` itself.

## For part 3

Part 1 leaves these open on purpose. They become real when bytes come from the network.

1. **Check the SHA-256 before the final name.** `readyFile` trusts name and size, so any file under its final name with the right size is given to the engine. The partial file needs another name, and it gets the final name only after the size and the SHA-256 match (AC-19, AC-20).
2. **Never reserve the full size under the final name.** Such a file would be Ready before its bytes are there.
3. **Check the other fields of the list** in `ModelInfo.init` (`Model.kt:23`). The probe made a `ModelInfo` with the repository `../../evil` and an empty revision. They become part of the download address. Allow only `owner/name` for the repository, and 40 lowercase hex characters for the revision, so that a moving name such as `main` can't get in.
4. **Refuse `.` and `..` as a file name,** and delete with `File.delete()`, never `deleteRecursively()`. With `..` a recursive delete would empty the app's external files folder.
5. **Stop at the listed size.** A server that sends more must not fill the storage.
6. **HTTPS only, after a redirect too.** The project has no network security file today. Android blocks plain HTTP for this target SDK by default. Keep it so.
7. **Delete the engine's cache with the model.** It is in the app's cache folder (`LiteRtModelEngine.kt`, `cacheDir`). Check that a new file under an old name does not use an old cache.
8. **Look at the engine's own traffic once `INTERNET` is there.** Today the missing permission stops every library. The planned architecture rule reads only the project's own Kotlin code, not the native library. The library's main file holds no web address other than those of JSON schemas and LLVM, but that is no proof.
9. **Compare the permissions again** with the list of AC-9.

## Checks

| Check | Result | How it was checked |
|---|---|---|
| Secrets | PASS | The added lines searched, and all added production code read |
| Logs, crash reports, analytics | PASS | No log or print call in the app's own code. What the native library logs was not read on a device |
| Stored data | PASS | Storage code read. New is one name in private storage. A damaged file is replaced with an empty one |
| Input from outside | PASS | Probe with 23 results on hostile files, file names and picks, then removed from the project |
| The list | PASS | The SHA-256 of the E2B file on the computer was worked out and matches `models.json`. For E2B and E4B, size and SHA-256 match what Hugging Face lists for the pinned revisions. The list in the release APK is the same file |
| Model in the APK | PASS | The release APK (68 MB) holds no model file |
| Permissions | PASS | Merged release manifest compared with the one of Milestone 2, part 6: identical. No `INTERNET` |
| Open doors | PASS | The same comparison. Exported are only `MainActivity` and a receiver of `androidx.profileinstaller`, which needs the system permission `DUMP` |
| Libraries | PASS | No library in the release that was not there in Milestone 2, part 6. osv.dev knows no vulnerability of LiteRT-LM 0.21.0, DataStore 1.3.0 (`preferences` and `core`), kotlinx-serialization-json 1.13.0, Okio 3.17.0 and atomicfu 0.28.0 |
| Release lint | PASS | `lintRelease` of `:app`, `:data:generation` and `:feature:benchmark:impl`: no finding in the `Security` category |
| Release build | PASS | `:app:assembleRelease` passes. The APK is not debuggable. The start of the app was not tried |
| The project's tests | PASS | The tests of `:data:generation`, `:domain:generation` and `:feature:benchmark:impl`, and `ModelRulesTest`: no failure |
| Backup and device transfer | PASS | `allowBackup` is false, and the rules exclude the external folder too. Not changed |
| Network | Doesn't apply | No network code and no permission for it in part 1 |
| WebView, login, biometrics, own encryption, sensitive screens, ads | Doesn't apply | Part 1 has none of them |

Evidence is in `evidence/security/`, in the files that start with `part-1-`. The folder is git-ignored.

## Not covered

These need a device. Use the emulator.

- **A hostile file in the real engine:** a file of the exact size with other content, then Run in a debug build. The native library may crash the app instead of giving an error. Make the file with `adb shell truncate -s 2481831936 <models folder>/gemma-4-E2B-it.litertlm`, after moving the real file away.
- **What the engine logs:** `adb logcat -d --pid="$(adb shell pidof -s dev.taiphuong.motif)"` after a run. It matters more from Milestone 6, when the user types requests.
- **Another app and the folder `models/`:** `adb shell run-as <another debuggable app> ls /storage/emulated/0/Android/data/dev.taiphuong.motif/files/models`, also after the `chmod`. It should be refused.
- **A link in shared storage:** `adb shell ln -s /data/local/tmp/x <models folder>/x`.
- **The release build on a device:** no "Model benchmark" button in Feed.
- **The native library itself** was not tested for mistakes in reading a file.
- This looks for common mistakes. It is not a penetration test.

## Questions

None that hold up part 1.
