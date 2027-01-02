# Light Table: what Motif makes

Status: Approved on 2 January 2027

Every number and picture here comes from Motif's own renderer in a throwaway copy of the project. Before and after: `10-styles-before-after.jpg`, `11-tones-before-after.jpg` and `12-home-screen-widgets.jpg` in `evidence/plan/4-light-table-complete/`, or the pages Styles, Tones and Widgets of `index.html`.

## 1. In short

| | Today | Change | New | After |
|---|---|---|---|---|
| Styles | 7 | 4 get new ranges, 3 only get depth 0 | 0 | 7 |
| Palettes | 21 in 7 tones | 10 in 6 tones, 11 stay | 0 | 21 |
| Looks of blocks | As today | 0 | 3 | 3 more |
| Shared tokens | 13 | 0 | 1, `depth` | 14 |
| Old templates, ready-made designs | 3 and 372 | 0 | 0 | The same |

No style, tone or theme gets a new name. So tastes, filters, the glossary words and what Gemma sorts stay as they are. The ready-made designs store only texts, so they get the new look by themselves.

**What does not change:** every design that exists, saved or not, and every widget on a home screen. A recipe stores its own colors, sizes and looks, and what it doesn't store is drawn as today.

## 2. The styles

| Style | See-through, % | Blur | Corners | Border | Depth | What you see |
|---|---|---|---|---|---|---|
| Glassmorphism | 8–25 → **14–28** | 16–32 → **20–32** | 16–36 → **24–36** | 0–1 → **0** | **14–24** | Soft light on the whole page instead of two hard circles, a light edge, a deep shadow |
| Minimal | 100 | 0 | 4–16 → **12–20** | 0–1 → **0** | **0–8** | Rounder, no line, a small shadow or none |
| Playful | 100 | 0 | 24–40 | 0–3 → **0–2** | **8–18** | A soft shadow in the color of each part |
| Futuristic | 20–60 | 8–24 | 8–20 → **10–20** | 1 → **0–1** | **14–28** | Parts that glow, light in both colors |
| Brutalist, Editorial, Retro | 100 | 0 | Stay | Stay | **0** | Flat, as today. Only some colors and the new large text |

Spacing and fonts stay. The three flat styles need their own 0: without it, Shuffle from a soft style would keep its shadow.

## 3. The palettes

Order: background, surface, primary, accent, text.

| Palette | Today | New |
|---|---|---|
| Warm 1 | `#FFF4EC #FFFFFF #C8452B #F2A541 #2B1712` | `#FFF0E4 #FFFFFF #C5370B #FFB020 #2A120A` |
| Warm 3 | `#3B1613 #5A2620 #FF8A4C #D93A3A #FFEFE2` | `#2A0F0B #4A1C14 #FF7A3D #FFC24B #FFEFE6` |
| Cool 1 | `#EAF2F8 #FFFFFF #1F6FB2 #3BB7B0 #10222F` | `#E8F0FF #FFFFFF #1F5EFF #19C2B8 #0B1A33` |
| Cool 3 | `#0E4467 #195A83 #6FD0F5 #6C63E0 #EFF9FF` | `#06283F #0F4263 #5CD0FF #7C6BFF #EAF7FF` |
| Earthy 3 | `#2B3526 #3E4A37 #CDAA62 #7F8F48 #F3EEDF` | `#1A2A1D #2E4332 #E3B75B #8FB35A #F4EFDF` |
| Pastel 1 | `#FBEFF5 #FFFFFF #8E7CC3 #F7B7C8 #33293F` | `#F8EDFA #FFFFFF #7A5CE0 #FFB3CF #2C2140` |
| Pastel 2 | `#DDF5E8 #FFFFFF #6DBB9A #FFC9A3 #21382E` | `#DDF7EA #FFFFFF #15805B #FFBE8F #12352A` |
| Mono 3 | `#BDBDBD #DCDCDC #333333 #6B6B6B #141414` | `#C9CCD1 #F4F5F7 #15171A #6F757E #101214` |
| Midnight 2 | `#1B1333 #2C214D #C7A0FF #C2683A #F3EDFF` | `#1B1333 #2C214D #C7A0FF #FF9E6B #F3EDFF` |
| Midnight 3 | `#0A1C24 #15303B #5CC9BE #A9762F #E8F6F6` | `#08191F #123039 #5CD6C8 #F2B84B #E8F6F6` |

Dark pages are darker, so that light can be seen on them. Main colors are clearer, and text on them has at least 4.5:1.

## 4. Three new looks

| Look | What it is | In the prompt | Used by |
|---|---|---|---|
| Heading, Display | The largest of 40, 36 and 33 sp that needs no more lines than today's 30 sp. Line 1.05, spacing −3% | "a very large, tightly set bold heading" | All styles |
| Big value, Display | Up to 104 sp, 60 in a narrow block. Line 1.02, spacing −4.5% | "a gigantic, tightly set" value | All styles |
| Picture, Light | The emoji on a soft light of the accent, with a small shadow on the floor in light designs. 40% when the accent is gray | "a large drawn 🎧 on a soft violet (#7C6BFF) light" | Styles with a depth above 0 |

The old looks and the three old templates stay exactly as they are. Customize offers the new looks for every design, like the others.

**Why the heading has a rule:** with a fixed 40 sp, some three-line titles pushed a design over its page, and two tests found that. With the rule both pass.

## 5. The depth token

| | |
|---|---|
| Name, unit, range | `depth`, px, whole numbers from 0 to 32 |
| **Default** | **0. It draws every old design as today** |
| In Customize | Slider "Depth" in Shape, with a lock. Shuffle and Remix respect the lock |
| For the model | Never asked. Code picks it from the range of the style |

**What it draws,** only above 0:

| Part | Shadow | Color |
|---|---|---|
| Panel, list row, soft button, keys, bar | Blur = depth, down by half of it | Light page: text mixed 45% to primary, at 20%. Dark page: black at 50% |
| Main button, filled value, play button, steps | Blur = 0.7 x depth, down by half of that | Its own color at 40%, on a dark page 42% |
| Light edge, 1 dp | On see-through panels without border | White, from 95% to 30%. On a dark page from 30% to 5% |
| Light on the page | When panels are see-through. It replaces the two circles | Accent top right, primary bottom left, weakened until all text has 4.5:1 |
| Press | Scale 0.97 and a smaller shadow. At depth 0 it stays 0.93 | |

**In the prompt,** after "Everything has comfortable padding (20px), very rounded corners (26px) and no border.":

| Depth | Added |
|---|---|
| 0 | Nothing. An old prompt stays the same, word for word |
| 1 to 10 | "Raised parts have a small, soft shadow in their own color (6px)." |
| 11 to 32 | "Raised parts float on a deep, soft shadow in their own color (18px)." |

The prompt of a widget gets the same sentence at its end. An empty phrase must leave no chip and no double space.

**In the code:**

| Compose | SwiftUI |
|---|---|
| `Modifier.dropShadow(shape, Shadow(radius = 18.dp, color = …, offset = DpOffset(0.dp, 9.dp), alpha = 0.5f))` | `.shadow(color: ….opacity(0.5), radius: 9, y: 9)` |

SwiftUI needs about half of the number for the same blur. A picture of both decides the factor. At depth 0 neither export has a line about it, so old code stays the same. Each new look needs its code in both too.

**Elsewhere:** the glossary shows the range of a style with the word "Depth". The mix takes depth along with corners and border. Practice doesn't count it, like blur, because nobody can guess it from a picture. The three old templates don't get the token.

## 6. Widgets on the home screen

**What can really be drawn:**

| | Android | iPhone |
|---|---|---|
| How Motif shows a widget | One picture drawn by Motif, with live clock and date texts on top | One picture of the page, small pictures for each digit or word on top |
| Light and shadow inside | Yes, in the picture | Yes, in the picture |
| Anything outside the edge, such as a glow on the wallpaper | No. The system cuts the widget | No |
| Real blur of the wallpaper | No | No. The system can only tint or clear a whole widget |
| Light or shadow on live digits | No. Plain text in regular or bold | Possible, because they are pictures, but left out so that both look the same |
| Edge | The background takes the color of the top left pixel. So no light touches that corner | The background takes the container color. In tinted and clear mode the system may remove it, and then the light goes too |
| Cost | The same memory, a picture has the same size | A soft gradient makes the file bigger. Measured once, because a widget has little memory |

So the light sits in the widget: accent top right, primary bottom left, at full strength for see-through styles and at 55% for solid ones with depth.

| Kind | Small | Wide | Large |
|---|---|---|---|
| Clock, date | Light behind a flat time. The plate of a filled date has its shadow | The same, and the picture on its own light | The same, larger |
| Month | Light behind the days. Today is one solid circle | The same | The same, and the word tag stays flat |
| Weather | Light top right, behind the picture | The same | The four next hours stand on a panel with light edge and shadow |
| Countdown | Light and picture, flat number | The same | The same |
| Progress | Light only. Ring and line stay flat | The same | The same |
| Quote | The plate of the quote has its shadow | The same | The same |

**Live weather of #446:** its pictures add a line such as "12:00 PM · Open-Meteo.com", and a state "No forecast" with an empty circle instead of a picture. With the new look:

- That line lies on the light at the bottom left. Its contrast is checked against the light, like all quiet text.
- Without a picture the light stays, and the shadow on the floor goes.
- 104° and long city names keep their room, because light needs none.

A widget that is on a home screen today keeps its look: its recipe has no depth. Only newly made designs have light.

## 7. What Gemma reads

| Prompt | Change | Measure again on a real phone |
|---|---|---|
| Sorting a request | None | No |
| Arranging | Its two examples can show one of the 10 new palettes | Once: 10 requests, all valid, not slower |
| Filling an old template, Remix, Practice | None. They don't get the depth token | No |

## 8. Already proven, and what is left

| Claim | How | Result |
|---|---|---|
| Old designs are drawn as today | All 14 sheets of styles and tones with the old presets, new renderer against old | Identical files |
| Old prompts stay | `sample-prompts.md` made again with the depth token | Identical |
| New designs fit their page | `FitIntoPageTest` and `ReadyMadeFilesTest` | Pass |
| Text contrast in the new palettes | Calculated, and limited in the light by the renderer | At least 4.5:1 |

The other tests that fail in the copy are lists that must learn the new token.

**Left for the parts:** the export code of the three looks and the depth, the press, iOS, frame times, and one trap. `DesignPlanner.alreadyPlanned` looks up the colors of a stored design in today's palettes and stops with an error when it finds none. A page that is half filled during the update would stop there. So a stored design without a known palette must count as "other colors", and a test fills a page that was started with old palettes.
