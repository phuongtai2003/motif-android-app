# Milestone 4, part 5: presets, locks and Shuffle plan

Status: Approved

Part 5 of `parts.md`, in eleven stacked pull requests: 5a to 5j, with 5b in two. It completes AC-33 to AC-39, AC-45, AC-48 and AC-49 of `requirements.md`, and with its pictures and tests AC-29, AC-31 and AC-32. It also holds the two fixes of decision 17 and the fix of the scroll place that the test of part 3 found.

After this part every row of Detail has a lock, every panel heading has a lock for its rows, and a Template card shows the template with its lock. A Shuffle button gives new values to everything that is not locked, from one style and one color tone of `presets.json`. Save then keeps the result as a new design with its new tags.

Written at commit `37c7519` on 27 December 2026. Kotlin code follows `.claude/rules/clean-code.md`, `conventions.md` and `preferences.md`.

## Approach

- **Presets are domain types that check themselves.** `Presets`, `StylePreset` and `TonePreset` refuse a range outside the shared token, an unknown option and a palette without the five colors. So a bad `presets.json` fails when it is read, and AC-45 is mostly true by construction. `TemplateRepository` gets `presets()`, next to `tokenWording()`: it already reads the asset files of the designs. A repository of its own would add an interface, a binding and a fake for one function.
- **Shuffle is a pure function behind a use case,** as the name rule of collections is. `ShuffleDesign` reads the templates and the presets from the repository and calls `shuffleRecipe`. The function gets a `Random`, so tests give it a seed.
- **The pick of style and tone looks at the contrast.** The function builds one candidate for each pair of style and tone, in random order, and takes the first whose text has a contrast of at least 4.5 to 1. A simulation with the presets of the brief showed why: with `text` locked on a dark design, the first random pair failed in more than half of the tries, and a fitting pair existed in every try. Without color locks every pair fits (AC-45), so the pick is then plain random.
- **Locks win** (your answer of today). When no pair reaches 4.5 and `text` is locked, the pair with the best contrast is taken. When `text` is open, it becomes black or white.
- **Locks live in `DetailUiState`,** not in the saved state, as the security reports of parts 2 to 4 ask. They live through a turn with the ViewModel and are gone after a process end, as `requirements.md` assumes.
- **The Shuffle button comes before the locks.** With the default locks it already works: the template stays and every value changes. So no pull request shows a control that does nothing.

## Architecture

```mermaid
flowchart TD
    subgraph detail[":feature:detail:impl"]
        Screen["DetailScreen: Shuffle button, free space (change)"]
        Rows["ControlPanels, Panel: a lock on each row and heading (change)"]
        Template["TemplatePanel, LockButton, ShuffleButton (new)"]
        ViewModel["DetailViewModel, DetailUiState, DetailAction: locks, Shuffle (change)"]
    end
    subgraph domain[":domain:design"]
        UseCase["usecase/ShuffleDesign (new)"]
        Shuffle["Shuffle.kt: shuffleRecipe, ShuffleLocks, ShuffleResult (new)"]
        PresetTypes["Presets.kt: Presets, StylePreset, TonePreset, Palette (new)"]
        Repo["TemplateRepository.presets() (change)"]
        Uses["Recipe.usesToken (new), Contrast.kt: colorBehindText (change)"]
    end
    subgraph data[":data:design"]
        File["assets/presets.json (new)"]
        Parser["PresetsJson.kt: parsePresets (new)"]
        Asset["AssetTemplateRepository (change)"]
        Room["RoomDesignRepository.saveCopy: unknown type gives Failed (change)"]
    end
    DesignSystem[":core:designsystem: 3 icons, StickerToggleButton colors (change)"]
    Grid[":core:ui: cell title, DesignGrid keeps its place (change)"]
    Testing[":core:testing: samplePresets, FakeTemplateRepository (change)"]

    Screen --> ViewModel
    Rows --> ViewModel
    Template --> ViewModel
    ViewModel --> UseCase
    UseCase --> Repo
    UseCase --> Shuffle
    Shuffle --> PresetTypes
    Shuffle --> Uses
    Asset --> Parser
    Parser --> File
    Asset -.implements.-> Repo
    Rows --> DesignSystem
    Template --> DesignSystem
```

## Main flow

```mermaid
sequenceDiagram
    actor User
    participant Screen as DetailScreen
    participant VM as DetailViewModel
    participant Use as ShuffleDesign
    participant Repo as TemplateRepository
    participant Fn as shuffleRecipe

    User->>Screen: tap the lock of "Colors"
    Screen->>VM: SetPanelLocked(COLORS, true)
    VM-->>Screen: the five color rows read "Locked"
    User->>Screen: tap Shuffle
    Screen->>VM: Shuffle
    VM->>Use: invoke(recipe, locks)
    Use->>Repo: templates(), presets()
    Use->>Fn: shuffleRecipe(recipe, locks, templates, presets, random)
    alt something can change
        Fn-->>VM: Shuffled(recipe, manifest)
        VM-->>Screen: new values, new prompt, save mark off
    else every row is locked and the template can't change
        Fn-->>VM: EverythingLocked
        VM-->>Screen: snackbar "Everything is locked"
    end
    User->>Screen: tap Save
    VM->>VM: saveCopy(parent, shuffled recipe), as today
```

## Data and API

```kotlin
// :domain:design, Presets.kt
data class Presets(val styles: List<StylePreset>, val tones: List<TonePreset>)
data class StylePreset(val name: String, val ranges: Map<String, TokenSpec>)   // TokenSpec.Number or TokenSpec.Option
data class TonePreset(val name: String, val palettes: List<Palette>)
data class Palette(val colors: Map<String, TokenValue.Color>)                  // bg, surface, primary, accent, text

// :domain:design
interface TemplateRepository { /* as today */ suspend fun presets(): Presets }
fun Recipe.usesToken(name: String): Boolean        // false for pressDuration while pressEase is spring

data class ShuffleLocks(val tokens: Set<String> = emptySet(), val isTemplateLocked: Boolean = true)
sealed interface ShuffleResult {
    data class Shuffled(val recipe: Recipe, val manifest: TemplateManifest) : ShuffleResult
    data object EverythingLocked : ShuffleResult
}

// :domain:design, usecase
class ShuffleDesign @Inject constructor(private val templateRepository: TemplateRepository) {
    suspend operator fun invoke(recipe: Recipe, locks: ShuffleLocks, random: Random = Random.Default): ShuffleResult
}

// :feature:detail:impl
// DetailUiState: lockedTokens: Set<String> = emptySet(), isTemplateLocked: Boolean = true, fun isLocked(panel: TokenPanel)
// DetailAction: SetTokenLocked(name, isLocked), SetPanelLocked(panel, isLocked), SetTemplateLocked(isLocked), Shuffle
// DetailMessage: EVERYTHING_LOCKED

// :core:designsystem
// StickerToggleButton(..., containerColor: Color = primaryContainer, contentColor: Color = onPrimaryContainer)
// MotifIcons.Lock, MotifIcons.LockOpen, MotifIcons.Shuffle
```

`presets.json` is the JSON of section 6.8 of the brief, unchanged: 7 styles and 7 tones, one palette each.

## Behavior

Shuffle:

- **What may change:** a token of the template that is not locked and whose row shows. `pressDuration` has no row while the press is a spring, so Shuffle leaves it alone then.
- **Nothing can change:** no such token exists, and the template is locked or is the only one of its type. Then nothing changes and the snackbar says "Everything is locked".
- **Values:** a token that the style names gets a value of the style's range. Any other token gets a value of its shared range. Every open color comes from one palette of the tone.
- **Template:** with its lock open, the new template is any template of the same type, the current one too (your answer). When it changes, the texts are the defaults of the new template, a locked token keeps its value when the new template has it, and a token that the new template lacks is gone.
- **Contrast:** see "Approach". The color behind the text is the surface over the background at the surface opacity, as the validator counts it. Both use one function.
- **Tags:** when Shuffle gave at least one value that the style names, the tags that are style names are replaced by the picked style. When it gave at least one color, the tags that are tone names are replaced by the picked tone. The new tags come first, the other tags follow, and the list is cut to 4, the limit of the validator.
- **The result is a valid recipe:** it passes `validateRecipe` with no repair.

Detail:

- **A new design starts** with the template locked and no token locked.
- **A lock keeps a value from Shuffle only.** The slider or picker of a locked row still works.
- **The lock of a panel** is on when every row of the panel that shows is locked. A tap locks every token of the panel, or opens them all when it was on.
- **Shuffle marks the design as changed,** so the save mark is off and Save keeps a copy, as after a slider.
- **After "Saved as a new design"** the locks stay as they are.
- **Two taps on Shuffle:** a tap while a shuffle runs is ignored.
- **The Shuffle button** shows when a design shows. It does not show for "This design no longer exists", while the design loads, or while the keyboard is open. In a window under 480 dp high it shows only its icon.
- **Free space** at the end of the panels is as high as the button with its margins, so the last row can scroll clear of it.
- **A highlighted phrase** whose token the new template lacks is no longer highlighted.

The grid:

- **Cell title:** the title gets smaller, down to 9 sp (decision 44; the plan first said `labelSmall`), until no word is broken. A word that is still too long then breaks as today. A title keeps two lines (decision 45).
- **Place:** `DesignGrid` saves the place of the last scroll, not the place that the grid has after a new layout. A new grid starts there.

## Steps

One Opus 5.6 builder for each pull request, in one worktree, one at a time. Each pull request has the branch below it as its base. Only 5a has `main`. Every pull request ends with `./gradlew check` passing and leaves the app working.

`...` stands for `src/main/kotlin/dev/taiphuong/motif/<module path>`, and `test/...` for the same path under `src/test/kotlin`. `evidence/` stands for `docs/features/milestone-4-library/evidence/part-5/`.

Rules for every builder and tester of this part:

- Read `.claude/rules/clean-code.md`, `conventions.md` and `preferences.md` first, and follow them. No comments in code. Reread the diff before the end.
- A pull request that grows past about 600 changed lines, without pictures and generated files, is split. Stop and say where.
- One Gradle command at a time in the worktree. A rerun of unit tests uses `testDebugUnitTest --rerun`, or `test --rerun` in a pure Kotlin module.
- A bug fix has a test that fails first. Its failing output is saved in `evidence/fail-first/` before the fix.
- Temporary files stay inside the worktree, in `build/<role>-tmp/`, never in the system temp folder. No delete outside the worktree. No large probe files.
- Every `adb` and `maestro` call names its emulator. Never an uninstall, a clear or a build signed with the fake key on `emulator-5554`. The vivo is attached and is not used. No serial number of a real device in a tracked file.
- The planner runs the device steps, not the builder.
- Commits and pull requests have no attribution lines.
- A new or changed picture is looked at once. `verifyRoborazziDebug` runs in its own call.

### Pull request 5a: `milestone-4/5a-presets`

No screen uses the presets yet, so the app works as before.

- [x] 1. The documents of this plan go in as the first commit: `requirements.md` (the decisions of this plan, and the new words of AC-35, AC-36 and AC-39), `design.md` (the Shuffle button and the keyboard, "Everything is locked"), `parts.md` (the pull requests of part 5) and `plan-part-5.md`.
      Files: `docs/features/milestone-4-library/*.md`
      Check: `git status` shows nothing else.
- [x] 2. The preset types with their rules in `init {}` (AC-45). A style: a name, and for each token a range that lies inside its shared token, or options that its shared token has. A tone: a name and at least one palette. A palette: exactly the five color tokens. Test T-1.
      Files: `domain/design/.../Presets.kt` (new), `domain/design/test/.../PresetsTest.kt` (new)
      Check: `./gradlew :domain:design:test --rerun`
- [x] 3. `presets.json` with the JSON of section 6.8 of the brief, `parsePresets`, `TemplateRepository.presets()`, and its three implementations. The reading helpers of `TemplateJson.kt` become `internal` where the new parser needs them. `FakeTemplateRepository` gets `samplePresets`: one style and one tone with fixed values, so a test knows the result. Tests T-2 and T-3.
      Files: `data/design/src/main/assets/presets.json`, `data/design/.../PresetsJson.kt` (new), `TemplateJson.kt`, `AssetTemplateRepository.kt` (change), `domain/design/.../TemplateRepository.kt` (change), `core/testing/.../TemplateFixtures.kt`, `FakeTemplateRepository.kt` (change), `data/design/test/.../PresetsJsonTest.kt`, `PresetsFileTest.kt` (new), `AssetFiles.kt` (change)
      Check: `./gradlew :data:design:testDebugUnitTest --rerun`
- [x] 4. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull request 5b: `milestone-4/5b-shuffle`

- [x] 5. `Recipe.usesToken`, and `colorBehindText` in `Contrast.kt`, which the validator now calls. The tests of the validator pass unchanged. `ShuffleLocks` and `ShuffleResult`.
      Files: `domain/design/.../Recipe.kt`, `Contrast.kt`, `RecipeValidator.kt` (change), `domain/design/.../Shuffle.kt` (new), `domain/design/test/.../RecipeResolvedTest.kt`, `ContrastTest.kt` (change)
      Check: `./gradlew :domain:design:test --rerun`
- [x] 6. `shuffleRecipe` and `ShuffleDesign`, by the rules of "Behavior" (AC-34, AC-35, AC-36, AC-38, AC-39, AC-48). Tests T-4 to T-9 use small presets with known values.
      Files: `domain/design/.../Shuffle.kt` (change), `domain/design/.../usecase/ShuffleDesign.kt` (new), `domain/design/test/.../ShuffleTest.kt`, `usecase/ShuffleDesignTest.kt` (new)
      Check: `./gradlew :domain:design:test :architecture-tests:test --rerun`

### Pull request 5b2: `milestone-4/5b2-shuffle-samples`

- [x] 7. The test of AC-34 with the real files: 100 shuffles with a seed for each of the 10 sample designs, so at least 300 for each template, with random locks. Test T-10.
      Files: `data/design/test/.../ShuffleOfSamplesTest.kt` (new)
      Check: `./gradlew :data:design:testDebugUnitTest --rerun`
- [x] 8. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull request 5c: `milestone-4/5c-save-copy-type`

- [x] 9. `saveCopy` answers `Failed` for a stored component type that it does not know (decision 17). The test fails first with `IllegalArgumentException`, and that output is saved. A second test shows that a copy keeps the template and the tags of its recipe (AC-13, AC-48). Tests T-11 and T-12.
      Files: `data/design/.../RoomDesignRepository.kt` (change), `data/design/test/.../RoomDesignRepositoryTest.kt` (change), `evidence/fail-first/save-copy-type.txt`
      Check: `./gradlew :data:design:testDebugUnitTest --rerun`
- [x] 10. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull request 5d: `milestone-4/5d-lock-icons`

- [x] 11. Three icons from the public repository `google/material-design-icons`, rounded Material Symbols in the Android vector format, as in parts 2 and 4: `lock` filled (Lock), `lock_open` (LockOpen) and `shuffle` (Shuffle). Each file is read before it is added. `StickerToggleButton` gets a container color and a content color, with the colors of today as defaults. Test T-13.
      Files: `core/designsystem/src/main/res/drawable/ic_lock.xml`, `ic_lock_open.xml`, `ic_shuffle.xml` (new), `core/designsystem/.../MotifIcons.kt`, `StickerToggleButton.kt` (change), `core/designsystem/test/.../StickerToggleButtonTest.kt`, `StickerSheetScreenshotTest.kt` (change), 2 changed pictures, `MaterialSymbols-NOTICE.txt`, `docs/project-overview.md` (change)
      Check: `./gradlew :core:designsystem:testDebugUnitTest --rerun`, then `./gradlew verifyRoborazziDebug` after the record.
- [x] 12. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull request 5e: `milestone-4/5e-detail-shuffle-state`

No control sends the new actions yet, so Detail looks and works as before.

- [x] 13. The state, the four actions and the message (AC-33, AC-37, AC-38, AC-39, AC-49). `DetailViewModel` gets `ShuffleDesign`. The row of `pressDuration` now shows by `Recipe.usesToken`. The text "Everything is locked" and its place in `DetailMessageSnackbar`. Tests T-14 to T-19.
      Files: `feature/detail/impl/.../DetailUiState.kt`, `DetailAction.kt`, `DetailMessage.kt`, `DetailMessageSnackbar.kt`, `DetailViewModel.kt`, `ControlPanels.kt` (change), `res/values/strings.xml` (change), `feature/detail/impl/test/.../DetailViewModelTest.kt` (change)
      Check: `./gradlew :feature:detail:impl:testDebugUnitTest --rerun`
- [x] 14. The rule (T-20): `DetailViewModel` takes no `SavedStateHandle`, so values and locks stay out of the saved state.
      Files: `architecture-tests/.../DetailRulesTest.kt` (change)
      Check: `./gradlew :architecture-tests:test --rerun`
- [x] 15. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull request 5f: `milestone-4/5f-shuffle-button`

From here Shuffle works: the template stays and every value changes.

- [x] 16. The Shuffle button in the `Scaffold` of Detail, an `ExtendedFloatingActionButton` in `primary`, with the rules of "Behavior" (AC-33, AC-37, AC-39). The free space at the end of the panels. Tests T-21 to T-23.
      Files: `feature/detail/impl/.../ShuffleButton.kt` (new), `DetailScreen.kt` (change), `res/values/strings.xml` (change), `feature/detail/impl/test/.../DetailScreenTest.kt` (change)
      Check: `./gradlew :feature:detail:impl:testDebugUnitTest --rerun`
- [x] 17. The pictures of Detail are recorded again with the button, and each changed one is looked at once: the button is whole, at the bottom end, and covers no row that can't scroll clear.
      Files: changed pictures under `feature/detail/impl/src/test/screenshots/`
      Check: `./gradlew verifyRoborazziDebug`
- [x] 18. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull request 5g: `milestone-4/5g-detail-locks`

- [x] 19. `LockButton`, a `StickerToggleButton` with the lock icons, the colors of its panel and the texts "Lock %s", "Locked" and "Not locked". One at the end of the first line of each row, outside the part of a color row that opens the picker, and one at the end of each panel heading (AC-33, AC-49, AC-32). Tests T-24 and T-25.
      Files: `feature/detail/impl/.../LockButton.kt` (new), `ControlPanels.kt`, `ColorRow.kt`, `Panel.kt`, `DetailScreen.kt` (change), `res/values/strings.xml` (change), `feature/detail/impl/test/.../DetailScreenTest.kt` (change)
      Check: `./gradlew :feature:detail:impl:testDebugUnitTest --rerun`
- [x] 20. The Template card, the first panel: the cookie sticker in `primaryContainer`, the heading "Template", its lock, and the name of the component with a capital first letter (AC-33, AC-38). Test T-26.
      Files: `feature/detail/impl/.../TemplatePanel.kt` (new), `DetailScreen.kt` (change), `res/values/strings.xml` (change), `feature/detail/impl/test/.../DetailScreenTest.kt` (change)
      Check: `./gradlew :feature:detail:impl:testDebugUnitTest --rerun`
- [x] 21. The pictures of Detail are recorded again with the locks (AC-31). Two new ones, light and dark, show locked rows, a locked panel and an open template lock. Each changed or new picture is looked at once. Test T-27.
      Files: `feature/detail/impl/test/.../DetailScreenScreenshotTest.kt` (change), pictures
      Check: `./gradlew verifyRoborazziDebug`
- [x] 22. The flow `shuffle.yaml`: open "Tidal Glass", lock "Colors", tap Shuffle, the three color values of the design are still there and no message shows. Then lock the other panels, tap Shuffle, and "Everything is locked" shows. It saves nothing. Its line in `conventions.md`. Test T-28. The planner runs it once on `emulator-5554`.
      Files: `.maestro/shuffle.yaml` (new), `.claude/rules/conventions.md` (change), `evidence/flows/`
      Check: `maestro test --device emulator-5554 .maestro/shuffle.yaml`
- [x] 23. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull request 5h: `milestone-4/5h-cell-title`

- [x] 24. The title of a cell no longer breaks inside a word at 200% font size (decision 17). Read first, in the sources of the project's Compose foundation: `TextAutoSize` and `TextAutoSizeLayoutScope`. If an own `TextAutoSize` can lay the text out and look at its lines, the title uses one. If not, the longest word is measured with a `TextMeasurer`. Write which one into "Changes to the plan". Test T-29.
      Files: `core/ui/.../CellTitle.kt` (new), `DesignGridCell.kt` (change), `core/ui/test/.../DesignCellTest.kt` (change)
      Check: `./gradlew :core:ui:testDebugUnitTest --rerun`
- [x] 25. The pictures that change are recorded again and looked at once: the large font pictures of Feed, "Saved" and a collection, and others only when a title got smaller. Test T-30.
      Files: changed pictures of `:core:ui`, `:feature:feed:impl`, `:feature:library:impl`
      Check: `./gradlew verifyRoborazziDebug`
- [x] 26. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull request 5i: `milestone-4/5i-grid-place`

- [x] 27. `DesignGrid` keeps its place after a turn (AC-29). The test first: a grid of 2 columns is scrolled by one row, restored with 4 columns, and restored with 2 columns again. It fails first, and that output is saved. Then the fix of "Behavior". Test T-31.
      Files: `core/ui/.../DesignGridPlace.kt` (new), `DesignGrid.kt` (change), `core/ui/test/.../DesignGridTest.kt` (change), `evidence/fail-first/grid-place.txt`
      Check: `./gradlew :core:ui:testDebugUnitTest --rerun`, then `./gradlew verifyRoborazziDebug`: no picture changes.
- [x] 28. One run on `emulator-5554`, by the planner: Feed scrolled by one row, a turn to landscape and back, and "Paper Lantern" is the first title again. Test T-32.
      Files: `evidence/grid-place/`
- [x] 29. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull request 5j: `milestone-4/5j-part-5-reports`

- [x] 30. The test that "Try again" has 48 dp to the touch (AC-32, open since part 2). Test T-33.
      Files: `app/test/.../DatabaseErrorScreenTest.kt` (change)
      Check: `./gradlew :app:testDebugUnitTest --rerun`
- [x] 31. The device runs, by the planner, each once. On `emulator-5554`: a locked panel and a changed value stay after a turn (T-34). On `Motif_No_Model` with the release build: `shuffle.yaml` in airplane mode (T-35), and one drag of "Blur" with `scripts/frame_times.py` (T-36). Then all thirteen flows (T-37).
      Files: `evidence/device-runs.md`, `evidence/flows/`, `evidence/frame-times/`
- [x] 32. The docs say what was built: the progress line, the number of flows and the place of `presets.json` in `docs/motif.md`; the screens, the tests and the known gaps in `docs/project-overview.md`; the shared parts in `.claude/rules/conventions.md`; the status of part 5 in `parts.md`.
      Files: those four files
- [x] 33. Every check again from scratch on the last commit, with its output in `evidence/end-of-part/`: `./gradlew check --rerun-tasks` with its result files, `./gradlew verifyRoborazziDebug`, `./gradlew assembleRelease`, and the Python tests. Test T-38.
- [x] 34. The security report, then the test report, each by a new Opus 5.6 agent. The tester reads the finished security report.
      Files: `security-report-part-5.md`, `test-report-part-5.md`
- [x] 35. The ticks of this plan and the status of part 5.

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-45 | unit | Given a style with a range outside its shared token, a low end above its high end, an option that the shared token lacks, a number range for an option token, no options, or an unknown token, then it is refused. Given a palette without one of the five colors or with a sixth, a tone without a palette, or a blank name, then it is refused. Given the values of the brief, then they are accepted | `PresetsTest` |
| T-2 | AC-45 | unit | Given a small file, then `parsePresets` gives its styles and tones. Given a broken entry, then the message names it | `PresetsJsonTest` |
| T-3 | AC-45 | unit | Given `presets.json`, then it has the 7 styles and the 7 tones of the brief by name, and "glassmorphism" and "neon" have the values of the brief. Every palette with every style has a text contrast of at least 4.5 to 1, at both ends of the style's surface opacity. The tester also compares the file with the JSON of section 6.8 once, by a script | `PresetsFileTest` |
| T-4 | AC-34 | unit | Given locked tokens, then they keep their values. Given a locked template, then it stays | `ShuffleTest` |
| T-5 | AC-36 | unit | Given one style and one tone, then every open token that the style names is in its range, every open color is the color of the palette, and a token that the style does not name is in its shared range | `ShuffleTest` |
| T-6 | AC-35 | unit | Given a locked white text, a light tone and a dark tone, then the dark tone is picked. Given an open text and a locked background on which no palette text can be read, then the text is black or white with at least 4.5 to 1. Given a locked gray text on a locked gray background, then both stay, and the pair with the best contrast is picked | `ShuffleTest` |
| T-7 | AC-38 | unit | Given an open template lock and two templates of the type, then the result has one of them and never one of another type. Given a new template, then the texts are its defaults, a locked token that it has keeps its value, and a token that it lacks is gone. Given the only template of its type, then it stays | `ShuffleTest` |
| T-8 | AC-39 | unit | Given every token and the template locked, then the result is `EverythingLocked`. The same with an open template lock and one template of the type. Given a spring press and every row that shows locked, then `pressDuration` does not change and the result is `EverythingLocked` | `ShuffleTest` |
| T-9 | AC-48 | unit | Given a shuffle that gave a value of the style, then the style tags are replaced by the picked style. Given one that gave a color, then the tone tags are replaced by the picked tone. Given every color locked, then the tone tags stay. Every other tag stays. Given five tags afterwards, then four are kept, the new ones first. `ShuffleDesign` gives the same result as the function with the files of the repository | `ShuffleTest`, `ShuffleDesignTest` |
| T-10 | AC-34, AC-35, AC-36, AC-48 | unit | Given each of the 10 sample designs, the real templates and `presets.json`, when it is shuffled 100 times with a seed and random locks, then every locked token is unchanged, the template is unchanged when locked and of the same type when not, every open token is in the range of the picked style or of its shared token, every open color is of one palette of the picked tone, the text contrast is at least 4.5 to 1, and `validateRecipe` accepts the result with no repair | `ShuffleOfSamplesTest` |
| T-11 | Decision 17, AC-50 | unit, fails first | Given a stored design with a component type that the app does not know, when a copy is saved, then the answer is `Failed` and no row is added | `RoomDesignRepositoryTest` |
| T-12 | AC-13, AC-48 | unit | Given a recipe with another template of the type and new tags, when a copy is saved, then the row has that template and those tags, the parent and the title of the parent | `RoomDesignRepositoryTest` |
| T-13 | AC-32, AC-33 | UI, picture | Given a toggle with own colors, then name, role, state and 48 dp are as before. The sheet of stickers shows the three new icons | `StickerToggleButtonTest`, `StickerSheetScreenshotTest` |
| T-14 | AC-38 | unit | Given a design that was just opened, then the template is locked and no token is | `DetailViewModelTest` |
| T-15 | AC-33, AC-49 | unit | Given `SetTokenLocked`, then the token is locked or open again. Given `SetPanelLocked`, then every token of the panel is locked, or open again. Given a spring press and a locked "Press" row, then the Motion panel reads as locked | `DetailViewModelTest` |
| T-16 | AC-34, AC-37 | unit | Given a locked token, when `Shuffle` comes, then the recipe and the prompt change, the locked token keeps its value, and the design reads as not saved. Only fakes of the design repositories are used | `DetailViewModelTest` |
| T-17 | AC-39 | unit | Given every token and the template locked, when `Shuffle` comes, then the recipe is unchanged and the message is `EVERYTHING_LOCKED`. `DismissMessage` clears it | `DetailViewModelTest` |
| T-18 | AC-13, AC-48 | unit | Given a shuffle, when Save comes, then `saveCopy` gets the shuffled recipe with its tags, Detail shows the copy as saved, and the locks are as before | `DetailViewModelTest` |
| T-19 | AC-38 | unit | Given an open template lock and two card templates, when a shuffle picks the other one, then the state holds its manifest, the texts are its defaults, and a highlighted token that it lacks is cleared | `DetailViewModelTest` |
| T-20 | AC-29 | architecture | `DetailViewModel` has no `SavedStateHandle` | `DetailRulesTest` |
| T-21 | AC-33, AC-32 | UI | Given Detail with a design, then a button named "Shuffle" shows with at least 48 dp. It still shows after the panels are scrolled to their end and while the design is expanded. The last row is then not under it. A tap sends `Shuffle` | `DetailScreenTest` |
| T-22 | AC-33 | UI | Given a window 412 dp high, then the button shows no word and is still named "Shuffle". Given a design that was not found, a loading Detail or an open keyboard, then no button shows | `DetailScreenTest` |
| T-23 | AC-39 | UI | Given the message `EVERYTHING_LOCKED`, then the snackbar "Everything is locked" shows | `DetailScreenTest` |
| T-24 | AC-33, AC-32 | UI | Given each row, then it has a switch "Lock Background" and so on, with the state "Not locked" or "Locked", at least 48 dp, and no touch target shared with another control. A tap sends `SetTokenLocked`. Given a locked row, then its slider still sends `SetToken` | `DetailScreenTest` |
| T-25 | AC-49, AC-32 | UI | Given a panel, then its heading has a switch "Lock Colors" and so on. It reads "Locked" when the state says so. A tap sends `SetPanelLocked` | `DetailScreenTest` |
| T-26 | AC-33, AC-38, AC-32 | UI | Given Detail, then the first panel has the heading "Template", the text "Music player card" and a switch "Lock template" that reads "Locked". A tap sends `SetTemplateLocked(false)` | `DetailScreenTest` |
| T-27 | AC-31 | picture | Given Detail at 360, 412 and 600 dp, as a pane of 344, 584 and 704 dp, half open, in landscape and at 200% font size, in light and dark, with the locks and the button, then no text or control is cut. Two more pictures show locks that are on | `DetailSizesScreenshotTest`, `DetailScreenScreenshotTest` |
| T-28 | AC-34, AC-39 | e2e | `shuffle.yaml`, as step 22 says | `.maestro/shuffle.yaml` |
| T-29 | Decision 17, AC-31 | UI | Given the 10 sample titles in a cell at 360 dp wide and 200% font size, then no line ends inside a word. Given one word that is too long at the smallest size, then the title still shows | `DesignCellTest` |
| T-30 | AC-31 | picture | Given Feed, "Saved" and a collection at 200% font size, then no title breaks inside a word | The sizes tests of Feed and Library |
| T-31 | AC-29 | UI, fails first | Given a grid of 2 columns scrolled by one row, when it is restored with 4 columns and then with 2 columns, then the third design is the first one in view again | `DesignGridTest` |
| T-32 | AC-29 | device | Given Feed on the emulator scrolled by one row, when the phone turns to landscape and back, then "Paper Lantern" is the first title | `evidence/grid-place/` |
| T-33 | AC-32 | UI | "Try again" has at least 48 dp to the touch | `DatabaseErrorScreenTest` |
| T-34 | AC-29 | device | Given Detail with the Colors panel locked and a changed corner radius, when the phone turns, then the lock reads "Locked" and the value stays | `evidence/device-runs.md` |
| T-35 | AC-37 | device | Given the release build on the emulator with no model, in airplane mode, then `shuffle.yaml` passes | `evidence/flows/` |
| T-36 | AC-40, early | device | Given the release build on the emulator with `-gpu host`, when "Blur" of "Tidal Glass" is dragged, then at least 90% of the frames are within 32 ms | `evidence/frame-times/` |
| T-37 | AC-43, early | e2e | All thirteen flows pass, each once | `evidence/flows/` |
| T-38 | AC-42 | check | `./gradlew check --rerun-tasks`, `verifyRoborazziDebug`, `assembleRelease` and the Python tests pass on the last commit | `evidence/end-of-part/` |

AC-29 passes in this part with T-20, T-31, T-32 and T-34, on top of what parts 3 and 4 showed. AC-31 passes with T-27 and T-30 and the pictures of parts 2 to 4. AC-32 passes with T-13, T-21, T-24 to T-26 and T-33.

What can run here: unit, UI and picture tests run on the computer. No emulator is running now. The planner starts `Pixel_10_Pro_XL` and `Motif_No_Model` when a device step comes.

## Points of earlier reports

| Point | From | In this plan |
|---|---|---|
| `saveCopy` trusts the stored component type | Security reports of parts 2, 3 and 4, decision 17 | Step 9 |
| Values and locks that must live through a turn stay in the ViewModel | Security reports of parts 2 and 3 | "Approach", step 14 |
| A title in a cell breaks inside a word at 200% font size | Test reports of parts 2 and 4, decision 17 | Steps 24 and 25 |
| Feed comes back one row higher after a turn | Test report of part 3, question 1 | Steps 27 and 28 (your answer of today) |
| No test measures the 48 dp of "Try again" | Test report of part 2 | Step 30 |
| The tick that is a moment late in the sheet | Test report of part 4, question 1 | Accepted, not built (your answer of today). A known gap in step 32 |
| A try with a screen reader in part 5 | Test report of part 3, question 4 | Not done. The tests read names, roles and states. It stays under "Not verified" |
| Feed, "Saved" and Detail as panes at 200% font size | Test report of part 3 | Not added. AC-31 names each size by itself, and each has its picture. It stays under "Not verified" |
| Decision 20 has no test | Test reports of parts 3 and 4 | Not added. No criterion of this part asks for it |

## Decisions to check

From your answers of today:

1. **The scroll place is fixed in this part,** in its own pull request (5i).
2. **Locks win over the contrast rule.** AC-35 gets the words "when a token that is not locked can reach it".
3. **An open template lock picks any template of the type,** the current one too.
4. **The late tick in the sheet is accepted.**

Choices of this plan:

5. **The pick of style and tone is random among the pairs that keep the text readable,** not among all 49. AC-36 gets these words. With `text` locked on a dark design, most shuffles end in the tones "neon" and "midnight", because only they are dark.
6. **Shuffle changes only rows that show.** "Everything is locked" also shows when the only open token has no row, and when the template lock is open but the type has one template. AC-39 gets these words. Today every button design has one template, so its open template lock changes nothing.
7. **A design keeps at most 4 tags after a shuffle,** the picked style and tone first. A design with 4 other tags loses two of them.
8. **No Shuffle button while the keyboard is open.** It would lie over the hex field.
9. **A copy saved after a shuffle has the source `EDIT`,** as every copy made in Detail. No screen reads the source yet.
10. **`TemplateRepository` reads the presets.** No repository of its own.
11. **A text that can't be read after every try becomes pure black or white,** not the near-black and near-white of the validator. Those two reach only 4.2 to 1 on a middle gray.
12. **Eleven pull requests** (ten in the first plan, before 5b became two). The Detail pictures are recorded twice, in 5f and in 5g, because the button and the locks are two pull requests.

## Needs approval

- **A download:** three icon files of about 1 KB each from `google/material-design-icons`, Apache 2.0, as in parts 2 and 4.
- **Two emulators are started** by the planner for the device steps, and airplane mode is turned on and off on `Motif_No_Model` once.
- Nothing else. No new library, no change of the database, no change of an `api` module, and no use of the vivo.

## Risks

| Risk | What we do |
|---|---|
| An own `TextAutoSize` can't see the lines of the text | Step 24 names the second way, with a `TextMeasurer` |
| The fix of the scroll place is not the cause that the tester guessed | The test of step 27 fails first. If it passes before the fix, the builder stops and reports |
| The locks make the rows higher, and a row is cut at 360 dp or 200% font size | The pictures of step 21 show it. A cut row is fixed in 5g |
| The Shuffle button covers a control that can't scroll clear, such as the size buttons in landscape | The pictures of step 17 show it. The builder stops and reports with the picture |
| The UI of the locks grows past 600 lines | 5g is split after step 19 |
| A seed of T-10 finds a design and locks for which no pair reaches 4.5 | The simulation found none in 19,200 tries. If one shows, the builder reports the case, and the test says which locks may fall under 4.5 |
| The icons can't be downloaded | Stop and report. No icon is drawn by hand |
| A flow fails on the emulator for a reason of the emulator | One retry, then stop and report |

## Changes to the plan

- **Step 3:** `TemplateRepository` has two implementations, not three: `AssetTemplateRepository` and `FakeTemplateRepository`. Nothing else had to change.
- **Step 5:** `Presets` refuses an empty list of styles and an empty list of tones, with one test in `PresetsTest`. Shuffle can't pick from an empty list. Not in the plan before.
- **Step 7:** `Recipe.toRaw()` moved from `SampleRecipesTest` to `RawRecipes.kt` in the same test folder, because the new test needs it too.
- **Size of 5b:** with the test of step 7 it had about 700 changed lines without docs, more than the limit of about 600. So it is two pull requests: 5b holds steps 5 and 6, and 5b2 holds steps 7 and 8. `./gradlew check` ran once, on the code of both.
- **Step 13:** `DetailScreenTest` changed too. It builds a `DetailViewModel`, which now needs `ShuffleDesign`, and its test of the snackbars goes through every message. So that test now also shows "Everything is locked", which is T-23 of step 16.
- **Step 13, T-19:** the ViewModel takes no `Random`. The test shuffles until the other template comes, at most 50 times. With two templates it fails by chance once in 2^50 runs.
- **Step 16, T-23:** no new test. The snackbar test that step 13 changed already shows it.
- **Step 16, expanded design:** the button would lie over the size switch, which does not scroll. So on a phone the design ends one button higher while it is expanded. When the design is beside the panels, the size switch keeps the width it has with the panels, and the button is at its right. There the button covers 8 dp of the lower right corner of the design, but no control. `Stage.kt` and `LowWindow.kt` changed too.
- **Step 16, free space:** it is 72 dp, the button and one margin. The other margin is the padding that the screen already has below the panels.
- **Step 16, two older tests of `DetailScreenTest`:** a row that is only just scrolled into view can be under the button. So one test now scrolls the panels to their end before its tap, and one opens the color row by its action and not by a touch.
- **Step 17:** 39 pictures changed. In `controlsLight` and `controlsDark` the button covers the end of "Press duration", because the panels are not scrolled there. The row scrolls clear in the app. Step 21 can make that window higher, because the Template card needs more height too.
- **Step 19, color row:** with the lock there was no room for the word "Background" in the panel of a 600 dp window at 200% font size. So when the hex value has no room beside the label, it goes with its arrow below the whole label, and starts under the color circle. On one line the row looks as before. In a 600 dp window "Background" takes two lines at the normal font size too.
- **Step 19, slider row:** 2 dp more between the first line and the slider, also in the color picker. The slider takes a touch a little above its line, and that part lay on the touch target of the lock.
- **Step 19, `ControlPanels`:** it takes the whole `DetailUiState`, because it now needs the locks too. So `ColorPickerTest` changed in one place.
- **Step 20, older tests of `DetailScreenTest`:** the Template card moves the other panels down. So one test got a higher window, two others an even higher one, and one now looks at the heading "Template" instead of "Prompt".
- **Step 21:** 40 pictures changed and 2 are new. The pictures of the sizes start at the top of the panels, so most of them show only the lock of the Template card. The rows with their locks at 360 dp, and at 200% font size at 360 and 600 dp, were looked at once in pictures that are not kept. The tests of the labels at 200% font size hold these rows.
- **Step 22:** the flow passed on `emulator-5554` at its first run, in about 2 minutes, with the debug build of this pull request. The locking of one panel is its own file, `.maestro/shared/lock-panel.yaml`, because the flow needs it four times.
- **Step 24, the way:** the title uses an own `TextAutoSize`, `WholeWordsAutoSize` in `CellTitle.kt`. Its scope lays the text out at a font size, and the layout knows the width of its longest word (`minIntrinsicWidth`). So it needs no `TextMeasurer`. It starts at the size of `titleSmallEmphasized` and goes down by 1 sp until that word fits, at most to 9 sp (decision 44). The width of a word that is not the last one includes the space after it, so a title can be 1 sp smaller than it must be. The line height gets smaller with the title, as in `FittingTitle`.
- **Step 24, the smallest size:** the plan first said `labelSmall`, which is 11 sp. At 360 dp and 200% font size the title has 86 dp, and at 11 sp "Orchard" needs 91 dp and "Concrete" 101 dp. So "Quiet Orchard" and "Concrete Hour" still broke. With 9 sp, the developer's answer (decision 44), T-29 holds for all 10 titles.
- **Step 25:** 6 pictures changed, light and dark of Feed, "Saved" and a collection at 200% font size. In each only "Midnight Aquarium Lounge" got smaller, to 10 sp. Its three words need three lines, and a title keeps two (decision 45), so it ends in "Aquariu…". It no longer breaks "Midnight". No picture at the normal font size changed.
- **Step 27, a turn during a fling:** while the grid still moves, it saves the place it has at that moment and not the end of the scroll before. Without this a turn or a tap on the bar in the middle of a fling would go back to an old place.
- **Step 27, not covered:** the saved place is an index, not a design. When a design is added or removed above the place and the grid is not scrolled after it, a new grid starts one design off. Before, the grid followed its first design while it was on the screen. No test holds this.
- **Step 28:** the run passed at its first try, with the debug build of 5i before decision 44, which has the same grid code. Feed was scrolled past its first row, so "Paper Lantern" was the first title, at y 711 px. In landscape the grid showed the row of four with "Tidal Glass" first. After the turn back "Paper Lantern" was first again at y 711 px. The texts, their places and three screenshots are in `evidence/part-5/grid-place/`.
- **Step 32, known gaps of earlier parts:** the line about Feed that comes back one row higher after a turn is gone from `docs/project-overview.md`, because step 27 fixed it. The line about a title that breaks inside a word now says what is left of it. The late tick in the sheet (decision 37) is new there.
- **Step 32, a window with one pane and a rail:** Feed could come back from Detail one row higher there too. The saved place of step 27 may have changed that. Nobody tried it, so the known gap stays and says so.
- **Step 31, `slider-ends.yaml`:** the flow failed on `emulator-5554`, because its fixed heights did not fit the higher rows with their locks. It changed in 5j and not in 5g, because 5g ran only `shuffle.yaml`. The planner measured the new heights on the emulator. "Corner radius" in portrait is dragged at 80% and not at 79%, and the extra swipe before it is gone, because one swipe now brings the slider there. "Hue" is dragged at 76% and not at 81%. "Corner radius" in landscape is dragged at 50% and not at 60%. The second run of the flow passed.
- **Step 31, the runs:** on 27 December 2026, with the debug build and the release build of the code of 5i. T-34 passed: "Corner radius, 2 dp" and the closed lock of "Colors" were the same after a turn to landscape and back. T-35 passed: `shuffle.yaml` on the release build with airplane mode on and no network. T-36 passed: 95 frames, 96.8% within 32 ms. T-37: all thirteen flows passed, eight with the debug build on `emulator-5554` and eight with the release build on `emulator-5556`. `smoke.yaml`, `save.yaml` and `shuffle.yaml` ran with both builds. Only `slider-ends.yaml` needed its second run. The notes are in `evidence/part-5/device-runs.md`.
- **Step 31, device time:** about 25 minutes on the two emulators, of which 6 were for the new heights of `slider-ends.yaml`. That is more than the 15 minutes of one pull request.
- **Step 33:** every automatic check ran from scratch on commit `4342536`, by the planner. `./gradlew check --rerun-tasks`: 806 tasks, all executed, 1411 tests in 18 modules, none failed and none skipped. `./gradlew verifyRoborazziDebug`: passed, no picture differs from its baseline. `./gradlew :app:assembleRelease --rerun-tasks`: passed, 564 tasks, all executed. The 36 tests of the Python scripts: passed. Each ended with exit code 0. The outputs and the result files are in `evidence/part-5/end-of-part/`. The commits after `4342536` change only Markdown files.
- **Step 34, the security report:** ready. Nothing must be fixed, nothing should be fixed, and it has four notes. One note is new: a slider or a lock that changes while a shuffle runs can be overwritten by its result. The known gaps of `docs/project-overview.md` name it. `saveCopy` and "values and locks stay in the ViewModel" are closed. The security tester used `emulator-5556` for about 8 minutes and ran `./gradlew lintRelease` once.
- **Step 34, the test report:** ready. All 13 criteria of the part pass, AC-40, AC-42 and AC-43 hold early, and all 38 test cases pass. The tester made one run of its own of 3 minutes on `emulator-5556`, and turned airplane mode on and off there a second time for it. The plan had asked for that once.
- **Step 34, a weak spot that stays:** `shuffle.yaml` checks that the locked colors stay, and not that an open value changes. So it would also pass if the first tap on Shuffle changed nothing. `DetailViewModelTest` and the tester's run show the change. The flow did not change after the report, because every single value can come out the same by chance.
- **Step 35:** the ticks, the status of part 5 in `parts.md`, and the results in `docs/motif.md` and `docs/project-overview.md`, by the planner.

