# Milestone 8, part 2: a new day and History, plan

Status: Approved by the developer on 30 December 2026

Issue #377. The first time Motif is opened on a new day, the designs that were seen leave Feed and move to a third view in Library, "History".

## Criteria

AC-11 to AC-13 of `plan.md`.

## Approach

- **The new day starts where the app is opened, in `MainViewModel`.** On a cold start it runs before the first screen shows, so nobody sees yesterday's Feed change. When Motif comes back from the background, it runs before a waiting page goes on.
- **Each start of Feed gets the next feed number,** in the column `feedId`. `FeedViewModel` follows this number and then shows "All" from the top. Changed tastes use the same way, so `FeedEffect.ShowTop` and the counter `freshStarts` go away.
- **A design is in History when it was seen and is no longer in Feed.** No table changes, and the database stays at version 2.
- **`Modifier.onVisibilityChanged` of Compose decides what was seen.** It has both limits of AC-11 built in, and its code is the same on both platforms.
- What lost: `FeedViewModel` starts the day when Feed shows. It can't tell a visit to Detail from opening the app, Feed would change before the user's eyes, and History would be empty until Feed was opened.

## Signatures

```kotlin
// :domain:taste
class StartNewDay(designRepository, planFeedPage, tasteSettingsRepository, oneAtATime, today: () -> LocalDate) {
    suspend operator fun invoke(): FeedWriteResult     // Written too when the day is not new
}
interface TasteSettingsRepository { /* as today, and */
    suspend fun feedDay(): LocalDate?                  // the day on which Feed last started
    suspend fun setFeedDay(day: LocalDate): TasteWriteResult
}

// :domain:design
interface DesignRepository { /* as today, and */
    fun observeFeedNumber(): Flow<Long?>               // null: no design is in Feed
    suspend fun unseenInFeed(): Int?                   // null: can't be read
    suspend fun startNewDay(recipes: List<Recipe>): FeedWriteResult
    suspend fun markSeen(ids: Set<DesignId>)
    fun history(): Flow<PagingData<Design>>
}

// :core:ui
fun PagedDesignGrid(..., onNotForMe: ((DesignId) -> Unit)?, header: (@Composable () -> Unit)? = null,
    onSeen: ((DesignId) -> Unit)? = null)
suspend fun PagingData<Design>.toCells(templateRepository): PagingData<DesignCell>   // moves here from FeedViewModel

// :feature:library
@Serializable data object HistoryNavKey : NavKey
enum class LibraryView(val key: NavKey, val label: StringResource) { SAVED, COLLECTIONS, HISTORY }
fun LibraryViewSwitch(selected: LibraryView, onSelect: (NavKey) -> Unit)
LibraryIntent.ShowView(key), LibraryEffect.ShowView(key)        // was ShowCollections. CollectionList and History have the same
HistoryUiState(cells: Flow<PagingData<DesignCell>>)

// :feature:feed:impl
FeedUiState(..., feedNumber: Long? = null)                      // part of the key of the grid
FeedIntent.Seen(id), FeedIntent.Left
```

`DesignDao.startNewDay` is one transaction: seen designs lose `feedId` and `position`, the rest gets the next feed number, those with source `DAILY` move before all others, and the mixed ones come at the end. `startFeedAgain` takes the next number too.

## Behavior

- **A new day** is any other date than `feedDay`, also an earlier one, so a wrong clock can't stop it for long. `StartFeedAgain` stores the day too, so the first day begins with onboarding.
- **Only opening counts:** the start of the app, and coming back after it was in the background. A turn does not. During onboarding and with an unreadable database nothing happens.
- **20 unseen designs** are the goal. Seen, hidden and expired ones don't count, and only the missing ones are mixed, for all types.
- **If it fails,** Feed stays as it was, without a message, and the next opening tries again. The day is stored after the designs.
- **A page of Load more that waits** goes on after the new day and adds its designs at the end.
- **Seen designs are collected in `FeedViewModel`** and written together when Feed leaves the screen: another screen, a sheet or the background. A failed write is quiet, and the design then stays in Feed.
- **The part of a cell behind the title bar and the chips** doesn't count as visible. The bounds for that are the grid without its `contentPadding`.
- **History's order** is by the visit to Feed, the last one first. Within a visit the design from further down comes first (`seenAt`, then `id`).
- **30 days** count from the day a design was made, as for the clean-up. A saved one leaves History then too, and stays in Saved.
- **Names and looks of designs in History still count as used,** so `newestOfFeed` reads Feed and History, newest first. Otherwise a new day could repeat yesterday's names.
- **After changed tastes** the seen designs of the old Feed are in History at once.

## The look of History

The same grid as Saved, without tags. A long press offers "Save" and "Add to collection", not "Not for me". In two panes the first design opens beside it, as in Saved.

| State | Text |
|---|---|
| Button | History |
| Empty | No history yet. / Designs you have seen in Feed come here the next day and stay until they are 30 days old. |
| Can't be read | Couldn't load your history. / "Try again" |

Drawn with the real components, the three buttons fit at 360 dp and with 200% font size.

## Steps

Check for each step: the tests of the changed modules. For each pull request also `spotlessApply`, `:architecture-tests:test`, `koverVerify`, and the iOS tests on the Mac.

### Pull request 1: `milestone-8/2a-start-a-day`, hidden
- [x] 1. `DesignDao.kt`, `DesignRepository.kt`, `RoomDesignRepository.kt`, `FakeDesignRepository.kt`, `FakeDesignDao.kt`. T-1 to T-3
- [x] 2. `libs.versions.toml`, `TasteSettingsRepository.kt`, `DataStoreTasteSettingsRepository.kt`, `FakeTasteSettingsRepository.kt`, three `build.gradle.kts`. T-4
- [x] 3. `usecase/StartNewDay.kt` (new), `StartFeedAgain.kt`, `TasteDomainModule.kt` and the tests that build them. T-5, T-6

### Pull request 2: `milestone-8/2b-history`, on top of the first. History is there, but still empty
- [x] 4. `PagedDesignGrid.kt`, `DesignCell.kt`, `FeedViewModel.kt`. Same behavior
- [x] 5. `HistoryNavKey.kt`, `history/HistoryContract.kt`, `HistoryViewModel.kt`, `HistoryScreen.kt`, `HistoryPreview.kt`, `navigation/HistoryEntry.kt` (all new), `LibraryFeatureModule.kt`, `LibraryViewSwitch.kt`, `EmptyState.kt`, `strings.xml`, contract, ViewModel, screen and entry of Saved and of Collections, the ABI dump. T-7, T-8
- [x] 6. `MotifApp.kt`, `NavigationPlace.kt`, `PaneScenes.kt`, `NavKeys.ios.kt`. T-9, T-10. `docs/project-overview.md`: the line of `:feature:library`

### Pull request 3: `milestone-8/2c-new-day`, on top of the second, "Closes #377"
- [x] 7. `DesignGridFrame.kt`, `PagedDesignGrid.kt`, `FeedContract.kt`, `FeedViewModel.kt`, `FeedScreen.kt`. T-11 to T-13
- [x] 8. `MainViewModel.kt`, `SharedModules.kt`. T-14
- [x] 9. T-15, T-16. `docs/motif.md` 4.2 says what is built, ticks here and in `parts.md`

## Test cases

| ID | Covers | Given / when / then | Test file |
|---|---|---|---|
| T-1 | AC-12, 13 | Seen, unseen, saved, hidden and `DAILY` designs in Feed / a new day with 2 new ones / the seen ones are out, `DAILY` first, then the others in their order, then the new ones, the next number. A write that fails / nothing changed. Everything seen / still the next number | `DesignDaoTest` |
| T-2 | AC-13 | Seen at two times, one saved, hidden, still in Feed, 29 and 31 days old / History read / the last seen first, without the hidden one, the one in Feed and the old one | `DesignDaoTest`, `RoomDesignRepositoryTest` |
| T-3 | AC-12 | Unseen, seen, hidden, expired / counted / only the unseen. Seen designs that left Feed / newest read / they are in it | `DesignDaoTest`, `RoomDesignRepositoryTest` |
| T-4 | AC-12 | A day / stored and read / the same. None, a damaged text, an unreadable file / null | `DataStoreTasteSettingsRepositoryTest` |
| T-5 | AC-12 | The same day / nothing. The next day, an earlier date and no day, with 0, 5 and 25 unseen / 20, 15 and 0 mixed, the day stored | `StartNewDayTest` |
| T-6 | AC-12 | Tastes, designs or the write fail / Feed as before, no day stored, the next call tries again. Changed tastes / the day is stored | `StartNewDayTest`, `StartFeedAgainTest` |
| T-7 | AC-13 | History / each intent / opens, saves, adds to a collection, shows another view | `HistoryViewModelTest` |
| T-8 | AC-13 | Loading, empty, error, designs / drawn / texts above, "Try again" reads again, no "Not for me". Each view / another button tapped / that view | `HistoryScreenTest`, `LibraryScreenTest`, `CollectionListScreenTest` |
| T-9 | AC-13 | History with bar and rail, in two panes, on both platforms' back stacks / shown / a list pane with its design beside it, the key is saved | `NavigationPlaceTest`, `PaneScenesTest`, `NavKeysTest`, `MotifGraphTest`, `IosGraphTest` |
| T-10 | AC-13 | Designs and empty, light and dark. 360 dp, a pane of 400 dp, landscape and font 2 / pictures on both platforms. Those of Saved and Collections change by the third button | `HistoryScreenScreenshotTest`, `HistorySizesScreenshotTest` |
| T-11 | AC-11 | Half visible for 1 second / seen. Shorter, less than half, half behind the bar, passing in a fast scroll / not seen. A pane of 400 dp / the same | `SeenDesignsTest` in `:core:ui` |
| T-12 | AC-11 | Designs seen / Feed is still shown / nothing written. Feed left / one write with all of them, none without a new one | `FeedViewModelTest` |
| T-13 | AC-12 | A type is chosen, Feed is scrolled / the feed number changes / "All", from the top, one read. The saved place of an older feed / restored / the top. Changed tastes / as before | `FeedViewModelTest`, `FeedScreenTest` |
| T-14 | AC-12 | Cold start on a new day / the day has started before the first screen is known. Left and back on the next day / it starts, then the page goes on. A turn after midnight, onboarding, an unreadable database / nothing | `MainViewModelTest` |
| T-15 | AC-11 to 13 | The whole app with fakes and a set date / Feed seen, left, opened the next day / Feed without the seen ones, which are in History. Back from Detail after midnight / no change | `NewDayTest` in `:shared` |
| T-16 | AC-11 to 13 | The Android emulator on the Mac, without a model / designs seen, the date set to tomorrow, opened / as T-15 with the real database. Start time of a first and a second opening of the day, once each | By hand |

## Decisions

1. **The first opening of a day may take a little longer,** because the first screen waits for the new day. In return Feed never jumps. T-16 measures it.
2. **Feed goes back to "All" on a new day,** as after changed tastes. Otherwise the designs of the night could stay hidden behind a chip.
3. **History has no "Not for me".** AC-13 asks for opening and saving only.
4. **History gets no index.** With 3,000 designs in an encrypted database, its first page took 13 ms without one and 10 ms with one, on the cloud computer. SQLite didn't even use it.

## Needs approval

- Three pull requests on the branches above. The library kotlinx-datetime 0.9.1 is approved in `plan.md`, and it compiles for both platforms here. No new module, no change of the tables.
- The Mac: iOS tests and pictures, and the Android emulator for T-16. **The vivo isn't needed.**

## Risks

- **No design can get lost, because a new day only changes `feedId`, `position` and nothing else.** T-1 checks the other columns too.
- **The way to the top after changed tastes is rebuilt.** Its tests from Milestone 6 stay, and only their check for `ShowTop` becomes one for the feed number.
- **Each visible cell now reports its place while Feed scrolls.** That is little work, but scrolling was close to its limit on the vivo while the model writes (91.7%, goal 90%). Part 3 uses the vivo anyway and measures it again.
- **A design that was on screen when the user left within the second** may still count as seen, because the timer goes on for that second.

## Checks

- [x] Review: two problems, both fixed (30 December, `a3d8bc8e`)
- [x] Testing: passes on Android, iOS and the emulator, one fault found and fixed (30 December, `46a884f9`)
- [x] Security testing: ready (30 December, `a3d8bc8e`)
