---
paths:
  - "iosApp/**"
  - "**/iosMain/**"
  - "**/iosTest/**"
  - "**/nativeInterop/**"
  - "build-logic/**"
  - "shared/build.gradle.kts"
  - "scripts/*ios*"
---

# iOS

## Commands

All need Xcode.

| What | Command |
|---|---|
| Tests on the simulator (none booted) | `./gradlew iosSimulatorArm64Test` |
| Build, install and start the app | `scripts/run_ios.sh ["<simulator>"]` (default iPhone 18 Pro) |
| Compare or record the pictures, in separate calls | `./gradlew verifyRoborazziIosSimulatorArm64`, `./gradlew recordRoborazziIosSimulatorArm64` |
| Fetch the engine and SQLCipher (builds do it by themselves) | `./gradlew :data:generation:fetchEngineLibrary :core:database:fetchCipherLibrary` |
| Engine benchmark | `SIMCTL_CHILD_MOTIF_MODEL=<file> SIMCTL_CHILD_MOTIF_WORK=<folder> ./gradlew :data:generation:iosSimulatorArm64Test --tests "*EngineBenchmarkTest*" --rerun -i` (absolute paths. Leaves a cache of 788 MB) |
| Release build, not signed | `cd iosApp && xcodebuild -project iosApp.xcodeproj -scheme iosApp -configuration Release -sdk iphoneos -destination generic/platform=iOS -derivedDataPath build CODE_SIGNING_ALLOWED=NO build` |

## Rules

- **Nav keys:** each one is listed in `NavKeys.ios.kt` and `NavKeysTest`, or the app stops when it saves the back stack.
- **Platform imports:** `SharedCodeRulesTest` lists what each module may import. Presentation modules import none, except `Decimals.ios.kt` and `PhoneLanguage.ios.kt`.
- **Database:** only `KeychainPassphrase` names the Keychain, and only `EncryptedDriver` names SQLCipher. No other SQLite is linked.
- **C headers:** only `litertlm.def` and `sqlcipher.def`, with the headers they name today.
- **New version of the engine or SQLCipher:** set the version in `libs.versions.toml` and two new SHA-256 sums in `IosLibraries.kt`: of the archive, and of all files. The second is printed inside the `.xcframework` (SQLCipher with only its two iOS slices) by `find * -type f ! -name .DS_Store | xargs shasum -a 256 | LC_ALL=C sort | shasum -a 256`. A new engine also needs new `cacheSizeInBytes` in `models.json`. Then run the engine benchmark.
- **Xcode project:** `iosApp` and `MotifWidget` (`dev.taiphuong.motif.widget`) share one App Group (`group.dev.taiphuong.motif`). No team, signing, network exceptions or URL types, and no logging in Swift (`IosProjectRulesTest`).
- **Network in Swift:** only `WeatherForecast.swift`, because the weather widget loads its forecast while Motif is closed (`NetworkRulesTest`).
- **Same weather twice:** who changes `WeatherNow.kt` also changes `WeatherNow.swift`.
- **Swift files:** read files through `WidgetStorage` or with `FileManager.contents(atPath:)`, because `NetworkRulesTest` forbids `Data(contentsOf:)`.

## Pictures

- Each Android picture has an iOS twin of the same name (`PictureRulesTest`).
- What both draw is a composable in `commonTest`. The iOS test calls `iosPicture`.
- A dialog needs a full-size `Box` behind it. A moving progress bar needs `stoppedAtMillis`.
