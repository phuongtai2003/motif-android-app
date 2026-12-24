# App look, part 5: security report

24 December 2026. No device in either round: the emulator was in use by the tester.

- **Round 1:** commit `e86bebc` on `milestone-2/5d2-appearance-proof`, compared with `main`.
- **Round 2:** commit `a0e7ec8` on `milestone-2/5f-phrase-touch-targets`. It covers only the change since `e86bebc`: pull requests 5e (`9c9c36e`) and 5f (`a0e7ec8`), the larger touch areas on Detail.

## Verdict

**Ready, at commit `a0e7ec8`.** This is a second round that covers the change since `e86bebc`. It found no must-fix and no should-fix problem, and neither did the first round for the rest of part 5. Round 2 was done by reading the code, with no build and no device. The new library was not looked up in a vulnerability database (see "Not covered in round 1").

## What needs protecting

Part 5 handles no private data. It stores three names: the mode, the theme for light mode and the theme for dark mode.

- **In:** taps on the Appearance screen. "Dynamic" reads the system's wallpaper colors through Material 3, and only draws with them.
- **Kept:** `files/datastore/settings.preferences_pb` in the app's private storage, as plain text. `docs/motif.md` section 9 accepts that DataStore is not encrypted.
- **Out:** nowhere. The app has no `INTERNET` permission, and backup and device transfer exclude the file.

Round 2 changes none of this. The two pull requests only decide which control or phrase takes a tap.

## Problems

None found, in both rounds.

### Looked risky, but isn't

- **A damaged or hostile settings file.** Only the app itself, or someone with root, can write it. Such a file did not stop the read that the start waits for. The defaults came back for an empty file, 300 files of random bytes, a number or bytes stored where a name belongs, and a name of 5 million characters. The project's own tests cover a damaged file, an unknown name and a file that can't be read. An unknown name is only compared with the enum names (`DataStoreAppearanceRepository.kt`, `toAppearance`).
- **`ProfileInstallReceiver` is exported.** It needs `android.permission.DUMP`, which normal apps can't get. It comes from `androidx.profileinstaller` and was there before part 5.
- **`allowBackup="false"` alone does not stop device transfer on Android 12 and up.** `data_extraction_rules.xml` does: it excludes the whole `file` domain, where the settings file lives, for cloud backup and for device transfer.

### Not a security problem, for the developer to know

- **A pick that can't be written probably closes the app.** `AppearanceViewModel.kt`, `setMode`, `setLightTheme` and `setDarkTheme` start the write in `viewModelScope` and nothing catches an `IOException`, for example when the storage is full. A test showed that the exception leaves `setMode` of the repository when the file can't be opened. The crash itself was read from the code and not seen. No other app can cause it through this feature, and only the pick is lost.
- **Older than part 5:** the release build is signed with the fake key in `app/keystore/`, whose password is in `app/build.gradle.kts`. This is intended for now. A real key, kept out of git, is needed before the app is given to anyone.

## Round 2: the change since `e86bebc`

Two app files changed: `DesignFrame.kt` in `:core:render` and `PromptText.kt` in `:feature:detail:impl`. The rest of the diff is tests and docs.

### Looked risky, but isn't

- **A larger touch area inside a Feed preview.** The preview takes no touch. `DisplayOnly.kt:15` lays a touch shield over the whole design, and Compose stops at the shield because it is hit first. Beside the preview, the clip in `FeedDesignCard.kt:69` stops the touch before it reaches the design. The clip is outside `DesignFrame`, so it keeps the normal 48 dp and does not grow.
- **A touch area that leaves the stage on Detail.** `Stage.kt:31` clips the stage, also outside `DesignFrame`. A touch outside it reaches the design only when the stage itself is lower or narrower than 48 dp, and then a control that is touched directly comes first. The clip worked the same way before 5e.
- **A tap that presses the wrong control of a design.** The controls of the three templates only play or pause a sample, tick a sample box, or do nothing (`MusicCard03.kt:126`, `CtaButton01.kt:80` and `:118`, `Sampler01.kt:139`). None of them opens, sends, copies or stores anything.
- **A phrase that takes a tap meant for something else.** The tap handler is on the prompt text only, and `movedInto` (`PromptText.kt:130`) keeps every area inside that text, so Copy and the sliders keep their taps. A tap on plain words near a phrase now selects the phrase, as decided in `plan-part-5.md`. It only turns the highlight on or off (`DetailViewModel.kt:58`).
- **Sizes that could crash the app.** `DesignFrame.kt:65` divides by at least 0.01, so a stage with no height is safe. `coerceIn` in `PromptText.kt:133` and `:140` throws when its limits are the wrong way round. In `movedInto` they can't be. In `distanceTo` they would be if a phrase box had its right side left of its left side. The wording in `tokens.json` and the three templates gives no such box, also not on a phone set to a right-to-left language. This was reasoned from the text and not run.

### Observations

None.

### Checks of round 2

| Check | Result | How it was checked |
|---|---|---|
| Touch reaches only what it should | PASS | The two files, their callers, the clips and the shield read, and the hit test of Compose UI 1.13.1 read in its source on this computer |
| Secrets | PASS | All added lines read |
| Logs, crash reports, analytics | PASS | No log or print call in the added lines |
| Permissions, open doors | PASS | No manifest and no resource file changed, and no library, so nothing new can come in from one |
| Libraries, release build settings | PASS | No Gradle file, version catalog or R8 rule changed |
| Input from outside | PASS | No new input. Phrases come from the app's own files and the design. A tap gives only a token name that the prompt already has |
| Stored data, backup, network | Doesn't apply | The change has no storage and no network code |

### Not run in round 2

- **Gradle: tests, release build, release lint and merged manifest.** The tester was running Gradle in the same folder, and a second run could break those results. The release lint and the R8 build of round 1 are from `e86bebc`.
- **Device:** taps next to a Feed preview and next to the stage, and the app's log. The tester had the emulator.
- **Vulnerability lookup:** no library changed. The open lookup of round 1 is still open.

Round 2 left no evidence files, because it only read code.

## Checks of round 1

| Check | Result | How it was checked |
|---|---|---|
| Secrets | PASS | Added lines of the Kotlin, Gradle, XML, version catalog and Maestro files searched, and the Gradle and settings code read |
| Logs, crash reports, analytics | PASS | No log or print call in the added lines. No analytics or crash library was added. The log of a running app was not read |
| Stored data | PASS | Storage code read. Three enum names, private storage, not private data |
| Backup and device transfer | PASS | `allowBackup="false"` and `dataExtractionRules` are in the built release APK, and the rules file excludes every ordinary storage domain. No transfer was tried |
| Network (AC-26) | PASS | No `INTERNET` in the merged manifest or in the APK, and no network code in the diff |
| Permissions (AC-26) | PASS | The merged release manifests of `main` and of this branch are identical. The only permission is the app's own `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, level `signature` |
| Open doors | PASS | The same manifest comparison. Exported: `MainActivity` (launcher) and `ProfileInstallReceiver` (needs `DUMP`). `MainActivity` does not read its intent |
| Input from outside | PASS | The settings file is the only input. 5 kinds of hostile file tried on the computer in a copy of the project, all gave the defaults |
| Libraries: source | PASS | `datastore-preferences` 1.3.0 brings in the other `androidx.datastore` modules (1.3.0), Okio 3.17.0 and atomicfu 0.28.0. No other library changed its version. The project allows only Google's repository and Maven Central |
| Libraries: known vulnerabilities | NOT RUN | The task allows no tool that sends project data to an outside service |
| Release build | PASS | `assembleRelease` with R8 passes, and the APK is not debuggable. The "Model benchmark" button shows only in a debuggable build. The R8 build was not started on a device |
| Release lint | PASS | `lintRelease` passes with no finding in the `Security` category |
| WebView, login, biometrics, own encryption, sensitive screens, ads | Doesn't apply | Part 5 has none of them |

Evidence is in `evidence/security/`, in the files that start with `part-5-`. The folder is git-ignored. The test with hostile files is not in the project: it ran in a temporary copy. One of its 6 tests fails on purpose, and it is the one that shows the write error above.

## Not covered in round 1

- **Known vulnerabilities of DataStore 1.3.0, Okio 3.17.0 and atomicfu 0.28.0.** The developer can allow a lookup at osv.dev, which sends only these public names and versions.
- **On a device:** the app's log, its files after use, the start of the R8 build and the start with a damaged file. The tester has the emulator.
- **Transfer to a phone of another platform**, which newer Android versions may offer. Whether the current rules cover it was not checked. It matters from Milestone 3, when saved designs are stored.
- This looks for common mistakes. It is not a penetration test.

## Questions

Both are from round 1. Round 2 adds none.

1. May the three new public library names and versions be looked up at osv.dev?
2. Should a pick that can't be written be ignored, so the app does not close?
