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

Rules and commands specific to the iOS app, Kotlin/Native targets, C libraries and iOS screenshot tests. `preferences.md` and `conventions.md` still apply.

## Commands

| What | Command |
|---|---|
| Tests of the shared modules on the iOS simulator (needs Xcode, and no booted simulator) | `./gradlew iosSimulatorArm64Test` |
| Run the tests of one shared module on the iOS simulator again | `./gradlew :domain:design:iosSimulatorArm64Test --rerun` |
| Fetch the two libraries for iOS, the model engine and SQLCipher, or check the ones that are there | `./gradlew :data:generation:fetchEngineLibrary` and `./gradlew :core:database:fetchCipherLibrary` (every build for iOS that needs the module runs its task by itself. The first one downloads 100 MB into the git-ignored `engine/`, or 52 MB into `cipher/`. With the folder in place it needs no network) |
| Benchmark of the engine on the iOS simulator: 10 recipes, a cancelled reply and a reply with a JSON schema | `SIMCTL_CHILD_MOTIF_MODEL=<model file> SIMCTL_CHILD_MOTIF_WORK=<folder> ./gradlew :data:generation:iosSimulatorArm64Test --tests "*EngineBenchmarkTest*" --rerun -i` (needs Xcode and the file of Gemma 4 E2B. Both paths are absolute. Prints one row for each recipe and saves the result in `<folder>/benchmarks/`. The engine leaves a cache of 788 MB in the folder, so delete it after the run. Without the two variables the test only prints that it is skipped) |
| Build the iOS app, install it and start it on the iPhone 18 Pro simulator | `scripts/run_ios.sh` (needs Xcode. The name of another simulator is its one argument. It boots the simulator without a window, and `open -a Simulator` shows it. After: `xcrun simctl shutdown "iPhone 18 Pro"`) |
| Try the error screen of the database on iOS, on a simulator that the script makes and deletes | `scripts/ios_error_screen.sh` (needs Xcode and Maestro, takes no argument, about 2 minutes) |
| Release build of the iOS app for the iPhone, not signed, so it can't be installed | `cd iosApp && xcodebuild -project iosApp.xcodeproj -scheme iosApp -configuration Release -sdk iphoneos -destination generic/platform=iOS -derivedDataPath build CODE_SIGNING_ALLOWED=NO build` (needs Xcode, about 5 minutes from a clean state. The app is `iosApp/build/Build/Products/Release-iphoneos/Motif.app`. The folder must be named `build`, because `IosProjectRulesTest` reads every `.plist` in another one) |
| End-to-end flows on iOS | `maestro --device <simulator id> test .maestro/<flow>.yaml`, after `scripts/run_ios.sh`. The id is in `xcrun simctl list devices booted`. Read `.claude/rules/flows.md` before: it says which simulator each flow needs |
| Record the iOS baselines of the shared modules, on the iOS simulator (needs Xcode, and no booted simulator) | `./gradlew recordRoborazziIosSimulatorArm64` |
| Compare the iOS pictures with their baselines (in its own call too, about 6 minutes after a `check`. `./gradlew check` does not do it) | `./gradlew verifyRoborazziIosSimulatorArm64` |

## Code and libraries

- **Nav keys on iOS:** every nav key that a shared screen names is also listed in `shared/src/iosMain/.../navigation/NavKeys.ios.kt` and in its test `NavKeysTest`, or the iOS app stops when it saves the back stack. A nav key is never imported with `as` or with a wildcard, or the rule misses it. `NavigationRulesTest` checks this, but not `NavKeysTest`.
- **Allowed iOS platform imports** (held by `SharedCodeRulesTest`):
  - Code for iOS in `:shared`, domain modules, `:core:model`, feature `api` modules, and data modules other than `:data:generation` names only `platform.Foundation` and `kotlinx.cinterop`.
  - In `:data:generation` it may also name `platform.darwin`, `platform.posix` and `litertlm`, and in `:core:database` `platform.Security`, `platform.CoreFoundation` and `sqlcipher`.
  - In a shared module of the presentation layer it names none of them, only Compose.
  - `MainViewController.ios.kt` of `:shared` names only `UIViewController` and `UIUserInterfaceStyle` of `platform.UIKit`, and no other file does.
- **Database on iOS:** only `KeychainPassphrase` names the Keychain, only `EncryptedDriver` names the C library `sqlcipher`, and no other SQLite is used or linked (`DatabaseRulesTest`).
- **C interop headers:** only `litertlm.def` names headers of the engine C library, and only three (`model_sync.h`, a downloader, is not one of them). `sqlcipher.def` of `:core:database` names only `sqlite3.h`, and there is no third `.def` file (`ModelRulesTest`).
- **Version of the engine and of SQLCipher:** `litertlm` and `sqlcipher` in `gradle/libs.versions.toml` are the versions for both platforms. A new one needs two new SHA-256 sums in `build-logic/convention/src/main/kotlin/IosLibraries.kt`, or the next build for iOS stops: the one of the archive, and the one over all files of the library. The second is what `find * -type f ! -name .DS_Store | xargs shasum -a 256 | LC_ALL=C sort | shasum -a 256` prints inside `CLiteRTLM.xcframework`, or inside `SQLCipher.xcframework` with only its two iOS slices. After a new engine run its benchmark, which also cancels a reply at early moments. After a new SQLCipher look at the flaws and the imports again (`docs/features/milestone-5-ios-app/security-report-part-4.md`).
- **iOS app and Xcode project:** the Xcode project is `iosApp/iosApp.xcodeproj`, and its Swift files are in `iosApp/iosApp/`. A new Swift file needs no line in the project file. A build phase runs `./gradlew :shared:embedAndSignAppleFrameworkForXcode :shared:embedEngineForXcode :shared:embedCipherForXcode`, so a build with Xcode counts as a Gradle command. The last two tasks copy the model engine and SQLCipher into the app. No Swift file names the engine library, opens a network connection, logs, or uses `openURL`, `Link` or `ShareLink`. No name goes into the project file, and no team, signing identity, provisioning profile, `get-task-allow`, `NSAppTransportSecurity`, `curl` or `wget` into it or into a `.plist`, `.xcconfig` or `.entitlements` file. `iosApp/Info.plist` holds one key, and the app takes no address from outside: no URL type and no `onOpenURL`. `IosProjectRulesTest`, `ModelRulesTest`, `NetworkRulesTest` and `DatabaseRulesTest` check these. The icon is `iosApp/iosApp/Assets.xcassets/AppIcon.appiconset/AppIcon.png`, 1024 x 1024 and without transparency, which no test checks. Example: `iosApp/iosApp/MotifApp.swift`.

## iOS pictures

- Each Android picture of a shared module has an iOS twin of the same name in `src/screenshots/iosSimulatorArm64/`, which `PictureRulesTest` checks.
- What both draw is a composable in `src/commonTest`, and the test in `src/iosTest` calls `iosPicture` of `IosPicture.ios.kt`.
- A dialog needs a `Box` of full size behind it there, or its picture is empty.
- A picture with a moving progress bar stops the clock with `stoppedAtMillis`, as in `feature/settings/impl/src/iosTest/.../AiModelsScreenScreenshotTest.kt`.
- A picture that iOS can't draw gets a reason in `PictureRulesTest`. Look at each new one beside its Android twin. Example: `core/designsystem/src/iosTest/.../theme/ColorThemeScreenshotTest.kt`.
