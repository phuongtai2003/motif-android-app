# Milestone 4, part 4: Collections test report

- 26 December 2026. Judged at `820f363`. The checks and the flows ran on `33dbef9`. `git diff --stat 33dbef9 HEAD` shows four `.md` files and nothing else
- Tester: Claude (Opus), did not build the part
- **How this test worked:**
  - The planner ran the full checks, the 15 flow runs, the restart and the looks on the emulator before this test. The tester ran no Gradle command and did not repeat them.
  - The tester counted the tests from the result files with a script, found each test case there by its name, read the main code and the tests that carry a criterion, read the flow logs for failed steps, and looked at 9 baselines and 12 screenshots of the planner.
  - The tester made one short run of its own with the release build on `emulator-5556`, about 5 minutes, for five things that only tests or no evidence had shown. See "The tester's own run".
- Devices: `emulator-5554` (`Pixel_10_Pro_XL`, debug build, used by the planner only) and `emulator-5556` (`Motif_No_Model`). No real phone was used
- Evidence is in `evidence/part-4/`, which is git-ignored, so the links only open in a local checkout

## Verdict

**Ready.**

- **Criteria that this part completes:** 8 of 8 pass (AC-4, AC-15 to AC-20, AC-30).
- **Criteria that this part changes:** AC-9, AC-21 to AC-26, AC-47 and AC-50 pass.
- **Criteria shown by half or early:** AC-8, AC-31, AC-32, AC-42, AC-43 and AC-44 hold so far. Later parts complete them.
- **Test cases:** 43 of 43 pass. For T-40 one half of its sentence was not checked: that the test failed before the change.
- **Tests:** 1316 passed, 0 failed, 0 skipped. The picture comparison passed for the project's 251 baselines.
- **Flows:** all twelve passed, in 15 runs.
- **Problems:** none that breaks a criterion. One small new flaw to the eye: after a tap in the sheet, a row can show the new number with the old tick for a moment.
- **Still open from part 3:** the FAIL of AC-29 (Feed comes back one row higher after a turn of a phone). This part does not touch it, and it was not tested again. Part 5 completes AC-29.

## Criteria

### Completed by this part

| AC | Result | The proof | Limits |
|---|---|---|---|
| AC-4 | **PASS** | `collections.yaml` on both builds: after `stopApp` and a new start, "Music app" has "1 design" and holds "Tidal Glass". T-33 on the release build: after a restart of the emulator, "Quartz Heron 7391" with "Tidal Glass" is there ([picture](evidence/part-4/restart-and-process-end/t33-2-after-restart-collection-open.png)) | An emulator, not a real phone |
| AC-15 | **PASS** | The tester's run: Save on "Tidal Glass" asks "It also leaves its 2 collections." ([picture](evidence/part-4/tester/AC-15-question.png)). "Cancel" keeps it. "Remove" empties both collections, and "Saved" no longer shows it. In Detail the question shows too ([picture](evidence/part-4/detail-look/04-detail-remove-from-saved-question.png)). `CollectionDaoTest`, `RoomDesignRepositoryTest`, `DesignGridTest`, `DetailScreenTest` | "Remove" in Detail is shown by a test only. The question can be skipped in one short moment, see "The known points", 1 |
| AC-16 | **PASS** | From a long press: `collections.yaml`, and the tester's run with one design in two collections and a second one put in and taken out again. From Detail: [02](evidence/part-4/detail-look/02-detail-sheet-no-change.png) and `DetailViewModelTest`. A new collection from the sheet: T-43 | |
| AC-17 | **PASS** | `collections.yaml`: "Tidal Glass" is not saved, goes into "Music app", and its save mark is on. `CollectionDaoTest`: both are written in one transaction, and a design that can't be added gets no mark | |
| AC-18 | **PASS** | On the release build "quartz two" beside "Quartz Two" is refused with "You already have a collection with this name." ([picture](evidence/part-4/tester/AC-18-taken-name.png)). The field took 30 of 31 letters (`security/s03`). `CollectionNameTest`: trimmed, empty, 30 and 31 characters, and "été" beside "ÉTÉ". `CreateCollectionTest`: a refused name is not stored | On the screen an empty name can't be sent, because the button is off. So "Enter a name." is shown by a test only. Characters are counted as Kotlin counts them, see "The known points", 4 |
| AC-19 | **PASS** | `collections.yaml`: "No collections yet", then "Music app" with "0 designs", then "1 design". The tester's run: "Quartz Two" is above the older "Quartz One". `CollectionDaoTest`: the newest first, with 1, 0 and 3 designs | |
| AC-20 | **PASS** | The tester's run: "Slow Harbor", added last, is before "Tidal Glass" ([picture](evidence/part-4/tester/AC-20-last-added-first.png)). "Remove from this collection" takes it out and it stays in "Saved". A new name shows in the bar and in the list. `collections.yaml`: Delete asks first, and the design is still in "Saved" | |
| AC-30 | **PASS** | Release build, process ended with `am kill`, started with the launcher's intent. An open collection: pid 3464, then none, then 3823, and the same collection shows (T-34, [picture](evidence/part-4/restart-and-process-end/t34-after-process-end.png)). The "Collections" view: pid 7729, then none, then 8260, and the same view shows ([texts](evidence/part-4/tester/AC-30-collections-view-process-end.txt)). "Saved" was shown in part 2 | A collection with its Detail open was not tried |

### Changed by this part

| AC | Result | The proof | Limits |
|---|---|---|---|
| AC-9 | **PASS** | `git diff main..HEAD -- core/database/schemas` is empty, and `SchemaFileTest` passed | |
| AC-21, AC-23 | **PASS** | `NavigationPlaceTest`, 7 tests: "Collections" and a collection have the bar or the rail, and a sheet leaves it as it was | |
| AC-22 | **PASS** | `PaneScenesTest` (T-3): Back from a collection with its Detail shows "Collections", then Feed. On the emulator by the system's Back ([11](evidence/part-4/panes-look/11-wide-collections-after-system-back.png)). `collections.yaml`: Library shows "Collections" again after Feed | "Saved" and "Collections" start fresh at each switch, as decision 24 says. The look used the build of 4h3 |
| AC-24, AC-25, AC-26 | **PASS** | `PaneScenesTest` (T-3, T-4, T-6): 600 and 400 dp wide, one pane on a phone, and "Pick a design" after 500 ms. On the emulator at 1280 x 800 dp a collection is the left pane, its first design is open in Detail, and its cell has the outline ([08](evidence/part-4/panes-look/08-wide-collection-left-pane-with-detail.png)). `panes.yaml` passed on the final release build | The look used the build of 4h3. `panes.yaml` opens no collection |
| AC-47 | **PASS**, now with the sentence about the long press | `DesignGridTest` (T-20): the entries for a cell that is not saved, saved, and in a collection, and a tap still opens the design. The long press works on the emulator in `collections.yaml` and in the tester's run | |
| AC-50 | **PASS** | `CollectionViewModelTest`, `CollectionScreenTest`, `AddToCollectionViewModelTest`, `CollectionNameDialogTest`, `RoomCollectionRepositoryTest`: a write that fails changes nothing, and "Couldn't save.", "Couldn't delete" and "Couldn't remove" show | Only with fakes that fail. Never seen on a device, because it needs a full disk |

### By half or early, completed by a later part

| AC | So far | The proof | What is missing |
|---|---|---|---|
| AC-8 | Early, holds | `smoke.yaml`, `save.yaml`, `collections.yaml` and `panes.yaml` pass on the release build | The last repeat, part 6 |
| AC-31 | Half, holds | 20 pictures of a collection, 20 of "Collections", and those of "Saved" and Detail recorded again. At 360 dp, as a pane of 344 or 400 dp and at 200% font size the bars, buttons and cards are whole. A collection name of 30 letters has both lines at 200% | At 200% a long design title still breaks inside a word in a cell, "Midnigh / t Aqua…". It is known, and decision 17 puts the fix into part 5 |
| AC-32 | Early, holds | Tests read name, role and state of the new controls and measure 48 dp: the rows of the sheet, "New collection", Back, "More options", "Add to collection" in Detail, and the entries of the menu as actions of the cell | New controls of part 5 |
| AC-42 | Holds for this part | `check` passes, with the new rule that no nav key holds a text | Rules of later parts |
| AC-43 | Early, holds | Every test and all twelve flows ran from scratch | The repeat at the end, part 6 |
| AC-44 | Early, holds | `docs/motif.md`, `docs/project-overview.md` and `conventions.md` name collections, the new flow and the known gaps. Searched for these points, not read in full | The end of the milestone, part 6 |

## The tester's own run

Release build on `emulator-5556`, 23:43 to 23:48. The emulator answered `Motif_No_Model`. Logs and pictures are in [tester](evidence/part-4/tester/).

| What | Result |
|---|---|
| A taken name, two collections, a design in both, a second design put in and taken out, the order, "Remove from this collection", Cancel and Remove in the question, a new name | All worked |
| "Collections" after a process end | The same view with the same two collections |
| Clean-up through the app | "No collections yet" and "Nothing saved yet". No crash of the app in the log |

**Two steps of the tester's scripts failed, and neither is a flaw of the app:**

- The first script tapped into the middle of the old name before it erased it. So the field held "Quartz Threeartz Two", and the app stored exactly that. The rest ran as a second script from that point.
- The second one looked for the tick on the text of a row. The tick belongs to the whole row. The dump of the screen shows it there.

## Test cases

"Tests" is the number in the whole class, counted in the result files of `end-of-part/`.

| ID | Result | Shown by |
|---|---|---|
| T-1 | PASS | `NavigatorTest`, 21 tests |
| T-2 | PASS | `NavigationPlaceTest`, 7 tests |
| T-3 | PASS | `PaneScenesTest`, 22 tests with those of T-4 to T-6 and T-40 |
| T-4 | PASS | `PaneScenesTest`, two tests |
| T-5 | PASS | `PaneScenesTest`, three tests. The Back is pressed in the window of the sheet |
| T-6 | PASS | `PaneScenesTest`, two tests |
| T-7 | PASS | `NavigationRulesTest`, 6 tests. The rule reads the text of the files, so it does not find a text inside another class that a key holds. There is no such key |
| T-8 | PASS | `CollectionDaoTest`, 13 tests with those of T-9 and T-10 |
| T-9 | PASS | `CollectionDaoTest` |
| T-10 | PASS | `CollectionDaoTest` |
| T-11 | PASS | `SchemaFileTest`, 2 tests, and no change under `core/database/schemas`. The test itself checks tables and columns, not the whole file |
| T-12 | PASS | `CollectionNameTest`, 4 tests |
| T-13 | PASS | `CreateCollectionTest` and `RenameCollectionTest`, 2 tests each |
| T-14 | PASS | `DesignTest`, 4 tests |
| T-15 | PASS | `RoomCollectionRepositoryTest`, 7 tests |
| T-16 | PASS | `RoomDesignRepositoryTest`, 14 tests |
| T-17 | PASS | `CollectionNameDialogTest`, 8 tests, and 2 pictures |
| T-18 | PASS | `AddToCollectionViewModelTest`, 6 tests |
| T-19 | PASS | `AddToCollectionSheetTest`, 9 tests, and 2 pictures |
| T-20 | PASS | `DesignGridTest`, 19 tests with those of T-21 |
| T-21 | PASS | `DesignGridTest`, and `RemoveFromSavedDialogTest`, 3 tests |
| T-22 | PASS | `FeedScreenTest`, 18 tests, and `LibraryScreenTest`, 17 tests |
| T-23 | PASS | `CollectionViewModelTest`, 10 tests with those of T-41 |
| T-24 | PASS | `CollectionScreenTest`, 11 tests with that of T-42 |
| T-25 | PASS | 4 and 16 pictures. The tester looked at 360 dp, 200% and the pane of 400 dp. Design titles in cells: see AC-31 |
| T-26 | PASS | `CollectionListViewModelTest`, 4 tests |
| T-27 | PASS | `LibraryScreenTest`, and `CollectionListScreenTest`, 7 tests |
| T-28 | PASS | 4 and 16 pictures of "Collections", and 20 of "Saved", not 18 as the case says. The tester looked at 360 dp, 200% and 915 x 412 dp of "Collections" |
| T-29 | PASS | `DetailViewModelTest`, 32 tests |
| T-30 | PASS | `DetailScreenTest`, 73 tests |
| T-31 | PASS | `DetailScreenScreenshotTest`, 21, and `DetailSizesScreenshotTest`, 20 pictures. They show only "Tidal Glass". `DetailScreenTest` checks "Sunday Market", the longest sample title, at 360 dp with 100% and 200% font size |
| T-32 | PASS | `collections-debug-5554.log`: every step completed |
| T-33 | PASS | `t33-setup.log`, `t33-check.log` and two pictures. The log of the device shows the restart between them: `boot_progress_start` at 23:21:28 (`security/s02`) |
| T-34 | PASS | `t34-screen-texts.txt` and its picture: the process id changes from 3464 to 3823, with none in between |
| T-35 | PASS | [07](evidence/part-4/panes-look/07-wide-collections-full-width.png), [08](evidence/part-4/panes-look/08-wide-collection-left-pane-with-detail.png), [10](evidence/part-4/panes-look/10-wide-sheet-over-collection-and-detail.png), [11](evidence/part-4/panes-look/11-wide-collections-after-system-back.png), and [28](evidence/part-4/panes-look/28-phone-name-dialog-over-sheet-with-keyboard.png) with the keyboard. With the build of 4h3 |
| T-36 | PASS, early | The four logs of the release build |
| T-37 | PASS, early | The eleven older flows. See "Flows" |
| T-38 | PASS | `security-report-part-4.md`: 0 to fix, 5 notes. The tester compared it with its saved outputs: no hit for the name in the 11 files of the debug build, 0 log lines with it in the first of its logs, the name goes through `bindText` in both statements that write it, 218 libraries before and now, and the same permissions. Its limit: the files of the release build can't be read without root. The case says that the typed text is kept "only while the name dialog is open". Note 1 of the security report corrects that |
| T-39 | PASS | See "Test runs" |
| T-40 | PASS | `PaneScenesTest`, "one Back closes a high sheet that was pulled up". That it failed before the change is only the word of the plan: no output was saved, and it needs a change to the code to see it again |
| T-41 | PASS | `CollectionViewModelTest`, two tests |
| T-42 | PASS | `CollectionScreenTest`, "each message shows in a snackbar and is dismissed once" |
| T-43 | PASS | [02](evidence/part-4/sheet-back-look/02-sheet-after-create.png) and [03](evidence/part-4/sheet-back-look/03-feed-after-one-back.png): "One Back" was made in the sheet, and after Back only Feed shows |

## Test runs

| Check, by the planner, on `33dbef9` | Result |
|---|---|
| `./gradlew check --rerun-tasks` | Passed in 1 min 17 s. 806 of 806 tasks ran, none from the cache |
| Unit, screenshot and architecture tests in it, counted by the tester | 1316 passed, 0 failed, 0 errors, 0 skipped, in 168 files and 18 modules. 251 are screenshot tests. They ran at 23:13 and 23:14, after the commit at 23:07 |
| `./gradlew verifyRoborazziDebug` | Passed. 251 baselines: 44 new and 61 changed in this part, none removed |
| `./gradlew :app:assembleRelease --rerun-tasks` | Passed. 564 of 564 tasks ran. The APK has 77,199,806 bytes, and the installed one has the same SHA-256 (`security/s17`) |
| Tests of the Python scripts | 36 passed |

By module: detail 187, settings 184, library 145, data-generation 143, domain-generation 113, app 93, data-design 59, domain-design 57, architecture 53, render 51, feed 47, database 44, designsystem 39, benchmark 35, core-ui 35, navigation 21, data-settings 8, domain-settings 2.

### Flows

No log has a failed step. The only skipped step is the answer to "Choose a model", when that screen does not show.

| Flow | `emulator-5554`, debug | `emulator-5556`, release |
|---|---|---|
| `collections.yaml`, new | Passed | Passed |
| `smoke.yaml` | Passed | Passed |
| `save.yaml` | Passed | Passed |
| `slider.yaml` | Passed | |
| `slider-ends.yaml` | Passed | |
| `blur.yaml` | Passed | |
| `engine-reuse.yaml` | Passed | |
| `model-benchmark.yaml` | Passed | |
| `choose-model.yaml` | | Passed |
| `ai-models.yaml` | | Passed |
| `appearance.yaml` | | Passed |
| `panes.yaml`, wide window | | Passed |

The two pictures of `blur.yaml` were not looked at in this part. The flow is there to make them, and this part does not change blur.

## The known points

| # | Point | The tester's view |
|---|---|---|
| 1 | The designs and the numbers of their collections come from two queries | Confirmed in `CollectionRows.kt`. For a moment a cell can have the new save mark with the old number, and a tap on Save then skips "Remove from saved?". The design still leaves its collections, so the stored data stays right. Not seen on a device. **The sheet has the same kind of moment, and there it was seen,** see "Problems found" |
| 2 | In one pane the sheet lies over "Saved as a new design" | Confirmed ([05](evidence/part-4/detail-look/05-detail-changed-values-sheet-and-message.png)): the save mark is on, and no message can be seen. Decision 32 accepts it |
| 3 | A cell and a row of the sheet say nothing when a write fails | Confirmed in the code and the tests. Decisions 15 and 30 say so. A failed delete and a failed "Remove from this collection" do show a message (decision 33), shown with a repository that fails and not on a device |
| 4 | The 30 characters are counted as Kotlin counts them | Confirmed: `name.length`. Most emoji count as two or more, so a name of emoji can hold fewer than 30 |
| 5 | A very long title can lose a line in the top bar of Detail | `FittingTitle` goes down to 11 sp, and the bar of Detail keeps 64 dp. The longest sample title fits at 360 dp and 200%. A longer one was not tried. No design has one today |
| 6 | The entry builders have no unit test | Confirmed. The flows, the looks and the tester's run went through all of them |
| 7 | Security notes 1 and 2: a typed name can come back in the next name dialog after a process end, and a name of invisible characters is accepted | Harmless today. AC-18 asks for 1 to 30 characters, and an invisible one counts, so it breaks no criterion. See question 2 |
| 8 | The look of step 30 used the build of 4h3 | After it, 4i changed Detail and 4i2 changed the sheet and the messages of a collection. The flows, T-43 (build of 4i2) and the tester's run cover them, but in the phone window. In a wide window the final build ran `panes.yaml` only |

## Problems found

None that breaks a criterion.

**One small flaw to the eye, new:** in the sheet a row can show the new number of designs with the old tick for a moment.

- **To see it:** put a design into a collection in the sheet, tap the row again, and take a picture at once. Seen twice, in two tries: "Quartz One" with the number 1 and still ticked ([picture](evidence/part-4/tester/AC-16-taken-out-of-one.png)), and with 0 and still ticked ([picture](evidence/part-4/tester/mark-out-1.png)).
- **It ends by itself:** the next picture, taken directly after, shows both right ([picture](evidence/part-4/tester/mark-out-2.png)). The stored data was right each time.
- **Likely cause:** `AddToCollectionViewModel` combines two flows of the database, the list with its numbers and the ids of the collections of the design. After one write they arrive one after the other.
- **The tester's view:** harmless. How long it lasts was not measured.

## Mistakes in the notes

- **`plan-part-4.md`, T-28:** 18 pictures of "Saved". There are 20, as "Changes to the plan" says.
- **Not saved, so known only from the text of the plan:** the failing run of T-40 before the change.
- **Still to tick or change:** steps 36 and 37 of the plan, and the status of part 4 in `parts.md`, which says "Its reports follow".

## Not verified

- **A write that fails, on a device.** It needs a full disk, and large files are forbidden on this computer.
- **The final build with a collection, the sheet and three buttons in Detail in a wide window.** The pictures of Detail as a pane and the tests show them. The look was made before 4i.
- **A collection with its Detail open after a process end, and an open sheet after a process end.** The plan says that both come back. By the code they do, because they are on the back stack.
- **The sheet closed by a swipe or by a tap outside.** `design.md` names both. Only Back was tried.
- **Detail as a pane of 344 dp at 200% font size.** Both were looked at, but not together.
- **A collection turned from two panes to one with a scrolled grid.** The gap of AC-29 is likely there too, because it is the same grid.
- **Dark mode of the new screens on a device.** The pictures show it.
- **Emoji, right-to-left text and a pasted long name on a device.**
- **A screen reader in use.** Tests read what it would get.
- **A real phone, a real tablet and a real foldable.**
- **Decision 20** still has no test, as in part 3.

## State left on the device

`emulator-5556`: the release build is installed. "Choose your AI model" was answered with "Not now", so the app now opens with Feed. Nothing is saved and no collection exists. The window has its normal size (1344 x 2992, density 480) and was not changed. `emulator-5554` and the real phone were not touched.

## Questions for the developer

None that block the merge.

1. **The tick that is a moment late in the sheet:** accept it? The tester would. If you want it gone, part 5 could read both from one query, and the same for point 1.
2. **A name of only invisible characters:** accept it for now? The tester would. The security report says that it matters when names can come from somewhere else.
