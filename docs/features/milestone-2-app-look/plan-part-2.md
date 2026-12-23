# Milestone 2, part 2: Feed and test screen plan

Status: Approved

Approved by the developer on 23 December 2026.

Part 2 of `parts.md`, in three pull requests: 2a, 2b and 2c. It completes AC-32 and AC-35.

Written before part 1 was built. The builder reads the built code first and follows it where a name differs from this plan.

## Approach

- Feed gets a small model of its own for a card: id, title, type and the finished recipe. The type of a design is in the template's manifest and not in the design, so the ViewModel joins the two.
- The recipe of a card is completed with `Recipe.resolved(manifest)`, the same function Detail uses. A stored recipe may leave tokens out. The renderer would then fall back to its own values, and a design would look different in Feed than in Detail.
- A preview is the real `DesignFrame` at 360 x 300 dp. It is wrapped so that it takes no touch, no focus and no screen reader. Templates contain real buttons, and without the wrapper a tap on "Play" would not open the design.
- The previews are the risk of this part. So the frame-time script learns to scroll Feed in the same pull request, and the scroll is measured on the phone before Detail is built.

Paths below use `K` for `src/main/kotlin/dev/taiphuong/motif` and `T` for `src/test/kotlin/dev/taiphuong/motif`.

## Architecture

```mermaid
flowchart TD
    vm["FeedViewModel<br/>CHANGED: joins designs and manifests"]
    state["FeedUiState<br/>CHANGED: cards"]
    screen["FeedScreen.kt<br/>CHANGED: top bar, grid, empty state"]
    card["FeedDesignCard.kt<br/>NEW: preview, title, type sticker"]
    displayOnly["DisplayOnly.kt in :core:designsystem<br/>NEW"]
    back["BackButton.kt in :core:designsystem<br/>NEW"]
    render[":core:render DesignFrame<br/>unchanged"]
    domain[":domain:design<br/>unchanged"]
    bench["BenchmarkScreen.kt<br/>CHANGED: cards, top bar"]
    script["scripts/frame_times.py<br/>RENAMED: slider and feed"]

    vm --> domain
    vm --> state
    screen --> state
    screen --> card
    card --> displayOnly
    card --> render
    bench --> back
    script -. "measures" .-> screen
```

`:feature:feed:impl` gets a new dependency on `:core:render`, which the module table allows.

## Main flow

```mermaid
sequenceDiagram
    actor User
    participant Screen as FeedScreen
    participant VM as FeedViewModel
    participant Templates as TemplateRepository
    participant Designs as DesignRepository
    participant Nav as Navigator

    VM->>Templates: templates()
    Templates-->>VM: manifests
    VM->>Designs: observeDesigns()
    Designs-->>VM: designs
    loop each design
        alt its template exists
            VM->>VM: FeedCard(id, title, type, resolved recipe)
        else template is missing
            VM->>VM: leave the design out
        end
    end
    VM-->>Screen: FeedUiState(cards, isLoading = false)
    alt no cards
        Screen-->>User: "No designs yet"
    else
        Screen-->>User: grid with previews
        User->>Screen: taps a card, also on its Play button
        Screen->>Nav: DetailNavKey(id)
    end
```

## Data and API

```kotlin
// :feature:feed:impl
internal data class FeedCard(
    val id: DesignId,
    val title: String,
    val type: ComponentType,
    val recipe: Recipe,          // added in 2b
)

internal data class FeedUiState(val cards: List<FeedCard> = emptyList(), val isLoading: Boolean = true)

internal fun feedColumns(width: Dp): Int

// :core:designsystem
@Composable
fun DisplayOnly(modifier: Modifier = Modifier, content: @Composable () -> Unit)

@Composable
fun BackButton(onClick: () -> Unit, modifier: Modifier = Modifier)
```

## Behavior

- **Top bar:** `LargeFlexibleTopAppBar` with `exitUntilCollapsedScrollBehavior()`. The title is "Feed" on a `primaryContainer` badge, turned 3 degrees. The button for the test screen is a plain `IconButton` with the flask, shown only with developer tools. The Appearance button comes with PR 5c, so no button is shown that does nothing.
- **Card:** a stock `Card` with a click, in `surfaceContainer`. The preview has corners of 16 dp and a side ratio of 6 to 5. Under it stand the title and the type sticker.
- **Sticker:** card is a clover in `secondaryContainer`, button is a burst in `tertiaryContainer`, every other type is a cookie in `primaryContainer`.
- **Screen reader:** the card is one node with the content description "Tidal Glass, card". Its title text stays in the node, so the flows and the frame-time script can still find "Tidal Glass".
- **Columns:** 2 below 600 dp, 3 from 600 dp, 4 from 840 dp.
- **States:** loading shows the bar only. Empty shows a ghost sticker and "No designs yet". A design whose template is missing is left out, because a tap would only lead to "This design no longer exists".
- **Test screen:** `TopAppBar` with `BackButton`, one `Card` for each old panel, `MotifLoadingIndicator` for the progress circle, and a check icon in the thumb of each switch that is on. Its behavior does not change.

## Steps

### PR 2a: `milestone-2/2a-feed-cards`

- [x] 1. `FeedViewModel` takes `TemplateRepository` and builds cards with id, title and type. Tests first (AC-32)
      Files: `feature/feed/impl/K/feature/feed/impl/FeedCard.kt` (new), `FeedUiState.kt`, `FeedViewModel.kt`, `feature/feed/impl/T/feature/feed/impl/FeedViewModelTest.kt`
      Check: `./gradlew :feature:feed:impl:test`
- [x] 2. Build the top bar, the cards with title and sticker, the columns and the empty state (AC-35)
      Files: `FeedScreen.kt`, `FeedDesignCard.kt` (new), `feature/feed/impl/src/main/res/values/strings.xml`, `FeedScreenTest.kt`
      Check: `./gradlew :feature:feed:impl:test`
- [x] 3. Hold Feed in pictures at 360, 412, 600, 840, 1280 and 1600 dp, at 915 x 412 and at 200% font size, in light and in dark mode (AC-35)
      Files: `feature/feed/impl/T/feature/feed/impl/FeedSizesScreenshotTest.kt` (new), `FeedScreenScreenshotTest.kt`, 16 new pictures
      Check: `./gradlew recordRoborazziDebug`, look at the pictures, `./gradlew check`
- [x] 4. Run the flows on the emulator. When a flow no longer finds a card by its title, change the selector in this pull request
      Files: `.maestro/smoke.yaml`, `slider.yaml`, `blur.yaml`, only if needed
      Check: the three flows pass

### PR 2b: `milestone-2/2b-feed-previews`

- [x] 5. Add `DisplayOnly`, with a test that a button inside it gets no click and is not in the semantics tree (AC-32)
      Files: `core/designsystem/K/core/designsystem/DisplayOnly.kt` (new), `core/designsystem/T/core/designsystem/DisplayOnlyTest.kt` (new)
      Check: `./gradlew :core:designsystem:test`
- [x] 6. Put the resolved recipe into `FeedCard` and draw the preview above the title (AC-32)
      Files: `feature/feed/impl/build.gradle.kts`, `FeedCard.kt`, `FeedViewModel.kt`, `FeedDesignCard.kt`, `FeedViewModelTest.kt`, `FeedScreenTest.kt`, all pictures of Feed again
      Check: `./gradlew check`. In the pictures each design reaches every edge of its preview
- [x] 7. Teach the script to scroll Feed for 2 seconds. It gets two subcommands, `slider` and `feed`, and a new name that fits both (part of AC-33)
      Files: `scripts/slider_frame_times.py` renamed to `scripts/frame_times.py`, `.claude/rules/conventions.md` (command table)
      Check: both subcommands run on the emulator and print their frame counts
- [x] 8. Measure Feed and the slider on the vivo with the release build. **Needs the developer's word at that time**
      Files: evidence folder only
      Check: at least 90% of the frames within 32 ms, three runs. The numbers go into the pull request

### PR 2c: `milestone-2/2c-test-screen`

- [x] 9. Add `BackButton` (AC-1 is completed in part 3)
      Files: `core/designsystem/K/core/designsystem/BackButton.kt` (new), `core/designsystem/src/main/res/values/strings.xml` (new)
      Check: `./gradlew :core:designsystem:assembleDebug`
- [x] 10. Move the test screen to `Scaffold`, `TopAppBar`, `Card` and `MotifLoadingIndicator`
      Files: `feature/benchmark/impl/K/feature/benchmark/impl/BenchmarkScreen.kt`, `feature/benchmark/impl/T/feature/benchmark/impl/BenchmarkScreenTest.kt`, `BenchmarkScreenScreenshotTest.kt`, 2 pictures again
      Check: `./gradlew check`. Open the test screen on the emulator and go back

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-32 | Unit | Given a design whose recipe leaves out `surfaceAlpha`, then its card holds the value of the manifest | `FeedViewModelTest` |
| T-2 | AC-32 | Unit | Given a design whose template does not exist, then it has no card and the others do | `FeedViewModelTest` |
| T-3 | AC-32 | Unit | Given a card template and a button template, then the cards hold the types card and button | `FeedViewModelTest` |
| T-4 | AC-35 | Unit | Given widths of 599, 600, 839 and 840 dp, then the columns are 2, 3, 3 and 4 | `FeedScreenTest` |
| T-5 | AC-32 | UI | Given a preview with a Play button, when the user taps the button's place, then the design opens and nothing plays | `FeedScreenTest` |
| T-6 | AC-32 | UI | Given a card, then a screen reader finds one node "Tidal Glass, card" and no "Play" | `FeedScreenTest` |
| T-7 | AC-32 | UI | Given a button inside `DisplayOnly`, when it is tapped, then its click is not called | `DisplayOnlyTest` |
| T-8 | AC-32, AC-35 | Screenshot | Given each size of AC-22 in both modes, then Feed looks like its baseline | `FeedSizesScreenshotTest` |
| T-9 | Kept from Milestone 0 | UI | Given no developer tools, then the flask button is not there | `FeedScreenTest` |
| T-10 | States | UI | Given loading, then no "No designs yet". Given no designs, then it shows | `FeedScreenTest` |
| T-11 | AC-25, part | End to end | Given the emulator, then the smoke, slider and blur flows pass | `.maestro/` |
| T-12 | AC-33, early | Manual, phone | Given Feed scrolled for 2 seconds on the release build, then at least 90% of the frames are drawn within 32 ms | `scripts/frame_times.py` |
| T-13 | Test screen | UI, screenshot | Given a finished run, then the test screen shows the same texts as before, in cards | `BenchmarkScreenTest`, `BenchmarkScreenScreenshotTest` |

## Decisions to check

- **A design without its template is left out of Feed.** The other choice is a card without a preview.
- **The frame times use the release build of the repository.** Milestone 1 needed a hand-made build, because R8 broke the app. Since that is fixed, `./gradlew assembleRelease` is already not debuggable. A copy of the file is signed again with the debug key by `apksigner`, outside the repository. Then it installs over the debug app and the 2.5 GB model file on the phone stays. So no `benchmark` build type is needed, and that open question of Milestone 1 can be closed.
- **The numbers are not comparable one to one with Milestone 1,** because R8 is now on. The limit of 90% within 32 ms stays the same.
- **The script gets a new name.** It is named only in `conventions.md` and in finished documents. The finished ones are not changed.

## Needs approval

- **The phone** for step 8. The developer agreed on 23 December 2026 to a check right after PR 2b. The builder still asks before it starts.

## Risks

- **Live previews may scroll too slowly.** 4 of the 10 designs blur. If step 8 is under 90%, the fallback is to draw each preview once into a picture in memory and to show that picture while scrolling. That is its own small pull request before part 3.
- **A design with a blur of 0 is empty in the first frame of a screenshot.** `TemplateScreenshotTest` in `:core:render` already has a way around it, which draws a second frame. The Feed pictures use the same.
- **Glass and cards live side by side for a while.** `MotifBackground` stays until part 3. Feed and the test screen cover it with their own background.

## Changes to the plan

- **2a is two pull requests.** With step 3 it had 489 new lines, over the limit of 400. The size pictures of step 3 are now `milestone-2/2a2-feed-size-pictures`, on top of 2a.
- **2a, step 2: the description "Tidal Glass, card" sits on the title text and not on the card.** On the card, Compose added a second element for the description next to the title, so TalkBack would read the title twice. Now one element has both the description and the text, and the card still merges it into one node. A test holds this. It was seen in the accessibility tree of the emulator and not heard with TalkBack.
- **2a, step 2: every one of the ten component types has its own words for a screen reader,** such as "%1$s, date picker". The `when` is complete without `else`, so a new type does not compile without its words.
- **2a, step 2: measures that `design.md` leaves open.** The row in a card has 12 dp at its sides, a sticker of 24 dp and a height of at least 72 dp. With 16 dp and 28 dp, "Concrete" broke in the middle at 200% font size. The minimum height has room for two lines, so "Sunday Market" at 360 dp is as tall as its neighbor. A title of three lines or more still makes its card taller than the one next to it.
- **2a, step 2: the title badge is turned 3 degrees to the left,** as the stickers are, with corners of 16 dp. `design.md` names no direction and no corner.
- **2a, step 2: two more tests than the table.** The last card ends above the navigation bar, and cards and flask stay clear of a cutout at the side (AC-21).
- **2a, step 3: 18 new pictures and not 16.** `FeedScreenScreenshotTest` now also holds the empty state in both modes, and its cards show all three stickers.
- **2a, step 4: no flow had to change.**
- **2a: `docs/project-overview.md` is updated,** because its lines on the Feed ViewModel, the columns and the test counts were no longer true.
- **2a: the pictures of Feed draw a second frame, in `ShowFeed.kt`,** and leave out `MotifBackground`, which Feed covers. The picture of the empty state was blank in some runs, because the first frame of a test is not always drawn. `TemplateScreenshotTest` in `:core:render` does the same.
- **2b, step 5: the test looks for the button in the tree that a screen reader gets.** Compose keeps hidden content in its unmerged tree, which only tests can see, so a test there can never pass. On the emulator the accessibility tree of Feed holds no "Play" and no text of a design.
- **2b, step 5: `DisplayOnly` refuses the focus for everything inside it,** also for a button inside another element that takes the focus. With a keyboard, Tab goes from card to card.
- **2b, step 6: a design is drawn at 528 x 440 dp and not at 360 x 300.** The ratio is still 6 to 5. The music card is up to 400 dp high, so at 300 dp its title, subtitle and Play button were missing, in 4 of the 10 designs. Decided by the developer on 23 December 2026.
- **2b, step 6: the text inside a preview keeps its size when the user's font is larger.** At 200% font size the subtitles of "Paper Lantern" and "Velvet Signal" were cut. A preview is a small picture of the design, and the title under it still grows.
- **2b, step 6: the row under the preview has no minimum height any more.** It evened out one row, "Concrete Hour" next to "Sunday Market" at 360 dp, and added 16 dp of empty space to every other card with a title of one line. That pair now differs by one line.
- **2b, step 6: the collapsed top bar keeps the color of the open one,** `surface`, and not Material's `surfaceContainer`. That is the color of the cards, so a card under the bar looked attached to it. Decided by the developer on 23 December 2026. Two new pictures hold the scrolled Feed.
- **2b, step 6: the second frame of 2a is also needed for the previews.** In a test made for this, the first frame was blank in 68 of 80 tries once a design without blur was drawn in the same run, also on a screen without a design. With a second frame all 80 were right.
- **2b, step 7: `feed` swipes five times for 400 ms, down and up in turn,** because ten designs are shorter than a scroll of 2 seconds. It fails with exit code 2 when the cards end less than 25% of the screen height away from where they started. The top bar alone moves them by less.
- **2b, step 7: `docs/project-overview.md` is updated too,** with the script, `DisplayOnly`, the new dependency and the test counts.
- **Step 8 was done after 2c and with its code,** on 23 December 2026, as the developer chose. Three runs each on the vivo V2352A, with the release build signed with the debug key. Every frame was drawn within 32 ms, so previews stay live and no picture of them is kept in memory.

  | Measured | Frames | Within 32 ms | 90% of the frames within |
  |---|---|---|---|
  | Feed scroll | 134, 133, 136 | 100%, 100%, 100% | 14, 9, 10 ms |
  | "Blur" | 120, 120, 120 | 100%, 100%, 100% | 22, 27, 23 ms |
  | "Corner radius" | 120, 120, 120 | 100%, 100%, 100% | 19, 21, 22 ms |

- **2c, step 9: `BackButton` has a test of its own,** `BackButtonTest`: it is found as "Back" and a tap calls its click. The plan named only a build as the check.
- **2c, step 10: the small top bar has no scroll behavior.** Without one it stays in place and always has the color `surface`, so it never takes the color of the cards. That is what the developer decided for Feed, with less code than `scrolledContainerColor`. Before, the title and Back scrolled away with the content.
- **2c, step 10: two more pictures than planned,** the scrolled screen in both modes. They hold the color of the bar over a cut card, and the result card, which no picture showed before. In all four pictures "Multi-token prediction" is on, so the check icon is held too.
- **2c, step 10: three more tests than the table.** A tap on Back goes back, the last card ends above the navigation bar, and nothing lies under a cutout at the side (AC-21).
- **2c, step 10: the loading indicator has Material's own size of 48 dp.** The old circle had 20 dp.
- **2c, step 10: the pictures draw a second frame and leave out `MotifBackground`,** as those of Feed do. They were the same in 8 of 8 runs.
- **2c, step 10: no run was seen on a device.** The emulator has no model file, so Run is disabled there. The states of a run are covered by tests, and the loading state was looked at in a picture drawn on the computer.
- **2c: `docs/project-overview.md` is updated,** with `BackButton`, the second frame and the test counts.
