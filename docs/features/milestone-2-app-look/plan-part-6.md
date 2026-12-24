# Milestone 2, part 6: fixes, proof and docs plan

Status: Approved

Approved by the developer on 24 December 2026, with the change to `preferences.md` in step 10 and the manifest change of step 6.

Part 6 of `parts.md`, in five pull requests: 6a to 6e. It completes AC-24, AC-25, AC-27, AC-33 and the new AC-46, AC-47 and AC-48.

The first plan of this part was approved on 23 December 2026, before parts 1 to 5 were built. It was checked against the code on 24 December 2026 and written again, for four reasons:

- The developer decided to fix three faults that the reports of part 5 left open (decision 21 in `requirements.md`). So this part now changes production code.
- The testing budget of `preferences.md` is newer than the first plan. The final test follows it: each check once, and no second proof for what a part already proved by hand.
- The docs changed while parts 1 to 5 were built. The list of what is still wrong in them is new.
- The brief says to tick a milestone when it has been checked. So the tick moves from the docs pull request to the one with the final test.

## Approach

- **Fixes first, each in its own pull request** (6a, 6b, 6c). They are small and do not depend on each other, but 6a and 6b change the same file, so they are stacked in this order.
- **Docs after the fixes** (6d), so that they describe the code as it ends.
- **The final test last** (6e). It is run by the testing phase, with a tester that did not build the fixes. The security test of the three fixes runs with it.
- **A failed write is an expected failure**, so it becomes a sealed result and not an exception, as the Errors rule of `conventions.md` says and as `BenchmarkRepository.save` already does.
- **The cause of the dark status bar icons is not known.** PR 6c finds it first and fixes it after. It has a stop rule.

## Architecture

Only the settings slice and the start of the app change. No module is new.

```mermaid
graph TD
    subgraph Presentation
        activity["MainActivity (changed, 6c)"]
        viewModel["AppearanceViewModel (changed, 6a)"]
        screen["AppearanceScreen (changed, 6a): message when a pick is not saved"]
    end
    subgraph Domain
        repository["AppearanceRepository (changed, 6a): a pick returns a result"]
        result["AppearanceSaveResult (new, 6a)"]
    end
    subgraph Data
        dataStore["DataStoreAppearanceRepository (changed, 6a and 6b)"]
    end
    fake["FakeAppearanceRepository in :core:testing (changed, 6a)"]
    screen --> viewModel
    viewModel --> repository
    repository --> result
    dataStore --> repository
    fake --> repository
    activity --> repository
```

## Main flow

A pick that cannot be written (6a), and a pick after a read error (6b):

```mermaid
sequenceDiagram
    actor User
    participant Screen as AppearanceScreen
    participant ViewModel as AppearanceViewModel
    participant Repository as DataStoreAppearanceRepository
    participant File as settings file

    Note over Repository,File: 6b: the first read failed, so the app shows the defaults
    User->>Screen: taps Dark
    Screen->>ViewModel: setMode(DARK)
    ViewModel->>Repository: setMode(DARK)
    Repository->>File: write
    alt the write works
        File-->>Repository: stored
        Repository-->>ViewModel: Saved
        Repository-->>ViewModel: the flow reads again and gives Dark
        ViewModel-->>Screen: Dark is marked, the app turns dark
    else the write fails with an IOException
        File-->>Repository: IOException
        Repository-->>ViewModel: Failed
        ViewModel-->>Screen: showsSaveFailure = true
        Screen-->>User: "Couldn't save your choice. Try again."
        Screen->>ViewModel: dismissSaveFailure()
    end
```

## Data and API

```kotlin
// :domain:settings, AppearanceSaveResult.kt (new)
sealed interface AppearanceSaveResult {
    data object Saved : AppearanceSaveResult
    data object Failed : AppearanceSaveResult
}

// :domain:settings, AppearanceRepository.kt
interface AppearanceRepository {
    fun observeAppearance(): Flow<Appearance>
    suspend fun setMode(mode: ThemeMode): AppearanceSaveResult
    suspend fun setLightTheme(theme: ColorTheme): AppearanceSaveResult
    suspend fun setDarkTheme(theme: ColorTheme): AppearanceSaveResult
}

// :feature:settings:impl
internal data class AppearanceUiState(val appearance: Appearance? = null, val showsSaveFailure: Boolean = false)

// AppearanceViewModel, a fourth public function. Four actions, so it stays MVVM
fun dismissSaveFailure()
```

`:domain:generation` already has a `SaveResult`, with a path and a detail text for the benchmark file. The new type has another name, because it holds neither, and `:domain:settings` does not depend on `:domain:generation`.

## Behavior

- **Failed write (6a).** The repository catches `IOException` only. `CancellationException` and every other exception pass through. The pick on screen does not change, because the stored value did not change. The message is a stock `Snackbar` in the `Scaffold` of Appearance, with no action. Two failed picks in a row show the message twice.
- **Read error (6b).** Today the flow of `observeAppearance()` gives the defaults and then ends, so a later pick is never seen. After the fix it gives the defaults, waits until a pick was stored, and reads again. It does not ask the file again and again while nothing is stored. Both collectors, `MainViewModel` and `AppearanceViewModel`, get the stored pick.
- **Start (6c).** With Dark stored on a phone in light mode, the icons of the status bar must be light in every frame that shows the dark app. The same holds the other way around, but only Dark on a light phone is checked (AC-48).
- **Final test (6e), by the testing budget:**
  - Run again from scratch: `./gradlew check --rerun-tasks`, `./gradlew verifyRoborazziDebug` in its own call, and the five flows once on the emulator.
  - Measure on the phone: "Blur", "Corner radius" and the scroll of Feed, one measurement each. A measurement below 90% is run once more, then it counts.
  - Test new: AC-46, AC-47, AC-48, and what the three fixes can break: AC-12, AC-14 and AC-15.
  - Carry over: a criterion that a part proved by hand on the emulator keeps its result when one of these holds, and the report says which. (a) It was judged on pictures, their baseline files did not change since the commit of that report, and they match now. (b) The source files it rests on did not change since that commit (`git log <commit>..HEAD -- <files>` is empty). (c) They changed, and one line says why the change cannot touch the criterion. When none holds, the criterion is tested again at the cheapest level that proves it.
  - Device time: at most 15 minutes on the emulator. The phone is counted apart.
- **Frame times.** `./gradlew assembleRelease`, then `apksigner` signs a copy with the debug key, outside the repository. The copy installs over the debug app, so the model file on the phone stays. After the test the debug build goes back on the phone.

## Steps

### PR 6a: `milestone-2/6a-save-failure`

- [x] 1. A stored pick returns `Saved` or `Failed`. The DataStore repository turns an `IOException` of the write into `Failed`, and the fake can be told to fail (AC-46)
      Files: `domain/settings/.../AppearanceSaveResult.kt` (new), `domain/settings/.../AppearanceRepository.kt` (change), `data/settings/.../DataStoreAppearanceRepository.kt` (change), `core/testing/.../FakeAppearanceRepository.kt` (change), `data/settings/src/test/.../DataStoreAppearanceRepositoryTest.kt` (change)
      Check: T-1
- [x] 2. The ViewModel keeps a failed save in its state until the screen has shown it (AC-46)
      Files: `feature/settings/impl/.../AppearanceViewModel.kt` (change), `AppearanceUiState.kt` (change), `feature/settings/impl/src/test/.../AppearanceViewModelTest.kt` (change)
      Check: T-2
- [x] 3. Appearance shows the message in a snackbar (AC-46)
      Files: `feature/settings/impl/.../AppearanceScreen.kt` (change), `AppearanceEntry.kt` (change), `feature/settings/impl/src/main/res/values/strings.xml` (change), `feature/settings/impl/src/test/.../ShowAppearance.kt` (change), `AppearanceScreenScreenshotTest.kt` (change), two new baselines
      Check: T-3, `./gradlew recordRoborazziDebug`, look at the two new pictures, then `./gradlew check`

### PR 6b: `milestone-2/6b-read-error`

- [x] 4. After a read error the flow gives the defaults, waits for the next stored pick and reads again (AC-47). A bug fix, so its test fails first
      Files: `data/settings/.../DataStoreAppearanceRepository.kt` (change), `data/settings/src/test/.../DataStoreAppearanceRepositoryTest.kt` (change)
      Check: T-4, `./gradlew check`

### PR 6c: `milestone-2/6c-start-status-bar`

- [x] 5. Find the cause. Record one cold start on the emulator with Dark stored and the emulator in light mode, and read which window sets the look of the status bar in each phase. The likely cause: the splash screen is drawn in the mode of the phone and keeps the bars until it is gone
      Files: evidence folder only
      Check: the report of the step names the cause, with the frame times of the recording
- [x] 6. Fix it with the smallest change that the cause allows (AC-48). First way: tell Android the stored mode with `UiModeManager.setApplicationNightMode`, so that the splash screen and the first frame already have it, and let `MainActivity` take a change of the mode itself, so that a pick does not start the activity again. Second way: take the splash screen away without its fade. Read the Android reference for the call before it is used
      Files: `app/.../MainActivity.kt` (change), `app/src/main/AndroidManifest.xml` (change, first way only), `app/src/test/...` (a unit test, only if the fix holds logic)
      Check: T-5, T-6, T-7, `./gradlew check`
      Stop: when two tries do not make T-5 pass, stop and report what is known

### PR 6d: `milestone-2/6d-docs`

- [x] 7. The project rules (AC-27): the table of commands gets `blur.yaml` and `slider-ends.yaml`, the Theme rule is read against the code, and one rule names the shared components of `:core:designsystem` that a screen must use before it builds its own
      Files: `.claude/rules/conventions.md`
      Check: every name in the file exists in the code
- [x] 8. The module map (AC-27): the rows of `:app`, `:domain:settings`, `:data:settings` and `:feature:settings:impl` after the fixes, the diagram against the Gradle files, the list of flows (five and the benchmark flow), and the known gaps: F15 is built, the five flows pass on the emulator, the fixed faults are not listed, and what the reports of parts 2 to 5 left open is
      Files: `docs/project-overview.md`
      Check: no mention of `GlassSurface`, `MotifBackground` or `MotifColorThemes`, and every name in the file exists in the code
- [x] 9. The brief (AC-27): remove the two lines of "Still open" that Milestone 2 settled (the glass style of the code and the color values of the themes), name the five flows, say in F15 that Milestone 2 built it, and correct section 8, where `MotifBackground` and the app's own glass panels are still named. The tick of Milestone 2 is step 16
      Files: `docs/motif.md`
      Check: `grep -n -i glass docs/motif.md` finds only templates, styles and Haze
- [x] 10. Remove from `preferences.md` the sentence "The code keeps its glass style until Milestone 2 replaces it". **It is the developer's own file, so this needs their yes**
      Files: `.claude/rules/preferences.md`
      Check: the rest of the file is unchanged
- [x] 11. Search `:core:designsystem` for what nothing uses: declarations, icons, strings, sticker shapes and color values (AC-27). A first search on 24 December 2026 found every public function in use. When more than about 100 lines of code go, they go in a pull request of their own
      Files: `core/designsystem/`, only if something is found
      Check: `./gradlew check`

### PR 6e: `milestone-2/6e-final-test`

- [x] 12. Run every automatic check from scratch, and the five flows once on the emulator: smoke, slider, blur, slider-ends and appearance (AC-25)
      Files: evidence folder
      Check: `./gradlew check --rerun-tasks`, `./gradlew verifyRoborazziDebug`, `maestro test` for each flow
- [x] 13. Test AC-46 to AC-48 and AC-12, AC-14 and AC-15 on the code of 6a to 6c, and give every other criterion its result by the carry-over rule
      Files: evidence folder
      Check: T-1 to T-7, T-12
- [x] 14. Measure the two sliders and the scroll of Feed on the vivo. **The coordinating session asks the developer to connect the phone at that time** (AC-24, AC-33)
      Files: evidence folder
      Check: T-8, T-9
- [x] 15. Write the test report with a result for each of the 48 criteria, and the security report of the three fixes
      Files: `docs/features/milestone-2-app-look/test-report.md` (new), `security-report-part-6.md` (new)
      Check: 48 rows, each with its proof, or with the report and the reason it is carried over from
- [x] 16. Put the numbers into the docs: the frame times and the test counts in `docs/project-overview.md`, the status in `parts.md`, and the tick of Milestone 2 in `docs/motif.md`. **The tick only when the verdict is "Ready". Otherwise the developer decides**
      Files: `docs/project-overview.md`, `docs/motif.md`, `docs/features/milestone-2-app-look/parts.md`
      Check: the numbers in the docs are the numbers of the test report

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-46 | Unit | Given a settings file that cannot be written, because a folder has its name, when a mode is stored, then the result is `Failed` and no exception leaves the repository. Given a file that works, then the result is `Saved` | `DataStoreAppearanceRepositoryTest` |
| T-2 | AC-46 | Unit | Given a repository that fails to save, when a theme is picked, then the state still holds the stored appearance and shows the failure. When the failure is dismissed, then the state no longer shows it | `AppearanceViewModelTest` |
| T-3 | AC-46 | Screenshot | Given Appearance with a failed save, then the message is whole and above the navigation bar, in light and in dark mode | `AppearanceScreenScreenshotTest` |
| T-4 | AC-47 | Unit, fails first | Given a settings file that cannot be read, then the flow gives the defaults. When the file works again and Dark is stored, then the same flow gives Dark | `DataStoreAppearanceRepositoryTest` |
| T-5 | AC-48, AC-15 | Manual, emulator | Given Dark stored and the emulator in light mode, when the app starts cold and the screen is recorded, then no frame shows the app in a light theme, and no frame that shows the app has dark icons in the status bar | Recording, read frame by frame |
| T-6 | AC-14, AC-17 | End to end | Given the emulator with the default picks, then `appearance.yaml` passes after 6c | `.maestro/appearance.yaml` |
| T-7 | AC-12 | Manual, emulator | Given Appearance, when Dark and then Light is picked, then the app changes at once and the activity is the same one as before, read from `adb shell dumpsys activity` | Evidence file |
| T-8 | AC-24 | Manual, phone | Given "Tidal Glass" on the release build, when "Blur" and then "Corner radius" is dragged for 2 seconds, then at least 90% of the frames are drawn within 32 ms | `scripts/frame_times.py slider` |
| T-9 | AC-33 | Manual, phone | Given Feed on the release build, when it is scrolled for 2 seconds, then at least 90% of the frames are drawn within 32 ms | `scripts/frame_times.py feed` |
| T-10 | AC-25 | Unit, architecture, screenshot | Given the whole project, then `./gradlew check --rerun-tasks` passes and every picture matches its baseline | All tests |
| T-11 | AC-25 | End to end | Given the emulator, then the five flows pass | `.maestro/` |
| T-12 | The 37 other criteria | Automatic, or carried over | Given the test reports of parts 2 to 5, then each criterion has a result, with the test that ran again, or with the report it comes from and the reason why it still holds | `test-report.md` |
| T-13 | AC-27 | Review | Given the three docs, then each describes the new look, and every name in them exists in the code | `test-report.md` |

## Decisions to check

- **What a failed save looks like.** A snackbar with "Couldn't save your choice. Try again." and no action. The pick on screen stays the stored one. Not chosen: to keep the pick for this visit only, without storing it, because the app would then show a choice that is gone after a restart.
- **A sealed result with two cases** and not a `Boolean`, by the Errors rule of `conventions.md`.
- **The first way of 6c changes the splash screen.** With Dark stored, Android then draws the splash screen dark too, on a phone in light mode. `requirements.md` assumes that "the splash screen color stays as it is". It also adds `android:configChanges="uiMode"` to the manifest. The second way changes neither, but it only shortens the wrong moment and may not remove it.
- **AC-48 is checked one way only:** Dark stored on a phone in light mode.
- **One measurement** for each frame time, with one more run after a miss. The first plan had three runs and counted the worst.
- **The carry-over rule** of the final test, under "Behavior".
- **The tick of Milestone 2** is set by the builder of 6e only with the verdict "Ready".

## Needs approval

- **The change to `preferences.md`** in step 10.
- **The manifest change** of step 6, if the first way is taken.
- **The phone** for step 14. The developer said on 24 December 2026 that they connect it when asked.
- Already given on 24 December 2026: each pull request is pushed and opened with `gh`, with no attribution line.

## Risks

- **The cause of the dark icons may lie in Android itself**, for example in the time the system takes to change the icons. Then the app cannot remove it. Step 6 stops after two tries, AC-48 is reported as it is, and the developer decides.
- **The first way of 6c changes what `isSystemInDarkTheme()` returns**, from the mode of the phone to the mode of the app. T-6 and T-7 show that the picks and "System" still work.
- **DataStore may not read the file again after a failed read.** T-4 shows it, with a real file. If it does not, the builder stops and reports before trying another way.
- **The frame times may miss 90%** after parts 3 to 5, even when the early check in 2b passed. The first things to give up are the rounded phrase backgrounds (part 3) and the live previews in Feed (part 2), in this order. Both have a named fallback.
- **A first drag after an install was slow once in Milestone 1** (74%). With one measurement such a run fails. The retry is there for it.
- **Many files changed after a part was tested.** If the carry-over rule sends more criteria back to the emulator than fit in 15 minutes, the tester stops and reports which are left.
- **Every install on the vivo needs a tap on the phone**, and no Maestro flow runs there. The frame-time script uses `adb` only.

## Changes to the plan

- **6a, step 3:** the screen calls `dismissSaveFailure()` as soon as it has handed the message to the snackbar, not when the snackbar is gone. Otherwise a second failed pick within the few seconds of the first message would show nothing new, and "Behavior" asks for the message twice.
- **6b, step 4:** `data/settings/build.gradle.kts` changes too. T-4 reads the flow with Turbine, which this module did not have among its test libraries yet.
- **6c, step 5:** the likely cause is right. The window of the splash screen asks for dark icons, because it is drawn in the mode of the phone. It keeps the status bar while it fades out over the dark app, although the window of the app already asks for light icons.
- **6c, step 6:** the first way is taken. The second would still leave the change of the icons after the splash screen. The mode System is `MODE_NIGHT_AUTO`: the reference of Android does not say that this value follows the phone when it is set for one app, but the source of Android does, and the emulator showed it. `MotifApp.kt` changes too: `phoneUsesDarkMode` is now `androidReportsDarkMode`, because Android reports the stored mode for this app. The first start after an update from an older build still has the old splash screen, because Android learns the stored mode during that start.
- **6d, after step 9:** `design.md` changes too. Its section on Appearance said that there is no error state, and its table of texts lacked the message of 6a.
- **6d, step 11:** nothing was found to delete, so no code changes and `./gradlew check` was not run.
- **6d, step 8:** the row of `:app` and the known gap about the stored mode were written by the coordinating session after 6c, because 6c and 6d were built at the same time. `requirements.md` changes too: its assumption about the splash screen was no longer true after 6c.
- **6d, testing budget:** on 24 December 2026, while part 6 was built, the developer added a rule to `preferences.md`: at the last pull request of a part, all tests of the project run again from scratch. Step 12 does this already.
- **6e, steps 12 to 15:** the testers worked on commit `90a6da6`, the top of 6d, before the four pull requests were merged. The merged `main` (`5003857`) has the same files: `git diff 90a6da6 origin/main` is empty.
- **6e, step 14:** the APK was not signed again with the debug key. The vivo already had a release build with the fake release key, so the APK of `./gradlew assembleRelease` went over it with `adb install -r`, and the data of the app stayed. The release build of `90a6da6` stays on the phone, and no debug build was installed there. All three measurements passed on the first run.
- **6e, step 15:** the security tester worked in its own worktree and could not write into the main folder. The coordinating session copied its report from there.
- **6e, step 16:** the known gaps of `docs/project-overview.md` get one more bullet, for the one frame with old icon colors that the final test saw (P-1 of the test report).
