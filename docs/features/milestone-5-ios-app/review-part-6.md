# Milestone 5, part 6: review

28 December 2026, commit `8493e444` of `milestone-5/6i-docs`, compared with `e97b9f34`, the last commit before part 6. `origin/main` already holds 6a to 6f, so a comparison with it shows only 6g to 6i.

The change: the files of library are in five subfolders, library and the shell (bar, rail, panes, sheet) are shared code, and the iOS app shows Library, collections, the sheet and two panes. Two behaviors are new for both platforms: the grid goes back to its last scroll at each new size, and "Start fresh" deletes nothing after the storage was opened.

The outputs of this review are in `evidence/part-6/review/`. The folder is not in git, so the numbers that matter are here.

## Verdict

**No proven problem is open.** Problem 1, the only one (severity low), is fixed in 6j since 28 December 2026. "Not proven" 1 and 2 stay as they are. The review approves nothing.

## Safe because

**For the Android app nothing new runs.** The moved code is the same code, and the one new behavior that Android also runs, the scroll back at a new size, does nothing as long as the grid stands where its last scroll ended.

- It holds for the pictures and the moves. **Ran it:** the 253 Android pictures at `e97b9f34` and at `8493e444` are the same 253 blobs (`git ls-tree`, sorted SHA lists are equal). Library has 146 `@Test` before and after (29 in `commonTest`, 117 in `androidHostTest`), `:app` with `:shared` 79 before and after. Every Kotlin file of library has the package of its folder. No file outside `docs/features` names an old path or an old package.
- It holds for the rules. **Ran it:** one planted file in `…/library/impl/saved/` with seven faults is found by seven rules (below).
- It holds for the release build. **Ran it:** `./gradlew :app:assembleRelease` passes with R8, no missing class, and the APK holds the texts of library and of `:shared`.
- It does **not** hold for the grid in one case: when the list changes above the first cell without a scroll, the grid does not stand where its last scroll ended. That is the problem below. **Ran it.**

## Problems

### 1. After a turn the grid jumps one row when a design above the first cell left the list (low)

- **What goes wrong, for whom:** on the iPad "Saved" is beside Detail. The user opens a design, scrolls the list until that design is above the screen, and takes its save mark away in Detail. The list gets shorter above the first cell, and the grid keeps its cells in place. Then the user turns the iPad: the list jumps down by one row, and the cell that was first is gone. The same happens when a design comes into the list above the first cell.
- **Where:** `core/ui/src/commonMain/kotlin/dev/taiphuong/motif/core/ui/DesignGridPlace.kt:39`. `goBackToLastScrollAtEachNewSize` scrolls to `endOfLastScroll`, and line 32 writes that value only when a scroll ends. After a change of the list it holds an index that now belongs to another cell.
- **Criterion:** AC-23, "the selected design, the edited values, the locks and the scroll place stay".
- **Failing test:** `core/ui/src/androidHostTest/kotlin/dev/taiphuong/motif/core/ui/DesignGridTest.kt:351`, `the design that was scrolled to is first again after a turn when a design above it left the list`.
  Run: `./gradlew :core:ui:testAndroidHostTest --rerun --tests "*DesignGridTest*"`
- **Expected and actual:** "Design 3" at `Rect(424, 17, 792, 569)` after the turn and the turn back, as before. Actual: `Rect(0, 0, 0, 0)`, the cell is above the screen. 23 tests, 1 failed (`grid-turn-after-list-change-fails.txt`).
- **It comes from step 12:** without the line that starts `goBackToLastScrollAtEachNewSize` this test passes, and the two tests of step 12 fail (`mutation-1-no-scroll-back-no-guard.txt`).
- **How to fix it:** keep the place fresh also without a scroll. For example, write `endOfLastScroll` whenever the first cell or its offset changes while the size stays the same and no scroll runs, and scroll back only when the size changed. The new test and the two tests of step 12 must pass together.
- **Fixed in 6j** (28 December 2026), in another way than proposed: the place keeps to its design when the list changes, by the key of the cell. Writing the first cell at each change would lose the place in landscape, where the first cell is the first of its row. All 28 tests of `DesignGridTest` pass, with the failing test above and five new ones:
  - `the design that was scrolled to is first again after a turn when designs came in above it`
  - `the design that was scrolled to is in the first row again when a design left the list between two turns`
  - `the next design takes the place after a turn when the one that was scrolled to left the list`
  - `a list that was empty and is filled again stays at its start after a turn`
  - `a screen that is made again after a design above left the list shows the same design first`, the old problem of Android

  "Not proven" 3 is shown too: on the iPad Pro 13-inch simulator the list stays with the fix, and with the old code the same steps move it (`evidence/part-6/6j/`).

## Not proven

1. **The release app was built, not started.** The plan has no run of the release app, and this part changes its libraries (13 new entries) and moves the shell. One start on an emulator with a tap on Library and one design opened would prove it. The APK must be signed with the debug key, or the emulator loses its data.
2. **A scroll that ends in one step** (a screen reader that scrolls to a position, or a test with `performScrollToIndex`) does not write `endOfLastScroll` either, by reading: `snapshotFlow` does not see a value that goes to true and back to false in one step. A test that scrolls by the semantics action `ScrollToIndex` and then changes the size would prove it. No user path to it was found on iOS.
3. **The failing test runs on the computer, not on the iPad.** It is shared code, and the cause is in the line that both platforms run. The steps of problem 1 on the iPad Pro 13-inch simulator would show it on iOS.

## Checked and fine

- **Rules and subfolders:** a planted `PlantedReviewFault.kt` in `…/library/impl/saved/` (public class, Koin, `ModalBottomSheet`, an import from data, an import from the `impl` of Feed, `_state.value =`, `println`) fails 7 rules: `VisibilityRulesTest`, `InjectionRulesTest`, `LayerRulesTest`, `ModuleRulesTest`, `NavigationRulesTest`, `ViewModelRulesTest`, `DatabaseRulesTest`. 148 tests, 7 failed, the file is deleted (`planted-fault-in-subfolder-rules.txt`).
- **The tests of step 12 and step 11 hold their code:** without the scroll back two tests of `DesignGridTest` fail, without `filterNot { isScrollInProgress }` the test of the drag fails, without the `wasOpened` guard two tests of `EncryptedDesignStorageTest` fail. All changes are undone.
- **"Start fresh":** `wasOpened` is read and written under the mutex, the storage is one `single` in Koin, and a fresh start that fails leaves the guard off (read).
- **A typed name in a text with a placeholder:** the delete dialog of a collection named `50% $1 %1$s \ %2$d` shows the name as typed. The test passed and is deleted (`name-with-format-signs-passes.txt`).
- **Texts of library:** 33 texts and 1 plural, the four changed lines only lose a backslash, and every placeholder has its number (`%1$d`, `%2$d`, `%1$s`).
- **Saved state:** the four nav keys of library and their package did not change, `rules.keep` keeps their names, Android keeps its two lines for the saved back stacks, and `NavKeysTest` sends all 8 keys of iOS through the saved state. No table and no saved key changed.
- **Pictures on iOS:** 64 of library and 20 of `:shared`, each with an Android picture of the same name and none without one, in all seven shared modules.
- **Flows on Android:** `save.yaml`, `collections.yaml` and `panes.yaml` lost no check. `"Tidal Glass.*"` makes `assertNotVisible` stricter, and the Back key stays for Android.
- **The moved tests:** the four ViewModel tests changed only their names and the main dispatcher. No assertion changed.
- **Format:** `./gradlew spotlessCheck` passes with the new test.

## Old problems

- **Android, before part 6:** the same jump comes after a turn of an Android tablet in the same case, through the saved state. `positionToSave()` gives the same old value. A temporary test with `StateRestorationTester` failed with the same numbers and is deleted (`grid-saved-state-after-list-change-old-problem.txt`). The fix of problem 1 closes it too.

## Not checked

- The full `./gradlew check`, all pictures against their baselines, all flows, and every run on iOS: the tester does that next. This review started no simulator and no emulator.
- A look at the 80 new iOS pictures beside their twins.
- What the security tester looks at: the log, the saved states and the pictures that iOS keeps, the clipboard, the OSV answers.
- Two windows on the iPad.

## Questions for the developer

1. Problem 1: fix it in this part, or accept it? When it is accepted, its test is removed and the decision is written here.
2. Should the tester start the release app once on `Motif_No_Model` (signed with the debug key)?
