# Milestone 6, part 1: palettes, texts and words, security report

- 29 December 2026. Code: `acccf5e2` on `milestone-6/1d-part-1-reports`, the last commit of pull requests 1a to 1c, compared with `main` at `e6b45cd4`
- Security tester: Claude, did not plan or build the change
- Devices: none. The release APK was read, not started
- Evidence: `docs/features/milestone-6-onboarding-feed/evidence/part-1/security/` of the main checkout (git-ignored). File names below are in that folder

## Verdict

**Ready.** 0 must fix, 0 should fix, 1 note that is older than this part.

The part adds fixed content and no new way in or out of the app. In the Android release only the 14 palettes are new for the user. R8 removed the reader of the theme texts, because nothing calls it yet, and the theme texts went with it.

## What needs protecting

This part handles no private data. The palettes, texts and words are written by hand and public in the repository.

- **In:** two JSON files, compiled into the app at build time. Nobody can change them on the phone.
- **Kept:** nothing new. A design that was shuffled and saved holds its colors in the encrypted database, as before.
- **Out:** nothing new.

## Problems

**None found.**

### Note 1, already there: the release is signed with the public fake key

- **Where:** `app/build.gradle.kts`, `signingConfigs`, and the key in `app/keystore/`. Added with `0dcb42ec` on 23 December 2026. This part did not touch it.
- **Misuse:** anyone can sign a build with this key that installs over the app and reads its data.
- **To do:** replace the key before the app is given to anybody. That is planned for Milestone 12.

### What looked risky but isn't

| What | Why it is no problem |
|---|---|
| Ten of the new texts are in the APK, such as "Midnight Player" | They are the five sets that the plan takes from the default of the music player card and from the sample designs. All ten were in the app before |
| `parseThemeTexts` throws on a bad file | The file can't change after the build, tests read the real one, and nothing in the app calls the reader yet |
| `generateAssetConstants` writes the JSON into Kotlin source | The files come from the repository. They hold no triple quote, no `$` and no backslash, so no text can end the constant early |
| `ThemeTextSheetsTest` writes files to a folder from an environment variable | It is a test, does nothing without the variable, and is not in the APK. The developer picks the folder |
| Four components of the app are open to others | `MainActivity` starts the app. The other three belong to libraries and need a permission that only the system or `adb` has (`BIND_JOB_SERVICE`, `DUMP`). The manifest did not change |

## The release build

`./gradlew :app:assembleRelease :app:lintRelease`, once: BUILD SUCCESSFUL in 57 s, with R8 (`s01-release-build-and-lint.txt`).

| What | Result |
|---|---|
| Size | 77,308,106 bytes, the same number as in the release of the layer folders. The content differs: all 14 new palettes are in it |
| SHA-256 | `4d2134184849c62a1393db0d7830f20684725348fbb73603604e05ca18e178c9` |
| Manifest | Equal to the one of Milestone 5, part 8, without the numbers of resources |
| Permissions | The same 8 |
| Debuggable, test only, exception for `http` | None |
| Backup | `allowBackup=false`, as before |
| Theme texts | The three classes `ThemeTextsJsonKt`, `ThemeTexts` and `TextTheme` are in R8's list of removed code. Of the 372 texts only the ten above are in the APK |
| Test code, paths of the computer | None |
| Release lint | 0 errors, 8 warnings, all about newer versions. 0 security findings |

## Checks

| Check | Result | How it was checked |
|---|---|---|
| Secrets and personal data | PASS, note 1 | A search of all added lines, the commit messages and the test report: no key, mail address, home folder or device id (`s05-content.txt`) |
| Logs, crash reports, analytics | PASS | The diff adds no log line, and `:data:design` and `:domain:design` have none |
| Stored data, backup | PASS | No table, file or setting changed. The backup rules in the manifest are the same |
| Network | PASS | The diff adds no address and no connection. The only server address of the app is still `https://huggingface.co/` |
| Open doors | PASS | The merged manifest (`s03-manifest.txt`) |
| Input from outside | PASS | The part reads none. The two JSON files hold only printable ASCII, so no hidden characters, and every new color has the form `#RRGGBB` |
| Permissions | PASS | `s02-apk.txt` |
| Libraries | PASS | None was added or updated: no version file changed since Milestone 5, part 8, whose report asked osv.dev on the same day and found no known flaw. It was not asked again |
| Release build | PASS, note 1 | The table above |
| WebView, login, biometrics, own encryption, cards or health data, ads | Doesn't apply | The part touches none of them |

## Not covered

- **The release app on a device.** No device was allowed, so nobody has seen this APK start, Shuffle pick a new palette in it, or its log and files. The flows of the test report ran on debug builds.
- **The release build for iOS.** It was not made. R8 is for Android only, so the unused theme texts may be in the iOS app. They are public, so this would be no risk.
- **`parseThemeTexts` in a release build.** R8 removes it today. Part 2 calls it for the first time, so its release build should be started once.
- This finds common mistakes. It is not a penetration test.

## Evidence

| File | What |
|---|---|
| `s01-release-build-and-lint.txt` | The whole output of the build and of lint |
| `s02-apk.txt` | Size, signer, permissions, comparison of the manifest, searches in the APK, native libraries |
| `s03-manifest.txt` | The merged manifest in the APK |
| `s04-lint-release.txt` | The report of release lint |
| `s05-content.txt`, `check_part1.py` | The palettes and texts in the APK, the search for secrets and personal data, and its script |

## Questions for the developer

None.
