# Milestone 1, part 6: app font plan

Status: Approved

Asked for by the developer on 23 December 2026: "add the plan to add google sans fonts into the project". Approved by the developer on 23 December 2026 as written: the app's own text only, and one font file of 3.9 MB that is downloaded and stored in the repository.

Part 6 of `parts.md`. It completes AC-32 and AC-34. AC-33 (a design takes no text style from the app theme) is built in part 4.

## Approach

- One variable font file, Google Sans Flex, goes into `res/font` of `:core:designsystem`. One file holds every weight.
- `MotifTheme` passes a `Typography` whose 15 text styles use that font. No screen changes its own code, because every screen already takes its text styles from `MaterialTheme`.
- The font is inside the app. The app keeps working offline and still asks for no `INTERNET` permission.
- Designs do not change. A template's `font` token stays the system's sans, serif or mono family.
- It is built before the proof part, so the size screenshots of AC-19 are recorded once, with the final font.

Paths below use `K` for `src/main/kotlin/dev/taiphuong/motif` and `T` for `src/test/kotlin/dev/taiphuong/motif`.

## Architecture

```mermaid
flowchart TD
    features[":feature:feed:impl, :feature:detail:impl,<br/>:feature:benchmark:impl<br/>changed: screenshot baselines only"]
    ds[":core:designsystem<br/>CHANGED: MotifTheme passes MotifTypography<br/>NEW: Type.kt"]
    font[("res/font/google_sans_flex.ttf<br/>NEW: 3.9 MB, weights 1 to 1000")]
    license[["licenses/GoogleSansFlex-OFL.txt<br/>NEW"]]
    render[":core:render<br/>not changed: templates keep<br/>the system font families"]
    arch[":architecture-tests<br/>NEW: only the design system and<br/>the renderer name a font family"]

    features --> ds
    ds --> font
    ds --- license
    features --> render
    arch -. "checks" .-> features
```

## Main flow

```mermaid
sequenceDiagram
    participant Screen as App screen (Feed, Detail, benchmark)
    participant Theme as MotifTheme
    participant Material as MaterialTheme
    participant Text as Text
    participant Res as res/font/google_sans_flex.ttf
    participant Design as DesignView (a template)

    Theme->>Material: MaterialTheme(colorScheme, typography = MotifTypography)
    Screen->>Text: Text(style = typography.titleLarge)
    Text->>Res: load the file once, set the weight axis to the style's weight
    Res-->>Text: glyphs at weight 400, 500, 600 or 700
    Text-->>Screen: text in Google Sans Flex

    Screen->>Design: DesignView(recipe)
    Note over Design: Since part 4, DesignView resets the text style,<br/>so a template never sees the app font.
    Design-->>Screen: text in the recipe's own family (sans, serif or mono)

    alt the weight axis is not applied (old renderer, test environment)
        Res-->>Text: every weight looks like regular
        Note over Text,Res: T-2 fails on the computer, and the phone screenshot<br/>of step 4 shows it. The fix is one static file per weight.
    end
```

## Data and API

`:core:designsystem`, new file `Type.kt`:

```kotlin
internal val GoogleSansFlex: FontFamily   // one Font(R.font.google_sans_flex, weight) entry for W400, W500, W600 and W700
internal val MotifTypography: Typography  // Material 3's default sizes, every style with fontFamily = GoogleSansFlex
```

`MotifTheme` keeps its signature and adds `typography = MotifTypography` to its `MaterialTheme` call.

The font file, read on 23 December 2026:

| | |
|---|---|
| Source | `github.com/google/fonts`, folder `ofl/googlesansflex` |
| File | `GoogleSansFlex[ROND,opsz,slnt,wdth,wght].ttf`, saved as `google_sans_flex.ttf` because a resource name allows only lower case letters, digits and `_` |
| Size and version | 3,910,784 bytes, version 5.000 |
| License | SIL Open Font License 1.1, no Reserved Font Name. The license text is `OFL.txt` in the same folder, 4,488 bytes |
| Axes | weight 1 to 1000, width 25 to 151, slant -10 to 0, optical size 1 to 144, roundness 0 to 100 |
| Subsets | Latin, Latin Extended, Vietnamese, symbols, math and a few others |

## Behavior

- **Weights.** Material 3's default styles use 400 and 500. The app also uses semi-bold and bold in a few places, so the family has entries for 400, 500, 600 and 700. Each entry points at the same file and sets the weight axis.
- **Other axes.** Width, slant and roundness stay at the font's defaults. Nothing in the app asks for italic text.
- **Sizes.** Font sizes, line heights and letter spacing stay Material 3's defaults. Only the family changes.
- **Large text.** At 200% font size the screens must still show every text in full. Letter widths differ from the old font, so every re-recorded baseline is opened and checked.
- **Designs.** A template's text keeps the recipe's family. The play and pause signs in `music_card_03` are drawn with the system's symbols, as before.
- **License.** `OFL.txt` is stored unchanged as `core/designsystem/licenses/GoogleSansFlex-OFL.txt`. The font file is not edited, so the copyright notice inside it stays too.
- **Names.** The app does not use "Google" or "Google Sans" in its own name or texts. `TRADEMARKS.md` of the font only limits that.

## Steps

- [x] 1. The font file and its license (AC-34)
      Files: `core/designsystem/src/main/res/font/google_sans_flex.ttf` (new, downloaded), `core/designsystem/licenses/GoogleSansFlex-OFL.txt` (new, downloaded)
      Check: the file is 3,910,784 bytes and `file` reports a TrueType font. The license starts with "Copyright 2015 The Google Sans Flex Authors". `./gradlew :core:designsystem:assembleDebug`
- [x] 2. The typography, and proof that the font and its weights are drawn (AC-32)
      Files: `core/designsystem/K/core/designsystem/Type.kt` (new), `MotifTheme.kt` (change), `core/designsystem/build.gradle.kts` (change: `motif.android.screenshot`), `core/designsystem/src/test/resources/robolectric.properties` (new), `core/designsystem/T/core/designsystem/MotifTypographyTest.kt` (new), `TypeSpecimenScreenshotTest.kt` (new), baselines in `core/designsystem/src/test/screenshots/` (new)
      Check: `./gradlew :core:designsystem:test`, then open the specimen image
- [x] 3. New baselines for every screen (AC-32)
      Files: screenshot baselines of `:feature:feed:impl`, `:feature:detail:impl` and `:feature:benchmark:impl` (change). Baselines of `:core:render` must not change
      Check: `./gradlew recordRoborazziDebug`, open every changed image, then `./gradlew verifyRoborazziDebug`
- [ ] 4. The phone (AC-32)
      Files: none
      Check: Feed and Detail on the vivo in light and dark mode. `aapt2 dump permissions` on the debug APK lists no `INTERNET`
- [ ] 5. The rule and the docs (AC-34)
      Files: `architecture-tests/T/architecture/TypographyRulesTest.kt` (new), `docs/project-overview.md` (change: the font, its version, source, license and SHA-256), `.claude/rules/conventions.md` (change: the Theme line names the typography), `docs/motif.md` (change: section 8 names the app font)
      Check: `./gradlew check`

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-32 | unit | Every one of the 15 styles of `MotifTypography` uses `GoogleSansFlex`, and its size and line height equal Material 3's default | `core/designsystem/T/core/designsystem/MotifTypographyTest.kt` |
| T-2 | AC-32 | UI | Given the same text measured in the default font and in `GoogleSansFlex` at weights 400 and 700, then the three widths differ. This proves the file is loaded and the weight axis is applied | same |
| T-3 | AC-32 | screenshot | A specimen with a sentence, digits and the four weights, in light and dark mode. The builder opens it: the letters are Google Sans Flex and the four weights look different | `core/designsystem/T/core/designsystem/TypeSpecimenScreenshotTest.kt` |
| T-4 | AC-32 | screenshot | Every existing baseline of Feed, Detail and the benchmark screen is recorded again. The builder opens each: no text is cut off or overlapping. The baselines of `:core:render` are unchanged | existing screenshot tests |
| T-5 | AC-32 | manual, phone | Feed and Detail on the vivo, in light and dark mode, show the new font | `adb` screenshots |
| T-6 | AC-32 | build | The debug APK lists no `INTERNET` permission, and no Gradle file names Google Play services | `aapt2`, search |
| T-7 | AC-34 | build | The license file exists beside the font, and `docs/project-overview.md` holds the font's version, source and SHA-256 | search |
| T-8 | AC-32 | architecture | Only `core.designsystem` and `core.render` import `androidx.compose.ui.text.font.FontFamily` | `architecture-tests/T/architecture/TypographyRulesTest.kt` |
| T-9 | all | build | `./gradlew check` passes, and the APK's size change is written in the report | |

## Decisions to check

1. **The font is for the app's own text only.** Designs keep the system's families. A design's prompt says "a clean sans-serif font", and the Compose export of Milestone 8 writes `FontFamily.SansSerif`, so a bundled font inside designs would have to travel with every export. Say so if you also want designs drawn in Google Sans: that changes the templates, the token wording and the brief.
2. **Google Sans Flex, not Google Sans.** Flex is one file of 3.9 MB. Google Sans is two files of 5 MB each, upright and italic. Flex is the family current Android uses.
3. **No Google Sans Code.** The app shows hex values and a prompt, but no code. It is two files of 0.13 MB each if you want numbers or the prompt in it.
4. **The file is inside the app**, not fetched through Google Play services. The app has no `INTERNET` permission.
5. **Four weights, other axes at their defaults.** Roundness and width could give the app a softer look later. They are not used now.
6. **The license sits beside the font in the repository.** There is no licenses screen in the app. That is enough while the app is not given to others. A licenses screen is needed before it is.
7. **Built before the proof part**, as its own pull request.

## Needs approval

- **Downloading two files** from `raw.githubusercontent.com/google/fonts/main/ofl/googlesansflex/`: `GoogleSansFlex[ROND,opsz,slnt,wdth,wght].ttf` (3,910,784 bytes) and `OFL.txt` (4,488 bytes).
- **A new binary asset of 3.9 MB** in the repository and in the APK. It stays in the git history.
- `motif.android.screenshot` joins `:core:designsystem`. The plugin already exists.

## Risks

| Risk | What we do |
|---|---|
| Robolectric may not apply the weight axis, so T-2 fails on the computer although the phone is right | The phone screenshot of step 4 decides. If only the test environment is wrong, T-2 keeps the "font is loaded" half and the report says so |
| The weight axis is not applied on the phone either | Use one static file per weight instead of the variable file. That changes step 1 and needs the developer's yes, because it is other files |
| Letters are wider or narrower than before, and a row wraps or is cut | Every re-recorded baseline is opened. The 200% font size screenshots of the proof part come after this part |
| The Google Fonts FAQ entry about Google Sans was not read, because the page did not load | The license file and the trademark note in the font's own folder were read, and they allow this use. This is a plain reading, not legal advice |
| The file on `main` changes after today | The report records the SHA-256 of the downloaded file, and the size is checked against 3,910,784 bytes |

## Changes to the plan

- **The license's first line.** The plan expected "Copyright 2022 The Google Sans Flex Project Authors". The downloaded file, with the exact size the plan names, starts with "Copyright 2015 The Google Sans Flex Authors". It is the SIL Open Font License 1.1 with no Reserved Font Name. The check of step 1 is corrected.
- **One screen did change its code.** The plan says no screen does. The "Model benchmark" screen showed the `adb push` command in `FontFamily.Monospace`, which breaks AC-32 and the rule of T-8. The command now uses `typography.bodySmall`. It only shows when the model file is missing, and no baseline covers that state.
- **T-2 compares all four weights**, not only 400 and 700. It failed once with a system font and once with the weight axis left out, so it proves both. Robolectric applies the weight axis, so that risk is closed.
- **`Typography(fontFamily = GoogleSansFlex)`** sets the family on every style in one call, the emphasized styles included.
- **Step 4 is open.** The phone check is part of the final test. The emulator shows the new font in light and dark mode, and `aapt2` lists no `INTERNET` permission.
- **APK size.** The debug APK grows by 1.8 MB, not 3.9 MB, because the APK compresses the font.
- **Not from this part: `verifyRoborazziDebug` sometimes fails** on `colorEditorLight` and `colorEditorDark`. The commit before this part does the same, in 2 of 8 runs. The pictures differ by at most 5 of 255 color levels, only in the "Primary" row that the test taps. The likely cause is the fading tap ripple. The test is from part 5 and was not changed here.
