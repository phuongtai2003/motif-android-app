# A new look for Motif: three directions

Status: Approved on 2 January 2027. The developer chose 2, Light Table, without the cut stickers of Sticker Book. This file stays as the record of the choice. The chosen look goes on in `design-system.md`, `presets.md` and `parts.md`.

Pictures and a page to try are only on the Mac, in `docs/features/redesign/evidence/plan/`. Start with `0-overview.png`, then open `index-directions.html`. Everything except "Today" is a mockup.

## What is wrong today

Most important first. "Skill" is a rule from the design skills, "own" is my judgment.

| # | Where | What is wrong | Rule | What I would do |
|---|---|---|---|---|
| 1 | Feed, Create, Library, Practice, Welcome | Strong pink, blue and lime clouds stand behind the designs and compete with them | F15 | A quiet page |
| 2 | Opening a design | The screen only fades. Nothing links the cell to the design | Skill: show where things come from | The cell grows into the design, and goes back the same way |
| 3 | Every button | A ripple is the only answer to a press. No scale, no haptics | Skill: answer at once | Scale to 0.97 in 160 ms, haptics for save, lock and snap |
| 4 | Customize | The Shuffle button covers locks and fields | Own | Shuffle and Prompt in a fixed row |
| 5 | Customize | One very long scroll, and the controls are far from the design | Skill: control beside its effect | Five tabs under a design that stays in view |
| 6 | Everywhere | "Selected" has more than four looks, and three container colors have no fixed meaning | Own | One look for selected, one color for saved |
| 7 | Feed | The header takes 23% of the first screen | Own | About 140 dp instead of 209 |
| 8 | Collections | Each one shows the same blue shape | Own | Show the designs that are inside |
| 9 | Empty and error states | The same ghost and gray text everywhere | Own | A picture and one action for each case |
| 10 | Dark mode | Cards are darker than the page, so they look like holes | Skill: higher is lighter | Page darkest, panels lighter |
| 11 | Create | Four big, mostly empty tiles push the result down | Own | Smaller choices, bigger result |
| 12 | Settings | Few thick cards. Appearance is one level deeper | Own | Appearance directly in Settings |
| 13 | Type | The font's optical size is fixed, and large titles are loose | Skill: tighter when larger | Use the optical sizes, −2% on titles |
| 14 | What Motif makes | No depth, no light edge on glass, small captions, big gaps, empty music art | Skill: materials and type | New presets, see below |
| 15 | All motion | Springs bounce on frequent actions too | Skill: bounce needs a reason | Calm springs, bounce only where a direction says so |

**What should stay:** the full-screen reel, the locks, the switch for phone, foldable and tablet, the marked words in the prompt, the lime cookie for saved, designs at real size, targets of 48 dp, two panes, the contrast rules, the app icons and the tone of the texts.

## The directions

| | 1. Sticker Book | 2. Light Table | 3. Swatch Book |
|---|---|---|---|
| Idea | A quiet page, and everything you can press, collect or peel is a sticker | The app steps back to neutral glass, and each design lights the table in its own color | Every design is a swatch card, and the app wears the colors of the design you hold |
| Today's look | An evolution | A clear break | A clear break |
| Light | Cream `#FBFAF1`, lime, sky, pink | Gray `#F1F3F5`, white, ink, lime only for saved and on | White, black, no color of its own |
| Dark | `#15160F`, panels lighter | `#0B0D0F`, designs glow | `#0E0F11`, flat blocks |
| Type | Heavy and fully rounded, titles as word stickers | Tight large titles, open small text | Wide and heavy, very large |
| Shape | 22 to 28, white cut edge | 22, 24 to 30, controls 14, inner corners follow outer ones | 9, blocks that touch |
| Depth | One small shadow | Table, design, glass | None |
| Motion | Lifts, tilts, lands. Bounce only when something sticks | No bounce, can be caught at any time, the feed steps back | Straight, about 250 ms, the card's label becomes the bar |
| What Motif makes | New palettes, pictures as cut stickers, sticker buttons | A depth token, light edges on glass, better text sizes, new palettes | New layouts with color fields, huge headings, block buttons |
| Weak point | The least new. Much lime | Less cartoon-like. Blur costs frames | Loud lists. Customize changes color with each design |

All three use Google Sans Flex, which is already in the app. No new font and no new library.

## What each one breaks

- **Sticker Book:** nothing.
- **Light Table:** "Material 3 Expressive, colorful, a little cartoon-like" in the preferences, and "Blur is only for templates" in the conventions. The cookie and the app icons stay as the cartoon part.
- **Swatch Book:** the same first rule, and F15, because the app takes over the colors of a design.

In all three, Appearance moves into Settings. That changes F15 a little.

## What it costs

| | 1. Sticker Book | 2. Light Table | 3. Swatch Book |
|---|---|---|---|
| Parts, rough | 6 | 10 | 12 |
| Own milestone | Not needed | Yes | Yes |
| Costly part | New pictures for every screen | The depth token: recipe, render, prompt, glossary, mix, Compose and SwiftUI export | New block layouts: page fitting, heights, export |
| Recorded pictures | Almost all of the app, few designs | Almost all of the app, new designs | Almost all of the app, many designs |
| Words Gemma reads | Only the two example palettes | The same. Code sets the depth, Gemma is not asked | Also a style name, if one is added |
| Measured again on a real phone | Arranging, once | Arranging once, and frame times of the blur | Arranging and sorting |

There are 792 recorded pictures for Android and 779 for iOS. Every direction changes the colors, type and shapes of the app, so most app pictures are recorded again in the part that changes their screen.

**Saved designs and widgets keep their look** in all three. A recipe stores its own colors and sizes. Old templates and looks stay as they are, and new ones come beside them. A new token has a default that draws the old look. So the app screens in the mockups show today's designs.

## My recommendation: Light Table

1. The designs are what people look at. This direction gives them the whole stage, and F15 already asks for that.
2. All three repair the 15 findings. This one answers 1, 10, 13 and 14 with its main idea, not only with details.
3. It improves what Motif makes the most for its cost. Depth, light and text size are what make a generated design look real.

If Motif must stay colorful and cartoon-like, take Sticker Book. It can also lend its cut stickers to Light Table as one more picture look.

Two risks. Blur in the bottom bar over a moving feed can cost frames, so the first part measures it, and the bar becomes solid if it is too slow. And Light Table can feel cold, so the saved cookie, the app icons and the texts keep their warmth.

## Where the ideas come from

- **From the skills:** the press scale and its time, springs that can be caught, going back the same way, calm by default, one translucent layer above the content, inner corners that follow outer ones, tight large titles, the fade for reduced motion, the slider row that fills.
- **Mine:** the three ideas and their names, a design that casts its own color, the word stickers, the swatch card whose label becomes the bar, collections as piles, stacks and fans, the tabs in Customize, the new designs, and the rule that saved designs stay.

Web values are not copied. In Compose the springs become `spring(dampingRatio, stiffness)`, the exact values come in step 2.

## Checked and not checked

- **Checked:** text contrast of the new colors is at least 4.5:1, also on glass over black and over white. One exception: in Swatch Book the title of Customize can lie on a shape of the design, where it has 3.9:1, enough only for large text. Controls reach 3:1. Opening, closing, the sheet, save, sliders and locks work on the page, also with reduced motion.
- **Not checked:** large text, tablet, screen readers and blur speed. Step 2 covers the first three in the design, the first part measures the last.

## Decisions

- Light Table, as its own milestone before the backup.
- The app is "calm, with a small cartoon touch" instead of "colorful, a little cartoon-like".
- The bottom bar and the round buttons may use blur if the measurement is good. Otherwise they are solid.
- Saved designs and widgets keep their look.
