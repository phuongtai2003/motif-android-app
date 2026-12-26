# Milestone 4, part 2: the cell, Save and Library plan

Status: Approved

Part 2 of `parts.md`, in ten stacked pull requests: 2a to 2j. It completes AC-11, AC-12, AC-13, AC-14, AC-21, AC-22, AC-23, AC-46, AC-47 and the new AC-50 of `requirements.md`. It also changes AC-5 (the "Try again" button), and it shows the halves of AC-4, AC-8 and AC-30 that are about saved designs.

After this part the user saves a design in Feed or in Detail and finds it in Library, under "Saved", with a filter by tag. Feed and Library are reached by a bar at the bottom or a rail at the side. A wide window still shows one pane.

Written at commit `c0e9c5c` on 26 December 2026. Kotlin code follows `.claude/rules/clean-code.md`, `conventions.md` and `preferences.md`.

## Approach

- **Saved is a mark on a row, and a changed design becomes a new row.** `bookmarkedAt` of `designs` is the mark. Save on a changed design in Detail inserts a copy with `parentId`. No table changes, so the schema stays at version 1.
- **One cell and one grid for every list of designs.** `DesignGrid` in the new `:core:ui` draws the 4:5 cell with its title and its save button. Feed and Library give it a list of `DesignCell` and get the taps back. `DesignPreview` in `:core:render` draws the design in a cell.
- **A write answers with a result.** A save that can't be written gives `DesignWriteResult.Failed`, not a crash. Detail says so in a snackbar, and a cell keeps its mark (decision 15).
- **`Navigator` owns one back stack for each destination,** and `:app` draws them. Each stack gets its own decorated entries, as the Navigation 3 docs show for several back stacks, so a destination keeps its screens, its ViewModels and its scroll position while the other one shows.
- **The bar is in `:app`.** `NavigationSuiteScaffold` is around `NavDisplay`. A small rule picks bar or rail from the window, and a list of keys says which screens show it.
- **Each pull request leaves the app whole.** Library is built before the bar, so it can't be reached until the pull request that adds the bar. Nothing half-done is on the screen in between.

## Architecture

```mermaid
flowchart TD
    subgraph appModule[":app"]
        MotifApp["MotifApp (changed: two back stacks, NavDisplay from entries)"]
        Nav["MotifNavigation (new): bar or rail"]
        Place["navigationPlace (new): bar or rail from the window"]
        ErrorScreen["DatabaseErrorScreen (changed: Try again)"]
        MainVM["MainViewModel (changed: onTryAgain)"]
    end
    subgraph features["features"]
        Feed["Feed (changed: DesignGrid, save)"]
        Detail["Detail (changed: Save button, snackbars, save as a copy)"]
        LibraryImpl[":feature:library:impl (new): Saved, tag filter"]
        LibraryApi[":feature:library:api (new): LibraryNavKey"]
    end
    subgraph corePresentation["core, presentation"]
        Grid[":core:ui (new): DesignGrid, DesignCell, AtLeastColumns"]
        Preview[":core:render DesignPreview (new)"]
        Toggle[":core:designsystem StickerToggleButton, TitleBadge, 4 icons (new)"]
        Navigator[":core:navigation Navigator (changed: a back stack for each destination)"]
    end
    subgraph domain[":domain:design"]
        Repo["DesignRepository (changed: saved designs, save, unsave, saveCopy)"]
        Design["Design (changed: isSaved)"]
        Result["DesignWriteResult (new)"]
    end
    subgraph data[":data:design"]
        RoomRepo["RoomDesignRepository (changed)"]
    end
    subgraph database[":core:database"]
        Dao["DesignDao (changed: 4 more functions, same schema)"]
    end

    MotifApp --> Nav
    MotifApp --> Navigator
    Nav --> Place
    MotifApp --> ErrorScreen
    Feed --> Grid
    LibraryImpl --> Grid
    LibraryImpl --> LibraryApi
    Grid --> Preview
    Grid --> Toggle
    Detail --> Toggle
    Feed --> Repo
    LibraryImpl --> Repo
    Detail --> Repo
    RoomRepo -.implements.-> Repo
    RoomRepo --> Dao
```

## Main flow

```mermaid
sequenceDiagram
    participant U as User
    participant F as Feed
    participant D as Detail
    participant R as DesignRepository
    participant DB as DesignDao
    participant L as Library

    U->>F: taps the save button of a cell
    F->>R: save(id)
    R->>DB: setBookmarkedAt(id, now)
    DB-->>F: the feed is sent again, the cell is saved
    U->>L: taps Library in the bar
    L->>R: observeSavedDesigns()
    R-->>L: the saved designs, the last saved first
    U->>D: opens a design and drags a slider
    Note over D: the save mark turns off: the design on the screen is not stored
    U->>D: taps Save
    D->>R: saveCopy(parent, recipe on the screen)
    alt the row is written
        R->>DB: insert(copy with parentId, saved)
        R-->>D: Written(id of the copy)
        D->>R: observeDesign(id of the copy)
        Note over D: the mark is on, snackbar "Saved as a new design"
    else the write fails, for example the storage is full
        R-->>D: Failed
        Note over D: the mark stays off, snackbar "Couldn't save"
    end
```

## Data and API

```kotlin
// :domain:design

data class Design(val id: DesignId, val recipe: Recipe, val isSaved: Boolean = false)

enum class DesignSource { SAMPLE, DAILY, PROMPT, REMIX, SHUFFLE, MIX, PICTURE, EDIT }

sealed interface DesignWriteResult {
    data class Written(val id: DesignId) : DesignWriteResult
    data object Failed : DesignWriteResult
}

interface DesignRepository {
    fun observeDesigns(): Flow<List<Design>>
    fun observeDesign(id: DesignId): Flow<Design?>
    fun observeSavedDesigns(): Flow<List<Design>>                          // the last saved first
    suspend fun save(id: DesignId): DesignWriteResult
    suspend fun unsave(id: DesignId): DesignWriteResult
    suspend fun saveCopy(parent: DesignId, recipe: Recipe): DesignWriteResult   // Written holds the id of the copy
}

// :core:database, DesignDao gets four functions. No entity changes.

@Query("SELECT * FROM designs WHERE bookmarkedAt IS NOT NULL ORDER BY bookmarkedAt DESC, id DESC")
fun observeSaved(): Flow<List<DesignEntity>>
@Query("SELECT * FROM designs WHERE id = :id")
suspend fun design(id: Long): DesignEntity?
@Query("UPDATE designs SET bookmarkedAt = :bookmarkedAt WHERE id = :id")
suspend fun setBookmarkedAt(id: Long, bookmarkedAt: Long?)
@Insert
suspend fun insert(design: DesignEntity): Long

// :core:designsystem

@Composable fun StickerToggleButton(
    isOn: Boolean, onChange: (Boolean) -> Unit,
    @DrawableRes icon: Int, @DrawableRes iconWhenOn: Int,
    name: String, stateName: String,
    modifier: Modifier = Modifier,
)
@Composable fun TitleBadge(text: String, modifier: Modifier = Modifier)   // moved from Feed
// MotifIcons: Feed, Library, Bookmark, BookmarkFilled

// :core:render

@Composable fun DesignPreview(recipe: Recipe, modifier: Modifier = Modifier)   // 4:5, laid out at 360 x 450 dp

// :core:ui (new), package dev.taiphuong.motif.core.ui

data class DesignCell(
    val id: DesignId, val title: String, val type: ComponentType, val recipe: Recipe, val isSaved: Boolean,
)
fun List<Design>.toCells(templates: Map<String, TemplateManifest>): List<DesignCell>

data class AtLeastColumns(private val minCellSize: Dp = 180.dp, private val minColumns: Int = 2) : GridCells

@Composable fun DesignGrid(
    cells: List<DesignCell>,
    onDesignClick: (DesignId) -> Unit,
    onSavedChange: (DesignId, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    header: (@Composable () -> Unit)? = null,          // a first row over all columns, for the chips of Library
)

// :core:navigation

class Navigator(
    private val backStacks: Map<NavKey, MutableList<NavKey>>,   // one for each destination. The first one is home
    private val selected: MutableState<NavKey>,
) {
    val destination: NavKey                        // the selected destination
    val currentKey: NavKey                         // the screen on top
    val backStacksInUse: List<List<NavKey>>        // home, then the selected one when it is not home
    fun navigate(key: NavKey)
    fun goBack()
    fun replaceCurrent(key: NavKey)
    fun selectDestination(destination: NavKey)
}

// :feature:library:api
@Serializable data object LibraryNavKey : NavKey

// :feature:library:impl
internal data class LibraryUiState(
    val cells: List<DesignCell> = emptyList(),     // already filtered by the selected tag
    val tags: List<String> = emptyList(),
    val selectedTag: String? = null,               // null is "All"
    val isLoading: Boolean = true,
)
fun EntryProviderScope<NavKey>.libraryEntry(navigator: Navigator)

// :feature:detail:impl
// DetailAction gets ToggleSave and DismissMessage.
// DetailUiState gets isSaved (the mark that shows) and message: DetailMessage?
internal enum class DetailMessage { SAVED, SAVED_AS_NEW, REMOVED_FROM_SAVED, COULD_NOT_SAVE }

// :app
internal enum class NavigationPlace { BAR, RAIL }
internal fun navigationPlace(window: DpSize): NavigationPlace
internal enum class AppDestination(val key: NavKey, @StringRes val label: Int, @DrawableRes val icon: Int) { FEED, LIBRARY }
```

`FeedCard` and `FeedDesignCard` are deleted. `FeedUiState` holds `cells: List<DesignCell>`.

## Behavior

**Save**

- **The mark.** `save` writes the time of now into `bookmarkedAt`, and `unsave` writes null. `Design.isSaved` is "`bookmarkedAt` is not null".
- **The copy.** `saveCopy` reads the row of the parent and inserts a new row: the recipe that was given, the title and the component type of the parent, the source `EDIT`, the parent's id as `parentId`, no feed and no position, created and saved now. The parent's row is not touched. The copy is not part of Feed, because it has no feed.
- **A write that fails.** The three writes catch Android's SQL exception and answer `Failed`. `saveCopy` also answers `Failed` when the parent's row is gone. `CancellationException` is never caught. Reads are not caught (decision 14).
- **Feed and Library.** A tap on the save button of a cell calls `save` or `unsave`. The mark changes when the database sends the list again. After `Failed` nothing changes and nothing is said.
- **Library.** A design that is no longer saved leaves "Saved" at once. There is no undo.

**Detail**

- **The mark** is on when the design on the screen is a saved design: the opened design is saved and the recipe on the screen is equal to its recipe. After any change of a value the mark is off. When the user sets the old values again, the mark shows the state of the opened design again.
- **A tap on Save:**
  - not changed and not saved: `save`, snackbar "Saved".
  - not changed and saved: `unsave`, snackbar "Removed from saved".
  - changed: `saveCopy` with the design on the screen as parent, snackbar "Saved as a new design". Detail then observes the copy, so the mark is on. A later change and Save makes a second copy, with the first copy as its parent.
  - `Failed`: nothing changes, snackbar "Couldn't save".
- **A second tap** while a write runs does nothing.
- **A new row of the design** from the database changes only the mark. It never replaces the values that the user changed.
- **After Android ended the process,** Detail shows the design of its nav key, without the changes, as the assumptions of `requirements.md` say.
- **No Save button** when the design was not found.

**The grid and the cell**

- **Columns.** `AtLeastColumns`: as many columns as cells of 180 dp fit, and never fewer than 2. `feedColumns` is deleted. A wide window shows up to 7 columns until part 3 makes it two panes.
- **The cell** is a `Card` with a click. In it: `DesignPreview` in 4:5 with corners of 16 dp, then the title on up to two lines and the save button. The type sticker is gone.
- **The preview** takes no touch, no focus and no screen reader (`DisplayOnly`), and it ignores the font size of the system.
- **For a screen reader** a cell is "Tidal Glass, card", as today, and its save button is a second element: a toggle with the name "Save" and the state "Saved" or "Not saved".
- **No long-press menu** in this part (decision 16).
- **Keys.** The grid uses the design id as the key of an item, so the scroll position holds when a design is added.

**Library**

- **"Saved"** shows the saved designs, the last saved first. A tap opens Detail on the back stack of Library.
- **The chips** are the first row of the grid and scroll away with it: "All", then every tag of a saved design, the tag with the most designs first, and by name when two have the same number. One chip is selected. The selected chip has a check icon.
- **The selected tag** lives in the ViewModel. When no saved design has it any more, "All" is selected. It is not kept after Android ended the process.
- **Empty:** the ghost sticker, "Nothing saved yet" and "Tap the bookmark under a design to keep it." No chips. While loading, only the top bar and the clouds show.
- **The view switch** is not drawn in this part.

**The bar and the back stacks**

- **Bar or rail.** A bar when the window is under 600 dp wide and at least 480 dp high. A rail in every other window. The window size comes from `LocalWindowInfo`, as in Detail.
- **Where it shows.** Only when the screen on top is the first screen of a destination: Feed or Library. On Detail, the Settings screens, the test screen, "Choose a model" and the database error there is no bar and no rail.
- **Two back stacks.** `navigate` and `replaceCurrent` work on the stack of the selected destination. "Choose a model" is the first screen of Feed's stack on a new install, and `replaceCurrent(FeedNavKey)` puts Feed in its place, as today.
- **Back.** On a screen that is not the first of its stack: one screen back. On the first screen of Library: Feed shows. On the first screen of Feed: the app closes.
- **A tap on the selected item** goes to the first screen of that destination. In this part the bar only shows there, so nothing changes on the screen.
- **What is kept.** Both back stacks and the selected destination are saved, so a turn of the device and the end of the process keep them. Each stack has its own decorated entries, so the screens of the destination that does not show keep their state.
- **The same key twice.** In this part two stacks can't hold the same Detail key at the same time, because the bar only shows on first screens. Part 3 must look at this again.

**The database error screen (decision 13)**

- **Two buttons:** "Try again", the main one, and "Start fresh", now an outlined button. "Start fresh" still asks first.
- **"Try again"** calls `DesignStorage.open()` again. When it answers `Ready`, the app goes on to "Choose a model" or Feed. When it answers `Unreadable` again, the screen stays and shows one more line: "Still can't be opened."
- **One at a time.** While a try or a fresh start runs, a tap on either button does nothing.
- **The text** no longer says that the designs can't be brought back. See "Text" in `design.md`.

## Steps

One Opus 5.6 builder for each pull request, in one worktree, one at a time. Each pull request has the branch below it as its base. Only 2a has `main`. Every pull request ends with `./gradlew check` passing and leaves the app working.

`...` stands for `src/main/kotlin/dev/taiphuong/motif/<module path>`, and `test/...` for the same path under `src/test/kotlin`.

Rules for every builder and tester of this part:

- Read `.claude/rules/clean-code.md`, `conventions.md` and `preferences.md` first, and follow them. No comments in code. Reread the diff before the end.
- A pull request that grows past about 600 changed lines, without pictures and generated files, is split. Stop and say where.
- One Gradle command at a time in the worktree. A rerun of unit tests uses `testDebugUnitTest --rerun`.
- Temporary files stay inside the worktree, never in the system temp folder. No large probe files.
- Every `adb` and `maestro` call names its device. Never an uninstall or a clear on `emulator-5554`. No use of the vivo, which is attached, and no serial number in a tracked file.
- The planner runs the device steps, not the builder.
- Commits and pull requests have no attribution lines. A pull request is opened only when the developer says so.
- A new or changed picture is looked at once. `verifyRoborazziDebug` runs in its own call.

### Pull request 2a: `milestone-4/2a-try-again`

- [x] 1. The documents of this plan go in as the first commit: `requirements.md` (decisions 13 to 16, AC-5, AC-50), `design.md` (the error screen, the snackbar "Couldn't save"), `parts.md` and `plan-part-2.md`.
      Files: `docs/features/milestone-4-library/*.md`
      Check: `git status` shows nothing else.
- [x] 2. "Try again" on the database error screen (AC-5). `MainViewModel.onTryAgain()` opens the storage again, guarded as `onStartFresh()` is. `MainUiState` says whether a try failed. The screen gets the second button, the new text and the line after a failed try. Tests T-1, T-2 and T-3.
      Files: `app/.../MainViewModel.kt`, `MainUiState.kt`, `DatabaseErrorScreen.kt`, `MotifApp.kt`, `MainActivity.kt` (change), `app/src/main/res/values/strings.xml` (change), `app/test/.../MainViewModelTest.kt`, `DatabaseErrorScreenTest.kt`, `DatabaseErrorScreenScreenshotTest.kt` (change), `app/src/test/screenshots/*.png` (2 changed, 2 new)
      Check: `./gradlew :app:testDebugUnitTest --rerun`, `./gradlew recordRoborazziDebug`, look at the four pictures, then `./gradlew verifyRoborazziDebug`.
- [x] 3. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull request 2b: `milestone-4/2b-save-in-data`

Save in the domain and the data layer. No screen uses it yet.

- [x] 4. The domain: `Design.isSaved`, `DesignSource.EDIT`, `DesignWriteResult` and the four new functions of `DesignRepository`. `FakeDesignRepository` keeps saved designs, makes copies, and can be told to fail its writes.
      Files: `domain/design/.../Design.kt`, `DesignSource.kt`, `DesignRepository.kt` (change), `DesignWriteResult.kt` (new), `core/testing/.../FakeDesignRepository.kt` (change), `domain/design/test/.../DesignTest.kt` (change)
      Check: `./gradlew :domain:design:test --rerun`
- [x] 5. The four new functions of `DesignDao` (T-4). The schema file must not change.
      Files: `core/database/.../DesignDao.kt` (change), `core/database/test/.../DesignDaoTest.kt` (change)
      Check: `./gradlew :core:database:testDebugUnitTest --rerun`, and `git status` shows no change in `core/database/schemas/`.
- [x] 6. `RoomDesignRepository` implements the new functions, with a clock as `EncryptedDesignStorage` has one. `DesignRows.kt` reads `isSaved` from a row. The three writes catch `android.database.SQLException`. Test T-5.
      Files: `data/design/.../RoomDesignRepository.kt`, `DesignRows.kt` (change), `data/design/test/.../RoomDesignRepositoryTest.kt`, `FakeDesignDao.kt`, `DesignRowsTest.kt` (change)
      Check: `./gradlew :data:design:testDebugUnitTest --rerun`
- [x] 7. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull request 2c: `milestone-4/2c-toggle-and-preview`

The shared parts of the cell. Nothing uses them yet, except Feed with the moved badge.

- [x] 8. Four icons from the public repository `google/material-design-icons`, rounded Material Symbols in the Android vector format, as in Milestone 2: `grid_view` (Feed), `bookmarks` (Library), `bookmark` and `bookmark` filled. Each file is read before it is added, and `android:tint` is removed. `StickerToggleButton`, with the morph of `SwatchButton`: a plain icon when off, a filled sticker in `primaryContainer` with the filled icon when on, 40 dp to the eye and 48 dp to the touch. `TitleBadge` moves from `FeedScreen.kt` to the design system. The sticker sheet shows the new icons and both states of the toggle. Test T-6.
      Files: `core/designsystem/src/main/res/drawable/ic_feed.xml`, `ic_library.xml`, `ic_bookmark.xml`, `ic_bookmark_filled.xml` (new), `core/designsystem/.../MotifIcons.kt` (change), `StickerToggleButton.kt`, `TitleBadge.kt` (new), `ExperimentalMaterial.kt` (change, only if the toggle needs a new wrapped part), `feature/feed/impl/.../FeedScreen.kt` (change), `core/designsystem/test/.../StickerToggleButtonTest.kt` (new), `StickerSheetScreenshotTest.kt` (change), 2 changed pictures
      Check: `./gradlew :core:designsystem:testDebugUnitTest --rerun`
- [x] 9. `DesignPreview` in `:core:render`: `DesignFrame` at 360 x 450 dp in a 4:5 box, inside `DisplayOnly`, with font scale 1. Test T-7.
      Files: `core/render/.../DesignPreview.kt` (new), `core/render/test/.../DesignPreviewTest.kt` (new)
      Check: `./gradlew :core:render:testDebugUnitTest --rerun`
- [x] 10. `./gradlew spotlessApply`, `./gradlew recordRoborazziDebug`, look at the two pictures, `./gradlew verifyRoborazziDebug`, then `./gradlew check`. No Feed picture may change.

### Pull request 2d: `milestone-4/2d-design-grid`

- [x] 11. The module `:core:ui`, with `motif.android.library`, `motif.android.compose` and `motif.android.screenshot`. `DesignCell` with `toCells`, and `AtLeastColumns`. Tests T-8 and T-9.
      Files: `settings.gradle.kts` (change), `core/ui/build.gradle.kts` (new), `core/ui/.../DesignCell.kt`, `AtLeastColumns.kt` (new), `core/ui/test/.../DesignCellTest.kt`, `AtLeastColumnsTest.kt` (new), `core/ui/src/test/resources/robolectric.properties` (new)
      Check: `./gradlew :core:ui:testDebugUnitTest --rerun`
- [x] 12. `DesignGrid` and its cell, with the texts of the cell in the strings of `:core:ui`: the ten "%1$s, card" lines from Feed, "Save", "Saved" and "Not saved". Tests T-10 and T-11.
      Files: `core/ui/.../DesignGrid.kt`, `DesignGridCell.kt` (new), `core/ui/src/main/res/values/strings.xml` (new), `core/ui/test/.../DesignGridTest.kt`, `DesignGridScreenshotTest.kt` (new), `core/ui/src/test/screenshots/*.png` (2 new)
      Check: `./gradlew :core:ui:testDebugUnitTest --rerun`, record, look at the two pictures, verify.
- [x] 13. The architecture rule of `:core:ui`: it imports nothing from features or data (T-12).
      Files: `architecture-tests/src/test/kotlin/dev/taiphuong/motif/architecture/RenderRulesTest.kt` (change)
      Check: `./gradlew :architecture-tests:test --rerun`
- [x] 14. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull request 2e: `milestone-4/2e-feed-on-grid`

- [x] 15. Feed draws `DesignGrid` and saves. `FeedUiState` holds cells, `FeedViewModel` makes them with `toCells` and has `onSavedChange(id, isSaved)`. `FeedCard.kt`, `FeedDesignCard.kt`, `feedColumns` and the ten type strings of Feed are deleted. Test T-13, and the changed tests of the screen.
      Files: `feature/feed/impl/build.gradle.kts`, `feature/feed/impl/.../FeedScreen.kt`, `FeedUiState.kt`, `FeedViewModel.kt`, `FeedEntry.kt`, `src/main/res/values/strings.xml` (change), `FeedCard.kt`, `FeedDesignCard.kt` (delete), `feature/feed/impl/test/.../FeedViewModelTest.kt`, `FeedScreenTest.kt`, `FeedCards.kt`, `ShowFeed.kt`, `FeedScreenScreenshotTest.kt`, `FeedSizesScreenshotTest.kt` (change)
      Check: `./gradlew :feature:feed:impl:testDebugUnitTest --rerun`
- [x] 16. Every Feed picture is recorded again with the new cell: 22 pictures (T-14). Look at each once.
      Files: `feature/feed/impl/src/test/screenshots/*.png` (change)
      Check: `./gradlew recordRoborazziDebug`, then `./gradlew verifyRoborazziDebug`. No picture outside Feed may change.
- [x] 17. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.
- [x] 18. One measurement of a Feed scroll, by the planner, on the release build on `emulator-5556` (T-15): `python3 scripts/frame_times.py feed --serial emulator-5556 --out <folder>`. Guard before every call there: `adb -s emulator-5556 emu avd name` answers `Motif_No_Model`.
      Files: `docs/features/milestone-4-library/evidence/part-2/feed-scroll/` (not in git)
      Check: the output is in the folder. Under 90% of the frames within 32 ms: stop and report.

### Pull request 2f: `milestone-4/2f-save-in-detail`

- [x] 19. `DetailViewModel` saves (AC-12, AC-13, AC-50): the two new actions, the mark, the message, and the copy that Detail then observes. Test T-16.
      Files: `feature/detail/impl/.../DetailViewModel.kt`, `DetailUiState.kt`, `DetailAction.kt` (change), `DetailMessage.kt` (new), `feature/detail/impl/test/.../DetailViewModelTest.kt` (change)
      Check: `./gradlew :feature:detail:impl:testDebugUnitTest --rerun`
- [x] 20. The Save button in the top bar of Detail, before Expand, and the snackbars. Test T-17. Every Detail picture with the top bar is recorded again (T-18). Look at each once.
      Files: `feature/detail/impl/.../DetailTopBar.kt`, `DetailScreen.kt`, `DetailEntry.kt`, `src/main/res/values/strings.xml` (change), `feature/detail/impl/test/.../DetailScreenTest.kt` (change), `feature/detail/impl/src/test/screenshots/*.png` (change)
      Check: `./gradlew :feature:detail:impl:testDebugUnitTest --rerun`, record, verify. No picture outside Detail may change.
- [x] 21. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull request 2g: `milestone-4/2g-library-saved`

Library with "Saved". `:app` lists its entry, but nothing opens it before 2i.

- [x] 22. `:feature:library:api` with `LibraryNavKey` and its ABI dump. `:feature:library:impl`: `LibraryViewModel`, `LibraryUiState`, `LibraryScreen` with the top bar, the grid and the empty state, and `libraryEntry`. `:app` depends on both and lists the entry. Tests T-19, T-20 and T-21.
      Files: `settings.gradle.kts` (change), `feature/library/api/build.gradle.kts`, `feature/library/api/.../LibraryNavKey.kt`, `feature/library/api/api/api.api` (new), `feature/library/impl/build.gradle.kts`, `feature/library/impl/.../LibraryEntry.kt`, `LibraryScreen.kt`, `LibraryViewModel.kt`, `LibraryUiState.kt`, `src/main/res/values/strings.xml` (new), `feature/library/impl/test/.../LibraryViewModelTest.kt`, `LibraryScreenTest.kt`, `LibraryScreenScreenshotTest.kt` (new), 4 new pictures, `feature/library/impl/src/test/resources/robolectric.properties` (new), `app/build.gradle.kts`, `app/.../MotifApp.kt` (change)
      Check: `./gradlew updateKotlinAbi` once, `./gradlew :feature:library:impl:testDebugUnitTest --rerun`, record, look at the four pictures, verify.
- [x] 23. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull request 2h: `milestone-4/2h-tag-filter`

- [x] 24. The tag filter of "Saved" (AC-46): the tags and the selected tag in `LibraryViewModel`, and the row of `FilterChip` as the header of the grid. Tests T-22 and T-23. Then the size pictures of "Saved" (T-24): 16 pictures.
      Files: `feature/library/impl/.../LibraryViewModel.kt`, `LibraryUiState.kt`, `LibraryScreen.kt`, `src/main/res/values/strings.xml` (change), `TagChips.kt` (new), `feature/library/impl/test/.../LibraryViewModelTest.kt`, `LibraryScreenTest.kt` (change), `LibrarySizesScreenshotTest.kt` (new), 16 new and up to 4 changed pictures
      Check: `./gradlew :feature:library:impl:testDebugUnitTest --rerun`, record, look at each new or changed picture, verify.
- [x] 25. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull request 2i: `milestone-4/2i-bar-and-rail`

- [x] 26. The library. Add `androidx.compose.material3:material3-adaptive-navigation-suite` to the catalog, with the version of the Compose BOM, and to `:app`. Read its sources before any code: the parameter for bar or rail, the way to show no bar, and whether it needs an opt-in. An opt-in goes into one file of `:app` only, and the pull request says so.
      Files: `gradle/libs.versions.toml`, `app/build.gradle.kts` (change)
      Check: `./gradlew :app:assembleDebug`
- [x] 27. `Navigator` with a back stack for each destination (AC-22). Test T-25.
      Files: `core/navigation/.../Navigator.kt` (change), `core/navigation/test/.../NavigatorTest.kt` (change)
      Check: `./gradlew :core:navigation:testDebugUnitTest --rerun`
- [x] 28. The shell of the app (AC-21, AC-22, AC-23). `AppDestination`, `navigationPlace` and the list of keys that show the navigation. `MotifNavigation` draws the bar or the rail around its content and takes no ViewModel. `MotifApp` keeps the two back stacks and the selected destination, decorates the entries of each stack, and gives `NavDisplay` the entries in use. The texts "Feed" and "Library" are in the strings of `:app`. Tests T-26, T-27 and T-28, and the rule T-29: only `:app` names the navigation suite.
      Files: `app/.../MotifApp.kt` (change), `AppDestination.kt`, `NavigationPlace.kt`, `MotifNavigation.kt` (new), `app/src/main/res/values/strings.xml` (change), `app/test/.../NavigationPlaceTest.kt`, `MotifNavigationTest.kt`, `MotifNavigationScreenshotTest.kt` (new), 6 new pictures, `architecture-tests/.../NavigationRulesTest.kt` (new)
      Check: `./gradlew :app:testDebugUnitTest --rerun`, `./gradlew :architecture-tests:test --rerun`, record, look at the six pictures, verify.
- [x] 29. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.
- [x] 30. One look on a device, by the planner: the debug build of this branch goes over the old one on `emulator-5554`, with no uninstall and no clear, and `smoke.yaml` runs once with the bar.
      Files: `docs/features/milestone-4-library/evidence/part-2/bar/` (not in git)
      Check: the flow passes, and one screenshot of Feed with the bar is in the folder. Feed must not be cut by the bar and must not have an empty band above it.

### Pull request 2j: `milestone-4/2j-part-2-reports`

- [x] 31. The new flow `.maestro/save.yaml` (T-30): save the first design of Feed, find it in Library, open it and see no bar, go back, restart the app, find it in Library again, Back from Library shows Feed, scroll Feed, change to Library and back and find Feed where it was, then remove the save mark so that the device is as before. It runs once on `emulator-5554` with the debug build.
      Files: `.maestro/save.yaml` (new), `.claude/rules/conventions.md` (change: the command)
      Check: `maestro test --device emulator-5554 .maestro/save.yaml`
- [x] 32. The docs say what was built: the modules, the library, the tests and the known gaps in `docs/project-overview.md` (the gap about `GridCells.Fixed` goes, the damage inside the database file stays, and a failed save in a cell says nothing); the progress line and the source `EDIT` in `docs/motif.md`; the shared components in `.claude/rules/conventions.md`; the status in `parts.md`.
      Files: `docs/project-overview.md`, `docs/motif.md`, `.claude/rules/conventions.md`, `docs/features/milestone-4-library/parts.md` (change)
- [x] 33. Every automatic check again from scratch on the last commit with code, with the outputs saved in `evidence/part-2/end-of-part/` before the testers start: `./gradlew check --rerun-tasks` with its result files, `./gradlew verifyRoborazziDebug`, `./gradlew :app:assembleRelease --rerun-tasks`, and the tests of the Python scripts. Then the devices, once each:
      - `emulator-5554`, debug build: the flows that need its model file, and `save.yaml`. Before `appearance.yaml` runs there, the picks are set to the defaults by taps and put back after it, or the flow runs on `emulator-5556`.
      - `emulator-5556`, release build, after an uninstall of the debug build: `smoke.yaml`, `save.yaml`, `choose-model.yaml`, `ai-models.yaml` and `appearance.yaml` (T-32).
      - `emulator-5556`, release build: save a design, restart the emulator, find it in Library (T-33). Then open Library, press Home, end the process with `adb shell am kill`, open the app and see Library (T-34).
      Files: `docs/features/milestone-4-library/evidence/part-2/` (not in git)
- [x] 34. The security test of the part: `security-report-part-2.md`. It runs before the tester gives a verdict on what `adb` can read.
- [x] 35. The test of the part: `test-report-part-2.md`, with a result for each criterion of this part and each test case.

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-5 | unit | Given an unreadable storage, when `onTryAgain()` runs, then the storage is opened once more. Given it answers Ready, then the start screen is "Choose a model" or Feed. Given it answers Unreadable, then the error screen stays and the state says that the try failed. Given a try that runs, then a second try and a fresh start do nothing | `app/.../MainViewModelTest.kt` |
| T-2 | AC-5 | UI | Given the error screen, when "Try again" is tapped, then its callback runs once and no dialog shows. Given "Start fresh", then the dialog still asks first. Given a failed try, then the line "Still can't be opened." shows. Both buttons have their name and role | `app/.../DatabaseErrorScreenTest.kt` |
| T-3 | AC-5 | UI | Given the error screen at 412 dp wide, before and after a failed try, then one picture in light and one in dark mode match their baselines | `app/.../DatabaseErrorScreenScreenshotTest.kt` |
| T-4 | AC-11, AC-14 | unit | Given a row with a time in `bookmarkedAt`, then `observeSaved` holds it, and not after the time is set to null. Given three saved rows, then the last saved comes first. Given `insert`, then it answers the id of the new row. Given `design(id)`, then the row or nothing | `core/database/.../DesignDaoTest.kt` |
| T-5 | AC-11, AC-13, AC-14, AC-50 | unit | Given `save` and `unsave`, then the row has the time of the clock, or null, and the design reads as saved or not. Given `saveCopy`, then a new row holds the given recipe, the parent's id, title and type, the source `EDIT`, no feed, and it is saved. The parent's row is as before, and the feed does not hold the copy. Given a DAO that throws the SQL exception, then each of the three writes answers `Failed`. Given an unknown parent, then `Failed` | `data/design/.../RoomDesignRepositoryTest.kt` |
| T-6 | AC-11, AC-32 | UI | Given the toggle off and on, then a screen reader gets its name, the role of a switch and its state. Given a tap, then `onChange` gets the other value. Its touch target is at least 48 dp. The sheet of stickers shows the four new icons and both states | `core/designsystem/.../StickerToggleButtonTest.kt`, `StickerSheetScreenshotTest.kt` |
| T-7 | AC-47 | UI | Given a preview 180 dp wide and one 300 dp wide, then both are 4:5 and the design is laid out at 360 dp wide. Given a font size of 200%, then the layout is the same. The design has no click action and no text for a screen reader | `core/render/.../DesignPreviewTest.kt` |
| T-8 | AC-47 | unit | Given widths in which one, two, three and six cells of 180 dp fit, then there are 2, 2, 3 and 6 columns. The columns fill the width without the spaces | `core/ui/.../AtLeastColumnsTest.kt` |
| T-9 | AC-47 | unit | Given designs and their templates, then each cell has the type of its template, the resolved recipe and the save mark, in the same order. Given a design with an unknown template, then it is left out | `core/ui/.../DesignCellTest.kt` |
| T-10 | AC-11, AC-47, AC-32 | UI | Given a grid, then each cell shows its title and its save button below the preview, and no type sticker. Given a tap on a cell, then `onDesignClick` gets its id. Given a tap on the save button, then `onSavedChange` gets the id and the other value. The save button reads as a toggle with its state. A cell reads "Tidal Glass, card". Every control has 48 dp and shares its touch target with no other. Given a header, then it is the first row | `core/ui/.../DesignGridTest.kt` |
| T-11 | AC-47 | UI | Given a grid at 412 dp wide with a saved cell, a cell that is not saved and a title of two lines, then one picture in light and one in dark mode match their baselines | `core/ui/.../DesignGridScreenshotTest.kt` |
| T-12 | AC-42 | architecture | Given a file of `:core:ui` that imports a feature or a data module, then the rule fails | `architecture-tests/.../RenderRulesTest.kt` |
| T-13 | AC-11 | unit | Given designs of which one is saved, then its cell is saved. Given `onSavedChange(id, true)`, then the design is saved, and with `false` it is not. Given a repository whose writes fail, then the cells stay as they are | `feature/feed/impl/.../FeedViewModelTest.kt` |
| T-14 | AC-47, AC-31 | UI | Given Feed with the new cell at 360, 412, 600, 840, 1280 and 1600 dp wide, at 915 x 412 and at 200% font size, in light and dark mode, and empty and scrolled, then the 22 pictures match their new baselines and no text or control is cut | `feature/feed/impl/.../FeedSizesScreenshotTest.kt`, `FeedScreenScreenshotTest.kt` |
| T-15 | AC-40, early | device | Given the release build on `emulator-5556` and a scroll of Feed of 2 seconds, then at least 90% of the frames are drawn within 32 ms | Evidence of step 18 |
| T-16 | AC-12, AC-13, AC-50 | unit | Given a design that is not changed and not saved, when Save is tapped, then it is saved, the mark is on and the message is "Saved". Given a second tap, then it is not saved and the message is "Removed from saved". Given a changed value, then the mark is off, also for a saved design. Given Save then, then the repository gets a copy with the recipe on the screen and the opened design as parent, the opened design keeps its recipe, the state holds the copy as saved, and the message is "Saved as a new design". Given the old values again, then the mark is the one of the opened design. Given a second change and Save, then the parent is the first copy. Given a write that fails, then the mark stays and the message is "Couldn't save". Given a tap while a write runs, then nothing more is written. Given a new row of the design, then the changed values stay | `feature/detail/impl/.../DetailViewModelTest.kt` |
| T-17 | AC-12, AC-13, AC-32 | UI | Given Detail, then the top bar has a Save toggle with its name and state, and a tap sends `ToggleSave`. Given each of the four messages, then its text shows in a snackbar. Given a design that was not found, then there is no Save button. Every control of the top bar has 48 dp | `feature/detail/impl/.../DetailScreenTest.kt` |
| T-18 | AC-31 | UI | Given Detail with the Save button, then its pictures match their new baselines, and no text or control of the top bar is cut at 360 dp wide and at 200% font size | `feature/detail/impl/.../DetailScreenScreenshotTest.kt`, `DetailSizesScreenshotTest.kt` |
| T-19 | AC-14 | unit | Given saved designs, then the state holds their cells in the order of the repository. Given none, then no cell and not loading. Given `onSavedChange(id, false)`, then the design is not saved and leaves the list | `feature/library/impl/.../LibraryViewModelTest.kt` |
| T-20 | AC-14 | UI | Given saved designs, then the grid shows them, and a tap on one calls `onDesignClick`. Given none, then "Nothing saved yet" and its second line show. Given loading, then neither shows. The title is a heading | `feature/library/impl/.../LibraryScreenTest.kt` |
| T-21 | AC-14 | UI | Given "Saved" with designs and with none at 412 dp wide, then one picture each in light and dark mode match their baselines | `feature/library/impl/.../LibraryScreenScreenshotTest.kt` |
| T-22 | AC-46 | unit | Given saved designs with tags, then the tags are ordered by their number of designs and then by name, and no tag is selected. Given a selected tag, then only its designs are in the state. Given `onTagSelect(null)`, then all are. Given the last design of the selected tag is no longer saved, then no tag is selected | `feature/library/impl/.../LibraryViewModelTest.kt` |
| T-23 | AC-46, AC-32 | UI | Given saved designs, then the chips show "All" and each tag, exactly one reads as selected and has the check icon, and a tap calls `onTagSelect`. Given no saved design, then no chip shows. Given a scroll of the grid, then the chips leave the screen. Every chip has 48 dp to the touch | `feature/library/impl/.../LibraryScreenTest.kt` |
| T-24 | AC-31 | UI | Given "Saved" at 360, 412, 600, 840, 1280 and 1600 dp wide, at 915 x 412 and at 200% font size, in light and dark mode, then the 16 pictures match their baselines and no text or control is cut | `feature/library/impl/.../LibrarySizesScreenshotTest.kt` |
| T-25 | AC-22 | unit | Given two destinations, when a screen is opened, then only the stack of the selected one grows. Given the other destination is selected and the first again, then its screens are as before. Given Back on a second screen, then the first one shows. Given Back on the first screen of Library, then Feed is selected. Given Back on the first screen of Feed, then nothing changes. Given the selected destination is selected again, then its first screen shows. The stacks in use are home, then the selected one | `core/navigation/.../NavigatorTest.kt` |
| T-26 | AC-21, AC-23 | unit | Given windows of 599 x 480, 360 x 800, 600 x 900, 412 x 479 and 915 x 412 dp, then the place is bar, bar, rail, rail and rail. Given the keys of Feed and Library, then the navigation shows. Given the keys of Detail, Settings, Appearance, AI models, "Choose a model" and the test screen, then it does not | `app/.../NavigationPlaceTest.kt` |
| T-27 | AC-21, AC-32 | UI | Given the navigation, then it has exactly two items, Feed and Library, each with its name. The selected one reads as selected. A tap on the other calls `onSelect` with it. Each item has 48 dp | `app/.../MotifNavigationTest.kt` |
| T-28 | AC-21 | UI | Given a window of 412 x 915 dp, then the picture shows a bar. Given 600 x 960 and 915 x 412 dp, then a rail. One picture each in light and dark mode | `app/.../MotifNavigationScreenshotTest.kt` |
| T-29 | AC-42 | architecture | Given a file outside `:app` that names the navigation suite, then the rule fails | `architecture-tests/.../NavigationRulesTest.kt` |
| T-30 | AC-11, AC-14, AC-21, AC-22, AC-23, AC-4 half | e2e | Given the debug build on `emulator-5554`, then `save.yaml` passes: a saved design is in Library, also after a restart of the app, Detail shows no bar, Back from Library shows Feed, and Feed is where the user left it | `.maestro/save.yaml` |
| T-31 | AC-43, early | e2e | Given the last commit with code, then the nine existing flows pass with the bar | Evidence of step 33 |
| T-32 | AC-8, early | e2e | Given the release build on `emulator-5556`, then `smoke.yaml` and `save.yaml` pass | Evidence of step 33 |
| T-33 | AC-4 half | device | Given a saved design on `emulator-5556`, when the emulator is restarted, then the design is still in Library | Evidence of step 33 |
| T-34 | AC-30 half | device | Given the release build with Library open, when Android ends the process in the background and the app is opened again, then Library shows | Evidence of step 33 |
| T-35 | Security | security | Given saved designs, then the report says what `adb` can read in a debug and in a release build, that no log line holds a design, and that the part adds no permission and no open door | Security report |
| T-36 | The project | all | Given the last commit with code, then `./gradlew check --rerun-tasks`, the picture comparison, the release build and the Python tests pass | Evidence of step 33 |

AC-47 passes in this part without its sentence about the long press. Part 4 shows that sentence (decision 16).

One measurement of speed: the Feed scroll of T-15, because the cell is new. Nothing else new draws during a drag or a scroll.

## Points of earlier reports

| Point | Where | What this plan does |
|---|---|---|
| The error screen can show for a database that the next start can read, and it only offers the delete | `test-report-part-1.md`, question 1. `security-report-part-1.md`, note 2 and question 2 | Step 2: "Try again" and a new text (decision 13) |
| A database that is damaged further inside crashes the app | `test-report-part-1.md`, question 2 | Nothing. It stays a known gap (decision 14) |
| A debug build, or a build signed with the fake key, reads the database | `security-report-part-1.md`, note 1 | From this part on the database holds what the user saved. The security test of this part says so again (T-35). The fix stays "a real key before the first real release" |
| The passphrase stays in memory | `security-report-part-1.md`, note 3 | Nothing. Accepted in part 1 |
| "Start fresh" with content that is worth something | `test-report-part-1.md`, "Open risks" | The dialog already says "Remove all saved designs? This can't be undone." Step 2 makes "Start fresh" the second button |
| The saved logs of T-17 held only selected lines | `test-report-part-1.md`, "Small points" | The security test of this part saves the whole log of one start and one save |

## Decisions to check

1. **A copy gets the source `EDIT`.** It is an eighth value, next to `SAMPLE` of part 1. The other way: the copy keeps the source of its parent. Part 5 will use `SHUFFLE` for a copy after a shuffle.
2. **The parent of a copy is the design on the screen before the change.** So a second copy in the same Detail has the first copy as its parent, not the design that was opened.
3. **A failed save in Feed or Library says nothing.** The mark just stays. Only Detail has a snackbar (your answer of today).
4. **"Start fresh" becomes an outlined button,** because "Try again" is now the main one. `design.md` had it as the only, filled button. After a try that fails the screen says "Still can't be opened."
5. **The new text of the error screen:** "Something is wrong with your saved designs or with the key that protects them. Try again first. If it still fails, Start fresh removes them and makes a new, empty library. Your models and settings stay."
6. **`TitleBadge` moves to the design system,** because Library has the same badge as Feed.
7. **A wide window has up to 7 columns in this part.** Today it has 4. Part 3 makes it two panes with 2, 3 or 4 columns.
8. **Only one new library now:** the navigation suite. The window size comes from `LocalWindowInfo`, which Detail already uses. The other adaptive libraries come with the panes in part 3.
9. **Which screens show the bar is a list of keys in `:app`.** Part 4 adds the collection screen to it.
10. **Library can't be reached for two pull requests,** 2g and 2h. 2i adds the bar.
11. **Tags with the same number of designs are ordered by name.** The selected tag is not kept after Android ended the process.
12. **Every save button of a grid has the name "Save",** as `design.md` says. A screen reader hears it right after the cell it belongs to.
13. **The Feed scroll is measured on the emulator,** not on the vivo. The vivo is used once, in part 6, as `parts.md` says.
14. **The security test runs before the test,** as in part 1.
15. **Ten pull requests,** each under about 600 changed lines without pictures. `parts.md` had five as a first cut.

## Needs approval

- **A new library:** `androidx.compose.material3:material3-adaptive-navigation-suite`, 1.5.0 by the Compose BOM. `requirements.md` already names it.
- **New modules:** `:core:ui`, `:feature:library:api` and `:feature:library:impl`.
- **A download:** four icon files of about 1 KB each from `google/material-design-icons`, Apache 2.0, as in Milestone 2.
- **Changed documents:** AC-5 and the new AC-50 in `requirements.md`, the error screen and one snackbar in `design.md`, the list of pull requests in `parts.md`.
- **Baselines recorded again:** the 22 pictures of Feed, the pictures of Detail with the top bar, the two of the error screen and the two of the sticker sheet.
- **The emulators:** the session starts both. On `emulator-5556`: an uninstall when the build changes between debug and release, and one restart. On `emulator-5554`: only an install over the old build, and `save.yaml` saves one design and removes the mark again.
- **Git:** one worktree, ten branches and their commits, without attribution lines. Pushing and the ten stacked pull requests only when you say so.

## Risks

| Risk | What we do |
|---|---|
| The navigation suite of 1.5.0 has other names than the docs of 1.3, or needs an opt-in | Step 26 reads its sources before any code. An opt-in stays in one file of `:app` |
| The bar and the screens both leave room for the system bars, so Feed gets an empty band or is cut | The pictures of T-28 and the look on the emulator in step 30 |
| The decorated entries of two stacks don't keep the state of the stack that does not show | The flow of T-30 leaves Feed scrolled, opens Library and comes back. If the position is lost: stop and report |
| R8 breaks the new library or the new nav key | The keep rule for nav keys covers `LibraryNavKey`. Step 33 runs two flows on the release build |
| Live previews in more cells make the scroll slow | T-15 measures it once. Thumbnail files are planned with the paged Feed (decision 5 of `requirements.md`) |
| A unit test can't make Android's SQL exception on the computer | The builder tries it first. Fallback: that test class runs with Robolectric, and the pull request says so |
| Maestro can't tell the ten "Save" buttons apart | The flow takes the first one, which belongs to the first design. Fallback: a position relative to the title |
| The icons can't be downloaded | Stop and report. No icon is drawn by hand |
| A flow that stops in the middle leaves a saved design on `emulator-5554` | Harmless. The next run of the flow stops at its first check and changes nothing. The mark is removed by hand, and the report says so |
| Two stacks hold the same Detail key | Can't happen in this part. Written down for part 3 in "Behavior" |
| What can't run here today | Nothing. Both emulators can be started, and the vivo is not needed |

## Changes to the plan

- **Step 2:** `core/testing/.../FakeDesignStorage.kt` changed too. It counts the opens, can take time to open, and its state can change between two opens.
- **Step 2:** `OutlinedButton` of this Material version draws its text in `onSurfaceVariant`. "Start fresh" gets `primary` by hand, as `design.md` says. Its outline is the stock one.
- **Step 4:** `FakeDesignRepository` also answers the parent of a copy (`parentOf`), for the Detail tests of step 19. Its KDoc is gone, because the project has no comments in code.
- **Step 6:** the unit tests can make Android's SQL exception on the computer, so the fallback with Robolectric was not needed.
- **Step 8:** `MaterialSymbols-NOTICE.txt` and `docs/project-overview.md` changed too, because they list every icon with its source. `ExperimentalMaterial.kt` did not change.
- **Step 9:** `DesignPreview` does not cut its corners. The step doesn't name them, so the cell of step 12 gives the 16 dp corners with a `clip` in the modifier.
- **Step 9:** T-7 checks the layout by comparing the pixels with a `DesignFrame` of 360 x 450 dp, because the content of `DisplayOnly` can't be found by a test. It uses the button template and draws both at the same place, so the pixels are equal.
- **Step 10:** only `:core:designsystem` was recorded again. The two sheets are the only pictures that change.
- **Step 11:** `docs/project-overview.md` changed too. A new module goes into the module map.
- **Step 12:** `DesignGrid` adds the 16 dp around the cells to its `contentPadding`, and hides what scrolls above the top of that padding, as `endBelow` of Feed does. So Feed and Library only hand over the padding of their bars.
- **Step 12:** the save button has 12 dp below it and 8 dp beside it. With less room the round corner of the card cuts a piece of its 48 dp.
- **Step 12:** the save button lies inside its cell, so "shares its touch target with no other" of T-10 is checked in two ways: a tap at two opposite corners of the 48 dp only saves, and two cells never overlap.
- **Step 12:** `DesignCells.kt` in the tests of `:core:ui` makes the cells for both test classes.
- **Step 15:** the test helper `FeedCards.kt` is now `FeedCells.kt`, because it makes cells. `TouchTargets.kt` changed too: a save button may share its touch target only with the cell that it lies inside.
- **Step 15:** the test of `feedColumns` went with the function. `AtLeastColumnsTest` of `:core:ui` checks the columns.
- **Step 15:** `docs/project-overview.md` changed too: Feed uses `:core:ui` and no longer `:core:render`, and the gap about `GridCells.Fixed` is already gone, so step 32 has one point less.
- **Step 16:** 20 of the 22 pictures changed. `emptyLight` and `emptyDark` are the same as before, because an empty Feed has no cell. The first cell is saved in the pictures of the sizes and in `feedLight` and `feedDark`, so both states of the save button show.
- **Step 16:** only `:feature:feed:impl` was recorded again. `verifyRoborazziDebug` ran for the whole project.
- **Step 16:** at 1600 dp wide there are 8 columns, not up to 7: eight cells of 180 dp fit without a rail.
- **Step 16:** at 200% font size and 412 dp wide a long word breaks inside the word: "Midnigh" and "t Aqua...". It is in the known gaps of `docs/project-overview.md`.
- **Step 18:** the emulator `Motif_No_Model` runs with `-gpu host` for the measurement. Started with `-no-window` alone, it draws with software graphics (`gles_mode_selected:swangle` in its log), and the first try could not run: Feed moved by 11% of the screen after the five swipes of the script, so the script stopped with exit code 2. With host graphics, on the release build of commit `0f37681`: 102 frames, 100.0% within 32 ms, 90th percentile 20 ms. `conventions.md` now says how to start a headless emulator for a measurement.
- **Step 19:** `isSaved` of `DetailUiState` is computed from the opened design and the recipe on the screen, not stored, so the mark can't disagree with the values.
- **Step 19:** Detail sets the mark and opens the copy as soon as the write is done, and does not wait for the row from the database. A quick second tap then removes the mark instead of saving again or making a second copy.
- **Step 19:** after "Saved as a new design" the swatches "From this design" are the colors of the copy, because the copy is now the opened design.
- **Step 19:** `FakeDesignRepository` can take time to write (`writeMillis`), for the test of a second tap.
- **Step 20:** `DetailMessageSnackbar.kt` is new. It works as `SaveFailureMessage` of Settings, but a new message takes the place of the one that shows. In a queue, "Saved" would still show after a second tap removed the mark. `DetailEntry.kt` did not change.
- **Step 20:** the title in the top bar of Detail gets smaller when it does not fit the 64 dp of the bar. With the save button beside it, 7 of the 10 sample titles broke into two lines at 360 dp wide and 200% font size, and the bar cut them (T-18). Where the title fits, it looks as before.
- **Step 20:** 37 of the 45 pictures changed. The other 8 have no save button: the two of a design that was not found, the four of the stage alone, and the two in landscape with the keyboard open, where the top bar is hidden. The design is saved in `detailLight` and `detailDark`, so both states of the save button show.
- **Step 22:** `LibraryUiState` holds only `cells` and `isLoading`. The tags and the selected tag come with the filter in step 24.
- **Step 22:** two more small test files. `SavedCells.kt` makes the saved cells for the screen test and the pictures, and `ShowLibrary.kt` draws the second frame that the blur needs, as `ShowFeed.kt` does.
- **Step 22:** `TouchTargets.kt` of Feed is not copied. "Saved" has no control of its own yet, and the tests of `:core:ui` check the 48 dp of a cell and its save button. The chips of step 24 are the first own controls of Library.
- **Step 22:** the two lines of the empty state are both `bodyMedium`, as the table of `design.md` says. The one line of the empty Feed is `bodyLarge`.
- **Step 22:** T-19 also checks that the list stays as it is when a save mark can't be removed (AC-50), as T-13 does for Feed.
- **Step 22:** `docs/project-overview.md` changed too: the two new modules are in the module map.
- **Step 24:** a chip reads as a radio button, not as the checkbox of the stock `FilterChip`, because exactly one is selected. `ChoiceButtons` does the same.
- **Step 24:** a tag that one design holds twice counts once.
- **Step 24:** the row of chips ends at the 16 dp around the grid, not at the edge of the screen, because it is a row of `DesignGrid`. A row that is too long is cut there.
- **Step 24:** the 48 dp of the chips are checked in `LibraryScreenTest.kt`. `TouchTargets.kt` of Feed is still not copied.
- **Step 24:** 2 of the 4 pictures of step 22 changed: `savedLight` and `savedDark`, now with the tag "calm" selected. The 16 pictures of the sizes have "All" selected. Only `:feature:library:impl` was recorded again.
- **Step 24:** at 200% font size the pictures show the known gap of the cell: "Midnigh" and "t Aqua...".
- **Step 24:** `docs/project-overview.md` changed too: the line of `:feature:library:impl` names the chips.
- **Step 26:** the catalog names the library without a version, as it does for Material 3, so the Compose BOM pins it at 1.5.0. It brings in `androidx.compose.material3.adaptive:adaptive`, which the BOM pins at 1.3.0, and no pane library. It needs no opt-in.
- **Step 27:** `Navigator` has `destinationsInUse`, a list of destinations, instead of `backStacksInUse`. `:app` decorates every back stack, also the one that does not show, and needs to know which of them to draw.
- **Step 28:** `BackStacks.kt` in `:app` is new. It keeps the back stacks, the selected destination and the decorated entries.
- **Step 28:** the bar is the short bar and the rail the collapsed wide rail, the two that the sources of the library recommend. The stock rail is `surface`, not `surfaceContainer` as the table of `design.md` says. The bar is `surfaceContainer`.
- **Step 28:** a screen without navigation uses the type `None`, not the hidden state of the scaffold. So the bar goes away at once, and the screen is not measured again in every frame of an animation.
- **Step 28:** the scaffold takes the space of the system bars that its bar or rail covers away from the screens. `FeedScreen` and `LibraryScreen` did not change.
- **Step 28:** `:app` uses `:feature:detail:api` and `:feature:benchmark:api` in its tests, for the keys of T-26.
- **Step 28:** the pictures draw a second frame, as those of Feed do. Without it, one of the six was blank.
- **Step 28:** `docs/project-overview.md` changed too, with one new known gap: in a window with a rail, the grid can come back from Detail or Settings up to one row higher.
- **Step 30:** on `emulator-5554`, with the debug build of commit `cbb3efa` over the old one: `smoke.yaml` passes with the bar. A tap on Library in the bar opens it, Back there shows Feed, and Back on Feed closes the app. The grid ends at the bar with no empty band. In landscape the rail is on the left, beside the status bar, and Feed has four columns. The model file is still on the emulator. The pictures are in `evidence/part-2/bar-smoke/`.
- **Step 31:** the flow starts with a look at Library and fails there when a design is saved already. It does not remove an old mark, because that could be one of the developer's. The row in "Risks" says so now.
- **Step 31:** Feed is scrolled to "Lemon Press", its last design, so that the first row is surely off the screen.
- **Step 32:** `design.md` changed too: the title of Detail gets smaller when it does not fit the top bar, and the rail has the stock color `surface`.
- **Step 32:** four known gaps are new in `docs/project-overview.md`: the silent failed save in a cell, `Written` for a design that is gone, the end of the chip row, and no picture of the bar or the rail at 200% font size.
- **Step 31, the run:** `save.yaml` passed on its first run on `emulator-5554`, with the debug build of the code of commit `cbb3efa`. Every selector matched as written. After the run nothing is saved on the emulator. The output is in `evidence/part-2/save-flow/`.
- **Step 33, the checks:** the planner ran them, not a builder, on commit `49e6bfd`, the last commit that changes more than documents. The commits after it change only `.md` files, and none of them is `docs/sample-prompts.md`, the one document that a test reads. Results, with the outputs in `evidence/part-2/end-of-part/`:
  - `./gradlew check --rerun-tasks`: pass. 806 tasks ran. The 144 result files hold 1077 tests, 0 failed, 0 skipped.
  - `./gradlew verifyRoborazziDebug`: pass, and no file changed. The project has 193 baseline pictures.
  - `./gradlew :app:assembleRelease --rerun-tasks`: pass. The APK has 76,850,819 bytes.
  - The tests of the Python scripts: 36 ran, OK.
- **Step 33, the devices:** every flow passed on its first run.
  - `emulator-5554`, debug build installed over the old one: `smoke.yaml`, `slider.yaml`, `slider-ends.yaml`, `blur.yaml`, `save.yaml`, `engine-reuse.yaml` and `model-benchmark.yaml`. The model file is still there, and nothing is saved.
  - `emulator-5556`, release build, after `pm clear`: `choose-model.yaml`, `ai-models.yaml`, `appearance.yaml`, `smoke.yaml` and `save.yaml`. `appearance.yaml` ran only here, so the picks of `emulator-5554` were not touched.
  - T-33: "Tidal Glass" was saved on `emulator-5556`, the emulator was restarted with `adb reboot`, and Library showed it again.
  - T-34: with Library open, Home, then `adb shell am kill`. The process was gone. Opened again, the same activity came back in a new process, and Library showed with its saved design. The first try of this check was not valid: the planner started the app with two different intents, so Android put a second activity on top, which showed Feed. The second try used the launcher's intent both times.
  - The saved design stays on `emulator-5556` for the security test.
- **Steps 34 and 35, the reports:** `security-report-part-2.md` says ready, with 0 problems to fix and 5 notes. `test-report-part-2.md` says ready: the 11 criteria that this part completes pass, the 8 that it covers by half or early hold as far as they go, and all 36 test cases pass. The tester made one device run of its own on `emulator-5556`, for "Back on Feed closes the app". Both reports end with two questions for the developer: the title of a cell that breaks inside a word at 200% font size, and `saveCopy`, which would crash on a component type it does not know.
- **After the reports:** the developer decided on 26 December 2026 that both open questions are answered by part 5: the title of a cell that breaks inside a word, and `saveCopy` with a component type it does not know. It is decision 17 of `requirements.md`, and `parts.md` lists both under part 5.
