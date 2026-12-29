# Milestone 6, part 3: the app learns and cleans up, plan

Status: Built on 29 December 2026

Issue #321. After it, saves and "Not for me" change what "Quick mix" makes, and designs that nobody saved go after 30 days.

## Criteria

AC-27, AC-30 to AC-33, and of AC-15 everything but the picks. The new menu entry and snackbar follow `design.md`.

## Approach

- **The database gets two new tables and changes no old one.** `tag_weights` holds what the app knows about each tag. `design_lessons` holds what each design has taught so far: +1, -0.25 or 0.
- **One use case, `RateDesign`, does every save, unsave, copy, "Not for me" and "Undo",** for all five ViewModels. It writes the design, then stores the lesson. A lesson replaces the one before, and the weights move by the difference, in one transaction. So a double tap counts once, and a save that was never counted takes nothing back.
- **The shape that lost:** each ViewModel saves as today and then reports to a taste repository, with a mark "counted" in `designs`. Five callers could forget the second call, and each change of the mark would make Feed read its pages again.
- **Old designs are left out by the queries of Feed at once,** and deleted after the first frame.

**Tried on a copy, on the computer:** Room writes the migration itself, as two `CREATE TABLE`. A saved design and its collection from a version 1 file were there afterwards. All 61 tests and all pictures of `:core:ui` still pass with the animation on the cells. Not tried: iOS, the real encryption on Android, and whether a hidden cell really fades (T-14 shows it).

## Signatures

```kotlin
// :core:database, version 2, autoMigrations = [AutoMigration(from = 1, to = 2)]
@Entity(tableName = "tag_weights", primaryKeys = ["kind", "tag"])
data class TagWeightEntity(val kind: String, val tag: String, val pickedAt: Long? = null, val learned: Double = 0.0)

@Entity(tableName = "design_lessons")   // designId references designs, ON DELETE CASCADE
data class DesignLessonEntity(@PrimaryKey val designId: Long, val amount: Double)

interface TasteDao {
    suspend fun tagWeights(): List<TagWeightEntity>
    @Transaction suspend fun learnFrom(lesson: DesignLessonEntity, tags: List<TagWeightEntity>)
}
interface DesignDao {                    // new or changed
    fun feedPages(componentType: String?, oldestCreatedAt: Long): PagingSource<Int, FeedRow>
    fun observeFirstOfFeed(componentType: String?, oldestCreatedAt: Long): Flow<Long?>
    suspend fun setHiddenAt(id: Long, hiddenAt: Long?)
    suspend fun deleteOld(oldestCreatedAt: Long)
}

// :domain:design
interface DesignRepository {             // new
    suspend fun design(id: DesignId): Design?
    suspend fun hide(id: DesignId): DesignWriteResult
    suspend fun show(id: DesignId): DesignWriteResult
    suspend fun deleteOldDesigns()
}

// :domain:taste
enum class Lesson(val amount: Double) { SAVED(1.0), NOT_FOR_ME(-0.25), NOTHING(0.0) }
fun tagWeight(isPicked: Boolean, learned: Double): Double
internal fun Recipe.tasteTags(presets: Presets, texts: ThemeTexts): Set<Tag>

interface TasteRepository {              // RoomTasteRepository in the new module :data:taste
    suspend fun weights(): Map<Tag, Double>?
    suspend fun learnFrom(design: DesignId, tags: Set<Tag>, lesson: Lesson)
}
sealed interface DesignRating {
    data class Save(val design: DesignId) : DesignRating
    data class Unsave(val design: DesignId) : DesignRating
    data class SaveCopy(val parent: DesignId, val recipe: Recipe) : DesignRating
    data class SaveInCollection(val design: DesignId, val collection: CollectionId) : DesignRating
    data class NotForMe(val design: DesignId) : DesignRating
    data class UndoNotForMe(val design: DesignId) : DesignRating
}
class RateDesign { suspend operator fun invoke(rating: DesignRating): DesignWriteResult }

// :feature:feed:impl
FeedIntent.NotForMe(id), FeedIntent.UndoNotForMe(id)
FeedEffect.OfferUndo(id, hasUndoFailed: Boolean), FeedEffect.ShowHideFailure
// :feature:detail:impl, :shared
DetailEffect.LeaveMissingDesign, MainIntent.FirstFrameShown
// :core:designsystem
fun CoroutineScope.showMessage(snackbarHostState: SnackbarHostState, text: String, actionLabel: String, onAction: () -> Unit)
```

## Behavior

**Learning**
- `RateDesign` is a `single` with a `Mutex`, and a started rating finishes when its screen closes (`NonCancellable`). So a quick save and unsave from two screens end at 0.
- A tag counts when its name is one of our themes, styles or tones. "calm" of an old sample counts nothing.
- A design that is saved already teaches nothing when it goes into a collection.
- "Not for me" on a saved design writes nothing and returns `Failed`. "Undo" keeps the lesson of a design that was saved in the meantime.
- When only the lesson can't be stored, the save stays and nobody is told.
- `AddQuickMix` reads the weights. When it can't, the mix fails like today.

**"Not for me"**
- Third entry of the menu, only in Feed and only without a save mark. It is also an action for screen readers.
- The snackbar uses `SnackbarDuration.Long`, which is 10 seconds. A second "Not for me" replaces it, and the first design stays hidden.
- `feedId` and `position` stay, so "Undo" brings the design back to its place.
- `Modifier.animateItem(fadeInSpec = null)`, with the specs of `design.md`, on the cells of `PagedDesignGrid` only.

**30 days**
- `RoomDesignRepository` sets the limit once for each start of the app, so Feed and the delete always agree.
- Kept: younger, saved, or the parent of a saved design. The parent is found with `EXISTS`, which looks only at the copies of that design. `NOT IN` would delete nothing, because `parentId` can be NULL (tried).
- The days count from `createdAt`. So a design from 40 days ago goes at the next start after its save mark is removed. Until then it stays in Feed, because Feed stops leaving old designs out once the delete has run.
- `MotifApp` sends `FirstFrameShown` after its first frame, and `MainViewModel` deletes once. It gets the repository as `Lazy`. An error is caught, and the next start tries again.

**A Detail without its design**
- It closes itself with `navigator.goBackFrom(key)`, which also closes a sheet above it. An unknown template still shows "This design no longer exists".
- `FeedScreen` selects the first design of two panes only when it has a cell. Otherwise a row that can't be read would open and close Detail forever.

## The damaged database

The lockout that #317 describes stays out of scope. This part doesn't depend on that fix:

- The migration reads no design, so a damaged page is not touched. An index on `designs` would read every row, one more reason to leave it out.
- The delete reads all designs, but its errors are caught.
- **Slightly worse in one case, found in the review:** Feed now also looks for saved copies of a design that is old and not saved. When such a copy is on a damaged page, Feed can't be read, where before only Library was hit.
- **One new moment:** the first start after the update has to write. On a full disk I expect the app to end until there is space again. Nothing is lost, because a migration is one transaction. The later fix should catch this too.

## Steps

Six stacked pull requests of about 400 lines. Each names #321, and nothing is merged by me. Check for each step: the tests of the changed modules. For each pull request also `spotlessApply`, `:architecture-tests:test` and `koverVerify`.

### 3a: version 2 of the database
- [x] 1. The two entities, `TasteDao`, `MotifDatabase` with version 2, `2.json`, the DAO in both `DatabaseModule` files (AC-30). `docs/motif.md`, section 9: the two tables. T-1 to T-3

### 3b: Quick mix follows what was learned
- [x] 2. `Lesson`, `tagWeight`, `tasteTags`, `TasteRepository` in `:domain:taste`, `FakeTasteRepository` in `:core:testing`. T-4, T-5
- [x] 3. `:data:taste` (new): `build.gradle.kts`, `di/TasteDataModule.kt`, `repository/RoomTasteRepository.kt`. `settings.gradle.kts`, `SharedModules.kt`, `docs/project-overview.md`. T-4
- [x] 4. `AddQuickMix` with the weights. T-8

### 3c: saves teach
- [x] 5. `DesignRepository.design`, `DesignRating`, `RateDesign` with the four saves. T-6
- [x] 6. The ViewModels of Feed, Detail, Saved, Collection and Add to collection use it. `TasteRulesTest` (new): no other production code saves. One line in `conventions.md`. T-7, T-9

### 3d: "Not for me"
- [x] 7. `setHiddenAt`, `hide`, `show`, and the two ratings. T-6, T-10
- [x] 8. The menu entry in `DesignCellMenu.kt`, `DesignGridCell.kt` and `PagedDesignGrid.kt`, and the fade. T-12, T-14
- [x] 9. `showMessage` with an action, and Feed: contract, ViewModel, screen, texts. T-11, T-13, T-15, T-16
- [x] 10. The scroll of Feed before and after, once, with `frame_times.py`

### 3e: old designs go
- [x] 11. The limit in the queries, `deleteOld`, `deleteOldDesigns`. T-17, T-18
- [x] 12. `FirstFrameShown` in `MotifApp.kt` and `MainViewModel`. T-19
- [x] 13. Detail closes itself: `DetailViewModel`, `DetailScreen`, `DetailEntry`, `FeedScreen`. T-20, T-21

### 3f: checked and done
- [x] 14. The ticks here and in `parts.md`. Says "Closes #321"

## Test cases

| ID | Covers | Given / when / then | Test file |
|---|---|---|---|
| T-1 | AC-30 | A version 1 file with a saved copy, its parent, an unsaved design and a collection / it is opened / every row is the same, the new tables are empty. On iOS with SQLCipher | `MigrationTest` (new, `commonTest`) |
| T-2 | AC-30 | `1.json` and `2.json` / compared / the three old tables are equal, the two new ones have their columns | `SchemaFileTest` |
| T-3 | AC-15 | A lesson of +1 twice, then 0 / +1 once, then back. 0 without a lesson before / nothing. A deleted design / its lesson goes, the weights stay | `TasteDaoTest` (new) |
| T-4 | AC-15 | Learned 0, 2 and -5, picked or not / the weights / 1, 3, 0.1 and 11, 13, 6. A failed read / `null` | `TagWeightTest`, `RoomTasteRepositoryTest` (new) |
| T-5 | AC-15 | Tags in any order, "calm" among them / sorted / theme, style and tone only | `TasteTagsTest` (new) |
| T-6 | AC-15, 27 | Each rating / done / its lesson. Saved in version 1, then unsaved / nothing. In a collection though saved / nothing. A failed write / nothing learned. Save and unsave at once / 0. Saved after "Not for me" / +1 | `RateDesignTest` (new) |
| T-7 | AC-15 | The save of each of the five screens / the intent / the weights moved | The five `XxxViewModelTest` |
| T-8 | AC-15 | One style with a high weight / a quick mix / most designs have it. Weights that can't be read / `Failed` | `AddQuickMixTest` |
| T-9 | AC-15 | A planted save outside `RateDesign` / the rule runs / found | `TasteRulesTest` (new) |
| T-10 | AC-27 | A hidden design / shown again / same `feedId` and `position` | `RoomDesignRepositoryTest` |
| T-11 | AC-27 | `NotForMe`, then `UndoNotForMe` / one `OfferUndo`, the cell gone and back. Failed writes / `ShowHideFailure`, and `OfferUndo` with `hasUndoFailed` | `FeedViewModelTest` |
| T-12 | AC-27 | An unsaved design in Feed / the menu / third entry and screen reader action. A saved one, and Library / no entry | `PagedDesignGridTest`, `DesignGridTest` |
| T-13 | AC-27 | `OfferUndo` / "Undo" / the intent. After 10 seconds / gone | `FeedScreenTest` |
| T-14 | AC-27 | A cell goes / during and after / it fades, the others close the gap. It comes back / same place | `PagedDesignGridTest` |
| T-15 | AC-27 | Two panes, the open design is hidden / Feed changes / no other design is opened | `FeedScreenTest` |
| T-16 | AC-27 | Feed with the snackbar, light and dark, both platforms | `FeedScreenScreenshotTest` |
| T-17 | AC-31, 32 | Old: unsaved, hidden, a sample, saved with and without a parent, the parent. Exactly 30 days old / `deleteOld` / only the first three go, collections stay | `DesignDaoTest` |
| T-18 | AC-31 | An old design is first / Feed opens before the delete / it is in no page and not the first design | `RoomDesignRepositoryTest` |
| T-19 | AC-31 | The start / before the first frame / nothing deleted. After it, and after a turn / deleted once | `MainViewModelTest`, `FirstFrameTest` (new) |
| T-20 | AC-33 | A Detail whose design is gone, or goes while it is open / shown / it closes, with a sheet above it too | `DetailViewModelTest`, `DetailScreenTest`, `MissingDesignTest` (new) |
| T-21 | AC-33 | A saved place at design 150, 20 designs left / Feed opens / it shows the last ones | `PagedDesignGridTest` |
| T-22 | AC-30, 31, 33 | By hand, once on each platform: today's build with a save and a collection, updated. Then the clock 31 days ahead with a Detail open | Emulator, simulator |

That a new install gets no samples (AC-32) is built and tested in part 2.

## Decisions

1. **Quick mix uses the learned weights now,** not only from part 4 on. Otherwise a save would change nothing that you can see.
2. **`pickedAt` in place of `picked`.** Part 4 needs the first theme and the last style after a restart, and would need version 3 without it.
3. **No index for the type.** With 200 and 3,000 designs SQLite chose the same plan and took the same time with and without it.
4. **A Detail in Library goes back to Library,** though AC-33 says Feed. In Feed it goes back to Feed.
5. **A failed "Undo" says "Couldn't bring this design back" and offers "Undo" again.** `design.md` has no text for it, and without the button the design would be lost.
6. **A turn of the phone ends the snackbar and its "Undo",** as with every message today. So does opening another design over Feed on a phone.
7. **A design that is hidden and then saved** in the open Detail is in Library, stays out of Feed and counts as saved.
8. **An open "Add to collection" over Feed stays when its design is deleted,** and a tick in it does nothing. It needs an app that was closed with that sheet open and comes back when the design is 30 days old.

## Needs approval

- **Version 2 of the database.** An older build can't open it afterwards. For AC-37 in part 6, measure the old build before the update.
- **Six branches,** `milestone-6/3a-...` to `milestone-6/3f-...`, pushed from the cloud.
- **Your Mac,** in a worktree of its own: the iOS tests and pictures, the `Motif_No_Model` emulator and a simulator. The vivo is not used.

No new library.

## Risks

- **What makes the migration safe:** it only creates two tables. T-2 fails when an old one changes.
- **Every cell of Feed gets a layer for the fade,** which could slow the scroll. When step 10 shows less than 90% within 32 ms and the value before was better, the fade goes and the cell disappears at once.
- **Cells may slide after a fold or a turn on iOS,** because `animateItem` also moves them. Looked at in T-22.
- **A phone clock set ahead** deletes unsaved designs early. Accepted, not tested.

## Checks

- [x] Review: three problems, none loses a saved design. One is fixed, two are Decisions 6 and 8 (2026-12-29, `13c9df8c`)
- [x] Testing: every criterion passes, with the gap of Decision 8 (2026-12-29, `13c9df8c`)
- [x] Security testing: ready (2026-12-29, `13c9df8c`)
