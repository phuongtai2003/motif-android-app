# Milestone 4, part 6: the final test and the docs plan

Status: Approved

Approved by the developer on 27 December 2026, together with every point of "Needs approval".

Part 6 of `parts.md`, in five stacked pull requests: 6a to 6e. It is the last part of the milestone. It completes AC-8 and AC-40 to AC-44 of `requirements.md`, and the new AC-51.

`parts.md` planned no new code for this part. On 27 December 2026 the developer asked for three extras (decision 49): a collection name refuses invisible characters, `shuffle.yaml` checks that Shuffle changed something, and `appearance.yaml` sets its default picks itself. So the part has one small change of production code and two changed flows before the docs and the final test.

Written at commit `e0c7120` on 27 December 2026. Kotlin code follows `.claude/rules/clean-code.md`, `conventions.md` and `preferences.md`.

## Approach

- **The code change first, then the flows, then the docs, then the final test.** So the docs describe the code as it ends, and the final test runs on the last commit with code.
- **The name rule is one more case of `checkCollectionName`.** The function, its result type and both use cases stay as they are. The enum of problems gets one value, and the name dialog one text. No new class and no change of the database.
- **Each flow gets the smallest change that closes its gap.** No new flow file.
- **The final test follows the testing budget** of `preferences.md`: every automatic test again from scratch, every flow once, one run for each check on the phone, and a carry-over rule for the criteria that an earlier part proved.
- **The phone is used once, without an uninstall.** The release build is signed again with the debug key of this Mac and goes over the debug build that is on the vivo (decision 47). The model files and the data of the app stay.
- **The key with StrongBox is read by a test copy** of the debug build with one log line, which is never committed (decision 48).

## Architecture

The name rule. Only the two marked parts change.

```mermaid
flowchart LR
    dialog["CollectionNameDialog<br/>changed: one more error text"]
    viewModel["ViewModels of Collections,<br/>a collection and the sheet"]
    useCase["CreateCollection<br/>RenameCollection"]
    check["checkCollectionName<br/>changed: refuses invisible characters"]
    repository["CollectionRepository"]

    dialog --> viewModel --> useCase --> check
    useCase -->|Good| repository
    useCase -->|NameRefused| viewModel
```

## Main flow

The final test, pull request 6e. A name in a box is who does the step.

```mermaid
sequenceDiagram
    participant D as Developer
    participant P as Planner (this session)
    participant R as Runner (Opus)
    participant S as Security tester (Opus)
    participant T as Tester (Opus)

    P->>R: last commit of 6d
    R->>R: check, pictures, release build, Python tests
    R->>R: 2 flows on emulator-5554, 11 on Motif_No_Model
    R-->>P: outputs in evidence/
    alt a check or a flow fails after one retry
        P-->>D: stop and report
    end
    P->>D: asks for the vivo
    D-->>P: connected and unlocked
    P->>P: 4 installs, start times, frame times, key probe
    D-->>P: one tap for each install
    P->>S: evidence of the phone and the code
    S-->>P: security-report.md
    P->>T: every evidence file and the security report
    T-->>P: test-report.md
    P->>P: numbers into the docs, the tick when both say ready
```

## Data and API

```kotlin
// :domain:design, CollectionName.kt (change)
enum class CollectionNameProblem { EMPTY, INVISIBLE_CHARACTER, TOO_LONG, TAKEN }

fun checkCollectionName(typedName: String, otherNames: List<String>): CollectionNameCheck   // signature unchanged

private fun String.hasInvisibleCharacter(): Boolean
```

```xml
<!-- :feature:library:impl, strings.xml (new) -->
<string name="library_name_invisible">This name has an invisible character.</string>
```

No nav key, no `api` module, no table and no build file changes.

## Behavior

**The name rule (6a, AC-51):**

- The name is trimmed first, as today. Then the checks run in this order: empty, invisible character, too long, taken.
- **Invisible** is a code point of one of these Unicode kinds: control (Cc), format (Cf), line separator (Zl), paragraph separator (Zp), or half of a surrogate pair. This covers the zero width space, the zero width joiners, the marks and overrides for the writing direction, the soft hyphen, the byte order mark and a tab.
- **One exception: the joiner U+200D that glues emoji,** such as 👩‍💻 and 🏳️‍🌈. It is allowed when the code point before it is a symbol (So), a modifier symbol (Sk, the kind of the skin tones and of signs such as ^) or the emoji selector U+FE0F, and the code point after it is a symbol (So) or, since the second fix round, the arrow U+2194 (decision 52). Anywhere else it is refused, also between two letters. The rule reads the Unicode kind, so it does not know whether a symbol is an emoji (decision 50).
- The rule reads code points, not Kotlin characters, so an emoji outside the basic plane is one character for it.
- The rule holds for a new collection and for a rename, because both go through `checkCollectionName`.
- A stored name is never checked again. A name with an invisible character that was stored before stays, and shows as before. A rename of it to the same text is refused.
- The dialog needs no new logic. Its button is on for a name of one zero width space, because that is not a blank for Kotlin. A tap then shows the new text in the error line.
- **Not covered:** a letter that draws nothing, such as the Hangul filler U+3164 or the blank Braille pattern U+2800, and a name of only a selector or an accent. Unicode counts them as letters, symbols or marks. They go to the known gaps.

**The shuffle flow (6b):**

- Before the first tap on Shuffle the flow reads the prompt of "Tidal Glass". After the tap it reads it again, and fails when both are equal.
- Only "Colors" is locked at that moment. So a shuffle changes at least the words about corners, blur, spacing or font. Two equal prompts by chance are not likely enough to plan for.
- Every check of today stays.

**The appearance flow (6c):**

- At its start the flow taps System, "Lime Soda" for light mode and "Lime Soda" for dark mode, and then checks them. Today it only checks them, and fails on a device with other picks.
- It still ends with the default picks. So a run on a device with own picks replaces them. The header of the flow and the row in `conventions.md` say so. On `emulator-5554` the picks are written down before a run and put back after it, as before.

**The docs (6d):**

- They describe the code at the end of 6c. A number that the final test measures is written in 6e, not before.

**The final test (6e), by the testing budget:**

- **Run again from scratch,** on the last commit of 6d: `./gradlew check --rerun-tasks`, `./gradlew verifyRoborazziDebug` in its own call, `./gradlew :app:assembleRelease --rerun-tasks`, and the tests of the Python scripts. The four outputs are saved at once. A later commit that changes code means that they run again.
- **Each flow once.** The two flows that need the test screen run with the debug build on `emulator-5554`. The eleven others run with the release build on `Motif_No_Model`, where R8 works on them.
- **Tested new:** AC-8, AC-40 to AC-44 and AC-51.
- **Carried over:** every other criterion keeps the result of the part that proved it, when one of these holds, and the report says which. (a) It was judged on pictures, their baseline files did not change since the commit of that report, and they match now. (b) The source files it rests on did not change since that commit (`git log <commit>..HEAD -- <files>` is empty). (c) They changed, and one line says why the change can't touch the criterion. When none holds, the criterion is tested again at the cheapest level that proves it.
- **A failed run:** one retry, then stop and report.

**The phone, one block, by the planner with the developer:**

Maestro does not work on the vivo, so every step uses `adb` and the scripts of the project. Every install needs a tap on the phone. No uninstall, no clear, no change of Wi-Fi or airplane mode, and the screen is never turned off.

1. **Read the state.** The installed build and its signature, the sizes of the model files, that no database exists yet, the Android version, and whether Android names the feature `android.hardware.strongbox_keystore`.
2. **Build the two extra APK files in a scratch worktree,** never in the project folder: the release build of `3e38494`, the last commit before the database, and the test copy of the debug build of the last commit. Sign the two release builds with the debug key.
3. **Before:** install the release build of `3e38494` (tap 1). One start that is not counted, then six cold starts with `am force-stop` and `am start -W`, as in part 1.
4. **After:** install the release build of the last commit (tap 2). Its first start makes the key and the database, and its time is written down by itself. Then six cold starts.
5. **Frame times** on that build, each once: `scripts/frame_times.py feed`, and `scripts/frame_times.py slider` with "Blur" of "Tidal Glass". The goal is 90% of the frames within 32 ms.
6. **The key:** install the test copy (tap 3) and start it. Its log line gives the security level of the key that the release build made. With `run-as`: the first 16 bytes of the database file, and the list of its folder. The screen shows Feed with the sample designs.
7. **Put the phone back:** install the debug build of the last commit (tap 4). The model files have the sizes of step 1.

**The test copy.** Three lines in `KeystorePassphraseCipher.unseal` of the scratch worktree read `KeyInfo.securityLevel` of the stored key and write it to the log with the tag `MotifKeyProbe`. The evidence holds the diff, the SHA-256 of the APK and the log line. The worktree is removed afterwards, and `git status` of the project folder is clean before and after.

**If the vivo has no StrongBox,** the probe shows the trusted environment. The report then says that the fallback ran on a real phone, and the path with StrongBox stays a known gap. No criterion fails by it: AC-3 is about the code.

**What the phone has afterwards:** the debug build of the last commit in place of the one of Milestone 3, the two model files as before, and new: the encrypted database with the ten sample designs and its key.

## Steps

One Opus 5.6 builder for each pull request, in the project folder, one at a time. Each pull request has the branch below it as its base. Only 6a has `main`. Every pull request ends with `./gradlew check` passing and leaves the app working.

`...` stands for `src/main/kotlin/dev/taiphuong/motif/<module path>`, and `test/...` for the same path under `src/test/kotlin`. `evidence/` stands for `docs/features/milestone-4-library/evidence/part-6/`.

Rules for every builder and tester of this part:

- Read `.claude/rules/clean-code.md`, `conventions.md` and `preferences.md` first, and follow them. No comments in code. Reread the diff before the end.
- A pull request that grows past about 600 changed lines is split. Stop and say where.
- One Gradle command at a time in the project folder. A rerun of unit tests uses `testDebugUnitTest --rerun`, or `test --rerun` in a pure Kotlin module, with one `--rerun` after each task.
- Temporary files stay inside the project folder, in `build/<role>-tmp/`, never in the system temp folder. No delete outside the project folder. No large probe files.
- Every `adb` and `maestro` call names its emulator. Never an uninstall, a clear or a build signed with the fake key on `emulator-5554`. Every uninstall, clear and release install on `emulator-5556` comes after `adb -s emulator-5556 emu avd name` answered `Motif_No_Model`.
- Only the planner uses the vivo. No serial number of a real device in a tracked file.
- Commits and pull requests have no attribution lines.
- A failed run gets one retry. Then stop and report.

### Pull request 6a: `milestone-4/6a-name-rule`

- [x] 1. The documents of this plan go in as the first commit: this file, `requirements.md` (decisions 46 to 49, AC-51, and the answer about the vivo under "Open questions") and `parts.md` (the pull requests of part 6, and #186 for 5j).
      Files: `docs/features/milestone-4-library/plan-part-6.md` (new), `requirements.md`, `parts.md` (change)
      Check: `git diff --stat` shows only these three files
- [x] 2. `checkCollectionName` refuses a name with an invisible character, by the rules of "Behavior" (AC-51). The two use cases need no change: one new test each shows that such a name writes nothing.
      Files: `domain/design/.../CollectionName.kt` (change), `domain/design/test/.../CollectionNameTest.kt`, `domain/design/test/.../usecase/CreateCollectionTest.kt`, `domain/design/test/.../usecase/RenameCollectionTest.kt` (change)
      Check: T-1, T-2. `./gradlew :domain:design:test --rerun`
- [x] 3. The name dialog shows "This name has an invisible character." for the new problem (AC-51). No new picture: the error line looks as it does for the other problems.
      Files: `feature/library/impl/src/main/res/values/strings.xml`, `feature/library/impl/.../CollectionNameDialog.kt`, `feature/library/impl/test/.../CollectionNameDialogTest.kt` (change)
      Check: T-3. `./gradlew :feature:library:impl:testDebugUnitTest --rerun`
- [x] 4. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull request 6b: `milestone-4/6b-shuffle-flow`

- [x] 5. `shuffle.yaml` reads the prompt before and after the first tap on Shuffle and fails when both are equal. The header of the flow, its row in `conventions.md` and its line in `docs/project-overview.md` say so. One run on `emulator-5554` with the build that is installed there. Then one run of a copy of the flow without the tap on Shuffle, kept in `build/builder-tmp/`: it must fail at the new check.
      Files: `.maestro/shuffle.yaml`, `.claude/rules/conventions.md`, `docs/project-overview.md` (change). Evidence: `evidence/flows/shuffle-check/`
      Check: T-4, T-5
      If Maestro can't read the text of the prompt, the flow compares the values of "Corner radius", "Blur" and "Spacing" and fails when all three are equal. Say so in the report.
- [x] 6. `./gradlew check`.

### Pull request 6c: `milestone-4/6c-appearance-flow`

- [x] 7. `appearance.yaml` sets the default picks by taps at its start. The header of the flow, its row in `conventions.md` and its line in `docs/project-overview.md` say that it replaces the picks of the device. One run on `Motif_No_Model`, after Dark, "Bubblegum" for light mode and "Tangerine" for dark mode were picked there by taps.
      Files: `.maestro/appearance.yaml`, `.claude/rules/conventions.md`, `docs/project-overview.md` (change). Evidence: `evidence/flows/appearance-defaults/`
      Check: T-6
- [x] 8. `./gradlew check`.

### Pull request 6d: `milestone-4/6d-docs`

Each step reads its file from top to bottom against the code. Every name in backticks must exist in the code. No number of the final test is written here.

- [x] 9. `docs/project-overview.md` (AC-44): the modules with `:core:database`, `:core:ui` and `:feature:library`, the libraries with their versions from `gradle/libs.versions.toml`, "How one feature works", "Where to find things", and the known gaps. The new gap of the name rule goes to "Collections". The lists "Part N of Milestone 4 added tests" become one list of the test classes of the milestone by module, without counts.
      Files: `docs/project-overview.md`
      Check: T-7
- [x] 10. `docs/motif.md` (AC-44): the progress line of Milestone 4 without "waits for its review", F5 and F6 in section 3, sections 4.2 and 4.3, section 9 with the name rule, row 4 of section 11, section 12 with the thirteen flows, and every line of "Still open" that this milestone closed or changed. The line of Milestone 11 about a name with invisible characters now names the rule that exists.
      Files: `docs/motif.md`
      Check: T-7
- [x] 11. `.claude/rules/conventions.md` (AC-44): the table of modules has every module of the milestone, every flow has its row, and "Code" names the shared components and the rules that the architecture tests of this milestone hold. `preferences.md` does not change.
      Files: `.claude/rules/conventions.md`
      Check: T-7
- [x] 12. `./gradlew check`.

### Pull request 6e: `milestone-4/6e-final-test`

- [x] 13. The runner runs every automatic check from scratch on the last commit of 6d and saves the four outputs with the commit (AC-42, AC-43).
      Files: `evidence/end-of-part/`
      Check: T-8
- [x] 14. The runner runs the flows, each once. On `emulator-5554`, after `adb install -r` of the debug build: `engine-reuse.yaml` and `model-benchmark.yaml`. On `Motif_No_Model`, after an uninstall and a new install of the release build: `choose-model.yaml` first, then `smoke`, `save`, `collections`, `shuffle`, `slider`, `slider-ends`, `blur`, `appearance`, `ai-models` and `panes`, with the window of `panes.yaml` set before and reset after. The two pictures of `blur.yaml` are looked at once (AC-8, AC-43).
      Files: `evidence/flows/`
      Check: T-9, T-10
- [x] 15. The planner runs the block on the vivo, steps 1 to 7 of "Behavior" (AC-40, AC-41, and the key of AC-3). **The planner asks the developer for the phone at that time.**
      Files: `evidence/vivo/`
      Check: T-11, T-12, T-13, T-16
- [x] 16. The security test of the milestone, by a new Opus 5.6 agent: the name rule, the files of the phone, the release APK against the one of part 5, one question to OSV for the libraries of the release, and one table with the state of every note of parts 1 to 5.
      Files: `docs/features/milestone-4-library/security-report.md` (new), `evidence/security/`
      Check: T-15. No must-fix problem is open
- [x] 17. The test report of the milestone, by a new Opus 5.6 agent that reads the finished security report. It has a result for each of the 51 criteria, judged from the saved files. The tester runs no Gradle command.
      Files: `docs/features/milestone-4-library/test-report.md` (new)
      Check: T-14. 51 rows, each with its proof, or with the report it is carried over from and the reason
- [ ] 18. The numbers go into the docs: the test counts by module, the flows and the values of the phone in `docs/project-overview.md` and `docs/motif.md`, the two gaps "Part 6 runs it" with what the phone showed, the status in `parts.md`, and the ticks of this plan. **The tick of Milestone 4 in `docs/motif.md` only when both reports say "Ready". Otherwise the developer decides.**
      Files: `docs/project-overview.md`, `docs/motif.md`, `docs/features/milestone-4-library/parts.md`, this file
      Check: the numbers in the docs are the numbers of the test report

### Pull request 6f: `milestone-4/6f-fix-round`

Added on 27 December 2026, after the test report said "Not ready" for AC-42 and AC-51.

- [x] 19. The three rules that had no test become architecture tests: only `SheetScenes.kt` names `ModalBottomSheet`, in `:app` only `PaneScenes.kt` names a pane library, and only `CreateCollection` and `RenameCollection` call `checkCollectionName`. Each rule also has a test that shows that it reads the right files and finds a planted break, as the other rule files do. `conventions.md` and `docs/project-overview.md` name the tests (AC-42).
      Files: `architecture-tests/src/test/kotlin/dev/taiphuong/motif/architecture/` (change), `.claude/rules/conventions.md`, `docs/project-overview.md`
      Check: `./gradlew :architecture-tests:test --rerun`, then `./gradlew spotlessApply` and `./gradlew check`
- [x] 20. AC-51 gets new words, as the developer decided on 27 December 2026: the joiner is allowed "between two symbols". Decision 46 says the same, and decision 50 holds the choice. The code does not change.
      Files: `docs/features/milestone-4-library/requirements.md`
      Check: the second test report judges AC-51 by its new words
- [x] 21. Every automatic check again from scratch on the last commit with code, with the outputs saved (AC-42, AC-43). The flows run again only when code of the app changed.
      Files: `evidence/fix-round/`
      Check: T-8 again
- [x] 22. The second test report, by the same tester, for what changed.
      Files: `docs/features/milestone-4-library/test-report.md`
      Check: 51 rows. It says "Not ready": AC-42 passes now, and AC-51 fails on the emoji 🙂‍↔️, which the rule refuses
- [x] 23. The name rule also accepts the arrow U+2194 after the joiner, as the developer decided on 27 December 2026 (decision 52). First a test for 🙂‍↔️ that fails, with its output saved, then the change. The docs say what may stand before and after the joiner (AC-51).
      Files: `domain/design/src/main/kotlin/dev/taiphuong/motif/domain/design/CollectionName.kt` (change), `domain/design/src/test/kotlin/dev/taiphuong/motif/domain/design/CollectionNameTest.kt` (change), `docs/motif.md`, `docs/project-overview.md`
      Check: `./gradlew :domain:design:test --rerun`, then `./gradlew spotlessApply` and `./gradlew check`
- [x] 24. Every automatic check again from scratch on the commit of step 23, and all thirteen flows again, each once, with builds of that commit (AC-8, AC-42, AC-43). The results of the phone are carried over: the name rule runs only when a collection is named, not at a start, a scroll or a drag.
      Files: `evidence/part-6/fix-round-2/end-of-part-2/`, `evidence/part-6/fix-round-2/flows/`
      Check: T-8, T-9 and T-10 again
- [ ] 25. The security tester judges the changed rule again, and then the tester writes the third test report.
      Files: `docs/features/milestone-4-library/security-report.md`, `docs/features/milestone-4-library/test-report.md`
      Check: no must-fix problem is open, and 51 rows
- [ ] 26. Step 18 is finished: the numbers in the docs, the status in `parts.md`, and the tick of Milestone 4 only when both reports say "Ready".
      Files: `docs/project-overview.md`, `docs/motif.md`, `docs/features/milestone-4-library/parts.md`, this file
      Check: the numbers in the docs are the numbers of the test report

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-51 | Unit | Given a name of one zero width space, "Jazz" with a zero width space at its end, a name with a right-to-left override, with a tab inside, with a byte order mark, with a soft hyphen, with a line separator, or with half of a surrogate pair, then it is refused as `INVISIBLE_CHARACTER`. Given "Jazz", "Música 2", "❤️ Mood", "👩‍💻 Dev", "🏳️‍🌈" and "👩🏽‍💻", then each is good. Given the joiner between two letters, at the start or at the end of a name, then it is refused. Given a name of only spaces, then it is still `EMPTY` | `CollectionNameTest` |
| T-2 | AC-51 | Unit | Given a name with a zero width space, when a collection is made or renamed, then the answer is `NameRefused(INVISIBLE_CHARACTER)` and the repository gets no write | `CreateCollectionTest`, `RenameCollectionTest` |
| T-3 | AC-51 | UI | Given the result `NameRefused(INVISIBLE_CHARACTER)`, then the name field has the error "This name has an invisible character." | `CollectionNameDialogTest` |
| T-4 | AC-37, AC-43 | End to end | Given "Tidal Glass" with "Colors" locked, when Shuffle is tapped, then the prompt is another one than before, and every check that the flow had before passes | `.maestro/shuffle.yaml` on `emulator-5554` |
| T-5 | AC-37 | End to end, once | Given a copy of the flow without the tap on Shuffle, then it fails at the new check. So the check notices a Shuffle that changes nothing | `evidence/flows/shuffle-check/` |
| T-6 | AC-43 | End to end | Given a device with the picks Dark, "Bubblegum" and "Tangerine", when `appearance.yaml` runs, then it passes and leaves System and "Lime Soda" twice | `.maestro/appearance.yaml` on `Motif_No_Model` |
| T-7 | AC-44 | Review, by the tester | Given the three docs at the end of 6e, then they name the database, Save, Library, the panes, collections, the presets, the locks, Shuffle and the name rule as the code has them. Every path and name in backticks exists. A search for "waits for its review", "is not started", "Part 6 runs it" and "Part 6 measures it" finds nothing | `test-report.md` |
| T-8 | AC-42, AC-43 | Unit, architecture, screenshot | Given the last commit of 6d, then `./gradlew check --rerun-tasks` passes, every picture matches its baseline, `./gradlew :app:assembleRelease --rerun-tasks` passes, and the tests of the Python scripts pass. The tester counts the tests from the result files and lists the architecture rules of this milestone | `evidence/end-of-part/` |
| T-9 | AC-43 | End to end | Given the debug build on `emulator-5554`, then `engine-reuse.yaml` and `model-benchmark.yaml` pass | `evidence/flows/` |
| T-10 | AC-8, AC-43 | End to end, release build | Given a new install of the release build on `Motif_No_Model`, then `choose-model`, `smoke`, `save`, `collections`, `shuffle`, `slider`, `slider-ends`, `blur`, `appearance`, `ai-models` and `panes` pass. So the build with R8 opens its database, shows the designs and saves one | `evidence/flows/` |
| T-11 | AC-41 | Manual, phone | Given the release build of `3e38494` and the one of the last commit on the vivo, when each is started cold six times, then the report holds the twelve times and both medians. The first start of the new build, which makes the key and the database, is written down by itself | `evidence/vivo/start-time-before.txt`, `start-time-after.txt` |
| T-12 | AC-40 | Manual, phone | Given the release build of the last commit on the vivo, when Feed is scrolled and "Blur" of "Tidal Glass" is dragged for 2 seconds each, then each draws at least 90% of its frames within 32 ms | `scripts/frame_times.py`, `evidence/vivo/frame-times/` |
| T-13 | AC-3, and the point "Part 6" of the security reports | Manual, phone | Given the test copy on the vivo, then its log line gives the security level of the key that the release build made. Given the phone names the StrongBox feature, then the level is StrongBox. The first 16 bytes of the database file are not `SQLite format 3`, and the screen shows Feed with the sample designs | `evidence/vivo/key/` |
| T-14 | The 44 other criteria | Automatic, or carried over | Given the test reports of parts 1 to 5, then each criterion has a result, with the test that ran again, or with the report it comes from and the reason why it still holds | `test-report.md` |
| T-15 | The whole milestone | Security test | Given the code at the end of 6d and the files of the phone, then no must-fix problem is open, every note of the reports of parts 1 to 5 has a state, and the release APK has the permissions and components of part 5 | `security-report.md` |
| T-16 | The state of the phone | Manual, phone | Given the end of the block, then the vivo has the debug build of the last commit, the two model files have their sizes of before, and `git status` of the project folder is clean | `evidence/vivo/state-before.txt`, `state-after.txt` |

## Points of earlier reports

| Point | From | In this plan |
|---|---|---|
| The key with StrongBox | Security reports of parts 1 to 5, "Part 6" | Step 15, T-13 |
| The start time on a real phone, with a build from before the database | Test report of part 1 | Step 15, T-11 |
| The scroll of Feed and the slider on the real phone | Test reports of parts 2 and 5 | Step 15, T-12 |
| The last repeat of the flows on the release build | Test reports of parts 1 to 4, AC-8 | Step 14, T-10 |
| Every test and every flow again at the end | Test reports of parts 2 to 5, AC-43 | Steps 13 and 14 |
| `shuffle.yaml` does not notice a Shuffle that changes nothing | Test report of part 5 | Step 5 (your answer of today) |
| Invisible characters in a name | Security report of part 4, note 2. Test report of part 4, question 2 | Steps 2 and 3 (your answer of today) |
| `appearance.yaml` could set its defaults itself | Test report of part 4 of Milestone 3 | Step 7 (your answer of today) |
| The progress line and the Maestro lines of `docs/motif.md` are out of date | Test report of part 5 | Steps 10 and 18 |
| A change that is made while a shuffle runs can be lost | Security report of part 5, note 1 | Not built. The report says "nothing now". It stays a known gap |
| A copy stays in the database after "Remove from saved" | Security reports of parts 2 to 5 | Not built. Milestone 5 has the delete |
| A typed name can stay in the saved state | Security report of part 4, note 1 | Not built. It gets its state in the table of step 16 |
| A private signing key | Security reports of parts 1 to 5 | Not built, as decided. Before the first real release |
| "Saved" and a collection turned on a device, locks through a fold, panes at 200% font size, a screen reader in use | "Not verified" of the test report of part 5 | Not added. No criterion asks for them. They stay under "Not verified" in the report of the milestone |
| No Maestro flow has passed on the vivo | `docs/project-overview.md` | Not tried again. The block on the phone uses `adb` and the scripts |

## Decisions to check

From your answers of today:

1. **The vivo gets the release build signed with the debug key of this Mac.** No uninstall, so the model files stay. The APK is the one of `assembleRelease` with another signature, and the report says so.
2. **A test copy with one log line shows the key.** It is built in a scratch worktree and never committed.
3. **Three extras:** the name rule, the check in `shuffle.yaml`, and the defaults in `appearance.yaml`.

Choices of this plan:

4. **What "invisible" means.** Control and format characters, line and paragraph separators, and half of a surrogate pair. Not chosen: a list of every letter that draws nothing, such as the Hangul filler. Such a list is never complete, and nobody types these by accident. A pasted text can bring a zero width space or a direction mark, and the rule stops those.
5. **The joiner inside an emoji stays allowed.** Without the exception, 👩‍💻 and 🏳️‍🌈 are refused with a text about invisible characters, and today they are accepted. The exception costs about ten lines. Say no, and the rule refuses every joiner.
6. **The text of the error:** "This name has an invisible character."
7. **A stored name is not checked again and not changed.** No name of this kind can be on your devices unless it was pasted.
8. **No new picture for the new error text.** T-3 reads the text. The error line is in the pictures of the name dialog already.
9. **Each flow runs once:** eleven with the release build, two with the debug build. Part 5 ran three flows with both builds. The testing budget says "each check once", and the release build is the stricter one.
10. **`shuffle.yaml` compares the whole prompt,** not one value. One value can be the same after a shuffle by chance.
11. **`appearance.yaml` replaces the picks of the device** and says so. Not chosen: a flow that reads the picks and puts them back. It needs about six more steps, the button of a mode has no text of its own to read, and a flow that fails in the middle would not put them back.
12. **The planner runs the block on the phone,** not an Opus agent. Every install needs your tap, and only this session can talk to you. The tester judges the saved files.
13. **The start time is measured as in part 1:** six cold starts, the median, and `3e38494` as the build before the database. One start after each install is not counted, because Android has not compiled the app yet.
14. **The phone keeps the debug build of the last commit,** with the new database.
15. **The carry-over rule** of the final test, under "Behavior". It is the rule of Milestones 2 and 3.
16. **The tick of Milestone 4** is set in 6e only when both reports say "Ready".
17. **Five pull requests.** The two flows are two pull requests, because each has its own run and its own row in the rules. A fix after the final test gets its own pull request on top.

## Needs approval

- **The vivo,** once, on a call of this session:
  - Four installs over the app, each with a tap on the phone. No uninstall and no clear.
  - The app on the phone changes from the debug build of Milestone 3 to the one of the last commit. It gets the encrypted database with the sample designs and a key in the Keystore.
  - The phone stays unlocked with its screen on for about 20 minutes.
- **Two scratch builds** in a worktree under `.claude/worktrees/`, which is removed afterwards: the release build of `3e38494`, and the test copy of the debug build with three changed lines.
- **`Motif_No_Model` (`emulator-5556`):** one uninstall and a new install of the release build, the window of `panes.yaml` set and reset, and other Appearance picks for step 7. Each behind the check of the emulator's name.
- **`emulator-5554`:** `adb install -r` of the debug build. Never cleared and never uninstalled. `appearance.yaml` does not run there.
- **Two emulators are started** by the planner.
- **Emulator time above the 15 minutes** in 6e: about 25 minutes for the thirteen flows.
- **One question to osv.dev** with the names and versions of the libraries of the release. No data of the project or of you is in it.
- **`.claude/rules/conventions.md`** changes in steps 5, 7 and 11. `preferences.md` does not change.
- **`requirements.md`** gets decisions 46 to 49 and AC-51.
- **The tick of Milestone 4** in `docs/motif.md`, step 18.
- **Git:** one branch and one pull request for each of 6a to 6e, pushed and opened with `gh` by the planner, with no attribution line. 6a has `main` as its base, and each other one the branch below it.
- Nothing else. No new library, no change of the database, no change of an `api` module, and no new permission.

## Risks

| Risk | What we do |
|---|---|
| The install over the debug build is refused, because the build on the vivo has another signature | Stop and ask. Nothing is uninstalled |
| The vivo has no StrongBox | The report says which level the key has. The gap stays in the docs with these words |
| A frame time run is under 90% | One retry. Then the criterion fails, and the developer decides |
| The start times of one build differ more than the two medians, as on the emulator | The report holds all twelve times and says what they can show |
| The phone shows its lock screen | Stop and ask. The screen is never turned off by a command |
| Maestro can't read the prompt | Step 5 names the second way, with three values |
| The unit tests run with the Unicode tables of the JDK, and the phone with those of Android | The rule uses only kinds that do not change between versions. An emoji that is newer than the tables of an old phone has no kind there, so a joiner next to it is refused. A known gap |
| `slider-ends.yaml` drags at fixed heights and has not run with the release build since Milestone 3 | `Motif_No_Model` has the profile of the `Pixel_10_Pro_XL`. If it fails, the heights are measured once, and the flow gets its own pull request |
| A flow fails for a reason of the emulator | One retry, then stop and report |
| The docs are long, and only a reader finds a sentence that is out of date | T-7 checks names and runs the searches. The tester reads the three docs once |
| A problem in the final test | Back to implementation, for at most two rounds. A change of code after step 13 means that the checks and the flows it can touch run again |

## Changes to the plan

- Step 2 also touches `CollectionNameDialog.kt`: the new problem shows "Couldn't save." in that commit, so the app compiles between steps 2 and 3. Step 3 gives it its own text.
- **The block on the vivo ran after 6a, not in 6e.** The developer said so on 27 December 2026: the phone was attached, and no code of the app changes after 6a, because 6b to 6d change only flows and docs. The four APK files were built in the scratch worktree from `ac61bdd`, the last commit of 6a, and from `3e38494`. The phone keeps the debug build of `ac61bdd`. Step 13 shows that no source file of the app changed after `ac61bdd`.
- **The vivo has no StrongBox.** Android names no such feature there, and the key of the database has the security level 1, the trusted environment. So the fallback ran on a real phone, and the path with StrongBox has still run on no device.
- **The flows of step 14 ran while 6d was written,** with the release build and the debug build of `ac61bdd` from the scratch worktree. Step 13 compares them with the builds of the last commit.
- **Two more gaps of the name rule,** found by the builder of 6a. The flags of England, Scotland and Wales are refused, because they are built from tag characters, which are format characters. Words that need U+200C or U+200D between letters, as in Persian and in some Indian scripts, are refused too. Step 9 puts both into the known gaps.
- **Step 10 also changes the lines around the named sections.** Row 5 of section 11 and the progress line of Milestone 5 say that the presets exist, and what is new on top of them (decision 2). Section 4 says which destinations exist today. Section 8 and three other places name `templateRegistry` as the code does.
- **Step 11 adds a rule for the database** to "Code", because `DatabaseRulesTest` holds one and no bullet named it.
- **The numbers of step 18 were written before the test report,** from the same saved files, so that the tester judges the docs as they stay. The tick of Milestone 4 and the status in `parts.md` come after the report.
- **`panes.yaml` passed at its second run.** The runner had not set the wide window before the first run, because its commands for it failed. So that run was in the normal phone window (`evidence/flows/final/`).
- **The release APK of the last commit equals the one that the flows and the phone ran,** except for the file that names the commit (`evidence/end-of-part/apk-compare.txt`). On the phone it had the signature of the debug key.
- **Notes 1, 2, 5 and 6 of the security report became lines in the known gaps** of `docs/project-overview.md`. Its question to OSV is there too.
- **The test report says "Not ready": 49 of 51 criteria pass.** AC-42 fails on one clause, because three rules of `conventions.md` have no architecture test: only `SheetScenes.kt` names `ModalBottomSheet`, in `:app` only `PaneScenes.kt` names the pane libraries, and only `CreateCollection` and `RenameCollection` call `checkCollectionName`. AC-51 fails on one clause, because the joiner U+200D is also accepted between two symbols that are no emoji, as this plan describes the rule, while the criterion says "between two emoji". So step 18 stays open: Milestone 4 gets no tick and `parts.md` keeps its status. A sixth pull request, 6f on `milestone-4/6f-fix-round`, adds the three rules, holds the developer's decision for AC-51, runs the checks again and brings the second test report.
- **Step 19 adds a small function to `ProductionFiles.kt`,** `nameOutsideStrings`, which the three new rules share. It finds a name in code and passes over a name inside a string. The rule for the name of a collection has its own file, `CollectionRulesTest.kt`, because no file held a rule of the domain that reads the sources as text.
- **The second test report still said "Not ready" for AC-51.** The rule refused the emoji 🙂‍↔️, whose arrow U+2194 is a mathematical symbol for Unicode. The developer chose the fix in the code (decision 52). So 6f also changes `CollectionName.kt`, and steps 23 to 26 run every check and all thirteen flows again, the security tester looks at the rule again, and a third test report follows. The phone keeps the debug build of `ac61bdd`, which does not have this fix.
- **Step 24 ran on `ec03abb`, two commits after the one of step 23,** and at its second try. The first try, on `73c5be1`, failed twice at `spotlessKotlinCheck`: the security tester worked at the same time and saved a scratch Kotlin file in the evidence folder, which Spotless reads. Every test passed in that try, and no flow ran. The file got the ending `.kt.txt`. The two commits in between hold only words: the security report, and AC-51 with the Unicode kind "modifier symbol" where it said "a skin tone", which the security tester had found. The release APK of `ec03abb` equals the one of `73c5be1` except for the file that names the commit. `conventions.md` now says how a Kotlin file is saved as evidence.
- **The debug build of step 24 was not built from scratch.** `:app:assembleDebug` ran after `check --rerun-tasks` and found everything up to date, as in the runs before.
