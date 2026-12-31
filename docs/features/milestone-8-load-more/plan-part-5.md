# Milestone 8, part 5: Feed loads by itself, plan

Status: Approved by the developer on 31 December 2026

Feed asks the model for the next 20 designs before the user reaches the end. "Load more" is a button only after "Cancel" or when something went wrong.

## Criteria

- **AC-22** With a model on the phone, the next page starts by itself as soon as fewer than 10 designs are left below the screen. It asks for the selected type, or all.
- **AC-23** One page at a time, so this never gets more than 29 designs ahead. Without scrolling, no second page starts. Nothing starts while Feed isn't on screen.
- **AC-24** Who reaches the end earlier sees "7 of 20 designs ready", the bar, "Cancel" and "Quick mix". Nothing on screen moves when a design comes in.
- **AC-25** After "Cancel", a failure, a full storage or battery saver, no page starts by itself. The end of Feed then shows "Load more", "Quick mix" and the line of today that says why. A tap on "Load more" makes a page, and if that goes well, the next ones start by themselves again.
- **AC-26** Another type chip ends a running page. What is stored stays, and the new type gets its own page when it needs one.
- **AC-27** Without a model everything stays as it is.
- **AC-28** On the vivo no frame takes longer than 100 ms while a page starts and runs.
- **AC-29** Create starts the model in the same way, so that its screen doesn't freeze either.

They replace AC-9 of `plan.md` and the part of AC-2 about another chip. All others stay: the page pauses in the background, requests of the user go first, and battery saver mixes the rest of the page without the model. The check for heat of parts 1 and 3 is gone, for a page and for the night.

## Approach

- **The grid says when the end is near, and `LoadMore` decides.** The grid can only see the scroll. `LoadMore` knows whether a page runs or waits for a tap.
- **`LoadMore` is the one owner of a page,** as the plan of milestone 9 wants it. It takes the job and its state out of `FeedViewModel`, so that the reel can use the same page and rule.
- **The question is asked again after each page,** by the grid that is on screen. The owner never starts a page from an old position, because then it could go on without end while the user is in Detail.
- What lost: `LoadState` and an append in Paging. It would tie the model to the database pages, and `RemoteMediator` is ruled out in `conventions.md`.

## Signatures

```kotlin
// :domain:generation, folder loadmore/ (new). usecase/ is full
sealed interface LoadMoreState {              // out of FeedContract.kt
    /* Ready, Working, Done, Failed, NotStored as today, and */
    data object Paused : LoadMoreState        // after "Cancel" or a quick mix that failed
}
val LoadMoreState.startsByItself: Boolean     // Ready, and Done without a reason
const val DESIGNS_LEFT_FOR_NEXT_PAGE = 10

class LoadMore(fillFeedPage: FillFeedPage, scope: CoroutineScope) {   // a single, scope as in ModelSession
    val state: StateFlow<LoadMoreState>
    fun start(type: ComponentType?)           // a tap. Nothing while a page runs
    fun startByItself(type: ComponentType?)   // the end is near. Only if state.startsByItself
    fun pause()                               // "Cancel", or a quick mix that failed
    fun stop()                                // ends a running page, then Ready. Other states stay
}

// :core:ui
PagedDesignGrid(..., onNearEnd: (() -> Unit)? = null)   // null: nobody waits for it

// :feature:feed:impl
FeedIntent.NearEnd
FeedUiState.startsNextPageByItself: Boolean   // hasModel, loadMore.startsByItself, no quick mix runs
```

## Behavior

- **Near the end:** `totalItemsCount - 2 - index of the last visible item < 10`, both from the same `layoutInfo`, so the footer is not counted. An empty grid is never near. A footer without cells is.
- **`onNearEnd` is called once** for each time that it changes from null to a function. While a page runs it is null, and after the page the grid looks again.
- **`stop()` is called** for another chip, a fresh start of Feed, changed tastes and in `onCleared`. A new day doesn't end a page, as today.
- **Ready looks like "0 of 20 designs ready",** because its page starts within a moment. So the buttons don't flash.
- **A quick mix that fails is a problem like the others.** It pauses the page, also one that runs, and only a tap on "Load more" goes on.
- **The reason stays** until the next tap on "Load more", also after Quick mix or another chip, because until then nothing starts by itself. Only a new process of the app clears it.
- **Quick mix during a page** adds its 20 at the end at once, and the page goes on after them.
- **A screen reader** hears "20 designs added" after Quick mix, also while an older reason is shown.
- **All texts exist already.** The line "Load more asks the model for 20 new designs, one by one..." is now the one after "Cancel".

## Steps

One pull request, `milestone-8/5-load-by-itself`. Check for each step: the tests of the changed modules. At the end `spotlessApply`, `:architecture-tests:test` and `koverVerify`.

- [x] 1. `loadmore/LoadMore.kt`, `loadmore/LoadMoreState.kt` (new), `GenerationDomainModule.kt`. T-1 to T-3
- [x] 2. `DesignGridFrame.kt`, `DesignGrid.kt`, `PagedDesignGrid.kt`, `build.gradle.kts` of `:core:ui`. T-4
- [x] 3. `FeedContract.kt`, `FeedViewModel.kt`. T-5, T-6
- [x] 4. `FeedScreen.kt`, `component/LoadMoreFooter.kt`. T-7, T-8
- [x] 5. T-9, and more designs in `CreateWayTest`, so that Feed asks nothing there. Docs: `docs/motif.md` F2 and 4.2, `plan.md` AC-2 and AC-9, `parts.md`, `conventions.md` ("generation while scrolling"), `preferences.md` ("a button instead of automatic loading")
- [x] 6. Fix: a failed Quick mix waits for a tap. `FeedContract.kt`, `FeedViewModel.kt`, `LoadMoreFooter.kt`

## Test cases

| ID | Covers | Given / when / then | Test file |
|---|---|---|---|
| T-1 | AC-22, 23 | Ready / near the end twice / one page of that type. After it, near again / the next one | `LoadMoreTest` (`:domain:generation`) |
| T-2 | AC-25 | Paused, each failure, not stored, battery saver / near the end / nothing. A tap that goes well, then near / a page each | `LoadMoreTest` |
| T-3 | AC-26 | A page runs / `stop()` / the model stops, designs stay, Ready. A failure / `stop()` / the failure stays | `LoadMoreTest` |
| T-4 | AC-22, 23 | 20 designs at 412 dp / shown / not called. Scrolled until 9 are left / called once. Null and back while near / called again. Empty / never. A footer without cells / called | `PagedDesignGridTest` |
| T-5 | AC-22, 25 to 27 | Near the end, Cancel, another chip, a fresh Feed, no model, a running quick mix / the state and the pages in the repository | `FeedViewModelTest` |
| T-6 | AC-25 | A failure, then Quick mix and a chip / the reason is still there, nothing starts | `FeedViewModelTest` |
| T-7 | AC-24, 25 | Each state / its buttons and line, one height at font 1 and 2, the message of the screen reader | `FeedScreenTest` |
| T-8 | AC-24, 25 | Running, after Cancel, battery saver, memory in light and dark, the sizes of today / pictures on both platforms | `FeedScreenScreenshotTest`, `FeedSizesScreenshotTest` |
| T-9 | AC-22, 23 | The whole app with fakes / opened / no model call. Scrolled / a page without a tap. Detail opened near the end, the page ends / no second page | `LoadMoreTest` (`:shared`) |
| T-10 | AC-22 | The emulator on the Mac with the real model / Feed scrolled / the page starts and designs come in | By hand |
| T-11 | AC-28, 29 | Feed, the user, the test screen and the night ask / the model loads / the night starts on the GPU first, the others on the CPU, and a loaded engine serves all. CPU first without room for its cache / a start / the GPU | `ModelSessionTest`, `BackendFallbackTest` |

## Decisions

1. **10 designs before the end.** On a phone, Feed starts a new day with 20 designs and shows about 6, so opening the app alone never loads the model. The first swipes do. A limit of 20 would load it at every opening.
2. **After a problem only a tap goes on,** also when the problem is over, so that nothing fails again and again without being asked for.
3. **Quick mix stays beside "Cancel".** Otherwise nobody with a model would see it any more. It is also the quick way out for who scrolls faster than the model writes.
4. **A page ends with another chip.** Today it goes on, because the user asked for it. Now nobody did, and the footer would count designs of another type.
5. **Without a model Quick mix stays a button.** The request was about "Load more". Quick mix could start by itself too, because it needs no model and no power.
6. **Heat ends nothing any more,** as the developer decided on 31 December. The vivo reported "moderate" in the middle of a page while it didn't feel hot, and Feed then waited for a tap. Android still slows the phone down by itself.
7. **Create follows Feed to the CPU,** as the developer decided on 31 December, although a design then takes longer. The test screen follows Create, because it measures what Create does. The night stays on the GPU.
8. **The reel does the same,** as the developer asked on 31 December. That comes with the third pull request of issue #393, which uses `LoadMore` and the same limit.

## Needs approval

- The two rules in `conventions.md` and `preferences.md` change, because they forbid this today.

## Risks

- **It uses more battery, and memory more often.** The app holds up to 1.9 GB while a page runs on the CPU and up to a minute after it (1 GB on the GPU). A page took 95 seconds on the GPU of the vivo, and the CPU needs about two minutes. The vivo gets warm meanwhile ("moderate" after about a minute). Only scrolling brings the next page, and battery saver ends it.
- **A page starts on the CPU, because a start on the GPU froze the screen of the vivo for about 1.5 seconds.** The CPU needs about 6 seconds for a design instead of 4, keeps about 4 cores busy, and stores a cache of 0.8 GB. Without room for it the GPU is used, and the freeze is back. Two threads instead of the engine's own number are smooth too, but need 9.6 seconds for a design, and the vivo still reached "moderate".
- **A fast scroll still reaches the end first.** The first design took 23 seconds on the GPU of the vivo with a cold model.

## Checks

- [x] Review: one small problem, fixed in step 6 (31 December, `ea17b9b`, fix `c705c17`)
- [x] Testing: AC-22 to AC-27 pass, with tests on both platforms and by hand on the Android emulator (31 December, `19bed521`)
- [x] Security testing: ready, no problem (31 December, `9ce7f3e1`)
- [x] AC-28 on the vivo: the longest frame was 69 ms while the model loaded and wrote three designs, 1,500 ms on the GPU. A whole page was measured with two threads only: 24 ms (31 December)
- [x] Review of the start on the CPU: one problem, the room for the cache in a download, fixed (31 December, `710a2757`)
