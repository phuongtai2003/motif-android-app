# App look, part 6: security report

24 December 2026. Commit `90a6da6` on `milestone-2/6d-docs`, compared with `c9a8d98`. No device: the emulator was in use by the tester.

The report covers only the change of part 6: pull requests 6a, 6b, 6c and 6d. What part 6 did not touch is carried over from `security-report-part-5.md`.

## Verdict

**Ready, at commit `90a6da6`.** No must-fix and no should-fix problem was found. The crash that the report of part 5 named is fixed in the code: a pick that can't be written now gives a message. Nothing was tried on a device.

## What needs protecting

Part 6 handles no private data. It uses the same three names as part 5: the mode, the theme for light mode and the theme for dark mode.

- **In:** taps on the Appearance screen, as before.
- **Kept:** the settings file in the app's private storage, as before. New in 6c: Android itself also keeps the app's name and its night mode, in its own system folder.
- **Out:** nowhere. The app still has no `INTERNET` permission.

## Problems

None found.

### Looked risky, but isn't

- **The retry after a read error could run without end** (`DataStoreAppearanceRepository.kt:41`). It doesn't. After a failed read it waits until a pick was stored, and only then reads again. A probe used 50 collectors and a file that never works. It gave 50 reads, still 50 after 1,000 failed writes, and 200 after 3 stored picks. So each collector reads once more per stored pick. The app has two collectors. A damaged file is replaced with an empty one, as in part 5.
- **The `catch` could hide too much** (`DataStoreAppearanceRepository.kt:58`). It catches `IOException` only. The probe showed that a `CancellationException` and an `IllegalStateException` leave the repository.
- **The message could show a path or an error text.** It is a fixed text from `strings.xml:18`. The exception is thrown away, and `AppearanceSaveResult.Failed` carries no detail.
- **`setApplicationNightMode` stores something outside the app** (`MainActivity.kt:54`). The code of Android 17 was read:
  - Android applies the call to the process that makes it, so another normal app can't use it to change Motif.
  - It is kept in `package_configs` in the system's own data folder, which normal apps can't open. The entry holds the package name and the night mode. Android can also keep the app's language there, but Motif does not set it.
  - The public class `UiModeManager` has no call that reads the mode of another app.
  - Android removes the entry when the app is uninstalled or its data is cleared.
- **`MainActivity` is exported and its manifest entry changed.** `configChanges="uiMode"` only says that the activity stays open when the mode changes. It opens nothing to other apps, and the activity still does not read its intent.

### Not a security problem, for the developer to know

- **A storage error leaves no trace for a developer.** A failed write shows a message to the user, but the cause is not logged (`DataStoreAppearanceRepository.kt:58`). A failed read shows the defaults, with no message and no log (`:45`). The missing message after a failed read is older than part 6. No private data is at risk. It only makes such a fault harder to find.
- **Carried over from part 5:** the release build is signed with the fake key in `app/keystore/`. A real key, kept out of git, is needed before the app is given to anyone.

## Checks

| Check | Result | How it was checked |
|---|---|---|
| Secrets | PASS | The added lines searched, and all added code read |
| Logs, crash reports, analytics | PASS | No log or print call in the added lines, and no new library in the release. The log of a running app was not read |
| Stored data | PASS | Storage code read. The app stores nothing new. For the entry that Android keeps, see above |
| Retry and error path | PASS | Probe with 2 tests, and the project's 8 tests of the repository, all passed |
| Permissions | PASS | Merged release manifest built and compared with the one of part 5. The only difference is the line `android:configChanges="uiMode"` |
| Open doors | PASS | The same comparison: no new screen, service, receiver, provider or intent filter |
| Input from outside | PASS | No new input. The settings file is still the only one |
| Libraries | PASS | The release library list is the same as in part 5. Turbine is not in it: it is `testImplementation` only (`data/settings/build.gradle.kts:15`) |
| Release lint | PASS | `:app:lintRelease` passes with no finding in the `Security` category. It covers `:app`, which holds the manifest and `MainActivity`, and not the other modules |
| Release build settings | PASS | No R8 rule, signing or build type changed in the diff. The release APK was not built again |
| Backup and device transfer | Carried over | `allowBackup`, `dataExtractionRules` and the rules file did not change |
| Network | Carried over | No network code in the diff, and no `INTERNET` in the merged manifest |
| WebView, login, biometrics, own encryption, sensitive screens, ads | Doesn't apply | Part 6 has none of them |

Evidence is in `evidence/security/`, in the files that start with `part-6-`. The folder is git-ignored. The probe is not in the project: it ran from a build folder, and its code is kept with the evidence.

## Not covered

- **On a device:** the app's log, a real full storage, and what Android stores after a pick. The start of the R8 build was not tried either.
- **Android 12 to 16:** the code behind `setApplicationNightMode` was read for Android 17 only. The app runs from Android 12.
- **Phones of other makers,** such as the vivo. They may change this part of Android.
- **Known vulnerabilities** of DataStore 1.3.0, Okio 3.17.0 and atomicfu 0.28.0. This is still open from part 5. Part 6 adds no library to the release.
- **Transfer to a phone of another platform,** also open from part 5. It matters from Milestone 3.
- This looks for common mistakes. It is not a penetration test.

## Questions

1. Still open from part 5: may the three public library names and versions be looked up at osv.dev?
