# Milestone 4, part 3: two panes and the foldable plan

Status: Approved

Part 3 of `parts.md`, in seven stacked pull requests: 3a to 3g. It completes AC-24, AC-25, AC-26, AC-27 and AC-28 of `requirements.md`. It also shows AC-29 without the locks, and the pictures of AC-31 for Feed, "Saved" and Detail as panes.

After this part a window from 840 dp wide and 480 dp high shows Feed or "Saved" on the left and Detail on the right, with the rail beside them. The first design is selected by itself. On a foldable that is half open with the fold level, Detail shows the design above the fold and the controls below it.

Written at commit `520ed5a` on 26 December 2026. Kotlin code follows `.claude/rules/clean-code.md`, `conventions.md` and `preferences.md`.

## Approach

- **The panes come from the library.** `ListDetailSceneStrategy` of `adaptive-navigation3` is given to `NavDisplay`, as the brief asks. The app gives it its own directive: one or two panes, the width of the left pane, no space between the panes. So the rule for the window is own code that a unit test checks, and the library only draws.
- **All of it stays in `:app`.** `:app` says which key is a left pane and which is the right pane, and it puts the name of the destination into the key of each entry. The features don't name the pane library.
- **The selected design is the Detail key on the back stack.** Nothing new is stored. A tap on another design takes the place of the Detail on top. With two panes and no Detail on top, the list selects its first design.
- **A screen learns "two panes" from a CompositionLocal.** Navigation 3 keeps an entry as long as its key is on the back stack, so a parameter of an entry builder would keep its first value after a turn of the device.
- **Detail reads the fold itself** and gets it as a value, so screenshot tests draw a folded Detail without a device.
- **The first pull request proves the library** with tests that stay: the three widths, one pane in a small window, Back with two back stacks, and the same design in both back stacks. If one of them can't pass, the builder stops and reports. An own scene strategy is the fallback of `parts.md`, and it needs a yes first.

## Architecture

```mermaid
flowchart TD
    subgraph appModule[":app"]
        MotifApp["MotifApp (changed: gives NavDisplay the pane strategy, provides LocalShowsTwoPanes)"]
        Layout["PaneLayout, paneLayout(window) (new): one pane, or two with 400, 600 or 800 dp"]
        Scenes["PaneScenes (new): the strategy and the role of each key. The only file with the adaptive opt-in"]
        Placeholder["PickADesign (new)"]
        Stacks["BackStacks (changed: an entry carries its destination)"]
        Place["showsNavigation (changed: the rail stays when Detail is a pane)"]
    end
    subgraph features["features"]
        Feed["Feed (changed: selected cell, first design selected by itself)"]
        Library["Library (changed: the same)"]
        Detail["Detail (changed: no Back button as a pane, layout around the fold)"]
        Fold["TabletopFold (new, in Detail): reads the fold"]
    end
    subgraph corePresentation["core, presentation"]
        Grid[":core:ui DesignGrid (changed: selectedDesign), SelectFirstDesign (new)"]
        Navigator[":core:navigation Navigator (changed: showDetail, keyAbove), LocalShowsTwoPanes (new)"]
    end
    subgraph libraries["new libraries"]
        Nav3Adaptive["adaptive-navigation3, adaptive-layout 1.3.0"]
        Adaptive["adaptive 1.3.0 (already in the app through the navigation suite)"]
    end

    MotifApp --> Layout
    MotifApp --> Scenes
    MotifApp --> Stacks
    MotifApp --> Place
    Scenes --> Placeholder
    Scenes --> Nav3Adaptive
    Stacks --> Scenes
    Feed --> Grid
    Library --> Grid
    Feed --> Navigator
    Library --> Navigator
    Detail --> Navigator
    Detail --> Fold
    Fold --> Adaptive
```

## Main flow

```mermaid
sequenceDiagram
    participant U as User
    participant A as MotifApp
    participant S as Pane strategy
    participant F as Feed entry
    participant N as Navigator
    participant D as Detail entry

    U->>A: opens the app in a window of 1280 x 800 dp
    A->>A: paneLayout(window) = two panes, left pane 600 dp
    A->>S: directive with 2 parts and 600 dp
    S-->>U: Feed on the left, "Pick a design" on the right
    F->>F: two panes, Feed is on top, the grid has a first design
    F->>N: showDetail(DetailNavKey(first design))
    S-->>U: Feed with the outline on the first cell, Detail on the right, no Back button
    U->>F: taps another design
    F->>N: showDetail(DetailNavKey(other design))
    Note over N: the Detail on top is replaced, the stack stays two screens high
    U->>A: turns the device, the window is 800 x 1280 dp
    A->>A: paneLayout(window) = one pane
    S-->>U: Detail of the same design fills the window, with a Back button and no rail
    alt the grid has no design
        S-->>U: the right pane shows "Pick a design"
    end
```

## Data and API

```kotlin
// :core:navigation

class Navigator(...) {
    // as today, and:
    fun showDetail(key: NavKey)            // takes the place of a screen of the same type on top, else goes on top
    fun keyAbove(key: NavKey): NavKey?     // the screen that lies on `key` in its back stack
}

val LocalShowsTwoPanes: ProvidableCompositionLocal<Boolean>   // false by default. Only :app provides it

// :core:ui

@Composable fun DesignGrid(
    cells: List<DesignCell>,
    onDesignClick: (DesignId) -> Unit,
    onSavedChange: (DesignId, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    selectedDesign: DesignId? = null,      // its cell has the outline and is read as selected
    header: (@Composable () -> Unit)? = null,
)

@Composable fun SelectFirstDesign(cells: List<DesignCell>, onSelect: (DesignId) -> Unit)

// :feature:feed:impl and :feature:library:impl
// FeedScreen and LibraryScreen get selectedDesign: DesignId?

// :feature:detail:impl

@Composable internal fun DetailScreen(
    state: DetailUiState,
    onAction: (DetailAction) -> Unit,
    onBack: (() -> Unit)?,                 // null when Detail is a pane: no Back button
    modifier: Modifier = Modifier,
    tabletopFold: Rect? = null,            // the fold in the window, when the device is half open with the fold level
)

@Composable internal fun tabletopFold(): Rect?   // TabletopFold.kt

// :app

internal sealed interface PaneLayout {
    data object OnePane : PaneLayout
    data class TwoPanes(val listPaneWidth: Dp) : PaneLayout
}
internal fun paneLayout(window: DpSize): PaneLayout
internal fun showsNavigation(key: NavKey, layout: PaneLayout): Boolean

// PaneScenes.kt
@Composable internal fun rememberPaneSceneStrategy(layout: PaneLayout): SceneStrategy<NavKey>
internal fun paneMetadata(key: NavKey, destination: NavKey): Map<String, Any>

// PickADesign.kt
@Composable internal fun PickADesign(modifier: Modifier = Modifier)
```

No nav key changes, so no `api` module changes and no ABI dump changes. No table and no DAO changes.

**What the library gives, and where it was seen**

| Fact | Seen on |
|---|---|
| 1.3.0 of 12 August 2026 is the stable version of `adaptive`, `adaptive-layout` and `adaptive-navigation3` | The release page of Material 3 adaptive |
| `ListDetailSceneStrategy.listPane(sceneKey, detailPlaceholder)`, `detailPane(sceneKey)` and `preferredPaneSize(width, height)` give the metadata of an entry | The reference page of `ListDetailSceneStrategy` |
| `PaneScaffoldDirective` holds `maxHorizontalPartitions`, `horizontalPartitionSpacerSize`, `defaultPanePreferredWidth` and `excludedBounds` | The reference page of `PaneScaffoldDirective` |
| `currentWindowAdaptiveInfoV2()` needs no opt-in. `Posture.isTabletop` is true for a level fold that is half open, and `HingeInfo.bounds` is in the coordinates of the window | The sources of `adaptive` 1.3.0 in the Gradle cache |
| `rememberListDetailSceneStrategy(..., directive = ...)` needs the opt-in `ExperimentalMaterial3AdaptiveApi`. The strategy shows two panes when the directive allows two parts, and gives the entries to the single pane of `NavDisplay` when it allows one | The source on the main branch, not the one of 1.3.0. Assumed for 1.3.0 |
| Back with two panes leaves the list and its Detail together, and calls `onBack` once for each entry it removes. Entries with another `sceneKey` are left alone | The source on the main branch. Assumed for 1.3.0. Step 4 proves it with tests |
| `rememberDecoratedNavEntries` makes an entry once and keeps it while the back stack holds its key | The sources of Navigation 3 1.2.2 in the Gradle cache |

## Behavior

**One pane or two**

- **The rule.** Two panes when the window is at least 840 dp wide and at least 480 dp high. One pane in every other window. The left pane is 400 dp wide from 840 dp, 600 dp from 1200 dp and 800 dp from 1600 dp. The window size comes from `LocalWindowInfo`, as for the bar and the rail.
- **The columns** follow from the width: `AtLeastColumns` gives 2, 3 and 4 columns in a pane of 400, 600 and 800 dp. No new rule.
- **The right pane** takes the rest of the width. There is no space between the panes: the grid and Detail each have their own 16 dp.
- **Which screens are panes.** Feed and Library are left panes. Detail is the right pane. Every other screen fills the window, as today.
- **One pane** is as today: the grid fills the window, and Detail opens full screen with a Back button and no rail.

**The selected design**

- **It is the Detail key** that lies on the list in its back stack. Each destination has its own.
- **By itself.** With two panes, when the list is on top of its back stack and its grid has a design, the first design of the grid is opened in the right pane. This also happens after "Choose a model" and after Back from Settings.
- **A tap on a cell** opens that design. A Detail that is on top is replaced, so the back stack never holds two of them. Changes of the replaced design that were not saved are lost, as when Detail is left (decision 1 of `requirements.md`).
- **The selection only changes by a tap.** A selected design that leaves the grid stays in the right pane: a design of "Saved" that is no longer saved, or one that the tag filter hides. No cell has the outline then.
- **The selected cell** has an outline of 3 dp in `primary` around its card and is read as selected. Only with two panes.
- **No design.** With two panes, when the grid is empty and nothing is selected, the right pane shows the ghost sticker and "Pick a design".
- **From two panes to one.** The back stack stays as it is. So Detail of the selected design fills the window, also when the app selected it. Back shows the list.
- **From one pane to two.** A Detail that was open is the right pane, and the list below it is the left pane. With the list on top, the first design is selected.

**Back, the bar and the rail**

- **The rail** shows with two panes, also while Detail is the right pane. A Detail that fills the window still has no bar and no rail.
- **Back with two panes.** On Feed with its Detail: the app closes. On Library with its Detail: Feed shows. The Detail of Library leaves its back stack then, so Library selects its first design the next time.
- **Back while the design is expanded** makes it small again first, as today.
- **A tap on the selected item of the rail** goes to the first screen of the destination. With two panes the first design is selected again.
- **The same design in both back stacks.** Feed and Library can both have Detail of the same design open. Each entry has the name of its destination in its key, so each has its own ViewModel and its own saved state. Changed values of one don't show in the other.

**Detail**

- **As a pane** it has no Back button. Its other buttons stay.
- **Its layout** comes from its own size, as today: side by side from 600 dp wide or under 480 dp high, else the design on top. At a window of 840 and of 1280 dp the pane is 344 and 584 dp wide, so the design is on top. At 1600 dp it is 704 dp wide, so the design is beside the controls.
- **Half open with the fold level.** The top bar, the design and the size switch are above the fold. The panels are below it. This layout comes before the side by side layout. It works in one pane and as a pane, because Detail compares the fold with its own place in the window.
- **Not around the fold:** while the design is expanded, and while the keyboard is open. Then Detail is laid out as today.
- **An upright fold** (the device open like a book) and a hinge that hides a part of the screen change nothing. The panes are not moved away from a hinge.

**What is kept (AC-29)**

- **A turn, a fold or a new window size** keeps the selected design, the changed values, the selected destination and the scroll position of the grid. The back stacks and the selected destination are saved state already. The changed values live in the ViewModel of the Detail entry.
- **What goes into saved state** is what goes there today: the nav keys with the ids of designs, the selected destination, the scroll positions and the name of the open color row. This part adds one thing: the library saves the width of the left pane, as a few numbers of the layout (see "Changes to the plan", step 4). No value of a design leaves the encrypted database.

## Steps

One Opus 5.6 builder for each pull request, in one worktree, one at a time. Each pull request has the branch below it as its base. Only 3a has `main`. Every pull request ends with `./gradlew check` passing and leaves the app working.

`...` stands for `src/main/kotlin/dev/taiphuong/motif/<module path>`, and `test/...` for the same path under `src/test/kotlin`.

Rules for every builder and tester of this part:

- Read `.claude/rules/clean-code.md`, `conventions.md` and `preferences.md` first, and follow them. No comments in code. Reread the diff before the end.
- A pull request that grows past about 600 changed lines, without pictures and generated files, is split. Stop and say where.
- One Gradle command at a time in the worktree. A rerun of unit tests uses `testDebugUnitTest --rerun`.
- Temporary files stay inside the worktree, in `build/<role>-tmp/`, never in the system temp folder. No delete outside the worktree. No large probe files.
- Every `adb` and `maestro` call names its emulator. Never an uninstall, a clear or a build signed with the fake key on `emulator-5554`. The vivo is attached and is not used. No serial number of a real device in a tracked file.
- The planner runs the device steps, not the builder.
- Commits and pull requests have no attribution lines.
- A new or changed picture is looked at once. `verifyRoborazziDebug` runs in its own call.

### Pull request 3a: `milestone-4/3a-pane-scenes`

The libraries and the proof that they do what this plan needs. `NavDisplay` of the app does not get the strategy yet, so the app works as before.

- [x] 1. The documents of this plan go in as the first commit: `requirements.md` (decisions 18 to 22, the answer about the foldable emulator), `design.md` (the rules of "Two panes"), `parts.md` (the pull requests of part 3) and `plan-part-3.md`.
      Files: `docs/features/milestone-4-library/*.md`
      Check: `git status` shows nothing else.
- [x] 2. The libraries. Add `androidx.compose.material3.adaptive:adaptive`, `adaptive-layout` and `adaptive-navigation3` to the catalog and the last two to `:app`. When the Compose BOM sets their version, they get no version, as the navigation suite. When it does not, one pinned version `1.3.0`. `:app` gets `:feature:detail:api` as `implementation`. Read the sources of the two libraries before any code: `rememberListDetailSceneStrategy`, the metadata functions, the opt-in, how one or two panes are picked, and how the left pane gets its width. Write what differs from "What the library gives" into "Changes to the plan".
      Files: `gradle/libs.versions.toml`, `app/build.gradle.kts` (change)
      Check: `./gradlew :app:assembleDebug`, and `./gradlew :app:dependencies --configuration releaseRuntimeClasspath` shows 1.3.0 for the three.
- [x] 3. `PaneLayout` and `paneLayout(window)` (AC-24, AC-26). Test T-1.
      Files: `app/.../PaneLayout.kt` (new), `app/test/.../PaneLayoutTest.kt` (new)
      Check: `./gradlew :app:testDebugUnitTest --rerun`
- [x] 4. The strategy, proven (AC-24, AC-25, AC-26, AC-22). `PaneScenes.kt` holds `rememberPaneSceneStrategy` and `paneMetadata`, and is the only file with the opt-in. `PickADesign` draws the ghost sticker and the text, which is a string of `:app`. `BackStacks.kt` gives each entry the name of its destination in its content key and the pane metadata of its key. Tests T-3 to T-7 draw `NavDisplay` with the real strategy, the real back stacks and stand-in screens.
      Files: `app/.../PaneScenes.kt`, `PickADesign.kt` (new), `BackStacks.kt` (change), `app/src/main/res/values/strings.xml` (change), `app/test/.../PaneScenesTest.kt` (new)
      Check: `./gradlew :app:testDebugUnitTest --rerun`. If T-3 to T-7 can't pass with the parameters of the library: stop and report. No own scene strategy without a yes.
- [x] 5. The rules (T-8): the opt-in `ExperimentalMaterial3AdaptiveApi` is named only in `PaneScenes.kt`, and only `:app` names the pane libraries.
      Files: `architecture-tests/.../PaneRulesTest.kt` (new)
      Check: `./gradlew :architecture-tests:test --rerun`
- [x] 6. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull request 3b: `milestone-4/3b-selected-cell`

The shared parts of the selection. Nothing uses them yet.

- [x] 7. `Navigator.showDetail` and `Navigator.keyAbove`, and `LocalShowsTwoPanes`. Test T-9.
      Files: `core/navigation/.../Navigator.kt` (change), `LocalShowsTwoPanes.kt` (new), `core/navigation/test/.../NavigatorTest.kt` (change)
      Check: `./gradlew :core:navigation:testDebugUnitTest --rerun`
- [x] 8. The selected cell and the first design (AC-25, AC-32). `DesignGrid` gets `selectedDesign`. The cell of that design has the outline and the `selected` state for a screen reader. `SelectFirstDesign` calls `onSelect` with the first design. `AtLeastColumnsTest` gets the three pane widths. `ColorSchemesTest` checks the outline against the card in every own color scheme. Tests T-10 to T-14.
      Files: `core/ui/.../DesignGrid.kt`, `DesignGridCell.kt` (change), `SelectFirstDesign.kt` (new), `core/ui/test/.../DesignGridTest.kt`, `DesignGridScreenshotTest.kt`, `AtLeastColumnsTest.kt` (change), `SelectFirstDesignTest.kt` (new), `core/ui/src/test/screenshots/*.png` (2 new), `core/designsystem/test/.../ColorSchemesTest.kt` (change)
      Check: `./gradlew :core:ui:testDebugUnitTest :core:designsystem:testDebugUnitTest --rerun`, record, look at the two pictures, verify.
- [x] 9. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull request 3c: `milestone-4/3c-lists-select`

Feed and "Saved" select. `LocalShowsTwoPanes` is still false everywhere, so the app works as before.

- [x] 10. Feed (AC-25). `FeedScreen` gets `selectedDesign` and hands it to the grid. The entry opens a design with `showDetail`, reads `LocalShowsTwoPanes`, gives the screen the design of `keyAbove(FeedNavKey)` when two panes show, and draws `SelectFirstDesign` when two panes show and Feed is on top. Tests T-15 and T-16.
      Files: `feature/feed/impl/.../FeedEntry.kt`, `FeedScreen.kt` (change), `feature/feed/impl/test/.../FeedScreenTest.kt`, `FeedSizesScreenshotTest.kt`, `ShowFeed.kt` (change), 6 new pictures
      Check: `./gradlew :feature:feed:impl:testDebugUnitTest --rerun`, record, look at the six pictures, verify.
- [x] 11. Library, the same for "Saved" (AC-25). Tests T-17 and T-18.
      Files: `feature/library/impl/.../LibraryEntry.kt`, `LibraryScreen.kt` (change), `feature/library/impl/test/.../LibraryScreenTest.kt`, `LibrarySizesScreenshotTest.kt`, `ShowLibrary.kt` (change), 6 new pictures
      Check: `./gradlew :feature:library:impl:testDebugUnitTest --rerun`, record, look at the six pictures, verify.
- [x] 12. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull request 3d: `milestone-4/3d-detail-pane`

- [x] 13. Detail as a pane (AC-26, AC-27). `onBack` of `DetailScreen` and `DetailTopBar` can be null, and then there is no Back button. The entry gives null when `LocalShowsTwoPanes` is true. Tests T-19 and T-20. Detail was never drawn under 360 dp wide: when a text or a control is cut at 344 dp, fix it in Detail and say so, or stop when the fix is not small.
      Files: `feature/detail/impl/.../DetailEntry.kt`, `DetailScreen.kt`, `DetailTopBar.kt` (change), `feature/detail/impl/test/.../DetailScreenTest.kt`, `DetailSizesScreenshotTest.kt` (change), 6 new pictures
      Check: `./gradlew :feature:detail:impl:testDebugUnitTest --rerun`, record, look at the six pictures, verify.
- [x] 14. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull request 3e: `milestone-4/3e-detail-fold`

- [x] 15. Detail around the fold (AC-28). `:feature:detail:impl` gets `adaptive`. `TabletopFold.kt` reads the posture with `currentWindowAdaptiveInfoV2()` and answers the bounds of the level fold when the device is half open, else null. `DetailScreen` gets `tabletopFold`. With a fold, and not expanded, and no keyboard, the content is laid out around it: the design and the size switch end at the top of the fold, the panels start at its bottom. Detail finds its own place in the window with `onGloballyPositioned`. The rule of step 5 grows: outside `:app`, only `TabletopFold.kt` names the adaptive library. Tests T-21, T-22 and T-8.
      Files: `gradle/libs.versions.toml` (change, when step 2 did not add `adaptive`), `feature/detail/impl/build.gradle.kts`, `feature/detail/impl/.../DetailEntry.kt`, `DetailScreen.kt` (change), `TabletopFold.kt`, `AroundFold.kt` (new), `feature/detail/impl/test/.../DetailScreenTest.kt`, `DetailSizesScreenshotTest.kt` (change), 2 new pictures, `architecture-tests/.../PaneRulesTest.kt` (change)
      Check: `./gradlew :feature:detail:impl:testDebugUnitTest :architecture-tests:test --rerun`, record, look at the two pictures, verify.
- [x] 16. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull request 3f: `milestone-4/3f-two-panes`

The panes turn on.

- [x] 17. The shell (AC-24, AC-25, AC-26, AC-21, AC-23). `MotifApp` reads the window, gives `NavDisplay` the strategy of `paneLayout`, and provides `LocalShowsTwoPanes` around it. `showsNavigation` gets the layout, so the rail stays while Detail is a pane. The pictures of the full window at 840, 1280 and 1600 dp of Feed, Library and Detail go, with their test cases: such a window now shows two panes. New pictures draw the shell with the rail, two stand-in panes and the real "Pick a design". They also close the gap of the bar and the rail at 200% font size. Tests T-2, T-23 and T-24.
      Files: `app/.../MotifApp.kt`, `NavigationPlace.kt` (change), `app/test/.../NavigationPlaceTest.kt`, `MotifNavigationScreenshotTest.kt` (change), `PaneShellScreenshotTest.kt` (new), 10 new pictures, `feature/feed/impl/test/.../FeedSizesScreenshotTest.kt`, `feature/library/impl/test/.../LibrarySizesScreenshotTest.kt`, `feature/detail/impl/test/.../DetailSizesScreenshotTest.kt` (change), 18 pictures removed
      Check: `./gradlew :app:testDebugUnitTest --rerun`, record, look at the ten pictures, verify.
- [x] 18. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.
- [x] 19. One look on a device, by the planner: the debug build of this branch on `emulator-5556`, with the window set to 1280 x 800 dp by `wm size` and `wm density`. Two panes with the rail, the first design selected, a tap on another design, a turn to one pane and back. Then the size and the density are reset.
      Files: `docs/features/milestone-4-library/evidence/part-3/panes-look/` (not in git)
      Check: four screenshots are in the folder. No pane is cut by a system bar, and no pane has an empty band. "Pick a design" does not flash at the start, or the report says that it does.

### Pull request 3g: `milestone-4/3g-part-3-reports`

- [x] 20. The new flow `.maestro/panes.yaml` (T-25), for a window from 840 dp wide and 480 dp high: Feed and Detail show together, the first design is in Detail, a tap on another design shows that one, there is no Back button, Library shows "Pick a design" when nothing is saved, and Back from Library shows Feed. It runs once on `emulator-5556` with the debug build and the wide window of step 19.
      Files: `.maestro/panes.yaml` (new), `.claude/rules/conventions.md` (change: the command)
      Check: `maestro test --device emulator-5556 .maestro/panes.yaml`
- [x] 21. The docs say what was built: the libraries, the panes, the tests and the known gaps in `docs/project-overview.md` (the gap about the grid that comes back one row higher now says "one pane with a rail"); the progress line in `docs/motif.md`; a line "Panes" in `.claude/rules/conventions.md` with `PaneScenes.kt`, `LocalShowsTwoPanes`, `SelectFirstDesign` and `selectedDesign`; the status in `parts.md`.
      Files: `docs/project-overview.md`, `docs/motif.md`, `.claude/rules/conventions.md`, `docs/features/milestone-4-library/parts.md` (change)
- [x] 22. Every automatic check again from scratch on the last commit with code, with the outputs saved in `evidence/part-3/end-of-part/` before the testers start: `./gradlew check --rerun-tasks` with its result files, `./gradlew verifyRoborazziDebug`, `./gradlew :app:assembleRelease --rerun-tasks`, and the tests of the Python scripts. Then the devices, once each:
      - `emulator-5554`, debug build over the old one: the flows that need its model file, `smoke.yaml`, `save.yaml`, `slider.yaml`, `slider-ends.yaml` and `blur.yaml`. Before `appearance.yaml` runs there, the picks are set to the defaults by taps and put back after it, or the flow runs on `emulator-5556`.
      - `emulator-5556`, release build, after an uninstall of the debug build: `smoke.yaml`, `save.yaml`, `choose-model.yaml`, `ai-models.yaml` and `appearance.yaml`. Then the wide window again, and `panes.yaml` on the release build (T-27).
      - `emulator-5556`, release build, wide window: scroll the grid, select a design, change a slider, select Library, turn the device and turn it back (T-26). Then the size and the density are reset.
      - The foldable emulator `Motif_Foldable`, which the planner makes with the profile `pixel_fold` and the system image on the computer (decision 18). Debug build: two panes with the device open, one pane after a turn, and Detail around the fold when it is half open (T-28).
      Files: `docs/features/milestone-4-library/evidence/part-3/` (not in git)
- [x] 23. The security test of the part: `security-report-part-3.md`. It runs before the tester gives a verdict.
- [x] 24. The test of the part: `test-report-part-3.md`, with a result for each criterion of this part and each test case.

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-24, AC-26 | unit | Given windows of 839 x 900, 840 x 479 and 915 x 412 dp, then one pane. Given 840 x 480 and 1199 x 900, then two panes with 400 dp. Given 1200 x 800 and 1599 x 900, then 600 dp. Given 1600 x 1000, then 800 dp | `app/.../PaneLayoutTest.kt` |
| T-2 | AC-21, AC-23 | unit | Given the keys of Feed and Library, then the navigation shows in both layouts. Given the key of Detail, then it shows with two panes and not with one. Given the keys of Settings, Appearance, AI models, "Choose a model" and the test screen, then it never shows | `app/.../NavigationPlaceTest.kt` |
| T-3 | AC-24 | UI | Given windows of 840 x 900, 1280 x 800 and 1600 x 1000 dp with a list and a Detail on the back stack, then both show, the list is 400, 600 and 800 dp wide, Detail starts where the list ends and ends at the edge of the window | `app/.../PaneScenesTest.kt` |
| T-4 | AC-26 | UI | Given windows of 839 x 900 and 840 x 479 dp with a list and a Detail on the back stack, then only Detail shows, and Back shows the list | `app/.../PaneScenesTest.kt` |
| T-5 | AC-25 | UI | Given two panes and only a list on the back stack, then the list and "Pick a design" show. Given a Detail is opened, then it shows in place of the text. Given a Settings screen on top, then only it shows | `app/.../PaneScenesTest.kt` |
| T-6 | AC-22 | UI | Given two panes with Feed and its Detail, then Back is not taken by the app, so the app closes. Given Library with its Detail, when Back is pressed, then Feed is selected and shows with its own Detail | `app/.../PaneScenesTest.kt` |
| T-7 | AC-25, AC-29 | UI | Given two panes and the same design open in Feed and in Library, then nothing crashes, and a value that the stand-in Detail of Feed keeps in its ViewModel is not the one of Library. Given a window that changes from 1280 x 800 to 800 x 1280 dp and back, then the Detail keeps that value | `app/.../PaneScenesTest.kt` |
| T-8 | AC-42 | architecture | Given a file other than `PaneScenes.kt` that names the adaptive opt-in, or a file outside `:app` that names a pane library, or a file outside `:app` other than `TabletopFold.kt` that names the adaptive library, then the rule fails. A planted file shows that each rule finds a break | `architecture-tests/.../PaneRulesTest.kt` |
| T-9 | AC-25 | unit | Given a list on top, when `showDetail` gets a Detail key, then it lies on the list. Given a Detail on top, then the new key takes its place and the stack is as high as before. Given the same key again, then nothing changes. `keyAbove` answers the screen on a key in its own stack, also while the other destination is selected, and nothing for the top screen and for a key that is on no stack | `core/navigation/.../NavigatorTest.kt` |
| T-10 | AC-25, AC-32 | UI | Given a grid with a selected design, then only that cell is read as selected. Given none, then no cell is. A tap on the selected cell still calls `onDesignClick` | `core/ui/.../DesignGridTest.kt` |
| T-11 | AC-25 | UI | Given a grid at 412 dp wide with a selected cell, then one picture in light and one in dark mode match their baselines, and the outline lies around the whole card | `core/ui/.../DesignGridScreenshotTest.kt` |
| T-12 | AC-25 | UI | Given cells, then `onSelect` gets the id of the first one, once. Given no cell, then it is not called. Given cells that come later, then it is called then | `core/ui/.../SelectFirstDesignTest.kt` |
| T-13 | AC-24 | unit | Given a grid of 400, 600 and 800 dp with 16 dp around its cells, then there are 2, 3 and 4 columns | `core/ui/.../AtLeastColumnsTest.kt` |
| T-14 | AC-25 | unit | Given each own color scheme, in light and in dark, then `primary` has a contrast of at least 3 to 1 to `surfaceContainerLowest` | `core/designsystem/.../ColorSchemesTest.kt` |
| T-15 | AC-25 | UI | Given Feed with a selected design, then its cell is read as selected. Given none, then no cell is | `feature/feed/impl/.../FeedScreenTest.kt` |
| T-16 | AC-24, AC-31 | UI | Given Feed as a pane of 400 x 900, 600 x 800 and 800 x 1000 dp with a selected cell, in light and dark mode, then the 6 pictures match their baselines, with 2, 3 and 4 columns, and no text or control is cut | `feature/feed/impl/.../FeedSizesScreenshotTest.kt` |
| T-17 | AC-25 | UI | Given "Saved" with a selected design, then its cell is read as selected. Given none, then no cell is | `feature/library/impl/.../LibraryScreenTest.kt` |
| T-18 | AC-24, AC-31 | UI | Given "Saved" as a pane of 400 x 900, 600 x 800 and 800 x 1000 dp with a selected cell, in light and dark mode, then the 6 pictures match their baselines and no text or control is cut | `feature/library/impl/.../LibrarySizesScreenshotTest.kt` |
| T-19 | AC-26, AC-32 | UI | Given Detail with no `onBack`, then there is no Back button, and Save and Expand are there with 48 dp each. Given `onBack`, then the Back button is there and calls it | `feature/detail/impl/.../DetailScreenTest.kt` |
| T-20 | AC-27, AC-31 | UI | Given Detail as a pane of 344 x 900, 584 x 800 and 704 x 1000 dp, in light and dark mode, then the 6 pictures match their baselines: the design on top at 344 and 584 dp, beside the controls at 704 dp, no Back button, and no text or control is cut | `feature/detail/impl/.../DetailSizesScreenshotTest.kt` |
| T-21 | AC-28 | UI | Given Detail of 701 x 841 dp with a level fold in the middle, then the top bar, the design and the size switch end above the fold, every panel starts below it, and no control lies on it. Given the design is expanded, or no fold, then the layout is the one of today | `feature/detail/impl/.../DetailScreenTest.kt` |
| T-22 | AC-28, AC-31 | UI | Given Detail of 701 x 841 dp with a level fold in the middle, then one picture in light and one in dark mode match their baselines | `feature/detail/impl/.../DetailSizesScreenshotTest.kt` |
| T-23 | AC-24, AC-31 | UI | Given the shell with two stand-in panes at 840 x 900, 1280 x 800 and 1600 x 1000 dp, in light and dark mode, then the 6 pictures show the rail, a left pane of 400, 600 and 800 dp and "Pick a design" in the right pane | `app/.../PaneShellScreenshotTest.kt` |
| T-24 | AC-31 | UI | Given a font size of 200%, then the bar at 412 x 915 dp and the rail with two panes at 840 x 900 dp keep their labels, one picture each in light and dark mode | `app/.../MotifNavigationScreenshotTest.kt`, `PaneShellScreenshotTest.kt` |
| T-25 | AC-24, AC-25, AC-22 | e2e | Given the debug build on `emulator-5556` with a window of 1280 x 800 dp, then `panes.yaml` passes: Feed and Detail show together, the first design is in Detail, a tap on another design shows it, Detail has no Back button, Library shows "Pick a design" with nothing saved, and Back from Library shows Feed | `.maestro/panes.yaml` |
| T-26 | AC-29, AC-26 | device | Given two panes with a scrolled grid, a selected design, a changed slider and Library selected, when the device is turned, then Detail of that design fills the window with the changed value and a Back button. When it is turned back, then two panes show the same design, the same value, Library and the same scroll position | Evidence of step 22 |
| T-27 | AC-8, early | e2e | Given the release build on `emulator-5556`, then `smoke.yaml` and `save.yaml` pass in the phone window and `panes.yaml` in the wide window | Evidence of step 22 |
| T-28 | AC-28, AC-29 | device | Given the foldable emulator, open: two panes. After a turn: one pane with the same design. Half open with the fold level: the design is above the fold, the panels below it, and no control on it. Open again: the same design and the same values | Evidence of step 22 |
| T-29 | AC-43, early | e2e | Given the last commit with code, then the ten existing flows pass | Evidence of step 22 |
| T-30 | Security | security | Given the part, then the report says that the two libraries add no permission and no component and have no known flaw, that nav keys still hold ids only, that the saved state holds nothing new, that `MainActivity` still empties the extras of its intent, and that no deep link was added | Security report |
| T-31 | The project | all | Given the last commit with code, then `./gradlew check --rerun-tasks`, the picture comparison, the release build and the Python tests pass | Evidence of step 22 |

The glue in the three entry builders has no unit test, because an entry builder needs Hilt. T-25 and T-26 show it on the emulator.

AC-29 is shown in this part for two panes and the fold, without the locks: T-7, T-26 and T-28. It does not pass as a whole yet, see "Changes to the plan", step 24. Part 5 adds the locks and completes it. AC-31 is completed in part 5.

No measurement of speed: nothing new draws during a drag or a scroll. The outline is drawn once for one cell.

## Points of earlier reports

| Point | Where | What this plan does |
|---|---|---|
| Keep nav keys to ids. Say what goes into saved state | `security-report-part-2.md`, "For part 3", point 1 | No nav key changes. "What is kept" lists the saved state, and it gets only the width of the left pane. T-30 checks it |
| The new pane libraries: pinned, no permission, no component, OSV | The same, point 2 | Step 2 pins them. The security test checks the merged manifest and OSV (T-30) |
| `MainActivity` keeps emptying the extras, and no deep link comes | The same, point 3 | `MainActivity` is not touched. `MainActivityTest` stays. T-30 checks the manifest |
| With a rail, the grid can come back from Detail up to one row higher | `test-report-part-2.md`, point 4 | With two panes the rail stays, so the cause is gone there. In one pane with a rail it stays a known gap. Step 21 says so in the docs |
| No test draws the bar at 200% font size | `test-report-part-2.md`, point 8 | T-24: four pictures |
| Two stacks hold the same Detail key | `plan-part-2.md`, "Behavior" | The key of an entry carries its destination. T-7 |
| A wide window has up to 7 columns | `plan-part-2.md`, decision 7 | Two panes with 2, 3 or 4 columns. T-13, T-16 |
| The first frame of the selected cell | `design.md`, "Open points" | The first design is selected right after the grid has its designs. Step 19 looks at the start once |
| A foldable emulator | `requirements.md`, "Open questions" | Answered with this plan: it is made (decision 18). T-28 runs on it |

## Decisions to check

1. **The library draws the panes, and the first pull request proves it.** If Back or the widths can't be made right with its parameters, the work stops for your decision between an own scene strategy and another rule.
2. **A design that the app selected stays open when the window gets small** (your answer of today, decision 19). After a turn from two panes to one, Detail of that design fills the window, and Back shows the grid.
3. **The selection only changes by a tap** (your answer of today, decision 20). A design that is no longer saved, or that the tag filter hides, stays in the right pane, with no outline in the grid.
4. **A tap on another design replaces the open one** (decision 21). Back never walks through the designs that were looked at. Changes that were not saved are lost with the replaced design.
5. **Back with two panes** (decision 22): on Feed the app closes, on Library Feed shows. Library forgets its selected design then.
6. **The size pictures at 840, 1280 and 1600 dp become pictures of panes:** Feed and "Saved" at 400, 600 and 800 dp, Detail at 344, 584 and 704 dp. The 18 pictures of the full window at these widths go. The whole window is drawn with stand-in panes, because `:app` can't draw the screens of a feature without Hilt. The real screens together are shown on the emulator.
7. **`LocalShowsTwoPanes` tells a screen that two panes show.** It is the first CompositionLocal of the app's own. A parameter would be wrong after a turn, because Navigation 3 keeps the entries.
8. **The window rule is own code,** `paneLayout(window)`, with the same numbers as the size classes of the library. It works like `navigationPlace`.
9. **Detail reads the fold itself.** So `:feature:detail:impl` depends on `adaptive`, in one file. The other way: `:app` reads it and hands it down.
10. **Around the fold comes before side by side,** and not while the design is expanded or the keyboard is open.
11. **An upright fold changes nothing,** and the panes are not moved away from a hinge. No criterion asks for it.
12. **No space between the panes.** The library's own space is 24 dp, on top of the 16 dp of each pane.
13. **The known gap of the grid position stays** for one pane with a rail.
14. **Seven pull requests.** `parts.md` had three as a first cut.
15. **The security test runs before the test,** as in parts 1 and 2.

## Needs approval

- **New libraries:** `androidx.compose.material3.adaptive:adaptive-layout` and `adaptive-navigation3`, 1.3.0. `adaptive` 1.3.0 is in the app already, through the navigation suite, and is now named in the catalog. `requirements.md` names all three.
- **An experimental API:** `ExperimentalMaterial3AdaptiveApi`, in one file of `:app`.
- **Changed documents:** decisions 18 to 22 in `requirements.md`, the rules of "Two panes" in `design.md`, the list of pull requests in `parts.md`.
- **Baselines:** 18 pictures removed, 32 new: 2 of the grid, 12 of Feed and "Saved", 8 of Detail and 10 of the shell.
- **The emulators:** the session starts both. On `emulator-5556`: `wm size` and `wm density` for a window of 1280 x 800 dp, reset after each run, and an uninstall when the build changes between debug and release. On `emulator-5554`: only an install of the debug build over the old one.
- **A new emulator:** `Motif_Foldable`, with the profile `pixel_fold` and the system image that is on the computer. It can take up to about 17 GB, as the other two. 222 GB are free. You said yes today (decision 18).
- **Git:** one worktree, `.claude/worktrees/m4-part-3`, seven branches and their commits, without attribution lines. Each pull request is pushed and opened when its checks pass, on the branch below it (your answer of today).

## Risks

| Risk | What we do |
|---|---|
| 1.3.0 of the library differs from the source that was read, which is the one of the main branch | Step 2 reads the sources of 1.3.0 before any code. Step 4 proves widths, one pane and Back with tests |
| Back with two back stacks does not go from Library to Feed, or does not close the app on Feed | T-6. Each destination has its own `sceneKey`. If it still fails: stop and report |
| The same design in both back stacks shares a ViewModel or crashes `NavDisplay` | The content key of an entry carries its destination. T-7 |
| A pane leaves room for a system bar that is not at its edge, or is cut by one | The look of step 19 and the screenshots of T-26 |
| "Pick a design" flashes at the start, before the first design is selected | Step 19 looks at it once. If it shows, the report says so, and the fix is your decision |
| Detail is cut at 344 dp wide | The pictures of T-20. A small fix in step 13, else stop |
| The grid loses its scroll position when its pane changes its width at a turn | T-26 shows it once. The docs already name a like gap for a turn of the phone |
| The fold can't be set from the command line of the emulator | T-21 and T-22 don't need a device. The planner then asks you to move the hinge in the window of the emulator once, or the report says that AC-28 was not shown on a device |
| R8 breaks the new libraries | T-27 runs three flows on the release build |
| Maestro can't find a cell when two panes show two titles of the same design | The flow taps a design by its title in the grid, which comes first. Fallback: a position relative to "Feed" |
| A flow or a run that stops leaves the wide window on `emulator-5556` | `wm size reset` and `wm density reset` by hand. The report says so |
| What can't run here today | Nothing. Both emulators can be started, the foldable one is made in step 22, and the vivo is not needed |

## Changes to the plan

- **Step 2:** The Compose BOM sets the version of the three libraries, 1.3.0, so the catalog names no version.
- **Step 2:** `adaptive` is in the catalog, but no module names it until step 15.
- **Step 2:** The two assumed facts are true for 1.3.0. The opt-in is needed. With one part in the directive, the strategy gives the entries to the single pane of `NavDisplay`. With two parts it shows two panes, also when only the list is on the back stack. Back with two panes leaves the list and its Detail together, and calls `onBack` once for each of them. An entry with another `sceneKey` is left alone.
- **Step 2:** The preferred width of the directive can't set the left pane. It counts for both panes, and the library makes both narrower when they don't fit together. Beside a rail they don't fit: 400 + 400 dp in the 744 dp that are left of a window of 840 dp. `preferredPaneSize` can't set it either: Navigation 3 keeps an entry with its first metadata, so a new window size would not change the width, and the pane of "Pick a design" can't get one. The library has a third parameter for it, `paneExpansionState`, with one anchor at the width of the left pane. Step 4 uses it. There is no drag handle, so the user can't move the border.
- **Step 4:** The directive gets the width of the left pane too, although it does not set the width. The library compares two scenes by their directive and not by `paneExpansionState`, so without it the left pane kept its 600 dp in a trial run when the layout changed to 400 dp with no restart of the activity.
- **Step 4:** The library puts the width of the left pane into the saved state, for the anchor. It is a number of the layout and says nothing about a design. "What is kept" said that this part adds nothing, so T-30 has to look at it.
- **Step 4:** T-3 to T-7 draw the panes beside the real rail (`MotifNavigation`), because the widths were wrong only there: 372, 592 and 752 dp with the preferred width alone. T-5 also checks that the left pane is 400 dp wide beside "Pick a design".
- **Step 8:** `Contrast.kt` in the tests of `:core:designsystem` changes too. It holds the limit of 3 to 1 next to the one for text.
- **Step 8:** T-12 has one more case: when another design becomes the first one, `onSelect` gets that one too. When the grid gets empty and the same design comes back, `onSelect` gets it again.
- **Step 10:** `showDetail` also counts with one pane. A second tap, on another cell, while Detail is still opening now replaces that Detail. Before, it put a second one on top, so Back had to be pressed twice. A single tap works as before.
- **Step 11:** T-17 counts only the selected cells, not every selected node, because the selected tag chip is read as selected too.
- **Step 13:** Detail needed no fix at 344 dp wide. No text and no control is cut in the two pictures.
- **Step 13:** The pictures of 344 and 584 dp end inside the prompt, because the panels scroll. A trial picture of 344 x 2400 dp, which is not kept, showed the color rows and the open color editor with its hex field and three sliders: nothing is cut. It did not reach the Shape panel and the panels below it. The tests for the narrowest side panel (278 dp, at 200% font size) already check the labels, values and choices of every panel, and a pane of 344 dp gives the panels 312 dp.
- **Step 13:** Without the Back button the title starts at the left edge, 16 dp in, where the button was. Save and Expand stay where they are.
- **Step 13:** Only the button uses `onBack`. Back of the system while the design is expanded has its own handler, and a design that is gone shows a text and does not leave by itself. So neither changed. When a design is gone in a pane, there is no button to leave: the user taps another design.
- **Step 13:** The second half of T-19, Back is there and calls `onBack`, is the test that was already there, "a tap on Back goes back".
- **Step 15:** The sources of `adaptive` 1.3.0 say what the plan says: `currentWindowAdaptiveInfoV2()` needs no opt-in. `isTabletop` only says that some fold is level and half open, so `TabletopFold.kt` takes the bounds of the first fold in `hingeList` that is level and not flat.
- **Step 15:** The layout has two parts. From 600 dp wide, the row of the design and the panels became an own small layout, `StageAndPanels` in `AroundFold.kt`, that puts the panels beside or below the design. Under 600 dp wide, only the height of the panels changes. The content is never built again when the fold starts or stops to count. If it were, the hex field would lose the focus when the keyboard opens, so the keyboard would close again. No picture that was there changed.
- **Step 15:** While the design is expanded the fold still sets how the panels slide away: down, not to the side. When they are gone, the layout is the one without a fold.
- **Step 15:** `ColorPicker.kt` changes too. When the keyboard opens, the hex field is brought into view. With a fold the panels go from below the design to beside it at that moment, and the field was out of view.
- **Step 15:** The gap at a fold that is a line: the size buttons end 4 dp above it, and their touch area ends at it. The first panel card starts at it, and the first control in the card is about 20 dp below it. Panels that are scrolled are cut at the fold.
- **Step 15:** T-21 has three more cases: a window of 412 dp wide, a Detail that does not start at the top left of the window, and the open keyboard, where the hex field keeps the focus and stays in view.
- **Step 15:** Detail knows its place in the window after its first layout, so a Detail that opens while the device is half open can show the layout without a fold for one frame.
- **Step 17:** The part of `MotifScreens` below the list of entries is its own composable now, `MotifShell` in the new file `MotifShell.kt`. It reads the window, picks the pane layout, provides `LocalShowsTwoPanes` and draws the navigation and `NavDisplay`. The app gives it the real entries. `PaneScenesTest` and `PaneShellScreenshotTest` give it stand-ins, so they test the shell of the app. The copy of the shell in `PaneScenesTest` is gone, and its test cases did not change.
- **Step 17:** No unit test reads the value of `LocalShowsTwoPanes` in the shell, because the test table has no case for it. T-25 shows it on the emulator: the first design is selected and Detail has no Back button.
- **Step 17:** At a font size of 200% the labels of the bar and the rail are whole. In the rail "Library" has about 5 dp left on one side and 7 dp on the other.
- **Step 19:** The look found a flaw. After a turn from one pane to two with Detail open, the panels of Detail were scrolled down. The library moves the focus into the right pane by itself. It landed on the "Surface opacity" slider, and the panels scrolled to show it. `PaneScenes.kt` now switches this off with `shouldAutoFocusCurrentDestination = false`. `copy` of the directive can't set it, so the directive is made with its constructor, and all other values are the ones from before. For a keyboard or a screen reader this means: the app does not move the focus to the right pane. It stays where it was, for example on the tapped cell. `PaneScenesTest` has one more case for it, and its stand-in Detail has a slider.
- **Step 19:** The second look, on the debug build with the fix: after the turn back the panels of Detail are at the top and nothing has the focus. The keyboard never opened. No pane is cut by a system bar. The folder holds six screenshots, two more than planned: the first start and the turn back after the fix.
- **Step 19:** "Pick a design" shows for about a third of a second at a cold start, while the grid still loads. Then the first cell has its outline, and the right pane is empty for a moment while Detail loads. A change of the design in the right pane has no fade: the new design is there at once. Both are left as they are, for the developer to decide.
- **Step 20:** `panes.yaml` passed on its first run, on `emulator-5556` with the debug build and a window of 1280 x 800 dp. The selected cell is read as checked and not as selected, because Compose reports `selected` that way for a node that is not a tab. So the flow looks for a checked node with the title as its child.
- **Step 22:** every check passed in its first run: 1145 tests with 0 failed, 207 of them screenshot tests, the picture comparison, the release build and the 36 Python tests. All eleven flows passed in 14 runs, each at its first try: seven with the debug build on `emulator-5554`, six with the release build on `emulator-5556`, and `panes.yaml` with the debug build on `emulator-5556`.
- **Step 22, T-26:** the turn was done twice, because Library with nothing saved has no Detail: once with Feed and its Detail, and once with Library selected. One thing moved after the turn back: the panels of Detail started about 265 dp higher than before, because the same list was at its end in the higher panel area of one pane. The design, the changed value and the place of the grid stayed.
- **Step 22, T-28:** the foldable emulator showed two panes when open, one pane after a turn, and the design above the fold with the panels below it when half open. A slider changed while half open kept its value after the device was opened and turned back.
- **Step 23:** the security report says ready: no problem that must or should be fixed, and four notes. Two of the notes were about docs and are done: "What is kept" now names the saved pane width, and `docs/project-overview.md` names `adaptive-navigation`, a fourth library that comes with `adaptive-navigation3`.
- **Step 24:** the tester asked for one more run, which the plan did not have: Feed in the phone window, turned to landscape and back. After a scroll by two rows the grid kept its place. After a scroll by one row it came back one row higher: "Paper Lantern" was first before the turn and "Tidal Glass" after it. This is the known gap of Milestone 2, and this part did not change the grid. So the scroll sentence of AC-29 does not hold for a turn of the phone yet. `docs/project-overview.md` describes the gap, and part 5 completes AC-29.
