# Milestone 4, part 4: collections plan

Status: Approved

Part 4 of `parts.md`, in ten stacked pull requests: 4a to 4j. It completes AC-4, AC-15, AC-16, AC-17, AC-18, AC-19, AC-20 and AC-30 of `requirements.md`. It also shows the sentence of AC-47 about the long press (decision 16), and the pictures of AC-31 for a collection.

After this part the user makes collections, puts saved designs into them from a grid or from Detail, and finds them in the "Collections" view of Library. A collection opens as a grid, and on a wide window it is the left pane beside Detail.

Written at commit `f5cc309` on 26 December 2026. Kotlin code follows `.claude/rules/clean-code.md`, `conventions.md` and `preferences.md`.

## Approach

- **The database is ready.** Version 1 already has `collections` and `collection_designs`, with a unique name that ignores case and with deletes that cascade. This part adds a DAO and no schema change.
- **Collections get their own repository,** `CollectionRepository` in `:domain:design`, next to `DesignRepository`. The name rule is domain code. Two writes touch two tables and are one transaction each: a design that goes into a collection is saved too, and a design that is no longer saved leaves its collections.
- **"Saved" and "Collections" are two screens that replace each other** (your answer of today). "Collections" has its own nav key and is not a pane, so it fills the window, as `design.md` asks. A collection is a third nav key and a left pane. With this, Back from a collection with its Detail leaves both and shows "Collections". The pane library does that by itself, as it does for Feed today. One screen with two views would put two lists into one pane history, and Back would then jump to Feed.
- **The sheet "Add to collection" is a screen of Library,** with its own nav key, ViewModel and entry. `:app` shows that entry in a `ModalBottomSheet` over what is below it, with a small scene strategy of its own. Feed, "Saved", a collection and Detail only navigate to the key. The other way, a shared sheet with its state in four ViewModels, repeats the same five actions four times.
- **The question "Remove from saved?" is asked by the UI,** in `DesignGrid` and in Detail, before the ViewModel hears of the tap. A design knows in how many collections it is (`Design.collectionCount`), so no ViewModel of a grid changes.
- **The first pull request proves the two unknowns** with tests that stay: a sheet over one and over two panes, and Back from a collection with two panes. If one can't pass, the builder stops and reports.

## Architecture

```mermaid
flowchart TD
    subgraph app[":app"]
        Shell["MotifShell, BackStacks (change)"]
        Sheets["SheetScenes.kt: the sheet scene (new)"]
        Panes["PaneScenes.kt, NavigationPlace.kt, PickADesign.kt (change)"]
    end
    subgraph library[":feature:library"]
        Keys["api: CollectionListNavKey, CollectionNavKey, AddToCollectionNavKey (new)"]
        Saved["LibraryScreen with the view switch (change)"]
        CollectionList["CollectionListScreen, ViewModel (new)"]
        Collection["CollectionScreen, ViewModel (new)"]
        Sheet["AddToCollectionSheet, ViewModel (new)"]
        NameDialog["CollectionNameDialog (new)"]
    end
    Feed[":feature:feed:impl (change)"]
    Detail[":feature:detail:impl (change)"]
    Grid[":core:ui DesignGrid: cell menu, RemoveFromSavedDialog (change)"]
    Navigator[":core:navigation Navigator (change)"]
    Icons[":core:designsystem three icons, FittingTitle (change)"]
    Domain[":domain:design CollectionRepository, name rule, two use cases (new), Design.collectionCount (change)"]
    Data[":data:design RoomCollectionRepository (new), RoomDesignRepository (change)"]
    Database[":core:database CollectionDao (new)"]
    Model[":core:model CollectionId (new)"]
    Testing[":core:testing FakeCollectionRepository (new)"]

    Shell --> Sheets
    Shell --> Panes
    app --> library
    Feed --> Keys
    Detail --> Keys
    Feed --> Grid
    Saved --> Grid
    Collection --> Grid
    Detail --> Grid
    CollectionList --> NameDialog
    Collection --> NameDialog
    Sheet --> NameDialog
    library --> Navigator
    library --> Domain
    Data --> Domain
    Data --> Database
    Keys --> Model
    Domain --> Model
    Testing --> Domain
```

## Main flow

A long press in Feed puts a design that is not saved into a collection.

```mermaid
sequenceDiagram
    actor User
    participant Grid as DesignGrid
    participant Entry as FeedEntry
    participant Shell as NavDisplay in :app
    participant Sheet as AddToCollectionViewModel
    participant Repository as RoomCollectionRepository
    participant Dao as CollectionDao

    User->>Grid: long press on a cell
    Grid-->>User: menu: Save, Add to collection
    User->>Grid: Add to collection
    Grid->>Entry: onAddToCollection(designId)
    Entry->>Shell: navigate(AddToCollectionNavKey(designId))
    Shell-->>User: the sheet, over Feed
    Sheet->>Repository: observeCollections(), observeCollectionsOf(designId)
    Repository-->>Sheet: every collection, and which ones hold the design
    User->>Sheet: tap the row "Music app"
    Sheet->>Repository: addDesign(collectionId, designId)
    Repository->>Dao: one transaction: the row of the pair, and the save mark when there is none
    alt written
        Dao-->>Repository: done
        Repository-->>Sheet: the lists again
        Sheet-->>User: the row is ticked, and the cell in Feed shows Saved
    else the write fails
        Dao-->>Repository: SQLException
        Repository-->>Sheet: Failed
        Sheet-->>User: the row keeps its mark
    end
```

## Data and API

```kotlin
// :core:model
@Serializable @JvmInline value class CollectionId(val value: Long)

// :feature:library:api. Ids only, never a name.
@Serializable data object CollectionListNavKey : NavKey
@Serializable data class CollectionNavKey(val collectionId: CollectionId) : NavKey
@Serializable data class AddToCollectionNavKey(val designId: DesignId) : NavKey

// :core:navigation, Navigator
fun showAsFirstScreen(key: NavKey)   // the stack of the selected destination becomes this one key
fun goBackFrom(key: NavKey)          // takes this key and all above it off that stack. Never the first key

// :core:database
@Dao interface CollectionDao         // every text is a bound parameter. No query is built from text
data class CollectionRow(val id: Long, val name: String, val designCount: Int)
data class DesignCollectionCount(val designId: Long, val collectionCount: Int)

// :domain:design
data class DesignCollection(val id: CollectionId, val name: String, val designCount: Int)
data class Design(val id: DesignId, val recipe: Recipe, val isSaved: Boolean = false, val collectionCount: Int = 0)

const val COLLECTION_NAME_MAX_LENGTH = 30
enum class CollectionNameProblem { EMPTY, TOO_LONG, TAKEN }

sealed interface CollectionWriteResult {
    data class Written(val id: CollectionId) : CollectionWriteResult
    data class NameRefused(val problem: CollectionNameProblem) : CollectionWriteResult
    data object Failed : CollectionWriteResult
}

interface CollectionRepository {
    fun observeCollections(): Flow<List<DesignCollection>>              // the newest first
    fun observeCollection(id: CollectionId): Flow<DesignCollection?>
    fun observeDesigns(id: CollectionId): Flow<List<Design>>            // the last added first
    fun observeCollectionsOf(design: DesignId): Flow<Set<CollectionId>>
    suspend fun create(name: String): CollectionWriteResult
    suspend fun rename(id: CollectionId, name: String): CollectionWriteResult
    suspend fun delete(id: CollectionId): CollectionWriteResult
    suspend fun addDesign(collection: CollectionId, design: DesignId): CollectionWriteResult
    suspend fun removeDesign(collection: CollectionId, design: DesignId): CollectionWriteResult
}

// :domain:design, package usecase. They trim, check the name rule, then write.
class CreateCollection { suspend operator fun invoke(typedName: String): CollectionWriteResult }
class RenameCollection { suspend operator fun invoke(id: CollectionId, typedName: String): CollectionWriteResult }

// :core:ui
data class DesignCell(/* as today */ val collectionCount: Int)

@Composable
fun DesignGrid(
    cells: List<DesignCell>,
    onDesignClick: (DesignId) -> Unit,
    onSavedChange: (DesignId, Boolean) -> Unit,
    onAddToCollection: (DesignId) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    selectedDesign: DesignId? = null,
    onRemoveFromCollection: ((DesignId) -> Unit)? = null,
    header: (@Composable () -> Unit)? = null,
)

@Composable
fun RemoveFromSavedDialog(collectionCount: Int, onConfirm: () -> Unit, onDismiss: () -> Unit)

// :app, SheetScenes.kt
internal class SheetSceneStrategy : SceneStrategy<NavKey>     // the top entry in a ModalBottomSheet, over the scene below
internal fun sheetMetadata(key: NavKey): Map<String, Any>
internal fun List<NavKey>.screenBelowSheets(): NavKey         // the key that decides about the bar and the rail

// :feature:library:impl. One entry builder for each key, the only public declarations
fun EntryProviderScope<NavKey>.collectionListEntry(navigator: Navigator)
fun EntryProviderScope<NavKey>.collectionEntry(navigator: Navigator)
fun EntryProviderScope<NavKey>.addToCollectionEntry(navigator: Navigator)

// :feature:detail:impl
data object AddToCollection : DetailAction
data object CollectionsOpened : DetailAction
// DetailUiState: val designForCollections: DesignId? = null
```

The use cases live in `domain.design.usecase`, the first of that package. The name rule and the result types are one package up, as the Konsist rule asks.

## Behavior

**The two views of Library.** A tap on "Collections" makes `CollectionListNavKey` the only key of Library's back stack, and a tap on "Saved" makes it `LibraryNavKey`. The other view starts fresh: the scroll position, the selected tag and an open Detail of "Saved" are gone. A tap on the selected view does nothing. The view that shows is kept through a turn and through a process end, because it is the back stack.

**Back.**

| Where | One pane | Two panes |
|---|---|---|
| "Saved" or "Collections" | Feed shows | Feed shows |
| A collection | "Collections" shows | With its Detail: both leave, "Collections" shows |
| Detail above a collection | The collection shows | See above |
| The sheet | Only the sheet closes | Only the sheet closes |
| The Back button of a collection | "Collections" shows | "Collections" shows, also while a Detail is open beside it |

**A collection as a pane.** From 840 dp wide a collection is the left pane, as Feed and "Saved": its first design is selected by itself, the selected cell has the outline, and an empty collection has "Pick a design" beside it. "Collections" is never a pane.

**"Pick a design" waits** (your answer of today). The sticker and the text show only when the right pane is still empty after 500 ms. A list that selects its first design in that time never shows them.

**The sheet.** It closes by a swipe, by Back or by a tap outside. A tap on a row writes at once. "New collection" opens the name dialog over the sheet. A new collection is only made: the user ticks it, as the flow of `requirements.md` says. The bar or the rail stays as it was below the sheet.

**Names.** The typed name is trimmed. The field takes at most 30 characters. Empty after the trim: "Enter a name." The name of another collection, compared in Kotlin with `equals(ignoreCase = true)`: "You already have a collection with this name." The unique index of the table is the second guard. It only knows the letters A to Z, so the Kotlin check is the stricter one. A collection may be renamed to its own name in other letters.

**Saved too** (AC-17). `addDesign` is one transaction: the row of the pair, and `bookmarkedAt = now` only when the design has none. A second add of the same pair changes nothing. A design that leaves its last collection stays saved.

**Remove from saved** (AC-15). A tap that would remove the save mark of a design with `collectionCount > 0` opens `RemoveFromSavedDialog` first: in a cell, in the menu of a cell, and in Detail. "Remove" then calls the same `onSavedChange` as today. The data layer always takes a design out of its collections when the save mark goes, in one transaction, whoever asks.

**Delete a collection.** It asks first. The rows of its pairs go with it by the cascade of the table. Its designs keep their save mark. The screen of a collection that is gone closes by itself: after a delete, and when its id is not in the database.

**Detail with changes** (your answer of today). "Add to collection" on a design with changed values saves the design on the screen as a new design first, with the snackbar "Saved as a new design", and then opens the sheet for the new design. When that save fails, the snackbar says "Couldn't save" and no sheet opens. Without changes the sheet opens for the design that Detail shows, which is the copy after an earlier "Saved as a new design". A second tap while a write runs does nothing, as with Save today.

**A write that fails** (AC-50). A row of the sheet and a cell keep their mark. The name dialog stays open with "Couldn't save." in its error line.

**What is kept.**

| What | A turn of the device | A process end |
|---|---|---|
| The view of Library, an open collection, an open sheet | Yes, the back stack | Yes, the back stack |
| The open name dialog and its text | Yes | The text field is restored, the dialog is closed |
| An open delete dialog or "Remove from saved?" | Yes | Yes. It is a question again, and nothing changes without its tap |
| An open menu | No | No |

The saved state gets three new things: the ids in the three nav keys, the text of an open name dialog, and the flags of open dialogs, with the id of the design for "Remove from saved?". The name of a stored collection is never in it.

**No log line** names a collection.

**Between the pull requests.** 4a to 4e change nothing that the user can reach. From 4f the long press and the sheet work, so a collection can be made and filled. It can be looked at from 4h. The stack is merged from the bottom up.

## Steps

One Opus 5.6 builder for each pull request, in one worktree, one at a time. Each pull request has the branch below it as its base. Only 4a has `main`. Every pull request ends with `./gradlew check` passing and leaves the app working.

`...` stands for `src/main/kotlin/dev/taiphuong/motif/<module path>`, and `test/...` for the same path under `src/test/kotlin`.

Rules for every builder and tester of this part:

- Read `.claude/rules/clean-code.md`, `conventions.md` and `preferences.md` first, and follow them. No comments in code. Reread the diff before the end.
- A pull request that grows past about 600 changed lines, without pictures and generated files, is split. Stop and say where.
- A ViewModel with more than about 5 actions uses one `onAction` with a sealed interface, as `conventions.md` says.
- One Gradle command at a time in the worktree. A rerun of unit tests uses `testDebugUnitTest --rerun`.
- Temporary files stay inside the worktree, in `build/<role>-tmp/`, never in the system temp folder. No delete outside the worktree. No large probe files.
- Every `adb` and `maestro` call names its emulator. Never an uninstall, a clear or a build signed with the fake key on `emulator-5554`. The vivo is attached and is not used. No serial number of a real device in a tracked file.
- The planner runs the device steps, not the builder.
- Commits and pull requests have no attribution lines.
- A new or changed picture is looked at once. `verifyRoborazziDebug` runs in its own call.

### Pull request 4a: `milestone-4/4a-collection-navigation`

The keys and the proof that the shell can show them. No screen exists yet, so the app works as before.

- [x] 1. The documents of this plan go in as the first commit: `requirements.md` (the decisions of this plan), `design.md` (the two views as two screens, the sheet, Detail with changes, the wait of "Pick a design", the new texts), `parts.md` (the pull requests of part 4) and `plan-part-4.md`.
      Files: `docs/features/milestone-4-library/*.md`
      Check: `git status` shows nothing else.
- [x] 2. `CollectionId`, and the three nav keys with their ABI dump (`./gradlew updateKotlinAbi`, intended).
      Files: `core/model/.../CollectionId.kt` (new), `feature/library/api/.../CollectionListNavKey.kt`, `CollectionNavKey.kt`, `AddToCollectionNavKey.kt` (new), `feature/library/api/api/api.api` (change)
      Check: `./gradlew checkKotlinAbi`
- [x] 3. `Navigator.showAsFirstScreen` and `Navigator.goBackFrom`. Test T-1.
      Files: `core/navigation/.../Navigator.kt` (change), `core/navigation/test/.../NavigatorTest.kt` (change)
      Check: `./gradlew :core:navigation:testDebugUnitTest --rerun`
- [x] 4. The shell, proven (AC-22, AC-24, AC-25, AC-26). Read first, in the sources of `navigation3-ui` 1.2.2: `OverlayScene`, `DialogScene` and `SceneState`. Write what differs from this plan into "Changes to the plan". Then: `SheetScenes.kt` with the strategy, the metadata of `AddToCollectionNavKey` and `screenBelowSheets`. `paneMetadata` makes `CollectionNavKey` a left pane. `CollectionListNavKey` gets no pane. `showsNavigation` answers yes for both. `MotifShell` gives `NavDisplay` the sheet strategy before the pane strategy, and asks `showsNavigation` with the screen below a sheet. Tests T-2 to T-5 draw the real shell with stand-in screens.
      Files: `app/.../SheetScenes.kt` (new), `PaneScenes.kt`, `BackStacks.kt`, `NavigationPlace.kt`, `MotifShell.kt` (change), `app/test/.../PaneScenesTest.kt`, `NavigationPlaceTest.kt` (change)
      Check: `./gradlew :app:testDebugUnitTest --rerun`. If T-3 or T-5 can't pass: stop and report. No other way to show the sheet without a yes.
- [x] 5. "Pick a design" shows after 500 ms (AC-25). The tests and pictures that show it move the test clock. Test T-6.
      Files: `app/.../PickADesign.kt` (change), `app/test/.../PaneScenesTest.kt`, `PaneShellScreenshotTest.kt` (change)
      Check: `./gradlew :app:testDebugUnitTest --rerun`, then `./gradlew verifyRoborazziDebug`: no picture of `:app` changes.
- [x] 6. The rule (T-7): no nav key holds a text. If a key of today has one: stop and report.
      Files: `architecture-tests/.../NavigationRulesTest.kt` (change)
      Check: `./gradlew :architecture-tests:test --rerun`
- [x] 7. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull request 4b: `milestone-4/4b-collection-dao`

- [x] 8. `CollectionDao` with its two result rows, and its place in `MotifDatabase` and `DatabaseModule` (AC-17, AC-19, AC-20). It reads: every collection with its number of designs, the newest first; one collection; the designs of a collection, the last added first; the ids of the collections of a design; the number of collections of each design. It writes: insert, rename, delete, and two transactions, "add a design and save it when it is not" and "remove the save mark and leave every collection". The schema file of version 1 does not change. Tests T-8 to T-11, with the in-memory database of `DesignDaoTest`.
      Files: `core/database/.../CollectionDao.kt`, `CollectionRow.kt`, `DesignCollectionCount.kt` (new), `MotifDatabase.kt`, `DatabaseModule.kt` (change), `core/database/test/.../CollectionDaoTest.kt` (new)
      Check: `./gradlew :core:database:testDebugUnitTest --rerun`, and `git status` shows no change under `core/database/schemas`.
- [x] 9. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull request 4c: `milestone-4/4c-collection-domain`

- [x] 10. The types and the name rule (AC-18): `DesignCollection`, `CollectionRepository`, `CollectionWriteResult`, `CollectionNameProblem`, and one function that checks a typed name against the other names. `Design` gets `collectionCount` and refuses a negative one. Tests T-12 and T-14.
      Files: `domain/design/.../DesignCollection.kt`, `CollectionRepository.kt`, `CollectionWriteResult.kt`, `CollectionName.kt` (new), `Design.kt` (change), `domain/design/test/.../CollectionNameTest.kt` (new), `DesignTest.kt` (change)
      Check: `./gradlew :domain:design:test --rerun`
- [x] 11. `FakeCollectionRepository`, and the use cases `CreateCollection` and `RenameCollection` (AC-18). The fake holds only what a ViewModel test needs. Test T-13.
      Files: `core/testing/.../FakeCollectionRepository.kt` (new), `domain/design/.../usecase/CreateCollection.kt`, `RenameCollection.kt` (new), `domain/design/test/.../usecase/CreateCollectionTest.kt`, `RenameCollectionTest.kt` (new), `domain/design/build.gradle.kts` (change, only if the tests need `:core:testing`)
      Check: `./gradlew :domain:design:test :architecture-tests:test --rerun`
- [x] 12. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull request 4d: `milestone-4/4d-collection-data`

- [x] 13. `RoomCollectionRepository`, bound in `DesignDataModule` (AC-16, AC-17, AC-19, AC-20). A write that throws `SQLException` answers `Failed`. Test T-15, with `FakeCollectionDao`.
      Files: `data/design/.../RoomCollectionRepository.kt`, `CollectionRows.kt` (new), `DesignDataModule.kt` (change), `data/design/test/.../FakeCollectionDao.kt`, `RoomCollectionRepositoryTest.kt` (new)
      Check: `./gradlew :data:design:testDebugUnitTest --rerun`
- [x] 14. `RoomDesignRepository` gives every design its `collectionCount`, and `unsave` uses the transaction of step 8 (AC-15). `toCells` carries the number into `DesignCell`. Test T-16.
      Files: `data/design/.../RoomDesignRepository.kt`, `DesignRows.kt` (change), `data/design/test/.../RoomDesignRepositoryTest.kt`, `FakeDesignDao.kt` (change), `core/ui/.../DesignCell.kt` (change), `core/ui/test/.../DesignCellTest.kt` (change), `core/testing/.../FakeDesignRepository.kt` (change, only if a test needs it)
      Check: `./gradlew :data:design:testDebugUnitTest :core:ui:testDebugUnitTest --rerun`
- [x] 15. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull requests 4e1 and 4e2: `milestone-4/4e1-collection-name-dialog`, `milestone-4/4e2-add-to-collection-sheet`

The sheet exists and nothing opens it yet.

- [x] 16. Three icons from the public repository `google/material-design-icons`, rounded Material Symbols in the Android vector format, as in part 2: `library_add` (AddToCollection), `add` (Add) and `more_vert` (More). Each file is read before it is added, and `android:tint` is removed. The sticker sheet shows them.
      Files: `core/designsystem/src/main/res/drawable/ic_add_to_collection.xml`, `ic_add.xml`, `ic_more.xml` (new), `core/designsystem/.../MotifIcons.kt` (change), `core/designsystem/test/.../StickerSheetScreenshotTest.kt` (change), 2 changed pictures, `MaterialSymbols-NOTICE.txt`, `docs/project-overview.md` (change)
      Check: record, look at the two pictures, verify.
- [x] 17. `CollectionNameDialog` (AC-18): an `AlertDialog` with the field "Name", a counter up to 30, an error line, Cancel and a confirming button that is off while the name is blank. Its title, its button and its first text come from the caller. Test T-17.
      Files: `feature/library/impl/.../CollectionNameDialog.kt` (new), `feature/library/impl/src/main/res/values/strings.xml` (change), `feature/library/impl/test/.../CollectionNameDialogTest.kt`, `CollectionNameDialogScreenshotTest.kt` (new), 2 new pictures
      Check: `./gradlew :feature:library:impl:testDebugUnitTest --rerun`, record, look, verify.
- [x] 18. The sheet (AC-16, AC-17, AC-32): `AddToCollectionViewModel` with the key as its assisted argument, its state, the content of the sheet and its entry. `:app` lists the entry. Tests T-18 and T-19.
      Files: `feature/library/impl/.../AddToCollectionEntry.kt`, `AddToCollectionSheet.kt`, `AddToCollectionUiState.kt`, `AddToCollectionViewModel.kt` (new), `strings.xml` (change), `app/.../MotifApp.kt` (change), `feature/library/impl/test/.../AddToCollectionViewModelTest.kt`, `AddToCollectionSheetTest.kt`, `AddToCollectionSheetScreenshotTest.kt` (new), 2 new pictures
      Check: `./gradlew :feature:library:impl:testDebugUnitTest :app:testDebugUnitTest --rerun`, record, look, verify.
- [x] 19. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull request 4f: `milestone-4/4f-cell-menu`

- [x] 20. The menu of a cell and the question before a save mark goes (AC-15, AC-16, AC-47, AC-32). A long press opens a `DropdownMenu` at the cell: "Save" or "Remove from saved", "Add to collection", and "Remove from this collection" when the grid got `onRemoveFromCollection`. A screen reader gets the same entries as actions of the cell. A tap still opens the design. `DesignGrid` shows `RemoveFromSavedDialog` before it calls `onSavedChange` with false for a design that is in a collection. Tests T-20 and T-21.
      Files: `core/ui/.../DesignGrid.kt`, `DesignGridCell.kt` (change), `DesignCellMenu.kt`, `RemoveFromSavedDialog.kt` (new), `core/ui/src/main/res/values/strings.xml` (change), `core/ui/test/.../DesignGridTest.kt` (change), `RemoveFromSavedDialogTest.kt` (new)
      Check: `./gradlew :core:ui:testDebugUnitTest --rerun`, then `./gradlew verifyRoborazziDebug`: the four pictures of the grid do not change.
- [x] 21. Feed and "Saved" open the sheet (AC-16). Their entries navigate to `AddToCollectionNavKey`. `:feature:feed:impl` gets `:feature:library:api`. Test T-22.
      Files: `feature/feed/impl/.../FeedEntry.kt`, `FeedScreen.kt` (change), `feature/feed/impl/build.gradle.kts` (change), `feature/library/impl/.../LibraryEntry.kt`, `LibraryScreen.kt` (change), `feature/feed/impl/test/.../FeedScreenTest.kt`, `feature/library/impl/test/.../LibraryScreenTest.kt`, the helpers that draw both screens in tests (change)
      Check: `./gradlew :feature:feed:impl:testDebugUnitTest :feature:library:impl:testDebugUnitTest --rerun`
- [x] 22. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull requests 4g1, 4g2 and 4g3: `milestone-4/4g1-collection-view-model`, `milestone-4/4g2-collection-screen`, `milestone-4/4g3-collection-sizes`

The screen of one collection. Nothing opens it yet.

- [x] 23. `FittingTitle` moves from Detail to `:core:designsystem`, so the title of a collection gets smaller when it does not fit, as the one of Detail.
      Files: `core/designsystem/.../FittingTitle.kt` (new), `feature/detail/impl/.../DetailTopBar.kt` (change)
      Check: `./gradlew :feature:detail:impl:testDebugUnitTest --rerun`, then `./gradlew verifyRoborazziDebug`: no picture of Detail changes.
- [x] 24. The collection screen (AC-20, AC-25, AC-32): `CollectionViewModel` with the key as its assisted argument, its state, the screen and its entry. A small top bar with `BackButton`, the name as a heading, and "More options" with Rename and Delete. `DesignGrid` with `onRemoveFromCollection`, the selected cell and `SelectFirstDesign` as "Saved". The empty state. The delete dialog. Rename uses `CollectionNameDialog`. The entry leaves the screen when the collection is gone. `:app` lists the entry. Tests T-23 and T-24, and the 4 pictures of T-25.
      Files: `feature/library/impl/.../CollectionEntry.kt`, `CollectionScreen.kt`, `CollectionUiState.kt`, `CollectionViewModel.kt`, `CollectionAction.kt` (new, only with more than about 5 actions), `strings.xml` (change), `app/.../MotifApp.kt` (change), `feature/library/impl/test/.../CollectionViewModelTest.kt`, `CollectionScreenTest.kt`, `CollectionScreenScreenshotTest.kt` (new), 4 new pictures
      Check: `./gradlew :feature:library:impl:testDebugUnitTest --rerun`, record, look, verify.
- [x] 25. The size pictures of a collection (AC-31): 360, 412 and 600 dp wide, as a pane of 400, 600 and 800 dp with a selected cell, 915 x 412 dp, and 200% font size, in light and dark mode. The other 16 pictures of T-25.
      Files: `feature/library/impl/test/.../CollectionSizesScreenshotTest.kt` (new), 16 new pictures
      Check: record, look at each, verify. A text or control that is cut: a small fix here, else stop.
- [x] 26. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull requests 4h1, 4h2 and 4h3: `milestone-4/4h1-collection-list-view-model`, `milestone-4/4h2-collections-view`, `milestone-4/4h3-collections-sizes`

Everything of Library can be reached.

- [x] 27. The view switch (AC-19). "Saved" and "Collections" as `ChoiceButtons`, the first row of the content of both views, also in the empty state and not while "Saved" loads. `LibraryEntry` calls `showAsFirstScreen`. Every picture of "Saved" is recorded again. Test T-27, first half.
      Files: `feature/library/impl/.../LibraryViewSwitch.kt` (new), `LibraryScreen.kt`, `LibraryEntry.kt` (change), `strings.xml` (change), `feature/library/impl/test/.../LibraryScreenTest.kt` and the helper that draws the screen (change), 18 changed pictures
      Check: `./gradlew :feature:library:impl:testDebugUnitTest --rerun`, record, look at each, verify.
- [x] 28. The "Collections" view (AC-19, AC-18, AC-32): `CollectionListViewModel`, its state, the screen and its entry. The large top bar of Library, the view switch, a card with a clover sticker, the name and "%d designs" for each collection, at most 600 dp wide in the middle. The floating button "New collection" in every state, which opens `CollectionNameDialog`. The empty state. A tap on a card navigates to `CollectionNavKey`. `:app` lists the entry. Tests T-26 and T-27, and the pictures of T-28.
      Files: `feature/library/impl/.../CollectionListEntry.kt`, `CollectionListScreen.kt`, `CollectionListUiState.kt`, `CollectionListViewModel.kt` (new), `strings.xml` (change), `app/.../MotifApp.kt` (change), `feature/library/impl/test/.../CollectionListViewModelTest.kt`, `CollectionListScreenTest.kt`, `CollectionListScreenScreenshotTest.kt`, `CollectionListSizesScreenshotTest.kt` (new), 20 new pictures
      Check: `./gradlew :feature:library:impl:testDebugUnitTest --rerun`, record, look at each, verify.
- [x] 29. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.
- [x] 30. One look on `emulator-5556`, by the planner (T-35). Debug build, a window of 1280 x 800 dp: "Collections" over the full width beside the rail, a collection as the left pane with its first design in Detail, the sheet over both panes, and Back from the collection. Then a phone window: the sheet and the name dialog with the keyboard open. Then the size and the density are reset.
      Files: `docs/features/milestone-4-library/evidence/part-4/panes-look/` (not in git)
      Check: the screenshots are in the folder. No pane is cut, the sheet lies over both panes, and the keyboard does not hide the name field or its buttons. A flaw goes into the report, and its fix is your decision.

### Pull request 4i: `milestone-4/4i-detail-collections`

- [x] 31. Detail (AC-15, AC-16, AC-17, AC-32). An `IconButton` "Add to collection" in the top bar, between Save and Expand. `AddToCollection` asks for the sheet of the design on the screen, after a save as a new design when values were changed. `DetailEntry` navigates when the state names a design, and answers `CollectionsOpened`. A tap on Save that would remove the mark of a design in a collection opens `RemoveFromSavedDialog` first. The state follows `collectionCount` of the repository. `:feature:detail:impl` gets `:core:ui` and `:feature:library:api`. Every picture of Detail with the top bar is recorded again. Tests T-29 to T-31.
      Files: `feature/detail/impl/.../DetailAction.kt`, `DetailUiState.kt`, `DetailViewModel.kt`, `DetailTopBar.kt`, `DetailScreen.kt`, `DetailEntry.kt` (change), `feature/detail/impl/src/main/res/values/strings.xml`, `feature/detail/impl/build.gradle.kts` (change), `feature/detail/impl/test/.../DetailViewModelTest.kt`, `DetailScreenTest.kt` (change), about 41 changed pictures
      Check: `./gradlew :feature:detail:impl:testDebugUnitTest :architecture-tests:test --rerun`, record, look at each, verify. A title or a button that is cut at 360 dp or at 200% font size: a small fix here, else stop.
- [x] 32. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`.

### Pull request 4i2: `milestone-4/4i2-sheet-back-and-messages`

It comes from the look of step 30 and your three answers to it (decisions 31 to 33).

- [x] 32a. The sheet has no half stop (decision 31). `ModalBottomSheet` gets a sheet state with `skipPartiallyExpanded = true`, so it opens as high as its content and one Back closes it. Test T-40, which fails before the change.
      Files: `app/.../SheetScenes.kt` (change), `app/src/test/.../PaneScenesTest.kt` (change)
      Check: `./gradlew :app:testDebugUnitTest --rerun`. Then one look on `emulator-5556`, by the planner (T-43).
- [x] 32b. A failed delete and a failed "Remove from this collection" say so (decision 33, AC-50). `CollectionMessage` with `COULD_NOT_DELETE` and `COULD_NOT_REMOVE`, `CollectionUiState.message`, `CollectionAction.DismissMessage`, and a snackbar in the `Scaffold` of the collection, in the way of Detail. Tests T-41 and T-42.
      Files: `feature/library/impl/.../CollectionUiState.kt`, `CollectionAction.kt`, `CollectionViewModel.kt`, `CollectionScreen.kt` (change), `feature/library/impl/src/main/res/values/strings.xml`, `CollectionViewModelTest.kt`, `CollectionScreenTest.kt`
      Check: `./gradlew :feature:library:impl:testDebugUnitTest --rerun`. No picture changes.
- [x] 32c. `./gradlew spotlessApply`, read what it changed, then `./gradlew check`, then `./gradlew verifyRoborazziDebug` in its own call.

### Pull request 4j: `milestone-4/4j-part-4-reports`

- [x] 33. The new flow `.maestro/collections.yaml` (T-32), for a device on which nothing is saved and no collection exists: make "Music app" in "Collections", put "Tidal Glass" into it by a long press in Feed, see that it is saved, find it in the collection, restart the app and find it again, delete the collection, see that the design is still in "Saved", and remove its save mark. It runs once on `emulator-5554` with the debug build.
      Files: `.maestro/collections.yaml` (new), `.claude/rules/conventions.md` (change: the command)
      Check: `maestro test --device emulator-5554 .maestro/collections.yaml`
- [x] 34. The docs say what was built: the progress line and the number of flows in `docs/motif.md`; the screens, the tests, the icons and the known gaps in `docs/project-overview.md`; in `.claude/rules/conventions.md` the sheet (`SheetScenes.kt`, a screen that is a sheet), `RemoveFromSavedDialog`, `FittingTitle` and the two views; the status in `parts.md`.
      Files: `docs/motif.md`, `docs/project-overview.md`, `.claude/rules/conventions.md`, `docs/features/milestone-4-library/parts.md` (change)
- [x] 35. Every automatic check again from scratch on the last commit with code, with the outputs saved in `evidence/part-4/end-of-part/` before the testers start: `./gradlew check --rerun-tasks` with its result files, `./gradlew verifyRoborazziDebug`, `./gradlew :app:assembleRelease --rerun-tasks`, and the tests of the Python scripts. Then the devices, once each:
      - `emulator-5554`, debug build over the old one: `smoke.yaml`, `save.yaml`, `slider.yaml`, `slider-ends.yaml`, `blur.yaml`, `engine-reuse.yaml` and `model-benchmark.yaml`. Before `appearance.yaml` runs there, the picks are set to the defaults by taps and put back after it, or the flow runs on `emulator-5556`.
      - `emulator-5556`, release build, after an uninstall of the debug build: `smoke.yaml`, `save.yaml`, `collections.yaml`, `choose-model.yaml`, `ai-models.yaml` and `appearance.yaml`. Then the wide window, and `panes.yaml` (T-36, T-37).
      - `emulator-5556`, release build: make a collection with one design, restart the emulator, and find both again (T-33). Then open the collection, press Home, end the process with `adb shell am kill`, open the app with the launcher's intent, and see the same collection (T-34). The collection stays on the emulator for the security test.
      Files: `docs/features/milestone-4-library/evidence/part-4/` (not in git)
- [x] 36. The security test of the part: `security-report-part-4.md` (T-38). It runs before the tester gives a verdict.
- [x] 37. The test of the part: `test-report-part-4.md`, with a result for each criterion of this part and each test case.

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-22 | unit | Given a stack of three keys, when `showAsFirstScreen` gets a key, then the stack is that one key, and the other destination keeps its stack. `goBackFrom` takes a key and all above it off the stack, and does nothing for the first key and for a key that is not there | `core/navigation/.../NavigatorTest.kt` |
| T-2 | AC-21, AC-23 | unit | Given the keys of "Collections" and of a collection, then the navigation shows in both layouts. Given the key of the sheet on top, then `screenBelowSheets` answers the key below it | `app/.../NavigationPlaceTest.kt` |
| T-3 | AC-22, AC-24 | UI | Given 1280 x 800 dp and Library with "Collections", a collection and a Detail on its stack, then the collection is 600 dp wide beside Detail. When Back is pressed, then "Collections" shows over the full width beside the rail, with no "Pick a design", and Library is still selected. When Back is pressed again, then Feed shows | `app/.../PaneScenesTest.kt` |
| T-4 | AC-24, AC-26 | UI | Given 840 x 900 dp and a collection with no Detail, then it is 400 dp wide beside the right pane. Given 412 x 915 dp with "Collections", a collection and a Detail, then only Detail shows, and Back shows the collection | `app/.../PaneScenesTest.kt` |
| T-5 | AC-16, AC-21 | UI | Given the sheet on top of Feed in 412 x 915 dp, and on top of Feed with its Detail in 1280 x 800 dp, then the sheet and what is below it show, and the bar or the rail is still there. When Back is pressed, then only the sheet is gone. Given the same sheet key in Feed and in Library, then nothing crashes | `app/.../PaneScenesTest.kt` |
| T-6 | AC-25 | UI | Given two panes and a list with no Detail, then "Pick a design" is not there before 500 ms and is there after. Given a Detail that opens before 500 ms, then it never shows | `app/.../PaneScenesTest.kt` |
| T-7 | AC-42 | architecture | Given a nav key with a `String` property, then the rule fails. A planted key shows that the rule finds a break, and the keys of today pass | `architecture-tests/.../NavigationRulesTest.kt` |
| T-8 | AC-19, AC-20, AC-16 | unit | Given three collections and four pairs, then the collections come the newest first with 0, 1 and 3 designs, the designs of a collection come the last added first, a design answers the ids of its collections, and every design answers its number of collections | `core/database/.../CollectionDaoTest.kt` |
| T-9 | AC-18, AC-20 | unit | Given "Music app", then an insert of "music APP" is refused by the table. A rename changes the name only. A delete of a collection removes its pairs and leaves its designs with their save mark | `core/database/.../CollectionDaoTest.kt` |
| T-10 | AC-15, AC-17 | unit | Given a design with no save mark, when it is added to a collection, then the pair and the mark are there. Given a saved design, then its mark keeps its time. A second add changes nothing. When the save mark is removed, then the design is in no collection | `core/database/.../CollectionDaoTest.kt` |
| T-11 | AC-9 | unit | Given the new DAO, then the schema file of version 1 is the one of the repository | `core/database/.../SchemaFileTest.kt` |
| T-12 | AC-18 | unit | Given " Music app ", then the name is "Music app". Given "", spaces only, 31 characters, and "music APP" beside "Music app", then the problem is `EMPTY`, `EMPTY`, `TOO_LONG` and `TAKEN`. Given 30 characters, then the name is good | `domain/design/.../CollectionNameTest.kt` |
| T-13 | AC-18 | unit | Given a good name, then `CreateCollection` stores the trimmed name. Given a refused name, then the repository is not called. `RenameCollection` takes the own name in other letters and refuses the name of another collection | `domain/design/.../usecase/CreateCollectionTest.kt`, `RenameCollectionTest.kt` |
| T-14 | AC-15 | unit | Given a negative `collectionCount`, then `Design` refuses it | `domain/design/.../DesignTest.kt` |
| T-15 | AC-16, AC-17, AC-19, AC-20 | unit | Given rows of the DAO, then the repository answers collections and designs in the order of the DAO. Each write answers `Written`. Given a DAO that throws `SQLException`, then each write answers `Failed` and nothing changes | `data/design/.../RoomCollectionRepositoryTest.kt` |
| T-16 | AC-15 | unit | Given a design in two collections, then Feed, "Saved" and the one design answer `collectionCount` 2, and 1 after it leaves one. When `unsave` is called, then the design is in no collection and not saved. Given a write that fails, then `Failed` and nothing changes | `data/design/.../RoomDesignRepositoryTest.kt` |
| T-17 | AC-18, AC-32 | UI | Given the dialog, then the confirming button is off while the name is blank, the counter shows the length up to 30, a 31st character is not taken, and each problem has its text in the error line. A tap on the button gives the typed text. One picture with an error in light and one in dark mode | `feature/library/impl/.../CollectionNameDialogTest.kt`, `CollectionNameDialogScreenshotTest.kt` |
| T-18 | AC-16, AC-17, AC-18 | unit | Given three collections and a design in two of them, then the state lists all three, the newest first, with two marks. A toggle puts the design in or takes it out, and the other marks stay. Given a refused name, then the dialog stays with the problem. Given a good name, then the dialog closes and the collection is in the list without a mark. Given a write that fails, then the mark stays | `feature/library/impl/.../AddToCollectionViewModelTest.kt` |
| T-19 | AC-16, AC-32 | UI | Given the sheet, then its title is a heading, the first row is "New collection", and each collection is one row that reads its name, its number of designs, the role of a checkbox and its state. A tap anywhere on a row calls the toggle. Each row has 48 dp. With no collection the text "No collections yet" shows. One picture in light and one in dark mode | `feature/library/impl/.../AddToCollectionSheetTest.kt`, `AddToCollectionSheetScreenshotTest.kt` |
| T-20 | AC-47, AC-16, AC-32 | UI | Given a cell that is not saved, when it is long-pressed, then the menu has "Save" and "Add to collection". Given a saved cell, then "Remove from saved". Given a grid with `onRemoveFromCollection`, then also "Remove from this collection". Each entry calls its callback with the id and closes the menu. A tap still opens the design. A screen reader gets the same entries as actions of the cell | `core/ui/.../DesignGridTest.kt` |
| T-21 | AC-15 | UI | Given a saved cell in 2 collections, when its save button or "Remove from saved" is tapped, then the dialog says "It also leaves its 2 collections." and `onSavedChange` is not called. Given "Remove", then it is called with false. Given "Cancel", then it is not. Given a saved cell in no collection, then no dialog shows. With 1 collection the text says "its collection" | `core/ui/.../DesignGridTest.kt`, `RemoveFromSavedDialogTest.kt` |
| T-22 | AC-16 | UI | Given Feed and "Saved", when "Add to collection" of a cell is picked, then the screen calls `onAddToCollection` with the id of that design | `feature/feed/impl/.../FeedScreenTest.kt`, `feature/library/impl/.../LibraryScreenTest.kt` |
| T-23 | AC-20, AC-50 | unit | Given a collection with three designs, then the state has its name and the cells, the last added first. A rename with a good name changes the name, and a refused one keeps the dialog with the problem. "Remove from this collection" takes the cell away, and the design stays saved. A delete marks the collection as gone. An id that is not stored marks it as gone too | `feature/library/impl/.../CollectionViewModelTest.kt` |
| T-24 | AC-20, AC-25, AC-32 | UI | Given a collection, then its name is a heading, and Back and "More options" have 48 dp. "More options" offers Rename and Delete. Delete opens a dialog with the name, and only "Delete" calls the delete. The menu of a cell has "Remove from this collection". The selected cell is read as selected. An empty collection shows its empty state | `feature/library/impl/.../CollectionScreenTest.kt` |
| T-25 | AC-20, AC-31 | UI | Given a collection with designs and an empty one, in light and dark mode, then 4 pictures match their baselines. Given a collection at 360, 412 and 600 dp, as a pane of 400, 600 and 800 dp, at 915 x 412 dp and at 200% font size, in light and dark mode, then 16 pictures match, and no text or control is cut | `feature/library/impl/.../CollectionScreenScreenshotTest.kt`, `CollectionSizesScreenshotTest.kt` |
| T-26 | AC-19, AC-18 | unit | Given three collections, then the state lists them the newest first with their numbers of designs. Given none, then the list is empty and nothing loads. A good name makes a collection and closes the dialog. A refused name keeps the dialog with the problem | `feature/library/impl/.../CollectionListViewModelTest.kt` |
| T-27 | AC-19, AC-32 | UI | Given "Saved" with designs, with none, and while it loads, then the view switch shows in the first two, "Saved" is read as selected, and a tap on "Collections" asks for that view. Given "Collections", then "Collections" is read as selected, each card reads its name and "1 design" or "%d designs" and calls its tap, the floating button is there with and without collections and has 48 dp, and with none the empty state shows | `feature/library/impl/.../LibraryScreenTest.kt`, `CollectionListScreenTest.kt` |
| T-28 | AC-19, AC-31 | UI | Given "Saved" with the view switch, then its 18 pictures are recorded again and match. Given "Collections" with collections and with none, in light and dark mode, then 4 pictures match. Given "Collections" at 360, 412, 600, 840, 1280 and 1600 dp, at 915 x 412 dp and at 200% font size, in light and dark mode, then 16 pictures match, and no text or control is cut | `feature/library/impl/.../LibraryScreenScreenshotTest.kt`, `LibrarySizesScreenshotTest.kt`, `CollectionListScreenScreenshotTest.kt`, `CollectionListSizesScreenshotTest.kt` |
| T-29 | AC-16, AC-17, AC-15 | unit | Given a design with no changes, when `AddToCollection` comes, then the state names that design for the sheet, and `CollectionsOpened` clears it. Given changed values, then a copy is saved first, the message is "Saved as a new design", and the state names the copy. Given a copy that can't be written, then the message is "Couldn't save" and no design is named. Given the repository answers 2 collections for the design, then the state has 2 | `feature/detail/impl/.../DetailViewModelTest.kt` |
| T-30 | AC-15, AC-16, AC-32 | UI | Given Detail with a design, then "Add to collection" has its name and 48 dp, and a tap sends `AddToCollection`. Given no design, then the button is not there. Given a saved design in 1 collection, when Save is tapped, then the dialog shows and `ToggleSave` is sent only after "Remove" | `feature/detail/impl/.../DetailScreenTest.kt` |
| T-31 | AC-31 | UI | Given Detail with the new button, then every picture with the top bar is recorded again and matches, and no title or button is cut at 360 dp wide, as a pane of 344 dp and at 200% font size | `feature/detail/impl/.../DetailScreenScreenshotTest.kt`, `DetailSizesScreenshotTest.kt` |
| T-32 | AC-4, AC-16, AC-17, AC-19, AC-20 | e2e | Given the debug build on `emulator-5554` with nothing saved, then `collections.yaml` passes: a collection is made, a design that is not saved goes into it by a long press and is saved, the collection shows it, both are there after a restart of the app, and after a delete of the collection the design is still saved | `.maestro/collections.yaml` |
| T-33 | AC-4 | device | Given the release build on `emulator-5556` with a collection that holds one design, when the emulator is restarted, then the collection and its design are there | Evidence of step 35 |
| T-34 | AC-30 | device | Given the release build with an open collection, when Android ends the process in the background and the app is opened again with the same intent, then the same collection shows | Evidence of step 35 |
| T-35 | AC-24, AC-16 | device | Given the debug build in a window of 1280 x 800 dp, then "Collections" fills the width beside the rail, a collection is the left pane with its first design in Detail, the sheet lies over both panes, and Back shows "Collections". Given a phone window, then the keyboard hides neither the name field nor its buttons | Evidence of step 30 |
| T-36 | AC-8, early | e2e | Given the release build on `emulator-5556`, then `smoke.yaml`, `save.yaml` and `collections.yaml` pass in the phone window and `panes.yaml` in the wide window | Evidence of step 35 |
| T-37 | AC-43, early | e2e | Given the last commit with code, then the eleven existing flows pass | Evidence of step 35 |
| T-38 | Security | security | Given a collection with a made-up name on a device, then the report says: the name is in no file of the data folder as plain text, in no log line and in no nav key; every text reaches SQL as a bound parameter; the saved state holds ids, and the typed text only while the name dialog is open; `MainActivity` still empties the extras of its intent; and the part adds no permission, no component and no library | Security report |
| T-39 | The project | all | Given the last commit with code, then `./gradlew check --rerun-tasks`, the picture comparison, the release build and the Python tests pass | Evidence of step 35 |
| T-40 | Decision 31, AC-16 | UI | Given a sheet whose content is taller than half of the window, when the user pulls it up and presses Back once, then the sheet is gone and the screen below shows. It fails before the change | `app/src/test/.../PaneScenesTest.kt` |
| T-41 | Decision 33, AC-50 | unit | Given a delete that can't be written, then the message is `COULD_NOT_DELETE`, the collection is still there, and `DismissMessage` clears the message. Given "Remove from this collection" that can't be written, then the message is `COULD_NOT_REMOVE` and the design is still in the collection | `feature/library/impl/.../CollectionViewModelTest.kt` |
| T-42 | Decision 33 | UI | Given a state with each message, then the snackbar shows "Couldn't delete" or "Couldn't remove" | `feature/library/impl/.../CollectionScreenTest.kt` |
| T-43 | Decision 31 | device | Given the debug build on `emulator-5556`, when a collection is made in the sheet and Back is pressed once, then the sheet is gone | Evidence of step 32a |

The glue in the entry builders has no unit test, because an entry builder needs Hilt. T-32 and T-35 show it on the emulator.

AC-31 and AC-32 are completed in part 5. This part adds the pictures of a collection and of "Collections", and the tests of its new controls.

No measurement of speed: nothing new draws during a drag or a scroll. A cell gets a long press, and its drawing does not change.

## Points of earlier reports

| Point | Where | What this plan does |
|---|---|---|
| Bind the typed name in SQL, also in the check without regard to case | `security-report-part-2.md` and `security-report-part-3.md`, "For later parts" | Every query of `CollectionDao` uses Room's bound parameters (step 8). The check without regard to case is Kotlin code, and the unique index is the second guard. T-38 reads the generated code |
| Keep the name out of nav keys and logs | The same | The keys hold ids (step 2), and T-7 is a rule for it. No log line is added. T-38 searches |
| The key of a collection screen is in the name of the screen, and that name is in the saved state | `security-report-part-3.md`, "For later parts" | `CollectionNavKey` holds `CollectionId` only. "What is kept" lists what the saved state gets. T-38 checks it |
| Repeat the search of the data folder with a made-up collection name | `security-report-part-2.md`, "For later parts" | T-38, on the collection that step 35 leaves on `emulator-5556` |
| No later part may store a typed prompt or a picture before the delete of Milestone 5 exists | `security-report-part-2.md`, note 2 | A collection name is neither. A delete of a collection removes its row for good |
| The two collection tables were never seen with rows | `test-report-part-1.md`, "Not verified" | T-8 to T-10 in the in-memory database, T-32 to T-34 on the emulators |
| The long press of AC-47 | `test-report-part-2.md`, AC-47, and decision 16 | Step 20, T-20 |
| AC-4 and AC-30 hold by half | `test-report-part-2.md` | T-32, T-33 and T-34 complete them |
| "Pick a design" shows for a moment at a cold start | `test-report-part-3.md`, question 2 | Your answer of today: it shows after 500 ms. Step 5, T-6 |
| Library with saved designs in two panes was not seen on a device | `test-report-part-3.md`, "Not verified" | T-35 sees a collection with designs in two panes. "Saved" itself is not looked at again |
| Decision 20 has no test | `test-report-part-3.md`, "Not verified" | Not in this part. No criterion of part 4 asks for it, and it stays under "Not verified" |
| Feed comes back one row higher after a turn; no fade in the right pane; the focus stays in the grid | `test-report-part-3.md`, questions 1, 3 and 4 | Not in this part. They are still your decisions, and questions 1 and 4 point to part 5 |
| The icons are picked by name | `design.md`, "Open points" | Step 16 adds `library_add`, `add` and `more_vert`. The sticker sheet shows them |

## Decisions to check

1. **A changed design is saved as a new design before the sheet opens** (your answer of today). The copy exists also when the user then ticks nothing.
2. **"Saved" and "Collections" replace each other and start fresh** (your answer of today). Back on either shows Feed.
3. **"Pick a design" waits 500 ms** (your answer of today), for every list, also at a cold start.
4. **Back from a collection with two panes shows "Collections",** and leaves the collection and its Detail together. The Back button of the collection does the same. It follows decision 22, one level deeper.
5. **The sheet is a screen with its own nav key,** shown by a scene strategy of the app in a `ModalBottomSheet`. So an open sheet lives through a turn and a process end, and four screens share one ViewModel. If the first pull request can't prove it, the work stops for your decision.
6. **A new collection made in the sheet is not ticked by itself.** The flow of `requirements.md` says that the user makes it and ticks it. The other way saves one tap.
7. **"Remove from saved?" is asked by the UI,** and the data layer takes a design out of its collections at every removed save mark. So no code path can leave an unsaved design in a collection.
8. **`Design` gets `collectionCount`.** Feed, "Saved", a collection and Detail read it with the design. The other way is one more question to the database at each tap.
9. **Names are compared in Kotlin without regard to case,** so "ÉTÉ" and "été" are the same name. The table alone would only know A to Z.
10. **A collection that can't be written:** the name dialog shows "Couldn't save." in its error line, and a row of the sheet keeps its mark. `design.md` has no text for it yet.
11. **The delete dialog says "Its designs stay saved."** without a number, as the text table of `design.md`. Its dialog table shows "Its 4 designs stay saved.".
12. **A design that leaves its last collection stays saved.** Only the other direction is tied (AC-15, AC-17).
13. **"Collections" is drawn at all eight sizes of AC-31,** although it is never a pane. Detail has about 41 pictures with the top bar, and all are recorded again for one new button.
14. **The use cases are the first of the project.** Only the two with a rule are classes. Every other call goes to the repository, as `conventions.md` allows.
15. **Between 4f and 4h a collection can be made and filled but not looked at.** The stack is merged from the bottom up.
16. **Ten pull requests.** `parts.md` had four as a first cut.
17. **The security test runs before the test,** as in parts 1 to 3.

## Needs approval

- **No new library and no change of the database schema.**
- **A download:** three icon files of about 1 KB each from `google/material-design-icons`, Apache 2.0, as in part 2.
- **A changed contract:** three nav keys in `:feature:library:api`, with a new ABI dump.
- **Changed documents:** the decisions of this plan in `requirements.md`, the rules of the two views, the sheet and Detail in `design.md`, the list of pull requests in `parts.md`.
- **Baselines:** about 44 new pictures (2 of the name dialog, 2 of the sheet, 20 of a collection, 20 of "Collections") and about 61 changed ones (18 of "Saved", about 41 of Detail, 2 of the sticker sheet).
- **The emulators:** the session starts both. On `emulator-5556`: an uninstall when the build changes between debug and release, one restart of the emulator, and `wm size` and `wm density` for the wide window, reset after each run. On `emulator-5554`: only an install of the debug build over the old one.
- **Git:** one worktree, `.claude/worktrees/m4-part-4`, ten branches and their commits, without attribution lines. Each pull request is pushed and opened when its checks pass, on the branch below it.

## Risks

| Risk | What we do |
|---|---|
| The sheet scene does not work over two panes, hides the rail, or Back closes more than the sheet | T-5 in the first pull request. If it can't pass: stop and report |
| `ModalBottomSheet` can't be drawn or found in a Robolectric test | T-5 then checks the content and the back stack, and T-35 shows the sheet on the emulator. The report says so |
| Back from a collection with two panes shows Feed, not "Collections" | T-3 in the first pull request. The sources of 1.3.0 say that Back leaves the panes and stops at the first entry that is not a pane |
| A transaction function of a DAO interface is not run as one transaction by Room 3 | T-10. Fallback: a small class in `:core:database` that runs both statements in one transaction, after a look at the Room 3 pages. Room stays inside that module |
| A dialog or a menu is not in a Roborazzi picture, because it is a window of its own | The name dialog is captured by its own node. If that fails, T-17 is a UI test only, and the report says so |
| The top bar of Detail has no room for a third button at 360 dp wide or at 200% font size | The pictures of T-31. The title already gets smaller. A small fix in step 31, else stop |
| A long press takes the tap of a cell, or the ripple leaves the card | T-20 keeps the tap. The look of step 30 shows the press |
| `save.yaml` or `panes.yaml` breaks on the new word "Saved" in the view switch, or on the wait of "Pick a design" | Each flow runs at the end of the part. A flow that must change runs once in the pull request that changes it |
| R8 breaks the new keys or the new DAO | T-34 and T-36 run on the release build |
| The process-end check starts a second activity | The launcher's intent for both starts, as in part 2 |
| A flow that stops leaves a collection or a save mark on `emulator-5554` | The flow names what to remove by hand. Never a clear there |
| What can't run here today | Nothing. Both emulators can be started, and the vivo is not needed |

## Changes to the plan

**Step 2:** `feature/library/api/build.gradle.kts` changes too. The keys hold ids of `:core:model`, so the module depends on it, as `:feature:detail:api` does.

**Step 4:** The sources say what the plan expected: `NavDisplay` asks the strategies in their order, calculates the scene below an overlay again, and leaves the panes at the first entry that is not a pane. Three things the plan did not know:

- **Step 4:** An overlay scene must have its own `equals`, or its screen stays at "started" after the scenes are calculated again. `SheetScene` compares its entry and the entries below it.
- **Step 4:** The Back handler of `NavDisplay` itself does not know the sheet: it would leave the sheet and the scene below it together. It never gets the Back of a user, because the sheet is a window of its own and handles Back there. T-5 presses Back in that window.
- **Step 4:** A sheet that is taller than half of the window opens at half height. When the user pulled it up, the first Back makes it half as high and the second one closes it. This is the default of Material and has no test.

**Step 4:** In T-3 and T-4 "Collections" is the first key of the stack of Library, through `showAsFirstScreen`, as in the app. `ModalBottomSheet` can be found in a Robolectric test, so T-5 checks the sheet itself.

**Step 6:** The rule reads the text of the files, as the other rules of `NavigationRulesTest`. It also finds a `String?` and a list of texts. It does not find a text inside another class that a key holds.

**Step 8:** Room 3 runs a `@Transaction` function of a DAO interface as one transaction, so the fallback of the risk table is not needed. A test shows it: a design that can't be added to a collection gets no save mark. Without `@Transaction` this test fails.

**Step 8:** The four statements inside the two transactions are public functions of `CollectionDao`, because an interface can't hide a query. The repository calls only `addAndSaveDesign` and `unsaveAndLeaveCollections`.

**Step 8:** `designRow` moved from `DesignDaoTest.kt` to `DesignRow.kt` in the same test folder, because both DAO tests use it.

**Step 10:** The name rule is `checkCollectionName`. It answers a small sealed type of its own, `CollectionNameCheck`: `Good` with the trimmed name, or `Refused` with the problem. It lies in `CollectionName.kt`.

**Step 10:** `DesignCollection` refuses a blank name and a negative number of designs, as `Recipe` refuses a blank title. It does not check the length, so a stored name never stops the app for that.

**Step 11:** `domain/design/build.gradle.kts` gets `javax.inject` for the use cases, and `kotlinx-coroutines-test` for their tests. It had `:core:testing` already.

**Step 13:** `writeOr` in `DatabaseWrites.kt` turns a refused write into the failed result of either repository. It takes the place of the private function of `RoomDesignRepository`.

**Step 13:** `FakeCollectionDao` works on a `FakeDesignDao` and has no switch of its own for failing writes. One database holds both tables, so `failsWrites` of `FakeDesignDao` stops the writes of both.

**Step 14:** The number of collections is added in `CollectionRows.kt`, by one function for every list of designs, and `DesignRows.kt` does not change. The designs and the numbers are two flows of the database. After one write that changes both, a list can show for a moment the new save mark with the old number.

**Step 14:** `DesignCell.collectionCount` has no default, as in "Data and API". So four test files that build a cell change too, two of them in `:feature:feed:impl`.

**Step 17:** The dialog gets the last `CollectionWriteResult` of its caller and picks the text of the error line itself. "Too long" has no text in the design, because the field takes no 31st character. If it ever comes back, the line says "Couldn't save."

**Step 17:** The field is 272 dp wide. Material's own least width is 280 dp, which makes the dialog wider than the 320 dp that Android tries first. In a Robolectric test the dialog then changed between 320 and 328 dp without an end. It is not known whether a device does the same. `AddToCollectionSheetTest` opens the dialog over the sheet and failed before this change.

**Step 18:** `addToCollectionEntry()` takes no `Navigator`, because the sheet opens no other screen and `:app` closes it.

**Step 18:** The row shows only the number, as in the design. A screen reader reads "4 designs".

**Pull request 4e:** It went out as two pull requests, because it had about 870 changed lines of code against the limit of about 600. `milestone-4/4e1-collection-name-dialog` holds steps 16 and 17. `milestone-4/4e2-add-to-collection-sheet` holds step 18 and sits on it. Step 19 ran on each of them. So part 4 had eleven pull requests at that point.

**Step 20:** The card of a cell no longer takes the tap itself. A column inside it takes the tap and the long press, so the shape of the card cuts the ripple. The very small shadow that Material gives a clickable card under a mouse pointer is gone.

**Step 20:** The open question "Remove from saved?" also comes back after a process end, not only after a turn of the device. `rememberSaveable` keeps both. It is still only a question, so nothing changes without a tap on "Remove".

**Step 21:** The diagram in `docs/project-overview.md` gets the new dependency of `:feature:feed:impl` on `:feature:library:api`.

**Step 24:** The top bar has a file of its own, `CollectionTopBar.kt`. The ghost sticker with its two lines moved from `LibraryScreen.kt` to `EmptyState.kt`, because "Saved" and a collection both show it.

**Step 24:** `CollectionNameDialog` keeps only a typed text in the saved state. Before the first letter it shows the name that its caller gives, so the name of a stored collection is not written there by opening the dialog.

**Step 24:** A delete or a "Remove from this collection" that fails changes nothing and says nothing, as a failed save mark of a cell. The delete dialog is closed by then.

**Step 25:** At 200% font size a name of 30 letters lost its second line. The bar of a collection is now as high as two lines of its title, and never lower than 64 dp. `FittingTitle` takes that height, and its line height follows the size of its letters. So a title of Detail that has to shrink has its lines closer together. No picture of Detail changes. Its bar keeps 64 dp, so a very long title can still lose a line there at 200%.

**Pull request 4g:** It went out as three pull requests, because step 24 alone had about 810 changed lines of code. `milestone-4/4g1-collection-view-model` holds step 23 and the ViewModel of step 24 with its test. `milestone-4/4g2-collection-screen` holds the rest of step 24. `milestone-4/4g3-collection-sizes` holds step 25. Step 26 ran on each of them. So part 4 had thirteen pull requests at that point.

**Step 27:** "Saved" has 20 pictures, not 18: 4 of `LibraryScreenScreenshotTest` and 16 of `LibrarySizesScreenshotTest`. All 20 are recorded again.

**Step 27:** The switch comes one commit before the screen it leads to. In that commit a tap on "Collections" does nothing, so the app can't open a screen that has no entry yet. The commit of the screen connects it, together with `collectionListEntry`.

**Step 27:** The switch is at most 600 dp wide and in the middle, as the cards of "Collections", so it stays in its place when the view changes. A tap on the view that shows already does nothing.

**Step 27:** `EmptyState` scrolls when its window is too low for it, because the switch takes some of the height. One test more than T-27 asks for checks that. No picture of an empty collection changes.

**Step 28:** The top bar and the clouds of "Saved" moved to `LibraryScaffold.kt`, because both views show them.

**Step 28:** The name of "New collection" is on its plus icon for the screen reader. This button of Material hides its text from the screen reader.

**Step 28:** Two tests more than T-27 asks for: the last card can be scrolled above "New collection", and the dialog gives the typed name to "Create".

**Pull request 4h:** It went out as three pull requests, because it had about 860 changed lines of code. `milestone-4/4h1-collection-list-view-model` holds the ViewModel of step 28 with its test. `milestone-4/4h2-collections-view` holds step 27 and the screen of step 28, so no pull request shows a view switch that does nothing. `milestone-4/4h3-collections-sizes` holds the size pictures of step 28. Step 29 ran on each of them. So part 4 has fifteen pull requests.

**Step 30:** The look ran on `emulator-5556` with the debug build of 4h3, in a window of 1280 x 800 dp and then in the phone window. Each point has a screenshot in the evidence folder. "Collections" fills the width beside the rail. A collection is the left pane, and its first design is open in Detail. The sheet lies over both panes, from Feed and from a collection. Back from a collection shows "Collections", by the Back of the system and by the Back button. The menu of a long press opens below its card. The name dialog stands above the keyboard with its field and both buttons, in both windows, and the app keeps answering, so the endless layout of step 16 is not there on a device. "Remove from saved?" comes before a design in a collection loses its save mark. After a delete the collection leaves the screen, and its design is still in "Saved". The size and the density were reset.

**Step 30, a flaw:** After a collection is made in the sheet ("New collection", a name, "Create"), the first Back does nothing and the second one closes the sheet. It happened in both windows, each time. Without the name dialog one Back closes the sheet, and after the same dialog on "Collections" one Back works. The log of that first Back has no line of the keyboard and no change of a window, so the press reaches the sheet. While the keyboard is open the sheet is taller than half of the window, and Material answers Back on such a sheet with its half stop instead of closing it. This is the rule of the note of step 4, on a path that every user takes. `design.md` says that the sheet closes by Back. The fix is your decision.

**After step 30, your answers:** Three questions went to you, and each answer is a decision in `requirements.md`. The sheet loses its half stop, so one Back always closes it (decision 31). The sheet may lie over "Saved as a new design" (decision 32). A failed delete of a collection and a failed "Remove from this collection" show a snackbar (decision 33). Decisions 31 and 33 are the new pull request 4i2, between 4i and 4j, with steps 32a to 32c and the test cases T-40 to T-43. So part 4 has sixteen pull requests. The note of step 4 about the half stop holds only up to 4i.

**Step 31, on the emulator:** The debug build of 4i ran once on `emulator-5556`, in the phone window. The bar shows Save, "Add to collection" and Expand, and a tap opens the sheet of the design. With a changed value the copy is saved first, and the sheet is the one of the copy. After a turn of the device one sheet shows, and one Back closes it. Save on a design in a collection asks "Remove from saved?". One thing differs from what the plan expected: in one pane the sheet lies over the message "Saved as a new design", so the user sees the save mark turn on but not the message. Whether the message waits for the sheet is your decision.

**Step 31:** 39 pictures change, not about 41. The pictures without a design in the top bar stay as they were: "not found", the stage alone, and the low window with the keyboard.

**Step 31:** With three buttons "Sunday Market", the longest title of the sample designs, lost its second line at 360 dp wide and 200% font size. The smallest size of `FittingTitle` is now 11 sp instead of 14 sp, so both lines fit. At 200% that is about as large as a title at 100%. The bar keeps 64 dp. No picture changes by this.

**Step 31:** The number of collections is `design.collectionCount` of the state, which now follows the repository together with the save mark. `DetailUiState.collectionsToLeave` answers how many collections a tap on Save would take the design out of. It is 0 for changed values, so then no question comes.

**Step 31:** Save and "Add to collection" share one function that saves the design as a new one, and one check that no other write runs.

**Step 31:** Two tests more than T-30 asks for: a changed design in a collection is saved without the question, and the open question stays when the screen is made again.

**Step 32a:** `rememberModalBottomSheetState(skipPartiallyExpanded = true)` is deprecated in Material 1.5.0. `rememberBottomSheetState` with only `Hidden` and `Expanded` as its values makes the same state without the warning.

**Step 32b:** The enum and the snackbar have files of their own, `CollectionMessage.kt` and `CollectionMessageSnackbar.kt`, as in Detail.

**Step 32b:** The test "nothing changes when a write fails, and the name dialog stays" now covers only the new name. The delete and the removal, which it held to say nothing, have the two tests of T-41.

**Step 32a, on the emulator (T-43):** The debug build of 4i2 ran once on `emulator-5556`, in the phone window. A collection was made in the sheet, and one Back closed the sheet and showed Feed. The sheet with five collections opens as high as its content. The screenshots are in `evidence/part-4/sheet-back-look/`.

**Step 34:** `:feature:library:api` depends on `:core:model` since step 2, for the two ids in its keys. The module map did not show it and does now.

**Step 34:** Two known gaps of earlier parts changed with this part, so their lines in `docs/project-overview.md` changed too: "Pick a design" at a cold start, and the title of a cell that breaks inside a word, which a collection has as well.

**Step 34:** `docs/motif.md` says that there are twelve flows, and that the eleven of part 3 passed on the emulators. The run of `collections.yaml` belongs to steps 33 and 35.

**Step 33:** `collections.yaml` passed at its first run on `emulator-5554` with the debug build, as the builder wrote it. Library shows "Collections" again when the user comes back from Feed, so the flow needs no second tap on the switch there. The model file on that emulator has its size of before.

**Step 34, after the runs:** `docs/motif.md` and `docs/project-overview.md` have the numbers of step 35, and the list of feature modules in `docs/motif.md` names `library` under "Today". It stood under "Later" since part 2.

**Step 35:** Every automatic check ran from scratch on commit `33dbef9`, whose code is the code of 4i2: `./gradlew check --rerun-tasks` with 1316 tests in 18 modules and none failed, `./gradlew verifyRoborazziDebug`, `./gradlew :app:assembleRelease --rerun-tasks`, and the 36 tests of the Python scripts. Each ended with exit code 0, and the outputs with the result files are in `evidence/part-4/end-of-part/`. All twelve flows passed in 15 runs, each at its first try. With the debug build on `emulator-5554`: `collections.yaml`, `smoke.yaml`, `save.yaml`, `slider.yaml`, `slider-ends.yaml`, `blur.yaml`, `engine-reuse.yaml` and `model-benchmark.yaml`. With the release build on `emulator-5556`, after an uninstall of the debug build: `choose-model.yaml`, `ai-models.yaml`, `appearance.yaml`, `smoke.yaml`, `save.yaml`, `collections.yaml`, and `panes.yaml` in the window of 1280 x 800 dp. `appearance.yaml` ran on `emulator-5556` only. T-33: the collection "Quartz Heron 7391" with "Tidal Glass" was there after a restart of the emulator. T-34: with that collection open, Home, `am kill` (no process was left) and a start with the launcher's intent showed the same collection. The collection stays on `emulator-5556` for the security test. The logs are in `evidence/part-4/flows/` and `evidence/part-4/restart-and-process-end/`.

**Step 36:** `security-report-part-4.md` says ready: no problem that must or should be fixed, and five notes. T-38 passes. The files of the release build can't be read without root, so the search of the data folder ran on the debug build with the same collection. Note 1 is new: after a process end with the name dialog open, the typed text shows again in the next name dialog of that screen, as the table "What is kept" says. Note 2 is new: a name of only invisible characters is accepted. The security test made its own collection on the debug build, and the collection of step 35 went with the uninstall of the release build.

**Step 37:** `test-report-part-4.md` says ready: the eight criteria that this part completes pass, and so do the 43 test cases. The tester ran no Gradle command and took the checks of step 35 from their saved outputs, and added five minutes on `emulator-5556` with the release build. One small flaw is new and breaks no criterion: in the sheet a row can show the new number of designs with the old tick for a moment. That T-40 failed before the change is known only from the report of the builder, because its output was not saved. The questions of both reports are yours.
