# Milestone 12, part 2: colors, type and shapes, plan

Status: Approved on 2 January 2027. Pull request 1 is being built, pull request 2 waits for #446

Issue #471. Every screen gets the look "Light Table" at once, in the arrangement of today. A small pull request that nobody sees comes first.

## Criteria

AC-1 to AC-7 of #471, all with the second pull request.

## Approach

- **`:core:designsystem` owns the look.** `ThemeColors` holds the nine values and the error color, and one function spreads them over Material's roles. Dialogs, sheets and the date picker follow by themselves.
- **Screens call Motif's buttons, chips, switch, fields, menus and messages,** no longer Material's. So look, press and haptics have one place.
- **Designs read only `DesignTokens`,** so they stay.

What lost:

- Own colors beside Material's: dialogs and the date picker would stay old.
- One press for everything through `LocalIndication`: Material's buttons call `ripple()` themselves.

**Tried** on 2 January 2027 in a copy of the project: Android drawn on the computer, iOS only compiled. Patches and scripts: `evidence/part-2/trial/`.

- **The steps work.** Each compiles. At the end all Android tests pass, and one rule asks for iOS pictures.
- **The first pull request** changes none of 792 Android pictures.
- **Designs stay.** Of 100 Android pictures of `:core:render`, 62 are the same to the byte, and 38 differ by at most 2 of 255, as noise does.
- **One leak:** the name beside the design of the day takes font and spacing from the app's theme. Step 1 ends it.
- **Each font weight costs** 17 to 20 ms at start, nearly all for unpacking the font. Today 5 are loaded, then 11.

## Signatures

```kotlin
// theme/, internal
data class ThemeColors(page, card, fill, fill2, ink, ink2, accent, onAccent, strong, error)
fun ThemeColors.toColorScheme(): ColorScheme
object CalmMotion : MotionScheme               // standard(), damping 1, stiffness 1000, 700, 300
// button/, all with modifier and enabled
MainButton, SoftButton, QuietButton, RoundButton, QuietIconButton (onClick, content)
SaveButton(isSaved, onSavedChange, cookieSize), FloatingButton(label, icon, onClick), MotifSwitch(isOn, onChange)
Modifier.pressScale(interactionSource, pressedScale = 0.97f)
HapticFeedback.answerSave(isSaved), answerSwitch(isOn), answerStep()
// component/
MotifTextField(value, onValueChange, label, note, isError), PanelCard(content), CheckBox(isChecked), CheckMark()
PageTitle(text), PageTitleBar(title, scrollBehavior, actions), EmptyState(title, text, button)
MessageHost(hostState), MotifMenu(isOpen, onClose, lines), MenuLine(text, onClick, icon)
MotifProgressBar(fraction), MotifBusyProgressBar()
// text/
TextStyle.withEvenDigits()
```

## Behavior

**Roles** beyond section 1 of the design system: `onPrimary` is card, `errorContainer` is fill, `surfaceTint` is page. `surfaceBright` and `inverseSurface` are the ground of round buttons and messages: card in light, fill in dark.

**Where Material's default is wrong** (read in its source), and the one place that corrects it:

- Switch, progress and cursor would be ink, not strong: `MotifSwitch`, `Progress`, `fieldColors()` in `MotifTextField`.
- The slider would be a thin line: `EdgeSafeSlider`. A selected chip would be fill: `ChoiceChips`.
- Menus and messages would have the wrong text style: `Menu`, `MessageHost`.
- The top bar would become card while scrolling: `pageBarColors()`.
- The selected place in the bar would be lost on card: `MotifNavigation`.
- The handle of a sheet would be too dark, the page behind too light: `SheetScenes`.

Right by themselves: buttons, dialogs, date picker, rail. Badges and tooltips aren't used.

**Selected:** a chip is ink. A choice of 2 to 4 is a raised card on a track. A theme, model or icon has a ring of ink and a check.

**Type:** `displaySmall` is the large title, `headlineLarge` first start, `headlineMedium` sheet, `headlineSmall` dialog, `titleLarge` bar, `titleMedium` section, `titleSmall` cell name, `bodyLarge` to `bodySmall` 16, 15 and 13, `labelLarge` button, `labelMedium` navigation. The font is variable, so 680 or 655 are plain numbers. 11 weights in four optical sizes (12, 16, 20, 30) are loaded. "Request" waits for part 5. Digits have one width only where a number changes, because they widen every space by 38%. iOS keeps 3.9 MB for each weight, so 43 MB instead of 31 (read in the source).

**Text at 200%:** large titles grow by a third, `FittingTitle` shrinks a word that doesn't fit, rows grow. Tightest: title of Customize, tracks with three choices, tiles in Create.

**Contrast** was computed for every used pair. Failures are in decisions 1 and 2. Strong is never a text (4.24 on fill). Exempt as in WCAG: what can't be used, and hairlines and grounds (1.1 to 1.5), because a text says the same.

**Press:** each Motif button owns its `interactionSource`, so no call gets a new parameter. Rows, menu lines and places in the bar keep only the ripple.

**Haptics:** saving confirms, removing is silent. Lock and switch toggle, a slider ticks once for each step. No permission is needed. Without a motor, or with touch feedback off, nothing happens. Android before 14 uses similar older effects, iOS has its own for each (read in the source).

**Motion:** every animation already takes its spring from `MaterialTheme.motionScheme`, so `CalmMotion` calms all. Only the cookie overshoots. The hop of "Energy" in the first start goes. Menus and messages keep Material's fade and scale, because it has no setting for the 8 dp of section 7. With reduced motion Compose ends each animation at once on both systems (tried for Android), and the press keeps its scale.

**Outside the screens** nothing changes. Notifications, launch screens and `strings.xml` name no color, status bar icons follow the mode. App icons and the lime page "Make a widget in Motif" in Swift stay as Motif's sign.

**What goes away:**

- **Color clouds,** now page color: `CreateScreen`, `FeedScreen`, `ReelPage`, `LastPagePreview`, `LibraryScaffold`, `CollectionScreen`, `PracticeScreen`, `ScaffoldWithClouds`.
- **Word badges,** now `PageTitle`: `CreateScreen`, `FeedScreen`, `LibraryScaffold`, `WelcomeStep`, `EmptyPractice`, `GuessParts`, `ResultParts`.
- **Sticker tiles,** now the icon alone in ink: `PickCard`, `ChoiceCard`, `TilePicture`, `ThemesStep`, `TasteRow`, `EmptyPractice`, `ModelCard`, `AppIconList`, `ChooseModelScreen`, `SettingsContent`.
- **Shape loader,** now `MotifBusyProgressBar`: `BenchmarkScreen`, `WishTile`, `FeedScreen`, `FeedFooter`, `YourTasteStep`, `ModelList`.
- **Wavy lines,** now straight: `LoadMoreFooter`, `ModelProgress`, `RequestPanel`, `RemixPanel`, `GuessBox`, `ScoreCard`.
- **Cookies that don't mean "saved":** headings of panels and `ModelCard` (now nothing), `StepDots` (dots), `PreviewTile` and checks in `PickCard` and `AppIconList` (ring and check), `LockButton`, `SwatchButton`, settings and "expand" button (round or plain).

**Each screen:**

| Screen | Now, beside colors and type | Waits for |
|---|---|---|
| Feed | Round settings button, chips without outline, cell with a hairline | Light, cell, header, bar, loading: 3 |
| Reel, its last page | Cookie, ghost, calm page | Opening: 4 |
| Customize | Panels as cards, track, sliders as blocks, lock | Tabs: 6 |
| Prompt sheet | Marked phrases, soft buttons | Sheet in place of panel: 6 |
| Create, choosers | Tiles with plain icons, result as a card | One box with chips: 5 |
| Library, collections, History, "Add to collection" | Track, chips, one empty state | Cells: 3, piles: 7 |
| Practice | Chips for details, straight score | Three steps: 7 |
| Settings, Appearance, AI models, Choose a model, Tastes | Plain icons, rings, round "Recommended" | Arrangement: 8 |
| First start, "Start over" | Dots, calm page | Arrangement: 8 |
| Sheets for widgets, weather, design of the day | Field, buttons, cities as a card | Arrangement: 8 |
| Database error | Ghost, button in ink | Arrangement: 8 |
| Dialogs, menus, messages | Finished | Glass of messages: 3 |
| Tablet | Rail in page color, ghost in the empty pane | Ring: 3 |
| Benchmark | Line, buttons | Nothing |

## Steps

### Pull request 1: screens call Motif's components

Branch `milestone-12/2a-shared-components`. The components still draw today's look, so later only looks change there, not calls. **It starts before #446 is merged:** none of its files is among the 150 of #446.

- [x] 1. `:core:designsystem`, 8 new: `button/` `Buttons`, `SaveButton` (replaces three copies) and, moved from `component/`, `BackButton`, `ChoiceButtons`, `ChoiceChips`, `SwatchButton`. `component/` `Menu`, `MessageHost`. Changed: `SettingsTopBar`, `strings.xml`. `app/build.gradle.kts`: `noCompress += "ttf"` (decision 4). Check: `:core:designsystem:testAndroidHostTest`
- [x] 2. The calls, 58 changed. Check: `verifyRoborazziDebug`, and once `verifyRoborazziIosSimulatorArm64`. No picture changes, none is recorded
  - `core/ui`: `DesignCellMenu`, `DesignGridCell`, `RemoveFromSavedDialog`, `strings.xml`. `shared`: `DatabaseErrorContent`. `benchmark`: `BenchmarkScreen`. `widget`: `WidgetSheet`
  - `create`: `Chooser`, `DoneBanner`, `RequestBox`, `RequestPanel`
  - `detail`: `DetailScreen`, `DetailTopBar`, `KeepChangesDialog`, `ColorPicker`, `BlocksPanel`, `ControlPanels`, `CodePanel`, `CopyButton`, `PromptPanel`, `RemixPanel`, `Stage`, `ReelScreen`, `ReelBar`, `strings.xml`
  - `feed`: `FeedScreen`, `FeedFooter`, `FeedProblem`, `LoadMoreFooter`, `TypeBar`
  - `library`: `CollectionScreen`, `CollectionTopBar`, `CollectionNameDialog`, `LibraryViewSwitch`, `HistoryScreen`, `LibraryScreen`
  - `onboarding`: `OnboardingScreen`, `ChangeTasteScreen`, `ScaffoldWithClouds`, `StepFrame`, `TasteLine`, `StartOverScreen`, `WelcomeStep`, `YourTasteStep`, `TastesScreen`, `TasteButtons`, `TasteQuestions`
  - `practice`: `PracticeScreen`, `GuessBox`, `GuessParts`, `ResultParts`
  - `settings`: `AiModelsScreen`, `ModelButtons`, `ModelQuestions`, `AppearanceScreen`, `ThemeList`, `ChooseModelScreen`, `SettingsContent`

### Pull request 2: the new look

Branch `milestone-12/2-colors-type-shapes`, after #446. 139 files: 14 new, 114 changed, 11 deleted. Check of steps 1 to 6: `:app:compileDebugKotlin` and the tests of the changed modules without pictures. In step 2 the old shapes, loader and wavy line move into one file, `OldLook.kt`. **This lists what is still old,** 58 files before step 1:

`git grep -lE "Clouds|Badge|Sticker|LoadingIndicator|isWaving|circleToCookie" -- feature shared core/ui core/designsystem`

- [ ] 1. Theme, 13 (AC-1, 2, 3, 6). New: `ThemeColors`, `Shapes`, `CalmMotion`. Changed: `ColorSchemes` (three files), `MotifTheme`, `Type`, and `DesignOfTheDayPage` in `core/render`. Deleted: `LimeSodaColors`, `BubblegumColors`, `TangerineColors`, `BlueberryColors`
- [ ] 2. Components, 34 (AC-1, 4, 5, 6). New: `FloatingButton`, `Haptics`, `MotifSwitch`, `Press`, `CheckMark`, `EmptyState`, `MotifTextField`, `PageTitle`, `PanelCard`, `Progress`, `EvenDigits`. Changed: `BackButton`, `Buttons`, `ChoiceButtons`, `ChoiceChips`, `SaveButton`, `SwatchButton`, `ExperimentalMaterial`, `FittingTitle`, `Menu`, `MessageHost`, `PickCard`, `SettingsRow`, `SettingsSwitchRow`, `SettingsTopBar`, `EdgeSafeSlider`. `core/ui`: `DesignCellMenu`, `DesignGridCell`, `RemoveFromSavedDialog`, `TasteNames`. Calls with changed parameters: `SettingsContent`, `LoadMoreFooter`, `ReelBar`, `TasteRow`, and one line in `RemixPanel`
- [ ] 3. Feed, Library, shell, 18. `FeedScreen`, `FeedFooter`, `FeedProblem`, `LastPageContent`, `LastPagePreview`, `AddToCollectionScreen`, `CollectionScreen`, `CollectionTopBar`, `CollectionListScreen`, `CollectionNameDialog`, `LibraryScaffold`, `HistoryScreen`, `LibraryScreen`, `MotifNavigation`, `SheetScenes`, `PickADesign`, `DatabaseErrorContent`. Deleted: `EmptyState` of `library`
- [ ] 4. Detail, 23. `DetailScreen`, `TokenLabels`, `DetailTopBar`, `KeepChangesDialog`, `NotFound`, `ShuffleButton`, `ColorPicker`, `ColorRow`, `BlocksPanel`, `ControlPanels`, `LabeledValue`, `LockButton`, `Panel`, `TemplatePanel`, `CopyButton`, `LeftOpenPanel`, `PromptPanel`, `PromptText`, `RemixPanel`, `VersionRow`, `Stage`, `PromptScreen`, `ReelPage`
- [ ] 5. Create and Practice, 18. `CreateScreen`, `Wish`, `ChoiceCard`, `Chooser`, `DoneBanner`, `Examples`, `RequestBox`, `RequestPanel`, `TilePicture`, `WishTile`, `WishTiles`, `PracticeScreen`, `DetailsCard`, `EmptyPractice`, `GuessBox`, `GuessParts`, `ResultParts`, `ScoreCard`
- [ ] 6. First start, Settings, widget sheets, benchmark, 28. `SampleCard`, `StepDots`, `StepFrame`, `StepTitle`, `TasteLine`, `FeelStep`, `StepOptions`, `ThemesStep`, `WelcomeStep`, `YourTasteStep`, `TasteButtons`, `TasteQuestions`, `ModelButtons`, `ModelCard`, `ModelList`, `ModelProgress`, `ModelQuestions`, `AppIconList`, `GroupHeading`, `PreviewTile`, `ChooseModelScreen`, `AddWidgetScreen`, `ByHandSteps`, `DesignOfTheDayScreen`, `BenchmarkScreen`, and from #446 `WeatherForm`, `WeatherCredit`. Deleted: `ScaffoldWithClouds`
- [ ] 7. The old, 5 deleted: `ColorClouds`, `IconSticker`, `StickerToggleButton`, `TitleBadge`, `ThemeSticker`. Also `OldLook.kt`. The compiler names leftovers. Add the rule of T-7. Record the pictures
- [ ] 8. Docs: in `design-system.md` text on ink is card, the values of decisions 1 and 3, and digits as above. In `conventions.md` the line "Shared components" names the rule of T-7

**Pictures.** With #446 there are 807 for Android and 794 for iOS. The 199 of `:core:render` must not change, about 1,400 do.

Recording takes 1.5 minutes for Android and about 14 for iOS. `evidence/part-2/trial/scripts/Pictures.java compare` sorts them into same, noise, size and changed, and `git restore` puts the noise back. Each changed one is looked at once, in sheets of 24 beside the old one (`Pictures.java sheet`). Add them by name, because Gradle's cache can bring back old ones. A later fix records only its own: `:<module>:testAndroidHostTest --tests "*X*" -Proborazzi.test.record=true --rerun`, on iOS `iosSimulatorArm64Test`.

The repository (1.1 GB) grows by about 75 MB for Android and 105 MB for iOS (assumed).

## Test cases

| ID | Covers | Level | Given, when, then | File |
|---|---|---|---|---|
| T-1 | AC-1, 2 | Unit | Each used pair of text or mark and ground, also pressed, in all themes and modes: 4.5 or 3. Dynamic as a gray wallpaper, because each tone has the same contrast in every hue. No role has a color of its own | `ThemeColorsTest` (new) |
| T-2 | AC-1, 3, 4 | Pictures, both systems | Every component in every state, light and dark | `ComponentSheetScreenshotTest` (new) |
| T-3 | AC-3 | Unit | Size, line, weight and spacing of each style. A large title grows by a third. The optical size follows the text | `MotifTypographyTest` |
| T-4 | AC-1, 3, 7 | Pictures, both systems | Each screen, light, dark, 200% and tablet: new look, same things in the same order | The existing `*ScreenshotTest` |
| T-5 | AC-5 | Unit | 97% and 94% after 100 ms. Save, lock, switch and slider step each ask a fake | `PressAndHapticsTest` (new), lock in `DetailScreenTest` |
| T-6 | AC-6 | Unit | No spring of the theme overshoots. Without animations the cookie is there at once, the line stands still, and the next step and page come at once | `CalmMotionTest` (new), `NoAnimationsTest`, `ReelScreenTest` |
| T-7 | AC-1, 4, 6 | Architecture | Only `core/designsystem` imports Material's buttons, chips, switch, slider, menu and progress. Only `SaveButton` uses the cookie and a spring with its own damping. A planted fault fails | `ComponentRulesTest` (new) |
| T-8 | AC-7 | Unit, pictures | Blocks, widgets and the design of the day look the same inside and outside the app's theme. `:core:render:verifyRoborazziDebug` and `verifyRoborazziIosSimulatorArm64` pass without recording | `PagesThemeTest` (new) |
| T-9 | AC-2, 3, 6 | By hand, 25 minutes | Emulator and own simulator: Dynamic with two wallpapers, 200% in Feed, Customize, Create and Settings to the last button, reduced motion, start time before and after, TalkBack on one screen | |

**Tests that go:** `ColorCloudsTest`, `StickerSheet` with its two tests, `StickerToggleButtonTest` (now `SaveButtonTest`), `ColorSchemesTest`, `OwnColorSchemes`, `EnergyHopTest`. Nineteen change. The repository has no Maestro flow.

## Decisions

Approved: the first option of each. Pictures: `evidence/part-2/plan/`.

1. **Three colors one step darker,** because text misses 4.5 while it is pressed (4.49 each): ink 2 in Lime light `#585F66` and in Tangerine light `#6A5C4F`, error in light `#BE261E`. Cost: none visible. Or keep them, against AC-2.
2. **Stronger marks where the approved pictures miss 3:1:** in light the thumb of a switch that is off is gray, not white (1.5). Coming steps in the first start are rings (1.4). A slider always shows its handle. Cost: a little less calm. Or as in the pictures, against AC-2.
3. **Dynamic takes the accent from `primaryFixed`,** the same light color in both modes. Cost: none. Or from `primaryContainer`, which is dark in dark mode, so the cookie fades there.
4. **The font lies unpacked in the Android app.** A weight then costs 0.5 ms instead of 17 to 20, 0.2 s less at each start on the computer. Cost: the app is 2 MB bigger. Or packed: the start is 0.1 s slower than today.

## Risks

- **Not done yet:** drawing on iOS, and measuring the start on a phone.
- **The system dims the page behind a dialog by 60%,** the pictures by 42%. Compose has no common setting, so it stays.
- **Only a real phone shows** how haptics feel: 2 minutes, asked for first.

**Check again after #446:** two conflicts in `AddWidgetScreen`, Material's parts in `WeatherForm` and `WeatherCredit`, the contrast of their texts, and the numbers of pictures.

## Checks

Pull request 1:

- [x] Review: no problem (2 January 2027, ebcc253c)
- [x] Testing: no picture of 798 and 785 changed (2 January 2027, ebcc253c). Open: the release app on a device
- [x] Security testing: no problem (2 January 2027, ebcc253c)

Pull request 2:

- [ ] Review
- [ ] Testing
- [ ] Security testing
