# Milestone 5, part 7: review

28 December 2026, commit `04150b32` of `milestone-5/7j-docs`, compared with `4f0223d6`, the state before the part.

The change: Settings, "AI models", "Choose a model" and the test screen are shared code, and both apps start with the same `MotifApp`. New behavior is on iOS only: these screens, and a free-space check that also counts the cache of the engine.

The outputs of this review are in `evidence/part-7/review/`. The folder is not in git, so the numbers that matter are here.

## Verdict

**Ready after the two fixes.** Both problems are fixed in pull request 7k. The review approves nothing.

Before the fixes it was: not ready, two proven problems are open, both of low severity. One is a small change of the text on Android phones of some languages, the other is a gap in an architecture rule. No screen of the iOS app failed in this review.

## Safe because

**For the Android app the moved code is the same code, and only the way a text gets its numbers is new.** It held, with one exception, which is problem 1 and is fixed.

- **Ran it:** the 253 Android pictures at both commits are the same 253 blobs (sorted SHA lists are equal). They were compared as files, not drawn again.
- **Ran it:** leaving the test screen works as before on Android: a turn of the phone does not stop a run, the Home button does, and the screen stays on only during a run (3 temporary tests, all pass, `leave-app-android-passes.xml`).
- **Read it:** Settings has 184 `@Test` before and after, the test screen 35, `:app` 10, `:shared` 96. The ViewModel tests changed only names and the main dispatcher, no assertion. The nav keys, the `api` modules, the manifest, the keep rules, the version catalog, the Xcode project and the tables did not change.
- **It did not hold** for a text with two numbers on a phone whose language has its own digits, until the fix of problem 1. **Ran it.**

## Problems

### 1. On Android a text can show two kinds of digits (low)

- **What goes wrong, for whom:** a user with an Android phone in Arabic (Egypt) or Persian sees "٢٫٥ GB · needs 8 GB of memory" on each model card. Before this part both numbers had the digits of the phone. "40 MB of ٢٫٥ GB" during a download has the same mix. German and English are fine.
- **Where:** `core/designsystem/src/androidMain/kotlin/dev/taiphuong/motif/core/designsystem/Decimals.android.kt:5` writes in the language of the phone. Compose resources fill `%1$d` and `%2$d` always with 0 to 9. The two meet in `sizeAndMemoryText` and `savedText` of `feature/settings/impl/src/commonMain/kotlin/dev/taiphuong/motif/feature/settings/impl/aimodels/ModelTexts.kt`. The texts of the test screen mix the same two ways, by reading.
- **Breaks:** "Android: nothing changes for the user" in the plan. No acceptance criterion.
- **Failing test:** `ModelTextsTest`, `both numbers of a model have the digits of the phone`, in `feature/settings/impl/src/androidHostTest/kotlin/dev/taiphuong/motif/feature/settings/impl/aimodels/`.
  Run: `./gradlew :feature:settings:impl:testAndroidHostTest --rerun --tests "*ModelTextsTest*"`
- **Expected and actual:** `٢٫٥ GB · needs ٨ GB of memory`, actual `٢٫٥ GB · needs 8 GB of memory`. 12 tests, 1 failed (`model-texts-fails.xml`). The same check on the code of `4f0223d6` passes (`model-texts-before-part-7.xml`).
- **How to fix it:** write the whole numbers of these texts in the language of the phone too, and give them to `%s`. The other way is one kind of digits everywhere: `withDecimals` keeps the comma but writes 0 to 9. Then the expected text of the test changes too, which is a decision.
- **Fixed:** `withPhoneDigits` writes every whole number in the texts of Settings and of the test screen. `both numbers of a model have the digits of the phone` passes now, unchanged.

### 2. No rule finds a screen in the Android app (low)

- **What goes wrong, for whom:** a developer puts a new screen into `:app`. All rules pass, and the iOS app does not have the screen. Since this part `:app` holds no screen, so the rule can now cover it. Nothing is wrong in the app today.
- **Where:** `architecture-tests/src/test/kotlin/dev/taiphuong/motif/architecture/SharedCodeRulesTest.kt:20`. `platformSource` reads only `src/androidMain` and `src/iosMain`, and `sharedSource` in line 12 leaves `app/` out.
- **Criterion:** AC-9, "An architecture rule fails when a screen, a ViewModel, a use case or a domain model is outside the shared source set."
- **Proof:** `PlantedScreen.kt`, a composable function `PlantedScreen`, and `PlantedViewModel.kt` in `app/src/main/`. Of 155 rules only `DefinitionRulesTest` failed, and only for the ViewModel, because it had no Koin definition (`planted-in-app-all-rules.txt`). Nothing named the screen. Both files are out again.
- **Failing test:** `SharedCodeRulesTest`, `the rule for screens and ViewModels also reads the Android app`.
  Run: `./gradlew :architecture-tests:test --rerun --tests "*SharedCodeRulesTest*"`
- **Expected and actual:** the rule reads `app/src/main/…/PlantedScreen.kt`, actual: it does not. 16 tests, 1 failed (`shared-code-rules-fails.xml`).
- **How to fix it:** let `platformSource` also match `app/src/main/`. `KeepSplashScreen()` in `MainActivity.kt` then matches the name too and needs another name or an exception.
- **Fixed:** the rule reads `app/src/main/` too, and the function is now `KeepSplashVisible()`. `the rule for screens and ViewModels also reads the Android app` passes now. It plants a screen and a ViewModel in `:app`, and the rule finds both.

## Not proven

1. **An iPhone that is almost full.** The check counts the file once more (`DownloadSpaceTest`, `GenerationDataModuleTest`), but nobody saw the card say "Not enough space" on iOS, or what the engine does without room. A small disk image as the place of the files would show it.
2. **The swipe from the left edge goes back on iOS.** In a Maestro flow it did nothing on the test screen, and also nothing in Detail, which is older than this part. It can be the flow and not the app. A hand on a simulator would show it. The Back button works on every screen. `flows.md` and step 17 of the plan of part 5 say that Maestro can't make this swipe, and it was tried by hand in part 5.
3. **A real download on the final code.** This review used no network. The tester does it (T-15).

## Checked and fine

On an iPhone 18 Pro and an iPad Pro 11-inch simulator, both made for this review and deleted:

- **End of the app during the check of a file (AC-28):** a complete `.part` file of Qwen3 0.6B, "Continue", then the app was stopped at once. After the next start the check went on by itself, and the card said "In use".
- **A damaged file (AC-28):** one changed byte in 343 MB gives "The file was damaged and was removed.", with Retry, and no file is left.
- **Delete:** the model file and its cache of 339 MB are gone.
- **Leaving the app in a run:** Home and back shows "Cancelled. Nothing was saved." The screen timer is off in the run (`idleTimerDisabled` 1), and on again after it was cancelled, and after Back in a run (0).
- **Mode (AC-21):** Dark and Light and back to System, with a light and a dark system, change the look and the icons of the status bar at once. A change of the system from outside is followed. No "Dynamic".
- **iPad:** "Choose a model", Settings, Appearance, "AI models" and the test screen in portrait or landscape. Back from Settings leads to the open design.

With a run on the computer:

- **`IosGraphTest` really builds:** without the definition of `DownloadModel` it fails at `AiModelsViewModel`, and so does `MotifGraphTest`. With it `IosGraphTest` and `NavKeysTest` pass. The planted change is undone.
- **German numbers:** "2,5 GB" stays on Android.
- **iOS pictures:** 253, each with a twin. 12 of the 58 of Settings were looked at beside their twins: the same texts and colors, no "Dynamic". Two pairs are the same file (`aiModels` and `width412` of "AI models"), because they draw the same state at the same size.
- **Format:** `./gradlew spotlessCheck` passes with the two new tests.

By reading:

- **The flow `appearance.yaml`** lost no check on Android.
- **The rules of step 12** read all production code, and the rule for Swift log lines is still there.

## Not checked

- The full `./gradlew check`, all pictures against their baselines, all flows and the release build of both apps: the tester does that next.
- The connection, the log and the release build of the test screen: the security tester.
- A real iPhone, an Android phone or an emulator. This review started none.

## Questions for the developer

1. Problem 1: fix it, or accept it? The texts of the app are English only. When it is accepted, its test is removed and the decision is written here.
   **Answer:** fixed, because the plan says that nothing changes for the user of Android.
2. Problem 2: extend the rule to `:app`, or change the words of AC-9 so that `:app` is an exception?
   **Answer:** fixed, because AC-9 asks for the rule.
