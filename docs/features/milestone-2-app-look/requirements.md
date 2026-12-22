# Milestone 2: the app's look in Material 3 Expressive

Status: Clarified

## Summary

Motif's own screens leave the glass style and move to Material 3 Expressive: colorful, energetic and a little cartoon-like, built the way Material 3 recommends for Compose, so the app feels native to Android. Light and dark mode stay. In Settings > Appearance the user picks the mode, one color theme for light mode and one for dark mode.

It is for the developer, who is the app's only user. The developer decided it on 23 December 2026 and placed it before the database milestone, so that every later screen is built in the new look from the start.

The designs that the app shows keep their own look. Glassmorphism stays one of the styles a design can have.

## Flow

Main path:

1. The user opens the app. Feed shows in the new look: opaque tonal surfaces, large round shapes, bold titles, in the theme of the current mode. Each card shows its design.
2. The user opens a design. Detail shows the stage, the size switch, the prompt and the controls as Material components. The design in the stage looks exactly as before.
3. From Feed the user opens Appearance.
4. The user picks the mode: System, Light or Dark. The app changes at once.
5. The user picks a color theme in the light list and one in the dark list. Each list shows its themes as swatches, with "Dynamic" among them. A preview on the same screen shows the picked theme at once. When the changed list belongs to the mode in use, the whole app changes at once.
6. The user goes back. The choices are still there after the app is closed and opened again.

Other paths:

- **First start:** the mode is System, and each list starts on its first own theme.
- **The system changes between light and dark** while the mode is System: the app follows and shows the theme remembered for that mode.
- **"Dynamic" and a new wallpaper:** the app takes the new colors.
- **A stored theme that no longer exists** after an update: the first own theme of that list is used.
- **"Remove animations" is on in the system settings:** the app's own animations end at once.
- **Rotation, or the system kills the app** while Appearance is open: the choices are kept, because each pick is stored at once.
- **Font size at 200%:** nothing is cut on Feed, Detail and Appearance.

## Acceptance criteria

Look:

- **AC-1** Given the app in light or in dark mode, then Feed, Detail, the test screen of Milestone 0 and Appearance have no translucent, blurred panel. Every panel is an opaque Material surface.
- **AC-2** Given the code, then no feature module and not `:app` uses the app's glass panel or the blur functions. Only `:core:render` and its templates use `GlassBackdrop`, `glassSource` and `glassBlur`. An architecture test checks it.
- **AC-3** Given any design, then its picture is the same as before this milestone: no template baseline in `:core:render` changes.
- **AC-4** Given `design.md` names a Material component for each control of Feed, Detail, the test screen and Appearance, then the screen uses that component and no control is a hand-made copy of one.
- **AC-5** Given a design preview in Feed or in Detail's stage, then the surface right around it has a neutral surface color and not a primary, secondary or tertiary one.
- **AC-6** Given the titles of Feed, Detail and Appearance, then they are set in an emphasized type style with rounded letters, from the font file the app already ships. No font file is added.
- **AC-7** Given a selected item in a button group or in a theme list, then it differs by its fill or its shape and a check mark, never by color alone.
- **AC-29** Given Detail on a phone in landscape (915 x 412 dp) with the keyboard open for the hex field, then the hex field is whole and visible above the keyboard, and the design is visible in the stage. This closes the known gap of Milestone 1, decision 11.
- **AC-30** Given Appearance, then a preview area shows a sticker, a chip, a button and a slider in the picked theme of each list. When a pick changes, the preview's colors move to the new theme with the theme's motion, or at once when "Remove animations" is on.
- **AC-31** Given the code, then `ExperimentalMaterial3ExpressiveApi` is opted into in one file of `:core:designsystem` and nowhere else. An architecture test checks it.
- **AC-32** Given Feed, then each card draws its design above the design's title, with the design's own background reaching every edge of the preview.
- **AC-34** Given Detail, then Copy is a split button whose menu holds "Include screen sizes" with its check mark, and Expand is an icon toggle button in the top bar. Both do what the switch row and the text button did in Milestone 1.
- **AC-35** Given Feed, then the grid has 2 columns below 600 dp wide, 3 from 600 dp and 4 from 840 dp.
- **AC-28** Given the direction "Sticker pop", then Feed and Detail carry the shape stickers that `design.md` names, drawn from the Material shape library and not from image files, and the three accent roles (primary, secondary and tertiary) all appear on each of the two screens.

Themes:

- **AC-8** Given a color theme of the app, then it sets every color role of a Material color scheme for its mode, and each text role on its own background has a contrast of at least 4.5 to 1. A unit test computes it.
- **AC-9** Given the light list and the dark list, then each holds the same four own themes in this order: Lime Soda, Bubblegum, Tangerine and Blueberry, and then "Dynamic". Each list has its own pick.
- **AC-10** Given "Dynamic" is picked for a mode, then the app's colors in that mode come from the phone's wallpaper, and they change when the wallpaper changes. "Dynamic" is never the default.
- **AC-11** Given the first start, then the mode is System and each list is on Lime Soda.
- **AC-12** Given the mode is changed to Light, Dark or System, then the app changes at once, with no restart. With System it follows the phone.
- **AC-13** Given one theme picked for light mode and another for dark mode, when the mode changes, then each mode shows its own theme.
- **AC-14** Given picked choices, when the app is closed, removed from memory and opened again, then the mode and both themes are the same.
- **AC-15** Given the app starts with stored choices, then no frame in another theme is visible before the stored one.
- **AC-16** Given a stored theme name that the app no longer has, then the first own theme of that list is used and the app does not crash.

Appearance screen:

- **AC-17** Given Feed, when the user taps the Appearance action, then Appearance opens. Back returns to Feed.
- **AC-18** Given Appearance, then it shows three groups: mode, theme for light mode and theme for dark mode, each with its current pick marked.

Motion, access and sizes:

- **AC-19** Given the app's own animations (rows that open, a selection that changes, a screen that opens), then they take their timing from the theme's motion scheme. Given "Remove animations" is on, then none of them plays.
- **AC-20** Given any control on Feed, Detail and Appearance, then it is at least 48 dp high and wide to the touch, and every slider still reads its label and value to a screen reader.
- **AC-21** Given the system bars, then the app draws behind them, their icons are readable in both modes, and no control lies under them.
- **AC-22** Given Feed, Detail and Appearance at 360, 412, 600, 840, 1280 and 1600 dp wide, at 915 x 412 landscape and at 200% font size, in light and in dark mode, then nothing is cut or overlaps. Screenshot tests hold one image for each.
- **AC-23** Given each own theme, then one screenshot shows it on the same screen, so a changed color is noticed.

Kept from Milestone 1:

- **AC-24** Given a slider in Detail dragged for 2 seconds on the vivo V2352A, on a build that is not debuggable, then at least 90% of the frames are drawn within 32 ms, for "Blur" and for "Corner radius".
- **AC-33** Given Feed with its sample designs on the vivo V2352A, on a build that is not debuggable, when the grid is scrolled for 2 seconds, then at least 90% of the frames are drawn within 32 ms.
- **AC-25** Given the smoke, slider and blur flows, then they pass on the emulator, and every unit and architecture test passes.
- **AC-26** Given the app, then it asks for no new permission and makes no network call.

Docs:

- **AC-27** Given the milestone is built, then `.claude/rules/conventions.md` (the Theme rule), `docs/project-overview.md` and `docs/motif.md` describe the new look, and what the app no longer uses is removed from `:core:designsystem`.

## Constraints

- The project rules in `.claude/rules/`: simple code, no comments, strings in `strings.xml`, colors and text styles only from the theme, features split into `api` and `impl`, pure Kotlin domain modules.
- Only the stable parts of Compose Material 3 1.5.0, with one exception the developer allowed: `LoadingIndicator` and the shape helpers (`RoundedPolygon.toShape()`, `Morph.toPath()`), wrapped in one file of `:core:designsystem` (AC-31).
- `:core:render` and the templates are not touched. Haze stays, for the templates.
- The settings go in DataStore, as `docs/motif.md` section 9 says. DataStore is not encrypted.
- Navigation with a bar or a rail, panes and Library belong to Milestone 3 and are not started here.
- New libraries need the developer's yes. DataStore is named in the brief but is not yet in the version catalog.

## Feasibility

Verdict: **feasible**.

| Need | What we found | OK, risk or blocked |
|---|---|---|
| An expressive theme | `MaterialExpressiveTheme(colorScheme, motionScheme, shapes, typography, content)` is in the Material 3 1.5.0 sources with no opt-in. It defaults to `MotionScheme.expressive()`. The project already uses 1.5.0, through Compose BOM 2026.12.00 | OK |
| Expressive components | No opt-in in the 1.5.0 sources: `ButtonGroup`, `ToggleButton`, `SplitButtonLayout`, `HorizontalFloatingToolbar`, `FloatingActionButtonMenu`, `LinearWavyProgressIndicator`, `LargeFlexibleTopAppBar`, `ShortNavigationBar`, `WideNavigationRail` | OK |
| A loading indicator that changes its shape, and shapes of the shape library used as a Compose shape | `LoadingIndicator`, `RoundedPolygon.toShape()` and `Morph.toPath()` carry `@ExperimentalMaterial3ExpressiveApi` in 1.5.0. `MaterialShapes` holds 35 shapes | Risk: needs an opt-in |
| Emphasized type styles | `Typography` has `displayLargeEmphasized` to `labelSmallEmphasized` in 1.5.0 | OK |
| Rounded letters | The shipped `google_sans_flex.ttf` has the axes `ROND` 0 to 100, `wdth` 25 to 151, `wght` 1 to 1000, `opsz` and `slnt`, read from its `fvar` table. `Type.kt` already sets the weight axis with `FontVariation`. How the rounded letters look at each size was not checked | OK |
| Wallpaper colors | `dynamicLightColorScheme(context)` and `dynamicDarkColorScheme(context)`, `@RequiresApi(31)`. `minSdk` is 31 | OK |
| A full color scheme from a theme's key colors | Each theme of "Sticker pop" has three key colors, one each for primary, secondary and tertiary. Compose Material 3 has no public function that builds a scheme from key colors: no "seed" in `ColorScheme.kt` or `DynamicTonalPalette.android.kt`. The values must come from a tool outside the app, or from a library | Risk: see Tech choices. Which tool makes the values was not checked |
| Designs that do not follow the app theme | `:core:render` imports only `Text`, `Typography`, `LocalTextStyle` and `LocalContentColor` from Material 3, and no `MaterialTheme`. `DesignView` sets its own text style and color | OK |
| Where glass is used today | `GlassSurface` or `MotifBackground` in `MotifApp.kt`, `FeedScreen.kt`, `DetailScreen.kt`, `ControlPanels.kt`, `PromptPanel.kt` and `BenchmarkScreen.kt`, plus `GlassRulesTest` | OK: six files |
| Storing the choices | There is no `:domain:settings`, no `:data:settings` and no settings feature yet, and no DataStore in `gradle/libs.versions.toml`. `docs/motif.md` section 5 names all three modules | OK, but they must be created here, earlier than the brief planned |
| A way into Appearance | There is no navigation bar before Milestone 3. Feed's top row already holds one action, for the test screen | OK: one more action in Feed |
| The stored theme at the first frame | DataStore is read after the app starts, so the first frame can come before the choice is known. `MainActivity` has no splash screen handling | Risk: AC-15 needs the start to wait for the choice |
| Design previews in Feed | `Design` already holds its `Recipe`, and `DesignFrame(recipe, width, height, highlightedToken)` of `:core:render` draws one at any size. `:feature:feed:impl` does not depend on `:core:render` yet. 4 of the 10 sample designs use the blur template `music_card_03`. How fast the grid scrolls with live previews was not measured | Risk: AC-33 measures it |
| Frame times | Milestone 1 reached 98% to 100% on the vivo with glass panels. In its profile the blur of the app's panels took 6.5% to 11% of the main thread, which goes away. Spring motion adds work. Not measured | OK, to be measured |
| Screenshot tests of "Dynamic" | Whether Robolectric gives wallpaper colors was not checked | Risk, small: "Dynamic" can be checked on the emulator |
| Edge to edge | `MainActivity` already calls `enableEdgeToEdge()` | OK |

## Tech choices

| Decision | Options | Recommended | Why |
|---|---|---|---|
| Where a theme's colors come from | A: fixed values in code, made once from the theme's three key colors with Material's own theme tool or a small script. B: a library that builds the scheme while the app runs (new library). C: every color written by hand | A | No library in the app, and a theme is easy to read and to compare in a screenshot. B is only needed if the user may pick any color, which is out of scope |
| Storage | Preferences DataStore, or Proto DataStore | Preferences DataStore | Three small values. **New in the version catalog**, named in the brief |
| Modules | `:domain:settings`, `:data:settings` and a settings feature, as the brief names them, or the theme choice kept inside `:core:designsystem` | The brief's modules | They follow the layer rules, and Settings grows in later milestones |
| The theme at the first frame | Hold the system splash screen until the choice is read, with the platform's own way on Android 12. Or read the choice in a blocking way. Or accept one wrong frame | Hold the splash screen | No library needed with `minSdk` 31, and no blocked main thread |
| Experimental parts | None. Or `LoadingIndicator` and the shape helpers, wrapped in one file of `:core:designsystem` | Allow them, in one file. Decided, decision 8 | They carry much of the cartoon-like feel, and one file limits a later API change |
| The move of a Feed card into Detail | A shared element now. Or later, with the navigation of Milestone 3 | Later. Decided, decision 10 | Milestone 3 rebuilds navigation with panes, so it would be built twice |

## Out of scope

- A navigation bar or rail, panes and Library (Milestone 3), and onboarding (Milestone 4).
- Feed's component type bar and Load more (Milestones 4 and 6). The first drawings showed them only to judge the look.
- The shared-element move of a Feed card into Detail (Milestone 3).
- Custom illustrations, a mascot and a new app icon.
- A color the user mixes freely, and Android's contrast levels (medium and high).
- Any change to templates, designs, the prompt or `:core:render`.
- The release build that does not start with R8.
- The rest of the Settings screen: tastes, daily drop, model status and storage.

## Assumptions

- Theme colors are fixed values in code (Tech choices). Also a suggestion, not confirmed on its own.
- Appearance opens from an action in Feed's top row until Milestone 3 brings navigation.
- The frame-time criterion of Milestone 1 is carried over as AC-24, measured the same way.
- The test screen of Milestone 0 gets the new surfaces and components, but no design work of its own.
- "Remove animations" in the system settings is the only switch for reduced motion.
- Every screenshot baseline of an app screen is recorded again.
- The app icon and the splash screen color stay as they are.
- Frame times are measured as in Milestone 1, with a build change that is not kept in the repository. The question of a `benchmark` build type is still unanswered and goes to the plan's "Needs approval".

## Open questions

None that would change what is built.

## Decisions

Made by the developer on 23 December 2026, before this file:

1. **The look:** no more glass style. Material 3 Expressive, more colorful and energetic, "a little bit cartoon-ish is fine as material 3 would suggest", with Material 3 best practices so it feels native, and with dark and light mode and the theme settings the brief already planned.
2. **Order:** a new Milestone 2, before the database, navigation and Library.
3. **Picker:** Settings > Appearance with its DataStore is built in this milestone, not in Phase 2.
4. **How cartoon-like:** the stock expressive components, plus the rounded letters of Google Sans Flex and the shape library for decoration. No custom illustrations and no mascot.
5. **Wallpaper colors:** "Dynamic" is an extra entry in both lists and not the default.
6. **Direction:** "Sticker pop", picked from three drawings in the chat (tonal calm, color blocks, sticker pop). It means: shape stickers as the title badge, as the type badge on each Feed card and on some icon buttons, three hues (primary, secondary and tertiary containers) spread over chips, the highlighted phrases of the prompt and the value pills, thicker sliders, and neutral cards right around every design preview (AC-5). The drawings were made in the chat, not in Figma, and no reference app was named.
7. **Themes:** four own themes, Lime Soda (lime, sky, pink), Bubblegum (pink, lilac, mint), Tangerine (orange, yellow, teal) and Blueberry (blue, violet, peach). The light list and the dark list hold the same four, each with its own pick, plus "Dynamic". Each theme has three key colors, not one seed color.
8. **Experimental parts:** `LoadingIndicator` and the shape helpers may be used, wrapped in one file of `:core:designsystem`.
9. **Detail on a phone in landscape with the keyboard open** is fixed in this milestone (AC-29).
10. **Hero moment:** the theme picker with a live preview (AC-30). The move of a Feed card into Detail waits for the navigation of Milestone 3.
11. **Design previews in Feed:** each Feed card draws its design in this milestone (AC-32). The scroll speed with live previews is a criterion of its own (AC-33), added by the planner because 4 of the 10 sample designs blur.
12. **From the design:** "Include screen sizes" moves into the menu of the Copy split button, Expand becomes an icon toggle button in Detail's top bar (AC-34), Feed gets 2, 3 or 4 columns by width (AC-35), and Appearance shows two preview tiles, one for each list (AC-30). Proposed in `design.md` and open to the developer's review.
