# Milestone 5, part 8: review

29 December 2026, commit `a0c31ea6` of `milestone-5/8e-docs`, compared with `origin/main`.

The change: new architecture rules and more memory for Gradle (8b), the digits of the phone in 8 texts on Android (8c), the icon of the iOS app (8d) and the docs for two platforms (8e).

The outputs of this review are in `evidence/part-8/review/`. The folder is not in git, so the results that matter are here.

## Verdict

**All six problems are fixed in pull request 8f, see "Fixed" under each. The planted faults of the fixes are in `evidence/part-8/review-fixes/`.** The verdict at the time of the review:

**Not ready: six proven problems are open, all of low severity.** None is in the code of the app. Four are in the new rules, one is a missing test, and one is three sentences in the docs. The digits, the plural, the screen reader and the icon are right. No fix touches the start of the app or the drawing of Feed or Detail, so the phone run does not have to be repeated for them.

## Safe because

**On Android the 8 texts are the same as in Milestone 4 in every language, because the number is written with the language of the phone and the plural still gets the number itself.** It holds.

- **Ran it:** "Collections" with 0, 1, 2, 5 and 21 designs in Arabic (Egypt and Emirates), Persian, Bengali, Marathi, Nepali, Burmese, Russian and French, and "Add to collection" in four of them. Each text was compared with what Android's own `String.format` and plural rules give for that language, as in Milestone 4. 13 tests, all pass (`ReviewDigitsTest.kt.txt`).
- **Ran it:** in Arabic a screen reader hears each slider of Detail with the digits of the phone, in its name and in its state, such as "Blur, ٢٤ dp" (`ReviewSliderTest.kt.txt`).
- **Read it:** iOS still writes 0 to 9. No table, nav key, `api` module or stored value changed.

## Problems

Problems 1 to 5 were shown with planted code in one run (`planted.diff`, `planted-run.txt`, `Planted*.txt`), with `--no-build-cache`. Everything planted is out again, and the same tests pass without it (`clean-run.txt`). No failing test is left in the project, because this review was allowed to write only this file. The tests are saved as `.kt.txt`.

### 1. The message of the rule for numbers tells the developer to write a text that shows "%s" (low)

- **What goes wrong, for whom:** a developer writes `%1$d`, the rule fails, and its message says "Write %s or %1$s". With `%s` the rule passes, and the user reads "It also leaves its %s collections." Compose resources 1.13.0 fill only `%1$s` and `%1$d`, with the number of the argument (`StringResourcesUtils.kt`, `%(\d+)\$[ds]`). Nothing is wrong in the app today: every text has `%1$s`.
- **Where:** `architecture-tests/src/test/kotlin/dev/taiphuong/motif/architecture/SharedCodeRulesTest.kt:106`, and the pattern in line 26. `conventions.md` line 79 has the right form.
- **Proof:** `%s` planted in `remove_from_saved_collections`. All `SharedCodeRulesTest` pass. `ReviewFillTest.kt.txt` fails: expected "It also leaves its 2 collections.", actual "It also leaves its %s collections."
- **How to fix it:** take "%s or" out of the message, and let the pattern also find `%s` and `%d` without a number.
- **Fixed:** the pattern also finds `%s`, and the message names only `%1$s` as the right form. `%s` planted in a text of Detail fails `no text of a shared screen writes a number by itself`. `conventions.md` was right and did not change.

### 2. The digits of 8c can go away again without a failing test (low)

- **What goes wrong, for whom:** when a caller gives `collection.designCount` to `%1$s` without `withPhoneDigits()`, a phone in Arabic shows 0 to 9 again, which is the fault that 8c repaired. The rule looks only at the text, not at the caller. Three of the changed places have a test, but "Collections" and "Add to collection" have none.
- **Where:** `feature/library/impl/src/commonMain/kotlin/dev/taiphuong/motif/feature/library/impl/collectionlist/CollectionListScreen.kt:154` and `addtocollection/AddToCollectionSheet.kt:100`.
- **Proof:** `withPhoneDigits()` taken out of `CollectionListScreen.kt`. All 147 tests of `:feature:library:impl` and all rules for texts pass.
- **How to fix it:** one Arabic case each in `CollectionListScreenTest` and `AddToCollectionSheetTest`. `ReviewDigitsTest.kt.txt` has both.
- **Fixed:** `CollectionListScreenTest` and `AddToCollectionSheetTest` have one case each for a phone in Arabic. Each fails when `withPhoneDigits()` is taken out of its screen.

### 3. The rule for nav keys fails for classes that are no nav key (low)

- **What goes wrong, for whom:** a class without a body, followed by a function that takes or returns a `NavKey`, is reported as a nav key in the wrong place. The pattern runs on from the class into the next function. A tap on a notification (Milestone 8) or a widget (Milestone 11) is likely to need such a file. The message then sends the developer the wrong way. No file of today has this shape.
- **Where:** `architecture-tests/src/test/kotlin/dev/taiphuong/motif/architecture/NavigationRulesTest.kt:14`, `navKeyDeclaration`.
- **Proof:** two planted files in `:shared` that compile:
  `internal data class TappedNotification(val designId: DesignId)`, an empty line, `internal fun startKey(tapped: TappedNotification?): NavKey = …`, and
  `internal data object PlantedStartPlace : PlantedPlace`, an empty line, `internal fun isStartPlace(key: NavKey): Boolean = …`.
  `every nav key is named as one and is in the api of a feature` fails: expected `[]`, actual `[PlantedStartPlace, TappedNotification]` (`planted-navigation-rules.xml`).
- **How to fix it:** let the pattern stop at an empty line, and add these two shapes to the test beside `SheetScenes`.
- **Fixed:** the pattern stops at the next `fun` and at the next line that starts a declaration, not at an empty line, because two declarations can also stand without one. Both shapes are in the test of the rule, and the rule passes with the two planted files of this review.

### 4. The rule against addresses and sharing misses the usual ways of SwiftUI and two of Android (low)

- **What goes wrong, for whom:** a developer adds a link or a share button, and no rule asks. `conventions.md` line 105 says that no file opens an address or shares a text and that `NetworkRulesTest` checks this. The known gaps name only `UIApplication.shared.open(address)`. The app has no such code today.
- **Where:** `architecture-tests/src/test/kotlin/dev/taiphuong/motif/architecture/NetworkRulesTest.kt:48`, `addressOrSharedText`.
- **Proof:** a planted Swift file with `Link("Help", destination: …)` and `ShareLink(item: "the prompt")`, and a planted Kotlin file in `:app` with `ACTION_SENDTO` and `ACTION_SEND_MULTIPLE`. `ACTION_SEND` does not match them, because the pattern asks for the end of the word. All `NetworkRulesTest` pass (`planted-Network-rules.xml`). The Swift file was only read by the rules, not compiled.
- **How to fix it:** `ACTION_SEND\w*` in place of `ACTION_SEND`, and `ShareLink`, `Link(` and `UIApplication.shared.open` for Swift files.
- **Fixed:** the rule finds every name that starts with `ACTION_SEND`, and in Swift files `Link(`, `ShareLink` and `UIApplication.shared.open`. It names both planted files of this review. `Link` counts in Swift files only, as a call, so a template can hold the word. The known gap about `UIApplication.shared.open` is gone. A link that is written as Markdown in a `Text` of SwiftUI is not found, and the known gaps say so.

### 5. The test screen can get into a release build with one edit in Feed (low)

- **What goes wrong, for whom:** `conventions.md` line 106 says "only a debug build shows it", and the test has the name `only a debug build shows the test screen`. The rule reads only the values that are passed on, not the place that uses them. The words of `project-overview.md`, "when a start file would show it", are right. The app is right today.
- **Where:** `feature/feed/impl/src/commonMain/kotlin/dev/taiphuong/motif/feature/feed/impl/FeedEntry.kt:35`, and `NavigationRulesTest.kt:26`.
- **Proof:** `if (showModelBenchmark || true)` planted there, as somebody may do for a trial. The rule passes, and so do all 47 tests of Feed and all 96 of `:shared` on the computer.
- **How to fix it:** the rule also asks for the line `onModelBenchmarkClick = if (showModelBenchmark) {`, and that no other screen opens `BenchmarkNavKey`. The other way is to say in `conventions.md` that the rule covers the start files only.
- **Fixed:** a new rule asks that the button in Feed depends on `showModelBenchmark` alone, and that only four files name `BenchmarkNavKey`. `|| true` planted in `FeedEntry.kt` fails it.

### 6. Three sentences in the docs are not true (low)

- **`conventions.md` line 119:** "The icon is … 1024 x 1024 and without transparency. `IosProjectRulesTest` checks all of this." The test never reads the icon. **Proof:** an icon of 512 x 512 with transparency planted, all `IosProjectRulesTest` pass (`planted-IosProject-rules.xml`). It touches the word "rules" of AC-37. **Fix:** move the sentence about the icon behind "checks all of this", or add the check.
- **`docs/project-overview.md` line 629:** "It ran only on simulators of the kinds iPhone 18 Pro, iPhone 17 and iPad Pro 13-inch (M5)." `review-part-7.md` line 57 says that the app also ran on an iPad Pro 11-inch simulator. **Fix:** name it too.
- **`docs/project-overview.md` line 645:** on Android "the whole numbers in the texts of all screens have the digits of the phone again". The description of three models is a fixed text with "4 GB" (`data/generation/models.json` lines 26, 37 and 48). So a card in Arabic holds both kinds of digits, "for phones with 4 GB of memory" and "needs ٤ GB of memory". Found by reading. **Fix:** name this exception beside the one of "Add to collection".
- **Fixed:** all three sentences are corrected. The one about the icon now says that no test checks its size and transparency.

## Not proven

1. **The digits on a phone in Arabic or Persian.** Tests on the computer show the texts, no device was used. One look at a phone or an emulator in that language would show it. The known gaps say so.
2. **The command for the iPhone build with the folder `build`.** In the probe it ran with another folder name. T-10 of the plan runs it as it is written.
3. **AC-1 to AC-6 and AC-33 to AC-35.** They need the final test, the security test and the phone. The docs say "comes with the final test" at these places and claim no result.

## Checked and fine

- **Rules that read no file:** all new rules get their files through `readAll`, which fails for an empty list. The new list of texts finds all 8 `strings.xml` files.
- **The rule for the start files:** `true` in either start file is found, and so is a longer condition on the same line.
- **`rememberKoinModules` and a nav key in a comment** of `NavKeys.ios.kt` are found.
- **What the next milestones need every day:** besides problem 3 nothing is forbidden that they need daily. Pictures that are shared into the app (Milestone 11) will name `ACTION_SEND` to read them, and the message then asks for the developer, which is right.
- **The icon:** 1024 x 1024, no transparency, in both build settings of the target, and on the home screen in the picture of step 10.
- **Pictures:** the 253 Android baselines are 100% renames of those at `ac61bdd`. No picture changed in this part. They were compared as files, not drawn again.
- **Numbers in the docs:** 265 and 327 seconds, 108 MB, 33 MB, 51 MB, 7 paths, "Free up 0.9 GB." and the end of the engine with `abort` are in the evidence of the probe.
- **AC-36:** the table has the commands for build and start, tests, pictures and flows on iOS. **AC-37:** each of the Milestones 6 to 13 has its line.
- **`preferences.md`** has exactly the approved words, and AC-1 has its new ones.
- **Known gaps:** the missing icon, the digits and the full phone of part 7 are no longer listed as open.

## Older than this part

- In Russian and similar languages the dialog says "It also leaves its collection." for 21 collections, because that language counts 21 as "one". By reading. It was the same in Milestone 4.
- `project-overview.md` says that the network rules leave out only the folders `docs` and `engine`. They leave out `cipher` too.

## Not checked

- The full `./gradlew check`, the pictures, the flows, the release builds and lint: the tester does that.
- Any phone, emulator or simulator, and every task for iOS, so also whether the project still builds with Xcode. This review used none.
