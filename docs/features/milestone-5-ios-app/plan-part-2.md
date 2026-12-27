# Milestone 5, part 2: two platforms, and the pure modules on iOS, plan

Status: Approved

Part 2 of `parts.md`. It completes AC-12. It shows AC-9 for the ten moved modules and AC-10 for the domain tests, before their part. No screen, no stored data and no behavior of the Android app changes.

## Gate G1: passed

Tried on 27 December 2026 in a throwaway Gradle project, outside the build of Motif. The outputs are in `evidence/part-2/gate-g1/`, with a `README.md` that names each file.

| Question | Answer |
|---|---|
| Does a module build for Android and iOS, and does its test run on the simulator, with AGP 9.5.3 and Xcode 27.3? | **Yes, with Kotlin 2.4.21,** the version of the project. Copies of `:core:model`, the three domain modules, `:core:testing` and one feature `api` module built for Android, `iosArm64` and `iosSimulatorArm64`. All 220 domain tests ran on the computer and on the simulator and passed. From scratch it took 19 seconds |
| Kotlin 2.5.0 | Passes too. Not needed |
| Warnings | AGP: none. Xcode: Kotlin 2.4.21 says "Maximum tested Xcode version: 26.4", and Kotlin 2.5.0 says 27.0. Both are below 27.3. Only the task `xcodeVersion` prints it. A normal build is silent |
| The framework and the app | `:shared` links for both iOS targets. An Xcode project that calls Gradle built, and the app started on the iPhone 18 Pro simulator and showed a text from shared code |
| The Android side with Kotlin 2.5.0 | Motif itself, with only the Kotlin version changed: `./gradlew check` passes with 1456 tests, and all 253 pictures are unchanged. So KSP 2.3.16, Room 3.0.3, the serialization plugin, Compose BOM 2026.12.00 and Roborazzi 1.82.0 go with both versions. The change was taken back |

What the probe found, and the plan now knows:

- **The tasks.** A shared module has `testAndroidHostTest` (computer) and `iosSimulatorArm64Test` (simulator). `check` runs both, and `checkKotlinAbi`. The simulator test needs no booted simulator. A shared module has **no task `test`**, so `./gradlew test` would skip its tests without a word.
- **The ABI check works in a shared module.** `updateKotlinAbi` writes `api/android/api.api` and `api/api.klib.api`. The Android dump is equal, byte for byte, to today's `api/api.api`. With a changed nav key, `check` fails for both. `explicitApi()` is not needed for it. It would ask for the word `public` on all 11 nav keys.
- **A pure Kotlin module can't depend on a shared module.** So the ten modules change their build in one pull request. No JVM target is needed: after the move, the only pure Kotlin module is `:architecture-tests`, and it depends on no module.
- **An Android library reads a shared module as before,** with `implementation(projects.domain.design)`.
- **A shared module compiles to Java 25 bytecode and SDK 37.0 by default.** The plugin has to set Java 11 and SDK 37.1, or the Android modules don't build. `compileSdkMinor` does not exist there. The block `compileSdk { version = release(37) { minorApiLevel = 1 } }` works.
- **Kotlin/Native refuses five things in the real code:** `@JvmInline` without its import (3 files), the Java class `Character` and `codePoints()` in `CollectionName.kt`, a comma in a test name (26 of the 220 names), `org.junit.Test` (1 file) and `String.format` (1 test). The requirements said that the domain has no `java.*` import. That is true, but `java.lang` needs no import.
- **Kotlin can't tell on iOS what kind of character an emoji is.** Its regular expressions know no category for a character above U+FFFF. With a shared form of the name check, 5 of the 8 good emoji names of `CollectionNameTest` were refused on the simulator. With one small function per platform, all 105 tests of `:domain:design` pass on both.
- **Test names in backticks work on the simulator,** with spaces, `-`, `'` and `_`. JUnit 4 does not exist there. `kotlin.test`, Turbine and `kotlinx-coroutines-test` work.
- **Konsist 0.18.1 reads the new folders.** It names the source set `commonMain` or `commonTest`, and `scopeFromProduction` leaves `commonTest` out.
- **A look ahead for part 5:** one composable compiled for iOS with Compose Multiplatform 1.13.0 and Kotlin 2.4.21. Nothing more was tried.

## Approach

- **Kotlin stays at 2.4.21.** The gate passes with it, and Kotlin 2.5.0 does not know Xcode 27.3 either. See decision 1.
- **No new library and no new plugin file.** The two plugins that a shared module needs are inside AGP and the Kotlin Gradle plugin, which the build already has. So `gradle/libs.versions.toml` does not change, and the release build of Android holds the same libraries. A test compares the list.
- **Moves and edits are apart.** One pull request moves the files and changes no line of them. It can do that because the modules get the Android target only at first, and there the Java classes still compile. The next pull request turns iOS on and makes the few edits that Kotlin/Native asks for.
- **Only what this part uses.** One new convention plugin, `motif.shared.library`. The Compose Multiplatform plugin, a shared Compose library and a shared feature `impl` have no user before part 5, so they wait for part 5. See decision 4.
- **`:shared` is small.** It makes the iOS framework and holds one function. The shell of the app moves there in part 5.
- **The rules can't go empty.** Each architecture rule that reads a path gets its new path, and the plan names the test that fails when a rule finds no file.

## Architecture

```mermaid
flowchart TD
    subgraph android ["Android only, as today"]
        App[":app"]
        Impl["feature impl, data, core:database, presentation core"]
    end
    subgraph sharedModules ["Shared: Android, iosArm64, iosSimulatorArm64 (changed)"]
        Api["five feature api modules, with two ABI dumps each"]
        Domain[":domain:design, :domain:generation, :domain:settings"]
        Testing[":core:testing"]
        Model[":core:model"]
    end
    subgraph ios ["iOS (new)"]
        Shared[":shared: the framework Shared, one function"]
        Xcode["iosApp/: the Xcode project, one Swift file"]
        Script["scripts/run_ios.sh"]
    end
    Build["build-logic (changed): motif.shared.library (new), motif.feature.api"]
    Rules["architecture-tests (changed): new paths, SharedCodeRulesTest (new)"]

    App --> Impl
    Impl --> Api
    Impl --> Domain
    Api --> Model
    Domain --> Model
    Testing --> Domain
    Shared --> Domain
    Shared --> Model
    Xcode --> Shared
    Script --> Xcode
    Build --> sharedModules
    Rules --> sharedModules
```

## Main flow

```mermaid
sequenceDiagram
    participant Developer
    participant Script as scripts/run_ios.sh
    participant Xcode as xcodebuild
    participant Gradle
    participant Simulator as iPhone 18 Pro simulator

    Developer->>Script: one command
    Script->>Xcode: build iosApp for the simulator
    Xcode->>Gradle: ./gradlew :shared:embedAndSignAppleFrameworkForXcode
    Gradle-->>Xcode: Shared.framework, with :core:model and :domain:design inside
    Xcode-->>Script: Motif.app
    Script->>Simulator: boot, install, launch dev.taiphuong.motif
    Simulator-->>Developer: one screen with a text from shared code

    alt a nav key changed and no new dump
        Developer->>Gradle: ./gradlew check
        Gradle-->>Developer: checkKotlinAbi fails, for the Android dump and for the iOS dump
    end
```

## Data and API

**The convention plugin** `build-logic/convention/src/main/kotlin/motif.shared.library.gradle.kts`. It applies `org.jetbrains.kotlin.multiplatform`, `com.android.kotlin.multiplatform.library` and the serialization plugin, as `motif.jvm.library` does today.

```kotlin
kotlin {
    android {
        namespace = motifNamespace()
        compileSdk { version = release(COMPILE_SDK) { minorApiLevel = COMPILE_SDK_MINOR } }
        minSdk = MIN_SDK
        withHostTest {}
        compilerOptions { jvmTarget.set(JvmTarget.JVM_11) }
    }
    iosArm64()
    iosSimulatorArm64()
}

tasks.register("test") { dependsOn("testAndroidHostTest") }
```

The three numbers become constants in `MotifBuild.kt`, and `configureAndroid()` reads them too. The two iOS lines come in pull request 2c.

**A module** then looks like this (`domain/design/build.gradle.kts`):

```kotlin
plugins {
    id("motif.shared.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.model)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.koin.core)
        }
        commonTest.dependencies {
            implementation(projects.core.testing)
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
```

**Folders.** `src/main/kotlin` becomes `src/commonMain/kotlin`, and `src/test/kotlin` becomes `src/commonTest/kotlin`. A file for one platform is in `src/androidMain/kotlin` or `src/iosMain/kotlin` and has the platform in its name: `CharacterCategory.android.kt`.

**The kind of a character,** in `:domain:design`:

```kotlin
internal expect fun categoryOf(wholeCharacter: String): CharCategory
```

`wholeCharacter` is one character of the name: one `Char`, or the two halves of a character above U+FFFF. On Android it is one line with `Character.getType`, the call of today. On iOS a single `Char` uses `Char.category` of Kotlin, and a pair asks the regular expressions of Foundation. `CollectionName.kt` keeps its rules and its public functions. It only names `CharCategory.FORMAT` in place of `Character.FORMAT`.

**The ABI dumps** of a feature `api` module: `feature/x/api/api/android/api.api` (today's file, moved) and `feature/x/api/api/api.klib.api` (new, for both iOS targets).

**`:shared`,** package `dev.taiphuong.motif.shared`, with iOS targets only and a static framework named `Shared`:

```kotlin
fun sharedCodeProof(): String
```

It returns one sentence with the number of color themes (`:core:model`) and the longest name of a collection (`:domain:design`). Swift calls it as `SharedCodeProofKt.sharedCodeProof()`. Part 5 replaces it with the shell.

**`iosApp/`:** `iosApp.xcodeproj/project.pbxproj` and `iosApp/MotifApp.swift`. Bundle id `dev.taiphuong.motif`, iOS 18.0, iPhone and iPad, no signing team. A build phase runs `./gradlew :shared:embedAndSignAppleFrameworkForXcode`. The probe's two files are in the evidence folder and work as they are.

**Commands,** new or changed:

| What | Command |
|---|---|
| Every check. From this part on it needs Xcode, runs the tests of the shared modules on the simulator too, and links the framework | `./gradlew check` |
| Tests on the computer only | `./gradlew test` |
| Tests of the shared modules on the iOS simulator only | `./gradlew iosSimulatorArm64Test` |
| Build the iOS app, install it and start it on the iPhone 18 Pro simulator | `scripts/run_ios.sh` |
| Run one test again | `./gradlew :domain:design:testAndroidHostTest --rerun` or `:domain:design:iosSimulatorArm64Test --rerun` |

## Behavior

- **`./gradlew test` keeps its meaning.** The plugin adds a task `test` to a shared module. Without it Gradle would run `test` in the Android modules and skip the shared ones silently.
- **`check` links the framework for the iPhone and for the simulator.** So code that compiles for the simulator only is found by `check`, and not later in Xcode.
- **The name check gives the same answers on Android.** Its Android function is the call of today. On iOS the kind of a character up to U+FFFF comes from a table inside Kotlin/Native, which is older than the one of the JDK. Only the kind of a character above U+FFFF comes from iOS. So the answer can differ for a character that was added to Unicode lately: U+0890 and U+0891, two visible Arabic money signs, are accepted on iOS and refused on Android.
- **A test name of a shared module has no comma.** The compiler says so: "Name contains illegal characters". No rule is needed.
- **`MainDispatcherRule` is for Android tests only.** It is a JUnit 4 rule, and the 11 test classes that use it are all in Android modules until part 5. It moves to `src/androidMain` of `:core:testing`.
- **Nothing is signed, and no file of Xcode holds a team or a name.**
- **The Xcode warning stays visible.** `kotlin.apple.xcodeCompatibility.nowarn` is not set.
- **Kotlin/Native keeps its compiler in `~/.konan`** (1.6 GB for Kotlin 2.4.21). Gradle downloads it at the first iOS build. The probe already did.
- **Simulator time counts as device time.** `check` boots no simulator. Only `scripts/run_ios.sh` does, and a subagent that ran it shuts the simulator down.

## Steps

One Opus 5.6 builder subagent per pull request, one at a time, in the worktree `.claude/worktrees/m5-part-2`. Each pull request is based on the branch below it, and only 2a targets `main`. `...` stands for `src/<source set>/kotlin/dev/taiphuong/motif/<module path>`. `evidence/` stands for `docs/features/milestone-5-ios-app/evidence/part-2/`.

How lines are counted: `git diff -M --stat` against the branch below. A file that was moved with `git mv` and has no changed line counts as 0. A file is never moved and edited in the same pull request. Files that a tool writes, the `api.klib.api` dumps and `project.pbxproj`, are named in the pull request and not counted. A pull request with more than about 600 other changed lines is split, and its report says so.

Rules for every builder and tester of this part:

- Read `.claude/rules/clean-code.md`, `.claude/rules/conventions.md` and `.claude/rules/preferences.md` first. No comments in code.
- A file changes only where this plan says. No other cleanup.
- One Gradle command at a time in the worktree, and never `./gradlew --stop` while another build runs: it stops every Gradle of the Mac. `xcodebuild` calls Gradle too.
- Temporary files go into `build/<role>-tmp/` of the worktree. Nothing is written or deleted outside the worktree, and never in the temp folder of the system. Gradle and Kotlin/Native keep their own caches in `~/.gradle` and `~/.konan`. No large test files.
- A Kotlin file that is saved as evidence ends in `.kt.txt`.
- A builder commits in the worktree and does not push. The main session reads the report, pushes the branch and opens the pull request. No attribution line in a commit or a pull request.
- A simulator is booted only for a step that needs it and shut down after it. An Android emulator is touched only by the subagent of step 29. On the `Pixel_10_Pro_XL` emulator, which holds the model file: no uninstall, no cleared data, no build with the fake key. No serial of a real device goes into a tracked file.
- A step that does not work as written: stop and report, with the output. Do not switch a test or a rule off, and record no picture again.

### Pull request 2a: `milestone-5/2a-plan`

- [x] 1. This plan.
      Files: `docs/features/milestone-5-ios-app/plan-part-2.md`

### Pull request 2b: `milestone-5/2b-shared-modules` (about 300 lines, and 111 moved files)

The ten modules become shared modules with the Android target only. Their files move and no line of them changes.

- [x] 2. `parts.md` says what this plan decided for part 2: Kotlin stays, and the Compose plugins come in part 5. The list of part 5 gets them.
      Files: `docs/features/milestone-5-ios-app/parts.md`
- [x] 3. The list of libraries of the release build, before any change.
      Files: `evidence/release-classpath-before.txt`
      Check: `./gradlew :app:dependencies --configuration releaseRuntimeClasspath`
- [x] 4. The plugin `motif.shared.library`, with the Android target only and the task `test`. `MotifBuild.kt` gets the three SDK numbers as constants, and `configureAndroid()` reads them. `motif.feature.api` applies the new plugin and keeps `abiValidation()` and its two libraries, now in `commonMain`.
      Files: `build-logic/convention/src/main/kotlin/motif.shared.library.gradle.kts` (new), `MotifBuild.kt`, `motif.feature.api.gradle.kts` (change)
- [x] 5. The ten build files apply the new plugin and name their libraries in `commonMain` and `commonTest`: `:core:model`, `:core:testing`, the three domain modules and the five feature `api` modules. `:core:testing` keeps JUnit for now.
      Files: `core/model/build.gradle.kts`, `core/testing/build.gradle.kts`, `domain/*/build.gradle.kts`, `feature/*/api/build.gradle.kts`
- [x] 6. The moves, with `git mv` and no changed line: `src/main` to `src/commonMain` in the ten modules (77 files), `src/test` to `src/commonTest` in the three domain modules (29 files), and `api/api.api` to `api/android/api.api` in the five `api` modules.
      Check: `git diff -M --stat` shows every one of the 111 files as a rename of 100%. `./gradlew checkKotlinAbi` passes with the moved dumps.
- [x] 7. The architecture rules get the new folders.
      - `ProductionFiles.kt`: a test folder is `test`, `test` with a variant, or a name that ends in `Test`, such as `commonTest`, `androidHostTest` and `iosSimulatorArm64Test`. The test of `NetworkRulesTest` about source folders gets these names, with `commonMain`, `androidMain` and `iosMain` as production (T-7).
      - `LayerRulesTest`: a file is a test when the name of its source set ends in `Test`, not only when it is `test`.
      - `CollectionRulesTest`, `NavigationRulesTest` and `ModelRulesTest`: the paths of `CollectionName.kt`, the two use cases, `CollectionNavKey.kt`, `ModelEngine.kt` and `ModelSession.kt`. The made-up paths in the tests of these rules get the new folder too.
      - `UseCaseRulesTest`: one more test, which fails when the rule finds no use case (T-8).
      Files: those six files in `architecture-tests/src/test/kotlin/dev/taiphuong/motif/architecture/`
      Check: `./gradlew :architecture-tests:test --rerun`
- [x] 8. The lines of `.claude/rules/conventions.md` that this pull request makes untrue: the rows of the domain, `api` and testing modules in the table, "Domain modules are pure Kotlin", the list of convention plugins, "Source folders", the reference feature paths, the line "ABI", and how one test is run again.
      Files: `.claude/rules/conventions.md`
- [x] 9. `./gradlew spotlessApply`, a look at what it changed, then `./gradlew check`. Then `./gradlew verifyRoborazziDebug --rerun` in its own call: 253 compared, 0 changed, 0 added. Then the list of step 3 again: the same libraries in the same versions, and `graphics-shapes` at 1.0.1 (T-11).
      Files: `evidence/release-classpath-after.txt`

### Pull request 2c: `milestone-5/2c-ios-targets` (about 350 lines, and five dumps that a tool writes)

iOS is turned on, and the code gets what Kotlin/Native asks for.

- [x] 10. The time of `./gradlew check --rerun-tasks` before this pull request, written down once.
      Files: `evidence/check-times.md`
- [x] 11. What Kotlin/Native refuses, while the build is still Android only, so each change is checked alone:
      - `import kotlin.jvm.JvmInline` in `DesignId.kt`, `CollectionId.kt` and `Model.kt`.
      - `AppearanceTest.kt` imports `kotlin.test.Test`. `ColorNamesTest.kt` builds its hex text without `String.format`.
      - The 26 test names with a comma lose it, or get "and" where the sentence needs it. Nothing else of a test changes. They are in `CollectionNameTest`, `ColorNamesTest`, `RecipeValidatorTest`, `BenchmarkSummaryTest`, `ModelSessionTest`, `RecipeParserTest`, `RecipePromptTest`, `ShortRecipeTest`, `GenerateRecipeTest` and `RunModelBenchmarkTest`.
      Check: `./gradlew :domain:design:test :domain:generation:test :domain:settings:test`: 220 tests, as before.
- [x] 12. The name check with one function per platform. `CollectionName.kt` walks the name by whole characters and asks `categoryOf`. The Android function is added here, the iOS function in step 14.
      Files: `domain/design/.../CollectionName.kt` (change), `CharacterCategory.kt` in `commonMain`, `CharacterCategory.android.kt` in `androidMain` (new)
      Check: `./gradlew :domain:design:testAndroidHostTest --rerun`: the 7 tests of `CollectionNameTest` pass without a changed line in them, except the two names of step 11 (T-9).
- [x] 13. `MainDispatcherRule.kt` moves to `src/androidMain` of `:core:testing` with `git mv`, and JUnit becomes a library of `androidMain` there.
      Files: `core/testing/build.gradle.kts`, the moved file
      Check: `./gradlew testDebugUnitTest`
- [x] 14. iOS on: `iosArm64()` and `iosSimulatorArm64()` in `motif.shared.library`, and `CharacterCategory.ios.kt`.
      Files: `motif.shared.library.gradle.kts`, `domain/design/src/iosMain/.../CharacterCategory.ios.kt` (new)
      Check: `./gradlew iosSimulatorArm64Test`: 220 tests on the simulator, no failure (T-3).
- [x] 15. The iOS dumps of the five `api` modules, written by `./gradlew updateKotlinAbi`. The five Android dumps must not change.
      Files: `feature/*/api/api/api.klib.api` (new)
      Check: `git status` shows five new files and no changed one. Then `./gradlew checkKotlinAbi` in its own call.
- [x] 16. AC-12, shown once: `CollectionNavKey` gets a second parameter, `./gradlew :feature:library:api:check` fails and names the Android dump and the iOS dump, and the change is taken back (T-1).
      Files: `evidence/abi-check-fails.txt`
- [x] 17. The rule of AC-9 for the moved modules. Every production file of `:core:model`, a domain module and a feature `api` module is in `src/commonMain`, or its name ends in `.android.kt` or `.ios.kt` and it is in the folder of that platform. The build file of each of the ten modules applies `motif.shared.library` or `motif.feature.api`. A second test gives the rule a made-up use case in `src/androidMain` and a build file with `motif.jvm.library`, and both are found (T-4).
      Files: `architecture-tests/.../SharedCodeRulesTest.kt` (new)
      Check: `./gradlew :architecture-tests:test --rerun`
- [x] 18. The lines of `.claude/rules/conventions.md` that this pull request makes untrue: the commands (`check` needs Xcode, `test`, `iosSimulatorArm64Test`, the two tasks to run one test again), "Unit" (no JUnit import and no comma in a test of a shared module), the two dumps in "ABI", and a new line "Code for one platform" with `CharacterCategory.android.kt` as the example.
      Files: `.claude/rules/conventions.md`
- [x] 19. `./gradlew spotlessApply`, a look at what it changed, then `./gradlew check`, with its time in `evidence/check-times.md`. Then `./gradlew verifyRoborazziDebug --rerun` in its own call: 253 compared, 0 changed, 0 added.

### Pull request 2d: `milestone-5/2d-ios-app` (about 200 lines, and the project file of Xcode)

- [x] 20. The module `:shared` with `sharedCodeProof()`. Its `check` links the debug framework for `iosArm64` and for `iosSimulatorArm64`.
      Files: `settings.gradle.kts`, `shared/build.gradle.kts`, `shared/src/iosMain/kotlin/dev/taiphuong/motif/shared/SharedCodeProof.kt` (new)
      Check: `./gradlew :shared:check` (T-5)
- [x] 21. The Xcode project, from the two files of the probe. `.gitignore` gets the user files of Xcode.
      Files: `iosApp/iosApp.xcodeproj/project.pbxproj`, `iosApp/iosApp/MotifApp.swift` (new), `.gitignore`
      Check: `xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -configuration Debug -destination 'platform=iOS Simulator,name=iPhone 18 Pro' -derivedDataPath iosApp/build build` ends with "BUILD SUCCEEDED". `git status` shows no file that Xcode wrote.
- [x] 22. The one command. It builds as step 21, boots the simulator when it is off, installs the app and starts it. The name of the simulator is its one argument, with `iPhone 18 Pro` when none is given.
      Files: `scripts/run_ios.sh` (new)
- [x] 23. By the builder, on the simulator: `scripts/run_ios.sh`, one picture of the screen, which is looked at once, then the simulator is shut down (T-6).
      Files: `evidence/ios-app.png`, `evidence/ios-app.md`
- [x] 24. `SharedCodeRulesTest` also holds that `:shared` is the only module that makes a framework. `.claude/rules/conventions.md`: the row of `:shared` in the table, the commands for iOS, and where the Xcode project is.
      Files: `architecture-tests/.../SharedCodeRulesTest.kt`, `.claude/rules/conventions.md`
- [x] 25. `./gradlew spotlessApply`, a look at what it changed, then `./gradlew check`. Then `./gradlew verifyRoborazziDebug --rerun` in its own call: 253 compared, 0 changed, 0 added.

### Pull request 2e: `milestone-5/2e-part-2-reports`

- [x] 26. The docs say what was built, with the final numbers, before a tester starts.
      - `docs/motif.md`: in "Still open", the line about Kotlin (2.4.21 stays, what the gate showed, and that gate G2 looks again) and the line about the `api` modules (shared modules now, the ABI check works there). The row "Platform" stays until part 5.
      - `docs/project-overview.md`: the module map with `:shared` and the shared modules, the tech table (Kotlin Multiplatform, Kotlin/Native, Xcode, the ABI check for two targets), the test table with the simulator runs, where to find things, and in "Known gaps": Kotlin and the Xcode warning, `graphics-shapes` (still 1.0.1, and the question comes back in part 5), the `api` modules, the Unicode tables of iOS in the name check, and that `check` needs Xcode.
      Files: those two files
- [x] 27. The release build once: `./gradlew assembleRelease`, and the size of its APK beside the one of part 1 (T-12).
      Files: `evidence/release-build.md`
- [x] 28. Every check again from scratch on the last commit, with its output in `evidence/end-of-part/`: `./gradlew check --rerun-tasks` with its result files, `./gradlew verifyRoborazziDebug --rerun`, `./gradlew assembleRelease`, `python3 -m unittest discover -s scripts -p "test_*.py"`, `scripts/run_ios.sh`, and a search for `parametersOf` and for a new Koin definition in the diff of the part (T-10, T-13).
- [x] 29. By a device subagent, with your OK: the thirteen flows, each once, on the emulators that `conventions.md` names for them, with the builds as in part 1 (T-14).
      Files: `evidence/flows/`
- [x] 30. The security report, by a new Opus 5.6 agent. It covers at least: the libraries of the framework, asked at osv.dev, and the changes of the Android list if step 9 found any; the build phase of Xcode that runs Gradle, with the script sandbox off; what the Xcode project holds (no team, no name, no key, no entitlement, no network use); what `.gitignore` keeps out; and the new function per platform in the name check.
      Files: `security-report-part-2.md`
- [x] 31. The test report, by a new Opus 5.6 agent, after the security report.
      Files: `test-report-part-2.md`
- [x] 32. Fix rounds, if a report asks for one. Then step 28 again.
- [x] 33. The ticks of this plan and the status of part 2 in `parts.md`.

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-12 | manual, one run | Given a nav key with a new parameter and no new dump, when `./gradlew :feature:library:api:check` runs, then `checkKotlinAbi` fails for the Android dump and for the iOS dump | `evidence/abi-check-fails.txt` |
| T-2 | AC-12 | build | Given the last commit, when `./gradlew check` runs from scratch, then `checkKotlinAbi` runs in each of the five `api` modules | `evidence/end-of-part/` |
| T-3 | AC-10, early | unit, both platforms | Given the 220 tests of the three domain modules, when `./gradlew check` runs, then each runs in `testAndroidHostTest` and in `iosSimulatorArm64Test`, and passes | `domain/*/src/commonTest/` |
| T-4 | AC-9, early | architecture | Given the ten moved modules, when the rule runs, then every production file is shared or named for its platform, and every build file applies a shared plugin. A made-up file and build file that break it are found | `architecture-tests/.../SharedCodeRulesTest.kt` |
| T-5 | AC-9, early | build | Given `:shared`, when `./gradlew check` runs, then the framework links for `iosArm64` and for `iosSimulatorArm64` | `evidence/end-of-part/` |
| T-6 | Goal of the part | manual, one simulator run | Given the iPhone 18 Pro simulator, when `scripts/run_ios.sh` runs, then the app starts and shows the text of `sharedCodeProof()` | `evidence/ios-app.png` |
| T-7 | Rules keep reading | architecture | Given paths in `commonMain`, `androidMain`, `iosMain`, `commonTest`, `androidHostTest` and `iosSimulatorArm64Test`, when the rule sorts them, then the first three are production and the last three are not | `architecture-tests/.../NetworkRulesTest.kt` |
| T-8 | Rules keep reading | architecture | Given the code, when the rules run, then they find the use cases, `CollectionName.kt`, `CollectionNavKey.kt` and the two engine files at their new paths | `UseCaseRulesTest.kt`, `CollectionRulesTest.kt`, `NavigationRulesTest.kt`, `ModelRulesTest.kt` |
| T-9 | Android stays whole | unit, both platforms | Given the names of `CollectionNameTest`, with invisible characters and with emoji that are glued from several, when the name check runs, then each answer is as before, on the computer and on the simulator | `domain/design/src/commonTest/.../CollectionNameTest.kt` |
| T-10 | AC-1, early | all | Given the last commit, when `./gradlew check --rerun-tasks` and `./gradlew verifyRoborazziDebug --rerun` run, then all pass, and the 253 pictures match their baselines | `evidence/end-of-part/` |
| T-11 | Android stays whole | manual | Given the release build before and after the part, when their lists of libraries are compared, then the libraries and versions are the same, and `graphics-shapes` is 1.0.1 | `evidence/release-classpath-*.txt` |
| T-12 | AC-6, early | manual | Given the release build, when its APK is measured, then the size is written down beside the one of part 1 | `evidence/release-build.md` |
| T-13 | Every part, security report of part 1 | manual | Given the diff of the part, when it is searched, then no `parametersOf` and no Koin definition is new | `evidence/end-of-part/` |
| T-14 | AC-2, early | e2e | Given the last commit, when the thirteen flows run on the Android emulators, then all pass | `.maestro/` |
| T-15 | Commands | build | Given the last commit, when `./gradlew test` runs, then `testAndroidHostTest` of the three domain modules is among its tasks | `evidence/end-of-part/` |

No frame times are measured. This part draws nothing. The start time on the vivo is not measured either: no code of the Android app changes.

The last pull request runs from scratch: every unit, screenshot and architecture test on the computer, the 220 domain tests on the simulator, the ABI check, the link of the framework, the release build, the Python tests, the iOS app on the simulator, and the thirteen Android flows.

## Rules that read a path or a folder

| Rule | What happens after the move, without a change | In this plan |
|---|---|---|
| `ProductionFiles.kt`, read by 8 rule files | `commonTest` counts as production. Loud: `ModelRulesTest` finds `FakeModelEngine` in the tests | Step 7, T-7 |
| `LayerRulesTest`, domain imports | Loud: the tests of the domain import `:core:testing`, and their source set is not `test` any more | Step 7. Konsist fails on an empty list here |
| `UseCaseRulesTest` | **Silent.** It allows an empty list (`strict = false`). The probe shows that Konsist still finds the ten use cases | Step 7, T-8: a test that fails on an empty list |
| `CollectionRulesTest` | Loud: its first test reads `CollectionName.kt` by its path | Step 7, T-8 |
| `NavigationRulesTest`, nav keys | Loud: one test reads `CollectionNavKey.kt` by its path. Without that test the rule would pass with no key | Step 7, T-8 |
| `ModelRulesTest`, who names the engine | Loud: `ModelEngine.kt` and `ModelSession.kt` are on a list by their paths | Step 7, T-8 |
| `DefinitionRulesTest`, `InjectionRulesTest` | They read `ProductionFiles.kt` and file names. A domain module file keeps its name | Covered by T-7 |
| `ModuleRulesTest`, `ViewModelRulesTest`, `DetailRulesTest`, `GlassRulesTest`, `RenderRulesTest`, `TypographyRulesTest` | They read packages through Konsist, which reads the new folders (probe) | Nothing |
| `VisibilityRulesTest`, `DatabaseRulesTest`, `PaneRulesTest`, `ExperimentalRulesTest`, `NetworkRulesTest` (its own paths) | Their modules do not move in this part | Nothing. Parts 3 to 6 |
| `GradleRulesTest` | It reads every `build.gradle.kts` and `build-logic`. `api(` inside `commonMain.dependencies` is still found | Nothing |
| `architecture-tests/build.gradle.kts`, the inputs of the rules | `**/*.kt` holds the new folders | Nothing. Swift files come with the Swift rules of part 3 |

## Points of earlier reports

| Point | From | In this plan |
|---|---|---|
| Part 2: ask OSV again when Compose Multiplatform and new versions come in | Security report of part 1 | Compose Multiplatform does not come in this part, and no version changes. Steps 3 and 9 prove it for Android. Step 30 asks OSV for the libraries of the iOS framework, which are new as iOS files. The point goes on to part 5 (step 2) |
| Every part: parameters for Koin only with a type of their own | Security report of part 1 | No definition and no parameter is new. Step 28 searches for it (T-13) |
| Each part: compare the pictures with `--rerun` | Test report of part 1 | Steps 9, 19, 25 and 28 |
| The developer decides about AC-5 | Test report of part 1 | Not in this part. It stays for part 8, as the plan of part 1 says |
| Parts 4, 5, 7 and 8 | Both reports | Not in this part |
| Two rules of `parts.md`: Android stays whole, and a gate comes first | `parts.md` | T-10, T-11, T-14, and "Gate G1" above |

## Decisions to check

1. **Kotlin stays at 2.4.21.** The requirements say "2.5.0, when G1 needs it", and G1 does not need it. Kotlin 2.5.0 knows Xcode up to 27.0, so it warns about 27.3 too. It would change the compiler of every Android module for no shown gain. The other way: go to 2.5.0 now, in the smallest part, because parts 3 and 5 lean harder on Kotlin/Native. The probe shows that the Android side passes with it. Recommended: stay, and look again at gate G2.
2. **The name check gets one function per platform,** and the iOS one calls Foundation. So a domain module has a file with an `import platform.Foundation`. The rule "domain is pure Kotlin" becomes "the shared folder of a domain module is pure Kotlin". Two other ways were not taken. A shared form with regular expressions fails on iOS for emoji (shown). A table of our own for the characters above U+FFFF would be a copy of Unicode that nobody updates. Recommended: the function per platform.
3. **A test name of a shared module has no comma.** 26 names change now. 156 more names in Android modules have a comma, and they change in the part that moves their module. The 21 names in `:architecture-tests` keep it, because that module never runs on iOS. The other way is one pull request that renames all 182 now. Recommended: with their module, so each part stays small.
4. **The Compose Multiplatform plugin, a shared Compose library and a shared feature `impl` wait for part 5.** `parts.md` lists them for part 2, but no module of part 2 uses them. A plugin without a user can't be tried. So `graphics-shapes` and the question of AC-1 are not touched here.
5. **No `explicitApi()`.** AC-12 asks for the ABI check, which works without it.
6. **`./gradlew check` needs Xcode from this part on,** as the requirements say, and it links the framework for the iPhone too. From scratch the probe needed 19 seconds for the shared modules. Step 19 writes down the real time.
7. **`./gradlew test` stays "on the computer",** through a task `test` in the plugin. The other way is to change the command in `conventions.md` to `./gradlew allTests`.
8. **`:shared` has iOS targets only, and its own build file without a convention plugin.** It has one user. Part 5 gives it the Android target and the shell.
9. **The iOS app shows one sentence from `:core:model` and `:domain:design`.** It is there to prove the link, and part 5 deletes it.
10. **The Xcode project is written by hand,** from the file that the probe built. Xcode itself was not opened. It uses the folder form of Xcode 16 and later, so a new Swift file needs no line in the project file.
11. **`scripts/run_ios.sh` is a shell script.** The other scripts are Python. It has four calls and no logic.
12. **`MainDispatcherRule` stays a JUnit 4 rule, for Android.** Part 5 decides what the shared ViewModel tests use.
13. **`motif.jvm.library` stays,** for `:architecture-tests` only.
14. **All thirteen Android flows run at the end,** as `preferences.md` asks for the last pull request of a part, although no Android code changes.
15. **`conventions.md` changes in the pull request that changes the code,** as in part 1.

## Needs approval

- **Two plugins that the build already holds but never applied:** `org.jetbrains.kotlin.multiplatform` (inside the Kotlin Gradle plugin 2.4.21) and `com.android.kotlin.multiplatform.library` (inside AGP 9.5.3). No entry in `gradle/libs.versions.toml` is new.
- **The Kotlin/Native compiler,** which Gradle downloads from JetBrains into `~/.konan`: 1.6 GB for Kotlin 2.4.21. The probe already downloaded it, and the one of 2.5.0 beside it (2.6 GB together). The 2.5.0 one can be deleted.
- **The iOS files of libraries that the project already has,** from Maven Central and Google: Koin core, coroutines, serialization, Navigation 3 runtime, Turbine and `kotlin-test`, in the same versions.
- **Changes of the build:** the new convention plugin, the changed `motif.feature.api`, the ten build files, the new module `:shared`, and `check` that needs Xcode.
- **The new folder `iosApp/`** with an Xcode project. Its build phase runs Gradle, with the script sandbox of Xcode off for it (`ENABLE_USER_SCRIPT_SANDBOXING = NO`), because Gradle writes outside the folder that the sandbox allows.
- **A change of security logic:** `CollectionName.kt` and its new function per platform.
- **26 changed test names.**
- **Changes of `.claude/rules/conventions.md`** in 2b, 2c and 2d.
- **The iPhone 18 Pro simulator,** booted by a subagent in steps 23 and 28 and shut down after.
- **Two Android emulators,** started by a subagent in step 29, with the rules of part 1.
- Nothing else. No change of the database, of a stored file, of a screen or of a nav key.

## Risks

| Risk | What we do |
|---|---|
| Kotlin 2.4.21 was not tested with Xcode 27.3 by JetBrains | The gate ran the real domain code and its 220 tests on it. A failure in a later step: stop and report. Kotlin 2.5.0 is the second try, with your OK, and the probe shows that it builds |
| The precompiled plugin does not compile as the probe's build files did | Step 4 is the first step of code. The build files of the probe are in `evidence/part-2/gate-g1/probe-files/`. Stop and report |
| A moved file is changed by mistake, and the review does not see it | Step 6 checks that every move is a rename of 100% |
| The Android dump changes when iOS comes in | Step 15 checks that only five files are new. In the probe the dump stayed equal |
| The name check answers differently on Android | Its Android function is today's call, and `CollectionNameTest` runs unchanged (T-9) |
| The name check answers differently on iOS for a character that the tests do not hold | Written into "Known gaps" (step 26). The security tester looks at it (step 30) |
| `check` gets much slower | Steps 10 and 19 write both times down. More than twice as long: report before 2d starts |
| A rule goes empty without a word | The table "Rules that read a path or a folder", T-7 and T-8 |
| `xcodebuild` and a Gradle of the builder run at the same time | The rule "one Gradle command at a time" names `xcodebuild` |
| Xcode writes user files into the project folder | Step 21 checks `git status` after a build. The probe's build wrote none |
| The first link on a machine prints some hundred lines "warning: could not open ... stdlib-per-file-cache" | Seen in the probe, once, with a passing build. Noted in the evidence. If it comes with a failure: stop and report |
| A flow fails on the emulator for a reason of the emulator | One retry, then stop and report |

## Changes to the plan

- **27 December 2026, the review.** You approved the plan with every recommendation: Kotlin stays at 2.4.21, the name check gets one function per platform, and all thirteen flows run at the end. The count of test names with a comma is corrected: 156 in Android modules and 21 in `:architecture-tests`, not 177 in Android modules.
- **27 December 2026, pull request 2b, one more file in step 7.** `scripts/blind_comparison.py` reads `BenchmarkCases.kt` of `:domain:generation` by its path. The plan did not name it. It got the new folder, because 10 of the 36 Python tests failed without it.
- **27 December 2026, pull request 2b, the order of the commits.** The build files alone do not build without the moves, and the moves alone do not build without the build files. So `motif.shared.library` read the old folders too, in the one commit between them. The commit after the moves took that out.
- **27 December 2026, pull request 2b, two fixes after the review.** `motif.jvm.library.gradle.kts` loses three comments, because only `:architecture-tests` uses it now, and the rule for use cases in `UseCaseRulesTest` no longer allows an empty list.
- **27 December 2026, pull request 2c, steps 14 and 15 in one commit.** With iOS on and without the iOS dumps, `checkKotlinAbi` fails.
- **27 December 2026, pull request 2c, a stale class after step 13.** The incremental Kotlin compiler lost `MainDispatcherRule` when its file moved between two source folders of `:core:testing`, and the Android tests did not compile. `./gradlew :core:testing:compileAndroidMain --rerun` once made it right, and no file changed for it. A build from scratch does not have the problem.
- **27 December 2026, pull request 2c, the lines "could not open ... stdlib-per-file-cache".** They come at every link from scratch and not only at the first one on a machine. The build passes.
- **27 December 2026, pull request 2c, what `check` compiles for the iPhone.** Without the framework it compiles only `:core:model` and the five `api` modules for `iosArm64`. The framework of step 20 adds `:domain:design`. `:domain:generation`, `:domain:settings` and `:core:testing` are compiled for the simulator only. All ten passed `./gradlew compileKotlinIosArm64` once in this pull request.
- **27 December 2026, pull request 2d, `check` compiles all ten shared modules for the iPhone.** The framework holds only `:core:model` and `:domain:design`, so `check` never compiled `:domain:generation`, `:domain:settings` and `:core:testing` for `iosArm64`. Now `check` depends on `compileKotlinIosArm64` in `motif.shared.library`. `./gradlew check --rerun-tasks` takes 96.5 seconds, with the framework, instead of 93.0.
- **27 December 2026, fix round 1, after the security report.** `CollectionNameTest` has four more names with invisible characters above U+FFFF, so T-9 has these four lines now. Without them, a broken iOS function passed all tests of `CollectionNameTest`. The documents say which table each kind of a character comes from on iOS, and `parts.md` has the points for parts 3 and 6. `./gradlew check --rerun-tasks` and the comparison of the pictures ran again on commit `e51e42d`. The release build, the flows, the Python tests and the iOS app did not, because only this test and documents changed after them.
- **27 December 2026, the test report, the release build of step 28.** It was not from scratch: 135 of its 747 tasks came from the cache, and 162 were up to date. `./gradlew check --rerun-tasks` did run from scratch.
