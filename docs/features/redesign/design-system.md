# Light Table: the design system

Status: Approved on 2 January 2027

**The idea:** a quiet table. The app is neutral, and each design is the lamp that lights the table in its own color. It is calm, with a small cartoon touch: the saved cookie, the ghost and the app icons.

Pictures and the page to try are only on the Mac, in `evidence/plan/`: `index.html` and the folder `4-light-table-complete/`. The app in them is a mockup, the designs are real pictures from Motif's renderer. What Motif makes is in `presets.md`, the order of work in `parts.md`.

## 1. Color

Nine values for each theme and mode. Every text has at least 4.5:1, every mark at least 3:1.

| | page | card | fill | fill 2 | ink | ink 2 | accent | on accent | strong |
|---|---|---|---|---|---|---|---|---|---|
| Lime Soda, light | `#F1F3F5` | `#FFFFFF` | `#E3E7EA` | `#CDD3D8` | `#14171A` | `#596067` | `#C9F16C` | `#1F2B00` | `#507709` |
| dark | `#0B0D0F` | `#191C1F` | `#24282C` | `#3B4147` | `#F2F4F5` | `#A4ABB1` | `#C9F16C` | `#1F2B00` | `#ADD453` |
| Bubblegum, light | `#F8F0F4` | `#FFFFFF` | `#EFE2E9` | `#DECBD5` | `#1F1419` | `#6A5861` | `#FFA9CC` | `#4A0E2C` | `#B42C70` |
| dark | `#120C0F` | `#211A1E` | `#2E242A` | `#493B43` | `#F7F1F4` | `#B7A7AF` | `#FFA9CC` | `#4A0E2C` | `#FFAFD1` |
| Tangerine, light | `#F8F2EB` | `#FFFFFF` | `#EFE5DA` | `#DDCFBF` | `#1F1711` | `#6B5D50` | `#FFB57E` | `#3F1C00` | `#A84E08` |
| dark | `#120E0A` | `#211C17` | `#2E2720` | `#4A4036` | `#F7F2ED` | `#B8AA9D` | `#FFB57E` | `#3F1C00` | `#FFB68B` |
| Blueberry, light | `#EFF2FA` | `#FFFFFF` | `#E0E5F2` | `#C9D0E3` | `#12162A` | `#565D75` | `#B3C4FF` | `#101F5C` | `#3F58C9` |
| dark | `#0A0C14` | `#181B27` | `#232736` | `#393F54` | `#F0F2FA` | `#A3A9BE` | `#B3C4FF` | `#101F5C` | `#B5C4FF` |

| Value | Used for | Role in Material |
|---|---|---|
| page | Behind everything | `background`, `surface` |
| card | Panels, sheets, dialogs, menus | `surfaceContainerLowest` to `surfaceContainerHigh` |
| fill | Soft buttons, sliders, fields | `surfaceContainerHighest`, `secondaryContainer` |
| fill 2 | Filled part of a slider, track | `surfaceVariant` |
| ink | Text, main button, everything selected | `onSurface`, `primary`. Its text is page |
| ink 2 | Quiet text, outline of an empty box | `onSurfaceVariant`, `outline` |
| line, ink at 11% | Hairlines | `outlineVariant` |
| accent | Saved cookie, ghost, "Recommended", found details | `primaryContainer` |
| strong | Switch that is on, progress, cursor | `tertiary` |
| error | `#C0271F` light, `#FF8B80` dark | `error` |

**One look for "selected":** ink with page text. **One look for "saved":** the cookie. Nothing else uses the accent for a state.

### What a color theme still changes

| Changes | Stays |
|---|---|
| A light tint of page, panels and fills, on every screen | Main buttons and selected chips: ink, nearly black or white |
| The saved cookie, the ghost, the pill "Recommended", found details in Practice | Everything inside a design |
| Switches, progress lines, the cursor | The light of a design on the table |

Less than today, but visible at first sight: Bubblegum is a pink table, Tangerine a cream one. See `09-color-themes.jpg`. **The setting stays**, with its four names and Dynamic. Dynamic takes page, card and fills from the neutral colors of the wallpaper, accent from its `primaryContainer` and strong from its `primary`, only on Android 12 and newer, as today.

## 2. Type

Google Sans Flex, already in the app. The optical size follows the text size instead of 18 everywhere, `ROND` is 0, and digits have one width.

| Style | Size / line, sp | Weight | Spacing | Where |
|---|---|---|---|---|
| Large title | 36 / 40 | 680 | −2.2% | Feed, Create, Library, Practice |
| Onboarding title | 30 / 36 | 680 | −2% | First start |
| Sheet title | 26 / 32 | 680 | −1.8% | Sheets |
| Request | 24 / 30 | 550 | −1.8% | The text in Create |
| Bar title | 22 / 28 | 680 | −1.5% | Settings, collection, Customize |
| Dialog and empty title | 20 / 26 | 655 | −1.2% | Dialogs, empty states |
| Section | 17 / 24 | 620 | −1% | Names of collections and models |
| Body, button | 16 / 24, 16 / 22 | 400, 600 | 0, −0.5% | Text, buttons, rows |
| Small body, cell name, tab | 15 / 20 to 22 | 400, 600, 550 | 0 | Cells, chips, sliders |
| Small | 13 / 18 | 400, 600 | 0 | Notes, section labels |
| Navigation | 12 / 16 | 560, selected 680 | 0 | Bar and rail |

## 3. Shape and space

- **Corners:** design 22, panel 24, text box in Create and dialog 28, Customize panel 30, sheet 32, control 14, field 14 to 16, buttons and chips fully round. An inner corner is the outer one minus the gap.
- **Space:** 4, 8, 12, 16, 20, 24, 32. Side margin 16, from 600 dp 24. Grid gap 16.
- **Touch:** 48 x 48 dp at least. Chips, tabs and small switches look 34 to 42 high, with the rest as invisible touch area.

## 4. Depth: table, design, glass

| Layer | Light | Dark |
|---|---|---|
| Card on the table | Hairline, no shadow | Hairline, card is lighter than page |
| Design | Hairline ink 12%. Shadow 0/1, blur 2, ink 8%. **Light:** down 16, blur 26, 12 smaller than the design, its color at 52% | Hairline white 9%. **Light:** down 10, blur 44, 6 smaller, its color at 46% |
| Glass: bar, round buttons over a design, short message | White 78% over blur 24. Hairline. Shadow down 10, blur 28, ink 20% | Fill 82% over blur 24. Top edge white 22% |
| Sheet, dialog, menu | Card, solid. Page behind it black at 36 to 42% | The same |

**The color of the light** comes from the recipe: primary or accent, whichever has the larger distance between its highest and lowest channel. Below 24 of 255 it is ink, so a gray design has a gray shadow. Text on glass is always ink, never ink 2.

Under the status bar lies a fade of the page color, 44 dp high, so that designs never run into the clock.

### What it costs while scrolling

Part 1 measured the slowest case: Feed with up to 8 designs in view, on a real Android phone at 60 Hz. The numbers are in `plan-part-1.md`.

| | Chosen | Not chosen |
|---|---|---|
| Light under each design | `dropShadow` in the color | A flat gradient, which was slower. Only a hairline and the small gray shadow |
| Glass of the bar | Blur of what scrolls behind, with Haze, which is already a library | Solid card with hairline and shadow |
| The design in a cell | Kept as a picture | Drawn in every frame |

**The kept picture is a condition, no option.** With designs drawn live, both light and blur were too slow.

- A cell draws its design once and then shows the picture, about 1.5 MB for each design in view, so about 12 MB for 8. Pictures far out of view are let go.
- It is drawn again when the design changes, when the cell gets another size, and on a new day for a widget that shows the date. The app's theme changes nothing inside a design.
- It stays in memory only, never in a file.

**Good enough:** at least 90% of the frames within 32 ms, as `frame_times.py` checks today, and the slowest tenth at most 10% slower than today's build in the same session. Over whole runs the chosen forms pass. While designs come in for the first time, blur was 13 to 16% slower. So part 3 measures the real Feed once more, and the bar becomes solid if blur fails there.

## 5. Components

| Component | Look and states |
|---|---|
| Main button | 48 high, round, ink with page text. Disabled: fill with ink 2 |
| Soft button, text button | Fill with ink. No background |
| Chip in a bar | Selected ink, others only text in ink 2 |
| Wish in Create | Outline when empty, fill when Motif found it, ink when open |
| Choice of 2 to 4 | Fill track, corner 14. Selected: card with a small shadow, in dark a lighter fill |
| Slider row | 48 high, corner 14, name and value inside, the filled part grows. Lock beside it |
| Lock | Open: ink 2. Closed: filled, ink |
| Switch | 52 x 32, strong when on |
| Progress | Straight line, 4 high, strong on fill 2. Unknown length: a third of it moves |
| Design cell | Design 4:5 with its light, name and bookmark below. No card around it |
| Cookie | 30 in a cell, 36 in a bar, accent with a filled bookmark. Not saved: an outlined bookmark |
| Settings group | Card with rows of 48 or more, hairline between them |
| Navigation bar | Glass, 20 from the sides, 18 from below, 66 high. Selected: ink at 9% behind it, and bold |
| Sheet | Handle, title left, main action right. Can be dragged and caught |
| Collection | A pile of its newest three designs |

Gone: the color clouds, the word badges, the sticker tiles for icons, wavy progress lines and the shape loader.

## 6. Screens

- **Feed:** header and type bar need 140 dp instead of 209. Settings is one round button.
- **Reel:** the bar below stays. Its color is the background of the design, as today.
- **Customize:** the design stays in view above a panel with tabs: Remix, Blocks or Template, Colors, Shape, Type, Motion. Shuffle and Prompt stand still below. The prompt opens as a sheet, and a tap on a marked phrase closes it and opens its tab.
- **Create:** one box with the request, what Motif found as chips, and the button. The result stands right below it, on its own light.
- **Library:** collections show what is inside.
- **Settings:** mode, themes and app icon are on the first page.

**States.** All are in the pictures, light and dark:

| State | Look |
|---|---|
| Empty | Ghost on its own light, one title, one sentence, at most one button |
| Loading | A straight line with the number of designs. In Create a soft light moves over an empty frame |
| Error | A card where the result would be: title, reason, one button. What was typed stays |
| No model | What needs one is dimmed and says so, with one button to AI models. The rest works |
| First start | The same steps as today, one main button below |
| Hidden design | A short message on glass with Undo |

## 7. Motion

Calm by default: nothing overshoots. Every movement can be caught, and goes back the way it came.

| What | How |
|---|---|
| Press | Scale 0.97 in 100 ms. Round buttons 0.94 |
| Open a design | The cell grows into the page. Spring, damping 1, stiffness 300. Feed steps back to 95% and fades to 45% |
| Close | The same way back, stiffness 440. It can be caught and turned |
| Sheet | Same spring. Follows the finger. A flick above 110 dp a second or half of the way closes it |
| Selection, lock, slider | Spring, damping 1, stiffness 1000 |
| Message, menu | Fade and 8 dp, 180 ms, `CubicBezierEasing(0.23f, 1f, 0.32f, 1f)` |
| **The only bounce: saved** | The cookie grows from 40% and turns 24 degrees. Damping 0.8, stiffness 340 |
| Haptics | Save: confirm. Lock and switch: toggle. Slider on a step: tick |

The theme uses `MotionScheme.standard()` instead of `expressive()`.

**Reduced motion:** opening, closing and sheets fade in 180 ms, or change at once where the system ends all animations, as "Remove animations" on Android does. Nothing grows, moves or bounces, and the light in Create stands still. The press keeps its scale, because it answers a finger.

## 8. Access

**Large text,** up to 200%, in `07-large-text`: names wrap to two lines and rows grow. Four choices become two rows. The labels of the bar stop at 130%. Large titles grow by a third of the setting. Tabs scroll to the selected one. Designs never grow, as today. A sheet stops below the status bar and scrolls.

**Screen readers,** TalkBack and VoiceOver, one order for both:

| Place | What is read |
|---|---|
| Cell | One element: "Loud Kettle, card, glassmorphism, cool, saved". Actions: Save, Add to collection, Not for me. The bookmark is no second stop |
| Light, glass, ghost, hairline | Nothing |
| Navigation bar | After the content, each as "Library, tab, 3 of 4, selected" |
| Opening a design | The focus goes to its name, and back to the same cell after closing |
| Customize | Name, size, tabs as "Shape, tab, 4 of 6", controls, then Shuffle and Prompt |
| Slider | "Depth, 18 dp", adjustable. Its lock: "Depth, not locked" |
| Marked phrase | A link: "very rounded corners, opens Shape" |
| Wish in Create | "Style, 2 styles, opens choices". A found one: "found in your words" |
| Progress | Says "7 of 20 designs ready" when it changes, never more than every 5 seconds |
| Saved, hidden, failed | Said once |

**Big screens,** in `08-big-screens`: two panes from 840 x 480 dp and lists of 400, 600 and 800 dp, as today. The rail has the table's color, without glass. The open design is a page with corner 32 and 16 around it, and it lights the table. Customize stands beside the design when its pane has 720 dp or more, and on a turned phone. Otherwise it is below. The picked cell has a ring of ink.

## 9. What breaks a rule

- **Preferences,** "Material 3 Expressive, colorful, a little cartoon-like": now "Calm, with a small cartoon touch". Agreed in step 1.
- **Conventions,** "Blur is only for templates": also for the bar and the round buttons, because the measurement was good.
- **F15,** a page for Appearance: now on the first page of Settings.

Material 3 stays the library. Which ideas come from the design skills is in `design.md`.

## 10. Not proven yet

The opening movement in Navigation 3, and TalkBack and VoiceOver on a device. What only an iPhone can show stays a known gap.
