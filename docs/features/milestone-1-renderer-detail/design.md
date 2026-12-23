# Milestone 1 design: Detail and the first templates

Source: the brief (`docs/motif.md` F3, 4.3, 6.5, F15), the existing app theme, and the developer's answers of 22 December 2026. No Figma file or screenshots.

## Feel

| Word | Rule it leads to |
|---|---|
| The design is the star | The design stays on screen while the user edits. On a phone it is pinned at the top and only the panels below scroll |
| Glass, simple colors | Panels are `GlassSurface` with blur. App colors come from `MaterialTheme.colorScheme` only. The one loud color on the screen belongs to the design |
| Immediate | A value changes while the finger moves. No Apply button, no loading state, no animation on value changes |
| Quiet chrome | One text style per level, 16 dp screen padding, 12 dp between panels, no icons that need a new library: text buttons |
| Honest | A selected phrase or option is marked by a filled shape, not only by a color change |

## Styles

| Use | Theme token | Value |
|---|---|---|
| Screen background | `MotifBackground` | existing |
| Panel | `GlassSurface`, shape `RoundedCornerShape(20.dp)` | existing, now with blur (new: `glassBlur`) |
| Panel blur | new constant in `:core:designsystem` | 20 dp |
| App font | new: `MotifTypography` in `:core:designsystem`, set by `MotifTheme` | Google Sans Flex at weights 400, 500, 600 and 700 |
| Screen title | `typography.titleLarge`, `onBackground` | existing |
| Panel heading | `typography.titleSmall`, `onSurfaceVariant` | existing |
| Control label | `typography.bodyMedium`, `onSurface` | existing |
| Control value | `typography.bodyMedium`, `onSurfaceVariant`, tabular numbers | existing |
| Prompt text | `typography.bodyLarge`, `onSurface`, line height 24 sp | existing |
| Prompt phrase | same style, `primary`, underlined | existing colors |
| Selected phrase | `primary` background at 16% alpha, underlined. The weight stays the same, so the lines don't wrap again under the finger | existing colors |
| Part outline in the design | brief section 8 | magenta, dashed, 2 dp on the screen at every scale |
| Stage | The design covers it from edge to edge (AC-35), cut by a 20 dp corner, with a hairline `outline` | existing colors |
| Selected size | `primary` with `onPrimary` text, no check icon | existing colors |
| Slider, switch, segmented buttons, text field | Material 3 `Slider`, `Switch`, `SingleChoiceSegmentedButtonRow`, `OutlinedTextField` | existing library |
| Invalid hex field | Material 3 `isError` with supporting text | existing |

New in the design system: `glassBlur` with its background marker, blur inside `GlassSurface`, and the app font. Designs never take the app font: a template's `font` token stays the system's sans, serif or mono family.

## Screens

### Detail, compact (under 600 dp wide and at least 480 dp high)

```
┌──────────────────────────────────────┐
│ ‹ Back        Tidal Glass            │  top row
│ ┌──────────────────────────────────┐ │
│ │          ┌──────────┐            │ │
│ │          │          │            │ │  stage: 45% of the window height,
│ │          │  design  │            │ │  never under 240 dp. The design is laid
│ │          │ (scaled) │            │ │  out at the chosen size and scaled to fit,
│ │          │          │            │ │  centered. Touches reach the design.
│ │          └──────────┘            │ │
│ └──────────────────────────────────┘ │
│ [ Phone | Foldable | Tablet ] Expand │  size switch and Expand, pinned with the stage
│┄┄┄┄┄┄┄┄┄┄┄┄ scrolls below ┄┄┄┄┄┄┄┄┄┄┄│
│ ┌ Prompt ─────────────────── Copy ─┐ │
│ │ Design a music player card with  │ │
│ │ a translucent surface, a strong  │ │  phrases are underlined and tappable
│ │ background blur (24px) and very  │ │
│ │ rounded corners (28px). Put it…  │ │
│ │ Include screen sizes        [on] │ │
│ └──────────────────────────────────┘ │
│ ┌ Colors ──────────────────────────┐ │
│ │ ● Background          #1B1740  ⌄ │ │  one row per color token;
│ │ ● Surface             #FFFFFF  ⌄ │ │  a tap opens the editor inside the row,
│ │ ● Primary             #6C5CE7  ⌃ │ │  one open at a time
│ │   Hue         ───●──────── 248°  │ │
│ │   Saturation  ──────●───── 60%   │ │
│ │   Brightness  ────────●─── 91%   │ │
│ │   Hex  [ #6C5CE7 ]               │ │
│ │ ● Accent              #FF8FB1  ⌄ │ │
│ │ ● Text                #FFFFFF  ⌄ │ │
│ └──────────────────────────────────┘ │
│ ┌ Shape ───────────────────────────┐ │
│ │ Surface opacity            14%   │ │
│ │ ──●───────────────────────────   │ │
│ │ Corner radius              28 dp │ │
│ │ ───────────────────●──────────   │ │
│ │ Blur 24 dp · Spacing 20 dp · …   │ │  same slider rows
│ └──────────────────────────────────┘ │
│ ┌ Type ────────────────────────────┐ │
│ │ Font   [ Sans | Serif | Mono ]   │ │
│ └──────────────────────────────────┘ │
│ ┌ Motion ──────────────────────────┐ │
│ │ Press [ Spring | Smooth | Linear]│ │
│ │ Press duration            220 ms │ │  hidden while Press is Spring
│ └──────────────────────────────────┘ │
└──────────────────────────────────────┘
```

The prompt panel sits above the controls, so the user sees the design and the prompt change together when a slider near the top moves. This reads the brief's "the prompt is shown below" as "below the design". See open point 1.

### Detail, side by side (at least 600 dp wide, or under 480 dp high)

```
┌──────────────────────────────────────────────────────────────┐
│ ‹ Back   Tidal Glass                                         │
│ ┌───────────────────────────┐  ┌ Prompt ──────────── Copy ─┐ │
│ │                           │  │ Design a music player …   │ │
│ │        design             │  │ Include screen sizes [on] │ │
│ │       (scaled)            │  └───────────────────────────┘ │
│ │                           │  ┌ Colors ───────────────────┐ │
│ │                           │  │ …                         │ │
│ └───────────────────────────┘  └───────────────────────────┘ │
│ [Phone|Foldable|Tablet] Expand ┌ Shape ─ … ────────────────┐ │
└──────────────────────────────────────────────────────────────┘
   stage column: weight 1            panel column: weight 1, at most 480 dp, scrolls
```

- Components: `GlassSurface` (existing), `DesignView` and `DesignPreview`-style scaling (new, `:core:render`), Material 3 controls. New composables stay private to Detail: stage, size switch, prompt panel, color row, slider row, option row.
- States:
  - **Loading:** only the top row. The stub already does this. Sample data arrives at once, so no spinner.
  - **Not found:** the top row and one `GlassSurface` with "This design no longer exists". No stage, no panels.
  - **Content:** as drawn.
  - **Phrase selected:** the phrase gets the selected style and the matching parts of the design get the dashed outline.
  - **Expanded:** the panels are hidden and the stage takes their space, in both layouts. The button reads Collapse. On the vivo the Phone size is then drawn at about 87% instead of 49%.
  - **Invalid hex:** the field shows the error state and "Use #RRGGBB". The design keeps the last valid color.
- Panels only list what the template uses. A panel with no rows is not shown (the button template has no Blur row).
- The stage keeps the system font size inside the design, so a user with large text sees the design as an app with large text. Grid thumbnails in Milestone 3 use a fixed font size.
- Covers AC-6 to AC-19, and AC-28.

### Template: `music_card_03` (card)

As in brief 6.5: a dark background with one soft accent circle behind a translucent card, a gradient square for the album art, title and subtitle, and a round play button that scales on press and toggles between Play and Pause. The background and the circle are the blur source. Covers AC-1, AC-6, AC-20.

### Template: `sampler_01` (card)

It must show every shared token at a glance, because onboarding uses it later.

```
┌───────────── bg ─────────────┐
│      ◯ accent circle         │   behind the card, so blur and surfaceAlpha show
│  ┌──── card ──────────────┐  │   surface + surfaceAlpha, radius, blur,
│  │ ▇▇ primary→accent bar  │  │   border: borderWidth in the text color
│  │ Title            (font)│  │   padding and gaps: space
│  │ Body text, two lines   │  │   text
│  │ ● ● ●  accent dots     │  │
│  │ [   Action button   ]  │  │   primary + onPrimary, press animation
│  └────────────────────────┘  │
└──────────────────────────────┘
```

Card at most 320 dp wide, centered. Slots: `title` (24), `body` (64), `action` (16). Covers AC-1, AC-2.

### Template: `cta_button_01` (button)

```
┌───────────── bg ─────────────┐
│                              │
│      [  ● Get started  ]     │   filled: primary, label onPrimary, accent dot,
│                              │   radius, border: borderWidth in the text color,
│      [   Maybe later   ]     │   padding from space, press animation
│                              │   outlined: surface + surfaceAlpha, label text
└──────────────────────────────┘
```

Two buttons stacked and centered, at most 320 dp wide, each at least 48 dp high. No blur, so the manifest has no `blur` token. Slots: `label` (20), `secondary` (20). Covers AC-1.

## Interactions

| User action | What happens | Animation |
|---|---|---|
| Drag a slider | The token changes on every move. Design and prompt follow | None |
| Tap a color row | Its editor opens under the row, and any other open editor closes | Expand and collapse, 150 ms |
| Drag hue, saturation or brightness | Color, hex field, design and prompt follow. The three sliders hold their own values while the editor is open, so hue and saturation don't jump when the color turns gray or black | None |
| Type in the hex field | A valid `#RRGGBB` applies at once. Anything else shows the error state | None |
| Tap an option | The option is selected. `pressDuration` row appears or goes | Row fades, 150 ms |
| Tap a phrase | Outline on, phrase selected. Same phrase again: off. Another phrase: moves | None |
| Tap Copy | Prompt goes to the clipboard. Android shows its own confirmation | System |
| Flip "Include screen sizes" | The last sentence of the prompt appears or goes | None |
| Pick a size | The design is drawn at the scale that fits the new size and still covers the stage | None |
| Tap Expand | The panels hide and the stage grows. The button reads Collapse | None |
| Tap Collapse, or system back while expanded | The panels return, scrolled where they were | None |
| Press inside the design | The template reacts with its own `press` animation | The template's own |
| Back, or system back | Returns to Feed. Edits are dropped | Navigation default |

With system animations off, the two 150 ms animations are skipped.

## Text

| Where | Text |
|---|---|
| Top row | Back, then the design's title |
| Size switch | Phone, Foldable, Tablet, Expand, Collapse |
| Prompt panel | Prompt, Copy, Include screen sizes |
| Panel headings | Colors, Shape, Type, Motion |
| Color rows | Background, Surface, Primary, Accent, Text |
| Color editor | Hue, Saturation, Brightness, Hex, error: Use #RRGGBB |
| Slider rows | Surface opacity (%), Corner radius (dp), Blur (dp), Spacing (dp), Border width (dp), Press duration (ms) |
| Option rows | Font: Sans, Serif, Mono. Press: Spring, Smooth, Linear |
| Not found | This design no longer exists (existing) |

The prompt text itself comes from `tokens.json` and the manifest, not from `strings.xml`.

## Accessibility

- Every slider has its label and value as its content description, for example "Corner radius, 28 dp".
- Every control is at least 48 dp high: color rows, segmented buttons, the switch row, Copy. A phrase is a link inside a paragraph, so it is as high as its text line (24 sp).
- A selected phrase has a filled background behind it, and a selected option has a filled button, so neither depends on telling two colors apart.
- A color row shows the hex value as text beside the swatch.
- At 200% font size Expand wraps to a second line and the size labels shrink to stay on one line. Option rows may wrap to two lines. Nothing is cut. The stage keeps its 240 dp minimum, except while the keyboard is open (AC-35).
- App text on glass panels keeps the theme's contrast, because panels use `onSurface` on `surface`.
- Inside a design, contrast is the recipe's business. Detail does not correct the user's own color edits.

## Open points

1. **Prompt above the controls.** The brief can also be read as "prompt at the very bottom". Above keeps it in view while editing. Say so if you want it last.
2. **Small design on a phone.** Settled on 23 December 2026: the stage gets an Expand button (AC-28).
3. **Border color.** No shared token names a border color. Both new templates draw the border in the `text` color.
4. **The stage is always filled.** Settled on 23 December 2026 (AC-35, AC-16): the design's own background reaches every edge of the stage, cut by the stage's rounded corners, with the keyboard open or closed. The chosen size sets the scale and no longer draws a frame with bars beside it, so the wireframes above show the old frame. While the keyboard is open the stage and the panels share the height, so the stage can be lower than 240 dp and the component is drawn smaller. Known gap: on a phone in landscape the keyboard leaves no height for the stage at all (decision 11 in `requirements.md`).
5. **Back gesture beside a slider.** With a slider at its lowest value, a touch within about 30 dp of the left screen edge is taken as Android's back gesture, which leaves Detail and drops the edits. Seen on the emulator with gesture navigation. Not solved in Milestone 1. The final test of 23 December 2026 saw the same at the highest value and the right screen edge: the thumb is about 22 dp from the edge (P-1 in `test-report.md`). Milestone 2 fixes it (AC-36 in `docs/features/milestone-2-app-look/requirements.md`).
