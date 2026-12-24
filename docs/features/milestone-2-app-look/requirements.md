# Milestone 2: the app's look in Material 3 Expressive

Status: Clarified

## Summary

Motif's own screens leave the glass style and move to Material 3 Expressive: colorful, energetic and a little cartoon-like, built the way Material 3 recommends for Compose, so the app feels native to Android. Light and dark mode stay. In Settings > Appearance the user picks the mode, one color theme for light mode and one for dark mode.

It is for the developer, who is the app's only user. The developer decided it on 23 December 2026 and placed it before the database milestone, so that every later screen is built in the new look from the start.

The designs that the app shows keep their own look. Glassmorphism stays one of the styles a design can have.

Detail also gets a color picker, so that a color can be picked or typed. Two faults that the final test of Milestone 1 found in Detail are fixed here: a drag from the end of a slider that left the screen, and the phone in landscape with the keyboard open.

## Flow

Main path:

1. The user opens the app. Feed shows in the new look: opaque tonal surfaces, large round shapes, bold titles, in the theme of the current mode. Soft clouds in the colors of the theme lie behind the cards. Each card shows its design.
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
- **Changing a color:** the user opens a color row in Detail. The color picker opens inside the card, with the design still in view. The user drags a slider, taps a swatch or types a hex value. Each way changes the design and the prompt at once.
- **A slider at its lowest or highest value:** the user drags the thumb back toward the middle. The value changes and Detail stays open.
- **A phone in landscape:** the user changes a color with the sliders or the swatches, and no keyboard opens. When the user types a hex value instead, the hex field and the design both stay visible above the keyboard.

## Acceptance criteria

Look:

- **AC-1** Given the app in light or in dark mode, then Feed, Detail, the test screen of Milestone 0 and Appearance have no translucent, blurred panel. Every panel is an opaque Material surface.
- **AC-2** Given the code, then no feature module and not `:app` uses the app's glass panel or the blur functions. Only `:core:render` and its templates use `GlassBackdrop`, `glassSource` and `glassBlur`. An architecture test checks it.
- **AC-3** Given any design, then its picture is the same as before this milestone: no template baseline in `:core:render` changes.
- **AC-4** Given `design.md` names a Material component for each control of Feed, Detail, the test screen and Appearance, then the screen uses that component and no control is a hand-made copy of one.
- **AC-5** Given a design preview in Feed or in Detail's stage, then the surface right around it has a neutral surface color and not a primary, secondary or tertiary one.
- **AC-6** Given the titles of Feed, Detail and Appearance, then they are set in an emphasized type style with rounded letters, from the font file the app already ships. No font file is added.
- **AC-7** Given a selected item in a button group or in a theme list, then it differs by its fill or its shape and a check mark, never by color alone.
- **AC-29** Given Detail on a phone in landscape (915 x 412 dp) with the keyboard open for the hex field, then the hex field is whole and visible above the keyboard, and the design is visible in the stage. The hex field is the first control of the color picker. This closes the known gap of Milestone 1, decision 11.
- **AC-30** Given Appearance, then a preview area shows a sticker, a chip, a button and a slider in the picked theme of each list. When a pick changes, the preview's colors move to the new theme with the theme's motion, or at once when "Remove animations" is on.
- **AC-31** Given the code, then `ExperimentalMaterial3ExpressiveApi` is opted into in one file of `:core:designsystem` and nowhere else. An architecture test checks it.
- **AC-32** Given Feed, then each card draws its design above the design's title, with the design's own background reaching every edge of the preview.
- **AC-34** Given Detail, then Copy is a split button whose menu holds "Include screen sizes" with its check mark, and Expand is an icon button in the top bar, which turns into Collapse and back. Both do what the switch row and the text button did in Milestone 1.
- **AC-35** Given Feed, then the grid has 2 columns below 600 dp wide, 3 from 600 dp and 4 from 840 dp.
- **AC-28** Given the direction "Sticker pop", then Feed and Detail carry the shape stickers that `design.md` names, drawn from the Material shape library and not from image files, and the three accent roles (primary, secondary and tertiary) all appear on each of the two screens.

Background of Feed:

- **AC-41** Given Feed while it loads, with designs or without any, then soft clouds in the three accent colors of the theme lie behind its content and fade into the background color. They take the colors of the theme in use, in every own theme and in "Dynamic", in light and in dark mode. No other screen has them.
- **AC-42** Given text or an icon that stands directly on the background of Feed, then its contrast is at least 4.5 to 1 for text and 3 to 1 for an icon, on every spot of the clouds, in all eight schemes. A unit test computes it.
- **AC-43** Given Feed is scrolled, then no card shows behind the title, the actions or the status bar, and the clouds go on behind the top bar with no edge.
- **AC-44** Given Feed at each size of AC-22, then the clouds reach every part of the window, and the edge of every card can be seen in light and in dark mode.
- **AC-45** Given Feed is open and nobody touches the phone, then the clouds stand still and no frame is drawn.

Color picker and sliders in Detail:

- **AC-36** Given Detail on a device with gesture navigation, in portrait or in landscape, and a slider at its lowest or its highest value, when the user puts a finger on the thumb and drags it toward the middle, then the value changes and Detail stays open. This holds for every slider of Detail, the three color sliders included. A swipe from the screen edge that does not start on a thumb still goes back. This closes P-1 of the final test of Milestone 1.
- **AC-37** Given an open color row in Detail, then the color picker shows, from the top: a preview of the color next to the hex field, three sliders (Hue, Saturation and Brightness) whose tracks show the colors they lead to, and a row of swatches. The picker opens inside its card and not as a dialog or a sheet, so the design stays visible. Screenshot tests hold the open picker at 412 dp wide, at 915 x 412 landscape and at 200% font size, in light and in dark mode.
- **AC-38** Given the color picker, when the user drags a slider or taps a swatch, then the preview, the hex field, the design and the prompt change at once, and no keyboard opens. When the user types a valid hex value, then the preview, the sliders, the design and the prompt follow. A value that is not valid shows "Use #RRGGBB" and changes nothing, as in Milestone 1.
- **AC-39** Given the swatch row, then it holds the different colors the design had when Detail opened, each once, in the order of its color rows. A tap sets the open color to that swatch. The swatch equal to the open color carries a check mark. A screen reader reads each swatch with the name of its color and its hex value.
- **AC-40** Given an open color row in Detail, when the user opens another one, above or below it, then the heading of the opened row (swatch, name and hex value) is whole and visible when the motion ends. A heading that is in view already does not move to the top (assumed).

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

Faults that the reports of part 5 left open (decision 21):

- **AC-46** Given a pick on Appearance that cannot be written to the storage, then the app stays open, Appearance still marks the stored pick, and a message says that the choice was not saved.
- **AC-47** Given the settings file could not be read, so that the app shows the defaults, when a later pick is stored, then the app shows that pick at once, with no restart.
- **AC-48** Given a stored mode that differs from the mode of the phone, when the app starts cold, then the icons of the status bar can be read in every frame that shows the app. It is checked with Dark stored on a phone in light mode. This closes P-2 of the test of part 5.

## Constraints

- The project rules in `.claude/rules/`: simple code, no comments, strings in `strings.xml`, colors and text styles only from the theme, features split into `api` and `impl`, pure Kotlin domain modules.
- Only the stable parts of Compose Material 3 1.5.0, with one exception the developer allowed: `LoadingIndicator` and the shape helpers (`RoundedPolygon.toShape()`, `Morph.toPath()`), wrapped in one file of `:core:designsystem` (AC-31).
- `:core:render` and the templates are not touched. Haze stays, for the templates.
- A color stays `#RRGGBB`, as `:domain:design` checks it. The color picker adds no opacity.
- The color picker is built from stock components (AC-4): `Slider` with its own track, `OutlinedTextField` and buttons.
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
| Keeping the back gesture off a slider's thumb | `Modifier.systemGestureExclusion()` and `Modifier.systemGestureExclusion(exclusion: (LayoutCoordinates) -> Rect)` are in the Compose Foundation 1.13.1 sources in the Gradle cache. The Material 3 1.5.0 sources do not use them, so `Slider` does not protect its thumb by itself. Android lets an app exclude only a part of each screen edge: 200 dp, from memory and not checked. Detail can show more than four sliders at once | Risk: the plan of the part checks the limit, and excludes only the thumb |
| Slider tracks that show colors | `Slider(state, onValueChange, ..., thumb, track)` has a `track` slot, with no opt-in in the 1.5.0 sources | OK |
| The color math | `ColorMath.kt` in `:feature:detail:impl` already converts between a hex value and hue, saturation and brightness, with `ColorMathTest` | OK |
| Swatches from the design's own colors | `DetailUiState.design` holds the design as it was loaded, and `DetailUiState.recipe` the edited one. Detail has five color rows at most: Background, Surface, Primary, Accent and Text | OK: no new state and no storage |
| Names of colors for a screen reader | `colorName(hex)` in `ColorNames.kt` of `:domain:design`, which the prompt already uses | OK |
| Soft clouds behind Feed | `Brush.radialGradient` with a color that fades to transparent, drawn on a canvas. No blur, no opt-in, no library. Tried in a prototype on 24 December 2026, in all eight schemes | OK |
| Text on the clouds | In the prototype `onSurfaceVariant` has at least 5.43 to 1 on every measured pixel, in all eight schemes, with the container colors at full strength | OK |
| Clouds that are not drawn again on each scrolled frame | `CompositingStrategy.Offscreen` keeps a layer as a finished picture (sources of Compose UI 1.13.1). How the scroll behaves with it was not measured | Risk, small: PR 3e measures it on the emulator before and after |
| Clouds behind the top bar | `LargeFlexibleTopAppBar` takes a transparent color for both of its states (`topAppBarColors`, sources of Material 3 1.5.0). The cards must then end at the lower edge of the bar | OK, tried in the prototype |
| Steps in a soft, dark gradient | Compose's `Paint` sets `DITHER_FLAG`. In the prototype's pictures the clouds differ from a smooth curve by less than one of 255 color levels | OK in pictures. Not seen on a device |
| Room above the keyboard in landscape | In a screenshot of the final test of Milestone 1 on the `Pixel_10_Pro_XL` emulator, the keyboard's top edge is at about 170 dp of the 412 dp. The status bar and the screen's padding take a part of that | Risk: less than 170 dp is left for the hex field and the stage. AC-29 is checked on the emulator |

## Tech choices

| Decision | Options | Recommended | Why |
|---|---|---|---|
| Where a theme's colors come from | A: fixed values in code, made once from the theme's three key colors with Material's own theme tool or a small script. B: a library that builds the scheme while the app runs (new library). C: every color written by hand | A | No library in the app, and a theme is easy to read and to compare in a screenshot. B is only needed if the user may pick any color, which is out of scope |
| Storage | Preferences DataStore, or Proto DataStore | Preferences DataStore | Three small values. **New in the version catalog**, named in the brief |
| Modules | `:domain:settings`, `:data:settings` and a settings feature, as the brief names them, or the theme choice kept inside `:core:designsystem` | The brief's modules | They follow the layer rules, and Settings grows in later milestones |
| The theme at the first frame | Hold the system splash screen until the choice is read, with the platform's own way on Android 12. Or read the choice in a blocking way. Or accept one wrong frame | Hold the splash screen | No library needed with `minSdk` 31, and no blocked main thread |
| Experimental parts | None. Or `LoadingIndicator` and the shape helpers, wrapped in one file of `:core:designsystem` | Allow them, in one file. Decided, decision 8 | They carry much of the cartoon-like feel, and one file limits a later API change |
| The move of a Feed card into Detail | A shared element now. Or later, with the navigation of Milestone 3 | Later. Decided, decision 10 | Milestone 3 rebuilds navigation with panes, so it would be built twice |
| The back gesture at the ends of a slider | A: keep the system's back gesture off the thumb with `Modifier.systemGestureExclusion`. B: move every slider further in from the screen edge than the gesture zone. C: ask before Detail closes with edits | A | B takes width from every slider on a phone, and the width of the zone is a system setting. C does not stop the wrong gesture |
| The form of the color picker | A: one panel inside the card, with the preview, the hex field, the sliders and the swatches all in view. B: a switch between "Pick" and "Hex". C: a dialog or a sheet | A. Proposed, decision 15 | It is what the reference picture shows, and it needs no extra tap. C would cover the design |
| The sliders of the color picker | Hue, Saturation and Brightness, as Milestone 1 built them. Or lightness, chroma and hue (OKLCH), as in the reference picture | Hue, Saturation and Brightness. Proposed, decision 15 | The math and its tests exist. OKLCH can name colors that a `#RRGGBB` value can't hold, so it needs more math |
| The swatches | A: the design's own colors when Detail opened. B: a list of recently picked colors, kept between visits. C: both | A. Proposed, decision 15 | No storage is needed, and it brings back a color that was changed by mistake. B needs the database of Milestone 3 |
| How the clouds of Feed are drawn | A: radial gradients in one layer that is kept as a picture. B: circles with a blur. C: an image file. D: a shader (`RuntimeShader`) | A | B breaks AC-2 and costs more. C can't take the colors of a theme. D needs Android 13, and the app starts at 12 |
| Whether the clouds move | A: they stand still. B: they move a little with the scroll. C: they drift all the time | A, decision 18 | They are drawn once. C draws all the time while Feed is open and must stop with "Remove animations" (AC-19) |

## Out of scope

- A navigation bar or rail, panes and Library (Milestone 3), and onboarding (Milestone 4).
- Clouds behind Detail, Appearance and the test screen. The developer asked for Feed. In Detail the color around the design must stay neutral (AC-5).
- Feed's component type bar and Load more (Milestones 4 and 6). The first drawings showed them only to judge the look.
- The shared-element move of a Feed card into Detail (Milestone 3).
- Custom illustrations, a mascot and a new app icon.
- A color the user mixes freely, and Android's contrast levels (medium and high).
- Any change to templates, designs, the prompt or `:core:render`.
- Other color models in the color picker, such as OKLCH, an opacity slider, and a tool that takes a color from the screen.
- A list of recently picked colors that is kept between visits. It needs storage.
- Keeping the edits of a design after the user leaves Detail.
- The R8 setup of the release build. The crash at startup was fixed outside this milestone on 23 December 2026.
- The rest of the Settings screen: tastes, daily drop, model status and storage.

## Assumptions

- Theme colors are fixed values in code (Tech choices). Also a suggestion, not confirmed on its own.
- Appearance opens from an action in Feed's top row until Milestone 3 brings navigation.
- The frame-time criterion of Milestone 1 is carried over as AC-24, measured the same way.
- The test screen of Milestone 0 gets the new surfaces and components, but no design work of its own.
- "Remove animations" in the system settings is the only switch for reduced motion.
- Every screenshot baseline of an app screen is recorded again.
- The app icon stays as it is. The splash screen keeps its colors. Since PR 6c Android draws it in the stored mode of the app and not always in the mode of the phone (AC-48, approved by the developer on 24 December 2026).
- The picture of the macOS color picker that the developer sent is a reference for the layout of the color picker, not for its color model.
- AC-36 is checked on the emulator with gesture navigation. The phone is used only when the developer asks.
- Frame times are measured as in Milestone 1, with a build change that is not kept in the repository. The question of a `benchmark` build type is still unanswered and goes to the plan's "Needs approval".
- The clouds of Feed are decoration. They have no setting to turn them off, and a screen reader does not read them.
- The picture of another app that the developer sent on 24 December 2026 is a reference for the mood of Feed's background, not for its colors or its content.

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
12. **From the design:** "Include screen sizes" moves into the menu of the Copy split button, Expand becomes an icon button in Detail's top bar (AC-34, see also decision 16), Feed gets 2, 3 or 4 columns by width (AC-35), and Appearance shows two preview tiles, one for each list (AC-30). Proposed in `design.md` and open to the developer's review.
13. **The back gesture at the ends of a slider** (P-1 of the final test of Milestone 1) is fixed in this milestone (AC-36). Decided by the developer on 23 December 2026, after that test.
14. **A color picker in Detail.** The developer asked for it on 23 December 2026 as the answer to the landscape keyboard gap, so that the user has two ways to set a color: type it or pick it. The developer sent a picture of the macOS color picker as the reference: a preview, the hex value, sliders with colored tracks and a grid of recent colors (AC-37 to AC-39). Decision 9 stays: the layout with the keyboard open is fixed too (AC-29).
15. **From the planner, for the color picker:** both ways sit in one panel and not behind a switch. The sliders stay Hue, Saturation and Brightness, which the developer chose in Milestone 1, and do not become OKLCH as in the picture. The swatches are the design's own colors and not a stored list of recent colors. There is no opacity slider, because a color of a design is `#RRGGBB`. The work is a new part 4 in `parts.md`. Proposed and open to the developer's review.
16. **Three answers for Detail,** given by the developer on 24 December 2026, after the pull requests 3a to 3b2 were built. A screen reader hears Expand as a plain button, "Expand" or "Collapse", and not as a checkbox that is checked. The group for the size stays as wide as the stage, also in a wide window. The labels "Font" and "Press" stay above their button group.
17. **A color row that opens keeps its heading in view** (AC-40). Decided by the developer on 24 December 2026, after the color row of part 3 was built: with one row open, opening another one below it moved the new heading out of view, so the sliders did not say which color they change. It is built in part 4, with the color picker.
18. **A gradient behind Feed.** Asked for by the developer on 24 December 2026, while part 3 was built: "can we add some kind of gradient in the feed screen, so that the app feels more lively?", based on the theme, with a picture of another app as the reference. It is a new pull request 3e at the end of part 3 (AC-41 to AC-45). The developer chose from pictures in the real theme: clouds of all three accent colors over the whole screen, clouds that stand still, and cards that are white in light mode and near black in dark mode (`surfaceContainerLowest`). Not chosen were a glow behind the title only, two large clouds, clouds that move with the scroll or drift all the time, and cards in the color of today. The developer also approved that this changes one earlier decision: on 23 December 2026 the developer chose that the collapsed top bar of Feed keeps the color `surface`. On clouds that would be a hard edge, so the bar gets no color of its own, and the cards end below it.
19. **More than four sliders at one screen edge.** Android gives an app 200 dp of each screen edge that it may keep free of the back gesture, measured in PR 4a on Android 17 and given out from the bottom of the screen to the top. Four thumbs take 176 dp. In a tall window, for example on a tablet, more than four sliders can sit at the same end by the same edge. Then the fifth from the bottom keeps only 24 dp of its protection, and the ones above it keep nothing. The developer decided on 24 December 2026 to accept this rare case. The fallback of the plan, more space between the sliders and the screen edge in a tall window, is not built. AC-36 holds for up to four sliders at the same edge.
20. **Two touch targets on Detail, found by the test of part 5.** The Play button of a design on the stage was 34 dp on a phone, and a phrase of the prompt 24 dp high. The developer decided on 24 December 2026 that both are fixed and not accepted as exceptions to AC-20. For the phrases the developer chose a larger touch area with the look as it is, over lines of text 48 dp apart and over a row of chips under the prompt. Where the touch areas of two phrases, or of two controls of a design, overlap, the nearer one takes the tap. The fix of the stage changes one file of `:core:render`, which "Out of scope" names, and no template.
21. **Three faults that the reports of part 5 left open are fixed in part 6.** Decided by the developer on 24 December 2026, before part 6 was built. A pick that cannot be written no longer closes the app (AC-46). After a read error of the settings file, a later pick shows without a restart (AC-47). The icons of the status bar can be read from the start (AC-48, P-2 of the test of part 5). Each fix is a pull request of its own. On the same day the developer decided that the final test follows the testing budget of `preferences.md`: it runs every automatic check again, and it carries over what a part proved by hand on the emulator when the code that the proof rests on did not change. The frame times are measured once each on the phone, and the developer connects the phone when asked.
